package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.worldgen.theme.Bridge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * Where a bridge island begins, and how far it gets. Any other island moves aside when there is no room. A bridge stays in the line
 * of the throw: thrown at an island it begins at the far edge of it, level with the ground there, and it ends at the next thing it meets.
 */
public record BridgeRoute(BlockPos start, Course course) {
    /** How far a bridge may begin from where the seed landed: the other side of a Large island. */
    private static final int FARTHEST = 48;
    /** A shorter one isn't worth a seed. */
    public static final int SHORTEST = 8;
    /** How far the ground at the edge may lie above or below where the seed landed. */
    private static final int STEP = 8;
    /** Half the width of the widest place, for land where the thrower may not build. */
    private static final int WIDEST = 3;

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
        return length < Math.min(SHORTEST, bridge.length()) ? Optional.empty()
                : Optional.of(new BridgeRoute(line.at(from, 0, y), new Course(angle, length)));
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
