package dev.gemberkoekje.skyseed.where;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.item.IslandSeedItem;
import dev.gemberkoekje.skyseed.where.Drops.Drop;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Amount;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Grown;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Page;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Row;
import dev.gemberkoekje.skyseed.where.WhereItGrows.When;
import dev.gemberkoekje.skyseed.worldgen.IslandContents;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Found;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Kind;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Look;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Spot;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Thing;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Works out {@link WhereItGrows} from the island files as they are in this world, with the additions of every mod and
 * pack. For every seed it looks at every biome and at every height where the island changes, and then says it in as few
 * lines as it can.
 */
public final class WhereFinder {
    /** The dimensions with the biomes that belong to them. */
    private static final Map<String, TagKey<Biome>> DIMENSIONS = new LinkedHashMap<>();
    static {
        DIMENSIONS.put("minecraft:overworld", BiomeTags.IS_OVERWORLD);
        DIMENSIONS.put("minecraft:the_nether", BiomeTags.IS_NETHER);
        DIMENSIONS.put("minecraft:the_end", BiomeTags.IS_END);
    }
    private static final String OVERWORLD = "minecraft:overworld";

    /** Chances that differ less than this many times count as the same: nobody throws a seed elsewhere for it. */
    private static final double ALIKE = 1.35;
    /** The same for how many of an item there are on average. */
    private static final double ALIKE_MANY = 2;
    /** In the order of the rows, averages this many times apart count as the same. */
    private static final double SAME_STEP = 1.2;
    /** On the page of a seed, chances up to this far apart count as the same island: the icons there don't show the chance. */
    private static final double SAME = 0.2;
    /** Something this seldom is luck. Nobody should go and look for it. */
    private static final double WORTH_SAYING = 0.02;
    /** A few biomes are named, also if they are most of what there is. */
    private static final int FEW = 3;

    private final RegistryAccess access;
    private final Drops drops;
    private final Map<String, List<Holder.Reference<Biome>>> biomes = new LinkedHashMap<>();
    private final Map<String, Item> seedsByTheme = new LinkedHashMap<>();
    private final List<Row> rows = new ArrayList<>();
    private final List<Page> pages = new ArrayList<>();

    private WhereFinder(MinecraftServer server) {
        this.access = server.registryAccess();
        this.drops = new Drops(server);
        DIMENSIONS.forEach((dimension, tag) -> biomes.put(dimension,
                Lookup.elements(Lookup.registry(access, Registries.BIOME)).filter(biome -> biome.is(tag)).toList()));
        for (final Item item : BuiltInRegistries.ITEM) {
            if (item instanceof IslandSeedItem seed && !(item instanceof DebugSeedItem)) {
                seedsByTheme.put(seed.theme().value(), item);
            }
        }
    }

    /** Everything that grows on the islands of this world. Takes a moment, so ask {@link WhereSync} if it is known already. */
    public static WhereItGrows find(MinecraftServer server) {
        final WhereFinder finder = new WhereFinder(server);
        finder.seedsByTheme.forEach((theme, seed) -> {
            final Id id = Id.of(theme);
            if (ExploreThemes.isAdaptive(id)) {
                finder.adaptive(seed, id);
                return;
            }
            final IslandTheme island = Themes.resolve(finder.access, id);
            if (island != null) {
                DIMENSIONS.keySet().forEach(dimension -> finder.survey(seed, island, dimension));
            }
        });
        return new WhereItGrows(finder.sorted(), List.copyOf(finder.pages));
    }

    /** A seed that grows what fits the biome: its page shows the seeds of those islands. */
    private void adaptive(Item seed, Id theme) {
        final String dimension = theme.path().contains("nether") ? "minecraft:the_nether" : OVERWORLD;
        final List<Holder.Reference<Biome>> here = biomes.get(dimension);
        final List<List<String>> islands = here.stream().map(biome -> ExploreThemes.options(theme, biome).stream().map(Id::value).toList()).toList();
        final Table table = new Table(dimension, !dimension.equals(OVERWORLD), here, List.of());
        islands.stream().flatMap(List::stream).distinct().filter(seedsByTheme::containsKey)
                .sorted(Comparator.comparingLong((String island) -> islands.stream().filter(there -> there.contains(island)).count()).reversed())
                .forEach(island -> islands.stream().filter(there -> there.contains(island)).map(List::size).distinct().sorted().forEach(among ->
                        table.describe((biome, height) -> islands.get(biome).contains(island) && islands.get(biome).size() == among).forEach(when ->
                                pages.add(new Page(seed, when, List.of(new Grown(seedsByTheme.get(island),
                                        new Amount(Spot.ISLAND, island, 1f / among, 1, 1, 1f / among))))))));
    }

    /** Adds the rows and pages of one seed in one dimension. */
    private void survey(Item seed, IslandTheme theme, String dimension) {
        // With the biomes where the seed fizzles. Nothing grows there, and without them it would say "in every biome" of the others.
        final List<Holder.Reference<Biome>> here = biomes.get(dimension);
        final List<Integer> steps = List.copyOf(IslandContents.steps(theme, dimension));
        final boolean say = !dimension.equals(OVERWORLD) || !theme.baseValidIn(OVERWORLD);
        final Table table = new Table(dimension, say, here, steps);

        // What the island is like in every biome, at every height.
        final Map<Kind, List<Look>> looks = new LinkedHashMap<>();
        final Kind[][] kinds = new Kind[here.size()][steps.size() + 1];
        for (int biome = 0; biome < here.size(); biome++) {
            for (int height = 0; height <= steps.size(); height++) {
                final Optional<Kind> kind = IslandContents.kind(theme, dimension, here.get(biome), table.lowest(height, -64));
                if (kind.isPresent()) {
                    kinds[biome][height] = kind.get();
                    looks.computeIfAbsent(kind.get(), k -> IslandContents.of(access, theme, dimension, k));
                }
            }
        }
        final Map<Kind, List<Grown>> grown = new LinkedHashMap<>();
        final Map<Item, Map<Kind, Amount>> items = new LinkedHashMap<>();
        looks.forEach((kind, all) -> {
            grown.put(kind, grown(all));
            amounts(all, thing -> drops.of(thing)).forEach((item, amount) ->
                    items.computeIfAbsent(item, i -> new LinkedHashMap<>()).put(kind, amount));
        });
        final Map<Kind, Long> size = Stream.of(kinds).flatMap(Stream::of).filter(Objects::nonNull)
                .collect(Collectors.groupingBy(kind -> kind, Collectors.counting()));
        final List<Page> found = new ArrayList<>();
        sameIslands(grown, size).forEach((everything, alike) -> table.describe((biome, height) -> alike.contains(kinds[biome][height]))
                .forEach(when -> found.add(new Page(seed, when, everything))));
        found.stream().sorted(Comparator.comparing((Page page) -> !page.when().biomes().isEmpty())
                .thenComparing(page -> page.when().lowest())).forEach(pages::add);
        items.forEach((item, amounts) -> alikeAmounts(amounts, size).forEach((amount, alike) ->
                table.describe((biome, height) -> alike.contains(kinds[biome][height]))
                        .forEach(when -> rows.add(new Row(item, List.of(seed), when, amount)))));
    }

    /** Puts the kinds of island with the same things on them together, if those are about as common. */
    private static Map<List<Grown>, Set<Kind>> sameIslands(Map<Kind, List<Grown>> grown, Map<Kind, Long> size) {
        final Map<List<Grown>, Set<Kind>> out = new LinkedHashMap<>();
        grown.keySet().stream().sorted(Comparator.comparing(size::get, Comparator.reverseOrder())).forEach(kind -> {
            final List<Grown> here = grown.get(kind);
            out.computeIfAbsent(out.keySet().stream().filter(there -> same(there, here)).findFirst().orElse(here),
                    there -> new HashSet<>()).add(kind);
        });
        return out;
    }

    private static boolean same(List<Grown> a, List<Grown> b) {
        final Map<Item, Float> chances = b.stream().collect(Collectors.toMap(Grown::item, grown -> grown.amount().chance()));
        return a.size() == b.size() && a.stream().allMatch(grown -> chances.containsKey(grown.item())
                && Math.abs(chances.get(grown.item()) - grown.amount().chance()) <= SAME);
    }

    /** Puts the kinds of island on which an item is about as common together, under the numbers of the commonest kind. */
    private static Map<Amount, Set<Kind>> alikeAmounts(Map<Kind, Amount> amounts, Map<Kind, Long> size) {
        final List<Kind> left = new ArrayList<>(amounts.keySet().stream()
                .filter(kind -> amounts.get(kind).chance() >= WORTH_SAYING)
                .sorted(Comparator.comparingDouble((Kind kind) -> -amounts.get(kind).average())).toList());
        final Map<Amount, Set<Kind>> out = new LinkedHashMap<>();
        while (!left.isEmpty()) {
            final Amount best = amounts.get(left.get(0));
            final List<Kind> alike = left.stream().filter(kind -> alike(amounts.get(kind), best) && amounts.get(kind).spot() == best.spot()
                    && amounts.get(kind).average() * ALIKE_MANY >= best.average()).toList();
            left.removeAll(alike);
            out.computeIfAbsent(amounts.get(alike.stream().max(Comparator.comparingLong(size::get)).orElseThrow()),
                    a -> new HashSet<>()).addAll(alike);
        }
        return out;
    }

    /** What to show for one kind of island: an icon for each thing on it, what you go there for first. */
    private List<Grown> grown(List<Look> looks) {
        return amounts(looks, thing -> drops.symbol(thing).map(item -> Map.of(item, Drop.ONE)).orElse(Map.of())).entrySet().stream()
                .filter(e -> e.getValue().chance() >= WORTH_SAYING)
                .map(e -> new Grown(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing((Grown g) -> g.amount().spot()).thenComparing(g -> -g.amount().odds().part()))
                .toList();
    }

    /** The chance of each item on an island that has one of these looks, if each thing on it gives what {@code gives} says. */
    private static Map<Item, Amount> amounts(List<Look> looks, Function<Thing, Map<Item, Drop>> gives) {
        final Map<Item, Map<Thing, Double>> parts = new LinkedHashMap<>();
        final Map<Item, Double> chances = new LinkedHashMap<>();
        final Map<Item, Double> averages = new HashMap<>();
        final Map<Thing, Found> found = new HashMap<>();
        for (final Look look : looks) {
            final Map<Item, Double> without = new HashMap<>();
            look.things().forEach((thing, there) -> {
                found.merge(thing, there, (a, b) -> new Found(a.chance(), a.number(), Math.min(a.least(), b.least()), Math.max(a.most(), b.most())));
                gives.apply(thing).forEach((item, each) -> {
                    final double chance = there.chance() * (each.chance() >= 1 ? 1 : 1 - Math.pow(1 - each.chance(), there.number()));
                    averages.merge(item, look.share() * there.chance() * there.number() * each.number(), Double::sum);
                    without.merge(item, 1 - chance, (a, b) -> a * b);
                    parts.computeIfAbsent(item, i -> new LinkedHashMap<>()).merge(thing, look.share() * chance, Double::sum);
                });
            });
            without.forEach((item, not) -> chances.merge(item, look.share() * (1 - not), Double::sum));
        }
        final Map<Item, Amount> out = new LinkedHashMap<>();
        chances.forEach((item, chance) -> {
            final Thing main = parts.get(item).entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
            out.put(item, new Amount(main.spot(), name(main), (float) Math.min(1, chance), found.get(main).least(), found.get(main).most(),
                    averages.get(item).floatValue()));
        });
        return out;
    }

    private static String name(Thing thing) {
        return thing.mob().map(mob -> EntityType.getKey(mob).toString()).orElseGet(() -> Lookup.blockId(thing.block().getBlock()));
    }

    /**
     * All rows, the island that gives the most of the item first. Not the best chance: a witch is always there, but four
     * islands out of five with a few veins of redstone are worth much more. The sizes of one island share a row where they
     * are alike.
     */
    private List<Row> sorted() {
        record Same(Item item, String island, When when, Spot spot) {}
        final Map<Item, String> islands = new HashMap<>();
        seedsByTheme.forEach((theme, seed) -> islands.put(seed, theme.replace("huge_", "").replace("_large", "").replace("_small", "")));
        final Map<Same, List<Row>> out = new LinkedHashMap<>();
        for (final Row row : rows) {
            final List<Row> sizes = out.computeIfAbsent(new Same(row.item(), islands.get(row.seeds().get(0)), row.when(), row.amount().spot()),
                    same -> new ArrayList<>());
            final int alike = IntStream.range(0, sizes.size()).filter(i -> alike(sizes.get(i).amount(), row.amount())).findFirst().orElse(-1);
            if (alike < 0) {
                sizes.add(row);
            } else {
                sizes.set(alike, together(sizes.get(alike), row));
            }
        }
        return out.values().stream().flatMap(List::stream).sorted(Comparator
                .comparingLong((Row row) -> -Math.round(Math.log(Math.max(1e-6, row.amount().average())) / Math.log(SAME_STEP)))
                .thenComparing(row -> !row.when().biomes().isEmpty())
                .thenComparing(row -> !row.when().except().isEmpty())
                .thenComparing(row -> !row.when().dimension().isEmpty())).toList();
    }

    private static boolean alike(Amount a, Amount b) {
        return Math.max(a.chance(), b.chance()) <= ALIKE * Math.min(a.chance(), b.chance());
    }

    /** Two sizes of an island in one row, which promises no more than what the poorest of them gives: that is the small one. */
    private static Row together(Row a, Row b) {
        final Amount least = b.amount().average() < a.amount().average() ? b.amount() : a.amount();
        return new Row(a.item(), Stream.concat(a.seeds().stream(), b.seeds().stream()).toList(), a.when(), new Amount(least.spot(),
                least.source(), Math.min(a.amount().chance(), b.amount().chance()), least.least(), least.most(), least.average()));
    }

    /** A dimension's biomes against the heights at which an island changes. */
    private record Table(String dimension, boolean say, List<Holder.Reference<Biome>> biomes, List<Integer> steps) {

        /** A height that belongs to the {@code height}th part, counted from below. */
        private int lowest(int height, int otherwise) {
            return height > 0 ? steps.get(height - 1) : steps.isEmpty() ? otherwise : Math.min(otherwise, steps.get(0) - 1);
        }

        /** Says in as few parts as possible where {@code here} is true, for a biome and a height by their number. */
        private List<When> describe(BiPredicate<Integer, Integer> here) {
            final Map<BitSet, List<Integer>> byHeights = new LinkedHashMap<>();
            for (int biome = 0; biome < biomes.size(); biome++) {
                final int b = biome;
                final BitSet heights = IntStream.rangeClosed(0, steps.size()).filter(h -> here.test(b, h))
                        .collect(BitSet::new, BitSet::set, BitSet::or);
                if (!heights.isEmpty()) {
                    byHeights.computeIfAbsent(heights, h -> new ArrayList<>()).add(biome);
                }
            }
            final List<When> out = new ArrayList<>();
            byHeights.forEach((heights, in) -> {
                final List<String> names = names(in);
                final List<String> others = names(IntStream.range(0, biomes.size()).boxed().filter(b -> !in.contains(b)).toList());
                final boolean most = others.isEmpty() || in.size() > FEW && in.size() > others.size();
                for (int from = heights.nextSetBit(0); from >= 0; from = heights.nextSetBit(heights.nextClearBit(from))) {
                    final int to = heights.nextClearBit(from);
                    out.add(new When(say ? dimension : "", from == 0 ? When.ANY_LOW : steps.get(from - 1),
                            to > steps.size() ? When.ANY_HIGH : steps.get(to - 1) - 1, most ? List.of() : names, most ? others : List.of()));
                }
            });
            return out;
        }

        private List<String> names(List<Integer> of) {
            return of.stream().map(b -> biomes.get(b).getRegisteredName()).toList();
        }
    }
}
