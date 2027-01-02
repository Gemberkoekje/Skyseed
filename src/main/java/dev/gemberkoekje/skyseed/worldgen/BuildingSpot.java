package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Chooses where on its island a building stands: anywhere its whole plot has dry and fairly level ground, if possible with a
 * block to spare on every side. On a small island that is a few steps from the middle at most, on a huge one it can be
 * anywhere. On a steep hill only the top is level enough.
 * What doesn't fit anywhere else stays in the middle, where every building used to stand.
 *
 * <p>The plot is measured in the terrain as it is before the building: the pond, the caves and a meteor's crater are there
 * already, plants and trees come later and keep out of its way.
 */
final class BuildingSpot {
    /** How far the ground may rise above the plot, right beside it: one step is easy to walk up. */
    private static final int STEP_UP = 1;
    /** How far the ground may drop below the plot. It is filled up and banked, see {@link Groundwork}. */
    private static final int STEP_DOWN = 3;
    /** How far the plot stays from open water, so that levelling it doesn't let a pond run out. */
    private static final int BANK = 2;
    /** How many blocks there are at least between two plots on one island. */
    private static final int APART = 4;
    /** How many plots that look fine from above are tried with the building itself. */
    private static final int MOST_TRIES = 24;

    private final ServerLevel level;
    private final IslandPlan.JigsawSite inTheMiddle;
    private final int pad;
    private final List<Plot> taken;
    private final List<BlockPos> ground;
    private final Map<Long, Integer> tops = new HashMap<>();
    private final Map<Long, Integer> bottoms = new HashMap<>();
    private final Set<Long> wet = new HashSet<>();
    /** The building's pieces, seen from its anchor. Which way it faces follows from the chunk its anchor is in. */
    private final Map<Long, List<BoundingBox>> pieces = new HashMap<>();

    private BuildingSpot(ServerLevel level, TerrainBuffers buffers, IslandPlan.JigsawSite inTheMiddle, List<Plot> taken) {
        this.taken = taken;
        this.level = level;
        this.inTheMiddle = inTheMiddle;
        this.pad = inTheMiddle.pad();
        this.ground = buffers.surfaceList();
        ground.forEach(p -> tops.merge(column(p.getX(), p.getZ()), p.getY(), Math::max));
        buffers.bottomList().forEach(p -> bottoms.merge(column(p.getX(), p.getZ()), p.getY(), Math::min));
        buffers.blockMap().forEach(this::addWater);
    }

    /**
     * Whether a building may stand somewhere else than in the middle. Not one that sprawls over the edge anyway, such as a
     * village, or that stands on stilts in the water of the middle.
     */
    static boolean mayMove(JigsawConfig building) {
        return building.reach() == 0 && building.stiltHeight() == 0 && building.pad() > 0;
    }

    /**
     * How far the building moves from the middle.
     *
     * @param inTheMiddle the building as it would stand in the middle, on a plot at height {@code floor}
     * @param dice        dice of its own, so that the rest of the island comes out the same
     */
    static BlockPos choose(ServerLevel level, TerrainBuffers buffers, IslandPlan.JigsawSite inTheMiddle, int floor, RandomSource dice) {
        return new BuildingSpot(level, buffers, inTheMiddle, List.of()).choose(floor, dice).orElse(BlockPos.ZERO);
    }

    /** The plot of a building: a disc of {@code pad} blocks to each side of {@code spot}. */
    record Plot(BlockPos spot, int pad) {}

    /**
     * As {@link #choose}, for one more building on an island that has some already. It keeps away from their plots.
     *
     * @return how far it moves from the middle, or nothing if there is no place for it
     */
    static Optional<BlockPos> besides(ServerLevel level, TerrainBuffers buffers, IslandPlan.JigsawSite inTheMiddle, int floor, List<Plot> taken, RandomSource dice) {
        return new BuildingSpot(level, buffers, inTheMiddle, taken).choose(floor, dice);
    }

    private Optional<BlockPos> choose(int floor, RandomSource dice) {
        final BlockPos middle = inTheMiddle.origin().atY(floor);
        final int most = misfit(middle, middle); // it may not fit worse than it did there
        for (int margin = 1; margin >= 0; margin--) {
            final Optional<BlockPos> move = choose(middle, most, margin, dice);
            if (move.isPresent() && !(taken.isEmpty() && move.get().equals(BlockPos.ZERO))) { // the middle is for when nothing else fits
                return move;
            }
        }
        return Optional.empty();
    }

    private Optional<BlockPos> choose(BlockPos middle, int most, int margin, RandomSource dice) {
        final List<BlockPos> left = new ArrayList<>(ground);
        int tries = 0;
        while (!left.isEmpty() && tries < MOST_TRIES) {
            // Any spot, in any order: take one out and put the last one in its place.
            final int n = dice.nextInt(left.size());
            final BlockPos at = left.get(n);
            left.set(n, left.get(left.size() - 1));
            left.remove(left.size() - 1);
            final int height = plotHeight(at, margin);
            if (height == Integer.MIN_VALUE) {
                continue;
            }
            tries++;
            final BlockPos spot = at.atY(height);
            if (misfit(spot, middle) <= most) {
                return Optional.of(spot.subtract(middle));
            }
        }
        return Optional.empty();
    }

    private static long column(int x, int z) {
        return BlockPos.asLong(x, 0, z);
    }

    private void addWater(BlockPos p, BlockState state) {
        if (!state.getFluidState().isEmpty()) {
            wet.add(column(p.getX(), p.getZ()));
        }
    }

    /** At what height the plot around {@code at} would be levelled, or {@code MIN_VALUE} if there is no room for it and a margin. */
    private int plotHeight(BlockPos at, int margin) {
        if (taken.stream().anyMatch(plot -> Math.hypot(at.getX() - plot.spot().getX(), at.getZ() - plot.spot().getZ()) < pad + plot.pad() + APART)) {
            return Integer.MIN_VALUE;
        }
        final int room = pad + BANK;
        int highest = Integer.MIN_VALUE;
        int lowest = Integer.MAX_VALUE;
        for (int dx = -room; dx <= room; dx++) {
            for (int dz = -room; dz <= room; dz++) {
                final double away = Math.sqrt(dx * dx + dz * dz);
                final long column = column(at.getX() + dx, at.getZ() + dz);
                if (away <= room && wet.contains(column)) {
                    return Integer.MIN_VALUE;
                }
                if (away > pad + margin) {
                    continue;
                }
                final Integer top = tops.get(column);
                if (top == null) {
                    return Integer.MIN_VALUE; // over the edge, or above an opening of a cave
                }
                highest = Math.max(highest, top);
                lowest = Math.min(lowest, top);
            }
        }
        final int height = Math.max(highest - STEP_UP, Math.min(highest, tops.get(column(at.getX(), at.getZ()))));
        return height - lowest <= STEP_DOWN ? height : Integer.MIN_VALUE;
    }

    /**
     * How badly the building fits at {@code spot}: how many of its blocks up to its floor would stick out of the island, at the
     * bottom or on the low side of a slope, and how many blocks of a slope would stand in the way of it.
     */
    private int misfit(BlockPos spot, BlockPos middle) {
        final BlockPos anchor = inTheMiddle.origin().offset(spot.subtract(middle));
        final List<BoundingBox> boxes = pieces.computeIfAbsent(BlockPos.asLong(anchor.getX() >> 4, 0, anchor.getZ() >> 4), chunk ->
                Footprint.of(level, inTheMiddle.at(anchor)).room().stream()
                        .map(b -> b.moved(-anchor.getX(), -anchor.getY(), -anchor.getZ())).toList());
        final int floor = spot.getY();
        int misfit = 0;
        for (final BoundingBox box : boxes) {
            final int from = anchor.getY() + box.minY();
            final int to = Math.min(anchor.getY() + box.maxY(), floor);
            for (int x = anchor.getX() + box.minX(); x <= anchor.getX() + box.maxX(); x++) {
                for (int z = anchor.getZ() + box.minZ(); z <= anchor.getZ() + box.maxZ(); z++) {
                    final Integer ground = tops.get(column(x, z));
                    if (ground == null) {
                        misfit += Math.max(0, to - from + 1);
                        continue;
                    }
                    final int dx = x - spot.getX();
                    final int dz = z - spot.getZ();
                    final int top = dx * dx + dz * dz <= pad * pad ? floor : ground; // the plot itself is levelled
                    final int bottom = bottoms.getOrDefault(column(x, z), ground);
                    misfit += Math.max(0, Math.min(to, bottom) - from + 1); // a cellar needs a block of island below it too
                    misfit += Math.max(0, to - Math.max(top, from - 1));
                    misfit += anchor.getY() + box.maxY() > floor ? Math.max(0, top - floor - STEP_UP) : 0;
                }
            }
        }
        return misfit;
    }
}
