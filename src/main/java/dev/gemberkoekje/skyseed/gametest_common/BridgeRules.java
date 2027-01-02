package dev.gemberkoekje.skyseed.gametest_common;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.entity.IslandSeedEntity;
import dev.gemberkoekje.skyseed.registry.ModEntities;
import dev.gemberkoekje.skyseed.worldgen.BridgeRoute;
import dev.gemberkoekje.skyseed.worldgen.Course;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandClearance;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** The bridge islands. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
public final class BridgeRules {
    private static final List<Integer> ANGLES = List.of(0, 31, 45, 90, 137, 180, 222, 270, 300, 359);

    private BridgeRules() {}

    /** Whichever way one looks: it goes there, as far as it says, and one can walk all of it without falling off or climbing. */
    public static void aBridgeRunsTheWayOneLooks(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        for (final String size : List.of("small", "large")) {
            final int length = theme(helper, size).bridge().orElseThrow().length();
            final int rest = theme(helper, size).bridge().orElseThrow().rest();
            for (int n = 0; n < 4 * ANGLES.size(); n++) {
                final int angle = ANGLES.get(n % ANGLES.size());
                final BlockPos center = WorldRules.farAway(helper, 70);
                final IslandPlan plan = plan(helper, size, "minecraft:plains", center, angle, n * 7919L, Course.WHOLE);
                final Map<BlockPos, BlockState> blocks = blocks(plan);
                final Map<Long, Integer> tops = new HashMap<>();
                plan.ground().surface().forEach(top -> tops.put(BlockPos.asLong(top.getX(), 0, top.getZ()), top.getY()));
                final String name = size + " " + n + " at " + angle;
                final double east = -Math.sin(Math.toRadians(angle));
                final double south = Math.cos(Math.toRadians(angle));
                int before = center.getY();
                for (int along = 0; along < length - 1; along++) {
                    final BlockPos column = BlockPos.containing(center.getX() + 0.5 + east * along, 0, center.getZ() + 0.5 + south * along);
                    final Integer top = tops.get(BlockPos.asLong(column.getX(), 0, column.getZ()));
                    if (top == null) {
                        wrong.add(name + " has a hole after " + along);
                        break;
                    }
                    if (Math.abs(top - before) > 1) {
                        wrong.add(name + " has a step of " + (top - before) + " after " + along);
                    }
                    for (int up = 1; up <= 2; up++) {
                        final BlockPos head = column.atY(top + up);
                        if (blocks.containsKey(head) && !blocks.get(head).getCollisionShape(helper.getLevel(), head).isEmpty()) {
                            wrong.add(name + " is blocked after " + along);
                        }
                    }
                    before = top;
                }
                for (final BlockPos top : plan.ground().surface()) {
                    final int x = top.getX() - center.getX();
                    final int z = top.getZ() - center.getZ();
                    final double along = x * east + z * south;
                    if (along < -3.5 || along > length || Math.abs(z * east - x * south) > 4) {
                        wrong.add(name + " has land where it shouldn't, at " + x + ", " + z);
                    }
                }
                final long lanterns = plan.blocks().stream().filter(block -> block.state().is(Blocks.LANTERN)).count();
                if (lanterns != length / rest) {
                    wrong.add(name + " has " + lanterns + " lanterns instead of " + length / rest);
                }
            }
        }
        done(helper, wrong);
    }

    /** Sand over a desert, and no snow where it is warm. */
    public static void aBridgeIsMadeOfTheLandBelow(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        final BlockPos center = WorldRules.farAway(helper, 70);
        final Map<String, List<Object>> made = Map.of("minecraft:plains", List.of(Blocks.GRASS_BLOCK, Blocks.OAK_FENCE, false),
                "minecraft:desert", List.of(Blocks.SAND, Blocks.OAK_FENCE, false), "minecraft:badlands", List.of(Blocks.RED_SAND, Blocks.OAK_FENCE, false),
                "minecraft:snowy_plains", List.of(Blocks.GRASS_BLOCK, Blocks.SPRUCE_FENCE, true));
        made.forEach((biome, parts) -> {
            final IslandPlan plan = plan(helper, "large", biome, center, 31, 7, Course.WHOLE);
            final Map<BlockPos, BlockState> blocks = blocks(plan);
            final Set<String> tops = plan.ground().surface().stream().map(top -> Lookup.blockId(blocks.get(top).getBlock())).collect(Collectors.toSet());
            if (!tops.equals(Set.of(Lookup.blockId((Block) parts.get(0))))) {
                wrong.add(biome + " has " + tops + " on top");
            }
            if (plan.blocks().stream().noneMatch(block -> block.state().is((Block) parts.get(1)))) {
                wrong.add(biome + " has another fence than " + parts.get(1));
            }
            if (plan.snow() > 0 != (boolean) parts.get(2) || !plan.snowFree().isEmpty()) {
                wrong.add(biome + " has snow " + plan.snow());
            }
        });
        done(helper, wrong);
    }

    /** It ends where another island begins, and a throw with a wall right in front of it gives the seed back. */
    public static void aBridgeStopsAtAnIsland(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos start = WorldRules.farAway(helper, 71);
        for (final int angle : List.of(270, 300)) { // to the east, and a bit north of that
            final BlockPos from = start.offset(0, 0, angle);
            wall(level, from.offset(30, 0, 0), 8, 45);
            final BridgeRoute route = route(helper, "small", from, angle).orElseThrow();
            final double wall = 29 / -Math.sin(Math.toRadians(angle));
            helper.assertTrue(route.start().equals(from), "it should start where the seed landed, not at " + route.start().subtract(from));
            helper.assertTrue(Math.abs(route.course().length() - wall) <= 3, "the wall is after " + wall + " blocks, and the bridge is " + route.course().length() + " long");
            final IslandPlan plan = plan(helper, "small", "minecraft:plains", from, angle, 1, route.course().length());
            final double end = plan.ground().surface().stream().mapToInt(top -> top.getX() - from.getX()).max().orElseThrow();
            helper.assertTrue(end >= 27 && end <= 32, "it should end at the wall, but it ends after " + end);
        }
        final BlockPos shut = start.offset(0, 0, -200);
        for (int x = 4; x < 60; x += 6) {
            wall(level, shut.offset(x, 0, 0), 8, 6);
        }
        helper.assertTrue(route(helper, "small", shut, 270).isEmpty(), "a bridge of 4 blocks isn't worth a seed");
        helper.succeed();
    }

    /** Land right in front of the seed is no reason to give it back, also if it lies higher or lower. One can walk on to it, all the way. */
    public static void aBridgeGoesToLandHoweverNear(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        int place = 0;
        for (final int angle : List.of(270, 300, 315)) { // to the east, and up to halfway north of that
            for (final int gap : List.of(2, 5, 7, 20)) {
                for (final int higher : List.of(-2, 0, 1, 3, 7)) {
                    final BlockPos from = WorldRules.farAway(helper, 76).offset(0, 0, 90 * place++);
                    island(level, from.offset(gap + 1, higher, 0), 9);
                    final String name = "land " + higher + " higher after " + gap + " blocks at " + angle;
                    final Optional<BridgeRoute> route = route(helper, "small", from, angle);
                    final boolean reachable = Math.abs(higher) <= gap / 2 + 1;
                    if (route.isEmpty() || !reachable && route.get().course().climb() == 0) {
                        if (reachable) {
                            wrong.add(name + " gives the seed back");
                        }
                        continue; // too steep: it ends against the side of it, if it is long enough
                    }
                    final Course course = route.get().course();
                    final Map<BlockPos, BlockState> blocks = blocks(plan(helper, "small", "minecraft:plains", from, course));
                    blocks.forEach((pos, state) -> {
                        if (level.getBlockState(pos).canBeReplaced()) {
                            level.setBlock(pos, state, 2 | 16);
                        }
                    });
                    walk(level, from, course, higher, name, wrong);
                }
            }
        }
        done(helper, wrong);
    }

    /** From where the seed landed until on the land, along the middle of the path. */
    private static void walk(ServerLevel level, BlockPos from, Course course, int higher, String name, Set<String> wrong) {
        int height = from.getY();
        for (int along = 1; along <= course.length() + 2; along++) {
            final BlockPos column = new BlockPos((int) Math.round(from.getX() - Math.sin(Math.toRadians(course.angle())) * along), 0,
                    (int) Math.round(from.getZ() + Math.cos(Math.toRadians(course.angle())) * along));
            final int before = height;
            final var next = List.of(0, 1, -1).stream().filter(up -> isGround(level, column.atY(before + up))).findFirst();
            if (next.isEmpty()) {
                wrong.add(name + ": no way on after " + along + " of " + course.length() + " blocks, climbing " + course.climb());
                return;
            }
            height += next.get();
        }
        if (height != from.getY() + higher) {
            wrong.add(name + " ends " + (height - from.getY()) + " higher");
        }
    }

    private static boolean isGround(ServerLevel level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                && level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty();
    }

    /** A round island that is smaller farther down. Its edge is at {@code edge}, for somebody who comes from the west. */
    private static void island(ServerLevel level, BlockPos edge, int radius) {
        final BlockPos middle = edge.offset(radius, 0, 0);
        for (int down = 0; down < radius; down++) {
            final int wide = radius - down;
            for (int x = -wide; x <= wide; x++) {
                for (int z = -wide - 30; z <= wide + 30; z++) { // long, so that one meets it at every angle
                    if (x * x <= wide * wide) {
                        level.setBlock(middle.offset(x, -down, z), Blocks.STONE.defaultBlockState(), 2 | 16);
                    }
                }
            }
        }
    }

    /** Whoever throws it at the ground of their own island gets a bridge that starts at the edge, level with that ground. */
    public static void aBridgeStartsAtTheEdge(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos home = WorldRules.farAway(helper, 72);
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                for (int y = -3; y <= 0; y++) {
                    level.setBlock(home.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(home.offset(11, 2, 0), Blocks.OAK_LEAVES.defaultBlockState(), 2); // a branch over the edge is no reason for a gap
        final BridgeRoute east = route(helper, "small", home.above(), 270).orElseThrow();
        helper.assertTrue(east.start().equals(home.offset(11, 0, 0)), "it should start at the edge, but it starts at " + east.start().subtract(home));
        helper.assertTrue(east.course().length() == 50, "nothing is in the way, but it is only " + east.course().length() + " long");
        helper.succeed();
    }

    /** The way one looked is saved with an island that is still growing, and with a seed in the air. */
    public static void aBridgeSurvivesACrash(GameTestHelper helper) {
        final BlockPos center = WorldRules.farAway(helper, 70);
        final DebugForce force = DebugForce.NONE.withCourse(new Course(222f, 41));
        final var saved = DebugForce.CODEC.codec().encodeStart(JsonOps.INSTANCE, force).getOrThrow();
        final DebugForce back = DebugForce.CODEC.codec().parse(JsonOps.INSTANCE, saved).getOrThrow();
        helper.assertTrue(back.equals(force), "saved " + force + ", and got " + back);
        final IslandPlan one = plan(helper, "small", "minecraft:plains", center, 222, 5, 41);
        final IslandPlan two = plan(helper, "small", "minecraft:plains", center, 222, 5, 41);
        helper.assertTrue(one.blocks().equals(two.blocks()), "the same bridge came out another way");
        helper.assertTrue(DebugForce.CODEC.codec().parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow().course().equals(Course.NONE),
                "an island from before there were bridges can't be read any more");
        helper.succeed();
    }

    /** A real throw, until the last block of the path is there. */
    public static void aThrownBridgeGrows(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos at = WorldRules.farAway(helper, 73);
        final IslandSeedEntity seed = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
        seed.setTheme(Id.of("skyseed:bridge_small"));
        seed.setHeading(-90f); // as the game says it for somebody who looks east
        seed.setPos(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);
        seed.setNoGravity(true);
        for (int tick = 0; tick < 100 && !seed.isRemoved(); tick++) { // nobody is near, so it doesn't tick by itself
            seed.tickCount++;
            seed.tick();
        }
        helper.succeedWhen(() -> {
            for (final int along : List.of(0, 25, 48)) {
                helper.assertTrue(List.of(-1, 0, 1).stream().anyMatch(up -> !level.getBlockState(at.offset(along, up, 0)).isAir()),
                        "there is no bridge yet after " + along + " blocks");
            }
        });
    }

    private static void wall(ServerLevel level, BlockPos middle, int height, int width) {
        for (int z = -width; z <= width; z++) {
            for (int y = -height; y <= height; y++) {
                level.setBlock(middle.offset(0, y, z), Blocks.STONE.defaultBlockState(), 2);
            }
        }
    }

    private static Optional<BridgeRoute> route(GameTestHelper helper, String size, BlockPos landed, int angle) {
        return BridgeRoute.find(helper.getLevel(), theme(helper, size).bridge().orElseThrow(), landed, angle, new IslandClearance(helper.getLevel(), null));
    }

    private static IslandPlan plan(GameTestHelper helper, String size, String biome, BlockPos center, Course course) {
        return IslandGenerator.planIsland(helper.getLevel(), center, theme(helper, size), Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of(biome)),
                RandomSource.create(center.asLong()), DebugForce.NONE.withCourse(course));
    }

    private static IslandPlan plan(GameTestHelper helper, String size, String biome, BlockPos center, int angle, long seed, int length) {
        return IslandGenerator.planIsland(helper.getLevel(), center, theme(helper, size), Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of(biome)),
                RandomSource.create(seed), DebugForce.NONE.withCourse(new Course(angle, length)));
    }

    private static IslandTheme theme(GameTestHelper helper, String size) {
        return Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:bridge_" + size));
    }

    private static Map<BlockPos, BlockState> blocks(IslandPlan plan) {
        return plan.blocks().stream().collect(Collectors.toMap(IslandPlan.BlockPlacement::pos, IslandPlan.BlockPlacement::state));
    }

    private static void done(GameTestHelper helper, Set<String> wrong) {
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }
}
