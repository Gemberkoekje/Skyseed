package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The swamp witch hut: a small spruce cabin with a water cauldron, a crafting table and a potted red
 * mushroom — the witch's brewing aesthetic. No chest; the witch (spawned via the theme's {@code animals}
 * pack, alongside a cat) is the reward when killed. See {@code PLANOFPLANS.md}.
 */
public final class WitchHutTemplates {
    private WitchHutTemplates() {}

    /** How far the hut's floor stands above the ground. The themes that grow it spawn the witch at this {@code height}. */
    private static final int FLOOR = 3;

    public static void generateInto(Path dir) throws IOException {
        final Path file = dir.resolve("hut.nbt");
        if (!Files.exists(file)) {
            final Built b = hut();
            StructureWriter.write(b.blocks(), b.blockEntities(), file);
            Skyseed.LOGGER.info("[skyseed] generated structure template {}", file.getFileName());
        }
    }

    private static Built hut() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState dark = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        final BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
        final BlockState pane = Blocks.GLASS_PANE.defaultBlockState();
        final BlockState rail = Blocks.SPRUCE_FENCE.defaultBlockState();
        final int lo = 1, hi = 5, mid = 3;
        final int floor = FLOOR;            // the hut floor, on stilts; the ground is y0
        final int wallTop = floor + 3, eave = wallTop;

        // Stilts under the four corners and the porch, braced where they meet the floor.
        for (final int x : new int[]{lo, hi}) {
            for (final int z : new int[]{-1, lo, hi}) {
                fill(m, x, x, 0, floor - 1, z, z, log);
            }
            m.put(new BlockPos(x, floor - 1, lo + 1), stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP));
            m.put(new BlockPos(x, floor - 1, hi - 1), stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP));
        }
        fill(m, mid, mid, 0, floor - 1, -1, -1, log);

        // The hut proper: 5×5, log corners, planks patched with darker boards, a doorway and three windows.
        fill(m, lo, hi, floor, floor, lo, hi, plank);
        for (int x = lo; x <= hi; x++) {
            for (int z = lo; z <= hi; z++) {
                if (x == lo || x == hi || z == lo || z == hi) {
                    fill(m, x, x, floor + 1, wallTop, z, z, (x == lo || x == hi) && (z == lo || z == hi) ? log : plank);
                }
            }
        }
        m.remove(new BlockPos(mid, floor + 1, lo));
        m.remove(new BlockPos(mid, floor + 2, lo));
        for (final BlockPos p : new BlockPos[]{new BlockPos(lo, floor + 1, 3), new BlockPos(hi, floor + 2, 4),
                new BlockPos(2, floor + 1, hi), new BlockPos(4, floor + 3, hi), new BlockPos(lo, floor + 3, 2), new BlockPos(hi, floor + 1, 2)}) {
            m.put(p, dark);
        }
        m.put(new BlockPos(lo, floor + 2, mid), pane);
        m.put(new BlockPos(hi, floor + 2, mid), pane);
        m.put(new BlockPos(mid, floor + 2, hi), pane);

        // Porch: worn boards, a rail with a gap for the ladder, and two posts that carry the roof out over it.
        final BlockState worn = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        fill(m, lo, hi, floor, floor, -1, 0, plank);
        m.put(new BlockPos(2, floor, -1), worn);
        m.put(new BlockPos(4, floor, 0), worn);
        for (final int x : new int[]{lo, hi}) {
            fill(m, x, x, floor + 1, wallTop, -1, -1, rail);
            m.put(new BlockPos(x, floor + 1, 0), rail);
        }
        m.put(new BlockPos(2, floor + 1, -1), rail);
        m.put(new BlockPos(4, floor + 1, -1), rail);
        for (int y = 1; y <= floor; y++) {
            m.put(new BlockPos(mid, y, -2), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }

        // Roof: steeper than a cottage's (two up at the shoulder), dark oak patched with spruce, sagging a step in front.
        for (int z = -2; z <= hi + 1; z++) {
            for (int x = 0; x <= hi + 1; x++) {
                final boolean patch = Math.floorMod(x * 3 + z * 5, 7) == 0;
                final Block stairs = patch ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS;
                final BlockState board = patch ? plank : dark;
                final BlockState slope = stair(stairs, x < mid ? Direction.EAST : Direction.WEST, Half.BOTTOM);
                switch (Math.abs(x - mid)) {
                    case 3 -> m.put(new BlockPos(x, eave, z), slope);
                    case 2 -> m.put(new BlockPos(x, eave + 1, z), slope);
                    case 1 -> {
                        m.put(new BlockPos(x, eave + 2, z), board);
                        m.put(new BlockPos(x, eave + 3, z), slope);
                    }
                    default -> {
                        m.put(new BlockPos(x, eave + 4, z), board);
                        if (z >= lo) {
                            m.put(new BlockPos(x, eave + 5, z), Blocks.DARK_OAK_SLAB.defaultBlockState());
                        }
                    }
                }
            }
        }
        for (final int z : new int[]{lo, hi}) {
            fill(m, 2, 4, eave + 1, eave + 1, z, z, plank);
            fill(m, mid, mid, eave + 2, eave + 3, z, z, plank);
        }
        m.put(new BlockPos(mid, eave + 2, lo), pane);
        m.put(new BlockPos(mid, eave + 3, -2), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));

        // A cobblestone chimney up the outside, damp at the foot.
        for (int y = 0; y <= eave + 5; y++) {
            m.put(new BlockPos(hi + 1, y, 4), (y <= floor || y % 3 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState());
        }
        m.put(new BlockPos(hi + 1, eave + 6, 4), Blocks.COBBLESTONE_WALL.defaultBlockState());

        // The witch's kit, round the walls; the middle of the floor is hers and the cat's.
        fill(m, 2, 4, wallTop + 1, wallTop + 1, 2, 4, worn);
        m.put(new BlockPos(mid, wallTop + 1, mid), plank); // a lantern can't hang off a slab
        m.put(new BlockPos(mid, wallTop + 2, mid), Blocks.SOUL_LANTERN.defaultBlockState()); // and one in the closed loft
        m.put(new BlockPos(mid, wallTop, mid), Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        m.put(new BlockPos(2, floor + 1, 2), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        m.put(new BlockPos(4, floor + 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState());
        m.put(new BlockPos(4, floor + 1, 4), Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(4, floor + 2, 4), Blocks.BREWING_STAND.defaultBlockState());
        m.put(new BlockPos(2, floor + 1, 4), Blocks.BOOKSHELF.defaultBlockState());
        m.put(new BlockPos(2, floor + 2, 4), Blocks.BROWN_CANDLE.defaultBlockState()
                .setValue(BlockStateProperties.CANDLES, 3).setValue(BlockStateProperties.LIT, true));
        m.put(new BlockPos(2, wallTop, 4), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(mid, floor + 1, 4), Blocks.PURPLE_CARPET.defaultBlockState());
        m.put(new BlockPos(2, floor + 1, 0), Blocks.POTTED_RED_MUSHROOM.defaultBlockState());
        m.put(new BlockPos(4, floor + 1, 0), Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(4, floor + 2, 0), Blocks.POTTED_FERN.defaultBlockState());

        // Vines down the damp corner; mushrooms and ferns among the stilts, on their own soil.
        fill(m, 0, 0, floor, floor + 2, hi, hi, vine(Direction.EAST));
        m.put(new BlockPos(0, floor + 2, 2), vine(Direction.EAST));
        fill(m, 2, 2, floor, floor + 2, hi + 1, hi + 1, vine(Direction.NORTH));
        m.put(new BlockPos(4, floor + 2, hi + 1), vine(Direction.NORTH));
        for (final BlockPos p : new BlockPos[]{new BlockPos(0, 1, 0), new BlockPos(4, 1, 2), new BlockPos(2, 1, 3)}) {
            m.put(p, Blocks.BROWN_MUSHROOM.defaultBlockState());
            m.put(p.below(), Blocks.PODZOL.defaultBlockState());
        }
        for (final BlockPos p : new BlockPos[]{new BlockPos(0, 1, 3), new BlockPos(hi + 1, 1, 1)}) {
            m.put(p, Blocks.FERN.defaultBlockState());
            m.put(p.below(), Blocks.PODZOL.defaultBlockState());
        }

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:podzol");
        return StructureParts.shifted(new Built(m, bes), 0, 2);
    }
}
