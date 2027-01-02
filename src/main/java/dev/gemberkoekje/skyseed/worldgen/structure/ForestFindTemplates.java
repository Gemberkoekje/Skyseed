package dev.gemberkoekje.skyseed.worldgen.structure;

import dev.gemberkoekje.skyseed.event.StuckTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import org.joml.Quaternionf;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.loot;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.of;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.onGround;
import static dev.gemberkoekje.skyseed.worldgen.structure.HomelyFindTemplates.chip;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.guest;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.item;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.numbers;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.waiting;
import static dev.gemberkoekje.skyseed.worldgen.structure.QuietFindTemplates.trodden;
import static dev.gemberkoekje.skyseed.worldgen.structure.QuietFindTemplates.windowPane;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.chain;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.hangingLantern;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shutter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;

/**
 * The finds of the forest: a swing, a tree stump, a hut in a tree, a den of branches and a fox on its hollow log (SURPRISEPLAN,
 * batch 7). Laid out as in {@link FindTemplates}. Several bring a tree of their own. Its leaves are alive: they fall like those
 * of any other tree once the trunk is gone.
 */
final class ForestFindTemplates {
    /** The height of the floor of a hut. */
    private static final int FLOOR = 4;
    /** How far from a log leaves can live. */
    private static final int LIVES = 6;
    /** How worn the axe in a stump is, out of 250. */
    private static final int WORN = 190;

    private ForestFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        onGround(dir.resolve("swing/tree.nbt"), swingInATree());
        onGround(dir.resolve("swing/posts.nbt"), brokenSwing());
        onGround(dir.resolve("swing/bench.nbt"), hangingBench());
        onGround(dir.resolve("tree_stump/felled.nbt"), felledTree());
        onGround(dir.resolve("tree_stump/hollow.nbt"), hollowStump());
        onGround(dir.resolve("tree_stump/halfway.nbt"), halfwayThrough());
        onGround(dir.resolve("tree_hut/round.nbt"), roundHut());
        onGround(dir.resolve("tree_hut/lookout.nbt"), lookout());
        onGround(dir.resolve("tree_hut/two_trunks.nbt"), hutOnTwoTrunks());
        onGround(dir.resolve("branch_den/ridge.nbt"), secretDen());
        onGround(dir.resolve("branch_den/round.nbt"), roundDen());
        onGround(dir.resolve("branch_den/fallen_tree.nbt"), denUnderATree());
        onGround(dir.resolve("fox_log/asleep.nbt"), foxOnTop("Sleeping", 70));
        onGround(dir.resolve("fox_log/at_home.nbt"), foxAtHome());
        onGround(dir.resolve("fox_log/on_watch.nbt"), foxOnTop("Sitting", 20));
    }

    // --- Trees ------------------------------------------------------------------------------------------------------

    private static void trunk(Map<BlockPos, BlockState> m, int x, int z, int height) {
        for (int y = 0; y < height; y++) {
            put(m, of(Blocks.OAK_LOG), x, y, z);
        }
    }

    private static BlockState bark(Direction.Axis axis) {
        return along(Blocks.OAK_LOG, axis);
    }

    private static BlockState beam(Direction.Axis axis) {
        return along(Blocks.STRIPPED_OAK_LOG, axis);
    }

    /** Leaves, where there isn't anything else yet. */
    private static void leaves(Map<BlockPos, BlockState> m, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            m.putIfAbsent(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), of(Blocks.OAK_LEAVES));
        }
    }

    /** A round layer of leaves. */
    private static void crown(Map<BlockPos, BlockState> m, int x, int y, int z, double radius) {
        final int most = (int) radius;
        for (int dx = -most; dx <= most; dx++) {
            for (int dz = -most; dz <= most; dz++) {
                if (Math.hypot(dx, dz) <= radius) {
                    leaves(m, x + dx, y, z + dz);
                }
            }
        }
    }

    /** Let the leaves know how far they are from the wood they live on. */
    private static Map<BlockPos, BlockState> alive(Map<BlockPos, BlockState> m) {
        final Map<BlockPos, Integer> far = new HashMap<>();
        final Deque<BlockPos> next = new ArrayDeque<>();
        m.forEach((p, state) -> {
            if (state.getBlock() instanceof RotatedPillarBlock) {
                far.put(p, 0);
                next.add(p);
            }
        });
        while (!next.isEmpty()) {
            final BlockPos p = next.remove();
            for (final Direction side : Direction.values()) {
                final BlockPos beside = p.relative(side);
                if (m.containsKey(beside) && m.get(beside).getBlock() instanceof LeavesBlock && !far.containsKey(beside)) {
                    far.put(beside, far.get(p) + 1);
                    m.put(beside, m.get(beside).setValue(BlockStateProperties.DISTANCE, Math.min(LIVES + 1, far.get(beside))));
                    next.add(beside);
                }
            }
        }
        m.forEach((p, state) -> {
            if (state.getBlock() instanceof LeavesBlock && far.getOrDefault(p, LIVES + 1) > LIVES) {
                throw new IllegalStateException("the leaves at " + p + " would fall");
            }
        });
        return m;
    }

    /** Branches that somebody cut and put here. They stay, whatever happens to the wood beside them. */
    private static Map<BlockPos, BlockState> cut(Map<BlockPos, BlockState> m) {
        m.replaceAll((p, state) -> state.getBlock() instanceof LeavesBlock ? state.setValue(BlockStateProperties.PERSISTENT, true) : state);
        return m;
    }

    /** The floor of the forest, on which mushrooms also grow by day. */
    private static void podzol(Map<BlockPos, BlockState> m, int... xz) {
        for (int i = 0; i < xz.length; i += 2) {
            put(m, of(Blocks.PODZOL), xz[i], -1, xz[i + 1]);
        }
    }

    private static Built withBarrel(Map<BlockPos, BlockState> m, String table, int x, int y, int z, Map<BlockPos, CompoundTag> guests) {
        put(m, standingBarrel(), x, y, z);
        return new Built(m, Map.of(new BlockPos(x, y, z), loot("minecraft:barrel", table)), guests);
    }

    // --- The swing --------------------------------------------------------------------------------------------------

    /** Below a branch of its own tree. It hangs still. */
    private static Built swingInATree() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        trunk(m, -2, -1, 7);
        put(m, bark(Direction.Axis.X), -1, 4, -1, 0, 4, -1, 1, 4, -1, 2, 4, -1);
        put(m, bark(Direction.Axis.Z), -2, 5, 0, -2, 5, -2);
        put(m, chain(), 0, 1, -1, 0, 2, -1, 0, 3, -1, 2, 1, -1, 2, 2, -1, 2, 3, -1);
        put(m, topSlab(Blocks.OAK_SLAB), 0, 0, -1, 1, 0, -1, 2, 0, -1);
        put(m, hangingLantern(), -1, 3, -1);
        crown(m, -2, 5, -1, 2.3);
        crown(m, -2, 6, -1, 2.6);
        crown(m, -2, 7, -1, 1.8);
        crown(m, -2, 8, -1, 1);
        for (int x = 1; x <= 3; x++) {
            leaves(m, x, 5, -2, x, 5, -1, x, 5, 0);
        }
        leaves(m, 3, 4, -1, 2, 4, -2, 1, 6, -1, 2, 6, -1, 1, 4, 0);
        m.keySet().removeIf(p -> p.getX() < -3); // seven wide is the most there is room for
        put(m, of(Blocks.POPPY), -2, 0, 0);
        put(m, of(Blocks.FERN), -1, 0, -2);
        trodden(m, 0, 0, 1, 0, 2, 0, 1, 1, 0, -2, 1, -2, 2, -2);
        return withBarrel(alive(m), "swing", -3, 0, 0, Map.of());
    }

    /** Between two posts, and one of its chains broke. */
    private static Built brokenSwing() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (final int x : new int[]{-2, 2}) {
            put(m, beam(Direction.Axis.Y), x, 0, 0, x, 1, 0, x, 2, 0);
            put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM), x, 0, 1);
            put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 0, -1);
        }
        for (int x = -2; x <= 2; x++) {
            put(m, beam(Direction.Axis.X), x, 3, 0);
        }
        put(m, chain(), -1, 1, 0, -1, 2, 0, 1, 2, 0);
        put(m, topSlab(Blocks.OAK_SLAB), -1, 0, 0, 0, 0, 0);
        put(m, of(Blocks.OAK_SLAB), 1, 0, 0);
        put(m, of(Blocks.LANTERN), 2, 4, 0);
        put(m, of(Blocks.FERN), -1, 0, -1);
        put(m, of(Blocks.POPPY), -1, 0, 1);
        trodden(m, 0, 1, 1, 1, 0, -1);
        return withBarrel(m, "swing", 1, 0, -1, Map.of());
    }

    /** For two, with a little roof. */
    private static Built hangingBench() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.OAK_FENCE), -2, 0, 0, -2, 1, 0, -2, 2, 0, 2, 0, 0, 2, 1, 0, 2, 2, 0);
        for (int x = -2; x <= 2; x++) {
            put(m, beam(Direction.Axis.X), x, 3, 0);
            put(m, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM), x, 3, 1);
            put(m, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 3, -1);
            put(m, of(Blocks.OAK_SLAB), x, 4, 0);
        }
        put(m, chain(), -1, 1, 0, -1, 2, 0, 1, 1, 0, 1, 2, 0);
        put(m, topSlab(Blocks.OAK_SLAB), -1, 0, 0, 0, 0, 0, 1, 0, 0);
        put(m, of(Blocks.RED_CARPET), 0, 1, 0);
        put(m, hangingLantern(), 0, 2, 0);
        put(m, of(Blocks.POPPY), 2, 0, 1);
        put(m, of(Blocks.FERN), -2, 0, 1);
        put(m, of(Blocks.FLOWER_POT), 2, 0, -1);
        trodden(m, 0, 1, -1, 1, 1, 1);
        return withBarrel(m, "swing", -2, 0, -1, Map.of());
    }

    // --- The tree stump ---------------------------------------------------------------------------------------------

    /**
     * An axe with its blade in the wood and its handle up, and what happens to it when that wood goes ({@link StuckTools}).
     *
     * @param aside how far it stands from the middle of its block, to the east and as far to the south
     */
    private static CompoundTag axe(float turn, float aside) {
        // The game shows an item upright and from behind. Half a turn puts the blade below, a little less than that the handle up.
        return stuck("iron_axe", WORN, new Quaternionf().rotateY((float) Math.toRadians(turn)).rotateZ((float) Math.toRadians(168)), aside, 0.3f, aside);
    }

    /** A tool that stands on the block below it for as long as that is there. How {@code worn} it is counts down from new; x, y and z say where it is in its own block. */
    static CompoundTag stuck(String id, int worn, Quaternionf turned, float x, float y, float z) {
        final CompoundTag damage = new CompoundTag();
        damage.putInt("minecraft:damage", worn);
        final CompoundTag tool = item(id);
        tool.put("components", damage);
        final CompoundTag pose = new CompoundTag();
        pose.put("translation", numbers(x, y, z));
        pose.put("left_rotation", numbers(turned.x, turned.y, turned.z, turned.w));
        pose.put("scale", numbers(1, 1, 1));
        pose.put("right_rotation", numbers(0, 0, 0, 1));
        final ListTag marks = new ListTag();
        marks.add(StringTag.valueOf(StuckTools.STUCK));
        final CompoundTag nbt = guest("item_display", 0);
        nbt.put("item", tool);
        nbt.put("transformation", pose);
        nbt.put("Tags", marks);
        return nbt;
    }

    /** A wide stump with the axe in it, and the tree behind it. */
    private static Built felledTree() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, bark(Direction.Axis.Y), -1, 0, 0, -1, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, -2);
        put(m, bark(Direction.Axis.X), -2, -1, 0, 1, -1, 1, -2, 0, -2, -1, 0, -2, 0, 0, -2, 1, 0, -2);
        put(m, bark(Direction.Axis.Z), -1, -1, 2);
        leaves(m, 2, 0, -2, 2, 1, -2, 2, 0, -1, 1, 2, -2);
        put(m, of(Blocks.MOSS_CARPET), -1, 1, -2, 0, 1, -2);
        podzol(m, -2, 1, 0, 2, 1, 0, -1, -1, 0, -1, 1, 2);
        put(m, of(Blocks.RED_MUSHROOM), -2, 0, 1, 1, 0, 2);
        put(m, of(Blocks.BROWN_MUSHROOM), 1, 0, 0);
        put(m, of(Blocks.FERN), -1, 0, -1);
        put(m, chip(Direction.NORTH), 0, 0, 2);
        put(m, chip(Direction.WEST), -2, 0, 2);
        return withBarrel(alive(m), "tree_stump", 2, 0, 1, Map.of(new BlockPos(-1, 1, 0), axe(20, 0.5f)));
    }

    /** What is left of a very old tree, with mushrooms in it. */
    private static Built hollowStump() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.OAK_WOOD), -1, 0, -1, 0, 0, -1, 1, 0, -1, -1, 0, 0, 1, 0, 0, -1, 0, 1, 1, 0, 1,
                -1, 1, -1, 0, 1, -1, 1, 1, -1, -1, 1, 0, -1, 2, -1);
        put(m, bark(Direction.Axis.X), -2, -1, 0, 2, -1, 1);
        put(m, of(Blocks.LANTERN), 1, 2, -1);
        podzol(m, 0, 0, 0, 1, 1, 2, -2, 1, 2, 0, -1, 2, 0, 2);
        put(m, of(Blocks.RED_MUSHROOM), 0, 0, 0, -2, 0, 1);
        put(m, of(Blocks.BROWN_MUSHROOM), 1, 0, 2, 2, 0, 0);
        put(m, of(Blocks.MOSS_CARPET), 1, 1, 0, 1, 1, 1, -1, 1, 1, 0, 2, -1);
        put(m, of(Blocks.FERN), -1, 0, 2);
        return withBarrel(m, "tree_stump", 2, 0, -1, Map.of());
    }

    /** Somebody stopped halfway. Only a thin piece still holds the tree up. */
    private static Built halfwayThrough() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        trunk(m, 0, -1, 6);
        put(m, of(Blocks.OAK_FENCE), 0, 1, -1);
        crown(m, 0, 4, -1, 2.3);
        crown(m, 0, 5, -1, 2.3);
        crown(m, 0, 6, -1, 1.5);
        crown(m, 0, 7, -1, 1.1);
        put(m, bark(Direction.Axis.Y), 1, 0, 1);
        put(m, bark(Direction.Axis.X), -2, 0, 1, -1, 0, 1);
        put(m, chip(Direction.NORTH), 0, 0, 0);
        put(m, chip(Direction.WEST), 1, 0, 0);
        put(m, chip(Direction.SOUTH), -1, 0, 0);
        put(m, chip(Direction.EAST), 0, 0, 1);
        podzol(m, 0, 0, 1, 0, -1, 0, 0, 1, 2, -1, -2, 0);
        put(m, of(Blocks.BROWN_MUSHROOM), 2, 0, -1);
        put(m, of(Blocks.RED_MUSHROOM), -2, 0, 0);
        put(m, of(Blocks.MOSS_CARPET), -1, 1, 1);
        return withBarrel(alive(m), "tree_stump", 2, 0, 1, Map.of(new BlockPos(1, 1, 1), axe(0, 0)));
    }

    // --- The hut in a tree ------------------------------------------------------------------------------------------

    /** The way up along the south side of a trunk, through the floor, and where people walk to it. */
    private static void ladder(Map<BlockPos, BlockState> m, int x, int z) {
        for (int y = 0; y <= FLOOR; y++) {
            put(m, of(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), x, y, z);
        }
        trodden(m, x, z, x, z + 1, x + 1, z + 1);
    }

    private static Built hut(Map<BlockPos, BlockState> m, BlockPos above, BlockPos below) {
        final BlockState barrel = standingBarrel();
        m.put(above, barrel);
        m.put(below, barrel);
        return new Built(alive(m), Map.of(above, loot("minecraft:barrel", "tree_hut"), below, loot("minecraft:barrel", "tree_hut_below")));
    }

    /** The five by five blocks of a round floor. */
    private static boolean isRound(int x, int z) {
        return Math.abs(x) + Math.abs(z) < 4;
    }

    /** A round hut with the trunk through the middle of it. The roof is of another wood. */
    private static Built roundHut() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        trunk(m, 0, 0, 10);
        put(m, beam(Direction.Axis.X), -2, FLOOR - 1, 0, -1, FLOOR - 1, 0, 1, FLOOR - 1, 0, 2, FLOOR - 1, 0);
        put(m, beam(Direction.Axis.Z), 0, FLOOR - 1, -2, 0, FLOOR - 1, -1);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (!isRound(x, z) || x == 0 && z == 0) {
                    continue;
                }
                final boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2;
                final boolean corner = wall && x != 0 && z != 0;
                put(m, of(Blocks.OAK_PLANKS), x, FLOOR, z);
                if (corner) {
                    put(m, Math.abs(x) == 1 ? beam(Direction.Axis.Y) : of(Blocks.OAK_PLANKS), x, FLOOR + 1, z, x, FLOOR + 2, z);
                } else if (wall) {
                    put(m, of(z == 2 ? Blocks.OAK_FENCE : Blocks.OAK_PLANKS), x, FLOOR + 1, z);
                }
                final Direction up = Math.abs(z) == 2 ? z < 0 ? Direction.SOUTH : Direction.NORTH : x < 0 ? Direction.EAST : Direction.WEST;
                put(m, wall ? stair(Blocks.SPRUCE_STAIRS, up, Half.BOTTOM) : of(Blocks.SPRUCE_PLANKS), x, FLOOR + 3, z);
            }
        }
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            put(m, stair(Blocks.SPRUCE_STAIRS, side.getOpposite(), Half.BOTTOM), side.getStepX(), FLOOR + 4, side.getStepZ());
        }
        for (final int one : new int[]{-1, 1}) { // beside the windows
            put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.EAST), 3, FLOOR + 2, one);
            put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.WEST), -3, FLOOR + 2, one);
            put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH), one, FLOOR + 2, 3);
        }
        ladder(m, 0, 1);
        crown(m, 0, FLOOR + 5, 0, 2.9);
        crown(m, 0, FLOOR + 6, 0, 2.3);
        crown(m, 0, FLOOR + 7, 0, 1.2);
        leaves(m, 3, FLOOR + 5, 0, 3, FLOOR + 4, 0, 3, FLOOR + 4, 1, -3, FLOOR + 5, 0, -3, FLOOR + 4, 0, -3, FLOOR + 4, -1,
                -1, FLOOR + 5, 3, -1, FLOOR + 4, 3, 2, FLOOR + 4, -2, -2, FLOOR + 4, 2);
        put(m, hangingLantern(), 2, FLOOR - 1, 1);
        put(m, of(Blocks.RED_CARPET), 0, FLOOR + 1, -1, 1, FLOOR + 1, -1);
        put(m, of(Blocks.FERN), -1, 0, -1);
        put(m, of(Blocks.POPPY), 1, 0, -1);
        return hut(m, new BlockPos(-1, FLOOR + 1, -1), new BlockPos(2, 0, 1));
    }

    /** A floor with a railing, a sail over it, and a bucket on a chain. */
    private static Built lookout() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        trunk(m, -1, -1, 9);
        for (int x = -1; x <= 2; x++) {
            for (int z = -2; z <= 1; z++) {
                if (x > -1 || z != -1) {
                    put(m, of(Blocks.OAK_PLANKS), x, FLOOR, z);
                }
                if (x > -1) {
                    put(m, of(x % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL), x, FLOOR + 3, z);
                }
            }
        }
        put(m, beam(Direction.Axis.X), 0, FLOOR - 1, -1, 1, FLOOR - 1, -1, 2, FLOOR - 1, -1, 3, FLOOR, 0);
        for (final int[] at : new int[][]{{2, -2}, {2, -1}, {2, 0}, {2, 1}, {1, 1}, {0, 1}, {-1, 1}, {1, -2}, {0, -2}}) {
            put(m, of(Blocks.OAK_FENCE), at[0], FLOOR + 1, at[1]);
        }
        put(m, of(Blocks.OAK_FENCE), 2, FLOOR + 2, -2, 2, FLOOR + 2, 1);
        put(m, chain(), 3, 3, 0, 3, 2, 0);
        put(m, of(Blocks.CAULDRON), 3, 1, 0);
        ladder(m, -1, 0);
        crown(m, -1, FLOOR + 3, -1, 2.2);
        crown(m, -1, FLOOR + 4, -1, 2.3);
        crown(m, -1, FLOOR + 5, -1, 1.3);
        leaves(m, -2, 6, -1, -2, 6, -2, -1, 6, -2, -3, 6, -1, -2, 6, 0);
        put(m, hangingLantern(), 1, FLOOR - 2, -1);
        put(m, of(Blocks.RED_CARPET), 1, FLOOR + 1, 0, 1, FLOOR + 1, -1);
        put(m, of(Blocks.FERN), 1, 0, 1);
        put(m, of(Blocks.OXEYE_DAISY), -2, 0, 1);
        return hut(m, new BlockPos(0, FLOOR + 1, -1), new BlockPos(-2, 0, -1));
    }

    /** A small one between two trees. */
    private static Built hutOnTwoTrunks() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        trunk(m, -2, 0, 9);
        trunk(m, 2, 0, 7);
        for (int x = -1; x <= 1; x++) {
            put(m, beam(Direction.Axis.X), x, FLOOR - 1, 0);
            put(m, of(Blocks.OAK_PLANKS), x, FLOOR, -1, x, FLOOR, 0, x, FLOOR, 1, x, FLOOR + 1, -1, x, FLOOR + 2, -1);
            put(m, of(Blocks.SPRUCE_PLANKS), x, FLOOR + 3, 0);
            put(m, of(Blocks.SPRUCE_SLAB), x, FLOOR + 4, 0);
        }
        for (int x = -1; x <= 2; x++) {
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), x, FLOOR + 3, 1);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, FLOOR + 3, -1);
        }
        put(m, windowPane(), 0, FLOOR + 2, -1);
        put(m, of(Blocks.OAK_PLANKS), 0, FLOOR + 1, 1, 1, FLOOR + 1, 1, 1, FLOOR + 2, 1);
        put(m, of(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HALF, Half.TOP)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, FLOOR + 1, 2);
        ladder(m, -2, 1);
        crown(m, -2, 8, 0, 1.9);
        crown(m, -2, 9, 0, 1.5);
        crown(m, -2, 10, 0, 1);
        crown(m, 2, 7, 0, 1.6);
        crown(m, 2, 8, 0, 1.1);
        put(m, of(Blocks.RED_CARPET), 0, FLOOR + 1, 0);
        put(m, hangingLantern(), 0, FLOOR - 2, 0);
        put(m, of(Blocks.FERN), 2, 0, 1);
        return hut(m, new BlockPos(1, FLOOR + 1, 0), new BlockPos(1, 0, -1));
    }

    // --- The den ----------------------------------------------------------------------------------------------------

    /** Branches and leaves against a ridge, with a sign for whoever doesn't belong there. */
    private static Built secretDen() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, beam(Direction.Axis.Z), 0, 2, -2, 0, 2, -1, 0, 2, 0, 0, 2, 1, 0, 2, 2, -1, 1, -1, 1, 1, 0);
        put(m, bark(Direction.Axis.Z), -2, 0, 0, 2, 0, 0, -2, 0, -2);
        for (final int x : new int[]{-1, 1}) {
            leaves(m, x, 1, -2, x, 1, -1, x, 1, 0, x, 1, 1, 2 * x, 0, -1, 2 * x, 0, 1);
        }
        leaves(m, 2, 0, -2, -1, 0, -2, 0, 0, -2, 1, 0, -2, 0, 1, -2, 0, 3, -1, 0, 3, 0);
        put(m, of(Blocks.OAK_HANGING_SIGN), 0, 1, 2);
        put(m, hangingLantern(), 0, 1, -1);
        put(m, of(Blocks.GREEN_CARPET), -1, 0, -1, 0, 0, -1);
        put(m, of(Blocks.MOSS_CARPET), -1, 0, 0);
        put(m, of(Blocks.FERN), 2, 0, 2);
        forestFloor(m, -1);
        return withBarrel(cut(m), "branch_den", 1, 0, -1, Map.of());
    }

    private static void forestFloor(Map<BlockPos, BlockState> m, int from) {
        for (int x = -1; x <= 1; x++) {
            for (int z = from; z <= 2; z++) {
                podzol(m, x, z);
            }
        }
    }

    /** A round one, of four poles. */
    private static Built roundDen() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int y = 0; y <= 2; y++) {
            put(m, of(Blocks.OAK_FENCE), -1, y, -1, -1, y, 1, 1, y, -1, 1, y, 1);
        }
        put(m, beam(Direction.Axis.Y), 0, 2, 0);
        put(m, of(Blocks.OAK_FENCE), 0, 4, 0);
        for (final int one : new int[]{-1, 1}) {
            leaves(m, 2 * one, 0, -1, 2 * one, 0, 0, 2 * one, 0, 1, 2 * one, 1, 0, one, 1, 0, one, 2, 0, one, 0, -2);
        }
        leaves(m, 0, 0, -2, 0, 1, -2, 0, 1, -1, 0, 2, -1, 0, 2, 1, 0, 3, 0);
        put(m, of(Blocks.LANTERN), 1, 0, 0);
        put(m, of(Blocks.GREEN_CARPET), -1, 0, 0, 0, 0, 0);
        put(m, of(Blocks.FERN), 2, 0, 2);
        put(m, bark(Direction.Axis.X), -2, 0, 2);
        forestFloor(m, -1);
        return withBarrel(cut(m), "branch_den", 0, 0, -1, Map.of());
    }

    /** Under a tree that fell over, with its roots in the air. */
    private static Built denUnderATree() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, bark(Direction.Axis.X), -1, 1, 0, 0, 1, 0, 1, 1, 0, 2, 1, 0);
        put(m, of(Blocks.ROOTED_DIRT), -2, 1, 0, -2, 2, 0, -2, 0, -1, -2, 0, 1);
        put(m, of(Blocks.DIRT), -2, 0, 0, -2, 1, -1, -2, 1, 1);
        put(m, of(Blocks.MANGROVE_ROOTS), -2, 2, -1, -2, 2, 1);
        put(m, beam(Direction.Axis.Y), 0, 0, -1, 2, 0, 1);
        leaves(m, -1, 0, -1, 1, 0, -1, 2, 0, -1, 2, 0, 0, 2, 2, 0, 1, 2, 0, 2, 1, 1, 2, 1, -1);
        put(m, of(Blocks.MOSS_CARPET), -2, 3, 0, -1, 2, 0, 0, 2, 0);
        put(m, of(Blocks.GREEN_CARPET), -1, 0, 0, 0, 0, 0);
        put(m, of(Blocks.LANTERN), -1, 0, 1);
        forestFloor(m, 0);
        podzol(m, -2, 2);
        put(m, of(Blocks.FERN), 0, 0, 2);
        put(m, of(Blocks.BROWN_MUSHROOM), -2, 0, 2);
        return withBarrel(cut(m), "branch_den", 1, 0, 0, Map.of());
    }

    // --- The fox ----------------------------------------------------------------------------------------------------

    /** On top of its hollow log, below the branch that still grows on it. What it brought home is inside. */
    private static Built foxOnTop(String pose, float yaw) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -2; x <= 1; x++) {
            put(m, bark(Direction.Axis.X), x, 0, -1, x, 0, 1, x, 1, 0);
        }
        put(m, bark(Direction.Axis.X), 2, 0, 1);
        put(m, bark(Direction.Axis.Y), 1, 2, 0, 1, 3, 0);
        for (int x = -1; x <= 2; x++) {
            leaves(m, x, 4, 0);
            if (x == 0 || x == 1) {
                leaves(m, x, 4, -1, x, 4, 1, x, 5, 0);
            }
        }
        leaves(m, 2, 3, 0, 1, 3, -1, -2, 4, 0);
        put(m, of(Blocks.MOSS_CARPET), -2, 1, -1, 0, 1, 1, -1, 1, 1);
        podzol(m, -2, 0, -1, 0, 0, 0, 1, 0, 2, 0, 0, 2, -2, 2);
        put(m, of(Blocks.BROWN_MUSHROOM), -2, 0, 2);
        put(m, of(Blocks.FERN), 2, 0, -1, 1, 0, 2);
        return withBarrel(alive(m), "fox_log", 0, 0, 0, Map.of(new BlockPos(-1, 2, 0), fox(pose, yaw)));
    }

    /** In the mouth of the log. */
    private static Built foxAtHome() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int z = -2; z <= 1; z++) {
            put(m, bark(Direction.Axis.Z), -1, 0, z, 1, 0, z, 0, 1, z);
        }
        put(m, bark(Direction.Axis.Y), 1, 1, -2, 1, 2, -2);
        leaves(m, 1, 3, -2, 0, 3, -2, 2, 3, -2, 1, 3, -1, 1, 4, -2, 2, 2, -2);
        put(m, of(Blocks.MOSS_CARPET), 0, 0, -1, -1, 1, 1, 1, 1, -1, 0, 2, -2);
        podzol(m, 0, -2, 0, -1, 0, 0, 0, 1, 0, 2, -1, 2, 2, 1);
        put(m, of(Blocks.RED_MUSHROOM), 2, 0, 1);
        put(m, of(Blocks.FERN), -1, 0, 2, -2, 0, 0);
        return withBarrel(alive(m), "fox_log", 0, 0, -2, Map.of(new BlockPos(0, 0, 1), fox("Sleeping", 20)));
    }

    /** A fox that stays where it is until somebody comes too close, and is an ordinary wild one from then on. */
    private static CompoundTag fox(String pose, float yaw) {
        final CompoundTag nbt = waiting("fox", yaw);
        nbt.putBoolean(pose, true);
        return nbt;
    }
}
