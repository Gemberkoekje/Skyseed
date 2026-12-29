package dev.gemberkoekje.skyseed.gametest_common;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.SkyseedClientConfig;
import dev.gemberkoekje.skyseed.SkyseedCommonConfig;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.item.SkyseedGuide;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Tests of the settings, and of the texts in every language. Written once for both Minecraft versions, see
 * {@link WorldRules#TESTS}.
 */
public final class SettingRules {
    /** The languages Skyseed comes in besides English. A new one has to be added here. */
    private static final List<String> LANGUAGES = List.of("nl_nl", "de_de", "fr_fr", "es_es", "pt_br", "zh_cn");
    /** The menu of the debug seed is for testing and only in English. */
    private static final String ENGLISH_ONLY = "skyseed.debug_menu.";
    private static final String SETTING = "skyseed.configuration.";
    /** What a text leaves open: {@code %s}, or {@code %2$s} for the second one. */
    private static final Pattern OPEN = Pattern.compile("%(?:(\\d)\\$)?s");
    private static final int ISLANDS = 120;

    private SettingRules() {}

    public static void everyLanguageHasEveryText(GameTestHelper helper) {
        final Map<String, String> english = texts("en_us");
        final Set<String> wanted = english.keySet().stream().filter(key -> !key.startsWith(ENGLISH_ONLY))
                .collect(Collectors.toCollection(TreeSet::new));
        final Map<String, Set<String>> wrong = new TreeMap<>();
        for (final String language : LANGUAGES) {
            final Map<String, String> texts = texts(language);
            final Set<String> missing = new TreeSet<>(wanted);
            missing.removeAll(texts.keySet());
            final Set<String> unknown = new TreeSet<>(texts.keySet());
            unknown.removeAll(wanted);
            final Set<String> open = texts.keySet().stream().filter(wanted::contains)
                    .filter(key -> texts.get(key).isBlank() || !leftOpen(texts.get(key)).equals(leftOpen(english.get(key))))
                    .collect(Collectors.toCollection(TreeSet::new));
            if (!missing.isEmpty()) {
                wrong.put(language + ".json misses", missing);
            }
            if (!unknown.isEmpty()) {
                wrong.put(language + ".json has a text that en_us.json doesn't have (any more)", unknown);
            }
            if (!open.isEmpty()) {
                wrong.put(language + ".json is empty or has another %s than en_us.json in", open);
            }
        }
        helper.assertTrue(wrong.isEmpty(), "translate every text into every language, in assets/skyseed/lang: " + wrong);
        helper.succeed();
    }

    public static void everySettingHasANameAndAnExplanation(GameTestHelper helper) {
        // The settings screen shows the name of a setting in the code if there is no text for it.
        final Set<String> wanted = new TreeSet<>();
        for (final ModConfigSpec spec : List.of(SkyseedClientConfig.SPEC, SkyseedCommonConfig.SPEC)) {
            for (final UnmodifiableConfig.Entry setting : spec.getValues().entrySet()) {
                wanted.add(SETTING + setting.getKey());
                wanted.add(SETTING + setting.getKey() + ".tooltip");
            }
        }
        final Set<String> there = texts("en_us").keySet().stream().filter(key -> key.startsWith(SETTING))
                .collect(Collectors.toCollection(TreeSet::new));
        helper.assertTrue(wanted.equals(there), "the settings need the texts " + wanted + " but there are " + there);
        for (final String key : wanted) {
            final String setting = key.substring(SETTING.length()).replace(".tooltip", "");
            helper.assertTrue(SkyseedCommonConfig.doesSomething(setting)
                            == (!setting.equals("wildMeteorChance") || ModList.get().isLoaded("ae2")),
                    "only wild meteors should be left out of the settings screen, and only without Applied Energistics 2: " + setting);
        }
        helper.succeed();
    }

    public static void theSmallGuideSpeaksEveryLanguage(GameTestHelper helper) {
        final ItemStack book = SkyseedGuide.writtenBook();
        final Set<String> texts = texts("en_us").keySet();
        final var pages = book.get(DataComponents.WRITTEN_BOOK_CONTENT).pages();
        helper.assertTrue(pages.size() == 4, "the small guide should have 4 pages, not " + pages.size());
        pages.forEach(page -> helper.assertTrue(page.raw().getContents() instanceof TranslatableContents text
                && texts.contains(text.getKey()), "a page of the small guide can't be translated: " + page.raw()));
        helper.assertTrue(book.getHoverName().getContents() instanceof TranslatableContents name
                && texts.contains(name.getKey()), "the small guide's name can't be translated: " + book.getHoverName());
        helper.succeed();
    }

    public static void rareBuildingsFollowTheSetting(GameTestHelper helper) {
        // A forest rolls once for all its rare buildings, a trade post has one with a chance of its own. An island plans the
        // same buildings each time, so only the setting makes the difference.
        final int normal = withBuilding(helper, "forest", 1f, 0);
        final int often = withBuilding(helper, "forest", 3f, 0);
        helper.assertTrue(0 < normal && normal < often && often < ISLANDS,
                "3 should give more rare buildings than 1: " + often + " and " + normal + " in " + ISLANDS);
        helper.assertTrue(withBuilding(helper, "forest", 0f, 0) == 0, "there should be no rare building at 0");
        helper.assertTrue(withBuilding(helper, "forest", 20f, 0) == ISLANDS, "20 should always give a rare building");

        // the trade post always has its own building; the rare outpost comes in its place, from another pool
        helper.assertTrue(withBuilding(helper, "trade_post", 0f, 1) == 0, "there should be no rare outpost at 0");
        helper.assertTrue(withBuilding(helper, "trade_post", 20f, 1) == ISLANDS, "20 should always give the rare outpost");

        final DebugForce never = new DebugForce(DebugForce.BY_CHANCE, false, DebugForce.REAL_HEIGHT, 0f);
        helper.assertTrue(never.rareChance(1f) == 1f, "a building that always comes isn't luck, so it should stay");
        helper.succeed();
    }

    public static void islandsGrowAtTheSpeedOfTheSetting(GameTestHelper helper) {
        final int normal = ticksToGrow(helper, 1.0, 10);
        final int slow = ticksToGrow(helper, 0.25, 11);
        final int fast = ticksToGrow(helper, 4.0, 12);
        helper.assertTrue(slow > 2.5 * normal, "a quarter of the speed took " + slow + " ticks, and normal " + normal);
        helper.assertTrue(fast < 0.6 * normal, "four times the speed took " + fast + " ticks, and normal " + normal);
        helper.succeed();
    }

    public static void newPlayersOnlyGetTheGuideIfTheSettingSaysSo(GameTestHelper helper) {
        helper.assertTrue(guides(helper, true) == 1, "a new player should get one guide");
        helper.assertTrue(guides(helper, false) == 0, "with the setting off, a new player shouldn't get the guide");
        helper.succeed();
    }

    /** How many of {@link #ISLANDS} islands get a rare building. {@code own}: how many buildings the island has anyway. */
    private static int withBuilding(GameTestHelper helper, String theme, float rareBuildings, int own) {
        final ServerLevel level = helper.getLevel();
        final var island = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + theme));
        final var plains = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains"));
        final Set<String> ownPools = island.jigsaw().map(jigsaw -> Set.of(jigsaw.pool().toString())).orElse(Set.of());
        final DebugForce force = new DebugForce(DebugForce.BY_CHANCE, false, DebugForce.REAL_HEIGHT, rareBuildings);
        int found = 0;
        for (int n = 0; n < ISLANDS; n++) {
            final IslandPlan plan = IslandGenerator.planIsland(level, WorldRules.farAway(helper, 9), island, plains,
                    RandomSource.create(n), force);
            helper.assertTrue(plan.jigsaws().size() <= Math.max(1, own), theme + " has more than one building");
            if (plan.jigsaws().stream().anyMatch(site -> !ownPools.contains(site.pool().toString()))) {
                found++;
            }
        }
        return found;
    }

    /** Grow the same island at another speed. All in one tick, so no other test notices the setting. */
    private static int ticksToGrow(GameTestHelper helper, double speed, int place) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, place);
        final IslandPlan plan = IslandGenerator.planIsland(level, center,
                Themes.resolve(level.registryAccess(), Id.of("skyseed:huge_forest")),
                Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains")), RandomSource.create(1L),
                new DebugForce(DebugForce.NO_BUILDING, false));
        final GenerationJob job = new GenerationJob(level, plan);
        SkyseedCommonConfig.GROWING_SPEED.set(speed);
        try {
            int ticks = 1;
            while (!job.tick()) {
                ticks++;
                helper.assertTrue(ticks < 20_000, "the island never finished growing");
            }
            return ticks;
        } finally {
            SkyseedCommonConfig.GROWING_SPEED.set(SkyseedCommonConfig.GROWING_SPEED.getDefault());
        }
    }

    /** How many guides somebody has who joins for the first time. */
    private static int guides(GameTestHelper helper, boolean setting) {
        final ServerLevel level = helper.getLevel();
        final ItemStack guide = SkyseedGuide.book();
        SkyseedCommonConfig.GUIDE_FOR_NEW_PLAYERS.set(setting);
        try {
            final ServerPlayer player = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "new-player"));
            int guides = 0;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                final ItemStack stack = player.getInventory().getItem(slot);
                guides += !stack.isEmpty() && stack.is(guide.getItem()) ? stack.getCount() : 0;
            }
            level.getServer().getPlayerList().remove(player);
            return guides;
        } finally {
            SkyseedCommonConfig.GUIDE_FOR_NEW_PLAYERS.set(true);
        }
    }

    /** Which of the values it is given a text uses. */
    private static Set<String> leftOpen(String text) {
        return OPEN.matcher(text).results().map(found -> found.group(1) == null ? "1" : found.group(1))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static Map<String, String> texts(String language) {
        final String file = "/assets/" + Skyseed.MODID + "/lang/" + language + ".json";
        try (InputStream in = Skyseed.class.getResourceAsStream(file)) {
            final JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            return json.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, text -> text.getValue().getAsString()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
