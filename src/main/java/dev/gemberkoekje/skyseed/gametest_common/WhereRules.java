package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.item.IslandSeedItem;
import dev.gemberkoekje.skyseed.where.WhereFinder;
import dev.gemberkoekje.skyseed.where.WhereItGrows;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Amount;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Page;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Row;
import dev.gemberkoekje.skyseed.where.WhereItGrows.When;
import dev.gemberkoekje.skyseed.where.WhereText;
import dev.gemberkoekje.skyseed.where.WhereView;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandContents;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Look;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Spot;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Thing;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.network.connection.ConnectionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** Tests of the list of what grows where, which JEI shows. Written once for both versions, see {@link WorldRules#TESTS}. */
public final class WhereRules {
    private WhereRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("where_it_grows_is_what_really_grows", WhereRules::theListSaysWhatReallyGrows);
        tests.put("where_it_grows_has_the_numbers_of_the_files", WhereRules::redstoneIsWhereTheIslandFilesSay);
        tests.put("where_it_grows_leaves_out_where_a_seed_fizzles", WhereRules::theListLeavesOutWhereASeedFizzles);
        tests.put("where_it_grows_knows_what_things_drop", WhereRules::theListKnowsWhatThingsDrop);
        tests.put("where_it_grows_has_a_page_for_every_seed", WhereRules::everySeedHasAPage);
        tests.put("where_it_grows_arrives_as_it_was_sent", WhereRules::theListArrivesAsItWasSent);
        tests.put("where_it_grows_fits_in_jei", WhereRules::whereItGrowsFitsInJei);
        return tests;
    }

    // --- What grows -------------------------------------------------------------------------------------------------

    /** How many islands to grow: a large one takes much longer. */
    private static final int ISLANDS = 60;
    private static final int LARGE_ISLANDS = 12;
    private static final int LARGE = 10;
    /**
     * Blocks that come with something on the list: the rest of the plant, the ground that a cactus or a mushroom needs, and
     * the stone under sand that would fall. And a broken bridge, which belongs to a building.
     */
    private static final Set<String> COMES_ALONG = Set.of("minecraft:cave_vines_plant", "minecraft:kelp_plant", "minecraft:tall_seagrass",
            "minecraft:weeping_vines_plant", "minecraft:twisting_vines_plant", "minecraft:podzol", "minecraft:red_sand",
            "minecraft:stone", "minecraft:sandstone", "minecraft:red_sandstone", "minecraft:oak_planks", "minecraft:oak_slab", "minecraft:oak_fence",
            "minecraft:crimson_planks", "minecraft:crimson_slab", "minecraft:crimson_fence");
    /** What the generator puts at the bottom of every pool. */
    private static final Set<String> BED = Set.of("minecraft:sand", "minecraft:gravel", "minecraft:clay");

    /** How many times more or fewer ore blocks there may be than the list says. Islands differ a lot in size. */
    private static final double ORES_OFF = 1.6;
    /** An ore on fewer islands than this says nothing about how much there is of it. */
    private static final int ENOUGH = 6;

    /** Grows many islands of every kind, and counts. */
    public static void theListSaysWhatReallyGrows(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<String> wrong = new ArrayList<>();
        int compared = 0;
        for (final Item item : BuiltInRegistries.ITEM) {
            if (!(item instanceof IslandSeedItem seed) || item instanceof DebugSeedItem || ExploreThemes.isAdaptive(seed.theme())) {
                continue;
            }
            final IslandTheme theme = Themes.resolve(level.registryAccess(), seed.theme());
            final boolean nether = theme.baseValidIn("minecraft:the_nether");
            if (!nether && !theme.baseValidIn("minecraft:overworld")) {
                continue; // the test world has no End
            }
            final ServerLevel there = nether ? level.getServer().getLevel(Level.NETHER) : level;
            final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of(nether ? "minecraft:nether_wastes" : "minecraft:plains"));
            if (there == null || theme.fizzlesIn(biome)) {
                continue;
            }
            compared++;
            final String dimension = Lookup.dimensionId(there.dimension());
            final List<Look> looks = IslandContents.of(level.registryAccess(), theme, dimension,
                    IslandContents.kind(theme, dimension, biome, HEIGHT).orElseThrow());
            final Map<String, Double> said = said(looks);
            final int islands = theme.shape().radius().max() > LARGE ? LARGE_ISLANDS : ISLANDS;
            final Map<String, Integer> blocks = new HashMap<>();
            final Map<String, Double> grown = grown(there, theme, biome, islands, blocks);
            ores(looks).forEach((ore, number) -> {
                final double with = grown.getOrDefault(ore, 0.0) * islands;
                final double counted = blocks.getOrDefault(ore, 0) / with;
                if (with >= ENOUGH && (counted > number * ORES_OFF || counted < number / ORES_OFF)) {
                    wrong.add(seed.theme() + " " + ore + ": said " + Math.round(number) + " blocks, grown " + Math.round(counted));
                }
            });
            // Chance decides over what grows on so few islands, so the count may be this far off, or miss something.
            final double luck = 2 / Math.sqrt(islands);
            final double seldom = 6.0 / islands;
            final Set<String> planted = planted(looks);
            Stream.concat(said.keySet().stream(), grown.keySet().stream()).distinct().filter(thing -> !COMES_ALONG.contains(thing)
                    && !planted.contains(thing)
                    && !(BED.contains(thing) && said.containsKey("minecraft:lava"))).forEach(thing -> {
                final double a = said.getOrDefault(thing, 0.0);
                final double b = grown.getOrDefault(thing, 0.0);
                if (Math.abs(a - b) > luck || Math.max(a, b) > seldom && Math.min(a, b) == 0) {
                    wrong.add(seed.theme() + " " + thing + ": said " + Math.round(a * 100) + "%, grown " + Math.round(b * 100) + "%");
                }
            });
        }
        helper.assertTrue(compared >= 40, "only " + compared + " islands to compare");
        helper.assertTrue(wrong.isEmpty(), "IslandContents and the islands that grow don't agree: " + wrong);
        helper.succeed();
    }

    private static final int HEIGHT = 60;

    private static Map<String, Double> said(List<Look> looks) {
        final Map<String, Double> out = new HashMap<>();
        for (final Look look : looks) {
            final Map<String, Double> without = new HashMap<>();
            look.things().forEach((thing, found) -> without.merge(name(thing), 1 - found.chance(), (a, b) -> a * b));
            without.forEach((thing, not) -> out.merge(thing, look.share() * (1 - not), Double::sum));
        }
        return out;
    }

    /** How many blocks there are of each ore on an island that has it. Not of blocks that are somewhere else too. */
    private static Map<String, Double> ores(List<Look> looks) {
        final Map<String, Double> out = new HashMap<>();
        looks.forEach(look -> look.things().forEach((thing, found) -> {
            if (thing.spot() == Spot.ORE) {
                out.merge(name(thing), look.share() * found.number(), Double::sum);
            }
        }));
        looks.stream().flatMap(look -> look.things().keySet().stream()).filter(thing -> thing.spot() != Spot.ORE)
                .forEach(thing -> out.remove(name(thing)));
        return out;
    }

    /** Trees and snow only come when the island is there, so they aren't in its plan. */
    private static Set<String> planted(List<Look> looks) {
        final Set<String> out = new HashSet<>(Set.of("minecraft:snow"));
        looks.stream().flatMap(look -> look.things().keySet().stream()).filter(thing -> thing.spot() == Spot.TREE)
                .forEach(thing -> out.add(name(thing)));
        return out;
    }

    private static Map<String, Double> grown(ServerLevel level, IslandTheme theme, Holder<Biome> biome, int islands,
                                             Map<String, Integer> blocks) {
        final Map<String, Double> out = new HashMap<>();
        for (int n = 0; n < islands; n++) {
            final IslandPlan plan = IslandGenerator.planIsland(level, new BlockPos(n * 512, HEIGHT, 0), theme, biome,
                    RandomSource.create(n * 7919L),
                    new DebugForce(DebugForce.NO_BUILDING, false).withShape(DebugForce.SHAPE_BY_CHANCE)); // as a thrown seed does
            plan.blocks().forEach(block -> blocks.merge(Lookup.blockId(block.state().getBlock()), 1, Integer::sum));
            final Set<String> here = new HashSet<>();
            plan.blocks().stream().map(block -> block.state().getBlock()).distinct().map(Lookup::blockId).filter(id -> !id.equals("minecraft:air"))
                    .forEach(here::add);
            plan.mobs().forEach(mob -> here.add(EntityType.getKey(mob.type()).toString()));
            plan.animals().forEach(mob -> here.add(EntityType.getKey(mob.type()).toString()));
            here.forEach(thing -> out.merge(thing, 1.0 / islands, Double::sum));
        }
        return out;
    }

    private static String name(Thing thing) {
        return thing.mob().map(mob -> EntityType.getKey(mob).toString()).orElseGet(() -> Lookup.blockId(thing.block().getBlock()));
    }

    // --- The list ---------------------------------------------------------------------------------------------------

    /**
     * The numbers of rocky.json and ancient.json, as the picture in QUESTPLAN.md has them. Those files say 2 to 4 veins, and the
     * largest of the small islands has room for twice as many.
     */
    public static void redstoneIsWhereTheIslandFilesSay(GameTestHelper helper) {
        final List<Row> rows = WhereFinder.find(helper.getLevel().getServer()).rows().stream()
                .filter(row -> row.item() == Items.REDSTONE).toList();
        final Row rocky = row(helper, rows, "skyseed:rocky_skyseed", When.ANY_LOW, 8);
        final Row ancient = row(helper, rows, "skyseed:ancient_skyseed", When.ANY_LOW, 20);
        final Row higher = row(helper, rows, "skyseed:ancient_skyseed", 21, 95);
        says(helper, rocky, "At height 8 or below", "In every biome", "9 in 10 islands", "2 to 8 veins");
        says(helper, ancient, "At height 20 or below", "In every biome", "8 in 10 islands", "2 to 8 veins");
        says(helper, higher, "At height 21 to 95", "In every biome", "Over half the islands", "2 to 8 veins");
        helper.assertTrue(rocky.seeds().size() == 3, "the sizes of a rocky island are alike, but the row has " + rocky.seeds());
        helper.assertTrue(rows.indexOf(rocky) < rows.indexOf(ancient) && rows.indexOf(ancient) < rows.indexOf(higher),
                "the island that gives the most doesn't come first");
        final Row witch = row(helper, rows, "skyseed:witch_hut_skyseed", When.ANY_LOW, When.ANY_HIGH);
        says(helper, witch, "At any height", "In every biome", "Every island", "1 × Witch");
        helper.assertTrue(rows.indexOf(witch) > rows.indexOf(higher), "one witch isn't a better place for redstone than a few veins");
        helper.succeed();
    }

    /** An End City only grows in the highlands and the midlands, a Bastion Remnant everywhere but in the basalt deltas. */
    public static void theListLeavesOutWhereASeedFizzles(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final WhereItGrows list = WhereFinder.find(level.getServer());
        final Set<String> wrong = new TreeSet<>();
        final Set<String> fizzle = new TreeSet<>();
        for (final Item item : BuiltInRegistries.ITEM) {
            final IslandTheme theme = item instanceof IslandSeedItem seed && !(item instanceof DebugSeedItem)
                    && !ExploreThemes.isAdaptive(seed.theme()) ? Themes.resolve(level.registryAccess(), seed.theme()) : null;
            if (theme == null || theme.fizzle().isEmpty()) {
                continue;
            }
            fizzle.add(Lookup.itemId(item));
            final List<When> said = Stream.concat(list.rows().stream().filter(row -> row.seeds().contains(item)).map(Row::when),
                    list.pages().stream().filter(page -> page.seed() == item).map(Page::when)).distinct().toList();
            helper.assertTrue(!said.isEmpty(), "the list says nothing about " + Lookup.itemId(item));
            for (final When when : said) {
                final var tag = switch (when.dimension()) {
                    case "minecraft:the_nether" -> BiomeTags.IS_NETHER;
                    case "minecraft:the_end" -> BiomeTags.IS_END;
                    default -> BiomeTags.IS_OVERWORLD;
                };
                Lookup.elements(Lookup.registry(level.registryAccess(), Registries.BIOME))
                        .filter(biome -> biome.is(tag) && theme.fizzlesIn(biome))
                        .map(Holder::getRegisteredName)
                        .filter(biome -> when.biomes().isEmpty() ? !when.except().contains(biome) : when.biomes().contains(biome))
                        .forEach(biome -> wrong.add(Lookup.itemId(item) + " in " + biome));
            }
        }
        helper.assertTrue(fizzle.containsAll(Set.of("skyseed:end_city_skyseed", "skyseed:bastion_skyseed")), "only these fizzle somewhere: " + fizzle);
        helper.assertTrue(wrong.isEmpty(), "the list says that these grow where they fizzle: " + wrong);
        helper.succeed();
    }

    private static Row row(GameTestHelper helper, List<Row> rows, String seed, int lowest, int highest) {
        final List<Row> found = rows.stream().filter(row -> Lookup.itemId(row.seeds().get(0)).equals(seed)
                && row.when().lowest() == lowest && row.when().highest() == highest && row.when().dimension().isEmpty()).toList();
        helper.assertTrue(found.size() == 1, "there should be one row for " + seed + " from " + lowest + " to " + highest + ", but: " + found);
        return found.get(0);
    }

    private static void says(GameTestHelper helper, Row row, String height, String biome, String chance, String amount) {
        final List<String> says = Stream.of(WhereText.height(row.when()), WhereText.biome(row.when()), WhereText.chance(row.amount()),
                WhereText.amount(row.amount())).map(Component::getString).toList();
        helper.assertTrue(says.equals(List.of(height, biome, chance, amount)), "the row says " + says);
    }

    public static void theListKnowsWhatThingsDrop(GameTestHelper helper) {
        final WhereItGrows list = WhereFinder.find(helper.getLevel().getServer());
        final Map<Item, String> expected = new LinkedHashMap<>();
        expected.put(Items.RAW_IRON, "minecraft:iron_ore");              // an ore gives what is in it
        expected.put(Items.IRON_ORE, "minecraft:iron_ore");              // or itself, with silk touch
        expected.put(Items.COBBLESTONE, "minecraft:stone");
        expected.put(Items.SHULKER_SHELL, "minecraft:shulker");          // a mob gives its loot
        expected.put(Items.MUTTON, "minecraft:sheep");
        expected.put(Items.WHITE_WOOL, "minecraft:sheep");
        expected.put(Items.SHEEP_SPAWN_EGG, "minecraft:sheep");          // which island a mob lives on
        expected.put(Items.SWEET_BERRIES, "minecraft:sweet_berry_bush"); // a plant counts as ripe
        expected.put(Items.AMETHYST_SHARD, "minecraft:budding_amethyst");
        expected.put(Items.CHERRY_LOG, "minecraft:cherry_log");          // a tree, of which only the feature is named
        expected.put(Items.LAVA_BUCKET, "minecraft:lava");
        expected.put(Items.CLAY, "minecraft:clay");
        expected.put(Items.OCHRE_FROGLIGHT, "");                         // only if a frog eats the magma cube
        expected.forEach((item, source) -> {
            final Set<String> sources = new HashSet<>();
            list.rows().stream().filter(row -> row.item() == item).forEach(row -> sources.add(row.amount().source()));
            helper.assertTrue(source.isEmpty() ? sources.isEmpty() : sources.contains(source), item + " comes from " + sources + ", not from " + source);
        });
        helper.succeed();
    }

    public static void everySeedHasAPage(GameTestHelper helper) {
        final WhereItGrows list = WhereFinder.find(helper.getLevel().getServer());
        // A Forest island looks different in nearly every biome that another mod adds, and then has a page for each.
        final long added = Lookup.elements(Lookup.registry(helper.getLevel().registryAccess(), Registries.BIOME))
                .filter(biome -> !biome.getRegisteredName().startsWith("minecraft:")).count();
        for (final Item item : BuiltInRegistries.ITEM) {
            if (item instanceof IslandSeedItem && !(item instanceof DebugSeedItem)) {
                final long pages = list.pages().stream().filter(page -> page.seed() == item && !page.grown().isEmpty()).count();
                helper.assertTrue(pages > 0, "nothing grows from " + item);
                helper.assertTrue(pages <= 30 + added, item + " has " + pages + " pages, and nobody reads those");
            }
        }
        helper.succeed();
    }

    public static void theListArrivesAsItWasSent(GameTestHelper helper) {
        final WhereItGrows list = WhereFinder.find(helper.getLevel().getServer());
        final RegistryFriendlyByteBuf paper = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE);
        WhereItGrows.CODEC.encode(paper, list);
        final int size = paper.readableBytes();
        helper.assertTrue(WhereItGrows.CODEC.decode(paper).equals(list), "another list came out");
        helper.assertTrue(size < 4_000_000, "the list is " + size + " bytes, which is a lot to send to everybody who joins");
        helper.succeed();
    }

    // --- How it looks -----------------------------------------------------------------------------------------------

    /** Draws every row in every language. Only names of seeds, biomes and mobs may be cut off: the tooltips have those. */
    public static void whereItGrowsFitsInJei(GameTestHelper helper) {
        final WhereItGrows list = WhereFinder.find(helper.getLevel().getServer());
        final Map<String, Set<String>> tooLong = new LinkedHashMap<>();
        for (final String language : List.of("en_us", "de_de", "es_es", "fr_fr", "nl_nl", "pt_br", "zh_cn")) {
            final Map<String, String> texts = SettingRules.texts(language);
            final Set<String> cut = new HashSet<>();
            for (final Row row : list.rows()) {
                final Sheet sheet = new Sheet(WhereView.WIDTH, WhereView.HEIGHT, 1);
                final Amount amount = row.amount();
                final String height = say(WhereText.height(row.when()), texts);
                final String biome = say(WhereText.biome(row.when()), texts);
                final String chance = say(WhereText.chance(amount), texts);
                final String much = say(WhereText.amount(amount), texts);
                WhereView.draw(sheet, say(WhereText.name(row.seeds().get(0)), texts), height, biome, chance, amount.chance(), much);
                helper.assertTrue(sheet.problems().isEmpty(), "a row is a mess in " + language + ": " + sheet.problems());
                Stream.of(height, chance, amount.spot() == Spot.MOB ? "" : much, row.when().biomes().isEmpty() ? biome : "")
                        .filter(text -> !text.isEmpty() && !text.equals(sheet.find(text).get(0).text())).forEach(cut::add);
            }
            if (!cut.isEmpty()) {
                tooLong.put(language, cut);
            }
        }
        helper.assertTrue(tooLong.isEmpty(), "these don't fit: " + tooLong);
        helper.succeed();
    }

    /** {@code text} in the language of {@code texts}, or in English where that has no text for it. */
    private static String say(Component text, Map<String, String> texts) {
        final StringBuilder out = new StringBuilder();
        if (text.getContents() instanceof TranslatableContents contents && texts.containsKey(contents.getKey())) {
            final Object[] args = Stream.of(contents.getArgs()).map(arg -> arg instanceof Component part ? say(part, texts) : arg).toArray();
            out.append(String.format(texts.get(contents.getKey()), args));
        } else {
            out.append(text.plainCopy().getString());
        }
        text.getSiblings().forEach(part -> out.append(say(part, texts)));
        return out.toString();
    }
}
