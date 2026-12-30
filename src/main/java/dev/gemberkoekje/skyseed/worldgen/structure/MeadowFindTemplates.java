package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.loot;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.of;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.onGround;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.guest;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.waiting;
import static dev.gemberkoekje.skyseed.worldgen.structure.QuietFindTemplates.trodden;
import static dev.gemberkoekje.skyseed.worldgen.structure.QuietFindTemplates.windowPane;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.hangingLantern;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.scatter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shutter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;

/**
 * The finds of the meadow: hay bales, a scarecrow in a small field, beehives in a row, a shepherd's bench with one sheep that
 * isn't white, and a maze of sunflowers (SURPRISEPLAN, batch 8). Laid out as in {@link FindTemplates}.
 */
final class MeadowFindTemplates {
    /** How high the lookout in a maze is: just above the flowers and whoever walks between them. */
    private static final int LOOKOUT = 3;
    private static final int RIPE = 7;
    private static final int RIPE_BEETROOT = 3;
    private static final int WET = 7;

    private MeadowFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        onGround(dir.resolve("haystack/barrack.nbt"), hayBarrack());
        onGround(dir.resolve("haystack/stack.nbt"), hayStack());
        onGround(dir.resolve("haystack/round_a_pole.nbt"), hayRoundAPole());
        onGround(dir.resolve("scarecrow/with_a_lantern.nbt"), scarecrow(true, Map.of()));
        onGround(dir.resolve("scarecrow/scares_nobody.nbt"), scaresNobody());
        onGround(dir.resolve("scarecrow/with_a_little_one.nbt"), withALittleOne());
        onGround(dir.resolve("hive_row/colors.nbt"), hivesOfEveryColor());
        onGround(dir.resolve("hive_row/cart.nbt"), hivesOnACart());
        onGround(dir.resolve("hive_row/logs.nbt"), hivesInLogs());
        onGround(dir.resolve("shepherd/bench.nbt"), shepherdsBench());
        onGround(dir.resolve("shepherd/cart.nbt"), shepherdsCart());
        onGround(dir.resolve("shepherd/shorn.nbt"), justShorn());
        onGround(dir.resolve("sunflower_maze/gate.nbt"), mazeWithAGate());
        onGround(dir.resolve("sunflower_maze/snail_shell.nbt"), maze("SSSSSSS", "S.....S", "S.SSS.S", "S.SBS.S", "S.S...S", "S.SSSSS"));
        onGround(dir.resolve("sunflower_maze/lookout.nbt"), mazeWithALookout());
    }

    private static Built withBarrel(Map<BlockPos, BlockState> m, String table, int x, int y, int z, Map<BlockPos, CompoundTag> guests) {
        put(m, standingBarrel(), x, y, z);
        return new Built(m, Map.of(new BlockPos(x, y, z), loot("minecraft:barrel", table)), guests);
    }

    private static BlockState hay(Direction.Axis axis) {
        return along(Blocks.HAY_BLOCK, axis);
    }

    // --- Hay bales --------------------------------------------------------------------------------------------------

    /** Hay under a roof that hangs on four poles. There is room in it for a nap. */
    private static Built hayBarrack() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int y = 0; y <= 6; y++) {
            put(m, of(Blocks.OAK_FENCE), -2, y, -2, 2, y, -2, -2, y, 2, 2, y, 2);
        }
        put(m, hay(Direction.Axis.Y), -1, 0, -1, 0, 0, -1, 1, 0, -1, -1, 0, 0, 1, 0, 0, -1, 0, 1, 1, 0, 1, -1, 2, -1);
        put(m, hay(Direction.Axis.X), -1, 1, -1, 0, 1, -1, 1, 1, -1);
        put(m, hay(Direction.Axis.Z), -1, 1, 0, 1, 1, 0);
        put(m, of(Blocks.RED_CARPET), 0, 0, 0, 0, 0, 1);
        for (int one = -1; one <= 1; one++) {
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), one, 4, -2);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), one, 4, 2);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), -2, 4, one);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.BOTTOM), 2, 4, one);
        }
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            put(m, stair(Blocks.SPRUCE_STAIRS, side.getOpposite(), Half.BOTTOM), side.getStepX(), 5, side.getStepZ());
        }
        put(m, of(Blocks.SPRUCE_SLAB), -1, 5, -1, 1, 5, -1, -1, 5, 1, 1, 5, 1, 0, 6, 0);
        put(m, of(Blocks.SPRUCE_PLANKS), 0, 5, 0);
        put(m, hangingLantern(), 0, 4, 0);
        trodden(m, 0, 2, 1, 2);
        return withBarrel(m, "haystack", 1, 1, 1, Map.of());
    }

    /** A stack to climb on. One bale rolled away. */
    private static Built hayStack() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 0; x++) {
            put(m, hay(Direction.Axis.Z), x, 0, -1, x, 0, -2, x, 1, -2);
        }
        put(m, hay(Direction.Axis.Z), 1, 0, -2, -2, 1, -1, -1, 2, -2);
        put(m, hay(Direction.Axis.X), 1, 0, 2);
        put(m, of(Blocks.RED_CARPET), -1, 1, -1);
        put(m, of(Blocks.LANTERN), 0, 1, -1);
        put(m, of(Blocks.OAK_SLAB), 0, 0, 0);
        put(m, of(Blocks.POPPY), -2, 0, 0);
        put(m, of(Blocks.DANDELION), -1, 0, 2);
        trodden(m, 1, 1, 1, 0, 0, 1);
        return withBarrel(m, "haystack", 1, 0, -1, Map.of());
    }

    /** Two poles with hay round them, to dry. */
    private static Built hayRoundAPole() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, hay(Direction.Axis.Y), -1, 0, -1, -2, 0, -1, 0, 0, -1, -1, 0, -2, -1, 0, 0, -1, 1, -1, 0, 1, -1, -1, 1, 0, -1, 2, -1,
                1, 0, 1, 1, 1, 1);
        put(m, of(Blocks.OAK_FENCE), -1, 3, -1, 1, 2, 1);
        put(m, of(Blocks.LANTERN), -1, 4, -1);
        put(m, of(Blocks.POPPY), 2, 0, 1);
        put(m, of(Blocks.OXEYE_DAISY), 1, 0, 2);
        put(m, of(Blocks.DANDELION), -2, 0, 1);
        trodden(m, 0, 1, 0, 2, 1, 0);
        return withBarrel(m, "haystack", 1, 0, -1, Map.of());
    }

    // --- The scarecrow ----------------------------------------------------------------------------------------------

    /** Four rows of {@code crop}, nearly ripe, with water and a path in the middle. */
    private static Map<BlockPos, BlockState> field(Block crop) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (x != 0) {
                    put(m, of(Blocks.FARMLAND).setValue(BlockStateProperties.MOISTURE, WET), x, -1, z);
                    final int behind = Math.max(0, scatter(x, 0, z, 5) - 2);
                    put(m, crop == Blocks.BEETROOTS ? of(crop).setValue(BlockStateProperties.AGE_3, RIPE_BEETROOT - behind)
                            : of(crop).setValue(BlockStateProperties.AGE_7, RIPE - behind), x, 0, z);
                }
            }
        }
        put(m, of(Blocks.WATER), 0, -1, 0);
        put(m, of(Blocks.DIRT_PATH), 0, -1, 1, 0, -1, 2);
        trodden(m, 0, -1, 0, -2);
        return m;
    }

    /** A pole with a coat, wide arms and a pumpkin for a head. The coat is {@code up} blocks above the ground. */
    private static void figure(Map<BlockPos, BlockState> m, int x, int up, int z, Block coat) {
        for (int y = 0; y < up; y++) {
            put(m, of(Blocks.OAK_FENCE), x, y, z);
        }
        put(m, of(Blocks.OAK_FENCE), x - 1, up, z, x + 1, up, z);
        put(m, of(coat), x, up, z);
        put(m, of(Blocks.CARVED_PUMPKIN).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), x, up + 1, z);
    }

    /** In the wheat, with a pot for a hat. The lantern also keeps the water from freezing. */
    private static Built scarecrow(boolean hat, Map<BlockPos, CompoundTag> guests) {
        final Map<BlockPos, BlockState> m = field(Blocks.WHEAT);
        figure(m, 0, 2, -1, Blocks.RED_WOOL);
        if (hat) {
            put(m, of(Blocks.FLOWER_POT), 0, 4, -1);
            put(m, hangingLantern(), 1, 1, -1);
        } else {
            put(m, of(Blocks.LANTERN), 0, 1, -2);
        }
        return withBarrel(m, "scarecrow", 0, 0, -2, guests);
    }

    /** One chicken sits on its head, and the other two have eaten a part of the field. */
    private static Built scaresNobody() {
        final Built field = scarecrow(false, Map.of(new BlockPos(0, 4, -1), waiting("chicken", 20),
                new BlockPos(1, 0, 1), guest("chicken", -60), new BlockPos(2, 0, 0), guest("chicken", 110)));
        for (final int[] eaten : new int[][]{{1, 1}, {1, 0}, {2, 0}, {2, 1}, {-1, 2}}) {
            field.blocks().remove(new BlockPos(eaten[0], 0, eaten[1]));
        }
        return field;
    }

    private static Built withALittleOne() {
        final Map<BlockPos, BlockState> m = field(Blocks.BEETROOTS);
        figure(m, 0, 2, -1, Blocks.RED_WOOL);
        put(m, of(Blocks.FLOWER_POT), 0, 4, -1);
        put(m, hangingLantern(), 1, 1, -1);
        trodden(m, -1, 1);
        figure(m, -1, 1, 1, Blocks.LIGHT_BLUE_WOOL);
        return withBarrel(m, "scarecrow", 0, 0, -2, Map.of());
    }

    // --- The hives --------------------------------------------------------------------------------------------------

    private static BlockState hive(Block hive, int honey) {
        return of(hive).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).setValue(BlockStateProperties.LEVEL_HONEY, honey);
    }

    /** Every hive has a cloth of its own colour on it, so that the bees know which is theirs, and flowers to go with it. */
    private static Built hivesOfEveryColor() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        ownFlowers(m, -3, 0, 5, Blocks.RED_CARPET, Blocks.POPPY, Blocks.RED_TULIP);
        ownFlowers(m, -1, -1, 2, Blocks.YELLOW_CARPET, Blocks.DANDELION, Blocks.DANDELION);
        ownFlowers(m, 1, -1, 5, Blocks.BLUE_CARPET, Blocks.CORNFLOWER, Blocks.CORNFLOWER);
        ownFlowers(m, 3, 0, 3, Blocks.WHITE_CARPET, Blocks.OXEYE_DAISY, Blocks.WHITE_TULIP);
        put(m, of(Blocks.LANTERN), 0, 1, -1);
        put(m, of(Blocks.DIRT_PATH), 0, -1, 0, 0, -1, 1, 0, -1, 2);
        return withBarrel(m, "hive_row", 0, 0, -1, Map.of());
    }

    private static void ownFlowers(Map<BlockPos, BlockState> m, int x, int z, int honey, Block cloth, Block flower, Block other) {
        put(m, of(Blocks.OAK_FENCE), x, 0, z);
        put(m, hive(Blocks.BEEHIVE, honey), x, 1, z);
        put(m, of(cloth), x, 2, z);
        put(m, of(flower), x, 0, z + 1);
        put(m, of(other), x, 0, z + 2);
    }

    private static void flowerBed(Map<BlockPos, BlockState> m, int z, Block... flowers) {
        for (int i = 0; i < flowers.length; i++) {
            put(m, of(flowers[i]), i - flowers.length / 2, 0, z);
        }
    }

    /** A cart that brings the bees to the flowers. */
    private static Built hivesOnACart() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Block[] cloths = {Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.BLUE_CARPET};
        for (int x = -1; x <= 1; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, 0, -1, x, 0, 0);
            put(m, hive(Blocks.BEEHIVE, x == 1 ? 2 : 5), x, 1, 0);
            put(m, of(cloths[x + 1]), x, 2, 0);
        }
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), -1, 0, 1, 1, 0, 1);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.NORTH), -1, 0, -2, 1, 0, -2);
        put(m, of(Blocks.OAK_FENCE_GATE).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST)
                .setValue(BlockStateProperties.OPEN, true), 2, 0, -1, 2, 0, 0);
        put(m, hay(Direction.Axis.X), -1, 1, -1, 0, 1, -1, -1, 2, -1);
        put(m, of(Blocks.LANTERN), 1, 2, -1);
        flowerBed(m, 2, Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.ALLIUM);
        return withBarrel(m, "hive_row", 1, 1, -1, Map.of());
    }

    /** Nests in hollow logs, each with a plank on it against the rain. */
    private static Built hivesInLogs() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.OAK_LOG), -2, 0, 0, 0, 0, 0, 0, 1, 0, 2, 1, 0);
        put(m, hive(Blocks.BEE_NEST, 5), -2, 1, 0, 2, 0, 0);
        put(m, hive(Blocks.BEE_NEST, 3), 0, 2, 0);
        put(m, of(Blocks.OAK_SLAB), -2, 2, 0, 0, 3, 0, 2, 2, 0);
        put(m, of(Blocks.FERN), -1, 0, 0);
        flowerBed(m, 1, Blocks.CORNFLOWER, Blocks.DANDELION, Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.ALLIUM);
        return withBarrel(m, "hive_row", 1, 0, 0, Map.of());
    }

    // --- The shepherd -----------------------------------------------------------------------------------------------

    /** One sheep in the colour of the flowers around it. */
    private static CompoundTag sheep(float yaw, boolean shorn) {
        final CompoundTag nbt = guest("sheep", yaw);
        nbt.putByte("Color", (byte) DyeColor.PINK.getId());
        nbt.putBoolean("Sheared", shorn);
        return nbt;
    }

    private static Built shepherdsBench() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 2; x++) {
            put(m, of(Blocks.OAK_FENCE), x, 0, -2);
        }
        put(m, of(Blocks.OAK_FENCE), 1, 0, -1, 1, 1, -1, 1, 2, -1);
        put(m, of(Blocks.LANTERN), 1, 3, -1);
        put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM), -1, 0, -1, 0, 0, -1);
        put(m, of(Blocks.PINK_CARPET), -2, 1, -1);
        put(m, of(Blocks.PINK_TULIP), 2, 0, 2, -1, 0, 2, -1, 0, 1, -2, 0, 1, -2, 0, 2);
        put(m, of(Blocks.DIRT_PATH), 0, -1, 0, -1, -1, 0);
        return withBarrel(m, "shepherd", -2, 0, -1, Map.of(new BlockPos(1, 0, 1), sheep(8, false)));
    }

    /** To sleep in, out on the meadow. With Sophisticated Backpacks there is a real sleeping bag in it. */
    private static Built shepherdsCart() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 2; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, 0, -2, x, 0, -1, x, 0, 0);
            put(m, of(Blocks.OAK_PLANKS), x, 1, -2, x, 2, -2);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), x, 3, 0);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 3, -2);
            put(m, of(Blocks.SPRUCE_PLANKS), x, 3, -1);
            put(m, of(Blocks.SPRUCE_SLAB), x, 4, -1);
        }
        put(m, windowPane(), 0, 2, -2);
        for (final int x : new int[]{-2, 2}) {
            put(m, of(Blocks.OAK_PLANKS), x, 1, -1, x, 2, -1);
            put(m, of(Blocks.STRIPPED_OAK_LOG), x, 1, 0, x, 2, 0);
            put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), x, 0, 1);
        }
        put(m, of(Blocks.OAK_SLAB), 0, 0, 1);
        put(m, of(Blocks.WHITE_CARPET), -1, 1, -1);
        put(m, of(Blocks.PINK_CARPET), 0, 1, -1);
        put(m, of(Blocks.POTTED_PINK_TULIP), 1, 1, -1);
        put(m, hangingLantern(), -1, 2, 0);
        put(m, of(Blocks.COBBLESTONE_WALL), 1, 4, -2, 1, 5, -2);
        put(m, of(Blocks.FLOWER_POT), 1, 6, -2);
        put(m, of(Blocks.PINK_TULIP), -1, 0, 1, -2, 0, 2);
        return withBarrel(m, "shepherd", 1, 1, 0, Map.of(new BlockPos(1, 0, 2), sheep(50, false)));
    }

    /** The wool lies beside it. It grows back by itself. */
    private static Built justShorn() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 2; x++) {
            put(m, of(Blocks.OAK_FENCE), x, 0, -2);
        }
        put(m, of(Blocks.OAK_FENCE), 2, 0, -1, 2, 0, 0, -2, 0, -1);
        put(m, of(Blocks.LANTERN), -2, 1, -2);
        put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM), -1, 0, -1);
        put(m, of(Blocks.PINK_WOOL), 1, 0, -1);
        put(m, of(Blocks.PINK_CARPET), 1, 1, -1, 0, 0, -1, -1, 0, 1);
        put(m, of(Blocks.PINK_TULIP), 2, 0, 2, -2, 0, 2, -2, 0, 1);
        trodden(m, 0, 0, 0, 1, 1, 0, -1, 0);
        return withBarrel(m, "shepherd", -2, 0, 0, Map.of(new BlockPos(1, 0, 1), sheep(20, true)));
    }

    // --- The maze ---------------------------------------------------------------------------------------------------

    /**
     * A maze seen from above, with the north at the top. {@code S} is a sunflower, a dot the path and {@code B} the barrel at the
     * end of it. The flowers don't stop anybody, but whoever does that spoils it for themselves.
     */
    private static Built maze(String... rows) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                final int x = i - 3;
                final int z = j - 3;
                switch (rows[j].charAt(i)) {
                    case 'S' -> {
                        put(m, of(Blocks.GRASS_BLOCK), x, -1, z);
                        put(m, of(Blocks.SUNFLOWER), x, 0, z);
                        put(m, of(Blocks.SUNFLOWER).setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), x, 1, z);
                    }
                    case 'B' -> {
                        trodden(m, x, z);
                        put(m, of(Blocks.LANTERN), x, 1, z);
                    }
                    default -> put(m, of(Blocks.DIRT_PATH), x, -1, z);
                }
            }
        }
        return withBarrel(m, "sunflower_maze", 0, 0, 0, Map.of());
    }

    /** Whoever turns the wrong way first comes to a dead end. */
    private static Built mazeWithAGate() {
        final Built maze = maze("SSSSSSS", "S.....S", "S.S.S.S", "S.SBSSS", "S.SSS.S", "S.....S", "SSS.SSS");
        final Map<BlockPos, BlockState> m = maze.blocks();
        for (int y = 0; y <= 2; y++) {
            put(m, of(Blocks.OAK_FENCE), -1, y, 3, 1, y, 3);
        }
        put(m, of(Blocks.OAK_SLAB), -1, 3, 3, 0, 3, 3, 1, 3, 3);
        put(m, of(Blocks.OAK_HANGING_SIGN), 0, 2, 3);
        return maze;
    }

    /** With a ladder in the middle, to see afterwards how one should have walked. */
    private static Built mazeWithALookout() {
        final Map<BlockPos, BlockState> m = maze("SSSSSSS", "S.....S", "S.S.S.S", "SSSBS.S", "S.SSS.S", "S.....S", "SSS.SSS").blocks();
        m.remove(new BlockPos(0, 1, 0));
        trodden(m, 0, -1); // a path is lower than the foot of the ladder
        for (int y = 0; y <= LOOKOUT; y++) {
            put(m, of(Blocks.STRIPPED_OAK_LOG), 0, y, 0);
            put(m, of(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 0, y, -1);
        }
        for (int x = -1; x <= 1; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, LOOKOUT, 1);
            put(m, of(Blocks.OAK_FENCE), x, LOOKOUT + 1, 1);
            if (x != 0) {
                put(m, topSlab(Blocks.OAK_SLAB), x, LOOKOUT, -1, x, LOOKOUT, 0);
            }
        }
        put(m, of(Blocks.OAK_FENCE), -1, LOOKOUT + 1, 0);
        put(m, of(Blocks.LANTERN), 1, LOOKOUT + 2, 1);
        return withBarrel(m, "sunflower_maze", -1, LOOKOUT + 1, -1, Map.of());
    }
}
