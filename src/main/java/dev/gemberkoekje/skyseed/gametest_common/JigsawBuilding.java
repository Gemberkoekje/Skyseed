package dev.gemberkoekje.skyseed.gametest_common;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * A building that is put together from pieces, and what its tests ask of every such building: that its pieces have no gaps where
 * blocks should touch, that its layout is whole, that it asks for the room it takes, and that you can walk everywhere in it and
 * out again on islands that really grew.
 */
final class JigsawBuilding {
    /** How many islands are planned to choose the ones to grow from. */
    private static final int ISLANDS = 100;
    /** How many are planned at most, if a rare piece is on none of those. Which pieces come is chance, in every run again. */
    private static final int AT_MOST = 1000;

    /** One block in the file of a piece: where it is, and which one of the palette. */
    private record Saved(List<Integer> pos, int state) {
        private static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.listOf().fieldOf("pos").forGetter(Saved::pos),
                Codec.INT.fieldOf("state").forGetter(Saved::state)
        ).apply(i, Saved::new));
    }

    private record File(List<BlockState> palette, List<Saved> blocks) {
        private static final Codec<File> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockState.CODEC.listOf().fieldOf("palette").forGetter(File::palette),
                Saved.CODEC.listOf().fieldOf("blocks").forGetter(File::blocks)
        ).apply(i, File::new));
    }

    private final String folder;
    private final String biome;
    private final Set<Block> avoid;
    private final Pattern pieceName;

    /**
     * @param folder the folder of its pieces and pools, and the name of the island that is made for it
     * @param biome where that island grows
     * @param avoid what nobody walks into
     */
    JigsawBuilding(String folder, String biome, Set<Block> avoid) {
        this.folder = folder;
        this.biome = biome;
        this.avoid = avoid;
        this.pieceName = Pattern.compile("skyseed:" + folder + "/(\\w+)"); // the game has an end_city of its own
    }

    private static IslandTheme theme(ServerLevel level, String island) {
        return Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island));
    }

    String name(PoolElementStructurePiece piece) {
        final Matcher name = pieceName.matcher(piece.getElement().toString());
        return name.find() ? name.group(1) : piece.getElement().toString();
    }

    List<String> names(List<PoolElementStructurePiece> pieces) {
        return pieces.stream().map(this::name).toList();
    }

    /** Every piece there is a file of. */
    Set<String> all(ServerLevel level) {
        return level.getStructureManager().listTemplates().map(t -> pieceName.matcher(t.toString())).filter(Matcher::find)
                .map(m -> m.group(1)).collect(Collectors.toCollection(TreeSet::new));
    }

    StructureTemplate template(ServerLevel level, String piece) {
        return level.getStructureManager().get(Ids.mod(folder + "/" + piece)).orElseThrow();
    }

    /** How many of {@code block} there are in {@code pieces} together. */
    int count(ServerLevel level, List<String> pieces, Block block) {
        return pieces.stream().mapToInt(p -> template(level, p).filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block).size()).sum();
    }

    /** The blocks in the file of a piece. */
    private Map<BlockPos, BlockState> blocks(ServerLevel level, String piece) {
        final File file = File.CODEC.parse(NbtOps.INSTANCE, template(level, piece).save(new CompoundTag())).getOrThrow();
        return file.blocks().stream().collect(Collectors.toMap(
                b -> new BlockPos(b.pos().get(0), b.pos().get(1), b.pos().get(2)), b -> file.palette().get(b.state())));
    }

    /**
     * No piece has air where two blocks should touch: {@link #gapOver}. This only reads the files, so it can look at every one.
     *
     * @param known where that is so and stays so, as {@code piece x y z}
     */
    void holdsTogether(GameTestHelper helper, Set<String> known) {
        final ServerLevel level = helper.getLevel();
        final Map<String, String> gaps = new TreeMap<>();
        for (final String piece : all(level)) {
            final Map<BlockPos, BlockState> blocks = blocks(level, piece);
            blocks.keySet().forEach(p -> gapOver(at -> blocks.getOrDefault(at, Blocks.AIR.defaultBlockState()), p)
                    .ifPresent(gap -> gaps.put(piece + " " + p.getX() + " " + p.getY() + " " + p.getZ(), gap)));
        }
        final Set<String> gone = new TreeSet<>(known);
        gone.removeAll(gaps.keySet());
        gaps.keySet().removeAll(known);
        helper.assertTrue(gaps.isEmpty(), gaps.size() + " loose ends in " + folder + ": " + gaps);
        helper.assertTrue(gone.isEmpty(), "no longer loose in " + folder + ", so take them off the list: " + gone);
        helper.succeed();
    }

    /**
     * What is wrong between the block at {@code p} and the one on top of it, if anything: a chain with nothing to hang from, or
     * something that lies on a low slab as if that were a whole block.
     */
    static Optional<String> gapOver(Function<BlockPos, BlockState> blocks, BlockPos p) {
        final BlockState state = blocks.apply(p);
        final BlockState above = blocks.apply(p.above());
        final VoxelShape shape = above.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        final double air = shape.isEmpty() ? 1 : shape.min(Direction.Axis.Y);
        if (state.getBlock() instanceof ChainBlock && state.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y && air >= 0.5) {
            return Optional.of("a chain hangs from nothing");
        }
        if (state.getBlock() instanceof SlabBlock && state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM && air < 0.5
                && !(above.getBlock() instanceof LeavesBlock) && !above.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) {
            return Optional.of(Lookup.blockId(above.getBlock()) + " floats over a slab");
        }
        return Optional.empty();
    }

    /**
     * How it is put together on its own island at the {@code place}th of many places, one world and many places as in the game.
     * With seeds in a row instead, the first thing it chooses is always the same.
     */
    List<PoolElementStructurePiece> layout(ServerLevel level, int place) {
        final JigsawConfig config = theme(level, folder).jigsaw().orElseThrow();
        return Jigsaw.assembleCapped(level, Lookup.templatePool(level.registryAccess(), config.pool()), config.target(), config.depth(),
                at(place), "", 0, null, level.getSeed(), config.layout()).pieces();
    }

    private static BlockPos at(int place) {
        return new BlockPos(1717 * place, 0, 971 * place);
    }

    /** What is wrong with the {@link #layout} at that place: a side that is left open, a piece twice, or one that is too far away. */
    Set<String> faults(ServerLevel level, int place, List<PoolElementStructurePiece> pieces) {
        final Set<String> wrong = new TreeSet<>();
        final Jigsaw.Layout layout = theme(level, folder).jigsaw().orElseThrow().layout();
        final List<String> names = names(pieces);
        final String which = folder + " " + place + " of " + names;
        // Every piece hangs on one connector of its own and one of the piece before it. What is left over leads nowhere.
        final int open = count(level, names, Blocks.JIGSAW) - 1 - 2 * (names.size() - 1); // the 1 sets it on its island
        if (open != 0) {
            wrong.add(which + " has " + open + " open sides");
        }
        final Set<String> used = new HashSet<>();
        for (final String name : names) {
            if (layout.once().stream().anyMatch((folder + "/" + name)::contains) && !used.add(name)) {
                wrong.add(which + " has " + name + " twice");
            }
        }
        for (final PoolElementStructurePiece piece : pieces) {
            final BoundingBox b = piece.getBoundingBox().moved(-at(place).getX(), 0, -at(place).getZ());
            if (Math.max(Math.max(-b.minX(), b.maxX()), Math.max(-b.minZ(), b.maxZ())) > layout.within()) {
                wrong.add(which + " reaches too far: " + b);
            }
        }
        return wrong;
    }

    /** The room for an island is checked before anything of it stands there, so that has to be the room of the same layout. */
    void asksForItsRoom(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandPlan.JigsawSite first = plan(level, folder, new BlockPos(300_000, 120, 300_000), 1).jigsaws().get(0);
        final Set<Integer> sizes = new TreeSet<>();
        for (int n = 0; n < ISLANDS; n++) {
            final IslandPlan.JigsawSite site = first.at(first.origin().offset(173 * n, 0, 411 * n));
            final List<BoundingBox> built = pieces(level, site).stream().map(PoolElementStructurePiece::getBoundingBox).toList();
            helper.assertTrue(built.equals(Footprint.of(level, site).pieces()), "the " + folder + " at " + site.origin() + " is built in "
                    + built + " but asked for " + Footprint.of(level, site).pieces());
            sizes.add(built.size());
        }
        helper.assertTrue(sizes.size() > 3, "the test needs many different layouts");
        helper.succeed();
    }

    /** The plan of an island that has it, its own or one where it is a rare find. */
    private IslandPlan plan(ServerLevel level, String island, BlockPos center, long seed) {
        final IslandTheme theme = theme(level, island);
        int rare = DebugForce.NO_BUILDING;
        for (int i = 0; i < theme.rareStructures().size(); i++) {
            rare = theme.rareStructures().get(i).jigsaw().pool().path().startsWith(folder + "/") ? i : rare;
        }
        return IslandGenerator.planIsland(level, center, theme, Lookup.biomeHolder(level.registryAccess(), Id.of(biome)),
                RandomSource.create(seed), island.equals(folder) ? DebugForce.NONE : DebugForce.rare(rare));
    }

    /** The pieces of the building on this island. */
    List<PoolElementStructurePiece> pieces(ServerLevel level, IslandPlan plan) {
        return pieces(level, plan.jigsaws().get(0));
    }

    private static List<PoolElementStructurePiece> pieces(ServerLevel level, IslandPlan.JigsawSite site) {
        return Jigsaw.assembleCapped(level, Lookup.templatePool(level.registryAccess(), site.pool()), site.target(), site.depth(),
                site.origin(), site.capPrefix(), site.capCount(), null, level.getSeed(), site.layout()).pieces();
    }

    /** The piece at the other side of the connector at {@code dock}, seen from {@code piece}, which looks {@code out} there. */
    String behind(List<PoolElementStructurePiece> pieces, PoolElementStructurePiece piece, BlockPos dock, Direction out) {
        final BlockPos there = StructureTemplate.transform(dock, Mirror.NONE, piece.getRotation(), BlockPos.ZERO)
                .offset(piece.getPosition()).relative(piece.getRotation().rotate(out));
        return pieces.stream().filter(p -> p.getBoundingBox().isInside(there)).map(this::name).findFirst().orElse("nothing");
    }

    private Set<String> on(ServerLevel level, IslandPlan plan) {
        return new TreeSet<>(names(pieces(level, plan)));
    }

    /**
     * Islands that have every one of {@code pieces} at least {@code times} times between them, and not many more than that takes.
     *
     * @param row where they are, a number for every test that grows something: see {@link WorldRules#farAway}
     */
    List<IslandPlan> islandsWith(GameTestHelper helper, String island, int row, Set<String> pieces, int times) {
        return islandsWith(helper, island, row, pieces, times, there -> new TreeSet<>(names(there)));
    }

    /** The same for anything else that one can see from the pieces: {@code what} says what a building has of {@code pieces}. */
    List<IslandPlan> islandsWith(GameTestHelper helper, String island, int row, Set<String> pieces, int times,
            Function<List<PoolElementStructurePiece>, Set<String>> what) {
        final ServerLevel level = helper.getLevel();
        final Map<IslandPlan, Set<String>> on = new LinkedHashMap<>();
        int planned = 0;
        final List<IslandPlan> chosen = new ArrayList<>();
        for (int time = 0; time < times; time++) {
            final Set<String> missing = new TreeSet<>(pieces);
            while (!missing.isEmpty()) {
                while (planned < ISLANDS || planned < AT_MOST && on.values().stream().allMatch(has -> Collections.disjoint(has, missing))) {
                    // The tests of the finds and of the Trial Chamber have their own rows of places; this is beyond them.
                    final IslandPlan plan = plan(level, island, WorldRules.farAway(helper, row).offset(0, 0, 8000 + 120 * planned), planned);
                    on.put(plan, what.apply(pieces(level, plan)));
                    planned++;
                }
                final IslandPlan next = on.keySet().stream().max(Comparator.comparingLong((IslandPlan p) ->
                        on.get(p).stream().filter(missing::contains).count())).orElseThrow();
                helper.assertTrue(missing.removeAll(on.remove(next)), "not enough of " + planned + " islands have " + missing);
                chosen.add(next);
            }
        }
        return chosen;
    }

    /**
     * Grows the islands and walks a player's box over each: from the ground onto every piece and to every chest and spawner,
     * without a jump, and back out.
     *
     * @param noFloor pieces nobody can stand on, like a window sill
     * @return what is wrong with them
     */
    Set<String> growAndWalk(GameTestHelper helper, List<IslandPlan> islands, Set<String> noFloor) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final List<String> shut = new ArrayList<>();
        for (final IslandPlan plan : islands) {
            WorldRules.grow(helper, level, plan);
            final Footprint area = Footprint.of(level, plan);
            final Walk ground = new Walk(level, area.pieces(), avoid);
            ground.from(plan.jigsaws().get(0).origin().getY() - 1, cell -> !area.contains(cell));
            if (leadsIn(level, plan, ground)) {
                wrong.addAll(walk(level, plan, noFloor, ground));
            } else {
                shut.add(on(level, plan) + " at " + plan.jigsaws().get(0).origin().toShortString());
                wrong.addAll(walk(level, plan, noFloor, overTheVoid(level, plan)));
            }
        }
        if (2 * shut.size() > islands.size()) { // that isn't chance any more: its gates are closed
            wrong.add("no way in from the ground on " + shut.size() + " of " + islands.size() + " islands: " + shut);
        }
        return wrong;
    }

    /** Whether a walk gets any further than the first piece. If it doesn't, it began in a corner that the building closes off. */
    private boolean leadsIn(ServerLevel level, IslandPlan plan, Walk walk) {
        final List<PoolElementStructurePiece> pieces = pieces(level, plan);
        return pieces.stream().filter(piece -> onto(walk, piece)).count() >= Math.min(2, pieces.size());
    }

    private static boolean onto(Walk walk, PoolElementStructurePiece piece) {
        return walk.seen.keySet().stream().filter(piece.getBoundingBox()::isInside).count() >= 4;
    }

    /**
     * The walk of a player who comes over the void, for the rare building that takes the whole island. They come in at one opening,
     * the one that leads furthest: from all of them at once, nobody would see that two pieces have no way between them.
     */
    private Walk overTheVoid(ServerLevel level, IslandPlan plan) {
        final List<BoundingBox> pieces = Footprint.of(level, plan).pieces();
        final int ground = plan.jigsaws().get(0).origin().getY() - 1;
        final Set<BlockPos> tried = new HashSet<>();
        Walk furthest = new Walk(level, pieces, avoid);
        for (final BlockPos opening : furthest.atTheVoid(ground)) {
            if (!tried.contains(opening)) {
                final Walk walk = new Walk(level, pieces, avoid);
                walk.from(ground, opening::equals);
                tried.addAll(walk.seen.keySet());
                furthest = walk.seen.size() > furthest.seen.size() ? walk : furthest;
            }
        }
        return furthest;
    }

    /** What is wrong with the building on an island that grew, for a player who gets to where {@code walk} got. */
    private Set<String> walk(ServerLevel level, IslandPlan plan, Set<String> noFloor, Walk walk) {
        final Set<String> wrong = new TreeSet<>();
        final String name = " of " + on(level, plan) + " at " + plan.jigsaws().get(0).origin().toShortString();
        final Set<String> closed = new TreeSet<>();
        for (final PoolElementStructurePiece piece : pieces(level, plan)) {
            final BoundingBox b = piece.getBoundingBox();
            if (!noFloor.contains(name(piece)) && !onto(walk, piece)) {
                closed.add(name(piece) + " at " + b.getCenter().toShortString());
            }
            BlockPos.betweenClosedStream(b).filter(p -> level.getBlockState(p).is(Blocks.CHEST) || level.getBlockState(p).is(Blocks.SPAWNER))
                    .map(BlockPos::immutable).filter(p -> !walk.reaches(p))
                    .forEach(p -> wrong.add("no way to the " + Lookup.blockId(level.getBlockState(p).getBlock()) + " at " + p.toShortString() + name));
        }
        if (!closed.isEmpty()) {
            wrong.add("no way onto " + closed + name);
        }
        final Set<BlockPos> trapped = walk.trapped(plan.blocks().stream().filter(b -> level.getBlockState(b.pos()).equals(b.state()))
                .map(IslandPlan.BlockPlacement::pos).collect(Collectors.toSet()));
        if (!trapped.isEmpty()) {
            wrong.add("no way out from " + trapped.size() + " places, like " + trapped.stream().sorted().limit(3).map(p ->
                    level.getBlockState(p) + " on " + level.getBlockState(p.below()) + " at " + p.toShortString()).toList() + name);
        }
        return wrong;
    }

    /**
     * Looks under a building on pillars, on an island that grew: nothing puts dirt there, and a pillar of {@code shaft} is only
     * broken off where there is nothing below it.
     *
     * @return how many broken pillars it has
     */
    int lookUnderneath(ServerLevel level, IslandPlan plan, Block shaft, Set<String> wrong) {
        int broken = 0;
        for (final BoundingBox b : Footprint.of(level, plan).pieces()) {
            for (final BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY() - 8, b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                final BlockState there = level.getBlockState(p);
                if (there.is(Blocks.DIRT)) {
                    wrong.add("dirt at " + p.toShortString() + " of " + plan.jigsaws().get(0).origin());
                }
                if (there.getBlock() instanceof WallBlock && level.getBlockState(p.below()).isAir() && level.getBlockState(p.above()).is(shaft)) {
                    final BlockPos tip = p.immutable();
                    broken++;
                    if (IntStream.rangeClosed(1, 12).anyMatch(d -> !level.getBlockState(tip.below(d)).isAir())) {
                        wrong.add("a broken pillar with ground below it at " + tip.toShortString() + " of " + plan.jigsaws().get(0).origin());
                    }
                }
            }
        }
        return broken;
    }
}
