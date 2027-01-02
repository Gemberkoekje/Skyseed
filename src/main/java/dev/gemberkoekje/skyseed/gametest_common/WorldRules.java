package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.IslandClearance;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandGrowth;
import dev.gemberkoekje.skyseed.worldgen.IslandPlacement;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.MissingContent;
import dev.gemberkoekje.skyseed.worldgen.SkyseedVoidChunkGenerator;
import dev.gemberkoekje.skyseed.worldgen.TwinPlacer;
import dev.gemberkoekje.skyseed.worldgen.structure.PathSurfacer;
import dev.gemberkoekje.skyseed.worldgen.structure.Traps;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.npc.villager.Villager;
*///?} else {
import net.minecraft.world.entity.npc.Villager;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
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
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

/**
 * Tests of what an island may do to the world around it, and of rules that hold for every theme and structure. Written
 * once for both Minecraft versions: {@code gametest/WorldRulesTests} starts them on 1.21.1, {@code gametest_26_1_2}
 * registers {@link #TESTS}.
 *
 * <p>Everything big grows high up and far from the other tests ({@link #farAway}).
 */
public final class WorldRules {
    /** Every test by its name. */
    public static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();
    static {
        TESTS.put("the_tests_have_fixed_places", TestPlaces::theTestsHaveFixedPlaces);
        TESTS.put("a_village_leaves_its_neighbours_alone", WorldRules::aVillageLeavesItsNeighboursAlone);
        TESTS.put("an_island_grows_around_what_it_touches", WorldRules::anIslandGrowsAroundWhatItTouches);
        TESTS.put("a_growing_island_keeps_its_place", WorldRules::aGrowingIslandKeepsItsPlace);
        TESTS.put("islands_stay_off_claimed_land", WorldRules::islandsStayOffClaimedLand);
        TESTS.put("a_portal_twin_goes_around_a_build", WorldRules::aPortalTwinGoesAroundABuild);
        TESTS.put("no_seed_throwing_in_adventure_mode", WorldRules::noSeedThrowingInAdventureMode);
        TESTS.put("mushrooms_grow_where_they_can_stay", WorldRules::mushroomsGrowWhereTheyCanStay);
        TESTS.put("fillers_fit_the_lots_they_fill", WorldRules::fillersFitTheLotsTheyFill);
        TESTS.put("loot_tables_in_structures_exist", WorldRules::lootTablesInStructuresExist);
        TESTS.put("snow_stays_on_stair_roofs", WorldRules::snowStaysOnStairRoofs);
        TESTS.put("a_big_mob_gets_room_to_stand", WorldRules::aBigMobGetsRoomToStand);
        TESTS.put("no_mob_starts_in_the_wall_beside_it", WorldRules::noMobStartsInTheWallBesideIt);
        TESTS.put("a_villager_comes_back_from_behind_the_green", WorldRules::aVillagerComesBackFromBehindTheGreen);
        TESTS.put("plants_can_stay_where_they_grow", WorldRules::plantsCanStayWhereTheyGrow);
        TESTS.put("a_building_leaves_no_loose_plants", WorldRules::aBuildingLeavesNoLoosePlants);
        TESTS.put("the_jungle_temple_guards_its_chests", WorldRules::theJungleTempleGuardsItsChests);
        TESTS.put("the_mansion_stairs_need_no_jump", WorldRules::theMansionStairsNeedNoJump);
        TESTS.put("the_way_to_the_outpost_ladder_is_free", WorldRules::theWayToTheOutpostLadderIsFree);
        TESTS.put("the_essence_farm_keeps_its_water", WorldRules::theEssenceFarmKeepsItsWater);
        TESTS.put("the_empty_world_stays_empty", WorldRules::theEmptyWorldStaysEmpty);
        TESTS.put("no_mod_builds_in_the_empty_world", WorldRules::noModBuildsInTheEmptyWorld);
        TESTS.put("the_nether_keeps_its_lava_sea", WorldRules::theNetherKeepsItsLavaSea);
        TESTS.put("every_guide_page_loads_and_unlocks", GuideRules::everyGuidePageLoadsAndUnlocks);
        TESTS.put("every_hidden_recipe_says_how_to_get_it", GuideRules::everyHiddenRecipeSaysHowToGetIt);
        TESTS.put("every_ladder_makes_a_ladder_seed", GuideRules::everyLadderMakesALadderSeed);
        TESTS.put("every_flower_makes_a_meadow_seed", GuideRules::everyFlowerMakesAMeadowSeed);
        TESTS.put("every_terracotta_and_egg_counts", GuideRules::everyTerracottaAndEggCounts);
        TESTS.put("small_nether_islands_bring_less_danger", SmallIslandRules::smallNetherIslandsBringLessDanger);
        TESTS.put("wild_monsters_need_room", SmallIslandRules::wildMonstersNeedRoom);
        TESTS.put("islands_next_to_each_other_differ", DiceRules::islandsNextToEachOtherDiffer);
        TESTS.put("an_island_from_before_keeps_its_dice", DiceRules::anIslandFromBeforeKeepsItsDice);
        TESTS.put("an_island_from_before_keeps_its_round_ground", DiceRules::anIslandFromBeforeKeepsItsRoundGround);
        TESTS.put("one_island_in_three_has_something_to_find", DiceRules::oneIslandInThreeHasSomethingToFind);
        TESTS.put("water_comes_now_and_then_over_water", DiceRules::waterComesNowAndThenOverWater);
        TESTS.put("a_wild_seed_finds_dry_land_over_water", DiceRules::aWildSeedFindsDryLandOverWater);
        TESTS.put("a_bridge_runs_the_way_one_looks", BridgeRules::aBridgeRunsTheWayOneLooks);
        TESTS.put("a_bridge_is_made_of_the_land_below", BridgeRules::aBridgeIsMadeOfTheLandBelow);
        TESTS.put("a_bridge_stops_at_an_island", BridgeRules::aBridgeStopsAtAnIsland);
        TESTS.put("a_bridge_goes_to_land_however_near", BridgeRules::aBridgeGoesToLandHoweverNear);
        TESTS.put("a_bridge_starts_at_the_edge", BridgeRules::aBridgeStartsAtTheEdge);
        TESTS.put("a_bridge_survives_a_crash", BridgeRules::aBridgeSurvivesACrash);
        TESTS.put("a_thrown_bridge_grows", BridgeRules::aThrownBridgeGrows);
        TESTS.put("the_menu_covers_every_debug_seed", DebugMenuRules::theMenuCoversEveryDebugSeed);
        TESTS.put("the_menu_offers_what_is_there", DebugMenuRules::theMenuOffersWhatIsThere);
        TESTS.put("the_menu_names_everything_apart", DebugMenuRules::theMenuNamesEverythingApart);
        TESTS.put("the_menu_says_what_is_not_normal", DebugMenuRules::theMenuSaysWhatIsNotNormal);
        TESTS.put("the_menu_has_every_shape", DebugMenuRules::theMenuHasEveryShape);
        TESTS.put("the_menu_finds_and_combines", DebugMenuRules::theMenuFindsAndCombines);
        TESTS.put("the_menu_fits_every_window", DebugMenuRules::theMenuFitsEveryWindow);
        TESTS.put("a_debug_seed_only_takes_a_real_choice", DebugMenuRules::aDebugSeedOnlyTakesARealChoice);
        TESTS.put("a_debug_seed_remembers_its_choice", DebugMenuRules::aDebugSeedRemembersItsChoice);
        TESTS.put("an_old_debug_seed_becomes_the_new_one", DebugMenuRules::anOldDebugSeedBecomesTheNewOne);
        TESTS.put("a_debug_seed_grows_what_it_was_told", DebugMenuRules::aDebugSeedGrowsWhatItWasTold);
        TESTS.put("a_debug_seed_breaks_and_hurts_nothing", DebugMenuRules::aDebugSeedBreaksAndHurtsNothing);
        TESTS.put("every_language_has_every_text", SettingRules::everyLanguageHasEveryText);
        TESTS.put("every_setting_has_a_name_and_an_explanation", SettingRules::everySettingHasANameAndAnExplanation);
        TESTS.put("the_small_guide_speaks_every_language", SettingRules::theSmallGuideSpeaksEveryLanguage);
        TESTS.put("rare_buildings_follow_the_setting", SettingRules::rareBuildingsFollowTheSetting);
        TESTS.put("islands_grow_at_the_speed_of_the_setting", SettingRules::islandsGrowAtTheSpeedOfTheSetting);
        TESTS.put("new_players_only_get_the_guide_if_the_setting_says_so", SettingRules::newPlayersOnlyGetTheGuideIfTheSettingSaysSo);
        TESTS.put("a_key_that_changes_a_setting_never_stops_the_game", SettingRules::aKeyThatChangesASettingNeverStopsTheGame);
        TESTS.put("what_is_missing_is_said_once", WorldRules::whatIsMissingIsSaidOnce);
        TESTS.putAll(GrowingRules.tests());
        TESTS.putAll(TotemRules.tests());
        TESTS.putAll(FindRules.tests());
        TESTS.putAll(BuildingMemoryRules.tests());
        TESTS.putAll(ShapeRules.tests());
        TESTS.putAll(LiquidRules.tests());
        TESTS.putAll(SpotRules.tests());
        TESTS.putAll(GroundRules.tests());
        TESTS.putAll(SecondDesignRules.tests());
        TESTS.putAll(TrialChamberRules.tests());
        TESTS.putAll(LargeBuildingRules.tests());
        TESTS.putAll(NetherFortressRules.tests());
        TESTS.putAll(EndCityRules.tests());
        TESTS.putAll(BastionRules.tests());
        TESTS.putAll(WhereRules.tests());
        TESTS.putAll(CaveIslandRules.tests());
        TESTS.putAll(BiomeLookRules.tests());
    }

    private static final Pattern LOOT_TABLE = Pattern.compile("(?:LootTable|loot_table\\w*)\"?:\\s*\"([^\"]+)\"");

    private WorldRules() {}

    public static void aVillageLeavesItsNeighboursAlone(GameTestHelper helper) {
        // A Trade Post's lanes and shops reach up to 48 blocks from its island. They were built without looking, and the
        // passes that finish them worked on that whole square: they put a villager on every red bed in it, dirt under
        // every floating floor, snow on every roof, and took purple wool for a lane marker.
        //
        // The layout depends on the place in the world, and not every layout leaves room for the builds.
        for (int n = 0; n < 10; n++) {
            if (villageBesideBuilds(helper, farAway(helper, 0).offset(0, 0, -200 * n))) {
                helper.succeed();
                return;
            }
        }
        helper.fail("no village in ten had room beside it for a few small builds");
    }

    /** @return false if the village at {@code center} has no lot beyond its island, or no room beside its lots */
    private static boolean villageBesideBuilds(GameTestHelper helper, BlockPos center) {
        final ServerLevel level = helper.getLevel();
        final IslandPlan plan = plan(level, "trade_post", "minecraft:snowy_plains", center);
        final Footprint footprint = Footprint.of(level, plan);
        helper.assertTrue(plan.snow() > 0f, "the test needs a village with snow");

        // Something small on a spot the village needs, away from the island itself.
        final Set<Long> island = new HashSet<>();
        plan.blocks().forEach(bp -> island.add(BlockPos.asLong(bp.pos().getX(), 0, bp.pos().getZ())));
        final BlockPos lot = footprint.room().stream().flatMap(box -> BlockPos.betweenClosedStream(
                        new BlockPos(box.minX(), box.getCenter().getY(), box.minZ()),
                        new BlockPos(box.maxX(), box.getCenter().getY(), box.maxZ())))
                .filter(p -> !island.contains(BlockPos.asLong(p.getX(), 0, p.getZ())))
                .map(BlockPos::immutable).findFirst().orElse(null);
        final List<BlockPos> spots = freeSpots(center, plan, footprint, island);
        if (lot == null || spots.size() < 4) {
            return false;
        }
        level.setBlock(lot, Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS);
        final IslandPlacement.Fit blocked = new IslandClearance(level, null).check(plan);
        helper.assertTrue(!blocked.ok(), "a block in the way of a shop should count, also outside the island");
        helper.assertTrue(BlockPos.containing(blocked.blockedX(), blocked.blockedY(), blocked.blockedZ()).equals(lot),
                "the check should point at the block that is in the way");
        level.setBlock(lot, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);

        // Four small builds within its reach, but outside the lots and lanes.
        final Map<BlockPos, BlockState> neighbours = new LinkedHashMap<>();
        for (final BlockPos spot : spots) {
            neighbours.put(spot, Blocks.OAK_PLANKS.defaultBlockState());
            neighbours.put(spot.north(), Blocks.OAK_PLANKS.defaultBlockState());
            neighbours.put(spot.below(), Blocks.AIR.defaultBlockState());
            neighbours.put(spot.above(2), Blocks.AIR.defaultBlockState());
        }
        final BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        neighbours.put(spots.get(0).above(), bed.setValue(BedBlock.PART, BedPart.FOOT));
        neighbours.put(spots.get(0).north().above(), bed.setValue(BedBlock.PART, BedPart.HEAD));
        neighbours.put(spots.get(1).above(), PathSurfacer.MARKER.defaultBlockState());
        neighbours.put(spots.get(2).above(), Blocks.OAK_FENCE.defaultBlockState());
        neighbours.put(spots.get(2).north().above(), Blocks.OAK_FENCE.defaultBlockState());
        neighbours.put(spots.get(3).above(), Blocks.AIR.defaultBlockState());
        neighbours.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        helper.assertTrue(new IslandClearance(level, null).check(plan).ok(),
                "builds beside the lots and lanes should not stop a village");

        grow(helper, level, plan);

        neighbours.forEach((pos, state) -> helper.assertTrue(level.getBlockState(pos).equals(state),
                "the village changed a build beside it: " + state + " became " + level.getBlockState(pos)));
        final List<Villager> villagers = level.getEntitiesOfClass(Villager.class,
                new AABB(center).inflate(plan.jigsaws().get(0).reach() + 8));
        final Set<GlobalPos> homes = new HashSet<>();
        for (final Villager villager : villagers) {
            final GlobalPos home = villager.getBrain().getMemory(MemoryModuleType.HOME).orElse(null);
            helper.assertTrue(home != null, "a villager has no bed of its own");
            helper.assertTrue(homes.add(home), "two villagers share a bed");
            helper.assertTrue(footprint.contains(home.pos()), "a villager lives in a bed that isn't the village's");
        }
        helper.assertTrue(!villagers.isEmpty(), "the village has no villagers");
        helper.assertTrue(level.getEntitiesOfClass(Villager.class, new AABB(spots.get(0)).inflate(3)).isEmpty(),
                "a villager moved into the bed next door");
        return true;
    }

    /** Up to four places for a build of 5x5 within reach of the village, clear of its island, lots and lanes. */
    private static List<BlockPos> freeSpots(BlockPos center, IslandPlan plan, Footprint footprint, Set<Long> island) {
        final int reach = plan.jigsaws().get(0).reach();
        final int floor = plan.jigsaws().get(0).origin().getY() - 1;
        final List<BlockPos> spots = new ArrayList<>();
        for (int dx = -reach + 2; dx <= reach - 2 && spots.size() < 4; dx += 7) {
            for (int dz = -reach + 2; dz <= reach - 2 && spots.size() < 4; dz += 7) {
                final BlockPos spot = new BlockPos(center.getX() + dx, floor, center.getZ() + dz);
                boolean free = true;
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        free &= !footprint.covers(spot.getX() + x, spot.getZ() + z)
                                && !island.contains(BlockPos.asLong(spot.getX() + x, 0, spot.getZ() + z));
                    }
                }
                if (free) {
                    spots.add(spot);
                }
            }
        }
        return spots;
    }

    public static void anIslandGrowsAroundWhatItTouches(GameTestHelper helper) {
        // Up to eight blocks may be in the way of an island's ground, and those used to be replaced by it.
        final ServerLevel level = helper.getLevel();
        // One forest in twenty has a building, and the floor further down would be in its way.
        final BlockPos center = IntStream.range(0, 10).mapToObj(n -> farAway(helper, 5).offset(0, 0, -200 * n))
                .filter(at -> plan(level, "forest", "minecraft:plains", at).jigsaws().isEmpty()).findFirst().orElseThrow();
        final IslandPlan plan = plan(level, "forest", "minecraft:plains", center);
        final List<BlockPos> terrain = plan.blocks().stream().map(IslandPlan.BlockPlacement::pos)
                .filter(p -> !plan.scatterPositions().contains(p)).toList();
        final Set<BlockPos> build = new HashSet<>();
        for (int n = 0; n < 8; n++) {
            build.add(terrain.get(n * terrain.size() / 8));
        }
        // And a floor right over the island, so that no tree fits. Making room for one used to cut a shaft through it.
        final int top = terrain.stream().mapToInt(BlockPos::getY).max().orElseThrow();
        BlockPos.betweenClosed(new BlockPos(center.getX() - 14, top + 4, center.getZ() - 14),
                new BlockPos(center.getX() + 14, top + 4, center.getZ() + 14)).forEach(p -> build.add(p.immutable()));
        build.forEach(p -> level.setBlock(p, Blocks.STONE_BRICKS.defaultBlockState(), Block.UPDATE_CLIENTS));
        helper.assertTrue(!plan.trees().isEmpty(), "the test needs an island with trees");
        helper.assertTrue(new IslandClearance(level, null).check(plan).ok(), "touching a few blocks should be fine");

        grow(helper, level, plan);

        helper.assertTrue(build.stream().allMatch(p -> level.getBlockState(p).is(Blocks.STONE_BRICKS)),
                "the island replaced blocks that were there before it");
        final long holes = terrain.stream().filter(p -> level.getBlockState(p).isAir()).count();
        helper.assertTrue(holes < terrain.size() / 20, "the island misses " + holes + " of its " + terrain.size() + " blocks");
        helper.succeed();
    }

    public static void aGrowingIslandKeepsItsPlace(GameTestHelper helper) {
        // Shops come last, seconds after the seed. A second seed in that time must not take their spot.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = farAway(helper, 1);
        final IslandPlan plan = plan(level, "hamlet", "minecraft:plains", center);
        helper.assertTrue(new IslandClearance(level, null).check(plan).ok(), "the test needs an empty spot");
        IslandGrowth.enqueue(new GenerationJob(level, plan));
        helper.assertTrue(!new IslandClearance(level, null).check(plan).ok(),
                "a second island may take the place of one that is still growing");
        helper.succeed();
    }

    public static void islandsStayOffClaimedLand(GameTestHelper helper) {
        // Mods that guard land cancel NeoForge's event for placing a block. Stand in for one that claims the east side.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = farAway(helper, 2);
        final IslandPlan plan = plan(level, "forest", "minecraft:plains", center);
        final FakePlayer thrower = FakePlayerFactory.getMinecraft(level);
        final Consumer<BlockEvent.EntityPlaceEvent> claim = event -> {
            if (event.getPos().getX() >> 4 == center.getX() >> 4 && event.getEntity() == thrower
                    && Math.abs(event.getPos().getZ() - center.getZ()) < 64) {
                event.setCanceled(true);
            }
        };
        helper.assertTrue(new IslandClearance(level, thrower).check(plan).ok(), "nothing is claimed yet");
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, BlockEvent.EntityPlaceEvent.class, claim);
        try {
            final IslandClearance clearance = new IslandClearance(level, thrower);
            helper.assertTrue(!clearance.check(plan).ok(), "the island would grow on somebody else's land");
            helper.assertTrue(clearance.metRefusal(), "the thrower should be told that they can't build there");
            helper.assertTrue(new IslandClearance(level, null).check(plan).ok(), "a seed without a thrower can't be asked");
        } finally {
            NeoForge.EVENT_BUS.unregister(claim);
        }
        helper.succeed();
    }

    public static void aPortalTwinGoesAroundABuild(GameTestHelper helper) {
        // With something at the linked spot the twin used to grow straight through it. It goes above or below now, on the
        // same column, or the two portals no longer meet. (In the overworld: the test world's Nether is solid rock.)
        final ServerLevel level = helper.getLevel();
        final var theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:ruined_portal"));
        final BlockPos linked = farAway(helper, 3);
        final TwinPlacer.Twin first = TwinPlacer.findSpot(level, theme, linked, null);
        helper.assertTrue(first != null && first.center().equals(linked),
                "a twin should grow at the linked spot if that is free");

        final List<BlockPos> build = new ArrayList<>();
        for (int y = -18; y <= 18; y += 3) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    build.add(linked.offset(x, y, z));
                }
            }
        }
        build.forEach(pos -> level.setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), Block.UPDATE_CLIENTS));
        final TwinPlacer.Twin twin = TwinPlacer.findSpot(level, theme, linked, null);
        helper.assertTrue(twin != null, "there is room above and below the build");
        helper.assertTrue(twin.center().getX() == linked.getX() && twin.center().getZ() == linked.getZ(),
                "a twin beside the linked column doesn't link");
        grow(helper, level, twin.plan());
        helper.assertTrue(build.stream().allMatch(pos -> level.getBlockState(pos).is(Blocks.STONE_BRICKS)),
                "the twin grew through the build");

        // Nothing free on the whole column: no twin. A claim on all of it stands in for a tower from top to bottom.
        final Consumer<BlockEvent.EntityPlaceEvent> claim = event -> {
            if (Math.abs(event.getPos().getX() - linked.getX()) < 64 && Math.abs(event.getPos().getZ() - linked.getZ()) < 64) {
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, BlockEvent.EntityPlaceEvent.class, claim);
        try {
            helper.assertTrue(TwinPlacer.findSpot(level, theme, linked, FakePlayerFactory.getMinecraft(level)) == null,
                    "a twin should not grow where nothing is free");
        } finally {
            NeoForge.EVENT_BUS.unregister(claim);
        }
        helper.succeed();
    }

    public static void noSeedThrowingInAdventureMode(GameTestHelper helper) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final ItemStack seed = new ItemStack(ModItems.DEFAULT_SEED.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, seed);
        player.getAbilities().mayBuild = false;
        seed.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!player.isUsingItem(), "a player who may not build can still throw a seed");
        player.getAbilities().mayBuild = true;
        seed.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem(), "a player who may build can't throw a seed");
        helper.succeed();
    }

    public static void mushroomsGrowWhereTheyCanStay(GameTestHelper helper) {
        // On grass in daylight a mushroom pops off as soon as something beside it changes.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = farAway(helper, 4);
        final String[][] islands = {{"forest", "taiga"}, {"forest", "dark_forest"}, {"forest", "mushroom_fields"},
                {"forest_large", "taiga"}, {"aquatic_large", "mangrove_swamp"}, {"witch_hut", "swamp"}, {"mushroom", "plains"}};
        for (final String[] island : islands) {
            int mushrooms = 0;
            for (int n = 0; n < 6 || mushrooms == 0 && n < 60; n++) { // only one of the two variants in a taiga has them
                final Map<BlockPos, BlockState> blocks = new HashMap<>();
                plan(level, island[0], "minecraft:" + island[1], center.offset(16 * n, 0, 0)).blocks()
                        .forEach(bp -> blocks.put(bp.pos(), bp.state()));
                for (final Map.Entry<BlockPos, BlockState> e : blocks.entrySet()) {
                    if (e.getValue().getBlock() instanceof MushroomBlock) {
                        mushrooms++;
                        final BlockState soil = blocks.get(e.getKey().below());
                        helper.assertTrue(soil.is(Blocks.PODZOL) || soil.is(Blocks.MYCELIUM),
                                island[0] + " in " + island[1] + " has a mushroom on " + soil + ", where it can't stay");
                    }
                }
            }
            helper.assertTrue(mushrooms > 0, island[0] + " in " + island[1] + " should have mushrooms");
        }
        helper.succeed();
    }

    public static void fillersFitTheLotsTheyFill(GameTestHelper helper) {
        // The room for a village is checked before its surplus shops make way for fillers, so a filler must not need more
        // ground than a shop, and the village must ask for as much height as its tallest filler takes.
        final ServerLevel level = helper.getLevel();
        final var templates = level.getStructureManager();
        int villages = 0;
        for (final var pool : Lookup.elements(Lookup.registry(level.registryAccess(), Registries.TEMPLATE_POOL)).toList()) {
            //? if >=26.1.2 {
            /*final String id = pool.key().identifier().toString();*/
            //?} else {
            final String id = pool.key().location().toString();
            //?}
            if (!id.startsWith("skyseed:") || !id.endsWith("/fillers")) {
                continue;
            }
            villages++;
            final String lots = id.replace("/fillers", "/lots");
            final BlockPos middle = helper.absolutePos(BlockPos.ZERO); // the floor of a village lies one below it
            final int height = Footprint.of(level, new IslandPlan.JigsawSite(Id.of(id.replace("/fillers", "/start")),
                            Id.of("minecraft:bottom"), 4, 5, 0, middle, 48, "shop_", 2, id, Optional.empty(), false, 0, false,
                            Optional.empty(), false, Jigsaw.Layout.ANY)).room().stream()
                    .mapToInt(room -> room.maxY() - middle.below().getY() + 1).min().orElse(0);
            helper.assertTrue(height > 0, "nothing of " + id + " was built");
            for (final String fillers : List.of(id, id + "_void")) {
                for (final var filler : Lookup.templatePool(level.registryAccess(), fillers).value()
                        .getShuffledTemplates(level.getRandom())) {
                    final BoundingBox mine = filler.getBoundingBox(templates, BlockPos.ZERO, Rotation.NONE);
                    for (final var shop : Lookup.templatePool(level.registryAccess(), lots).value()
                            .getShuffledTemplates(level.getRandom())) {
                        final BoundingBox lot = shop.getBoundingBox(templates, BlockPos.ZERO, Rotation.NONE);
                        helper.assertTrue(mine.getXSpan() <= lot.getXSpan() && mine.getZSpan() <= lot.getZSpan()
                                        && mine.getYSpan() <= height,
                                fillers + ": " + filler + " is bigger than " + shop + ", or higher than the " + height + " blocks the village asks for");
                    }
                }
            }
        }
        helper.assertTrue(villages > 0, "no village with fillers was found");
        helper.succeed();
    }

    public static void lootTablesInStructuresExist(GameTestHelper helper) {
        // A chest or suspicious gravel whose loot table doesn't exist is simply empty, without a word in the log.
        final var server = helper.getLevel().getServer();
        final Map<String, String> missing = new TreeMap<>();
        final Set<String> found = new HashSet<>();
        for (final var file : server.getResourceManager().listResources("structure",
                id -> id.getNamespace().equals("skyseed") && id.getPath().endsWith(".nbt")).entrySet()) {
            final Matcher m = LOOT_TABLE.matcher(read(file.getValue()));
            while (m.find()) {
                final String table = m.group(1);
                if (found.add(table) && Lookup.modLoaded(Id.of(table).namespace())
                        && server.reloadableRegistries().getLootTable(
                                ResourceKey.create(Registries.LOOT_TABLE, Ids.parse(table))) == LootTable.EMPTY) {
                    missing.put(table, file.getKey().toString());
                }
            }
        }
        helper.assertTrue(found.contains("minecraft:archaeology/trial_chambers") && found.size() > 10,
                "the search should at least find the Trial Chambers' gravel, but only found " + found);
        helper.assertTrue(missing.isEmpty(), "these loot tables don't exist: " + missing);
        helper.succeed();
    }

    private static String read(Resource file) {
        try (InputStream in = file.open()) {
            return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()).toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void snowStaysOnStairRoofs(GameTestHelper helper) {
        // Each layer of snow made the one before it check whether it may lie there, and on stairs it may not. A low slab
        // gets none: the snow would hang half a block above it.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(3, 6, 3));
        final Block[] roof = {Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_PLANKS};
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 5; z++) {
                level.setBlock(base.offset(x, 0, z), roof[x / 3].defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        PathSurfacer.snowCover(level, base.below(), base.offset(8, 6, 4), 1.0f, level.getRandom());
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 5; z++) {
                final Block under = roof[x / 3];
                helper.assertTrue(level.getBlockState(base.offset(x, 1, z)).is(Blocks.SNOW) == (under != Blocks.SPRUCE_SLAB),
                        "wrong about snow on " + under.getName().getString());
            }
        }
        helper.succeed();
    }

    public static void aBigMobGetsRoomToStand(GameTestHelper helper) {
        // A stairwell one block wide in the middle, a hall further on: a ravager only fits in the hall. On the other side a
        // crawl space two blocks high, where a wither skeleton doesn't fit.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(5, 6, 8));
        final Predicate<BlockPos> hall = p -> p.getX() >= 3 && p.getX() <= 6 && Math.abs(p.getZ()) <= 1;
        for (final BlockPos p : BlockPos.betweenClosed(new BlockPos(-4, 0, -4), new BlockPos(7, 4, 4))) {
            final boolean open = p.getY() > 0 && (hall.test(p) || p.getX() == 0 && p.getZ() == 0
                    || p.getX() == -3 && p.getZ() == 0 && p.getY() <= 2);
            level.setBlock(base.offset(p), (open ? Blocks.AIR : Blocks.STONE).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        final BlockPos ravager = GenerationJob.freeStandSpot(level, EntityType.RAVAGER, base);
        helper.assertTrue(level.noCollision(EntityType.RAVAGER.getSpawnAABB(ravager.getX() + 0.5, ravager.getY(), ravager.getZ() + 0.5)),
                "a ravager would stand in the wall at " + ravager.subtract(base));
        helper.assertTrue(GenerationJob.freeStandSpot(level, EntityType.VILLAGER, base).equals(base.above()),
                "a villager fits in the stairwell and should stay there");
        final BlockPos low = base.offset(-3, 0, 0);
        helper.assertTrue(GenerationJob.freeStandSpot(level, EntityType.VILLAGER, low).equals(low.above()),
                "a villager fits in the crawl space and should stay there");
        helper.assertTrue(GenerationJob.freeStandSpot(level, EntityType.WITHER_SKELETON, low).equals(base.above()),
                "a wither skeleton should go to the stairwell, where it has the height");
        helper.succeed();
    }

    public static void noMobStartsInTheWallBesideIt(GameTestHelper helper) {
        // Behind a building there can be a strip of the island one block wide. A piglin fits in there, a hoglin doesn't.
        final ServerLevel level = helper.getLevel();
        final BlockPos open = helper.absolutePos(new BlockPos(4, 4, 8));
        final BlockPos strip = open.offset(6, 0, 0);
        final List<IslandPlan.BlockPlacement> blocks = new ArrayList<>();
        for (final BlockPos p : BlockPos.betweenClosed(open.offset(-2, 0, -2), strip.offset(2, 3, 2))) {
            final int beside = Math.abs(p.getX() - strip.getX());
            if (p.getY() == open.getY() || beside == 1) {
                blocks.add(new IslandPlan.BlockPlacement(p.immutable(), Blocks.BLACKSTONE.defaultBlockState()));
            }
        }
        final List<IslandPlan.MobSpawn> mobs = List.of(new IslandPlan.MobSpawn(EntityType.HOGLIN, open, false),
                new IslandPlan.MobSpawn(EntityType.HOGLIN, strip, false), new IslandPlan.MobSpawn(EntityType.PIGLIN, strip, false));
        grow(helper, level, new IslandPlan(blocks, List.of(), mobs, List.of(), List.of(), List.of(), RandomSource.create(1L),
                Optional.empty(), List.of(), Set.of(), 0.0f, List.of()));
        final List<Mob> grown = level.getEntitiesOfClass(Mob.class, AABB.encapsulatingFullBlocks(open.offset(-2, 0, -2), strip.offset(2, 4, 2)));
        final long hoglins = grown.stream().filter(mob -> mob.getType() == EntityType.HOGLIN).count();
        final long piglins = grown.stream().filter(mob -> mob.getType() == EntityType.PIGLIN).count();
        final boolean stuck = grown.stream().anyMatch(Mob::isInWall);
        grown.forEach(Mob::discard);
        helper.assertTrue(hoglins == 1 && piglins == 1, "expected a hoglin in the open and a piglin in the strip, got " + hoglins + " and " + piglins);
        helper.assertTrue(!stuck, "a mob starts with its head in a wall");
        helper.succeed();
    }

    public static void aVillagerComesBackFromBehindTheGreen(GameTestHelper helper) {
        // A hamlet's trough can be climbed: onto its post, over the hedge and down behind it. In the desert the hedge was a
        // wall, too high to climb from the other side. With a shop left and right of the green, a villager stayed there all
        // night, locked out of its bed.
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(6, 3, 5)); // the green is 3 wide and 6 deep
        final BlockPos green = corner.offset(1, 1, 2);
        final BlockPos behind = corner.offset(1, 1, 7);
        final Villager walker = Entities.create(EntityType.VILLAGER, level);
        final List<String> styles = new ArrayList<>(List.of("trade_post", "trade_post_desert", "trade_post_savanna", "trade_post_spruce"));
        if (Lookup.modLoaded("biomeswevegone")) {
            styles.addAll(List.of("village_forgotten", "village_pumpkin_patch", "village_red_rock", "village_salem", "village_skyris"));
        }
        final List<String> locked = new ArrayList<>();
        int climbed = 0;
        for (final String style : styles) {
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -3), corner.offset(3, 6, 9))) {
                final BlockPos d = p.subtract(corner);
                final boolean solid = d.getY() == 0 || d.getY() <= 4 && (d.getX() == -1 || d.getX() == 3 || d.getZ() == -3 || d.getZ() == 9);
                level.setBlock(p, (solid ? Blocks.STONE : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            level.getStructureManager().get(Ids.mod(style + "/hamlet_hub")).orElseThrow().placeInWorld(level, corner, corner,
                    new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);
            final boolean there = canWalk(walker, green, behind);
            final boolean back = canWalk(walker, behind, green);
            climbed += there ? 1 : 0;
            if (there && !back) {
                locked.add(style);
            }
        }
        walker.discard();
        helper.assertTrue(locked.isEmpty(), "a villager can climb over the trough, but not back, in " + locked);
        helper.assertTrue(climbed > 0, "no trough could be climbed, so this test proves nothing");
        helper.succeed();
    }

    /**
     * What an island plants or hangs up must be able to stay there, by Minecraft's own rules. Every kind of island is
     * looked at once: each theme in each dimension, with each of its biome and height bands. Ground cover is checked when it is
     * placed ({@link #aBuildingLeavesNoLoosePlants}); here it only may not hold water, which would run off the island.
     */
    public static void plantsCanStayWhereTheyGrow(GameTestHelper helper) {
        final var access = helper.getLevel().registryAccess();
        final Registry<Biome> biomes = Lookup.registry(access, Registries.BIOME);
        final Map<String, Integer> loose = new TreeMap<>();
        for (final var name : Lookup.registry(access, SkyseedRegistries.THEME).keySet()) {
            if (name.getPath().startsWith("gametest/")) {
                continue; // nobody grows these
            }
            final IslandTheme theme = Themes.resolve(access, Id.of(name.toString()));
            for (final ResourceKey<Level> dimension : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
                final ServerLevel level = helper.getLevel().getServer().getLevel(dimension);
                final String dim = Lookup.dimensionId(dimension);
                final Set<Optional<BiomeOverride>> seen = new HashSet<>();
                for (final Holder<Biome> biome : Lookup.elements(biomes).toList()) {
                    for (final int height : new int[] {64, 5, 100, 140}) {
                        if (IslandGenerator.formValidFor(theme, biome, height, dim) && seen.add(theme.biomeOverrides().stream()
                                .filter(band -> theme.baseValidIn(dim) || band.dimension().isPresent()).filter(band -> band.matches(biome, height, dim)).findFirst())) {
                            for (int seed = 1; seed <= 3; seed++) {
                                final IslandPlan plan = IslandGenerator.planIsland(level, new BlockPos(0, height, 0), theme, biome, RandomSource.create(seed));
                                loosePlants(level, plan).forEach(what -> loose.merge(what + " (" + name + " in " + biomes.getKey(biome.value()) + " at " + height + ")", 1, Integer::sum));
                            }
                        }
                    }
                }
            }
        }
        loose.forEach((what, times) -> Skyseed.LOGGER.error("[skyseed] can't stay: {} x {}", times, what));
        helper.assertTrue(loose.isEmpty(), loose.size() + " kinds of plants can't stay where they are, see the log. The first: " + loose.keySet().stream().limit(3).toList());
        helper.succeed();
    }

    static List<String> loosePlants(ServerLevel level, IslandPlan plan) {
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        plan.blocks().forEach(bp -> blocks.put(bp.pos(), bp.state()));
        final LevelReader island = onlyThese(level, blocks);
        final List<String> loose = new ArrayList<>();
        blocks.forEach((pos, state) -> {
            // Where a waterfall took the place of a plant, there is water on purpose.
            final boolean groundCover = plan.scatterPositions().contains(pos) && !(state.getBlock() instanceof LiquidBlock);
            // Farmer's Delight's rice stands on top of deep water on purpose, and stays until that water changes.
            if (groundCover ? !state.getFluidState().isEmpty() : !state.canSurvive(island, pos) && !Lookup.blockId(state.getBlock()).endsWith(":wild_rice")) {
                loose.add(Lookup.blockId(state.getBlock()) + " between " + Lookup.blockId(island.getBlockState(pos.above()).getBlock()) + " and "
                        + Lookup.blockId(island.getBlockState(pos.below()).getBlock()));
            }
        });
        return loose;
    }

    /**
     * A cactus can't stand against a block, so one next to a building's raised ground or wall came off as an item. And the glow
     * berries in a cave did when a cellar took the rock they hung from.
     */
    public static void aBuildingLeavesNoLoosePlants(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = farAway(helper, 6);
        final Set<String> loose = new TreeSet<>();
        int cacti = 0;
        int vines = 0;
        for (int n = 0; n < 32; n++) {
            final String name = n >= 24 ? "huge_lush" : n % 2 == 0 ? "badlands" : "desert";
            final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + name));
            final var buildings = theme.rareStructures().stream().filter(b -> b.requires().isEmpty()).toList();
            final var building = n < 24 ? buildings.get(n / 2 % buildings.size())
                    : buildings.stream().filter(b -> b.jigsaw().pool().path().equals("ruined_chapel/grand")).findFirst().orElseThrow();
            final IslandPlan planned = IslandGenerator.planIsland(level, center.offset(0, 0, 100 * n), theme, Lookup.biomeHolder(level.registryAccess(),
                    Id.of("minecraft:" + (n < 24 ? name : "plains"))), RandomSource.create(n), DebugForce.rare(theme.rareStructures().indexOf(building)));
            final IslandPlan plan = n < 24 ? planned : withLongerVines(planned);
            grow(helper, level, plan);
            for (final IslandPlan.BlockPlacement bp : plan.blocks()) {
                final BlockState there = level.getBlockState(bp.pos());
                if (there.is(Blocks.CACTUS)) {
                    cacti++;
                }
                if (there.is(Blocks.CAVE_VINES)) {
                    vines++;
                }
                if (!there.canSurvive(level, bp.pos())) {
                    loose.add(Lookup.blockId(there.getBlock()) + " beside " + building.jigsaw().pool().value() + " (" + name + " " + n + ")");
                }
            }
        }
        helper.assertTrue(cacti > 0 && vines > 0, "no cactus or no glow berries grew, so this test checks nothing");
        helper.assertTrue(loose.isEmpty(), "these can't stay where they are: " + loose);
        helper.succeed();
    }

    /**
     * This island with one more vine under the tip of every other one. That happens by itself too, but not on every island. On
     * 26.1.2 the upper tip then turns into a middle piece while the island grows, so it is no longer the block that was planned.
     */
    private static IslandPlan withLongerVines(IslandPlan plan) {
        final Set<BlockPos> taken = new HashSet<>();
        plan.blocks().forEach(bp -> taken.add(bp.pos()));
        final List<IslandPlan.BlockPlacement> blocks = new ArrayList<>(); // the lowest first, as in the plan itself
        plan.blocks().stream().filter(bp -> bp.state().is(Blocks.CAVE_VINES) && !taken.contains(bp.pos().below()))
                .forEach(bp -> blocks.add(new IslandPlan.BlockPlacement(bp.pos().below(), bp.state())));
        blocks.addAll(plan.blocks());
        return new IslandPlan(List.copyOf(blocks), plan.trees(), plan.mobs(), plan.hives(), plan.jigsaws(), plan.animals(), plan.random(),
                plan.twinTheme(), plan.fluidTicks(), plan.scatterPositions(), plan.snow(), plan.growSpots(), plan.ground(), plan.building(),
                plan.finds(), plan.shape());
    }

    /**
     * The chests of the jungle temple could be opened from in front of the tripwire, and you could walk round the ends of the
     * string. Now you have to cross it, break it or disarm it. And whoever steps on it is hit by an arrow.
     */
    public static void theJungleTempleGuardsItsChests(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(3, 3, 3));
        level.getStructureManager().get(Ids.mod("jungle_temple/temple")).orElseThrow().placeInWorld(level, corner, corner,
                new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);
        Traps.applyAfterJigsaw(level, corner.offset(5, 0, 5)); // round the anchor, like the game does
        final List<BlockPos> strings = new ArrayList<>();
        for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(10, 10, 10))) {
            if (level.getBlockState(p).is(Blocks.TRIPWIRE)) {
                strings.add(p.immutable());
            }
        }
        helper.assertTrue(strings.size() == 3, "expected a string of 3 (got " + strings.size() + ")");
        final Vec3 door = Vec3.atBottomCenterOf(corner.offset(5, 1, 2));
        final int reached = chestsInReach(level, corner, door, List.of()).size();
        helper.assertTrue(reached == 2, "whoever crosses the string should get to 2 chests (got " + reached + ")");
        final Set<BlockPos> unguarded = chestsInReach(level, corner, door, strings);
        helper.assertTrue(unguarded.isEmpty(), "you can open the chest at " + unguarded + " without touching the string");

        final Villager victim = Entities.create(EntityType.VILLAGER, level);
        victim.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); // or it can walk off before the arrow comes
        final BlockPos middle = strings.get(1);
        Entities.place(victim, middle.getX() + 0.5, middle.getY(), middle.getZ() + 0.5, 0, 0);
        level.addFreshEntity(victim);
        helper.succeedWhen(() -> {
            helper.assertTrue(victim.getHealth() < victim.getMaxHealth(), "the arrow should hit whoever steps on the string");
            victim.discard();
        });
    }

    /**
     * The chests a player who comes in at {@code door} can click on without touching any of {@code strings}, in the building of
     * 11 by 11 at {@code corner}. The player fits in every spot that is tried and may be up to a jump high, even where
     * nothing holds them up, so this finds more ways round than there are.
     */
    private static Set<BlockPos> chestsInReach(ServerLevel level, BlockPos corner, Vec3 door, List<BlockPos> strings) {
        final double reach = 4.5;
        final List<AABB> wires = strings.stream().map(p -> level.getBlockState(p).getShape(level, p).bounds().move(p)).toList();
        final Set<BlockPos> chests = new HashSet<>();
        for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(10, 10, 10))) {
            if (level.getBlockState(p).is(Blocks.CHEST)) {
                chests.add(p.immutable());
            }
        }
        final Set<BlockPos> found = new HashSet<>();
        final Set<BlockPos> seen = new HashSet<>(); // steps from the door: a tenth of a block sideways, a quarter of a block up
        final Deque<BlockPos> todo = new ArrayDeque<>(List.of(BlockPos.ZERO));
        while (!todo.isEmpty() && found.size() < chests.size()) {
            final BlockPos step = todo.poll();
            final Vec3 feet = door.add(step.getX() / 10.0, step.getY() / 4.0, step.getZ() / 10.0);
            final AABB body = new AABB(feet.x - 0.3, feet.y, feet.z - 0.3, feet.x + 0.3, feet.y + 1.8, feet.z + 0.3).deflate(1.0E-4);
            if (step.getY() < 0 || step.getY() > 5 || feet.z < corner.getZ() + 1 || !seen.add(step)
                    || !level.noCollision(body) || wires.stream().anyMatch(body::intersects)) {
                continue;
            }
            for (final BlockPos chest : chests) {
                for (int i = 0; i < 64 && !found.contains(chest); i++) {
                    final Vec3 aim = Vec3.atLowerCornerOf(chest).add(0.1 + i % 4 * 0.266, 0.05 + i / 4 % 4 * 0.266, 0.1 + i / 16 * 0.266);
                    for (final double eyes : new double[] {1.62, 1.27}) { // standing, sneaking
                        final Vec3 eye = feet.add(0, eyes, 0);
                        if (eye.distanceTo(aim) < reach + 1) {
                            final BlockHitResult hit = level.clip(new ClipContext(eye, aim, ClipContext.Block.OUTLINE,
                                    ClipContext.Fluid.NONE, CollisionContext.empty()));
                            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(chest) && hit.getLocation().distanceTo(eye) <= reach) {
                                found.add(chest);
                            }
                        }
                    }
                }
            }
            for (final Direction way : Direction.values()) {
                todo.add(step.relative(way));
            }
        }
        return found;
    }

    /** The top step to the mansion's upper floor was a whole block high. Walks a player's box up the stairs, over carpets and half steps. */
    public static void theMansionStairsNeedNoJump(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        record Hall(String name, int width, int middle) {} // see WoodlandMansionTemplates.core
        BlockPos corner = farAway(helper, 9);
        for (final Hall hall : List.of(new Hall("core_square", 10, 5), new Hall("core_long", 10, 8), new Hall("core_wide", 16, 5))) {
            level.getStructureManager().get(Ids.mod("woodland_mansion/" + hall.name())).orElseThrow().placeInWorld(level, corner, corner,
                    new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);
            // In front of the lowest step, in the middle of the two columns of stairs. The porch takes the first two blocks.
            AABB body = new AABB(-0.3, 0, -0.3, 0.3, 1.8, 0.3).deflate(0.001).move(hall.width() - 2, 1, hall.middle() + 1.5).move(corner);
            for (int step = 0; step < 72; step++) {
                final AABB next = step < 51 ? body.move(0, 0, 0.1) : body.move(-0.1, 0, 0); // up, then off the stairs to the left
                double rise = 0;
                while (rise <= 0.5 && !(level.noCollision(body.move(0, rise, 0)) && level.noCollision(next.move(0, rise, 0)))) {
                    rise += 1 / 16.0; // the thickness of a carpet
                }
                helper.assertTrue(rise <= 0.5, "you have to jump on the stairs of " + hall.name() + ", at height " + (body.minY - corner.getY()));
                body = next.move(0, rise, 0);
            }
            final double height = body.minY - corner.getY();
            helper.assertTrue(height >= 6 && height < 6.1 && !level.noCollision(body.move(0, -0.1, 0)),
                    "the stairs of " + hall.name() + " should end on the upper floor (got to " + height + ")");
            corner = corner.offset(0, 0, 40);
        }
        helper.succeed();
    }

    /** A chest stood between the outpost's door and its ladder. Walks a player's box round the golem's cage, without a single step up. */
    public static void theWayToTheOutpostLadderIsFree(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = farAway(helper, 7);
        level.getStructureManager().get(Ids.mod("outpost/tower")).orElseThrow().placeInWorld(level, corner, corner,
                new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);
        AABB body = new AABB(-0.3, 0, -0.3, 0.3, 1.8, 0.3).deflate(0.001).move(7.5, 1, 8.5).move(corner); // just inside the door
        for (int step = 0; step < 60; step++) {
            body = step < 20 ? body.move(-0.1, 0, 0) : body.move(0, 0, -0.1);
            helper.assertTrue(level.noCollision(body), "something is in the way at " + body.getCenter().subtract(Vec3.atLowerCornerOf(corner)));
        }
        helper.assertTrue(level.getBlockState(BlockPos.containing(body.getCenter())).is(Blocks.LADDER), "the ladder should be in this corner");
        helper.succeed();
    }

    /**
     * The one spring in the tub of the essence farm falls through the spout and runs down the ditch. The water is stored in
     * the structure as it runs; if that is right, it is all still the same after a while, and none of it has got out.
     */
    public static void theEssenceFarmKeepsItsWater(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(4, 3, 4));
        level.getStructureManager().get(Ids.mod("essence_farm/farm")).orElseThrow().placeInWorld(level, corner, corner,
                new StructurePlaceSettings().addProcessor(JigsawReplacementProcessor.INSTANCE), level.getRandom(), Block.UPDATE_CLIENTS);
        final Map<BlockPos, Integer> before = new TreeMap<>();
        for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, -1, -1), corner.offset(11, 8, 9))) {
            final BlockState there = level.getBlockState(p);
            if (there.is(Blocks.WATER)) {
                before.put(p.immutable(), there.getValue(LiquidBlock.LEVEL));
            } else if (p.getY() < corner.getY() || p.getY() == corner.getY() && there.isAir()) {
                level.setBlock(p, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS); // the island, and the beds if the mod is not there
            }
        }
        helper.assertTrue(before.values().stream().filter(l -> l == 0).count() == 1, "expected one spring in " + before.values());
        helper.assertTrue(before.values().stream().filter(l -> l > 0 && l < 8).sorted().toList().equals(List.of(1, 2, 3, 4, 5, 6, 7)),
                "the ditch should get one lower every block, but holds " + before.values());
        helper.runAfterDelay(80, () -> {
            final Map<BlockPos, Integer> after = new TreeMap<>();
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(11, 8, 9))) {
                if (level.getBlockState(p).is(Blocks.WATER)) {
                    after.put(p.immutable(), level.getBlockState(p).getValue(LiquidBlock.LEVEL));
                }
            }
            helper.assertTrue(after.equals(before), "the water changed from " + before + " to " + after);
            helper.succeed();
        });
    }

    /** A world with nothing in it but these blocks, in daylight. */
    private static LevelReader onlyThese(ServerLevel level, Map<BlockPos, BlockState> blocks) {
        return (LevelReader) Proxy.newProxyInstance(WorldRules.class.getClassLoader(), new Class<?>[] {LevelReader.class}, (world, method, args) -> switch (method.getName()) {
            case "getBlockState" -> blocks.getOrDefault((BlockPos) args[0], Blocks.AIR.defaultBlockState());
            case "getFluidState" -> blocks.getOrDefault((BlockPos) args[0], Blocks.AIR.defaultBlockState()).getFluidState();
            case "getRawBrightness", "getMaxLocalRawBrightness", "getBrightness" -> 15;
            case "canSeeSky" -> true;
            case "hashCode" -> System.identityHashCode(world);
            case "equals" -> world == args[0];
            case "toString" -> "an island by itself";
            default -> method.isDefault() ? InvocationHandler.invokeDefault(world, method, args) : method.invoke(level, args);
        });
    }

    // ===== helpers =====

    public static void theEmptyWorldStaysEmpty(GameTestHelper helper) {
        // The game builds the icebergs of a frozen ocean and the pillars of eroded badlands itself, after the terrain.
        final ServerLevel level = helper.getLevel();
        final var settings = Lookup.registry(level.registryAccess(), Registries.NOISE_SETTINGS)
                .wrapAsHolder(Lookup.registry(level.registryAccess(), Registries.NOISE_SETTINGS).getOptional(Ids.mod("void")).orElseThrow());
        final RandomState random = RandomState.create(settings.value(), level.registryAccess().lookupOrThrow(Registries.NOISE), 42L);
        for (final String name : List.of("frozen_ocean", "deep_frozen_ocean", "eroded_badlands")) {
            final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:" + name));
            final SkyseedVoidChunkGenerator generator = new SkyseedVoidChunkGenerator(new FixedBiomeSource(biome), settings, true);
            int filled = 0;
            for (int n = 0; n < 256; n++) {
                final ProtoChunk chunk = emptyChunk(level, new ChunkPos(n % 16, n / 16));
                generator.buildSurface(chunk, new WorldGenerationContext(generator, level), random, level.structureManager(),
                        new BiomeManager((x, y, z) -> biome, 42L), Lookup.registry(level.registryAccess(), Registries.BIOME), Blender.empty());
                filled += Arrays.stream(chunk.getSections()).allMatch(LevelChunkSection::hasOnlyAir) ? 0 : 1;
            }
            helper.assertTrue(filled == 0, "blocks in " + filled + " of 256 chunks of the empty world, in " + name);
        }
        helper.succeed();
    }

    /** Biomes We've Gone builds rock in every world, whatever its generator. In a chunk of ours it has to be gone before the chunk is done. */
    public static void noModBuildsInTheEmptyWorld(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var settings = Lookup.registry(level.registryAccess(), Registries.NOISE_SETTINGS)
                .wrapAsHolder(Lookup.registry(level.registryAccess(), Registries.NOISE_SETTINGS).getOptional(Ids.mod("void")).orElseThrow());
        final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains"));
        final SkyseedVoidChunkGenerator generator = new SkyseedVoidChunkGenerator(new FixedBiomeSource(biome), settings, true);
        final ChunkPos place = new ChunkPos(-3, 5); // left of zero too: a place in a chunk isn't the rest of a division there
        final ProtoChunk chunk = emptyChunk(level, place);
        final BlockPos corner = place.getWorldPosition();
        final int bottom = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, corner.getX(), corner.getZ());
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) { // hills like those of the mod, from the lowest layer up, and one block high in the air
                for (int y = bottom + 1; y < bottom + 4 + 2 * x + z; y++) {
                    put(chunk, new BlockPos(corner.getX() + x, y, corner.getZ() + z), Blocks.ANDESITE.defaultBlockState());
                }
            }
        }
        put(chunk, new BlockPos(corner.getX() + 7, 200, corner.getZ() + 9), Blocks.GLOWSTONE.defaultBlockState());
        helper.assertTrue(!Arrays.stream(chunk.getSections()).allMatch(LevelChunkSection::hasOnlyAir), "this test has put nothing in its chunk");
        generator.applyBiomeDecoration(level, chunk, level.structureManager());
        helper.assertTrue(Arrays.stream(chunk.getSections()).allMatch(LevelChunkSection::hasOnlyAir), "blocks of another mod stay in the empty world");
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                final int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, corner.getX() + x, corner.getZ() + z);
                helper.assertTrue(top == bottom, "the game still thinks there is ground at height " + top);
            }
        }
        helper.succeed();
    }

    /** The empty Nether has a sea of lava, which the generator makes itself. Only what another mod puts in such a chunk has to go. */
    public static void theNetherKeepsItsLavaSea(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel().getServer().getLevel(Level.NETHER);
        final var settings = Lookup.registry(level.registryAccess(), Registries.NOISE_SETTINGS)
                .wrapAsHolder(Lookup.registry(level.registryAccess(), Registries.NOISE_SETTINGS).getOptional(Ids.mod("void_nether")).orElseThrow());
        final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:nether_wastes"));
        final SkyseedVoidChunkGenerator generator = new SkyseedVoidChunkGenerator(new FixedBiomeSource(biome), settings, true);
        final RandomState random = RandomState.create(settings.value(), level.registryAccess().lookupOrThrow(Registries.NOISE), 42L);
        final ChunkPos place = new ChunkPos(-3, 5);
        final ProtoChunk chunk = emptyChunk(level, place);
        // The game makes the terrain in another thread, which asks this one for the buildings nearby while this one waits for it. The
        // empty world has no buildings, so say that at once.
        final StructureManager noBuildings = new StructureManager(level, new WorldOptions(42L, false, false), null) {
            @Override
            public List<StructureStart> startsForStructure(ChunkPos near, Predicate<Structure> which) {
                return List.of();
            }
        };
        generator.fillFromNoise(Blender.empty(), random, noBuildings, chunk).orTimeout(1, TimeUnit.MINUTES).join();
        final int sea = settings.value().seaLevel();
        onlyLavaBelow(helper, chunk, sea, "the generator makes");
        final BlockPos corner = place.getWorldPosition();
        for (int y = 0; y < sea + 20; y++) { // a pillar of another mod, from the bottom of the sea to high above it
            put(chunk, corner.offset(4, y, 9), Blocks.ANDESITE.defaultBlockState());
        }
        put(chunk, corner.offset(8, sea + 5, 8), Blocks.LAVA.defaultBlockState());
        generator.applyBiomeDecoration(level, chunk, noBuildings);
        onlyLavaBelow(helper, chunk, sea, "a finished chunk has");
        helper.succeed();
    }

    private static void onlyLavaBelow(GameTestHelper helper, ProtoChunk chunk, int sea, String who) {
        for (final BlockPos at : BlockPos.betweenClosed(chunk.getPos().getBlockAt(0, 0, 0), chunk.getPos().getBlockAt(15, sea + 40, 15))) {
            final BlockState state = chunk.getBlockState(at);
            helper.assertTrue(at.getY() < sea ? state.is(Blocks.LAVA) : state.isAir(),
                    who + " " + Lookup.blockId(state.getBlock()) + " at height " + at.getY() + " of the Nether, whose lava sea ends at " + sea);
        }
    }

    private static void put(ProtoChunk chunk, BlockPos at, BlockState state) {
        //? if >=26.1.2 {
        /*chunk.setBlockState(at, state, 0);*/
        //?} else {
        chunk.setBlockState(at, state, false);
        //?}
    }

    /** A chunk with nothing in it, that isn't in any world. */
    private static ProtoChunk emptyChunk(ServerLevel level, ChunkPos place) {
        //? if >=26.1.2 {
        /*return new ProtoChunk(place, UpgradeData.EMPTY, level,
                net.minecraft.world.level.chunk.PalettedContainerFactory.create(level.registryAccess()), null);*/
        //?} else {
        return new ProtoChunk(place, UpgradeData.EMPTY, level, Lookup.registry(level.registryAccess(), Registries.BIOME), null);
        //?}
    }

    /** Whether the open trapdoor at {@code p} touches nothing: its panel stands at the side of its cell, away from a fence in the middle. */
    public static boolean hangsLoose(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        if (!(state.getBlock() instanceof TrapDoorBlock) || !state.getValue(TrapDoorBlock.OPEN)) {
            return false;
        }
        final AABB panel = state.getShape(level, p).bounds().move(p).inflate(0.01);
        for (final BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) { // the panels of a cage meet at its corners
            if (!q.equals(p) && level.getBlockState(q).getCollisionShape(level, q).toAabbs().stream().anyMatch(box -> box.move(q).intersects(panel))) {
                return false;
            }
        }
        return true;
    }

    /** Whether the game's own path finding gets {@code walker} from one place to another. */
    private static boolean canWalk(Villager walker, BlockPos from, BlockPos to) {
        Entities.place(walker, from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0, 0);
        walker.setOnGround(true);
        final Path path = walker.getNavigation().createPath(to, 0);
        return path != null && path.canReach();
    }

    /** An empty place high in the sky and far from the other tests, another one for each {@code n}. See {@link TestPlaces}. */
    static BlockPos farAway(GameTestHelper helper, int n) {
        return TestPlaces.of(helper).offset(400 * n, 0, 0).atY(120);
    }

    static IslandPlan plan(ServerLevel level, String theme, String biome, BlockPos center) {
        return IslandGenerator.planIsland(level, center, Themes.resolve(level.registryAccess(), Id.of("skyseed:" + theme)),
                Lookup.biomeHolder(level.registryAccess(), Id.of(biome)),
                IslandDice.at(level, center));
    }

    /** Grow the whole island at once. */
    static void grow(GameTestHelper helper, ServerLevel level, IslandPlan plan) {
        final GenerationJob job = new GenerationJob(level, plan);
        int ticks = 0;
        while (!job.tick() && ticks++ < 5000) {
            // keep going until it is done
        }
        helper.assertTrue(ticks < 5000, "the island never finished growing");
    }

    /** Hardly anybody has every mod our islands know, so what is missing may not fill the log. */
    private static void whatIsMissingIsSaidOnce(GameTestHelper helper) {
        final Id nobodys = Id.of("no_such_mod:ore");
        final Id wrong = Id.of("skyseed:no_such_ore");
        helper.assertTrue(MissingContent.say("ore block", nobodys, "skipping"), "the first time it should be said");
        helper.assertTrue(!MissingContent.say("ore block", nobodys, "skipping"), "it was said twice");
        helper.assertTrue(MissingContent.say("entity", nobodys, "skipping"), "a missing mob isn't a missing block");
        helper.assertTrue(!MissingContent.isMistake(nobodys), "it is no mistake that a mod isn't installed");
        helper.assertTrue(MissingContent.isMistake(wrong), "a name that is wrong should be a warning");
        helper.succeed();
    }
}
