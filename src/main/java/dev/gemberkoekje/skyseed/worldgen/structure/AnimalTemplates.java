package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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

    /** A square oak-fence ring at y=1 (perimeter of an {@code n}×{@code n} pad), with gates north and south. */
    private static void fenceRing(Map<BlockPos, BlockState> m, int n) {
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final int max = n - 1, mid = n / 2;
        for (int x = 0; x < n; x++) {
            for (int z = 0; z < n; z++) {
                if (x == 0 || x == max || z == 0 || z == max) {
                    m.put(new BlockPos(x, 1, z), fence);
                }
            }
        }
        final BlockState gate = Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.NORTH);
        m.put(new BlockPos(mid, 1, 0), gate);
        m.put(new BlockPos(mid, 1, max), gate);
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

    /** 🌾 Pasture: a 7×7 fenced field with a hay bale and a water trough. */
    private static Built pasturePen() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        anchor(m, bes, new BlockPos(3, 0, 3), "minecraft:grass_block");
        fenceRing(m, 7);
        m.put(new BlockPos(2, 1, 2), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(new BlockPos(4, 1, 4), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        connectFences(m);
        return new Built(m, bes);
    }

    /** 🐔 Poultry: a small enclosed 5×5 coop (chickens jump fences) with a gabled roof, composter and hay. */
    private static Built poultryCoop() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:grass_block");
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        final int max = 4, mid = 2;
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                if (x == 0 || x == max || z == 0 || z == max) {
                    m.put(new BlockPos(x, 1, z), plank); // walls
                    m.put(new BlockPos(x, 2, z), plank);
                }
                m.put(new BlockPos(x, 3, z), plank); // flat ceiling (keeps the birds in under the gable)
            }
        }
        // A 2-tall gated doorway in the front wall.
        m.put(new BlockPos(mid, 1, 0), Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(FenceGateBlock.FACING, Direction.NORTH));
        m.remove(new BlockPos(mid, 2, 0));
        m.put(new BlockPos(1, 1, 1), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(new BlockPos(3, 1, 3), Blocks.COMPOSTER.defaultBlockState());
        m.put(new BlockPos(mid, 2, mid), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        // Pitched gable roof over the coop, sitting on the y3 ceiling.
        StructureParts.gableRoof(m, 0, max, 0, max, 3, plank, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, 0);
        return new Built(m, bes);
    }

    /** 🐑 Wool Farm: a roomy 9×9 fenced pen with a partial inner divider (color-sorting hint). */
    private static Built woolPen() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        anchor(m, bes, new BlockPos(4, 0, 4), "minecraft:grass_block");
        fenceRing(m, 9);
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        for (int x = 1; x <= 7; x++) {
            if (x != 4) { // leave a gap to pass through
                m.put(new BlockPos(x, 1, 6), fence);
            }
        }
        m.put(new BlockPos(2, 1, 2), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(new BlockPos(6, 1, 2), Blocks.HAY_BLOCK.defaultBlockState());
        connectFences(m);
        return new Built(m, bes);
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

    /** 🌊 Aquarium: a 9×9 glass tank of water over a sea-lantern-lit sand floor with coral and lily pads. */
    private static Built aquarium() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState sand = Blocks.SAND.defaultBlockState();
        final BlockState glass = Blocks.GLASS.defaultBlockState();
        final BlockState water = Blocks.WATER.defaultBlockState();
        final int max = 8;
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                m.put(new BlockPos(x, 0, z), sand); // floor
                final boolean perim = x == 0 || x == max || z == 0 || z == max;
                if (perim) {
                    for (int y = 1; y <= 4; y++) {
                        m.put(new BlockPos(x, y, z), glass); // tank walls
                    }
                } else {
                    for (int y = 1; y <= 3; y++) {
                        m.put(new BlockPos(x, y, z), water); // the water body
                    }
                }
            }
        }
        // Sea lanterns underfoot, coral, and lily pads on the surface.
        for (int[] c : new int[][]{{2, 2}, {6, 6}, {2, 6}, {6, 2}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.SEA_LANTERN.defaultBlockState());
        }
        m.put(new BlockPos(3, 0, 3), Blocks.TUBE_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(5, 0, 5), Blocks.BRAIN_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(5, 0, 3), Blocks.HORN_CORAL_BLOCK.defaultBlockState());
        m.put(new BlockPos(2, 4, 2), Blocks.LILY_PAD.defaultBlockState());
        m.put(new BlockPos(6, 4, 6), Blocks.LILY_PAD.defaultBlockState());
        // Anchor last, so the sand-floor loop above doesn't overwrite the jigsaw block.
        anchor(m, bes, new BlockPos(4, 0, 4), "minecraft:sand");
        return new Built(m, bes);
    }
}
