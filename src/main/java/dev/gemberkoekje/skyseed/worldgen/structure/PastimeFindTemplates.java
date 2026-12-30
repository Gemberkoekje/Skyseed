package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.barrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.loot;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.of;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.onGround;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.candles;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shutter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;

/**
 * The finds of what somebody was doing for fun: a picnic, looking at the stars, a board game, music, and a job that isn't
 * finished (SURPRISEPLAN, batch 3). Laid out as in {@link FindTemplates}.
 */
final class PastimeFindTemplates {
    /** The first notes of "Frère Jacques": C, D, E, C. The game counts from F sharp. */
    private static final int[] TUNE = {6, 8, 10, 6};

    private PastimeFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        onGround(dir.resolve("picnic/blanket.nbt"), picnicOnABlanket(2));
        onGround(dir.resolve("picnic/blanket_crumbs.nbt"), picnicOnABlanket(5));
        onGround(dir.resolve("picnic/table.nbt"), picnicAtATable(2));
        onGround(dir.resolve("picnic/table_whole_cake.nbt"), picnicAtATable(0));
        onGround(dir.resolve("stargazer/plough.nbt"), stargazer(true));
        onGround(dir.resolve("stargazer/map_table.nbt"), stargazer(false));
        onGround(dir.resolve("board_game/just_begun.nbt"), boardGame("P C", " C ", "  P"));
        onGround(dir.resolve("board_game/one_move_to_win.nbt"), boardGame("CCP", " C ", "PP "));
        onGround(dir.resolve("board_game/won.nbt"), boardGame("CPC", " CP", "P C"));
        onGround(dir.resolve("music_corner/banjo.nbt"), musicCorner(Blocks.HAY_BLOCK, NoteBlockInstrument.BANJO));
        onGround(dir.resolve("music_corner/guitar.nbt"), musicCorner(Blocks.WHITE_WOOL, NoteBlockInstrument.GUITAR));
        onGround(dir.resolve("music_corner/chimes.nbt"), musicCorner(Blocks.PACKED_ICE, NoteBlockInstrument.CHIME));
        for (final String job : new String[]{"cart", "boat", "kennel"}) {
            onGround(dir.resolve("workbench/" + job + ".nbt"), workbench(job));
        }
    }

    /** A blanket in squares with a cake and a basket, under a parasol. Of the cake {@code eaten} slices of seven are gone. */
    private static Built picnicOnABlanket(int eaten) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                put(m, square(x, z), x, 0, z);
            }
        }
        for (int x = -2; x <= 0; x++) {
            for (int z = -2; z <= 0; z++) {
                put(m, of(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HALF, Half.TOP), x, 2, z);
                put(m, square(x, z), x, 3, z);
            }
        }
        put(m, of(Blocks.OAK_FENCE), -1, 0, -1, -1, 1, -1, -1, 2, -1);
        put(m, cake(eaten), 0, 0, 0); // it can't stand on a carpet
        put(m, standingBarrel().setValue(BlockStateProperties.OPEN, true), 1, 0, -1);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.EAST), 2, 0, -1); // the lid of the basket
        put(m, of(Blocks.POTTED_POPPY), -2, 0, 1);
        put(m, of(Blocks.OAK_SLAB), 2, 0, 1, -1, 0, 2);
        return new Built(m, Map.of(new BlockPos(1, 0, -1), loot("minecraft:barrel", "picnic")));
    }

    private static Built picnicAtATable(int eaten) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -1; x <= 1; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, 0, 0);
            put(m, of(Blocks.OAK_SLAB), x, 0, -2, x, 0, 2);
        }
        put(m, of(Blocks.POTTED_POPPY), -1, 1, 0);
        put(m, cake(eaten), 0, 1, 0);
        put(m, candles(Blocks.CANDLE, 3), 1, 1, 0);
        put(m, standingBarrel(), 2, 0, 0);
        put(m, of(Blocks.RED_CARPET), 2, 1, 0);
        return new Built(m, Map.of(new BlockPos(2, 0, 0), loot("minecraft:barrel", "picnic")));
    }

    private static BlockState square(int x, int z) {
        return of((x + z) % 2 == 0 ? Blocks.WHITE_CARPET : Blocks.RED_CARPET);
    }

    private static BlockState cake(int eaten) {
        return of(Blocks.CAKE).setValue(BlockStateProperties.BITES, eaten);
    }

    /**
     * A copper telescope with a chair at its low end. Beside it either a blue cloth with the seven stars of the Plough in
     * candles, or a blanket and a table for maps. It has no lightning rod for an eyepiece, although that looks good: with
     * nothing above it, it would attract lightning from 128 blocks around.
     */
    private static Built stargazer(boolean plough) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Block tube = Blocks.WAXED_CUT_COPPER_STAIRS;
        final Block ring = Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS;
        put(m, stair(tube, Direction.WEST, Half.BOTTOM), 1, 1, -1, 0, 2, -1);
        put(m, stair(tube, Direction.EAST, Half.TOP), -1, 2, -1, -2, 3, -1);
        put(m, stair(ring, Direction.EAST, Half.TOP), 0, 1, -1);
        put(m, stair(ring, Direction.WEST, Half.BOTTOM), -1, 3, -1);
        put(m, of(Blocks.COBBLESTONE_WALL), 0, 0, -1);
        put(m, of(Blocks.OAK_FENCE), -1, 0, -1, -1, 1, -1);
        put(m, stair(Blocks.OAK_STAIRS, Direction.EAST, Half.BOTTOM), 2, 0, -1);
        put(m, barrel(Direction.SOUTH), -2, 0, -1);
        if (plough) {
            for (int x = -2; x <= 2; x++) {
                put(m, of(Blocks.BLUE_WOOL), x, -1, 0, x, -1, 1, x, -1, 2);
            }
            put(m, candles(Blocks.CANDLE, 1), -2, 0, 2, -1, 0, 1, 0, 0, 1, 1, 0, 0, 2, 0, 0, 2, 0, 2, 1, 0, 2);
        } else {
            put(m, of(Blocks.WHITE_CARPET), -2, 0, 1);
            put(m, of(Blocks.BLUE_CARPET), -1, 0, 1, 0, 0, 1);
            put(m, of(Blocks.CARTOGRAPHY_TABLE), 2, 0, 1);
            put(m, candles(Blocks.CANDLE, 3), 2, 1, 1);
        }
        return new Built(m, Map.of(new BlockPos(-2, 0, -1), loot("minecraft:barrel", "stargazer")));
    }

    /** Noughts and crosses for two, on a table: {@code C} is four candles, {@code P} a pot. The last row is the one in front. */
    private static Built boardGame(String... rows) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                put(m, topSlab((x + z) % 2 == 0 ? Blocks.BIRCH_SLAB : Blocks.DARK_OAK_SLAB), x, 0, z);
                switch (rows[z + 1].charAt(x + 1)) {
                    case 'C' -> put(m, candles(Blocks.WHITE_CANDLE, 4), x, 1, z);
                    case 'P' -> put(m, of(Blocks.FLOWER_POT), x, 1, z);
                    default -> { } // still free
                }
            }
        }
        put(m, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM), -2, 0, 0);
        put(m, stair(Blocks.OAK_STAIRS, Direction.EAST, Half.BOTTOM), 2, 0, 0);
        put(m, standingBarrel(), 2, 0, -1);
        put(m, of(Blocks.LANTERN), 2, 1, -1);
        return new Built(m, Map.of(new BlockPos(2, 0, -1), loot("minecraft:barrel", "board_game")));
    }

    /**
     * Four note blocks with a pressure plate in front of each, so that whoever walks along them plays a tune, and a jukebox
     * between curtains. What is under a note block decides how it sounds, but the block only looks at that when a neighbour
     * changes. So both are in the file, and every instrument has a file of its own.
     */
    private static Built musicCorner(Block below, NoteBlockInstrument instrument) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int n = 0; n < TUNE.length; n++) {
            put(m, of(below), n - 2, -1, 0);
            put(m, of(Blocks.NOTE_BLOCK).setValue(BlockStateProperties.NOTEBLOCK_INSTRUMENT, instrument)
                    .setValue(BlockStateProperties.NOTE, TUNE[n]), n - 2, 0, 0);
            put(m, of(Blocks.OAK_PLANKS), n - 2, -1, 1);
            put(m, of(Blocks.OAK_PRESSURE_PLATE), n - 2, 0, 1);
        }
        for (int x = -1; x <= 2; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, 0, -2);
            put(m, of(Blocks.OAK_SLAB), x, 3, -2);
        }
        put(m, of(Blocks.RED_WOOL), -1, 1, -2, -1, 2, -2, 2, 1, -2, 2, 2, -2);
        put(m, of(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                .setValue(BlockStateProperties.HALF, Half.TOP), 0, 2, -2, 1, 2, -2);
        put(m, of(Blocks.JUKEBOX), 0, 1, -2);
        put(m, of(Blocks.LANTERN), 1, 1, -2);
        put(m, standingBarrel(), -2, 0, -2);
        put(m, of(Blocks.POTTED_DANDELION), -2, 1, -2);
        put(m, stair(Blocks.OAK_STAIRS, Direction.EAST, Half.BOTTOM), 2, 0, 1);
        return new Built(m, Map.of(new BlockPos(-2, 0, -2), loot("minecraft:barrel", "music_corner")));
    }

    /** A workbench under a lean-to, a saw with a log in front of it, and a cart, a boat or a kennel that isn't finished. */
    private static Built workbench(String job) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.CRAFTING_TABLE), 2, 0, -1);
        put(m, of(Blocks.LANTERN), 2, 1, -1);
        put(m, of(Blocks.STONECUTTER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 2, 0, 1);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), 1, 0, 1);
        put(m, barrel(Direction.SOUTH), 1, 0, -1);
        put(m, of(Blocks.OAK_FENCE), 1, 0, -2, 1, 1, -2, 2, 0, -2, 2, 1, -2);
        put(m, of(Blocks.OAK_SLAB), 1, 2, -2, 2, 2, -2);
        put(m, topSlab(Blocks.OAK_SLAB), 1, 2, -1, 2, 2, -1);
        put(m, of(Blocks.COARSE_DIRT), 1, -1, 0, 1, -1, 1, 2, -1, 1, 1, -1, 2);
        switch (job) {
            case "cart" -> { // like the lost cart, but a board and a wheel are missing
                put(m, topSlab(Blocks.OAK_SLAB), -2, 0, -1, 0, 0, -1, -2, 0, 0, -1, 0, 0, 0, 0, 0);
                put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), -2, 0, 1);
                put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.NORTH), -2, 0, -2, 0, 0, -2);
                put(m, of(Blocks.OAK_TRAPDOOR), -1, 0, 2);
                put(m, of(Blocks.OAK_SLAB), 2, 0, 0);
            }
            case "boat" -> {
                put(m, of(Blocks.OAK_SLAB), -1, 0, -1, -1, 0, 0);
                put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM), -1, 0, -2);
                put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), -1, 0, 1);
                put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.WEST), -2, 0, -1, -2, 0, 0);
                put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.EAST), 0, 0, -1);
                put(m, of(Blocks.OAK_TRAPDOOR), -2, 0, 2);
            }
            default -> { // the kennel of the dog, with half of its roof still on the ground
                put(m, stair(Blocks.OAK_STAIRS, Direction.EAST, Half.BOTTOM), -2, 0, -1, -2, 0, 0);
                put(m, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM), 0, 0, -1, 0, 0, 0);
                put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), -1, 1, -1);
                put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), -1, 0, 2);
                put(m, of(Blocks.RED_CARPET), -1, 0, -1, -1, 0, 0);
            }
        }
        return new Built(m, Map.of(new BlockPos(1, 0, -1), loot("minecraft:barrel", "workbench")));
    }
}
