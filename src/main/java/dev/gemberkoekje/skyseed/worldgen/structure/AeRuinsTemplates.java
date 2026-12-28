package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>Band 2</b> Applied Energistics 2 derelict of {@code VARIETYSTRUCTUREPLAN.md} §3 (B19) — a single-mod "rare"
 * surprise building that appears on an ordinary island only when <b>Applied Energistics 2</b> is installed: the
 * <b>Gutted AE2 Lab</b>. Like the Create/IE batches ({@link CreateRuinsTemplates} / {@link IeRuinsTemplates}), the modded
 * blocks are authored with the {@code modNames} side-map (a vanilla analog carries the property serialisation; the
 * emitted {@code .nbt} palette {@code Name} is swapped to the real {@code ae2:} id — see {@link StructureWriter}). Gated
 * {@code requires: ["ae2"]} so it is filtered before any RNG and its modded {@code .nbt} never parses without AE2.
 *
 * <p><b>D4 gate-safety — the sharpest in the catalog.</b> AE2's endgame is gated on <em>sky stone</em> (→ the ME
 * Controller) and the four <em>inscriber presses</em> (→ processors), both effectively meteorite-island-only (see
 * {@code PLANOFPLANS.md} / [[skyseed-ae2-curated-set]]). So this build places <b>NO</b> {@code sky_stone_*} block (harvestable
 * ⇒ sky stone ⇒ a Controller, breaking the gate), <b>NO</b> {@code ae2:controller}, and its loot carries <b>NO</b>
 * press/processor/sky-stone. It is built only from <em>certus-quartz / fluix</em> cubes (mid-game, renewable, not gating)
 * and shows an <em>empty</em> controller pit — the valuable core ripped out — the literal "all the interesting bits are
 * missing" D4 aesthetic. Loot = the inert-safe {@code skyseed:chests/ae2_scrap} vanilla table + {@code add_drop} GLMs
 * layering a token certus/fluix crystal.
 *
 * <p><b>Verified AE2 ids (appliedenergistics2 19.2.17).</b> Propertyless full cubes → a {@code STONE} analog:
 * {@code smooth_quartz_block}, {@code chiseled_quartz_block}, {@code cut_quartz_block}, {@code quartz_bricks},
 * {@code fluix_block}; {@code quartz_glass} → {@code GLASS}. {@code quartz_pillar} has an {@code axis}, the stairs, slabs and
 * {@code fluix_wall} have the properties of the vanilla ones, and {@code quartz_fixture} and the quartz buds a six-way
 * {@code facing} → {@code END_ROD}. The conduits are vanilla {@code END_ROD} stand-ins (AE2's real cable is a
 * {@code cable_bus} multipart, not a plain blockstate). Without AE2 all of it is air, so the <b>vanilla</b> parts — the dark
 * deepslate plinth, door frame and dome ribs, the mount, the conduits, the chest — are what the gametest can look for.
 */
public final class AeRuinsTemplates {
    private AeRuinsTemplates() {}

    private static final String AE = "ae2:";
    private static final String SCRAP = "skyseed:chests/ae2_scrap";

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("ae2_lab/lab.nbt"), guttedLab());
    }

    /**
     * The <b>Gutted AE2 Lab</b> (B19) — a round networking lab stripped for parts, <em>not a box</em>: certus pillars and glass
     * on a dark plinth, under a glass dome with dark ribs and an antenna. The south-east corner has come down. In the middle
     * of the back stands the <em>empty cradle</em>: a scorched mount under a gantry, with four conduits that point at the
     * place where the ME Controller was. The racks along the wall are bare, a lamp still burns on the bench by the scrap
     * chest, and quartz grows back on the rubble. Fits Rocky / Ancient; the theme's {@code mobs} pack (a zombie) shambles it.
     * Laid out round its anchor at (0, 0), its front to −Z.
     */
    private static Built guttedLab() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        labWalls(m, mods);
        labDome(m, mods);
        labCradle(m, mods);
        labRoom(m, mods);

        final BlockPos chest = new BlockPos(3, 1, -1);
        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), null, 3, 1, -1);
        bes.put(chest, StructureParts.lootChest(SCRAP));
        StructureParts.anchor(m, bes, BlockPos.ZERO, AE + "smooth_quartz_block");
        return shifted(built(m, bes, mods), 5, 5);
    }

    /** Whether {@code (x, z)} is on the eight-sided floor that is {@code r} blocks from its middle to a flat side and at most
     *  {@code sum} steps from it. */
    private static boolean octagon(int x, int z, int r, int sum) {
        return Math.abs(x) <= r && Math.abs(z) <= r && Math.abs(x) + Math.abs(z) <= sum;
    }

    /** Whether {@code (x, z)} is on the edge of that floor. */
    private static boolean edge(int x, int z, int r, int sum) {
        return octagon(x, z, r, sum) && !(octagon(x - 1, z, r, sum) && octagon(x + 1, z, r, sum)
                && octagon(x, z - 1, r, sum) && octagon(x, z + 1, r, sum));
    }

    /** The corner that came down: the south-east one. */
    private static boolean fallen(int x, int z) {
        return x > 0 && z > 0;
    }

    /** The floor in rings, the walls — a dark plinth, pillars with glass between them, a beam — and the door in its frame. */
    private static void labWalls(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState tiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
        final BlockState polished = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (!octagon(x, z, 4, 6)) {
                    continue;
                }
                if (!edge(x, z, 4, 6)) {
                    lay(m, mods, cube(), AE + (edge(x, z, 3, 5) ? "cut_quartz_block" : "smooth_quartz_block"), x, 0, z);
                    continue;
                }
                final int side = Math.min(Math.abs(x), Math.abs(z));
                lay(m, mods, tiles, null, x, 0, z);
                lay(m, mods, side > 1 ? polished : tiles, null, x, 1, z);
                for (int y = 2; y <= (fallen(x, z) ? 4 - side : 4); y++) {
                    if (y == 4) {
                        lay(m, mods, cube(), AE + (side == 0 ? "fluix_block" : "cut_quartz_block"), x, y, z);
                    } else if (side < 2) {
                        lay(m, mods, Blocks.GLASS.defaultBlockState(), AE + "quartz_glass", x, y, z);
                    } else {
                        lay(m, mods, side == 2 ? pillar() : cube(), AE + (side == 2 ? "quartz_pillar" : "quartz_bricks"), x, y, z);
                    }
                }
            }
        }
        for (int x = -1; x <= 1; x++) {
            lay(m, mods, polished, null, x, 1, -4, x, 2, -4, x, 3, -4);
        }
        lay(m, mods, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), null, 0, 3, -4);
        lay(m, mods, polished, null, 0, 0, -4, 0, 0, -5);
        clear(m, 0, 1, -4, 0, 2, -4);
    }

    /** The dark eaves, a step of smooth quartz, and the glass dome between its four ribs, with fluix and the antenna on top. */
    private static void labDome(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState rib = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        final BlockState glass = Blocks.GLASS.defaultBlockState();
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            final BlockState eaves = stair(Blocks.DEEPSLATE_TILE_STAIRS, side.getOpposite(), Half.TOP);
            for (int i = -2; i <= 2; i++) {
                final int x = side.getAxis() == Direction.Axis.X ? 5 * side.getStepX() : i;
                final int z = side.getAxis() == Direction.Axis.X ? i : 5 * side.getStepZ();
                if (!fallen(x, z)) {
                    lay(m, mods, eaves, null, x, 4, z);
                }
            }
        }
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.EAST, Half.TOP), null, -4, 4, -3, -4, 4, 3);
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH, Half.TOP), null, -3, 4, -4, 3, 4, -4);
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.WEST, Half.TOP), null, 4, 4, -3);
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH, Half.TOP), null, -3, 4, 4);

        final Map<BlockPos, BlockState> course = new HashMap<>();
        steps(course, Blocks.QUARTZ_STAIRS, 5, 4, (x, z) -> octagon(x, z, 4, 6), false);
        course.forEach((p, step) -> {
            if (p.getX() == 0 || p.getZ() == 0) {
                set(m, mods, p, stair(Blocks.POLISHED_DEEPSLATE_STAIRS, step.getValue(StairBlock.FACING), Half.BOTTOM), null);
            } else if (!fallen(p.getX(), p.getZ())) {
                set(m, mods, p, step, AE + "smooth_quartz_stairs");
            }
        });
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                final boolean onRib = x == 0 || z == 0;
                if (fallen(x, z)) {
                    continue;
                }
                if (edge(x, z, 3, 5)) {
                    lay(m, mods, onRib ? rib : glass, onRib ? null : AE + "quartz_glass", x, 6, z);
                }
                if (edge(x, z, 2, 3)) {
                    lay(m, mods, onRib ? rib : glass, onRib ? null : AE + "quartz_glass", x, 7, z);
                }
                if (octagon(x, z, 1, 2)) {
                    lay(m, mods, onRib ? Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState() : glass,
                            onRib ? null : AE + "quartz_glass", x, 8, z);
                }
            }
        }
        lay(m, mods, cube(), AE + "fluix_block", 0, 8, 0);
        lay(m, mods, Blocks.COBBLESTONE_WALL.defaultBlockState(), AE + "fluix_wall", 0, 9, 0);
        lay(m, mods, rod(Direction.UP), null, 0, 10, 0);
        lay(m, mods, Blocks.LIGHTNING_ROD.defaultBlockState(), null, 0, 11, 0);
    }

    /** The empty cradle — gate-safe: NO {@code ae2:controller}, NO {@code sky_stone_*}. */
    private static void labCradle(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, Blocks.DEEPSLATE.defaultBlockState(), null, 0, 0, 2, 0, 1, 2);
        lay(m, mods, Blocks.DEEPSLATE_TILES.defaultBlockState(), null, 0, 0, 1, 0, 0, 3, -1, 0, 2, 1, 0, 2);
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.EAST, Half.BOTTOM), null, -1, 1, 2);
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.WEST, Half.BOTTOM), null, 1, 1, 2);
        lay(m, mods, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH, Half.BOTTOM), null, 0, 1, 3);
        lay(m, mods, pillar(), AE + "quartz_pillar", -2, 1, 2, -2, 2, 2, -2, 3, 2, 2, 1, 2, 2, 2, 2, 2, 3, 2);
        lay(m, mods, cube(), AE + "cut_quartz_block", -2, 4, 2, -1, 4, 2, 1, 4, 2, 2, 4, 2);
        lay(m, mods, cube(), AE + "chiseled_quartz_block", 0, 4, 2);
        lay(m, mods, rod(Direction.EAST), null, -1, 2, 2);
        lay(m, mods, rod(Direction.WEST), null, 1, 2, 2);
        lay(m, mods, rod(Direction.DOWN), null, 0, 3, 2);
        lay(m, mods, rod(Direction.NORTH), null, 0, 2, 3);
    }

    /** The bare racks on the west side, the bench on the east side, and what came down with the corner. */
    private static void labRoom(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState slab = Blocks.QUARTZ_SLAB.defaultBlockState();
        lay(m, mods, cube(), AE + "chiseled_quartz_block", -3, 1, -1, -3, 2, -1, -3, 1, 1, -3, 2, 1);
        lay(m, mods, topSlab(Blocks.QUARTZ_SLAB), AE + "smooth_quartz_slab", -3, 1, 0, 3, 1, 0);
        lay(m, mods, slab, AE + "smooth_quartz_slab", -3, 3, -1, -3, 3, 1);
        lay(m, mods, rod(Direction.SOUTH), null, -3, 3, 0);
        lay(m, mods, rod(Direction.UP), AE + "quartz_fixture", 3, 2, 0);
        lay(m, mods, rod(Direction.SOUTH), AE + "quartz_fixture", -1, 3, -3);

        lay(m, mods, slab, AE + "cut_quartz_slab", 2, 1, -3, 3, 1, 1);
        lay(m, mods, stair(Blocks.QUARTZ_STAIRS, Direction.NORTH, Half.BOTTOM), AE + "smooth_quartz_stairs", 2, 1, 3);
        lay(m, mods, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), null, 3, 1, 2, 4, 1, 3, 4, 0, 3);
        lay(m, mods, stair(Blocks.COBBLED_DEEPSLATE_STAIRS, Direction.NORTH, Half.BOTTOM), null, 3, 1, 4);
        lay(m, mods, rod(Direction.UP), AE + "quartz_cluster", 3, 2, 3);
        lay(m, mods, rod(Direction.UP), AE + "medium_quartz_bud", 3, 2, 2);
        lay(m, mods, rod(Direction.UP), AE + "small_quartz_bud", -3, 1, -2);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, -3, 4, 1, -2, 3, 3, 3, 3, -2);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers (mirror of Create/IeRuinsTemplates).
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

    /** A propertyless full-cube analog (for AE2's quartz/fluix blocks — no blockstate properties). */
    private static BlockState cube() {
        return Blocks.STONE.defaultBlockState();
    }

    private static BlockState pillar() {
        return Blocks.QUARTZ_PILLAR.defaultBlockState();
    }

    /** An end rod: a conduit, or the analog of a small AE2 block that sits on a wall or a floor. */
    private static BlockState rod(Direction facing) {
        return Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, facing);
    }

    /** Finish a build: a jigsaw cell must never carry a mod palette name, so strip mod ids from every jigsaw cell. */
    private static Built built(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Map<BlockPos, String> mods) {
        mods.keySet().removeIf(p -> m.get(p) != null && m.get(p).is(Blocks.JIGSAW));
        return new Built(m, bes, Map.of(), mods);
    }
}
