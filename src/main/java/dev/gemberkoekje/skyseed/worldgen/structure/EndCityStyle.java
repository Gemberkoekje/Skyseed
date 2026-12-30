package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.outward;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * What all pieces of the End City have in common: purpur and end stone brick, end rods, chorus, and the way pieces fit.
 *
 * <p>The main tower is a stack of storeys that all have the same plan: walls from 1 to 9 on a lip from 0 to 10, and a stair
 * along the north wall. {@link Draft#flight} makes the stair up from a floor and {@link Draft#opening} the hole it comes out
 * of in the piece above, so any storey fits on any other.
 */
final class EndCityStyle {
    private EndCityStyle() {}

    static final String TIERS = "skyseed:end_city/tiers";
    static final String FIRST_TIER = "skyseed:end_city/first_tier";
    static final String SIDES = "skyseed:end_city/sides";
    static final String BRIDGES = "skyseed:end_city/bridges";
    static final String HARBOUR = "skyseed:end_city/harbour";
    static final String SHIP = "skyseed:end_city/ship";
    private static final String NOTHING = "minecraft:empty";
    static final String TREASURE = "minecraft:chests/end_city_treasure";
    static final BlockState PURPUR = Blocks.PURPUR_BLOCK.defaultBlockState();
    static final BlockState PILLAR = Blocks.PURPUR_PILLAR.defaultBlockState();
    static final BlockState SLAB = Blocks.PURPUR_SLAB.defaultBlockState();
    static final BlockState TOP_SLAB = StructureParts.topSlab(Blocks.PURPUR_SLAB);
    static final BlockState BRICK = Blocks.END_STONE_BRICKS.defaultBlockState();
    static final BlockState BRICK_SLAB = Blocks.END_STONE_BRICK_SLAB.defaultBlockState();
    static final BlockState POST = Blocks.END_STONE_BRICK_WALL.defaultBlockState();
    static final BlockState STONE = Blocks.END_STONE.defaultBlockState();
    static final BlockState GLASS = Blocks.MAGENTA_STAINED_GLASS.defaultBlockState();
    static final BlockState DARK_GLASS = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
    static final BlockState PANE = Blocks.MAGENTA_STAINED_GLASS_PANE.defaultBlockState();
    static final BlockState ROD = Blocks.END_ROD.defaultBlockState();
    static final BlockState WOOL = Blocks.MAGENTA_WOOL.defaultBlockState();
    static final BlockState DARK_WOOL = Blocks.PURPLE_WOOL.defaultBlockState();
    static final BlockState CARPET = Blocks.MAGENTA_CARPET.defaultBlockState();
    static final BlockState DARK_CARPET = Blocks.PURPLE_CARPET.defaultBlockState();
    static final BlockState BOOKS = Blocks.BOOKSHELF.defaultBlockState();
    static final BlockState CHAIN = StructureParts.chain();
    static final Block STAIRS = Blocks.PURPUR_STAIRS;
    static final Block BRICK_STAIRS = Blocks.END_STONE_BRICK_STAIRS;

    /** A piece being built, of purpur. */
    static final class Draft extends PieceDraft {

        /** A stair you walk up toward {@code high}. */
        void step(int x, int y, int z, Direction high) {
            step(STAIRS, x, y, z, high);
        }

        /** An upside-down stair with its full side toward {@code wall}: half of an arch. */
        void corbel(int x, int y, int z, Direction wall) {
            corbel(STAIRS, x, y, z, wall);
        }

        /** An end rod that points {@code to}. */
        void rod(int x, int y, int z, Direction to) {
            set(x, y, z, ROD.setValue(BlockStateProperties.FACING, to));
        }

        void rod(int x, int y, int z) {
            rod(x, y, z, Direction.UP);
        }

        /** Stairs all round the square {@code [lo, hi]}: a course of a roof, or with {@code half} TOP the bevel under a floor. */
        void course(Block stairs, int lo, int hi, int y, Half half) {
            StructureParts.hipRoofCourse(m, stairs, lo, hi, y, half);
        }

        /** The same round a rectangle, of purpur. */
        void course(int x0, int x1, int z0, int z1, int y, Half half) {
            StructureParts.hipRoofCourse(m, STAIRS, x0, x1, z0, z1, y, half);
        }

        /** The four walls of the square {@code [lo, hi]}; {@code look} says what is at (side, place along that side, height). */
        void walls(int lo, int hi, int y0, int y1, Look look) {
            for (int y = y0; y <= y1; y++) {
                for (int i = lo; i <= hi; i++) {
                    put(i, y, hi, look.at(Direction.SOUTH, i, y));
                    put(i, y, lo, look.at(Direction.NORTH, i, y));
                    if (i > lo && i < hi) {
                        put(lo, y, i, look.at(Direction.WEST, i, y));
                        put(hi, y, i, look.at(Direction.EAST, i, y));
                    }
                }
            }
        }

        private void put(int x, int y, int z, BlockState state) {
            if (state != null) {
                set(x, y, z, state);
            }
        }

        /** The floor of a storey: a lip with a bevelled edge, and the hole for the stair from below. */
        void lip(int lo, int hi) {
            fill(lo, hi, 0, 0, lo, hi, PURPUR);
            course(STAIRS, lo, hi, 0, Half.TOP);
            opening(0);
        }

        /** The hole in the floor at {@code y} that the stair of the storey below comes up through, with a rail beside it. */
        void opening(int y) {
            clear(5, 7, y, y, 2, 2);
            step(8, y, 2, Direction.EAST);
            fill(5, 7, y + 1, y + 1, 3, 3, POST);
            rod(5, y + 2, 3);
        }

        /**
         * The stair from the floor at {@code floor} up along the north wall to the next piece, {@code rise} blocks higher. It
         * ends in the {@link #opening} of that piece. More than seven blocks start with steps along the west wall.
         */
        void flight(int floor, int rise) {
            for (int x = 3; x <= 7; x++) {
                riser(x, floor + rise - 8 + x, 2, Direction.EAST, floor);
            }
            final int landing = floor + rise - 6;
            if (landing > floor) {
                set(2, landing, 2, BRICK);
                if (landing - 1 > floor) {
                    corbel(BRICK_STAIRS, 2, landing - 1, 2, Direction.NORTH);
                }
                for (int k = 0; landing - k > floor; k++) {
                    riser(2, landing - k, 3 + k, Direction.NORTH, floor);
                }
            }
        }

        private void riser(int x, int y, int z, Direction high, int floor) {
            step(BRICK_STAIRS, x, y, z, high);
            if (y - 1 > floor) {
                corbel(BRICK_STAIRS, x, y - 1, z, high.getOpposite());
            }
        }

        /** A doorway two blocks high through the wall at (x, z), with a small arch and a rod on either side. */
        void doorway(int x, int y, int z, Direction out) {
            final Direction side = out.getClockWise();
            clear(x, x, y, y + 1, z, z);
            for (final int s : new int[]{-1, 1}) {
                for (int h = 0; h <= 2; h++) {
                    set(x + s * side.getStepX(), y + h, z + s * side.getStepZ(), PILLAR);
                }
            }
            set(x, y + 2, z, BRICK);
            corbel(BRICK_STAIRS, x + out.getStepX(), y + 2, z + out.getStepZ(), out.getOpposite());
        }

        void chest(int x, int y, int z, Direction facing, String loot) {
            set(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            bes.put(new BlockPos(x, y, z), StructureParts.lootChest(loot));
        }

        /** A chest with treasure on a stepped plinth. */
        void treasure(int x, int y, int z, Direction facing) {
            set(x, y, z, BRICK);
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                if (!has(x + side.getStepX(), y, z + side.getStepZ())) {
                    step(x + side.getStepX(), y, z + side.getStepZ(), side.getOpposite());
                }
            }
            chest(x, y + 1, z, facing, TREASURE);
        }

        /**
         * Chorus from its root at (x, y, z): every move is one cell on, up {@code u} or in a wind direction, and {@code *} puts
         * a flower there. A bracket goes back to the cell where it was opened. A plant with another one beside it can't have
         * something both above and below it, so a stem only branches at its top. And a flower beside a stem needs air all round.
         */
        void chorus(int x, int y, int z, String moves) {
            set(x, y - 1, z, STONE);
            set(x, y, z, Blocks.CHORUS_PLANT.defaultBlockState());
            BlockPos p = new BlockPos(x, y, z);
            final Deque<BlockPos> back = new ArrayDeque<>();
            for (final char c : moves.toCharArray()) {
                switch (c) {
                    case '(' -> back.push(p);
                    case ')' -> p = back.pop();
                    case '*' -> m.put(p, Blocks.CHORUS_FLOWER.defaultBlockState().setValue(BlockStateProperties.AGE_5, 5));
                    default -> {
                        p = switch (c) {
                            case 'u' -> p.above();
                            case 'n' -> p.north();
                            case 's' -> p.south();
                            case 'w' -> p.west();
                            default -> p.east();
                        };
                        m.put(p, Blocks.CHORUS_PLANT.defaultBlockState());
                    }
                }
            }
        }

        /** An eight-sided roof of stairs, one course smaller every {@code tall} blocks up, solid only at its top. */
        void spire(int cx, int cz, int y, int r, int tall, Block stairs) {
            int h = y;
            for (int size = r; size >= 1; size--) {
                final BiPredicate<Integer, Integer> now = octagon(size, size + size / 2);
                for (int k = 1; k < tall; k++, h++) {
                    for (int x = -size; x <= size; x++) {
                        for (int z = -size; z <= size; z++) {
                            if (rim(now, x, z)) {
                                set(cx + x, h, cz + z, PURPUR);
                            }
                        }
                    }
                }
                final Map<BlockPos, BlockState> ring = new HashMap<>();
                StructureParts.steps(ring, stairs, h, size, now, true);
                ring.forEach((p, s) -> m.put(p.offset(cx, 0, cz), s));
                h++;
            }
            set(cx, h - 1, cz, PURPUR);
            set(cx, h, cz, PILLAR);
            rod(cx, h + 1, cz);
        }

        /** What a floating piece hangs on: courses that get smaller downward from the floor at {@code y}, and a rod at the tip. */
        void root(int cx, int cz, int y, int r) {
            for (int i = 1; i <= r; i++) {
                final int size = r - i + 1;
                final BiPredicate<Integer, Integer> now = octagon(size, size + size / 2);
                for (int x = -size; x <= size; x++) {
                    for (int z = -size; z <= size; z++) {
                        if (rim(now, x, z)) {
                            corbel(i % 2 == 0 ? STAIRS : BRICK_STAIRS, cx + x, y - i, cz + z, outward(x, z).getOpposite());
                        } else if (now.test(x, z)) {
                            set(cx + x, y - i, cz + z, PURPUR);
                        }
                    }
                }
            }
            set(cx, y - r, cz, PURPUR);
            set(cx, y - r - 1, cz, PILLAR);
            rod(cx, y - r - 2, cz, Direction.DOWN);
        }

        // ---- how the pieces fit ----

        /** The seat of a storey on the piece below it. */
        void seat() {
            connector(5, 0, 5, FrontAndTop.DOWN_NORTH, "tier", "empty", NOTHING, "minecraft:purpur_block", true);
        }

        /** Where the next storey goes. It hangs in the air under that storey's floor and becomes the lamp of this one. */
        void top(int y, String pool) {
            connector(5, y, 5, FrontAndTop.UP_NORTH, "up", "tier", pool, "minecraft:end_rod[facing=down]", true);
        }

        /** Where the next piece docks, in the middle of a floor's edge. No block of this piece may reach past it. */
        void dock(int x, int y, int z, Direction out, String pool) {
            connector(x, y, z, FrontAndTop.fromFrontAndTop(out, Direction.UP), SHIP.equals(pool) ? "mooring" : "dock", "dock", pool, "minecraft:end_stone_bricks", false);
        }

        /** The dock of a piece from which nothing goes on. The rest of the piece lies to the east of it. */
        void lastDock(int x, int y, int z) {
            dock(x, y, z, Direction.WEST, NOTHING);
        }

        private void connector(int x, int y, int z, FrontAndTop way, String name, String target, String pool, String becomes, boolean aligned) {
            set(x, y, z, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, way));
            final CompoundTag tag = StructureParts.jig(name, target, pool, becomes);
            if (aligned) {
                tag.putString("joint", "aligned");
            }
            if (HARBOUR.equals(pool) || SHIP.equals(pool)) { // the ship first: every city has one, and the rest goes round it
                tag.putInt("selection_priority", 1);
                tag.putInt("placement_priority", 1);
            }
            bes.put(new BlockPos(x, y, z), tag);
        }

        @Override
        Built built() {
            final Map<BlockPos, BlockState> linked = new HashMap<>();
            m.forEach((p, s) -> {
                if (s.is(Blocks.CHORUS_PLANT)) {
                    BlockState plant = s;
                    for (final Direction d : Direction.values()) {
                        final BlockState next = m.get(p.relative(d));
                        plant = plant.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), next != null
                                && (next.is(Blocks.CHORUS_PLANT) || next.is(Blocks.CHORUS_FLOWER) || d == Direction.DOWN && next.is(Blocks.END_STONE)));
                    }
                    linked.put(p, plant);
                }
            });
            m.putAll(linked);
            return super.built();
        }
    }

    /** What a wall looks like at a place along one side, at a height; {@code null} leaves the cell open. */
    @FunctionalInterface
    interface Look {
        BlockState at(Direction side, int i, int y);
    }

    /** A pillar on its side: a beam, a yard, a keel. */
    static BlockState lying(Direction.Axis axis) {
        return StructureParts.along(Blocks.PURPUR_PILLAR, axis);
    }
}
