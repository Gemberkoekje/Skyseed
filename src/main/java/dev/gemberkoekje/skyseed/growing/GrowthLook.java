package dev.gemberkoekje.skyseed.growing;

import dev.gemberkoekje.skyseed.compat.Id;

import java.util.List;

/**
 * What flies around an island while it grows: leaves for a forest, snow for a frozen one. Which one it is follows from the
 * name of the island's theme, so the large and huge ones get the same, and so does {@code pine_forest} of a datapack. What
 * it looks like on the screen is up to {@code client/GrowingIslands}.
 */
public enum GrowthLook {
    // The first that has a word of the theme's name wins, so the narrower ones come first.
    SPORES("nether_forest"),
    SOULS("nether_soul", "wither"),
    ASH("nether_basalt"),
    EMBERS("nether", "bastion", "piglin"),
    STARS("end_", "chorus", "dragon", "return_portal"),
    TEARS("ruined_portal"),
    MAGIC("witch"),
    SNOW("frozen"),
    PETALS("meadow", "pasture", "poultry", "wool_farm", "stable"),
    WATER("aqua", "ocean"),
    MYCELIUM("mushroom"),
    SPARKS("meteorite"),
    ECHOES("ancient"),
    LEAVES("forest", "lush", "jungle", "mansion"),
    /** Crumbs of the ground itself: sand, red sand or stone. */
    CRUMBS("desert", "badlands", "rocky", "dungeon", "ladder", "trial"),
    /** What a thrown seed gives off. For villages and everything else. */
    SPARKLES;

    private final List<String> words;

    GrowthLook(String... words) {
        this.words = List.of(words);
    }

    public static GrowthLook of(Id theme) {
        for (final GrowthLook look : values()) {
            if (look.words.stream().anyMatch(theme.path()::contains)) {
                return look;
            }
        }
        return SPARKLES;
    }
}
