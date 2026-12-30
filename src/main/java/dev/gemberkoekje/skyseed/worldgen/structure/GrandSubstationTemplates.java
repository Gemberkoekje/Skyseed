package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The large <b>Substation</b>, for huge islands only: a round power hall under a glass dome, where power became something that
 * thinks. In the middle two points hold an empty place between them. A windmill on a mast still feeds the lamps and the crystals
 * in the cellar. The other mast fell through the wall into the dome, and one can climb it. Laid out round its anchor at (0, 0)
 * in the hall, with the floor at y = 0 and the door in the south.
 *
 * <p>Four parts come in three looks each: what stands on the dome, the empty place, the yard by the mast and the room in the
 * west. The rest is the core, always the same. {@link LookWriter} cuts them apart.
 *
 * <p>The windmill of Immersive Engineering can't be turned, so the building always stands as it is laid out here: see
 * {@code unturned} in its entry on the island.
 */
public final class GrandSubstationTemplates {
    private GrandSubstationTemplates() {}

    private static final String IE = "immersiveengineering:", AE = "ae2:", WINDMILL = "immersiveengineering:windmill";
    private static final Round HALL = new Round(-2, 2);
    private static final int HX = HALL.x(), HZ = HALL.z();
    /** How far from its middle the hall reaches inside its wall and outside it, and how wide the pit in its floor is. */
    private static final double IN = 7.4, OUT = 8.4, PIT = 2.4;
    /** Between these the gallery runs round the hall: its rail, and the planks behind that. */
    private static final double RAIL_IN = 4.4, RAIL = 5.2;
    /** The floor of the gallery, the floor of the cellar and the top of the wall. */
    private static final int GALLERY = 6, CELLAR = -6, PLATE = 11;
    /** The middle of the mast that still stands, and its platform. */
    private static final int MX = 9, MZ = -9, PLATFORM = 17;
    /** How many half steps the round stairs have, and over which part of the circle they go. */
    private static final int HALF_STEPS = 12;
    private static final double STAIRS_FROM = 64, STAIRS_OVER = 128;
    private static final Block GRATE = Blocks.WAXED_WEATHERED_COPPER_GRATE, PLATES = Blocks.WAXED_WEATHERED_CUT_COPPER;
    private static final Block DARK = Blocks.POLISHED_DEEPSLATE, DARK_STAIRS = Blocks.POLISHED_DEEPSLATE_STAIRS, DARK_SLAB = Blocks.POLISHED_DEEPSLATE_SLAB;

    /** On top of the dome: an antenna, a crystal that grew there, or the nest of something large. */
    private enum Crown { ANTENNA, CRYSTAL, NEST }

    /** The empty place in the middle: torn cables, a shrine that somebody made of it, or a tree. */
    private enum Socket { TORN, SHRINE, TREE }

    /** The yard by the mast: two transformers, one that burst, or reels of cable. */
    private enum Yard { TRANSFORMERS, BURST, REELS }

    /** The room in the west: batteries, bunks, or a laboratory. */
    private enum Room { BATTERIES, BUNKS, LAB }

    /** One substation: the parts that differ. Everything else is the same in all of them. */
    private record Look(Crown crown, Socket socket, Yard yard, Room room) {}

    public static void generateInto(Path base) throws IOException {
        final Map<LookWriter.Part, Map<String, Built>> looks = new HashMap<>();
        looks.put(new LookWriter.Part("crown", new BoundingBox(HX - 2, 18, HZ - 2, HX + 2, 24, HZ + 2), new BlockPos(HX - 3, 18, HZ), Direction.EAST),
                LookWriter.looks(Crown.values(), it -> substation(new Look(it, Socket.TORN, Yard.TRANSFORMERS, Room.BATTERIES))));
        looks.put(new LookWriter.Part("socket", new BoundingBox(HX - 2, 0, HZ - 2, HX + 1, 5, HZ + 2), new BlockPos(HX, 0, HZ + 3), Direction.NORTH),
                LookWriter.looks(Socket.values(), it -> substation(new Look(Crown.ANTENNA, it, Yard.TRANSFORMERS, Room.BATTERIES))));
        looks.put(new LookWriter.Part("yard", new BoundingBox(3, 0, -9, 5, 3, -6), new BlockPos(2, 0, -8), Direction.EAST),
                LookWriter.looks(Yard.values(), it -> substation(new Look(Crown.ANTENNA, Socket.TORN, it, Room.BATTERIES))));
        looks.put(new LookWriter.Part("room", new BoundingBox(-14, 0, HZ - 2, -12, 3, HZ + 2), new BlockPos(-11, 0, HZ), Direction.WEST),
                LookWriter.looks(Room.values(), it -> substation(new Look(Crown.ANTENNA, Socket.TORN, Yard.TRANSFORMERS, it))));
        LookWriter.write(base.resolve("substation"), "grand",
                substation(new Look(Crown.ANTENNA, Socket.TORN, Yard.TRANSFORMERS, Room.BATTERIES)), looks);
    }

    /** The whole substation, laid out round its anchor. */
    private static Built substation(Look look) {
        final MixedBuild b = new MixedBuild();
        hall(b);
        porch(b);
        dome(b);
        stairs(b);
        controlRoom(b);
        room(b, look.room());
        mast(b);
        windmill(b);
        fallenMast(b);
        cellar(b);
        crystals(b);
        points(b);
        lines(b);
        backing(b);
        crown(b, look.crown());
        socket(b, look.socket());
        ground(b);
        yard(b, look.yard());
        things(b);
        signs(b);
        linkFences(b.blocks);
        for (int y = 1; y <= 2; y++) { // the fence is tied to a leg of the mast
            b.put(b.blocks.get(new BlockPos(11, y, -12)).setValue(BlockStateProperties.SOUTH, true), 11, y, -12);
            b.put(b.blocks.get(new BlockPos(12, y, -11)).setValue(BlockStateProperties.WEST, true), 12, y, -11);
        }
        b.turns(Direction.Axis.Z, MX, PLATFORM + 2, MZ - 2, 5, -1, 0); // with anything in there the windmill stands still
        anchor(b.blocks, b.data, BlockPos.ZERO, "minecraft:polished_deepslate");
        return b.built();
    }

    // -------------------------------------------------------------------------------------------------------- helpers

    private static BlockState any(int x, int y, int z, Block... all) {
        return all[scatter(x, y, z, all.length)].defaultBlockState();
    }

    /** The dark stone of the foot and the cellar. */
    private static BlockState foot(int x, int y, int z) {
        return any(x, y, z, Blocks.DEEPSLATE_BRICKS, DARK, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE);
    }

    /** The pale stone of the walls. */
    private static BlockState pale(int x, int y, int z) {
        return any(x, y, z, Blocks.CALCITE, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ, Blocks.CALCITE, Blocks.CALCITE, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ,
                Blocks.CALCITE);
    }

    private static BlockState towards(Block block, Direction to) {
        return block.defaultBlockState().setValue(BlockStateProperties.FACING, to);
    }

    private static BlockState facing(Block block, Direction to) {
        return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, to);
    }

    private static BlockState leaves(Block leaves) {
        return leaves.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    private static void chest(MixedBuild b, int x, int y, int z, Direction to) {
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, to), x, y, z);
        b.data(x, y, z, lootChest("skyseed:chests/substation_scrap"));
    }

    private static void bed(MixedBuild b, int x, int y, int z, Direction to) {
        final BlockState bed = facing(Blocks.LIGHT_GRAY_BED, to);
        b.put(bed.setValue(BedBlock.PART, BedPart.HEAD), x, y, z);
        b.put(bed.setValue(BedBlock.PART, BedPart.FOOT), x - to.getStepX(), y, z - to.getStepZ());
    }

    /** Cables of AE2. All of them are the same block, which has inside what kind it is. */
    private static void cable(MixedBuild b, String kind, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            b.mod(AE + "cable_bus[light_level=0,waterlogged=false]", cells[i], cells[i + 1], cells[i + 2]);
            final CompoundTag cable = new CompoundTag();
            cable.putString("id", AE + kind);
            final CompoundTag bus = new CompoundTag();
            bus.putString("id", AE + "cable_bus");
            bus.put("cable", cable);
            b.data(cells[i], cells[i + 1], cells[i + 2], bus);
        }
    }

    /** The direction of a column, but counted on from north over east to south: from -160 up to 200. The stairs are round 0. */
    private static double eastward(int x, int z) {
        final double angle = HALL.angle(x, z);
        return angle > 200 ? angle - 360 : angle;
    }

    /** Which half step of the round stairs a column belongs to, counted from below, or -1. */
    private static int halfStep(int x, int z) {
        final double off = HALL.off(x, z);
        final double along = (STAIRS_FROM - eastward(x, z)) / STAIRS_OVER;
        return off <= RAIL || off > IN || along < 0 || along >= 1 ? -1 : (int) (along * HALF_STEPS);
    }

    /** Whether the gallery is here. It leaves room for a head over the upper half of the stairs. */
    private static boolean gallery(int x, int z) {
        final double off = HALL.off(x, z);
        final double angle = eastward(x, z);
        return off > RAIL_IN && off <= IN && halfStep(x, z) < 5 && !(off <= RAIL && angle > -64 && angle < 0);
    }

    // ------------------------------------------------------------------------------------------------------ the hall

    private static void hall(MixedBuild b) {
        for (final BlockPos p : HALL.columns(10)) {
            final int x = p.getX();
            final int z = p.getZ();
            final double off = HALL.off(p);
            if (off <= PIT) {
                continue; // open, down to the cellar
            }
            if (off <= IN) {
                if (halfStep(x, z) < 5 || halfStep(x, z) == HALF_STEPS - 1) { // a head has to fit over the stairs to the cellar
                    b.set(x, 0, z, off <= 3.3 || Math.abs(off - RAIL) < 0.5 ? DARK.defaultBlockState()
                            : any(x, 0, z, Blocks.POLISHED_DIORITE, Blocks.SMOOTH_STONE, Blocks.POLISHED_DIORITE, Blocks.DIORITE));
                }
            } else if (off <= OUT) {
                wall(b, p);
            } else if (off <= 9.45 && HALL.beside(p, 22.5, 45) < 0.75) {
                pier(b, x, z);
            } else if (off <= 9.3) {
                b.put(topSlab(DARK_SLAB), x, PLATE, z); // the cornice
            }
            if (gallery(x, z)) {
                b.set(x, GALLERY, z, off <= RAIL ? DARK.defaultBlockState()
                        : any(x, GALLERY, z, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD));
                if (off <= RAIL && scatter(x, GALLERY + 1, z, 7) > 0) {
                    b.put(Blocks.IRON_BARS, x, GALLERY + 1, z);
                }
            }
        }
        for (int i = 0; i < 8; i++) { // a post under the gallery before every pier
            final BlockPos post = HALL.at(22.5 + 45 * i, 4.9, 0);
            if (gallery(post.getX(), post.getZ()) && halfStep(post.getX(), post.getZ()) < 0) {
                b.put(Blocks.CHISELED_DEEPSLATE, post.getX(), 1, post.getZ());
                b.fill(post.getX(), post.getX(), 2, GALLERY - 1, post.getZ(), post.getZ(), Blocks.POLISHED_DEEPSLATE_WALL);
            }
        }
    }

    /** The wall: a dark foot, then pale stone with tall windows in eight directions. Some of the glass is gone. */
    private static void wall(MixedBuild b, BlockPos p) {
        final int x = p.getX();
        final int z = p.getZ();
        final double fromWindow = HALL.beside(p, 0, 45);
        final boolean corner = HALL.beside(p, 22.5, 45) < 0.8;
        for (int y = 0; y <= PLATE; y++) {
            final boolean window = fromWindow < 1.7 && (y >= 3 && y <= 5 || y >= 7 && y <= 9 || y == 10 && fromWindow < 0.8);
            if (y == GALLERY || y == PLATE) {
                b.put(DARK, x, y, z);
                if (corner) {
                    b.mod(AE + "chiseled_quartz_block", x, y, z);
                }
            } else if (!window) {
                b.set(x, y, z, y <= 2 ? foot(x, y, z) : pale(x, y, z));
            } else if (scatter(x, y, z, 9) > 0) {
                b.put(Blocks.LIGHT_BLUE_STAINED_GLASS, x, y, z);
            }
        }
    }

    /** One of the eight piers against the wall. */
    private static void pier(MixedBuild b, int x, int z) {
        b.set(x, 0, z, foot(x, 0, z));
        b.set(x, 1, z, foot(x, 1, z));
        b.mod(IE + "concrete_chiseled", x, 2, z);
        b.fill(x, x, 3, PLATE, z, z, Blocks.QUARTZ_PILLAR);
        b.put(DARK, x, GALLERY, z, x, PLATE, z);
        b.put(DARK_SLAB, x, PLATE + 1, z);
    }

    /** The front door, with a porch on two columns, and the way to the room in the west. */
    private static void porch(MixedBuild b) {
        b.clearBox(HX - 1, HX + 1, 1, 4, HZ + 8, HZ + 9);
        b.fill(HX - 1, HX + 1, 0, 0, HZ + 8, HZ + 9, DARK);
        b.put(stair(DARK_STAIRS, Direction.WEST, Half.TOP), HX - 1, 4, HZ + 8);
        b.put(stair(DARK_STAIRS, Direction.EAST, Half.TOP), HX + 1, 4, HZ + 8);
        for (final int x : new int[]{HX - 2, HX + 2}) {
            b.put(Blocks.CHISELED_DEEPSLATE, x, 0, HZ + 11, x, 1, HZ + 11);
            b.fill(x, x, 2, 5, HZ + 11, HZ + 11, Blocks.QUARTZ_PILLAR);
            b.put(Blocks.QUARTZ_BLOCK, x, 5, HZ + 9, x, 5, HZ + 10);
        }
        for (int x = HX - 3; x <= HX + 3; x++) {
            for (int z = HZ + 9; z <= HZ + 12; z++) {
                if (!b.has(x, 6, z)) {
                    b.put(Blocks.DEEPSLATE_TILE_SLAB, x, 6, z);
                }
            }
        }
        b.fill(HX - 2, HX + 2, 6, 6, HZ + 10, HZ + 11, Blocks.DEEPSLATE_TILES);
        b.put(Blocks.DEEPSLATE_TILE_SLAB, HX, 7, HZ + 10, HX - 1, 7, HZ + 11, HX, 7, HZ + 11, HX + 1, 7, HZ + 11);
        b.put(Blocks.QUARTZ_BLOCK, HX - 1, 5, HZ + 11, HX, 5, HZ + 11, HX + 1, 5, HZ + 11);
        b.put(hangingLantern(), HX, 4, HZ + 11);
        b.clearBox(HX - 9, HX - 8, 1, 3, HZ, HZ);
        b.put(DARK, HX - 8, 0, HZ, HX - 9, 0, HZ);
    }

    private static boolean inDome(int x, int y, int z) {
        return Math.hypot(HALL.off(x, z), y - 10.4) <= 8.3;
    }

    /** The dome: a skin of glass on ribs of copper, with here and there a pane missing. */
    private static void dome(MixedBuild b) {
        for (final BlockPos p : HALL.columns(9)) {
            final int x = p.getX();
            final int z = p.getZ();
            for (int y = PLATE + 1; y <= 19; y++) {
                final boolean inside = inDome(x + 1, y, z) && inDome(x - 1, y, z) && inDome(x, y, z + 1) && inDome(x, y, z - 1) && inDome(x, y + 1, z);
                if (!inDome(x, y, z) || inside) {
                    continue;
                }
                if (HALL.off(p) < 1.9) {
                    b.put(DARK, x, y, z);
                } else if (x == HX || z == HZ || y == 15 || y == PLATE + 1) {
                    b.put(Blocks.WAXED_OXIDIZED_CUT_COPPER, x, y, z);
                } else if (scatter(Math.floorDiv(x, 2), y / 2, Math.floorDiv(z, 2), 17) > 1) {
                    b.put(Blocks.LIGHT_BLUE_STAINED_GLASS, x, y, z);
                }
            }
        }
    }

    /** Two round stairs on top of each other along the east wall: up to the gallery, and down to the cellar. */
    private static void stairs(MixedBuild b) {
        for (final BlockPos p : HALL.columns(9)) {
            final int x = p.getX();
            final int z = p.getZ();
            final int half = halfStep(x, z);
            for (final int foot : new int[]{1, CELLAR + 1}) {
                final int y = foot + half / 2;
                if (half >= 0 && half % 2 == 1) {
                    b.put(DARK, x, y, z);
                } else if (half >= 0) {
                    b.put(DARK_SLAB, x, y, z);
                    if (half > 0) {
                        b.put(topSlab(DARK_SLAB), x, y - 1, z);
                    }
                }
            }
        }
        for (final BlockPos p : HALL.columns(9)) { // a rail along the hole in the floor
            final double angle = eastward(p.getX(), p.getZ());
            if (HALL.off(p) > 4.3 && HALL.off(p) <= RAIL && angle < 12 && angle > -56 && b.has(p.getX(), 0, p.getZ())) {
                b.put(Blocks.IRON_BARS, p.getX(), 1, p.getZ());
            }
        }
    }

    /** The control room: it hangs on the north wall at the height of the gallery, on two legs, with glass on three sides. */
    private static void controlRoom(MixedBuild b) {
        final int north = -11;
        final int south = -7;
        for (int x = HX - 3; x <= HX + 3; x++) {
            for (int z = north; z <= south; z++) {
                final boolean side = Math.abs(x - HX) == 3;
                if (z == north && side || HALL.off(x, z) <= OUT) {
                    continue;
                }
                b.put(side || z == north ? DARK : Blocks.SPRUCE_PLANKS, x, GALLERY, z);
                if (side || z == north) {
                    b.put(Blocks.POLISHED_DIORITE, x, 7, z);
                    b.put(Blocks.LIGHT_BLUE_STAINED_GLASS, x, 8, z, x, 9, z);
                }
                b.put(DARK, x, 10, z);
            }
        }
        for (int x = HX - 2; x <= HX + 2; x++) {
            b.put(stair(DARK_STAIRS, Direction.SOUTH, Half.TOP), x, GALLERY, north - 1);
            b.put(topSlab(DARK_SLAB), x, 10, north - 1);
            b.fill(x, x, PLATE, PLATE, north + 1, south, Blocks.DEEPSLATE_TILE_SLAB);
        }
        for (int z = north + 1; z <= south; z++) {
            for (final int x : new int[]{HX - 4, HX + 4}) {
                if (HALL.off(x, z) > OUT && !b.has(x, 10, z)) {
                    b.put(topSlab(DARK_SLAB), x, 10, z);
                }
            }
        }
        b.clearBox(HX - 1, HX + 1, 7, 9, south + 1, south + 1); // the way in from the gallery
        b.put(stair(DARK_STAIRS, Direction.WEST, Half.TOP), HX - 1, 9, south + 1);
        b.put(stair(DARK_STAIRS, Direction.EAST, Half.TOP), HX + 1, 9, south + 1);
        for (final int side : new int[]{-1, 1}) {
            final int x = HX + 2 * side;
            b.fill(x, x, 0, 1, north + 1, north + 1, DARK);
            b.fill(x, x, 2, 5, north + 1, north + 1, Blocks.QUARTZ_PILLAR);
            b.put(stair(DARK_STAIRS, side < 0 ? Direction.WEST : Direction.EAST, Half.TOP), x - side, 5, north + 1);
            b.put(stair(DARK_STAIRS, Direction.NORTH, Half.TOP), x, 5, north + 2);
        }
        // The desk under the window with its dials, and a chair pushed back.
        b.put(towards(Blocks.OBSERVER, Direction.SOUTH), HX - 1, 7, north + 1, HX + 1, 7, north + 1);
        b.put(Blocks.SMOOTH_STONE, HX, 7, north + 1);
        b.put(Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR), HX - 1, 8, north + 1);
        b.put(Blocks.COMPARATOR, HX, 8, north + 1);
        b.put(Blocks.DAYLIGHT_DETECTOR, HX + 1, 8, north + 1);
        b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM), HX, 7, -8);
        b.put(facing(Blocks.LECTERN, Direction.WEST), HX + 2, 7, -8);
        chest(b, HX - 2, 7, -9, Direction.EAST);
        b.put(Blocks.COBWEB, HX - 2, 9, north + 1);
        b.put(hangingLantern(), HX, 9, -9);
    }

    /** The low room in the west, under a roof that leans against the hall. */
    private static void room(MixedBuild b, Room room) {
        final int west = -15;
        final int east = -11;
        for (int x = west; x <= east; x++) {
            for (int z = HZ - 3; z <= HZ + 3; z++) {
                if (HALL.off(x, z) <= OUT) {
                    continue;
                }
                b.set(x, 0, z, any(x, 0, z, Blocks.SMOOTH_STONE, DARK, Blocks.SMOOTH_STONE));
                final boolean side = Math.abs(z - HZ) == 3;
                for (int y = 1; (x == west || side) && y <= 3 + (x - west + 1) / 2; y++) {
                    b.set(x, y, z, y == 1 ? foot(x, y, z) : x == west && side ? DARK.defaultBlockState() : pale(x, y, z));
                }
            }
        }
        for (int x = west - 1; x <= east + 1; x++) {
            for (int z = HZ - 4; z <= HZ + 4; z++) {
                final int y = 4 + Math.floorDiv(x - west, 2);
                if (HALL.off(x, z) > OUT && !b.has(x, 4 + (x - west) / 2, z)) {
                    final Block slab = scatter(x, y, z, 5) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB;
                    b.put(Math.floorMod(x - west, 2) == 1 ? topSlab(slab) : slab.defaultBlockState(), x, y, z);
                }
            }
        }
        b.put(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, west, 2, HZ - 1, west, 2, HZ, west, 2, HZ + 1, -13, 2, HZ - 3, -13, 3, HZ - 3, -13, 2, HZ + 3, -13, 3, HZ + 3);
        b.put(hangingLantern(), -13, 4, HZ);
        switch (room) {
            case BATTERIES -> batteries(b);
            case BUNKS -> bunks(b);
            case LAB -> laboratory(b);
        }
    }

    private static void batteries(MixedBuild b) {
        for (final int z : new int[]{HZ - 2, HZ + 2}) {
            b.mod(IE + "capacitor_hv", -14, 1, z, -13, 1, z);
            b.mod(IE + "capacitor_mv", -12, 1, z, -14, 2, z);
            b.mod(IE + "capacitor_lv", -12, 2, z);
            b.mod(IE + "connector_lv[facing=down,waterlogged=false]", -13, 2, z);
        }
        b.wire("COPPER_INS", new BlockPos(-13, 2, HZ - 2), new BlockPos(-13, 2, HZ + 2));
        b.put(Blocks.REDSTONE_LAMP, -14, 1, HZ);
        b.put(Blocks.REPEATER, -14, 2, HZ);
        b.put(Blocks.COBWEB, -14, 3, HZ + 2);
    }

    private static void bunks(MixedBuild b) {
        bed(b, -14, 1, HZ - 2, Direction.WEST);
        bed(b, -14, 1, HZ + 2, Direction.WEST);
        b.put(Blocks.SPRUCE_FENCE, -14, 1, HZ); // a table
        b.put(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, -14, 2, HZ);
        b.put(Blocks.FURNACE, -12, 1, HZ + 2);
        b.put(Blocks.POTTED_FERN, -12, 2, HZ + 2);
        b.put(Blocks.BARREL, -12, 1, HZ - 2);
        b.put(candles(Blocks.WHITE_CANDLE, 1), -12, 2, HZ - 2);
    }

    private static void laboratory(MixedBuild b) {
        b.fill(-14, -12, 1, 1, HZ - 2, HZ - 2, Blocks.SMOOTH_QUARTZ);
        b.mod(AE + "medium_quartz_bud[facing=up,waterlogged=false]", -14, 2, HZ - 2);
        b.mod(AE + "quartz_cluster[facing=up,waterlogged=false]", -13, 2, HZ - 2);
        b.put(Blocks.BREWING_STAND, -12, 2, HZ - 2);
        b.put(Blocks.BOOKSHELF, -14, 1, HZ + 2, -14, 2, HZ + 2);
        b.mod(AE + "charger[facing=north,spin=0]", -13, 1, HZ + 2);
        b.put(Blocks.CRAFTING_TABLE, -12, 1, HZ + 2);
    }

    // ------------------------------------------------------------------------------------------------------ the masts

    /** The mast that still stands: four legs, a ladder up the middle, a platform, and arms for the lines. */
    private static void mast(MixedBuild b) {
        final String scaffold = IE + "steel_scaffolding_standard";
        for (final int sx : new int[]{-1, 1}) {
            for (final int sz : new int[]{-1, 1}) {
                b.fill(MX + 2 * sx, MX + 2 * sx, 0, 1, MZ + 2 * sz, MZ + 2 * sz, DARK);
                b.fill(MX + 2 * sx, MX + 2 * sx, 2, 7, MZ + 2 * sz, MZ + 2 * sz, GRATE);
                b.fill(MX + sx, MX + sx, 7, PLATFORM - 1, MZ + sz, MZ + sz, GRATE);
            }
        }
        for (int i = -1; i <= 1; i++) {
            for (final int side : new int[]{-2, 2}) { // the ring on the legs, with a brace under it
                b.put(GRATE, MX + i, 7, MZ + side, MX + side, 7, MZ + i);
                b.mod(scaffold, MX + i, 4 + i, MZ + side, MX + side, 4 - i, MZ + i);
            }
            for (final int y : new int[]{11, 14}) {
                b.put(GRATE, MX + i, y, MZ - 1, MX + i, y, MZ + 1, MX - 1, y, MZ + i, MX + 1, y, MZ + i);
            }
        }
        for (final int y : new int[]{9, 12, 13, 15}) {
            b.mod(scaffold, MX - 1, y, MZ, MX + 1, y, MZ, MX, y, MZ - 1);
        }
        for (int i = 2; i <= 4; i++) {
            b.put(GRATE, MX - i, 14, MZ, MX + i, 14, MZ);
        }
        b.put(stair(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, Direction.EAST, Half.TOP), MX - 5, 14, MZ);
        b.fill(MX - 2, MX + 2, PLATFORM, PLATFORM, MZ - 1, MZ + 3, GRATE);
        b.fill(MX - 2, MX - 2, PLATFORM + 1, PLATFORM + 1, MZ + 1, MZ + 3, Blocks.IRON_BARS);
        b.fill(MX + 2, MX + 2, PLATFORM + 1, PLATFORM + 1, MZ + 1, MZ + 3, Blocks.IRON_BARS);
        b.fill(MX - 1, MX + 1, PLATFORM + 1, PLATFORM + 1, MZ + 3, MZ + 3, Blocks.IRON_BARS);
        b.fill(MX, MX, 0, PLATFORM, MZ, MZ, GRATE);
        b.fill(MX, MX, 1, PLATFORM, MZ + 1, MZ + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
    }

    /** The head of the mast, with a windmill that turns a dynamo. One side of it is open. */
    private static void windmill(MixedBuild b) {
        final int y = PLATFORM + 2;
        b.fill(MX - 1, MX + 1, y - 1, y + 1, MZ - 1, MZ, PLATES);
        b.fill(MX - 1, MX + 1, y + 2, y + 2, MZ - 1, MZ, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB);
        b.put(PLATES, MX, y + 2, MZ);
        b.put(towards(Blocks.LIGHTNING_ROD, Direction.UP), MX, y + 3, MZ);
        b.mod(WINDMILL + "[facing=north]", MX, y, MZ - 2);
        final CompoundTag sails = new CompoundTag();
        sails.putString("id", WINDMILL);
        sails.putInt("sails", 8);
        b.data(MX, y, MZ - 2, sails);
        b.mod(IE + "dynamo[facing=north]", MX, y, MZ - 1);
        b.mod(IE + "connector_hv[facing=north,waterlogged=false]", MX, y, MZ);
        b.mod(IE + "connector_lv[facing=down,waterlogged=false]", MX, y + 1, MZ - 1);
        b.put(topSlab(Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB), MX, y + 1, MZ);
        b.clear(MX - 1, y, MZ, MX - 1, y, MZ - 1, MX - 1, y + 1, MZ - 1); // where the lines go out
    }

    /** The other mast fell from the south-east over the wall into the dome. Its spine is a stair now. */
    private static void fallenMast(MixedBuild b) {
        for (final BlockPos p : BlockPos.betweenClosed(3, 8, HZ - 3, 7, 19, HZ + 3)) { // the hole it made
            final double wide = Math.abs(p.getZ() - HZ) + Math.max(0, PLATE - p.getY()) * 0.8 + Math.max(0, p.getY() - 13) * 0.8;
            if (wide + (scatter(p.getX(), p.getY(), p.getZ(), 5) - 2) * 0.4 < 3.2 && HALL.off(p) > 5) {
                b.clear(p.getX(), p.getY(), p.getZ());
            }
        }
        final Block steps = Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS;
        for (int i = 0; i <= 14; i++) {
            final int x = 14 - i;
            final int y = 1 + i;
            b.put(stair(steps, Direction.WEST, Half.BOTTOM), x, y, HZ);
            if (i > 0) {
                b.put(stair(steps, Direction.EAST, Half.TOP), x, y - 1, HZ);
            }
            b.put(GRATE, x, y, HZ - 1, x, y, HZ + 1);
            if (i % 3 == 1) {
                b.mod(IE + "steel_scaffolding_standard", x, y - 1, HZ - 1, x, y - 1, HZ + 1);
            }
            if (i % 5 == 4) {
                b.put(GRATE, x, y - 1, HZ - 1, x, y - 1, HZ + 1);
                b.fill(x, x, y - 2, y - 2, HZ - 1, HZ + 1, GRATE);
            }
        }
        b.fill(9, 9, 6, 6, HZ + 2, HZ + 4, GRATE); // its arm, bent
        b.fill(9, 9, 6, 6, HZ - 4, HZ - 2, GRATE);
        b.put(GRATE, 9, 5, HZ + 4, 9, 4, HZ + 4);
        b.put(towards(Blocks.LIGHTNING_ROD, Direction.WEST), -1, 15, HZ);
        b.fill(14, 14, 0, 0, HZ - 2, HZ + 2, DARK); // the foot it broke off from
        b.put(DARK, 14, 1, HZ - 2, 14, 1, HZ + 2);
        b.put(DARK_SLAB, 13, 1, HZ + 3);
        b.put(Blocks.CALCITE, 8, 1, HZ + 2, 7, 1, HZ + 3); // what came down with it
        b.put(Blocks.DIORITE, 8, 1, HZ - 1);
        b.put(Blocks.POLISHED_DIORITE_SLAB, 9, 1, HZ + 2, 8, 1, HZ + 3, 8, 1, HZ - 2);
    }

    // ------------------------------------------------------------------------------------- the cellar and the middle

    private static void cellar(MixedBuild b) {
        for (final BlockPos p : HALL.columns(9)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (HALL.off(p) > OUT) {
                continue;
            }
            if (HALL.off(p) > IN) {
                for (int y = CELLAR; y < 0; y++) {
                    b.set(x, y, z, HALL.beside(p, 22.5, 45) < 0.8 ? DARK.defaultBlockState() : foot(x, y, z));
                }
                continue;
            }
            b.set(x, CELLAR, z, any(x, CELLAR, z, Blocks.DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, DARK));
            for (int y = CELLAR + 1; y <= 0; y++) {
                if (!b.has(x, y, z)) {
                    b.put(Blocks.AIR, x, y, z);
                }
            }
        }
        for (int i = 0; i < 8; i++) { // posts under the floor
            final BlockPos post = HALL.at(22.5 + 45 * i, 4.6, 0);
            b.fill(post.getX(), post.getX(), CELLAR + 1, -1, post.getZ(), post.getZ(), Blocks.DEEPSLATE_BRICK_WALL);
            b.put(DARK, post.getX(), CELLAR + 1, post.getZ(), post.getX(), -1, post.getZ());
        }
        for (int x = -5; x <= -2; x++) { // the cells that hold the power
            b.mod(AE + (x == -4 ? "dense_energy_cell[fullness=2]" : "energy_cell[fullness=" + (x == -2 ? 4 : 1) + "]"), x, CELLAR + 1, -5);
            b.mod(AE + "energy_cell[fullness=" + (x == -3 ? 0 : 3) + "]", x, CELLAR + 2, -5);
        }
        chest(b, -6, CELLAR + 1, -3, Direction.SOUTH);
        b.put(Blocks.COBWEB, -7, -2, -3, HX + 3, -1, HZ + 6);
        b.put(hangingLantern(), HX, -1, HZ + 5, HX - 5, -1, HZ);
        b.put(Blocks.BARREL, HX + 2, CELLAR + 1, HZ + 6, HX + 1, CELLAR + 1, HZ + 7);
        b.put(Blocks.SCULK, 1, CELLAR, 6, 2, CELLAR, 5, 1, CELLAR, 5);
        b.put(Blocks.SCULK_VEIN.defaultBlockState().setValue(BlockStateProperties.DOWN, true), 0, CELLAR + 1, 6);
    }

    /** The garden of crystals in the west of the cellar. It grows as long as the windmill turns. */
    private static void crystals(MixedBuild b) {
        final int y = CELLAR + 1;
        b.mod(AE + "flawed_budding_quartz", -8, CELLAR, 1, -8, CELLAR, 3, -6, CELLAR, 6);
        b.mod(AE + "quartz_cluster[facing=up,waterlogged=false]", -8, y, 1, -6, y, 6);
        b.mod(AE + "small_quartz_bud[facing=up,waterlogged=false]", -8, y, 3); // this one grows while you watch
        b.mod(AE + "growth_accelerator[facing=up,powered=false]", -8, CELLAR, 2); // one, for the two crystals beside it; the wind feeds two at most
        b.mod(AE + "quartz_block", -9, y, 2, -9, y, 3, -9, y + 1, 3);
        b.mod(AE + "large_quartz_bud[facing=up,waterlogged=false]", -9, y + 1, 2, -9, y + 2, 3);
        b.mod(AE + "medium_quartz_bud[facing=east,waterlogged=false]", -8, y + 1, 3);
        b.mod(AE + "quartz_vibrant_glass", -7, CELLAR, 3, HX, CELLAR, HZ + 6, HX - 3, CELLAR, HZ - 6); // light in the floor
    }

    /** Worn signs under the switch in the control room, and on the wall behind the crystals in the cellar. */
    private static void signs(MixedBuild b) {
        b.sign(Blocks.BIRCH_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 2), 0, 7, -10, "light_switch", 3);
        b.sign(Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -9, -4, 1, "crystals", 4);
    }

    /** Stone behind what lies against the island in the cellar, so that nobody who takes a crystal or a cell along finds a cave or water there. */
    private static void backing(MixedBuild b) {
        for (final BlockPos p : List.copyOf(b.mods.keySet())) {
            for (final Direction way : Direction.values()) {
                final BlockPos behind = p.relative(way);
                if (p.getY() < 0 && !b.blocks.containsKey(behind) && !b.mods.containsKey(behind)) {
                    b.put(Blocks.DEEPSLATE_BRICKS, behind.getX(), behind.getY(), behind.getZ());
                }
            }
        }
    }

    /** The two points with the empty place between them: one stands in the cellar, one hangs from the dome. */
    private static void points(MixedBuild b) {
        for (final BlockPos p : HALL.columns(2)) {
            final int x = p.getX();
            final int z = p.getZ();
            final double off = HALL.off(p);
            if (off < PIT) {
                b.put(off < 1.5 ? Blocks.CHISELED_DEEPSLATE : DARK_SLAB, x, CELLAR + 1, z);
            }
            if (off < 1.5) {
                b.put(off < 1.1 ? DARK.defaultBlockState() : topSlab(DARK_SLAB), x, 13, z);
                b.put(DARK, x, 0, z);
                b.put(DARK_SLAB, x, 6, z);
            }
        }
        b.fill(HX, HX, CELLAR + 2, 0, HZ, HZ, Blocks.QUARTZ_PILLAR);
        b.fill(HX, HX, 6, 12, HZ, HZ, Blocks.QUARTZ_PILLAR);
        b.fill(HX, HX, 14, 17, HZ, HZ, Blocks.QUARTZ_PILLAR);
        b.put(Blocks.CHISELED_QUARTZ_BLOCK, HX, 6, HZ, HX, 9, HZ);
        for (final Direction to : Direction.Plane.HORIZONTAL) {
            final int x = HX + to.getStepX();
            final int z = HZ + to.getStepZ();
            b.put(stair(Blocks.DEEPSLATE_BRICK_STAIRS, to.getOpposite(), Half.BOTTOM), x, CELLAR + 2, z);
            b.put(stair(Blocks.DEEPSLATE_BRICK_STAIRS, to.getOpposite(), Half.TOP), x, -2, z);
            b.put(stair(DARK_STAIRS, to.getOpposite(), Half.TOP), x, 6, z);
            b.put(towards(Blocks.END_ROD, to), x, 9, z);
        }
        b.put(towards(Blocks.END_ROD, Direction.DOWN), HX, 5, HZ);
        for (final int side : new int[]{-1, 1}) {
            b.mod(AE + "fluix_block", HX - 1, 1, HZ + side, HX + 1, 1, HZ + side, HX - 1, 5, HZ + side, HX + 1, 5, HZ + side);
            b.put(Blocks.END_ROD, HX + side, 2, HZ + side);
            b.fill(HX, HX, 14, 17, HZ + side, HZ + side, chain());
        }
        b.put(Blocks.SPRUCE_PLANKS, HX, 0, HZ + 2, HX, 0, HZ - 2); // somebody laid planks over the pit
    }

    /**
     * The lines that still work: from the dynamo to AE2, which feeds the crystals, and to two lamps with a switch. The first
     * one hurts whoever touches it, so it hangs high; the others are insulated.
     *
     * <p>A dynamo gives its power to its sides in turn: below, above, north, south, west, east. The cells in the cellar take all
     * they can get and never fill up, so the line of the lamps has to come before theirs.
     *
     * <p>The switch is off. One that stands there with its wires already on it doesn't join its two sides by itself, even when it
     * is on; only somebody who throws it does that.
     */
    private static void lines(MixedBuild b) {
        final BlockPos dynamo = new BlockPos(MX, PLATFORM + 2, MZ);
        final BlockPos lampLine = new BlockPos(MX, PLATFORM + 3, MZ - 1);
        final BlockPos arm = new BlockPos(MX - 4, PLATFORM, MZ - 1);
        final BlockPos roof = new BlockPos(0, PLATE + 1, -6);
        final BlockPos yardLamp = new BlockPos(4, 8, -12);
        final BlockPos lever = new BlockPos(HX + 2, 8, -10);
        final BlockPos deskLamp = new BlockPos(HX - 1, 9, -8);
        b.mod(AE + "energy_acceptor", 0, PLATE, -6);
        b.mod(IE + "connector_hv[facing=down,waterlogged=false]", 0, PLATE + 1, -6);
        b.wire("STEEL", dynamo, roof);
        for (int y = PLATE; y >= CELLAR + 1; y--) {
            cable(b, "fluix_glass_cable", 0, y, -5);
        }
        cable(b, "fluix_glass_cable", -1, CELLAR + 1, -5);
        cable(b, "fluix_glass_cable", -4, -3, -5, -4, -2, -5, -4, -1, -5, -4, -1, -4, -5, -1, -4, -6, -1, -4, -6, -1, -3, -7, -1, -3, // from the cells
                -7, -1, -2, -8, -1, -2, -8, -1, -1, -8, -1, 0, -8, -1, 1, -8, -1, 2, -8, -2, 2, -8, -3, 2, -8, -4, 2, -8, -5, 2); // to the crystals

        b.put(DARK, 4, 0, -12);
        b.fill(4, 4, 1, 7, -12, -12, Blocks.POLISHED_DEEPSLATE_WALL);
        b.mod(IE + "electric_lantern[active=false,facing=down,waterlogged=false]", 4, 8, -12);
        b.mod(IE + "breaker_switch[active=false,facing=west]", lever.getX(), lever.getY(), lever.getZ());
        final CompoundTag wires = new CompoundTag();
        wires.putString("id", IE + "breaker_switch");
        wires.putInt("rotation", 0);
        wires.putInt("wires", 2);
        b.data(lever.getX(), lever.getY(), lever.getZ(), wires);
        b.mod(IE + "electric_lantern[active=false,facing=up,waterlogged=false]", deskLamp.getX(), deskLamp.getY(), deskLamp.getZ());
        b.put(GRATE, MX - 3, PLATFORM, MZ, MX - 4, PLATFORM, MZ);
        b.mod(IE + "connector_lv_relay[facing=south,waterlogged=false]", arm.getX(), arm.getY(), arm.getZ());
        b.wire("COPPER_INS", lampLine, arm);
        b.wire("COPPER_INS", arm, yardLamp);
        b.wire("COPPER_INS", yardLamp, lever);
        b.wire("COPPER_INS", lever, 1, deskLamp, 0);
        // What is left on the arms.
        b.mod(IE + "connector_hv_relay[facing=up,waterlogged=false]", MX - 4, 13, MZ, MX - 3, 13, MZ, MX + 4, 13, MZ);
        b.fill(MX + 4, MX + 4, 9, 12, MZ, MZ, chain());
    }

    // ---------------------------------------------------------------------------------------------------- the parts

    private static void crown(MixedBuild b, Crown crown) {
        b.fill(HX - 1, HX + 1, 19, 19, HZ - 1, HZ + 1, DARK);
        switch (crown) {
            case ANTENNA -> {
                b.put(Blocks.QUARTZ_PILLAR, HX, 20, HZ, HX, 22, HZ);
                b.mod(AE + "chiseled_quartz_block", HX, 21, HZ);
                b.put(towards(Blocks.LIGHTNING_ROD, Direction.UP), HX, 23, HZ, HX, 24, HZ);
                for (final Direction to : Direction.Plane.HORIZONTAL) {
                    final int x = HX + to.getStepX();
                    final int z = HZ + to.getStepZ();
                    b.put(stair(DARK_STAIRS, to.getOpposite(), Half.BOTTOM), x, 20, z);
                    if (to != Direction.EAST) { // that one broke off
                        b.put(towards(Blocks.END_ROD, to), x, 21, z);
                    }
                    b.put(towards(Blocks.LIGHTNING_ROD, to), x, 22, z);
                }
                b.put(towards(Blocks.LIGHTNING_ROD, Direction.WEST), HX - 2, 22, HZ);
            }
            case CRYSTAL -> {
                final int[][] columns = {{0, 0, 4}, {1, 0, 3}, {-1, 0, 2}, {0, 1, 2}, {0, -1, 3}, {1, -1, 1}, {-1, 1, 1}, {1, 1, 2}}; // x, z, how high
                for (final int[] column : columns) {
                    for (int y = 20; y < 20 + column[2]; y++) {
                        b.mod(AE + (scatter(column[0], y, column[1], 3) == 0 ? "damaged_budding_quartz" : "quartz_block"), HX + column[0], y, HZ + column[1]);
                    }
                }
                b.mod(AE + "quartz_cluster[facing=up,waterlogged=false]", HX, 24, HZ, HX + 1, 23, HZ, HX, 23, HZ - 1, HX + 1, 22, HZ + 1, HX - 1, 21, HZ + 1);
                b.mod(AE + "quartz_cluster[facing=west,waterlogged=false]", HX - 2, 21, HZ, HX - 1, 22, HZ);
                b.mod(AE + "quartz_cluster[facing=south,waterlogged=false]", HX, 21, HZ + 2);
            }
            case NEST -> {
                for (final BlockPos p : HALL.columns(2)) {
                    if (HALL.off(p) < 1.5) {
                        b.put(Blocks.HAY_BLOCK, p.getX(), 20, p.getZ());
                    } else if (HALL.off(p) < PIT) {
                        b.put(leaves(Blocks.DARK_OAK_LEAVES), p.getX(), 20, p.getZ());
                        b.put(scatter(p.getX(), 21, p.getZ(), 3) == 0 ? Blocks.MANGROVE_ROOTS.defaultBlockState() : leaves(Blocks.DARK_OAK_LEAVES),
                                p.getX(), 21, p.getZ());
                    }
                }
                b.put(Blocks.WHITE_CARPET, HX, 21, HZ);
                b.put(Blocks.TURTLE_EGG.defaultBlockState().setValue(BlockStateProperties.EGGS, 3), HX + 1, 21, HZ);
            }
        }
    }

    /** What is in the place where the controller of AE2 stood. That one is never here: it is a real step up. */
    private static void socket(MixedBuild b, Socket socket) {
        switch (socket) {
            case TORN -> {
                b.put(chain(), HX - 1, 5, HZ, HX - 1, 4, HZ, HX, 5, HZ + 1, HX + 1, 5, HZ, HX + 1, 4, HZ, HX + 1, 3, HZ);
                cable(b, "fluix_covered_cable", HX, 5, HZ - 1, HX, 4, HZ - 1);
                b.put(Blocks.REDSTONE_WIRE, HX + 1, 1, HZ, HX, 1, HZ - 1);
                b.put(Blocks.CRACKED_DEEPSLATE_BRICKS, HX - 1, 0, HZ);
            }
            case SHRINE -> {
                b.put(candles(Blocks.WHITE_CANDLE, 3), HX - 1, 1, HZ);
                b.put(candles(Blocks.WHITE_CANDLE, 4), HX, 1, HZ - 1);
                b.put(candles(Blocks.WHITE_CANDLE, 2), HX + 1, 1, HZ);
                b.put(Blocks.PURPLE_CARPET, HX, 1, HZ + 1, HX, 1, HZ + 2);
                b.put(Blocks.DECORATED_POT, HX, 1, HZ);
            }
            case TREE -> {
                b.put(Blocks.ROOTED_DIRT, HX, 0, HZ, HX - 1, 0, HZ);
                b.put(Blocks.MOSS_BLOCK, HX, 0, HZ - 1, HX + 1, 0, HZ, HX, 0, HZ + 1);
                b.fill(HX, HX, 1, 3, HZ, HZ, Blocks.OAK_LOG);
                for (final BlockPos p : BlockPos.betweenClosed(HX - 2, 3, HZ - 2, HX + 1, 5, HZ + 2)) { // the anchor is right beside the box
                    if (Math.hypot(HALL.off(p), (p.getY() - 4) * 1.3) < 2.1 && !b.has(p.getX(), p.getY(), p.getZ())) {
                        b.put(leaves(scatter(p.getX(), p.getY(), p.getZ(), 3) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES),
                                p.getX(), p.getY(), p.getZ());
                    }
                }
                b.put(Blocks.SHORT_GRASS, HX, 1, HZ - 1);
                b.put(Blocks.MOSS_CARPET, HX - 1, 1, HZ);
            }
        }
    }

    /** What is on the ground outside: the path, the gravel of the yard, and the fence round that. */
    private static void ground(MixedBuild b) {
        for (final BlockPos p : new Round(0, 0).columns(16)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (b.blocks.containsKey(p) || Math.hypot(x, z) > 16) {
                continue;
            }
            final boolean path = Math.abs(x - HX) <= 1 && z > HZ + 8 && z < 16;
            if (path || HALL.off(p) > OUT && HALL.off(p) < 10.2 && scatter(x, 0, z, 3) > 0) {
                b.set(x, 0, z, any(x, 0, z, Blocks.GRAVEL, Blocks.COBBLED_DEEPSLATE, Blocks.GRAVEL, Blocks.TUFF));
            } else if (x >= 2 && z <= -4) {
                b.set(x, 0, z, any(x, 0, z, Blocks.GRAVEL, Blocks.GRAVEL, Blocks.TUFF, Blocks.STONE));
            }
        }
        // It goes round the corner in steps, to stay on the plot. One leg of the mast is one of its posts.
        final int[][] fence = {{5, -14}, {6, -14}, {7, -14}, {8, -14}, {8, -13}, {9, -13}, {10, -13}, {10, -12}, {11, -12}, {12, -11}, {12, -10}, {13, -10},
                {13, -9}, {13, -8}, {14, -8}, {14, -7}, {14, -3}, {13, -3}, {8, -3}};
        for (final int[] at : fence) {
            b.put(Blocks.IRON_BARS, at[0], 1, at[1]);
            if (scatter(at[0], 2, at[1], 4) > 0) {
                b.put(Blocks.IRON_BARS, at[0], 2, at[1]);
            }
        }
        b.put(Blocks.POLISHED_DEEPSLATE_WALL, 9, 1, -3, 12, 1, -3); // the posts of the gate
        b.put(Blocks.LANTERN, 9, 2, -3);
    }

    private static void yard(MixedBuild b, Yard yard) {
        b.fill(3, 5, 0, 0, -9, -6, Blocks.SMOOTH_STONE);
        final String steel = IE + "sheetmetal_steel";
        final String coil = IE + "coil_hv";
        switch (yard) {
            case TRANSFORMERS -> {
                for (final int z : new int[]{-9, -7}) {
                    b.mod(steel, 4, 1, z, 4, 2, z);
                    b.mod(coil, 5, 1, z);
                    b.mod(IE + "radiator", 3, 1, z);
                    b.mod(IE + "connector_hv[facing=down,waterlogged=false]", 4, 3, z);
                    b.mod(IE + "connector_mv[facing=down,waterlogged=false]", 5, 2, z);
                }
            }
            case BURST -> {
                b.put(Blocks.BLACKSTONE, 3, 0, -8, 5, 0, -7, 4, 0, -7);
                b.put(Blocks.MAGMA_BLOCK, 4, 0, -8);
                b.put(Blocks.BASALT, 4, 1, -7, 3, 1, -7);
                b.mod(steel, 5, 1, -9, 5, 2, -9, 3, 1, -9);
                b.mod(coil, 3, 1, -7);
                b.mod(IE + "slab_sheetmetal_steel", 4, 1, -9, 5, 1, -6);
                b.put(Blocks.IRON_TRAPDOOR, 5, 1, -7);
                b.put(Blocks.BLACKSTONE_SLAB, 3, 1, -6);
            }
            case REELS -> {
                b.put(Blocks.SPRUCE_PLANKS, 3, 1, -9, 5, 1, -9, 3, 1, -6, 5, 1, -6);
                b.mod(coil, 4, 1, -9, 4, 1, -6);
                b.put(Blocks.SPRUCE_SLAB, 3, 2, -9, 5, 2, -9);
                b.mod(IE + "coil_lv", 4, 1, -7);
                b.put(Blocks.BARREL, 5, 1, -7);
            }
        }
    }

    /** What stands about in the hall and at the end of the gallery, where the mast came in. */
    private static void things(MixedBuild b) {
        b.put(Blocks.SMITHING_TABLE, -8, 1, -1);
        b.put(Blocks.CRAFTING_TABLE, -7, 1, -2);
        b.put(Blocks.BARREL, -8, 1, 6, -8, 2, 6, -7, 1, 7);
        b.put(Blocks.COBWEB, -8, 5, 5, -3, 9, -5);
        b.mod(AE + "charger[facing=east,spin=0]", -9, 1, 4);
        for (final BlockPos lamp : List.of(new BlockPos(HX - 5, 5, HZ + 2), new BlockPos(HX - 1, 5, HZ + 6), new BlockPos(HX - 3, 5, HZ - 5))) {
            b.put(hangingLantern(), lamp.getX(), lamp.getY(), lamp.getZ());
        }
        chest(b, 1, GALLERY + 1, HZ + 6, Direction.WEST);
        b.put(Blocks.LANTERN, 0, GALLERY + 1, HZ + 7);
        b.put(vine(Direction.EAST), HX - 9, 8, HZ + 1, HX - 9, 7, HZ + 1);
    }
}
