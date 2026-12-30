package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** The Nether Fortress: how it is put together, how it stands on its island, and that you can get everywhere and out again. */
final class NetherFortressRules {
    private static final JigsawBuilding FORTRESS = new JigsawBuilding("nether_fortress", "minecraft:nether_wastes", Set.of(Blocks.LAVA, Blocks.FIRE));
    /** How many fortresses are put together to look at their layout. */
    private static final int LAYOUTS = 300;
    /** How many islands each of the rooms on the Large islands is walked through on: the ground round it is never the same. */
    private static final int ROOM_ISLANDS = 4;

    private NetherFortressRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("nether_fortresses_are_whole_and_varied", NetherFortressRules::netherFortressesAreWholeAndVaried);
        tests.put("nether_fortresses_ask_for_the_room_they_take", FORTRESS::asksForItsRoom);
        tests.put("you_can_walk_through_a_nether_fortress", NetherFortressRules::youCanWalkThroughANetherFortress);
        tests.put("you_can_walk_through_a_blaze_room", NetherFortressRules::youCanWalkThroughABlazeRoom);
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
     * bridge and never the same thing twice, a chest, and room for it all on its island's patch. Every piece gets its turn,
     * and every main building about as often as the others.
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
            if (spawners != 1 || prizes < 1) {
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
            for (final BoundingBox b : Footprint.of(level, plan).pieces()) {
                for (final BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY() - 8, b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                    final BlockState there = level.getBlockState(p);
                    if (there.is(Blocks.DIRT)) {
                        wrong.add("dirt at " + p.toShortString() + " of " + plan.jigsaws().get(0).origin());
                    }
                    if (there.getBlock() instanceof WallBlock && level.getBlockState(p.below()).isAir()
                            && level.getBlockState(p.above()).is(Blocks.NETHER_BRICKS)) {
                        final BlockPos tip = p.immutable();
                        pillars++;
                        if (Stream.iterate(1, d -> d <= 12, d -> d + 1).anyMatch(d -> !level.getBlockState(tip.below(d)).isAir())) {
                            wrong.add("a broken pillar with ground below it at " + tip.toShortString() + " of " + plan.jigsaws().get(0).origin());
                        }
                    }
                }
            }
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
}
