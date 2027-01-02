package dev.gemberkoekje.skyseed.debugmenu;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.ThemeScanner;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.find.Find;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Pond;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.ThemeOverride;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Every island a debug seed can grow, with its sizes, biomes, rare buildings and heights: what the menu shows. All of it
 * comes from Skyseed's own theme files, so a new island, biome or building is in the menu by itself. The files are read
 * from the mod, because a server doesn't send its themes to the players.
 */
public final class DebugIslands {
    /** The menu's order. An island that isn't in here stands under "Other". */
    private static final Map<String, List<String>> GROUPS = new LinkedHashMap<>();
    static {
        GROUPS.put("overworld", List.of("forest", "meadow", "rocky", "desert", "badlands", "frozen", "aquatic", "lush",
                "mushroom", "ancient", "meteorite", "ladder", "bridge", "explore"));
        GROUPS.put("villages", List.of("hamlet", "trade_post", "village_center"));
        GROUPS.put("nether_end", List.of("nether_forest", "nether_rocky", "nether_soul", "nether_basalt", "nether_lava",
                "chorus_forest"));
        GROUPS.put("one_building", List.of("witch_hut", "outpost", "woodland_mansion", "ocean_monument", "desert_temple",
                "jungle_temple", "trial_chamber", "dungeon", "ruined_portal", "end_portal", "nether_fortress", "bastion",
                "piglin_trading_post", "wither_arena", "end_city", "return_portal", "dragon_trophy"));
        GROUPS.put("animals", List.of("stable", "pasture", "poultry", "wool_farm", "aquarium"));
        GROUPS.put("test", List.of("debug_streets"));
    }
    private static final String OTHER = "other";
    /** Islands that are their building (or their animals), so there is nothing to choose. */
    private static final Set<String> ONE_BUILDING = Set.of("one_building", "animals");

    /** An island in the menu, in one or more sizes. */
    public record Island(String id, String name, String group, List<Form> forms) {

        /** This island in {@code size}, if it comes in that size. */
        public Optional<Form> form(int size) {
            return forms.stream().filter(f -> f.size() == size).findFirst();
        }

        boolean oneBuilding() {
            return ONE_BUILDING.contains(group);
        }
    }

    /**
     * One size of an island (0 = normal, 1 = large, 2 = huge), which is a theme of its own.
     *
     * @param heights the codes of its {@link HeightBand}s
     * @param alwaysBuilding whether the normal game never leaves its building out
     * @param finds every small thing to find that there is, also those that never come here by themselves
     * @param shapes which shapes can come in each of its {@link BiomeOption}s, and under an empty string which ones can come at all.
     *               Empty for an island that always looks the same
     */
    public record Form(Id theme, int size, String sizeName, String fullName, List<BiomeOption> biomes,
                       List<BuildingOption> buildings, List<String> heights, boolean alwaysBuilding, List<FindOption> finds,
                       Map<String, Set<IslandShape>> shapes) {

        public Optional<BiomeOption> biome(String id) {
            return biomes.stream().filter(b -> b.id().equals(id)).findFirst();
        }

        public Optional<BuildingOption> building(String id) {
            return buildings.stream().filter(b -> b.id().equals(id)).findFirst();
        }

        public Optional<FindOption> find(String id) {
            return finds.stream().filter(f -> f.id().equals(id)).findFirst();
        }
    }

    /** What the things in the lists have in common. */
    public sealed interface Option permits BiomeOption, BuildingOption, FindOption {
        String id();

        String name();

        /** The mod it comes from or needs, or an empty string. */
        String mod();

        /** The dimension it only works in, if that isn't the island's own. Otherwise an empty string. */
        String dimension();
    }

    /** A biome that changes an island. {@code others} are the names of the biomes that change it the same way. */
    public record BiomeOption(String id, String name, String mod, List<String> others, String dimension) implements Option {}

    /**
     * A rare building of an island.
     *
     * @param needs the names of the biomes it only grows in, empty if it grows in every biome
     * @param fits which of the island's {@link BiomeOption}s those are
     */
    public record BuildingOption(String id, String name, String mod, List<String> needs, Set<String> fits,
                                 String dimension) implements Option {}

    /**
     * Something small to find on an island.
     *
     * @param comesHere whether it belongs on this island
     * @param notIn in which of the island's {@link BiomeOption}s it never comes all the same
     */
    public record FindOption(String id, String name, String mod, boolean comesHere, Set<String> notIn) implements Option {
        @Override
        public String dimension() {
            return "";
        }
    }

    /** What the menu has to know about the game it runs in. */
    public interface Surroundings {
        boolean hasMod(String modId);

        boolean hasBiome(String biome);

        /** Whether {@code biome} is {@code entry}, or is in it if that is a {@code #tag}. */
        boolean biomeFits(String biome, String entry);

        /** The mods and biomes that are really there. */
        static Surroundings of(HolderLookup.Provider registries) {
            return new Surroundings() {
                @Override
                public boolean hasMod(String modId) {
                    return Lookup.modLoaded(modId);
                }

                @Override
                public boolean hasBiome(String biome) {
                    return holder(biome).isPresent();
                }

                @Override
                public boolean biomeFits(String biome, String entry) {
                    return holder(biome).filter(h -> Lookup.biomeMatches(h, entry)).isPresent();
                }

                private Optional<? extends Holder<Biome>> holder(String biome) {
                    final var id = Ids.parse(biome);
                    return id == null ? Optional.empty() : registries.lookup(Registries.BIOME)
                            .flatMap(biomes -> biomes.get(ResourceKey.create(Registries.BIOME, id)));
                }
            };
        }
    }

    /** Where a theme stands in the menu. */
    private record Place(String group, String island, int size) {}

    /** Skyseed's theme files, read once and only when somebody uses the debug seed. */
    private static final class Files {
        static final Map<String, IslandTheme> THEMES = new TreeMap<>();
        static final Map<String, List<ThemeOverride>> PATCHES = new TreeMap<>();
        static final Map<String, Find> FINDS = read("find", Find.CODEC);
        static {
            read("theme", IslandTheme.CODEC).forEach((name, theme) -> {
                if (!name.startsWith("gametest/")) {
                    THEMES.put(name, theme);
                }
            });
            read("theme_override", ThemeOverride.CODEC).values().forEach(patch ->
                    PATCHES.computeIfAbsent(patch.target().path(), t -> new ArrayList<>()).add(patch));
        }

        private static <T> Map<String, T> read(String folder, Codec<T> codec) {
            final Map<String, T> out = new TreeMap<>();
            try {
                ThemeScanner.files(folder).forEach((name, json) -> codec.parse(JsonOps.INSTANCE, JsonParser.parseString(json))
                        .resultOrPartial(e -> Skyseed.LOGGER.warn("[skyseed] debug menu: {} '{}' can't be read: {}", folder, name, e))
                        .ifPresent(value -> out.put(name, value)));
            } catch (Exception e) {
                Skyseed.LOGGER.warn("[skyseed] debug menu: the {} files can't be read", folder, e);
            }
            return out;
        }
    }

    private DebugIslands() {}

    /** Whether {@code theme} is one of the islands in the menu. */
    public static boolean inMenu(Id theme) {
        return theme.namespace().equals(Skyseed.MODID) && Files.THEMES.containsKey(theme.path())
                && available(place(theme.path()), Lookup::modLoaded);
    }

    /** "Large Forest", for a theme's name or a theme that isn't there any more. */
    static String fullName(Id theme) {
        final Place place = place(theme.path());
        final long sizes = Files.THEMES.keySet().stream().filter(other -> place(other).island().equals(place.island())).count();
        return DebugTexts.fullName(place.island(), place.size(), sizes > 1);
    }

    /** All islands, in the menu's order, with what is there in {@code around}. */
    public static List<Island> all(Surroundings around) {
        final Map<String, List<Form>> forms = new LinkedHashMap<>();
        final Map<String, String> groups = new LinkedHashMap<>();
        Files.THEMES.keySet().stream()
                .filter(theme -> available(place(theme), around::hasMod))
                .sorted(Comparator.comparingInt((String theme) -> order(place(theme))).thenComparingInt(theme -> place(theme).size()))
                .forEach(theme -> {
                    final Place place = place(theme);
                    groups.put(place.island(), place.group());
                    forms.computeIfAbsent(place.island(), i -> new ArrayList<>()).add(form(theme, place.size(), around));
                });
        return forms.entrySet().stream().map(e -> new Island(e.getKey(), DebugTexts.island(e.getKey()),
                groups.get(e.getKey()), List.copyOf(e.getValue()))).toList();
    }

    /** The one island and size of {@code theme}. */
    static Optional<Form> form(Id theme, Surroundings around) {
        return inMenu(theme) ? Optional.of(form(theme.path(), place(theme.path()).size(), around)) : Optional.empty();
    }

    private static Place place(String theme) {
        final int size = theme.startsWith("huge_") ? 2 : theme.endsWith("_large") ? 1 : 0;
        final String island = switch (size) {
            case 2 -> theme.substring("huge_".length());
            case 1 -> theme.substring(0, theme.length() - "_large".length());
            default -> theme.endsWith("_small") ? theme.substring(0, theme.length() - "_small".length()) : theme;
        };
        return new Place(GROUPS.entrySet().stream().filter(g -> g.getValue().contains(island)).map(Map.Entry::getKey)
                .findFirst().orElse(OTHER), island, size);
    }

    /** The place of an island in the menu; the ones the menu doesn't know come last, by name. */
    private static int order(Place place) {
        final List<String> known = GROUPS.values().stream().flatMap(List::stream).toList();
        final int at = known.indexOf(place.island());
        return at < 0 ? known.size() : at;
    }

    /** The meteorite seeds only exist together with AE2: without it, that island is an empty crater. */
    private static boolean available(Place place, Predicate<String> hasMod) {
        return !place.island().equals("meteorite") || hasMod.test("ae2");
    }

    private static Form form(String name, int size, Surroundings around) {
        final IslandTheme theme = Files.THEMES.get(name);
        final List<ThemeOverride> patches = Files.PATCHES.getOrDefault(name, List.of());
        final List<BiomeOverride> bands = Stream.concat(theme.biomeOverrides().stream(),
                patches.stream().flatMap(p -> p.patch().biomeOverrides().stream())).toList();
        final List<RareStructure> rares = Stream.concat(theme.rareStructures().stream(),
                patches.stream().flatMap(p -> p.patch().rareStructures().stream())).toList();

        final List<BiomeOption> biomes = biomes(theme, bands, rares, around);
        final List<BuildingOption> buildings = new ArrayList<>();
        for (final RareStructure rare : rares) {
            building(theme, rare, biomes, around).ifPresent(buildings::add);
        }
        if (theme.ladderShaft().filter(shaft -> shaft.waterfallChance() > 0f).isPresent()) {
            buildings.add(new BuildingOption(DebugChoice.WATERFALL, DebugTexts.building(DebugChoice.WATERFALL), "",
                    List.of(), Set.of(), ""));
        }
        final boolean always = rares.stream().anyMatch(rare -> rare.dimension().isEmpty()
                && theme.rareStructureChance().orElse(rare.chance()) >= 1f);
        return new Form(Id.of(Skyseed.MODID + ":" + name), size, DebugTexts.size(place(name).island(), size),
                fullName(Id.of(Skyseed.MODID + ":" + name)), sorted(biomes), sorted(buildings),
                HeightBand.of(bands).stream().map(HeightBand::code).toList(), always, finds(name, theme, biomes, around),
                always || !IslandGenerator.mayHaveShape(theme) ? Map.of() : shapes(theme, bands, biomes, around));
    }

    /** Which shapes can come where. Only what can never come is left out: the height and the dice say which bands really count. */
    private static Map<String, Set<IslandShape>> shapes(IslandTheme theme, List<BiomeOverride> bands, List<BiomeOption> biomes,
                                                        Surroundings around) {
        final Map<String, Set<IslandShape>> out = new HashMap<>();
        out.put("", bands.stream().filter(band -> band.dimension().filter(d -> !theme.baseValidIn(d)).isEmpty())
                .flatMap(band -> shapes(theme, Optional.of(band))).collect(Collectors.toSet()));
        shapes(theme, Optional.empty()).forEach(out.get("")::add);
        for (final BiomeOption biome : biomes) {
            final Set<IslandShape> here = new HashSet<>();
            boolean certain = false; // whether one of the bands so far is certain to count
            for (final BiomeOverride band : bands) {
                if (!certain && elsewhere(theme, band.dimension()).equals(biome.dimension())
                        && (band.biomes().isEmpty() || band.biomes().stream().anyMatch(entry -> around.biomeFits(biome.id(), entry)))) {
                    shapes(theme, Optional.of(band)).forEach(here::add);
                    certain = band.minY().isEmpty() && band.maxY().isEmpty();
                }
            }
            if (!certain) {
                shapes(theme, Optional.empty()).forEach(here::add);
            }
            out.put(biome.id(), here);
        }
        return out;
    }

    /** What can come where {@code band} counts, or the island's own values if there is none. The same rules as the generator's. */
    private static Stream<IslandShape> shapes(IslandTheme theme, Optional<BiomeOverride> band) {
        final boolean home = band.flatMap(BiomeOverride::dimension).filter(d -> !theme.baseValidIn(d)).isEmpty();
        final int radius = band.flatMap(BiomeOverride::shape).or(() -> home ? Optional.of(theme.shape()) : Optional.empty())
                .map(shape -> shape.radius().max()).orElse(0);
        final Optional<Pond> pond = band.flatMap(BiomeOverride::pond).or(() -> home ? theme.pond() : Optional.empty());
        final boolean always = pond.filter(p -> p.chance() >= 1).isPresent();
        final boolean runs = (always || pond.isEmpty()) && band.flatMap(BiomeOverride::waterfalls).filter(falls -> falls > 0).isPresent()
                || always && pond.get().isRiver() && pond.get().river().isEmpty();
        return radius < IslandShape.LEAST_RADIUS || runs ? Stream.of(IslandShape.ORDINARY) : IslandShape.options(always).stream();
    }

    /**
     * The biomes that change an island: one for every band of biomes, and the ones a rare building needs. Not every biome
     * of a band, because they all give the same island.
     */
    private static List<BiomeOption> biomes(IslandTheme theme, List<BiomeOverride> bands, List<RareStructure> rares,
                                            Surroundings around) {
        final Map<String, BiomeOption> found = new LinkedHashMap<>();
        final Map<BiomeOverride, String> shownAs = new LinkedHashMap<>();
        for (final BiomeOverride band : bands) {
            band.biomes().stream().map(DebugIslands::biomeIn).flatMap(Optional::stream).filter(around::hasBiome).findFirst()
                    .ifPresent(biome -> {
                        shownAs.put(band, biome);
                        final List<String> others = band.biomes().stream()
                                .filter(entry -> !biomeIn(entry).equals(Optional.of(biome))).map(DebugTexts::biome).distinct().toList();
                        found.putIfAbsent(biome, biome(biome, others, elsewhere(theme, band.dimension())));
                    });
        }
        // A building that needs a biome which looks like the rest of the island, or like the others of its band.
        for (final RareStructure rare : rares) {
            rare.biomes().stream().filter(entry -> !entry.startsWith("#")).filter(around::hasBiome)
                    .forEach(biome -> found.putIfAbsent(biome, biome(biome, List.of(), "")));
        }
        for (final RareStructure rare : rares) {
            if (rare.biomes().isEmpty()) {
                continue;
            }
            shownAs.forEach((band, shown) -> {
                if (band.dimension().isEmpty() && !fits(rare, shown, around)) {
                    band.biomes().stream().filter(entry -> !entry.startsWith("#") && !found.containsKey(entry))
                            .filter(around::hasBiome).filter(biome -> fits(rare, biome, around)).findFirst()
                            .ifPresent(biome -> found.put(biome, biome(biome, List.of(), "")));
                }
            });
        }
        return List.copyOf(found.values());
    }

    private static BiomeOption biome(String biome, List<String> others, String dimension) {
        return new BiomeOption(biome, DebugTexts.biome(biome), DebugTexts.mod(Id.of(biome).namespace()), others, dimension);
    }

    /** The biome an entry stands for: itself, or the one a tag like {@code #minecraft:is_taiga} is named after. */
    private static Optional<String> biomeIn(String entry) {
        if (!entry.startsWith("#")) {
            return Optional.of(entry);
        }
        final Id tag = Id.of(entry.substring(1));
        return tag.path().startsWith("is_") ? Optional.of(tag.namespace() + ":" + tag.path().substring("is_".length())) : Optional.empty();
    }

    private static boolean fits(RareStructure rare, String biome, Surroundings around) {
        return rare.biomes().stream().anyMatch(entry -> around.biomeFits(biome, entry));
    }

    /** @return empty if a mod it needs isn't there */
    private static Optional<BuildingOption> building(IslandTheme theme, RareStructure rare, List<BiomeOption> biomes,
                                                     Surroundings around) {
        final Id pool = rare.jigsaw().pool();
        final Set<String> mods = new LinkedHashSet<>(rare.requires());
        if (!pool.namespace().equals(Skyseed.MODID) && !pool.namespace().equals("minecraft")) {
            mods.add(pool.namespace());
        }
        if (!mods.stream().allMatch(around::hasMod)) {
            return Optional.empty();
        }
        // "Ocean" says enough where both the oceans and the deep oceans are meant.
        final List<String> needs = rare.biomes().stream()
                .filter(entry -> !entry.contains("deep_") || !rare.biomes().contains(entry.replace("deep_", "")))
                .map(DebugTexts::biome).distinct().toList();
        final Set<String> fits = biomes.stream().map(BiomeOption::id).filter(biome -> fits(rare, biome, around))
                .collect(Collectors.toUnmodifiableSet());
        return Optional.of(new BuildingOption(pool.value(), DebugTexts.building(pool.value()),
                DebugTexts.mod(mods.stream().findFirst().orElse("")), needs, fits, elsewhere(theme, rare.dimension())));
    }

    /** Everything there is to find with the mods in {@code around}. */
    private static List<FindOption> finds(String island, IslandTheme theme, List<BiomeOption> biomes, Surroundings around) {
        final List<FindOption> out = new ArrayList<>();
        Files.FINDS.forEach((name, find) -> {
            if (find.requires().stream().allMatch(around::hasMod)) {
                final String id = Skyseed.MODID + ":" + name;
                out.add(new FindOption(id, DebugTexts.find(id), DebugTexts.mod(find.requires().stream().findFirst().orElse("")),
                        theme.baseValidIn(find.dimension()) && Finds.belongs(find, Id.of(Skyseed.MODID + ":" + island), theme),
                        biomes.stream().filter(biome -> !biome.dimension().isEmpty() && !biome.dimension().equals(find.dimension())
                                        || !find.biomes().isEmpty() && find.biomes().stream().noneMatch(e -> around.biomeFits(biome.id(), e)))
                                .map(BiomeOption::id).collect(Collectors.toUnmodifiableSet())));
            }
        });
        return sorted(out);
    }

    /** {@code dimension}, if that isn't one the island grows in anyway. */
    private static String elsewhere(IslandTheme theme, Optional<String> dimension) {
        return dimension.filter(d -> !theme.baseValidIn(d)).orElse("");
    }

    /** By name, with what comes from other mods last. */
    private static <T extends Option> List<T> sorted(List<T> options) {
        return options.stream().sorted(Comparator.comparing((T o) -> !o.mod().isEmpty()).thenComparing(Option::name)).toList();
    }
}
