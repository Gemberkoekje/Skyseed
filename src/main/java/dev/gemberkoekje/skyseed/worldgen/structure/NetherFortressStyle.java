package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.WallSide;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

/** What all pieces of the Nether fortress have in common: old brick, broken pillars, lamps, thrones and connectors. */
final class NetherFortressStyle {
    private NetherFortressStyle() {}

    static final String SPANS = "skyseed:nether_fortress/spans";
    /** The first stretch of every bridge: never an ending, so no bridge is over before it began. */
    static final String FIRST = "skyseed:nether_fortress/first";
    static final BlockState BRICK = Blocks.NETHER_BRICKS.defaultBlockState();
    static final BlockState CRACKED = Blocks.CRACKED_NETHER_BRICKS.defaultBlockState();
    static final BlockState RED = Blocks.RED_NETHER_BRICKS.defaultBlockState();
    static final BlockState CARVED = Blocks.CHISELED_NETHER_BRICKS.defaultBlockState();
    static final BlockState FENCE = Blocks.NETHER_BRICK_FENCE.defaultBlockState();
    static final BlockState POST = Blocks.NETHER_BRICK_WALL.defaultBlockState();
    static final BlockState RED_POST = Blocks.RED_NETHER_BRICK_WALL.defaultBlockState();
    static final BlockState SLAB = Blocks.NETHER_BRICK_SLAB.defaultBlockState();
    static final BlockState RED_SLAB = Blocks.RED_NETHER_BRICK_SLAB.defaultBlockState();
    static final BlockState MAGMA = Blocks.MAGMA_BLOCK.defaultBlockState();
    static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();
    static final BlockState SOUL_SAND = Blocks.SOUL_SAND.defaultBlockState();
    static final BlockState LAMP = Blocks.SOUL_LANTERN.defaultBlockState();
    static final BlockState HANGING_LAMP = LAMP.setValue(LanternBlock.HANGING, true);
    static final BlockState GLASS = Blocks.RED_STAINED_GLASS.defaultBlockState();
    static final Block STAIRS = Blocks.NETHER_BRICK_STAIRS;
    static final Block RED_STAIRS = Blocks.RED_NETHER_BRICK_STAIRS;

    /** A piece being built. Its coordinates may go below zero until {@link #built} moves it clear. */
    static final class Draft {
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

        /** Old brick: here and there a cracked one, always at the same place. */
        void brick(int x, int y, int z) {
            set(x, y, z, StructureParts.scatter(x, y, z, 7) == 0 ? CRACKED : BRICK);
        }

        void bricks(int x0, int x1, int y0, int y1, int z0, int z1) {
            for (int x = x0; x <= x1; x++) {
                for (int y = y0; y <= y1; y++) {
                    for (int z = z0; z <= z1; z++) {
                        brick(x, y, z);
                    }
                }
            }
        }

        /** A stair you walk up toward {@code high}. */
        void step(int x, int y, int z, Direction high) {
            set(x, y, z, StructureParts.stair(STAIRS, high, Half.BOTTOM));
        }

        /** An upside-down stair with its full side toward {@code wall}: half of an arch. */
        void corbel(int x, int y, int z, Direction wall) {
            set(x, y, z, StructureParts.stair(STAIRS, wall, Half.TOP));
        }

        /** What is left of a pillar: it hangs {@code length} blocks down from {@code top} and ends in a thin point. */
        void stump(int x, int z, int top, int length) {
            for (int i = 0; i < length; i++) {
                if (i == length - 1 && length > 2) {
                    set(x, top - i, z, POST);
                } else {
                    brick(x, top - i, z);
                }
            }
        }

        /** A soul lantern on a post. */
        void lamp(int x, int y, int z) {
            set(x, y, z, RED_POST);
            set(x, y + 1, z, LAMP);
        }

        /** Everlasting fire in a bowl: netherrack behind a rim, so nobody walks into it by accident. */
        void fire(int x, int y, int z) {
            set(x, y, z, Blocks.NETHERRACK.defaultBlockState());
            set(x, y + 1, z, Blocks.FIRE.defaultBlockState());
        }

        /** Nether wart of {@code age} 0 to 3 on soul sand. */
        void wart(int x, int y, int z, int age) {
            set(x, y, z, SOUL_SAND);
            set(x, y + 1, z, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, age));
        }

        void chest(int x, int y, int z, Direction facing) {
            set(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            bes.put(new BlockPos(x, y, z), StructureParts.lootChest("minecraft:chests/nether_bridge"));
        }

        /** The blaze spawner on a carved block, with steps on every side that is still free. */
        void throne(int x, int y, int z) {
            set(x, y, z, CARVED);
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                if (!has(x + side.getStepX(), y, z + side.getStepZ())) {
                    step(x + side.getStepX(), y, z + side.getStepZ(), side.getOpposite());
                }
            }
            set(x, y + 1, z, Blocks.SPAWNER.defaultBlockState());
            bes.put(new BlockPos(x, y + 1, z), StructureParts.mobSpawner("minecraft:blaze"));
        }

        /** Where the next piece of bridge docks. Nothing of this piece may reach past it, or the jigsaw drops that bridge. */
        void dock(int x, int y, int z, FrontAndTop out, String pool) {
            set(x, y, z, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, out));
            bes.put(new BlockPos(x, y, z), StructureParts.jig("bridge", "bridge", pool, "minecraft:nether_bricks"));
        }

        /** The dock of an ending: a bridge can come to it, nothing goes on from it. */
        void lastDock(int x, int y, int z) {
            set(x, y, z, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.WEST_UP));
            bes.put(new BlockPos(x, y, z), StructureParts.jig("bridge", "empty", "minecraft:empty", "minecraft:nether_bricks"));
        }

        /** An eight-sided roof of stairs over the cells of {@code inside}, one course smaller every block up. */
        void spire(int cx, int cz, int y, int r, int cut, Block stairs, BlockState tip) {
            for (int i = 0; r - i >= 1; i++) {
                final int size = r - i;
                final BiPredicate<Integer, Integer> course = octagon(size, Math.max(size + 1, size + cut - (i + 1) / 2));
                final Map<BlockPos, BlockState> ring = new HashMap<>();
                StructureParts.steps(ring, stairs, y + i, size, course, true);
                ring.forEach((p, s) -> m.put(p.offset(cx, 0, cz), s));
            }
            set(cx, y + r, cz, BRICK);
            set(cx, y + r + 1, cz, tip);
        }

        /** Join up fences, walls and bars, and move the piece to zero. */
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

    /** The cells of an eight-sided floor round (0, 0): {@code r} is how far it reaches, {@code sum} cuts the corners off. */
    static BiPredicate<Integer, Integer> octagon(int r, int sum) {
        return (x, z) -> Math.abs(x) <= r && Math.abs(z) <= r && Math.abs(x) + Math.abs(z) <= sum;
    }

    /** Whether (x, z) is in {@code cells} but has a neighbour that isn't. */
    static boolean rim(BiPredicate<Integer, Integer> cells, int x, int z) {
        return cells.test(x, z) && !(cells.test(x - 1, z) && cells.test(x + 1, z) && cells.test(x, z - 1) && cells.test(x, z + 1));
    }

    /** The way out of an eight-sided floor from a cell on its rim. */
    static Direction outward(int x, int z) {
        return Math.abs(x) >= Math.abs(z) ? x > 0 ? Direction.EAST : Direction.WEST : z > 0 ? Direction.SOUTH : Direction.NORTH;
    }
}
