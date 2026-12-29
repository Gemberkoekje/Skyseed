package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The grand <b>Woodland Mansion</b>, assembled by the jigsaw from a two-storey <b>core</b> (the start piece, three
 * footprints) and a 7×7 <b>wing</b> on every doorway: a library, a prison or a storeroom. The core is a timber-framed
 * house: a stone foot, dark oak posts and beams with light birch panels between them, a porch that carries a balcony, a
 * chimney through both floors and dormers in the roof. Each wing has its own look: the library matches the house, the
 * prison is a stone block with battlements, the storeroom a barn with a hoist over its doors.
 *
 * <p><b>Flush connections.</b> The jigsaw drops a wing whose box touches another piece's, so on every side that takes a
 * wing the core's wall IS the edge of its box, and nothing reaches past it; only the front (−Z) has a porch and an
 * eave. A wing may reach out at its far end alone (the barn doors do). Two wings on one side need their doorways eight
 * blocks apart. A wing connector is a floor-level jigsaw block ON the wall edge, with a doorway carved through the wall
 * just above it; the wing keeps its own matching −Z wall with a doorway that lines up with the core's.
 *
 * <p>The illager garrison (a guaranteed evoker → Totem of Undying + vindicators) spawns in the open hall via the theme's
 * {@code animals} pack, so the middle of the hall stays clear.
 */
public final class WoodlandMansionTemplates {
    private WoodlandMansionTemplates() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState PLANKS = Blocks.DARK_OAK_PLANKS.defaultBlockState();
    private static final BlockState BIRCH = Blocks.BIRCH_PLANKS.defaultBlockState();
    private static final BlockState SPRUCE = Blocks.SPRUCE_PLANKS.defaultBlockState();
    private static final BlockState POST = Blocks.DARK_OAK_LOG.defaultBlockState();
    private static final BlockState BEAM_X = along(Blocks.DARK_OAK_LOG, Direction.Axis.X);
    private static final BlockState BEAM_Z = along(Blocks.DARK_OAK_LOG, Direction.Axis.Z);
    private static final BlockState FENCE = Blocks.DARK_OAK_FENCE.defaultBlockState();
    private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
    private static final BlockState MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    private static final BlockState BRICK = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
    private static final BlockState GLASS = Blocks.GLASS_PANE.defaultBlockState();
    private static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();
    private static final BlockState BOOKSHELF = Blocks.BOOKSHELF.defaultBlockState();
    private static final BlockState RED_CARPET = Blocks.RED_CARPET.defaultBlockState();
    private static final BlockState WHITE_CARPET = Blocks.WHITE_CARPET.defaultBlockState();
    private static final int STOREY = 4;     // wall height of one storey
    private static final int UPPER = 6;      // where you stand on the upper floor
    private static final int TOP = 10;       // the lowest roof course of the core
    private static final String BIRCH_ID = "minecraft:birch_planks";

    public static void generateInto(Path dir) throws IOException {
        // Each {x,z} is a wing doorway at the middle of a 7-wide wing; the jigsaw facing follows from the edge it is on.
        writeIfAbsent(dir.resolve("core_square.nbt"), core(10, 10, 2, new int[][]{{0, 5}, {10, 5}, {5, 10}}));
        writeIfAbsent(dir.resolve("core_long.nbt"), core(10, 16, 5, new int[][]{{0, 4}, {0, 12}, {10, 4}, {10, 12}}));
        writeIfAbsent(dir.resolve("core_wide.nbt"), core(16, 10, 8, new int[][]{{0, 5}, {16, 5}, {4, 10}, {12, 10}}));
        writeIfAbsent(dir.resolve("wing_library.nbt"), library());
        writeIfAbsent(dir.resolve("wing_prison.nbt"), prison());
        writeIfAbsent(dir.resolve("wing_storeroom.nbt"), storeroom());
    }

    // ------------------------------------------------------------------------------------------------------- the core

    /** The house over the walls {@code [0..w]×[0..d]}, with a doorway for each of {@code wings} and a chimney against the
     *  back wall at {@code hearthX}. */
    private static Built core(int w, int d, int hearthX, int[][] wings) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int cx = w / 2;
        final int cz = d / 2;

        floor(m, w, d);
        fill(m, 1, w - 1, UPPER - 1, UPPER - 1, 1, d - 1, BIRCH);   // inset, so no floor edge shows in the wall
        carpetRunner(m, w, d, 1);
        carpetRunner(m, w, d, UPPER);
        coreWalls(m, w, d, wings);
        porch(m, cx);
        staircase(m, w, cz);
        chimney(m, hearthX, d - 1, TOP + cx);
        coreRoof(m, w, d, hearthX);
        for (final int z : d > 12 ? new int[]{4, 12} : new int[]{cz}) {
            dormer(m, w, z, true);
            dormer(m, w, z, false);
        }
        for (final int z : d > 12 ? new int[]{3, cz, d - 3} : new int[]{3, d - 3}) {   // tie beams under the rafters
            fill(m, 1, w - 1, TOP, TOP, z, z, BEAM_X);
            put(m, hangingLantern(), cx - 2, TOP - 1, z, cx + 2, TOP - 1, z);
        }
        furnish(m, bes, w, d, hearthX);
        linkFences(m);

        for (final int[] wing : wings) {
            wingConnector(m, bes, wing[0], wing[1], wing[0] == 0 ? FrontAndTop.WEST_UP
                    : wing[0] == w ? FrontAndTop.EAST_UP : FrontAndTop.SOUTH_UP);
        }
        anchor(m, bes, new BlockPos(cx, 0, cz), BIRCH_ID);
        return shifted(new Built(m, bes), 0, 2);   // the porch reaches two blocks past the front wall
    }

    /** Both storeys: posts either side of every door and wing, windows in the panels between them. */
    private static void coreWalls(Map<BlockPos, BlockState> m, int w, int d, int[][] wings) {
        final int cx = w / 2;
        final TreeSet<Integer> front = new TreeSet<>(Set.of(0, w, cx - 1, cx + 1));
        final TreeSet<Integer> back = new TreeSet<>(Set.of(0, w));
        final TreeSet<Integer> sides = new TreeSet<>(Set.of(0, d));
        boolean wingsBehind = false;
        for (final int[] wing : wings) {
            final boolean behind = wing[1] == d;
            wingsBehind |= behind;
            (behind ? back : sides).addAll(Set.of((behind ? wing[0] : wing[1]) - 1, (behind ? wing[0] : wing[1]) + 1));
        }
        if (!wingsBehind) {
            back.addAll(Set.of(cx - 1, cx + 1));
        }
        if (w > 12) {
            front.addAll(Set.of(4, w - 4));
            back.add(cx);
        }
        if (d > 12) {
            sides.add(d / 2);
        }
        for (final int y : new int[]{1, UPPER}) {
            timberWalls(m, w, d, y, BIRCH, front, back, sides);
        }
        for (int x = 0; x <= w; x++) {                                       // the beam between the storeys
            put(m, x == 0 || x == w ? POST : BEAM_X, x, UPPER - 1, 0, x, UPPER - 1, d);
        }
        for (int z = 1; z < d; z++) {
            put(m, BEAM_Z, 0, UPPER - 1, z, w, UPPER - 1, z);
        }
        for (final int y : new int[]{2, UPPER + 1}) {
            for (final int x : windowsBetween(front)) {
                window(m, x, y, 0);
            }
            if (y > UPPER || !wingsBehind) {
                for (final int x : windowsBetween(back)) {
                    window(m, x, y, d);
                }
            }
        }
        for (final int z : windowsBetween(sides)) {                           // the wings stand against the ground floor
            window(m, 0, UPPER + 1, z);
            window(m, w, UPPER + 1, z);
        }
    }

    /**
     * One storey of wall round {@code [0..w]×[0..d]} from {@code y0} up: a stone foot (on the ground floor) or a beam,
     * two courses of {@code panel}, and a beam on top, with posts at the given places along the front, back and sides.
     */
    private static void timberWalls(Map<BlockPos, BlockState> m, int w, int d, int y0, BlockState panel,
                                    Set<Integer> front, Set<Integer> back, Set<Integer> sides) {
        for (int x = 0; x <= w; x++) {
            timberColumn(m, x, y0, 0, BEAM_X, panel, front.contains(x), x == 0 || x == w);
            timberColumn(m, x, y0, d, BEAM_X, panel, back.contains(x), x == 0 || x == w);
        }
        for (int z = 1; z < d; z++) {
            timberColumn(m, 0, y0, z, BEAM_Z, panel, sides.contains(z), false);
            timberColumn(m, w, y0, z, BEAM_Z, panel, sides.contains(z), false);
        }
    }

    private static void timberColumn(Map<BlockPos, BlockState> m, int x, int y0, int z, BlockState beam, BlockState panel,
                                     boolean post, boolean corner) {
        final BlockState foot = y0 == 1 ? mix(x + 3, y0, z + 3, COBBLE, MOSSY, COBBLE, BRICK) : beam;
        put(m, post ? POST : foot, x, y0, z);
        put(m, post ? POST : panel, x, y0 + 1, z, x, y0 + 2, z);
        put(m, corner ? POST : beam, x, y0 + 3, z);
    }

    /** Where the windows go: the middle of every panel three wide, both halves of one two wide. */
    private static List<Integer> windowsBetween(TreeSet<Integer> posts) {
        final List<Integer> at = new ArrayList<>();
        int last = posts.first();
        for (final int post : posts.tailSet(last, false)) {
            if (post - last == 4) {
                at.add(last + 2);
            } else if (post - last == 3) {
                at.addAll(List.of(last + 1, last + 2));
            }
            last = post;
        }
        return at;
    }

    private static void window(Map<BlockPos, BlockState> m, int x, int y, int z) {
        put(m, GLASS, x, y, z, x, y + 1, z);
    }

    /** A porch on two posts, a balcony on the porch, and a door on each. */
    private static void porch(Map<BlockPos, BlockState> m, int cx) {
        final Block stairs = Blocks.DARK_OAK_STAIRS;
        fill(m, cx - 2, cx + 2, 0, 0, -2, -1, BRICK);
        for (final int x : new int[]{cx - 2, cx + 2}) {
            fill(m, x, x, 1, STOREY, -2, -2, POST);
            put(m, stair(stairs, Direction.SOUTH, Half.TOP), x, STOREY, -1);
            put(m, FENCE, x, UPPER, -1);
        }
        fill(m, cx - 1, cx + 1, STOREY, STOREY, -2, -2, BEAM_X);
        put(m, stair(stairs, Direction.WEST, Half.TOP), cx - 1, STOREY - 1, -2);
        put(m, stair(stairs, Direction.EAST, Half.TOP), cx + 1, STOREY - 1, -2);
        put(m, hangingLantern(), cx, STOREY - 1, -2);
        fill(m, cx - 2, cx + 2, UPPER - 1, UPPER - 1, -2, -1, topSlab(Blocks.DARK_OAK_SLAB));
        fill(m, cx - 2, cx + 2, UPPER, UPPER, -2, -2, FENCE);
        for (final int y : new int[]{1, UPPER}) {
            door(m, Blocks.DARK_OAK_DOOR, Direction.SOUTH, false, cx, y, 0);
            put(m, BEAM_X, cx, y + 2, 0);
        }
    }

    /** Two wide up the right-hand side to a landing at the back, the floor above it open and railed off. */
    private static void staircase(Map<BlockPos, BlockState> m, int w, int cz) {
        for (int x = w - 3; x <= w - 2; x++) {
            for (int s = 0; s < STOREY; s++) {
                put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 1 + s, cz + s);
                clear(m, x, UPPER, cz + s);
                if (s > 0) {
                    clear(m, x, 1, cz + s, x, UPPER - 1, cz + s);
                    put(m, PLANKS, x, s, cz + s);
                }
            }
            // The last step lies in the upper floor itself, or you would have to jump onto that floor.
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), x, UPPER - 1, cz + STOREY);
            put(m, PLANKS, x, UPPER - 2, cz + STOREY);
            put(m, FENCE, x, UPPER, cz);
        }
        for (int z = cz + 1; z < cz + STOREY; z++) {
            put(m, FENCE, w - 4, UPPER, z, w - 1, UPPER, z);
        }
    }

    /** Three wide with a hearth on both floors, one wide through the roof at {@code ridge}; the fire burns downstairs. */
    private static void chimney(Map<BlockPos, BlockState> m, int hx, int z, int ridge) {
        for (int y = 1; y <= ridge + 1; y++) {
            for (int x = hx - 1; x <= hx + 1; x++) {
                if (y < TOP) {
                    put(m, mix(x, y, z, COBBLE, BRICK, MOSSY, COBBLE), x, y, z);
                } else if (x == hx) {
                    put(m, mix(x, y, z, BRICK, COBBLE, CRACKED), x, y, z);
                }
            }
        }
        for (final int y : new int[]{1, UPPER}) {
            put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, y == 1), hx, y, z);
            clear(m, hx, y + 1, z);
            put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), hx - 1, y + 2, z, hx + 1, y + 2, z);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP), hx, y + 2, z);
        }
        put(m, Blocks.COBBLESTONE_WALL.defaultBlockState(), hx, ridge + 2, z);
    }

    /** The gable roof: flush with the walls on the sides and the back, where wings stand, one block out over the front. */
    private static void coreRoof(Map<BlockPos, BlockState> m, int w, int d, int hearthX) {
        final int mid = w / 2;
        final int ridge = TOP + mid;
        for (int x = 0; x <= w; x++) {
            final int y = ridge - Math.abs(x - mid);
            for (int z = -1; z <= d; z++) {
                if (x != hearthX || z != d - 1) {   // the chimney goes through
                    put(m, roof(x, mid), x, y, z);
                }
            }
            for (final int z : new int[]{0, d}) {
                for (int gable = TOP; gable < y; gable++) {
                    put(m, gable == TOP ? BEAM_X : BIRCH, x, gable, z);
                }
            }
            if (x != mid) {
                put(m, stair(Blocks.DARK_OAK_STAIRS, x < mid ? Direction.WEST : Direction.EAST, Half.TOP), x, y - 1, -1);
            }
        }
        put(m, PLANKS, mid, ridge - 1, -1);
        for (final int z : new int[]{0, d}) {
            fill(m, mid, mid, TOP + 1, ridge - 1, z, z, POST);
            window(m, mid - 1, TOP + 1, z);
            window(m, mid + 1, TOP + 1, z);
            if (w > 12) {
                fill(m, mid - 4, mid - 4, TOP + 1, TOP + 3, z, z, POST);
                fill(m, mid + 4, mid + 4, TOP + 1, TOP + 3, z, z, POST);
            }
        }
    }

    /** One roof block of a gable with its ridge at {@code mid}: a stair facing uphill, a slab on the ridge. */
    private static BlockState roof(int x, int mid) {
        return x == mid ? Blocks.DARK_OAK_SLAB.defaultBlockState()
                : stair(Blocks.DARK_OAK_STAIRS, x < mid ? Direction.EAST : Direction.WEST, Half.BOTTOM);
    }

    /** A small gabled window in the west or east slope of the roof, its middle at {@code z}. */
    private static void dormer(Map<BlockPos, BlockState> m, int w, int z, boolean west) {
        final int out = w > 12 ? 2 : 1;                  // how far in from the eave its front stands
        final int step = west ? 1 : -1;
        final int front = west ? out : w - out;
        final int y = TOP + out + 1;
        for (final int side : new int[]{-1, 1}) {
            put(m, POST, front, y - 1, z + side, front, y, z + side);
            put(m, BIRCH, front + step, y, z + side);
            for (int k = 0; k <= 2; k++) {
                put(m, stair(Blocks.DARK_OAK_STAIRS, side < 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM),
                        front + k * step, y + 1, z + side);
            }
        }
        put(m, BEAM_Z, front, y - 1, z);
        put(m, GLASS, front, y, z);
        put(m, BIRCH, front, y + 1, z);
        for (int k = 0; k <= 3; k++) {
            put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), front + k * step, y + 2, z);
        }
        clear(m, front + step, y, z, front + 2 * step, y, z);
    }

    /** The ground floor of the walls {@code [0..w]×[0..d]}: birch inside, stone under the walls themselves. Where the ground
     *  falls away you see that edge, and in birch it was a pale stripe round the foot of the house. */
    private static void floor(Map<BlockPos, BlockState> m, int w, int d) {
        for (int x = 0; x <= w; x++) {
            for (int z = 0; z <= d; z++) {
                put(m, x == 0 || x == w || z == 0 || z == d ? mix(x + 3, 0, z + 3, COBBLE, MOSSY, COBBLE, BRICK) : BIRCH, x, 0, z);
            }
        }
    }

    /** The garrison's hall downstairs; upstairs a bedroom to the left, a study to the right and seats at the hearth. */
    private static void furnish(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int w, int d, int hearthX) {
        final int cz = d / 2;
        chest(m, bes, 1, 1, 1, Direction.EAST);
        chest(m, bes, 1, UPPER, 1, Direction.EAST);
        chest(m, bes, w - 1, UPPER, 1, Direction.WEST);
        put(m, hangingLantern(), 2, STOREY, 2, w - 2, STOREY, 2, 2, STOREY, d - 3);
        put(m, Blocks.BLACK_WALL_BANNER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH),
                2, 3, 1, w - 2, 3, 1);
        for (final int y : new int[]{1, UPPER}) {
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), hearthX - 1, y, d - 3, hearthX + 1, y, d - 3);
        }
        // Not a red bed: that one would get a villager.
        final BlockState bed = Blocks.BLACK_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
        put(m, bed.setValue(BedBlock.PART, BedPart.HEAD), 1, UPPER, cz - 2);
        put(m, bed.setValue(BedBlock.PART, BedPart.FOOT), 2, UPPER, cz - 2);
        put(m, standingBarrel(), 1, UPPER, cz - 3);
        put(m, candles(Blocks.CANDLE, 2), 1, UPPER + 1, cz - 3);
        fill(m, w - 1, w - 1, UPPER, UPPER + 2, d - 2, d - 1, BOOKSHELF);
        fill(m, w - 3, w - 3, UPPER, UPPER + 1, 1, 1, BOOKSHELF);
        put(m, BOOKSHELF, w - 1, UPPER, cz - 3);
        put(m, candles(Blocks.CANDLE, 1), w - 1, UPPER + 1, cz - 3);
        put(m, Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), w - 1, UPPER, cz - 2);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), w - 2, UPPER, cz - 2);
    }

    /** The vanilla hall runner: a red-carpet cross down the middle of the floor at {@code y}, with a white border. */
    private static void carpetRunner(Map<BlockPos, BlockState> m, int w, int d, int y) {
        for (int z = 1; z < d; z++) {
            put(m, RED_CARPET, w / 2, y, z);
            put(m, WHITE_CARPET, w / 2 - 1, y, z, w / 2 + 1, y, z);
        }
        for (int x = 1; x < w; x++) {
            put(m, RED_CARPET, x, y, d / 2);
            put(m, WHITE_CARPET, x, y, d / 2 - 1, x, y, d / 2 + 1);
        }
    }

    /**
     * A floor-level connector ON the box-edge wall at {@code (connX,connZ)}, facing out, with a doorway carved through
     * the wall above it and nothing behind it. The wing (open on its matching side) butts flush onto this wall.
     */
    private static void wingConnector(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes,
                                      int connX, int connZ, FrontAndTop facing) {
        put(m, AIR, connX, 1, connZ, connX, 2, connZ);
        m.put(new BlockPos(connX, 0, connZ), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, facing));
        bes.put(new BlockPos(connX, 0, connZ), jig("skyseed:mansion_wall", "skyseed:wing_door", "skyseed:woodland_mansion/wings", BIRCH_ID));
    }

    // ------------------------------------------------------------------------------------------------------- the wings

    /** The house in small: bookshelves along both sides, a wide window over the reading desks. */
    private static Built library() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        floor(m, 6, 6);
        timberWalls(m, 6, 6, 1, BIRCH, Set.of(0, 2, 4, 6), Set.of(0, 6), Set.of(0, 6));
        fill(m, 2, 4, 2, 3, 6, 6, GLASS);
        fill(m, 1, 1, 2, 3, 6, 6, POST);
        fill(m, 5, 5, 2, 3, 6, 6, POST);
        for (final int z : new int[]{1, 2, 4, 5}) {
            for (int y = 1; y <= 3; y++) {
                put(m, shelf((z + y) % 4 == 0, Direction.EAST), 1, y, z);
                put(m, shelf((z * 2 + y) % 5 == 0, Direction.WEST), 5, y, z);
            }
        }
        window(m, 0, 2, 3);
        window(m, 6, 2, 3);
        put(m, Blocks.LECTERN.defaultBlockState(), 2, 1, 5);
        put(m, PLANKS, 4, 1, 5);
        put(m, candles(Blocks.CANDLE, 3), 4, 2, 5);
        fill(m, 3, 3, 1, 1, 1, 4, RED_CARPET);
        wingRoof(m, BIRCH);
        put(m, GLASS, 3, 6, 6);
        return wing(m);
    }

    private static BlockState shelf(boolean chiseled, Direction toRoom) {
        return chiseled ? Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, toRoom)
                : BOOKSHELF;
    }

    /** A stone block with battlements and barred slits, two cells either side of a passage. */
    private static Built prison() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final BlockState[] stone = {BRICK, BRICK, COBBLE, CRACKED, MOSSY, BRICK, COBBLE};
        floor(m, 6, 6);
        fill(m, 1, 5, 5, 5, 1, 5, PLANKS);
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                if (x != 0 && x != 6 && z != 0 && z != 6) {
                    continue;
                }
                final boolean corner = (x == 0 || x == 6) && (z == 0 || z == 6);
                for (int y = 1; y <= 4; y++) {
                    put(m, stone[scatter(x, y, z, stone.length)], x, y, z);
                }
                put(m, BRICK, x, 5, z);
                if (corner) {
                    put(m, BRICK, x, 6, z);
                    put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), x, 7, z);
                } else if ((x + z) % 2 == 0) {
                    put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), x, 6, z);
                }
            }
        }
        put(m, BARS, 0, 3, 2, 0, 3, 4, 6, 3, 2, 6, 3, 4, 2, 3, 6, 4, 3, 6);
        for (int y = 1; y <= 3; y++) {
            for (final int x : new int[]{1, 5}) {
                put(m, new BlockState[]{BRICK, COBBLE, CRACKED}[scatter(x, y, 2, 3)], x, y, 2);
            }
            for (final int x : new int[]{2, 4}) {
                fill(m, x, x, y, y, 2, 5, BARS);
            }
        }
        door(m, Blocks.IRON_DOOR, Direction.WEST, true, 2, 1, 3);
        door(m, Blocks.IRON_DOOR, Direction.EAST, true, 4, 1, 3);
        put(m, Blocks.CAULDRON.defaultBlockState(), 1, 1, 5);
        put(m, Blocks.LIGHT_GRAY_CARPET.defaultBlockState(), 1, 1, 4);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 5, 1, 5);
        put(m, Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 6), 5, 1, 4);
        put(m, chain(), 5, 3, 4, 5, 4, 4, 1, 4, 4);
        put(m, hangingLantern(), 3, 4, 2);
        return wing(m);
    }

    /** A barn: spruce boards, big doors at the far end with a hoist over them, and goods along the walls. */
    private static Built storeroom() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        floor(m, 6, 6);
        timberWalls(m, 6, 6, 1, SPRUCE, Set.of(0, 2, 4, 6), Set.of(0, 6), Set.of(0, 6));
        fill(m, 1, 5, 1, 3, 6, 6, POST);
        fill(m, 2, 4, 1, 3, 6, 6, PLANKS);
        fill(m, 2, 4, 1, 3, 7, 7, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH));
        window(m, 0, 2, 3);
        window(m, 6, 2, 3);
        put(m, standingBarrel(), 1, 1, 1, 1, 1, 5, 5, 1, 5);
        final BlockState barrel = Blocks.BARREL.defaultBlockState();
        put(m, barrel.setValue(BlockStateProperties.FACING, Direction.EAST), 1, 2, 5, 1, 1, 4);
        put(m, barrel, 4, 1, 5);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.Z), 5, 1, 4);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 5, 2, 5);
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), 5, 1, 2);
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), 5, 1, 1);
        wingRoof(m, SPRUCE);
        put(m, GLASS, 3, 6, 6);
        put(m, BEAM_Z, 3, 7, 6, 3, 7, 7);
        put(m, chain(), 3, 6, 7, 3, 5, 7);
        return wing(m);
    }

    /** A gable roof flush with the walls, a beam across the room and a lantern under it. */
    private static void wingRoof(Map<BlockPos, BlockState> m, BlockState gable) {
        for (int x = 0; x <= 6; x++) {
            final int y = STOREY + 4 - Math.abs(x - 3);
            for (int z = 0; z <= 6; z++) {
                put(m, roof(x, 3), x, y, z);
            }
            for (int course = STOREY + 1; course < y; course++) {
                put(m, x == 3 ? POST : gable, x, course, 0, x, course, 6);
            }
        }
        fill(m, 1, 5, STOREY, STOREY, 3, 3, BEAM_X);
        put(m, hangingLantern(), 3, STOREY - 1, 3);
    }

    /** What every wing has: the doorway to the core with its connector in the −Z wall, and a chest opposite it. */
    private static Built wing(Map<BlockPos, BlockState> m) {
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        put(m, AIR, 3, 1, 0, 3, 2, 0);
        m.put(new BlockPos(3, 0, 0), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.NORTH_UP));
        bes.put(new BlockPos(3, 0, 0), jig("skyseed:wing_door", "skyseed:mansion_wall", "minecraft:empty", BIRCH_ID));
        chest(m, bes, 3, 1, 5, Direction.NORTH);
        return new Built(m, bes);
    }

    // --------------------------------------------------------------------------------------------------------- helpers

    /** A door whose closed panel is on the side it faces away from: south for one in the front wall. */
    private static void door(Map<BlockPos, BlockState> m, Block door, Direction facing, boolean open, int x, int y, int z) {
        final BlockState base = door.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.OPEN, open);
        put(m, base.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER), x, y, z);
        put(m, base.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), x, y + 1, z);
    }

    private static void chest(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, Direction facing) {
        put(m, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing), x, y, z);
        bes.put(new BlockPos(x, y, z), lootChest("minecraft:chests/woodland_mansion"));
    }
}
