package dev.gemberkoekje.skyseed.gametest;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.gametest_common.WorldRules;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Collection;

/** Starts {@link WorldRules} on 1.21.1. On 26.1.2 {@code SkyseedTests} registers the same tests. */
@GameTestHolder(Skyseed.MODID)
@PrefixGameTestTemplate(false)
public final class WorldRulesTests {
    private WorldRulesTests() {}

    @GameTestGenerator
    public static Collection<TestFunction> worldRules() {
        return WorldRules.TESTS.entrySet().stream().map(test -> new TestFunction("defaultBatch", test.getKey(),
                Skyseed.MODID + ":gametest/region", 200, 0L, true, test.getValue())).toList();
    }
}
