package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What all pieces of the bastion share: old blackstone, basalt pillars, battlements, hanging footings and connectors. */
final class BastionStyle {
    private BastionStyle() {}

    /** What comes at a gate of a large main building: a yard, or sometimes a hall. */
    static final String FIRST = "skyseed:bastion/first";
    /** What comes at the doorway of a small one: always a yard. */
    static final String YARDS = "skyseed:bastion/yards";
    /** What comes behind a yard or a walk: mostly a hall or a tower. */
    static final String NEXT = "skyseed:bastion/next";
    /** What comes at a door on an upper floor: mostly a walk along a wall. */
    static final String WALKS = "skyseed:bastion/walks";
    /** What sometimes comes beside a ruin on the Large Nether islands. */
    static final String REMNANT_YARDS = "skyseed:bastion/remnant_yards";

    static final BlockState BASALT = Blocks.POLISHED_BASALT.defaultBlockState();
    static final BlockState BRICK = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    static final BlockState CRACKED = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    static final BlockState ROUGH = Blocks.BLACKSTONE.defaultBlockState();
    static final BlockState POLISHED = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
    static final BlockState CARVED = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
    static final BlockState GILDED = Blocks.GILDED_BLACKSTONE.defaultBlockState();
    static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState();
    static final BlockState SLAB = Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState();
    static final BlockState SLAB_TOP = StructureParts.topSlab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
    static final BlockState ROUGH_SLAB = Blocks.BLACKSTONE_SLAB.defaultBlockState();
    static final BlockState POST = Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();
    static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();
    static final BlockState LAVA = Blocks.LAVA.defaultBlockState();
    static final BlockState MAGMA = Blocks.MAGMA_BLOCK.defaultBlockState();
    static final BlockState BRAZIER = Blocks.LAVA_CAULDRON.defaultBlockState();
    static final BlockState PLANK_SLAB = Blocks.CRIMSON_SLAB.defaultBlockState();
    static final BlockState FENCE = Blocks.CRIMSON_FENCE.defaultBlockState();
    static final BlockState STEM = Blocks.STRIPPED_CRIMSON_STEM.defaultBlockState();
    static final BlockState CUSHION = Blocks.NETHER_WART_BLOCK.defaultBlockState();
    static final BlockState NYLIUM = Blocks.CRIMSON_NYLIUM.defaultBlockState();
    static final BlockState ROOTS = Blocks.CRIMSON_ROOTS.defaultBlockState();
    static final BlockState LAMP = Blocks.LANTERN.defaultBlockState();
    static final BlockState HANGING_LAMP = LAMP.setValue(LanternBlock.HANGING, true);
    static final BlockState CHAIN = StructureParts.chain();
    static final Block STAIRS = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
    static final Block ROUGH_STAIRS = Blocks.BLACKSTONE_STAIRS;
    static final Block TILES = Blocks.POLISHED_BLACKSTONE_STAIRS;
    static final Block WOOD_STAIRS = Blocks.CRIMSON_STAIRS;
    static final Direction N = Direction.NORTH;
    static final Direction S = Direction.SOUTH;
    static final Direction W = Direction.WEST;
    static final Direction E = Direction.EAST;

    /** The masonry of a bastion: polished blackstone bricks, some cracked, some fallen back to raw blackstone. */
    static BlockState masonry(int x, int y, int z) {
        return switch (StructureParts.scatter(x, y, z, 7)) {
            case 0, 6 -> CRACKED;
            case 4 -> ROUGH;
            default -> BRICK;
        };
    }

    /** The floor of a bastion: polished blackstone with some raw blackstone and brick between. */
    static BlockState paving(int x, int z) {
        return switch (StructureParts.scatter(x, 0, z, 5)) {
            case 2 -> ROUGH;
            case 4 -> BRICK;
            default -> POLISHED;
        };
    }

    /** A piece being built, in the masonry of a bastion. */
    static final class Draft extends PieceDraft {
        /** Old brick: some cracked, some worn back to raw blackstone, always at the same place. */
        void brick(int x, int y, int z) {
            set(x, y, z, masonry(x, y, z));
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

        void pave(int x0, int x1, int y, int z0, int z1) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    set(x, y, z, paving(x, z));
                }
            }
        }

        /** Four walls, one block thick. */
        void walls(int x0, int x1, int y0, int y1, int z0, int z1) {
            bricks(x0, x1, y0, y1, z0, z0);
            bricks(x0, x1, y0, y1, z1, z1);
            bricks(x0, x0, y0, y1, z0, z1);
            bricks(x1, x1, y0, y1, z0, z1);
        }

        /** A basalt pillar on a brick foot. */
        void pillar(int x, int z, int y0, int y1) {
            set(x, y0, z, BRICK);
            fill(x, x, y0 + 1, y1, z, z, BASALT);
        }

        void beam(int x0, int x1, int y, int z0, int z1) {
            fill(x0, x1, y, y, z0, z1, StructureParts.along(Blocks.POLISHED_BASALT, x0 == x1 ? Direction.Axis.Z : Direction.Axis.X));
        }

        void step(int x, int y, int z, Direction high) {
            step(STAIRS, x, y, z, high);
        }

        void corbel(int x, int y, int z, Direction wall) {
            corbel(STAIRS, x, y, z, wall);
        }

        /** {@code count} stairs up from (x, y, z), going {@code way}, with an upside-down stair below each to carry it. */
        void flight(Block stairs, int x, int y, int z, Direction way, int count) {
            for (int i = 0; i < count; i++) {
                final int ax = x + way.getStepX() * i;
                final int az = z + way.getStepZ() * i;
                step(stairs, ax, y + i, az, way);
                if (i > 0 && !has(ax, y + i - 1, az)) {
                    corbel(stairs, ax, y + i - 1, az, way.getOpposite());
                }
            }
        }

        /**
         * The same, with solid masonry under it down to {@code y}. You can only walk onto a stair from its low side: where a wall
         * is in the way there, turn the first {@link #step} to where you come from.
         */
        void stairway(int x, int y, int z, Direction way, int count) {
            for (int i = 0; i < count; i++) {
                final int ax = x + way.getStepX() * i;
                final int az = z + way.getStepZ() * i;
                for (int k = 0; k < i; k++) {
                    brick(ax, y + k, az);
                }
                step(ax, y + i, az, way);
            }
        }

        /** Block number {@code i} of a battlement: teeth with a low wall between them, and here and there a gap. */
        void battlement(int x, int y, int z, int i) {
            if (Math.floorMod(i, 2) == 0) {
                brick(x, y, z);
                set(x, y + 1, z, StructureParts.scatter(x, y, z, 5) == 0 ? ROUGH_SLAB : SLAB);
            } else if (StructureParts.scatter(x, y + 1, z, 7) != 0) {
                set(x, y, z, POST);
            } else {
                set(x, y, z, SLAB);
            }
        }

        /** A wall with an opening three wide and three high, rounded at the top. {@code out} is the way through it. */
        void doorway(int x, int y, int z, Direction out) {
            final boolean alongZ = out.getAxis() == Direction.Axis.X;
            for (int i = -1; i <= 1; i++) {
                for (int k = 1; k <= 3; k++) {
                    clear(x + (alongZ ? 0 : i), y + k, z + (alongZ ? i : 0));
                }
            }
            if (alongZ) {
                corbel(x, y + 3, z - 1, N);
                corbel(x, y + 3, z + 1, S);
            } else {
                corbel(x - 1, y + 3, z, W);
                corbel(x + 1, y + 3, z, E);
            }
            set(x, y + 4, z, CARVED);
        }

        /** The footing of a piece over the void: it gets smaller the further down it goes. */
        void footing(int x0, int x1, int y, int z0, int z1, int depth) {
            for (int i = 0; i < depth; i++) {
                final int a = x0 + i;
                final int b = x1 - i;
                final int c = z0 + i;
                final int e = z1 - i;
                for (int x = a; x <= b; x++) {
                    for (int z = c; z <= e; z++) {
                        final boolean sideX = x == a || x == b;
                        final boolean sideZ = z == c || z == e;
                        if (sideX && sideZ) {
                            if (i == 0) {
                                brick(x, y - i, z);
                            }
                        } else if (sideX && b > a) {
                            corbel(i > 1 ? ROUGH_STAIRS : STAIRS, x, y - i, z, x == a ? E : W);
                        } else if (sideZ && e > c) {
                            corbel(i > 1 ? ROUGH_STAIRS : STAIRS, x, y - i, z, z == c ? S : N);
                        } else {
                            set(x, y - i, z, StructureParts.scatter(x, y - i, z, 4) < i ? ROUGH : masonry(x, y - i, z));
                        }
                    }
                }
            }
        }

        /** What is left of a pillar under a piece: basalt down from {@code top}, with a thin end. */
        void stump(int x, int z, int top, int length) {
            fill(x, x, top - length + 2, top, z, z, BASALT);
            set(x, top - length + 1, z, POST);
        }

        /** A cauldron of lava on a carved block. */
        void brazier(int x, int y, int z) {
            set(x, y, z, CARVED);
            set(x, y + 1, z, BRAZIER);
        }

        void lamp(int x, int y, int z) {
            set(x, y, z, POST);
            set(x, y + 1, z, LAMP);
        }

        /** A lantern on a chain, with the top link at {@code top}. */
        void hang(int x, int top, int z, int links) {
            fill(x, x, top - links + 1, top, z, z, CHAIN);
            set(x, top - links, z, HANGING_LAMP);
        }

        void ladder(int x, int y0, int y1, int z, Direction facing) {
            fill(x, x, y0, y1, z, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing));
        }

        void flap(int x, int y, int z, Direction facing, Half half, boolean open) {
            set(x, y, z, Blocks.CRIMSON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, facing).setValue(TrapDoorBlock.HALF, half).setValue(TrapDoorBlock.OPEN, open));
        }

        void chest(int x, int y, int z, Direction facing, String loot) {
            set(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            bes.put(new BlockPos(x, y, z), StructureParts.lootChest("minecraft:chests/" + loot));
        }

        /** Where the next piece docks. Nothing of this piece may reach past it, or the jigsaw drops that piece. */
        void dock(int x, int y, int z, Direction out, String pool) {
            jigsaw(x, y, z, out);
            bes.put(new BlockPos(x, y, z), StructureParts.jig("bastion_out", "bastion_in", pool, "minecraft:polished_blackstone"));
        }

        /** The dock of a dead end: something can come to it, nothing goes on from it. */
        void lastDock(int x, int y, int z) {
            jigsaw(x, y, z, W);
            bes.put(new BlockPos(x, y, z), StructureParts.jig("bastion_in", "empty", "minecraft:empty", "minecraft:polished_blackstone"));
        }

        /** A red banner with the golden snout of the piglins, hanging {@code facing} away from the wall behind it. */
        void banner(int x, int y, int z, Direction facing) {
            set(x, y, z, Blocks.RED_WALL_BANNER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
            final CompoundTag pattern = new CompoundTag();
            pattern.putString("pattern", "minecraft:piglin");
            pattern.putString("color", "yellow");
            final ListTag patterns = new ListTag();
            patterns.add(pattern);
            final CompoundTag be = new CompoundTag();
            be.putString("id", "minecraft:banner");
            be.put("patterns", patterns);
            bes.put(new BlockPos(x, y, z), be);
        }

        /** The face of a piglin in the wall at (x, z), looking {@code out}. {@code y} is the lower half of its snout. */
        void face(int x, int y, int z, Direction out) {
            final int ax = Math.abs(out.getStepZ());
            final int az = Math.abs(out.getStepX());
            final int ox = x + out.getStepX();
            final int oz = z + out.getStepZ();
            for (int i = -1; i <= 1; i++) {
                set(ox + i * ax, y + 1, oz + i * az, GILDED);
                set(ox + i * ax, y, oz + i * az, i == 0 ? GILDED : ROUGH);
                corbel(ox + i * ax, y + 3, oz + i * az, out.getOpposite());
                set(x + i * ax, y + 2, z + i * az, i == 0 ? POLISHED : Blocks.SHROOMLIGHT.defaultBlockState());
            }
            for (int i = -2; i <= 2; i += 4) {
                final Direction in = ax == 1 ? i < 0 ? E : W : i < 0 ? S : N;
                step(Blocks.QUARTZ_STAIRS, ox + i * ax, y, oz + i * az, in);
                corbel(ox + i * ax, y + 3, oz + i * az, in);
            }
        }

        /** Time took a bite out of the piece: everything within about {@code r} of (x, y, z) is gone, ragged at the edge. */
        void bite(double x, double y, double z, double r) {
            m.keySet().removeIf(p -> {
                final double d = Math.sqrt(Math.pow(p.getX() - x, 2) + Math.pow(p.getY() - y, 2) + Math.pow(p.getZ() - z, 2));
                return d < r - .25 * StructureParts.scatter(p.getX(), p.getY(), p.getZ(), 5);
            });
            drop();
        }

        /** A piece broke off at (x, z), and more of it the further down: below the edge that is left there is nothing to land on. */
        void cliff(double x, double z, double r) {
            m.keySet().removeIf(p -> Math.hypot(p.getX() - x, p.getZ() - z)
                    < r + Math.max(0, -p.getY()) * 1.3 - .3 * StructureParts.scatter(p.getX(), 0, p.getZ(), 4));
            drop();
        }

        /** What no longer hangs on to the rest falls down. */
        void drop() {
            final Set<BlockPos> left = new HashSet<>(m.keySet());
            Set<BlockPos> largest = Set.of();
            while (!left.isEmpty()) {
                final Set<BlockPos> part = new HashSet<>();
                final Deque<BlockPos> queue = new ArrayDeque<>(List.of(left.iterator().next()));
                left.remove(queue.peek());
                while (!queue.isEmpty()) {
                    final BlockPos p = queue.pop();
                    part.add(p);
                    for (final Direction way : Direction.values()) {
                        if (left.remove(p.relative(way))) {
                            queue.push(p.relative(way));
                        }
                    }
                }
                largest = part.size() > largest.size() ? part : largest;
            }
            m.keySet().retainAll(largest);
        }

        /** An old wall at (x, z) up to about {@code top}, with a slab on it here and there. */
        void old(int x, int z, int y0, int top) {
            final int wear = StructureParts.scatter(x, top, z, 5);
            final int to = wear == 0 ? top - 1 : top;
            bricks(x, x, y0, to, z, z);
            if (wear == 3) {
                set(x, to + 1, z, SLAB);
            }
        }

        private void jigsaw(int x, int y, int z, Direction out) {
            set(x, y, z, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(out, Direction.UP)));
        }

        void anchor(int x, int y, int z) {
            StructureParts.anchor(m, bes, new BlockPos(x, y, z), "minecraft:polished_blackstone");
        }
    }
}
