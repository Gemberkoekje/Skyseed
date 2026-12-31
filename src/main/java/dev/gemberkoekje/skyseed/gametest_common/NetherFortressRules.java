package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** The Nether Fortress: how it is put together, how it stands on its island, and that you can get everywhere and out again. */
final class NetherFortressRules {
    private static final JigsawBuilding FORTRESS = new JigsawBuilding("nether_fortress", "minecraft:nether_wastes", Set.of(Blocks.LAVA, Blocks.FIRE));
    /** How many fortresses are put together to look at their layout. */
    private static final int LAYOUTS = 300;
    /** How many islands each of the rooms on the Large islands is walked through on: the ground round it is never the same. */
    private static final int ROOM_ISLANDS = 4;
    /** The end with the Wither Skeletons, and the connector it hangs on. */
    private static final String GUARD_ROOM = "end_guardroom";
    private static final BlockPos GUARD_ROOM_DOCK = new BlockPos(0, 8, 4);
    /** A Wither Skeleton comes in the Nether where the light of blocks is this or less, and there are 44 places for it. */
    private static final int DARK = 7;
    private static final int DARK_PLACES = 40;

    private NetherFortressRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("nether_fortresses_are_whole_and_varied", NetherFortressRules::netherFortressesAreWholeAndVaried);
        tests.put("the_pieces_of_a_nether_fortress_hold_together", helper -> FORTRESS.holdsTogether(helper, Set.of()));
        tests.put("nether_fortresses_ask_for_the_room_they_take", FORTRESS::asksForItsRoom);
        tests.put("you_can_walk_through_a_nether_fortress", NetherFortressRules::youCanWalkThroughANetherFortress);
        tests.put("you_can_walk_through_a_blaze_room", NetherFortressRules::youCanWalkThroughABlazeRoom);
        tests.put("wither_skeletons_come_in_the_guard_room_and_stay_there", NetherFortressRules::witherSkeletonsComeInTheGuardRoomAndStayThere);
        return tests;
    }

    /** Every piece there is a file of: the main buildings, the bridges and the ends, or the rooms on the Large islands. */
    private static Set<String> all(ServerLevel level, boolean rooms) {
        final Set<String> all = FORTRESS.all(level);
        all.removeIf(n -> n.startsWith("blaze_") != rooms);
        return all;
    }

    /**
     * A fortress has one main building with one blaze spawner, a bridge out of every gate of it, something at the end of every
     * bridge and never the same thing twice, a chest, and room for it all on its island's patch. Only the guard room has a second
     * spawner. Every piece gets its turn, every main building about as often as the others, and the guard room one time in four.
     */
    private static void netherFortressesAreWholeAndVaried(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> seen = new TreeMap<>();
        double chests = 0;
        double wart = 0;
        for (int place = 0; place < LAYOUTS; place++) {
            final var pieces = FORTRESS.layout(level, place);
            final List<String> names = FORTRESS.names(pieces);
            wrong.addAll(FORTRESS.faults(level, place, pieces));
            new HashSet<>(names).forEach(name -> seen.merge(name, 1, Integer::sum));
            final String fortress = "fortress " + place + " of " + names;
            final int spans = (int) names.stream().filter(n -> n.startsWith("span_")).count();
            final int ends = (int) names.stream().filter(n -> n.startsWith("end")).count();
            if (!names.get(0).startsWith("keep") || spans + ends != names.size() - 1) {
                wrong.add(fortress + " should be one main building, bridges and ends");
            }
            final int gates = FORTRESS.count(level, names.subList(0, 1), Blocks.JIGSAW) - 1; // and one that sets it on its island
            if (spans < gates || ends < gates) {
                wrong.add(fortress + " has a gate without a whole bridge");
            }
            final int spawners = FORTRESS.count(level, names, Blocks.SPAWNER);
            final int prizes = FORTRESS.count(level, names, Blocks.CHEST);
            if (spawners != (names.contains(GUARD_ROOM) ? 2 : 1) || prizes < 1) {
                wrong.add(fortress + " has " + spawners + " spawners and " + prizes + " chests");
            }
            chests += prizes / (double) LAYOUTS;
            wart += FORTRESS.count(level, names, Blocks.NETHER_WART) / (double) LAYOUTS;
        }
        Skyseed.LOGGER.info("[skyseed] an average nether fortress has {} chests and {} nether wart; pieces {}", chests, wart, seen);
        // Before it had these pieces a fortress held 1.7 chests and 5.4 wart. Now it is about 2.3 and 7.
        helper.assertTrue(chests > 1.7 && chests < 2.7 && wart > 5.4 && wart < 8.5,
                "a fortress has much more or less in it than it should: " + chests + " chests and " + wart + " nether wart");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(4).toList());
        final Set<String> never = all(level, false);
        helper.assertTrue(never.size() >= 20, "the test needs the pieces of the fortress, but found " + never);
        never.removeAll(seen.keySet());
        helper.assertTrue(never.isEmpty(), "no fortress ever has " + never);
        seen.forEach((name, times) -> helper.assertTrue(!name.startsWith("keep") || times > LAYOUTS / 7 && times < LAYOUTS / 2.5,
                name + " is the main building of " + times + " in " + LAYOUTS + " fortresses, and each should be of about a quarter"));
        final int guarded = seen.get(GUARD_ROOM);
        helper.assertTrue(guarded > LAYOUTS / 7 && guarded < LAYOUTS / 2.5,
                guarded + " of " + LAYOUTS + " fortresses have a guard room, and it should be about a quarter");
        for (final String room : all(level, true)) {
            helper.assertTrue(FORTRESS.count(level, List.of(room), Blocks.SPAWNER) == 1 && FORTRESS.count(level, List.of(room), Blocks.CHEST) == 1,
                    room + " should have one spawner and one chest");
        }
        helper.succeed();
    }

    /**
     * Walks a player's box over really grown fortresses with every piece there is: from the ground onto every piece, to the
     * blaze and to every chest, without a jump and without the lava, and back out. No dirt hangs below them, and a pillar is
     * only broken off where there is nothing below it.
     */
    private static void youCanWalkThroughANetherFortress(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final List<IslandPlan> islands = FORTRESS.islandsWith(helper, "nether_fortress", 0, all(level, false), 1);
        int pillars = 0;
        for (final IslandPlan plan : islands) {
            wrong.addAll(FORTRESS.growAndWalk(helper, plan, Set.of()));
            pillars += FORTRESS.lookUnderneath(level, plan, Blocks.NETHER_BRICKS, wrong);
        }
        helper.assertTrue(pillars > islands.size() * 4, "the test needs broken pillars (got " + pillars + ")");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** The same walk through each of the rooms that are left of a fortress on the Large Nether islands. */
    private static void youCanWalkThroughABlazeRoom(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        FORTRESS.islandsWith(helper, "nether_rocky_large", 1, all(helper.getLevel(), true), ROOM_ISLANDS)
                .forEach(plan -> wrong.addAll(FORTRESS.growAndWalk(helper, plan, Set.of())));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /**
     * The spawner of the guard room has dark places enough for its Wither Skeletons, behind every kind of bridge, since the lamps of
     * the piece before it shine in through the gate. And none of them fits through that gate, however it jumps.
     */
    private static void witherSkeletonsComeInTheGuardRoomAndStayThere(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> bridges = all(level, false);
        bridges.removeIf(n -> !n.startsWith("span_"));
        final Set<String> wrong = new TreeSet<>();
        final Map<String, String> found = new TreeMap<>();
        for (final IslandPlan plan : FORTRESS.islandsWith(helper, "nether_fortress", 5, bridges, 1, NetherFortressRules::beforeTheGuardRoom)) {
            WorldRules.grow(helper, level, plan);
            final var pieces = FORTRESS.pieces(level, plan);
            final String bridge = beforeTheGuardRoom(pieces).toString();
            final BoundingBox room = pieces.stream().filter(p -> FORTRESS.name(p).equals(GUARD_ROOM)).findFirst().orElseThrow().getBoundingBox();
            final BlockPos spawner = BlockPos.betweenClosedStream(room).filter(p -> level.getBlockState(p).is(Blocks.SPAWNER))
                    .map(BlockPos::immutable).findFirst().orElseThrow();
            final var cage = level.getBlockEntity(spawner);
            if (cage == null || !cage.saveWithoutMetadata(level.registryAccess()).toString().contains("minecraft:wither_skeleton")) {
                wrong.add("the spawner behind " + bridge + " is not for Wither Skeletons");
            }
            final Map<BlockPos, Integer> light = LargeBuildingRules.light(level, room.inflatedBy(15));
            int dark = 0;
            int brightest = 0;
            final Walk walk = new Walk(level, List.of(room), EntityType.WITHER_SKELETON);
            walk.from(spawner.getY() - 2, cell -> away(spawner, cell) <= 3);
            for (final BlockPos p : walk.seen.keySet()) {
                dark += light.getOrDefault(p, 0) <= DARK ? 1 : 0;
                brightest = Math.max(brightest, light.getOrDefault(p, 0));
                if (away(spawner, p) > 3) {
                    wrong.add("a Wither Skeleton gets to " + p.subtract(spawner).toShortString() + " from the spawner, behind " + bridge);
                }
            }
            if (dark < DARK_PLACES) {
                wrong.add("only " + dark + " of " + walk.seen.size() + " places are dark enough for Wither Skeletons behind " + bridge);
            }
            found.put(bridge, dark + " of " + walk.seen.size() + " places dark, light " + brightest);
        }
        Skyseed.LOGGER.info("[skyseed] the guard room behind each bridge: {}", found);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** The bridge that ends at the guard room, if there is one. */
    private static Set<String> beforeTheGuardRoom(List<PoolElementStructurePiece> pieces) {
        return pieces.stream().filter(p -> FORTRESS.name(p).equals(GUARD_ROOM))
                .map(p -> FORTRESS.behind(pieces, p, GUARD_ROOM_DOCK, Direction.WEST)).collect(Collectors.toCollection(TreeSet::new));
    }

    private static int away(BlockPos from, BlockPos to) {
        return Math.max(Math.abs(from.getX() - to.getX()), Math.abs(from.getZ() - to.getZ()));
    }
}
