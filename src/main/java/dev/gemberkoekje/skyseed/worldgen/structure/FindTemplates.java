package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.candles;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.chain;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.hangingLantern;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shifted;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shutter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;

/**
 * The finds: small things to come across on an island (SURPRISEPLAN part A). Which find uses which file, and where it
 * comes, is in {@code data/skyseed/skyseed/find/}.
 *
 * <p>All of them are laid out round (0, 0), with 0 as the height of the first block above the ground, and are moved clear of
 * zero at the end. In the file the lowest layer is therefore the ground itself, also for a find that leaves it alone. Always
 * use oak, cobblestone and mossy cobblestone: the island turns them into its own wood and stone.
 */
public final class FindTemplates {
    private static final String LOOT = "skyseed:chests/find_";

    private FindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        for (final String load : new String[]{"melons", "pumpkins", "wool", "hay", "pots"}) {
            onGround(dir.resolve("lost_cart/" + load + ".nbt"), lostCart(load));
        }
        for (int seats = 1; seats <= 3; seats++) {
            onGround(dir.resolve("camp/seats_" + seats + ".nbt"), camp(seats, true));
        }
        onGround(dir.resolve("camp/gone_out.nbt"), camp(3, false));
        onGround(dir.resolve("small_well/well.nbt"), well(false));
        onGround(dir.resolve("small_well/bench.nbt"), well(true));
        onGround(dir.resolve("lantern_post/one.nbt"), lanternPost(false));
        onGround(dir.resolve("lantern_post/two.nbt"), lanternPost(true));
        hanging(dir.resolve("hanging_chest/chest.nbt"), hangingChest(false));
        hanging(dir.resolve("hanging_chest/barrel.nbt"), hangingChest(true));
        onGround(dir.resolve("balloon/stripes.nbt"), balloon(true));
        onGround(dir.resolve("balloon/bands.nbt"), balloon(false));
    }

    private static void onGround(Path file, Built find) throws IOException {
        write(file, find, 1);
    }

    private static void hanging(Path file, Built find) throws IOException {
        write(file, find, -lowest(find, Direction.Axis.Y));
    }

    private static void write(Path file, Built find, int up) throws IOException {
        StructureParts.linkFences(find.blocks());
        StructureParts.writeIfAbsent(file, shifted(find, -lowest(find, Direction.Axis.X), up, -lowest(find, Direction.Axis.Z)));
    }

    private static int lowest(Built find, Direction.Axis axis) {
        return find.blocks().keySet().stream().mapToInt(p -> p.get(axis)).min().orElse(0);
    }

    private static BlockState of(Block block) {
        return block.defaultBlockState();
    }

    private static BlockState barrel(Direction lid) {
        return of(Blocks.BARREL).setValue(BlockStateProperties.FACING, lid);
    }

    private static CompoundTag loot(String block, String table) {
        final CompoundTag contents = StructureParts.lootChest(LOOT + table);
        contents.putString("id", block);
        return contents;
    }

    /** A cart that lost a wheel and a part of its load. */
    private static Built lostCart(String load) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> contents = new HashMap<>();
        for (int x = -2; x <= 0; x++) {
            put(m, topSlab(Blocks.OAK_SLAB), x, 0, -1, x, 0, 0);
        }
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), -2, 0, 1);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.NORTH), -2, 0, -2, 0, 0, -2);
        put(m, of(Blocks.OAK_TRAPDOOR), 0, 0, 2);
        put(m, of(Blocks.OAK_FENCE_GATE).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST)
                .setValue(BlockStateProperties.OPEN, true), 1, 0, -1, 1, 0, 0);
        switch (load) {
            case "melons" -> heap(m, of(Blocks.MELON));
            case "pumpkins" -> heap(m, of(Blocks.PUMPKIN));
            case "wool" -> {
                put(m, of(Blocks.WHITE_WOOL), -2, 1, 0, -2, 2, -1);
                put(m, of(Blocks.BLUE_WOOL), -2, 1, -1);
                put(m, of(Blocks.YELLOW_WOOL), -1, 1, -1);
                put(m, of(Blocks.RED_WOOL), 2, 0, 1);
            }
            case "hay" -> {
                put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), -2, 1, 0, -2, 1, -1, -1, 1, -1);
                put(m, along(Blocks.HAY_BLOCK, Direction.Axis.Z), -2, 2, -1);
                put(m, of(Blocks.HAY_BLOCK), 2, 0, 1);
            }
            default -> {
                put(m, standingBarrel(), -2, 1, 0);
                put(m, barrel(Direction.SOUTH), -2, 1, -1);
                put(m, barrel(Direction.EAST), 2, 0, 1);
                put(m, of(Blocks.FLOWER_POT), -1, 1, -1);
                put(m, of(Blocks.POTTED_CACTUS), -1, 1, 0);
                put(m, of(Blocks.POTTED_DEAD_BUSH), -2, 2, -1);
                m.forEach((p, state) -> {
                    if (state.is(Blocks.BARREL)) {
                        contents.put(p, loot("minecraft:barrel", "cart"));
                    }
                });
            }
        }
        return new Built(m, contents);
    }

    /** What is left of a load, and the one that fell off. */
    private static void heap(Map<BlockPos, BlockState> m, BlockState one) {
        put(m, one, -2, 1, 0, -2, 1, -1, -1, 1, -1, -2, 2, -1, 2, 0, 1);
    }

    /** A camp for the night: a fire, a bed and places to sit, and nobody there. */
    private static Built camp(int seats, boolean burning) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.COARSE_DIRT), 0, -1, 0, 1, -1, 0, 0, -1, 1, 1, -1, 1);
        put(m, of(Blocks.GRAVEL), -1, -1, 0, 0, -1, -1);
        put(m, of(Blocks.CAMPFIRE).setValue(BlockStateProperties.LIT, burning), 0, 0, 0);
        put(m, of(Blocks.WHITE_CARPET), -1, 0, -2);
        put(m, of(Blocks.RED_CARPET), 0, 0, -2, 1, 0, -2);
        put(m, of(Blocks.LANTERN), -2, 0, -2);
        put(m, of(Blocks.OAK_SLAB), -2, 0, 0, -2, 0, 1);
        if (seats > 1) {
            put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), 0, 0, 2);
        }
        if (seats > 2) {
            put(m, of(Blocks.OAK_LOG), 2, 0, 0);
            put(m, candles(Blocks.CANDLE, 2).setValue(BlockStateProperties.LIT, burning), 2, 1, 0);
        }
        return new Built(m, Map.of());
    }

    /**
     * A small well with a sweep: a long beam on a post that lifts the bucket out, with a stone at its low end. The beam
     * climbs half a block with every step. Only a lower slab touches what stands under it or hangs from it, so the post and
     * the chain each have one.
     */
    private static Built well(boolean bench) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.COBBLESTONE), 1, 0, 0, 2, 0, 1);
        put(m, of(Blocks.MOSSY_COBBLESTONE), 3, 0, 0, 2, 0, -1);
        put(m, of(Blocks.COBBLESTONE_SLAB), 1, 0, -1, 3, 0, -1, 1, 0, 1, 3, 0, 1);
        put(m, of(Blocks.WATER), 2, 0, 0, 2, -1, 0);
        put(m, of(Blocks.OAK_LOG), -2, 0, 0);
        put(m, of(Blocks.OAK_FENCE), -2, 1, 0, -2, 2, 0);
        put(m, of(Blocks.COBBLESTONE), -3, 2, 0);
        put(m, of(Blocks.OAK_SLAB), -2, 3, 0, 0, 4, 0, 2, 5, 0);
        put(m, topSlab(Blocks.OAK_SLAB), -1, 3, 0, 1, 4, 0);
        put(m, chain(), 2, 4, 0, 2, 3, 0);
        put(m, of(Blocks.CAULDRON), 2, 2, 0);
        if (bench) {
            put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), -1, 0, 2, 0, 0, 2);
        }
        return new Built(m, Map.of());
    }

    /** A lantern somebody hung on a post, or two of them. */
    private static Built lanternPost(boolean two) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(two ? Blocks.COBBLESTONE_WALL : Blocks.MOSSY_COBBLESTONE_WALL), 0, 0, 0);
        put(m, of(Blocks.OAK_FENCE), 0, 1, 0, 0, 2, 0, 1, 2, 0);
        put(m, hangingLantern(), 1, 1, 0);
        put(m, of(Blocks.OAK_SLAB), 0, 3, 0, 1, 3, 0);
        if (two) {
            put(m, of(Blocks.OAK_FENCE), -1, 2, 0);
            put(m, hangingLantern(), -1, 1, 0);
            put(m, of(Blocks.OAK_SLAB), -1, 3, 0);
        }
        return new Built(m, Map.of());
    }

    /** A chest or a barrel on a little platform, on a chain under the island. */
    private static Built hangingChest(boolean barrel) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, chain(), 0, 4, 0, 0, 3, 0, 0, 2, 0);
        put(m, barrel ? standingBarrel() : of(Blocks.CHEST).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 1, 0);
        put(m, of(Blocks.STRIPPED_OAK_LOG), 0, 0, 0); // a lantern can't hang from a slab, so the middle is a whole block
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            m.put(BlockPos.ZERO.relative(side), stair(Blocks.OAK_STAIRS, side.getOpposite(), Half.TOP));
        }
        put(m, hangingLantern(), 0, -1, 0);
        put(m, of(Blocks.POTTED_FERN), 1, 1, 0);
        put(m, of(Blocks.FLOWER_POT), 0, 1, 1);
        return new Built(m, Map.of(new BlockPos(0, 1, 0), loot(barrel ? "minecraft:barrel" : "minecraft:chest", "hanging_chest")));
    }

    /**
     * A balloon that came down and slid over the grass. The floor of its basket is level with the ground, so its trapdoors
     * work as doors. With {@code upright} stripes from top to bottom, otherwise bands round it.
     */
    private static Built balloon(boolean upright) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -1; x <= 1; x++) {
            put(m, of(Blocks.OAK_PLANKS), x, -1, -1, x, -1, 0, x, -1, 1);
        }
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.WEST), 1, 0, 0);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.EAST), -1, 0, 0);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.NORTH), 0, 0, 1);
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), 0, 0, -1);
        for (final int x : new int[]{-1, 1}) {
            for (final int z : new int[]{-1, 1}) {
                put(m, of(Blocks.OAK_FENCE), x, 0, z);
                put(m, chain(), x, 1, z, x, 2, z);
            }
        }
        put(m, barrel(Direction.SOUTH), -3, 0, 1);
        put(m, of(Blocks.LANTERN), -3, 1, 1);
        ring(m, 3, 1.2, 2.3, upright);
        ring(m, 4, 2.3, 3.2, upright);
        ring(m, 5, 2.3, 3.2, upright);
        ring(m, 6, 2.3, 3.2, upright);
        ring(m, 7, 1.2, 2.3, upright);
        ring(m, 8, -1, 1.5, upright);
        put(m, of(Blocks.COARSE_DIRT), 0, -1, 2, 1, -1, 2, 1, -1, 3, 0, -1, 3, 2, -1, 3); // where it slid
        return new Built(m, Map.of(new BlockPos(-3, 0, 1), loot("minecraft:barrel", "balloon")));
    }

    private static void ring(Map<BlockPos, BlockState> m, int y, double inner, double outer, boolean upright) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                final double from = Math.hypot(x, z);
                if (from > inner && from <= outer) {
                    final long part = upright ? Math.round((Math.atan2(z, x) + Math.PI) / (Math.PI / 4)) : y;
                    m.put(new BlockPos(x, y, z), of(part % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL));
                }
            }
        }
    }
}
