package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.built;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.conn;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.finalState;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.lotConn;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.set;
import static dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.streetConn;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import dev.gemberkoekje.skyseed.worldgen.structure.BwgVillageTemplates.Mat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The open places of a village: the {@linkplain #square square} its streets start from, the {@linkplain #hamletGreen green}
 * a hamlet starts from, the {@linkplain #garden garden} and the {@linkplain #streetEnd seat at a street's end}. The vanilla
 * trade posts ({@link TradePostTemplates}) and the Biomes We've Gone villages ({@link BwgVillageTemplates}) share them, each
 * in its own {@link Skin}.
 *
 * <p>The garden and the street's end take a shop's place by position, like the {@link VillageHomes}: they are laid out on
 * the shop's 7×7 lot, with the street on the −Z side.
 *
 * <p><b>No work block</b>: the trough is two logs and a trapdoor, because a cauldron is the leatherworker's.
 */
final class VillageLots {
    private VillageLots() {}

    /**
     * What a village's open places are made of. {@code floor} is the paving, with the three of {@code paving} strewn through
     * it; {@code middle} lies under the lamp; {@code ground} carries the {@code hedge} (leaves, or walls where nothing green
     * grows) and the four {@code flowers}. The lamp is a {@code foot}, a {@code fence}, a {@code post} and a {@code cap}
     * slab, on a {@code step} slab; {@code seat} is a stair and {@code trapdoor} the front of the trough.
     */
    record Skin(Mat floor, List<Mat> paving, Mat middle, Mat ground, Mat hedge, List<Mat> flowers, Mat seat, Mat step,
                Mat fence, Mat post, Mat foot, Mat trapdoor, Mat cap) {}

    static final Skin PLAINS = new Skin(v(Blocks.COBBLESTONE),
            List.of(v(Blocks.STONE_BRICKS), v(Blocks.ANDESITE), v(Blocks.MOSSY_COBBLESTONE)), v(Blocks.STONE_BRICKS),
            v(Blocks.GRASS_BLOCK), v(Blocks.OAK_LEAVES),
            List.of(v(Blocks.POPPY), v(Blocks.DANDELION), v(Blocks.AZURE_BLUET), v(Blocks.OXEYE_DAISY)),
            v(Blocks.SPRUCE_STAIRS), v(Blocks.STONE_BRICK_SLAB), v(Blocks.OAK_FENCE), v(Blocks.STRIPPED_OAK_LOG),
            v(Blocks.STONE_BRICKS), v(Blocks.SPRUCE_TRAPDOOR), v(Blocks.SPRUCE_SLAB));
    static final Skin DESERT = new Skin(v(Blocks.SANDSTONE),
            List.of(v(Blocks.SMOOTH_SANDSTONE), v(Blocks.CUT_SANDSTONE), v(Blocks.RED_SANDSTONE)), v(Blocks.CUT_RED_SANDSTONE),
            v(Blocks.SAND), v(Blocks.SANDSTONE_WALL),
            List.of(v(Blocks.DEAD_BUSH), v(Blocks.POTTED_CACTUS), v(Blocks.DEAD_BUSH), v(Blocks.POTTED_DEAD_BUSH)),
            v(Blocks.RED_SANDSTONE_STAIRS), v(Blocks.SMOOTH_SANDSTONE_SLAB), v(Blocks.OAK_FENCE), v(Blocks.STRIPPED_OAK_LOG),
            v(Blocks.CUT_SANDSTONE), v(Blocks.OAK_TRAPDOOR), v(Blocks.RED_SANDSTONE_SLAB));
    static final Skin SAVANNA = new Skin(v(Blocks.COBBLESTONE),
            List.of(v(Blocks.PACKED_MUD), v(Blocks.ANDESITE), v(Blocks.PACKED_MUD)), v(Blocks.MUD_BRICKS),
            v(Blocks.GRASS_BLOCK), v(Blocks.ACACIA_LEAVES),
            List.of(v(Blocks.ORANGE_TULIP), v(Blocks.DANDELION), v(Blocks.ALLIUM), v(Blocks.RED_TULIP)),
            v(Blocks.DARK_OAK_STAIRS), v(Blocks.MUD_BRICK_SLAB), v(Blocks.ACACIA_FENCE), v(Blocks.STRIPPED_ACACIA_LOG),
            v(Blocks.MUD_BRICKS), v(Blocks.ACACIA_TRAPDOOR), v(Blocks.DARK_OAK_SLAB));
    static final Skin SPRUCE = new Skin(v(Blocks.COBBLESTONE),
            List.of(v(Blocks.STONE_BRICKS), v(Blocks.ANDESITE), v(Blocks.STONE)), v(Blocks.STONE_BRICKS),
            v(Blocks.GRASS_BLOCK), v(Blocks.SPRUCE_LEAVES),
            List.of(v(Blocks.CORNFLOWER), v(Blocks.FERN), v(Blocks.BLUE_ORCHID), v(Blocks.FERN)),
            v(Blocks.DARK_OAK_STAIRS), v(Blocks.STONE_BRICK_SLAB), v(Blocks.SPRUCE_FENCE), v(Blocks.STRIPPED_SPRUCE_LOG),
            v(Blocks.STONE_BRICKS), v(Blocks.SPRUCE_TRAPDOOR), v(Blocks.DARK_OAK_SLAB));

    static final Skin SKYRIS = new Skin(v(Blocks.POLISHED_ANDESITE),
            List.of(bwg("white_dacite_bricks", Blocks.STONE), v(Blocks.ANDESITE), bwg("white_dacite_tiles", Blocks.STONE)),
            bwg("white_dacite_bricks", Blocks.STONE), v(Blocks.GRASS_BLOCK), bwg("skyris_leaves", Blocks.OAK_LEAVES),
            List.of(v(Blocks.LILY_OF_THE_VALLEY), v(Blocks.AZURE_BLUET), v(Blocks.CORNFLOWER), v(Blocks.LILY_OF_THE_VALLEY)),
            v(Blocks.DARK_PRISMARINE_STAIRS), bwg("white_dacite_brick_slab", Blocks.STONE_SLAB),
            bwg("skyris_fence", Blocks.OAK_FENCE), bwg("stripped_skyris_log", Blocks.STRIPPED_OAK_LOG),
            bwg("white_dacite_bricks", Blocks.STONE), bwg("skyris_trapdoor", Blocks.OAK_TRAPDOOR), v(Blocks.DARK_PRISMARINE_SLAB));
    static final Skin FORGOTTEN = new Skin(v(Blocks.MOSSY_COBBLESTONE),
            List.of(v(Blocks.MOSSY_STONE_BRICKS), v(Blocks.MOSS_BLOCK), v(Blocks.COBBLESTONE)), v(Blocks.MOSSY_STONE_BRICKS),
            v(Blocks.GRASS_BLOCK), v(Blocks.FLOWERING_AZALEA_LEAVES),
            List.of(v(Blocks.FERN), v(Blocks.OXEYE_DAISY), v(Blocks.AZALEA), v(Blocks.FERN)),
            v(Blocks.DARK_OAK_STAIRS), v(Blocks.MOSSY_STONE_BRICK_SLAB),
            bwg("florus_fence", Blocks.OAK_FENCE), bwg("stripped_florus_wood", Blocks.STRIPPED_OAK_LOG),
            v(Blocks.MOSSY_STONE_BRICKS), bwg("florus_trapdoor", Blocks.OAK_TRAPDOOR), v(Blocks.DARK_OAK_SLAB));
    static final Skin PUMPKIN_PATCH = new Skin(bwg("dacite_cobblestone", Blocks.COBBLESTONE),
            List.of(bwg("dacite_bricks", Blocks.STONE), v(Blocks.COARSE_DIRT), bwg("dacite_tiles", Blocks.STONE)),
            bwg("dacite_bricks", Blocks.STONE), v(Blocks.GRASS_BLOCK), v(Blocks.DARK_OAK_LEAVES),
            List.of(v(Blocks.PUMPKIN), v(Blocks.ORANGE_TULIP), v(Blocks.SHORT_GRASS), v(Blocks.PUMPKIN)),
            v(Blocks.BRICK_STAIRS), bwg("dacite_brick_slab", Blocks.STONE_SLAB), v(Blocks.DARK_OAK_FENCE), v(Blocks.DARK_OAK_LOG),
            bwg("dacite_bricks", Blocks.STONE), v(Blocks.DARK_OAK_TRAPDOOR), v(Blocks.BRICK_SLAB));
    static final Skin RED_ROCK = new Skin(v(Blocks.RED_SANDSTONE),
            List.of(v(Blocks.SMOOTH_RED_SANDSTONE), bwg("red_rock_tiles", Blocks.STONE), v(Blocks.CUT_RED_SANDSTONE)),
            bwg("red_rock_bricks", Blocks.STONE), v(Blocks.RED_SAND), bwg("red_rock_brick_wall", Blocks.STONE_BRICK_WALL),
            List.of(bwg("blooming_aloe_vera", Blocks.DEAD_BUSH), v(Blocks.DEAD_BUSH), bwg("blooming_aloe_vera", Blocks.DEAD_BUSH),
                    v(Blocks.POTTED_CACTUS)),
            bwg("cattail_thatch_stairs", Blocks.OAK_STAIRS), bwg("red_rock_brick_slab", Blocks.STONE_SLAB),
            bwg("baobab_fence", Blocks.OAK_FENCE), bwg("baobab_log", Blocks.OAK_LOG),
            bwg("red_rock_bricks", Blocks.STONE), bwg("baobab_trapdoor", Blocks.OAK_TRAPDOOR), bwg("cattail_thatch_slab", Blocks.OAK_SLAB));
    static final Skin SALEM = new Skin(v(Blocks.STONE),
            List.of(v(Blocks.COBBLESTONE), v(Blocks.STONE_BRICKS), v(Blocks.ANDESITE)), v(Blocks.POLISHED_DEEPSLATE),
            v(Blocks.GRASS_BLOCK), bwg("witch_hazel_leaves", Blocks.OAK_LEAVES),
            List.of(bwg("white_anemone", Blocks.AZURE_BLUET), v(Blocks.FERN), bwg("white_anemone", Blocks.AZURE_BLUET), v(Blocks.ALLIUM)),
            v(Blocks.DEEPSLATE_TILE_STAIRS), v(Blocks.DEEPSLATE_TILE_SLAB),
            bwg("witch_hazel_fence", Blocks.OAK_FENCE), bwg("witch_hazel_log", Blocks.OAK_LOG),
            v(Blocks.COBBLESTONE), bwg("witch_hazel_trapdoor", Blocks.OAK_TRAPDOOR), v(Blocks.DEEPSLATE_TILE_SLAB));
    static final Skin SWAMP = new Skin(v(Blocks.TUFF),
            List.of(v(Blocks.MUD_BRICKS), v(Blocks.PACKED_MUD), v(Blocks.TUFF_BRICKS)), v(Blocks.MUD_BRICKS),
            v(Blocks.MOSS_BLOCK), bwg("willow_leaves", Blocks.OAK_LEAVES),
            List.of(v(Blocks.BLUE_ORCHID), v(Blocks.FERN), v(Blocks.POTTED_BROWN_MUSHROOM), v(Blocks.BLUE_ORCHID)),
            bwg("cattail_thatch_stairs", Blocks.OAK_STAIRS), v(Blocks.MUD_BRICK_SLAB),
            bwg("willow_fence", Blocks.OAK_FENCE), bwg("willow_log", Blocks.OAK_LOG),
            v(Blocks.MUD_BRICKS), bwg("willow_trapdoor", Blocks.OAK_TRAPDOOR), bwg("cattail_thatch_slab", Blocks.OAK_SLAB));

    private static Mat v(Block block) {
        return Mat.v(kept(block.defaultBlockState()));
    }

    private static Mat bwg(String id, Block analog) {
        return new Mat(kept(analog.defaultBlockState()), Mat.bwg(id, analog).id());
    }

    /** Leaves far from any log wither unless they were put there. */
    private static BlockState kept(BlockState state) {
        return state.hasProperty(LeavesBlock.PERSISTENT) ? state.setValue(LeavesBlock.PERSISTENT, true) : state;
    }

    // ------------------------------------------------------------------------------------------------------ the places

    /**
     * The 7×7 square: mixed paving round a lamp with four lanterns on a step, a hedge with an angled bench in two corners and
     * flowers in the other two. The four streets come in between the corners and draw from {@code streetsPool}. The island's
     * anchor is under the lamp.
     */
    static Built square(Skin s, String streetsPool) {
        final Plot b = new Plot(s);
        b.pave(0, 6, 0, 6, 6);
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                b.lay(x, 0, z, s.middle());
                b.lay(x, 1, z, s.step());
            }
        }
        b.lay(3, 1, 3, s.foot());
        for (int y = 2; y <= 4; y++) {
            b.lay(3, y, 3, s.fence());
        }
        b.lay(3, 5, 3, s.post());
        b.lay(3, 6, 3, s.cap());
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            b.lay(3 + side.getStepX(), 5, 3 + side.getStepZ(), s.fence());
            b.lay(3 + side.getStepX(), 4, 3 + side.getStepZ(), hangingLantern());
        }
        for (final int c : new int[]{0, 6}) {
            final int in = c == 0 ? 1 : 5;
            b.hedge(c, c, 2);
            b.seat(in, c, c == 0 ? Direction.NORTH : Direction.SOUTH);
            b.seat(c, in, c == 0 ? Direction.WEST : Direction.EAST);
        }
        b.hedge(6, 0, 1);
        b.flower(5, 0, 0);
        b.flower(6, 1, 1);
        b.hedge(0, 6, 1);
        b.flower(1, 6, 2);
        b.flower(0, 5, 3);

        final String floor = finalState(s.floor());
        streetConn(b.m, b.bes, new BlockPos(3, 0, 0), FrontAndTop.NORTH_UP, streetsPool, floor);
        streetConn(b.m, b.bes, new BlockPos(3, 0, 6), FrontAndTop.SOUTH_UP, streetsPool, floor);
        streetConn(b.m, b.bes, new BlockPos(0, 0, 3), FrontAndTop.WEST_UP, streetsPool, floor);
        streetConn(b.m, b.bes, new BlockPos(6, 0, 3), FrontAndTop.EAST_UP, streetsPool, floor);
        anchor(b.m, b.bes, new BlockPos(3, 0, 3), floor);
        return b.finish();
    }

    /**
     * The hamlet's green: a lamp with two lanterns, and behind it flowers, a trough and a hedge. The shops join on three
     * sides of the first three rows and draw from {@code lotsPool}; the last three rows run on into the free side.
     */
    static Built hamletGreen(Skin s, String lotsPool) {
        final Plot b = new Plot(s);
        b.pave(0, 2, 0, 3, 5);
        b.ground(0, 2, 4, 5);
        b.lay(1, 1, 1, s.foot());
        b.lay(1, 2, 1, s.fence());
        b.lay(1, 3, 1, s.fence());
        b.lay(1, 4, 1, s.post());
        b.lay(1, 5, 1, s.cap());
        for (final int x : new int[]{0, 2}) {
            b.lay(x, 4, 1, s.fence());
            b.lay(x, 3, 1, hangingLantern());
            b.lay(x, 1, 4, new Mat(along(s.post().block(), Direction.Axis.X), s.post().id()));
            b.flower(x, 3, x / 2);
        }
        // Mobs climb onto the trough's posts and over what stands behind it. A wall can't be climbed from the other side, and
        // with a shop left and right a villager would stay there, locked out of its bed. So here a wall is a low block.
        final Mat behind = s.hedge().block() instanceof WallBlock ? s.foot() : s.hedge();
        for (int x = 0; x <= 2; x++) {
            b.lay(x, 1, 5, behind);
        }
        // Leaves, walls and trapdoors hold back the water next to them, as they can stand in it themselves.
        b.lay(1, 1, 4, Blocks.WATER.defaultBlockState());
        b.lay(1, 1, 3, new Mat(shutter(s.trapdoor().block(), Direction.NORTH), s.trapdoor().id()));

        final String floor = finalState(s.floor());
        conn(b.m, b.bes, new BlockPos(1, 0, 0), FrontAndTop.NORTH_UP, "skyseed:lot", "skyseed:lot_door", lotsPool, floor);
        conn(b.m, b.bes, new BlockPos(0, 0, 1), FrontAndTop.WEST_UP, "skyseed:lot", "skyseed:lot_door", lotsPool, floor);
        conn(b.m, b.bes, new BlockPos(2, 0, 1), FrontAndTop.EAST_UP, "skyseed:lot", "skyseed:lot_door", lotsPool, floor);
        anchor(b.m, b.bes, new BlockPos(1, 0, 1), floor);
        return b.finish();
    }

    /** The 7×7 garden: a hedge all round, an arch with a lantern over the way in, a path to a bench between two lamps, and beds. */
    static Built garden(Skin s) {
        final Plot b = new Plot(s);
        b.ground(0, 6, 0, 6);
        for (int i = 0; i <= 6; i++) {
            b.hedge(i, 6, 1);
            b.hedge(0, i, 1);
            b.hedge(6, i, 1);
        }
        b.hedge(1, 0, 1);
        b.hedge(5, 0, 1);
        for (int y = 1; y <= 3; y++) {
            b.lay(2, y, 0, s.fence());
            b.lay(4, y, 0, s.fence());
        }
        for (int x = 2; x <= 4; x++) {
            b.lay(x, 4, 0, s.fence());
            b.seat(x, 5, Direction.SOUTH);
        }
        b.lay(3, 3, 0, hangingLantern());

        final Set<BlockPos> path = new HashSet<>();
        for (final int[] c : new int[][]{{3, 0}, {3, 1}, {3, 2}, {2, 3}, {3, 3}, {4, 3}, {2, 4}, {3, 4}, {4, 4}}) {
            b.pave(c[0], c[0], c[1], c[1], 4);
            path.add(new BlockPos(c[0], 0, c[1]));
        }
        int flowers = 0;
        for (int z = 1; z <= 5; z++) {
            for (final int x : new int[]{1, 2, 4, 5}) {
                if (path.contains(new BlockPos(x, 0, z)) || b.m.containsKey(new BlockPos(x, 1, z))) {
                    continue;
                }
                if ((x + z) % 2 == 1) {
                    b.flower(x, z, flowers++);
                } else if (s.ground().block() == Blocks.GRASS_BLOCK && (x * 3 + z) % 4 == 0) {
                    b.lay(x, 1, z, Blocks.SHORT_GRASS.defaultBlockState());
                }
            }
        }
        for (final int x : new int[]{1, 5}) {
            b.lay(x, 1, 5, s.post());
            b.lay(x, 2, 5, Blocks.LANTERN.defaultBlockState());
        }
        lotConn(b.m, b.bes, new BlockPos(3, 0, 0), FrontAndTop.NORTH_UP, finalState(s.floor()));
        return b.finish();
    }

    /** The plot at a street's end: two seats under a lamp, a hedge behind them and flowers beside them, in the middle of the lot. */
    static Built streetEnd(Skin s) {
        final Plot b = new Plot(s);
        b.ground(1, 5, 0, 2);
        b.pave(2, 4, 0, 1, 4);
        for (final int x : new int[]{1, 2, 4, 5}) {
            b.hedge(x, 2, 1);
        }
        b.lay(3, 1, 2, s.foot());
        b.lay(3, 2, 2, s.fence());
        b.lay(3, 3, 2, s.fence());
        b.lay(3, 3, 1, s.fence());
        b.lay(3, 2, 1, hangingLantern());
        b.seat(2, 1, Direction.SOUTH);
        b.seat(4, 1, Direction.SOUTH);
        b.flower(1, 1, 0);
        b.flower(5, 1, 1);
        lotConn(b.m, b.bes, new BlockPos(3, 0, 0), FrontAndTop.NORTH_UP, finalState(s.floor()));
        return b.finish();
    }

    /** One of the places under construction: its blocks, the mod ids among them, its connectors and its materials. */
    private record Plot(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, Map<BlockPos, CompoundTag> bes, Skin s) {
        Plot(Skin s) {
            this(new HashMap<>(), new HashMap<>(), new HashMap<>(), s);
        }

        void lay(int x, int y, int z, Mat mat) {
            set(m, mods, new BlockPos(x, y, z), mat);
        }

        void lay(int x, int y, int z, BlockState vanilla) {
            set(m, mods, new BlockPos(x, y, z), vanilla, null);
        }

        void ground(int x0, int x1, int z0, int z1) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    lay(x, 0, z, s.ground());
                }
            }
        }

        /** Lay the floor, with one of the three paving stones in three out of {@code spread} cells. */
        void pave(int x0, int x1, int z0, int z1, int spread) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    final int stone = scatter(x, 0, z, spread);
                    lay(x, 0, z, stone < s.paving().size() ? s.paving().get(stone) : s.floor());
                }
            }
        }

        void hedge(int x, int z, int height) {
            lay(x, 0, z, s.ground());
            for (int y = 1; y <= height; y++) {
                lay(x, y, z, s.hedge());
            }
        }

        void flower(int x, int z, int kind) {
            lay(x, 0, z, s.ground());
            lay(x, 1, z, s.flowers().get(kind % s.flowers().size()));
        }

        /** A seat with its back toward {@code back}. */
        void seat(int x, int z, Direction back) {
            lay(x, 1, z, new Mat(stair(s.seat().block(), back, Half.BOTTOM), s.seat().id()));
        }

        Built finish() {
            linkFences(m);
            return built(m, bes, mods);
        }
    }
}
