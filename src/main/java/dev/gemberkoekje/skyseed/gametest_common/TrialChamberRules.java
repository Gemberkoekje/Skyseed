package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The Trial Chamber: how it is put together, that it lies in the ground, and that you can get everywhere and out again. */
final class TrialChamberRules {
    private static final Pattern PIECE = Pattern.compile("trial_chamber/((\\w+?)_\\w+)");
    /** How far a chamber may reach from its middle. Its own island and the rock round it are made for this. */
    private static final int REACH = 21;
    /** How many chambers of each kind are put together to look at their layout. */
    private static final int LAYOUTS = 150;

    private TrialChamberRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("trial_chambers_are_whole_and_varied", TrialChamberRules::trialChambersAreWholeAndVaried);
        tests.put("trial_chambers_lie_in_the_rock", TrialChamberRules::trialChambersLieInTheRock);
        tests.put("you_can_walk_through_a_trial_chamber", helper -> youCanWalkThrough(helper, "trial_chamber", "minecraft:plains", 0));
        tests.put("you_can_walk_through_a_trial_chamber_in_the_mesa", helper -> youCanWalkThrough(helper, "huge_badlands", "minecraft:badlands", 1));
        tests.put("the_water_in_a_trial_chamber_stays_put", TrialChamberRules::theWaterInATrialChamberStaysPut);
        return tests;
    }

    /** Every chamber has all its rooms and none of them twice, a fight and a prize, and every piece gets its turn. */
    private static void trialChambersAreWholeAndVaried(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Set<String> seen = new TreeSet<>();
        for (final boolean small : new boolean[]{false, true}) {
            final var pool = Lookup.templatePool(level.registryAccess(), Id.of("skyseed:trial_chamber/start" + (small ? "_small" : "")));
            final Map<String, Integer> layout = small ? Map.of("hall", 1, "room", 3, "corner", 4, "entrance", 1)
                    : Map.of("hall", 1, "room", 3, "corner", 4, "entrance", 1, "cellar", 1);
            final double[] sum = new double[3];
            for (int seed = 0; seed < LAYOUTS; seed++) {
                final Jigsaw.Assembly chamber = Jigsaw.assembleCapped(level, pool, Id.of("minecraft:bottom"), 4, BlockPos.ZERO, "", 0, null, seed);
                final Map<String, Integer> kinds = new HashMap<>();
                final Set<String> rooms = new HashSet<>();
                final int[] count = new int[3];
                for (final PoolElementStructurePiece piece : chamber.pieces()) {
                    final Matcher name = PIECE.matcher(piece.getElement().toString());
                    helper.assertTrue(name.find(), "what is " + piece.getElement());
                    kinds.merge(name.group(2), 1, Integer::sum);
                    seen.add(name.group(1));
                    if (name.group(2).equals("room") && !rooms.add(name.group(1))) {
                        wrong.add("chamber " + seed + (small ? " (small)" : "") + " has " + name.group(1) + " twice");
                    }
                    final StructureTemplate template = level.getStructureManager().get(Ids.mod("trial_chamber/" + name.group(1))).orElseThrow();
                    count[0] += template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.TRIAL_SPAWNER).size();
                    for (final var vault : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.VAULT)) {
                        count[vault.state().getValue(BlockStateProperties.OMINOUS) ? 2 : 1]++;
                    }
                    final BoundingBox b = piece.getBoundingBox();
                    if (Math.max(Math.max(-b.minX(), b.maxX()), Math.max(-b.minZ(), b.maxZ())) > REACH) {
                        wrong.add(name.group(1) + " reaches too far: " + b);
                    }
                }
                if (!kinds.equals(layout)) {
                    wrong.add("chamber " + seed + (small ? " (small)" : "") + " has " + new TreeMap<>(kinds));
                }
                if (count[0] < (small ? 1 : 2) || count[1] + count[2] < 1 || count[2] < 1) {
                    wrong.add("chamber " + seed + (small ? " (small)" : "") + " has too little in it: " + count[0] + " spawners, " + count[1]
                            + " vaults and " + count[2] + " ominous vaults");
                }
                for (int i = 0; i < 3; i++) {
                    sum[i] += count[i] / (double) LAYOUTS;
                }
            }
            Skyseed.LOGGER.info("[skyseed] an average {} trial chamber has {} spawners, {} vaults and {} ominous vaults", small ? "small" : "full", sum[0], sum[1], sum[2]);
            // Before the great hall a chamber held 5.2 spawners, 4.6 vaults and 1.4 ominous ones, or 3.4, 2.6 and 1.25 on Huge Badlands.
            final double[] before = small ? new double[]{3.4, 2.6, 1.25} : new double[]{5.2, 4.6, 1.4};
            for (int i = 0; i < 3; i++) {
                if (Math.abs(sum[i] - before[i]) > 0.5) {
                    wrong.add((small ? "a small" : "a full") + " trial chamber has much more or less in it than it had: " + Arrays.toString(sum));
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(5).toList());
        final Set<String> all = new TreeSet<>();
        level.getStructureManager().listTemplates().map(t -> PIECE.matcher(t.toString())).filter(Matcher::find).forEach(m -> all.add(m.group(1)));
        all.removeAll(seen);
        helper.assertTrue(all.isEmpty(), "no chamber ever has " + all);
        helper.succeed();
    }

    private static IslandPlan plan(ServerLevel level, String island, String biome, BlockPos center, long seed) {
        final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island));
        int rare = DebugForce.NO_BUILDING;
        for (int i = 0; i < theme.rareStructures().size(); i++) {
            rare = theme.rareStructures().get(i).jigsaw().pool().path().startsWith("trial_chamber/") ? i : rare;
        }
        return IslandGenerator.planIsland(level, center, theme, Lookup.biomeHolder(level.registryAccess(), Id.of(biome)),
                RandomSource.create(seed), DebugForce.rare(rare));
    }

    /** At least two blocks of rock under every room and beside it, and ground above it, whatever the island looks like. */
    private static void trialChambersLieInTheRock(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        for (final String island : List.of("trial_chamber", "huge_badlands")) {
            for (int n = 0; n < 12; n++) {
                final BlockPos center = new BlockPos(200_000 + 411 * n, 120, 200_000 + 173 * n);
                final IslandPlan plan = plan(level, island, island.equals("trial_chamber") ? "minecraft:plains" : "minecraft:badlands", center, n);
                final Map<BlockPos, BlockState> rock = new HashMap<>();
                plan.blocks().forEach(b -> rock.put(b.pos(), b.state()));
                final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
                final int ground = site.origin().getY() + 16; // the pieces' own height 17, and they start one below the origin
                final List<BoundingBox> pieces = Footprint.of(level, site).room();
                helper.assertTrue(pieces.size() >= 9, "the test needs a trial chamber on " + island);
                for (final BoundingBox b : pieces) {
                    final Set<String> missing = new TreeSet<>();
                    for (int x = b.minX() - 2; x <= b.maxX() + 2; x++) {
                        for (int z = b.minZ() - 2; z <= b.maxZ() + 2; z++) {
                            final boolean besideX = x < b.minX() || x > b.maxX();
                            final boolean besideZ = z < b.minZ() || z > b.maxZ();
                            if (besideX && besideZ) {
                                continue; // rounded off
                            }
                            for (int y = besideX || besideZ ? b.minY() : b.minY() - 2; y <= ground; y++) {
                                final BlockState there = rock.getOrDefault(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                                if (there.isAir() || !there.getFluidState().isEmpty()) {
                                    missing.add(Lookup.blockId(there.getBlock()) + " at " + (x - b.minX()) + " " + (y - b.minY()) + " " + (z - b.minZ()));
                                }
                            }
                        }
                    }
                    if (!missing.isEmpty()) {
                        wrong.add(island + " " + n + ": " + missing.size() + " blocks missing round the piece at "
                                + b.moved(-center.getX(), -center.getY(), -center.getZ()) + ", like " + missing.iterator().next());
                    }
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " pieces stick out: " + wrong.stream().limit(4).toList());
        helper.succeed();
    }

    /**
     * Walks a player's box through a really grown chamber, from the open air to everywhere it gets without a jump. That has
     * to be in front of every vault and into every piece. From everywhere it must be able to get out again.
     */
    private static void youCanWalkThrough(GameTestHelper helper, String island, String biome, int place) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        for (int n = 0; n < 2; n++) {
            final IslandPlan plan = plan(level, island, biome, farAway(helper, place).offset(0, 0, 120 * n), 40 + n);
            WorldRules.grow(helper, level, plan);
            final List<BoundingBox> pieces = Footprint.of(level, plan.jigsaws().get(0)).room();
            final Walk walk = new Walk(level, pieces);
            final int ground = plan.jigsaws().get(0).origin().getY() + 16;
            walk.from(ground);
            final String name = island + " " + n + ": ";
            helper.assertTrue(!walk.seen.isEmpty(), name + "no open ground to start from");
            for (final BoundingBox b : pieces) {
                if (walk.seen.keySet().stream().filter(p -> p.getY() < ground && b.isInside(p)).count() < 8) {
                    wrong.add(name + "no way into the piece at " + b);
                }
                BlockPos.betweenClosedStream(new BlockPos(b.minX(), b.minY(), b.minZ()), new BlockPos(b.maxX(), b.maxY(), b.maxZ()))
                        .filter(p -> level.getBlockState(p).is(Blocks.VAULT)).map(BlockPos::immutable)
                        .filter(p -> walk.seen.keySet().stream().noneMatch(q -> Math.abs(q.getX() - p.getX()) <= 2
                                && Math.abs(q.getZ() - p.getZ()) <= 2 && Math.abs(q.getY() - p.getY()) <= 1))
                        .forEach(p -> wrong.add(name + "no way to the vault at " + p.toShortString()));
            }
            final Set<BlockPos> trapped = walk.trapped();
            if (!trapped.isEmpty()) {
                wrong.add(name + "no way out from " + trapped.size() + " places, like " + trapped.stream().sorted().limit(3).map(p -> {
                    final BlockPos in = pieces.stream().filter(b -> b.isInside(p)).findFirst().map(b -> p.offset(-b.minX(), -b.minY(), -b.minZ())).orElse(p);
                    return level.getBlockState(p) + " on " + level.getBlockState(p.below()) + " at " + in.toShortString() + " in its piece, ground at " + ground;
                }).toList() + " of " + plan.jigsaws().get(0).origin());
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** Where a player can go, cell by cell. */
    private static final class Walk {
        private static final double STEP = 0.6;
        private static final double JUMP = 1.25;
        private final ServerLevel level;
        private final int minX;
        private final int minZ;
        private final int maxX;
        private final int maxZ;
        private final int minY;
        /** The cells a player stands in after walking there, with the exact height of the feet. */
        final Map<BlockPos, Double> seen = new HashMap<>();
        private final Set<BlockPos> outside = new HashSet<>();

        Walk(ServerLevel level, List<BoundingBox> pieces) {
            this.level = level;
            final BoundingBox all = BoundingBox.encapsulatingBoxes(pieces).orElseThrow();
            minX = all.minX() - 2;
            minZ = all.minZ() - 2;
            maxX = all.maxX() + 2;
            maxZ = all.maxZ() + 2;
            minY = all.minY() - 3;
        }

        private boolean free(AABB body) {
            return !level.getBlockCollisions(null, body).iterator().hasNext();
        }

        private static AABB body(BlockPos cell, double feet) {
            return new AABB(-0.3, 0, -0.3, 0.3, 1.8, 0.3).deflate(0.001).move(cell.getX() + 0.5, feet, cell.getZ() + 0.5);
        }

        /** Start from every open spot on the ground round the chamber. */
        void from(int ground) {
            final Deque<BlockPos> queue = new ArrayDeque<>();
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    final BlockPos cell = new BlockPos(x, ground + 1, z);
                    if ((x == minX || x == maxX || z == minZ || z == maxZ) && free(body(cell, ground + 1)) && !free(body(cell, ground + 0.9))) {
                        seen.put(cell, ground + 1.0);
                        outside.add(cell);
                        queue.add(cell);
                    }
                }
            }
            while (!queue.isEmpty()) {
                final BlockPos cell = queue.remove();
                for (final Map.Entry<BlockPos, Double> next : next(cell, seen.get(cell), STEP).entrySet()) {
                    if (near(next.getKey()) && seen.putIfAbsent(next.getKey(), next.getValue()) == null) {
                        queue.add(next.getKey());
                    }
                }
            }
        }

        /** Whether a cell is in the part of the island this walk looks at. */
        private boolean near(BlockPos cell) {
            return cell.getX() >= minX && cell.getX() <= maxX && cell.getZ() >= minZ && cell.getZ() <= maxZ;
        }

        private Map<BlockPos, Double> next(BlockPos cell, double feet, double most) {
            final Map<BlockPos, Double> next = new HashMap<>();
            for (final Direction way : Direction.Plane.HORIZONTAL) {
                AABB body = body(cell, feet);
                for (int i = 0; i < 10 && body != null; i++) {
                    body = move(body, way, most);
                }
                if (body != null) {
                    next.put(BlockPos.containing(body.getCenter().x, body.minY + 0.01, body.getCenter().z), body.minY);
                }
            }
            final BlockState here = level.getBlockState(cell);
            if ((here.is(BlockTags.CLIMBABLE) || !here.getFluidState().isEmpty()) && free(body(cell, feet + 1))) {
                next.put(cell.above(), feet + 1); // up a ladder, a vine or a waterfall
            }
            return next;
        }

        /** A tenth of a block on, up a step of at most {@code most} if there is one, and down as far as it goes. */
        private AABB move(AABB body, Direction way, double most) {
            final AABB on = body.move(way.getStepX() * 0.1, 0, way.getStepZ() * 0.1);
            double rise = 0;
            while (!(free(body.move(0, rise, 0)) && free(on.move(0, rise, 0)))) {
                rise += 1 / 16.0;
                if (rise > most) {
                    return null;
                }
            }
            AABB at = on.move(0, rise, 0);
            while (at.minY > minY && free(at.move(0, -1 / 16.0, 0))) {
                at = at.move(0, -1 / 16.0, 0);
            }
            return at.minY > minY ? at : null; // never off the island
        }

        /**
         * The cells from where even jumping doesn't lead back to the open air. A cell from where you can walk on past the
         * edge isn't one: that is a cave of the island itself with a hole in its roof, and its way out can be further on.
         */
        Set<BlockPos> trapped() {
            final Set<BlockPos> home = new HashSet<>(outside);
            final Map<BlockPos, List<BlockPos>> back = new HashMap<>();
            final Map<BlockPos, Double> jumped = new HashMap<>(seen); // and where only a jump leads, like the rim of a basin
            final Deque<BlockPos> from = new ArrayDeque<>(seen.keySet());
            while (!from.isEmpty()) {
                final BlockPos cell = from.remove();
                next(cell, jumped.get(cell), JUMP).forEach((to, feet) -> {
                    if (!near(to)) {
                        home.add(cell);
                        return;
                    }
                    back.computeIfAbsent(to, k -> new ArrayList<>()).add(cell);
                    if (jumped.putIfAbsent(to, feet) == null) {
                        from.add(to);
                    }
                });
            }
            final Deque<BlockPos> queue = new ArrayDeque<>(home);
            while (!queue.isEmpty()) {
                for (final BlockPos cell : back.getOrDefault(queue.remove(), List.of())) {
                    if (home.add(cell)) {
                        queue.add(cell);
                    }
                }
            }
            final Set<BlockPos> trapped = new HashSet<>(seen.keySet());
            trapped.removeAll(home);
            return trapped;
        }
    }

    /** The two waterfalls of the rotunda are stored as they run. If that is right, nothing changes and nothing gets wet. */
    private static void theWaterInATrialChamberStaysPut(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<BlockPos, BlockState> before = new HashMap<>();
        BlockPos corner = farAway(helper, 2);
        for (final String name : List.of("hall_rotunda", "hall_rotunda_small")) {
            final StructureTemplate piece = level.getStructureManager().get(Ids.mod("trial_chamber/" + name)).orElseThrow();
            final BlockPos far = corner.offset(piece.getSize());
            stayAwake(level, corner, far, true); // water doesn't flow in a chunk that nobody is near
            BlockPos.betweenClosed(corner.offset(-1, -1, -1), far).forEach(p -> level.setBlock(p, Blocks.TUFF.defaultBlockState(), Block.UPDATE_CLIENTS));
            piece.placeInWorld(level, corner, corner, new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE),
                    level.getRandom(), Block.UPDATE_CLIENTS);
            int springs = 0;
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, -1, -1), far)) {
                final BlockState there = level.getBlockState(p);
                before.put(p.immutable(), there);
                if (!there.getFluidState().isEmpty()) {
                    level.scheduleTick(p.immutable(), there.getFluidState().getType(), 1);
                    springs += there.getFluidState().isSource() ? 1 : 0;
                }
            }
            helper.assertTrue(springs == 2, name + " should have two springs, but has " + springs);
            corner = corner.offset(0, 0, 40);
        }
        helper.runAfterDelay(100, () -> {
            final Set<String> changed = new TreeSet<>();
            before.forEach((p, was) -> {
                final BlockState now = level.getBlockState(p);
                if (now != was && !(now.getFluidState().isEmpty() && was.getFluidState().isEmpty())) {
                    changed.add(p.toShortString() + " was " + was + " and is " + now);
                }
            });
            final boolean awake = before.keySet().stream().allMatch(level::shouldTickBlocksAt);
            before.keySet().forEach(p -> stayAwake(level, p, p, false));
            helper.assertTrue(awake, "the test needs its water to flow");
            helper.assertTrue(changed.isEmpty(), changed.size() + " cells of water changed: " + changed.stream().limit(4).toList());
            helper.succeed();
        });
    }

    /** The other tests take a new place for every find there is, so these have a row of places of their own beyond them. */
    private static BlockPos farAway(GameTestHelper helper, int n) {
        return WorldRules.farAway(helper, n).offset(0, 0, 4000);
    }

    private static void stayAwake(ServerLevel level, BlockPos from, BlockPos to, boolean awake) {
        for (int x = from.getX() - 16 >> 4; x <= to.getX() + 16 >> 4; x++) {
            for (int z = from.getZ() - 16 >> 4; z <= to.getZ() + 16 >> 4; z++) {
                level.setChunkForced(x, z, awake);
            }
        }
    }
}
