package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.TrialChamberStyle.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * The rooms round the great hall of a Trial Chamber. Laid out with the hall in the north: {@code z} 0 is the first row
 * behind the hall's wall, {@code x} 8 the middle of its doorway and {@code y} 0 the height of its gallery.
 *
 * <p>Every room is as wide as the hall and has a doorway at both ends, so the rooms and the corners between them make a
 * round walk. No doorway is a dead end, and no spawner can be seen from the gallery: a room only wakes up when you enter.
 */
final class TrialChamberRooms {
    private TrialChamberRooms() {}

    private static final int LAST_X = 16;
    private static final int LAST_Z = 9;
    private static final int MID = 8;

    /** A room under construction. */
    private static final class Room {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        /** The three connectors every room has, the arches of its side doorways, and the piece moved up to start at zero. */
        Built finish(String name, int below) {
            for (final int x : new int[]{0, LAST_X}) {
                for (int z = 1; z <= 3; z++) {
                    m.put(new BlockPos(x, 0, z), GREEN);
                    for (int y = 1; y <= 3; y++) {
                        m.put(new BlockPos(x, y, z), y == 3 && z != 2 ? up(BRICK_STAIRS, z == 1 ? Direction.NORTH : Direction.SOUTH) : AIR);
                    }
                    m.put(new BlockPos(x, 4, z), z == 2 ? WARM_STUD : WARM);
                }
                for (int y = 1; y <= 4; y++) {
                    m.put(new BlockPos(x, y, 4), y == 4 ? WARM : y == 3 ? LAMP : CARVED);
                }
            }
            connector(m, bes, MID, 0, 0, FrontAndTop.NORTH_UP, name, "gallery", "", "minecraft:waxed_oxidized_cut_copper");
            connector(m, bes, LAST_X, 0, 2, FrontAndTop.EAST_UP, "room_east", "corner_west", "corners", "minecraft:waxed_oxidized_cut_copper");
            connector(m, bes, 0, 0, 2, FrontAndTop.WEST_UP, "room_west", "corner_north", "corners", "minecraft:waxed_oxidized_cut_copper");
            return shifted(new Built(m, bes), 0, below, 0);
        }
    }

    /** The floor plan of most rooms: the whole width, with {@code cut} cells off the two outer corners. */
    private static Plan plan(int cut) {
        return (x, z) -> x > 0 && x < LAST_X && z >= 0 && z < LAST_Z && Math.min(x - 1, LAST_X - 1 - x) + LAST_Z - 1 - z >= cut;
    }

    private static BlockState of(Block block) {
        return block.defaultBlockState();
    }

    /** Zombies: a crypt. The dead lie on terraces round a sunken burial floor, under a vault. */
    static Built crypt() {
        final Room r = new Room();
        final Plan inside = plan(3);
        final Plan pit = (x, z) -> x >= 5 && x <= 11 && z >= 2 && z <= 6;
        room(r.m, 17, 10, inside, (x, z) -> pit.at(x, z) ? -2 : 0, (x, z) -> { final int d = Math.abs(x - MID); return d <= 2 ? 7 : d <= 4 ? 6 : 5; },
                stoneWall(3), (x, z) -> pit.at(x, z) ? mix(x, 0, z, BRICK, POLISHED, of(Blocks.MOSSY_COBBLESTONE), BRICK, of(Blocks.COARSE_DIRT)) : stoneFloor(x, z),
                (x, z) -> z % 4 == 0 ? CARVED : BRICK);
        // The ribs of the vault, and stairs that soften its steps.
        for (int z = 0; z <= 8; z++) {
            for (final int side : new int[]{-1, 1}) {
                final Direction out = side < 0 ? Direction.WEST : Direction.EAST;
                if (z % 4 != 0) {
                    r.m.put(new BlockPos(MID + side * 2, 6, z), up(BRICK_STAIRS, out));
                    r.m.put(new BlockPos(MID + side * 4, 5, z), up(BRICK_STAIRS, out));
                } else {
                    put(r.m, CARVED, MID + side * 2, 6, z, MID + side * 4, 5, z);
                    put(r.m, up(BRICK_STAIRS, out), MID + side, 6, z, MID + side * 3, 5, z);
                }
            }
        }
        // Steps down into the pit from both sides, behind a parapet that keeps the hall's light and its visitors out.
        for (int z = 2; z <= 3; z++) {
            for (final int side : new int[]{-1, 1}) {
                final Direction out = side < 0 ? Direction.WEST : Direction.EAST;
                r.m.put(new BlockPos(MID + side * 3, 0, z), step(BRICK_STAIRS, out));
                r.m.put(new BlockPos(MID + side * 3, -1, z), BRICK);
                r.m.put(new BlockPos(MID + side * 2, -1, z), step(BRICK_STAIRS, out));
            }
        }
        for (int x = 5; x <= 11; x++) {
            r.m.put(new BlockPos(x, 1, 1), x % 3 == 2 ? CARVED : BRICK);
        }
        put(r.m, candles(Blocks.CANDLE, 3), 5, 2, 1, 11, 2, 1);
        r.m.put(new BlockPos(MID, 2, 1), skull(Blocks.SKELETON_SKULL, Direction.NORTH));
        // Graves with their head against the pit's far wall, one of them open.
        for (final int x : new int[]{5, 11}) {
            r.m.put(new BlockPos(x, -1, 6), CARVED);
            r.m.put(new BlockPos(x, -2, 5), of(Blocks.COARSE_DIRT));
            r.m.put(new BlockPos(x, -2, 4), of(Blocks.ROOTED_DIRT));
        }
        put(r.m, of(Blocks.POLISHED_TUFF_SLAB), 5, -1, 5, 5, -1, 4);
        put(r.m, shutter(Blocks.DARK_OAK_TRAPDOOR, Direction.WEST), 11, -1, 5, 11, -1, 4);
        r.m.put(new BlockPos(11, 0, 6), of(Blocks.TUFF_BRICK_SLAB));
        r.m.put(new BlockPos(5, 0, 6), skull(Blocks.ZOMBIE_HEAD, Direction.NORTH));
        // Sarcophagi on the terraces, feet to the wall.
        for (final int x : new int[]{1, 15}) {
            final Direction out = x == 1 ? Direction.WEST : Direction.EAST;
            for (int i = 0; i < 2; i++) {
                r.m.put(new BlockPos(x == 1 ? 1 + i : 15 - i, 1, 5), i == 0 ? CARVED : POLISHED);
                r.m.put(new BlockPos(x == 1 ? 1 + i : 15 - i, 2, 5), i == 0 ? skull(Blocks.SKELETON_SKULL, out.getOpposite()) : of(Blocks.POLISHED_TUFF_SLAB));
            }
        }
        spawner(r.m, r.bes, MID, -1, 5, "minecraft:zombie");
        // The vault in its shrine beyond the pit.
        vault(r.m, MID, 1, 8, Direction.NORTH);
        put(r.m, CARVED, 6, 1, 8, 10, 1, 8);
        put(r.m, POLISHED, 6, 2, 8, 10, 2, 8);
        put(r.m, LAMP, 6, 3, 8, 10, 3, 8);
        put(r.m, up(BRICK_STAIRS, Direction.WEST), 6, 4, 8);
        put(r.m, up(BRICK_STAIRS, Direction.EAST), 10, 4, 8);
        put(r.m, candles(Blocks.CANDLE, 3), 7, 1, 8, 9, 1, 8, 3, 1, 7);
        put(r.m, GREEN_STUD, 8, 4, 9);
        put(r.m, WARM, 7, 4, 9, 9, 4, 9, 8, 5, 9, 8, 3, 9);
        for (final int x : new int[]{4, 12}) {
            r.m.put(new BlockPos(x, 1, 2), POST);
            r.m.put(new BlockPos(x, 2, 2), of(Blocks.LANTERN));
            r.m.put(new BlockPos(x, 1, 6), POST);
            r.m.put(new BlockPos(x, 2, 6), of(Blocks.SOUL_LANTERN));
        }
        pot(r.m, r.bes, 13, 1, 7, 12, 1, 8);
        dig(r.m, r.bes, 9, -2, 6);
        put(r.m, WEB, 1, 4, 4, 13, 4, 7, 7, -1, 6);
        return r.finish("room", 2);
    }

    /** Skeletons: a shooting range. They stand on a firing step behind battlements, and you cross the floor from cover to cover. */
    static Built range() {
        final Room r = new Room();
        final Plan inside = plan(1);
        final Plan step = (x, z) -> z >= 6;
        room(r.m, 17, 10, inside, (x, z) -> step.at(x, z) ? 2 : 0, (x, z) -> 8,
                storeyWall(5, 0), (x, z) -> step.at(x, z) ? GREEN : copperFloor(x, z), TrialChamberStyle::stoneFloor);
        // Battlements, with stairs up at both ends.
        for (int x = 1; x <= 15; x++) {
            r.m.put(new BlockPos(x, 2, 6), WARM);
            r.m.put(new BlockPos(x, 1, 6), x % 4 == 0 ? CARVED : panel(x, 2));
            if (x >= 3 && x <= 13 && x % 2 == 0) {
                r.m.put(new BlockPos(x, 3, 6), BRICK);
                r.m.put(new BlockPos(x, 4, 6), x == 8 ? BRICK : of(Blocks.TUFF_BRICK_SLAB));
            }
        }
        for (final int x : new int[]{1, 2, 14, 15}) {
            r.m.put(new BlockPos(x, 1, 4), step(GREEN_STAIRS, Direction.SOUTH));
            r.m.put(new BlockPos(x, 1, 5), BRICK);
            r.m.put(new BlockPos(x, 2, 5), step(GREEN_STAIRS, Direction.SOUTH));
        }
        for (final int x : new int[]{3, 13}) {
            fill(r.m, x, x, 1, 1, 4, 5, BRICK);
            put(r.m, of(Blocks.TUFF_BRICK_SLAB), x, 2, 4);
            r.m.put(new BlockPos(x, 2, 5), BRICK);
        }
        // Cover: broken walls, never two in line.
        for (final int[] c : new int[][]{{4, 2, 2}, {5, 2, 1}, {8, 3, 2}, {7, 3, 1}, {11, 2, 1}, {12, 2, 2}}) {
            r.m.put(new BlockPos(c[0], 1, c[1]), c[2] == 2 ? CARVED : BRICK);
            r.m.put(new BlockPos(c[0], 2, c[1]), c[2] == 2 ? BRICK : of(Blocks.TUFF_BRICK_SLAB));
        }
        put(r.m, of(Blocks.TUFF_BRICK_SLAB), 8, 3, 3);
        // Targets on the back wall, straw below them, and pillars of bone.
        for (final int x : new int[]{4, 12}) {
            for (int a = -1; a <= 1; a++) {
                put(r.m, of(Blocks.RED_TERRACOTTA), x + a, 5, 9, x, 5 + a, 9);
            }
            r.m.put(new BlockPos(x, 5, 9), of(Blocks.TARGET));
            r.m.put(new BlockPos(x, 3, 8), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        }
        for (final int x : new int[]{2, 6, 10, 14}) {
            fill(r.m, x, x, 3, 7, 8, 8, of(Blocks.BONE_BLOCK));
            r.m.put(new BlockPos(x, 7, 7), up(BRICK_STAIRS, Direction.SOUTH));
        }
        r.m.put(new BlockPos(5, 3, 8), skull(Blocks.SKELETON_SKULL, Direction.NORTH));
        spawner(r.m, r.bes, MID, 3, 7, "minecraft:skeleton");
        vault(r.m, 13, 3, 8, Direction.NORTH);
        for (final int x : new int[]{4, 8, 12}) {
            hangLamp(r.m, x, 8, 3, 1);
        }
        put(r.m, LAMP, 4, 8, 7, 12, 8, 7);
        cornice(r.m, 17, 10, inside, 7, BRICK_STAIRS);
        pot(r.m, r.bes, 1, 3, 7, 15, 3, 7);
        put(r.m, WEB, 1, 6, 0, 15, 6, 6);
        return r.finish("room", 0);
    }

    /** Spiders: a nest in a cave that broke into the chamber. High, dim and full of webs, with one great pillar in the way. */
    static Built nest() {
        final Room r = new Room();
        final Plan inside = (x, z) -> x > 0 && x < LAST_X && z >= 0 && (z <= 4 && (z <= 3 || x > 1 && x < 15)
                || (x - 8) * (x - 8) * 64 + (z - 3) * (z - 3) * 49 * 2 <= 49 * 64 * 2 / 2 + 900) && z < LAST_Z;
        room(r.m, 17, 10, inside, (x, z) -> 0, (x, z) -> 6 + (scatter(x / 2, 1, z / 2, 3) + (Math.abs(x - 8) < 5 && z > 1 && z < 7 ? 2 : 0)) / 2,
                (u, y) -> switch (scatter(u, y, 7, 7)) {
                    case 0, 1 -> of(Blocks.MOSSY_COBBLESTONE);
                    case 2 -> MOSS;
                    case 3 -> of(Blocks.TUFF);
                    default -> y > 4 ? of(Blocks.TUFF) : BRICK;
                },
                (x, z) -> switch (scatter(x, 0, z, 6)) {
                    case 0, 1 -> MOSS;
                    case 2 -> of(Blocks.ROOTED_DIRT);
                    case 3 -> of(Blocks.MOSSY_COBBLESTONE);
                    default -> stoneFloor(x, z);
                },
                (x, z) -> scatter(x, 9, z, 3) == 0 ? MOSS : of(Blocks.TUFF));
        // The pillar: what is left of a column, grown over. It hides the spawner behind it.
        for (int y = 1; y <= 7; y++) {
            for (int x = 7; x <= 9; x++) {
                for (int z = 3; z <= 4; z++) {
                    if (y <= 2 || y >= 6 || x == 8 || z == 4 && y != 4) {
                        final BlockPos p = new BlockPos(x, y, z);
                        if (AIR.equals(r.m.get(p))) {
                            r.m.put(p, y <= 2 ? scatter(x, y, z, 3) == 0 ? of(Blocks.MOSSY_COBBLESTONE) : CARVED : scatter(x, y, z, 3) == 0 ? MOSS : BRICK);
                        }
                    }
                }
            }
        }
        // Ledges high on both sides, as the spiders like them.
        for (final int[] c : new int[][]{{2, 3, 4}, {3, 3, 5}, {2, 4, 0}, {3, 4, 0}, {13, 4, 5}, {13, 3, 6}, {14, 3, 4}, {12, 4, 6}, {4, 3, 6}}) {
            r.m.put(new BlockPos(c[0], c[1], c[2]), c[1] == 3 ? topSlab(Blocks.TUFF_BRICK_SLAB) : of(Blocks.TUFF));
        }
        // Cocoons, webs, moss.
        for (final int[] c : new int[][]{{5, 5}, {11, 2}, {12, 4}, {4, 2}}) {
            for (int y = 7; y >= 4; y--) {
                final BlockPos p = new BlockPos(c[0], y, c[1]);
                if (AIR.equals(r.m.get(p))) {
                    r.m.put(p, y == 4 ? of(Blocks.WHITE_WOOL) : chain());
                }
            }
            if (c[0] % 2 == 1) {
                r.m.put(new BlockPos(c[0], 3, c[1]), of(Blocks.WHITE_WOOL));
            }
        }
        for (int x = 1; x <= 15; x++) {
            for (int z = 0; z <= 8; z++) {
                for (int y = 1; y <= 7; y++) {
                    final BlockPos p = new BlockPos(x, y, z);
                    if (!AIR.equals(r.m.get(p))) {
                        continue;
                    }
                    final boolean edge = !inside.at(x - 1, z) || !inside.at(x + 1, z) || z > 0 && !inside.at(x, z - 1) || !inside.at(x, z + 1);
                    if (edge && z > 3 && (y >= 4 || y == 1) && scatter(x, y, z, 3) == 0 || y >= 5 && scatter(x, y, z, 11) == 0) {
                        r.m.put(p, WEB);
                    } else if (y == 1 && MOSS.equals(r.m.get(p.below())) && scatter(x, 3, z, 2) == 0 && z > 0) {
                        r.m.put(p, of(Blocks.MOSS_CARPET));
                    }
                }
            }
        }
        spawner(r.m, r.bes, MID, 1, 6, "minecraft:spider");
        vault(r.m, 11, 1, 7, Direction.NORTH);
        put(r.m, AIR, 11, 1, 6, 11, 2, 6, 11, 2, 7);
        put(r.m, LAMP, 11, 3, 8, 5, 3, 8);
        put(r.m, of(Blocks.WAXED_OXIDIZED_COPPER_BULB).setValue(BlockStateProperties.LIT, true), 3, 5, 0, 13, 5, 0, 8, 5, 5);
        put(r.m, candles(Blocks.CANDLE, 2), 5, 1, 1, 12, 1, 1);
        r.m.put(new BlockPos(5, 0, 1), BRICK);
        r.m.put(new BlockPos(12, 0, 1), BRICK);
        pot(r.m, r.bes, 4, 1, 6);
        dig(r.m, r.bes, 6, 0, 6);
        return r.finish("room", 0);
    }

    /** The breeze: islands of copper over a drop, with a light under the grates. One gust and you start again from below. */
    static Built windRoom() {
        final Room r = new Room();
        final Plan inside = plan(3);
        final Plan drop = (x, z) -> z >= 2;
        room(r.m, 17, 10, inside, (x, z) -> drop.at(x, z) ? -3 : 0, (x, z) -> 7,
                storeyWall(4, 0), (x, z) -> drop.at(x, z) ? GREEN_GRATE : copperFloor(x, z), TrialChamberStyle::stoneFloor);
        for (int x = 1; x <= 15; x++) { // light under the grates
            for (int z = 2; z <= 8; z++) {
                if (inside.at(x, z)) {
                    r.m.put(new BlockPos(x, -4, z), x % 4 == 0 && z % 3 == 2 ? LAMP : BRICK);
                }
            }
            r.m.put(new BlockPos(x, 0, 1), WARM);
            for (int y = -2; y <= -1; y++) {
                r.m.put(new BlockPos(x, y, 1), x % 4 == 0 ? CARVED : BRICK);
            }
        }
        // Three islands on a stem, and the catwalks between them.
        for (final int[] c : new int[][]{{3, 5}, {8, 6}, {13, 5}}) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (inside.at(c[0] + dx, c[1] + dz)) {
                        r.m.put(new BlockPos(c[0] + dx, 0, c[1] + dz), dx == 0 && dz == 0 ? GREEN_STUD : dx == 0 || dz == 0 ? GREEN : WARM);
                    }
                }
            }
            fill(r.m, c[0], c[0], -2, -1, c[1], c[1], CARVED);
            put(r.m, up(BRICK_STAIRS, Direction.EAST), c[0] - 1, -1, c[1]);
            put(r.m, up(BRICK_STAIRS, Direction.WEST), c[0] + 1, -1, c[1]);
        }
        put(r.m, GREEN_GRATE, 3, 0, 2, 3, 0, 3, 13, 0, 2, 13, 0, 3, 5, 0, 5, 11, 0, 5);
        // Up out of the drop.
        for (int y = -2; y <= 0; y++) {
            for (final int x : new int[]{6, 10}) {
                r.m.put(new BlockPos(x, y, 2), of(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
            }
        }
        // Louvres, chains and rods.
        for (final int x : new int[]{4, 6, 10, 12}) {
            for (int y = 5; y <= 6; y++) {
                r.m.put(new BlockPos(x, y, 8), shutter(y == 5 ? Blocks.WAXED_WEATHERED_COPPER_TRAPDOOR : Blocks.WAXED_OXIDIZED_COPPER_TRAPDOOR, Direction.NORTH));
            }
        }
        for (final int[] c : new int[][]{{5, 3, 2}, {11, 3, 3}, {6, 7, 1}, {10, 7, 2}, {2, 3, 1}, {14, 3, 1}}) {
            fill(r.m, c[0], c[0], 7 - c[2], 6, c[1], c[1], chain());
        }
        for (int x = 7; x <= 9; x++) {
            for (int z = 4; z <= 6; z++) {
                r.m.put(new BlockPos(x, 7, z), x == 8 && z == 5 ? LAMP : GREEN_GRATE);
            }
        }
        spawner(r.m, r.bes, MID, 1, 6, "minecraft:breeze");
        // A baffle in the doorway keeps the wind in, and the spawner out of sight from the gallery.
        for (int x = 7; x <= 9; x++) {
            r.m.put(new BlockPos(x, 0, 3), WARM);
            r.m.put(new BlockPos(x, 0, 2), GREEN);
            r.m.put(new BlockPos(x, 1, 3), x == MID ? GREEN_PLATE : CARVED);
            r.m.put(new BlockPos(x, 2, 3), x == MID ? GREEN_STUD : SPIRAL);
            r.m.put(new BlockPos(x, 3, 3), of(Blocks.WAXED_CUT_COPPER_SLAB));
        }
        vault(r.m, 13, 1, 6, Direction.NORTH);
        put(r.m, POST, 3, 1, 6);
        put(r.m, of(Blocks.LIGHTNING_ROD), 3, 2, 6);
        put(r.m, LAMP, 4, 3, 9, 12, 3, 9, 8, 3, 9);
        cornice(r.m, 17, 10, inside, 6, GREEN_STAIRS);
        pot(r.m, r.bes, 2, 1, 4, 5, 1, 0);
        return r.finish("room", 4);
    }

    /** No fight here: a treasury. Two vaults at the end of a colonnade, under a copper sun. */
    static Built treasury() {
        final Room r = new Room();
        final Plan inside = plan(2);
        room(r.m, 17, 10, inside, (x, z) -> z >= 7 && x >= 4 && x <= 12 ? 1 : 0, (x, z) -> x >= 6 && x <= 10 ? 8 : 6,
                storeyWall(4, 0), (x, z) -> z >= 7 ? GREEN : copperFloor(x, z), TrialChamberStyle::stoneFloor);
        for (int x = 4; x <= 12; x++) {
            r.m.put(new BlockPos(x, 1, 7), step(GREEN_STAIRS, Direction.SOUTH));
        }
        // The colonnade.
        for (final int x : new int[]{5, 11}) {
            for (final int z : new int[]{1, 4, 7}) {
                for (int y = 1; y <= 5; y++) {
                    r.m.put(new BlockPos(x, y, z), y == 1 ? CARVED : y == 5 ? WARM_PLATE : y == 4 ? SPIRAL : BRICK);
                }
                r.m.put(new BlockPos(x, 6, z), WARM);
            }
            for (int z = 0; z <= 8; z++) {
                r.m.put(new BlockPos(x, 6, z), WARM);
                if (z % 3 != 1) {
                    r.m.put(new BlockPos(x, 5, z), up(BRICK_STAIRS, z % 3 == 2 ? Direction.NORTH : Direction.SOUTH));
                }
            }
        }
        // The sun over the vaults.
        for (int x = 6; x <= 10; x++) {
            for (int y = 2; y <= 7; y++) {
                final int dx = Math.abs(x - 8);
                final int dy = Math.abs(y - 5);
                r.m.put(new BlockPos(x, y, 9), dx + dy == 0 ? LAMP : dx <= 1 && dy <= 1 ? WARM_STUD : dx == 0 || dy == 0 || dx == dy ? WARM_PLATE : GREEN);
            }
        }
        vault(r.m, 6, 2, 8, Direction.NORTH);
        vault(r.m, 10, 2, 8, Direction.NORTH);
        put(r.m, candles(Blocks.CANDLE, 3), 8, 2, 8);
        fill(r.m, 8, 8, 1, 1, 0, 5, of(Blocks.CYAN_CARPET));
        fill(r.m, 7, 9, 1, 1, 6, 6, of(Blocks.CYAN_CARPET));
        for (final int x : new int[]{2, 14}) {
            for (final int z : new int[]{5, 7}) {
                if (inside.at(x, z)) {
                    r.m.put(new BlockPos(x, 1, z), CARVED);
                    pot(r.m, r.bes, x, 2, z);
                }
            }
            r.m.put(new BlockPos(x, 6, 3), LAMP);
        }
        pot(r.m, r.bes, 3, 1, 7, 13, 1, 6);
        hangLamp(r.m, MID, 8, 3, 2);
        cornice(r.m, 17, 10, (x, z) -> inside.at(x, z) && (x < 6 || x > 10), 5, GREEN_STAIRS);
        return r.finish("room", 0);
    }

    /** Two fights at once, zombies on the left and skeletons on the right, and between them the ominous vault under a dome. */
    static Built twinHall() {
        final Room r = new Room();
        final Plan inside = plan(2);
        room(r.m, 17, 10, inside, (x, z) -> 0, (x, z) -> { final int d = Math.max(Math.abs(x - 8), Math.abs(z - 4)); return d <= 1 ? 8 : d <= 3 ? 7 : 6; },
                storeyWall(4, 0), TrialChamberStyle::stoneFloor, TrialChamberStyle::stoneFloor);
        // The sanctum: a step, four pillars, the vault.
        for (int x = 6; x <= 10; x++) {
            for (int z = 3; z <= 7; z++) {
                final boolean rim = x == 6 || x == 10 || z == 3 || z == 7;
                final boolean corner = (x == 6 || x == 10) && (z == 3 || z == 7);
                r.m.put(new BlockPos(x, 1, z), corner ? CARVED : !rim ? x == 8 && z == 5 ? GREEN_STUD : GREEN
                        : step(GREEN_STAIRS, z == 3 ? Direction.SOUTH : z == 7 ? Direction.NORTH : x == 6 ? Direction.EAST : Direction.WEST));
                if (corner) {
                    fill(r.m, x, x, 2, 5, z, z, BRICK);
                    r.m.put(new BlockPos(x, 5, z), WARM_PLATE);
                    r.m.put(new BlockPos(x, 6, z), WARM);
                } else if (rim) {
                    r.m.put(new BlockPos(x, 6, z), WARM);
                }
            }
        }
        ominousVault(r.m, r.bes, MID, 2, 5, Direction.NORTH);
        hangLamp(r.m, MID, 8, 4, 1);
        // Walls that keep the two fights apart and out of sight.
        for (final int x : new int[]{5, 11}) {
            for (int z = 1; z <= 2; z++) {
                for (int y = 1; y <= 5; y++) {
                    r.m.put(new BlockPos(x, y, z), z == 1 && y <= 3 ? AIR : y == 4 ? WARM : y == 1 ? CARVED : BRICK);
                }
            }
            fill(r.m, x, x, 1, 5, 0, 0, BRICK);
            r.m.put(new BlockPos(x, 1, 0), CARVED);
            r.m.put(new BlockPos(x, 4, 0), WARM);
            fill(r.m, x, x, 1, 2, 8, 8, BRICK);
        }
        spawner(r.m, r.bes, 3, 1, 6, "minecraft:zombie");
        spawner(r.m, r.bes, 13, 1, 6, "minecraft:skeleton");
        vault(r.m, 4, 1, 8, Direction.NORTH);
        vault(r.m, 12, 1, 8, Direction.NORTH);
        put(r.m, LAMP, 2, 6, 5, 14, 6, 5, 3, 6, 2, 13, 6, 2);
        fill(r.m, 1, 1, 1, 4, 5, 5, of(Blocks.MOSSY_COBBLESTONE));
        fill(r.m, 15, 15, 1, 4, 5, 5, of(Blocks.BONE_BLOCK));
        r.m.put(new BlockPos(2, 0, 6), of(Blocks.COARSE_DIRT));
        r.m.put(new BlockPos(14, 1, 7), skull(Blocks.SKELETON_SKULL, Direction.NORTH));
        r.m.put(new BlockPos(2, 1, 7), skull(Blocks.ZOMBIE_HEAD, Direction.NORTH));
        cornice(r.m, 17, 10, inside, 5, WARM_STAIRS);
        pot(r.m, r.bes, 15, 1, 6, 1, 1, 6);
        dig(r.m, r.bes, 4, 0, 6);
        return r.finish("room", 0);
    }

    /** The end of the road: an ominous vault on a stepped altar under a cross of light, and the breeze that guards it. */
    static Built altar() {
        final Room r = new Room();
        final Plan inside = plan(4);
        room(r.m, 17, 10, inside, (x, z) -> 0, (x, z) -> 8 - Math.min(2, Math.max(0, Math.abs(x - 8) - 3) / 2),
                storeyWall(5, 0), TrialChamberStyle::copperFloor, TrialChamberStyle::stoneFloor);
        for (int i = 0; i < 3; i++) { // the steps of the altar, narrower as they rise
            for (int x = 4 + i; x <= 12 - i; x++) {
                r.m.put(new BlockPos(x, 1 + i, 5 + i), step(BRICK_STAIRS, Direction.SOUTH));
                fill(r.m, x, x, 1, 1 + i, 6 + i, 8, BRICK);
            }
        }
        for (int x = 6; x <= 10; x++) {
            r.m.put(new BlockPos(x, 3, 8), WARM);
        }
        ominousVault(r.m, r.bes, MID, 4, 8, Direction.NORTH);
        put(r.m, candles(Blocks.CANDLE, 4), 7, 4, 8, 9, 4, 8);
        // The lit cross.
        for (int x = 6; x <= 10; x++) {
            for (int y = 4; y <= 8; y++) {
                r.m.put(new BlockPos(x, y, 9), x == 8 || y == 6 ? x == 8 && y == 6 ? GREEN_STUD : LAMP : GREEN);
            }
        }
        // Pillars, the outer ones with soul fire. The breeze keeps to the left of the steps, behind a screen.
        for (final int x : new int[]{4, 12}) {
            for (final int z : new int[]{2, 6}) {
                for (int y = z == 6 ? 2 : 1; y <= 7; y++) {
                    if (AIR.equals(r.m.get(new BlockPos(x, y, z)))) {
                        r.m.put(new BlockPos(x, y, z), y <= 2 ? CARVED : y == 5 ? WARM_PLATE : y == 6 ? SPIRAL : BRICK);
                    }
                }
            }
        }
        put(r.m, up(BRICK_STAIRS, Direction.WEST), 5, 7, 2, 5, 7, 6);
        put(r.m, up(BRICK_STAIRS, Direction.EAST), 11, 7, 2, 11, 7, 6);
        for (final int[] c : new int[][]{{2, 5}, {14, 5}, {6, 4}, {10, 4}}) {
            r.m.put(new BlockPos(c[0], 1, c[1]), POST);
            r.m.put(new BlockPos(c[0], 2, c[1]), of(Blocks.SOUL_LANTERN));
        }
        spawner(r.m, r.bes, 2, 1, 4, "minecraft:breeze");
        hangLamp(r.m, 8, 8, 3, 1);
        put(r.m, LAMP, 2, 7, 2, 14, 7, 2);
        pot(r.m, r.bes, 14, 1, 4, 13, 1, 5);
        dig(r.m, r.bes, 13, 0, 3);
        put(r.m, WEB, 1, 5, 0, 15, 5, 4);
        return r.finish("room", 0);
    }

    /** No fight and no vault: a room whose roof came down. You climb over the rubble, and there is something to brush for. */
    static Built ruinedRoom() {
        final Room r = new Room();
        final Plan inside = plan(3);
        final Height rubble = (x, z) -> {
            final double d = Math.hypot(x - 10.5, (z - 6) * 1.1);
            return z <= 2 && x > 0 ? 0 : Math.max(0, (int) Math.round(4.2 - d * .85 + (scatter(x, 1, z, 3) - 1) * .4));
        };
        room(r.m, 17, 10, inside, (x, z) -> 0, (x, z) -> Math.hypot(x - 10.5, z - 5) < 3.4 ? 8 : 6,
                storeyWall(4, 1), TrialChamberStyle::stoneFloor, TrialChamberStyle::stoneFloor);
        for (int x = 1; x <= 15; x++) {
            for (int z = 0; z <= 8; z++) {
                if (!inside.at(x, z)) {
                    continue;
                }
                final int h = rubble.at(x, z);
                for (int y = 1; y <= h; y++) {
                    r.m.put(new BlockPos(x, y, z), switch (scatter(x, y, z, 7)) {
                        case 0, 1 -> BRICK;
                        case 2 -> of(Blocks.TUFF);
                        case 3 -> of(Blocks.COBBLED_DEEPSLATE);
                        case 4 -> y == h ? of(Blocks.GRAVEL) : of(Blocks.TUFF);
                        case 5 -> POLISHED;
                        default -> of(Blocks.MOSSY_COBBLESTONE);
                    });
                }
                if (h == 0 && z > 2 && scatter(x, 2, z, 4) == 0) {
                    r.m.put(new BlockPos(x, 1, z), of(Blocks.TUFF_BRICK_SLAB));
                }
                if (Math.hypot(x - 10.5, z - 5) < 3.4) { // the hole it came from
                    final BlockPos p = new BlockPos(x, 8, z);
                    r.m.put(p, scatter(x, 8, z, 3) == 0 ? of(Blocks.ROOTED_DIRT) : of(Blocks.TUFF));
                    if (scatter(x, 7, z, 4) == 0) {
                        r.m.put(p.below(), of(Blocks.HANGING_ROOTS));
                        r.m.put(p, of(Blocks.ROOTED_DIRT));
                    }
                }
            }
        }
        for (final int[] c : new int[][]{{4, 2, 6}, {4, 6, 3}}) { // two columns, one still whole
            for (int y = 1; y <= Math.min(5, c[2]); y++) {
                r.m.put(new BlockPos(c[0], y, c[1]), y == 1 ? CARVED : y == 5 ? WARM_PLATE : BRICK);
            }
        }
        r.m.put(new BlockPos(4, 4, 6), of(Blocks.TUFF_BRICK_SLAB));
        put(r.m, LAMP, 2, 6, 2, 6, 6, 2, 13, 6, 1, 4, 3, 9);
        dig(r.m, r.bes, 6, 0, 5, 3, 0, 4);
        pot(r.m, r.bes, 2, 1, 5, 5, 1, 7);
        put(r.m, candles(Blocks.CANDLE, 2), 3, 1, 6);
        put(r.m, WEB, 1, 5, 4, 14, 5, 5);
        return r.finish("room", 0);
    }

    // ===== rooms at the floor of the hall =====

    private static final int CELLAR_X = 10;
    private static final int CELLAR_Z = 6;

    /** The shell of a room at the floor of the hall: 11 wide and 7 deep, low, with its middle at x 5. */
    private static void cellar(Room r, Plan inside, Tile wall, Tile ground) {
        room(r.m, CELLAR_X + 1, CELLAR_Z + 1, inside, (x, z) -> 0, (x, z) -> 6, wall, ground, TrialChamberStyle::stoneFloor);
    }

    private static Built finishCellar(Room r) {
        connector(r.m, r.bes, 5, 0, 0, FrontAndTop.NORTH_UP, "cellar", "hall_floor", "", "minecraft:waxed_oxidized_cut_copper");
        return new Built(r.m, r.bes);
    }

    private static final Plan CELLAR = (x, z) -> x > 0 && x < CELLAR_X && z >= 0 && z < CELLAR_Z;

    /** Zombies in a row of cells. The bars of the middle one are gone. */
    static Built jail() {
        final Room r = new Room();
        cellar(r, CELLAR, stoneWall(5), TrialChamberStyle::stoneFloor);
        for (int x = 1; x <= 9; x++) {
            final boolean post = x == 1 || x == 3 || x == 4 || x == 6 || x == 7 || x == 9;
            for (int y = 1; y <= 5; y++) {
                if (y == 5 || x == 4 || x == 6) {
                    r.m.put(new BlockPos(x, y, 3), y == 5 ? WARM : y == 1 ? CARVED : BRICK);
                } else if (x < 4 || x > 6) {
                    r.m.put(new BlockPos(x, y, 3), y == 4 ? BRICK : GREEN_GRATE);
                }
            }
        }
        fill(r.m, 4, 4, 1, 5, 4, 5, BRICK);
        fill(r.m, 6, 6, 1, 5, 4, 5, BRICK);
        for (int x = 1; x <= 3; x++) { // the open cell is behind stone: what is in it shouldn't see you from the hall
            for (int y = 1; y <= 3; y++) {
                r.m.put(new BlockPos(x, y, 3), x == 1 ? y < 3 ? AIR : BRICK : y == 3 ? GREEN_GRATE : y == 1 ? CARVED : BRICK);
            }
        }
        spawner(r.m, r.bes, 3, 1, 5, "minecraft:zombie");
        vault(r.m, 5, 1, 5, Direction.NORTH);
        put(r.m, candles(Blocks.CANDLE, 3), 1, 1, 5);
        put(r.m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 8, 1, 5);
        r.m.put(new BlockPos(9, 1, 5), skull(Blocks.SKELETON_SKULL, Direction.NORTH));
        put(r.m, WEB, 9, 4, 5, 1, 4, 5);
        put(r.m, LAMP, 2, 6, 1, 8, 6, 1, 8, 6, 4, 2, 6, 4);
        pot(r.m, r.bes, 1, 1, 0, 9, 1, 0);
        dig(r.m, r.bes, 7, 0, 4);
        return finishCellar(r);
    }

    /** Spiders in an old cistern: a ring of arches round a dry basin full of webs. */
    static Built cistern() {
        final Room r = new Room();
        cellar(r, (x, z) -> CELLAR.at(x, z) && Math.min(x - 1, 9 - x) + 5 - z >= 2, stoneWall(4),
                (x, z) -> scatter(x, 0, z, 3) == 0 ? MOSS : stoneFloor(x, z));
        for (final int x : new int[]{3, 7}) {
            for (int y = 1; y <= 5; y++) {
                r.m.put(new BlockPos(x, y, 3), y == 1 ? CARVED : y == 5 ? WARM_PLATE : y == 3 ? of(Blocks.MOSSY_COBBLESTONE) : BRICK);
            }
        }
        for (int x = 4; x <= 6; x++) {
            r.m.put(new BlockPos(x, 5, 3), x == 5 ? topSlab(Blocks.TUFF_BRICK_SLAB) : up(BRICK_STAIRS, x == 4 ? Direction.WEST : Direction.EAST));
            r.m.put(new BlockPos(x, 0, 3), MOSS);
        }
        put(r.m, BRICK, 5, 1, 2, 5, 2, 2);
        put(r.m, of(Blocks.TUFF_BRICK_SLAB), 5, 3, 2, 4, 1, 2);
        spawner(r.m, r.bes, 5, 1, 4, "minecraft:spider");
        vault(r.m, 8, 1, 4, Direction.WEST);
        put(r.m, WEB, 1, 4, 0, 9, 4, 0, 1, 1, 3, 3, 4, 4, 7, 4, 4, 2, 5, 3, 4, 3, 5, 9, 3, 2);
        put(r.m, of(Blocks.MOSS_CARPET), 6, 1, 1, 2, 1, 2);
        put(r.m, chain(), 2, 5, 1);
        put(r.m, of(Blocks.WHITE_WOOL), 2, 4, 1);
        put(r.m, LAMP, 5, 6, 1, 5, 6, 5);
        put(r.m, candles(Blocks.CANDLE, 2), 8, 1, 0);
        r.m.put(new BlockPos(8, 0, 0), BRICK);
        pot(r.m, r.bes, 2, 1, 4);
        dig(r.m, r.bes, 3, 0, 1);
        return finishCellar(r);
    }

    /** Skeletons that never left their guardroom, with the vault behind their table. */
    static Built guardroom() {
        final Room r = new Room();
        cellar(r, CELLAR, storeyWall(5, 1), TrialChamberStyle::copperFloor);
        for (final int x : new int[]{1, 9}) {
            fill(r.m, x, x, 1, 5, 5, 5, of(Blocks.BONE_BLOCK));
        }
        for (int x = 4; x <= 6; x++) { // a screen, with the guards' shield on it
            for (int y = 1; y <= 3; y++) {
                r.m.put(new BlockPos(x, y, 2), x == 5 && y == 2 ? WARM_STUD : x == 5 || y == 2 ? WARM_PLATE : CARVED);
            }
            r.m.put(new BlockPos(x, 4, 2), of(Blocks.TUFF_BRICK_SLAB));
        }
        spawner(r.m, r.bes, 5, 1, 4, "minecraft:skeleton");
        vault(r.m, 8, 1, 5, Direction.NORTH);
        r.m.put(new BlockPos(5, 3, 6), of(Blocks.TARGET));
        for (int a = -1; a <= 1; a += 2) {
            put(r.m, of(Blocks.RED_TERRACOTTA), 5 + a, 3, 6, 5, 3 + a, 6);
        }
        r.m.put(new BlockPos(1, 1, 3), step(BRICK_STAIRS, Direction.WEST));
        r.m.put(new BlockPos(9, 1, 2), along(Blocks.HAY_BLOCK, Direction.Axis.Z));
        r.m.put(new BlockPos(9, 2, 2), skull(Blocks.SKELETON_SKULL, Direction.WEST));
        put(r.m, LAMP, 2, 6, 2, 8, 6, 2, 5, 6, 5);
        put(r.m, candles(Blocks.CANDLE, 3), 1, 1, 0);
        pot(r.m, r.bes, 9, 1, 0, 2, 1, 5);
        dig(r.m, r.bes, 2, 0, 3);
        return finishCellar(r);
    }

    // ===== corners between two rooms =====

    private static final int CORNER = 6;

    /** The shell of a corner: 7 by 7 with the outer corner cut off, a doorway in the north and one in the west. */
    private static Room corner(Tile wall, Tile ground) {
        final Room r = new Room();
        final Plan inside = (x, z) -> x >= 0 && z >= 0 && x < CORNER && z < CORNER && x + z > 0 && x + z <= 8
                && (x > 0 || z >= 1 && z <= 3) && (z > 0 || x >= 1 && x <= 3);
        final Plan open = (x, z) -> inside.at(x, z) && x > 0 && z > 0;
        room(r.m, CORNER + 1, CORNER + 1, open, (x, z) -> 0, (x, z) -> 5, wall, ground, TrialChamberStyle::stoneFloor);
        for (int a = 0; a <= 4; a++) {
            for (int y = 0; y <= 5; y++) {
                final BlockState s = y == 0 ? GREEN : y == 4 ? a == 2 ? WARM_STUD : WARM : y == 5 ? BRICK
                        : a == 0 || a == 4 ? CARVED : y == 3 && a != 2 ? null : AIR;
                r.m.put(new BlockPos(a, y, 0), s != null ? s : up(BRICK_STAIRS, a == 1 ? Direction.WEST : Direction.EAST));
                r.m.put(new BlockPos(0, y, a), s != null ? s : up(BRICK_STAIRS, a == 1 ? Direction.NORTH : Direction.SOUTH));
            }
        }
        return r;
    }

    private static Built finishCorner(Room r) {
        connector(r.m, r.bes, 2, 0, 0, FrontAndTop.NORTH_UP, "corner_north", "room_west", "", "minecraft:waxed_oxidized_cut_copper");
        connector(r.m, r.bes, 0, 0, 2, FrontAndTop.WEST_UP, "corner_west", "room_east", "", "minecraft:waxed_oxidized_cut_copper");
        return new Built(r.m, r.bes);
    }

    /** A corner with a pillar of light and a shelf of pots. */
    static Built lampCorner() {
        final Room r = corner(storeyWall(4, 0), TrialChamberStyle::copperFloor);
        put(r.m, CARVED, 4, 1, 4);
        put(r.m, LAMP, 4, 2, 4);
        put(r.m, WARM_PLATE, 4, 3, 4);
        put(r.m, up(WARM_STAIRS, Direction.EAST), 4, 4, 4);
        pot(r.m, r.bes, 5, 1, 3, 3, 1, 5);
        return finishCorner(r);
    }

    /** A corner where the wall came in. */
    static Built rubbleCorner() {
        final Room r = corner(stoneWall(4), TrialChamberStyle::stoneFloor);
        put(r.m, of(Blocks.TUFF), 5, 1, 3, 4, 1, 4, 5, 2, 3, 3, 1, 5);
        put(r.m, of(Blocks.MOSSY_COBBLESTONE), 5, 1, 2, 4, 1, 3, 4, 2, 4);
        put(r.m, of(Blocks.GRAVEL), 5, 3, 3, 3, 2, 5);
        put(r.m, of(Blocks.TUFF_BRICK_SLAB), 5, 2, 2, 2, 1, 5, 3, 1, 4);
        put(r.m, LAMP, 2, 5, 2);
        put(r.m, of(Blocks.ROOTED_DIRT), 4, 5, 3, 5, 5, 2);
        put(r.m, of(Blocks.HANGING_ROOTS), 4, 4, 3, 5, 4, 2);
        dig(r.m, r.bes, 1, 0, 5);
        put(r.m, WEB, 1, 4, 5);
        return finishCorner(r);
    }

    /** A corner that somebody made into a cell: one small fight, and a vault. */
    static Built cellCorner() {
        final Room r = corner(storeyWall(4, 2), TrialChamberStyle::stoneFloor);
        spawner(r.m, r.bes, 4, 1, 4, "minecraft:zombie");
        vault(r.m, 5, 1, 1, Direction.SOUTH);
        put(r.m, LAMP, 3, 5, 3);
        put(r.m, WEB, 1, 4, 5, 5, 4, 3);
        put(r.m, candles(Blocks.CANDLE, 2), 1, 1, 5);
        return finishCorner(r);
    }

    // ===== the way in =====

    /**
     * The stair house: a small gatehouse above ground, and from it one broad flight down to the gallery. The passage along
     * the hall has the doorways of any other room, so the way in is part of the round walk.
     */
    static Built stairHouse() {
        final Room r = new Room();
        final Plan low = (x, z) -> x > 0 && x < LAST_X && z >= 0 && z <= 3;
        final Plan flight = (x, z) -> x > 0 && x < LAST_X && z >= 5 && z <= 8;
        final Plan inside = (x, z) -> low.at(x, z) || flight.at(x, z) || z == 4 && x >= 1 && x <= 3;
        final Height floor = (x, z) -> z >= 5 && x > 3 ? Math.min(10, x - 3) : 0;
        room(r.m, 17, 10, inside, floor, (x, z) -> z <= 4 ? 6 : x <= 4 ? 6 : Math.min(17, x + 2),
                (u, y) -> y > 9 ? BRICK : storeyWall(4, 0).at(u, y), (x, z) -> z >= 5 ? GREEN : copperFloor(x, z), TrialChamberStyle::stoneFloor);
        for (int x = 4; x <= 13; x++) {
            for (int z = 5; z <= 8; z++) {
                r.m.put(new BlockPos(x, x - 3, z), step(GREEN_STAIRS, Direction.EAST));
            }
        }
        // Open to the sky from the ground up; the walls of the gatehouse stand round the opening.
        for (int x = 8; x <= 16; x++) {
            for (int z = 4; z <= 9; z++) {
                for (int y = 10; y <= 18; y++) {
                    final BlockPos p = new BlockPos(x, y, z);
                    final boolean hole = z >= 5 && z <= 8 && x <= 15;
                    if (y == 10) {
                        r.m.put(p, hole && x >= 14 ? GREEN : hole && x >= 9 ? r.m.getOrDefault(p, AIR) : BRICK);
                    } else if (hole && x >= 9 && !(r.m.get(p) != null && x == 13 && y == 10)) {
                        r.m.put(p, AIR);
                    } else {
                        r.m.remove(p);
                    }
                }
            }
        }
        for (int x = 9; x <= 13; x++) { // room for your head on the upper steps
            for (int z = 5; z <= 8; z++) {
                for (int y = x - 2; y <= 10; y++) {
                    r.m.put(new BlockPos(x, y, z), AIR);
                }
            }
        }
        gatehouse(r.m);
        hangLamp(r.m, 8, 6, 2, 1);
        put(r.m, LAMP, 3, 6, 2, 13, 6, 2, 2, 6, 6);
        for (final int x : new int[]{5, 8, 11}) {
            r.m.put(new BlockPos(x, x, 9), LAMP);
        }
        for (final int x : new int[]{5, 11}) {
            fill(r.m, x, x, 1, 5, 3, 3, BRICK);
            put(r.m, CARVED, x, 1, 3);
            put(r.m, WARM_PLATE, x, 5, 3);
        }
        for (int x = 4; x <= 15; x++) { // panels along the passage
            for (int y = 1; y <= 5; y++) {
                r.m.put(new BlockPos(x, y, 4), y == 5 ? BRICK : y == 4 ? WARM : panel(x, y));
            }
        }
        put(r.m, POST, 4, 1, 3);
        pot(r.m, r.bes, 15, 1, 0, 12, 1, 3);
        put(r.m, candles(Blocks.CANDLE, 3), 1, 1, 8);
        return r.finish("way_in", 0);
    }

    /**
     * The gatehouse over the stair, open to the east. Its copper roof runs down on one side over a porch that has half
     * fallen in, and the back corner of the roof is gone.
     */
    private static void gatehouse(Map<BlockPos, BlockState> m) {
        for (int x = 8; x <= 16; x++) { // the long walls: pillars, and between them a window under an arch
            final boolean pillar = x % 4 == 0;
            for (final int z : new int[]{4, 9}) {
                for (int y = 11; y <= 13; y++) {
                    final BlockState s;
                    if (pillar) {
                        s = y == 11 ? CARVED : x == 16 && y == 13 ? LAMP : BRICK;
                    } else if (x % 4 == 2) {
                        s = y == 11 ? POLISHED : GREEN_GRATE;
                    } else {
                        s = y == 13 ? POLISHED : BRICK;
                    }
                    m.put(new BlockPos(x, y, z), s);
                }
                m.put(new BlockPos(x, 14, z), pillar ? WARM_STUD : WARM);
            }
        }
        for (int z = 5; z <= 8; z++) {
            for (int y = 11; y <= 13; y++) {
                m.put(new BlockPos(8, y, z), y >= 12 && (z == 6 || z == 7) ? y == 12 ? GREEN_GRATE : up(GREEN_STAIRS, z == 6 ? Direction.NORTH : Direction.SOUTH) : BRICK);
            }
            m.put(new BlockPos(8, 14, z), WARM);
            m.put(new BlockPos(16, 14, z), z == 6 || z == 7 ? WARM_STUD : up(WARM_STAIRS, z == 5 ? Direction.NORTH : Direction.SOUTH));
        }
        // The roof. On the south side it stops at the wall; on the north side it goes on over the porch.
        for (int x = 8; x <= 16; x++) {
            for (int z = 2; z <= 9; z++) {
                final int y = 15 + Math.min(z - 4, 9 - z);
                final boolean back = x <= 10 && z >= 7 && x + 9 - z <= 11 && !(x == 8 && z == 7);
                final boolean porch = z <= 3 && (x <= 11 || x == 12 && z == 2);
                if (back || porch) {
                    continue;
                }
                final BlockState tile = step(scatter(x, y, z, 7) == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS : GREEN_STAIRS, z <= 6 ? Direction.SOUTH : Direction.NORTH);
                m.put(new BlockPos(x, y, z), tile);
                if ((x == 8 || x == 16) && z >= 5 && z <= 8) {
                    fill(m, x, x, 15, y - 1, z, z, x == 16 && z >= 6 && z <= 7 ? GREEN_GRATE : BRICK);
                }
            }
        }
        for (int x = 11; x <= 16; x++) { // the ridge
            m.put(new BlockPos(x, 18, 6), of(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB));
            m.put(new BlockPos(x, 18, 7), of(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB));
        }
        put(m, of(Blocks.TUFF_BRICK_SLAB), 9, 15, 8);
        put(m, chain(), 14, 16, 6);
        put(m, of(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true), 14, 15, 6);
        // The porch: a floor, one post still up, one fallen.
        for (int x = 9; x <= 16; x++) {
            for (int z = 1; z <= 3; z++) {
                if (scatter(x, 10, z, 9 - Math.abs(x - 14)) != 0) {
                    m.put(new BlockPos(x, 10, z), mix(x, 10, z, BRICK, POLISHED, of(Blocks.MOSSY_COBBLESTONE), POLISHED));
                }
            }
        }
        for (final int x : new int[]{13, 16}) {
            m.put(new BlockPos(x, 10, 2), BRICK);
            m.put(new BlockPos(x, 11, 2), CARVED);
            m.put(new BlockPos(x, 12, 2), POST);
        }
        put(m, BRICK, 10, 10, 2, 10, 11, 2, 9, 10, 1, 11, 10, 1);
        put(m, of(Blocks.TUFF_BRICK_SLAB), 10, 12, 2, 9, 11, 1);
        put(m, step(GREEN_STAIRS, Direction.EAST), 11, 11, 1);
        put(m, of(Blocks.MOSS_CARPET), 12, 11, 3);
        m.put(new BlockPos(12, 10, 3), MOSS);
    }

    /**
     * The cave-in: the ground gave way here, and the rubble makes a slope from the surface down to the gallery. The passage
     * behind it is that of the stair house.
     */
    static Built caveIn() {
        final Room r = new Room();
        final Plan low = (x, z) -> x > 0 && x < LAST_X && z >= 0 && z <= 3;
        final Plan shaft = (x, z) -> z >= 4 && z <= 8 && x >= 1 && x <= 15 && Math.min(x - 1, 15 - x) + 8 - z >= 1;
        final Plan inside = (x, z) -> low.at(x, z) || shaft.at(x, z);
        final Height slope = (x, z) -> z <= 3 ? 0 : Math.max(0, Math.min(10, x - 3));
        room(r.m, 17, 10, inside, (x, z) -> 0, (x, z) -> z <= 3 ? 6 : Math.max(6, Math.min(11, x + 3)),
                (u, y) -> y > 7 ? of(Blocks.TUFF) : stoneWall(4).at(u, y), TrialChamberStyle::stoneFloor,
                (x, z) -> scatter(x, 5, z, 3) == 0 ? of(Blocks.TUFF) : stoneFloor(x, z));
        for (int x = 1; x <= 15; x++) {
            for (int z = 4; z <= 8; z++) {
                if (!shaft.at(x, z)) {
                    continue;
                }
                final int h = slope.at(x, z);
                final boolean path = z == 5 || z == 6;
                final int top = path ? h : Math.max(0, h + (x > 4 && x < 13 ? scatter(x, 1, z, 3) - (z == 4 ? 0 : 1) : 0));
                for (int y = 1; y <= top; y++) {
                    r.m.put(new BlockPos(x, y, z), rubble(x, y, z, y == top));
                }
                if (path && h > 0 && h <= 10 && x <= 13) { // a way up without jumping: slabs of the fallen stair
                    r.m.put(new BlockPos(x, h, z), step(scatter(x, h, z, 3) == 0 ? Blocks.TUFF_STAIRS : BRICK_STAIRS, Direction.EAST));
                }
                for (int y = top + 1; y <= 10; y++) {
                    if (y > 5 || x > 3) {
                        final boolean roof = x + 3 < y && x < 8;
                        if (!roof) {
                            r.m.put(new BlockPos(x, y, z), AIR);
                        }
                    }
                }
                if (x >= 8) {
                    fill(r.m, x, x, 11, 14, z, z, AIR);
                    if (top < 10) {
                        r.m.put(new BlockPos(x, 10, z), AIR);
                    }
                }
            }
        }
        // The edge of the hole: what was the wall lies level with the ground, broken and overgrown.
        for (int x = 0; x <= LAST_X; x++) {
            for (int z = 3; z <= LAST_Z; z++) {
                final BlockPos edge = new BlockPos(x, 10, z);
                final BlockState now = r.m.get(edge);
                if (now != null && !now.isAir() && (z == 3 || z == LAST_Z || x <= 7 || x == LAST_X)) {
                    r.m.put(edge, switch (scatter(x, 10, z, 6)) {
                        case 0 -> MOSS;
                        case 1 -> of(Blocks.COARSE_DIRT);
                        case 2 -> of(Blocks.MOSSY_COBBLESTONE);
                        case 3 -> of(Blocks.COBBLESTONE);
                        default -> BRICK;
                    });
                }
                for (int y = 11; y <= 12; y++) {
                    if (z == 3 || z == LAST_Z || x <= 7 || x == LAST_X) {
                        r.m.remove(new BlockPos(x, y, z));
                    }
                }
            }
        }
        // What still stands: a corner of a wall with a window, half a gate, and stumps of columns.
        for (final int[] c : new int[][]{{8, 9, 5}, {9, 9, 4}, {10, 9, 4}, {11, 9, 2}, {12, 9, 1}, {7, 8, 3}, {7, 4, 1}, {9, 3, 2}, {12, 3, 1}, {15, 3, 2}, {15, 9, 5}, {14, 9, 1}}) {
            r.m.put(new BlockPos(c[0], 10, c[1]), BRICK);
            for (int y = 11; y < 11 + c[2]; y++) {
                r.m.put(new BlockPos(c[0], y, c[1]), y == 11 ? CARVED : y == 14 ? WARM : c[0] == 9 && c[1] == 9 ? GREEN_GRATE : BRICK);
            }
        }
        for (final int[] c : new int[][]{{10, 9, 15}, {11, 9, 13}, {7, 8, 14}, {7, 4, 12}, {14, 9, 12}, {8, 9, 16}}) {
            r.m.put(new BlockPos(c[0], c[2], c[1]), of(Blocks.TUFF_BRICK_SLAB));
        }
        put(r.m, WARM_STUD, 15, 15, 9);
        put(r.m, up(BRICK_STAIRS, Direction.SOUTH), 15, 15, 8);
        put(r.m, topSlab(Blocks.TUFF_BRICK_SLAB), 15, 15, 7);
        for (int x = 4; x <= 13; x++) { // the passage stays shut off from the slope, but for one break
            for (int y = 1; y <= 5; y++) {
                r.m.put(new BlockPos(x, y, 4), y == 5 ? BRICK : y == 4 ? WARM : panel(x, y));
            }
        }
        put(r.m, vine(Direction.NORTH), 9, 9, 5, 9, 8, 5, 12, 9, 5);
        put(r.m, LAMP, 6, 5, 9, 9, 8, 9);     // two lamps of the old wall still burn
        put(r.m, of(Blocks.LANTERN), 15, 13, 3, 12, 12, 3);
        put(r.m, of(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true), 15, 14, 8);
        put(r.m, of(Blocks.MOSS_CARPET), 9, 13, 3);
        put(r.m, LAMP, 3, 6, 2, 13, 6, 2, 8, 6, 2);
        put(r.m, WARM_PLATE, 5, 5, 3, 11, 5, 3);
        fill(r.m, 5, 5, 1, 4, 3, 3, BRICK);
        fill(r.m, 11, 11, 1, 4, 3, 3, BRICK);
        pot(r.m, r.bes, 15, 1, 0, 1, 1, 6);
        put(r.m, WEB, 1, 5, 0);
        return r.finish("way_in", 0);
    }

    private static BlockState rubble(int x, int y, int z, boolean top) {
        return switch (scatter(x, y, z, 6)) {
            case 0, 1 -> BRICK;
            case 2 -> top ? MOSS : of(Blocks.TUFF);
            case 3 -> of(Blocks.COBBLED_DEEPSLATE);
            case 4 -> of(Blocks.MOSSY_COBBLESTONE);
            default -> of(Blocks.TUFF);
        };
    }
}
