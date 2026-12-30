package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleSupplier;

/**
 * The columns of an island with a shape of its own. It gets about as much ground as the ordinary island it takes the place of, by
 * moving the rim outward, and about as much rock, by letting the underside hang deeper or less deep. Loose bits are left out.
 *
 * @param columns every column of rock
 * @param bridge  what lies across the crack of a broken island
 */
public record ShapedGround(List<Column> columns, Optional<Bridge> bridge) {
    /** An ordinary island's rim: how far it is from the middle at an angle, for an island of a certain radius. */
    public interface Rim {
        double at(double radius, double angle);
    }

    /**
     * Rock from {@code bottom} up to {@code top}, which is the ground one walks on.
     *
     * @param edge how far the nearest column without ground is: 1 right at an edge
     */
    public record Column(int x, int z, int bottom, int top, double edge) {}

    /** A trunk of {@code length} blocks along the x or the z axis, from its lowest corner on. */
    public record Bridge(int x, int y, int z, boolean alongX, int length, int width) {}

    /** How much ground and rock an island has. */
    private record Worth(double ground, double rock) {}

    /** The rim may move outward by this much at most. */
    private static final double MOST_GROWTH = 1.3;
    /** How far the underside may be stretched or pressed together. */
    private static final double LEAST_STRETCH = 0.35;
    private static final double MOST_STRETCH = 2.6;
    /** A crack in an unlucky place can't be bridged. Then it is torn again. */
    private static final int MOST_TRIES = 12;
    /** An ordinary column is this much longer than its two rounded halves: the ground itself, and the roughness below. */
    private static final double GROUND_AND_ROUGHNESS = 1.15;

    /**
     * The island of this size and shape.
     *
     * @param radius     the radius that was rolled for the ordinary island
     * @param dome       how much higher its middle is than its rim
     * @param depth      how deep the rock goes below its middle
     * @param rim        its rim
     * @param pond       how deep the pond is that will be dug in the middle, 0 for none
     * @param pondRadius how far that pond reaches
     * @param deepest    how many blocks there are below the middle before the world ends
     * @param dice       numbers from 0 to 1
     */
    public static ShapedGround of(IslandShape shape, double radius, int dome, double depth, Rim rim, int pond, double pondRadius,
                                  int deepest, DoubleSupplier dice) {
        final Form.Island island = new Form.Island(radius, dome, depth, pond, pondRadius);
        final Worth worth = worth(island, rim);
        ShapedGround ground = null;
        for (int tries = 0; tries < MOST_TRIES; tries++) {
            final Form form = shape.form(island, dice);
            ground = grow(form, worth, rim, deepest, dice);
            if (ground.bridge().isPresent() || !form.needsBridge()) {
                break;
            }
        }
        return ground;
    }

    private static Worth worth(Form.Island island, Rim rim) {
        double ground = 0;
        double rock = 0;
        final int reach = (int) Math.ceil(island.radius() * 1.5) + 1;
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                final double out = Math.sqrt(x * x + z * z) / rim.at(island.radius(), Math.atan2(z, x));
                if (out <= 1) {
                    final Form.Spot at = new Form.Spot(x, z, 0, 0, 1 - out * out);
                    ground++;
                    rock += Math.round(island.dome() * at.bulge()) + Math.round(island.depth() * at.belly()) + GROUND_AND_ROUGHNESS;
                }
            }
        }
        return new Worth(ground, rock);
    }

    private static ShapedGround grow(Form form, Worth worth, Rim rim, int deepest, DoubleSupplier dice) {
        final double radius = form.r;
        for (int i = 0; i < 4; i++) {
            form.r = Math.min(radius * MOST_GROWTH, form.r * Math.sqrt(worth.ground() / Math.max(1, outline(form, rim).size())));
        }
        final Grid grid = outline(form, rim);
        grid.dropCrumbs(form.pieces());
        grid.measure();
        form.settle(grid, dice);

        final List<Form.Spot> spots = new ArrayList<>();
        final List<Form.Body> bodies = new ArrayList<>();
        final int[][] tops = new int[2 * grid.reach + 1][2 * grid.reach + 1];
        for (int x = -grid.reach; x <= grid.reach; x++) {
            for (int z = -grid.reach; z <= grid.reach; z++) {
                if (grid.has(x, z)) {
                    final Form.Spot at = new Form.Spot(x, z, rimAt(form, rim, x, z), grid.edge(x, z), grid.bulge(x, z));
                    final Form.Body body = form.body(at);
                    spots.add(at);
                    bodies.add(body);
                    tops[x + grid.reach][z + grid.reach] = body.top();
                }
            }
        }
        final double stretch = stretch(bodies, worth.rock());
        final List<Column> columns = new ArrayList<>();
        for (int i = 0; i < spots.size(); i++) {
            final int rough = dice.getAsDouble() < 0.15 ? 1 : 0;
            final int bottom = (int) Math.round(bodies.get(i).bottom(stretch)) - rough;
            columns.add(new Column(spots.get(i).x(), spots.get(i).z(), Math.max(bottom, Math.min(-deepest, bodies.get(i).top() - 1)),
                    bodies.get(i).top(), spots.get(i).edge()));
        }
        return new ShapedGround(List.copyOf(columns), form.bridge(grid, tops));
    }

    private static Grid outline(Form form, Rim rim) {
        return new Grid((int) Math.ceil(form.r * 1.6) + 2, (x, z) -> form.isGround(x, z, Math.sqrt(x * x + z * z), rimAt(form, rim, x, z)));
    }

    private static double rimAt(Form form, Rim rim, int x, int z) {
        return form.r + (rim.at(form.r, Math.atan2(z, x)) - form.r) * form.unevenness();
    }

    /** How far the underside has to be stretched for the island to have {@code rock} blocks. More stretch is always more rock. */
    private static double stretch(List<Form.Body> bodies, double rock) {
        double least = LEAST_STRETCH;
        double most = MOST_STRETCH;
        for (int i = 0; i < 12; i++) {
            final double middle = (least + most) / 2;
            if (bodies.stream().mapToDouble(body -> body.top() - body.bottom(middle) + GROUND_AND_ROUGHNESS).sum() < rock) {
                least = middle;
            } else {
                most = middle;
            }
        }
        return (least + most) / 2;
    }
}
