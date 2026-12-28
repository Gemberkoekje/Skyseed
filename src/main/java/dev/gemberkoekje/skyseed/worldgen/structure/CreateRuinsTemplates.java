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
 * The <b>Band 2</b> Create derelicts of {@code VARIETYSTRUCTUREPLAN.md} §3 — the single-mod "rare" surprise buildings
 * that appear on an ordinary island only when <b>Create</b> is installed: a broken windmill, a derelict watermill, an
 * abandoned train shed, a rusted drill rig. Each is a small no-box single-piece jigsaw (see [[skyseed-no-boxes]]) whose
 * <em>machinery</em> is authored with the {@code modNames} side-map: a vanilla <b>analog</b> {@link BlockState} carries
 * the shape/property serialisation while the emitted {@code .nbt} palette {@code Name} is swapped to the real
 * {@code create:} id (the same trick the BWG villages use — see {@link BwgVillageTemplates} / {@link StructureWriter}).
 *
 * <p><b>Inert without Create.</b> The theme entry gates each build on {@code requires: ["create"]}
 * ({@link dev.gemberkoekje.skyseed.worldgen.theme.RareStructure}), so it is filtered out before any RNG when Create is
 * absent and its {@code create:}-id {@code .nbt} is never parsed. If it ever were, an unknown block id resolves to AIR,
 * so the assembly gametests assert on the <em>vanilla</em> shell (stone, wool, rail, scaffolding, chests) — the Create
 * blocks vanish without the mod. Loot is a curated vanilla-scrap table ({@code skyseed:chests/create_scrap}) plus an
 * inert-safe {@code add_drop} GLM injecting a token Create item, so the reward is real (D3) but gate-safe (D4).
 *
 * <p><b>Verified Create ids (create 6.0.10).</b> Propertyless full cubes ({@code andesite_casing}, {@code brass_casing},
 * {@code copper_casing}, {@code millstone}) map to a {@code STONE} analog; the six-way {@code facing} of
 * {@code water_wheel} / {@code mechanical_drill} to {@code END_ROD}; the horizontal {@code facing} of
 * {@code mechanical_press} to {@code CARVED_PUMPKIN}; the {@code axis} of {@code shaft} / {@code cogwheel} to a log; the
 * six-way {@code facing} of {@code white_sail} / {@code sail_frame} to {@code END_ROD}. A subset of properties is fine — the drill omits {@code waterlogged}, which defaults to false on load.
 */
public final class CreateRuinsTemplates {
    private CreateRuinsTemplates() {}

    private static final String CREATE = "create:";
    private static final String SCRAP = "skyseed:chests/create_scrap";

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("windmill/mill.nbt"), windmill());
        writeIfAbsent(base.resolve("watermill/mill.nbt"), watermill());
        writeIfAbsent(base.resolve("train_shed/shed.nbt"), trainShed());
        writeIfAbsent(base.resolve("drill_rig/rig.nbt"), drillRig());
    }

    /**
     * The <b>Broken Windmill</b> (B13) — a tower mill fallen still, <em>not a box</em>: an eight-sided stone stump, wide at
     * the foot and tapering to a narrower tower, under a wooden cap that hangs out over it. Four arms of fence stand in one
     * plane before the door, hung with Create's own sails; one has broken off and lies in the grass. A corner of the tower
     * and its cap has fallen in, and ivy climbs the back. Below are hay, a machine with its cogwheel and a ladder; above, on
     * the grinding floor, the millstone under its shaft and the chest of kinetic scrap. Fits the grass themes (Meadow /
     * Hamlet); the theme's {@code mobs} pack (a zombie) haunts it. Laid out round its anchor at (0, 0), its front to −Z.
     */
    private static Built windmill() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        millTower(m);
        millCap(m);
        millCollapse(m);
        millSails(m, mods);

        // The ground floor: a post with the ladder, hay, and a machine with its cogwheel. The middle stays free.
        final BlockState web = Blocks.COBWEB.defaultBlockState();
        fill(m, -1, -1, 1, 3, 2, 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
        fill(m, -1, -1, 1, 4, 1, 1, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 0, 1, 2, 1, 1, 2);
        set(m, mods, new BlockPos(2, 1, 1), cube(), CREATE + "andesite_casing");
        set(m, mods, new BlockPos(2, 2, 1), shaft(Direction.Axis.Y), CREATE + "cogwheel");
        put(m, hangingLantern(), 0, 3, 0);
        put(m, web, 1, 2, 2, -2, 3, -1);

        // The grinding floor: the millstone under the shaft that comes down from the axle, and the chest of scrap.
        set(m, mods, new BlockPos(0, 5, 0), cube(), CREATE + "millstone");
        set(m, mods, new BlockPos(0, 6, 0), shaft(Direction.Axis.Y), CREATE + "shaft");
        set(m, mods, new BlockPos(0, 7, 0), cube(), CREATE + "andesite_casing");
        final BlockPos chest = new BlockPos(1, 5, 1);
        m.put(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(chest, StructureParts.lootChest(SCRAP));
        put(m, web, -1, 7, -1, 1, 8, -1);

        linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:stone_bricks");
        return shifted(built(m, bes, mods), 4, 4);
    }

    /** Whether {@code (x, z)} is in the wall of the eight-sided tower that is {@code r} blocks from its middle to a flat side. */
    private static boolean onEightSides(int x, int z, int r) {
        final int ax = Math.abs(x);
        final int az = Math.abs(z);
        return Math.max(ax, az) == r && ax + az <= r + 1 || ax < r && az < r && ax + az == r + 1;
    }

    /** The stump: a foot three courses high, a slope of stairs on it, and the narrower tower with the grinding floor. */
    private static void millTower(Map<BlockPos, BlockState> m) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) + Math.abs(z) <= 4) {
                    m.put(new BlockPos(x, 0, z), scatter(x, 0, z, 4) == 0 ? Blocks.ANDESITE.defaultBlockState() : millBrick(x, 0, z));
                }
                if (onEightSides(x, z, 3)) {
                    for (int y = 1; y <= 3; y++) {
                        m.put(new BlockPos(x, y, z), millBrick(x, y, z));
                    }
                    final Direction in = z == -3 ? Direction.SOUTH : z == 3 ? Direction.NORTH : x == -3 ? Direction.EAST : Direction.WEST;
                    m.put(new BlockPos(x, 4, z), Math.max(Math.abs(x), Math.abs(z)) == 3
                            ? stair(Blocks.STONE_BRICK_STAIRS, in, Half.BOTTOM) : Blocks.STONE_BRICK_SLAB.defaultBlockState());
                }
                if (onEightSides(x, z, 2)) {
                    for (int y = 4; y <= 8; y++) {
                        m.put(new BlockPos(x, y, z), millBrick(x, y, z));
                    }
                }
            }
        }
        fill(m, -1, 1, 4, 4, -1, 1, Blocks.SPRUCE_PLANKS.defaultBlockState());
        clear(m, 0, 1, -3, 0, 2, -3); // the doorway
        put(m, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X), 0, 3, -3);
        put(m, Blocks.SPRUCE_FENCE.defaultBlockState(), -3, 2, 0, 3, 2, 0, -2, 6, 0, 2, 6, 0); // the windows
    }

    /** The cap: a wall plate on the tower, boards over the loft, and three courses of stairs. */
    private static void millCap(Map<BlockPos, BlockState> m) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (onEightSides(x, z, 2)) {
                    m.put(new BlockPos(x, 9, z), along(Blocks.STRIPPED_SPRUCE_LOG, Math.abs(x) == 2 ? Direction.Axis.Z : Direction.Axis.X));
                }
            }
        }
        fill(m, -1, 1, 10, 10, -1, 1, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        clear(m, 0, 10, 0);
        hipRoofCourse(m, Blocks.DARK_OAK_STAIRS, -3, 3, 9, Half.BOTTOM);
        hipRoofCourse(m, Blocks.DARK_OAK_STAIRS, -2, 2, 10, Half.BOTTOM);
        hipRoofCourse(m, Blocks.DARK_OAK_STAIRS, -1, 1, 11, Half.BOTTOM);
        put(m, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 0, 11, 0);
        put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), 0, 12, 0);
    }

    /** What fell in: one corner of the tower and its cap, with the stones at the foot of the wall; and ivy on the back. */
    private static void millCollapse(Map<BlockPos, BlockState> m) {
        clear(m, 3, 9, 3, 2, 9, 3, 1, 9, 3, 3, 9, 2, 3, 9, 1, 3, 9, 0, 2, 9, 1, 1, 9, 2,
                2, 10, 2, 1, 10, 2, 2, 10, 1, 2, 10, 0, 1, 10, 1, 1, 11, 1, 2, 8, 1, 1, 8, 2, 2, 7, 1, 1, 7, 2);
        final BlockState slab = Blocks.STONE_BRICK_SLAB.defaultBlockState();
        put(m, slab, 2, 8, 0, 4, 1, 2, 2, 1, 3, 3, 2, 2);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 1, 6, 2);
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 3, 1, 3);
        put(m, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 3, 1, 2);
        put(m, vine(Direction.NORTH), -1, 8, 3, -1, 7, 3, -1, 6, 3, -1, 5, 3, 0, 8, 3, 0, 7, 3, -1, 3, 4, -1, 2, 4);
    }

    /** The axle through the wall, and the arms in one plane, each with its cloth on the same side; the eastern one broke off. */
    private static void millSails(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState arm = Blocks.SPRUCE_FENCE.defaultBlockState();
        final int hub = 7;
        final int front = -4;
        clear(m, 0, 8, -3);
        set(m, mods, new BlockPos(0, hub, -1), shaft(Direction.Axis.Z), CREATE + "shaft");
        set(m, mods, new BlockPos(0, hub, -2), cube(), CREATE + "andesite_casing");
        set(m, mods, new BlockPos(0, hub, -3), shaft(Direction.Axis.Z), CREATE + "shaft");
        set(m, mods, new BlockPos(0, hub, front), cube(), CREATE + "andesite_casing");
        for (int k = 1; k <= 4; k++) {
            put(m, arm, 0, hub + k, front, -k, hub, front, 0, hub - k, front);
            if (k > 1) { // two of the cloths have torn off their frame
                sail(m, mods, -1, hub + k, front, Direction.NORTH, k == 2);
                sail(m, mods, -k, hub - 1, front, Direction.NORTH, false);
                sail(m, mods, 1, hub - k, front, Direction.NORTH, k == 4);
            }
        }
        put(m, arm, 1, hub, front, 2, hub, front, 3, 1, -3, 4, 1, -3);
        sail(m, mods, 3, 1, front, Direction.UP, false);
        sail(m, mods, 2, 1, front, Direction.UP, true);
    }

    /** One of Create's sails, or the bare frame; its cloth is toward {@code facing}. */
    private static void sail(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, int x, int y, int z, Direction facing, boolean torn) {
        set(m, mods, new BlockPos(x, y, z), Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, facing),
                CREATE + (torn ? "sail_frame" : "white_sail"));
    }

    private static BlockState millBrick(int x, int y, int z) {
        return switch (scatter(x, y, z, 5)) {
            case 1 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case 3 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    /**
     * The <b>Derelict Watermill</b> (B14) — a mill on a dead stream, <em>not a box</em>: a great {@code water_wheel}
     * stands over a self-contained walled water channel (it brings its own water — set {@code suppress_pond}), an axle
     * {@code shaft} runs into a ruined spruce mill housing where a {@code mechanical_press} "doohicky" hangs on the end
     * over an {@code andesite_casing} block. The housing's front and part of its roof have fallen in; moss, cobwebs and a
     * scrap chest sit within. Fits Aquatic; the theme's {@code mobs} pack (a drowned) washes about the channel.
     */
    private static Built watermill() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final int xMax = 6, zMax = 4;

        // A cobblestone apron (7×5).
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), (x + z) % 4 == 0
                        ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
            }
        }
        // A self-contained walled water channel running along X at z=2 (west end, x 1..3): a cobble tub holding water.
        for (int x = 1; x <= 3; x++) {
            m.put(new BlockPos(x, 1, 2), Blocks.WATER.defaultBlockState());
            m.put(new BlockPos(x, 1, 1), Blocks.COBBLESTONE.defaultBlockState()); // north curb
            m.put(new BlockPos(x, 1, 3), Blocks.COBBLESTONE.defaultBlockState()); // south curb
        }
        m.put(new BlockPos(0, 1, 2), Blocks.MOSSY_COBBLESTONE.defaultBlockState()); // west end wall of the tub
        m.put(new BlockPos(0, 1, 1), Blocks.COBBLESTONE.defaultBlockState());
        m.put(new BlockPos(0, 1, 3), Blocks.COBBLESTONE.defaultBlockState());
        m.put(new BlockPos(4, 1, 2), Blocks.COBBLESTONE.defaultBlockState()); // east end wall — seals the tub so the water can't flow out under the wheel
        m.put(new BlockPos(1, 2, 1), Blocks.COBWEB.defaultBlockState());

        // The water wheel standing over the channel (facing along Z), an axle shaft running east into the mill housing.
        set(m, mods, new BlockPos(3, 2, 2), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.SOUTH), CREATE + "water_wheel");
        set(m, mods, new BlockPos(4, 2, 2), shaft(Direction.Axis.X), CREATE + "shaft");

        // The ruined spruce mill housing at the east end (x 5..6, z 1..3): spruce-plank walls with a caved-in front and
        // a broken roof, an andesite-casing machine bed with a mechanical-press husk hung above it on the end.
        for (int x = 5; x <= 6; x++) {
            for (int z = 1; z <= 3; z++) {
                final boolean perim = x == 6 || z == 1 || z == 3;
                if (perim && !(x == 5 && z == 2)) { // leave the west face (x=5, z=2) open to the axle
                    for (int y = 1; y <= 3; y++) {
                        m.put(new BlockPos(x, y, z), plank);
                    }
                }
            }
        }
        m.remove(new BlockPos(6, 3, 1)); // broken-in roofline corners (ruin)
        m.remove(new BlockPos(5, 3, 3));
        for (int x = 5; x <= 6; x++) {
            for (int z = 1; z <= 3; z++) {
                m.put(new BlockPos(x, 4, z), Blocks.SPRUCE_SLAB.defaultBlockState()); // a low flat roof
            }
        }
        m.remove(new BlockPos(6, 4, 2)); // ... with a hole caved through it
        set(m, mods, new BlockPos(6, 1, 2), cube(), CREATE + "andesite_casing"); // the machine bed
        set(m, mods, new BlockPos(6, 2, 2), Blocks.CARVED_PUMPKIN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), CREATE + "mechanical_press"); // the press doohicky
        // The scrap chest on the open west-face threshold (air above at (5,2,2), so it opens) — the plank wall cell
        // (5,1,3) would have jammed it with the wall above.
        m.put(new BlockPos(5, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(5, 1, 2), StructureParts.lootChest(SCRAP));
        m.put(new BlockPos(6, 2, 1), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(0, 1, 0), Blocks.DEAD_BUSH.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:cobblestone");
        return built(m, bes, mods);
    }

    /**
     * The <b>Abandoned Train Shed</b> (B15) — a half-built locomotive left on a spur, <em>not a box</em>: an open-sided
     * timber shed (four oak-log posts, a gabled oak roof with a caved-in patch — no walls) straddles a stub of vanilla
     * rail, on which sits a half-finished train: {@code shaft} bogies under {@code brass_casing} / {@code copper_casing}
     * car bodies. Brass/copper scrap heaps, cobwebs and a scrap chest fill it out. Fits Rocky; the theme's {@code mobs}
     * pack (a spider) nests in the rafters.
     */
    private static Built trainShed() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final int xMax = 6, zMax = 4;

        // A gravel rail-yard bed (7×5), a little cobble ballast worked through it.
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), (x * 3 + z) % 5 == 0
                        ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState());
            }
        }
        // A stub of rail down the centre (along X), the train sitting mid-track.
        for (final int rx : new int[]{0, 1, 4, 5, 6}) {
            m.put(new BlockPos(rx, 1, 2), Blocks.RAIL.defaultBlockState());
        }
        // The half-finished train: shaft bogies at (2,1,2)+(3,1,2), brass/copper casing car bodies above.
        set(m, mods, new BlockPos(2, 1, 2), shaft(Direction.Axis.X), CREATE + "shaft");
        set(m, mods, new BlockPos(3, 1, 2), shaft(Direction.Axis.X), CREATE + "shaft");
        set(m, mods, new BlockPos(2, 2, 2), cube(), CREATE + "brass_casing");
        set(m, mods, new BlockPos(3, 2, 2), cube(), CREATE + "copper_casing");

        // The open-sided shed: four log posts (3 tall) + a gabled oak roof, no walls (anti-box), a caved-in roof patch.
        for (final int[] leg : new int[][]{{1, 1}, {5, 1}, {1, 3}, {5, 3}}) {
            for (int y = 1; y <= 3; y++) {
                m.put(new BlockPos(leg[0], y, leg[1]), log);
            }
        }
        gableRoof(m, 1, 5, 1, 3, 4, Blocks.OAK_PLANKS.defaultBlockState(), Blocks.OAK_STAIRS, Blocks.OAK_SLAB, 0);
        m.remove(new BlockPos(2, 5, 1)); // caved-in roof patch (the x=2 roof course sits at y=5, not the y=4 eave)
        m.remove(new BlockPos(2, 5, 2));

        // Brass/copper scrap heaps, cobwebs, and the scrap chest.
        set(m, mods, new BlockPos(1, 1, 0), cube(), CREATE + "brass_casing");
        m.put(new BlockPos(2, 1, 0), Blocks.COPPER_BLOCK.defaultBlockState());
        m.put(new BlockPos(5, 2, 1), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(1, 2, 3), Blocks.COBWEB.defaultBlockState());
        // The scrap chest on open floor inside the shed (air above at (4,2,3)); the {5,3} corner-post log would have
        // sat on top of it at (5,1,3) and jammed it.
        m.put(new BlockPos(4, 1, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(4, 1, 3), StructureParts.lootChest(SCRAP));
        m.put(new BlockPos(6, 1, 0), Blocks.DEAD_BUSH.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:gravel");
        return built(m, bes, mods);
    }

    /**
     * The <b>Rusted Drill Rig</b> (B16) — a mining contraption seized up over its own pit, <em>not a box</em>: a
     * scaffold derrick (an irregular tower silhouette) rises over a dug shaft, a {@code mechanical_drill} pointing down
     * it, driven by a {@code shaft} axle off an {@code andesite_casing} gearbox; a {@code copper_casing} tank + a
     * cauldron stand in for the ruptured fluid works. Spoil heaps of gravel and coal ore spill to the sides, cobwebs
     * hang, and a scrap chest sits at the rig foot. Fits the arid themes (Desert / Badlands); the {@code mobs} pack (a
     * husk) lurks.
     */
    private static Built drillRig() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int xMax = 4, zMax = 4;

        // A sandy dig floor (5×5) with a lined shaft dug at the centre (deepslate collar, dark opening).
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                if (x == 2 && z == 2) {
                    m.put(new BlockPos(x, 0, z), Blocks.DEEPSLATE.defaultBlockState()); // the drilled shaft, going nowhere
                } else {
                    m.put(new BlockPos(x, 0, z), (x * 3 + z) % 4 == 0
                            ? Blocks.SANDSTONE.defaultBlockState() : Blocks.SAND.defaultBlockState());
                }
            }
        }
        for (final int[] c : new int[][]{{1, 2}, {3, 2}, {2, 1}, {2, 3}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.COBBLED_DEEPSLATE.defaultBlockState()); // the shaft collar
        }

        // The scaffold derrick over the shaft: four scaffolding legs rising 3–4 tall (uneven = ruined), a lantern up top.
        for (int y = 1; y <= 4; y++) {
            m.put(new BlockPos(1, y, 1), Blocks.SCAFFOLDING.defaultBlockState());
            m.put(new BlockPos(3, y, 3), Blocks.SCAFFOLDING.defaultBlockState());
        }
        for (int y = 1; y <= 3; y++) {
            m.put(new BlockPos(3, y, 1), Blocks.SCAFFOLDING.defaultBlockState());
            m.put(new BlockPos(1, y, 3), Blocks.SCAFFOLDING.defaultBlockState());
        }
        m.put(new BlockPos(1, 5, 1), Blocks.LANTERN.defaultBlockState());
        // A cross-beam of scaffolding over the shaft, hanging the drill + gearbox down the middle.
        m.put(new BlockPos(2, 4, 1), Blocks.SCAFFOLDING.defaultBlockState());
        m.put(new BlockPos(2, 4, 3), Blocks.SCAFFOLDING.defaultBlockState());
        set(m, mods, new BlockPos(2, 4, 2), cube(), CREATE + "andesite_casing"); // the gearbox
        set(m, mods, new BlockPos(2, 3, 2), shaft(Direction.Axis.Y), CREATE + "shaft"); // the drive axle
        set(m, mods, new BlockPos(2, 2, 2), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN), CREATE + "mechanical_drill"); // the drill, pointing down the shaft

        // The ruptured fluid works: a copper-casing tank + a cauldron, off to one side.
        set(m, mods, new BlockPos(4, 1, 1), cube(), CREATE + "copper_casing");
        m.put(new BlockPos(4, 2, 1), Blocks.CAULDRON.defaultBlockState());
        m.put(new BlockPos(4, 1, 2), Blocks.COBWEB.defaultBlockState());

        // Spoil heaps (gravel, coal ore), cobwebs, and the scrap chest at the rig foot.
        m.put(new BlockPos(0, 1, 0), Blocks.GRAVEL.defaultBlockState());
        m.put(new BlockPos(1, 1, 0), Blocks.COAL_ORE.defaultBlockState());
        m.put(new BlockPos(0, 2, 0), Blocks.GRAVEL.defaultBlockState());
        m.put(new BlockPos(4, 1, 4), Blocks.GRAVEL.defaultBlockState());
        m.put(new BlockPos(0, 1, 4), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(0, 1, 4), StructureParts.lootChest(SCRAP));
        m.put(new BlockPos(3, 2, 3), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(0, 1, 2), Blocks.DEAD_BUSH.defaultBlockState());

        // final_state is deepslate (not sand) so the anchor cell stays the dark drilled-shaft mouth inside the collar.
        StructureParts.anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:deepslate");
        return built(m, bes, mods);
    }

    // ------------------------------------------------------------------------------------------------------------
    // modNames-aware placement helpers (mirror of BwgVillageTemplates.set / built).
    // ------------------------------------------------------------------------------------------------------------

    /** Place {@code analog} at {@code p}, recording the {@code create:} palette-{@code Name} override in {@code mods}
     *  (a null id clears any stale override at that cell, so a vanilla overwrite stays vanilla). */
    private static void set(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, BlockState analog, String id) {
        m.put(p, analog);
        if (id != null) {
            mods.put(p, id);
        } else {
            mods.remove(p);
        }
    }

    /** A propertyless full-cube analog (for Create's casing/millstone blocks — no blockstate properties to carry). */
    private static BlockState cube() {
        return Blocks.STONE.defaultBlockState();
    }

    /** An {@code axis}-carrying log analog (for Create's {@code shaft} / {@code cogwheel}). */
    private static BlockState shaft(Direction.Axis axis) {
        return Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    /** A deterministic weathered stone-brick mix (plain / mossy / cracked) for a ruined look — mirrors CommonRuins. */
    private static BlockState weatheredBrick(int a, int b) {
        return switch (Math.floorMod(a * 7 + b * 13, 5)) {
            case 0 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case 1 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    /** Finish a build: a jigsaw cell must never carry a {@code create:} palette name (else without Create the anchor
     *  isn't a jigsaw and assembly fails), so strip mod ids from every jigsaw cell centrally — as the BWG villages do. */
    private static Built built(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Map<BlockPos, String> mods) {
        mods.keySet().removeIf(p -> m.get(p) != null && m.get(p).is(Blocks.JIGSAW));
        return new Built(m, bes, Map.of(), mods);
    }
}
