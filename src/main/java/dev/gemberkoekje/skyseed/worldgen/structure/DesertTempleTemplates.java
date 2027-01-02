package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The desert temple's buried treasure chamber, like the original: anchored on its ROOF so it sits flush with
 * the (all-sandstone) island surface and the chamber hangs buried below, with a single hole in the roof centre
 * inviting a drop-in. Four chests ({@code minecraft:chests/desert_pyramid}) line the walls; a pressure plate
 * sits dead-centre on the floor over a single TNT block, directly under the hole — drop in carelessly and you land
 * on it. A blast-resistant obsidian floor sits below the charge so the blast can't punch the island's bottom out
 * (it's buried under the floor, so only shows once it goes off). The plate is baked as a wool marker and swapped in
 * by {@link Traps} after the jigsaw assembles (fragile blocks pop on that path); the interior is carved with air.
 *
 * <p>Above ground stands what the desert left of the temple: two pylon stumps with their painted bands, a paved way in
 * and broken walls round the hole. Its lowest course ({@code y6}) disappears in the sand on the desert islands, which
 * sink the temple a block, and stands on the surface on the temple's own seed.
 */
public final class DesertTempleTemplates {
    private DesertTempleTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        StructureParts.writeIfAbsent(dir.resolve("chamber.nbt"), chamber());
        StructureParts.writeIfAbsent(dir.resolve("pyramid.nbt"), pyramid());
    }

    private static Built chamber() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        vault(m, bes);
        ruin(m);
        // The anchor sits in the hole and turns to air, so the hole is the exact middle of the island and its pad.
        StructureParts.anchor(m, bes, new BlockPos(2, 5, 2), "minecraft:air");
        return shifted(new Built(m, bes), 2, 2); // the ruin reaches two blocks out on every side
    }

    /** The other temple: a step pyramid over the same vault. The needles at its entrance reach one block further out. */
    private static Built pyramid() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        vault(m, bes);
        pyramidSteps(m);
        pyramidCollapse(m);
        pyramidFront(m);
        StructureParts.anchor(m, bes, new BlockPos(2, 5, 2), "minecraft:air");
        return shifted(new Built(m, bes), 2, 3);
    }

    /** The buried part: four chests in a painted chamber, with the trap under the hole in its roof. */
    private static void vault(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        final BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();
        final BlockState cut = Blocks.CUT_SANDSTONE.defaultBlockState();
        final BlockState tnt = Blocks.TNT.defaultBlockState();
        final BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        final BlockState air = Blocks.AIR.defaultBlockState();
        final int max = 4, mid = 2;

        // The chamber is anchored on its ROOF (y5) so it lands flush with the island surface and hangs buried
        // below — like the original. The interior is carved with explicit air; only the roof's centre is open.
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                final boolean perim = x == 0 || x == max || z == 0 || z == max;
                final boolean centre = x == mid && z == mid;
                m.put(new BlockPos(x, 0, z), obsidian);                        // y0 blast-resistant floor under the trap
                m.put(new BlockPos(x, 1, z), centre ? tnt : sandstone);        // y1 floor; centre TNT = the single trigger
                for (int y = 2; y <= 4; y++) {
                    m.put(new BlockPos(x, y, z), perim ? cut : air);           // y2-4 walls, hollow interior
                }
                m.put(new BlockPos(x, 5, z), centre ? air : sandstone);        // y5 roof; a hole over the centre
            }
        }
        // The central pressure-plate trap, baked as a wool marker swapped in by Traps after assembly — it sits
        // on the floor's centre TNT directly under the roof hole. Drop in carelessly and you land on it: the
        // centre TNT fires (a single charge, over an obsidian floor so it can't void the island's bottom).
        // Disarm it (mine it from above) or pillar down past it.
        m.put(new BlockPos(mid, 2, mid), Blocks.YELLOW_WOOL.defaultBlockState());

        // Four treasure chests against the walls, facing in.
        m.put(new BlockPos(1, 2, mid), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(1, 2, mid), StructureParts.lootChest("minecraft:chests/desert_pyramid"));
        m.put(new BlockPos(3, 2, mid), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(3, 2, mid), StructureParts.lootChest("minecraft:chests/desert_pyramid"));
        m.put(new BlockPos(mid, 2, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(new BlockPos(mid, 2, 1), StructureParts.lootChest("minecraft:chests/desert_pyramid"));
        m.put(new BlockPos(mid, 2, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(new BlockPos(mid, 2, 3), StructureParts.lootChest("minecraft:chests/desert_pyramid"));

        // Punch the shaft one more block up (y6) through whatever surface sits above the roof. When this temple
        // is sunk a block (the rare desert-island version), that surface is the island's own sand and only the
        // hole shows; when not sunk it lands a block above the surface (already air), so it's harmless. Every
        // other y6 cell is left absent, so the island's surface stays intact around the hole.
        m.put(new BlockPos(mid, 6, mid), air);

        paint(m);
    }

    /** Four rings on top of each other, each a block further in, with steps on the lower one. Hollow, with a tiled floor round the hole. */
    private static void pyramidSteps(Map<BlockPos, BlockState> m) {
        final BlockState orange = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        for (int x = -2; x <= 6; x++) {
            for (int z = -2; z <= 6; z++) {
                final int away = Math.abs(x - 2) + Math.abs(z - 2);
                if (away > 0) { // the hole stays open
                    m.put(new BlockPos(x, 6, z), away == 1 ? Blocks.BLUE_TERRACOTTA.defaultBlockState() : away == 3 ? orange
                            : scatter(x, 6, z, 3) == 0 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState());
                }
            }
        }
        for (int step = 0; step < 4; step++) {
            final int lo = step - 2;
            final int hi = 6 - step;
            final int y = 7 + 2 * step;
            for (int x = lo; x <= hi; x++) {
                for (int z = lo; z <= hi; z++) {
                    if (x != lo && x != hi && z != lo && z != hi) {
                        continue;
                    }
                    m.put(new BlockPos(x, y, z), scatter(x, y, z, 4) == 0 ? Blocks.CUT_SANDSTONE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState());
                    if (step < 3) {
                        final boolean corner = (x == lo || x == hi) && (z == lo || z == hi);
                        m.put(new BlockPos(x, y + 1, z), !corner && Math.floorMod(x + z, 4) == 0 ? orange : Blocks.CUT_SANDSTONE.defaultBlockState());
                    }
                }
            }
            if (step > 0) {
                StructureParts.hipRoofCourse(m, Blocks.SANDSTONE_STAIRS, lo - 1, hi + 1, y, Half.BOTTOM);
            }
        }
        m.put(new BlockPos(2, 13, 2), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        m.put(new BlockPos(2, 14, 2), Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState());
        put(m, StructureParts.hangingLantern(), -1, 8, 5, 5, 8, 5); // without light monsters would appear in here
    }

    /** The corner beside the entrance has come down, so there is light inside. Its stones and the sand that blew in lie on the floor. */
    private static void pyramidCollapse(Map<BlockPos, BlockState> m) {
        final BlockState sand = Blocks.SAND.defaultBlockState();
        m.keySet().removeIf(p -> p.getY() > 6 && (6 - p.getX()) + (p.getZ() + 2) <= 8
                && (6 - p.getX()) * 1.1 + (p.getZ() + 2) * 0.8 + (p.getY() - 7) * 0.55 < 4.6 + scatter(p.getX(), p.getY(), p.getZ(), 10) * 0.09);
        put(m, sand, 6, 7, -2, 6, 7, -1, 5, 7, -2, 6, 7, 0, 6, 8, 0, 4, 7, -1);
        put(m, Blocks.CUT_SANDSTONE.defaultBlockState(), 5, 7, -1);
        put(m, Blocks.SANDSTONE_SLAB.defaultBlockState(), 6, 8, -1, 4, 8, -1, 5, 7, 1);
        put(m, Blocks.DEAD_BUSH.defaultBlockState(), 5, 8, -2);
    }

    /** The way in between two painted pillars, and a needle on each side of it, one of them broken. */
    private static void pyramidFront(Map<BlockPos, BlockState> m) {
        final BlockState cut = Blocks.CUT_SANDSTONE.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_SANDSTONE.defaultBlockState();
        for (final int x : new int[] {1, 3}) {
            fill(m, x, x, 7, 10, -2, -2, cut);
            put(m, Blocks.BLUE_TERRACOTTA.defaultBlockState(), x, 9, -2);
            put(m, Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState(), x, 11, -2);
        }
        clear(m, 2, 7, -2, 2, 8, -2);
        put(m, chiseled, 2, 9, -2, -1, 7, -3, 5, 7, -3);
        put(m, Blocks.SANDSTONE_SLAB.defaultBlockState(), 2, 10, -2, 5, 9, -3);
        put(m, Blocks.SANDSTONE.defaultBlockState(), -1, 6, -3, 5, 6, -3);
        for (int y = 8; y <= 12; y++) {
            put(m, y % 2 == 0 ? cut : Blocks.SMOOTH_SANDSTONE.defaultBlockState(), -1, y, -3);
        }
        put(m, cut, 5, 8, -3, 2, 6, -3);
        put(m, Blocks.SANDSTONE_WALL.defaultBlockState(), -1, 13, -3);
    }

    /** The chamber's decoration: a painted band at eye height with a chiselled block over each chest, and a marked lid. */
    private static void paint(Map<BlockPos, BlockState> m) {
        final BlockState orange = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        final BlockState blue = Blocks.BLUE_TERRACOTTA.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_SANDSTONE.defaultBlockState();
        for (int i = 1; i <= 3; i++) {
            for (final int wall : new int[] {0, 4}) {
                m.put(new BlockPos(i, 3, wall), i == 2 ? chiseled : orange);
                m.put(new BlockPos(wall, 3, i), i == 2 ? chiseled : orange);
            }
            for (int z = 1; z <= 3; z++) {
                if (i != 2 || z != 2) {
                    m.put(new BlockPos(i, 5, z), i == 2 || z == 2 ? orange : blue);
                }
            }
        }
    }

    /** What still stands of the temple above the chamber, never closed: you can walk in from any side. */
    private static void ruin(Map<BlockPos, BlockState> m) {
        final Block stone = Blocks.SANDSTONE;
        final Block cut = Blocks.CUT_SANDSTONE;
        final BlockState slab = Blocks.SANDSTONE_SLAB.defaultBlockState();
        final BlockState paving = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        final BlockState sunken = Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState();
        final BlockState orange = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        final BlockState blue = Blocks.BLUE_TERRACOTTA.defaultBlockState();

        // Two pylon stumps either side of the way in, one twice as high as the other, with their painted bands.
        column(m, -2, -2, 5, stone);
        column(m, -1, -2, 5, stone);
        column(m, -2, -1, 5, stone);
        column(m, -1, -1, 4, stone);
        fill(m, -2, -1, 8, 8, -2, -2, orange);
        m.put(new BlockPos(-2, 8, -1), orange);
        m.put(new BlockPos(-2, 9, -2), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        m.put(new BlockPos(-1, 9, -2), blue);
        m.put(new BlockPos(-2, 9, -1), blue);
        m.put(new BlockPos(-2, 11, -2), stair(Blocks.SANDSTONE_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(-1, 11, -2), slab);
        m.put(new BlockPos(-2, 11, -1), slab);
        column(m, 5, -2, 3, stone);
        column(m, 6, -2, 3, stone);
        column(m, 5, -1, 3, stone);
        column(m, 6, -1, 2, stone);
        fill(m, 5, 6, 8, 8, -2, -2, orange);
        m.put(new BlockPos(6, 8, -1), orange);
        m.put(new BlockPos(6, 9, -2), slab);
        m.put(new BlockPos(6, 9, -1), stair(Blocks.SANDSTONE_STAIRS, Direction.NORTH, Half.BOTTOM));

        // Broken walls on the other three sides.
        column(m, -2, 1, 2, stone);
        column(m, -2, 2, 2, cut);
        column(m, -2, 3, 1, stone);
        column(m, -2, 5, 1, stone);
        m.put(new BlockPos(-2, 8, 1), slab);
        m.put(new BlockPos(-2, 7, 3), sunken);
        column(m, 6, 0, 1, stone);
        column(m, 6, 2, 1, stone);
        column(m, 6, 3, 2, cut);
        column(m, 6, 4, 3, stone);
        m.put(new BlockPos(6, 7, 2), slab);
        m.put(new BlockPos(6, 8, 3), stair(Blocks.SANDSTONE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        column(m, -2, 6, 2, stone);
        column(m, -1, 6, 1, stone);
        m.put(new BlockPos(-1, 7, 6), slab);
        column(m, 1, 6, 1, stone);
        column(m, 2, 6, 3, cut);
        m.put(new BlockPos(2, 8, 6), Blocks.CHISELED_SANDSTONE.defaultBlockState());
        m.put(new BlockPos(2, 9, 6), slab);
        column(m, 3, 6, 2, stone);
        m.put(new BlockPos(3, 8, 6), stair(Blocks.SANDSTONE_STAIRS, Direction.WEST, Half.BOTTOM));
        column(m, 5, 6, 1, stone);
        column(m, 6, 6, 4, stone);
        m.put(new BlockPos(6, 9, 6), orange);
        m.put(new BlockPos(6, 10, 6), slab);

        // The paved way in, and what fell off.
        fill(m, 1, 3, 6, 6, -2, -2, paving);
        fill(m, 1, 2, 6, 6, -1, -1, paving);
        m.put(new BlockPos(2, 6, 0), paving);
        m.put(new BlockPos(0, 6, -2), sunken);
        m.put(new BlockPos(3, 6, -1), sunken);
        m.put(new BlockPos(4, 6, -1), stone.defaultBlockState());
        m.put(new BlockPos(0, 6, 5), stone.defaultBlockState());
        m.put(new BlockPos(5, 6, 5), cut.defaultBlockState());
        m.put(new BlockPos(4, 6, 5), stone.defaultBlockState());
        m.put(new BlockPos(4, 7, 5), slab);
    }

    /** {@code height} blocks of {@code block}, from the foot course at {@code y6} up. */
    private static void column(Map<BlockPos, BlockState> m, int x, int z, int height, Block block) {
        fill(m, x, x, 6, 5 + height, z, z, block.defaultBlockState());
    }
}
