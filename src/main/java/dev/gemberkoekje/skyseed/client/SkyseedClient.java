package dev.gemberkoekje.skyseed.client;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.SkyseedCommonConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * The part of the mod's entry point that only a player's game has: the settings screen, under Mods, Skyseed, Config.
 * NeoForge makes that screen from the settings themselves. Their names and explanations are the texts
 * {@code skyseed.configuration.*}. A setting that does nothing in this game is left out of it.
 */
@Mod(value = Skyseed.MODID, dist = Dist.CLIENT)
public final class SkyseedClient {
    public SkyseedClient(ModContainer container) {
        final IConfigScreenFactory settings = (mod, parent) -> new ConfigurationScreen(mod, parent,
                (context, setting, element) -> SkyseedCommonConfig.doesSomething(setting) ? element : null);
        container.registerExtensionPoint(IConfigScreenFactory.class, settings);
    }
}
