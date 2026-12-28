package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>Return Portal shrine</b> (SKYENDPLAN — the way home): what the End-only Return Portal Seed grows. A worn
 * end-stone platform with steps on all four sides carries an obsidian-framed <b>End exit portal</b> — a 3×3 of
 * {@code end_portal} blocks which, in the End, drop the player back to the overworld (the same block the dragon's exit
 * fountain uses). Four obsidian spires of different height stand on its corners, like the towers round the dragon's
 * fountain; one has come down and lies across the steps. End rods light the pool and the spires. Skyseed's void End has no
 * natural exit fountain, so this is how you get out without dying. Laid out round its anchor at (0, 0).
 */
public final class ReturnPortalTemplates {
    private ReturnPortalTemplates() {}

    private static final BlockState OBSIDIAN = Blocks.OBSIDIAN.defaultBlockState();
    private static final BlockState CRYING = Blocks.CRYING_OBSIDIAN.defaultBlockState();
    private static final BlockState ROD = Blocks.END_ROD.defaultBlockState();
    private static final BlockState SLAB = Blocks.END_STONE_BRICK_SLAB.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("shrine.nbt"), shrine());
    }

    private static Built shrine() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        // The platform (y1), a row of steps on every side, and the pool in its ring of obsidian at the centre.
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                final int far = Math.max(Math.abs(x), Math.abs(z));
                final BlockPos p = new BlockPos(x, 1, z);
                if (far == 4) {
                    if (Math.min(Math.abs(x), Math.abs(z)) <= 2) {
                        m.put(p, stair(Blocks.END_STONE_BRICK_STAIRS, z == -4 ? Direction.SOUTH : z == 4 ? Direction.NORTH
                                : x < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                    }
                } else if (far == 3) {
                    m.put(p, wornBrick(x, 1, z, 5));
                } else if (far == 2) {
                    m.put(p, Math.abs(x) == Math.abs(z) ? CRYING : OBSIDIAN);
                } else {
                    m.put(p, Blocks.END_PORTAL.defaultBlockState());
                }
            }
        }
        put(m, ROD, -2, 2, -2, 2, 2, -2, -2, 2, 2, 2, 2, 2);

        spire(m, -3, -3, 3);
        spire(m, 3, 3, 5);
        spire(m, 3, -3, 4);
        spire(m, -3, 3, 1); // the one that fell, its shaft across the steps

        put(m, OBSIDIAN, -5, 1, 3, -4, 1, 3);
        put(m, SLAB, -5, 1, 2, -4, 1, 4, -3, 2, 2, -2, 2, 3, -1, 1, -4);
        put(m, Blocks.END_STONE.defaultBlockState(), 4, 1, 1, 1, 1, 4, 4, 0, -4); // worn steps, and ground for the chorus
        put(m, Blocks.CHORUS_PLANT.defaultBlockState().setValue(BlockStateProperties.UP, true).setValue(BlockStateProperties.DOWN, true),
                4, 1, -4, 4, 2, -4);
        put(m, Blocks.CHORUS_FLOWER.defaultBlockState().setValue(BlockStateProperties.AGE_5, 5), 4, 3, -4); // full-grown: it stays as it is

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:end_stone");
        return shifted(new Built(m, bes), 5, 4);
    }

    /** An obsidian spire of {@code height} on a flared foot, with an end rod on its tip; the lowest is the one that broke. */
    private static void spire(Map<BlockPos, BlockState> m, int x, int z, int height) {
        fill(m, x, x, 1, 1 + height, z, z, OBSIDIAN);
        if (height > 3) {
            put(m, CRYING, x, 3, z);
        }
        put(m, Blocks.END_STONE_BRICK_WALL.defaultBlockState(), x, 2 + height, z);
        if (height > 1) {
            put(m, ROD, x, 3 + height, z);
        }
        put(m, stair(Blocks.END_STONE_BRICK_STAIRS, x > 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM), x - Integer.signum(x), 2, z);
        put(m, stair(Blocks.END_STONE_BRICK_STAIRS, z > 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM), x, 2, z - Integer.signum(z));
    }

    /** End-stone brick, with the raw stone showing through in about one cell in {@code n}. */
    static BlockState wornBrick(int x, int y, int z, int n) {
        return (scatter(x, y, z, n) == 0 ? Blocks.END_STONE : Blocks.END_STONE_BRICKS).defaultBlockState();
    }
}
