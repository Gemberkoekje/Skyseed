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
import net.minecraft.world.level.block.state.properties.RailShape;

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
 * {@code mechanical_drill} / {@code hand_crank} to {@code END_ROD}; the horizontal {@code facing} of
 * {@code mechanical_press} to {@code CARVED_PUMPKIN}; the {@code axis} of {@code shaft} / {@code cogwheel} / {@code gearbox} /
 * {@code large_water_wheel} to a log; the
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
     * The <b>Derelict Watermill</b> (B14) — a mill house that has lost a corner while its wheel turns on, <em>not a box</em>:
     * three courses of stone, timber gables and a steep roof that reaches over the great wheel at the front. The wheel dips
     * into a race with one spring of water at the sluice, so the water runs under it and Create turns it; the mill brings its
     * own water (set {@code suppress_pond}). Its axle goes through the wall to a {@code mechanical_press} on an
     * {@code andesite_casing}. One corner and the roof over it have fallen in, and vines and moss take the shady side. In the
     * room are sacks, a bench and the chest of scrap. Fits Aquatic; the theme's {@code mobs} pack (a drowned) starts in the
     * room, out of the sun. Laid out round its anchor at (0, 0), its front to −Z.
     */
    private static Built watermill() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        waterMillWalls(m);
        waterMillRoof(m);
        waterMillRace(m, mods);
        waterMillCollapse(m);

        // The room: sacks in the corner, a bench, webs, and the chest of scrap behind the front wall.
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 2, 1, -1);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.Z), 2, 1, 0, 2, 2, -1);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), -2, 1, 2);
        put(m, topSlab(Blocks.SPRUCE_SLAB), -1, 1, 2);
        put(m, Blocks.COBWEB.defaultBlockState(), 2, 3, -1, -2, 3, 2, -1, 5, 2, 1, 3, -1);
        final BlockPos chest = new BlockPos(-2, 1, -1);
        m.put(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(chest, StructureParts.lootChest(SCRAP));

        linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:cobblestone");
        return shifted(built(m, bes, mods), 4, 4);
    }

    /** The mill house: stone walls round a room of five by four, with brick corners, a doorway to the west and timber gables. */
    private static void waterMillWalls(Map<BlockPos, BlockState> m) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 3; z++) {
                final boolean end = Math.abs(x) == 3;
                final boolean side = z == -2 || z == 3;
                if (!end && !side) {
                    m.put(new BlockPos(x, 0, z), (scatter(x, 0, z, 4) == 0 ? Blocks.COBBLESTONE : Blocks.SPRUCE_PLANKS).defaultBlockState());
                    continue;
                }
                m.put(new BlockPos(x, 0, z), rubble(x, 0, z));
                for (int y = 1; y <= 3; y++) {
                    m.put(new BlockPos(x, y, z), !end || !side ? rubble(x, y, z)
                            : (scatter(x, y, z, 3) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState());
                }
            }
        }
        final BlockState window = Blocks.SPRUCE_FENCE.defaultBlockState();
        final BlockState post = along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y);
        clear(m, -3, 1, 1, -3, 2, 1);
        put(m, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z), -3, 3, 1);
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), -3, 0, 1);
        put(m, window, 3, 2, 0, 0, 2, 3, -2, 2, -2, 2, 2, -2);
        for (final int z : new int[]{-2, 3}) {
            fill(m, -2, 2, 4, 4, z, z, z == -2 ? along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : Blocks.SPRUCE_PLANKS.defaultBlockState());
            put(m, post, -1, 5, z, 1, 5, z, 0, 6, z);
            put(m, window, 0, 5, z);
        }
    }

    /** The roof, one block over the walls on every side, on two tie beams; a lantern hangs from the first. */
    private static void waterMillRoof(Map<BlockPos, BlockState> m) {
        for (int z = -3; z <= 4; z++) {
            for (int i = 0; i < 4; i++) {
                m.put(new BlockPos(i - 4, 3 + i, z), stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM));
                m.put(new BlockPos(4 - i, 3 + i, z), stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM));
            }
            m.put(new BlockPos(0, 7, z), Blocks.DARK_OAK_SLAB.defaultBlockState());
        }
        fill(m, -2, 2, 4, 4, 0, 0, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        fill(m, -2, 2, 4, 4, 2, 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        put(m, hangingLantern(), 0, 3, 0);
    }

    /**
     * The race, the sluice and the wheel. The water springs at the sluice and runs to the far end, one level lower in every
     * cell, as it would in the world. Create fills the eight cells round the hub of its large wheel itself, and takes the
     * wheel down again when something stands in one of them, so they must stay empty.
     */
    private static void waterMillRace(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -3; x <= 3; x++) {
            m.put(new BlockPos(x, 0, -3), Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, x + 3));
            m.put(new BlockPos(x, 0, -4), rubble(x, 0, -4));
        }
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), -4, 0, -3, 4, 0, -3);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), -4, 1, -3, 4, 1, -3);
        put(m, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(), -2, 1, -4, 3, 1, -4);
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 2, 1, -4);

        set(m, mods, new BlockPos(0, 2, -3), shaft(Direction.Axis.Z), CREATE + "large_water_wheel");
        set(m, mods, new BlockPos(0, 2, -2), shaft(Direction.Axis.Z), CREATE + "shaft");
        set(m, mods, new BlockPos(0, 2, -1), Blocks.CARVED_PUMPKIN.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), CREATE + "mechanical_press");
        set(m, mods, new BlockPos(0, 1, -1), cube(), CREATE + "andesite_casing");

        put(m, Blocks.SPRUCE_FENCE.defaultBlockState(), -3, 1, -4, -3, 2, -4);
        put(m, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z), -3, 3, -4, -3, 3, -3);
        put(m, chain(), -3, 2, -3);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.WEST), -3, 1, -3);
    }

    /** What fell in: the back corner on the east side with the roof over it and a patch of the west slope; and the green. */
    private static void waterMillCollapse(Map<BlockPos, BlockState> m) {
        clear(m, 3, 3, 3, 2, 4, 3, 1, 4, 3, 1, 5, 3, 4, 3, 4, 4, 3, 3, 4, 3, 2, 4, 3, 1, 3, 4, 4, 3, 4, 3, 3, 4, 2, 3, 4, 1,
                2, 5, 4, 2, 5, 3, 2, 5, 2, 1, 6, 4, 1, 6, 3, 2, 4, 2, 0, 7, 4, -2, 5, 2, -1, 6, 2, -2, 5, 1, -3, 4, 2);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 2, 3, 3);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.BOTTOM), 4, 1, 2);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), 2, 1, 2);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), 1, 4, 2);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3, 2, 3);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 3, 3, 2, 4, 1, 1, 1, 1, 2);
        put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), 2, 1, 4, 4, 1, 3);
        put(m, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 3, 1, 4);
        put(m, rubble(3, 1, 3), 3, 1, 3);
        put(m, rubble(-4, 0, 1), -4, 0, 1);
        put(m, rubble(-4, 0, 2), -4, 0, 2);
        put(m, vine(Direction.WEST), 4, 1, -1, 4, 2, -1, 4, 2, -2);
        put(m, vine(Direction.NORTH), -2, 3, 4, -2, 2, 4, -1, 3, 4);
        put(m, Blocks.MOSS_BLOCK.defaultBlockState(), -4, 0, -1, -4, 0, 0, 4, 0, -2);
        put(m, Blocks.MOSS_CARPET.defaultBlockState(), -4, 1, 0, 4, 1, -2);
        put(m, Blocks.AZALEA.defaultBlockState(), -4, 1, -1);
    }

    /** Field stone, mostly cobble, some of it mossy or dressed. */
    private static BlockState rubble(int x, int y, int z) {
        return switch (scatter(x, y, z, 8)) {
            case 2, 5 -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case 3 -> Blocks.STONE_BRICKS.defaultBlockState();
            case 6 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            default -> Blocks.COBBLESTONE.defaultBlockState();
        };
    }

    /**
     * The <b>Abandoned Train Shed</b> (B15) — a half-built locomotive left in its engine shed, <em>not a box</em>: brick
     * piers and oak posts under a slate roof with a smoke vent on the ridge, open at both ends and along the front, where
     * the slope has come down over the engine and only bare rafters are left. The engine stands on two axles with cogwheels
     * for wheels: a copper boiler, a firebox and a cab with one side still open, to climb into. One more wheel hangs from
     * the hoist. The track runs out of the shed on both sides, to a buffer stop at one end and a missing length at the
     * other. A bench, brass and copper scrap and the scrap chest line the back wall. Fits Rocky; the theme's {@code mobs}
     * pack (a spider) nests in the rafters. Laid out round its anchor at (0, 0), the engine looking to −X.
     */
    private static Built trainShed() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        shedYard(m);
        shedFrame(m);
        shedRoof(m);
        shedEngine(m, mods);
        shedCollapse(m);

        // Along the back wall: the bench, the scrap and the chest, which opens into the free end of the shed.
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), -2, 1, 2);
        put(m, standingBarrel(), -1, 1, 2);
        put(m, Blocks.LANTERN.defaultBlockState(), -1, 2, 2);
        set(m, mods, new BlockPos(1, 1, 2), cube(), CREATE + "brass_casing");
        put(m, Blocks.COPPER_BLOCK.defaultBlockState(), -2, 1, -3);
        set(m, mods, new BlockPos(-1, 1, -3), shaft(Direction.Axis.X), CREATE + "shaft");
        put(m, Blocks.COBWEB.defaultBlockState(), -3, 3, -1, 2, 6, 1, 0, 3, 2);
        put(m, Blocks.DEAD_BUSH.defaultBlockState(), -4, 1, -1);
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), 2, 1, 2);
        bes.put(new BlockPos(2, 1, 2), StructureParts.lootChest(SCRAP));

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:gravel");
        return shifted(built(m, bes, mods), 5, 4);
    }

    /** The gravel yard, the track with one length gone, and the buffer stop at the far end. */
    private static void shedYard(Map<BlockPos, BlockState> m) {
        final BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        final BlockState[] bed = {gravel, gravel, Blocks.ANDESITE.defaultBlockState(), gravel, Blocks.COBBLESTONE.defaultBlockState()};
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                put(m, bed[scatter(x, 0, z, bed.length)], x, 0, z);
            }
        }
        fill(m, -5, -4, 0, 0, -1, 1, gravel);
        fill(m, 4, 5, 0, 0, -1, 1, gravel);
        // The outer corners lie outside the ground a small island is sure to give the shed: stone hangs there, gravel falls.
        put(m, Blocks.ANDESITE.defaultBlockState(), -5, 0, -1, -5, 0, 1, 5, 0, -1, 5, 0, 1);
        // No rail under the two axles, and one length lost where the track runs out on the open side.
        put(m, Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE, RailShape.EAST_WEST),
                -5, 1, 0, -3, 1, 0, -2, 1, 0, 0, 1, 0, 2, 1, 0, 3, 1, 0, 4, 1, 0);
        put(m, Blocks.BRICKS.defaultBlockState(), 5, 1, -1, 5, 1, 1);
        put(m, Blocks.OAK_FENCE.defaultBlockState(), 5, 1, 0);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 5, 2, -1, 5, 2, 1);
        put(m, Blocks.RED_TERRACOTTA.defaultBlockState(), 5, 2, 0);
    }

    /** Brick piers with oak posts, the plates on top, the brick back wall with a fallen bay, and a gable at each end. */
    private static void shedFrame(Map<BlockPos, BlockState> m) {
        final BlockState brick = Blocks.BRICKS.defaultBlockState();
        for (final int z : new int[]{-3, 3}) {
            for (final int x : new int[]{-3, 0, 3}) {
                put(m, brick, x, 1, z);
                fill(m, x, x, 2, 3, z, z, along(Blocks.OAK_LOG, Direction.Axis.Y));
            }
            fill(m, -3, 3, 4, 4, z, z, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
        }
        fill(m, -2, -1, 1, 3, 3, 3, brick);
        fill(m, 1, 2, 1, 2, 3, 3, brick);
        put(m, Blocks.IRON_BARS.defaultBlockState(), -2, 2, 3, -1, 2, 3);
        put(m, Blocks.BRICK_SLAB.defaultBlockState(), 1, 3, 3);
        put(m, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 2, 2, 3);
        for (final int x : new int[]{-3, 3}) {
            fill(m, x, x, 4, 4, -2, 2, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
            put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.TOP), x, 3, -2);
            put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.TOP), x, 3, 2);
            fill(m, x, x, 5, 5, -2, 2, Blocks.OAK_PLANKS.defaultBlockState());
            put(m, Blocks.OAK_PLANKS.defaultBlockState(), x, 6, -1, x, 6, 1, x, 7, 0);
            put(m, Blocks.IRON_BARS.defaultBlockState(), x, 6, 0);
        }
    }

    /** The slate roof, one block over the walls on every side, with a raised vent on the ridge for the smoke. */
    private static void shedRoof(Map<BlockPos, BlockState> m) {
        final BlockState slate = Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState();
        for (int x = -4; x <= 4; x++) {
            for (int i = 0; i < 4; i++) {
                put(m, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 4 + i, i - 4);
                put(m, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.NORTH, Half.BOTTOM), x, 4 + i, 4 - i);
            }
            put(m, slate, x, 8, 0);
        }
        fill(m, -2, 0, 8, 8, 0, 0, Blocks.OAK_FENCE.defaultBlockState());
        fill(m, -2, 0, 9, 9, -1, 1, slate);
    }

    /** The half-built engine on its two axles, and the hoist over it with one more wheel. */
    private static void shedEngine(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (final int x : new int[]{-1, 1}) {
            set(m, mods, new BlockPos(x, 1, 0), shaft(Direction.Axis.Z), CREATE + "shaft");
            set(m, mods, new BlockPos(x, 1, -1), shaft(Direction.Axis.Z), CREATE + "cogwheel");
            set(m, mods, new BlockPos(x, 1, 1), shaft(Direction.Axis.Z), CREATE + "cogwheel");
        }
        for (int x = -2; x <= 2; x++) {
            set(m, mods, new BlockPos(x, 2, 0), cube(), CREATE + (x == 1 ? "brass_casing" : "andesite_casing"));
        }
        // Running boards over the wheels; where the cab is still open there is a step up instead.
        final BlockState board = Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
        fill(m, -2, 1, 2, 2, -1, -1, board.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        fill(m, -2, 2, 2, 2, 1, 1, board.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), 2, 1, -1);
        // The smokebox with its chimney, the boiler half clad in copper, and the firebox, which opens into the cab.
        put(m, Blocks.POLISHED_BLACKSTONE.defaultBlockState(), -2, 3, 0);
        put(m, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState(), -2, 4, 0, -2, 5, 0);
        set(m, mods, new BlockPos(-1, 3, 0), cube(), CREATE + "copper_casing");
        put(m, Blocks.WAXED_CUT_COPPER_SLAB.defaultBlockState(), -1, 4, 0);
        put(m, Blocks.WAXED_COPPER_GRATE.defaultBlockState(), 0, 3, 0);
        put(m, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), 1, 3, 0);
        // The cab.
        put(m, Blocks.SPRUCE_PLANKS.defaultBlockState(), 1, 3, -1, 1, 3, 1);
        put(m, Blocks.IRON_BARS.defaultBlockState(), 1, 4, -1, 1, 4, 1);
        put(m, Blocks.SPRUCE_FENCE.defaultBlockState(), 2, 3, 1, 2, 4, 1);
        fill(m, 1, 2, 5, 5, -1, 1, Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState());
        clear(m, 2, 5, -1);
        // The hoist.
        fill(m, -1, 1, 7, 7, 0, 0, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
        put(m, chain(), 0, 6, 0);
        set(m, mods, new BlockPos(0, 5, 0), shaft(Direction.Axis.Z), CREATE + "cogwheel");
    }

    /** The front slope of the roof has come down: bare rafters, a broken pier, and slates and a beam on the ground. */
    private static void shedCollapse(Map<BlockPos, BlockState> m) {
        final int[][] fallen = {{-1, 0, 1, 2, 3, 4}, {-1, 0, 1, 2, 3, 4}, {0, 1, 2, 3, 4}, {1, 2, 4}};
        for (int i = 0; i < fallen.length; i++) {
            for (final int x : fallen[i]) {
                clear(m, x, 4 + i, i - 4);
            }
        }
        clear(m, 4, 8, 0, 1, 4, -3, 2, 4, -3, 3, 4, -3, 3, 3, -3, 3, 3, -2, 3, 5, -2, 3, 6, -1);
        put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), 0, 5, -3, 0, 6, -2, 0, 7, -1, 3, 7, -1);
        put(m, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 3, 2, -3);
        put(m, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.EAST, Half.BOTTOM), 1, 1, -4);
        put(m, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 2, 1, -4);
        put(m, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), 0, 1, -4, 2, 2, -4, 3, 1, -4, 4, 1, 2);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 4, 1, -2, 4, 1, -3);
    }

    /**
     * The <b>Rusted Drill Rig</b> (B16) — a mining contraption left standing over its own hole, <em>not a box</em>: a
     * timber derrick on four stone feet, wide below and slim above, with one side broken and the drill's chain hanging
     * down its middle. The machine still works: the {@code hand_crank} turns the {@code gearbox} and that turns the
     * {@code mechanical_drill}, which stands on the coal it never reached. Scaffolding and a board lead up one side. The
     * {@code copper_casing} tank has burst and its oil has run into the sand; spare rods, a spoil heap and the scrap chest
     * lie round the foot. Fits the arid themes (Desert / Badlands); the {@code mobs} pack (a husk) lurks. Laid out round
     * its anchor at (0, 0), under the drill, with the crank to −Z.
     */
    private static Built drillRig() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        rigGround(m);
        rigDerrick(m, mods);

        // Crank, gearbox, drill. The crank and the drill turn on the side they face away from.
        set(m, mods, new BlockPos(0, 1, 0), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN), CREATE + "mechanical_drill");
        set(m, mods, new BlockPos(0, 2, 0), shaft(Direction.Axis.X), CREATE + "gearbox"); // no shaft along X, so one down and one to the crank
        set(m, mods, new BlockPos(0, 2, -1), Blocks.END_ROD.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.NORTH), CREATE + "hand_crank");
        fill(m, 0, 0, 3, 8, 0, 0, chain());

        // The way up, and a board to stand on.
        final BlockState scaffolding = Blocks.SCAFFOLDING.defaultBlockState().setValue(BlockStateProperties.STABILITY_DISTANCE, 0);
        fill(m, -3, -3, 1, 4, 0, 0, scaffolding);
        fill(m, -3, -3, 1, 3, 1, 1, scaffolding);
        fill(m, -2, -2, 5, 5, -1, 1, Blocks.SPRUCE_SLAB.defaultBlockState());

        // The burst tank, the spare rods, the spoil heap and the chest.
        set(m, mods, new BlockPos(3, 1, 0), cube(), CREATE + "copper_casing");
        put(m, Blocks.CAULDRON.defaultBlockState(), 3, 2, 0);
        put(m, Blocks.BLACK_CARPET.defaultBlockState(), 3, 1, -1);
        set(m, mods, new BlockPos(3, 1, 1), shaft(Direction.Axis.Z), CREATE + "shaft");
        set(m, mods, new BlockPos(3, 1, 2), shaft(Direction.Axis.Z), CREATE + "shaft");
        put(m, Blocks.GRAVEL.defaultBlockState(), -1, 1, 2, 0, 1, 2, 1, 1, 2, 0, 2, 2, 0, 1, 3, -1, 1, 3);
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 1, 1, 3);
        put(m, Blocks.COBWEB.defaultBlockState(), 1, 5, 0, 2, 3, 1);
        put(m, Blocks.DEAD_BUSH.defaultBlockState(), -1, 1, -3);
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), -1, 1, 1);
        bes.put(new BlockPos(-1, 1, 1), StructureParts.lootChest(SCRAP));

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:coal_ore"); // what the drill stands on
        return shifted(built(m, bes, mods), 3, 3);
    }

    /** The dig floor: sand with a collar of deepslate round the hole, and the oil that ran out of the tank. */
    private static void rigGround(Map<BlockPos, BlockState> m) {
        final BlockState sand = Blocks.SAND.defaultBlockState();
        final BlockState[] floor = {sand, Blocks.SANDSTONE.defaultBlockState(), sand, Blocks.GRAVEL.defaultBlockState(), sand};
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                final boolean collar = Math.abs(x) < 2 && Math.abs(z) < 2;
                put(m, !collar ? floor[scatter(x, 0, z, floor.length)]
                        : x == 0 || z == 0 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState(), x, 0, z);
            }
        }
        put(m, Blocks.BLACK_CONCRETE.defaultBlockState(), 3, 0, 0, 2, 0, 0, 2, 0, -1, 3, 0, -1, 2, 0, 1);
    }

    /** The derrick: four stone feet, a wide lower half with knee braces, a slim upper half laced twice, one side broken. */
    private static void rigDerrick(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState timber = Blocks.DARK_OAK_FENCE.defaultBlockState();
        for (final int x : new int[]{-1, 1}) {
            for (final int z : new int[]{-1, 1}) {
                fill(m, 2 * x, 2 * x, 0, 1, 2 * z, 2 * z, Blocks.POLISHED_ANDESITE.defaultBlockState());
                fill(m, 2 * x, 2 * x, 2, 4, 2 * z, 2 * z, timber);
                put(m, timber, x, 3, 2 * z, 2 * x, 3, z);
                fill(m, x, x, 4, 9, z, z, timber);
            }
        }
        for (final int side : new int[]{-1, 1}) {
            fill(m, -2, 2, 4, 4, 2 * side, 2 * side, timber);
            fill(m, 2 * side, 2 * side, 4, 4, -2, 2, timber);
            for (final int y : new int[]{6, 9}) {
                fill(m, -1, 1, y, y, side, side, timber);
                fill(m, side, side, y, y, -1, 1, timber);
            }
        }
        clear(m, 1, 7, -1, 1, 8, -1, 1, 9, -1, 1, 9, 0, 2, 3, -1, 2, 4, -1, 2, 4, 0);
        set(m, mods, new BlockPos(0, 9, 0), cube(), CREATE + "andesite_casing");
        put(m, Blocks.LANTERN.defaultBlockState(), 0, 10, 0);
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

    /** Finish a build: a jigsaw cell must never carry a {@code create:} palette name (else without Create the anchor
     *  isn't a jigsaw and assembly fails), so strip mod ids from every jigsaw cell centrally — as the BWG villages do. */
    private static Built built(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Map<BlockPos, String> mods) {
        mods.keySet().removeIf(p -> m.get(p) != null && m.get(p).is(Blocks.JIGSAW));
        return new Built(m, bes, Map.of(), mods);
    }
}
