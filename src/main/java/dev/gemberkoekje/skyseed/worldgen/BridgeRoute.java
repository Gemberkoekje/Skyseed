package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.worldgen.theme.Bridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * Where a bridge island begins, and how far it gets. Any other island moves aside when there is no room. A bridge stays in the line
 * of the throw: thrown at an island it begins at the far edge of it, level with the ground there, and it ends at the next thing it meets.
 * If that is land, it goes there however near it is, and up or down to where one can step onto it.
 */
public record BridgeRoute(BlockPos start, Course course) {
    /** How far a bridge may begin from where the seed landed: the other side of a Large island. */
    private static final int FARTHEST = 48;
    /** A shorter one isn't worth a seed, unless it leads to land. */
    public static final int SHORTEST = 8;
    /** How far the ground at the edge may lie above or below where the seed landed. */
    private static final int STEP = 8;
    /** Half the width of the widest place, for land where the thrower may not build. */
    private static final int WIDEST = 3;
    /** How far into what is in the way its ground may begin: the edge of an island is ragged. */
    private static final int RAGGED = 3;
    /** How many blocks of ground straight ahead make it land, and not the top of a wall. */
    private static final int LAND = 3;

    /** The way for a seed that landed here, or nothing if there is no room for a bridge. */
    public static Optional<BridgeRoute> find(ServerLevel level, Bridge bridge, BlockPos landed, float angle, IslandClearance clearance) {
        final Line line = new Line(level, clearance, landed, new Course(angle, Course.WHOLE));
        int y = landed.getY();
        int from = line.firstFree(0, y);
        if (from > 0 && from <= FARTHEST) {
            y = line.groundAt(from - 1, y).orElse(y);
            from = line.firstFree(from, y);
        }
        if (from > FARTHEST) {
            return Optional.empty();
        }
        int length = 0;
        while (length < bridge.length() && line.isFree(from + length, y)) {
            length++;
        }
        final BlockPos start = line.at(from, 0, y);
        if (length < bridge.length()) {
            final Optional<Course> ashore = line.ashore(from, Math.min(length + RAGGED, bridge.length() - 1), y);
            if (ashore.isPresent()) {
                return ashore.map(course -> new BridgeRoute(start, course));
            }
        }
        return length < Math.min(SHORTEST, bridge.length()) ? Optional.empty() : Optional.of(new BridgeRoute(start, new Course(angle, length)));
    }

    /** The line of the throw, and what stands on it. */
    private record Line(ServerLevel level, IslandClearance clearance, BlockPos landed, Course course) {
        private BlockPos at(int along, int aside, int y) {
            return new BlockPos((int) Math.round(landed.getX() + course.east() * along - course.south() * aside), y,
                    (int) Math.round(landed.getZ() + course.south() * along + course.east() * aside));
        }

        private int firstFree(int from, int y) {
            int along = from;
            while (along <= FARTHEST && !isFree(along, y)) {
                along++;
            }
            return along;
        }

        /** Whether the path and its ground fit here, with room for who walks there. Leaves hang over it, and don't stop it. */
        private boolean isFree(int along, int y) {
            if (!clearance.mayBuild(at(along, -WIDEST, y)) || !clearance.mayBuild(at(along, WIDEST, y))) {
                return false;
            }
            for (int aside = -1; aside <= 1; aside++) {
                for (int up = -2; up <= 2; up++) {
                    final BlockPos pos = at(along, aside, y + up);
                    if (!clearance.isFree(pos) && !(level.getBlockState(pos).is(BlockTags.LEAVES) && clearance.mayBuild(pos))) {
                        return false;
                    }
                }
            }
            return true;
        }

        /**
         * The course to the nearest land from {@code from} on, no more than {@code farthest} blocks away. It goes one block into that land,
         * so that no gap is left at a ragged edge. What stands there already stays.
         */
        private Optional<Course> ashore(int from, int farthest, int y) {
            for (int gap = 1; gap <= farthest; gap++) {
                final OptionalInt land = landAt(from + gap, y);
                if (land.isPresent()) {
                    final int higher = land.getAsInt() - y;
                    final int climb = Math.clamp(higher, -gap / 2, gap / 2);
                    final boolean within = Math.abs(higher - climb) <= 1 && isOpen(from, gap, y, climb);
                    return within ? Optional.of(new Course(course.angle(), gap + 1, climb)) : Optional.empty();
                }
            }
            return Optional.empty();
        }

        /** The height of the land that begins here, if it isn't much lower than {@code y}: a bridge goes over that. */
        private OptionalInt landAt(int along, int y) {
            for (int height = y - 2; height <= y + STEP; height++) {
                if (isLand(along, height)) {
                    return OptionalInt.of(height);
                }
            }
            return OptionalInt.empty();
        }

        private boolean isLand(int along, int y) {
            if (!clearance.mayBuild(at(along, -WIDEST, y)) || !clearance.mayBuild(at(along, WIDEST, y))) {
                return false;
            }
            if (IntStream.rangeClosed(-1, 1).noneMatch(aside -> isPlaceToStand(along, aside, y))) {
                return false;
            }
            int height = y;
            int straightAhead = 0;
            for (int n = 0; n <= RAGGED; n++) {
                final int slice = along + n;
                final OptionalInt here = IntStream.of(height, height + 1, height - 1).filter(up -> isPlaceToStand(slice, 0, up)).findFirst();
                if (here.isPresent()) {
                    height = here.getAsInt();
                    straightAhead++;
                }
            }
            return straightAhead >= LAND;
        }

        private boolean isPlaceToStand(int along, int aside, int y) {
            final BlockPos pos = at(along, aside, y);
            return isGround(pos) && isHeadroom(pos);
        }

        private boolean isHeadroom(BlockPos ground) {
            return !IslandClearance.isSolid(level.getBlockState(ground.above())) && !IslandClearance.isSolid(level.getBlockState(ground.above(2)));
        }

        /** Whether nothing is in the way of a path that climbs like this. In its last blocks it may touch the land it goes to. */
        private boolean isOpen(int from, int gap, int y, int climb) {
            for (int n = 0; n < gap; n++) {
                final int height = y + (int) Math.round(climb * Math.clamp(n / Math.max(1.0, gap - 1), 0, 1));
                if (n < gap - RAGGED ? !isFree(from + n, height) : !isHeadroom(at(from + n, 0, height))) {
                    return false;
                }
            }
            return true;
        }

        /** The height one walks at here, as near to {@code y} as there is any. */
        private OptionalInt groundAt(int along, int y) {
            for (int off = 0; off <= STEP; off++) {
                for (final int height : new int[] {y - off, y + off}) {
                    for (int aside = -1; aside <= 1; aside++) {
                        final BlockPos pos = at(along, aside, height);
                        if (isGround(pos) && !IslandClearance.isSolid(level.getBlockState(pos.above()))) {
                            return OptionalInt.of(height);
                        }
                    }
                }
            }
            return OptionalInt.empty();
        }

        private boolean isGround(BlockPos pos) {
            return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos) && !level.getBlockState(pos).is(BlockTags.LEAVES)
                    && !level.getBlockState(pos).is(BlockTags.LOGS);
        }
    }
}
