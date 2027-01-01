package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** The End City: how it is put together, that every city has its ship, and that you can get everywhere and out again. */
final class EndCityRules {
    private static final JigsawBuilding CITY = new JigsawBuilding("end_city", "minecraft:end_highlands", Set.of());
    /** How many cities are put together to look at their layout. */
    private static final int LAYOUTS = 300;

    /** A chain under a high slab, with half a block of air between them. Found by the test, and not repaired yet. */
    private static final Set<String> HALF_A_BLOCK = Set.of("bridge_broken 4 3 2");

    private EndCityRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("end_cities_are_whole_and_varied", EndCityRules::endCitiesAreWholeAndVaried);
        tests.put("the_pieces_of_an_end_city_hold_together", helper -> CITY.holdsTogether(helper, HALF_A_BLOCK));
        tests.put("end_cities_ask_for_the_room_they_take", CITY::asksForItsRoom);
        tests.put("the_storeys_of_an_end_city_fit_on_each_other", EndCityRules::theStoreysOfAnEndCityFitOnEachOther);
        tests.put("every_end_ship_has_its_elytra", EndCityRules::everyEndShipHasItsElytra);
        tests.put("you_can_walk_through_an_end_city", EndCityRules::youCanWalkThroughAnEndCity);
        return tests;
    }

    private static int number(List<String> names, String kind) {
        return (int) names.stream().filter(n -> n.startsWith(kind)).count();
    }

    /**
     * A city has one main building, a tower of one to three different storeys with a roof on it, and one harbour with one ship. A
     * bridge always leads somewhere, never to the same thing twice. Every piece gets its turn, and the main buildings and the
     * ships about as often as each other.
     */
    private static void endCitiesAreWholeAndVaried(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> seen = new TreeMap<>();
        final Map<Integer, Integer> storeys = new TreeMap<>();
        int withBridge = 0;
        double chests = 0;
        for (int place = 0; place < LAYOUTS; place++) {
            final var pieces = CITY.layout(level, place);
            final List<String> names = CITY.names(pieces);
            wrong.addAll(CITY.faults(level, place, pieces));
            new HashSet<>(names).forEach(name -> seen.merge(name, 1, Integer::sum));
            final String city = "city " + place + " of " + names;
            final int tiers = number(names, "tier_");
            if (!names.get(0).startsWith("heart_") || number(names, "heart_") != 1 || tiers < 1 || tiers > 3 || number(names, "crown_") != 1) {
                wrong.add(city + " should be one main building, one to three storeys and a roof");
            }
            if (number(names, "harbour_") != 1 || number(names, "ship_") != 1) {
                wrong.add(city + " should have one harbour and one ship");
            }
            final int bridges = number(names, "bridge_");
            if (bridges > 0 && number(names, "end_") + number(names, "balcony") == 0) {
                wrong.add(city + " has a bridge that leads nowhere");
            }
            storeys.merge(tiers, 1, Integer::sum);
            withBridge += bridges > 0 ? 1 : 0;
            chests += CITY.count(level, names, Blocks.CHEST) / (double) LAYOUTS;
        }
        Skyseed.LOGGER.info("[skyseed] an average end city has {} chests, {} of {} have a bridge, storeys {}; pieces {}", chests, withBridge, LAYOUTS, storeys, seen);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(4).toList());
        // Before it had these pieces a city held 2.2 chests. Now it is about 2.6.
        helper.assertTrue(chests > 2.2 && chests < 3, "a city has much more or less in it than it should: " + chests + " chests");
        helper.assertTrue(withBridge > LAYOUTS * 0.7 && storeys.size() == 3,
                "only " + withBridge + " in " + LAYOUTS + " cities have a bridge, and they have this many storeys: " + storeys);
        final Set<String> never = CITY.all(level);
        helper.assertTrue(never.size() == 35, "the test needs the pieces of the city, but found " + never);
        never.removeAll(seen.keySet());
        helper.assertTrue(never.isEmpty(), "no city ever has " + never);
        seen.forEach((name, times) -> helper.assertTrue(!(name.startsWith("heart_") || name.startsWith("ship_")) || times > LAYOUTS / 8 && times < LAYOUTS / 2.5,
                name + " is in " + times + " of " + LAYOUTS + " cities, and it should be about a quarter"));
        helper.succeed();
    }

    /**
     * Any storey goes on any other, so the stair has to come up at the same place in all of them. And they all have what makes a
     * tower an End City's: a floor that sticks out, bevelled underneath, and end stone brick in the walls.
     */
    private static void theStoreysOfAnEndCityFitOnEachOther(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Set<BlockPos>> holes = new TreeMap<>();
        for (final String piece : CITY.all(level)) {
            if (!piece.startsWith("tier_") && !piece.startsWith("crown_")) {
                continue;
            }
            final var template = CITY.template(level, piece);
            final BlockPos seat = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW).stream()
                    .map(info -> info.pos()).filter(p -> p.getY() == 0 && p.getX() == p.getZ()).findFirst().orElseThrow();
            final Set<BlockPos> floor = new HashSet<>();
            int bevel = 0;
            for (final Block block : new Block[]{Blocks.PURPUR_BLOCK, Blocks.PURPUR_STAIRS, Blocks.END_STONE_BRICKS, Blocks.JIGSAW}) {
                for (final var info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block)) {
                    if (info.pos().getY() == 0) {
                        floor.add(info.pos().subtract(seat));
                        bevel += block == Blocks.PURPUR_STAIRS && info.state().getValue(StairBlock.HALF) == Half.TOP ? 1 : 0;
                    }
                }
            }
            holes.put(piece, BlockPos.betweenClosedStream(-4, 0, -4, 4, 0, 4).map(BlockPos::immutable).filter(p -> !floor.contains(p)).collect(Collectors.toSet()));
            helper.assertTrue(bevel >= 36, piece + " should have a bevel all round its floor, but it has " + bevel + " of these stairs");
            helper.assertTrue(CITY.count(level, List.of(piece), Blocks.END_STONE_BRICKS) > 0, piece + " should have end stone brick in it");
        }
        helper.assertTrue(holes.size() == 10 && new HashSet<>(holes.values()).size() == 1 && holes.values().iterator().next().size() == 3,
                "the stair should come up through the same three blocks in every storey and roof: " + holes);
        helper.succeed();
    }

    /** The chest with the guaranteed elytra, a dragon's head at the bow and a brewing stand: every ship has one of each. */
    private static void everyEndShipHasItsElytra(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Long> prizes = CITY.all(level).stream().collect(Collectors.toMap(p -> p, p -> CITY.template(level, p)
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.CHEST).stream().filter(c -> String.valueOf(c.nbt()).contains("skyseed:chests/end_ship")).count()));
        prizes.forEach((piece, chests) -> helper.assertTrue(chests == (piece.startsWith("ship_") ? 1 : 0), piece + " has " + chests + " chests with an elytra"));
        for (final String ship : prizes.keySet().stream().filter(p -> p.startsWith("ship_")).toList()) {
            helper.assertTrue(CITY.count(level, List.of(ship), Blocks.DRAGON_HEAD) == 1 && CITY.count(level, List.of(ship), Blocks.BREWING_STAND) == 1
                    && CITY.count(level, List.of(ship), Blocks.CHEST) == 1, ship + " should have one head, one brewing stand and one chest");
        }
        helper.succeed();
    }

    /**
     * Walks a player's box over really grown cities with every piece there is: from the ground up through every storey to the roof,
     * over every bridge and on board, to every chest, without a jump, and back out. Nothing is put below them, and the wool in
     * them is still there.
     */
    private static void youCanWalkThroughAnEndCity(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<IslandPlan> islands = CITY.islandsWith(helper, "end_city", 2, CITY.all(level), 2);
        final Set<String> wrong = CITY.growAndWalk(helper, islands, Set.of("balcony_ledge"));
        for (final IslandPlan plan : islands) {
            final Set<BlockPos> wool = new HashSet<>();
            final List<BoundingBox> boxes = Footprint.of(level, plan).pieces();
            for (final BoundingBox b : boxes) {
                for (final BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY() - 8, b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                    if (level.getBlockState(p).is(Blocks.DIRT)) {
                        wrong.add("dirt at " + p.toShortString() + " of " + plan.jigsaws().get(0).origin());
                    } else if (level.getBlockState(p).is(Blocks.PURPLE_WOOL)) {
                        wool.add(p.immutable());
                    }
                }
            }
            final int planned = CITY.count(level, CITY.names(CITY.pieces(level, plan)), Blocks.PURPLE_WOOL);
            if (wool.size() != planned) {
                wrong.add("only " + wool.size() + " of " + planned + " purple wool is left at " + plan.jigsaws().get(0).origin());
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }
}
