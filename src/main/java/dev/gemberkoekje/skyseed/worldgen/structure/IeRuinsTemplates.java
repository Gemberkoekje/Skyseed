package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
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
 * The <b>Band 2</b> Immersive Engineering derelicts of {@code VARIETYSTRUCTUREPLAN.md} §3 (B17–B18) — single-mod "rare"
 * surprise buildings that appear on an ordinary island only when <b>Immersive Engineering</b> is installed: a
 * dilapidated factory and a fallen powerline pylon. Like the Create batch ({@link CreateRuinsTemplates}), the modded
 * machinery is authored with the {@code modNames} side-map (a vanilla analog carries the property serialisation; the
 * emitted {@code .nbt} palette {@code Name} is swapped to the real {@code immersiveengineering:} id — see
 * {@link StructureWriter}). Gated {@code requires: ["immersiveengineering"]} so it is filtered before any RNG and its
 * modded {@code .nbt} never parses without IE.
 *
 * <p><b>Testable vanilla shell.</b> IE builds are mostly mod blocks, which resolve to AIR without IE (the gametest
 * classpath). So each build deliberately carries a <em>vanilla</em> ruin shell — cobblestone rubble/footings, a lantern,
 * cobwebs, the loot chest — both as derelict clutter and as the anchors the assembly gametests assert on. Loot is the
 * inert-safe {@code skyseed:chests/ie_scrap} vanilla table + an {@code add_drop} GLM layering a token IE scrap
 * (component/plate/wire) — reward-bearing (D3) yet gate-safe (D4: never a working multiblock or high-tier blueprint).
 *
 * <p><b>Verified IE ids (immersiveengineering 12.4.2).</b> Propertyless full cubes ({@code concrete*},
 * {@code sheetmetal_*}, {@code storage_*}, {@code crate}, {@code reinforced_crate}, {@code treated_wood_*},
 * {@code clinker_brick}, {@code insulating_glass}, {@code radiator}, {@code light_engineering},
 * {@code alu_post}, {@code *_scaffolding_standard}, {@code capacitor_hv}, {@code metal_barrel}) → a {@code STONE}
 * analog; {@code alu_fence}/{@code steel_fence} → an {@code OAK_FENCE} (vanilla {@code FenceBlock}) analog;
 * {@code stairs_clinker_brick} → {@code BRICK_STAIRS}; the six-way {@code facing} of {@code connector_hv} → {@code END_ROD};
 * the horizontal {@code facing} of {@code conveyor_basic} (where the belt runs to), {@code post_transformer} and
 * {@code razor_wire} → {@code CARVED_PUMPKIN}. An {@code alu_post} is one part of a post four blocks high.
 */
public final class IeRuinsTemplates {
    private IeRuinsTemplates() {}

    private static final String IE = "immersiveengineering:";
    private static final String SCRAP = "skyseed:chests/ie_scrap";

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("ie_factory/factory.nbt"), factory());
        writeIfAbsent(base.resolve("powerline/pylon.nbt"), powerline());
    }

    /**
     * The <b>Dilapidated IE Factory</b> (B17) — a hall gone to rust, <em>not a box</em>: brick between concrete pillars on a
     * concrete plinth, under a sawtooth roof of copper with green glass in its steep sides, and next to it a brick chimney with
     * its top broken off. Inside, a conveyor belt still runs under a press to the crates (it needs no power), and a furnace
     * stands at the foot of the chimney, with a barrel, a capacitor and the scrap chest beside it. A mast with three
     * connectors stands behind the hall, and its north-east corner is torn open. Fits Rocky / Badlands; the theme's
     * {@code mobs} pack (a pair of zombies) shambles the floor. Laid out round its anchor at (0, 0), its front to −Z.
     */
    private static Built factory() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        factoryWalls(m, mods);
        factoryRoof(m, mods);
        factoryChimney(m, mods);
        factoryLine(m, mods);
        factoryCollapse(m, mods);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), null, 3, 1, -1);
        bes.put(new BlockPos(3, 1, -1), StructureParts.lootChest(SCRAP));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, IE + "concrete");
        return shifted(built(m, bes, mods), 4, 4);
    }

    /** The floor and the walls: a concrete plinth, brick between concrete pillars, bars in the windows and an open front. */
    private static void factoryWalls(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -4; x <= 4; x++) {
            for (int z = -3; z <= 3; z++) {
                lay(m, mods, cube(), IE + ((x + z) % 2 == 0 ? "concrete" : "concrete_tile"), x, 0, z);
                if (Math.abs(x) < 4 && Math.abs(z) < 3 || z == -3 && Math.abs(x) < 2) {
                    continue;
                }
                final boolean post = Math.abs(z) == 3 && (Math.abs(x) == 4 || Math.abs(x) == 2);
                lay(m, mods, cube(), post ? IE + "concrete_pillar" : plinth(x, 1, z), x, 1, z);
                lay(m, mods, cube(), IE + (post ? "concrete_pillar" : "clinker_brick"), x, 2, z, x, 3, z);
            }
        }
        lay(m, mods, cube(), IE + "concrete", -1, 0, -4, 0, 0, -4, 1, 0, -4);
        final BlockState bars = Blocks.IRON_BARS.defaultBlockState();
        for (int i = -1; i <= 1; i++) {
            lay(m, mods, bars, null, -4, 2, i, -4, 3, i, 4, 2, i, 4, 3, i, i, 3, 3);
        }
        lay(m, mods, bars, null, -3, 2, -3, 3, 2, -3);
    }

    /** Three teeth: each a glass side to the west, closed with steel at both ends, and a slope of copper down to the east. */
    private static void factoryRoof(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int tooth = -4; tooth <= 2; tooth += 3) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(z) == 3) {
                    lay(m, mods, cube(), IE + "sheetmetal_steel", tooth, 4, z, tooth, 5, z, tooth + 1, 4, z);
                } else {
                    lay(m, mods, cube(), IE + "insulating_glass", tooth, 4, z, tooth, 5, z);
                }
            }
            for (int z = -4; z <= 4; z++) {
                for (int i = 0; i < 3; i++) {
                    final boolean weathered = scatter(tooth + i, 3, z, 5) % 3 == 0;
                    lay(m, mods, stair(weathered ? Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS : Blocks.WAXED_CUT_COPPER_STAIRS,
                            Direction.WEST, Half.BOTTOM), null, tooth + i, 6 - i, z);
                }
            }
        }
    }

    /** The chimney against the back wall: a square stack with a shoulder, and a slimmer top that has lost its east side. */
    private static void factoryChimney(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final int cx = 2;
        final int cz = 3;
        m.keySet().removeIf(p -> p.getY() > 0 && Math.abs(p.getX() - cx) <= 1 && Math.abs(p.getZ() - cz) <= 1);
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                final boolean corner = x != cx && z != cz;
                final int height = corner ? 7 : x == cx && z == cz ? 9 : x > cx ? 11 : z < cz ? 12 : 13;
                for (int y = 1; y <= height; y++) {
                    lay(m, mods, cube(), y <= 2 ? plinth(x, y, z) : IE + (y == 6 || y == 11 ? "concrete" : "clinker_brick"), x, y, z);
                }
                if (corner) {
                    set(m, mods, new BlockPos(x, 8, z), hipRoofStair(Blocks.BRICK_STAIRS, x, z, cx - 1, cx + 1, cz - 1, cz + 1),
                            IE + "stairs_clinker_brick");
                }
            }
        }
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), IE + "stairs_clinker_brick", cx + 1, 12, cz, cx, 13, cz - 1);
    }

    /** Along the back wall the belt runs under the press to the crates; beside it the furnace, the stores and the light; and
     *  behind the hall the mast with its connectors. */
    private static void factoryLine(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST),
                IE + "conveyor_basic", -2, 1, 2, -1, 1, 2, 0, 1, 2);
        lay(m, mods, Blocks.PISTON.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN), null, -1, 3, 2);
        lay(m, mods, cube(), IE + "steel_scaffolding_standard", -1, 4, 2);
        lay(m, mods, cube(), IE + "crate", -3, 1, 2, -3, 2, 2, -3, 1, -4);
        lay(m, mods, cube(), IE + "reinforced_crate", -3, 1, 1);

        lay(m, mods, Blocks.BLAST_FURNACE.defaultBlockState(), null, 2, 1, 2);
        lay(m, mods, cube(), IE + "radiator", 2, 2, 2);
        lay(m, mods, cube(), IE + "metal_barrel", 3, 1, 1);
        lay(m, mods, cube(), IE + "light_engineering", 3, 2, 1);
        lay(m, mods, cube(), IE + "capacitor_hv", 3, 1, 0);
        lay(m, mods, chain(), null, 0, 4, 0);
        lay(m, mods, hangingLantern(), null, 0, 3, 0);

        for (int y = 1; y <= 8; y++) {
            lay(m, mods, cube(), IE + "steel_scaffolding_standard", -2, y, 4);
        }
        lay(m, mods, Blocks.OAK_FENCE.defaultBlockState(), IE + "steel_fence", -4, 8, 4, -3, 8, 4, -1, 8, 4, 0, 8, 4);
        lay(m, mods, Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN), // DOWN = standing on the block below
                IE + "connector_hv", -4, 9, 4, -2, 9, 4, 0, 9, 4);
    }

    /** The north-east corner, torn open, with what fell from it, and webs. */
    private static void factoryCollapse(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        clear(m, 4, 3, -3, 4, 3, -2, 4, 2, -2, 4, 3, -1, 4, 2, -1, 3, 3, -3, 2, 5, -3, 2, 6, -4, 2, 6, -3, 3, 5, -4,
                3, 5, -3, 3, 5, -2, 4, 4, -4, 4, 4, -3, 4, 4, -2, 4, 4, -1, 3, 4, -3, 3, 5, -1, 2, 5, -2, 2, 6, -2);
        lay(m, mods, cube(), IE + "concrete", 4, 2, -3);
        lay(m, mods, Blocks.BRICK_SLAB.defaultBlockState(), null, 3, 2, -3);
        lay(m, mods, stair(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, Direction.SOUTH, Half.BOTTOM), null, 3, 1, -2);
        lay(m, mods, stair(Blocks.WAXED_CUT_COPPER_STAIRS, Direction.EAST, Half.BOTTOM), null, 3, 1, -4);
        lay(m, mods, Blocks.COBBLESTONE.defaultBlockState(), null, 2, 1, -2);
        lay(m, mods, Blocks.COBBLESTONE_SLAB.defaultBlockState(), null, 2, 1, -4, -2, 1, -4);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, -3, 3, -2, 1, 3, 2, 3, 3, -1, -3, 3, 1);
    }

    /** The concrete brick at the foot of the walls, some of it cracked. */
    private static String plinth(int x, int y, int z) {
        return IE + (scatter(x, y, z, 3) == 0 ? "concrete_brick_cracked" : "concrete_brick");
    }

    /**
     * The <b>Fallen Powerline</b> (B18) — a toppled transmission pylon, <em>not a box</em> by nature: a lattice
     * alu-scaffolding mast on a cobble footing, cross-arms of alu-fence hung with HV connectors + razor wire, a
     * transformer husk at its foot — and a whole span <em>snapped off and lying across the ground</em> (a run of
     * scaffolding, a toppled capacitor "transformer", scattered connectors + wire). A warning lantern, cobblestone
     * rubble and cobwebs are the vanilla clutter; the scrap chest holds wire/redstone. Fits any open theme (Meadow /
     * Rocky); the theme's {@code mobs} pack (a creeper) lurks in the wreck.
     */
    private static Built powerline() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        // Cobble footings under the mast (vanilla base).
        for (final int[] c : new int[][]{{1, 1}, {2, 1}, {3, 1}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.COBBLESTONE.defaultBlockState());
        }
        // The lattice mast: alu-scaffolding stacked five tall at (2, *, 1).
        for (int y = 1; y <= 5; y++) {
            set(m, mods, new BlockPos(2, y, 1), cube(), IE + "alu_scaffolding_standard");
        }
        // Two cross-arms of alu-fence: a lower arm (y3) and a wide upper arm (y5), the mast top splitting the upper arm.
        for (final int[] a : new int[][]{{1, 3}, {3, 3}}) {
            set(m, mods, new BlockPos(a[0], a[1], 1), Blocks.OAK_FENCE.defaultBlockState(), IE + "alu_fence");
        }
        for (final int ax : new int[]{0, 1, 3, 4}) {
            set(m, mods, new BlockPos(ax, 5, 1), Blocks.OAK_FENCE.defaultBlockState(), IE + "alu_fence");
        }
        // HV connectors (the insulators) on the arm tips + razor wire draped over the top.
        set(m, mods, new BlockPos(0, 6, 1), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN), IE + "connector_hv"); // DOWN = mounted on the block below, dish up (facing=up would flip it upside-down)
        set(m, mods, new BlockPos(4, 6, 1), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN), IE + "connector_hv"); // DOWN = mounted on the block below, dish up (facing=up would flip it upside-down)
        set(m, mods, new BlockPos(1, 6, 1), Blocks.CARVED_PUMPKIN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), IE + "razor_wire");
        set(m, mods, new BlockPos(3, 6, 1), Blocks.CARVED_PUMPKIN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), IE + "razor_wire");
        // The transformer at the mast foot — a post-transformer husk + a capacitor.
        set(m, mods, new BlockPos(3, 1, 1), Blocks.CARVED_PUMPKIN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), IE + "post_transformer");
        set(m, mods, new BlockPos(1, 1, 1), cube(), IE + "capacitor_hv");

        // THE FALLEN SPAN, snapped off and lying across the ground toward z4: a run of scaffolding, a toppled
        // capacitor "transformer", scattered connectors + razor wire.
        set(m, mods, new BlockPos(2, 1, 3), cube(), IE + "alu_scaffolding_standard");
        set(m, mods, new BlockPos(2, 1, 4), cube(), IE + "alu_scaffolding_standard");
        set(m, mods, new BlockPos(1, 1, 4), cube(), IE + "capacitor_hv"); // the toppled transformer
        set(m, mods, new BlockPos(1, 1, 3), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN), IE + "connector_hv"); // DOWN = mounted on the block below, dish up (facing=up would flip it upside-down)
        set(m, mods, new BlockPos(3, 1, 4), Blocks.CARVED_PUMPKIN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), IE + "razor_wire");

        // Vanilla ruin clutter (+ the gametest's assertable shell): a warning lantern atop the mast, cobblestone rubble,
        // cobwebs, and the wire/redstone scrap chest on open ground (air above at (4,2,4)).
        m.put(new BlockPos(2, 6, 1), Blocks.LANTERN.defaultBlockState());
        m.put(new BlockPos(0, 1, 4), Blocks.COBBLESTONE.defaultBlockState());
        m.put(new BlockPos(0, 1, 3), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(2, 2, 4), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(4, 1, 4), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(4, 1, 4), StructureParts.lootChest(SCRAP));

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:cobblestone");
        return built(m, bes, mods);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers (mirror of CreateRuinsTemplates).
    // ------------------------------------------------------------------------------------------------------------

    /** {@link #set} at every x, y, z triple in {@code cells}; {@code id} is {@code null} for a vanilla block. */
    private static void lay(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockState analog, String id, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            set(m, mods, new BlockPos(cells[i], cells[i + 1], cells[i + 2]), analog, id);
        }
    }

    private static void set(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, BlockState analog, String id) {
        m.put(p, analog);
        if (id != null) {
            mods.put(p, id);
        } else {
            mods.remove(p);
        }
    }

    /** A propertyless full-cube analog (for IE's concrete/sheetmetal/storage/crate/post blocks — no properties). */
    private static BlockState cube() {
        return Blocks.STONE.defaultBlockState();
    }

    /** Finish a build: a jigsaw cell must never carry a mod palette name, so strip mod ids from every jigsaw cell. */
    private static Built built(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Map<BlockPos, String> mods) {
        mods.keySet().removeIf(p -> m.get(p) != null && m.get(p).is(Blocks.JIGSAW));
        return new Built(m, bes, Map.of(), mods);
    }
}
