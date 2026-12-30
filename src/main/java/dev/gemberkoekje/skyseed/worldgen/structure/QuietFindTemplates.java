package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.hanging;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.loot;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.of;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.onGround;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.chain;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.door;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.hangingLantern;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shutter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.waterCauldron;

/**
 * The finds where nobody is any more: a fallen column, half a wall with scaffolding, a seesaw with a friend of straw and a
 * rope ladder to a seat below the edge (SURPRISEPLAN, batch 5). Laid out as in {@link FindTemplates}.
 */
final class QuietFindTemplates {
    /** How far below the edge of the island the seat hangs. */
    private static final int SEAT = -6;

    private QuietFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        onGround(dir.resolve("fallen_column/two_columns.nbt"), twoColumns());
        onGround(dir.resolve("fallen_column/in_pieces.nbt"), columnInPieces());
        onGround(dir.resolve("fallen_column/bench.nbt"), columnAsABench());
        onGround(dir.resolve("half_wall/window.nbt"), wallWithAWindow());
        onGround(dir.resolve("half_wall/timber.nbt"), timberCorner());
        onGround(dir.resolve("half_wall/arch.nbt"), halfAnArch());
        onGround(dir.resolve("seesaw/friend.nbt"), seesaw(false));
        onGround(dir.resolve("seesaw/too_light.nbt"), seesaw(true));
        onGround(dir.resolve("seesaw/two_friends.nbt"), levelSeesaw());
        hanging(dir.resolve("rope_ladder/seat.nbt"), quietSeat());
        hanging(dir.resolve("rope_ladder/fishing.nbt"), fishingSeat());
        hanging(dir.resolve("rope_ladder/garden.nbt"), hangingGarden());
    }

    private static BlockState cap() {
        return of(Blocks.CHISELED_QUARTZ_BLOCK);
    }

    // --- The fallen column ------------------------------------------------------------------------------------------

    /** The foot of a column, with a step on every side. The find's own file turns the white stone into grey or sandstone. */
    private static void foot(Map<BlockPos, BlockState> m, int x, int z) {
        put(m, cap(), x, 0, z);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            put(m, stair(Blocks.QUARTZ_STAIRS, side.getOpposite(), Half.BOTTOM), x + side.getStepX(), 0, z + side.getStepZ());
        }
    }

    private static BlockState drum(Direction.Axis axis) {
        return along(Blocks.QUARTZ_PILLAR, axis);
    }

    /** What lies here for longer than anybody knows: a barrel in the ground under the moss. */
    private static Built buried(Map<BlockPos, BlockState> m, int z) {
        put(m, standingBarrel(), 0, -1, z);
        put(m, of(Blocks.MOSS_CARPET), 0, 0, z);
        return new Built(m, Map.of(new BlockPos(0, -1, z), loot("minecraft:barrel", "fallen_column")));
    }

    /** One column still stands. Of the other there is only the foot. */
    private static Built twoColumns() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        foot(m, -1, -1);
        put(m, drum(Direction.Axis.Y), -1, 1, -1, -1, 2, -1, -1, 3, -1, 2, 1, -1);
        put(m, cap(), -1, 4, -1, 2, 0, -1);
        put(m, stair(Blocks.QUARTZ_STAIRS, Direction.WEST, Half.TOP), 0, 4, -1);
        put(m, stair(Blocks.QUARTZ_STAIRS, Direction.EAST, Half.TOP), -2, 4, -1);
        put(m, of(Blocks.QUARTZ_SLAB), -2, 5, -1, -1, 5, -1, 0, 5, -1, 2, 2, -1, -2, 0, 1);
        put(m, drum(Direction.Axis.X), 1, 0, 1, 2, 0, 1);
        put(m, drum(Direction.Axis.Z), -1, 0, 2);
        put(m, of(Blocks.MOSS_CARPET), 1, 1, 1, 0, 0, 1);
        put(m, of(Blocks.POPPY), 1, 0, 2);
        put(m, of(Blocks.FERN), 1, 0, 0);
        return buried(m, 2);
    }

    private static Built columnInPieces() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        foot(m, -1, -1);
        put(m, drum(Direction.Axis.Y), -1, 1, -1, -1, 2, -1);
        put(m, stair(Blocks.QUARTZ_STAIRS, Direction.WEST, Half.BOTTOM), -1, 3, -1);
        put(m, drum(Direction.Axis.X), -2, 0, 2, -1, 0, 2, 1, 0, 2);
        put(m, drum(Direction.Axis.Z), 2, 0, 1);
        put(m, cap(), 2, 0, -1);
        put(m, of(Blocks.QUARTZ_SLAB), 2, 1, -1);
        put(m, stair(Blocks.QUARTZ_STAIRS, Direction.SOUTH, Half.BOTTOM), 2, 0, -2);
        put(m, of(Blocks.MOSS_CARPET), -1, 1, 2, 2, 1, 1);
        put(m, of(Blocks.POPPY), 0, 0, 2);
        put(m, of(Blocks.FERN), 1, 0, 0);
        return buried(m, 1);
    }

    /** All of it lies there, and somebody sat on it. */
    private static Built columnAsABench() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, drum(Direction.Axis.X), -1, 0, 0, 0, 0, 0, 1, 0, 0);
        for (final int x : new int[]{-2, 2}) {
            put(m, cap(), x, 0, 0);
            put(m, stair(Blocks.QUARTZ_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 0, -1);
            put(m, stair(Blocks.QUARTZ_STAIRS, Direction.NORTH, Half.BOTTOM), x, 0, 1);
            put(m, of(Blocks.QUARTZ_SLAB), x, 1, 0);
        }
        put(m, of(Blocks.RED_CARPET), 0, 1, 0, 1, 1, 0);
        put(m, of(Blocks.LANTERN), -1, 1, 0);
        put(m, standingBarrel(), 0, 0, -1);
        put(m, of(Blocks.FLOWER_POT), 1, 0, -1);
        put(m, of(Blocks.POPPY), -1, 0, 1);
        put(m, of(Blocks.FERN), -1, 0, -1);
        return new Built(m, Map.of(new BlockPos(0, 0, -1), loot("minecraft:barrel", "fallen_column")));
    }

    // --- Half a wall ------------------------------------------------------------------------------------------------

    /** Scaffolding that stands on the ground, or on scaffolding that does. */
    private static void scaffold(Map<BlockPos, BlockState> m, int x0, int x1, int height, int z) {
        for (int x = x0; x <= x1; x++) {
            for (int y = 0; y < height; y++) {
                put(m, of(Blocks.SCAFFOLDING).setValue(BlockStateProperties.STABILITY_DISTANCE, 0), x, y, z);
            }
        }
    }

    /** A tool that somebody left here. */
    private static void tool(Map<BlockPos, BlockState> m, int x, int y, int z) {
        put(m, of(Blocks.LEVER).setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), x, y, z);
    }

    private static BlockState windowPane() {
        return of(Blocks.GLASS_PANE).setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true);
    }

    private static void trodden(Map<BlockPos, BlockState> m, int... xz) {
        for (int i = 0; i < xz.length; i += 2) {
            put(m, of(Blocks.COARSE_DIRT), xz[i], -1, xz[i + 1]);
        }
    }

    /** With the barrel that holds what is still missing, in the stone of this wall. */
    private static Built building(Map<BlockPos, BlockState> m, int x, String table) {
        put(m, standingBarrel(), x, 0, 2);
        return new Built(m, Map.of(new BlockPos(x, 0, 2), loot("minecraft:barrel", table)));
    }

    private static Built wallWithAWindow() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final int[] heights = {4, 4, 3, 2, 1};
        for (int x = -2; x <= 2; x++) {
            for (int y = 0; y < heights[x + 2]; y++) {
                put(m, of(Blocks.BRICKS), x, y, -1);
            }
        }
        put(m, windowPane(), -1, 1, -1, -1, 2, -1);
        put(m, topSlab(Blocks.OAK_SLAB), -1, 0, 0);
        put(m, of(Blocks.FLOWER_POT), -1, 1, 0);
        scaffold(m, 1, 2, 2, 0);
        put(m, of(Blocks.BRICKS), 2, 2, 0, -2, 0, 1);
        put(m, of(Blocks.LANTERN), 1, 2, 0);
        tool(m, 0, 3, -1);
        put(m, waterCauldron(2), 0, 0, 2);
        put(m, of(Blocks.LIGHT_GRAY_CONCRETE_POWDER), -1, 0, 2); // mortar
        put(m, of(Blocks.BRICK_SLAB), -2, 1, 1);
        trodden(m, 0, 1, -1, 1, -1, 2, 0, 2, 1, 1, 0, 0);
        return building(m, 2, "half_wall");
    }

    /** The first corner of a timber house, with a door in it already. */
    private static Built timberCorner() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final BlockState post = of(Blocks.STRIPPED_OAK_LOG);
        put(m, post, -2, 0, -1, -2, 1, -1, -2, 2, -1, 0, 0, -1, 0, 1, -1, 0, 2, -1, 2, 0, -1, 2, 1, -1, -2, 0, 1, -2, 1, 1);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), -2, 3, -1, -1, 3, -1, 0, 3, -1, 0, 0, 2, 1, 0, 2);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), -2, 2, 0);
        put(m, of(Blocks.CALCITE), -1, 0, -1, -1, 2, -1, -2, 0, 0, -2, 1, 0);
        put(m, windowPane(), -1, 1, -1);
        door(m, Blocks.OAK_DOOR, new BlockPos(1, 0, -1), Direction.NORTH, false);
        scaffold(m, 1, 2, 3, -2);
        put(m, of(Blocks.LANTERN), 2, 3, -2);
        tool(m, 0, 1, 2);
        put(m, waterCauldron(2), -1, 0, 0);
        trodden(m, 0, 0, 0, 1, 1, 1, 1, 2, 0, 2, -1, 1);
        return building(m, -1, "half_wall_timber");
    }

    private static Built halfAnArch() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.BRICKS), -2, 0, 0, -2, 1, 0, -2, 2, 0, -2, 3, 0, 2, 0, 0, 2, 1, 0, 1, 0, 2);
        put(m, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.TOP), -1, 3, 0);
        put(m, stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.BOTTOM), -2, 4, 0);
        put(m, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 2, 0, 2);
        put(m, of(Blocks.BRICK_SLAB), -1, 4, 0, 2, 2, 0, 1, 1, 2);
        scaffold(m, -1, 1, 3, 0);
        put(m, of(Blocks.LANTERN), 1, 3, 0);
        put(m, of(Blocks.LIGHT_GRAY_CONCRETE_POWDER), -2, 0, 2);
        put(m, waterCauldron(2), 0, 0, -1);
        trodden(m, 0, 1, 1, 1, -1, 1, 0, 2, 1, 2, -2, 2);
        return building(m, -1, "half_wall");
    }

    // --- The seesaw -------------------------------------------------------------------------------------------------

    /** Somebody to play with, who doesn't say much. One block of a body only: of two a snowman would come alive. */
    private static void friend(Map<BlockPos, BlockState> m, int x, int y, Direction look) {
        put(m, of(Blocks.HAY_BLOCK), x, y, 0);
        put(m, of(Blocks.CARVED_PUMPKIN).setValue(BlockStateProperties.HORIZONTAL_FACING, look), x, y + 1, 0);
    }

    /** The trunk the board lies on, and who left what here. */
    private static Built playground(Map<BlockPos, BlockState> m, int barrel, int... trodden) {
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 0, 0, 0);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.NORTH), 0, 0, -1);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), 0, 0, 1);
        put(m, standingBarrel(), barrel, 0, -1);
        trodden(m, trodden);
        return new Built(m, Map.of(new BlockPos(barrel, 0, -1), loot("minecraft:barrel", "seesaw")));
    }

    /**
     * A board with a friend on one end and a free seat on the other. It doesn't move.
     *
     * @param light whether the friend weighs too little, and sits up high
     */
    private static Built seesaw(boolean light) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final int low = light ? 1 : -1;
        put(m, topSlab(Blocks.OAK_SLAB), 2 * low, 0, 0, low, 0, 0, -low, 1, 0, -2 * low, 1, 0);
        put(m, of(Blocks.OAK_SLAB), 0, 1, 0);
        tool(m, low, 1, 0); // to hold on to
        tool(m, -low, 2, 0);
        friend(m, -2, light ? 2 : 1, Direction.EAST);
        put(m, of(Blocks.RED_CARPET), 2, light ? 1 : 2, 0);
        return playground(m, -1, -2, 0, 2, 0, 2, 1, light ? -1 : 1, 1);
    }

    /** Two friends who weigh the same. */
    private static Built levelSeesaw() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, topSlab(Blocks.OAK_SLAB), -2, 0, 0, -1, 0, 0, 1, 0, 0, 2, 0, 0);
        tool(m, -1, 1, 0);
        tool(m, 1, 1, 0);
        friend(m, -2, 1, Direction.EAST);
        friend(m, 2, 1, Direction.WEST);
        return playground(m, 1, -2, 0, 2, 0, 2, 1, -1, 1);
    }

    // --- Over the edge ----------------------------------------------------------------------------------------------

    /**
     * Two posts on the edge, a step over it, and a ladder between two ropes down to a floor of three by three. The row at z = 0
     * stands on the island and the rest is outside it. Open trapdoors carry the ladder: behind it there is nothing else.
     */
    private static Map<BlockPos, BlockState> overTheEdge(BlockState floor) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (final int x : new int[]{-1, 1}) {
            put(m, of(Blocks.OAK_FENCE), x, 0, 0, x, 1, 0, x, 1, 1, x, 1, 2);
            for (int y = SEAT + 1; y <= 0; y++) {
                put(m, chain(), x, y, 2);
            }
        }
        put(m, of(Blocks.LANTERN), -1, 2, 0);
        put(m, of(Blocks.OAK_PLANKS), 0, -1, 1);
        for (int y = SEAT + 1; y < 0; y++) {
            put(m, of(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, y, 2);
            if (y < -1) {
                put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.NORTH), 0, y, 1);
            }
        }
        for (int x = -1; x <= 1; x++) {
            put(m, floor, x, SEAT, 1, x, SEAT, 2, x, SEAT, 3);
        }
        return m;
    }

    private static Map<BlockPos, CompoundTag> barrelBelow(Map<BlockPos, BlockState> m, String table) {
        put(m, standingBarrel(), -1, SEAT + 1, 1);
        return Map.of(new BlockPos(-1, SEAT + 1, 1), loot("minecraft:barrel", table));
    }

    /** A place to sit and look out. */
    private static Built quietSeat() {
        final Map<BlockPos, BlockState> m = overTheEdge(topSlab(Blocks.OAK_SLAB));
        put(m, of(Blocks.RED_CARPET), -1, SEAT + 1, 3, 0, SEAT + 1, 3);
        put(m, of(Blocks.LANTERN), 1, SEAT + 1, 1);
        put(m, of(Blocks.POTTED_POPPY), 1, SEAT + 1, 3);
        return new Built(m, barrelBelow(m, "rope_ladder"));
    }

    /** Somebody fishes in the clouds, with a lantern for bait. */
    private static Built fishingSeat() {
        final Map<BlockPos, BlockState> m = overTheEdge(topSlab(Blocks.OAK_SLAB));
        put(m, of(Blocks.LANTERN), -1, SEAT + 2, 1);
        put(m, waterCauldron(3), -1, SEAT + 1, 3);
        put(m, of(Blocks.OAK_FENCE), 1, SEAT + 1, 3, 1, SEAT + 2, 3, 1, SEAT + 2, 4, 1, SEAT + 2, 5);
        put(m, chain(), 1, SEAT + 1, 5, 1, SEAT, 5, 1, SEAT - 1, 5);
        put(m, hangingLantern(), 1, SEAT - 2, 5);
        return new Built(m, barrelBelow(m, "cloud_fishing"));
    }

    /** Pots on the corners, and vines that hang on below it. */
    private static Built hangingGarden() {
        final Map<BlockPos, BlockState> m = overTheEdge(of(Blocks.OAK_PLANKS));
        put(m, of(Blocks.POTTED_POPPY), -1, SEAT + 1, 1, 1, SEAT + 1, 3);
        put(m, of(Blocks.POTTED_FERN), 1, SEAT + 1, 1);
        put(m, of(Blocks.POTTED_AZALEA), -1, SEAT + 1, 3);
        vine(m, -1, 3, 3);
        vine(m, 1, 3, 2);
        vine(m, 0, 1, 2);
        vine(m, -1, 1, 1);
        vine(m, 1, 2, 3);
        return new Built(m, Map.of());
    }

    /** A cave vine below the floor, full-grown so that it stays this long, with a berry on every other piece. */
    private static void vine(Map<BlockPos, BlockState> m, int x, int z, int length) {
        for (int i = 1; i <= length; i++) {
            final Block part = i == length ? Blocks.CAVE_VINES : Blocks.CAVE_VINES_PLANT;
            final BlockState state = of(part).setValue(BlockStateProperties.BERRIES, i % 2 == 0);
            put(m, i == length ? state.setValue(BlockStateProperties.AGE_25, 25) : state, x, SEAT - i, z);
        }
    }
}
