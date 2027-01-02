package dev.gemberkoekje.skyseed.worldgen;

import net.minecraft.world.level.block.state.BlockState;

/** A resolved surface-scatter choice: a block and the chance it replaces a column's default surface. */
record Scatter(BlockState state, float chance, boolean strips) {
    /** How far one strip is from the next. */
    private static final double APART = 6.5;

    /** Whether one of the strips runs over this place: {@code chance} of the ground lies under one. They bend a little, and shift down a slope. */
    boolean isStripAt(int x, int y, int z) {
        final double across = 0.8 * x + 0.5 * z + 0.7 * y + 1.8 * Math.sin((0.5 * x - 0.8 * z) / 5);
        return strips && across / APART - Math.floor(across / APART) < chance;
    }
}
