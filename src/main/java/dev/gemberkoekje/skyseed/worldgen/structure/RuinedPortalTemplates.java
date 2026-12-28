package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * A ruined Nether portal: a broken obsidian frame on a paved step, held by what is left of a stone arch, in ground the
 * Nether has leaked into. The loot chest uses the vanilla {@code minecraft:chests/ruined_portal} table; the real reward
 * is the crying obsidian, otherwise unobtainable in skyblock. See {@code PLANOFPLANS.md}.
 *
 * <p>The Nether side is the same ruin in blackstone, without the chest and the gold. Two things must hold on both sides:
 * the frame is a real portal shape with only its top right corner missing, and the anchor is the block under the frame's
 * second foot, because that block is where the two sides are lined up.
 */
public final class RuinedPortalTemplates {
    private RuinedPortalTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("portal.nbt"), portal(false));
        writeIfAbsent(dir.resolve("portal_nether.nbt"), portal(true));
    }

    /** Laid out round the anchor: the frame stands in the {@code z=0} plane, its opening over the anchor and one east of it. */
    private static Built portal(boolean nether) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState netherrack = Blocks.NETHERRACK.defaultBlockState();
        final BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
        final Block stairs = nether ? Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS;
        final Block wornStairs = nether ? Blocks.BLACKSTONE_STAIRS : Blocks.MOSSY_STONE_BRICK_STAIRS;
        final BlockState slab = (nether ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.STONE_BRICK_SLAB).defaultBlockState();
        final BlockState wornSlab = (nether ? Blocks.BLACKSTONE_SLAB : Blocks.MOSSY_STONE_BRICK_SLAB).defaultBlockState();

        // Scorched ground that frays out toward the edge of the levelled pad (radius 4), round a broken paved floor.
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                final int far = x * x + z * z;
                final int roll = scatter(x, 0, z, 9);
                if (far <= 9 || far <= 16 && roll < 4) {
                    m.put(new BlockPos(x, 0, z), roll == 2 ? magma : roll != 7 ? netherrack
                            : (nether ? Blocks.GRAVEL : Blocks.COARSE_DIRT).defaultBlockState());
                }
            }
        }
        for (int x = -2; x <= 3; x++) {
            for (int z = -1; z <= 1; z++) {
                if (scatter(x, 3, z, 6) != 0) {
                    m.put(new BlockPos(x, 0, z), brick(x, 0, z, nether));
                }
            }
        }
        // A step round the foot of the frame, gone at the broken corner.
        for (int x = -1; x <= 1; x++) {
            m.put(new BlockPos(x, 1, -1), stair(scatter(x, 1, 0, 3) == 0 ? wornStairs : stairs, Direction.SOUTH, Half.BOTTOM));
            m.put(new BlockPos(x, 1, 1), stair(scatter(x, 2, 0, 3) == 0 ? wornStairs : stairs, Direction.NORTH, Half.BOTTOM));
        }
        put(m, stair(stairs, Direction.SOUTH, Half.BOTTOM).setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT), -2, 1, -1);
        put(m, stair(stairs, Direction.NORTH, Half.BOTTOM).setValue(StairBlock.SHAPE, StairsShape.OUTER_RIGHT), -2, 1, 1);

        // The frame: 4 wide, 5 tall, a 2x3 opening. Putting back (1,5) lights it; the corner (2,5) is missing as well.
        put(m, Blocks.OBSIDIAN.defaultBlockState(),
                -1, 1, 0, 1, 1, 0, 2, 1, 0, -1, 2, 0, -1, 4, 0, -1, 5, 0, 2, 2, 0, 2, 3, 0, 0, 5, 0);
        put(m, Blocks.CRYING_OBSIDIAN.defaultBlockState(), 0, 1, 0, -1, 3, 0, 2, 4, 0);

        // What is left of the arch round it: a pier with a chain on the whole side, a stump on the other.
        for (int y = 1; y <= 5; y++) {
            m.put(new BlockPos(-2, y, 0), brick(-2, y, 0, nether));
        }
        put(m, (nether ? Blocks.POLISHED_BLACKSTONE : Blocks.CHISELED_STONE_BRICKS).defaultBlockState(), -2, 6, 0);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), -1, 6, 0);
        put(m, slab, 0, 6, 0);
        put(m, stair(stairs, Direction.EAST, Half.TOP), -3, 5, 0);
        put(m, chain(), -3, 4, 0, -3, 3, 0);
        put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -3, 1, 0);
        put(m, brick(3, 1, 0, nether), 3, 1, 0);
        put(m, brick(3, 2, 0, nether), 3, 2, 0);
        put(m, stair(wornStairs, Direction.WEST, Half.BOTTOM), 3, 3, 0);

        // Lava at the broken corner, level with the ground and walled in on all sides, so it stays put.
        put(m, netherrack, 1, 0, 1, 1, 0, 2, 1, 0, 3, 2, 0, 3, 3, 0, 0, 3, 0, -1);
        put(m, magma, 3, 0, 1, 3, 0, 2);
        put(m, Blocks.LAVA.defaultBlockState(), 2, 0, 1, 2, 0, 2);

        // Netherrack that grew up through the paving, and rubble.
        put(m, netherrack, 3, 1, -1, -3, 1, 2);
        put(m, nether ? magma : netherrack, 3, 1, -2);
        put(m, wornSlab, 2, 1, -2);
        put(m, slab, -3, 1, 1);
        put(m, brick(-2, 1, 2, nether), -2, 1, 2);

        if (nether) {
            put(m, Blocks.FIRE.defaultBlockState(), 3, 2, -1);
            put(m, Blocks.BASALT.defaultBlockState(), -2, 1, -2, -2, 2, -2, 0, 1, 3);
        } else {
            put(m, Blocks.LAVA.defaultBlockState(), 1, 0, 2);
            put(m, Blocks.GOLD_BLOCK.defaultBlockState(), -2, 1, -2);
            put(m, slab, -1, 1, 2);
            put(m, Blocks.STONE_BRICKS.defaultBlockState(), 0, 0, 2);
            put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 0, 1, 2);
            bes.put(new BlockPos(0, 1, 2), lootChest("minecraft:chests/ruined_portal"));
        }
        anchor(m, bes, BlockPos.ZERO, nether ? "minecraft:netherrack" : "minecraft:basalt");
        return shifted(new Built(m, bes), 3, 4);
    }

    /** The masonry of the arch and the floor: stone brick, or blackstone brick on the Nether side, cracked and worn. */
    private static BlockState brick(int x, int y, int z, boolean nether) {
        return nether
                ? mix(x + 5, y, z + 5, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                        Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState())
                : mix(x + 5, y, z + 5, Blocks.STONE_BRICKS.defaultBlockState(),
                        Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
    }
}
