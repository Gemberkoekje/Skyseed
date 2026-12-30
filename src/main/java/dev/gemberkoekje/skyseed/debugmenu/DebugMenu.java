package dev.gemberkoekje.skyseed.debugmenu;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.BiomeOption;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.BuildingOption;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.FindOption;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.Form;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.Island;
import dev.gemberkoekje.skyseed.debugmenu.DebugIslands.Option;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static dev.gemberkoekje.skyseed.debugmenu.DebugTexts.string;

/**
 * The debug seed's menu without its looks: what is chosen, what the lists show, and what a click does. The screen draws
 * this and passes the clicks on. It has no client classes in it, so the tests can use the menu on a server.
 *
 * <p>Not thread-safe; the screen that made it is the only one that uses it.
 */
public final class DebugMenu {
    /** What the list shows while searching. */
    public enum Tab { MATCHES, BIOMES, BUILDINGS, FINDS }

    /** What a line of a list is. Only a {@code CHOICE} can be clicked. */
    public enum Kind { HEADING, NOTE, CHOICE }

    /**
     * A line of a list.
     *
     * @param note the small text at its right end
     * @param noteCanGo whether the note may be left out if there is no room for it: the name of a mod
     * @param warn whether the note says that the normal game never does this
     * @param dim whether this belongs to another size of the island
     * @param icon the theme whose seed stands in front of it
     */
    public record Row(Kind kind, String text, String note, boolean noteCanGo, boolean warn, boolean dim, boolean selected,
                      String tooltip, Optional<Id> icon, Runnable click) {
        private static Row heading(String text) {
            return new Row(Kind.HEADING, text, "", false, false, false, false, "", Optional.empty(), () -> { });
        }

        private static Row note(String text) {
            return new Row(Kind.NOTE, text, "", false, false, false, false, "", Optional.empty(), () -> { });
        }

        private Row withNote(String other) {
            return new Row(kind, text, other, false, warn, dim, selected, tooltip, icon, click);
        }
    }

    /** A list with a word above it. */
    public record Column(String title, List<Row> rows) {}

    /** A button above the lists. */
    public record Button(String text, boolean enabled, boolean selected, Runnable click) {}

    /** What there is to know about a combination. {@code never} = the normal game doesn't have it. */
    public record Remark(boolean never, String text) {}

    /** A line of the biome or building list, with what the search looks at. {@code rank} puts what works first. */
    private record Line(Row row, String text, List<String> names, int rank) {}

    /** Something the search can find. */
    private record Hit(int island, int size, String biome, String building, String find) {}

    /** The search shows no more than this; nobody reads further. */
    private static final int MOST_HITS = 150;
    private static final int SIZES = 3;

    private final List<Island> islands;
    private int island;
    private int size;
    private String biome;
    private String building;
    private String height;
    private String find;
    private String shape;

    private Tab tab;
    private String query;
    private String filter;
    private Optional<Hit> picked;
    /** What was chosen when the search began: something to find is looked for on that island. */
    private Hit askedOn;

    /** The menu for {@code islands}, opened on {@code choice}. */
    public DebugMenu(List<Island> islands, DebugChoice choice) {
        this.islands = islands;
        startOver();
        for (int i = 0; i < islands.size(); i++) {
            for (final Form form : islands.get(i).forms()) {
                if (form.theme().equals(choice.theme())) {
                    choose(new Hit(i, form.size(), choice.biome(), choice.building(), choice.find()), choice.height(), choice.shape());
                }
            }
        }
    }

    // --- What is chosen ---------------------------------------------------------------------------------------------

    /** Back to the first island, with nothing chosen or searched for. */
    public void startOver() {
        choose(new Hit(0, islands.get(0).forms().get(0).size(), "", "", ""), "", "");
        askedOn = now();
        tab = Tab.MATCHES;
        query = "";
        filter = "";
        picked = Optional.empty();
    }

    /** What the seed is told. */
    public DebugChoice choice() {
        return new DebugChoice(form().theme(), biome, building, height, find, shape);
    }

    private Hit now() {
        return new Hit(island, size, biome, building, find);
    }

    private Island chosen() {
        return islands.get(island);
    }

    private Form form() {
        return chosen().form(size).orElseThrow();
    }

    private void choose(Hit hit, String newHeight, String newShape) {
        island = hit.island();
        size = hit.size();
        biome = hit.biome();
        building = hit.building();
        find = hit.find();
        height = newHeight;
        shape = newShape;
        dropWhatIsNotHere();
    }

    /** Another island or size may not have everything that was chosen. */
    private void dropWhatIsNotHere() {
        final Form form = form();
        if (form.biome(biome).isEmpty()) {
            biome = "";
        }
        if (!building.equals(DebugChoice.NO_BUILDING) && form.building(building).isEmpty()) {
            building = "";
        }
        if (!find.equals(DebugChoice.NO_FIND) && form.find(find).isEmpty()) {
            find = "";
        }
        if (!form.heights().contains(height)) {
            height = "";
        }
        if (form.shapes().isEmpty() || hasBuilding()) {
            shape = "";
        }
    }

    /** Whether a building was chosen. An island with a building always has the ordinary shape. */
    private boolean hasBuilding() {
        return !building.isEmpty() && !building.equals(DebugChoice.NO_BUILDING);
    }

    private void toSize(int newSize) {
        size = newSize;
        dropWhatIsNotHere();
    }

    // --- What the normal game thinks of it --------------------------------------------------------------------------

    /** What there is to say about a biome and a building on an island, whether or not the normal game has them together. */
    static Optional<Remark> remark(Form form, String biomeId, String buildingId) {
        final Optional<BiomeOption> in = form.biome(biomeId);
        final Optional<BuildingOption> with = form.building(buildingId);
        if (in.isPresent() && !in.get().dimension().isEmpty()) {
            final String dimension = DebugTexts.dimension(in.get().dimension());
            return Optional.of(with.isPresent() ? new Remark(true, string("why.no_building_there", dimension))
                    : new Remark(false, string("why.throw_there", dimension)));
        }
        if (buildingId.equals(DebugChoice.NO_BUILDING) && form.alwaysBuilding()) {
            return Optional.of(new Remark(true, string("why.always_building")));
        }
        if (with.isEmpty()) {
            return Optional.empty();
        }
        final BuildingOption it = with.get();
        if (!it.dimension().isEmpty()) {
            return Optional.of(new Remark(false, string("why.only_thrown_in", DebugTexts.dimension(it.dimension()))));
        }
        if (it.needs().isEmpty() || it.fits().contains(biomeId)) {
            return Optional.empty();
        }
        final String needs = it.needs().size() == 1 ? string("why.biomes", it.needs().get(0)) : DebugTexts.list(it.needs());
        return Optional.of(in.isPresent() ? new Remark(true, string("why.only_grows_in", it.name(), needs))
                : new Remark(false, string("why.normally_only_in", needs)));
    }

    private static boolean never(Form form, String biomeId, String buildingId) {
        return remark(form, biomeId, buildingId).filter(Remark::never).isPresent();
    }

    /** Whether the normal game never puts this on that island. */
    private static boolean neverFound(Form form, String biomeId, String findId) {
        return form.find(findId).filter(it -> !it.comesHere() || it.notIn().contains(biomeId)).isPresent();
    }

    /** Whether the normal game never grows that island in this shape. */
    private static boolean neverShaped(Form form, String biomeId, String shapeCode) {
        return !shapeCode.isEmpty() && form.shapes().containsKey(biomeId) && !form.shapes().get(biomeId).contains(IslandShape.of(shapeCode));
    }

    private static boolean never(Form form, Hit hit) {
        return never(form, hit.biome(), hit.building()) || neverFound(form, hit.biome(), hit.find());
    }

    /** Whether the normal game never grows {@code choice}. */
    static boolean never(DebugChoice choice, DebugIslands.Surroundings around) {
        return DebugIslands.form(choice.theme(), around).filter(f -> never(f, choice.biome(), choice.building())
                || neverFound(f, choice.biome(), choice.find()) || neverShaped(f, choice.biome(), choice.shape())).isPresent();
    }

    /** What there is to say about the choice as it is now. */
    public Optional<Remark> remark() {
        final Optional<Remark> about = remark(form(), biome, building);
        final Optional<Remark> small = neverFound(form(), biome, find) ? Optional.of(new Remark(true, string("why.find_not_here", DebugTexts.find(find))))
                : neverShaped(form(), biome, shape) ? Optional.of(new Remark(true, string("why.shape_not_here"))) : Optional.empty();
        return about.filter(r -> r.never() || small.isEmpty()).or(() -> small)
                .map(r -> r.never() ? new Remark(true, string("why.never", r.text())) : r);
    }

    /** The island with its size: "Large Forest". */
    public String title() {
        return form().fullName();
    }

    /** What is chosen besides the island. */
    public String details() {
        final String details = DebugTexts.details(biome, building, find, height, shape);
        return details.isEmpty() ? string("as_normal") : details;
    }

    /** The theme whose seed is the picture of the choice. */
    public Id icon() {
        return form().theme();
    }

    // --- The buttons ------------------------------------------------------------------------------------------------

    /** The sizes. One the island doesn't come in is switched off. */
    public List<Button> sizes() {
        final List<Button> out = new ArrayList<>();
        for (int i = 0; i < SIZES; i++) {
            final int other = i;
            final Optional<Form> form = chosen().form(i);
            out.add(new Button(form.map(Form::sizeName).orElseGet(() -> string("size." + other)), form.isPresent(), size == i,
                    () -> toSize(other)));
        }
        return out;
    }

    /**
     * The buttons that each go through a few values: the shape of the island, and the height on an island that changes with it.
     * This is the place for anything else with only a handful of values.
     */
    public List<Button> switches() {
        final List<Button> out = new ArrayList<>();
        if (!form().shapes().isEmpty()) {
            final String now = hasBuilding() ? IslandShape.ORDINARY.code() : shape;
            out.add(new Button(string("shape", now.isEmpty() ? string("shape.by_chance") : DebugTexts.shape(now)), !hasBuilding(), false,
                    () -> shape = next(Arrays.stream(IslandShape.values()).map(IslandShape::code).toList(), shape)));
        }
        final List<String> heights = form().heights();
        if (!heights.isEmpty()) {
            out.add(new Button(string("height", height.isEmpty() ? string("height.real") : DebugTexts.height(height)), true, false,
                    () -> height = next(heights, height)));
        }
        return out;
    }

    /** What comes after {@code now}: first none of {@code values}, then each of them. */
    private static String next(List<String> values, String now) {
        final int next = values.indexOf(now) + 1;
        return next < values.size() ? values.get(next) : "";
    }

    // --- The lists --------------------------------------------------------------------------------------------------

    /**
     * The lists, from left to right. Something with more values than a button can go through gets a list here, and a
     * {@link Tab} to add it to what was found.
     */
    public List<Column> columns() {
        return List.of(new Column(string("island"), islandRows()), new Column(string("biome"), biomeRows()),
                new Column(string("building"), buildingRows()), new Column(string("find"), findRows()));
    }

    /** Every island, by group. */
    public List<Row> islandRows() {
        final List<Row> out = new ArrayList<>();
        String group = "";
        for (int i = 0; i < islands.size(); i++) {
            final Island it = islands.get(i);
            if (!it.group().equals(group)) {
                group = it.group();
                out.add(Row.heading(string("group." + group)));
            }
            final int index = i;
            out.add(new Row(Kind.CHOICE, it.name(), "", false, false, false, i == island, "",
                    Optional.of(it.forms().get(0).theme()), () -> {
                        island = index;
                        toSize(it.form(size).isPresent() ? size : it.forms().get(0).size());
                    }));
        }
        return out;
    }

    /** The biomes that change this island, in any size. */
    public List<Row> biomeRows() {
        return biomeLines().stream().map(Line::row).toList();
    }

    /** The rare buildings of this island, in any size. */
    public List<Row> buildingRows() {
        return buildingLines().stream().map(Line::row).toList();
    }

    /** Everything small that there is to find, on whatever island. */
    public List<Row> findRows() {
        return findLines().stream().map(Line::row).toList();
    }

    private List<Line> biomeLines() {
        final List<Line> out = new ArrayList<>();
        out.add(always(string("where_thrown"), false, biome.isEmpty(), () -> biome = ""));
        this.<BiomeOption>options(Form::biomes).forEach((option, sizes) -> {
            final boolean here = sizes.contains(size);
            final int there = here ? size : sizes.get(0);
            final boolean never = never(chosen().form(there).orElseThrow(), option.id(), building);
            final String only = option.dimension().isEmpty() ? option.mod() : string("in_dimension", DebugTexts.dimension(option.dimension()));
            final List<String> names = new ArrayList<>(List.of(option.name() + " " + option.mod()));
            names.addAll(option.others());
            out.add(line(option, sizes, never, only, option.id().equals(biome),
                    option.others().isEmpty() ? "" : string("also", String.join(", ", option.others())), names, () -> {
                        size = there;
                        biome = option.id();
                        dropWhatIsNotHere();
                    }));
        });
        if (out.size() == 1) {
            out.add(note(string("same_everywhere")));
        }
        return out;
    }

    private List<Line> buildingLines() {
        final Map<BuildingOption, List<Integer>> options = options(Form::buildings);
        if (options.isEmpty() && chosen().oneBuilding()) {
            return List.of(note(string("always_building")));
        }
        final List<Line> out = new ArrayList<>();
        out.add(always(string("by_chance"), false, building.isEmpty(), () -> building = ""));
        if (!options.isEmpty()) {
            out.add(always(string("none"), never(form(), "", DebugChoice.NO_BUILDING), building.equals(DebugChoice.NO_BUILDING),
                    () -> building = DebugChoice.NO_BUILDING));
        }
        options.forEach((option, sizes) -> {
            final boolean here = sizes.contains(size);
            final int there = here ? size : sizes.get(0);
            final boolean never = never(chosen().form(there).orElseThrow(), biome, option.id());
            final String only = !biome.isEmpty() || option.needs().isEmpty() ? option.mod()
                    : option.needs().size() == 1 ? string("only", option.needs().get(0)) : string("some_biomes_only");
            out.add(line(option, sizes, never, only, option.id().equals(building), "", List.of(), () -> {
                size = there;
                building = option.id();
                dropWhatIsNotHere();
            }));
        });
        return out;
    }

    private List<Line> findLines() {
        final List<Line> out = new ArrayList<>();
        out.add(always(string("by_chance"), false, find.isEmpty(), () -> find = ""));
        out.add(always(string("none"), false, find.equals(DebugChoice.NO_FIND), () -> find = DebugChoice.NO_FIND));
        this.<FindOption>options(Form::finds).forEach((option, sizes) -> out.add(line(option, sizes,
                neverFound(form(), biome, option.id()), option.mod(), option.id().equals(find), "", List.of(), () -> find = option.id())));
        return out;
    }

    /** What this island has to offer and in which sizes. First what the chosen size has, then what only the others have. */
    private <T extends Option> Map<T, List<Integer>> options(java.util.function.Function<Form, List<T>> of) {
        final Map<String, T> first = new LinkedHashMap<>();
        final Map<String, List<Integer>> sizes = new LinkedHashMap<>();
        final List<Form> forms = new ArrayList<>(chosen().forms());
        forms.sort(Comparator.comparing(f -> f.size() != size));
        for (final Form form : forms) {
            for (final T option : of.apply(form)) {
                first.putIfAbsent(option.id(), option);
                sizes.computeIfAbsent(option.id(), id -> new ArrayList<>()).add(form.size());
            }
        }
        final Map<T, List<Integer>> out = new LinkedHashMap<>();
        first.forEach((id, option) -> out.put(option, sizes.get(id)));
        return out;
    }

    private Line line(Option option, List<Integer> sizes, boolean never, String only, boolean selected, String tooltip,
                      List<String> names, Runnable click) {
        final boolean here = sizes.contains(size);
        final String note = here ? never ? string("not_normal") : only
                : string("only", String.join(", ", sizes.stream()
                        .map(s -> chosen().form(s).orElseThrow().sizeName().toLowerCase(Locale.ROOT)).toList()));
        final String text = option.name() + " " + option.mod() + " " + String.join(" ", names);
        return new Line(new Row(Kind.CHOICE, option.name(), note, note.equals(option.mod()), here && never, !here, selected, tooltip, Optional.empty(), click),
                text, names, !here ? 2 : never ? 1 : 0);
    }

    /** A line that every island has at the top. */
    private static Line always(String text, boolean never, boolean selected, Runnable click) {
        return new Line(new Row(Kind.CHOICE, text, never ? string("not_normal") : "", false, never, false, selected, "",
                Optional.empty(), click), text, List.of(), -1);
    }

    private static Line note(String text) {
        return new Line(Row.note(text), "", List.of(), -1);
    }

    // --- Searching --------------------------------------------------------------------------------------------------

    /** Whether the menu shows what the search found, in place of the lists. */
    public boolean searching() {
        return !words(query).isEmpty();
    }

    /** What the search box holds: the search, or the words that narrow down what can be added. */
    public String searchText() {
        return tab == Tab.MATCHES ? query : filter;
    }

    /** Something was typed in the search box. */
    public void search(String text) {
        if (tab == Tab.MATCHES) {
            if (!searching() || words(text).isEmpty()) {
                askedOn = now();
            }
            query = text;
        } else {
            filter = text;
        }
    }

    /** What the empty search box says. */
    public String searchHint() {
        return string(switch (tab) {
            case MATCHES -> "search";
            case BIOMES -> "search.biome";
            case BUILDINGS -> "search.building";
            case FINDS -> "search.find";
        });
    }

    public Tab tab() {
        return tab;
    }

    private void open(Tab other) {
        tab = other;
        filter = "";
    }

    /** What the search found, and what can be added to what was picked from it. */
    public List<Button> tabs() {
        final int found = hits().size();
        final boolean biomes = !this.<BiomeOption>options(Form::biomes).isEmpty();
        final boolean buildings = !this.<BuildingOption>options(Form::buildings).isEmpty();
        final boolean any = picked.isPresent();
        final String biomeText = any && !biomes ? string("tab.same_everywhere")
                : any && !biome.isEmpty() ? string("tab.biome", DebugTexts.biome(biome)) : string("tab.add_biome");
        final String buildingText = any && !buildings ? string(chosen().oneBuilding() ? "tab.always_building" : "tab.no_buildings")
                : !any || building.isEmpty() ? string("tab.add_building")
                : building.equals(DebugChoice.NO_BUILDING) ? string("tab.no_building")
                : string("tab.building", DebugTexts.building(building));
        final String findText = !any || find.isEmpty() ? string("tab.add_find")
                : find.equals(DebugChoice.NO_FIND) ? string("tab.no_find") : string("tab.find", DebugTexts.find(find));
        return List.of(
                new Button(found == 1 ? string("tab.match") : string("tab.matches", found), true, tab == Tab.MATCHES, () -> open(Tab.MATCHES)),
                new Button(biomeText, any && biomes, tab == Tab.BIOMES, () -> open(Tab.BIOMES)),
                new Button(buildingText, any && buildings, tab == Tab.BUILDINGS, () -> open(Tab.BUILDINGS)),
                new Button(findText, any, tab == Tab.FINDS, () -> open(Tab.FINDS)));
    }

    /** What the list under the tabs shows. */
    public List<Row> searchRows() {
        final List<Row> out = switch (tab) {
            case MATCHES -> hits().stream().limit(MOST_HITS).map(this::row).toList();
            case BIOMES -> narrowed(biomeLines());
            case BUILDINGS -> narrowed(buildingLines());
            case FINDS -> narrowed(findLines());
        };
        return !out.isEmpty() ? out : List.of(Row.note(string(tab == Tab.MATCHES ? "nothing_found" : "nothing_found_here")));
    }

    private List<Row> narrowed(List<Line> lines) {
        final List<String> words = words(filter);
        return lines.stream().filter(line -> hasAll(line.text(), words)).sorted(Comparator.comparingInt(Line::rank)).map(line -> {
            // Found by another biome that gives the same island: say which, or it looks like a mistake.
            final Optional<String> also = line.names().isEmpty() || hasAll(line.names().get(0), words) ? Optional.empty()
                    : line.names().stream().skip(1).filter(name -> hasAll(name, words)).findFirst();
            return also.map(name -> line.row().withNote(line.row().note().isEmpty() ? string("also_this", name)
                    : string("also_this", name) + ", " + line.row().note())).orElse(line.row());
        }).toList();
    }

    private Row row(Hit hit) {
        final Island on = islands.get(hit.island());
        final Form form = on.form(hit.size()).orElseThrow();
        final boolean plain = hit.biome().isEmpty() && hit.building().isEmpty() && hit.find().isEmpty();
        final boolean never = never(form, hit);
        final String note = plain ? "" : string("on_island", form.fullName());
        return new Row(Kind.CHOICE, plain ? form.fullName() : !hit.find().isEmpty() ? DebugTexts.find(hit.find())
                : DebugTexts.details(hit.biome(), hit.building(), "", "", ""),
                never ? string("not_normal") + ", " + note : note, false, never, false,
                island == hit.island() && picked.equals(Optional.of(hit)), "", Optional.of(form.theme()), () -> {
                    choose(hit, "", "");
                    picked = Optional.of(hit);
                });
    }

    /**
     * What fits the words of the search: islands, their biomes, their buildings, and a biome with a building if both are
     * needed to have all the words. What there is to find is the same on nearly every island, so that only comes on the
     * island that was chosen or that the words name. What the normal game doesn't have comes last.
     */
    private List<Hit> hits() {
        final List<String> words = words(query);
        final List<Hit> out = new ArrayList<>();
        for (int i = 0; i < islands.size(); i++) {
            for (final Form form : islands.get(i).forms()) {
                final String name = form.fullName() + (islands.get(i).forms().size() > 1 ? " " + form.sizeName() : "");
                final List<String> left = words.stream().filter(word -> !has(name, word)).toList();
                addHits(i, form, left, out);
                if (!left.isEmpty() && (left.size() < words.size() || i == askedOn.island() && form.size() == askedOn.size())) {
                    for (final FindOption option : form.finds()) {
                        if (hasAll(option.name(), left)) {
                            out.add(new Hit(i, form.size(), "", "", option.id()));
                        }
                    }
                }
            }
        }
        out.sort(Comparator.comparing(hit -> never(islands.get(hit.island()).form(hit.size()).orElseThrow(), hit)));
        return out;
    }

    /** @param words what the island's own name leaves to look for */
    private static void addHits(int island, Form form, List<String> words, List<Hit> out) {
        if (words.isEmpty()) {
            out.add(new Hit(island, form.size(), "", "", ""));
            return;
        }
        for (final BuildingOption b : form.buildings()) {
            if (hasAll(b.name(), words)) {
                out.add(new Hit(island, form.size(), "", b.id(), ""));
            }
        }
        for (final BiomeOption b : form.biomes()) {
            if (hasAll(b.name(), words)) {
                out.add(new Hit(island, form.size(), b.id(), "", ""));
            }
        }
        for (final BiomeOption in : form.biomes()) {
            for (final BuildingOption b : form.buildings()) {
                if (!hasAll(in.name(), words) && !hasAll(b.name(), words)
                        && words.stream().allMatch(word -> has(in.name(), word) || has(b.name(), word))) {
                    out.add(new Hit(island, form.size(), in.id(), b.id(), ""));
                }
            }
        }
    }

    private static List<String> words(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("\\s+")).filter(word -> !word.isEmpty()).toList();
    }

    private static boolean has(String name, String word) {
        return name.toLowerCase(Locale.ROOT).contains(word);
    }

    private static boolean hasAll(String name, List<String> words) {
        return words.stream().allMatch(word -> has(name, word));
    }
}
