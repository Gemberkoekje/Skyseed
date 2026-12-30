package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;

/** From above an ordinary island. Below, it is thin and has long points of rock, the longest near the middle. */
final class HangingPoints extends Form {
    private static final int MOST_TRIES = 400;

    /** A point of rock: where it is, how far it reaches to every side, and how long it is. */
    private record Point(int x, int z, double width, double length) {
        /** How far down it hangs in this column: less and less from its tip outward, and nothing beside it. */
        double at(int px, int pz, double curve) {
            final double out = Math.max(0, Math.hypot(px - x, pz - z) - 0.8) / width + (px == x && pz == z ? 0 : 0.12);
            return out < 1 ? length * Math.pow(1 - out, curve) : 0;
        }
    }

    private final List<Point> points = new ArrayList<>();

    HangingPoints(Island island, DoubleSupplier dice) {
        super(island, dice);
    }

    @Override
    double unevenness() {
        return 1;
    }

    @Override
    boolean isGround(int x, int z, double dist, double rim) {
        return dist <= rim;
    }

    @Override
    void settle(Grid ground, DoubleSupplier dice) {
        final boolean small = r < LARGE;
        final long many = Math.round(small ? 3 + r * 0.4 : 4 + r * 0.45);
        for (int tries = 0; tries < MOST_TRIES && points.size() < many; tries++) {
            final double angle = dice.getAsDouble() * Math.PI * 2;
            final double dist = Math.sqrt(dice.getAsDouble()) * r * 0.8;
            final int x = (int) Math.round(Math.cos(angle) * dist);
            final int z = (int) Math.round(Math.sin(angle) * dist);
            final double width = Math.max(1.7, r * ((small ? 0.15 : 0.18) + 0.11 * dice.getAsDouble()));
            final double length = island.depth() * (1.15 - 0.45 * dist / r) * (0.7 + 0.5 * dice.getAsDouble());
            if (ground.edge(x, z) >= 1.9 && points.stream().allMatch(p -> Math.hypot(p.x() - x, p.z() - z) > (p.width() + width) * 0.85)) {
                points.add(new Point(x, z, width, length));
            }
        }
    }

    @Override
    Body body(Spot at) {
        final boolean small = r < LARGE;
        final double hang = points.stream().mapToDouble(p -> p.at(at.x(), at.z(), small ? 0.8 : 0.9)).max().orElse(0);
        double thin = (small ? 1.6 : clamp(r * 0.15, 2.5, 5)) * at.belly();
        if (island.pond() > 0 && Math.hypot(at.x(), at.z()) <= island.pondRadius()) {
            thin = Math.max(thin, island.pond() + 1.0); // the bed of the pond, and a block below it
        }
        final double out = Math.hypot(at.x(), at.z()) / at.rim();
        return new Body((int) Math.round(island.dome() * (1 - out * out)), hang > 0 ? -2 : 0, hang, -thin);
    }
}
