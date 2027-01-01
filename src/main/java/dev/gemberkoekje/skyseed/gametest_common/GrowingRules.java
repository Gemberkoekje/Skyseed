package dev.gemberkoekje.skyseed.gametest_common;

import com.mojang.authlib.GameProfile;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.ModonomiconCompat;
import dev.gemberkoekje.skyseed.growing.GrowingNow;
import dev.gemberkoekje.skyseed.growing.GrowthLook;
import dev.gemberkoekje.skyseed.growing.GrowthStage;
import dev.gemberkoekje.skyseed.growing.GrownIslands;
import dev.gemberkoekje.skyseed.item.SkyseedGuide;
import dev.gemberkoekje.skyseed.network.IslandGrowingPayload;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan.BlockPlacement;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Tests of how an island grows while somebody watches: how long it takes, what flies around it, and that its picture in the
 * guide opens. The particles themselves are drawn by the player's game, so no test sees those.
 */
public final class GrowingRules {
    private GrowingRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("an_island_grows_in_about_two_seconds", GrowingRules::anIslandGrowsInAboutTwoSeconds);
        tests.put("water_waits_for_its_shore", GrowingRules::waterWaitsForItsShore);
        tests.put("every_island_has_a_look_while_it_grows", GrowingRules::everyIslandHasALookWhileItGrows);
        tests.put("the_sparkles_stay_until_the_island_is_done", GrowingRules::theSparklesStayUntilTheIslandIsDone);
        tests.put("every_island_has_a_picture", GrowingRules::everyIslandHasAPicture);
        tests.put("a_picture_opens_when_its_island_has_grown", GrowingRules::aPictureOpensWhenItsIslandHasGrown);
        tests.put("any_island_counts_as_the_first", GrowingRules::anyIslandCountsAsTheFirst);
        tests.put("any_huge_island_counts_as_the_first_huge_one", GrowingRules::anyHugeIslandCountsAsTheFirstHugeOne);
        return tests;
    }

    public static void anIslandGrowsInAboutTwoSeconds(GameTestHelper helper) {
        for (final int blocks : new int[]{500, 1_209, 5_000, 20_000}) {
            final double normal = blocks / (double) GenerationJob.groundPerTick(blocks, 1.0);
            helper.assertTrue(normal > 30 && normal <= 40, blocks + " blocks grow in " + normal + " ticks, not in about 40");
            final double fast = blocks / (double) GenerationJob.groundPerTick(blocks, 2.0);
            final double slow = blocks / (double) GenerationJob.groundPerTick(blocks, 0.5);
            helper.assertTrue(fast < 0.65 * normal && slow > 1.5 * normal,
                    blocks + " blocks: the setting for the speed changes " + normal + " ticks into " + fast + " and " + slow);
        }
        helper.assertTrue(GenerationJob.groundPerTick(0, 1.0) == 1 && GenerationJob.groundPerTick(3, 0.1) == 1,
                "even the smallest island has to get on");
        helper.assertTrue(GenerationJob.groundPerTick(1_000_000, 1.0) == 512, "a very large island may not slow down the server");
        helper.succeed();
    }

    public static void waterWaitsForItsShore(GameTestHelper helper) {
        // Water starts to flow a quarter of a second after it was placed, and a layer of an island can take longer than that.
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = WorldRules.farAway(helper, 0);
        final int size = 12;
        final List<BlockPlacement> blocks = new ArrayList<>();
        final Set<BlockPos> dry = new TreeSet<>();
        for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(size, 0, size))) {
            blocks.add(new BlockPlacement(p.immutable(), Blocks.STONE.defaultBlockState()));
        }
        final List<BlockPlacement> shore = new ArrayList<>();
        for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 1, -1), corner.offset(size + 1, 1, size + 1))) {
            final int in = Math.min(Math.min(p.getX() - corner.getX(), corner.getX() + size - p.getX()),
                    Math.min(p.getZ() - corner.getZ(), corner.getZ() + size - p.getZ()));
            if (in > 1) {
                blocks.add(new BlockPlacement(p.immutable(), Blocks.WATER.defaultBlockState())); // before its shore on purpose
            } else {
                dry.add(p.immutable());
                if (in >= 0) {
                    shore.add(new BlockPlacement(p.immutable(), Blocks.STONE.defaultBlockState()));
                }
            }
        }
        blocks.addAll(shore);
        final GenerationJob job = new GenerationJob(level, new IslandPlan(blocks, List.of(), List.of(), List.of(), List.of(), List.of(),
                RandomSource.create(1L), Optional.empty(), List.of(), Set.of(), 0f, List.of()));
        final boolean[] done = {false};
        for (int tick = 1; tick <= 80; tick++) {
            helper.runAtTickTime(tick, () -> {
                done[0] = done[0] || job.tick();
                final List<BlockPos> wet = dry.stream().filter(p -> !level.getFluidState(p).isEmpty()).toList();
                helper.assertTrue(wet.isEmpty(), "the water ran off before its shore was there, to " + wet);
            });
        }
        helper.runAtTickTime(81, () -> {
            helper.assertTrue(done[0], "the island never finished growing");
            helper.assertTrue(level.getFluidState(corner.offset(size / 2, 1, size / 2)).isSource(), "there is no water at all");
            blocks.forEach(bp -> level.setBlock(bp.pos(), Blocks.AIR.defaultBlockState(), 2));
            helper.succeed();
        });
    }

    public static void everyIslandHasALookWhileItGrows(GameTestHelper helper) {
        final Map<String, GrowthLook> some = Map.of("forest_large", GrowthLook.LEAVES, "huge_frozen", GrowthLook.SNOW,
                "nether_forest", GrowthLook.SPORES, "nether_lava", GrowthLook.EMBERS, "meadow", GrowthLook.PETALS,
                "end_city", GrowthLook.STARS, "chorus_forest", GrowthLook.STARS, "nether_soul_large", GrowthLook.SOULS,
                "village_center", GrowthLook.SPARKLES, "meteorite", GrowthLook.SPARKS);
        some.forEach((theme, look) -> helper.assertTrue(GrowthLook.of(Id.of("skyseed:" + theme)) == look,
                theme + " grows with " + GrowthLook.of(Id.of("skyseed:" + theme)) + " instead of " + look));
        final Set<GrowthLook> unused = new TreeSet<>(List.of(GrowthLook.values()));
        ModItems.SEEDS.keySet().forEach(theme -> unused.remove(GrowthLook.of(Id.of("skyseed:" + theme))));
        if (!ModList.get().isLoaded("ae2")) {
            unused.remove(GrowthLook.SPARKS); // only for meteorites, and those come with Applied Energistics 2
        }
        helper.assertTrue(unused.isEmpty(), "no island uses " + unused);
        helper.succeed();
    }

    public static void theSparklesStayUntilTheIslandIsDone(GameTestHelper helper) {
        final BlockPos here = new BlockPos(1, 2, 3);
        final Consumer<GrowthStage> news = stage -> GrowingNow.receive(new IslandGrowingPayload(here, here, here, GrowthLook.SNOW, stage));
        GrowingNow.forget();
        news.accept(GrowthStage.GROUND);
        news.accept(GrowthStage.WAITING);
        for (int tick = 0; tick < 600; tick++) {
            helper.assertTrue(GrowingNow.tick().size() == 1, "after half a minute of waiting for a building the particles stopped");
        }
        news.accept(GrowthStage.DONE);
        helper.assertTrue(GrowingNow.tick().size() == 1 && GrowingNow.tick().isEmpty(), "a finished island gets one burst and no more");
        news.accept(GrowthStage.WAITING);
        for (int tick = 0; tick < 1_300; tick++) {
            GrowingNow.tick();
        }
        helper.assertTrue(GrowingNow.stage(here).isEmpty(), "an island that is never finished should stop its particles after a while");
        helper.succeed();
    }

    public static void everyIslandHasAPicture(GameTestHelper helper) {
        final Set<String> missing = new TreeSet<>();
        for (final String theme : ModItems.SEEDS.keySet()) {
            if (ExploreThemes.isAdaptive(Id.of("skyseed:" + theme))) {
                continue; // it becomes one of the other islands
            }
            if (Skyseed.class.getResource("/assets/skyseed/textures/guide/" + theme + ".png") == null) {
                missing.add("the picture of " + theme);
            }
            if (helper.getLevel().getServer().getAdvancements().get(Ids.mod("grown_" + theme)) == null) {
                missing.add("the advancement grown_" + theme);
            }
        }
        helper.assertTrue(missing.isEmpty(), "make these with island-check/guide_pictures.py: " + missing);
        helper.succeed();
    }

    public static void aPictureOpensWhenItsIslandHasGrown(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Id frozen = Id.of("skyseed:frozen");
        final Id forest = Id.of("skyseed:forest");
        final ServerPlayer reader = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "picture-reader"));
        final ServerLevel around = (ServerLevel) reader.level();
        helper.assertTrue(!has(reader, frozen) && !shows(reader, frozen), "a picture should stay hidden until its island has grown");
        GrownIslands.seen(around, frozen, reader.blockPosition().offset(1_000, 0, 0));
        helper.assertTrue(!has(reader, frozen), "an island far away was not seen");
        GrownIslands.seen(around, frozen, reader.blockPosition().offset(60, 0, 0));
        helper.assertTrue(has(reader, frozen), "an island nearby was seen");
        // 1.21.1 looks at new unlocks every five seconds
        helper.startSequence().thenWaitUntil(() ->
                helper.assertTrue(!ModList.get().isLoaded("modonomicon") || shows(reader, frozen), "a picture should open when its island has grown")
        ).thenExecute(() -> {
            helper.assertTrue(!shows(reader, forest), "the picture of another island opened");
            reader.awardStat(Stats.ITEM_USED.get(ModItems.SEEDS.get("forest").get()));
            GrownIslands.thrownBefore(reader);
            helper.assertTrue(has(reader, forest) && !has(reader, Id.of("skyseed:desert")),
                    "somebody who threw a seed before there were pictures should get that one, and no other");
            level.getServer().getPlayerList().remove(reader);
        }).thenSucceed();
    }

    /** The quest book of our modpack waits for this one, and for nothing else to say that somebody has grown an island. */
    public static void anyIslandCountsAsTheFirst(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer near = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "first-island-near"));
        final ServerPlayer before = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "first-island-old"));
        final ServerLevel around = (ServerLevel) near.level();
        helper.assertTrue(!hasDone(near, "first_island"), "nobody has seen an island grow yet");
        GrownIslands.seen(around, Id.of("skyseed:forest"), near.blockPosition().offset(1_000, 0, 0));
        helper.assertTrue(!hasDone(near, "first_island"), "an island far away was not seen");
        GrownIslands.seen(around, Id.of("another_mod:island"), near.blockPosition().offset(60, 0, 0));
        helper.assertTrue(hasDone(near, "first_island"), "the first island counts, whoever made its theme");
        before.awardStat(Stats.ITEM_USED.get(ModItems.SEEDS.get("forest").get()));
        GrownIslands.thrownBefore(before);
        helper.assertTrue(hasDone(before, "first_island"), "somebody who threw a seed before this was kept should get it too");
        level.getServer().getPlayerList().remove(near);
        level.getServer().getPlayerList().remove(before);
        helper.succeed();
    }

    /** A Huge Wild island has no picture, so no {@code grown_} of its own, and still the quest book has to see it. */
    public static void anyHugeIslandCountsAsTheFirstHugeOne(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer near = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "first-huge-near"));
        final ServerPlayer before = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "first-huge-old"));
        final ServerLevel around = (ServerLevel) near.level();
        GrownIslands.seen(around, Id.of("skyseed:forest_large"), near.blockPosition().offset(60, 0, 0));
        helper.assertTrue(!hasDone(near, "first_huge_island"), "a large island is not a huge one");
        GrownIslands.seen(around, Id.of("skyseed:huge_wild"), near.blockPosition().offset(60, 0, 0));
        helper.assertTrue(hasDone(near, "first_huge_island"), "a Huge Wild island is a huge one");
        before.awardStat(Stats.ITEM_USED.get(ModItems.SEEDS.get("huge_forest").get()));
        GrownIslands.thrownBefore(before);
        helper.assertTrue(hasDone(before, "first_huge_island"), "somebody who threw a huge seed before this was kept should get it too");
        level.getServer().getPlayerList().remove(near);
        level.getServer().getPlayerList().remove(before);
        helper.succeed();
    }

    private static boolean has(ServerPlayer player, Id theme) {
        return hasDone(player, "grown_" + theme.path());
    }

    private static boolean hasDone(ServerPlayer player, String advancement) {
        final var kept = player.level().getServer().getAdvancements().get(Ids.mod(advancement));
        return player.getAdvancements().getOrStartProgress(kept).isDone();
    }

    /** Whether the guide shows the picture of this island. */
    private static boolean shows(ServerPlayer player, Id theme) {
        return ModList.get().isLoaded("modonomicon")
                && ModonomiconCompat.openPictures(SkyseedGuide.BOOK_ID, Id.of("skyseed:" + theme.path() + "_island"), player) == 1;
    }
}
