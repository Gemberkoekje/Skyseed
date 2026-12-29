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
     * The <b>Fallen Powerline</b> (B18) — a transmission pylon out of service, <em>not a box</em> by nature: four concrete
     * feet carry lattice legs under a sloping cap, and a single mast rises from it to two pairs of arms. The insulators
     * hang under the arms with what is left of the lines (chains), one of them right down to the ground; razor wire keeps
     * climbers off the mast and a warning lantern burns on top. One lower arm has broken off and lies in the grass with a
     * toppled capacitor. The transformer sits on one leg, and the scrap chest, with wire and redstone, stands dry between
     * the feet. Fits any open theme (Meadow / Desert); the theme's {@code mobs} pack (a creeper) lurks in the wreck. Laid
     * out round its anchor at (0, 0), the arms along X, the chest looking to −Z.
     */
    private static Built powerline() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        pylonTower(m, mods);
        pylonArms(m, mods);

        // The transformer on its leg, over a capacitor.
        lay(m, mods, cube(), IE + "concrete", 2, 0, 1);
        lay(m, mods, cube(), IE + "capacitor_hv", 2, 1, 1);
        lay(m, mods, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST),
                IE + "post_transformer", 2, 2, 1);
        // The arm that came down.
        lay(m, mods, cube(), IE + "alu_scaffolding_standard", 0, 1, 3, 1, 1, 3);
        lay(m, mods, Blocks.OAK_FENCE.defaultBlockState(), IE + "alu_fence", 2, 1, 3);
        lay(m, mods, cube(), IE + "capacitor_hv", -1, 1, 3);
        lay(m, mods, Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN), // DOWN = standing on the block below
                IE + "connector_hv", 0, 2, 3);
        lay(m, mods, Blocks.COBBLESTONE.defaultBlockState(), null, 3, 1, 2);
        lay(m, mods, Blocks.COBBLESTONE_SLAB.defaultBlockState(), null, 3, 1, 1);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, 1, 2, 3, 0, 3, 1);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), null, 0, 1, 0);
        bes.put(new BlockPos(0, 1, 0), StructureParts.lootChest(SCRAP));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:gravel");
        return shifted(built(m, bes, mods), 3, 2);
    }

    /** The bare ground, four concrete feet with a lattice leg each, the sloping cap over them, and the mast. */
    private static void pylonTower(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        final BlockState[] ground = {gravel, Blocks.COARSE_DIRT.defaultBlockState(), gravel, gravel};
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) + Math.abs(z) < 4) {
                    lay(m, mods, ground[scatter(x, 0, z, ground.length)], null, x, 0, z);
                }
            }
        }
        for (final int x : new int[]{-1, 1}) {
            for (final int z : new int[]{-1, 1}) {
                lay(m, mods, cube(), IE + "concrete", x, 0, z, x, 1, z);
                lay(m, mods, cube(), IE + "alu_scaffolding_standard", x, 2, z, x, 3, z);
            }
        }
        final Map<BlockPos, BlockState> cap = new HashMap<>();
        steps(cap, Blocks.STONE_STAIRS, 4, 1, (x, z) -> Math.abs(x) <= 1 && Math.abs(z) <= 1, false);
        cap.forEach((p, stair) -> set(m, mods, p, stair, IE + "stairs_alu_scaffolding_standard"));
        for (int y = 4; y <= 10; y++) {
            lay(m, mods, cube(), IE + "alu_scaffolding_standard", 0, y, 0);
        }
        lay(m, mods, Blocks.LANTERN.defaultBlockState(), null, 0, 11, 0);
        final BlockState wire = Blocks.CARVED_PUMPKIN.defaultBlockState();
        lay(m, mods, wire.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), IE + "razor_wire", -1, 5, 0);
        lay(m, mods, wire.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), IE + "razor_wire", 1, 5, 0);
        lay(m, mods, wire.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), IE + "razor_wire", 0, 5, -1);
    }

    /** The two pairs of arms, one arm broken short, with the insulators and the loose ends of the lines under them. */
    private static void pylonArms(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState arm = Blocks.OAK_FENCE.defaultBlockState();
        lay(m, mods, arm, IE + "alu_fence", -3, 10, 0, -2, 10, 0, -1, 10, 0, 1, 10, 0, 2, 10, 0, 3, 10, 0);
        lay(m, mods, arm, IE + "alu_fence", -2, 7, 0, -1, 7, 0, 1, 7, 0);
        lay(m, mods, Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), // UP = hanging from the block above
                IE + "connector_hv", -3, 9, 0, 3, 9, 0, -2, 6, 0);
        for (int y = 3; y <= 8; y++) {
            lay(m, mods, chain(), null, -3, y, 0);
        }
        lay(m, mods, chain(), null, 3, 7, 0, 3, 8, 0, -2, 5, 0);
        lay(m, mods, chain().setValue(BlockStateProperties.AXIS, Direction.Axis.Z), null, -3, 1, 1, -3, 1, 2);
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
