package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.WallSide;

import java.util.HashMap;
import java.util.Map;

/** A piece being built out of blocks. Its coordinates may go below zero until {@link #built} moves it clear. */
class PieceDraft {
    final Map<BlockPos, BlockState> m = new HashMap<>();
    final Map<BlockPos, CompoundTag> bes = new HashMap<>();

    void set(int x, int y, int z, BlockState state) {
        m.put(new BlockPos(x, y, z), state);
    }

    void clear(int x, int y, int z) {
        m.remove(new BlockPos(x, y, z));
    }

    void clear(int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    clear(x, y, z);
                }
            }
        }
    }

    boolean has(int x, int y, int z) {
        return m.containsKey(new BlockPos(x, y, z));
    }

    void fill(int x0, int x1, int y0, int y1, int z0, int z1, BlockState state) {
        StructureParts.fill(m, x0, x1, y0, y1, z0, z1, state);
    }

    /** A stair you walk up toward {@code high}. */
    void step(Block stairs, int x, int y, int z, Direction high) {
        set(x, y, z, StructureParts.stair(stairs, high, Half.BOTTOM));
    }

    /** An upside-down stair with its full side toward {@code wall}: half of an arch. */
    void corbel(Block stairs, int x, int y, int z, Direction wall) {
        set(x, y, z, StructureParts.stair(stairs, wall, Half.TOP));
    }

    /** Join up fences, walls and panes, and move the piece to zero. */
    Built built() {
        StructureParts.linkFences(m);
        linkWalls();
        int x = Integer.MAX_VALUE; // to the very edge: an empty row outside a dock would keep the next piece away
        int y = Integer.MAX_VALUE;
        int z = Integer.MAX_VALUE;
        for (final BlockPos p : m.keySet()) {
            x = Math.min(x, p.getX());
            y = Math.min(y, p.getY());
            z = Math.min(z, p.getZ());
        }
        return StructureParts.shifted(new Built(m, bes), -x, -y, -z);
    }

    private void linkWalls() {
        final Map<BlockPos, BlockState> linked = new HashMap<>();
        m.forEach((p, s) -> {
            if (s.getBlock() instanceof WallBlock) {
                final boolean n = joins(p.north());
                final boolean o = joins(p.south());
                final boolean w = joins(p.west());
                final boolean e = joins(p.east());
                linked.put(p, s.setValue(BlockStateProperties.NORTH_WALL, side(n, p.north())).setValue(BlockStateProperties.SOUTH_WALL, side(o, p.south()))
                        .setValue(BlockStateProperties.WEST_WALL, side(w, p.west())).setValue(BlockStateProperties.EAST_WALL, side(e, p.east()))
                        .setValue(WallBlock.UP, !(n && o && !w && !e || w && e && !n && !o) || m.containsKey(p.above())));
            } else if (s.getBlock() instanceof IronBarsBlock) {
                linked.put(p, s.setValue(BlockStateProperties.NORTH, joins(p.north())).setValue(BlockStateProperties.SOUTH, joins(p.south()))
                        .setValue(BlockStateProperties.WEST, joins(p.west())).setValue(BlockStateProperties.EAST, joins(p.east())));
            }
        });
        m.putAll(linked);
    }

    private WallSide side(boolean joined, BlockPos to) {
        return !joined ? WallSide.NONE : m.containsKey(to.above()) ? WallSide.TALL : WallSide.LOW;
    }

    private boolean joins(BlockPos p) {
        final BlockState s = m.get(p);
        return s != null && (s.getBlock() instanceof WallBlock || s.getBlock() instanceof IronBarsBlock || s.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, p));
    }
}
