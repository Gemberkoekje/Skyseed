package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.function.DoubleSupplier;

/** A round bay with two horns. */
final class Crescent extends Form {
    private final double bayAway;
    private final double bayWidth;

    Crescent(Island island, DoubleSupplier dice) {
        super(island, dice);
        bayAway = 0.55 + 0.1 * dice.getAsDouble();
        bayWidth = 0.60 + 0.05 * dice.getAsDouble();
    }

    @Override
    double unevenness() {
        return 0.5;
    }

    @Override
    boolean isGround(int x, int z, double dist, double rim) {
        return dist <= rim && Math.hypot(along(x, z) - r * bayAway, across(x, z)) > r * bayWidth + bump(x, z, 5) * 0.7;
    }
}
