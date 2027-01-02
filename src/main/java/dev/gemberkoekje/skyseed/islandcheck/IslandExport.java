package dev.gemberkoekje.skyseed.islandcheck;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.FindMemory;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.npc.villager.Villager;
*///?} else {
import net.minecraft.world.entity.npc.Villager;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Grows real islands on the headless test server and writes down what is there, so that somebody without a game client
 * can look at them: every block with its light, where the mobs stand, where one can walk, what popped off, and who found
 * a bed at night. {@code island-check/check.py} starts it and turns the files into a report and pictures; see
 * {@code island-check/README.md}.
 *
 * <p>Runs only as {@code runIslandCheck}, never with the normal gametests. It checks nothing itself: it fails only when an
 * island cannot be grown at all.
 *
 * <p>An island's place in the world follows from what was asked, and jigsaw layouts depend on the place, so asking for the
 * same island again gives the same layout.
 */
public final class IslandExport {
    /**
     * What to grow, one per line: {@code theme|biome|seed|rare structure|find}. Biome, rare structure and find may be empty.
     * The find is a part of its name, or {@code any} for whichever comes.
     */
    private static final java.nio.file.Path REQUEST = java.nio.file.Path.of("islands.txt");
    /** The folder the {@code .nbt} files go to, also in the server's own folder. */
    private static final java.nio.file.Path OUT = java.nio.file.Path.of("islands");

    /** How long the test may take: a night's sleep plus some room. */
    public static final int TIMEOUT_TICKS = 6000;
    /** Light is worked out a few ticks after the blocks; five seconds also gives loose blocks and mobs time to drop. */
    private static final int LOOK_AT = 100;
    private static final int WAKE_UP_CALL = 2600;

    // Flags per place, in the file's "places".
    private static final int STAND = 1;
    private static final int INDOORS = 2;
    private static final int DARK = 4;
    private static final int OUT_OF_REACH = 8;

    /** Things up to this high do not get in the way: carpets, pressure plates, closed trapdoors. */
    private static final double CARPET = 0.2;

    /** Search box around the centre. Wide enough for a huge island, or a village's streets. */
    private static final int REACH = 72;
    private static final int BELOW = 50;
    private static final int ABOVE = 70;

    private IslandExport() {}

    private static final class Island {
        private String name;
        private ServerLevel level;
        private int reach = REACH;
        private BlockPos center;
        private BlockPos min;
        private BlockPos max;
        private final CompoundTag file = new CompoundTag();

        private AABB box() {
            return new AABB(min.getX() - 3, min.getY() - 3, min.getZ() - 3, max.getX() + 4, max.getY() + 6, max.getZ() + 4);
        }

        private String at(Entity e) {
            return e.blockPosition().subtract(min).toShortString();
        }
    }

    /** An island that has no room for the find it was asked with. The others can still grow. */
    private static final class NoRoomException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        NoRoomException(String message) {
            super(message);
        }
    }

    /** The body of the test. */
    public static void run(GameTestHelper helper) {
        final List<Island> islands = new ArrayList<>();
        for (final String request : requests()) {
            try {
                islands.add(grow(helper.getLevel(), request));
            } catch (NoRoomException e) {
                Skyseed.LOGGER.warn("[skyseed] island left out: {}", e.getMessage()); // check.py looks for this line
            }
        }
        if (islands.isEmpty()) {
            throw new IllegalArgumentException("none of the islands has room for what was asked");
        }
        helper.runAtTickTime(LOOK_AT, () -> {
            islands.forEach(IslandExport::look);
            helper.getLevel().getServer().getCommands().performPrefixedCommand(
                    helper.getLevel().getServer().createCommandSourceStack().withSuppressedOutput(), "time set 12600");
        });
        helper.runAtTickTime(WAKE_UP_CALL, () -> {
            islands.forEach(IslandExport::countSleepers);
            islands.forEach(IslandExport::write);
            helper.succeed();
        });
    }

    private static List<String> requests() {
        try {
            return Files.readAllLines(REQUEST);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Island grow(ServerLevel overworld, String request) {
        final String[] part = request.split("\\|", -1);
        final IslandTheme theme = Themes.resolve(overworld.registryAccess(), Id.of("skyseed:" + part[0]));
        if (theme == null) {
            throw new IllegalArgumentException("there is no island theme '" + part[0] + "'");
        }
        final String biomeId = part[1].isEmpty() ? defaultBiome(theme) : part[1];
        final Holder<Biome> biome = Lookup.biomeHolder(overworld.registryAccess(), Id.of(biomeId));
        if (biome == null) {
            throw new IllegalArgumentException("there is no biome '" + biomeId + "' (is its mod loaded?)");
        }
        final Island island = new Island();
        island.name = part[0].replace('/', '_') + "-" + biomeId.substring(biomeId.indexOf(':') + 1) + "-" + part[2]
                + (part[3].isEmpty() ? "" : "-" + part[3].replaceAll("[^a-z0-9_]", "_"))
                + (part[4].isEmpty() ? "" : "-" + part[4].replaceAll("[^a-z0-9_]", "_"))
                + (part[5].isEmpty() ? "" : "-" + part[5])
                + (part.length > 6 ? "-at" + part[6] : "");
        island.level = levelFor(overworld, biome);
        final boolean open = island.level == overworld;
        final int hash = request.hashCode();
        // Far apart, and above the Nether's roof and the End's islands.
        final int height = part.length > 6 ? Integer.parseInt(part[6]) : 120;
        island.center = new BlockPos(4096 + (hash & 0x3FF) * 512, open ? height : 180, 4096 + (hash >>> 10 & 0x3FF) * 512);

        final String dimension = Lookup.dimensionId(island.level.dimension());
        if (!IslandGenerator.formValidFor(theme, biome, island.center.getY(), dimension)) {
            throw new IllegalArgumentException("a '" + part[0] + "' seed grows nothing in " + biomeId + " (" + dimension + ")");
        }
        final int rare = part[3].isEmpty() ? -1 : rareIndex(theme, part[3]);
        final IslandShape shape = part[5].isEmpty() ? IslandShape.ORDINARY : IslandShape.of(part[5]);
        if (!part[5].isEmpty() && !shape.code().equals(part[5])) {
            throw new IllegalArgumentException("there is no shape '" + part[5] + "'");
        }
        final int cx = island.center.getX() >> 4;
        final int cz = island.center.getZ() >> 4;
        island.reach = theme.bridge().map(bridge -> Math.max(REACH, bridge.length() + 8)).orElse(REACH); // a bridge runs away from there
        final int chunks = (island.reach + 15) / 16;
        for (int x = -chunks; x <= chunks; x++) {
            for (int z = -chunks; z <= chunks; z++) {
                island.level.setChunkForced(cx + x, cz + z, true);
            }
        }
        final IslandPlan plan = withFind(island.level, IslandGenerator.planIsland(island.level, island.center, theme, biome,
                RandomSource.create(Long.parseLong(part[2])), new DebugForce(rare, false).withShape(shape.code())),
                new Finds.Where(Id.of("skyseed:" + part[0]), theme, biome, island.center), part[4], Long.parseLong(part[2]));
        final GenerationJob job = new GenerationJob(island.level, plan);
        int guard = 0;
        while (!job.tick() && guard++ < 20000) {
            // drain the whole job synchronously
        }
        measure(island);
        island.file.putString("name", island.name);
        island.file.putString("theme", part[0]);
        island.file.putString("biome", biomeId);
        island.file.putString("dimension", dimension);
        island.file.putString("seed", part[2]);
        island.file.putString("rare", rare < 0 ? "" : theme.rareStructures().get(rare).jigsaw().pool().value());
        island.file.putString("find", plan.finds().stream().map(find -> find.site().find().value()).findFirst().orElse(""));
        plan.finds().stream().map(PlacedFind::box).findFirst().ifPresent(box -> island.file.putIntArray("find_box", new int[]{
                box.minX() - island.min.getX(), box.minY() - island.min.getY(), box.minZ() - island.min.getZ(),
                box.maxX() - island.min.getX(), box.maxY() - island.min.getY(), box.maxZ() - island.min.getZ()}));
        return island;
    }

    /** The island with the find that was asked for. */
    private static IslandPlan withFind(ServerLevel level, IslandPlan plan, Finds.Where where, String wanted, long seed) {
        if (wanted.isEmpty()) {
            return plan;
        }
        if (wanted.equals("any")) {
            return Finds.byChance(level, plan, where, FindMemory.EMPTY, p -> true);
        }
        final List<Id> all = List.copyOf(Finds.all(level.registryAccess()).keySet());
        final Id id = all.stream().filter(it -> it.value().contains(wanted)).findFirst().orElseThrow(() ->
                new IllegalArgumentException("no find '" + wanted + "'; there are: " + all));
        final IslandPlan out = Finds.wished(level, plan, where, id, seed, p -> true);
        if (out.finds().isEmpty()) {
            throw new NoRoomException("there is no room for '" + id + "' on " + where.theme() + " with seed " + seed);
        }
        return out;
    }

    private static String defaultBiome(IslandTheme theme) {
        if (theme.baseValidIn("minecraft:overworld")) {
            return "minecraft:plains";
        }
        return theme.baseValidIn("minecraft:the_nether") ? "minecraft:nether_wastes" : "minecraft:end_highlands";
    }

    private static ServerLevel levelFor(ServerLevel overworld, Holder<Biome> biome) {
        if (biome.is(BiomeTags.IS_NETHER)) {
            return overworld.getServer().getLevel(Level.NETHER);
        }
        return biome.is(BiomeTags.IS_END) ? overworld.getServer().getLevel(Level.END) : overworld;
    }

    private static int rareIndex(IslandTheme theme, String wanted) {
        final List<String> names = new ArrayList<>();
        for (int i = 0; i < theme.rareStructures().size(); i++) {
            final RareStructure rare = theme.rareStructures().get(i);
            final String pool = rare.jigsaw().pool().value();
            names.add(pool);
            if (pool.contains(wanted)) {
                for (final String mod : rare.requires()) {
                    if (!Lookup.modLoaded(mod)) {
                        throw new IllegalArgumentException("'" + pool + "' needs the mod " + mod);
                    }
                }
                return i;
            }
        }
        throw new IllegalArgumentException("no rare structure '" + wanted + "' here; there are: " + String.join(", ", names));
    }

    private static void measure(Island island) {
        final int[] b = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE,
                Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        // The test world has a floor of grass at -61. An island that grows deep down is not part of it.
        final int below = Math.min(BELOW, island.center.getY() + 59);
        for (final BlockPos p : BlockPos.betweenClosed(island.center.offset(-island.reach, -below, -island.reach),
                island.center.offset(island.reach, ABOVE, island.reach))) {
            if (!island.level.getBlockState(p).isAir()) {
                b[0] = Math.min(b[0], p.getX());
                b[1] = Math.min(b[1], p.getY());
                b[2] = Math.min(b[2], p.getZ());
                b[3] = Math.max(b[3], p.getX());
                b[4] = Math.max(b[4], p.getY());
                b[5] = Math.max(b[5], p.getZ());
            }
        }
        if (b[0] > b[3]) {
            throw new IllegalStateException(island.name + " grew no blocks at all");
        }
        island.min = new BlockPos(b[0] - 1, b[1] - 1, b[2] - 1); // one block of air around it
        island.max = new BlockPos(b[3] + 1, b[4] + 1, b[5] + 1);
    }

    // ===== what is there =====

    private static void look(Island island) {
        final ServerLevel level = island.level;
        final int sx = island.max.getX() - island.min.getX() + 1;
        final int sy = island.max.getY() - island.min.getY() + 1;
        final int sz = island.max.getZ() - island.min.getZ() + 1;
        final Map<BlockState, Integer> palette = new LinkedHashMap<>();
        final int[] blocks = new int[sx * sy * sz];
        final byte[] blockLight = new byte[blocks.length];
        final byte[] skyLight = new byte[blocks.length];
        final byte[] places = new byte[blocks.length];
        final List<BlockPos> inside = new ArrayList<>();
        final List<Integer> insideIndex = new ArrayList<>();
        for (int y = 0, i = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++, i++) {
                    final BlockPos p = island.min.offset(x, y, z);
                    blocks[i] = palette.computeIfAbsent(level.getBlockState(p), k -> palette.size());
                    blockLight[i] = (byte) level.getBrightness(LightLayer.BLOCK, p);
                    skyLight[i] = (byte) level.getBrightness(LightLayer.SKY, p);
                    if (canStand(level, p)) {
                        places[i] = STAND;
                        if (hasRoof(level, p, island.max.getY())) {
                            places[i] |= INDOORS;
                            places[i] |= blockLight[i] == 0 ? DARK : 0;
                            inside.add(p);
                            insideIndex.add(i);
                        }
                    }
                }
            }
        }
        final boolean[] stuck = outOfReach(island, inside);
        for (int k = 0; k < stuck.length; k++) {
            places[insideIndex.get(k)] |= stuck[k] ? OUT_OF_REACH : 0;
        }
        final ListTag states = new ListTag();
        palette.keySet().forEach(s -> states.add(NbtUtils.writeBlockState(s)));
        island.file.putIntArray("dim", new int[]{sx, sy, sz});
        island.file.put("palette", states);
        island.file.putIntArray("grid", blocks);
        island.file.putByteArray("block_light", blockLight);
        island.file.putByteArray("sky_light", skyLight);
        island.file.putByteArray("places", places);
        island.file.put("entities", entities(island));
        island.file.put("details", details(island));
    }

    /** What is written on the signs and which patterns the pots have: one can't tell that from the blocks. */
    private static ListTag details(Island island) {
        final ListTag list = new ListTag();
        for (final BlockPos p : BlockPos.betweenClosed(island.min, island.max)) {
            final CompoundTag tag = new CompoundTag();
            if (island.level.getBlockEntity(p) instanceof SignBlockEntity sign) {
                tag.putString("says", Stream.of(sign.getText(true).getMessages(false)).map(Component::getString)
                        .filter(line -> !line.isBlank()).collect(Collectors.joining("\n")));
            } else if (island.level.getBlockEntity(p) instanceof DecoratedPotBlockEntity pot) {
                tag.putString("sides", Stream.of(pot.getDecorations().back(), pot.getDecorations().left(), pot.getDecorations().right(),
                        pot.getDecorations().front()).map(side -> side.map(item -> BuiltInRegistries.ITEM.getKey(item).getPath()).orElse("brick"))
                        .collect(Collectors.joining(" ")));
            }
            if (!tag.isEmpty()) {
                tag.putIntArray("pos", new int[]{p.getX() - island.min.getX(), p.getY() - island.min.getY(), p.getZ() - island.min.getZ()});
                list.add(tag);
            }
        }
        return list;
    }

    private static ListTag entities(Island island) {
        final ListTag list = new ListTag();
        for (final Entity e : island.level.getEntities((Entity) null, island.box(), e -> true)) {
            final CompoundTag tag = new CompoundTag();
            tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());
            tag.putDouble("x", e.getX() - island.min.getX());
            tag.putDouble("y", e.getY() - island.min.getY());
            tag.putDouble("z", e.getZ() - island.min.getZ());
            tag.putFloat("width", e.getBbWidth());
            tag.putFloat("height", e.getBbHeight());
            tag.putFloat("yaw", e.getYRot());
            tag.putBoolean("in_wall", e instanceof LivingEntity && e.isInWall());
            tag.putString("item", e instanceof ItemEntity item ? item.getItem().toString() : "");
            tag.put("data", Entities.save(e)); // its coat, its name, what it wears
            list.add(tag);
        }
        return list;
    }

    /** Room for somebody of normal size, with something under their feet. One stands in a carpet's own block, not above it. */
    private static boolean canStand(ServerLevel level, BlockPos p) {
        final double floor = top(level, p.below());
        return top(level, p) <= CARPET && floor > CARPET && floor <= 1
                && shape(level, p.above()).isEmpty() && level.getFluidState(p).isEmpty();
    }

    private static double top(ServerLevel level, BlockPos p) {
        final VoxelShape shape = shape(level, p);
        return shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y);
    }

    private static VoxelShape shape(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p);
    }

    /** True if something other than leaves is overhead. */
    private static boolean hasRoof(ServerLevel level, BlockPos p, int top) {
        for (int y = p.getY() + 2; y <= top; y++) {
            final BlockPos above = new BlockPos(p.getX(), y, p.getZ());
            if (!level.getBlockState(above).is(BlockTags.LEAVES) && !shape(level, above).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // ===== who can walk where =====

    /**
     * For each place indoors, whether a villager coming from outside cannot walk to it, by the game's own path finding. A
     * villager opens doors but does not climb ladders. Tries a few starting points and keeps the one that gets furthest,
     * because the nearest open spot can be fenced in. Records whether there was a start at all.
     */
    private static boolean[] outOfReach(Island island, List<BlockPos> inside) {
        boolean[] best = new boolean[inside.size()];
        int bestCount = Integer.MAX_VALUE;
        final Villager walker = Entities.create(EntityType.VILLAGER, island.level);
        walker.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(96);
        walker.getNavigation().setMaxVisitedNodesMultiplier(6);
        final List<BlockPos> starts = startingPoints(island);
        for (final BlockPos start : starts) {
            Entities.place(walker, start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0, 0);
            walker.setOnGround(true);
            final boolean[] stuck = new boolean[inside.size()];
            int count = 0;
            for (int i = 0; i < stuck.length; i++) {
                final Path path = walker.getNavigation().createPath(inside.get(i), 0);
                stuck[i] = path == null || !path.canReach();
                count += stuck[i] ? 1 : 0;
            }
            if (count < bestCount) {
                best = stuck;
                bestCount = count;
            }
            if (count * 2 < stuck.length) {
                break;
            }
        }
        walker.discard();
        island.file.putBoolean("walked", !starts.isEmpty());
        return best;
    }

    /** Up to four open spots on natural ground, from the middle outwards and well apart. */
    private static List<BlockPos> startingPoints(Island island) {
        final List<BlockPos> open = new ArrayList<>();
        for (final BlockPos p : BlockPos.betweenClosed(island.min.above(), island.max)) {
            final BlockState ground = island.level.getBlockState(p.below());
            if ((ground.is(BlockTags.MINEABLE_WITH_SHOVEL) || ground.is(BlockTags.BASE_STONE_OVERWORLD)
                    || ground.is(BlockTags.BASE_STONE_NETHER) || ground.is(BlockTags.NYLIUM)
                    || ground.is(Blocks.END_STONE))
                    && canStand(island.level, p) && !hasRoof(island.level, p, island.max.getY())) {
                open.add(p.immutable());
            }
        }
        open.sort(Comparator.comparingDouble(p -> p.distSqr(island.center)));
        final List<BlockPos> starts = new ArrayList<>();
        for (final BlockPos p : open) {
            if (starts.size() < 4 && starts.stream().allMatch(s -> s.distSqr(p) > 100)) {
                starts.add(p);
            }
        }
        return starts;
    }

    // ===== the night =====

    private static void countSleepers(Island island) {
        final List<Villager> villagers = island.level.getEntitiesOfClass(Villager.class, island.box());
        int beds = 0;
        for (final BlockPos p : BlockPos.betweenClosed(island.min, island.max)) {
            final BlockState s = island.level.getBlockState(p);
            beds += s.getBlock() instanceof BedBlock && s.getValue(BedBlock.PART) == BedPart.HEAD ? 1 : 0;
        }
        final ListTag awake = new ListTag();
        for (final Villager v : villagers) {
            if (!v.isSleeping()) {
                final CompoundTag tag = new CompoundTag();
                tag.putString("at", island.at(v));
                tag.putBoolean("has_bed", v.getBrain().hasMemoryValue(MemoryModuleType.HOME));
                awake.add(tag);
            }
        }
        island.file.putInt("beds", beds);
        island.file.putInt("villagers", villagers.size());
        island.file.put("awake", awake);
    }

    private static void write(Island island) {
        try {
            Files.createDirectories(OUT);
            NbtIo.writeCompressed(island.file, OUT.resolve(island.name + ".nbt"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Skyseed.LOGGER.info("[island check] wrote {}", island.name);
    }
}
