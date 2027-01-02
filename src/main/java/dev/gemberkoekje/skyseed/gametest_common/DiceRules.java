package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.where.WhereFinder;
import dev.gemberkoekje.skyseed.where.WhereItGrows;
import dev.gemberkoekje.skyseed.worldgen.BuildingMemory;
import dev.gemberkoekje.skyseed.worldgen.CrashRecovery;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
//? if >=26.1.2
/*import net.minecraft.nbt.NbtOps;*/
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** What comes by chance on an island. Written once for both Minecraft versions, see {@link WorldRules#TESTS}. */
public final class DiceRules {
    private static final int PLACES = 2000;

    private DiceRules() {}

    /** How many of the places {@code n} the rule holds for, as a part of all. */
    private static double share(int places, IntPredicate rule) {
        return IntStream.range(0, places).filter(rule).count() / (double) places;
    }

    public static void islandsNextToEachOtherDiffer(GameTestHelper helper) {
        // Of two islands with three kinds to choose from, one in three pairs is alike. Before the dice were mixed that was four in
        // five for islands 64 blocks apart, and all of them for 1024.
        final ServerLevel level = helper.getLevel();
        final BlockPos home = WorldRules.farAway(helper, 1);
        final Map<String, Double> alike = new TreeMap<>();
        for (final int apart : List.of(1, 16, 64, 1024, 4096)) {
            for (final Direction way : List.of(Direction.EAST, Direction.SOUTH, Direction.UP)) {
                if (way != Direction.UP || apart == 1) {
                    for (int dice = 0; dice < 3; dice++) {
                        final int skip = dice;
                        alike.put(apart + " " + way + ", throw " + (dice + 1), share(PLACES, n -> {
                            final BlockPos here = way == Direction.UP ? home.offset(n, 0, 0) : home.relative(way, n * apart);
                            return kind(level, here, skip) == kind(level, here.relative(way, apart), skip);
                        }));
                    }
                }
            }
        }
        Skyseed.LOGGER.info("[skyseed] neighbours of the same kind, where it should be 0.33: {}", alike);
        alike.values().removeIf(part -> part > 0.27 && part < 0.40);
        helper.assertTrue(alike.isEmpty(), "islands next to each other are alike too often or too seldom: " + alike);
        helper.succeed();
    }

    /** One of three, by the throw that comes after {@code skip} others. */
    private static int kind(ServerLevel level, BlockPos at, int skip) {
        final RandomSource dice = IslandDice.at(level, at);
        IntStream.range(0, skip).forEach(n -> dice.nextFloat());
        return (int) (dice.nextFloat() * 3);
    }

    public static void anIslandFromBeforeKeepsItsDice(GameTestHelper helper) {
        // An island that was growing when the mod was updated is half there already, so it has to be finished as it was planned.
        final ServerLevel level = helper.getLevel();
        int changed = 0;
        for (int n = 0; n < 10; n++) {
            final BlockPos center = WorldRules.farAway(helper, 3).offset(0, 0, 80 * n);
            final var theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:forest"));
            final var plains = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains"));
            final IslandPlan old = IslandGenerator.planIsland(level, center, theme, plains, RandomSource.create(level.getSeed() ^ center.asLong()), DebugForce.NONE,
                    BuildingMemory.EMPTY, Optional.empty(), Optional.empty(), IslandGenerator.Planned.SINCE_BUILDINGS_MOVE);
            final IslandPlan now = IslandGenerator.planIsland(level, center, theme, plains, IslandDice.at(level, center), DebugForce.NONE);
            final PendingIsland growing = PendingIsland.fresh("minecraft:overworld", "skyseed:forest", center, "minecraft:plains", DebugForce.NONE);
            final SkyseedWorldData data = new SkyseedWorldData();
            data.putPendingIsland(growing.of(old));
            helper.assertTrue(again(level, data, true).equals(old.blocks()), "an island from before the new dice comes back different");
            data.putPendingIsland(growing.of(now));
            helper.assertTrue(again(level, data, false).equals(now.blocks()), "an island with the new dice comes back different");
            changed += old.blocks().equals(now.blocks()) ? 0 : 1;
        }
        helper.assertTrue(changed >= 8, "the test needs islands that are different with the new dice, not " + changed);
        helper.succeed();
    }

    /** The ground under a building was a circle before it followed the building. That came in the same version as the new dice. */
    public static void anIslandFromBeforeKeepsItsRoundGround(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, 15);
        final var theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:stable"));
        final var plains = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains"));
        final IslandPlan plan = IslandGenerator.planIsland(level, center, theme, plains, RandomSource.create(level.getSeed() ^ center.asLong()), DebugForce.NONE,
                BuildingMemory.EMPTY, Optional.empty(), Optional.empty(), IslandGenerator.Planned.SINCE_BUILDINGS_MOVE);
        final IslandPlan now = IslandGenerator.planIsland(level, center, theme, plains, RandomSource.create(level.getSeed() ^ center.asLong()), DebugForce.NONE);
        final SkyseedWorldData data = new SkyseedWorldData();
        data.putPendingIsland(PendingIsland.fresh("minecraft:overworld", "skyseed:stable", center, "minecraft:plains", DebugForce.NONE).of(plan));
        final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
        helper.assertTrue(isRound(plan.blocks(), site), "the ground of an island from before should be a circle");
        helper.assertTrue(again(level, data, true).equals(plan.blocks()), "an island with round ground comes back different");
        helper.assertTrue(!now.blocks().equals(plan.blocks()), "an island that is thrown now should have other ground");
        helper.succeed();
    }

    /** Whether the whole round plot of {@code site} is level. */
    private static boolean isRound(List<IslandPlan.BlockPlacement> blocks, IslandPlan.JigsawSite site) {
        final Set<BlockPos> there = blocks.stream().map(IslandPlan.BlockPlacement::pos).collect(Collectors.toSet());
        final BlockPos middle = site.origin().below();
        return BlockPos.betweenClosedStream(middle.offset(-site.pad(), 0, -site.pad()), middle.offset(site.pad(), 0, site.pad()))
                .filter(p -> p.distSqr(middle) <= site.pad() * site.pad()).allMatch(there::contains);
    }

    /** The blocks of the one island in {@code data} after a stop. If {@code before}, as a version that didn't say which dice it used saved it. */
    private static List<IslandPlan.BlockPlacement> again(ServerLevel level, SkyseedWorldData data, boolean before) {
        final Consumer<CompoundTag> old = saved -> {
            if (before) {
                ((ListTag) saved.get("PendingIslands")).forEach(island -> ((CompoundTag) island).remove("Dice"));
            }
        };
        //? if >=26.1.2 {
        /*final CompoundTag saved = (CompoundTag) SkyseedWorldData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        old.accept(saved);
        final SkyseedWorldData loaded = SkyseedWorldData.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();*/
        //?} else {
        final CompoundTag saved = data.save(new CompoundTag(), level.registryAccess());
        old.accept(saved);
        final SkyseedWorldData loaded = SkyseedWorldData.load(saved, level.registryAccess());
        //?}
        return CrashRecovery.replan(level, loaded.pendingIslands().iterator().next()).orElseThrow().blocks();
    }

    public static void oneIslandInThreeHasSomethingToFind(GameTestHelper helper) {
        final BlockPos home = WorldRules.farAway(helper, 1);
        final double finds = share(PLACES, n -> Finds.comesTo(helper.getLevel(), home.offset(n % 50 * 64, 0, n / 50 * 64)));
        Skyseed.LOGGER.info("[skyseed] islands with something to find: {}", finds);
        helper.assertTrue(Math.abs(finds - Finds.CHANCE) < 0.06, "something to find comes on " + finds + " of the islands");
        // And not always on the same kind of island.
        final double both = share(PLACES, n -> Finds.comesTo(helper.getLevel(), home.offset(n * 64, 0, 0)) && kind(helper.getLevel(), home.offset(n * 64, 0, 0), 0) == 0);
        helper.assertTrue(Math.abs(both - Finds.CHANCE / 3) < 0.05, "one of three kinds of islands has something to find on " + both + " of all islands");
        helper.succeed();
    }

    public static void waterComesNowAndThenOverWater(GameTestHelper helper) {
        // Half of the Forest islands over an ocean or a river have water, and the others none at all: no waterfalls either. An Aquatic
        // island always has it, or a building that brings its own, such as the watermill.
        final ServerLevel level = helper.getLevel();
        final Map<String, Double> wet = new TreeMap<>();
        for (final String island : List.of("forest", "forest_large", "huge_forest", "aquatic", "aquatic_large")) {
            for (final String biome : List.of("ocean", "deep_ocean", "river")) {
                final int islands = island.startsWith("huge") ? 24 : 80;
                wet.put(island + " over " + biome, share(islands, n -> {
                    final IslandPlan plan = WorldRules.plan(level, island, "minecraft:" + biome, WorldRules.farAway(helper, 4).offset(0, 0, 64 * n));
                    return island.startsWith("aquatic") && plan.building().isPresent()
                            || plan.blocks().stream().anyMatch(block -> block.state().is(Blocks.WATER));
                }));
            }
        }
        Skyseed.LOGGER.info("[skyseed] islands with water: {}", wet);
        final Set<String> wrong = wet.entrySet().stream().filter(e -> e.getKey().startsWith("aquatic") ? e.getValue() < 1
                : Math.abs(e.getValue() - 0.5) > (e.getKey().startsWith("huge") ? 0.4 : 0.25)).map(Object::toString).collect(Collectors.toCollection(TreeSet::new));
        helper.assertTrue(wrong.isEmpty(), "islands with water: " + wrong);
        helper.succeed();
    }

    public static void aWildSeedFindsDryLandOverWater(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var access = level.registryAccess();
        final Map<Id, String> sizes = Map.of(ExploreThemes.WILD, "%s", ExploreThemes.MARKER, "%s", ExploreThemes.WILD_LARGE, "%s_large",
                ExploreThemes.MARKER_LARGE, "%s_large", ExploreThemes.WILD_HUGE, "huge_%s", ExploreThemes.MARKER_HUGE, "huge_%s");
        final Map<String, List<String>> lands = Map.of("ocean", List.of("aquatic", "meadow"), "deep_cold_ocean", List.of("aquatic", "meadow"),
                "river", List.of("aquatic", "meadow"), "frozen_ocean", List.of("aquatic", "frozen"), "frozen_river", List.of("aquatic", "frozen"),
                "beach", List.of("aquatic"), "plains", List.of("meadow"), "desert", List.of("desert"), "forest", List.of("forest"));
        sizes.forEach((seed, size) -> lands.forEach((biome, families) -> {
            final var holder = Lookup.biomeHolder(access, Id.of("minecraft:" + biome));
            final List<String> expected = families.stream().map(family -> "skyseed:" + size.formatted(family)).toList();
            final List<String> options = ExploreThemes.options(seed, holder).stream().map(Id::value).toList();
            helper.assertTrue(options.equals(expected), seed.value() + " over " + biome + " grows " + options + " and not " + expected);
            options.forEach(option -> helper.assertTrue(Themes.resolve(access, Id.of(option)) != null, "there is no island " + option));
            final double first = share(PLACES, n -> ExploreThemes.pick(seed, holder,
                    IslandDice.at(level, WorldRules.farAway(helper, 1).offset(0, 0, n * 64), "land")).value().equals(expected.get(0)));
            helper.assertTrue(Math.abs(first - 1.0 / expected.size()) < 0.06, seed.value() + " over " + biome + " grows " + expected.get(0) + " " + first + " of the time");
        }));

        // And the list says so: a lake island over an ocean only in half of the throws.
        final Map<String, Set<Float>> chances = new TreeMap<>();
        for (final WhereItGrows.Page page : WhereFinder.find(level.getServer()).pages()) {
            if (BuiltInRegistries.ITEM.getKey(page.seed()).getPath().equals("wild_skyseed")) {
                page.grown().forEach(grown -> chances.computeIfAbsent(grown.amount().source(), island -> new TreeSet<>()).add(grown.amount().chance()));
            }
        }
        helper.assertTrue(chances.getOrDefault("skyseed:aquatic", Set.of()).equals(Set.of(0.5f, 1f)) // over a beach always
                && chances.get("skyseed:meadow").equals(Set.of(0.5f, 1f)) && chances.get("skyseed:desert").equals(Set.of(1f)),
                "the list of a Wild Skyseed has these chances: " + chances);
        helper.succeed();
    }
}
