package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/** Which columns have ground, seen from above, and how far each of them is from an edge. Counted from the middle of the island. */
final class Grid {
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final double DIAGONAL = Math.sqrt(2);

    /** What tells whether a column has ground. */
    interface Outline {
        boolean isGround(int x, int z);
    }

    /** How far this reaches from the middle, to every side. The outermost columns never have ground. */
    final int reach;
    private final boolean[][] ground;
    private final double[][] edge;
    private double widest = 0;

    Grid(int reach, Outline outline) {
        this.reach = reach;
        final int size = 2 * reach + 1;
        ground = new boolean[size][size];
        edge = new double[size][size];
        for (int x = 1 - reach; x < reach; x++) {
            for (int z = 1 - reach; z < reach; z++) {
                ground[x + reach][z + reach] = outline.isGround(x, z);
            }
        }
    }

    boolean has(int x, int z) {
        return Math.abs(x) <= reach && Math.abs(z) <= reach && ground[x + reach][z + reach];
    }

    int size() {
        int columns = 0;
        for (final boolean[] row : ground) {
            for (final boolean there : row) {
                columns += there ? 1 : 0;
            }
        }
        return columns;
    }

    /** Leave out what lies loose: only the {@code pieces} largest stay. */
    void dropCrumbs(int pieces) {
        final boolean[][] seen = new boolean[ground.length][ground.length];
        final List<List<int[]>> found = new ArrayList<>();
        for (int i = 0; i < ground.length; i++) {
            for (int j = 0; j < ground.length; j++) {
                if (ground[i][j] && !seen[i][j]) {
                    found.add(piece(i, j, seen));
                }
            }
        }
        found.sort(Comparator.comparingInt(piece -> -piece.size()));
        found.stream().skip(pieces).flatMap(List::stream).forEach(cell -> ground[cell[0]][cell[1]] = false);
    }

    private List<int[]> piece(int i, int j, boolean[][] seen) {
        final List<int[]> piece = new ArrayList<>();
        final Deque<int[]> next = new ArrayDeque<>(List.of(new int[]{i, j}));
        seen[i][j] = true;
        while (!next.isEmpty()) {
            final int[] at = next.poll();
            piece.add(at);
            for (final int[] side : SIDES) {
                final int a = at[0] + side[0];
                final int b = at[1] + side[1];
                if (ground[a][b] && !seen[a][b]) {
                    seen[a][b] = true;
                    next.add(new int[]{a, b});
                }
            }
        }
        return piece;
    }

    /** Work out how far every column is from the nearest edge, in one sweep there and one back. */
    void measure() {
        final int last = ground.length - 1;
        for (int i = 0; i <= last; i++) {
            for (int j = 0; j <= last; j++) {
                edge[i][j] = ground[i][j] ? last : 0;
            }
        }
        for (int i = 1; i < last; i++) {
            for (int j = 1; j < last; j++) {
                nearer(i, j, -1);
            }
        }
        widest = 0;
        for (int i = last - 1; i > 0; i--) {
            for (int j = last - 1; j > 0; j--) {
                nearer(i, j, 1);
                widest = Math.max(widest, edge[i][j]);
            }
        }
    }

    private void nearer(int i, int j, int step) {
        edge[i][j] = Math.min(edge[i][j], Math.min(Math.min(edge[i + step][j], edge[i][j + step]) + 1,
                Math.min(edge[i + step][j + step], edge[i + step][j - step]) + DIAGONAL));
    }

    /** How far this column is from the nearest one without ground: 1 right at the edge, 0 where there is no ground. */
    double edge(int x, int z) {
        return has(x, z) ? edge[x + reach][z + reach] : 0;
    }

    /** 0 at an edge, 1 where the island is widest. */
    double bulge(int x, int z) {
        final double out = 1 - Math.min(1, (edge(x, z) - 0.5) / Math.max(1, widest - 0.5));
        return 1 - out * out;
    }
}
