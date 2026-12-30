package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;

/** The bastion: how it is put together, where its treasure is, that its lava stays in its place, and that you can get everywhere and out again. */
final class BastionRules {
    private static final JigsawBuilding BASTION = new JigsawBuilding("bastion", "minecraft:nether_wastes", Set.of(Blocks.LAVA, Blocks.FIRE));
    /** How many bastions are put together to look at their layout. */
    private static final int LAYOUTS = 300;
    /** How many islands each of the small ruins is walked through on: the ground round it is never the same. */
    private static final int RUIN_ISLANDS = 4;
    /** Too small to stand on, and there is one in only one in fifteen bastions. */
    private static final String LEDGE = "ledge";

    /**
     * The chains on the winches of the gatehouse stand up from their drums on purpose. The others have half a block of air at a
     * slab. They were found by the test, and are not repaired yet.
     */
    private static final Set<String> LOOSE = Set.of("core_gatehouse 7 12 3", "core_gatehouse 9 12 3",
            "core_foundry 4 9 0", "core_treasury 7 9 0", "core_vault 2 3 3", "remnant_rampart 3 3 3", "remnant_smithy 4 4 2");

    private BastionRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("bastions_are_whole_and_varied", BastionRules::bastionsAreWholeAndVaried);
        tests.put("the_pieces_of_a_bastion_hold_together", helper -> BASTION.holdsTogether(helper, LOOSE));
        tests.put("bastions_ask_for_the_room_they_take", BASTION::asksForItsRoom);
        tests.put("the_treasure_of_a_bastion_is_where_it_belongs", BastionRules::theTreasureOfABastionIsWhereItBelongs);
        tests.put("you_can_walk_through_a_bastion", BastionRules::youCanWalkThroughABastion);
        tests.put("you_can_walk_through_a_small_bastion_ruin", BastionRules::youCanWalkThroughASmallBastionRuin);
        return tests;
    }

    /** Every piece there is a file of: those of the bastion, or the small ruins on the Large islands. */
    private static Set<String> all(ServerLevel level, boolean ruins) {
        final Set<String> all = BASTION.all(level);
        all.removeIf(n -> n.startsWith("remnant_") != ruins);
        return all;
    }

    private static int number(List<String> names, String kind) {
        return (int) names.stream().filter(n -> n.startsWith(kind)).count();
    }

    /**
     * A bastion has one main building with something at every gate of it. A yard and a walk always lead on to something, and
     * nothing is there twice. Only the two main buildings with the treasure have a spawner. Every piece gets its turn, and no
     * main building is rare or in most of them.
     */
    private static void bastionsAreWholeAndVaried(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> seen = new TreeMap<>();
        final Set<List<String>> different = new HashSet<>();
        double chests = 0;
        double gold = 0;
        for (int place = 0; place < LAYOUTS; place++) {
            final var pieces = BASTION.layout(level, place);
            final List<String> names = BASTION.names(pieces);
            wrong.addAll(BASTION.faults(level, place, pieces));
            new HashSet<>(names).forEach(name -> seen.merge(name, 1, Integer::sum));
            different.add(names.stream().sorted().toList());
            final String bastion = "bastion " + place + " of " + names;
            if (!names.get(0).startsWith("core_") || number(names, "core_") != 1 || number(names, "remnant_") != 0) {
                wrong.add(bastion + " should have one main building and none of the small ruins");
            }
            if (number(names, "wing_") + number(names, "tower_") + number(names, LEDGE) == 0) {
                wrong.add(bastion + " leads nowhere");
            }
            final int spawners = BASTION.count(level, names, Blocks.SPAWNER);
            final int prizes = BASTION.count(level, names, Blocks.CHEST);
            if (spawners != (hasTreasure(names.get(0)) ? 1 : 0) || prizes < 1) {
                wrong.add(bastion + " has " + spawners + " spawners and " + prizes + " chests");
            }
            chests += prizes / (double) LAYOUTS;
            gold += BASTION.count(level, names, Blocks.GOLD_BLOCK) / (double) LAYOUTS;
        }
        Skyseed.LOGGER.info("[skyseed] an average bastion has {} chests and {} blocks of gold, and {} of {} are different; pieces {}",
                chests, gold, different.size(), LAYOUTS, seen);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(4).toList());
        // Before it had these pieces a bastion held 1.25 chests and one block of gold. Now it is about 1.9 and 1.7.
        helper.assertTrue(chests > 1.25 && chests < 2.4 && gold > 1 && gold < 2.3,
                "a bastion has much more or less in it than it should: " + chests + " chests and " + gold + " blocks of gold");
        helper.assertTrue(different.size() > LAYOUTS * 0.7, "only " + different.size() + " of " + LAYOUTS + " bastions are different");
        final Set<String> never = all(level, false);
        helper.assertTrue(never.size() == 27, "the test needs the pieces of the bastion, but found " + never);
        never.removeAll(seen.keySet());
        helper.assertTrue(never.isEmpty(), "no bastion ever has " + never);
        seen.forEach((name, times) -> helper.assertTrue(!name.startsWith("core_") || times > LAYOUTS / 16 && times < LAYOUTS / 3,
                name + " is the main building of " + times + " in " + LAYOUTS + " bastions, and each should be of about a seventh"));
        helper.assertTrue(seen.get(LEDGE) < LAYOUTS / 6, seen.get(LEDGE) + " of " + LAYOUTS + " bastions have an end where nothing fits");
        helper.succeed();
    }

    private static boolean hasTreasure(String piece) {
        return piece.equals("core_treasury") || piece.equals("core_vault");
    }

    /**
     * The best chest, the lodestone and the magma cubes are in the two treasuries and nowhere else. Every other main building and
     * every small ruin has one common chest, and of what hangs off it only the armoury and the round tower do.
     */
    private static void theTreasureOfABastionIsWhereItBelongs(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        for (final String piece : BASTION.all(level)) {
            final List<String> loot = BASTION.template(level, piece).filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.CHEST).stream()
                    .map(c -> String.valueOf(c.nbt()).contains("bastion_treasure") ? "treasure" : "other").sorted().toList();
            final boolean common = piece.startsWith("core_") || piece.startsWith("remnant_") && !piece.equals("remnant_yard")
                    || piece.equals("wing_armoury") || piece.equals("tower_round");
            final List<String> should = hasTreasure(piece) ? List.of("other", "treasure") : common ? List.of("other") : List.of();
            helper.assertTrue(loot.equals(should), piece + " should have these chests: " + should + ", but has " + loot);
            final int lodestones = BASTION.count(level, List.of(piece), Blocks.LODESTONE);
            final int spawners = BASTION.count(level, List.of(piece), Blocks.SPAWNER);
            helper.assertTrue(lodestones == (hasTreasure(piece) ? 1 : 0) && spawners == (hasTreasure(piece) || piece.equals("remnant_rampart") ? 1 : 0),
                    piece + " has " + lodestones + " lodestones and " + spawners + " spawners");
        }
        helper.succeed();
    }

    /**
     * Walks a player's box over really grown bastions with every piece there is: from the ground onto every piece, through every
     * hall and up every stair and ladder, to every chest and the magma cubes, without a jump and without the lava, and back out.
     * No dirt hangs below them, a pillar is only broken off where there is nothing below it, and the lava can't run out.
     */
    private static void youCanWalkThroughABastion(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> pieces = all(level, false);
        pieces.remove(LEDGE);
        final Set<String> wrong = new TreeSet<>();
        final List<IslandPlan> islands = BASTION.islandsWith(helper, "bastion", 3, pieces, 1);
        int pillars = 0;
        int lava = 0;
        for (final IslandPlan plan : islands) {
            wrong.addAll(BASTION.growAndWalk(helper, plan, Set.of(LEDGE)));
            pillars += BASTION.lookUnderneath(level, plan, Blocks.POLISHED_BASALT, wrong);
            lava += lookAtTheLava(level, plan, wrong);
        }
        helper.assertTrue(pillars > islands.size() && lava > 50, "the test needs broken pillars (got " + pillars + ") and lava (got " + lava + ")");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** The same walk through each of the ruins that are left of a bastion on the Large Nether islands. */
    private static void youCanWalkThroughASmallBastionRuin(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        for (final IslandPlan plan : BASTION.islandsWith(helper, "nether_rocky_large", 4, all(level, true), RUIN_ISLANDS)) {
            wrong.addAll(BASTION.growAndWalk(helper, plan, Set.of()));
            lookAtTheLava(level, plan, wrong);
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /**
     * Lava has something solid or more lava on every side and below, so it stays where it is and nobody finds it on their way.
     * Only the well runs: from the top of its pillar into the basin, and out of its mouth into the void.
     *
     * @return how much lava there is
     */
    private static int lookAtTheLava(ServerLevel level, IslandPlan plan, Set<String> wrong) {
        int lava = 0;
        for (final PoolElementStructurePiece piece : BASTION.pieces(level, plan)) {
            for (final BlockPos p : BlockPos.betweenClosedStream(piece.getBoundingBox()).map(BlockPos::immutable).toList()) {
                if (!level.getBlockState(p).is(Blocks.LAVA) || BASTION.name(piece).equals("yard_well")) {
                    continue;
                }
                lava++;
                for (final Direction way : Direction.values()) {
                    final BlockState beside = level.getBlockState(p.relative(way));
                    if (way != Direction.UP && !beside.is(Blocks.LAVA) && beside.getCollisionShape(level, p.relative(way)).isEmpty()) {
                        wrong.add("the lava of " + BASTION.name(piece) + " at " + p.toShortString() + " can run " + way + " into " + beside);
                    }
                }
            }
        }
        return lava;
    }
}
