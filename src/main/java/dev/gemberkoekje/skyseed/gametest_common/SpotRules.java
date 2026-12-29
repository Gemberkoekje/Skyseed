package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.CrashRecovery;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;

/** Where buildings stand on their island. */
public final class SpotRules {
    /** How many islands of each kind get each of their buildings. */
    private static final int ISLANDS = 3;
    /** Where the terrain of an island ends, as seen from its middle: small, large and huge ones. */
    private static final int LARGE = 14;
    private static final int HUGE = 24;

    private SpotRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("buildings_stand_anywhere_they_fit", SpotRules::buildingsStandAnywhereTheyFit);
        tests.put("an_island_from_before_keeps_its_building_in_the_middle", SpotRules::anIslandFromBeforeKeepsItsBuildingInTheMiddle);
        return tests;
    }

    /** Every building there is, on every island it can come on. */
    public static void buildingsStandAnywhereTheyFit(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        final Map<String, int[]> moved = new HashMap<>();
        for (final ServerLevel level : helper.getLevel().getServer().getAllLevels()) {
            for (final var key : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME).keySet()) {
                final Id id = Id.of(key.toString());
                final IslandTheme theme = Themes.resolve(level.registryAccess(), id);
                if (!theme.baseValidIn(Lookup.dimensionId(level.dimension())) || id.path().startsWith("gametest")) {
                    continue;
                }
                for (int rare = theme.jigsaw().isPresent() ? -1 : 0; rare < theme.rareStructures().size(); rare++) {
                    for (int n = 0; n < ISLANDS; n++) {
                        final BlockPos center = new BlockPos(100_000 + 517 * n, 120, 100_000 + 331 * rare);
                        final IslandPlan plan = IslandGenerator.planIsland(level, center, theme,
                                Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains")), RandomSource.create(n),
                                rare < 0 ? new DebugForce(DebugForce.NO_BUILDING, false) : DebugForce.rare(rare));
                        if (plan.jigsaws().isEmpty()) {
                            continue; // a building of a mod that isn't there
                        }
                        final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
                        final String name = site.pool().path() + " on " + id.path() + " " + n;
                        final boolean away = !site.origin().atY(0).equals(center.atY(0));
                        if (away) {
                            fault(plan, site, name, wrong);
                        }
                        if (site.reach() > 0 || plan.twinTheme().isPresent() || theme.ladderShaft().isPresent()) {
                            if (away) {
                                wrong.add(name + " should be in the middle");
                            }
                            continue;
                        }
                        final double edge = plan.ground().bottom().stream().mapToDouble(p -> Math.sqrt(p.atY(0).distSqr(center.atY(0)))).max().orElse(0);
                        final int[] count = moved.computeIfAbsent(edge < LARGE ? "small" : edge < HUGE ? "large" : "huge", k -> new int[2]);
                        count[0] += away ? 1 : 0;
                        count[1]++;
                    }
                }
            }
        }
        final Map<String, Integer> share = new HashMap<>();
        moved.forEach((size, count) -> share.put(size, 100 * count[0] / count[1]));
        Skyseed.LOGGER.info("[skyseed] buildings that don't stand in the middle, in percent: {}", share);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " buildings stand wrong: " + wrong.stream().limit(6).toList());
        helper.assertTrue(share.get("huge") >= 60 && share.get("large") >= 50 && share.get("small") >= 25,
                "too many buildings are still in the middle: " + share);
        helper.succeed();
    }

    /** What is wrong with the ground a building stands on. */
    private static void fault(IslandPlan plan, IslandPlan.JigsawSite site, String name, Set<String> wrong) {
        final Set<BlockPos> island = new HashSet<>();
        plan.ground().bottom().forEach(p -> island.add(p.atY(0)));
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        plan.blocks().forEach(b -> blocks.put(b.pos(), b.state()));
        final int pad = site.pad();
        for (int dx = -pad; dx <= pad; dx++) {
            for (int dz = -pad; dz <= pad; dz++) {
                if (dx * dx + dz * dz > pad * pad) {
                    continue;
                }
                final BlockPos column = site.origin().offset(dx, 0, dz).atY(0);
                if (!island.contains(column)) {
                    wrong.add(name + " stands over the edge");
                }
                for (int y = site.origin().getY() - 4; y <= site.origin().getY() + 1; y++) {
                    if (blocks.containsKey(column.atY(y)) && !blocks.get(column.atY(y)).getFluidState().isEmpty()) {
                        wrong.add(name + " stands in the water");
                    }
                }
            }
        }
    }

    public static void anIslandFromBeforeKeepsItsBuildingInTheMiddle(GameTestHelper helper) {
        // An island that was still growing when the game stopped is planned again. If it was planned by a version that put every
        // building in the middle, half of that is there already.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, 13);
        final PendingIsland before = PendingIsland.fresh("minecraft:overworld", "skyseed:huge_forest", center, "minecraft:plains",
                DebugForce.rare(0));
        final IslandPlan now = CrashRecovery.replan(level, before.of(CrashRecovery.replan(level, before).orElseThrow())).orElseThrow();
        helper.assertTrue(CrashRecovery.replan(level, before).orElseThrow().jigsaws().get(0).origin().atY(0).equals(center.atY(0)),
                "an island from before should have its building in the middle");
        helper.assertTrue(!now.jigsaws().get(0).origin().atY(0).equals(center.atY(0)), "the test needs a building that moves");
        helper.succeed();
    }
}
