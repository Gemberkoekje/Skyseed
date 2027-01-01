package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.WildHoglins;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.MobEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Shape;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.IntStream;

/** No hoglins on tiny and normal islands. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
public final class HoglinRules {
    /** A normal island has a radius of at most 9, a Large one of at least 11. */
    private static final int LARGE = 10;
    private static final List<String> SMALL_ISLANDS = List.of("forest", "forest_large", "nether_basalt", "nether_forest", "nether_lava", "nether_rocky", "nether_soul");
    private static final List<String> LARGE_ISLANDS = List.of("nether_basalt_large", "nether_forest_large", "nether_rocky_large", "nether_soul_large");
    private static final int ISLANDS = 10;

    private HoglinRules() {}

    /** None comes with the island. */
    public static void noSmallIslandBringsAHoglin(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        int large = 0;
        final var access = helper.getLevel().registryAccess();
        for (final var key : Lookup.registry(access, SkyseedRegistries.THEME).keySet()) {
            final IslandTheme theme = Themes.resolve(access, Id.of(key.toString()));
            large += hoglin(theme.mobs()) && theme.shape().radius().max() >= LARGE ? 1 : 0;
            if (hoglin(theme.mobs()) && theme.shape().radius().max() < LARGE) {
                wrong.add(key.toString());
            }
            for (final BiomeOverride override : theme.biomeOverrides()) {
                final Shape shape = override.shape().orElse(theme.shape());
                if (hoglin(override.mobs().orElse(theme.mobs())) && shape.radius().max() < LARGE) {
                    wrong.add(key + " in " + override.dimension().map(Object::toString).orElse("") + " " + override.biomes());
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "too small for a hoglin: " + wrong);
        helper.assertTrue(large > 0, "the Large ones should still have them");
        helper.succeed();
    }

    /** And none comes by itself, over a Crimson Forest. On a Large island they still do. */
    public static void wildHoglinsNeedALargeIsland(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, List<Integer>> rooms = new TreeMap<>();
        SMALL_ISLANDS.forEach(island -> rooms.put(island, rooms(helper, island)));
        LARGE_ISLANDS.forEach(island -> rooms.put(island, rooms(helper, island)));
        Skyseed.LOGGER.info("[skyseed] the most ground around a hoglin, on {} islands each: {}", ISLANDS, rooms);
        SMALL_ISLANDS.stream().filter(island -> rooms.get(island).stream().anyMatch(room -> room >= WildHoglins.ROOM)).forEach(wrong::add);
        LARGE_ISLANDS.stream().filter(island -> rooms.get(island).stream().filter(room -> room >= WildHoglins.ROOM).count() < ISLANDS / 2).forEach(wrong::add);
        helper.assertTrue(wrong.isEmpty(), "wrong on " + wrong + ": " + rooms);

        final BlockPos small = WorldRules.farAway(helper, 74);
        final BlockPos wide = small.offset(0, 0, 100);
        floor(level, small, 7);
        floor(level, wide, 11);
        helper.assertTrue(!WildHoglins.hasRoom(level, small) && WildHoglins.hasRoom(level, wide), "a floor 15 wide is too small, and one 23 wide isn't");
        helper.succeed();
    }

    /** Of every island: the most ground that a hoglin could find around it. */
    private static List<Integer> rooms(GameTestHelper helper, String island) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island));
        return IntStream.range(0, ISLANDS).mapToObj(n -> {
            final Set<BlockPos> ground = new HashSet<>(IslandGenerator.planIsland(level, WorldRules.farAway(helper, 74), theme,
                    Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:crimson_forest")), RandomSource.create(n * 7919L),
                    new DebugForce(DebugForce.NO_BUILDING, false).withShape(DebugForce.SHAPE_BY_CHANCE)).ground().surface());
            return ground.stream().filter(pos -> pos.getX() % 3 == 0 && pos.getZ() % 3 == 0).mapToInt(pos -> WildHoglins.room(ground::contains, pos)).max().orElse(0);
        }).toList();
    }

    private static void floor(ServerLevel level, BlockPos middle, int half) {
        BlockPos.betweenClosed(middle.offset(-half, 0, -half), middle.offset(half, 0, half))
                .forEach(pos -> level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), 2));
    }

    private static boolean hoglin(List<MobEntry> mobs) {
        return mobs.stream().anyMatch(mob -> mob.entity().path().equals("hoglin"));
    }
}
