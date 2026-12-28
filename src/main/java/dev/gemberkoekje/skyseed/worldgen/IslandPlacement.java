package dev.gemberkoekje.skyseed.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

/**
 * Tests whether a planned island can grow at its centre without interpenetrating existing blocks or burying a player.
 * It is a <em>block-level overlap</em> check on the island's own blocks (not a clearance volume), so two islands may
 * sit flush against each other — touching is fine, only real interpenetration is rejected. When it doesn't fit, the
 * result carries the centroid of the blocks that are in the way, so the caller can nudge the island <em>off</em> them
 * (horizontally first) rather than blindly upward.
 *
 * <p>Pure geometry: the caller supplies world occupancy and player positions, so this is unit-testable without a
 * world (see the gametest).
 */
public final class IslandPlacement {
    private IslandPlacement() {}

    /** A few overlapping blocks (touching rims, a stray leaf) are fine, since the island grows around them ({@link
     *  GenerationJob}); more than this is a real collision. */
    private static final int GRAZE_TOLERANCE = 8;

    /** Tests one world position, e.g. whether it is solid enough to block an island (non-air, non-replaceable). */
    @FunctionalInterface
    public interface Occupancy {
        boolean solid(int x, int y, int z);
    }

    /** Result of a fit test: whether the island can grow as-is, and (if not) the centroid of what's in the way. */
    public record Fit(boolean ok, double blockedX, double blockedY, double blockedZ) {}

    /**
     * @return whether {@code plan} can grow as planned — no meaningful overlap with existing solids, and no block
     *         landing on a player's body. Adjacency/touching is allowed. On a failure the {@link Fit} carries the
     *         centroid of the blocked blocks for the caller to push away from.
     */
    public static Fit check(IslandPlan plan, Iterable<Vec3> players, Occupancy occupied) {
        return check(plan, players, occupied, (x, y, z) -> false);
    }

    /** As above, and also rejects any block that is {@code offLimits} (land where the thrower may not build). */
    public static Fit check(IslandPlan plan, Iterable<Vec3> players, Occupancy occupied, Occupancy offLimits) {
        final Tally tally = new Tally(players, occupied, offLimits);
        for (IslandPlan.BlockPlacement bp : plan.blocks()) {
            tally.add(bp.pos().getX(), bp.pos().getY(), bp.pos().getZ());
        }
        return tally.fit(GRAZE_TOLERANCE);
    }

    /**
     * Whether the structures of an island fit, with everything that is built around them. Unlike the rim of an island, not
     * a single block may be in the way: here it is someone's house, and a structure replaces what it lands on.
     */
    public static Fit check(Footprint structures, Iterable<Vec3> players, Occupancy occupied, Occupancy offLimits) {
        final Tally tally = new Tally(players, occupied, offLimits);
        for (BoundingBox box : structures.room()) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    for (int y = box.minY(); y <= box.maxY(); y++) {
                        tally.add(x, y, z);
                    }
                }
            }
        }
        return tally.fit(0);
    }

    /** Counts what is in the way, and where. */
    private static final class Tally {
        private final Iterable<Vec3> players;
        private final Occupancy occupied;
        private final Occupancy offLimits;
        private int overlap = 0;
        private int blocked = 0;
        private long sx = 0, sy = 0, sz = 0;
        private boolean never = false;

        private Tally(Iterable<Vec3> players, Occupancy occupied, Occupancy offLimits) {
            this.players = players;
            this.occupied = occupied;
            this.offLimits = offLimits;
        }

        private void add(int x, int y, int z) {
            boolean inTheWay = false;
            if (occupied.solid(x, y, z)) {
                overlap++;
                inTheWay = true;
            }
            if (offLimits.solid(x, y, z) || onPlayer(x, y, z)) {
                never = true;
                inTheWay = true;
            }
            if (inTheWay) {
                blocked++;
                sx += x;
                sy += y;
                sz += z;
            }
        }

        /** True if this block sits where a player's body (the feet or head block) is. */
        private boolean onPlayer(int x, int y, int z) {
            for (Vec3 player : players) {
                final int feet = Mth.floor(player.y);
                if (x == Mth.floor(player.x) && z == Mth.floor(player.z) && (y == feet || y == feet + 1)) {
                    return true;
                }
            }
            return false;
        }

        private Fit fit(int tolerance) {
            if (!never && overlap <= tolerance) {
                return new Fit(true, 0, 0, 0);
            }
            return new Fit(false, (double) sx / blocked, (double) sy / blocked, (double) sz / blocked);
        }
    }
}
