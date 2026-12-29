package dev.gemberkoekje.skyseed;

import dev.gemberkoekje.skyseed.compat.Ae2Compat;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The settings for the world, saved in {@code config/skyseed-common.toml} and shown under Mods, Skyseed, Config. On a
 * server only the server's own file counts. The defaults are how the mod is meant to be.
 *
 * <p>{@link #WILD_METEOR_CHANCE} is the odds that a natural overworld island also carries a small "wild" meteor (a
 * sky-stone globe with NO Meteorite Core), the standalone way to find your first sky stone for the Meteorite Skyseed
 * (METEORPLAN Phase 2). The modpack ships it at {@code 0.0} (the meteor comes only from the dedicated seed).
 *
 * <p>A new setting also needs a name and an explanation in every language file: {@code skyseed.configuration.<name>} and
 * {@code skyseed.configuration.<name>.tooltip}.
 */
public final class SkyseedCommonConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue RARE_BUILDINGS;
    public static final ModConfigSpec.DoubleValue GROWING_SPEED;
    public static final ModConfigSpec.BooleanValue FINDS;
    public static final ModConfigSpec.BooleanValue GUIDE_FOR_NEW_PLAYERS;
    public static final ModConfigSpec.DoubleValue WILD_METEOR_CHANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        RARE_BUILDINGS = builder
                .comment("How often an ordinary island comes with a rare building. 1 is normal, 2 is twice as often, 0.5 is half",
                        "as often, 0 is never and 20 is always. Explore Skyseeds always look for one, whatever you choose",
                        "here. It only counts for islands you still have to grow.")
                .defineInRange("rareBuildings", 1.0, 0.0, 20.0);
        GROWING_SPEED = builder
                .comment("How fast islands grow. 1 is normal, 2 is twice as fast, 0.5 is half as fast. Lower is easier on a",
                        "slow server; higher can make the game stutter while an island grows.")
                .defineInRange("growingSpeed", 1.0, 0.1, 10.0);
        FINDS = builder
                .comment("Whether every new Overworld island has something small to find on it: a camp somebody left, a cart",
                        "that lost its load, a lantern on a post. Set false for islands without them.")
                .define("finds", true);
        GUIDE_FOR_NEW_PLAYERS = builder
                .comment("Whether everybody gets the Skyfarer's Almanac, the guide of Skyseed, on their first visit to a world.",
                        "You can always craft one from a Skyseed.")
                .define("guideForNewPlayers", true);
        WILD_METEOR_CHANCE = builder
                .comment("Chance [0..1] that a NATURAL overworld island (forest / desert / meadow / rocky / … — not a",
                        "structure, village, ladder or the dedicated meteorite) grown IN THE OVERWORLD also carries a",
                        "small wild meteor: a sky-stone globe with NO Meteorite Core (no free presses). It's the",
                        "standalone way to find your first sky stone for the Meteorite Skyseed. Set 0 to disable — the",
                        "modpack does, gating the meteor behind the dedicated seed instead.")
                .defineInRange("wildMeteorChance", 0.01, 0.0, 1.0);
        SPEC = builder.build();
    }

    private SkyseedCommonConfig() {}

    /** How often rare buildings come, compared with the chance in an island's own file. */
    public static float rareBuildings() {
        return RARE_BUILDINGS.get().floatValue();
    }

    /** How much of an island grows in a tick, compared with normal. */
    public static double growingSpeed() {
        return GROWING_SPEED.get();
    }

    /**
     * Whether the setting called {@code setting} does anything with the mods that are installed. Wild meteors are made of
     * Applied Energistics 2's sky stone. Without that mod the setting is only in the file, not on the screen.
     */
    public static boolean doesSomething(String setting) {
        return Ae2Compat.LOADED || !WILD_METEOR_CHANCE.getPath().contains(setting);
    }

    /** Whether everybody gets the guide on their first visit to a world. */
    public static boolean guideForNewPlayers() {
        return GUIDE_FOR_NEW_PLAYERS.get();
    }

    /** The configured wild-meteor chance, or {@code 0.0} if the config hasn't loaded yet (e.g. early worldgen/tests). */
    public static double wildMeteorChance() {
        try {
            return WILD_METEOR_CHANCE.get();
        } catch (IllegalStateException notLoaded) {
            return 0.0;
        }
    }

    /** Whether islands get something to find; not before the config has loaded. */
    public static boolean finds() {
        try {
            return FINDS.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }
}
