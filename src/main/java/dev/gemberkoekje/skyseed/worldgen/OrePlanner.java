package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.theme.OreDepth;
import dev.gemberkoekje.skyseed.worldgen.theme.OreEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Plants ore veins through an island's core columns: each {@link OreEntry} rolls a number
 * of veins, each grown by a short random walk from a depth-appropriate seed block, replacing core blocks in place.
 * A vein of oil or lava is a pocket: it only grows where there is rock on every side, so that it can't run out of the island.
 */
final class OrePlanner {
    private OrePlanner() {}

    /** Fraction of the core Y-range (from the bottom) that counts as "deep core" for {@code deep_core} ores. */
    private static final double DEEP_CORE_FRACTION = 0.4;
    /** Chance a vein step grows to a face neighbour (compact veins) vs. a rarer diagonal. */
    private static final float FACE_GROW_CHANCE = 0.80f;
    /** Attempts to find a valid (depth-appropriate, not-yet-ore) seed block before giving up on a vein. */
    private static final int SEED_TRIES = 16;
    /** The same for a pocket. On a small island most places have a side that is open. */
    private static final int POCKET_TRIES = 200;

    // --- Ore scales with island size (so every island — any tier, any Y-band, any theme — carries volume-appropriate
    // ore). A theme's {@code count} describes a NORMAL-tier island (~REF_CORE core blocks); a bigger island gets
    // proportionally MORE veins of the authored size. Sub-linear (EXP<1) so the biggest islands sit a touch leaner than
    // a normal one (~0.7×); never scales BELOW the authored baseline. The EXTRA veins are placed from a SEPARATE,
    // deterministic RNG so scaling never shifts the main generation stream — a normal-size island stays byte-identical,
    // and every island's downstream rolls (lava / pond / decoration / mobs) are unaffected by how much ore it gets.
    private static final double REF_CORE = 550.0;   // ~a normal-tier island's core volume — the baseline the JSON counts describe
    private static final double SCALE_EXP = 0.92;   // <1 → huge ≈ 0.7×, large ≈ 0.85× a normal island's ore density

    /** @param pockets where the oil and lava are to be noted, or nothing for an island from before those stayed inside */
    static void planOres(Map<BlockPos, BlockState> blockMap, List<OreEntry> ores, List<BlockPos> coreList,
                         int minCoreY, int maxCoreY, Optional<Set<BlockPos>> pockets, RandomSource random) {
        planOres(blockMap, ores, coreList, minCoreY, maxCoreY, deepMaxY(minCoreY, maxCoreY), pockets, random);
    }

    /** The lower 40% of the core is where the {@code deep_core} ores are. */
    private static int deepMaxY(int minCoreY, int maxCoreY) {
        return minCoreY + (int) Math.round((maxCoreY - minCoreY) * DEEP_CORE_FRACTION);
    }

    /** Which part of the blocks of an ordinary island's core is deep. */
    static double deepShare(List<BlockPos> coreList, int minCoreY, int maxCoreY) {
        final int deepMaxY = deepMaxY(minCoreY, maxCoreY);
        return coreList.stream().filter(p -> p.getY() <= deepMaxY).count() / (double) Math.max(1, coreList.size());
    }

    /**
     * The ores of an island with a shape of its own. As large a part of its core is deep as on an ordinary island ({@code
     * deepShare}). Going by height, there would hardly be deep ores in one whose lowest blocks are the tips of a few points.
     */
    static void planOres(Map<BlockPos, BlockState> blockMap, List<OreEntry> ores, List<BlockPos> coreList, double deepShare,
                         Optional<Set<BlockPos>> pockets, RandomSource random) {
        final int[] heights = coreList.stream().mapToInt(BlockPos::getY).sorted().toArray();
        final int deepMaxY = heights[(int) Math.min(heights.length - 1, Math.round(heights.length * deepShare))];
        planOres(blockMap, ores, coreList, heights[0], heights[heights.length - 1], deepMaxY, pockets, random);
    }

    private static void planOres(Map<BlockPos, BlockState> blockMap, List<OreEntry> ores, List<BlockPos> coreList,
                                 int minCoreY, int maxCoreY, int deepMaxY, Optional<Set<BlockPos>> pockets, RandomSource random) {
        final Set<Long> coreSet = new HashSet<>(coreList.size() * 2);
        for (BlockPos p : coreList) {
            coreSet.add(p.asLong());
        }
        final double volScale = volumeScale(coreList.size());
        // A side RNG for the size-scaled extra veins — deterministic per island (its core span), never touches `random`.
        final RandomSource extra = RandomSource.create(coreList.size() * 2654435761L + minCoreY * 31L + maxCoreY);

        for (OreEntry ore : ores) {
            if (!Lookup.hasBlock(ore.block())) {
                MissingContent.say("ore block", ore.block(), "skipping");
                continue;
            }
            if (random.nextFloat() >= ore.chance()) {
                continue;
            }
            final BlockState state = Lookup.blockState(ore.block());
            final boolean pocket = pockets.isPresent() && !state.getFluidState().isEmpty();
            final Predicate<BlockPos> fits = pocket ? pos -> isShut(blockMap, pos, state) : pos -> true;
            final Consumer<BlockPos> note = pocket ? pockets.get()::add : pos -> {};
            // The baseline veins on the MAIN stream (byte-identical to a no-scaling island)…
            final int baseVeins = ore.count().sample(random);
            for (int v = 0; v < baseVeins; v++) {
                final BlockPos seed = pickSeed(coreList, coreSet, ore.depth(), deepMaxY, pocket ? POCKET_TRIES : SEED_TRIES, fits, random);
                if (seed != null) {
                    growVein(blockMap, seed, state, ore.veinSize().sample(random), coreSet, fits, note, random);
                }
            }
            // …then the size-appropriate EXTRA veins on the side RNG. NB: their placed cells are still removed from the
            // shared `coreSet`, so a LATER ore's main-stream pickSeed sees a more-depleted set and can retry more — i.e.
            // ore VOLUME does couple back into the main `random` stream via coreSet (only on islands above REF_CORE,
            // where extraVeins>0; deterministic, so output is stable and each tier's golden master captures it). Fully
            // decoupling it (a separate exclusion set for the extras) is a tracked follow-up: it shifts downstream
            // generation on large/huge tiers and would need a golden-master recapture.
            final int extraVeins = (int) Math.round(baseVeins * volScale) - baseVeins;
            for (int v = 0; v < extraVeins; v++) {
                final BlockPos seed = pickSeed(coreList, coreSet, ore.depth(), deepMaxY, pocket ? POCKET_TRIES : SEED_TRIES, fits, extra);
                if (seed != null) {
                    growVein(blockMap, seed, state, ore.veinSize().sample(extra), coreSet, fits, note, extra);
                }
            }
        }
    }

    /** How many times the veins of an ore's {@code count} an island gets that has {@code core} core blocks. */
    static double volumeScale(double core) {
        return Math.pow(Math.max(1.0, core / REF_CORE), SCALE_EXP);
    }

    /**
     * Closes what something opened after it was made, such as a cave, a crater, a shaft or the ground of a building: what would run out is rock
     * again. A pocket has to be closed on all sides, and a pool of anything but water on all sides but the top.
     */
    static void shutIn(Map<BlockPos, BlockState> blockMap, Set<BlockPos> pockets, BlockState rock) {
        final List<BlockPos> open = new ArrayList<>();
        blockMap.forEach((pos, state) -> {
            final boolean pocket = pockets.contains(pos);
            if (!state.getFluidState().isEmpty() && (pocket || !state.getFluidState().is(FluidTags.WATER))
                    && !(isShut(blockMap, pos, state) || !pocket && staysIn(blockMap, pos, state))) {
                open.add(pos);
            }
        });
        open.forEach(pos -> blockMap.put(pos, rock));
    }

    /** Whether {@code liquid} has nowhere to go from {@code pos}, with a block on top of it too. */
    private static boolean isShut(Map<BlockPos, BlockState> blockMap, BlockPos pos, BlockState liquid) {
        return isStopped(blockMap, pos, Direction.UP, liquid) && staysIn(blockMap, pos, liquid);
    }

    /** Whether {@code liquid} stays where it is at {@code pos}. It may be open at the top, like a pool. */
    private static boolean staysIn(Map<BlockPos, BlockState> blockMap, BlockPos pos, BlockState liquid) {
        return Arrays.stream(Direction.values()).allMatch(side -> side == Direction.UP || isStopped(blockMap, pos, side, liquid));
    }

    /** Whether a block on this side stops {@code liquid}, or there is more of the same. */
    private static boolean isStopped(Map<BlockPos, BlockState> blockMap, BlockPos pos, Direction side, BlockState liquid) {
        final BlockState beside = blockMap.get(pos.relative(side));
        return beside != null && (beside.getFluidState().isEmpty() ? beside.blocksMotion() : beside.is(liquid.getBlock()));
    }

    private static BlockPos pickSeed(List<BlockPos> coreList, Set<Long> coreSet, OreDepth depth,
                                     int deepMaxY, int most, Predicate<BlockPos> fits, RandomSource random) {
        for (int tries = 0; tries < most; tries++) {
            final BlockPos c = coreList.get(random.nextInt(coreList.size()));
            if (!coreSet.contains(c.asLong())) {
                continue;
            }
            if (depth == OreDepth.DEEP_CORE && c.getY() > deepMaxY || !fits.test(c)) {
                continue;
            }
            return c;
        }
        return null;
    }

    private static void growVein(Map<BlockPos, BlockState> blockMap, BlockPos seed, BlockState ore, int size,
                                 Set<Long> coreSet, Predicate<BlockPos> fits, Consumer<BlockPos> note, RandomSource random) {
        final List<BlockPos> placed = new ArrayList<>();
        blockMap.put(seed, ore);
        note.accept(seed);
        coreSet.remove(seed.asLong());
        placed.add(seed);

        int attempts = 0;
        while (placed.size() < size && attempts < size * 10) {
            attempts++;
            final BlockPos from = placed.get(random.nextInt(placed.size()));
            // Favour growing to a face neighbour (compact, vanilla-looking veins); allow diagonals, but rarely.
            final BlockPos nb;
            if (random.nextFloat() < FACE_GROW_CHANCE) {
                nb = from.relative(Direction.values()[random.nextInt(Direction.values().length)]);
            } else {
                int dx, dy, dz; // a real diagonal step: at least two axes off
                do {
                    dx = random.nextInt(3) - 1;
                    dy = random.nextInt(3) - 1;
                    dz = random.nextInt(3) - 1;
                } while (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) < 2);
                nb = from.offset(dx, dy, dz);
            }
            final long key = nb.asLong();
            if (coreSet.contains(key) && fits.test(nb)) {
                blockMap.put(nb, ore);
                note.accept(nb);
                coreSet.remove(key);
                placed.add(nb);
            }
        }
    }
}
