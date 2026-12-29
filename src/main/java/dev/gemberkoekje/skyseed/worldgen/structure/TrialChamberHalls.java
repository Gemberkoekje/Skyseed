package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.TrialChamberStyle.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * The great hall in the middle of a Trial Chamber: 17 by 17 and 16 high, with a gallery halfway up. On the gallery each
 * side has a doorway to a room ({@code TrialChamberRooms}); the north one leads to the way in. The floor belongs to the
 * breeze, and every hall shows its ominous vault from the moment you come in.
 *
 * <p>Layout, the same for every hall so that every room fits on every side: {@code y} 0 is the floor, {@code y} 7 the
 * gallery, {@code y} 15 the ceiling and {@code y} 17 the ground outside.
 */
final class TrialChamberHalls {
    private TrialChamberHalls() {}

    static final int MAX = 16;
    static final int MID = 8;
    static final int DECK = 7;
    static final int CEILING = 15;

    /** Every doorway on the gallery: a 3 wide arch with a lamp on each side and an orange frame. */
    private static void doorway(Map<BlockPos, BlockState> m, Direction side, int floor) {
        for (int u = MID - 2; u <= MID + 2; u++) {
            for (int y = floor + 1; y <= floor + 5; y++) {
                final BlockState s;
                if (Math.abs(u - MID) == 2) {
                    s = y == floor + 4 ? LAMP : y == floor + 5 ? WARM : y == floor + 1 ? CARVED : WARM_PLATE;
                } else if (y == floor + 5) {
                    s = u == MID ? WARM_STUD : WARM;
                } else if (y == floor + 4 && u != MID) {
                    s = up(WARM_STAIRS, u < MID ? low(side) : low(side).getOpposite());
                } else {
                    s = AIR;
                }
                m.put(cell(side, u, y, 0), s);
            }
            m.put(cell(side, u, floor, 0), Math.abs(u - MID) == 2 ? BRICK : GREEN);
        }
    }

    /** The cell {@code depth} blocks in from the wall on {@code side}, {@code u} along it. */
    private static BlockPos cell(Direction side, int u, int y, int depth) {
        return switch (side) {
            case NORTH -> new BlockPos(u, y, depth);
            case SOUTH -> new BlockPos(u, y, MAX - depth);
            case WEST -> new BlockPos(depth, y, u);
            default -> new BlockPos(MAX - depth, y, u);
        };
    }

    /** The direction in which {@code u} gets lower along the wall on {@code side}. */
    private static Direction low(Direction side) {
        return side.getAxis() == Direction.Axis.Z ? Direction.WEST : Direction.NORTH;
    }

    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    /**
     * The four doorways on the gallery and the one at the floor, with their connectors.
     *
     * @param hall   the first word of the names of its three pools. Each side has its own, and no room is in two of them, so a
     *               chamber never has the same room twice
     * @param cellar the side with a doorway at the floor, or {@code null} for none
     */
    private static void doorways(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, String hall, Direction cellar) {
        final FrontAndTop[] ways = {FrontAndTop.NORTH_UP, FrontAndTop.EAST_UP, FrontAndTop.SOUTH_UP, FrontAndTop.WEST_UP};
        final String[] pools = {"entrances", hall + "_east", hall + "_south", hall + "_west"};
        for (int a = 0; a <= MAX; a++) { // walls up to the corners and the roof, also where the hall itself is round or low
            for (int y = 0; y <= CEILING; y++) {
                for (final Direction side : SIDES) {
                    m.putIfAbsent(cell(side, a, y, 0), BRICK);
                }
            }
        }
        for (int i = 0; i < 4; i++) {
            doorway(m, SIDES[i], DECK);
            final BlockPos p = cell(SIDES[i], MID, DECK, 0);
            final String fits = i == 0 ? "way_in" : "room";
            connector(m, bes, p.getX(), p.getY(), p.getZ(), ways[i], "gallery", fits, pools[i], "minecraft:waxed_oxidized_cut_copper");
            if (SIDES[i] == cellar) {
                doorway(m, cellar, 0);
                final BlockPos q = cell(cellar, MID, 0, 0);
                connector(m, bes, q.getX(), 0, q.getZ(), ways[i], "hall_floor", "cellar", "cellars", "minecraft:waxed_oxidized_cut_copper");
            }
        }
        StructureParts.anchor(m, bes, new BlockPos(MID, 0, MID), "minecraft:waxed_oxidized_chiseled_copper");
    }

    /** The wall of a hall: panels up to the gallery, an orange belt, brick with blind windows, a second belt, brick. */
    private static BlockState hallWall(int u, int y) {
        if (y < 5) {
            return y <= 0 ? BRICK : panel(u - 2, y);
        }
        final int f = Math.floorMod(u - 2, 4);
        if (y == 6 || y == 12) {
            return f != 0 ? WARM : y == 6 ? LAMP : WARM_STUD;     // the lamps light the floor under the gallery
        }
        if (y == 8) {
            return POLISHED;
        }
        if (y >= 9 && y <= 11) {
            return f == 0 ? CARVED : f == 2 && y == 10 ? SPIRAL : BRICK;
        }
        return f == 0 ? CARVED : BRICK;
    }

    /** A low copper railing on the edge of a walkway: an open trapdoor facing {@code away} from it. */
    private static void rail(Map<BlockPos, BlockState> m, int x, int z, Direction away) {
        m.put(new BlockPos(x, DECK + 1, z), shutter(Blocks.WAXED_OXIDIZED_COPPER_TRAPDOOR, away));
    }

    // ===== the bridge hall =====

    /**
     * A square hall. A gallery on an arcade runs all the way round, a narrow bridge with a gap in it crosses the drop, and
     * the ominous vault stands in a lit gate under the far gallery. A stair along the west side goes down.
     */
    static Built bridgeHall(boolean small) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Plan inside = (x, z) -> x > 0 && x < MAX && z > 0 && z < MAX;
        room(m, MAX + 1, MAX + 1, inside, (x, z) -> 0, (x, z) -> CEILING,
                TrialChamberHalls::hallWall, (x, z) -> copperFloor(x, z), TrialChamberStyle::stoneFloor);
        // The gallery: two wide, an orange edge, and an arcade that carries it.
        for (final Direction side : SIDES) {
            for (int u = 1; u < MAX; u++) {
                m.put(cell(side, u, DECK, 1), GREEN);
            }
            for (int u = 2; u <= MAX - 2; u++) {
                m.put(cell(side, u, DECK, 2), WARM);
            }
        }
        for (final Direction side : SIDES) {
            for (int u = 2; u <= MAX - 2; u++) {
                final int f = Math.floorMod(u - 2, 4);
                if (f == 0) {
                    for (int y = 1; y < DECK; y++) {
                        m.put(cell(side, u, y, 2), y == 1 ? CARVED : y == 6 ? WARM_PLATE : y == 5 ? SPIRAL : BRICK);
                    }
                } else {
                    m.put(cell(side, u, 6, 2), f == 2 ? topSlab(Blocks.TUFF_BRICK_SLAB)
                            : up(BRICK_STAIRS, f == 1 ? low(side) : low(side).getOpposite()));
                    if (side != Direction.NORTH || Math.abs(u - MID) > 1) { // open where you come in, to see the gate
                        rail(m, cell(side, u, 0, 3).getX(), cell(side, u, 0, 3).getZ(), side.getOpposite());
                    }
                }
            }
        }
        // A coffered ceiling: beams over the columns, on brackets, with a lamp in every field.
        for (int a = 1; a < MAX; a++) {
            for (final int b : new int[]{2, 6, 10, 14}) {
                m.put(new BlockPos(a, 14, b), a % 4 == 2 ? CARVED : BRICK);
                m.put(new BlockPos(b, 14, a), a % 4 == 2 ? CARVED : BRICK);
            }
        }
        for (final Direction side : SIDES) {
            for (final int u : new int[]{2, 6, 10, 14}) {
                m.put(cell(side, u, 13, 1), up(BRICK_STAIRS, side));
            }
        }
        for (final int x : new int[]{4, 8, 12}) {
            for (final int z : new int[]{4, 8, 12}) {
                m.put(new BlockPos(x, CEILING, z), LAMP);
            }
        }
        for (final int x : new int[]{6, 10}) {
            for (final int z : new int[]{6, 10}) {
                hangLamp(m, x, 14, z, 2);
            }
        }
        // The bridge from west to east. One stone of it has fallen.
        for (int x = 3; x <= 13; x++) {
            m.put(new BlockPos(x, DECK, MID), x == 9 ? AIR : x % 4 == 0 ? GREEN_GRATE : GREEN);
            if (x != 9 && x != 3 && x != 13 && x != 8) {
                rail(m, x, MID - 1, Direction.NORTH);
                rail(m, x, MID + 1, Direction.SOUTH);
            } else {
                m.put(new BlockPos(x, DECK + 1, MID - 1), AIR);
                m.put(new BlockPos(x, DECK + 1, MID + 1), AIR);
            }
        }
        put(m, up(BRICK_STAIRS, Direction.WEST), 3, 6, MID, 10, 7, MID);
        put(m, up(BRICK_STAIRS, Direction.EAST), 13, 6, MID);
        m.put(new BlockPos(10, DECK, MID), up(GREEN_STAIRS, Direction.EAST));
        m.put(new BlockPos(9, 0, MID), Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState());
        m.put(new BlockPos(9, 1, MID + 1), Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB.defaultBlockState());
        // The stair: from the south end of the west gallery down along its edge, on a pier.
        for (int i = 0; i <= 6; i++) {
            final int z = 12 - i;
            for (int x = 3; x <= 4; x++) {
                m.put(new BlockPos(x, DECK - i, z), step(GREEN_STAIRS, Direction.SOUTH));
                m.put(new BlockPos(x, DECK - i + 1, z), AIR);
                if (i < 6) {
                    m.put(new BlockPos(x, DECK - i - 1, z), i > 2 ? BRICK : up(BRICK_STAIRS, Direction.SOUTH));
                }
            }
            if (i > 2) {
                fill(m, 3, 4, 1, DECK - i - 1, z, z, BRICK);
            }
        }
        for (int z = 6; z <= 12; z++) {
            m.put(new BlockPos(3, DECK + 1, z), AIR);
        }
        // The gate of the ominous vault, straight under the way to the south.
        fill(m, 7, 9, 1, 1, 14, 15, CARVED);
        for (int x = 7; x <= 9; x++) {
            m.put(new BlockPos(x, 1, 13), step(BRICK_STAIRS, Direction.SOUTH));
            for (int y = 2; y <= 5; y++) {
                m.put(new BlockPos(x, y, MAX), x == 8 ? (y == 3 || y == 5 ? GREEN_STUD : GREEN) : y == 4 ? LAMP : WARM);
            }
        }
        ominousVault(m, bes, MID, 2, 15, Direction.NORTH);
        put(m, candles(Blocks.CANDLE, 3), 7, 2, 15, 9, 2, 15);
        // The floor is the breeze's. Broken columns to hide behind.
        spawner(m, bes, MID, 1, 6, "minecraft:breeze");
        fill(m, 11, 11, 1, 3, 5, 5, BRICK);
        put(m, CARVED, 11, 1, 5, 6, 1, 11, 12, 1, 11, 6, 1, 4);
        put(m, SPIRAL, 12, 2, 11);
        put(m, POST, 6, 2, 11);
        put(m, Blocks.TUFF_BRICK_SLAB.defaultBlockState(), 12, 3, 11, 10, 1, 5, 6, 2, 4, 11, 1, 12);
        pot(m, bes, 1, 1, 1, 15, 1, 1, 1, 1, 15, 15, 8, 15, 1, 8, 15);
        if (!small) {
            dig(m, bes, 14, 0, 7);
        }
        put(m, WEB, 15, 5, 1, 1, 5, 15, 15, 13, 15);
        doorways(m, bes, small ? "small" : "bridge", small ? null : Direction.NORTH);
        return new Built(m, bes);
    }

    // ===== the nave =====

    /**
     * A long hall between tall pillars. You come in on a balcony and look down its whole length to a stair as wide as the
     * nave, which climbs to the far doorway on both sides of the ominous vault.
     */
    static Built nave(boolean small) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Plan inside = (x, z) -> x > 0 && x < MAX && z > 0 && z < MAX;
        room(m, MAX + 1, MAX + 1, inside, (x, z) -> 0,
                (x, z) -> x <= 4 || x >= 12 ? 13 : x == 5 || x == 11 ? 14 : CEILING,
                TrialChamberHalls::hallWall, TrialChamberStyle::copperFloor, TrialChamberStyle::stoneFloor);
        // Balcony on the north, galleries over the aisles, and the landing in the south.
        for (int z = 1; z < MAX; z++) {
            for (int x = 1; x < MAX; x++) {
                if (x <= 3 || x >= 13 || z <= 3 || z >= 13) {
                    final boolean edge = (x == 3 || x == 13) && z > 3 || z == 3 && x > 3 && x < 13;
                    m.put(new BlockPos(x, DECK, z), edge ? WARM : GREEN);
                }
            }
        }
        for (int z = 4; z <= 12; z++) {
            if (z % 4 != 0) {
                rail(m, 4, z, Direction.EAST);
                rail(m, 12, z, Direction.WEST);
            }
        }
        for (final int x : new int[]{5, 6, 10, 11}) { // open in the middle, for the view down the nave
            rail(m, x, 4, Direction.SOUTH);
        }
        // Pillars from the floor to the vault, tied by arches under the gallery and under the roof.
        for (final int x : new int[]{4, 12}) {
            final Direction out = x == 4 ? Direction.WEST : Direction.EAST;
            for (final int z : new int[]{4, 8, 12}) {
                for (int y = 1; y <= 12; y++) {
                    m.put(new BlockPos(x, y, z), y == 1 || y == 8 ? CARVED : y == 6 || y == 12 ? WARM_PLATE : y == 5 || y == 11 ? SPIRAL : BRICK);
                }
                put(m, up(BRICK_STAIRS, out), x + (x == 4 ? 1 : -1), 13, z);
                m.put(new BlockPos(x, 13, z), CARVED);
                m.put(new BlockPos(x == 4 ? 5 : 11, 12, z), up(BRICK_STAIRS, out));
            }
            for (final int z : new int[]{1, 5, 9, 13}) {
                for (int i = 0; i < 3; i++) {
                    if (z + i < MAX) {
                        final BlockState s = i == 1 ? topSlab(Blocks.TUFF_BRICK_SLAB) : up(BRICK_STAIRS, i == 0 ? Direction.NORTH : Direction.SOUTH);
                        m.put(new BlockPos(x, 12, z + i), s);
                        if (z < 13) {
                            m.put(new BlockPos(x == 4 ? 3 : 13, 6, z + i), s);
                        }
                    }
                }
            }
            for (final int z : new int[]{4, 8, 12}) {
                m.put(new BlockPos(x == 4 ? 3 : 13, 6, z), BRICK);
            }
        }
        for (final int x : new int[]{4, 8, 12}) { // brackets under the balcony
            if (x == 8) {
                continue;
            }
            m.put(new BlockPos(x, 6, 3), up(BRICK_STAIRS, Direction.NORTH));
        }
        // Ribs over the nave, with the lamps between them.
        for (final int z : new int[]{4, 8, 12}) {
            fill(m, 6, 10, 14, 14, z, z, BRICK);
            m.put(new BlockPos(8, 14, z), GREEN_STUD);
        }
        for (final int z : new int[]{6, 10}) {
            hangLamp(m, 8, CEILING, z, 3);
        }
        for (final int z : new int[]{2, 6, 10, 14}) {
            m.put(new BlockPos(2, 13, z), LAMP);
            m.put(new BlockPos(14, 13, z), LAMP);
        }
        for (final int z : new int[]{6, 10, 14}) {
            m.put(new BlockPos(2, DECK, z), LAMP);
            m.put(new BlockPos(14, DECK, z), LAMP);
        }
        // The great stair, in two flights, with the vault on its podium between them.
        for (int i = 0; i < 7; i++) {
            final int z = 6 + i;
            for (int x = 5; x <= 11; x++) {
                if (x >= 7 && x <= 9) {
                    continue;
                }
                fill(m, x, x, 1, i, z, z, BRICK);
                m.put(new BlockPos(x, i + 1, z), step(GREEN_STAIRS, Direction.SOUTH));
            }
        }
        for (int x = 7; x <= 9; x++) {
            for (int z = 8; z <= 12; z++) {
                for (int y = 1; y <= 4; y++) {
                    m.put(new BlockPos(x, y, z), z == 8 && y > 1 && y < 4 ? (x == 8 ? (y == 2 ? GREEN_STUD : WARM_STUD) : WARM) : y == 4 ? GREEN : BRICK);
                }
            }
            fill(m, x, x, 5, 6, 12, 12, x == 8 ? GREEN : WARM);
            m.put(new BlockPos(x, DECK, 12), WARM);
            if (x != 8) {
                m.put(new BlockPos(x, 6, 11), up(WARM_STAIRS, Direction.SOUTH));
                m.put(new BlockPos(x, 5, 12), LAMP);
            }
            rail(m, x, 11, Direction.NORTH);
        }
        m.put(new BlockPos(8, 6, 11), up(WARM_STAIRS, Direction.SOUTH));
        ominousVault(m, bes, MID, 5, 11, Direction.NORTH);
        put(m, candles(Blocks.CANDLE, 3), 7, 5, 11, 9, 5, 11);
        // The floor is the breeze's, between two rows of benches.
        spawner(m, bes, MID, 1, 5, "minecraft:breeze");
        put(m, CARVED, 5, 1, 4, 11, 1, 4);
        put(m, LAMP, 5, 2, 4, 11, 2, 4);
        for (final int x : new int[]{2, 14}) {
            for (final int z : new int[]{6, 10}) {
                put(m, step(BRICK_STAIRS, x == 2 ? Direction.WEST : Direction.EAST), x == 2 ? 1 : 15, 1, z);
            }
        }
        pot(m, bes, 1, 1, 15, 15, 1, 15, 1, 8, 1, 15, 8, 1, 1, 1, 8, 15, 1, 8);
        if (!small) {
            dig(m, bes, 2, 0, 13);
        }
        put(m, WEB, 15, 5, 15, 1, 12, 15, 15, 12, 1);
        doorways(m, bes, small ? "small" : "nave", small ? null : Direction.NORTH);
        return new Built(m, bes);
    }

    // ===== the rotunda =====

    private static int square(int x, int z) {
        return (x - MID) * (x - MID) + (z - MID) * (z - MID);
    }

    /**
     * A round hall under a dome, with daylight through a grate in the ground above. The ominous vault hangs on four chains in the
     * middle, at the end of a catwalk; a stair winds down along the wall, and water falls past the gallery in two corners.
     */
    static Built rotunda(boolean small) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Plan inside = (x, z) -> square(x, z) <= 53;
        room(m, MAX + 1, MAX + 1, inside, (x, z) -> 0,
                (x, z) -> square(x, z) <= 17 ? 15 : square(x, z) <= 34 ? 14 : 13,
                TrialChamberHalls::hallWall, TrialChamberHalls::sun, (x, z) -> square(x, z) % 3 == 0 ? POLISHED : BRICK);
        for (int x = 1; x < MAX; x++) {
            for (int z = 1; z < MAX; z++) {
                final int r = square(x, z);
                if (r > 27 && r <= 53) {
                    final boolean edge = square(x < MID ? x + 1 : x > MID ? x - 1 : x, z) <= 27 || square(x, z < MID ? z + 1 : z > MID ? z - 1 : z) <= 27;
                    m.put(new BlockPos(x, DECK, z), edge ? WARM : GREEN);
                }
            }
        }
        // Slim columns under the edge of the gallery, and lamps in the ring of the dome.
        for (final int[] c : new int[][]{{5, 3}, {11, 3}, {3, 5}, {13, 5}, {13, 11}, {11, 13}}) {
            for (int y = 1; y < DECK; y++) {
                m.put(new BlockPos(c[0], y, c[1]), y == 1 ? CARVED : y == 6 ? WARM_PLATE : BRICK);
            }
        }
        for (final int[] c : new int[][]{{4, 4}, {12, 4}, {4, 12}, {12, 12}, {8, 3}, {8, 13}, {3, 8}, {13, 8}}) {
            m.put(new BlockPos(c[0], 14, c[1]), LAMP);
        }
        // The eye of the dome: daylight through copper grates that lie flush with the ground.
        for (int x = 6; x <= 10; x++) {
            for (int z = 6; z <= 10; z++) {
                final boolean eye = Math.abs(x - MID) <= 1 && Math.abs(z - MID) <= 1;
                m.put(new BlockPos(x, 15, z), eye ? AIR : WARM);
                m.put(new BlockPos(x, 16, z), eye ? AIR : BRICK);
                m.put(new BlockPos(x, 17, z), eye ? GREEN_GRATE : WARM);
            }
        }
        // The hanging platform and its catwalk.
        for (int x = 7; x <= 9; x++) {
            for (int z = 7; z <= 9; z++) {
                final boolean corner = x != MID && z != MID;
                m.put(new BlockPos(x, DECK, z), x == MID && z == MID ? GREEN_STUD : WARM);
                if (corner) {
                    fill(m, x, x, DECK + 1, 16, z, z, chain());
                }
            }
        }
        for (int z = 3; z <= 6; z++) {
            m.put(new BlockPos(MID, DECK, z), z == 3 ? WARM : GREEN_GRATE);
        }
        put(m, up(WARM_STAIRS, Direction.NORTH), MID, 6, 3);
        ominousVault(m, bes, MID, DECK + 1, MID, Direction.NORTH);
        m.put(new BlockPos(MID, 6, MID), up(GREEN_STAIRS, Direction.NORTH));
        // The winding stair: four steps along the west wall, a landing, three along the south wall.
        for (int i = 0; i < 4; i++) {
            for (int x = 2; x <= 3; x++) {
                fill(m, x, x, 1, i, 9 + i, 9 + i, BRICK);
                m.put(new BlockPos(x, i + 1, 9 + i), step(GREEN_STAIRS, Direction.SOUTH));
                fill(m, x, x, i + 2, 12, 9 + i, 9 + i, AIR);
            }
        }
        put(m, WARM, 2, DECK, 9, 3, DECK, 9);
        for (final int[] c : new int[][]{{3, 13}, {4, 12}, {4, 13}, {4, 14}}) {
            fill(m, c[0], c[0], 1, 3, c[1], c[1], BRICK);
            m.put(new BlockPos(c[0], 4, c[1]), GREEN);
            fill(m, c[0], c[0], 5, 12, c[1], c[1], AIR);
        }
        for (int i = 0; i < 2; i++) {
            for (int z = 13; z <= 14; z++) {
                fill(m, 5 + i, 5 + i, 1, 4 + i, z, z, BRICK);
                m.put(new BlockPos(5 + i, 5 + i, z), step(GREEN_STAIRS, Direction.EAST));
                fill(m, 5 + i, 5 + i, 6 + i, 12, z, z, AIR);
            }
        }
        for (int z = 13; z <= 14; z++) {
            m.put(new BlockPos(7, DECK, z), step(GREEN_STAIRS, Direction.EAST));
            m.put(new BlockPos(7, DECK - 1, z), BRICK);
        }
        // Two falls of water, each from one spring in the wall into a basin of its own. You can swim up them to the gallery.
        for (final int[] w : new int[][]{{13, 3, 1, -1}, {13, 13, 1, 1}}) {
            final int x = w[0];
            final int z = w[1];
            m.put(new BlockPos(x, 11, z), Blocks.WATER.defaultBlockState());
            for (int y = 1; y <= 10; y++) {
                m.put(new BlockPos(x, y, z), Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8));
            }
            m.put(new BlockPos(x, 12, z), WARM);
            m.put(new BlockPos(x - 1, 11, z), GREEN_GRATE);
            m.put(new BlockPos(x, 11, z - w[3]), GREEN_GRATE);
            m.put(new BlockPos(x - 1, 1, z), WARM);
            m.put(new BlockPos(x, 1, z - w[3]), WARM);
        }
        // The floor is the breeze's.
        spawner(m, bes, MID, 1, MID, "minecraft:breeze");
        for (final int[] c : new int[][]{{5, 6}, {11, 10}, {10, 5}}) {
            m.put(new BlockPos(c[0], 1, c[1]), CARVED);
            m.put(new BlockPos(c[0], 2, c[1]), c[0] == 5 ? Blocks.TUFF_BRICK_SLAB.defaultBlockState() : BRICK);
        }
        m.put(new BlockPos(10, 3, 5), SPIRAL);
        m.put(new BlockPos(11, 3, 10), Blocks.TUFF_BRICK_SLAB.defaultBlockState());
        pot(m, bes, 4, 1, 3, 15, 1, 6, 4, 8, 3, 15, 8, 10);
        if (!small) {
            dig(m, bes, 10, 0, 12);
        }
        put(m, WEB, 3, 6, 4, 1, 12, 6);
        doorways(m, bes, small ? "small" : "rotunda", small ? null : Direction.SOUTH);
        return new Built(m, bes);
    }

    /** The floor of the rotunda: a sun of green and orange copper in rings of tuff. */
    private static BlockState sun(int x, int z) {
        final int r = square(x, z);
        final int dx = Math.abs(x - MID);
        final int dz = Math.abs(z - MID);
        final boolean ray = dx == 0 || dz == 0 || dx == dz;
        if (r <= 2) {
            return WARM_PLATE;
        }
        if (r <= 21) {
            return ray ? WARM : GREEN;
        }
        return r <= 32 ? ray ? GREEN_STUD : POLISHED : BRICK;
    }
}
