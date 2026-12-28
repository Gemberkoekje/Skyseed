package dev.gemberkoekje.skyseed.gametest;

import dev.gemberkoekje.skyseed.islandcheck.IslandExport;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Lets {@code runIslandCheck} start {@link IslandExport} on 1.21.1. Its own namespace keeps it out of the normal gametest
 * run, which only takes the tests of {@code skyseed}. NeoForge goes by the namespace of the test's template, so there is a
 * copy of {@code gametest/region} in {@code data/skyseed_islands}. On 26.1.2 {@code SkyseedTests} registers it.
 */
@GameTestHolder("skyseed_islands")
@PrefixGameTestTemplate(false)
public final class IslandCheck {
    private IslandCheck() {}

    @GameTest(template = "region", timeoutTicks = IslandExport.TIMEOUT_TICKS)
    public static void export(GameTestHelper helper) {
        IslandExport.run(helper);
    }
}
