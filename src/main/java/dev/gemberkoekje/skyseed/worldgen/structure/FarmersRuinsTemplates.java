package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>Band 2</b> Farmer's Delight derelict of {@code VARIETYSTRUCTUREPLAN.md} §3 (B24), and the <b>last</b> single-mod
 * Band 2 build — a "rare" surprise building that appears on an ordinary island only when <b>Farmer's Delight</b> is
 * installed: the <b>Overgrown Cook's Homestead</b>, an abandoned kitchen cottage with a garden gone to weeds. Gated
 * {@code requires: ["farmersdelight"]} so it is filtered before any RNG and its modded {@code .nbt} never parses without
 * the mod.
 *
 * <p>Like the Mystical Agriculture plot ({@link MysticalRuinsTemplates}), the shell is vanilla and only the kitchen
 * fittings are modded — a cold stove with its cooking pot, a skillet, a cutting board, wall cabinets, produce crates and
 * the crops (cabbages / tomatoes / onions / rice), authored through the {@code modNames} side-map: a vanilla
 * {@code SMOKER} analog carries the {@code facing} for every appliance/cabinet (Farmer's Delight ignores the extra
 * {@code lit}, defaults its own {@code support}/{@code open} unless the name gives it, as for the skillet); a {@code STONE} analog for the propertyless crates; a
 * {@code WHEAT} analog for the {@code age}-0..7 crops. Those resolve to <b>air</b> without the mod, so — like the AE2 lab —
 * the assertable gametest anchor is the deliberate <b>vanilla shell</b>: the oak-log posts, the cobblestone hearth-chimney
 * jutting broken above the caved roof, the cold campfire hearth, the crafting table and the scrap chest.
 *
 * <p><b>D4 gate-safety (§5).</b> Farmer's Delight is a cooking/quality-of-life mod with <em>no progression gate</em>, so
 * there is nothing to leak — the loot is pure flavour: raw produce, seeds, canvas and rope (a "rotting harvest"), layered
 * via inert {@code add_drop} GLMs, never a rich cooked meal (those need the mod's own cookware anyway).
 *
 * <p><b>Verified Farmer's Delight ids (farmersdelight 1.3.2).</b> {@code stove} (facing+lit), {@code cooking_pot}
 * (facing+support), {@code skillet} (facing+support, {@code true} puts it on a tray), {@code cutting_board} (facing), {@code oak_cabinet} (facing+open) →
 * a {@code SMOKER} facing analog; {@code cabbage_crate}/{@code tomato_crate}/{@code onion_crate} (propertyless) → a
 * {@code STONE} analog; {@code cabbages}/{@code onions} (age 0-7) and {@code tomatoes}/{@code rice}/{@code rice_panicles}
 * (age 0-3) → a {@code WHEAT} analog (ages kept ≤3 for tomatoes/rice so the swapped state parses). <b>Rice always holds a
 * water source</b>, whatever it stands in: put it where a spring belongs.
 */
public final class FarmersRuinsTemplates {
    private FarmersRuinsTemplates() {}

    private static final String FD = "farmersdelight:";
    private static final String SCRAP = "skyseed:chests/cook_homestead";

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("cook_homestead/homestead.nbt"), cooksHomestead());
    }

    /**
     * The <b>Overgrown Cook's Homestead</b> (B24) — a kitchen cottage abandoned to the weeds, <em>not a box</em>: a
     * 5×5 log-and-cobble cabin under a dark, mossy roof whose southeast corner came down, with a broken chimney over a
     * cold hearth. Inside, the Farmer's Delight kitchen (stove + cooking pot, a skillet on the hearth, cabinets with a
     * cutting board, the scrap chest); outside, a brook that springs up under the rice, runs round the corner and under
     * the doorstep, with vegetable beds along the path, a scarecrow, produce crates and a water butt. No mobs — a
     * peaceful, empty homestead. Laid out round its anchor at (0, 0), the door to the south.
     */
    private static Built cooksHomestead() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        cottage(m);
        chimney(m, mods);
        caveIn(m);
        kitchen(m, mods, bes);
        brook(m, mods);
        garden(m, mods);
        weeds(m, mods);

        StructureParts.anchor(m, bes, new BlockPos(0, 0, 0), "minecraft:oak_planks");
        return shifted(built(m, bes, mods), 4, 3);
    }

    /** The whole cottage, as it once was: a cobble foot, oak posts and planks, shutters, a dark roof with an overhang. */
    private static void cottage(Map<BlockPos, BlockState> m) {
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) < 2) {
                    put(m, plank, x, 0, z);
                    continue;
                }
                put(m, oldCobble(x, 0, z), x, 0, z);
                if (Math.abs(x) == Math.abs(z)) {
                    fill(m, x, x, 1, 3, z, z, Blocks.OAK_LOG.defaultBlockState());
                } else {
                    put(m, oldCobble(x, 1, z), x, 1, z);
                    put(m, plank, x, 2, z, x, 3, z);
                }
            }
        }
        for (final int z : new int[]{-2, 2}) { // the gables
            put(m, plank, -1, 4, z, 0, 4, z, 1, 4, z, 0, 5, z);
        }
        for (int z = -3; z <= 3; z++) {
            for (int i = 0; i < 3; i++) {
                put(m, stair(roofing(i - 3, 3 + i, z), Direction.EAST, Half.BOTTOM), i - 3, 3 + i, z);
                put(m, stair(roofing(3 - i, 3 + i, z), Direction.WEST, Half.BOTTOM), 3 - i, 3 + i, z);
            }
            put(m, Blocks.SPRUCE_SLAB.defaultBlockState(), 0, 6, z);
        }
        door(m, Blocks.OAK_DOOR, new BlockPos(0, 1, 2), Direction.NORTH, true);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), 0, 3, 2);
        put(m, Blocks.GLASS_PANE.defaultBlockState(), -1, 2, 2, 1, 2, 2, 0, 4, 2, -2, 2, 0, 0, 2, -2);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH), -2, 2, 3, 2, 2, 3);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.WEST), -3, 2, -1);
    }

    /** Spruce, here and there gone over to moss. */
    private static Block roofing(int x, int y, int z) {
        return scatter(x, y, z, 7) == 0 ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.SPRUCE_STAIRS;
    }

    /** The chimney on the east wall, broken off above the roof, over a cold hearth with the skillet still on it. */
    private static void chimney(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int z = -2; z <= 0; z++) {
            for (int y = 1; y <= 2; y++) {
                put(m, oldCobble(3, y, z), 3, y, z);
            }
        }
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM), 3, 3, -2);
        put(m, stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM), 3, 3, 0);
        for (int y = 3; y <= 6; y++) {
            put(m, oldCobble(3, y, -1), 3, y, -1);
        }
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM), 3, 7, -1);
        put(m, oldCobble(2, 4, -1), 2, 4, -1);
        put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 2, 1, -1);
        fd(m, mods, new BlockPos(2, 2, -1), "skillet[support=true]", Direction.WEST);
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), 2, 3, -1);
    }

    /** The southeast corner came down: roof and wall are gone there, one rafter still lies across. */
    private static void caveIn(Map<BlockPos, BlockState> m) {
        clear(m, 3, 3, 1, 3, 3, 2, 3, 3, 3, 2, 4, 0, 2, 4, 1, 1, 5, 0, 1, 5, 1, 2, 3, 0, 2, 3, 1, 2, 2, 1);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM), 2, 1, 1);
        put(m, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM), 2, 4, 2);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), 1, 1, 0); // a fallen piece of roof
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 3, 1, 1);
    }

    /** The Farmer's Delight kitchen along the back wall, its appliances facing the room. */
    private static void kitchen(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Map<BlockPos, CompoundTag> bes) {
        fd(m, mods, new BlockPos(-1, 1, -1), "stove", Direction.SOUTH);
        fd(m, mods, new BlockPos(-1, 2, -1), "cooking_pot", Direction.SOUTH);   // the pot sits on the stove
        fd(m, mods, new BlockPos(0, 1, -1), "oak_cabinet", Direction.SOUTH);
        fd(m, mods, new BlockPos(0, 2, -1), "cutting_board", Direction.SOUTH);
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), -1, 1, 0);
        fd(m, mods, new BlockPos(-1, 1, 1), "oak_cabinet", Direction.EAST);
        put(m, Blocks.POTTED_RED_MUSHROOM.defaultBlockState(), -1, 2, 1);
        fill(m, -1, 1, 4, 4, 0, 0, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
        put(m, hangingLantern(), 0, 3, 0);
        put(m, Blocks.HANGING_ROOTS.defaultBlockState(), -1, 3, 0);
        put(m, Blocks.COBWEB.defaultBlockState(), 1, 3, -1, -1, 4, 1);
        // The scrap chest on the interior floor — air above so it opens ([[skyseed-structure-chest-openable]]).
        m.put(new BlockPos(1, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(1, 1, 1), StructureParts.lootChest(SCRAP));
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 1; y <= 5; y++) {
                    m.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    /**
     * The brook: Farmer's Delight's rice always holds a water source, so it stands where the brook springs. From there
     * the water runs round the corner and under the doorstep, one level lower with every block.
     */
    private static void brook(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        crop(m, mods, new BlockPos(-3, 0, 1), "rice[supporting=true]", 3);
        crop(m, mods, new BlockPos(-3, 1, 1), "rice_panicles", 2);
        int level = 0;
        for (final int[] c : new int[][]{{-3, 2}, {-3, 3}, {-2, 3}, {-1, 3}, {0, 3}, {1, 3}, {2, 3}}) {
            put(m, Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, ++level), c[0], 0, c[1]);
        }
        put(m, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 1, 3);
        for (final int[] c : new int[][]{{-4, 1}, {-4, 2}, {-4, 3}, {-3, 0}, {3, 3}}) { // its banks
            put(m, scatter(c[0], 0, c[1], 2) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                    c[0], 0, c[1]);
        }
    }

    /** The beds on both sides of the path, watered by the brook, and the scarecrow that still keeps watch. */
    private static void garden(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        put(m, Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7),
                -2, 0, 4, -1, 0, 4, 1, 0, 4, 2, 0, 4, 3, 0, 4);
        crop(m, mods, new BlockPos(-2, 1, 4), "onions", 7);
        crop(m, mods, new BlockPos(-1, 1, 4), "tomatoes", 3);
        crop(m, mods, new BlockPos(1, 1, 4), "cabbages", 5);
        put(m, Blocks.CARROTS.defaultBlockState().setValue(BlockStateProperties.AGE_7, 4), 2, 1, 4);
        crop(m, mods, new BlockPos(3, 1, 4), "cabbages", 7);
        put(m, Blocks.DIRT_PATH.defaultBlockState(), 0, 0, 4, 0, 0, 5);

        put(m, Blocks.COARSE_DIRT.defaultBlockState(), -3, 0, 4);
        put(m, Blocks.OAK_FENCE.defaultBlockState(), -3, 1, 4, -4, 2, 4, -2, 2, 4);
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), -3, 2, 4);
        put(m, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -3, 3, 4);
        linkFences(m);
    }

    /** What was left outside, and what has grown over it since. */
    private static void weeds(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        cube(m, mods, new BlockPos(3, 1, 2), "onion_crate");
        cube(m, mods, new BlockPos(3, 2, 2), "tomato_crate");
        cube(m, mods, new BlockPos(4, 1, 1), "cabbage_crate");
        put(m, waterCauldron(3), -3, 1, 0);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.Z), -1, 1, -3, 0, 1, -3, 1, 1, -3, 0, 2, -3); // firewood
        put(m, vine(Direction.EAST), -3, 1, -2, -3, 2, -2);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), -4, 1, -1, -2, 1, -3, 4, 1, -1, 4, 1, -2);
        put(m, Blocks.FERN.defaultBlockState(), 4, 1, 0);
        put(m, Blocks.AZALEA.defaultBlockState(), -3, 1, -3);
        put(m, Blocks.BROWN_MUSHROOM.defaultBlockState(), 2, 1, -3);
        cube(m, mods, new BlockPos(3, 1, -3), "wild_onions");
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers (mirror of AeRuinsTemplates / MysticalRuinsTemplates).
    // ------------------------------------------------------------------------------------------------------------

    /** A facing Farmer's Delight appliance/cabinet — a SMOKER analog (carries {@code facing}; FD ignores the extra
     *  {@code lit} and defaults its own {@code support}/{@code open}) whose palette Name is swapped to the FD block. */
    private static void fd(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, String id, Direction facing) {
        set(m, mods, p, Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing), FD + id);
    }

    /** A propertyless FD block (a produce crate, a wild crop) — a STONE analog whose palette Name is swapped to the FD block. */
    private static void cube(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, String id) {
        set(m, mods, p, Blocks.STONE.defaultBlockState(), FD + id);
    }

    /** An FD garden crop at {@code age} — a WHEAT analog whose palette Name is swapped to the FD crop. */
    private static void crop(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, String id, int age) {
        set(m, mods, p, Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7, age), FD + id);
    }

    private static void set(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, BlockState analog, String id) {
        m.put(p, analog);
        if (id != null) {
            mods.put(p, id);
        } else {
            mods.remove(p);
        }
    }

    /** Finish a build: a jigsaw cell must never carry a mod palette name, so strip mod ids from every jigsaw cell. */
    private static Built built(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Map<BlockPos, String> mods) {
        mods.keySet().removeIf(p -> m.get(p) != null && m.get(p).is(Blocks.JIGSAW));
        return new Built(m, bes, Map.of(), mods);
    }
}
