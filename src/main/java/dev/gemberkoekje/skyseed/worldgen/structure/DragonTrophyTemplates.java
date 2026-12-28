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
import java.util.function.BiPredicate;

/**
 * The <b>Dragon Monument</b> (SKYENDPLAN Phase 6 — the capstone trophy). What the Dragon Trophy Seed grows: an
 * eight-sided dais of worn end-stone brick, steps all the way up, with a central purpur-capped pedestal for the
 * <b>dragon egg</b> (left empty — the player sets their one earned egg on it). Four obsidian obelisks stand round it like
 * claws, each hung with purple banners and crowned by a <b>dragon head</b> that faces inward toward the egg. A set-piece
 * only — it never touches the fixed dragon fight or {@code EndDragonFight}. Laid out round its anchor at (0, 0).
 */
public final class DragonTrophyTemplates {
    private DragonTrophyTemplates() {}

    private static final BlockState BRICK = Blocks.END_STONE_BRICKS.defaultBlockState();
    private static final BlockState OBSIDIAN = Blocks.OBSIDIAN.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("monument.nbt"), monument());
    }

    private static Built monument() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        // Three eight-sided steps up, one inside the other.
        dais(m, 1, 5, 8);
        dais(m, 2, 4, 7);
        dais(m, 3, 3, 5);

        // An inlay of purpur points at the pedestal from the four sides.
        put(m, along(Blocks.PURPUR_PILLAR, Direction.Axis.X), -2, 3, 0, -1, 3, 0, 1, 3, 0, 2, 3, 0);
        put(m, along(Blocks.PURPUR_PILLAR, Direction.Axis.Z), 0, 3, -2, 0, 3, -1, 0, 3, 1, 0, 3, 2);

        // The pedestal: obsidian on a flared foot and the purpur cap. The egg's seat (0, 6, 0) stays empty.
        put(m, BRICK, 0, 3, 0);
        put(m, OBSIDIAN, 0, 4, 0);
        put(m, Blocks.PURPUR_BLOCK.defaultBlockState(), 0, 5, 0);
        for (final Direction d : Direction.Plane.HORIZONTAL) {
            put(m, stair(Blocks.PURPUR_STAIRS, d.getOpposite(), Half.BOTTOM), d.getStepX(), 4, d.getStepZ());
        }
        put(m, Blocks.END_ROD.defaultBlockState(), -1, 4, -1, 1, 4, -1, -1, 4, 1, 1, 4, 1);

        // A HEAD's ROTATION_16 runs clockwise from north (0 = N, 4 = E, 8 = S, 12 = W) — half a turn off a standing sign's.
        obelisk(m, -1, -1, 6);
        obelisk(m, 1, -1, 10);
        obelisk(m, -1, 1, 2);
        obelisk(m, 1, 1, 14);

        // Worn steps.
        put(m, Blocks.END_STONE.defaultBlockState(), 5, 1, -1, -2, 1, 5);
        put(m, Blocks.END_STONE_BRICK_SLAB.defaultBlockState(), -5, 1, 2, 1, 2, -4);

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:end_stone");
        return shifted(new Built(m, bes), 5, 5);
    }

    /** One step of the dais at {@code y}: {@code r} blocks to its flat sides, its corners cut where |x| + |z| passes {@code cut}. */
    private static void dais(Map<BlockPos, BlockState> m, int y, int r, int cut) {
        final BiPredicate<Integer, Integer> inside = (x, z) -> Math.max(Math.abs(x), Math.abs(z)) <= r && Math.abs(x) + Math.abs(z) <= cut;
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (inside.test(x, z)) {
                    m.put(new BlockPos(x, y, z), ReturnPortalTemplates.wornBrick(x, y, z, 6));
                }
            }
        }
        steps(m, Blocks.END_STONE_BRICK_STAIRS, y, r, inside, true);
    }

    /** An obelisk on the corner ({@code sx}, {@code sz}): a root on the lowest step, the shaft, two banners and the head. */
    private static void obelisk(Map<BlockPos, BlockState> m, int sx, int sz, int rotation) {
        final int x = 3 * sx;
        final int z = 3 * sz;
        put(m, BRICK, x + sx, 1, z + sz);
        put(m, OBSIDIAN, x + sx, 2, z + sz);
        put(m, Blocks.END_STONE_BRICK_WALL.defaultBlockState(), x + sx, 3, z + sz);
        fill(m, x, x, 2, 7, z, z, OBSIDIAN);
        put(m, Blocks.CRYING_OBSIDIAN.defaultBlockState(), x, 5, z);
        m.put(new BlockPos(x, 8, z), Blocks.DRAGON_HEAD.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, rotation));
        final BlockState banner = Blocks.PURPLE_WALL_BANNER.defaultBlockState();
        put(m, banner.setValue(BlockStateProperties.HORIZONTAL_FACING, sx > 0 ? Direction.WEST : Direction.EAST), x - sx, 6, z);
        put(m, banner.setValue(BlockStateProperties.HORIZONTAL_FACING, sz > 0 ? Direction.NORTH : Direction.SOUTH), x, 6, z - sz);
    }
}
