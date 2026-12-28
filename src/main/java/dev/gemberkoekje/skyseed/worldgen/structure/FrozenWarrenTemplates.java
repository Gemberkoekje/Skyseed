package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The <b>Frozen Warren</b> — skyseed's home-curated stand-in for Iron's Spells' <b>Ice Spider Den</b>, whose own jigsaw
 * sprawls a deep cavern that hangs out under a floating island. This is one deliberate, self-contained piece with a
 * <em>known</em> footprint and depth, so it always fits inside a Huge Frozen island's body: a ring of bent ice fangs on the
 * surface, two of which close over the way in like jaws, a ladder down a grown pillar of ice, and a single bounded cavern
 * below — carved into the island (explicit air) and lined with an ice shell (so the interior reads as an ice den and is
 * enclosed even where the island body thins). Down there are banks of snow, icicles, bones, nests, and prey wrapped in silk
 * under the roof. A cave-spider spawner sits in the largest nest (the mod's cryomancer/ice-spiders come from the theme's
 * {@code mobs} pack); an underwater-ruin chest between two tusks of ice is the reward. Laid out round its anchor at (0, 0),
 * the way in to +Z.
 *
 * <p>The piece is 13×13 and 20 tall; the host rare {@code sink}s it 10 so the floor between the fangs (structure y=10) sits
 * at the island surface, the cavern (y=1–8) buried below, the fangs (y=11–19) above. See {@code IRONSTRUCTUREREBUILDPLAN.md}.
 *
 * <p>Snow layers do not stay on ice or packed ice, only on snow or blue ice: {@link #bedSnow} sees to that.
 */
public final class FrozenWarrenTemplates {
    private FrozenWarrenTemplates() {}

    private static final int REACH = 6;         // 13×13 footprint, anchor at the centre
    private static final int SURFACE_Y = 10;    // the floor between the fangs; sink 10 seats this at the island surface

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState PACKED = Blocks.PACKED_ICE.defaultBlockState();
    private static final BlockState BLUE = Blocks.BLUE_ICE.defaultBlockState();
    private static final BlockState SNOW = Blocks.SNOW_BLOCK.defaultBlockState();
    private static final BlockState WEB = Blocks.COBWEB.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("warren.nbt"), warren());
    }

    private static Built warren() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        cavern(m);
        pillars(m);
        snowBanks(m);
        larder(m);
        nests(m, bes);
        tomb(m, bes);
        surface(m);
        fangs(m);
        jaws(m);
        drifts(m);

        // Icicles and the tips of the fangs: a pane that touches nothing is a thin rod. Beside anything solid it would
        // grow an arm toward it, so each hangs or stands clear on all four sides.
        put(m, Blocks.WHITE_STAINED_GLASS_PANE.defaultBlockState(),
                -4, 5, 3, -3, 5, 4, -2, 7, -2, -1, 8, 1, 1, 7, 1, 1, 8, 1, 2, 6, 0, 2, 7, 0, 2, 7, 2, 4, 4, -1, 2, 3, 3,
                -1, 13, 4, 1, 13, 4, -4, 16, 1, -3, 16, 4, -3, 19, -3, -1, 14, -5, 0, 17, 4, 3, 16, 4, 3, 17, -3, 4, 16, 0);
        put(m, PACKED, 2, 8, 0); // the root of the longest one
        bedSnow(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:packed_ice");
        return shifted(new Built(m, bes), REACH, REACH);
    }

    /**
     * The buried cavern (y0 floor, y1-8 hollow, y9 ceiling), carved into the island body: narrow at the floor, a bulge
     * through the middle, doming shut toward the ceiling. Each column's radius is jittered so the walls read organic, not a
     * cylinder. Inside is air (it carves the island), round it a one-block ice shell that encloses it even where the island
     * body thins, above and below solid discs of ice.
     */
    private static void cavern(Map<BlockPos, BlockState> m) {
        final int[] airR2 = {0, 15, 24, 25, 25, 23, 18, 14, 8}; // index by y (0..8)
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                final int d2 = x * x + z * z;
                if (d2 <= 40) {
                    m.put(new BlockPos(x, 0, z), ice(x, 0, z));
                    m.put(new BlockPos(x, 9, z), ice(x, 9, z));
                }
                for (int y = 1; y <= 8; y++) {
                    final int r2 = airR2[y] + Math.floorMod((x + REACH) * 13 + (z + REACH) * 7 + y * 5, 5) - 2;
                    if (d2 <= r2) {
                        m.put(new BlockPos(x, y, z), AIR);
                    } else if (d2 <= r2 + 9) {
                        m.put(new BlockPos(x, y, z), ice(x, y, z));
                    }
                }
            }
        }
    }

    /** Pillars that thicken toward the floor and the roof. The middle one carries the ladder, up to the surface. */
    private static void pillars(Map<BlockPos, BlockState> m) {
        for (int y = 1; y <= SURFACE_Y; y++) {
            m.put(new BlockPos(0, y, -1), ice(0, y, -1));
            m.put(new BlockPos(0, y, 0), Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
            m.put(new BlockPos(0, y, 1), AIR); // climb space
            if (y <= 2 || y >= 7) {
                m.put(new BlockPos(0, y, -2), PACKED);
            }
            if (y <= 3 || y >= 6) {
                m.put(new BlockPos(-1, y, -1), y == 2 || y == 7 ? BLUE : PACKED);
            }
            if (y <= 1 || y >= 7) {
                m.put(new BlockPos(1, y, -1), PACKED);
            }
        }
        for (final int side : new int[]{-1, 1}) { // at (-3, 2) and (3, -2)
            final int x = 3 * side;
            final int z = -2 * side;
            for (int y = 1; y <= 8; y++) {
                m.put(new BlockPos(x, y, z), y % 3 == 0 ? BLUE : PACKED);
            }
            put(m, PACKED, x + 1, 1, z, x + 1, 7, z, x + 1, 8, z, x, 1, z - side, x, 7, z - side, x, 8, z - side);
        }
        put(m, BLUE, 2, 1, 3); // a stump with an icicle on it
        put(m, PACKED, 2, 2, 3, 1, 1, 3, 2, 1, 4);
    }

    /** Snow banked against the walls of the cave, thinning out toward the middle. */
    private static void snowBanks(Map<BlockPos, BlockState> m) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                final BlockPos p = new BlockPos(x, 1, z);
                if (m.get(p) != AIR || x == 3 && Math.abs(z) <= 1 || z == 0 && (x == 2 || x == -3)) {
                    continue;
                }
                final int d2 = x * x + z * z;
                final int roll = scatter(x, 1, z, 4);
                if (d2 >= 13 && roll != 0) {
                    m.put(p, SNOW);
                } else if (d2 >= 9) {
                    m.put(p, layers(d2 >= 13 ? 6 : 2 + roll));
                } else if (d2 >= 5 && roll < 2) {
                    m.put(p, layers(1));
                }
            }
        }
    }

    /** The larder: prey wrapped in silk, hung from the roof. */
    private static void larder(Map<BlockPos, BlockState> m) {
        put(m, WEB, -2, 6, 2, 2, 6, -3, -3, 7, -2);
        put(m, Blocks.WHITE_WOOL.defaultBlockState(), -2, 5, 2, -2, 4, 2, 2, 5, -3, -3, 6, -2);
    }

    /** Two nests of snow and silk, the spawner in the larger one; bones on the floor and webs in the corners of the roof. */
    private static void nests(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        final BlockPos spawner = new BlockPos(-3, 1, 0);
        m.put(spawner, Blocks.SPAWNER.defaultBlockState());
        bes.put(spawner, StructureParts.mobSpawner("minecraft:cave_spider"));
        put(m, SNOW, -4, 1, -1, -4, 1, 0, -4, 1, 1);
        drift(m, 2, -2, 1, 0);
        drift(m, 3, -4, 2, -1);
        drift(m, 4, -4, 2, 1);
        drift(m, 5, -3, 1, -1, 1, 1, 4);
        drift(m, 6, -3, 1, 1, 0, 1, 4);
        drift(m, 7, -1, 1, 4);
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.X), -2, 1, -2, 1, 1, 2);
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.Z), -1, 1, -3, 2, 1, -3);
        put(m, skull(6), -2, 1, -3);
        put(m, WEB, -4, 2, 0, -3, 2, 1, 0, 1, 3, 3, 6, -3, -3, 6, 3, -4, 5, -2, 4, 5, 2);
    }

    /** The tomb: a dais of blue ice, two tusks, and the chest between them before a cold light (Iron's essence reaches the
     *  chest via the underwater_ruin_big GLM). */
    private static void tomb(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        fill(m, 3, 4, 1, 1, -1, 1, BLUE);
        put(m, BLUE, 4, 2, -1, 4, 2, 1);
        put(m, PACKED, 4, 3, -1, 4, 3, 1);
        drift(m, 3, 3, 2, -1, 3, 2, 1);
        drift(m, 2, 2, 1, 0);
        final BlockPos chest = new BlockPos(3, 2, 0);
        m.put(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(chest, StructureParts.lootChest("minecraft:chests/underwater_ruin_big"));
        put(m, AIR, 3, 3, 0, 4, 3, 0);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), 4, 2, 0);
    }

    /** The surface (y10): ice in the middle, more and more snow toward the edge, and the mouth of the shaft left open. */
    private static void surface(Map<BlockPos, BlockState> m) {
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                final int d2 = x * x + z * z;
                if (d2 <= 34 && !(x == 0 && (z == 0 || z == 1))) {
                    final boolean snowy = d2 >= 20 && scatter(x, SURFACE_Y, z, 3) != 0 || scatter(x, 9, z, 5) == 0;
                    m.put(new BlockPos(x, SURFACE_Y, z), snowy ? SNOW : ice(x, SURFACE_Y, z));
                }
            }
        }
    }

    /** Five fangs in a ring, broad at the foot, all but the smallest bent toward the middle. */
    private static void fangs(Map<BlockPos, BlockState> m) {
        // each foot: dx, dz, height
        fang(m, -4, -3, 8, 1, 0, 0, 1, 4, 0, -1, 3, 1, 0, 5, 1, -1, 2, -1, 0, 2, -1, 1, 1);
        fang(m, 3, -4, 6, 0, 1, 1, 0, 3, -1, 0, 2, 0, 1, 4, 1, 1, 2, 0, -1, 1);
        fang(m, 5, 0, 5, -1, 0, 0, -1, 2, 0, 1, 3, -1, 0, 3, 1, 0, 1);
        fang(m, -5, 1, 5, 1, 0, 0, 1, 3, 1, 0, 3, -1, 0, 1);
        fang(m, -1, -5, 3, 0, 0, 1, 0, 2, -1, 0, 1);
    }

    /**
     * One fang at {@code (x, z)}: a column of {@code height} that steps over by {@code (dx, dz)} for its last two blocks,
     * and feet of ice against it, those of two and higher with a cap of snow.
     */
    private static void fang(Map<BlockPos, BlockState> m, int x, int z, int height, int dx, int dz, int... feet) {
        final int foot = SURFACE_Y + 1;
        final boolean bent = dx != 0 || dz != 0;
        for (int i = 0; i < height; i++) {
            if (!bent || i < height - 1) {
                m.put(new BlockPos(x, foot + i, z), i < height - 3 ? BLUE : PACKED);
            }
            if (bent && i >= height - 2) {
                m.put(new BlockPos(x + dx, foot + i, z + dz), PACKED);
            }
        }
        for (int i = 0; i < feet.length; i += 3) {
            final int fx = x + feet[i];
            final int fz = z + feet[i + 1];
            final int high = feet[i + 2];
            for (int y = foot; y < foot + high; y++) {
                m.put(new BlockPos(fx, y, fz), high > 1 && y == foot + high - 1 ? SNOW : ice(fx, y, fz));
            }
            if (high > 1) {
                drift(m, 3, fx, foot + high, fz);
            }
        }
    }

    /** The way in, to +Z: the two largest fangs meet over it, with teeth hanging down. */
    private static void jaws(Map<BlockPos, BlockState> m) {
        for (final int side : new int[]{-1, 1}) {
            final int x = 3 * side;
            final int high = side < 0 ? 5 : 4;
            for (int i = 0; i < high; i++) {
                m.put(new BlockPos(x, SURFACE_Y + 1 + i, 4), i < high - 2 ? BLUE : PACKED);
            }
            for (int y = SURFACE_Y + 1; y <= SURFACE_Y + 3; y++) {
                m.put(new BlockPos(x, y, 3), ice(x, y, 3));
                if (y <= SURFACE_Y + 2) {
                    m.put(new BlockPos(x + side, y, 4), ice(x + side, y, 4));
                }
            }
            m.put(new BlockPos(x, SURFACE_Y + 1, 5), ice(x, SURFACE_Y + 1, 5));
            put(m, PACKED, 2 * side, 14, 4, 2 * side, 15, 4, side, 14, 4, side, 15, 4, side, 16, 4);
        }
        put(m, PACKED, 3, 15, 4);
        put(m, BLUE, 0, 16, 4);
    }

    /** Snow blown between the fangs, silk across the gaps, and the first bones. */
    private static void drifts(Map<BlockPos, BlockState> m) {
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                final int d2 = x * x + z * z;
                final BlockPos p = new BlockPos(x, SURFACE_Y + 1, z);
                if (d2 >= 9 && d2 <= 34 && Math.abs(x) > 1 && !m.containsKey(p)) {
                    m.put(p, layers(1 + scatter(x, SURFACE_Y + 1, z, 4) + (d2 > 20 ? 1 : 0)));
                }
            }
        }
        put(m, WEB, -5, 12, -1, 4, 12, -2, 4, 13, -2, -4, 13, 3, -2, 12, -4);
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.Z), 2, 11, 1);
        put(m, skull(9), -2, 11, 2);
    }

    /** Lays every snow layer on snow: it would pop off ice and packed ice at the first update. */
    private static void bedSnow(Map<BlockPos, BlockState> m) {
        for (final BlockPos p : List.copyOf(m.keySet())) {
            final BlockState below = m.get(p.below());
            if (m.get(p).is(Blocks.SNOW) && below != null && (below.is(Blocks.ICE) || below.is(Blocks.PACKED_ICE))) {
                m.put(p.below(), SNOW);
            }
        }
    }

    private static BlockState layers(int count) {
        return Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, count);
    }

    private static BlockState skull(int rotation) {
        return Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, rotation);
    }

    /** A deterministic frozen mix for the warren: mostly packed ice, blue-ice veins, a little clear ice. */
    private static BlockState ice(int x, int y, int z) {
        return switch (Math.floorMod((x + REACH) * 7 + y * 13 + (z + REACH) * 5, 7)) {
            case 5 -> BLUE;
            case 6 -> Blocks.ICE.defaultBlockState();
            default -> PACKED;
        };
    }
}
