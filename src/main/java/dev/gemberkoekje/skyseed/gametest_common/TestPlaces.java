package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.util.RandomSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Locale;
import java.util.OptionalLong;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Where the tests are in the world. What grows on an island follows from its place, so a test that keeps its place has the same
 * islands on every run. By itself Minecraft's test server starts somewhere else every time.
 *
 * <p>All places follow from one number, the start number: {@code -PtestStart=<number>} behind the Gradle command, or
 * {@code random} for other islands. It is in the log, so a run that failed can be repeated exactly. Animals are not part of this:
 * they choose for themselves, so a test with an animal has to wait until something happens and not look at a fixed moment.
 */
@EventBusSubscriber(modid = Skyseed.MODID)
public final class TestPlaces {
    private static final String PROPERTY = "skyseed.testStart";
    private static final int AREA = 40_000;   // more room than any test takes
    private static final int AREAS = 350;     // each way from the middle of the world, which ends at 30 million
    private static OptionalLong start = OptionalLong.empty();

    private TestPlaces() {}

    /** The test server rolls the place of the first test right after its first tick, with the dice of the world. */
    @SubscribeEvent
    static void beforeTheFirstTest(ServerTickEvent.Post event) {
        final String wish = System.getProperty(PROPERTY, "");
        if (start.isPresent() || wish.isEmpty() || !(event.getServer() instanceof GameTestServer)) {
            return;
        }
        final long number = "random".equals(wish) ? ThreadLocalRandom.current().nextInt(1, 1_000_000) : Long.parseLong(wish);
        start = OptionalLong.of(number);
        event.getServer().overworld().getRandom().setSeed(number);
        Skyseed.LOGGER.info("The tests have start number {}. For the same islands again: -PtestStart={}", number, number);
    }

    /** Without a start number nothing fails, but every run would quietly have other islands again. */
    public static void theTestsHaveFixedPlaces(GameTestHelper helper) {
        helper.assertTrue(start.isPresent() || !(helper.getLevel().getServer() instanceof GameTestServer),
                "the tests have no start number; build.gradle gives it to the run gameTestServer");
        helper.succeed();
    }

    /**
     * A corner of the world for this test only, at the height of the sea. It follows from the name of the test, so it stays the same
     * when there are more tests or fewer.
     */
    static BlockPos of(GameTestHelper helper) {
        if (start.isEmpty()) {
            return helper.absolutePos(new BlockPos(8, 8, 8)).offset(6000, 0, 6000); // started in another way, such as with /test
        }
        final RandomSource dice = RandomSource.create(start.getAsLong() * 0x9E3779B97F4A7C15L ^ name(helper).hashCode());
        return new BlockPos(coordinate(dice), 0, coordinate(dice));
    }

    private static int coordinate(RandomSource dice) {
        return dice.nextIntBetweenInclusive(-AREAS, AREAS) * AREA + dice.nextInt(16); // not always at the edge of a chunk
    }

    private static String name(GameTestHelper helper) {
        //? if >=26.1.2 {
        /*return helper.testInfo.id().getPath();*/
        //?} else {
        return helper.testInfo.getTestName().toLowerCase(Locale.ROOT);
        //?}
    }
}
