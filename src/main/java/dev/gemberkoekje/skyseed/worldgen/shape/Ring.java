package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.function.DoubleSupplier;

/** A hole a little beside the middle that one looks straight down through. */
final class Ring extends Form {
    private final double hole;
    private final double holeX;
    private final double holeZ;

    Ring(Island island, DoubleSupplier dice) {
        super(island, dice);
        hole = 0.36 + 0.06 * dice.getAsDouble();
        holeX = 0.1 * (dice.getAsDouble() - 0.5);
        holeZ = 0.1 * (dice.getAsDouble() - 0.5);
    }

    @Override
    double unevenness() {
        return 0.5;
    }

    @Override
    boolean isGround(int x, int z, double dist, double rim) {
        return dist <= rim && Math.hypot(x - r * holeX, z - r * holeZ) > rim * hole + bump(x, z, 4) * 0.6;
    }
}
