package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.Optional;
import java.util.function.DoubleSupplier;

/** Two halves on either side of a zigzag crack. One has sunk two blocks, and a fallen trunk leads from it to the other. */
final class BrokenInTwo extends Form {
    private static final int SUNK = 2;
    private static final int LONGEST = 14;

    private final double crackOffset;
    private final double zigzag;
    private final int wideEnd;

    BrokenInTwo(Island island, DoubleSupplier dice) {
        super(island, dice);
        crackOffset = (dice.getAsDouble() - 0.5) * 0.35;
        zigzag = dice.getAsDouble() * 7;
        wideEnd = dice.getAsDouble() < 0.5 ? -1 : 1;
    }

    @Override
    double unevenness() {
        return 0.7;
    }

    @Override
    int pieces() {
        return 2;
    }

    @Override
    boolean isGround(int x, int z, double dist, double rim) {
        final double halfWidth = Math.max(1.3, r * 0.11) * (1 + 0.45 * wideEnd * along(x, z) / r);
        return dist <= rim && Math.abs(crack(x, z)) > halfWidth;
    }

    @Override
    Body body(Spot at) {
        final int low = isSunk(at.x(), at.z()) ? -SUNK : 0;
        return Body.of(hill(at) + low, low, island.depth() * at.belly());
    }

    /** How far this is from the crack. Its sign tells which half it is. */
    private double crack(double x, double z) {
        final double turn = along(x, z) / Math.max(3, r * 0.45) + zigzag;
        final double zig = Math.abs(turn - 2 * Math.floor(turn / 2) - 1) * 2 - 1;
        return across(x, z) - crackOffset * r - zig * Math.max(1, r * 0.14);
    }

    private boolean isSunk(int x, int z) {
        return crack(x, z) > 0;
    }

    @Override
    boolean needsBridge() {
        return true;
    }

    /** One end of the trunk lies on the sunken half, the other against the side of the high one or on top of it. */
    @Override
    Optional<ShapedGround.Bridge> bridge(Grid ground, int[][] tops) {
        return bridge(ground, tops, 2, 1).or(() -> bridge(ground, tops, 1, 2));
    }

    /**
     * @param onGround how many blocks of it have to lie on the ground
     * @param climb    how far one may have to climb at the other end
     */
    private Optional<ShapedGround.Bridge> bridge(Grid ground, int[][] tops, int onGround, int climb) {
        Optional<ShapedGround.Bridge> best = Optional.empty();
        double least = Double.MAX_VALUE;
        for (int x = -ground.reach; x <= ground.reach; x++) {
            for (int z = -ground.reach; z <= ground.reach; z++) {
                if (!ground.has(x, z) || !isSunk(x, z)) {
                    continue;
                }
                for (final int[] way : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    final int over = across(ground, x, z, way);
                    if (over == 0) {
                        continue;
                    }
                    final int y = tops[x + ground.reach][z + ground.reach] + 1;
                    final int up = tops[x + way[0] * over + ground.reach][z + way[1] * over + ground.reach] - y;
                    final int back = back(ground, tops, x, z, way);
                    final double odd = Math.abs(over - 4) * 4 + Math.hypot(x, z) * 1.5; // rather short, and near the middle
                    if (up >= 0 && up <= climb && back >= onGround && odd < least) {
                        least = odd;
                        best = Optional.of(new ShapedGround.Bridge(Math.min(x - way[0] * back, x + way[0] * (over - 1)), y,
                                Math.min(z - way[1] * back, z + way[1] * (over - 1)), way[0] != 0, back + over, r > HUGE ? 2 : 1));
                    }
                }
            }
        }
        return best;
    }

    /** How many blocks it is to the high half, straight across the crack, or 0 if that isn't there. */
    private int across(Grid ground, int x, int z, int[] way) {
        if (ground.has(x + way[0], z + way[1])) {
            return 0;
        }
        int over = 2;
        while (over < LONGEST && !ground.has(x + way[0] * over, z + way[1] * over)) {
            over++;
        }
        final int farX = x + way[0] * over;
        final int farZ = z + way[1] * over;
        return ground.has(farX, farZ) && !isSunk(farX, farZ) ? over : 0;
    }

    /** How many blocks behind the edge, three at most, are as high as the edge itself. */
    private static int back(Grid ground, int[][] tops, int x, int z, int[] way) {
        int back = 0;
        while (back < 3 && ground.has(x - way[0] * (back + 1), z - way[1] * (back + 1))
                && tops[x - way[0] * (back + 1) + ground.reach][z - way[1] * (back + 1) + ground.reach]
                == tops[x + ground.reach][z + ground.reach]) {
            back++;
        }
        return back;
    }
}
