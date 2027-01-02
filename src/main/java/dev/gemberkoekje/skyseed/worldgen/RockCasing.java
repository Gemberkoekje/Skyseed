package dev.gemberkoekje.skyseed.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps a building that lies in the ground in the ground. Where the island is too thin, too low or too narrow for one of its
 * pieces, the island grows its own rock there: under it, beside it and above it, up to the level the building's plot has.
 * Rock that is there already stays as it is, so on an island that is large enough this does nothing. Lava, water and
 * what hangs in a cave right behind a wall become rock too, so that nothing can run into a room.
 *
 * <p>Runs when the terrain is done and the building has its spot, before plants and trees.
 */
final class RockCasing {
    /** How far from the building new ground may slope down to meet the island. */
    private static final int SLOPE = 12;
    /** How many blocks round a part of the building above the ground stay free of plants. */
    private static final int CLEARING = 3;

    private final TerrainBuffers buffers;
    private final List<BoundingBox> pieces;
    private final int ground;
    private final int thickness;
    private final Rock rock;
    /** The cells of ground over the building and the rock round it. */
    private final List<BlockPos> plot = new ArrayList<>();

    /**
     * @param pieces    the boxes of the building's pieces
     * @param ground    the height of the ground on the building's plot
     * @param thickness how many blocks of rock there are at least round every piece
     */
    RockCasing(TerrainBuffers buffers, List<BoundingBox> pieces, int ground, int thickness, Rock rock) {
        this.buffers = buffers;
        this.pieces = pieces;
        this.ground = ground;
        this.thickness = thickness;
        this.rock = rock;
    }

    /** What an island is made of: a block on top, {@code fillDepth} blocks of fill, and the core; or bands of rock instead. */
    record Rock(BlockState surface, BlockState fill, BlockState core, int fillDepth, List<BlockState> bands, int bandThickness) {
        private BlockState at(int y, int top) {
            if (y == top) {
                return surface;
            }
            return !bands.isEmpty() ? ShapeBuilder.bandAt(bands, y, bandThickness) : y >= top - fillDepth ? fill : core;
        }
    }

    /** Puts rock wherever the building needs it and there is none. */
    void grow() {
        if (pieces.isEmpty()) {
            return;
        }
        final BoundingBox all = BoundingBox.encapsulatingBoxes(pieces).orElseThrow();
        final Map<Long, Integer> surface = byColumn(buffers.surfaceList());
        final Map<Long, Integer> bottom = byColumn(buffers.bottomList());
        final int reach = thickness + SLOPE;
        for (int x = all.minX() - reach; x <= all.maxX() + reach; x++) {
            for (int z = all.minZ() - reach; z <= all.maxZ() + reach; z++) {
                double away = Double.MAX_VALUE;
                int low = Integer.MAX_VALUE;
                for (final BoundingBox b : pieces) {
                    final double beside = beside(b, x, z);
                    away = Math.min(away, beside);
                    if (beside < thickness + 0.5) { // rounded off, like the island itself
                        low = Math.min(low, b.minY() - (int) Math.sqrt((thickness + 0.5) * (thickness + 0.5) - beside * beside));
                    }
                }
                final long column = BlockPos.asLong(x, 0, z);
                if (low < Integer.MAX_VALUE) {
                    plot.add(new BlockPos(x, ground, z));
                    fill(new BlockPos(x, low, z), surface.get(column), bottom.get(column));
                } else if (surface.containsKey(column)) {
                    bank(surface.get(column), ground - (int) Math.ceil(away - thickness));
                }
            }
        }
    }

    /**
     * Makes the ground over the building like the rest of the island, once its plot is level: the same loose stones, and
     * plants may grow there, but not close to the parts that come up to the ground.
     */
    void cover(List<Scatter> scatter, RandomSource dice) {
        final Map<Long, Integer> surface = byColumn(buffers.surfaceList());
        final List<BoundingBox> above = pieces.stream().filter(b -> b.maxY() >= ground).toList();
        for (final BlockPos p : plot) {
            buffers.blockMap().replace(p, rock.surface(), ShapeBuilder.scatterSurface(rock.surface(), scatter, p, dice));
            if (!surface.containsKey(BlockPos.asLong(p.getX(), 0, p.getZ()))
                    && above.stream().allMatch(b -> beside(b, p.getX(), p.getZ()) > CLEARING)) {
                buffers.surfaceList().add(p);
            }
        }
    }

    private static Map<Long, Integer> byColumn(List<BlockPos> list) {
        final Map<Long, Integer> index = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            index.put(BlockPos.asLong(list.get(i).getX(), 0, list.get(i).getZ()), i);
        }
        return index;
    }

    /** How far this column is from the box, seen from above. */
    private static double beside(BoundingBox b, int x, int z) {
        final int dx = Math.max(0, Math.max(b.minX() - x, x - b.maxX()));
        final int dz = Math.max(0, Math.max(b.minZ() - z, z - b.maxZ()));
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** Rock from {@code from} up to the ground, wherever there is no whole block yet. */
    private void fill(BlockPos from, Integer surface, Integer bottom) {
        final Map<BlockPos, BlockState> blocks = buffers.blockMap();
        final BlockPos top = from.atY(ground);
        final boolean raised = !blocks.containsKey(top);
        if (raised && surface != null) {
            blocks.remove(buffers.surfaceList().get(surface)); // what was the surface is rock now
        }
        for (int y = from.getY(); y <= ground; y++) {
            final BlockPos p = from.atY(y);
            final BlockState there = blocks.get(p);
            if (there == null || !there.canOcclude()) {
                blocks.put(p, rock.at(y, ground));
            }
        }
        if (raised && surface != null) {
            buffers.surfaceList().set(surface, top);
        } else if (raised) {
            buffers.surfaceList().add(top);
        }
        if (bottom == null) {
            buffers.bottomList().add(from);
        } else if (buffers.bottomList().get(bottom).getY() > from.getY()) {
            buffers.bottomList().set(bottom, from);
        }
    }

    /** The ground beside new rock slopes down to the island, unless something stands on it. */
    private void bank(int surface, int top) {
        final Map<BlockPos, BlockState> blocks = buffers.blockMap();
        final BlockPos p = buffers.surfaceList().get(surface);
        final BlockState ground = blocks.get(p);
        if (p.getY() >= top || ground == null || blocks.containsKey(p.above())) {
            return;
        }
        for (int y = p.getY(); y < top; y++) {
            blocks.put(p.atY(y), rock.at(y, top));
        }
        blocks.put(p.atY(top), ground);
        buffers.surfaceList().set(surface, p.atY(top));
    }
}
