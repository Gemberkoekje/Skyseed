package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.built;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.finalState;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.set;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.Mat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The village shop: one 7×7 house for every {@link Trade}, dressed in any village's {@link Skin}. The vanilla trade posts
 * ({@link TradePostTemplates}) and the Biomes We've Gone villages ({@link BwgVillageTemplates}) share it.
 *
 * <p>A masonry foot, timber posts and plastered panels under a roof in a <em>different</em> wood; the front wall stands
 * back one block, which makes a porch with a lantern and the trade's goods. Three roofs (gable end to the street, eaves
 * to the street, hipped) keep a row of shops from reading as one long house.
 *
 * <p><b>Goods must never be another trade's work block</b> (barrel, composter, smithing table…): a villager would take the
 * wrong job from it. Each shop has exactly one, checked by the {@code rebuiltBuildingsHoldTogether} gametest.
 */
final class VillageShop {
    private VillageShop() {}

    /** The far wall, the middle column, and the course the roof starts on. */
    private static final int MAX = 6, MID = 3, EAVE = 4;

    /** {@code GABLE} turns its gable to the street, {@code CROSS} its eaves; {@code HIP} slopes on all four sides. */
    private enum Roof { GABLE, CROSS, HIP }

    /**
     * A village's materials. {@code panel} is the wall between the posts and {@code band} its top course; {@code board} is
     * the ceiling; {@code roof}/{@code ridge} are the roof's stairs and slab, best in another wood than the walls.
     */
    record Skin(Mat floor, Mat foot, Mat panel, Mat band, Mat post, Mat board, Mat roof, Mat ridge,
                Mat door, Mat glass, Mat chimney, Mat bookshelf, Mat lantern) {}

    /** Every villager profession but the toolsmith, who has the forge: its work block, roof, rug and whether it needs a flue. */
    private enum Trade {
        FARMER(Blocks.COMPOSTER.defaultBlockState(), Roof.GABLE, false, Blocks.GREEN_CARPET),
        LIBRARIAN(Blocks.LECTERN.defaultBlockState(), Roof.HIP, false, Blocks.RED_CARPET),
        FISHERMAN(Blocks.BARREL.defaultBlockState(), Roof.CROSS, false, Blocks.LIGHT_BLUE_CARPET),
        FLETCHER(Blocks.FLETCHING_TABLE.defaultBlockState(), Roof.CROSS, false, Blocks.BROWN_CARPET),
        BUTCHER(Blocks.SMOKER.defaultBlockState(), Roof.GABLE, true, Blocks.ORANGE_CARPET),
        SHEPHERD(Blocks.LOOM.defaultBlockState(), Roof.CROSS, false, Blocks.WHITE_CARPET),
        MASON(Blocks.STONECUTTER.defaultBlockState(), Roof.HIP, false, Blocks.LIGHT_GRAY_CARPET),
        CARTOGRAPHER(Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), Roof.GABLE, false, Blocks.CYAN_CARPET),
        ARMORER(Blocks.BLAST_FURNACE.defaultBlockState(), Roof.HIP, true, Blocks.GRAY_CARPET),
        CLERIC(Blocks.BREWING_STAND.defaultBlockState(), Roof.HIP, false, Blocks.PURPLE_CARPET),
        /** The default grindstone hangs on a wall and pops off without one, so this one stands on the floor. */
        WEAPONSMITH(Blocks.GRINDSTONE.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR),
                Roof.CROSS, true, Blocks.GRAY_CARPET),
        LEATHERWORKER(Blocks.CAULDRON.defaultBlockState(), Roof.GABLE, false, Blocks.BROWN_CARPET);

        private final BlockState workBlock;
        private final Roof roof;
        private final boolean flue;
        private final Block rug;

        Trade(BlockState workBlock, Roof roof, boolean flue, Block rug) {
            this.workBlock = workBlock;
            this.roof = roof;
            this.flue = flue;
            this.rug = rug;
        }
    }

    /** Write {@code shop_<trade>.nbt} for every trade in this skin. */
    static void generateInto(Path dir, Skin s) throws IOException {
        for (final Trade trade : Trade.values()) {
            writeIfAbsent(dir.resolve("shop_" + trade.name().toLowerCase(Locale.ROOT) + ".nbt"), shop(s, trade));
        }
    }

    private static Built shop(Skin s, Trade t) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        shell(m, mods, s);
        roof(m, mods, s, t.roof);
        // The flue rises from the work block in the back corner; other shops just have the stack on the roof.
        if (t.flue || t == Trade.FARMER || t == Trade.LEATHERWORKER) {
            for (int y = t.flue ? 2 : EAVE + 1; y <= EAVE + 4; y++) {
                set(m, mods, new BlockPos(MAX - 1, y, MAX - 1), s.chimney());
            }
        }

        // Inside: the bed and the work block keep the corners they always had, each with a free cell beside it.
        m.put(new BlockPos(1, 1, 4), Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.PART, BedPart.FOOT).setValue(BedBlock.FACING, Direction.SOUTH));
        m.put(new BlockPos(1, 1, 5), Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.PART, BedPart.HEAD).setValue(BedBlock.FACING, Direction.SOUTH));
        m.put(new BlockPos(MAX - 1, 1, MAX - 1), t.workBlock);
        fill(m, 2, 4, 1, 1, 3, 4, t.rug.defaultBlockState());
        set(m, mods, new BlockPos(MID, 3, MID), s.lantern().analog().setValue(LanternBlock.HANGING, true), s.lantern().id());
        set(m, mods, new BlockPos(MID, EAVE + 1, MID), s.lantern()); // in the closed loft, so no monster appears there
        set(m, mods, new BlockPos(1, 1, 2), stair(s.roof().block(), Direction.WEST, Half.TOP), s.roof().id()); // the counter
        goods(m, mods, s, t);
        linkFences(m);

        // Lot connector in the porch floor (faces the street once the jigsaw rotates the piece into place).
        final BlockPos street = new BlockPos(MID, 0, 0);
        m.put(street, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.NORTH_UP));
        bes.put(street, jig("skyseed:lot_door", "skyseed:lot", "minecraft:empty", finalState(s.floor())));
        return built(m, bes, mods);
    }

    /** Floor, timber-framed walls, windows, the set-back front with its door and porch, and the ceiling. */
    private static void shell(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Skin s) {
        for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= MAX; z++) {
                set(m, mods, new BlockPos(x, 0, z), s.floor());
                if (z == 0 || (x != 0 && x != MAX && z != 1 && z != MAX)) {
                    continue; // the porch, or the room
                }
                set(m, mods, new BlockPos(x, 1, z), s.foot());
                set(m, mods, new BlockPos(x, 2, z), s.panel());
                set(m, mods, new BlockPos(x, 3, z), s.band());
            }
        }
        for (final int x : new int[]{0, MAX}) {
            for (int y = 1; y <= 3; y++) {
                for (final int z : new int[]{0, 1, MAX}) {
                    beam(m, mods, s, x, y, z, Direction.Axis.Y);
                }
            }
            beam(m, mods, s, x, 2, 4, Direction.Axis.Y);
            beam(m, mods, s, x, 3, 4, Direction.Axis.Y);
            set(m, mods, new BlockPos(x, 2, 2), s.glass());
            set(m, mods, new BlockPos(x, 2, 3), s.glass());
        }
        beam(m, mods, s, MID, 2, MAX, Direction.Axis.Y);
        beam(m, mods, s, MID, 3, MAX, Direction.Axis.Y);
        set(m, mods, new BlockPos(2, 2, MAX), s.glass());
        set(m, mods, new BlockPos(4, 2, MAX), s.glass());

        // The front: a door between two posts under a lintel, and a window either side.
        for (int y = 1; y <= 3; y++) {
            beam(m, mods, s, 2, y, 1, Direction.Axis.Y);
            beam(m, mods, s, 4, y, 1, Direction.Axis.Y);
        }
        beam(m, mods, s, MID, 3, 1, Direction.Axis.X);
        set(m, mods, new BlockPos(1, 2, 1), s.glass());
        set(m, mods, new BlockPos(5, 2, 1), s.glass());
        // FACING=SOUTH sits the closed door flush with the front of its wall; FACING=NORTH recessed it inward (#72).
        final BlockState door = s.door().analog().setValue(DoorBlock.FACING, Direction.SOUTH);
        set(m, mods, new BlockPos(MID, 1, 1), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), s.door().id());
        set(m, mods, new BlockPos(MID, 2, 1), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), s.door().id());

        for (int x = 1; x < MAX; x++) {
            for (int z = 1; z < MAX; z++) {
                set(m, mods, new BlockPos(x, EAVE, z), s.board());
            }
            beam(m, mods, s, x, EAVE, 0, Direction.Axis.X);
            beam(m, mods, s, x, EAVE, MAX, Direction.Axis.X);
        }
        set(m, mods, new BlockPos(MID, 3, 0), s.lantern().analog().setValue(LanternBlock.HANGING, true), s.lantern().id());
    }

    private static void roof(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Skin s, Roof roof) {
        if (roof == Roof.HIP) {
            for (int i = 0; i < MID; i++) {
                final Map<BlockPos, BlockState> course = new HashMap<>();
                hipRoofCourse(course, s.roof().block(), i, MAX - i, EAVE + i, Half.BOTTOM);
                course.forEach((p, state) -> set(m, mods, p, state, s.roof().id()));
            }
            set(m, mods, new BlockPos(MID, EAVE + 2, MID), s.board());
            set(m, mods, new BlockPos(MID, EAVE + 3, MID), s.ridge());
            return;
        }
        // A gable: "across" runs over the ridge, "along" with it. The end wall over the front stays back with the wall.
        final boolean cross = roof == Roof.CROSS;
        for (int across = 0; across <= MAX; across++) {
            final int rise = MID - Math.abs(across - MID);
            final Direction uphill = cross ? (across < MID ? Direction.SOUTH : Direction.NORTH)
                    : (across < MID ? Direction.EAST : Direction.WEST);
            for (int along = 0; along <= MAX; along++) {
                final BlockPos p = cross ? new BlockPos(along, EAVE + rise, across) : new BlockPos(across, EAVE + rise, along);
                if (across == MID) {
                    set(m, mods, p, s.ridge());
                } else {
                    set(m, mods, p, stair(s.roof().block(), uphill, Half.BOTTOM), s.roof().id());
                }
            }
            for (final int end : cross ? new int[]{0, MAX} : new int[]{1, MAX}) {
                for (int y = EAVE + 1; y < EAVE + rise; y++) {
                    final BlockPos p = cross ? new BlockPos(end, y, across) : new BlockPos(across, y, end);
                    if (across != MID) {
                        set(m, mods, p, s.panel());
                    } else if (!cross && end == 1 && y == EAVE + 1) {
                        set(m, mods, p, s.glass()); // a little loft window over the porch
                    } else {
                        beam(m, mods, s, p.getX(), y, p.getZ(), Direction.Axis.Y);
                    }
                }
            }
        }
        if (cross) {
            for (int z = 1; z < MAX; z++) {
                beam(m, mods, s, 0, EAVE, z, Direction.Axis.Z);
                beam(m, mods, s, MAX, EAVE, z, Direction.Axis.Z);
            }
        }
    }

    /** What the trade sells: against the right-hand wall, on the counter, and out on the porch either side of the door. */
    private static void goods(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Skin s, Trade t) {
        final BlockPos shelf = new BlockPos(MAX - 1, 1, 2), stock = new BlockPos(MAX - 1, 1, 3);
        final BlockPos counter = new BlockPos(1, 2, 2);
        final BlockPos left = new BlockPos(1, 1, 0), right = new BlockPos(MAX - 1, 1, 0);
        switch (t) {
            case FARMER -> {
                put(m, shelf, Blocks.PUMPKIN);
                put(m, stock, Blocks.HAY_BLOCK);
                put(m, counter, Blocks.POTTED_DANDELION);
                put(m, left, Blocks.PUMPKIN);
                m.put(right, along(Blocks.HAY_BLOCK, Direction.Axis.X));
            }
            case LIBRARIAN -> {
                set(m, mods, shelf, s.bookshelf());
                set(m, mods, stock, s.bookshelf());
                m.put(shelf.above(), candles(Blocks.CANDLE, 2));
                put(m, counter, Blocks.POTTED_FERN);
                bench(m, mods, s, left);
                put(m, right, Blocks.POTTED_AZURE_BLUET);
            }
            case FISHERMAN -> {
                put(m, shelf, Blocks.DRIED_KELP_BLOCK);
                put(m, stock, Blocks.DRIED_KELP_BLOCK);
                m.put(counter, candles(Blocks.CANDLE, 1));
                bench(m, mods, s, left);
                put(m, right, Blocks.DRIED_KELP_BLOCK);
            }
            case FLETCHER -> {
                set(m, mods, shelf, onSide(s.post()), s.post().id());
                put(m, stock, Blocks.HAY_BLOCK);
                put(m, stock.above(), Blocks.TARGET);
                m.put(left, along(Blocks.HAY_BLOCK, Direction.Axis.Z));
                put(m, left.above(), Blocks.TARGET);
                set(m, mods, right, onSide(s.post()), s.post().id());
            }
            case BUTCHER -> {
                put(m, shelf, Blocks.BONE_BLOCK);
                put(m, stock, Blocks.HAY_BLOCK);
                m.put(counter, candles(Blocks.CANDLE, 1));
                bench(m, mods, s, left);
                m.put(right, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false)); // the grill
            }
            case SHEPHERD -> {
                put(m, shelf, Blocks.LIGHT_GRAY_WOOL);
                put(m, stock, Blocks.WHITE_WOOL);
                put(m, stock.above(), Blocks.BROWN_WOOL);
                put(m, counter, Blocks.POTTED_OXEYE_DAISY);
                put(m, left, Blocks.WHITE_WOOL);
                m.put(right, along(Blocks.HAY_BLOCK, Direction.Axis.X));
            }
            case MASON -> {
                put(m, shelf, Blocks.POLISHED_GRANITE);
                put(m, stock, Blocks.STONE_BRICKS);
                put(m, stock.above(), Blocks.CHISELED_STONE_BRICKS);
                m.put(counter, candles(Blocks.CANDLE, 1));
                put(m, left, Blocks.POLISHED_ANDESITE);
                put(m, right, Blocks.BRICKS);
            }
            case CARTOGRAPHER -> {
                set(m, mods, shelf, s.bookshelf());
                set(m, mods, stock, s.bookshelf());
                put(m, stock.above(), Blocks.POTTED_CACTUS); // brought back from somewhere
                m.put(counter, candles(Blocks.CANDLE, 3));
                bench(m, mods, s, left);
                put(m, right, Blocks.POTTED_BAMBOO);
            }
            case ARMORER -> {
                put(m, shelf, Blocks.SMOOTH_STONE);
                m.put(stock, Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
                m.put(new BlockPos(MAX - 2, 1, MAX - 1), Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH));
                m.put(counter, candles(Blocks.CANDLE, 2));
                put(m, left, Blocks.SMOOTH_STONE_SLAB);
                bench(m, mods, s, right);
            }
            case CLERIC -> {
                set(m, mods, shelf, s.bookshelf());
                set(m, mods, stock, s.bookshelf());
                m.put(shelf.above(), candles(Blocks.PURPLE_CANDLE, 3));
                put(m, counter, Blocks.POTTED_ALLIUM);
                put(m, left, Blocks.POTTED_CRIMSON_FUNGUS);
                bench(m, mods, s, right);
            }
            case WEAPONSMITH -> {
                put(m, shelf, Blocks.SMOOTH_STONE);
                put(m, stock, Blocks.POLISHED_BASALT);
                m.put(counter, candles(Blocks.CANDLE, 1));
                put(m, left, Blocks.HAY_BLOCK); // a straw man to swing at
                m.put(left.above(), Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, Direction.NORTH));
                bench(m, mods, s, right);
            }
            case LEATHERWORKER -> {
                put(m, shelf, Blocks.HAY_BLOCK);
                put(m, stock, Blocks.BROWN_WOOL);
                put(m, counter, Blocks.POTTED_DEAD_BUSH);
                for (final BlockPos rack : new BlockPos[]{left, right}) { // hides drying on their racks
                    put(m, rack, Blocks.SPRUCE_FENCE);
                    put(m, rack.above(), rack == left ? Blocks.BROWN_CARPET : Blocks.LIGHT_GRAY_CARPET);
                }
            }
        }
    }

    private static void put(Map<BlockPos, BlockState> m, BlockPos p, Block block) {
        m.put(p, block.defaultBlockState());
    }

    /** A seat with its back to the shop. */
    private static void bench(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Skin s, BlockPos p) {
        set(m, mods, p, s.roof().block().defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH), s.roof().id());
    }

    private static BlockState candles(Block candle, int count) {
        return candle.defaultBlockState().setValue(BlockStateProperties.CANDLES, count).setValue(BlockStateProperties.LIT, true);
    }

    /** A post lying down, or the plain block when the skin's posts have no grain (cut sandstone). */
    private static BlockState onSide(Mat post) {
        return grain(post.analog(), Direction.Axis.Z);
    }

    private static void beam(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Skin s, int x, int y, int z, Direction.Axis axis) {
        set(m, mods, new BlockPos(x, y, z), grain(s.post().analog(), axis), s.post().id());
    }

    private static BlockState grain(BlockState state, Direction.Axis axis) {
        return state.hasProperty(BlockStateProperties.AXIS) ? state.setValue(BlockStateProperties.AXIS, axis) : state;
    }
}
