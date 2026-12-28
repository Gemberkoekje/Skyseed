package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.built;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.finalState;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.set;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.Mat;
import dev.gemberkoekje.skyseed.worldgen.structure.VillageShop.Skin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.HashMap;
import java.util.Map;

/**
 * The two big buildings of a village, on the large sections' lot: the {@linkplain #forge smithy} of every village and the
 * {@linkplain #greatHall great hall} of the vanilla ones. Both are 7 wide, like the {@link VillageShop}s, and 9 deep, with
 * the street on the −Z side; both are dressed in the village's {@link Skin}, so they match the shops next to them.
 *
 * <p><b>No other trade's work block</b> (cauldron, barrel, grindstone, blast furnace…) and no second bed: a villager takes
 * its job from the one and a villager appears at the other.
 */
final class VillageLandmarks {
    private VillageLandmarks() {}

    /** The far side wall, the middle column, and the back wall. */
    private static final int MAX = 6, MID = 3, BACK = 8;

    /** A village building under construction: its blocks, the mod ids among them, and the materials it is built from. */
    record Site(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Skin s) {
        Site(Skin s) {
            this(new HashMap<>(), new HashMap<>(), s);
        }

        void lay(int x, int y, int z, Mat mat) {
            set(m, mods, new BlockPos(x, y, z), mat);
        }

        void lay(int x, int y, int z, BlockState vanilla) {
            set(m, mods, new BlockPos(x, y, z), vanilla, null);
        }

        void lay(int x, int y, int z, Block vanilla) {
            lay(x, y, z, vanilla.defaultBlockState());
        }

        /** A post or a beam of the frame; the skins whose posts have no grain (cut sandstone) get the plain block. */
        void beam(int x, int y, int z, Direction.Axis axis) {
            final BlockState post = s.post().analog();
            set(m, mods, new BlockPos(x, y, z), post.hasProperty(BlockStateProperties.AXIS)
                    ? post.setValue(BlockStateProperties.AXIS, axis) : post, s.post().id());
        }

        void posts(int x, int fromY, int toY, int z) {
            for (int y = fromY; y <= toY; y++) {
                beam(x, y, z, Direction.Axis.Y);
            }
        }

        /** A roof stair with its high side toward {@code high}. */
        void slope(int x, int y, int z, Direction high, Half half) {
            set(m, mods, new BlockPos(x, y, z), stair(s.roof().block(), high, half), s.roof().id());
        }

        void slope(int x, int y, int z, Direction high) {
            slope(x, y, z, high, Half.BOTTOM);
        }

        void topSlab(int x, int y, int z) {
            set(m, mods, new BlockPos(x, y, z), StructureParts.topSlab(s.ridge().block()), s.ridge().id());
        }

        void doubleSlab(int x, int y, int z) {
            set(m, mods, new BlockPos(x, y, z), s.ridge().analog()
                    .setValue(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE), s.ridge().id());
        }

        /** One square {@code [lo, hi]} course of a hipped roof. */
        void hipCourse(int lo, int hi, int y) {
            for (int x = lo; x <= hi; x++) {
                for (int z = lo; z <= hi; z++) {
                    if (x == lo || x == hi || z == lo || z == hi) {
                        set(m, mods, new BlockPos(x, y, z), hipRoofStair(s.roof().block(), x, z, lo, hi), s.roof().id());
                    }
                }
            }
        }

        void hangLantern(int x, int y, int z) {
            set(m, mods, new BlockPos(x, y, z), s.lantern().analog().setValue(LanternBlock.HANGING, true), s.lantern().id());
        }

        /** FACING=SOUTH sits the closed door flush with the front of its wall; FACING=NORTH recessed it inward (#72). */
        void door(int x, int z) {
            final BlockState door = s.door().analog().setValue(DoorBlock.FACING, Direction.SOUTH);
            set(m, mods, new BlockPos(x, 1, z), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), s.door().id());
            set(m, mods, new BlockPos(x, 2, z), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), s.door().id());
        }

        /** Close the piece: link the fences and put the lot connector in the middle of the street side, where
         *  {@code threshold} (or what stands for it, see {@link BwgVillageTemplates#finalState}) comes in its place. */
        Built finish(Mat threshold) {
            linkFences(m);
            final BlockPos street = new BlockPos(MID, 0, 0);
            m.put(street, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.NORTH_UP));
            final Map<BlockPos, CompoundTag> bes = new HashMap<>();
            bes.put(street, jig("skyseed:lot_door", "skyseed:lot", "minecraft:empty", finalState(threshold)));
            return built(m, bes, mods);
        }
    }

    // ===================================================================================================== THE FORGE
    /**
     * The toolsmith's forge: an open smithy at the street under a lean-to roof — hearth, furnace, anvil and the smithing
     * table — and the smith's one-room house behind it, with a tall chimney between the two. {@code fence} is the
     * yard's railing.
     */
    static Built forge(Skin s, Mat fence) {
        final Site b = new Site(s);
        smithHouse(b);
        smithy(b, fence);
        // Inside: the bed in the corner, a side table and a shelf under the back window, and a block to sit on.
        for (final BedPart part : new BedPart[]{BedPart.FOOT, BedPart.HEAD}) {
            b.lay(1, 1, part == BedPart.FOOT ? 6 : 7, Blocks.RED_BED.defaultBlockState()
                    .setValue(BedBlock.PART, part).setValue(BedBlock.FACING, Direction.SOUTH));
        }
        b.slope(4, 1, 7, Direction.SOUTH, Half.TOP);
        b.lay(4, 2, 7, Blocks.POTTED_DEAD_BUSH);
        b.slope(5, 1, 7, Direction.SOUTH, Half.TOP);
        b.lay(5, 2, 7, candles(Blocks.CANDLE, 2));
        b.lay(5, 1, 5, Blocks.SMOOTH_STONE);
        for (int x = 2; x <= 4; x++) {
            b.lay(x, 1, 5, Blocks.GRAY_CARPET);
            b.lay(x, 1, 6, Blocks.GRAY_CARPET);
        }
        b.hangLantern(MID, 3, 6);
        b.lay(MID, 5, 6, s.lantern()); // in the closed loft, so no monster appears there
        return b.finish(s.foot());
    }

    /** The house, z 4 to 8: a masonry foot, timber frame and plaster, its eaves to the street. */
    private static void smithHouse(Site b) {
        final Skin s = b.s();
        final int front = 4;
        for (int x = 0; x <= MAX; x++) {
            for (int z = front; z <= BACK; z++) {
                b.lay(x, 0, z, s.floor());
                b.lay(x, 4, z, s.board());
                if (x == 0 || x == MAX || z == front || z == BACK) {
                    b.lay(x, 1, z, s.foot());
                    b.lay(x, 2, z, s.panel());
                    b.lay(x, 3, z, s.panel());
                }
            }
        }
        for (final int x : new int[]{0, MAX}) {
            b.posts(x, 1, 3, front);
            b.posts(x, 1, 3, BACK);
            for (int z = front; z <= BACK; z++) {
                b.beam(x, 4, z, Direction.Axis.Z);
            }
            b.lay(x, 2, 6, s.glass());
        }
        for (int x = 0; x <= MAX; x++) {
            b.beam(x, 4, front, Direction.Axis.X);
            b.beam(x, 4, BACK, Direction.Axis.X);
        }
        b.posts(2, 1, 3, front);
        b.posts(4, 1, 3, front);
        b.beam(MID, 3, front, Direction.Axis.X);
        b.door(MID, front);
        b.lay(1, 2, front, s.glass());
        b.posts(MID, 2, 3, BACK);
        b.lay(2, 2, BACK, s.glass());
        b.lay(4, 2, BACK, s.glass());

        for (int x = 0; x <= MAX; x++) {
            b.slope(x, 5, 4, Direction.SOUTH);
            b.slope(x, 6, 5, Direction.SOUTH);
            b.lay(x, 7, 6, s.ridge());
            b.slope(x, 6, 7, Direction.NORTH);
            b.slope(x, 5, 8, Direction.NORTH);
        }
        for (final int x : new int[]{0, MAX}) {
            for (int z = 5; z <= 7; z++) {
                b.lay(x, 5, z, x == 0 && z == 6 ? s.glass() : s.panel());
            }
            b.beam(x, 6, 6, Direction.Axis.Y);
        }
    }

    /** The open yard, z 0 to 3, under a lean-to of slabs that drops half a block a row; the hearth stands on the right. */
    private static void smithy(Site b, Mat fence) {
        final Skin s = b.s();
        for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= 3; z++) {
                b.lay(x, 0, z, scatter(x, 0, z, 4) == 0 ? Mat.v(Blocks.GRAVEL) : s.foot());
            }
            b.topSlab(x, 4, 3);
            b.lay(x, 4, 2, s.ridge());
            b.topSlab(x, 3, 1);
            b.lay(x, 3, 0, s.ridge());
        }
        b.posts(0, 1, 2, 0);
        b.posts(MAX, 1, 2, 0);
        b.beam(0, 3, 3, Direction.Axis.Z);

        // The hearth: a fire and a furnace under a masonry hood, and the stack.
        for (int z = 1; z <= 3; z++) {
            for (int y = 1; y <= 3; y++) {
                b.lay(MAX, y, z, s.chimney());
            }
            b.lay(MAX - 1, 3, z, s.chimney());
        }
        b.lay(MAX - 1, 1, 1, s.chimney());
        b.lay(MAX - 1, 1, 2, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        b.lay(MAX - 1, 1, 3, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        for (int y = 4; y <= 8; y++) {
            b.lay(MAX, y, 2, s.chimney());
        }

        // The anvil and the smithing table, with a clear way past them to the door; a railing and the wood pile.
        b.hangLantern(MID, 3, 2);
        b.lay(2, 1, 2, Blocks.ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        b.lay(1, 1, 3, Blocks.SMITHING_TABLE);
        for (int z = 1; z <= 3; z++) {
            b.lay(0, 1, z, fence);
        }
        b.beam(1, 1, 0, Direction.Axis.X);
    }

    // ================================================================================================ THE GREAT HALL
    /**
     * The great hall: a tall timber meeting house, open to its steep roof, with a porch under the gable, high windows
     * between the posts and a lit lantern tower on the ridge. Tables and benches down both sides of a carpet that leads to
     * the bell on its step. {@code banner} and {@code carpet} carry the village's colour, {@code fence} the lantern tower.
     */
    static Built greatHall(Skin s, Mat fence, Block banner, Block carpet) {
        final Site b = new Site(s);
        hallWalls(b);
        hallRoof(b);
        for (final int x : new int[]{1, 5}) {
            b.lay(x, 3, 0, banner.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            b.slope(x, 1, 0, Direction.SOUTH); // a bench in the porch
        }
        b.hangLantern(MID, 4, 0);
        lanternTower(b, fence);
        hallInside(b, carpet);
        return b.finish(s.foot());
    }

    private static void hallWalls(Site b) {
        final Skin s = b.s();
        for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= BACK; z++) {
                b.lay(x, 0, z, z == 0 ? s.foot() : s.floor());
                final boolean gable = z == 1 || z == BACK;
                if (z == 0 || !(gable || x == 0 || x == MAX)) {
                    continue; // the porch, or the room
                }
                b.lay(x, 1, z, s.foot());
                for (int y = 2; y <= 4; y++) {
                    b.lay(x, y, z, s.panel());
                }
                b.beam(x, 5, z, gable ? Direction.Axis.X : Direction.Axis.Z);
            }
        }
        for (final int x : new int[]{0, MAX}) {
            for (final int z : new int[]{0, 1, 3, 6, BACK}) {
                b.posts(x, 1, 4, z);
            }
            b.beam(x, 5, 0, Direction.Axis.Z);
            for (final int z : new int[]{2, 4, 5, 7}) {
                for (int y = 2; y <= 4; y++) {
                    b.lay(x, y, z, s.glass());
                }
            }
        }
        for (final int x : new int[]{2, 4}) {
            b.posts(x, 1, 4, 1);
            b.posts(x, 1, 4, BACK);
        }
        for (int y = 2; y <= 4; y++) {
            b.lay(MID, y, BACK, s.glass());
        }
        b.beam(MID, 3, 1, Direction.Axis.X);
        b.lay(MID, 4, 1, s.glass());
        b.door(MID, 1);
        b.lay(1, 2, 1, s.glass());
        b.lay(5, 2, 1, s.glass());
        for (int x = 1; x < MAX; x++) {
            b.beam(x, 5, 0, Direction.Axis.X); // the beam over the porch, braced at both ends
        }
        b.slope(1, 4, 0, Direction.WEST, Half.TOP);
        b.slope(5, 4, 0, Direction.EAST, Half.TOP);
    }

    /** The steep roof with a glazed gable at either end, the front one behind the porch. */
    private static void hallRoof(Site b) {
        final Skin s = b.s();
        for (int z = 0; z <= BACK; z++) {
            for (int i = 0; i < MID; i++) {
                b.slope(i, 6 + i, z, Direction.EAST);
                b.slope(MAX - i, 6 + i, z, Direction.WEST);
            }
            b.lay(MID, 9, z, s.ridge());
        }
        for (final int z : new int[]{1, BACK}) {
            for (int x = 1; x < MAX; x++) {
                b.lay(x, 6, z, x == 1 || x == 5 ? s.panel() : s.glass());
            }
            for (int x = 2; x <= 4; x++) {
                b.lay(x, 7, z, x == MID ? s.glass() : s.panel());
            }
            b.beam(MID, 8, z, Direction.Axis.Y);
        }
        b.beam(MID, 8, 0, Direction.Axis.Z);
    }

    /** The open lantern tower astride the ridge, with a hipped cap of its own. */
    private static void lanternTower(Site b, Mat fence) {
        final Skin s = b.s();
        for (int x = 2; x <= 4; x++) {
            for (int z = 3; z <= 5; z++) {
                if (x != MID && z != 4) {
                    b.beam(x, 9, z, Direction.Axis.Y);
                    b.lay(x, 10, z, fence);
                } else {
                    b.lay(x, 9, z, x == MID && z == 4 ? s.board() : s.panel());
                }
                if (x != MID || z != 4) {
                    set(b.m(), b.mods(), new BlockPos(x, 11, z), hipRoofStair(s.roof().block(), x, z, 2, 4, 3, 5), s.roof().id());
                }
            }
        }
        b.lay(MID, 10, 4, s.lantern());
        b.lay(MID, 11, 4, s.board());
        b.lay(MID, 12, 4, s.ridge());
    }

    /** Tie beams with their braces and lanterns, a table and benches down each side, and the bell at the head. */
    private static void hallInside(Site b, Block carpet) {
        final Skin s = b.s();
        for (final int z : new int[]{3, 6}) {
            for (int x = 1; x < MAX; x++) {
                b.beam(x, 5, z, Direction.Axis.X);
            }
            b.slope(1, 4, z, Direction.WEST, Half.TOP);
            b.slope(5, 4, z, Direction.EAST, Half.TOP);
            b.hangLantern(MID, 4, z);
        }
        for (int z = 3; z <= 6; z++) { // a bench's high side is its back, so it goes to the wall
            b.slope(1, 1, z, Direction.WEST);
            b.slope(5, 1, z, Direction.EAST);
        }
        for (final int z : new int[]{4, 5}) {
            b.topSlab(2, 1, z);
            b.topSlab(4, 1, z);
        }
        b.lay(2, 2, 4, candles(Blocks.CANDLE, 2));
        b.lay(4, 2, 5, candles(Blocks.CANDLE, 3));
        for (int z = 2; z <= 6; z++) {
            b.lay(MID, 1, z, carpet);
        }
        b.lay(2, 1, BACK - 1, s.ridge());
        b.lay(4, 1, BACK - 1, s.ridge());
        b.lay(MID, 1, BACK - 1, s.board());
        b.lay(MID, 2, BACK - 1, Blocks.BELL.defaultBlockState().setValue(BellBlock.FACING, Direction.NORTH));
        for (final int x : new int[]{1, 5}) {
            b.lay(x, 1, BACK - 1, s.board());
            b.lay(x, 2, BACK - 1, s.lantern());
        }
    }
}
