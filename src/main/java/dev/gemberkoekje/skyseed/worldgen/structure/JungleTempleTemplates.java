package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The jungle temple, in the vanilla spirit: a tiered cobblestone-and-moss ziggurat with sloped edges, a stone mask on its
 * front whose mouth is the door, and a small shrine on top that the jungle is taking back. Two loot
 * chests ({@code minecraft:chests/jungle_temple}) and an arrow dispenser
 * ({@code minecraft:chests/jungle_temple_dispenser}) hide inside, rigged to a tripwire — the hooks/string are
 * baked as wool markers and swapped to real tripwire by {@link Traps} after assembly (fragile blocks pop on
 * the jigsaw path); trip it and the dispenser fires. The string lies in front of a cross wall with one low gate, and the chests
 * stand behind that wall: out of reach from before the string, and too low to jump over it. See {@code PLANOFPLANS.md}.
 */
public final class JungleTempleTemplates {
    private JungleTempleTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        final Path file = dir.resolve("temple.nbt");
        if (!Files.exists(file)) {
            final Built b = temple();
            StructureWriter.write(b.blocks(), b.blockEntities(), file);
            Skyseed.LOGGER.info("[skyseed] generated structure template {}", file.getFileName());
        }
    }

    private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
    private static final BlockState MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();

    /** Cobble that is mossy on a third of the cells {@code [x0..x1]×[y0..y1]×[z0..z1]}. */
    private static void rubble(Map<BlockPos, BlockState> m, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    put(m, Math.floorMod(x * 7 + y * 13 + z * 5, 3) == 0 ? MOSSY : COBBLE, x, y, z);
                }
            }
        }
    }

    /** Four walls of {@link #rubble} round the square {@code [-reach..reach]}. */
    private static void walls(Map<BlockPos, BlockState> m, int reach, int y0, int y1) {
        rubble(m, -reach, reach, y0, y1, -reach, -reach);
        rubble(m, -reach, reach, y0, y1, reach, reach);
        rubble(m, -reach, -reach, y0, y1, -reach, reach);
        rubble(m, reach, reach, y0, y1, -reach, reach);
    }

    /** A course of stairs round the square {@code [-reach..reach]}, so the tier above it draws in with a slope. */
    private static void slope(Map<BlockPos, BlockState> m, int reach, int y) {
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) == reach) {
                    put(m, hipRoofStair(Math.floorMod(x * 3 + z * 5 + y, 3) == 0 ? Blocks.MOSSY_COBBLESTONE_STAIRS
                            : Blocks.COBBLESTONE_STAIRS, x, z, -reach, reach), x, y, z);
                }
            }
        }
    }

    /** Laid out round its anchor at (0, 0), the mask to the north. */
    private static Built temple() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        final BlockState cracked = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        final BlockState mossyBrick = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        final BlockState post = Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState();

        // The platform, the chamber, a smaller solid tier (a hollow would be a dark room nobody can get into), and the cap.
        // Every tier has a sloped edge.
        rubble(m, -4, 4, 0, 0, -4, 4);
        walls(m, 3, 1, 3);
        rubble(m, -3, 3, 4, 4, -3, 3);
        rubble(m, -2, 2, 5, 6, -2, 2);
        rubble(m, -2, 2, 7, 7, -2, 2);
        rubble(m, -1, 1, 8, 8, -1, 1);
        slope(m, 4, 1);
        slope(m, 3, 5);
        slope(m, 2, 8);
        put(m, chiseled, -3, 5, -3, 3, 5, -3, -3, 5, 3);
        put(m, post, -3, 6, -3, 3, 6, -3, -3, 6, 3);
        // A band of cut stone round the chamber.
        for (int i = -2; i <= 2; i++) {
            for (final int[] p : new int[][]{{i, -3}, {i, 3}, {-3, i}, {3, i}}) {
                put(m, mix(p[0] + 4, 3, p[1] + 4, brick, cracked, mossyBrick), p[0], 3, p[1]);
            }
        }

        mask(m);

        // The shrine on top; the jungle took its fourth post.
        put(m, post, -1, 9, -1, 1, 9, -1, -1, 9, 1);
        put(m, chiseled, 0, 9, 0);
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), -1, 10, -1, 1, 10, -1, -1, 10, 1);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 0, 10, -1, -1, 10, 0, 1, 8, 1);

        // The chamber: pillars, moss, and the kit. A tripwire lies right inside the door, across the line of a dispenser in the
        // west wall. Behind it a cross wall leaves one low gate, and the two loot chests stand in the corners behind that wall.
        // From before the string you can't see or reach them, the pillars keep you from walking round its ends, and the gate is
        // too low to jump over it. The hooks and the string are wool markers (see Traps).
        put(m, brick, -2, 1, -2, 2, 1, -2, -2, 3, -2, 2, 3, -2);
        put(m, cracked, -2, 2, -2, 2, 2, -2);
        put(m, mossyBrick, -2, 1, 2, 2, 1, 2);
        put(m, post, -2, 2, 2);
        put(m, chiseled, 0, 2, 3);
        put(m, Blocks.MOSS_CARPET.defaultBlockState(), 0, 1, 2, 2, 2, 2);
        put(m, Blocks.MOSS_BLOCK.defaultBlockState(), -1, 0, -1, 2, 0, -1, -2, 0, 1, 1, 0, 1, 0, 0, 2);
        for (final int x : new int[]{-2, -1, 1, 2}) {
            for (int y = 1; y <= 3; y++) {
                put(m, mix(x + 4, y, 1, brick, cracked, mossyBrick), x, y, 0);
            }
        }
        put(m, chiseled, 0, 3, 0);
        m.put(new BlockPos(-3, 1, -1), Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(-3, 1, -1), dispenser());
        put(m, Blocks.RED_WOOL.defaultBlockState(), -2, 1, -1, 2, 1, -1); // → tripwire hooks, on the dispenser and the far wall
        put(m, Blocks.LIME_WOOL.defaultBlockState(), -1, 1, -1, 0, 1, -1, 1, 1, -1); // → tripwire string
        for (final int x : new int[]{-2, 2}) {
            m.put(new BlockPos(x, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, x < 0 ? Direction.EAST : Direction.WEST));
            bes.put(new BlockPos(x, 1, 1), StructureParts.lootChest("minecraft:chests/jungle_temple"));
        }

        // The jungle moves in: leaves over the south-east corner and the shrine, vines down the walls, ferns at the foot.
        put(m, Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true), 5, 1, 3, 4, 2, 3, 4, 2, 4,
                4, 3, 3, 3, 5, 2, 3, 5, 3, 3, 6, 2, 3, 6, 3, 2, 6, 3, 2, 7, 3, -3, 6, 1, -3, 6, 2, 1, 9, 1, 2, 9, 1, 1, 9, 2, 1, 10, 1);
        vines(m, Direction.EAST, -4, -2, 2, -4, 0, 3, -4, 1, 2, -4, 2, 2);
        vines(m, Direction.WEST, 4, -1, 2, 4, 1, 3, 4, 2, 2);
        vines(m, Direction.NORTH, -2, 4, 2, -1, 4, 3, 1, 4, 2, 2, 4, 3);
        vines(m, Direction.SOUTH, -3, -4, 2, 3, -4, 3);
        put(m, vine(Direction.SOUTH), 2, 5, -5, 2, 6, -5);
        put(m, Blocks.FERN.defaultBlockState(), -3, 1, -5, 5, 1, 2);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), 2, 1, -5, -5, 1, -1);

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:cobblestone");
        return shifted(new Built(m, bes), 5, 5);
    }

    /** The face on the front, two tiers high: the door is in its open mouth, under two fangs; above it a nose, sunken eyes
     *  and a heavy brow. One corner of its crown has broken off. */
    private static void mask(Map<BlockPos, BlockState> m) {
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        final BlockState cracked = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        final BlockState mossyBrick = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        final BlockState dark = Blocks.DEEPSLATE_TILES.defaultBlockState();
        final BlockState ledge = stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM);
        for (int x = -2; x <= 2; x++) {
            for (int y = 1; y <= 7; y++) {
                put(m, mix(x + 6, y, 3, brick, cracked, brick, mossyBrick), x, y, -4);
                if (y >= 5) {
                    put(m, mix(x + 4, y, 1, COBBLE, MOSSY, COBBLE), x, y, -3);
                }
            }
        }
        // The mouth, dark inside, with the door at the back of it.
        fill(m, -1, 1, 1, 3, -3, -3, dark);
        clear(m, 0, 1, -3, 0, 2, -3, 0, 1, -4, 0, 2, -4, 0, 3, -4, -1, 2, -4, 1, 2, -4);
        put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), -1, 3, -4, 1, 3, -4);
        put(m, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState(), -1, 1, -4, 1, 1, -4);
        fill(m, -1, 1, 4, 4, -4, -4, chiseled);
        // The nose, the eyes and the brow.
        put(m, brick, 0, 5, -5);
        put(m, ledge, 0, 6, -5, -1, 5, -4, 1, 5, -4);
        clear(m, -1, 6, -4, 1, 6, -4);
        put(m, dark, -1, 6, -3, 1, 6, -3);
        fill(m, -1, 1, 7, 7, -5, -5, stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP));
        // The crown.
        put(m, stair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), -2, 7, -4);
        put(m, ledge, -1, 8, -4, 1, 8, -4);
        put(m, chiseled, 0, 8, -4);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 0, 9, -4, 0, 8, -3);
        put(m, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState(), 2, 8, -4);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), -2, 8, -3, 2, 8, -3);
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), -1, 8, -3, 1, 8, -3);
        // The threshold.
        put(m, brick, 0, 0, -5, 1, 0, -5);
        put(m, mossyBrick, -1, 0, -5);
    }

    /** Vines on their {@code wall}, up to y4, for every x, z, lowest y in {@code strands}; never over a block. */
    private static void vines(Map<BlockPos, BlockState> m, Direction wall, int... strands) {
        for (int i = 0; i < strands.length; i += 3) {
            for (int y = strands[i + 2]; y <= 4; y++) {
                m.putIfAbsent(new BlockPos(strands[i], y, strands[i + 1]), vine(wall));
            }
        }
    }

    private static CompoundTag dispenser() {
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:dispenser");
        be.putString("LootTable", "minecraft:chests/jungle_temple_dispenser");
        return be;
    }
}
