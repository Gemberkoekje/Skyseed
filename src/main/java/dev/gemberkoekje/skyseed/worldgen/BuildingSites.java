package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Keeps an island's own plants out of its buildings, and its trees away from its find. A building's file stores no air for
 * its rooms, so whatever grew there first stays: a trunk on the carpet, leaves hanging from the ceiling, a tuft of grass
 * that pops off the new floor.
 *
 * <p>The buildings are put together before the trees are planted ({@link Jigsaw.Assembly}), so it is known where they
 * will stand: a tree planned there moves to the nearest free ground ({@link #clearOfBuildings}). The ground cover inside
 * a building's box is taken up before the building is placed and put back where the ground is still the same
 * ({@link #takeUpCover}, {@link #putBackCover}). Branches that reach in from a tree next door are cut away under the roof
 * ({@link #growthInside}, {@link #clearIndoors}). Leaves that hang from nothing after that go as well ({@link #dropLooseLeaves}).
 */
final class BuildingSites {
    /** How much farther a tree keeps from the front of a find, so that one sees it: the crown of a cherry is very wide. */
    private static final int VIEW = 3;
    /** How far a tree keeps from another one when it has to move. */
    private static final int TREE_SPACING = 3;
    /** Ground cover up to this height is put back beside a building; anything higher could stand in front of a door. */
    private static final double LOW = 0.5;

    private final ServerLevel level;
    private final IslandPlan plan;
    private final List<BoundingBox> boxes = new ArrayList<>();
    /** Where a tree could stand: on the highest block of every column of the island's terrain that is clear of the
     *  buildings. Only worked out if a tree has to move. */
    private final List<BlockPos> freeSpots = new ArrayList<>();
    /** The trees that stay where they were planned, and those that have moved. */
    private final List<BlockPos> trees = new ArrayList<>();

    BuildingSites(ServerLevel level, IslandPlan plan, List<Jigsaw.Assembly> buildings) {
        this.level = level;
        this.plan = plan;
        buildings.forEach(building -> boxes.addAll(boxes(building)));
        // A find is smaller than a tree, so trees leave a little more room there, and most for one that would disappear between
        // the leaves: a wide one such as a balloon, or a high one such as a kite.
        plan.finds().forEach(find -> {
            final BoundingBox box = find.box();
            final BoundingBox room = box.inflatedBy(box.getXSpan() > 5 || box.getZSpan() > 5 || box.getYSpan() > 5 ? 3 : 1);
            final Direction front = find.site().rotation().rotate(Direction.SOUTH);
            boxes.add(room);
            boxes.add(room.moved(front.getStepX() * VIEW, 0, front.getStepZ() * VIEW));
        });
    }

    private static List<BoundingBox> boxes(Jigsaw.Assembly building) {
        return building.pieces().stream().map(PoolElementStructurePiece::getBoundingBox).toList();
    }

    /** A ground plant or other cover that was taken up, and what it stood on. */
    record Cover(BlockPos pos, BlockState state, BlockState ground) {}

    // ------------------------------------------------------------------------------------------------------- trees

    /** Whether a tree at {@code root} would stand in a building or right against one. A buried building is no obstacle. */
    private boolean built(BlockPos root) {
        for (final BoundingBox box : boxes) {
            if (box.maxY() >= root.getY()
                    && root.getX() >= box.minX() - 1 && root.getX() <= box.maxX() + 1
                    && root.getZ() >= box.minZ() - 1 && root.getZ() <= box.maxZ() + 1) {
                return true;
            }
        }
        return false;
    }

    /** The tree itself if it is clear of the buildings, else the same tree on the nearest free ground of the same kind;
     *  empty if there is none. */
    Optional<IslandPlan.TreeSite> clearOfBuildings(IslandPlan.TreeSite tree) {
        if (!built(tree.pos())) {
            return Optional.of(tree);
        }
        if (freeSpots.isEmpty()) {
            findFreeSpots();
        }
        final Block soil = level.getBlockState(tree.pos().below()).getBlock();
        final Optional<BlockPos> root = freeSpots.stream()
                .filter(at -> level.getBlockState(at.below()).is(soil) && level.getBlockState(at).isAir()
                        && trees.stream().noneMatch(other -> other.closerThan(at, TREE_SPACING)))
                .min(Comparator.comparingDouble(at -> at.distSqr(tree.pos())));
        root.ifPresent(trees::add);
        return root.map(at -> new IslandPlan.TreeSite(tree.feature(), at));
    }

    private void findFreeSpots() {
        plan.trees().stream().map(IslandPlan.TreeSite::pos).filter(at -> !built(at)).forEach(trees::add);
        final Map<Long, BlockPos> tops = new HashMap<>();
        for (final IslandPlan.BlockPlacement placement : plan.blocks()) {
            final BlockPos p = placement.pos();
            if (!plan.scatterPositions().contains(p)) {
                tops.merge(BlockPos.asLong(p.getX(), 0, p.getZ()), p, (a, b) -> a.getY() >= b.getY() ? a : b);
            }
        }
        tops.values().stream().map(BlockPos::above).filter(at -> !built(at))
                .sorted() // a map's order is no order: the same island must grow the same way
                .forEach(freeSpots::add);
    }

    // ------------------------------------------------------------------------------------------------- ground cover

    /** Take up the ground cover where {@code building} is about to stand, so none of it pops off as an item. */
    List<Cover> takeUpCover(Jigsaw.Assembly building) {
        final List<BoundingBox> within = boxes(building);
        final List<Cover> cover = new ArrayList<>();
        for (final BlockPos p : plan.scatterPositions()) {
            final BlockState state = level.getBlockState(p);
            if (!state.isAir() && !isGrowth(state) && within.stream().anyMatch(box -> box.isInside(p))) {
                cover.add(new Cover(p, state, level.getBlockState(p.below())));
            }
        }
        cover.sort(Comparator.comparing(Cover::pos)); // bottom up, for the two halves of a tall plant
        cover.forEach(c -> level.setBlock(c.pos(), Blocks.AIR.defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        return cover;
    }

    /** Put back what still has its place: the cell is free and the ground under it is the ground it stood on. */
    void putBackCover(List<Cover> cover) {
        for (final Cover c : cover) {
            if (level.getBlockState(c.pos()).isAir() && level.getBlockState(c.pos().below()).equals(c.ground())
                    && c.state().getCollisionShape(level, c.pos()).max(Direction.Axis.Y) <= LOW) {
                level.setBlock(c.pos(), c.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    // ----------------------------------------------------------------------------------------------------- branches

    static boolean isGrowth(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.WART_BLOCKS)
                || state.is(BlockTags.CLIMBABLE) || state.is(Blocks.SHROOMLIGHT) || state.is(Blocks.MANGROVE_ROOTS)
                || state.getBlock() instanceof HugeMushroomBlock;
    }

    /**
     * Cut away the branches of a tree next door that hang under something of {@code find}, such as before the seat of a swing,
     * or where somebody of it will have their head.
     */
    void cutBranches(PlacedFind find) {
        find.guests().forEach(guest -> {
            for (int y = 0; y <= 2; y++) {
                final BlockPos p = guest.cell().above(y);
                if (!find.blocks().containsKey(p) && isGrowth(level.getBlockState(p))) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        });
        final BoundingBox box = find.box();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                boolean covered = false;
                for (int y = box.maxY(); y > box.minY(); y--) {
                    final BlockPos p = new BlockPos(x, y, z);
                    final BlockState state = level.getBlockState(p);
                    if (find.blocks().containsKey(p)) {
                        covered = true;
                    } else if (covered && isGrowth(state) && !state.is(BlockTags.CLIMBABLE)) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    /** Every piece of a tree that is in the way of {@code building}, before it is placed. */
    Map<BlockPos, BlockState> growthInside(Jigsaw.Assembly building) {
        final Map<BlockPos, BlockState> growth = new HashMap<>();
        for (final BoundingBox box : boxes(building)) {
            for (final BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                final BlockState state = level.getBlockState(p);
                if (isGrowth(state)) {
                    growth.put(p.immutable(), state);
                }
            }
        }
        return growth;
    }

    /** Cut away what is left of {@code growth} under a roof of {@code building}, now that it stands. */
    void clearIndoors(Jigsaw.Assembly building, Map<BlockPos, BlockState> growth) {
        if (growth.isEmpty()) {
            return;
        }
        final Set<BlockPos> cut = new HashSet<>(growth.keySet());
        growth.entrySet().removeIf(e -> !level.getBlockState(e.getKey()).is(e.getValue().getBlock()));
        for (final BoundingBox box : boxes(building)) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    boolean roofed = false;
                    for (int y = box.maxY(); y >= box.minY(); y--) {
                        final BlockPos p = new BlockPos(x, y, z);
                        if (!growth.containsKey(p)) {
                            roofed |= !level.getBlockState(p).isAir();
                        } else if (roofed) {
                            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
        cut.removeIf(p -> isGrowth(level.getBlockState(p)));
        dropLooseLeaves(cut);
    }

    /**
     * Leaves live on as long as wood is near, counted from leaf to leaf. Where a piece of a tree was cut away, some have no wood
     * any more: they would vanish one by one while somebody looks. Take those away now, with the vines on them.
     */
    private void dropLooseLeaves(Set<BlockPos> cut) {
        final Map<BlockPos, Integer> before = new HashMap<>();
        List<BlockPos> edge = List.copyOf(cut);
        for (int step = 1; step < LeavesBlock.DECAY_DISTANCE && !edge.isEmpty(); step++) {
            final List<BlockPos> next = new ArrayList<>();
            for (final BlockPos p : edge) {
                for (final Direction to : Direction.values()) {
                    final BlockPos at = p.relative(to);
                    final BlockState state = level.getBlockState(at);
                    if (state.getBlock() instanceof LeavesBlock && !before.containsKey(at)) {
                        before.put(at, state.getValue(LeavesBlock.DISTANCE));
                        next.add(at);
                    }
                }
            }
            edge = next;
        }
        final Map<BlockPos, Integer> now = new HashMap<>();
        before.keySet().forEach(p -> now.put(p, LeavesBlock.DECAY_DISTANCE));
        boolean nearer = true;
        while (nearer) {
            nearer = false;
            for (final Map.Entry<BlockPos, Integer> leaf : now.entrySet()) {
                for (final Direction to : Direction.values()) {
                    final int through = 1 + toWood(leaf.getKey().relative(to), now);
                    if (through < leaf.getValue()) {
                        leaf.setValue(through);
                        nearer = true;
                    }
                }
            }
        }
        final List<BlockPos> bare = new ArrayList<>(cut);
        now.forEach((p, distance) -> {
            final BlockState leaf = level.getBlockState(p);
            if (distance == LeavesBlock.DECAY_DISTANCE && before.get(p) < distance && !leaf.getValue(LeavesBlock.PERSISTENT)) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                bare.add(p);
            } else {
                level.setBlock(p, leaf.setValue(LeavesBlock.DISTANCE, distance), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
        for (int i = 0; i < bare.size(); i++) { // a vine hangs from the one above it, so this goes on
            for (final Direction to : Direction.values()) {
                final BlockPos p = bare.get(i).relative(to);
                final BlockState state = level.getBlockState(p);
                if (state.is(BlockTags.CLIMBABLE) && isGrowth(state) && !state.canSurvive(level, p)) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    bare.add(p);
                }
            }
        }
    }

    /** How far the wood is from {@code p}: nothing for wood itself, and what it counts for a leaf. */
    private int toWood(BlockPos p, Map<BlockPos, Integer> counted) {
        final Integer leaf = counted.get(p);
        return leaf != null ? leaf : LeavesBlock.getOptionalDistanceAt(level.getBlockState(p)).orElse(LeavesBlock.DECAY_DISTANCE);
    }
}
