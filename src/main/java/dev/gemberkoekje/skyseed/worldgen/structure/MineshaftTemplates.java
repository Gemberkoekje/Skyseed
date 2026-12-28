package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RailShape;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Abandoned Mineshaft (SKYDUNGEONPLAN Part B/Phase 4) — a recursing jigsaw modeled piece-for-piece on the vanilla
 * mineshaft: 3-wide carved tunnels with a plank floor, a centre rail line, fence-post-and-plank support arches,
 * scattered cobwebs and the occasional cave-spider nest or chest minecart. Pieces <em>carve</em> (they bake the floor +
 * arches + rails + air interior but NOT the side walls or ceiling), so a sunk run reads as a tunnel through the rock and
 * an over-void run as an open trestle-walkway (which {@code PathSurfacer.supportTrestles} stilts).
 *
 * <p>Generated in two palette {@link Variant variants} from the one geometry: an <b>oak</b> set ({@code mineshaft/}) and
 * a <b>dark-oak mesa</b> set ({@code mineshaft_mesa/}, dark-oak wood + sprinkled gold blocks, à la the vanilla badlands
 * mineshaft). Each variant's pieces self-link through its own {@code <variant>/parts} pool. See
 * {@link DevStructureGenerator}.
 */
public final class MineshaftTemplates {
    private MineshaftTemplates() {}

    private static final BlockState RAIL = Blocks.RAIL.defaultBlockState(); // runs north-south
    private static final BlockState RAIL_EW = RAIL.setValue(BlockStateProperties.RAIL_SHAPE, RailShape.EAST_WEST);
    private static final BlockState WEB = Blocks.COBWEB.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState();
    private static final String LOOT = "minecraft:chests/abandoned_mineshaft";

    /** A wood palette + its self-link pool: the oak default, or the dark-oak mesa flavour (with sprinkled gold). */
    private record Variant(String dir, String pool, Block planks, Block fence, Block log, Block stairs, boolean gold) {}

    private static final Variant OAK = new Variant("mineshaft", "skyseed:mineshaft/parts",
            Blocks.OAK_PLANKS, Blocks.OAK_FENCE, Blocks.OAK_LOG, Blocks.OAK_STAIRS, false);
    private static final Variant MESA = new Variant("mineshaft_mesa", "skyseed:mineshaft_mesa/parts",
            Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_FENCE, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_STAIRS, true);

    public static void generateInto(Path base) throws IOException {
        for (final Variant v : new Variant[]{OAK, MESA}) {
            final Path dir = base.resolve(v.dir());
            writeIfAbsent(dir.resolve("start.nbt"), start(v));
            writeIfAbsent(dir.resolve("corridor.nbt"), corridor(v, false, false));
            writeIfAbsent(dir.resolve("corridor_loot.nbt"), corridor(v, true, false));
            writeIfAbsent(dir.resolve("corridor_spawner.nbt"), corridor(v, false, true));
            writeIfAbsent(dir.resolve("cross.nbt"), cross(v));
            writeIfAbsent(dir.resolve("room.nbt"), room(v));
            writeIfAbsent(dir.resolve("dead_end.nbt"), deadEnd(v));
        }
    }

    // ---- helpers -----------------------------------------------------------------------------------------------

    /** A mineshaft connector at {@code (x,1,z)} facing {@code dir}; its final state is a rail, so the centre track
     *  carries straight through a join. Self-links into the variant's parts pool. */
    private static void link(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, FrontAndTop dir, Variant v) {
        final String rail = dir.front().getAxis() == Direction.Axis.X ? "minecraft:rail[shape=east_west]" : "minecraft:rail";
        m.put(new BlockPos(x, 1, z), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, dir));
        bes.put(new BlockPos(x, 1, z), jig("skyseed:mineshaft", "skyseed:mineshaft", v.pool(), rail));
    }

    /** A plank floor + a carved air tunnel {@code height} tall over it, from the origin to {@code (maxX, maxZ)}; the mesa
     *  variant sprinkles a little gold into the floor. */
    private static void tunnel(Map<BlockPos, BlockState> m, int maxX, int maxZ, int height, Variant v) {
        for (int x = 0; x <= maxX; x++) {
            for (int z = 0; z <= maxZ; z++) {
                m.put(new BlockPos(x, 0, z), (v.gold() && (x * 7 + z * 5) % 16 == 0 ? Blocks.GOLD_BLOCK : v.planks()).defaultBlockState());
            }
        }
        fill(m, 0, maxX, 1, height, 0, maxZ, AIR);
    }

    /**
     * Wear out the edges of a floor: at the x, z pairs in {@code gone} the board has rotted away, so the island's own stone
     * shows, and at those in {@code dirt} it is trodden under. Never where something stands on it (a post, a rail, a chest):
     * past the island's edge there is no stone. Gold stays.
     */
    private static void worn(Map<BlockPos, BlockState> m, Variant v, int[][] gone, int[][] dirt) {
        for (final int[] c : gone) {
            m.remove(new BlockPos(c[0], 0, c[1]), v.planks().defaultBlockState());
        }
        for (final int[] c : dirt) {
            m.replace(new BlockPos(c[0], 0, c[1]), v.planks().defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState());
        }
    }

    /** A support arch over the tunnel at {@code z}: fence posts at x = 0 and {@code maxX}, a plank beam over the top. */
    private static void arch(Map<BlockPos, BlockState> m, int maxX, int z, Variant v) {
        fill(m, 0, 0, 1, 2, z, z, v.fence().defaultBlockState());
        fill(m, maxX, maxX, 1, 2, z, z, v.fence().defaultBlockState());
        fill(m, 0, maxX, 3, 3, z, z, v.planks().defaultBlockState());
    }

    /** An upside-down stair under a beam at {@code (x,2,z)}, its full side against the {@code post}. */
    private static void brace(Map<BlockPos, BlockState> m, int x, int z, Direction post, Variant v) {
        m.put(new BlockPos(x, 2, z), stair(v.stairs(), post, Half.TOP));
    }

    /** Set {@code state} at every x, y, z triple in {@code cells}. */
    private static void put(Map<BlockPos, BlockState> m, BlockState state, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            m.put(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), state);
        }
    }

    /** Tracks both ways over a floor of {@code max}+1 square, crossing at {@code mid}. */
    private static void crossingTracks(Map<BlockPos, BlockState> m, int max, int mid) {
        fill(m, 0, max, 1, 1, mid, mid, RAIL_EW);
        fill(m, mid, mid, 1, 1, 0, max, RAIL);
    }

    // ---- pieces ------------------------------------------------------------------------------------------------

    /** A straight 3-wide tunnel (rotated for E–W), doors N + S. {@code minecart} adds a chest-minecart on the rail;
     *  {@code spawner} buries a cave-spider spawner in a cobweb nest at the centre. */
    private static Built corridor(Variant v, boolean minecart, boolean spawner) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Map<BlockPos, CompoundTag> entities = new HashMap<>();
        tunnel(m, 2, 4, 2, v);
        fill(m, 1, 1, 1, 1, 0, 4, RAIL); // the centre track
        arch(m, 2, 1, v);
        arch(m, 2, 3, v);
        put(m, WEB, 0, 2, 2, 2, 2, 4);
        if (minecart) {
            entities.put(new BlockPos(1, 1, 2), chestMinecart(LOOT));
        }
        if (spawner) {
            worn(m, v, new int[][]{{2, 2}}, new int[][]{{0, 0}, {0, 4}});
            m.put(new BlockPos(1, 1, 2), Blocks.SPAWNER.defaultBlockState());
            bes.put(new BlockPos(1, 1, 2), mobSpawner("minecraft:cave_spider"));
            put(m, WEB, 2, 2, 2, 1, 2, 2, 1, 2, 1, 1, 2, 3); // a cobweb nest around the spawner
        } else {
            worn(m, v, new int[][]{{0, 2}, {2, 4}}, new int[][]{{2, 0}});
        }
        link(m, bes, 1, 0, FrontAndTop.NORTH_UP, v);
        link(m, bes, 1, 4, FrontAndTop.SOUTH_UP, v);
        linkFences(m);
        return new Built(m, bes, entities);
    }

    /** A 4-way crossing — the branch points, doors on all sides, tracks crossing at the centre between two wide arches. */
    private static Built cross(Variant v) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        tunnel(m, 4, 4, 3, v);
        worn(m, v, new int[][]{{1, 0}, {4, 1}, {0, 3}, {3, 4}}, new int[][]{{3, 0}, {1, 4}});
        arch(m, 4, 0, v);
        arch(m, 4, 4, v);
        crossingTracks(m, 4, 2);
        put(m, WEB, 1, 3, 1, 3, 3, 3, 4, 3, 1);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 1, 1, 3);
        link(m, bes, 2, 0, FrontAndTop.NORTH_UP, v);
        link(m, bes, 2, 4, FrontAndTop.SOUTH_UP, v);
        link(m, bes, 0, 2, FrontAndTop.WEST_UP, v);
        link(m, bes, 4, 2, FrontAndTop.EAST_UP, v);
        linkFences(m);
        return new Built(m, bes);
    }

    /** A large open chamber — a 7×7 carved room under a frame of log beams on four braced posts, a chest against the wall,
     *  rubble, cobwebs; doors N + S. */
    private static Built room(Variant v) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        tunnel(m, 6, 6, 3, v);
        worn(m, v, new int[][]{{0, 0}, {1, 0}, {0, 2}, {4, 0}, {5, 6}, {6, 5}, {6, 6}}, new int[][]{{0, 1}, {2, 6}, {6, 0}, {6, 2}, {1, 6}});
        fill(m, 3, 3, 1, 1, 0, 6, RAIL);
        for (final int c : new int[]{1, 5}) { // beams from wall to wall, both ways, over the posts
            fill(m, 0, 6, 3, 3, c, c, along(v.log(), Direction.Axis.X));
        }
        for (final int c : new int[]{1, 5}) {
            fill(m, c, c, 3, 3, 0, 6, along(v.log(), Direction.Axis.Z));
            brace(m, 2, c, Direction.WEST, v);
            brace(m, 4, c, Direction.EAST, v);
            brace(m, c, 2, Direction.NORTH, v);
            brace(m, c, 4, Direction.SOUTH, v);
        }
        for (final int x : new int[]{1, 5}) {
            for (final int z : new int[]{1, 5}) {
                fill(m, x, x, 1, 3, z, z, along(v.log(), Direction.Axis.Y));
            }
        }
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 0, 1, 4);
        put(m, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 0, 1, 5);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 0, 2, 5, 0, 1, 3, 1, 1, 6);
        put(m, WEB, 0, 2, 2, 5, 2, 3, 2, 2, 0);
        m.put(new BlockPos(6, 1, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(6, 1, 3), lootChest(LOOT));
        link(m, bes, 3, 0, FrontAndTop.NORTH_UP, v);
        link(m, bes, 3, 6, FrontAndTop.SOUTH_UP, v);
        return new Built(m, bes);
    }

    /** A short dead-end stub — one door; the far end has come down behind its last arch. */
    private static Built deadEnd(Variant v) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        tunnel(m, 2, 2, 2, v);
        worn(m, v, new int[][]{{2, 0}}, new int[][]{{0, 1}, {2, 1}});
        put(m, RAIL, 1, 1, 0, 1, 1, 1);
        arch(m, 2, 2, v);
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 1, 1, 2);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 1, 2, 2);
        m.put(new BlockPos(0, 1, 1), stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        put(m, WEB, 1, 2, 1);
        link(m, bes, 1, 0, FrontAndTop.NORTH_UP, v);
        linkFences(m);
        return new Built(m, bes);
    }

    /** A buried 5×5 crossing hub: four tunnel branches under a frame of log beams, no surface entrance — the sink seats the
     *  mineshaft deep in the island (you stumble on it by digging in). */
    private static Built start(Variant v) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        tunnel(m, 4, 4, 3, v);
        worn(m, v, new int[][]{{0, 1}, {4, 3}, {1, 4}}, new int[][]{{3, 0}, {0, 3}, {4, 1}});
        crossingTracks(m, 4, 2);
        for (final int edge : new int[]{0, 4}) {
            fill(m, 0, 4, 3, 3, edge, edge, along(v.log(), Direction.Axis.X));
            fill(m, edge, edge, 3, 3, 1, 3, along(v.log(), Direction.Axis.Z));
            brace(m, 1, edge, Direction.WEST, v);
            brace(m, 3, edge, Direction.EAST, v);
        }
        for (final int x : new int[]{0, 4}) {
            for (final int z : new int[]{0, 4}) {
                fill(m, x, x, 1, 3, z, z, along(v.log(), Direction.Axis.Y));
            }
        }
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 3, 1, 3);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 1, 1, 1, 3, 2, 3);
        // Four tunnel branches; no surface stair — the mineshaft is fully buried (the sink puts it deep in the island).
        link(m, bes, 2, 0, FrontAndTop.NORTH_UP, v);
        link(m, bes, 2, 4, FrontAndTop.SOUTH_UP, v);
        link(m, bes, 0, 2, FrontAndTop.WEST_UP, v);
        link(m, bes, 4, 2, FrontAndTop.EAST_UP, v);
        anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:" + (v.gold() ? "dark_oak" : "oak") + "_planks");
        return new Built(m, bes);
    }
}
