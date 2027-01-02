package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import dev.gemberkoekje.skyseed.worldgen.theme.GroundEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.OreEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** What a Wild Skyseed grows in a cave, a swamp or on a rocky coast, and that it skips no step. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
final class CaveIslandRules {
    /** A biome with a form of its own: its island, a biome where that island is an ordinary one, the blocks that make its look, and a height. */
    private record Cave(String biome, String island, String ordinary, Set<String> look, int height) {}

    private static final List<Cave> CAVES = List.of(
            new Cave("minecraft:deep_dark", "rocky", "minecraft:windswept_hills", Set.of("minecraft:sculk"), -50),
            new Cave("minecraft:dripstone_caves", "rocky", "minecraft:windswept_hills", Set.of("minecraft:dripstone_block"), -50),
            new Cave("minecraft:dripstone_caves", "rocky", "minecraft:windswept_hills", Set.of("minecraft:dripstone_block"), 40),
            new Cave("minecraft:lush_caves", "forest", "minecraft:forest", Set.of("minecraft:azalea_leaves", "minecraft:cave_vines"), 40),
            new Cave("minecraft:swamp", "forest", "minecraft:forest", Set.of("minecraft:water", "minecraft:blue_orchid"), 90),
            new Cave("minecraft:mangrove_swamp", "forest", "minecraft:forest", Set.of("minecraft:water", "minecraft:mangrove_log"), 90),
            new Cave("minecraft:stony_shore", "rocky", "minecraft:windswept_hills", Set.of("minecraft:water", "minecraft:gravel"), 40),
            new Cave("minecraft:stony_shore", "rocky", "minecraft:windswept_hills", Set.of("minecraft:water", "minecraft:gravel"), 90),
            new Cave("minecraft:stony_peaks", "rocky", "minecraft:windswept_hills", Set.of("minecraft:calcite"), 90),
            new Cave("minecraft:windswept_gravelly_hills", "rocky", "minecraft:windswept_hills", Set.of("minecraft:gravel"), 90));
    private static final Map<Id, String> SEEDS = Map.of(ExploreThemes.WILD, "%s", ExploreThemes.WILD_LARGE, "%s_large", ExploreThemes.WILD_HUGE, "huge_%s",
            ExploreThemes.MARKER, "%s", ExploreThemes.MARKER_LARGE, "%s_large", ExploreThemes.MARKER_HUGE, "huge_%s");
    private static final String MOSS = "minecraft:moss_block";
    /** These come from an Ancient or a Lush island and lead to a next step: moss to the Lush island, pointed dripstone to endless lava. */
    private static final Set<String> NOT_YET = Set.of(MOSS, "minecraft:pointed_dripstone", "minecraft:amethyst_block",
            "minecraft:budding_amethyst", "minecraft:sculk_catalyst", "minecraft:sculk_shrieker");
    private static final String DRIPSTONE = "minecraft:pointed_dripstone";

    private CaveIslandRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("a_wild_seed_knows_the_caves", CaveIslandRules::aWildSeedKnowsTheCaves);
        tests.put("a_wild_seed_never_grows_a_later_island", CaveIslandRules::aWildSeedNeverGrowsALaterIsland);
        tests.put("moss_grows_on_later_islands_only", CaveIslandRules::mossGrowsOnLaterIslandsOnly);
        tests.put("a_cave_island_has_the_ores_of_an_ordinary_one", CaveIslandRules::aCaveIslandHasTheOresOfAnOrdinaryOne);
        tests.put("a_cave_island_skips_no_step", CaveIslandRules::aCaveIslandSkipsNoStep);
        return tests;
    }

    private static void aWildSeedKnowsTheCaves(GameTestHelper helper) {
        final var access = helper.getLevel().registryAccess();
        SEEDS.forEach((seed, size) -> CAVES.forEach(cave -> {
            final List<String> grows = ExploreThemes.options(seed, Lookup.biomeHolder(access, Id.of(cave.biome()))).stream().map(Id::value).toList();
            helper.assertTrue(grows.equals(List.of("skyseed:" + size.formatted(cave.island()))), seed.value() + " in " + cave.biome() + " grows " + grows);
        }));
        helper.succeed();
    }

    /** In no biome at all, also not in those of other mods: the Ancient island needs deepslate, and the Lush island moss from there. */
    private static void aWildSeedNeverGrowsALaterIsland(GameTestHelper helper) {
        final var access = helper.getLevel().registryAccess();
        final Set<String> wrong = new TreeSet<>();
        for (final var biome : Lookup.registry(access, Registries.BIOME).keySet()) {
            SEEDS.keySet().forEach(seed -> ExploreThemes.options(seed, Lookup.biomeHolder(access, Id.of(biome.toString()))).stream().map(Id::value)
                    .filter(island -> island.contains("lush") || island.contains("ancient")).forEach(island -> wrong.add(seed.value() + " in " + biome + " grows " + island)));
        }
        helper.assertTrue(wrong.isEmpty(), "too early: " + wrong);
        helper.succeed();
    }

    /**
     * The ground of every other island has no moss blocks. Moss carpet is fine, because nobody can make a block of that. Nor does this look at the
     * bits of moss in buildings, and at the few biomes of Biomes We've Gone that are mossy themselves.
     */
    private static void mossGrowsOnLaterIslandsOnly(GameTestHelper helper) {
        final var access = helper.getLevel().registryAccess();
        final Set<String> mossy = new TreeSet<>();
        final Set<String> later = new TreeSet<>();
        for (final var key : Lookup.registry(access, SkyseedRegistries.THEME).keySet()) {
            final IslandTheme theme = Themes.resolve(access, Id.of(key.toString()));
            final boolean isLater = key.getPath().contains("lush") || key.getPath().contains("ancient");
            if (isMossy(theme.palette().surface(), theme.palette().surfaceScatter())) {
                (isLater ? later : mossy).add(key.toString());
            }
            theme.biomeOverrides().stream().filter(band -> isMossy(band.surface().orElse(theme.palette().fill()), band.surfaceScatter().orElse(List.of())))
                    .filter(band -> !isLater && (band.biomes().isEmpty() || !band.biomes().stream().allMatch(biome -> biome.contains("biomeswevegone:"))))
                    .forEach(band -> mossy.add(key + " in " + band.biomes()));
        }
        helper.assertTrue(mossy.isEmpty(), "moss too early: " + mossy);
        helper.assertTrue(later.size() == 6, "the three Ancient and the three Lush islands should have moss, and these do: " + later);
        helper.succeed();
    }

    private static boolean isMossy(Id surface, List<GroundEntry> scatter) {
        return MOSS.equals(surface.value()) || scatter.stream().anyMatch(entry -> MOSS.equals(entry.block().value()));
    }

    /** At every height, also with the ores that other mods add. */
    private static void aCaveIslandHasTheOresOfAnOrdinaryOne(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        for (final String size : List.of("%s", "%s_large", "huge_%s")) {
            for (final Cave cave : CAVES) {
                final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + size.formatted(cave.island())));
                for (final int y : List.of(-60, 0, 8, 9, 40, 69, 70, 129, 130)) {
                    final List<OreEntry> here = ores(level, theme, cave.biome(), y);
                    final List<OreEntry> there = ores(level, theme, cave.ordinary(), y);
                    helper.assertTrue(here.equals(there), size.formatted(cave.island()) + " at height " + y + " in " + cave.biome() + " has the ores " + here + ", and elsewhere " + there);
                }
            }
        }
        helper.succeed();
    }

    private static List<OreEntry> ores(ServerLevel level, IslandTheme theme, String biome, int y) {
        final var holder = Lookup.biomeHolder(level.registryAccess(), Id.of(biome));
        return theme.biomeOverrides().stream().filter(band -> band.matches(holder, y, "minecraft:overworld")).findFirst().flatMap(BiomeOverride::ores).orElse(theme.ores());
    }

    private static void aCaveIslandSkipsNoStep(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        for (final String size : List.of("%s", "%s_large", "huge_%s")) {
            final boolean huge = size.startsWith("huge");
            for (final Cave cave : CAVES) {
                final Set<String> blocks = new TreeSet<>();
                for (int n = 0; n < (size.equals("%s") ? 30 : 6); n++) {
                    final var center = WorldRules.farAway(helper, 5).offset(0, 0, 96 * n).atY(cave.height());
                    WorldRules.plan(level, size.formatted(cave.island()), cave.biome(), center).blocks()
                            .forEach(block -> blocks.add(BuiltInRegistries.BLOCK.getKey(block.state().getBlock()).toString()));
                }
                final String island = size.formatted(cave.island()) + " in " + cave.biome() + " at height " + cave.height();
                cave.look().stream().filter(look -> !blocks.contains(look)).forEach(look -> wrong.add(island + " never has " + look));
                // The caves inside every huge island have had pointed dripstone all along.
                blocks.stream().filter(NOT_YET::contains).filter(block -> !huge || !block.equals(DRIPSTONE)).forEach(block -> wrong.add(island + " has " + block));
            }
        }
        helper.assertTrue(wrong.isEmpty(), "cave islands: " + wrong.stream().collect(Collectors.joining(", ")));
        helper.succeed();
    }
}
