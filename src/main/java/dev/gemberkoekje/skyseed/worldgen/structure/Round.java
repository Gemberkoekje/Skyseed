package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;

/**
 * The middle of something round, and where the cells are round it. Directions are in degrees: east is 0, south 90, west 180 and
 * north 270.
 */
record Round(int x, int z) {
    /** How many blocks a column is from the middle. */
    double off(int atX, int atZ) {
        return Math.hypot(atX - x, atZ - z);
    }

    double off(BlockPos p) {
        return off(p.getX(), p.getZ());
    }

    /** In which direction a column lies, from 0 up to 360. */
    double angle(int atX, int atZ) {
        return (Math.toDegrees(Math.atan2(atZ - z, atX - x)) + 360) % 360;
    }

    double angle(BlockPos p) {
        return angle(p.getX(), p.getZ());
    }

    /** How many degrees a column is from the nearest of a row of directions: {@code first}, and on from there {@code every} so many. */
    double turned(BlockPos p, double first, double every) {
        return Math.abs(Math.IEEEremainder(angle(p) - first, every));
    }

    /** As {@link #turned}, but in blocks along the circle. */
    double beside(BlockPos p, double first, double every) {
        return Math.toRadians(turned(p, first, every)) * off(p);
    }

    /** The cell that is {@code off} blocks away in a direction, at height {@code y}. */
    BlockPos at(double angle, double off, int y) {
        return new BlockPos((int) Math.round(x + off * Math.cos(Math.toRadians(angle))), y, (int) Math.round(z + off * Math.sin(Math.toRadians(angle))));
    }

    /** One cell, at height 0, of every column of the square that reaches {@code r} blocks to all sides. */
    Iterable<BlockPos> columns(int r) {
        return BlockPos.betweenClosed(x - r, 0, z - r, x + r, 0, z + r);
    }
}
