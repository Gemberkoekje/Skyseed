package dev.gemberkoekje.skyseed.debugmenu;

import dev.gemberkoekje.skyseed.compat.Id;
import net.minecraft.core.HolderLookup;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The names and sentences of the debug seed's menu. A name comes from the language file; what isn't in there is named
 * after its id, so a new island, biome or building needs no text of its own.
 */
public final class DebugTexts {
    private static final String KEY = "skyseed.debug_menu.";
    /** Every seed is called "Forest Skyseed"; the menu only says "Forest". */
    private static final String SEED_SUFFIX = " Skyseed";

    private DebugTexts() {}

    /** One of the menu's own texts. */
    public static MutableComponent text(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }

    /** {@link #text} as plain text, for what the menu searches through. */
    static String string(String key, Object... args) {
        return text(key, args).getString();
    }

    /** An island without its size: "Forest". The menu is in English, so it doesn't use what another language calls the seed. */
    static String island(String island) {
        final String own = KEY + "island." + island;
        if (Language.getInstance().has(own)) {
            return Component.translatable(own).getString();
        }
        final String seed = "item.skyseed." + island + "_skyseed";
        if (!Language.getInstance().has(seed)) {
            return title(island);
        }
        final String name = Component.translatable(seed).getString();
        return name.endsWith(SEED_SUFFIX) ? name.substring(0, name.length() - SEED_SUFFIX.length()) : title(island);
    }

    /** A size as the buttons say it: "Large", or "Small" for the ladder and bridge islands, which have no normal one. */
    static String size(String island, int size) {
        final String key = "size." + size;
        final String own = key + "." + island;
        return string(Language.getInstance().has(KEY + own) ? own : key);
    }

    /** An island with its size: "Large Forest". The normal size goes without saying, and so does the only one. */
    static String fullName(String island, int size, boolean moreSizes) {
        final boolean say = moreSizes && (size > 0 || Language.getInstance().has(KEY + "size.0." + island));
        return say ? string("sized", size(island, size), island(island)) : island(island);
    }

    /** A biome, or a {@code #tag} of them: "Taiga" for {@code minecraft:taiga} and {@code #minecraft:is_taiga}. */
    static String biome(String entry) {
        final Id id = Id.of(entry.startsWith("#") ? entry.substring(1) : entry);
        final String path = id.path().startsWith("is_") ? id.path().substring("is_".length()) : id.path();
        return Component.translatableWithFallback("biome." + id.namespace() + "." + path, title(path)).getString();
    }

    /** A rare building by the pool it is built from, or one of the two {@link DebugChoice} has a word for. */
    static String building(String building) {
        final Id pool = Id.of(building);
        final String first = pool.path().split("/")[0];
        return Component.translatableWithFallback(KEY + "building." + pool.path().replace('/', '.'),
                title(first.endsWith("_pool") ? first.substring(0, first.length() - "_pool".length()) : first)).getString();
    }

    /** Something small to find, by the id of its file: "Lost Cart". */
    static String find(String find) {
        final String path = Id.of(find).path();
        return Component.translatableWithFallback(KEY + "find." + path.replace('/', '.'), title(path)).getString();
    }

    /** The shape of an island by its code: "broken in two". */
    static String shape(String shape) {
        return string("shape." + shape);
    }

    /** The mod something needs, short enough to stand beside it. Empty for the game itself and for Skyseed. */
    static String mod(String modId) {
        return modId.isEmpty() || modId.equals("minecraft") || modId.equals("skyseed") ? ""
                : Component.translatableWithFallback(KEY + "mod." + modId, title(modId)).getString();
    }

    /** "the Nether". */
    static String dimension(String dimension) {
        final Id id = Id.of(dimension);
        return Component.translatableWithFallback(KEY + "dimension." + id.path(), title(id.path())).getString();
    }

    /** "8 or lower", from the code of a {@link HeightBand}. */
    static String height(String code) {
        final int last = code.length() - 1;
        return last < 0 ? "" : string(code.charAt(last) == '+' ? "height.higher" : "height.lower", code.substring(0, last));
    }

    /** "Ocean, Taiga and Desert". */
    static String list(List<String> names) {
        final int last = names.size() - 1;
        return last < 1 ? String.join("", names)
                : string("and", String.join(", ", names.subList(0, last)), names.get(last));
    }

    /** What is chosen besides the island: "Witch Hut in Swamp, to find: Camp". Empty if that is nothing. */
    static String details(String biome, String building, String find, String height, String shape) {
        final List<String> parts = new ArrayList<>();
        final boolean none = building.equals(DebugChoice.NO_BUILDING);
        if (!building.isEmpty() && !none) {
            parts.add(biome.isEmpty() ? building(building) : string("building_in", building(building), biome(biome)));
        } else if (!biome.isEmpty()) {
            parts.add(biome(biome));
        }
        if (none) {
            parts.add(string("no_building"));
        }
        if (!shape.isEmpty()) {
            parts.add(string("with_shape", shape(shape)));
        }
        if (!find.isEmpty()) {
            parts.add(find.equals(DebugChoice.NO_FIND) ? string("no_find") : string("to_find", find(find)));
        }
        if (!height.isEmpty()) {
            parts.add(string("at_height", height(height)));
        }
        return String.join(", ", parts);
    }

    /** The name of a seed that was told what to grow: "Debug: Large Forest (Witch Hut in Swamp)". */
    public static Component seedName(DebugChoice choice) {
        final String island = DebugIslands.fullName(choice.theme());
        final String details = details(choice.biome(), choice.building(), choice.find(), choice.height(), choice.shape());
        return details.isEmpty() ? text("seed", island) : text("seed.details", island, details);
    }

    /** Whether the normal game never grows {@code choice}. */
    public static boolean never(DebugChoice choice, HolderLookup.Provider registries) {
        return DebugMenu.never(choice, DebugIslands.Surroundings.of(registries));
    }

    /** "old_growth_taiga" as "Old Growth Taiga". */
    static String title(String path) {
        final StringBuilder out = new StringBuilder();
        for (final String word : path.split("[_/]")) {
            if (word.isEmpty()) {
                continue;
            }
            final boolean small = !out.isEmpty() && (word.equals("of") || word.equals("the") || word.equals("and"));
            out.append(out.isEmpty() ? "" : " ")
                    .append(small ? word : word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1));
        }
        return out.toString();
    }
}
