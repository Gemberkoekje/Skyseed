package dev.gemberkoekje.skyseed.gametest_common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** Where a player can go from the open air on an island into a building, cell by cell, or a mob that is let loose somewhere. */
final class Walk {
    private static final double STEP = 0.6;
    private static final double JUMP = 1.25;
    private final ServerLevel level;
    private final int minX;
    private final int minZ;
    private final int maxX;
    private final int maxZ;
    private final int minY;
    private final Set<Block> avoid;
    private final AABB body;
    private final double rise;
    /** The cells it stands in after walking there, with the exact height of the feet. */
    final Map<BlockPos, Double> seen = new HashMap<>();
    private final Set<BlockPos> outside = new HashSet<>();

    /** Looks at the ground in and round {@code pieces}, and never walks into a block of {@code avoid}. */
    Walk(ServerLevel level, List<BoundingBox> pieces, Set<Block> avoid) {
        this(level, pieces, avoid, 0.6, 1.8, STEP);
    }

    /** The same for a mob, which jumps onto a block by itself. */
    Walk(ServerLevel level, List<BoundingBox> pieces, EntityType<?> mob) {
        this(level, pieces, Set.of(), mob.getWidth(), mob.getHeight(), JUMP);
    }

    private Walk(ServerLevel level, List<BoundingBox> pieces, Set<Block> avoid, double width, double height, double rise) {
        this.level = level;
        this.avoid = avoid;
        this.body = new AABB(-width / 2, 0, -width / 2, width / 2, height, width / 2).deflate(0.001);
        this.rise = rise;
        final BoundingBox all = BoundingBox.encapsulatingBoxes(pieces).orElseThrow();
        minX = all.minX() - 2;
        minZ = all.minZ() - 2;
        maxX = all.maxX() + 2;
        maxZ = all.maxZ() + 2;
        minY = all.minY() - 3;
    }

    private boolean free(AABB body) {
        return !level.getBlockCollisions(null, body).iterator().hasNext();
    }

    private AABB body(BlockPos cell, double feet) {
        return body.move(cell.getX() + 0.5, feet, cell.getZ() + 0.5);
    }

    /** Start from every open spot at the edge of what it looks at, on ground of height {@code ground}. */
    void fromTheEdge(int ground) {
        from(ground, cell -> cell.getX() == minX || cell.getX() == maxX || cell.getZ() == minZ || cell.getZ() == maxZ);
    }

    /** Start from every open spot on ground of height {@code ground} where {@code start} is right. */
    void from(int ground, Predicate<BlockPos> start) {
        final Deque<BlockPos> queue = new ArrayDeque<>(spots(ground, start));
        outside.addAll(queue);
        queue.forEach(cell -> seen.put(cell, ground + 1.0));
        while (!queue.isEmpty()) {
            final BlockPos cell = queue.remove();
            for (final Map.Entry<BlockPos, Double> next : next(cell, seen.get(cell), rise).entrySet()) {
                if (near(next.getKey()) && seen.putIfAbsent(next.getKey(), next.getValue()) == null) {
                    queue.add(next.getKey());
                }
            }
        }
    }

    /** Every open spot on ground of height {@code ground} where {@code start} is right. */
    private List<BlockPos> spots(int ground, Predicate<BlockPos> start) {
        final List<BlockPos> spots = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                final BlockPos cell = new BlockPos(x, ground + 1, z);
                if (start.test(cell) && free(body(cell, ground + 1)) && !free(body(cell, ground + 0.9))) {
                    spots.add(cell);
                }
            }
        }
        return spots;
    }

    /** Every open spot on ground of height {@code ground} with the void right beside it, where a player can come in over a bridge. */
    List<BlockPos> atTheVoid(int ground) {
        return spots(ground, cell -> Direction.Plane.HORIZONTAL.stream().anyMatch(way -> {
            final AABB beside = body(cell.relative(way), ground + 1);
            return free(body(cell, ground + 1).minmax(beside)) && free(beside.setMinY(minY));
        }));
    }

    /** Whether it gets to a place from where you reach the block at {@code p}. */
    boolean reaches(BlockPos p) {
        return seen.keySet().stream().anyMatch(q -> Math.abs(q.getX() - p.getX()) <= 2 && Math.abs(q.getZ() - p.getZ()) <= 2
                && Math.abs(q.getY() - p.getY()) <= 1);
    }

    /** Where a step, a jump or a fall leads from a cell it got to. */
    Set<BlockPos> on(BlockPos cell) {
        return next(cell, seen.get(cell), JUMP).keySet();
    }

    /** Whether a cell is in the part of the island this walk looks at. */
    private boolean near(BlockPos cell) {
        return cell.getX() >= minX && cell.getX() <= maxX && cell.getZ() >= minZ && cell.getZ() <= maxZ;
    }

    private Map<BlockPos, Double> next(BlockPos cell, double feet, double most) {
        final Map<BlockPos, Double> next = new HashMap<>();
        for (final Direction way : Direction.Plane.HORIZONTAL) {
            AABB body = body(cell, feet);
            for (int i = 0; i < 10 && body != null; i++) {
                body = move(body, way, most);
            }
            if (body != null) {
                next.put(BlockPos.containing(body.getCenter().x, body.minY + 0.01, body.getCenter().z), body.minY);
            }
        }
        final BlockState here = level.getBlockState(cell);
        if ((here.is(BlockTags.CLIMBABLE) || !here.getFluidState().isEmpty()) && free(body(cell, feet + 1))) {
            next.put(cell.above(), feet + 1); // up a ladder, a vine or a waterfall
        }
        next.keySet().removeIf(to -> avoid.contains(level.getBlockState(to).getBlock()));
        return next;
    }

    /** A tenth of a block on, up a step of at most {@code most} if there is one, and down as far as it goes. */
    private AABB move(AABB body, Direction way, double most) {
        final AABB on = body.move(way.getStepX() * 0.1, 0, way.getStepZ() * 0.1);
        double rise = 0;
        while (!(free(body.move(0, rise, 0)) && free(on.move(0, rise, 0)))) {
            rise += 1 / 16.0;
            if (rise > most) {
                return null;
            }
        }
        AABB at = on.move(0, rise, 0);
        while (at.minY > minY && free(at.move(0, -1 / 16.0, 0))) {
            at = at.move(0, -1 / 16.0, 0);
        }
        return at.minY > minY ? at : null; // never off the island
    }

    /**
     * The cells from where even jumping doesn't lead back to the open air. A cell from where you can walk on past the
     * edge isn't one: that is a cave of the island itself with a hole in its roof, and its way out can be further on.
     */
    Set<BlockPos> trapped() {
        return trapped(Set.of());
    }

    /**
     * The same on an island with the blocks {@code ground}. Whoever stands on those isn't stuck in the building: it is the rim of
     * the island with the void beside it, or a patch of ground between two pieces, and you can dig your way out of that.
     */
    Set<BlockPos> trapped(Set<BlockPos> ground) {
        final Set<BlockPos> home = new HashSet<>(outside);
        seen.keySet().stream().filter(cell -> ground.contains(cell.below())).forEach(home::add);
        final Map<BlockPos, List<BlockPos>> back = new HashMap<>();
        final Map<BlockPos, Double> jumped = new HashMap<>(seen); // and where only a jump leads, like the rim of a basin
        final Deque<BlockPos> from = new ArrayDeque<>(seen.keySet());
        while (!from.isEmpty()) {
            final BlockPos cell = from.remove();
            next(cell, jumped.get(cell), JUMP).forEach((to, feet) -> {
                if (!near(to)) {
                    home.add(cell);
                    return;
                }
                back.computeIfAbsent(to, k -> new ArrayList<>()).add(cell);
                if (jumped.putIfAbsent(to, feet) == null) {
                    from.add(to);
                }
            });
        }
        final Deque<BlockPos> queue = new ArrayDeque<>(home);
        while (!queue.isEmpty()) {
            for (final BlockPos cell : back.getOrDefault(queue.remove(), List.of())) {
                if (home.add(cell)) {
                    queue.add(cell);
                }
            }
        }
        final Set<BlockPos> trapped = new HashSet<>(seen.keySet());
        trapped.removeAll(home);
        return trapped;
    }
}
