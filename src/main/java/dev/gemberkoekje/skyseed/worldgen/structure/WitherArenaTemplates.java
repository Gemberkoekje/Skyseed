package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Wither Arena — the Nether chapter's capstone venue. An enclosed, roofed <b>obsidian</b> bowl (13×13×10) so the
 * Wither's skull explosions can't break the arena or blow you into the void; nether-brick trim courses, glowstone
 * lighting, and a single narrow entrance the boss can't fit through. The floor carries a soul-sand summoning patch
 * (build your Wither there) and a sheltered corner with a <b>charged respawn anchor</b> (set spawn so a death drops
 * you back here, not home) and a {@code bastion_treasure} reward chest behind an arrow-slit window. The Wither is
 * craftable mid-Nether (soul sand from the Soul islands + skulls from the Fortress); this is the survivable place to
 * fight it, for the Nether Star → Beacon. See PLANOFPLANS.md.
 *
 * <p>Note: the plan's "soul-sand floor" gives way to obsidian here — soul sand isn't blast-resistant (and slows you);
 * the floor stays obsidian with a soul-sand summoning patch, which keeps the arena intact through the fight.
 */
public final class WitherArenaTemplates {
    private WitherArenaTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        StructureParts.writeIfAbsent(dir.resolve("arena.nbt"), arena());
    }

    private static Built arena() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState obs = Blocks.OBSIDIAN.defaultBlockState();
        final BlockState nb = Blocks.NETHER_BRICKS.defaultBlockState();
        final BlockState soul = Blocks.SOUL_SAND.defaultBlockState();
        final BlockState glow = Blocks.GLOWSTONE.defaultBlockState();
        final int max = 12, mid = 6, wallTop = 8, roofY = 9;

        // Floor (obsidian) with a 5×5 soul-sand summoning patch in the centre.
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                final boolean soulPatch = x >= mid - 2 && x <= mid + 2 && z >= mid - 2 && z <= mid + 2;
                m.put(new BlockPos(x, 0, z), soulPatch ? soul : obs);
            }
        }
        // Walls (obsidian) with nether-brick trim courses, a narrow entrance on the north wall, glowstone windows.
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                if (x != 0 && x != max && z != 0 && z != max) {
                    continue;
                }
                for (int y = 1; y <= wallTop; y++) {
                    if (x == mid && z == 0 && y <= 3) {
                        continue; // entrance the Wither can't fit through
                    }
                    BlockState w = (y == 1 || y == wallTop) ? nb : obs;
                    final boolean wallLight = y == 4
                            && (((x == 0 || x == max) && z == mid) || ((z == 0 || z == max) && x == mid));
                    if (wallLight) {
                        w = glow;
                    }
                    m.put(new BlockPos(x, y, z), w);
                }
            }
        }
        // Roof (obsidian) — traps the boss — with glowstone panels.
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                final boolean roofLight = (x == mid && z == mid)
                        || (x == 3 && z == 3) || (x == max - 3 && z == max - 3)
                        || (x == 3 && z == max - 3) || (x == max - 3 && z == 3);
                m.put(new BlockPos(x, roofY, z), roofLight ? glow : obs);
            }
        }
        // Sheltered corner (uses the arena's own walls on two sides): inner wall with a doorway, an arrow-slit window,
        // and a low roof — small enough the boss can't reach in. Holds the charged anchor and the reward chest.
        for (int z = 1; z <= 3; z++) {
            for (int y = 1; y <= 3; y++) {
                if (z == 1 && y <= 2) {
                    continue; // doorway from the arena into the shelter
                }
                m.put(new BlockPos(3, y, z), obs);
            }
        }
        for (int x = 1; x <= 2; x++) {
            for (int y = 1; y <= 3; y++) {
                if (x == 2 && y == 2) {
                    continue; // arrow-slit window onto the arena
                }
                m.put(new BlockPos(x, y, 3), obs);
            }
        }
        for (int x = 0; x <= 3; x++) {
            for (int z = 0; z <= 3; z++) {
                m.put(new BlockPos(x, 3, z), obs); // shelter roof
            }
        }
        m.put(new BlockPos(1, 1, 1), Blocks.RESPAWN_ANCHOR.defaultBlockState().setValue(RespawnAnchorBlock.CHARGE, 4));
        m.put(new BlockPos(1, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(1, 1, 2), StructureParts.lootChest("minecraft:chests/bastion_treasure"));

        dress(m, max, mid, roofY);
        StructureParts.anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:soul_sand");
        return StructureParts.shifted(new Built(m, bes), 2, 2);
    }

    /**
     * The fortress front, all of it <em>outside</em> the 13×13 obsidian shell so the fight inside is untouched: corner
     * towers with soul lanterns, sloped buttresses at the thirds of each wall, battlements on the rim, veins of crying
     * obsidian in the walls (every bit as blast-resistant) and a skull-crowned gate.
     */
    private static void dress(Map<BlockPos, BlockState> m, int max, int mid, int roofY) {
        final BlockState brick = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        final BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        final int rim = roofY + 1;
        // Corner towers: an L of three columns round each corner, the outer one taller and carrying the light.
        for (final int ix : new int[]{0, max}) {
            for (final int iz : new int[]{0, max}) {
                final int ox = ix == 0 ? -1 : max + 1, oz = iz == 0 ? -1 : max + 1;
                for (final int[] c : new int[][]{{ix, oz}, {ox, iz}}) {
                    fill(m, c[0], c[0], 0, rim + 1, c[1], c[1], brick);
                    m.put(new BlockPos(c[0], 5, c[1]), cracked);
                }
                fill(m, ix, ix, rim, rim + 1, iz, iz, brick);
                fill(m, ox, ox, 0, rim + 2, oz, oz, brick);
                m.put(new BlockPos(ox, 4, oz), chiseled);
                m.put(new BlockPos(ox, 8, oz), chiseled);
                m.put(new BlockPos(ox, rim + 3, oz), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
                m.put(new BlockPos(ox, rim + 4, oz), Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        for (final Direction out : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            // Two stepped buttresses a side, both slopes leaning on the wall.
            for (final int t : new int[]{3, max - 3}) {
                final BlockPos foot = outside(out, t, max);
                fill(m, foot.getX(), foot.getX(), 0, 6, foot.getZ(), foot.getZ(), brick);
                m.put(foot.above(3), chiseled);
                final BlockState slope = stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, out.getOpposite(), Half.BOTTOM);
                m.put(foot.above(7), slope);
                final BlockPos step = foot.relative(out);
                fill(m, step.getX(), step.getX(), 0, 2, step.getZ(), step.getZ(), brick);
                m.put(step.above(3), slope);
            }
            // Battlements along the rim, and the wall's crying-obsidian veins.
            for (int t = 1; t < max; t++) {
                m.put(outside(out, t, max).relative(out.getOpposite()).above(rim),
                        t % 2 == 0 ? brick : Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState());
            }
            for (final int[] v : VEINS) {
                m.computeIfPresent(outside(out, v[0], max).relative(out.getOpposite()).above(v[1]),
                        (p, was) -> was.is(Blocks.OBSIDIAN) ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : was);
            }
        }
        // The gate in the north wall: chiselled jambs under skulls (rotation 0 looks north, at whoever comes), a lintel, and
        // a soul fire either side. Plain skeleton skulls on purpose: wither ones would be two thirds of a free Wither.
        for (final int x : new int[]{mid - 1, mid + 1}) {
            fill(m, x, x, 0, 4, -1, -1, chiseled);
            m.put(new BlockPos(x, 5, -1), Blocks.SKELETON_SKULL.defaultBlockState());
        }
        m.put(new BlockPos(mid, 4, -1), Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        m.put(new BlockPos(mid - 2, 1, -1), Blocks.SOUL_CAMPFIRE.defaultBlockState());
        m.put(new BlockPos(mid + 2, 1, -1), Blocks.SOUL_CAMPFIRE.defaultBlockState());
    }

    /** Where crying obsidian shows in each wall: {along the wall, height}. */
    private static final int[][] VEINS = {{5, 6}, {5, 7}, {6, 7}, {7, 5}, {7, 6}, {1, 6}, {1, 7}, {11, 3}, {11, 4}, {10, 5}, {2, 3}, {5, 3}};

    /** The ground cell just outside the {@code out} wall, {@code t} blocks along it (clockwise walls run the other way,
     *  so opposite faces don't mirror each other). */
    private static BlockPos outside(Direction out, int t, int max) {
        return switch (out) {
            case NORTH -> new BlockPos(t, 0, -1);
            case SOUTH -> new BlockPos(max - t, 0, max + 1);
            case WEST -> new BlockPos(-1, 0, max - t);
            default -> new BlockPos(max + 1, 0, t);
        };
    }
}
