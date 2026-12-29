package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Grows a cross-dimension twin island at the vanilla 8:1 portal-linked coordinate, so a Ruined Portal seed pairs an
 * overworld frame with a Nether one that links with no extra code (SKYNETHERPLAN → Ruined Portal twins). Pulled out of
 * {@link dev.gemberkoekje.skyseed.entity.IslandSeedEntity} so the thrown seed keeps a single responsibility.
 */
public final class TwinPlacer {
    /** How far apart the heights are at which a twin is tried. */
    private static final int TWIN_STEP = 4;

    private TwinPlacer() {}

    /**
     * Grow a twin island at the 8:1 dimension-linked coordinate in the paired dimension (overworld &harr; nether), so a
     * repaired-and-lit frame on both sides connects with no linking code. The twin germinates the same theme — the
     * dimension itself decides the form (goodies in the overworld, a bare frame in the Nether). It goes straight above or
     * below the linked spot if something is in the way there, so the portals still link.
     *
     * @param thrower who threw the seed; null if nobody did
     * @return false if there is no room for the twin, and so none grows; true otherwise
     */
    public static boolean spawnTwin(ServerLevel origin, BlockPos center, IslandTheme theme, Id themeId, Player thrower) {
        final ResourceKey<Level> to;
        if (origin.dimension() == Level.OVERWORLD) {
            to = Level.NETHER;
        } else if (origin.dimension() == Level.NETHER) {
            to = Level.OVERWORLD;
        } else {
            return true; // twins only pair the overworld and the Nether
        }
        final ServerLevel other = origin.getServer().getLevel(to);
        if (other == null) {
            return true;
        }
        final BlockPos linked = linkedPortalPos(center, to, other);
        if (!IslandGenerator.formValidFor(theme, other.getBiome(linked), linked.getY(), Lookup.dimensionId(other.dimension()))) {
            return true; // the theme doesn't implement the other dimension — no twin
        }
        final Twin twin = findSpot(other, theme, linked, thrower);
        if (twin == null) {
            Skyseed.LOGGER.info("[skyseed] no room for the twin of the portal at {} — {} is full at {}, {}",
                    center.toShortString(), Lookup.dimensionId(other.dimension()), linked.getX(), linked.getZ());
            return false;
        }
        // Crash-resume the twin as its own pending island (5.2) — the highest-value case: a twin grown in the
        // player-less Nether has no other chunk ticket, so a crash mid-grow was the likeliest place to lose content.
        final PendingIsland descriptor = themeId == null ? null : PendingIsland.fresh(
                Lookup.dimensionId(other.dimension()), themeId.value(), twin.center(), "", DebugForce.NONE);
        IslandGrowth.enqueue(new GenerationJob(other, twin.plan(), descriptor));
        return true;
    }

    /** The vanilla 8:1 cross-dimension coordinate (overworld/8 &harr; nether*8), Y kept and clamped to {@code to}. */
    public static BlockPos linkedPortalPos(BlockPos c, ResourceKey<Level> to, ServerLevel toLevel) {
        final int x;
        final int z;
        if (to == Level.NETHER) {
            x = Math.floorDiv(c.getX(), 8);
            z = Math.floorDiv(c.getZ(), 8);
        } else {
            x = c.getX() * 8;
            z = c.getZ() * 8;
        }
        return new BlockPos(x, Mth.clamp(c.getY(), lowest(toLevel), highest(toLevel)), z);
    }

    /** The lowest a twin may grow: above the lava sea in the Nether, otherwise just inside the world. */
    private static int lowest(ServerLevel level) {
        if (level.dimension() == Level.NETHER) {
            return 16;
        }
        //? if >=26.1.2 {
        /*return level.getMinY() + 8;*/
        //?} else {
        return level.getMinBuildHeight() + 8;
        //?}
    }

    /** The highest a twin may grow: below the ceiling in the Nether, otherwise just inside the world. */
    private static int highest(ServerLevel level) {
        if (level.dimension() == Level.NETHER) {
            return 110;
        }
        //? if >=26.1.2 {
        /*return level.getMaxY() - 16;*/
        //?} else {
        return level.getMaxBuildHeight() - 16;
        //?}
    }

    /**
     * Plan the twin where there is room for it on {@code linked}'s exact XZ column, as close to it as possible. The game
     * looks for the other portal over the full height, so a twin that sits higher or lower still links, but never sideways:
     * the opening MUST land on the 8:1 coordinate (the B4 bug — a twin nudged 6 blocks along X let you out 6 blocks beside
     * its frame).
     *
     * @return null if there is no room anywhere on the column. Then no twin grows: the portal still works without one,
     *         since the game makes its own portal on the other side, and whatever is there stays whole.
     */
    public static Twin findSpot(ServerLevel level, IslandTheme theme, BlockPos linked, Player thrower) {
        final IslandClearance clearance = new IslandClearance(level, thrower);
        final String dim = Lookup.dimensionId(level.dimension());
        for (BlockPos c : twinSearchSpots(linked, lowest(level), highest(level))) {
            if (!IslandGenerator.formValidFor(theme, level.getBiome(c), c.getY(), dim)) {
                continue;
            }
            final IslandPlan candidate = planTwinAt(level, theme, c);
            if (clearance.check(candidate).ok()) {
                return new Twin(candidate, c);
            }
        }
        return null;
    }

    /** A planned twin and the centre it grows at (kept so a crash can re-plan the identical twin — 5.2). */
    public record Twin(IslandPlan plan, BlockPos center) {}

    /** The spots to try for the twin: {@code linked} itself, then ever further above and below it, down to {@code lowest}
     *  and up to {@code highest}. All on the same column — see {@link #findSpot}. */
    public static List<BlockPos> twinSearchSpots(BlockPos linked, int lowest, int highest) {
        final List<BlockPos> spots = new ArrayList<>();
        spots.add(linked);
        for (int step = TWIN_STEP; linked.getY() + step <= highest || linked.getY() - step >= lowest; step += TWIN_STEP) {
            if (linked.getY() + step <= highest) {
                spots.add(linked.above(step));
            }
            if (linked.getY() - step >= lowest) {
                spots.add(linked.below(step));
            }
        }
        return spots;
    }

    /** Plan the twin at {@code c} with the linked dimension's own biome, RNG keyed by the centre (deterministic). */
    private static IslandPlan planTwinAt(ServerLevel level, IslandTheme theme, BlockPos c) {
        final RandomSource random = RandomSource.create(level.getSeed() ^ c.asLong());
        return IslandGenerator.planIsland(level, c, theme, level.getBiome(c), random);
    }
}
