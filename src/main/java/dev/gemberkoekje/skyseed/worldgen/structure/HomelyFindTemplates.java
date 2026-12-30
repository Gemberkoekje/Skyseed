package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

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
 * The finds that look as if somebody lives nearby: firewood, a signpost, a row of decorated pots, the grave of a pet and a
 * kite in a pole (SURPRISEPLAN, batch 4). Laid out as in {@link FindTemplates}.
 */
final class HomelyFindTemplates {
    private static final int KITE_TOP = 9;

    private HomelyFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        onGround(dir.resolve("firewood/shed.nbt"), woodShed());
        onGround(dir.resolve("firewood/sawbuck.nbt"), sawbuck());
        onGround(dir.resolve("firewood/round_stack.nbt"), roundStack());
        onGround(dir.resolve("signpost/two_arms.nbt"), signpost(false, 2, 2, 1, 2, 1, 1, 0, 1, -1, 1, -1, 2, -2, 2));
        onGround(dir.resolve("signpost/one_arm.nbt"), signpost(true, 2, 2, 1, 2, 1, 1, 0, 1, -1, 1, -1, 2, -2, 2));
        onGround(dir.resolve("signpost/round_the_post.nbt"), signpost(false, 2, 0, 2, 1, 1, 1, 0, 1, -1, 1, -1, 0, -2, 0));
        onGround(dir.resolve("pots/shelf.nbt"), potsOnAShelf("heart", "friend", "sheaf", "howl"));
        onGround(dir.resolve("pots/shelf_by_the_water.nbt"), potsOnAShelf("angler", "heart", "snort", "friend"));
        onGround(dir.resolve("pots/steps.nbt"), potsOnSteps("explorer", "howl", "prize", "shelter"));
        onGround(dir.resolve("pots/wall.nbt"), potsOnAWall("archer", "plenty", "arms_up", "skull"));
        onGround(dir.resolve("grave/grave.nbt"), grave());
        onGround(dir.resolve("kite/kite.nbt"), kite());
        onGround(dir.resolve("kite/carp.nbt"), carp());
    }

    // --- Firewood ---------------------------------------------------------------------------------------------------

    /** The block to split wood on. The axe in it is a lever: a real one can't stand there, so that is in the barrel. */
    private static void choppingBlock(Map<BlockPos, BlockState> m, int x, int z) {
        put(m, of(Blocks.STRIPPED_OAK_LOG), x, 0, z);
        put(m, of(Blocks.LEVER).setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), x, 1, z);
    }

    /** A chip of wood on the ground. */
    private static BlockState chip(Direction facing) {
        return of(Blocks.OAK_BUTTON).setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }

    /** A pile under a little roof. */
    private static Built woodShed() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final BlockState log = along(Blocks.OAK_LOG, Direction.Axis.Z);
        put(m, of(Blocks.OAK_FENCE), -2, 0, -1, -2, 1, -1, 2, 0, -1, 2, 1, -1);
        put(m, log, -1, 0, -1, 0, 0, -1, 1, 0, -1, -1, 1, -1, 0, 1, -1, -1, 0, -2, 0, 0, -2, 1, 0, -2);
        for (int x = -2; x <= 2; x++) {
            put(m, of(Blocks.OAK_SLAB), x, 2, -1);
            put(m, topSlab(Blocks.OAK_SLAB), x, 1, -2);
        }
        choppingBlock(m, 0, 1);
        put(m, of(Blocks.OAK_SLAB), -1, 0, 1);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.X), -2, 0, 1);
        put(m, chip(Direction.NORTH), 1, 0, 2);
        put(m, chip(Direction.EAST), 1, 0, 1, -1, 0, 2);
        put(m, standingBarrel(), 2, 0, 0);
        put(m, of(Blocks.COARSE_DIRT), 0, -1, 1, 1, -1, 1, 0, -1, 2, -1, -1, 1, 0, -1, 0);
        return new Built(m, Map.of(new BlockPos(2, 0, 0), loot("minecraft:barrel", "firewood")));
    }

    /** A trunk on a sawbuck, with the pile behind it. */
    private static Built sawbuck() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.OAK_FENCE_GATE).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -1, 0, 1, 1, 0, 1);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.X), -1, 1, 1, 0, 1, 1);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), 1, 1, 1);
        put(m, of(Blocks.OAK_SLAB), 2, 0, 1);
        put(m, chip(Direction.NORTH), 0, 0, 2);
        put(m, chip(Direction.EAST), 1, 0, 2, 0, 0, 1);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.Z), -2, 0, -1, -1, 0, -1, -1, 1, -1, 0, 0, -1, 0, 1, -1, 1, 0, -1);
        put(m, of(Blocks.OAK_SLAB), -2, 1, -1, 1, 1, -1, -1, 2, -1, 0, 2, -1);
        put(m, barrel(Direction.SOUTH), 2, 0, -1);
        put(m, of(Blocks.LANTERN), 2, 1, -1);
        put(m, of(Blocks.COARSE_DIRT), 0, -1, 1, 1, -1, 1, 0, -1, 2, 1, -1, 2);
        return new Built(m, Map.of(new BlockPos(2, 0, -1), loot("minecraft:barrel", "firewood")));
    }

    /** Logs in a circle under a pointed cap, as they do where it snows. */
    private static Built roundStack() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                final BlockState log = along(Blocks.OAK_LOG, z == 0 ? Direction.Axis.X : Direction.Axis.Z);
                put(m, log, x, 0, z);
                put(m, x == 0 || z == 0 ? log : of(Blocks.OAK_SLAB), x, 1, z);
            }
        }
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            put(m, stair(Blocks.OAK_STAIRS, side.getOpposite(), Half.BOTTOM), side.getStepX(), 2, side.getStepZ());
        }
        put(m, topSlab(Blocks.OAK_SLAB), 0, 2, 0);
        choppingBlock(m, 2, 2);
        put(m, chip(Direction.NORTH), 1, 0, 2);
        put(m, of(Blocks.OAK_SLAB), -1, 0, 2);
        put(m, standingBarrel(), -2, 0, 1);
        put(m, of(Blocks.COARSE_DIRT), 2, -1, 2, 1, -1, 2, 0, -1, 2);
        return new Built(m, Map.of(new BlockPos(-2, 0, 1), loot("minecraft:barrel", "firewood")));
    }

    // --- The signpost -----------------------------------------------------------------------------------------------

    /**
     * A post with a lantern and two arms, or one if the other fell off, beside a path that comes from nowhere and stops again.
     * What is on the signs is in the find's own file.
     *
     * @param path the x and z of every block of the path
     */
    private static Built signpost(boolean broken, int... path) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int i = 0; i < path.length; i += 2) {
            put(m, of(Blocks.DIRT_PATH), path[i], -1, path[i + 1]);
        }
        final BlockState sign = of(Blocks.OAK_HANGING_SIGN).setValue(BlockStateProperties.ATTACHED, true); // on two chains that meet
        put(m, of(Blocks.COBBLESTONE_WALL), 0, 0, 0);
        put(m, of(Blocks.OAK_FENCE), 0, 1, 0, 0, 2, 0, 0, 3, 0, 1, 3, 0);
        put(m, sign, 1, 2, 0);
        put(m, of(Blocks.LANTERN), 0, 4, 0);
        if (broken) {
            put(m, of(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -1, 0, 0);
        } else {
            put(m, of(Blocks.OAK_FENCE), -1, 3, 0);
            put(m, sign, -1, 2, 0);
        }
        if (m.containsKey(new BlockPos(-2, -1, 0)) || broken) { // something to sit on, clear of the path
            put(m, of(Blocks.COBBLESTONE_SLAB), 2, 0, -1);
        } else {
            put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.BOTTOM), -2, 0, 0);
        }
        return new Built(m, Map.of());
    }

    // --- Decorated pots ---------------------------------------------------------------------------------------------

    /**
     * Put a decorated pot at {@code p}, with one pattern to the south and one to the east. A pot looks the other way than its
     * block says, and the game wants its sides as back, left, right, front.
     */
    private static void pot(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> contents, BlockPos p, String front, String side) {
        m.put(p, of(Blocks.DECORATED_POT).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        final CompoundTag nbt = contents.isEmpty() ? loot("minecraft:decorated_pot", "pots") : new CompoundTag(); // only the first holds something
        nbt.putString("id", "minecraft:decorated_pot");
        final ListTag sides = new ListTag();
        Stream.of("brick", "brick", side + "_pottery_sherd", front + "_pottery_sherd").map(item -> StringTag.valueOf("minecraft:" + item)).forEach(sides::add);
        nbt.put("sherds", sides);
        contents.put(p, nbt);
    }

    private static Built potsOnAShelf(String... row) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> contents = new HashMap<>();
        put(m, of(Blocks.STRIPPED_OAK_LOG), -2, 0, -1, 2, 0, -1);
        put(m, of(Blocks.OAK_SLAB), -2, 1, -1, 2, 1, -1);
        pot(m, contents, new BlockPos(2, 0, 0), row[3], row[0]);
        for (int x = -1; x <= 1; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, 0, -1);
            put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), x, 0, 0);
            pot(m, contents, new BlockPos(x, 1, -1), row[x + 1], row[3]);
        }
        put(m, of(Blocks.POTTED_POPPY), -2, 0, 0);
        return new Built(m, contents);
    }

    private static Built potsOnSteps(String... row) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> contents = new HashMap<>();
        put(m, of(Blocks.OAK_PLANKS), -1, 0, -1, 1, 0, -1, 0, 1, -1);
        put(m, of(Blocks.COBBLESTONE), 0, 0, -1);
        for (final int x : new int[]{1, -2, -1, 0, 2}) {
            pot(m, contents, new BlockPos(x, 2 - Math.abs(x), -1), row[(x + 2) % row.length], row[1]);
        }
        put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM), -1, 0, 0, 1, 0, 0);
        put(m, topSlab(Blocks.OAK_SLAB), 0, 0, 0);
        put(m, of(Blocks.POTTED_POPPY), 0, 1, 0);
        return new Built(m, contents);
    }

    private static Built potsOnAWall(String... row) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> contents = new HashMap<>();
        put(m, of(Blocks.COBBLESTONE), -2, 0, -1, 0, 0, -1, 2, 0, -1);
        put(m, topSlab(Blocks.COBBLESTONE_SLAB), -1, 0, -1, 1, 0, -1);
        pot(m, contents, new BlockPos(0, 0, 1), row[1], row[2]); // the one that fell off
        pot(m, contents, new BlockPos(-2, 1, -1), row[0], row[0]);
        pot(m, contents, new BlockPos(-1, 1, -1), row[1], row[0]);
        pot(m, contents, new BlockPos(1, 1, -1), row[2], row[0]);
        pot(m, contents, new BlockPos(2, 1, -1), row[3], row[0]);
        put(m, of(Blocks.POTTED_POPPY), 0, 1, -1);
        return new Built(m, contents);
    }

    // --- The grave --------------------------------------------------------------------------------------------------

    /**
     * A stone with a name, flowers, and what the animal loved best: a bone here. The find's own file knows the name, and turns
     * the bone into a ball of wool or some hay. There is nothing to take.
     */
    private static Built grave() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.MOSSY_STONE_BRICKS), 0, 0, -1);
        put(m, of(Blocks.MOSSY_STONE_BRICK_SLAB), 0, 1, -1);
        put(m, of(Blocks.OAK_WALL_SIGN).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 0, 0);
        put(m, of(Blocks.POTTED_ALLIUM), 1, 0, -1);
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.Z), -1, 0, -1);
        put(m, of(Blocks.COARSE_DIRT), 0, -1, 0, 0, -1, 1);
        put(m, candles(Blocks.CANDLE, 2), 0, 0, 1);
        put(m, of(Blocks.POPPY), 1, 0, 0);
        put(m, of(Blocks.DANDELION), -1, 0, 1);
        put(m, of(Blocks.CORNFLOWER), 1, 0, 1);
        return new Built(m, Map.of());
    }

    // --- The kite ---------------------------------------------------------------------------------------------------

    /** A pole with a ladder that misses its lowest rungs, and a barrel with new ones. */
    private static Built pole(int x, int barrel) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int y = 0; y < 5; y++) {
            put(m, of(Blocks.STRIPPED_OAK_LOG), x, y, 0);
        }
        put(m, of(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), x, 2, 1, x, 3, 1, x, 4, 1);
        put(m, of(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), x + 1, 0, 1);
        put(m, barrel(Direction.SOUTH), barrel, 0, 0);
        return new Built(m, Map.of(new BlockPos(barrel, 0, 0), loot("minecraft:barrel", "kite")));
    }

    /** A paper kite of thin panes, with a tail that hangs down along the pole. */
    private static Built kite() {
        final Built out = pole(-1, -2);
        final Map<BlockPos, BlockState> m = out.blocks();
        final int[] widths = {0, 1, 2, 2, 1, 0}; // from the bottom of the kite to its top
        for (int row = 0; row < widths.length; row++) {
            final int y = KITE_TOP + 1 - widths.length + row;
            final boolean end = widths[row] == 0;
            for (int x = -widths[row]; x <= widths[row]; x++) {
                final Block half = (x < 0) == (row >= widths.length / 2) ? Blocks.RED_STAINED_GLASS_PANE : Blocks.YELLOW_STAINED_GLASS_PANE;
                put(m, of(x == 0 && !end ? Blocks.WHITE_STAINED_GLASS_PANE : half), x, y, 0);
            }
        }
        put(m, of(Blocks.WHITE_STAINED_GLASS_PANE), 0, 3, 0, 0, 1, 0);
        put(m, of(Blocks.RED_STAINED_GLASS_PANE), 0, 2, 0);
        linkPanes(m);
        return out;
    }

    /** A carp of cloth on the pole, as they fly them for children. */
    private static Built carp() {
        final Built out = pole(-2, -1);
        final Map<BlockPos, BlockState> m = out.blocks();
        put(m, of(Blocks.OAK_SLAB), -2, 5, 0);
        put(m, of(Blocks.WHITE_WOOL), -1, 4, 0, 1, 4, 0);
        put(m, of(Blocks.ORANGE_WOOL), 0, 4, 0);
        put(m, of(Blocks.ORANGE_CARPET), 0, 5, 0);
        put(m, of(Blocks.STONE_BUTTON).setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -1, 4, 1); // its eye
        put(m, of(Blocks.ORANGE_STAINED_GLASS_PANE), 2, 3, 0, 2, 4, 0, 2, 5, 0);
        linkPanes(m);
        return out;
    }

    /** Let the panes of a kite join up. They stay clear of the pole, so that the tail is a thin ribbon. */
    private static void linkPanes(Map<BlockPos, BlockState> m) {
        final List<BlockPos> panes = m.entrySet().stream().filter(e -> e.getValue().getBlock() instanceof IronBarsBlock).map(Map.Entry::getKey).toList();
        for (final BlockPos p : panes) {
            put(m, m.get(p).setValue(BlockStateProperties.EAST, joins(m, p.east())).setValue(BlockStateProperties.WEST, joins(m, p.west())),
                    p.getX(), p.getY(), p.getZ());
        }
    }

    private static boolean joins(Map<BlockPos, BlockState> m, BlockPos beside) {
        return m.containsKey(beside) && (m.get(beside).getBlock() instanceof IronBarsBlock || m.get(beside).is(Blocks.WHITE_WOOL));
    }
}
