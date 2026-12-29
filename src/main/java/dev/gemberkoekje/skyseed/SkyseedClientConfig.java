package dev.gemberkoekje.skyseed;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * A player's own settings, saved in {@code config/skyseed-client.toml} and shown under Mods, Skyseed, Config.
 *
 * <p>{@link #PRECISE_THROW} is the throw mode, which the throw-mode key changes as well. It is read when a seed is thrown,
 * to tell the server whether it was a Classic or a Precise throw. {@link #SKYBLOCK_FIRST} is about the screen for a new
 * world.
 *
 * <p>A new setting also needs a name and an explanation in every language file: {@code skyseed.configuration.<name>} and
 * {@code skyseed.configuration.<name>.tooltip}.
 */
public final class SkyseedClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue PRECISE_THROW;
    public static final ModConfigSpec.BooleanValue SKYBLOCK_FIRST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        PRECISE_THROW = builder
                .comment("Skyseed throw mode. true = Precise (direct placement along your look vector, the",
                        "default); false = Classic (charged physics arc). Toggle in-game with the throw-mode key.")
                .define("preciseThrowMode", true);
        SKYBLOCK_FIRST = builder
                .comment("Whether the screen for a new world starts with the Skyblock world type chosen, and structures off.",
                        "You can always choose another type. Turn this off in a modpack where Skyblock isn't the main thing.")
                .define("skyblockFirst", true);
        SPEC = builder.build();
    }

    private SkyseedClientConfig() {}
}
