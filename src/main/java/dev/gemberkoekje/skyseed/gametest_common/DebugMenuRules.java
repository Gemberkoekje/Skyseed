package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.debugmenu.DebugChoice;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.Form;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.Island;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.Surroundings;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Button;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Kind;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Remark;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Row;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenuView;
import dev.gemberkoekje.skyseed.debugmenu.DebugTexts;
import dev.gemberkoekje.skyseed.entity.IslandSeedEntity;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.registry.ModDataComponents;
import dev.gemberkoekje.skyseed.registry.ModEntities;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.registry.ThemeScanner;
import dev.gemberkoekje.skyseed.registry.ThemeScanner.DebugSeedSpec;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
//? if >=26.1.2 {
/*import net.minecraft.util.ProblemReporter;*/
//?}
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
//? if >=26.1.2 {
/*import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;*/
//?}
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Tests of the debug seed with the menu. Written once for both Minecraft versions, see {@link WorldRules#TESTS}.
 *
 * <p>The menu has to be able to do everything that the old debug seeds could, one for every biome and building:
 * {@link #theMenuCoversEveryDebugSeed} compares it with the scan those were made from.
 */
public final class DebugMenuRules {
    private static final Id STREETS = Id.of("skyseed:debug_streets");

    private DebugMenuRules() {}

    // --- What the menu offers ---------------------------------------------------------------------------------------

    public static void theMenuCoversEveryDebugSeed(GameTestHelper helper) {
        // Every old debug seed must have a combination of clicks that grows exactly the same. It is checked as if all mods
        // were there, because those seeds existed without them too.
        final ServerLevel level = helper.getLevel();
        final Set<DebugChoice> clickable = clickable(DebugIslands.all(everything(level)));
        final List<DebugSeedSpec> specs = ThemeScanner.scan();
        helper.assertTrue(specs.size() > 500, "the scan only finds " + specs.size() + " debug seeds");
        // It must find every kind, also what a theme_override adds (the biomes of Biomes We've Gone are only in those).
        helper.assertTrue(specs.stream().anyMatch(s -> s.forcedRare() >= 0) && specs.stream().anyMatch(DebugSeedSpec::forcedWaterfall)
                        && specs.stream().anyMatch(s -> s.forcedBiome() != null && s.forcedBiome().namespace().equals("biomeswevegone")),
                "the scan misses a kind of debug seed");
        final Set<String> gaps = new TreeSet<>();
        for (final DebugSeedSpec spec : specs) {
            final Id theme = Id.of("skyseed:" + spec.baseTheme());
            String building = spec.forcedWaterfall() ? DebugChoice.WATERFALL : "";
            if (spec.forcedRare() >= 0) {
                final List<RareStructure> rares = Themes.resolve(level.registryAccess(), theme).rareStructures();
                building = rares.get(spec.forcedRare()).jigsaw().pool().value();
                // The menu knows a building by its pool, so an island can't have two of the same.
                final String pool = building;
                if (rares.stream().filter(rare -> rare.jigsaw().pool().value().equals(pool)).count() != 1) {
                    gaps.add(spec.id() + " (its building is on the island twice)");
                }
            }
            final DebugChoice same = new DebugChoice(theme, spec.forcedBiome() == null ? "" : spec.forcedBiome().value(), building, "");
            if (!clickable.contains(same)) {
                gaps.add(spec.id());
            }
        }
        // And what the scan doesn't list: the street test, and every normal seed that has an island of its own. (Wild,
        // for one, only picks one of the others.)
        Stream.concat(ModItems.SEEDS.keySet().stream().map(name -> Id.of("skyseed:" + name)), Stream.of(STREETS))
                .filter(theme -> Themes.resolve(level.registryAccess(), theme) != null)
                .filter(theme -> !clickable.contains(new DebugChoice(theme, "", "", ""))).forEach(theme -> gaps.add(theme.value()));
        helper.assertTrue(gaps.isEmpty(), "the menu can't do what these " + gaps.size() + " seeds do: " + gaps);
        helper.succeed();
    }

    public static void theMenuOffersWhatIsThere(GameTestHelper helper) {
        // With the mods that are really installed: the server accepts everything that can be clicked, and nothing that
        // could grow is missing.
        final ServerLevel level = helper.getLevel();
        final List<Island> islands = DebugIslands.all(Surroundings.of(level.registryAccess()));
        final Set<DebugChoice> clickable = clickable(islands);
        final Set<String> wrong = new TreeSet<>();
        for (final DebugChoice choice : clickable) {
            final Optional<DebugForce> force = choice.force(level.registryAccess());
            if (force.isEmpty()) {
                wrong.add(choice + " is refused");
            } else if (force.get().rareIndex() >= 0 && !Themes.resolve(level.registryAccess(), choice.theme()).rareStructures()
                    .get(force.get().rareIndex()).jigsaw().pool().value().equals(choice.building())) {
                wrong.add(choice + " grows another building");
            }
        }
        final Set<Id> finds = Finds.all(level.registryAccess()).entrySet().stream().filter(find -> find.getValue().requiresPresent())
                .map(Map.Entry::getKey).collect(Collectors.toSet());
        for (final Island island : islands) {
            for (final Form form : island.forms()) {
                for (final Id find : finds) {
                    if (!clickable.contains(new DebugChoice(form.theme(), "", "", "", find.value()))) {
                        wrong.add(form.theme() + " lacks the find " + find);
                    }
                }
                for (final RareStructure rare : Themes.resolve(level.registryAccess(), form.theme()).rareStructures()) {
                    if (rare.requiresPresent() && Lookup.hasTemplatePool(level.registryAccess(), rare.jigsaw().pool())
                            && form.building(rare.jigsaw().pool().value()).isEmpty()) {
                        wrong.add(form.theme() + " lacks " + rare.jigsaw().pool());
                    }
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong with the menu: " + wrong);
        helper.succeed();
    }

    public static void theMenuNamesEverythingApart(GameTestHelper helper) {
        // Two lines with the same name on one island, or a text that is missing from the language file.
        final Set<String> wrong = new TreeSet<>();
        for (final Island island : DebugIslands.all(everything(helper.getLevel()))) {
            for (final Form form : island.forms()) {
                final Set<String> biomes = new HashSet<>();
                form.biomes().stream().filter(b -> !biomes.add(b.name() + b.mod())).forEach(b -> wrong.add(form.fullName() + ": " + b.name()));
                final Set<String> buildings = new HashSet<>();
                form.buildings().stream().filter(b -> !buildings.add(b.name())).forEach(b -> wrong.add(form.fullName() + ": " + b.name()));
                final Set<String> finds = new HashSet<>();
                form.finds().stream().filter(f -> !finds.add(f.name())).forEach(f -> wrong.add(form.fullName() + ": " + f.name()));
                Stream.of(form.biomes(), form.buildings(), form.finds()).flatMap(List::stream).map(o -> o.name() + o.mod())
                        .filter(name -> name.isBlank() || name.contains("debug_menu") || name.contains("_")).forEach(wrong::add);
            }
            helper.assertTrue(!island.group().equals("other"), island.name() + " has no place in the menu yet, see DebugIslands.GROUPS");
        }
        helper.assertTrue(wrong.isEmpty(), "these names can't stay: " + wrong);
        helper.succeed();
    }

    /** Everything that can be chosen by clicking, starting from a new seed each time. */
    private static Set<DebugChoice> clickable(List<Island> islands) {
        final Set<DebugChoice> out = new HashSet<>();
        final int islandCount = choices(new DebugMenu(islands, DebugChoice.DEFAULT).islandRows()).size();
        for (int i = 0; i < islandCount; i++) {
            for (int size = 0; size < 3; size++) {
                final int island = i;
                final int button = size;
                final Supplier<DebugMenu> start = () -> {
                    final DebugMenu menu = new DebugMenu(islands, DebugChoice.DEFAULT);
                    choices(menu.islandRows()).get(island).click().run();
                    if (menu.sizes().get(button).enabled()) {
                        menu.sizes().get(button).click().run();
                    }
                    return menu;
                };
                if (!start.get().sizes().get(size).enabled()) {
                    continue;
                }
                out.add(start.get().choice());
                for (int f = 0; f < choices(start.get().findRows()).size(); f++) {
                    final DebugMenu menu = start.get();
                    choices(menu.findRows()).get(f).click().run();
                    out.add(menu.choice());
                }
                final int biomes = choices(start.get().biomeRows()).size();
                final int buildings = choices(start.get().buildingRows()).size();
                for (int b = 0; b < Math.max(1, biomes); b++) {
                    for (int r = 0; r < Math.max(1, buildings); r++) {
                        final DebugMenu menu = start.get();
                        if (b < biomes) {
                            choices(menu.biomeRows()).get(b).click().run();
                        }
                        // A biome of another size moves the menu to that size, which has a list of its own.
                        final List<Row> rows = choices(menu.buildingRows());
                        if (r < rows.size()) {
                            rows.get(r).click().run();
                        }
                        out.add(menu.choice());
                        for (int one = 0; one < menu.switches().size(); one++) {
                            for (int s = 0; s < 8 && menu.switches().get(one).enabled(); s++) {
                                menu.switches().get(one).click().run();
                                out.add(menu.choice());
                            }
                        }
                    }
                }
            }
        }
        return out;
    }

    /** A game with every mod Skyseed knows. */
    private static Surroundings everything(ServerLevel level) {
        final Surroundings real = Surroundings.of(level.registryAccess());
        return new Surroundings() {
            @Override
            public boolean hasMod(String modId) {
                return true;
            }

            @Override
            public boolean hasBiome(String biome) {
                return true;
            }

            @Override
            public boolean biomeFits(String biome, String entry) {
                return real.biomeFits(biome, entry) || biome.equals(entry)
                        || entry.startsWith("#") && biome.equals(entry.substring(1).replace(":is_", ":"));
            }
        };
    }

    private static List<Row> choices(List<Row> rows) {
        return rows.stream().filter(row -> row.kind() == Kind.CHOICE).toList();
    }

    // --- How it behaves ---------------------------------------------------------------------------------------------

    public static void theMenuSaysWhatIsNotNormal(GameTestHelper helper) {
        final Talk menu = new Talk(helper);
        menu.building("Graveyard").biome("Taiga").says("Forest", "Graveyard in Taiga", "");
        menu.note(menu.menu.buildingRows(), "Evoker's Cell", "not normal", true);
        menu.building("Evoker's Cell").says("Forest", "Evoker's Cell in Taiga",
                "Not possible in the normal game: Evoker's Cell only grows in Dark Forest biomes.");
        menu.biome("Where I throw it").says("Forest", "Evoker's Cell", "In the normal game it only grows in Dark Forest biomes.");
        menu.note(menu.menu.buildingRows(), "Trail Ruins", "Taiga only", false);
        menu.building("By chance, as normal").biome("Warped Forest")
                .says("Forest", "Warped Forest", "Throw it in the Nether. Elsewhere the biome does nothing.");
        menu.building("Graveyard").says("Forest", "Graveyard in Warped Forest",
                "Not possible in the normal game: no building grows on this island in the Nether.");
        // A building that only the large island has takes the menu there.
        menu.building("By chance, as normal").biome("Taiga").note(menu.menu.buildingRows(), "Jungle Temple", "large only", false);
        menu.building("Jungle Temple").says("Large Forest", "Jungle Temple in Taiga",
                "Not possible in the normal game: Jungle Temple only grows in Jungle biomes.");
        helper.assertTrue(DebugTexts.seedName(menu.menu.choice()).getString().equals("Debug: Large Forest (Jungle Temple in Taiga)"),
                "the seed is called " + DebugTexts.seedName(menu.menu.choice()).getString());
        menu.island("Aquatic").building("Impaled Boat").biome("Ocean").says("Large Aquatic", "Impaled Boat in Ocean",
                "Not possible in the normal game: Impaled Boat only grows in Frozen Ocean and Cold Ocean.");
        menu.biome("Cold Ocean").says("Large Aquatic", "Impaled Boat in Cold Ocean", "");
        menu.island("Piglin Trading Post").building("Abandoned House").says("Piglin Trading Post", "Abandoned House",
                "In the normal game it only grows if you throw this seed in the Overworld.");
        menu.island("Explore").building("None").says("Explore", "no building",
                "Not possible in the normal game: this island always has its building.");
        // Something to find goes with everything, but doesn't come everywhere by itself.
        menu.menu.startOver();
        menu.find("Camp").says("Forest", "to find: Camp", "");
        menu.building("Graveyard").biome("Taiga").says("Forest", "Graveyard in Taiga, to find: Camp", "");
        helper.assertTrue(DebugTexts.seedName(menu.menu.choice()).getString().equals("Debug: Forest (Graveyard in Taiga, to find: Camp)"),
                "the seed is called " + DebugTexts.seedName(menu.menu.choice()).getString());
        menu.building("By chance, as normal").biome("Warped Forest").says("Forest", "Warped Forest, to find: Camp",
                "Not possible in the normal game: Camp never comes here.");
        menu.island("Witch Hut").says("Witch Hut", "to find: Camp", "Not possible in the normal game: Camp never comes here.");
        menu.note(menu.menu.findRows(), "Camp", "not normal", true);
        menu.note(menu.menu.findRows(), "Lantern Post", "", false);
        menu.find("None").says("Witch Hut", "nothing to find", "");
        menu.menu.startOver();
        menu.says("Forest", "As a normal seed would grow it", "");
        // An island with one building has nothing to choose, and the street test is in the menu.
        menu.island("Witch Hut");
        helper.assertTrue(menu.menu.buildingRows().get(0).text().equals("This island always has its building."), "the witch hut offers buildings");
        menu.island("Street Test").says("Street Test", "As a normal seed would grow it", "");
        helper.assertTrue(menu.menu.choice().theme().equals(STREETS), "Street Test is not the street test");
        helper.succeed();
    }

    public static void theMenuFindsAndCombines(GameTestHelper helper) {
        final Talk menu = new Talk(helper);
        menu.type("graveyard");
        final Row first = menu.menu.searchRows().get(0);
        helper.assertTrue(first.text().equals("Graveyard") && first.note().equals("Forest island"), "first came " + first);
        menu.type("taiga graveyard");
        final List<Row> both = menu.menu.searchRows();
        helper.assertTrue(both.stream().anyMatch(row -> row.text().equals("Graveyard in Taiga")), "no graveyard in a taiga: " + both);
        menu.type("jungle temple taiga");
        final List<Row> odd = menu.menu.searchRows();
        helper.assertTrue(odd.get(odd.size() - 1).warn(), "what isn't normal should come last: " + odd);
        // From a building to a biome.
        menu.type("witch");
        final String matches = menu.menu.searchRows().size() + " matches";
        menu.tabs(matches, "Add a biome (off)", "Add a building (off)", "Add something to find (off)");
        menu.found("Witch Hut", "Large Forest island").says("Large Forest", "Witch Hut", menu.remark());
        menu.tabs(matches, "Add a biome", "Building: Witch Hut", "Add something to find");
        menu.tab("Add a biome");
        helper.assertTrue(menu.menu.searchText().isEmpty() && menu.menu.searchHint().equals("Search a biome"), "the search box isn't ready for a biome");
        final List<String> biomes = menu.menu.searchRows().stream().map(Row::text).toList();
        helper.assertTrue(biomes.subList(0, 4).equals(List.of("Where I throw it", "Dark Forest", "Mangrove Swamp", "Swamp")),
                "the biomes that fit a witch hut should come first: " + biomes);
        menu.type("snowy taiga");
        final Row snowy = menu.menu.searchRows().get(0);
        helper.assertTrue(snowy.text().equals("Snowy Plains") && snowy.note().startsWith("also Snowy Taiga"), "a snowy taiga gives " + snowy);
        menu.type("nonsense");
        helper.assertTrue(menu.menu.searchRows().get(0).text().equals("Nothing found for this island."), "nonsense was found");
        menu.type("swamp");
        menu.found("Swamp", "").says("Large Forest", "Witch Hut in Swamp", "");
        menu.tab(matches);
        helper.assertTrue(menu.menu.searchText().equals("witch"), "the search is gone: " + menu.menu.searchText());
        menu.type("");
        helper.assertTrue(!menu.menu.searching(), "an empty search box still searches");
        menu.says("Large Forest", "Witch Hut in Swamp", "");
        // And from a biome to a building, also one that only another size has.
        menu.menu.startOver();
        menu.type("weeping witch");
        menu.found("Weeping Witch Forest", "Forest island");
        menu.tab("Add a building").found("Graveyard", "").says("Forest", "Graveyard in Weeping Witch Forest", "");
        menu.found("Witch Hut", "large only");
        helper.assertTrue(menu.menu.title().equals("Large Forest"), "the witch hut didn't bring its size: " + menu.menu.title());
        menu.found("None", "");
        menu.tabs(menu.menu.tabs().get(0).text(), "Biome: Weeping Witch Forest", "No building", "Add something to find");
        menu.tab("Add something to find").found("Balloon", "").says("Large Forest", "Weeping Witch Forest, no building, to find: Balloon", "");
        menu.tabs(menu.menu.tabs().get(0).text(), "Biome: Weeping Witch Forest", "No building", "To find: Balloon");
        // What there is to find is nearly everywhere, so it only comes on the island that was chosen or named.
        menu.menu.startOver();
        menu.island("Meadow");
        menu.type("balloon");
        helper.assertTrue(menu.menu.searchRows().stream().map(row -> row.text() + ", " + row.note()).toList().equals(List.of("Balloon, Meadow island")),
                "a balloon gives " + menu.menu.searchRows());
        menu.type("huge desert balloon");
        menu.found("Balloon", "Huge Desert island").says("Huge Desert", "to find: Balloon", "");
        menu.menu.startOver();
        menu.type("explore");
        menu.found("Explore", "");
        helper.assertTrue(menu.menu.tabs().get(1).text().equals("Same in every biome") && !menu.menu.tabs().get(1).enabled(),
                "Explore has biomes: " + menu.menu.tabs());
        helper.succeed();
    }

    public static void theMenuHasEveryShape(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final List<String> all = Stream.of(IslandShape.values()).map(IslandShape::code).toList();
        for (final Island island : DebugIslands.all(Surroundings.of(level.registryAccess()))) {
            for (final Form form : island.forms()) {
                final IslandTheme theme = Themes.resolve(level.registryAccess(), form.theme());
                final DebugMenu menu = new DebugMenu(List.of(island), new DebugChoice(form.theme(), "", "", ""));
                final List<String> offered = new ArrayList<>();
                for (int n = 0; n <= all.size() && !form.shapes().isEmpty(); n++) {
                    menu.switches().get(0).click().run();
                    offered.add(menu.choice().shape());
                }
                if (IslandGenerator.mayHaveShape(theme) && !form.alwaysBuilding()
                        ? !offered.equals(Stream.concat(all.stream(), Stream.of("")).toList()) : !offered.isEmpty()) {
                    wrong.add(form.theme() + " offers " + offered);
                }
                // What it calls impossible never comes, and what comes by chance is not called impossible.
                for (final Map.Entry<String, Set<IslandShape>> here : form.shapes().entrySet()) {
                    final Holder<Biome> biome = here.getKey().isEmpty() ? null : Lookup.biomeHolder(level.registryAccess(), Id.of(here.getKey()));
                    for (int n = 0; biome != null && n < (form.size() == 2 ? 1 : 3); n++) {
                        final BlockPos center = new BlockPos(900 * n, 120, 40);
                        final String dimension = form.biome(here.getKey()).map(DebugIslands.BiomeOption::dimension).filter(d -> !d.isEmpty()).orElse(theme.dimensions().get(0));
                        final IslandPlan plan = IslandGenerator.planIsland(level(level, dimension), center, theme, biome, RandomSource.create(n),
                                new DebugForce(DebugForce.NO_BUILDING, false).withShape(DebugForce.SHAPE_BY_CHANCE));
                        if (!here.getValue().contains(plan.shape())) {
                            wrong.add(form.theme() + " in " + here.getKey() + " is a " + plan.shape().code() + ", and the menu only knows " + here.getValue());
                        }
                    }
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong with the shapes in the menu: " + wrong);

        final Talk menu = new Talk(helper);
        menu.shape("Shape: ring").says("Forest", "shape: ring", "");
        helper.assertTrue(DebugTexts.seedName(menu.menu.choice()).getString().equals("Debug: Forest (shape: ring)"),
                "the seed is called " + DebugTexts.seedName(menu.menu.choice()).getString());
        menu.island("Aquatic").says("Aquatic", "shape: ring", "Not possible in the normal game: this island never has that shape here.");
        menu.shape("Shape: hanging points").says("Aquatic", "shape: hanging points", "");
        // An island with a building always has the ordinary shape.
        menu.island("Forest").building("Graveyard").says("Forest", "Graveyard", "");
        final Button off = menu.menu.switches().get(0);
        helper.assertTrue(off.text().equals("Shape: ordinary") && !off.enabled(), "beside a building there is a button '" + off.text() + "'");
        menu.building("None").shape("Shape: spiral").says("Forest", "no building, shape: spiral", "");
        menu.menu.startOver();
        helper.assertTrue(menu.menu.choice().shape().isEmpty(), "starting over keeps the shape");

        final Id forest = Id.of("skyseed:forest");
        final Optional<DebugForce> ring = new DebugChoice(forest, "", "", "", "", "ring").force(level.registryAccess());
        helper.assertTrue(ring.filter(force -> force.shape().equals("ring") && force.rareIndex() == DebugForce.NO_BUILDING).isPresent(),
                "whoever asks for a ring can get a building instead: " + ring);
        helper.assertTrue(new DebugChoice(forest, "", "", "", "", "").force(level.registryAccess())
                .filter(force -> force.shape().equals(DebugForce.SHAPE_BY_CHANCE)).isPresent(), "without a choice no shape comes by chance");
        helper.assertTrue(new DebugChoice(forest, "", "", "", "", "banana").force(level.registryAccess()).isEmpty(), "a shape that isn't there is taken");
        helper.succeed();
    }

    private static ServerLevel level(ServerLevel any, String dimension) {
        return Stream.of(Level.OVERWORLD, Level.NETHER, Level.END).filter(key -> Lookup.dimensionId(key).equals(dimension))
                .map(key -> any.getServer().getLevel(key)).findFirst().orElseThrow();
    }

    /** Clicks on the menu by the words on it. */
    private static final class Talk {
        private final GameTestHelper helper;
        private final DebugMenu menu;

        private Talk(GameTestHelper helper) {
            this.helper = helper;
            this.menu = new DebugMenu(DebugIslands.all(everything(helper.getLevel())), DebugChoice.DEFAULT);
        }

        private Talk click(List<Row> rows, String text, String note) {
            final Optional<Row> row = choices(rows).stream().filter(r -> r.text().equals(text) && r.note().startsWith(note)).findFirst();
            helper.assertTrue(row.isPresent(), "there is no '" + text + "' in " + rows.stream().map(Row::text).toList());
            row.get().click().run();
            return this;
        }

        private Talk island(String name) {
            return click(menu.islandRows(), name, "");
        }

        private Talk biome(String name) {
            return click(menu.biomeRows(), name, "");
        }

        private Talk building(String name) {
            return click(menu.buildingRows(), name, "");
        }

        private Talk find(String name) {
            return click(menu.findRows(), name, "");
        }

        /** Clicks on the shape until it says {@code text}. */
        private Talk shape(String text) {
            for (int n = 0; n <= IslandShape.values().length && !menu.switches().get(0).text().equals(text); n++) {
                menu.switches().get(0).click().run();
            }
            helper.assertTrue(menu.switches().get(0).text().equals(text), "there is no '" + text + "'");
            return this;
        }

        private Talk found(String name, String note) {
            return click(menu.searchRows(), name, note);
        }

        private void type(String text) {
            menu.search(text);
        }

        private Talk tab(String text) {
            final Optional<Button> tab = menu.tabs().stream().filter(b -> b.enabled() && b.text().equals(text)).findFirst();
            helper.assertTrue(tab.isPresent(), "there is no tab '" + text + "' in " + menu.tabs().stream().map(Button::text).toList());
            tab.get().click().run();
            return this;
        }

        private void tabs(String... expected) {
            final List<String> now = menu.tabs().stream().map(b -> b.text() + (b.enabled() ? "" : " (off)")).toList();
            helper.assertTrue(now.equals(List.of(expected)), "the tabs say " + now + " and not " + List.of(expected));
        }

        private void note(List<Row> rows, String text, String note, boolean warn) {
            final Row row = rows.stream().filter(r -> r.text().equals(text)).findFirst().orElseThrow();
            helper.assertTrue(row.note().equals(note) && row.warn() == warn, text + " says '" + row.note() + "' and not '" + note + "'");
        }

        private String remark() {
            return menu.remark().map(Remark::text).orElse("");
        }

        private void says(String title, String details, String remark) {
            final List<String> now = List.of(menu.title(), menu.details(), remark());
            helper.assertTrue(now.equals(List.of(title, details, remark)), "the menu says " + now + " and not " + List.of(title, details, remark));
        }
    }

    // --- How it looks -----------------------------------------------------------------------------------------------

    public static void theMenuFitsEveryWindow(GameTestHelper helper) {
        // From the smallest window the game gives an interface (320x240) to a wide one: nothing over anything else, and
        // every button and line does what it says where it is drawn.
        final List<Island> islands = DebugIslands.all(everything(helper.getLevel()));
        final List<DebugChoice> openedOn = List.of(DebugChoice.DEFAULT,
                new DebugChoice(Id.of("skyseed:rocky_large"), "", "", "8-", "", "points"),
                new DebugChoice(Id.of("skyseed:forest"), "minecraft:warped_forest", "skyseed:graveyard/plot", ""),
                new DebugChoice(Id.of("skyseed:ladder_large"), "", DebugChoice.WATERFALL, ""),
                new DebugChoice(Id.of("skyseed:huge_rocky"), "minecraft:taiga", "", "8-", "skyseed:hanging_chest"),
                new DebugChoice(Id.of("skyseed:witch_hut"), "", "", ""));
        final int[][] windows = {{320, 240}, {427, 240}, {480, 270}, {640, 360}, {960, 540}};
        for (final int[] window : windows) {
            for (final DebugChoice choice : openedOn) {
                for (final String search : new String[]{"", "witch", "nothing like this"}) {
                    final DebugMenu menu = new DebugMenu(islands, choice);
                    final DebugMenuView view = new DebugMenuView(menu, () -> { });
                    view.type(search);
                    final Sheet sheet = new Sheet(window[0], window[1], window[0] > 600 ? 1f : 0.75f);
                    view.draw(sheet, window[0], window[1], -1, -1);
                    final String at = window[0] + "x" + window[1] + ", " + choice + ", '" + search + "'";
                    helper.assertTrue(sheet.problems().isEmpty(), "the menu is a mess at " + at + ": " + sheet.problems());
                }
            }
            clicksLandWhereTheyAreDrawn(helper, islands, window[0], window[1]);
        }
        helper.succeed();
    }

    private static void clicksLandWhereTheyAreDrawn(GameTestHelper helper, List<Island> islands, int width, int height) {
        final DebugMenu menu = new DebugMenu(islands, DebugChoice.DEFAULT);
        final boolean[] closed = {false};
        final DebugMenuView view = new DebugMenuView(menu, () -> closed[0] = true);
        final String at = " at " + width + "x" + height;
        press(helper, view, width, height, "Huge");
        helper.assertTrue(menu.title().equals("Huge Forest"), "the button Huge gives " + menu.title() + at);
        press(helper, view, width, height, "Meadow");
        helper.assertTrue(menu.title().equals("Huge Meadow"), "the line Meadow gives " + menu.title() + at);
        // Scroll the islands to their end and take the last one.
        final Sheet sheet = draw(view, width, height);
        final Sheet.Text meadow = sheet.find("Meadow").get(0);
        helper.assertTrue(sheet.find("Street Test").isEmpty(), "all islands fit without scrolling, so this tests nothing" + at);
        helper.assertTrue(view.scroll(meadow.x(), meadow.y(), -1000), "the islands don't scroll" + at);
        press(helper, view, width, height, "Street Test");
        helper.assertTrue(menu.choice().theme().equals(STREETS), "the last island gives " + menu.title() + at);
        // Another island may not leave the biome list scrolled, and the search finds its way back to what is chosen.
        view.type("citadel");
        press(helper, view, width, height, "Citadel");
        view.type("");
        helper.assertTrue(draw(view, width, height).find("Citadel").size() == 2, "the chosen building should be in sight in its list, as well as at the bottom" + at);
        press(helper, view, width, height, "Start over");
        helper.assertTrue(menu.choice().equals(DebugChoice.DEFAULT), "Start over leaves " + menu.choice() + at);
        press(helper, view, width, height, "Done");
        helper.assertTrue(closed[0], "Done does nothing" + at);
    }

    private static Sheet draw(DebugMenuView view, int width, int height) {
        final Sheet sheet = new Sheet(width, height, 0.75f);
        view.draw(sheet, width, height, -1, -1);
        return sheet;
    }

    /** Click in the middle of a word on the screen. */
    private static void press(GameTestHelper helper, DebugMenuView view, int width, int height, String word) {
        final List<Sheet.Text> texts = draw(view, width, height).find(word);
        helper.assertTrue(!texts.isEmpty(), "there is no '" + word + "' at " + width + "x" + height);
        final Sheet.Text text = texts.get(0);
        final Optional<Runnable> click = view.at(text.x() + text.width() / 2, text.y() + text.height() / 2);
        helper.assertTrue(click.isPresent(), "'" + word + "' can't be clicked at " + width + "x" + height);
        click.get().run();
    }

    // --- The seed ---------------------------------------------------------------------------------------------------

    public static void aDebugSeedOnlyTakesARealChoice(GameTestHelper helper) {
        // A player's game sends the choice, and a changed one can send anything.
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final ItemStack seed = new ItemStack(ModItems.DEBUG_SEED.get());
        final Id forest = Id.of("skyseed:forest");
        final DebugChoice good = new DebugChoice(forest, "minecraft:taiga", "skyseed:graveyard/plot", "");
        player.setItemInHand(InteractionHand.MAIN_HAND, seed);
        helper.assertTrue(DebugSeedItem.choice(seed).isEmpty(), "a new seed has been told something");
        DebugSeedItem.choose(player, level, good);
        helper.assertTrue(DebugSeedItem.choice(seed).equals(Optional.of(good)), "the seed didn't take " + good);
        final List<DebugChoice> bad = List.of(
                new DebugChoice(Id.of(""), "", "", ""),
                new DebugChoice(Id.of("forest"), "", "", ""),
                new DebugChoice(Id.of("skyseed:nowhere"), "", "", ""),
                new DebugChoice(Id.of("skyseed:gametest/island"), "", "", ""),
                new DebugChoice(Id.of("Not an id:at all!"), "", "", ""),
                new DebugChoice(forest, "minecraft:nowhere", "", ""),
                new DebugChoice(forest, "Not a biome!", "", ""),
                new DebugChoice(forest, "a:b:c", "", ""),
                new DebugChoice(forest, "", "skyseed:nowhere", ""),
                new DebugChoice(forest, "", "skyseed:ancient_city/plaza", ""),
                new DebugChoice(forest, "", "Not a building!", ""),
                new DebugChoice(forest, "", DebugChoice.WATERFALL, ""),
                new DebugChoice(forest, "", "", "8-"),
                new DebugChoice(forest, "", "", "", "skyseed:nowhere"),
                new DebugChoice(forest, "", "", "", "Not a find!"),
                new DebugChoice(Id.of("skyseed:rocky"), "", "", "9-"),
                new DebugChoice(Id.of("skyseed:rocky"), "", "", "deep"));
        for (final DebugChoice choice : bad) {
            DebugSeedItem.choose(player, level, choice);
            helper.assertTrue(DebugSeedItem.choice(seed).equals(Optional.of(good)), "the seed took " + choice);
            // In creative a player's game can also make up the whole item.
            final ItemStack madeUp = new ItemStack(ModItems.DEBUG_SEED.get());
            madeUp.set(ModDataComponents.DEBUG_CHOICE.get(), choice);
            helper.assertTrue(!ModItems.DEBUG_SEED.get().load(thrown(level), madeUp, player, level), "a seed can be thrown with " + choice);
            helper.assertTrue(!madeUp.getHoverName().getString().isEmpty(), "a seed with " + choice + " has no name");
        }
        for (final ItemStack other : List.of(ItemStack.EMPTY, new ItemStack(Items.STICK), new ItemStack(ModItems.DEFAULT_SEED.get()))) {
            player.setItemInHand(InteractionHand.MAIN_HAND, other);
            DebugSeedItem.choose(player, level, good);
            helper.assertTrue(!other.has(ModDataComponents.DEBUG_CHOICE.get()), other + " can be told what to grow");
        }
        helper.succeed();
    }

    public static void aDebugSeedRemembersItsChoice(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final DebugChoice choice = new DebugChoice(Id.of("skyseed:rocky"), "minecraft:taiga", DebugChoice.NO_BUILDING, "8-", "skyseed:camp", "crescent");
        final ByteBuf sent = Unpooled.buffer();
        DebugChoice.STREAM_CODEC.encode(sent, choice);
        helper.assertTrue(DebugChoice.STREAM_CODEC.decode(sent).equals(choice), "the choice changes on its way to the server");

        final ItemStack seed = new ItemStack(ModItems.DEBUG_SEED.get(), 5);
        seed.set(ModDataComponents.DEBUG_CHOICE.get(), choice);
        final var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        final ItemStack loaded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, seed).getOrThrow()).getOrThrow();
        helper.assertTrue(ItemStack.matches(seed, loaded), "a saved seed comes back as " + loaded + " with " + DebugSeedItem.choice(loaded));

        // Thrown, and saved in the air.
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final IslandSeedEntity flying = thrown(level);
        helper.assertTrue(ModItems.DEBUG_SEED.get().load(flying, seed, player, level), "the seed can't be thrown");
        final IslandSeedEntity again = savedAndLoaded(level, flying);
        for (final IslandSeedEntity it : List.of(flying, again)) {
            helper.assertTrue(it.getTheme().equals(choice.theme()) && Id.of(choice.biome()).equals(it.getForcedBiome())
                            && it.debugForce().equals(new DebugForce(DebugForce.NO_BUILDING, false, 8, "skyseed:camp").withShape("crescent")),
                    "a seed in the air is " + it.getTheme() + ", " + it.getForcedBiome() + ", " + it.debugForce());
        }
        helper.assertTrue(DebugSeedItem.choice(seed).equals(Optional.of(choice)), "the seed forgets its choice when it is thrown");
        helper.succeed();
    }

    public static void anOldDebugSeedBecomesTheNewOne(GameTestHelper helper) {
        // Every biome and building had a debug seed of its own once. This is how such a stack stands in a saved chest.
        final ServerLevel level = helper.getLevel();
        final var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        final CompoundTag chest = new CompoundTag();
        chest.putInt("count", 3);
        for (final String old : List.of("debug_streets", "debug_forest_taiga", "debug_forest_graveyard", "debug_ladder_small_waterfall",
                "debug_forest_aspen_boreal")) {
            chest.putString("id", "skyseed:" + old + "_skyseed");
            final ItemStack loaded = ItemStack.CODEC.parse(ops, chest).result().orElse(ItemStack.EMPTY);
            helper.assertTrue(loaded.is(ModItems.DEBUG_SEED.get()) && loaded.getCount() == 3 && DebugSeedItem.choice(loaded).isEmpty(),
                    "an old " + old + " is loaded as " + loaded);
        }
        chest.putString("id", "skyseed:debug_nothing_skyseed");
        helper.assertTrue(ItemStack.CODEC.parse(ops, chest).result().isEmpty(), "any name loads, so this tests nothing");
        helper.succeed();
    }

    public static void aDebugSeedGrowsWhatItWasTold(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, 8);
        helper.assertTrue(!plan(level, center, "explore", "", "").jigsaws().isEmpty(), "Explore has no building of its own");
        helper.assertTrue(plan(level, center, "explore", DebugChoice.NO_BUILDING, "").jigsaws().isEmpty(), "None still gives a building");
        final IslandPlan graveyard = plan(level, center, "forest", "skyseed:graveyard/plot", "");
        helper.assertTrue(graveyard.jigsaws().size() == 1, "the forest has no graveyard");
        helper.assertTrue(plan(level, center, "rocky", "", "").blocks().stream().noneMatch(b -> b.state().is(Blocks.DEEPSLATE)),
                "a rocky island at 120 has deepslate, so this tests nothing");

        // And for real: a rocky island at 120 that grows as if it were at 8.
        final ItemStack stack = new ItemStack(ModItems.DEBUG_SEED.get());
        stack.set(ModDataComponents.DEBUG_CHOICE.get(), new DebugChoice(Id.of("skyseed:rocky"), "", DebugChoice.NO_BUILDING, "8-", "skyseed:lantern_post"));
        final IslandSeedEntity seed = thrown(level);
        helper.assertTrue(ModItems.DEBUG_SEED.get().load(seed, stack, helper.makeMockPlayer(GameType.SURVIVAL), level), "the seed can't be thrown");
        seed.setPos(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
        seed.setNoGravity(true);
        for (int tick = 0; tick < 100 && !seed.isRemoved(); tick++) { // nobody is near, so it doesn't tick by itself
            seed.tickCount++;
            seed.tick();
        }
        helper.assertTrue(seed.isRemoved(), "the seed doesn't grow");
        final BlockPos grown = seed.blockPosition();
        helper.succeedWhen(() -> {
            helper.assertTrue(BlockPos.betweenClosedStream(grown.offset(-8, -12, -8), grown.offset(8, 4, 8))
                    .anyMatch(p -> level.getBlockState(p).is(Blocks.DEEPSLATE)), "no deepslate island at " + grown);
            // Everywhere on the island: it can stand right at the edge.
            helper.assertTrue(BlockPos.betweenClosedStream(grown.offset(-14, -8, -14), grown.offset(14, 12, 14))
                    .anyMatch(p -> level.getBlockState(p).is(Blocks.LANTERN)), "no lantern on the island at " + grown);
        });
    }

    public static void aDebugSeedBreaksAndHurtsNothing(GameTestHelper helper) {
        // Left-click is for the menu. The player's game doesn't even tell the server about it, but another mod might.
        final ServerLevel level = helper.getLevel();
        final BlockPos glass = helper.absolutePos(new BlockPos(3, 3, 3));
        level.setBlockAndUpdate(glass, Blocks.GLASS.defaultBlockState());
        final LivingEntity cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(5, 3, 5));
        final FakePlayer player = FakePlayerFactory.getMinecraft(level);
        final GameType before = player.gameMode.getGameModeForPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DEBUG_SEED.get()));
        try {
            for (final GameType mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
                player.setGameMode(mode);
                player.gameMode.destroyBlock(glass);
                helper.assertTrue(level.getBlockState(glass).is(Blocks.GLASS), "the debug seed breaks blocks in " + mode);
                player.attack(cow);
                helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "the debug seed hurts a cow in " + mode);
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.gameMode.destroyBlock(glass);
            helper.assertTrue(level.getBlockState(glass).isAir(), "an empty hand doesn't break it either, so this tests nothing");
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setGameMode(before);
        }
        helper.succeed();
    }

    private static IslandSeedEntity thrown(ServerLevel level) {
        return new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
    }

    private static IslandSeedEntity savedAndLoaded(ServerLevel level, IslandSeedEntity seed) {
        final IslandSeedEntity loaded = thrown(level);
        //? if >=26.1.2 {
        /*final TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        seed.addAdditionalSaveData(out);
        loaded.readAdditionalSaveData(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));*/
        //?} else {
        final CompoundTag tag = new CompoundTag();
        seed.addAdditionalSaveData(tag);
        loaded.readAdditionalSaveData(tag);
        //?}
        return loaded;
    }

    private static IslandPlan plan(ServerLevel level, BlockPos center, String island, String building, String height) {
        final DebugChoice choice = new DebugChoice(Id.of("skyseed:" + island), "minecraft:plains", building, height);
        final IslandTheme theme = Themes.resolve(level.registryAccess(), choice.theme());
        return IslandGenerator.planIsland(level, center, theme, Lookup.biomeHolder(level.registryAccess(), Id.of(choice.biome())),
                IslandDice.at(level, center), choice.force(level.registryAccess()).orElseThrow());
    }
}
