package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Code-authored Animal Island enclosures, generated to {@code .nbt} at dev time (see {@link DevStructureGenerator}).
 * Each is a jigsaw single-piece (a "bottom" anchor centres it on the levelled pad); the animals themselves are
 * rolled and spawned separately from the theme's {@code animals} packs. See {@code PLANOFPLANS.md}.
 */
public final class AnimalTemplates {
    private AnimalTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("pasture_pen.nbt"), pasturePen());
        writeIfAbsent(dir.resolve("poultry_coop.nbt"), poultryCoop());
        writeIfAbsent(dir.resolve("wool_pen.nbt"), woolPen());
        writeIfAbsent(dir.resolve("stable.nbt"), stable());
        writeIfAbsent(dir.resolve("aquarium.nbt"), aquarium());
    }

    /** An oak fence at y=1 round the square {@code [-reach..reach]}. */
    private static void fenceRing(Map<BlockPos, BlockState> m, int reach) {
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        fill(m, -reach, reach, 1, 1, -reach, -reach, fence);
        fill(m, -reach, reach, 1, 1, reach, reach, fence);
        fill(m, -reach, -reach, 1, 1, -reach, reach, fence);
        fill(m, reach, reach, 1, 1, -reach, reach, fence);
    }

    /** The front gate at {@code z}, between two log posts with a lantern on one. */
    private static void gateway(Map<BlockPos, BlockState> m, int z) {
        put(m, gate(Direction.NORTH), 0, 1, z);
        put(m, Blocks.OAK_LOG.defaultBlockState(), -1, 1, z, 1, 1, z);
        put(m, Blocks.OAK_SLAB.defaultBlockState(), -1, 2, z);
        put(m, Blocks.LANTERN.defaultBlockState(), 1, 2, z);
    }

    private static BlockState gate(Direction facing) {
        return Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, facing);
    }

    /**
     * Set every oak fence's connection state from its neighbours in the map, so a placed ring renders as a
     * connected fence (not loose posts) — structure placement keeps the stored state but does no neighbour
     * updates, so the connections have to be baked in here. Call after all fences and gates are placed.
     */
    private static void connectFences(Map<BlockPos, BlockState> m) {
        final Map<BlockPos, BlockState> updated = new HashMap<>();
        for (Map.Entry<BlockPos, BlockState> e : m.entrySet()) {
            if (!e.getValue().is(Blocks.OAK_FENCE)) {
                continue;
            }
            final BlockPos p = e.getKey();
            updated.put(p, Blocks.OAK_FENCE.defaultBlockState()
                    .setValue(BlockStateProperties.NORTH, joins(m, p.north()))
                    .setValue(BlockStateProperties.SOUTH, joins(m, p.south()))
                    .setValue(BlockStateProperties.EAST, joins(m, p.east()))
                    .setValue(BlockStateProperties.WEST, joins(m, p.west())));
        }
        m.putAll(updated);
    }

    private static boolean joins(Map<BlockPos, BlockState> m, BlockPos p) {
        final BlockState s = m.get(p);
        return s != null && (s.is(Blocks.OAK_FENCE) || s.getBlock() instanceof FenceGateBlock);
    }

    /**
     * 🌾 <b>Pasture</b>: a fenced field between log posts, with a gate at the front and at the back and a worn path between
     * them. A shelter stands in the south-west corner, boarded at the back, over the hay; there is a trough of water and a
     * stack of hay. An animal can hop onto anything one block high, and from there over a fence beside it: so the hay by the
     * fence is two high and the rail behind the trough is too. Laid out round its anchor at (0, 0).
     */
    private static Built pasturePen() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();

        fenceRing(m, 3);
        put(m, log, -3, 1, -3, 3, 1, -3, 3, 1, 3);
        put(m, Blocks.OAK_SLAB.defaultBlockState(), -3, 2, -3, 3, 2, -3, 3, 2, 3);
        gateway(m, -3);
        put(m, gate(Direction.NORTH), 0, 1, 3);
        put(m, Blocks.DIRT_PATH.defaultBlockState(), 0, 0, -4, 0, 0, -2, 0, 0, -1, 1, 0, -1, 1, 0, 1, 0, 0, 1, 0, 0, 2, 0, 0, 4);
        put(m, dirt, 0, 0, -3, 1, 0, 0, 0, 0, 3);

        // The shelter: posts and boards at the back, open at the front, a roof that drops half a block a step.
        fill(m, -3, -1, 0, 0, 1, 2, dirt);
        fill(m, -3, -3, 1, 2, 1, 1, log);
        fill(m, -3, -3, 1, 2, 3, 3, log);
        fill(m, -1, -1, 1, 3, 1, 1, fence);
        fill(m, -1, -1, 1, 3, 3, 3, log);
        put(m, Blocks.SPRUCE_PLANKS.defaultBlockState(), -3, 1, 2, -2, 1, 3);
        put(m, Blocks.OAK_PLANKS.defaultBlockState(), -3, 2, 2, -2, 2, 3);
        for (int x = -4; x <= 0; x++) {
            final boolean upper = Math.floorMod(x, 2) == 0;
            fill(m, x, x, Math.floorDiv(x, 2) + (upper ? 4 : 5), Math.floorDiv(x, 2) + (upper ? 4 : 5), 0, 4,
                    upper ? topSlab(Blocks.SPRUCE_SLAB) : Blocks.SPRUCE_SLAB.defaultBlockState());
        }
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), -2, 1, 2, -2, 2, -2);
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), -2, 1, -2);

        // The trough.
        put(m, dirt, 2, 0, 0, 2, 0, 1);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 2, 1, -1);
        put(m, waterCauldron(3), 2, 1, 0);
        put(m, waterCauldron(2), 2, 1, 1);
        fill(m, 3, 3, 2, 2, -1, 1, fence);

        put(m, Blocks.SHORT_GRASS.defaultBlockState(), 2, 1, -2, 4, 1, -2, -4, 1, -1, 1, 1, 2);
        put(m, Blocks.DANDELION.defaultBlockState(), -2, 1, -1);
        put(m, Blocks.OXEYE_DAISY.defaultBlockState(), 4, 1, 2);
        linkFences(m);
        anchor(m, bes, BlockPos.ZERO, "minecraft:dirt_path");
        return shifted(new Built(m, bes), 4, 4);
    }

    /**
     * 🐔 Poultry: a 7×7 fenced run with a hen house on legs at the back, under a spruce cross-gable. A ramp climbs to
     * the pop-hole, nest boxes hang on the side, and hay, compost and water stand in the front corners. The birds spawn
     * around the middle, so nothing there may be a full block; and the fence is doubled behind whatever they can hop
     * onto, or they would walk over it and off the island.
     */
    private static Built poultryCoop() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        final BlockState post = along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y);
        final BlockState straw = along(Blocks.HAY_BLOCK, Direction.Axis.Y);
        final int max = 6, mid = 3;

        // The run: a fence ring with one gate, its front corners raised, scratched bare in places.
        fill(m, 0, max, 1, 1, 0, 0, fence);
        fill(m, 0, max, 1, 1, max, max, fence);
        fill(m, 0, 0, 1, 1, 0, max, fence);
        fill(m, max, max, 1, 1, 0, max, fence);
        m.put(new BlockPos(mid, 1, 0), gate(Direction.NORTH));
        for (final int x : new int[] {0, max}) {
            fill(m, x, x, 2, 2, 0, 1, fence);
        }
        m.put(new BlockPos(1, 2, 0), fence);
        m.put(new BlockPos(max - 1, 2, 0), fence);
        m.put(new BlockPos(max, 2, 2), fence);
        m.put(new BlockPos(0, 3, 0), Blocks.LANTERN.defaultBlockState());
        for (final int[] c : new int[][] {{2, 1}, {3, 1}, {3, 2}, {4, 2}, {2, 3}, {4, 4}, {1, 2}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.COARSE_DIRT.defaultBlockState());
        }
        m.put(new BlockPos(1, 1, 1), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        m.put(new BlockPos(5, 1, 1), Blocks.COMPOSTER.defaultBlockState().setValue(ComposterBlock.LEVEL, 4));
        m.put(new BlockPos(5, 1, 2), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));

        // The hen house: floor y2 on four legs, corner posts, plank walls to y4.
        for (final int x : new int[] {1, 5}) {
            for (final int z : new int[] {4, 6}) {
                m.put(new BlockPos(x, 1, z), fence);
            }
        }
        fill(m, 1, 5, 2, 2, 4, 6, plank);
        fill(m, 1, 5, 3, 4, 4, 4, plank);
        fill(m, 1, 5, 3, 4, 6, 6, plank);
        for (final int x : new int[] {1, 5}) {
            fill(m, x, x, 3, 5, 5, 5, plank); // up into the gable
            fill(m, x, x, 3, 4, 4, 4, post);
            fill(m, x, x, 3, 4, 6, 6, post);
        }
        // Shuttered windows in front, slatted ones at the back and side; the pop-hole over the ramp.
        for (final int x : new int[] {2, 4}) {
            m.put(new BlockPos(x, 4, 4), Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
                    .setValue(TrapDoorBlock.FACING, Direction.NORTH).setValue(TrapDoorBlock.OPEN, true));
            m.put(new BlockPos(x, 4, 6), fence);
            m.put(new BlockPos(x, 3, 5), straw);
        }
        m.put(new BlockPos(1, 4, 5), fence);
        m.remove(new BlockPos(mid, 3, 4));
        m.put(new BlockPos(mid, 5, 5), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        // Roof: the ridge runs along the house, one block of overhang all round.
        for (int z = 3; z <= 7; z++) {
            final int y = 6 - Math.abs(z - 5);
            fill(m, 0, max, y, y, z, z, z == 5 ? Blocks.SPRUCE_SLAB.defaultBlockState()
                    : stair(Blocks.SPRUCE_STAIRS, z < 5 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM));
        }
        // The ramp. Its underside is a stair too: a full block there would smother a bird spawned in it.
        m.put(new BlockPos(mid, 1, 2), stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        m.put(new BlockPos(mid, 2, 3), stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        m.put(new BlockPos(mid, 1, 3), stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP));
        // Nest boxes along the side, on posts.
        for (int z = 4; z <= 6; z++) {
            m.put(new BlockPos(max, 3, z), Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.EAST));
        }
        m.put(new BlockPos(max, 2, 4), fence);
        m.put(new BlockPos(max, 2, 6), fence);

        connectFences(m);
        anchor(m, bes, new BlockPos(mid, 0, 3), "minecraft:grass_block");
        return new Built(m, bes);
    }

    /**
     * 🐑 <b>Wool Farm</b>: a roomy fenced pen with a shearing shed along the back, two bays under one dark ridge: hay and a loom
     * in one, the sheared wool in the other. Three dyed cloths hang on a line, and the barrels they were dyed in stand
     * outside by the gate, where no sheep can climb over the fence off them. Laid out round its anchor at (0, 0).
     */
    private static Built woolPen() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState logX = along(Blocks.OAK_LOG, Direction.Axis.X);
        final BlockState logZ = along(Blocks.OAK_LOG, Direction.Axis.Z);
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        final BlockState path = Blocks.DIRT_PATH.defaultBlockState();

        fenceRing(m, 4);
        put(m, log, -4, 1, -4, 4, 1, -4);
        put(m, Blocks.OAK_SLAB.defaultBlockState(), -4, 2, -4, 4, 2, -4);
        gateway(m, -4);
        put(m, gate(Direction.EAST), 4, 1, -1);

        // The shed: a log frame, a back wall on a stone foot, the ridge along X.
        for (int x = -4; x <= 4; x++) {
            if (x % 4 == 0) {
                fill(m, x, x, 1, 3, 2, 2, log);
                fill(m, x, x, 1, 3, 4, 4, log);
                put(m, logZ, x, 3, 3);
                continue;
            }
            put(m, mix(x + 9, 1, 4, Blocks.COBBLESTONE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                    Blocks.COBBLESTONE.defaultBlockState()), x, 1, 4);
            put(m, mix(x + 9, 2, 4, plank, Blocks.OAK_PLANKS.defaultBlockState(), plank), x, 2, 4);
            put(m, logX, x, 3, 2, x, 3, 4);
        }
        put(m, plank, -4, 1, 3, -4, 4, 3, 4, 1, 3, 4, 2, 3, 4, 4, 3);
        put(m, Blocks.GLASS_PANE.defaultBlockState(), -4, 2, 3);
        put(m, fence, 0, 1, 3);
        for (int x = -5; x <= 5; x++) {
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 3, 1, x, 4, 2);
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), x, 3, 5, x, 4, 4);
            put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), x, 5, 3);
        }
        put(m, Blocks.WHITE_WOOL.defaultBlockState(), 3, 1, 3, 3, 2, 3);
        put(m, Blocks.LIGHT_GRAY_WOOL.defaultBlockState(), 2, 1, 3);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), -3, 1, 3);
        put(m, Blocks.LOOM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), -1, 1, 3);
        // Its trodden floor; under a block a path would turn to dirt.
        for (int x = -4; x <= 4; x++) {
            for (int z = 2; z <= 3; z++) {
                put(m, m.containsKey(new BlockPos(x, 1, z)) ? dirt
                        : mix(x + 9, 0, z, dirt, path, dirt, Blocks.GRASS_BLOCK.defaultBlockState()), x, 0, z);
            }
        }

        // Three cloths on a line from the shed's eave, the barrels they were dyed in, and a trough.
        put(m, fence, -3, 1, -3, -3, 2, -3, -3, 1, 1, -3, 2, 1, -3, 3, -3, -3, 3, -2, -3, 3, -1, -3, 3, 0);
        put(m, Blocks.RED_WOOL.defaultBlockState(), -3, 2, -2);
        put(m, Blocks.YELLOW_WOOL.defaultBlockState(), -3, 2, -1);
        put(m, Blocks.LIGHT_BLUE_WOOL.defaultBlockState(), -3, 2, 0);
        put(m, standingBarrel(), 1, 1, -5, 2, 1, -5, 3, 1, -5);
        put(m, Blocks.RED_CARPET.defaultBlockState(), 1, 2, -5);
        put(m, Blocks.YELLOW_CARPET.defaultBlockState(), 2, 2, -5);
        put(m, Blocks.LIGHT_BLUE_CARPET.defaultBlockState(), 3, 2, -5);
        put(m, waterCauldron(3), 2, 1, 0);
        put(m, dirt, 1, 0, -5, 2, 0, -5, 3, 0, -5, 2, 0, 0);

        // A worn path from the gate, and some green.
        put(m, path, 0, 0, -5, 0, 0, -4, 1, 0, -2, 0, 0, -2, 0, 0, -1, 0, 0, 1, 1, 0, 1);
        put(m, dirt, 0, 0, -3, 1, 0, -1, -1, 0, 1);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), -2, 1, -3, 2, 1, 1, -5, 1, -2);
        put(m, Blocks.OXEYE_DAISY.defaultBlockState(), 5, 1, -3);
        linkFences(m);
        anchor(m, bes, BlockPos.ZERO, "minecraft:coarse_dirt");
        return shifted(new Built(m, bes), 5, 5);
    }

    /**
     * 🐴 Stable: a 7×5 timber-framed barn on a cobblestone foot, under an overhanging spruce gable. The front is two
     * double-gated bays — two clear blocks each, because a horse is wider than one — and the middle of the floor stays
     * empty for the animals that spawn there. A ladder at the back climbs to a hay loft with an open loading door.
     */
    private static Built stable() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        final BlockState post = Blocks.STRIPPED_OAK_LOG.defaultBlockState();
        final BlockState beamX = along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X);
        final BlockState beamZ = along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z);
        final BlockState loft = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        final BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        final int maxX = 6, maxZ = 4, midX = 3;

        // Trampled earth inside; the gaps keep the island's own grass.
        for (int x = 1; x < maxX; x++) {
            for (int z = 1; z < maxZ; z++) {
                if (Math.floorMod(x * 7 + z * 5, 3) != 0) {
                    m.put(new BlockPos(x, 0, z), Blocks.COARSE_DIRT.defaultBlockState());
                }
            }
        }
        // Back and side walls: a cobblestone course, planks above, a beam on top; a barred vent in each side.
        fill(m, 0, maxX, 1, 1, maxZ, maxZ, cobble);
        fill(m, 0, maxX, 2, 3, maxZ, maxZ, plank);
        for (final int x : new int[]{0, maxX}) {
            fill(m, x, x, 1, 1, 1, maxZ, cobble);
            fill(m, x, x, 2, 3, 1, maxZ, plank);
            fill(m, x, x, 4, 4, 0, maxZ, beamZ);
            m.put(new BlockPos(x, 2, 2), Blocks.OAK_FENCE.defaultBlockState());
        }
        fill(m, 1, maxX - 1, 4, 4, 0, 0, beamX);
        fill(m, 1, maxX - 1, 4, 4, maxZ, maxZ, beamX);
        m.put(new BlockPos(2, 1, maxZ), mossy);
        m.put(new BlockPos(0, 1, 2), mossy);
        m.put(new BlockPos(maxX, 1, 3), mossy);
        for (final int x : new int[]{0, midX, maxX}) {
            fill(m, x, x, 1, 3, 0, 0, post);
            fill(m, x, x, 1, 3, maxZ, maxZ, post);
        }
        // Front: two double-gated bays, each under a bracketed arch.
        final BlockState gate = Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.NORTH);
        for (final int x : new int[]{1, 4}) {
            m.put(new BlockPos(x, 1, 0), gate);
            m.put(new BlockPos(x + 1, 1, 0), gate);
            m.put(new BlockPos(x, 3, 0), stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP));
            m.put(new BlockPos(x + 1, 3, 0), stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP));
        }
        // Roof, then the loading door in the front gable with a hoist beam and lantern over it.
        StructureParts.gableRoof(m, 0, maxX, 0, maxZ, 4, plank, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, 1);
        for (final int z : new int[]{0, maxZ}) {
            m.put(new BlockPos(midX - 1, 5, z), post);
            m.put(new BlockPos(midX + 1, 5, z), post);
            m.put(new BlockPos(midX, 7, z), beamZ);
        }
        m.remove(new BlockPos(midX, 5, 0));
        m.remove(new BlockPos(midX, 6, 0));
        m.put(new BlockPos(midX, 7, -1), beamZ);
        m.put(new BlockPos(midX, 7, maxZ + 1), beamZ);
        m.put(new BlockPos(midX, 6, -1), lantern);
        // Hay loft, reached by a ladder on the back wall.
        fill(m, 1, maxX - 1, 4, 4, 1, maxZ - 1, loft);
        m.put(new BlockPos(midX, 4, 2), Blocks.SPRUCE_PLANKS.defaultBlockState()); // a lantern can't hang off a slab
        for (int y = 1; y <= 4; y++) {
            m.put(new BlockPos(4, y, 3), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
        m.put(new BlockPos(1, 5, 2), along(Blocks.HAY_BLOCK, Direction.Axis.Z));
        m.put(new BlockPos(1, 5, 3), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        m.put(new BlockPos(2, 5, 3), along(Blocks.HAY_BLOCK, Direction.Axis.Y));
        m.put(new BlockPos(2, 6, 3), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        m.put(new BlockPos(5, 5, 2), along(Blocks.HAY_BLOCK, Direction.Axis.Z));
        // Along the back wall: the loot chest, a trough and feed. The rest of the floor belongs to the horses.
        m.put(new BlockPos(1, 1, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(new BlockPos(1, 1, 3), StructureParts.lootChest("skyseed:chests/stable"));
        m.put(new BlockPos(2, 1, 3), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        m.put(new BlockPos(5, 1, 3), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        m.put(new BlockPos(midX, 3, 2), lantern);
        // Outside clutter: stacked bales on one side, a barrel and a rain butt on the other.
        m.put(new BlockPos(maxX + 1, 1, 1), along(Blocks.HAY_BLOCK, Direction.Axis.Z));
        m.put(new BlockPos(maxX + 1, 1, 2), along(Blocks.HAY_BLOCK, Direction.Axis.X));
        m.put(new BlockPos(maxX + 1, 2, 2), along(Blocks.HAY_BLOCK, Direction.Axis.Z));
        m.put(new BlockPos(-1, 1, 3), Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(-1, 1, 1), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));

        linkFences(m);
        anchor(m, bes, new BlockPos(midX, 0, 2), "minecraft:coarse_dirt");
        return shifted(new Built(m, bes), 1, 1);
    }

    /**
     * The Aquarium: a 9×9 tank of water three deep in a prismarine frame, lit at the corners, with steps up to a landing on
     * the rim. Inside a rock arch and a reef along the back, kelp and seagrass, all clear of the middle 3×3 where the animals
     * arrive. Turtles and axolotls step up a whole block, so the rim's coping has to stay out of reach of the highest thing
     * they can stand on in there (the top of the arch).
     */
    private static Built aquarium() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState brick = Blocks.PRISMARINE_BRICKS.defaultBlockState();
        final BlockState dark = Blocks.DARK_PRISMARINE.defaultBlockState();
        final BlockState coping = Blocks.DARK_PRISMARINE_SLAB.defaultBlockState();
        final BlockState rock = Blocks.PRISMARINE.defaultBlockState();
        final BlockState lamp = Blocks.SEA_LANTERN.defaultBlockState();
        final int max = 8;
        final int mid = 4;

        // The tank: dark corner posts, a brick post mid-side and a brick rim, glass between, coping on top.
        fill(m, 0, max, 0, 0, 0, max, dark);
        fill(m, 1, max - 1, 0, 0, 1, max - 1, Blocks.SAND.defaultBlockState());
        fill(m, 1, max - 1, 1, 3, 1, max - 1, Blocks.WATER.defaultBlockState());
        for (int i = 0; i <= max; i++) {
            for (int y = 1; y <= 5; y++) {
                final BlockState b = i % max == 0 ? (y < 5 ? dark : lamp) : y == 5 ? coping : y == 4 || i == mid ? brick : Blocks.GLASS.defaultBlockState();
                for (final int edge : new int[]{0, max}) {
                    m.put(new BlockPos(i, y, edge), b);
                    m.put(new BlockPos(edge, y, i), b);
                }
            }
            // A footing round it. Not at the corners: the levelled ground is round.
            m.put(new BlockPos(i, 1, -1), stair(Blocks.PRISMARINE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM));
            m.put(new BlockPos(i, 1, max + 1), stair(Blocks.PRISMARINE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM));
            m.put(new BlockPos(-1, 1, i), stair(Blocks.PRISMARINE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM));
            m.put(new BlockPos(max + 1, 1, i), stair(Blocks.PRISMARINE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM));
        }
        for (final int x : new int[]{0, max}) {
            for (final int z : new int[]{0, max}) {
                m.put(new BlockPos(x, 6, z), coping);
            }
        }
        // Steps along the front, up to a landing level with the rim.
        for (int step = 1; step <= 3; step++) {
            fill(m, step, step, 1, step - 1, -1, -1, dark);
            m.put(new BlockPos(step, step, -1), stair(Blocks.DARK_PRISMARINE_STAIRS, Direction.EAST, Half.BOTTOM));
        }
        fill(m, 4, 5, 1, 3, -1, -1, dark);
        fill(m, 4, 5, 4, 4, -1, -1, coping.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP));

        // The bottom: lanterns let into the sand, gravel patches.
        for (final int[] c : new int[][]{{2, 2}, {6, 6}, {2, 6}, {6, 2}}) {
            m.put(new BlockPos(c[0], 0, c[1]), lamp);
        }
        for (final int[] c : new int[][]{{3, 3}, {5, 4}, {4, 6}, {1, 5}, {7, 3}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.GRAVEL.defaultBlockState());
        }
        // A rock arch along the back, a reef in its corner and a smaller one across from it.
        fill(m, 1, 2, 1, 1, 7, 7, rock);
        m.put(new BlockPos(2, 2, 7), rock);
        m.put(new BlockPos(2, 3, 7), wet(stair(Blocks.PRISMARINE_STAIRS, Direction.EAST, Half.BOTTOM)));
        fill(m, 3, 5, 3, 3, 7, 7, rock);
        fill(m, 6, 6, 1, 3, 7, 7, rock);
        m.put(new BlockPos(1, 2, 7), wet(Blocks.HORN_CORAL.defaultBlockState()));
        m.put(new BlockPos(7, 1, 7), Blocks.BRAIN_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(7, 2, 7), Blocks.FIRE_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(7, 3, 7), wet(Blocks.FIRE_CORAL.defaultBlockState()));
        m.put(new BlockPos(7, 1, 6), Blocks.TUBE_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(7, 2, 6), wet(Blocks.TUBE_CORAL_FAN.defaultBlockState()));
        m.put(new BlockPos(6, 1, 6), wet(Blocks.BRAIN_CORAL_FAN.defaultBlockState()));
        m.put(new BlockPos(7, 1, 5), wet(Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES, 3)));
        m.put(new BlockPos(1, 1, 1), Blocks.HORN_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(1, 2, 1), wet(Blocks.BUBBLE_CORAL.defaultBlockState()));
        m.put(new BlockPos(2, 1, 1), wet(Blocks.FIRE_CORAL_FAN.defaultBlockState()));
        m.put(new BlockPos(1, 1, 2), wet(Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES, 2)));
        // Kelp (fully grown, so it stays below the surface), seagrass, and lily pads on top.
        for (final int[] k : new int[][]{{7, 1, 3}, {6, 1, 2}, {7, 2, 2}, {1, 5, 3}, {1, 4, 2}}) {
            fill(m, k[0], k[0], 1, k[2] - 1, k[1], k[1], Blocks.KELP_PLANT.defaultBlockState());
            m.put(new BlockPos(k[0], k[2], k[1]), Blocks.KELP.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25));
        }
        for (final int[] c : new int[][]{{2, 5}, {5, 1}, {3, 6}, {4, 1}, {6, 3}, {2, 4}}) {
            m.put(new BlockPos(c[0], 1, c[1]), Blocks.SEAGRASS.defaultBlockState());
        }
        for (final int[] c : new int[][]{{3, 1}, {6, 5}, {1, 6}}) {
            m.put(new BlockPos(c[0], 1, c[1]), Blocks.TALL_SEAGRASS.defaultBlockState());
            m.put(new BlockPos(c[0], 2, c[1]), Blocks.TALL_SEAGRASS.defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        }
        for (final int[] c : new int[][]{{2, 2}, {6, 6}, {5, 2}}) {
            m.put(new BlockPos(c[0], 4, c[1]), Blocks.LILY_PAD.defaultBlockState());
        }
        // Anchor last, so the floor above doesn't overwrite the jigsaw block.
        anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:sand");
        return shifted(new Built(m, bes), 1, 1); // room for the footing and the steps
    }

    /** {@code state} standing in water. */
    private static BlockState wet(BlockState state) {
        return state.setValue(BlockStateProperties.WATERLOGGED, true);
    }
}
