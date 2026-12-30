package dev.gemberkoekje.skyseed.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The mutable output buffers of pass 1 (terrain): the placed {@code blockMap} plus the per-column lists the later
 * planners read — {@code coreList} (where ores may go), {@code surfaceList} (where decoration/ponds go) and
 * {@code bottomList} (the lowest block of each column, for underside hangs). Bundled into one parameter object so
 * {@link ShapeBuilder#build} takes a single named output instead of four loose accumulators, and a cluster shares one
 * set across its stamps. See {@code PLANOFPLANS.md} (review Finding 3).
 */
record TerrainBuffers(Map<BlockPos, BlockState> blockMap, List<BlockPos> coreList,
                      List<BlockPos> surfaceList, List<BlockPos> bottomList) {

    /** A crumb is a smaller part of the island than one in so many blocks. */
    private static final int CRUMB = 50;

    /** Fresh, empty buffers. The block map is a {@link LinkedHashMap} so placement order is preserved. */
    static TerrainBuffers create() {
        return new TerrainBuffers(new LinkedHashMap<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Take away the crumbs: the little pieces that touch the rest of the island nowhere, such as a column of ground that was cut
     * free by a cave below it and a gash beside it. Half an island is no crumb.
     */
    void dropCrumbs() {
        final Set<BlockPos> left = new HashSet<>(blockMap.keySet());
        final Set<BlockPos> crumbs = new HashSet<>();
        for (final BlockPos start : blockMap.keySet()) {
            if (!left.remove(start)) {
                continue;
            }
            final List<BlockPos> piece = new ArrayList<>(List.of(start));
            for (int i = 0; i < piece.size(); i++) {
                for (final Direction side : Direction.values()) {
                    final BlockPos next = piece.get(i).relative(side);
                    if (left.remove(next)) {
                        piece.add(next);
                    }
                }
            }
            if (piece.size() * CRUMB < blockMap.size()) {
                crumbs.addAll(piece);
            }
        }
        blockMap.keySet().removeAll(crumbs);
        surfaceList.removeIf(crumbs::contains);
        bottomList.removeIf(crumbs::contains);
    }

    /** Start all over. */
    void clear() {
        blockMap.clear();
        coreList.clear();
        surfaceList.clear();
        bottomList.clear();
    }
}
