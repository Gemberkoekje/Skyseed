package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.Mat;
import dev.gemberkoekje.skyseed.worldgen.structure.VillageLandmarks.Site;
import dev.gemberkoekje.skyseed.worldgen.structure.VillageShop.Skin;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.io.IOException;
import java.nio.file.Path;

/**
 * The four plain homes of a Biomes We've Gone village, dressed in the village's {@link Skin} like the {@link VillageShop}s
 * next to them: a cottage with its eaves to the street and an outside chimney, a porch house with its gable to the street,
 * a two-storey tower under a pitched cap, and a long house with a gablet over the door.
 *
 * <p><b>A home takes a shop's place.</b> Surplus shops are replaced by position ({@code Jigsaw.normaliseCappedPieces}), so
 * every home is laid out on the shop's own 7×7 lot, with the door on its middle column. Nothing may reach outside it.
 *
 * <p><b>No work block</b>: a villager would take its job from it. Furnaces, crafting tables and bookshelves are none.
 */
final class VillageHomes {
    private VillageHomes() {}

    /** The far side of the lot, and the column of the door. */
    private static final int MAX = 6, MID = 3;

    /** What a home needs besides the shops' materials: its {@code flora} grows on the {@code yard} in front of it. */
    record Trim(Mat fence, Mat trapdoor, Mat flora, Mat yard, Block rug) {}

    /** Write the four homes of this village. */
    static void generateInto(Path dir, Skin s, Trim t) throws IOException {
        writeIfAbsent(dir.resolve("house_cottage.nbt"), cottage(s, t));
        writeIfAbsent(dir.resolve("house_tower.nbt"), tower(s, t));
        writeIfAbsent(dir.resolve("house_porch.nbt"), porchHouse(s, t));
        writeIfAbsent(dir.resolve("house_long.nbt"), longHouse(s, t));
    }

    /** One room under open rafters, its eaves to the street; the hearth's stack stands outside the end wall. */
    private static Built cottage(Skin s, Trim t) {
        final Site b = new Site(s);
        walls(b, 1, 5, 1, 5, 3);
        b.door(MID, 1);
        b.lay(MID, 0, 0, s.floor());
        windows(b, 2, 2, 1, 4, 2, 1, 1, 2, 3, 3, 2, 5);
        eavesRoof(b);
        for (final int x : new int[]{1, 5}) {
            for (int z = 2; z <= 4; z++) {
                b.lay(x, 4, z, s.panel());
            }
            b.posts(x, 5, 5, 3);
        }
        windows(b, 1, 4, 3);
        for (int y = 1; y <= 8; y++) {
            b.lay(MAX, y, 3, s.chimney());
        }
        b.lay(MAX, 1, 2, s.chimney());
        b.lay(MAX, 1, 4, s.chimney());
        hearth(b, 5, 3, Direction.WEST);

        for (int z = 2; z <= 4; z++) {
            b.beam(MID, 4, z, Direction.Axis.Z);
        }
        b.hangLantern(MID, 3, 3);
        bed(b, 2, 3);
        b.lay(4, 1, 4, Blocks.CRAFTING_TABLE);
        b.lay(MID, 1, 3, t.rug());
        b.lay(MID, 1, 4, t.rug());
        flowers(b, t, 1, 5);
        grass(b, t, 2, 4);
        return b.finish(s.floor());
    }

    /** One room, its gable to the street, behind a deep porch with a rail, a bench and a lamp. */
    private static Built porchHouse(Skin s, Trim t) {
        final Site b = new Site(s);
        walls(b, 1, 5, 2, 6, 3);
        for (int x = 1; x <= 5; x++) {
            b.lay(x, 0, 0, s.panel());
            b.lay(x, 0, 1, s.panel());
        }
        b.door(MID, 2);
        windows(b, 2, 2, 2, 4, 2, 2, 1, 2, 4, 5, 2, 4, 3, 2, 6);
        for (int z = 2; z <= 6; z++) {
            for (int i = 0; i < MID; i++) {
                b.slope(i, 3 + i, z, Direction.EAST);
                b.slope(MAX - i, 3 + i, z, Direction.WEST);
            }
            b.lay(MID, 6, z, s.ridge());
        }
        for (final int z : new int[]{2, 6}) {
            for (int x = 2; x <= 4; x++) {
                b.lay(x, 4, z, s.panel());
            }
            b.posts(MID, 5, 5, z);
        }
        windows(b, MID, 4, 2);

        for (final int x : new int[]{1, 5}) {
            b.lay(x, 1, 0, t.fence());
            b.lay(x, 2, 0, t.fence());
            b.lay(x, 1, 1, t.fence());
        }
        b.lay(2, 1, 0, t.fence());
        b.lay(4, 1, 0, t.fence());
        b.lay(4, 2, 0, s.lantern());
        for (int x = 0; x <= MAX; x++) {
            b.topSlab(x, 3, 1);
            b.lay(x, 3, 0, s.ridge());
        }
        b.slope(2, 1, 1, Direction.SOUTH);

        for (int z = 3; z <= 5; z++) {
            b.beam(MID, 4, z, Direction.Axis.Z);
        }
        b.hangLantern(MID, 3, 4);
        bed(b, 2, 4);
        b.lay(4, 1, 5, Blocks.CRAFTING_TABLE);
        b.lay(4, 1, 4, s.bookshelf());
        b.lay(MID, 1, 4, t.rug());
        b.lay(MID, 1, 5, t.rug());
        return b.finish(s.floor());
    }

    /**
     * Two storeys with a band round each, shuttered windows and a hood over the door, under a pitched cap that hangs out one
     * block over the walls. A ladder goes up to a room with a seat, a shelf and the bell that hangs from its ceiling.
     */
    private static Built tower(Skin s, Trim t) {
        final Site b = new Site(s);
        walls(b, 1, 5, 1, 5, 8, 4, 8);
        b.door(MID, 1);
        b.lay(MID, 0, 0, s.floor());
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                b.lay(x, 4, z, s.board()); // the upper floor
                b.lay(x, 8, z, s.board()); // and its ceiling
            }
        }
        for (int y = 1; y <= 4; y++) {
            b.lay(MID, y, 4, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        }
        windows(b, 1, 2, 3, 5, 2, 3, MID, 6, 1, 1, 6, 3, 5, 6, 3, MID, 6, 5);
        for (final int i : new int[]{2, 4}) {
            shutter(b, t, i, 6, 0, Direction.NORTH);
            shutter(b, t, i, 6, MAX, Direction.SOUTH);
            for (final int y : new int[]{2, 6}) {
                shutter(b, t, 0, y, i, Direction.WEST);
                shutter(b, t, MAX, y, i, Direction.EAST);
            }
        }
        for (int x = 2; x <= 4; x++) {
            b.lay(x, 3, 0, s.ridge());
        }

        // The cap stands on a closed ring, so no course of stairs hangs in the air behind the eaves.
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                b.lay(x, x == 1 || x == 5 || z == 1 || z == 5 ? 9 : 10, z, s.panel());
            }
        }
        b.hipCourse(0, MAX, 9);
        b.hipCourse(1, 5, 10);
        b.hipCourse(2, 4, 11);
        b.lay(MID, 11, 3, s.panel());
        b.doubleSlab(MID, 12, 3);
        b.lay(MID, 13, 3, t.fence());
        b.lay(MID, 9, 3, s.lantern()); // in the closed cap, so no monster appears there

        bed(b, 2, 3);
        b.lay(4, 1, 4, Blocks.CRAFTING_TABLE);
        b.lay(4, 1, 2, s.lantern());
        b.lay(MID, 7, 3, Blocks.BELL.defaultBlockState().setValue(BellBlock.FACING, Direction.NORTH)
                .setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        b.lay(2, 5, 2, s.bookshelf());
        b.lay(2, 6, 2, s.lantern());
        b.slope(4, 5, 2, Direction.NORTH);
        flowers(b, t, 1, 5);
        return b.finish(s.floor());
    }

    /** The family home, as wide as the lot: two beds, open rafters, a gablet on posts over the door and a stack at the back. */
    private static Built longHouse(Skin s, Trim t) {
        final Site b = new Site(s);
        walls(b, 0, MAX, 1, 5, 3);
        b.door(MID, 1);
        eavesRoof(b);
        for (final int x : new int[]{0, MAX}) {
            b.lay(x, 4, 2, s.panel());
            b.lay(x, 4, 4, s.panel());
            b.posts(x, 5, 5, 3);
            windows(b, x, 4, 3, x, 2, 3);
        }
        windows(b, 1, 2, 1, 1, 2, 5, 5, 2, 1, 5, 2, 5);

        for (final int x : new int[]{2, 4}) {
            b.posts(x, 2, 3, 1);
            b.lay(x, 1, 0, t.fence());
            b.lay(x, 2, 0, t.fence());
            b.beam(x, 3, 0, Direction.Axis.Z);
        }
        for (int z = 0; z <= 1; z++) {
            b.slope(2, 4, z, Direction.EAST);
            b.slope(4, 4, z, Direction.WEST);
            b.lay(MID, 5, z, s.ridge());
        }
        b.hangLantern(MID, 3, 0);
        b.beam(MID, 4, 0, Direction.Axis.X);
        windows(b, MID, 4, 1);
        for (int x = 2; x <= 4; x++) {
            b.lay(x, 0, 0, s.floor());
        }

        for (int y = 1; y <= 7; y++) {
            b.lay(MID, y, MAX, s.chimney());
        }
        b.lay(2, 1, MAX, s.chimney());
        b.lay(4, 1, MAX, s.chimney());
        hearth(b, MID, 5, Direction.NORTH);

        for (final int x : new int[]{2, 4}) {
            for (int z = 2; z <= 4; z++) {
                b.beam(x, 4, z, Direction.Axis.Z);
            }
            b.hangLantern(x, 3, 3);
        }
        bed(b, 1, 3);
        bed(b, 5, 3);
        b.lay(4, 1, 4, Blocks.CRAFTING_TABLE);
        b.lay(2, 1, 4, s.bookshelf());
        for (int x = 2; x <= 4; x++) {
            b.lay(x, 1, 3, t.rug());
        }
        flowers(b, t, 0, MAX);
        grass(b, t, 1, 5);
        return b.finish(s.floor());
    }

    // ------------------------------------------------------------------------------------------------------------ parts

    /** The floor and the walls of a room: a masonry foot, corner posts, and the village's band at every height in {@code bands}. */
    private static void walls(Site b, int x0, int x1, int z0, int z1, int top, int... bands) {
        final Skin s = b.s();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                b.lay(x, 0, z, s.floor());
                if (x != x0 && x != x1 && z != z0 && z != z1) {
                    continue;
                }
                b.lay(x, 1, z, s.foot());
                for (int y = 2; y <= top; y++) {
                    b.lay(x, y, z, s.panel());
                }
                for (final int y : bands.length == 0 ? new int[]{top} : bands) {
                    b.lay(x, y, z, s.band());
                }
            }
        }
        for (final int x : new int[]{x0, x1}) {
            b.posts(x, 1, top, z0);
            b.posts(x, 1, top, z1);
        }
    }

    /** A pitched roof over the whole lot with its ridge along the street, on walls three high that stand one block in. */
    private static void eavesRoof(Site b) {
        for (int x = 0; x <= MAX; x++) {
            for (int i = 0; i < MID; i++) {
                b.slope(x, 3 + i, i, Direction.SOUTH);
                b.slope(x, 3 + i, MAX - i, Direction.NORTH);
            }
            b.lay(x, 6, MID, b.s().ridge());
        }
    }

    /** Glass at every x, y, z triple in {@code cells}. */
    private static void windows(Site b, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            b.lay(cells[i], cells[i + 1], cells[i + 2], b.s().glass());
        }
    }

    private static void shutter(Site b, Trim t, int x, int y, int z, Direction facing) {
        b.lay(x, y, z, new Mat(StructureParts.shutter(t.trapdoor().block(), facing), t.trapdoor().id()));
    }

    /** A furnace in the wall, its front toward {@code facing}. */
    private static void hearth(Site b, int x, int z, Direction facing) {
        b.lay(x, 1, z, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
    }

    /** A bed with its foot at {@code (x, z)} and its head one block further from the street. */
    private static void bed(Site b, int x, int z) {
        for (final BedPart part : new BedPart[]{BedPart.FOOT, BedPart.HEAD}) {
            b.lay(x, 1, part == BedPart.FOOT ? z : z + 1, Blocks.RED_BED.defaultBlockState()
                    .setValue(BedBlock.PART, part).setValue(BedBlock.FACING, Direction.SOUTH));
        }
    }

    /** The village's own plant at the street, in each of the columns {@code xs}. */
    private static void flowers(Site b, Trim t, int... xs) {
        for (final int x : xs) {
            b.lay(x, 0, 0, t.yard());
            b.lay(x, 1, 0, t.flora());
        }
    }

    /** The yard between the plants, with grass on it where it is soil: a stilt village has a deck there. */
    private static void grass(Site b, Trim t, int... xs) {
        for (final int x : xs) {
            b.lay(x, 0, 0, t.yard());
            if (t.yard().block() == Blocks.GRASS_BLOCK) {
                b.lay(x, 1, 0, Blocks.SHORT_GRASS);
            }
        }
    }
}
