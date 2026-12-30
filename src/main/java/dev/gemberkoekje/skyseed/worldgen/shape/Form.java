package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.Optional;
import java.util.function.DoubleSupplier;

/**
 * What makes a shape what it is: where there is ground, how high it lies and what the underside looks like. {@link ShapedGround}
 * does the rest, which is the same for all of them. Numbers only, no Minecraft. {@code x} and {@code z} count from the middle of
 * the island, heights from the y it grows at.
 *
 * <p>A form belongs to one island: it rolls its dice when it is made. Not thread-safe.
 */
abstract class Form {
    /** From this radius on an island is large enough for wider paths and longer points. */
    static final double LARGE = 11;
    static final double HUGE = 18;

    /**
     * The ordinary island whose place this one takes.
     *
     * @param dome  how much higher its middle is than its rim
     * @param depth how deep the rock goes below its middle
     * @param pond  how deep the pond is that will be dug in it, 0 for none, and how far that reaches from the middle
     */
    record Island(double radius, int dome, double depth, int pond, double pondRadius) {}

    /**
     * A column that has ground.
     *
     * @param rim   how far the rim is from the middle in this direction
     * @param edge  how far the nearest edge is: the rim, a hole, a bay or a crack
     * @param bulge 0 at an edge, 1 where the island is widest
     */
    record Spot(int x, int z, double rim, double edge, double bulge) {
        /** How deep the rock goes here, as a part of what it does in the middle. The same curve as an ordinary island's. */
        double belly() {
            return Math.pow(bulge, 0.85);
        }
    }

    /**
     * A column of rock. Its underside is stretched until the whole island has as much rock as it should: it lies {@code reach}
     * times that stretch below {@code from}, but never higher than {@code least}.
     */
    record Body(int top, double from, double reach, double least) {
        static Body of(double top, double from, double reach) {
            return new Body((int) Math.round(top), from, reach, Math.round(top) - 1.0);
        }

        double bottom(double stretch) {
            return Math.min(least, from - reach * stretch);
        }
    }

    final Island island;
    private final double cos;
    private final double sin;
    private final long bumps;
    /** How far the rim is from the middle, on average. More than the ordinary island's, to make up for a hole or a bay. */
    double r;

    Form(Island island, DoubleSupplier dice) {
        this.island = island;
        final double turn = dice.getAsDouble() * Math.PI * 2;
        cos = Math.cos(turn);
        sin = Math.sin(turn);
        bumps = (long) (dice.getAsDouble() * (1L << 52));
        r = island.radius();
    }

    /** How uneven the rim is, as a part of an ordinary island's: a shape has to stay readable. */
    abstract double unevenness();

    /** Whether there is ground, {@code dist} from the middle, where the rim is at {@code rim}. */
    abstract boolean isGround(int x, int z, double dist, double rim);

    /** How many pieces the island may be in. Whatever else lies loose is left out. */
    int pieces() {
        return 1;
    }

    /** The outline is ready: a last chance to choose where things go. */
    void settle(Grid ground, DoubleSupplier dice) {}

    Body body(Spot at) {
        return Body.of(hill(at), 0, island.depth() * at.belly());
    }

    /** How high the ground lies on an ordinary hill. */
    final double hill(Spot at) {
        return Math.round(island.dome() * at.bulge());
    }

    /** Whether this shape is nothing without a bridge. */
    boolean needsBridge() {
        return false;
    }

    /** A bridge between its pieces, over ground that is as high as {@code tops} says. */
    Optional<ShapedGround.Bridge> bridge(Grid ground, int[][] tops) {
        return Optional.empty();
    }

    // The same place seen from the direction this island happens to face: along it, and across it.

    final double along(double x, double z) {
        return x * cos + z * sin;
    }

    final double across(double x, double z) {
        return z * cos - x * sin;
    }

    /** One step uphill or outward in the direction this island faces. */
    final double stepX() {
        return cos;
    }

    final double stepZ() {
        return sin;
    }

    /** Smooth bumps between -1 and 1, {@code size} blocks from one to the next. */
    final double bump(double x, double z, double size) {
        final int left = (int) Math.floor(x / size);
        final int top = (int) Math.floor(z / size);
        final double h = smooth(x / size - left);
        final double v = smooth(z / size - top);
        return (hash(left, top) * (1 - h) + hash(left + 1, top) * h) * (1 - v)
                + (hash(left, top + 1) * (1 - h) + hash(left + 1, top + 1) * h) * v;
    }

    private static double smooth(double t) {
        return t * t * (3 - 2 * t);
    }

    private double hash(int x, int z) {
        long h = bumps + x * 0x9E3779B97F4A7C15L + z * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ h >>> 32) * 0xD6E8FEB86659FD93L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (double) 0x7FFFFF - 1;
    }

    static double clamp(double value, double least, double most) {
        return Math.max(least, Math.min(most, value));
    }
}
