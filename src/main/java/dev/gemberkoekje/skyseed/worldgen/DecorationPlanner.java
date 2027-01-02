package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan.TreeSite;
import dev.gemberkoekje.skyseed.worldgen.theme.Decoration;
import dev.gemberkoekje.skyseed.worldgen.theme.GroundEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.TreeEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Plants a variant's surface decoration onto an island: trees (vanilla configured features deferred to
 * {@link IslandPlan.TreeSite}, or {@link CustomTrees} hand-built ones stamped straight in), ground cover, and
 * underside hangs. Also places short rim waterfalls. Carved pond columns are already out of {@code surfaceList}.
 */
final class DecorationPlanner {
    /** The ground mushrooms grow on in any light: podzol, mycelium and nylium. */
    //? if >=26.1.2 {
    /*private static final TagKey<Block> MUSHROOM_SOIL = BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT;*/
    //?} else {
    private static final TagKey<Block> MUSHROOM_SOIL = BlockTags.MUSHROOM_GROW_BLOCK;
    //?}

    /** How far the falling water of a waterfall is put down. From there on it falls by itself. */
    private static final int WATERFALL = 6;
    private static final int WATERFALLS_APART = 5;

    private DecorationPlanner() {}

    /** @param treeGround where trees may stand: all of the surface on an ordinary island */
    static void planDecoration(ServerLevel level, Map<BlockPos, BlockState> blockMap, List<TreeSite> trees,
                               List<BlockPos> surfaceList, List<BlockPos> treeGround, List<BlockPos> bottomList, Decoration deco,
                               Set<BlockPos> scatter, List<IslandPlan.GrowSpot> growSpots, RandomSource random) {
        if (surfaceList.isEmpty()) {
            return;
        }
        final List<BlockPos> treeBases = new ArrayList<>();
        for (TreeEntry tree : deco.trees()) {
            // skyseed:* "features" are built-in hand-built trees (vanilla features that won't place
            // dry, like mangroves); anything else is a vanilla configured feature placed afterwards.
            final boolean custom = tree.feature().namespace().equals(Skyseed.MODID);
            ConfiguredFeature<?, ?> feature = null;
            if (custom) {
                if (!CustomTrees.ALL.containsKey(tree.feature().path())) {
                    MissingContent.say("built-in tree", tree.feature(), "skipping");
                    continue;
                }
            } else {
                Optional<ConfiguredFeature<?, ?>> resolved =
                        Lookup.configuredFeature(level.registryAccess(), tree.feature());
                if (resolved.isEmpty()) {
                    MissingContent.say("feature", tree.feature(), "skipping");
                    continue;
                }
                feature = resolved.get();
            }
            final int spacingSq = tree.spacing() * tree.spacing();
            for (int i = 0; i < tree.tries() && !treeGround.isEmpty(); i++) {
                final BlockPos base = treeGround.get(random.nextInt(treeGround.size()));
                boolean tooClose = false;
                for (BlockPos t : treeBases) {
                    if (t.distSqr(base) < spacingSq) {
                        tooClose = true;
                        break;
                    }
                }
                if (tooClose) {
                    continue;
                }
                treeBases.add(base);
                if (custom) {
                    // hand-built into the streamed block list (vanilla features that won't place here)
                    CustomTrees.ALL.get(tree.feature().path()).build(blockMap, base, random);
                } else {
                    trees.add(new TreeSite(feature, base.above()));
                }
            }
        }

        // Ground cover is recorded as "scatter": GenerationJob places these positions AFTER the (deferred) trees, so a
        // snow layer can't claim a tree's spot and make the vanilla tree feature fail (which left a snowy Forest bare).
        // Hand-built trees are already in blockMap and skipped.
        if (!deco.ground().isEmpty()) {
            final Set<BlockPos> dry = new HashSet<>(treeGround); // what may become a pool: not beside a building, and not under a tree
            treeBases.forEach(base -> BlockPos.betweenClosed(base.offset(-1, 0, -1), base.offset(1, 0, 1)).forEach(dry::remove));
            final Set<BlockPos> pools = new HashSet<>();
            for (BlockPos grass : surfaceList) {
                final BlockPos above = grass.above();
                if (pools.contains(grass)) {
                    continue; // nothing stands on water
                }
                if (blockMap.containsKey(above)) {
                    continue; // already a trunk/leaf/etc. from a hand-built tree
                }
                float roll = random.nextFloat();
                for (GroundEntry g : deco.ground()) {
                    roll -= g.chance();
                    if (roll < 0) {
                        if (g.block().path().equals("water")) {
                            digPool(blockMap, grass, dry, pools, random);
                        } else if (Lookup.hasBlock(g.block())) {
                            placeGround(blockMap, above, Lookup.block(g.block()), scatter);
                            // A crop with `grow` is bonemealed to a varied stage once the island lands (the powdery cane,
                            // whose configured feature won't place directly): record the spot + a rolled boost count.
                            g.grow().ifPresent(range -> growSpots.add(new IslandPlan.GrowSpot(above, range.sample(random))));
                        }
                        break;
                    }
                }
            }
        }

        planUnderside(blockMap, bottomList, deco.underside(), random);
    }

    /**
     * A tide pool: a few blocks of the ground become water, one block deep, with seagrass in some of them. Only where the water stays: every
     * block of it has solid ground below it, and solid ground or more of the pool on all four sides.
     */
    private static void digPool(Map<BlockPos, BlockState> blockMap, BlockPos start, Set<BlockPos> dry, Set<BlockPos> pools, RandomSource random) {
        final List<BlockPos> next = new ArrayList<>(List.of(start));
        int left = 2 + random.nextInt(4);
        while (left > 0 && !next.isEmpty()) {
            final BlockPos at = next.remove(random.nextInt(next.size()));
            if (pools.contains(at) || !dry.contains(at) || blockMap.containsKey(at.above()) || !isSolidAt(blockMap, at.below())
                    || !Direction.Plane.HORIZONTAL.stream().map(at::relative).allMatch(side -> pools.contains(side) || isSolidAt(blockMap, side))) {
                continue;
            }
            blockMap.put(at, (random.nextInt(4) == 0 ? Blocks.SEAGRASS : Blocks.WATER).defaultBlockState());
            pools.add(at);
            left--;
            Direction.Plane.HORIZONTAL.stream().map(at::relative).forEach(next::add);
        }
    }

    private static boolean isSolidAt(Map<BlockPos, BlockState> blockMap, BlockPos at) {
        final BlockState state = blockMap.get(at);
        return state != null && state.canOcclude() && state.getFluidState().isEmpty();
    }

    /** Place a ground plant, expanding two-tall plants (dripleaves, pitcher plant, tall flowers) into both halves. */
    private static void placeGround(Map<BlockPos, BlockState> blockMap, BlockPos above, Block block, Set<BlockPos> scatter) {
        if (block instanceof DoublePlantBlock) {
            // The caller already verified `above` (lower half) is free, but not `above.above()`. A neighbouring
            // hand-built tree's canopy (an azalea/ice-spike leaf spread over this column) can occupy the upper cell;
            // overwriting it would punch a hole in the canopy and reserve a stray scatter position. Skip instead.
            if (blockMap.containsKey(above.above())) {
                return;
            }
            blockMap.put(above, block.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
            blockMap.put(above.above(), block.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
            scatter.add(above);
            scatter.add(above.above());
        } else {
            final BlockState ground = blockMap.get(above.below());
            if (block instanceof MushroomBlock && !ground.is(MUSHROOM_SOIL)) {
                // In daylight a mushroom only stays on ground like this; on grass it pops off once something beside it changes.
                blockMap.put(above.below(), Blocks.PODZOL.defaultBlockState());
            } else if (block == Blocks.SOUL_FIRE && !ground.is(BlockTags.SOUL_FIRE_BASE_BLOCKS)) {
                blockMap.put(above.below(), Blocks.SOUL_SOIL.defaultBlockState()); // on anything else it goes out
            } else if (block == Blocks.CACTUS) {
                for (final Direction side : Direction.Plane.HORIZONTAL) {
                    final BlockState beside = blockMap.get(above.relative(side));
                    if (beside != null && IslandClearance.isSolid(beside)) {
                        return; // a cactus can't stand against a block, such as the next step of a dune
                    }
                }
                if (ground.is(BlockTags.TERRACOTTA)) {
                    blockMap.put(above.below(), Blocks.RED_SAND.defaultBlockState()); // bare terracotta doesn't hold it
                }
            }
            blockMap.put(above, block.defaultBlockState());
            scatter.add(above);
        }
    }

    /** Hang per-column features from the island's underside: dripstone, cave vines, spore blossoms, roots. */
    private static void planUnderside(Map<BlockPos, BlockState> blockMap, List<BlockPos> bottomList,
                                      List<GroundEntry> cfg, RandomSource random) {
        if (cfg.isEmpty() || bottomList.isEmpty()) {
            return;
        }
        for (BlockPos bottom : bottomList) {
            float roll = random.nextFloat();
            for (GroundEntry g : cfg) {
                roll -= g.chance();
                if (roll < 0) {
                    if (Lookup.hasBlock(g.block())) {
                        hangUnder(blockMap, bottom, g.block(), random);
                    }
                    break;
                }
            }
        }
    }

    /** Build a single hanging feature under {@code bottom} (a column's lowest block, or a cave ceiling for the CaveCarver). */
    static void hangUnder(Map<BlockPos, BlockState> blockMap, BlockPos bottom, Id id, RandomSource random) {
        final BlockPos first = bottom.below();
        if (blockMap.containsKey(first)) {
            return;
        }
        switch (id.path()) {
            case "pointed_dripstone" -> {
                final int len = roomBelow(blockMap, bottom, 1 + random.nextInt(3)); // 1-3 tall stalactite
                for (int i = 0; i < len; i++) {
                    final DripstoneThickness th = (len == 1 || i == len - 1) ? DripstoneThickness.TIP
                            : (i == 0) ? (len >= 3 ? DripstoneThickness.BASE : DripstoneThickness.FRUSTUM)
                            : DripstoneThickness.MIDDLE;
                    blockMap.put(bottom.below(i + 1), Blocks.POINTED_DRIPSTONE.defaultBlockState()
                            .setValue(BlockStateProperties.VERTICAL_DIRECTION, Direction.DOWN)
                            .setValue(BlockStateProperties.DRIPSTONE_THICKNESS, th));
                }
            }
            case "cave_vines", "cave_vines_plant" -> hangVine(blockMap, bottom, Blocks.CAVE_VINES, Blocks.CAVE_VINES_PLANT, random);
            // The same kind of vine with other berries, of Biomes We've Gone.
            case "ironwood_glow_cherries" -> hangVine(blockMap, bottom, Lookup.block(id),
                    Lookup.block(Id.of(id.value() + "_plant")), random);
            // Glow lichen is a multiface block: set its UP face so it clings to the island's underside and glows.
            case "glow_lichen" -> blockMap.put(first, Blocks.GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.UP, true));
            default -> blockMap.put(first, Lookup.blockState(id));
        }
    }

    /** A vine of 1 to 4 blocks with lit berries: {@code tip} at the end, {@code stem} above it. */
    private static void hangVine(Map<BlockPos, BlockState> blockMap, BlockPos bottom, Block tip, Block stem, RandomSource random) {
        final int len = roomBelow(blockMap, bottom, 1 + random.nextInt(4));
        for (int i = 1; i <= len; i++) {
            blockMap.put(bottom.below(i), (i == len ? tip : stem).defaultBlockState().setValue(BlockStateProperties.BERRIES, Boolean.TRUE));
        }
    }

    /** How many of the {@code wanted} cells straight under {@code bottom} are free, so a cave's floor stays whole. */
    private static int roomBelow(Map<BlockPos, BlockState> blockMap, BlockPos bottom, int wanted) {
        int room = 0;
        while (room < wanted && !blockMap.containsKey(bottom.below(room + 1))) {
            room++;
        }
        return room;
    }

    /**
     * Remove every hanging thing and every stalagmite that has lost its hold: a sinkhole, a crater or a building's pad may
     * have taken the rock it was on, and in a cave one may have been hung from another that can't carry it. Consumes no
     * randomness, so an island where everything holds is unchanged.
     */
    static void dropLoose(Map<BlockPos, BlockState> blockMap) {
        final List<BlockPos> held = fromTheHoldOutwards(blockMap);
        held.removeIf(pos -> removeIfLoose(blockMap, pos, pointing(blockMap.get(pos))));
        // Dripstone that was cut short gets a new point.
        held.forEach(pos -> sharpen(blockMap, pos, pointing(blockMap.get(pos))));
    }

    /**
     * Where something hangs or a stalagmite stands, from the hold outwards: whoever goes through them in this order and takes
     * away what is loose also gets whatever hung from it.
     */
    static List<BlockPos> fromTheHoldOutwards(Map<BlockPos, BlockState> blocks) {
        final List<BlockPos> held = new ArrayList<>();
        blocks.forEach((pos, state) -> {
            if (needsHold(state)) {
                held.add(pos);
            }
        });
        held.sort(Comparator.comparingInt(pos -> pos.getY() * pointing(blocks.get(pos)).getStepY()));
        return held;
    }

    /** Whether this hangs from the block above it, or is a stalagmite. */
    static boolean needsHold(BlockState state) {
        return isDripstone(state, Direction.UP) || hangs(state);
    }

    private static Direction pointing(BlockState state) {
        return isDripstone(state, Direction.UP) ? Direction.UP : Direction.DOWN;
    }

    private static boolean removeIfLoose(Map<BlockPos, BlockState> blockMap, BlockPos pos, Direction pointing) {
        final BlockState state = blockMap.get(pos);
        final BlockPos holdPos = pos.relative(pointing.getOpposite());
        final BlockState hold = blockMap.getOrDefault(holdPos, Blocks.AIR.defaultBlockState());
        final boolean holds = hold.isFaceSturdy(EmptyBlockGetter.INSTANCE, holdPos, pointing)
                || isDripstone(state, pointing) && isDripstone(hold, pointing)
                || isCaveVine(state) && isCaveVine(hold);
        if (!holds) {
            blockMap.remove(pos);
        }
        return !holds;
    }

    private static void sharpen(Map<BlockPos, BlockState> blockMap, BlockPos pos, Direction pointing) {
        final BlockState state = blockMap.get(pos);
        if (isDripstone(state, pointing)
                && !isDripstone(blockMap.getOrDefault(pos.relative(pointing), Blocks.AIR.defaultBlockState()), pointing)) {
            blockMap.put(pos, state.setValue(BlockStateProperties.DRIPSTONE_THICKNESS, DripstoneThickness.TIP));
        }
    }

    private static boolean isDripstone(BlockState state, Direction pointing) {
        return state.is(Blocks.POINTED_DRIPSTONE) && state.getValue(BlockStateProperties.VERTICAL_DIRECTION) == pointing;
    }

    /** Whether what was planned is still there. The tip of a cave vine turns into a middle piece when something hangs from it. */
    static boolean isStill(BlockState planned, BlockState there) {
        return there.is(planned.getBlock()) || isCaveVine(planned) && isCaveVine(there);
    }

    /** Also the vine of another mod with berries of its own. */
    private static boolean isCaveVine(BlockState state) {
        return state.getBlock() instanceof CaveVines;
    }

    /** Whether this is something {@link #hangUnder} hangs from the block above it. */
    private static boolean hangs(BlockState state) {
        return isDripstone(state, Direction.DOWN) || isCaveVine(state) || state.is(Blocks.WEEPING_VINES)
                || state.is(Blocks.SPORE_BLOSSOM) || state.is(Blocks.HANGING_ROOTS)
                //? if >=26.1.2 {
                /*|| state.is(Blocks.PALE_HANGING_MOSS)*/
                //?}
                || state.is(Blocks.GLOW_LICHEN) && state.getValue(BlockStateProperties.UP);
    }

    /**
     * Short cascades over the edge: a spring at the lip, and falling water down the side. They only come where the water has one way to go: with
     * ground on the other sides and below it, and nothing at all below the side where it falls.
     *
     * @param ground the surface where one may come
     */
    static void placeWaterfalls(Map<BlockPos, BlockState> blockMap, List<BlockPos> ground, int count, RandomSource random) {
        final int lowest = blockMap.keySet().stream().mapToInt(BlockPos::getY).min().orElse(0);
        final Map<BlockPos, Direction> lips = new LinkedHashMap<>();
        for (final BlockPos p : ground) {
            if (blockMap.containsKey(p.above()) || !holdsWater(blockMap, p.below())) {
                continue; // something grows here, or the water would go straight down
            }
            final List<Direction> open = Direction.Plane.HORIZONTAL.stream().filter(side -> !holdsWater(blockMap, p.relative(side))).toList();
            if (open.size() == 1 && IntStream.rangeClosed(lowest, p.getY()).noneMatch(y -> blockMap.containsKey(p.relative(open.get(0)).atY(y)))) {
                lips.put(p, open.get(0));
            }
        }
        for (int n = 0; n < count && !lips.isEmpty(); n++) {
            final List<BlockPos> choice = List.copyOf(lips.keySet());
            final BlockPos lip = choice.get(random.nextInt(choice.size()));
            final BlockPos beside = lip.relative(lips.get(lip));
            blockMap.put(lip, Blocks.WATER.defaultBlockState());
            for (int down = 0; down <= WATERFALL; down++) {
                blockMap.put(beside.below(down), Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8));
            }
            lips.keySet().removeIf(other -> other.distManhattan(lip) < WATERFALLS_APART);
        }
    }

    private static boolean holdsWater(Map<BlockPos, BlockState> blockMap, BlockPos pos) {
        final BlockState state = blockMap.get(pos);
        return state != null && state.blocksMotion();
    }

    /** The waterfalls from before 0.235.1, for the islands that were growing when the mod was updated. Farther in they went through the ground. */
    static void placeWaterfallsAnywhere(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList,
                                BlockPos center, int baseRadius, int count, RandomSource random) {
        final BlockState source = Blocks.WATER.defaultBlockState();
        final BlockState falling = Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8);
        final int minEdgeSq = (int) ((baseRadius * 0.6) * (baseRadius * 0.6));
        final List<BlockPos> edges = new ArrayList<>();
        for (BlockPos p : surfaceList) {
            int dx = p.getX() - center.getX();
            int dz = p.getZ() - center.getZ();
            if (dx * dx + dz * dz >= minEdgeSq) {
                edges.add(p);
            }
        }
        final List<BlockPos> pick = edges.isEmpty() ? surfaceList : edges;
        for (int n = 0; n < count; n++) {
            final BlockPos c = pick.get(random.nextInt(pick.size()));
            int dx = c.getX() - center.getX();
            int dz = c.getZ() - center.getZ();
            int ox = 0;
            int oz = 0;
            if (Math.abs(dx) >= Math.abs(dz)) {
                ox = Integer.signum(dx);
            } else {
                oz = Integer.signum(dz);
            }
            if (ox == 0 && oz == 0) {
                ox = 1;
            }
            final int topY = c.getY();
            blockMap.put(new BlockPos(c.getX(), topY, c.getZ()), source); // spring at the lip
            for (int k = 0; k <= 6; k++) {
                blockMap.put(new BlockPos(c.getX() + ox, topY - k, c.getZ() + oz), falling); // cascade down the face
            }
        }
    }
}
