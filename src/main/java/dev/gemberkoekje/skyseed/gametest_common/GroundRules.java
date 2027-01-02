package dev.gemberkoekje.skyseed.gametest_common;

import com.mojang.serialization.JsonOps;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.Groundwork;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.IntStream;

/** The ground a building stands on. */
public final class GroundRules {
    /** Islands with a building, steep ones and flat ones: the theme, and the building if it is a rare one. */
    private static final List<List<String>> HOSTS = List.of(List.of("huge_rocky", "citadel/keep"), List.of("rocky_large", "mine_head/adit"),
            List.of("rocky_large", "cairn/shrine"), List.of("frozen_large", "igloo/igloo"), List.of("meadow_large", "farmstead/plot"),
            List.of("forest", "graveyard/plot"), List.of("stable", ""), List.of("jungle_temple", ""));
    private static final int ISLANDS = 4;
    /** From how much of an island you must be able to walk up to its building, in percent. The rest is its steep rim. */
    /** How much less the ground goes down in front of an entrance, at most this part of what it does on the other sides. */
    private static final double GENTLER = 0.8;
    private static final int WALK_UP = 90;

    private GroundRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("the_ground_fits_the_building", GroundRules::theGroundFitsTheBuilding);
        tests.put("a_building_knows_its_front", GroundRules::aBuildingKnowsItsFront);
        tests.put("the_way_in_is_gentle", GroundRules::theWayInIsGentle);
        tests.put("a_broken_bridge_starts_at_the_rim", GroundRules::aBrokenBridgeStartsAtTheRim);
        return tests;
    }

    /**
     * The ground is level and solid under a building and right beside it, and you can walk up to it. It used to be a circle with
     * rings around it: now its edge is somewhere else on every side.
     */
    public static void theGroundFitsTheBuilding(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Set<Integer> edges = new TreeSet<>();
        for (final List<String> host : HOSTS) {
            final IslandTheme theme = withoutOpenings(Themes.resolve(level.registryAccess(), Id.of("skyseed:" + host.get(0))));
            for (int n = 0; n < ISLANDS; n++) {
                final IslandPlan plan = plan(level, WorldRules.farAway(helper, 14).offset(400 * n, 0, 0), theme, n, force(theme, host.get(1)));
                final String name = host.get(0) + " " + host.get(1) + " " + n;
                if (plan.jigsaws().isEmpty()) {
                    wrong.add(name + " has no building");
                    continue;
                }
                check(level, plan, name, wrong, edges);
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong with the ground: " + wrong.stream().limit(6).toList());
        helper.assertTrue(edges.containsAll(Set.of(1, 2, 3)), "the level ground ends equally far from every building: " + edges);
        helper.succeed();
    }

    /** The door or the gate of a building is on the side that its theme says, whichever way it is turned. */
    public static void aBuildingKnowsItsFront(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<Direction> sides = new HashSet<>();
        for (final List<String> host : List.of(List.of("stable", ""), List.of("outpost", ""), List.of("forest", "graveyard/plot"), List.of("poultry", ""))) {
            final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + host.get(0)));
            final JigsawConfig building = host.get(1).isEmpty() ? theme.jigsaw().orElseThrow()
                    : theme.rareStructures().get(force(theme, host.get(1)).rareIndex()).jigsaw();
            for (int n = 0; n < 6; n++) {
                // Which way it is turned follows from the chunk, and the ground isn't needed.
                final BlockPos origin = WorldRules.farAway(helper, 16).offset(48 * n, 0, 0);
                final IslandPlan.JigsawSite site = plan(level, origin, theme, n, force(theme, host.get(1))).jigsaws().get(0).at(origin);
                final Groundwork.Front front = Groundwork.Front.of(level, site, building.front()).orElseThrow();
                Jigsaw.assembleCapped(level, Lookup.templatePool(level.registryAccess(), site.pool()), site.target(), site.depth(), origin,
                        "", 0, null, level.getSeed(), site.layout()).place(level, false);
                final BoundingBox box = front.box();
                final List<BlockPos> doors = BlockPos.betweenClosedStream(box.minX(), origin.getY() - 1, box.minZ(), box.maxX(), origin.getY() + 2, box.maxZ())
                        .filter(p -> level.getBlockState(p).getBlock() instanceof FenceGateBlock || level.getBlockState(p).getBlock() == Blocks.DARK_OAK_DOOR)
                        .map(BlockPos::immutable).toList();
                helper.assertTrue(!doors.isEmpty(), host + " should have a door or a gate");
                final BlockPos middle = box.getCenter();
                final double out = doors.stream().mapToInt(p -> (p.getX() - middle.getX()) * front.side().getStepX()
                        + (p.getZ() - middle.getZ()) * front.side().getStepZ()).average().orElse(0);
                helper.assertTrue(out > 0, host + " turned " + front.side() + " has its door on another side: " + out);
                sides.add(front.side());
                BlockPos.betweenClosedStream(box).forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
            }
        }
        helper.assertTrue(sides.size() >= 3, "the test needs buildings that are turned every way, not only " + sides);
        helper.succeed();
    }

    /** In front of the entrance the ground goes down more slowly than on the other sides. */
    public static void theWayInIsGentle(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme theme = withoutOpenings(Themes.resolve(level.registryAccess(), Id.of("skyseed:huge_rocky")));
        final List<Integer> inFront = new ArrayList<>();
        final List<Integer> elsewhere = new ArrayList<>();
        // A hill can be steeper on one side than on the other, so go on until it is clear.
        for (int n = 0; n < 12 || n < 60 && average(inFront) > GENTLER * average(elsewhere); n++) {
            final IslandPlan plan = plan(level, WorldRules.farAway(helper, 17).offset(400 * n, 0, 0), theme, n, force(theme, "citadel/keep"));
            final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
            final Groundwork.Front front = Groundwork.Front.of(level, site, theme.rareStructures()
                    .get(force(theme, "citadel/keep").rareIndex()).jigsaw().front()).orElseThrow();
            final Map<BlockPos, Integer> tops = tops(level, plan);
            final BlockPos middle = front.box().getCenter().atY(0);
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                final int edge = side.getAxis() == Direction.Axis.X ? front.box().getXSpan() / 2 : front.box().getZSpan() / 2;
                for (int out = 4; out <= 8; out++) {
                    final Integer top = tops.get(middle.relative(side, edge + out));
                    if (top != null) { // past the rim there is nothing
                        (side == front.side() ? inFront : elsewhere).add(tops.get(site.origin().atY(0)) - top);
                    }
                }
            }
        }
        Skyseed.LOGGER.info("[skyseed] four to eight blocks from a citadel the ground is {} lower in front, and {} elsewhere ({} islands)",
                average(inFront), average(elsewhere), inFront.size() / 5);
        helper.assertTrue(average(inFront) > 0 && average(inFront) <= GENTLER * average(elsewhere), "the ground is " + average(inFront)
                + " lower in front of a citadel and " + average(elsewhere) + " on the other sides");
        helper.succeed();
    }

    private static double average(List<Integer> numbers) {
        return numbers.stream().mapToInt(n -> n).average().orElse(0);
    }

    /** Every building there is: where its entrance is at the rim, and only there, a few planks of a bridge are left. */
    public static void aBrokenBridgeStartsAtTheRim(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, int[]> count = new TreeMap<>();
        final Set<String> wrong = new TreeSet<>();
        int islands = 0;
        for (final var key : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME).keySet()) {
            final Id id = Id.of(key.toString());
            final IslandTheme theme = Themes.resolve(level.registryAccess(), id);
            if (!theme.baseValidIn("minecraft:overworld") || id.path().startsWith("gametest")) {
                continue;
            }
            for (int rare = theme.jigsaw().isPresent() ? -1 : 0; rare < theme.rareStructures().size(); rare++) {
                final JigsawConfig building = rare < 0 ? theme.jigsaw().get() : theme.rareStructures().get(rare).jigsaw();
                for (int n = 0; n < 2; n++) {
                    // Each in a place of its own, because that decides whether there is a bridge.
                    final IslandPlan plan = plan(level, WorldRules.farAway(helper, 18).offset(64 * (islands++ % 40), 0, 0), theme, n,
                            rare < 0 ? new DebugForce(DebugForce.NO_BUILDING, false) : DebugForce.rare(rare));
                    if (plan.jigsaws().isEmpty() || building.reach() > 0 || building.stiltHeight() > 0 || plan.twinTheme().isPresent()) {
                        continue;
                    }
                    final Map<BlockPos, BlockState> blocks = new HashMap<>();
                    plan.blocks().forEach(b -> blocks.put(b.pos(), b.state()));
                    final Optional<Groundwork.Front> there = Groundwork.Front.of(level, plan.jigsaws().get(0), building.front());
                    if (there.isEmpty()) {
                        continue; // a building of a mod that isn't here
                    }
                    // On a huge island a small building has company, and each of those can have a bridge.
                    final List<Groundwork.Front> fronts = plan.jigsaws().stream().flatMap(site -> Groundwork.Front.of(level, site,
                            site == plan.jigsaws().get(0) ? building.front() : theme.rareStructures().stream().map(RareStructure::jigsaw)
                                    .filter(one -> one.pool().equals(site.pool())).findFirst().orElseThrow().front()).stream()).toList();
                    final List<BlockPos> planks = blocks.keySet().stream().filter(p -> blocks.get(p).is(Blocks.OAK_SLAB)).toList();
                    final int[] those = count.computeIfAbsent(id.path().startsWith("huge") ? "huge" : id.path().endsWith("_large") ? "large" : "small", k -> new int[2]);
                    those[0] += planks.isEmpty() ? 0 : 1;
                    those[1]++;
                    for (final BlockPos p : planks) {
                        final List<Integer> away = fronts.stream().map(front -> (p.getX() - front.at().getX()) * front.side().getStepX()
                                + (p.getZ() - front.at().getZ()) * front.side().getStepZ()).toList();
                        final BlockState above = blocks.getOrDefault(p.above(), Blocks.AIR.defaultBlockState());
                        // The crown of a tree that stands beside it may hang over it.
                        if (away.stream().noneMatch(out -> out >= 1 && out <= 12) || blocks.containsKey(p.below()) || !above.isAir() && !above.is(BlockTags.LEAVES)) {
                            wrong.add(building.pool().path() + " on " + id.path() + ": a plank " + away + " blocks from the entrance, between "
                                    + blocks.get(p.below()) + " and " + above);
                        }
                    }
                }
            }
        }
        count.forEach((size, n) -> Skyseed.LOGGER.info("[skyseed] broken bridges on {} islands: {} of {}", size, n[0], n[1]));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " bridges are wrong: " + wrong.stream().limit(6).toList());
        helper.assertTrue(count.values().stream().mapToInt(n -> n[0]).sum() > 0, "no bridge came at all");
        helper.succeed();
    }

    private static DebugForce force(IslandTheme theme, String building) {
        return building.isEmpty() ? new DebugForce(DebugForce.NO_BUILDING, false) : DebugForce.rare(IntStream.range(0, theme.rareStructures().size())
                .filter(i -> theme.rareStructures().get(i).jigsaw().pool().path().equals(building)).findFirst().orElseThrow());
    }

    private static IslandPlan plan(ServerLevel level, BlockPos center, IslandTheme theme, int dice, DebugForce force) {
        return IslandGenerator.planIsland(level, center, theme, Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains")),
                RandomSource.create(dice), force);
    }

    /** How high the ground is in every column of an island, before its building comes. */
    private static Map<BlockPos, Integer> tops(ServerLevel level, IslandPlan plan) {
        final Map<BlockPos, Integer> tops = new HashMap<>();
        for (final IslandPlan.BlockPlacement placed : plan.blocks()) {
            if (!plan.scatterPositions().contains(placed.pos()) && placed.state().isCollisionShapeFullBlock(level, placed.pos())) {
                tops.merge(placed.pos().atY(0), placed.pos().getY(), Math::max);
            }
        }
        return tops;
    }

    private static void check(ServerLevel level, IslandPlan plan, String name, Set<String> wrong, Set<Integer> edges) {
        final Map<BlockPos, Integer> tops = tops(level, plan);
        final Set<BlockPos> blocks = new HashSet<>();
        plan.blocks().forEach(placed -> blocks.add(placed.pos()));
        final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
        final int floor = tops.get(site.origin().atY(0));
        final Set<BlockPos> building = new HashSet<>();
        for (final BoundingBox box : Footprint.of(level, site).pieces()) {
            BlockPos.betweenClosed(box.minX(), 0, box.minZ(), box.maxX(), 0, box.maxZ()).forEach(p -> building.add(p.immutable()));
        }
        building.retainAll(tops.keySet());
        final Deque<BlockPos> next = new ArrayDeque<>(building);
        final Set<BlockPos> walkUp = new HashSet<>(building);
        for (final BlockPos column : building) {
            if (tops.get(column) != floor) {
                wrong.add(name + ": the ground under the building isn't level");
            }
            if (!IntStream.range(1, 3).allMatch(down -> blocks.contains(column.atY(floor - down)))) {
                wrong.add(name + ": there is a gap under the building");
            }
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                int away = 1;
                while (tops.getOrDefault(column.relative(side, away), Integer.MIN_VALUE) == floor) {
                    away++;
                }
                if (!building.contains(column.relative(side)) && tops.containsKey(column.relative(side, away))) {
                    edges.add(away - 1);
                    if (away == 1) {
                        wrong.add(name + ": the ground beside the building isn't level");
                    }
                }
            }
        }
        while (!next.isEmpty()) {
            final BlockPos at = next.remove();
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                final BlockPos from = at.relative(side);
                if (tops.containsKey(from) && tops.get(at) - tops.get(from) <= 1 && walkUp.add(from)) {
                    next.add(from);
                }
            }
        }
        final int share = 100 * walkUp.size() / tops.size();
        if (share < WALK_UP) {
            wrong.add(name + ": you can walk up to the building from " + share + "% of the island only");
        }
    }

    /**
     * {@code theme} without what may open its ground: caves, water and lava. Where a cave comes out depends on the place in the
     * world as well as on the dice, and every test run is somewhere else.
     */
    private static IslandTheme withoutOpenings(IslandTheme theme) {
        final var json = IslandTheme.CODEC.encodeStart(JsonOps.INSTANCE, theme).getOrThrow().getAsJsonObject();
        List.of("caves", "pond", "lava").forEach(json::remove);
        return IslandTheme.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }
}
