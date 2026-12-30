package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.function.DoubleSupplier;

/** A path that winds up to the top, like a snail's shell. With every full turn the edge comes in by the width of the path. */
final class Spiral extends Form {
    private final double start;
    private final int side;
    private final int turns;

    Spiral(Island island, DoubleSupplier dice) {
        super(island, dice);
        start = dice.getAsDouble();
        side = dice.getAsDouble() < 0.5 ? -1 : 1;
        turns = (int) clamp(Math.round(island.radius() / 3.2), 2, 5);
    }

    @Override
    double unevenness() {
        return 0.25;
    }

    @Override
    boolean isGround(int x, int z, double dist, double rim) {
        return dist * r / rim <= pathWidth() * (turns + 0.5 - around(x, z));
    }

    @Override
    Body body(Spot at) {
        final double around = around(at.x(), at.z());
        final double fromSummit = Math.ceil(Math.hypot(at.x(), at.z()) * r / at.rim() / pathWidth() + around - 0.5);
        final double top = clamp((turns - fromSummit + around) * climb(), 0, (turns - 0.4) * climb());
        return Body.of(top, Math.round(top) * 0.5, island.depth() * at.belly());
    }

    private double pathWidth() {
        return r / turns;
    }

    /** How high one is after a full turn. */
    private double climb() {
        return clamp(r * 0.32, 3, 5);
    }

    /** Which part of a full turn it is to here, from 0 to 1. */
    private double around(double x, double z) {
        final double turned = Math.atan2(z, x) * side / (Math.PI * 2) + start;
        return turned - Math.floor(turned);
    }
}
