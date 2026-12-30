package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.function.DoubleSupplier;

/** Arcs around a summit near the rim, each a step of two blocks lower. On one strip the steps are one block, so everybody can walk up. */
final class Terraces extends Form {
    private static final int STEP = 2;

    private final double pathOffset;
    private final double pathBend;

    Terraces(Island island, DoubleSupplier dice) {
        super(island, dice);
        pathOffset = dice.getAsDouble() - 0.5;
        pathBend = dice.getAsDouble() * 6;
    }

    @Override
    double unevenness() {
        return 0.7;
    }

    @Override
    boolean isGround(int x, int z, double dist, double rim) {
        return dist <= rim;
    }

    @Override
    Body body(Spot at) {
        final int level = level(at.x(), at.z());
        return Body.of(level * STEP + (isPath(at.x(), at.z(), level) ? 1 : 0), level * STEP * 0.55, island.depth() * at.belly());
    }

    private int levels() {
        return (int) clamp(Math.round(2 + r * 0.27), 4, 8);
    }

    /** On which terrace this is: 0 is the lowest. */
    private int level(double x, double z) {
        final double fromSummit = Math.hypot(along(x, z) + r * 0.95, across(x, z) * 0.8) + bump(x, z, 5) * 1.1;
        return (int) clamp(Math.floor((1 - fromSummit / (r * 2)) * levels() + 0.35), 0, levels() - 1.0);
    }

    /** Whether this is the block halfway up to the next terrace. */
    private boolean isPath(int x, int z, int level) {
        final double beside = across(x, z) - pathOffset * r * 0.6 - Math.sin(along(x, z) / r * 2.5 + pathBend) * r * 0.15;
        return Math.abs(beside) <= (r > HUGE ? 1.6 : 1.05) && level(x - stepX() * 1.3, z - stepZ() * 1.3) > level;
    }
}
