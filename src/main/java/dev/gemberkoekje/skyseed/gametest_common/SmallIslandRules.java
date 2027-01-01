package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.WildMobs;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.MobEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Shape;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.IntStream;

/** Tiny and normal islands in the Nether are less dangerous. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
public final class SmallIslandRules {
    private static final String NETHER = "minecraft:the_nether";
    /** A tiny island has a radius of at most 5, a normal one of at most 9, and a Large one of at least 11. */
    private static final int NORMAL = 6;
    private static final int LARGE = 10;
    private static final Set<String> ONLY_ON_LARGE = Set.of("hoglin", "ghast");
    private static final Set<String> AT_MOST_ONE_ON_TINY = Set.of("skeleton", "magma_cube");
    private static final List<String> TINY_ISLANDS = List.of("ancient", "ancient_large", "badlands_large", "desert", "desert_large", "forest", "forest_large");
    private static final List<String> NORMAL_ISLANDS = List.of("nether_basalt", "nether_forest", "nether_rocky", "nether_soul");
    private static final List<String> LARGE_ISLANDS = List.of("nether_basalt_large", "nether_forest_large", "nether_rocky_large", "nether_soul_large");
    private static final int ISLANDS = 10;

    private SmallIslandRules() {}

    /** What comes with the island. */
    public static void smallNetherIslandsBringLessDanger(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        final Set<String> onLarge = new TreeSet<>();
        final var access = helper.getLevel().registryAccess();
        for (final var key : Lookup.registry(access, SkyseedRegistries.THEME).keySet()) {
            final IslandTheme theme = Themes.resolve(access, Id.of(key.toString()));
            if (theme.baseValidIn(NETHER)) {
                check(key.toString(), theme.shape(), theme.mobs(), wrong, onLarge);
            }
            for (final BiomeOverride override : theme.biomeOverrides()) {
                if (override.dimension().map(NETHER::equals).orElse(theme.baseValidIn(NETHER))) {
                    check(key + " in " + override.biomes(), override.shape().orElse(theme.shape()), override.mobs().orElse(List.of()), wrong, onLarge);
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "too dangerous for a small island: " + wrong);
        helper.assertTrue(onLarge.equals(ONLY_ON_LARGE), "the Large ones should still have all of them, and have only " + onLarge);
        helper.succeed();
    }

    private static void check(String island, Shape shape, List<MobEntry> mobs, Set<String> wrong, Set<String> onLarge) {
        for (final MobEntry mob : mobs) {
            final String name = mob.entity().path();
            if (ONLY_ON_LARGE.contains(name)) {
                (shape.radius().max() < LARGE ? wrong : onLarge).add(shape.radius().max() < LARGE ? name + " on " + island : name);
            }
            if (AT_MOST_ONE_ON_TINY.contains(name) && shape.radius().max() < NORMAL && (mob.count().max() > 1 || mob.chance() > 0.25f)) {
                wrong.add(name + " on " + island);
            }
        }
    }

    /** What the game brings by itself: hoglins and ghasts need a Large island, skeletons and magma cubes at least a normal one. */
    public static void wildMonstersNeedRoom(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, List<Integer>> rooms = new TreeMap<>();
        for (final List<String> islands : List.of(TINY_ISLANDS, NORMAL_ISLANDS, LARGE_ISLANDS)) {
            islands.forEach(island -> rooms.put(island, rooms(helper, island)));
        }
        Skyseed.LOGGER.info("[skyseed] the most ground around a monster, on {} islands each: {}", ISLANDS, rooms);
        final Set<String> wrong = new TreeSet<>();
        TINY_ISLANDS.stream().filter(island -> rooms.get(island).stream().anyMatch(room -> room >= WildMobs.NORMAL)).forEach(wrong::add);
        NORMAL_ISLANDS.stream().filter(island -> rooms.get(island).stream().anyMatch(room -> room < WildMobs.NORMAL || room >= WildMobs.LARGE)).forEach(wrong::add);
        LARGE_ISLANDS.stream().filter(island -> rooms.get(island).stream().filter(room -> room >= WildMobs.LARGE).count() < ISLANDS * 3 / 4).forEach(wrong::add);
        helper.assertTrue(wrong.isEmpty(), "wrong on " + wrong + ": " + rooms);

        final BlockPos tiny = WorldRules.farAway(helper, 74);
        final BlockPos normal = tiny.offset(0, 0, 100);
        final BlockPos large = tiny.offset(0, 0, 200);
        floor(level, tiny, 3);
        floor(level, normal, 7);
        floor(level, large, 11);
        for (final EntityType<?> monster : List.of(EntityType.HOGLIN, EntityType.GHAST)) {
            helper.assertTrue(!WildMobs.hasRoom(level, monster, normal) && WildMobs.hasRoom(level, monster, large), monster + " needs a Large island");
        }
        for (final EntityType<?> monster : List.of(EntityType.SKELETON, EntityType.MAGMA_CUBE)) {
            helper.assertTrue(!WildMobs.hasRoom(level, monster, tiny) && WildMobs.hasRoom(level, monster, normal), monster + " needs a normal island");
        }
        helper.assertTrue(WildMobs.hasRoom(level, EntityType.PIGLIN, tiny), "a piglin comes everywhere");
        helper.succeed();
    }

    /** Of every island: the most ground that a monster could find around it. */
    private static List<Integer> rooms(GameTestHelper helper, String island) {
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER); // anywhere else they all are tufts of grass
        final IslandTheme theme = Themes.resolve(nether.registryAccess(), Id.of("skyseed:" + island));
        return IntStream.range(0, ISLANDS).mapToObj(n -> {
            final Set<BlockPos> ground = new HashSet<>(IslandGenerator.planIsland(nether, WorldRules.farAway(helper, 74).atY(90), theme,
                    Lookup.biomeHolder(nether.registryAccess(), Id.of("minecraft:crimson_forest")), RandomSource.create(n * 7919L),
                    new DebugForce(DebugForce.NO_BUILDING, false).withShape(DebugForce.SHAPE_BY_CHANCE)).ground().surface());
            return ground.stream().filter(pos -> Math.floorMod(pos.getX(), 3) == 0 && Math.floorMod(pos.getZ(), 3) == 0)
                    .mapToInt(pos -> WildMobs.room(ground::contains, pos)).max().orElse(0);
        }).toList();
    }

    private static void floor(ServerLevel level, BlockPos middle, int half) {
        BlockPos.betweenClosed(middle.offset(-half, 0, -half), middle.offset(half, 0, half))
                .forEach(pos -> level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), 2));
    }
}
