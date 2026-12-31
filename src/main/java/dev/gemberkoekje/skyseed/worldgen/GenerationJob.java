package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.SkyseedCommonConfig;
import dev.gemberkoekje.skyseed.compat.BlockEntities;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.compat.SleepingBags;
import dev.gemberkoekje.skyseed.growing.GrownIslands;
import dev.gemberkoekje.skyseed.growing.GrowthLook;
import dev.gemberkoekje.skyseed.growing.GrowthNews;
import dev.gemberkoekje.skyseed.growing.GrowthStage;
import dev.gemberkoekje.skyseed.network.IslandGrowingPayload;
import dev.gemberkoekje.skyseed.worldgen.find.FindGuests;
import dev.gemberkoekje.skyseed.worldgen.find.FindSigns;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import dev.gemberkoekje.skyseed.worldgen.structure.PathSurfacer;
import dev.gemberkoekje.skyseed.worldgen.structure.Traps;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
//? if >=26.1.2 {
/*import static net.minecraft.world.entity.EntitySpawnReason.SPAWNER;*/
//?} else {
import static net.minecraft.world.entity.MobSpawnType.SPAWNER;
//?}
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;*/
//?} else {
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
//?}
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Drains an {@link IslandPlan} into the world a bounded number of blocks per tick, so an island never
 * places thousands of blocks in a single tick (README → Generation algorithm). The gradual fill doubles as a "grows in"
 * animation. Trees (configured features) are heavier than a setBlock, so they go a couple per tick
 * once the solid blocks have landed; mobs are spawned last, once the whole island exists.
 */
public final class GenerationJob {
    /** In how many ticks the ground of an island grows at the normal growing speed ({@link SkyseedCommonConfig#growingSpeed}). */
    private static final int GROUND_TICKS = 40;
    /** The most it places in a tick at that speed, so the ground of the very largest islands takes longer. */
    private static final int MOST_BLOCKS_PER_TICK = 512;
    private static final int TREES_PER_TICK = 2;
    // Box (around a jigsaw origin) the connection-relink pass scans — generous enough for our biggest templates.
    private static final int LINK_RADIUS = 16;
    private static final int LINK_DOWN = 2;
    private static final int LINK_UP = 28;
    // forceOneTree's last-resort planting clearing (see #65): a small pad — paved with the island's own surface soil —
    // under a tall air column, big enough for a multi-block NBT tree (BWG willow/cypress) that couldn't fit against the
    // packed island. Radius 2 = a 5x5 pad.
    private static final int FORCE_TREE_PAD_RADIUS = 2;
    private static final int FORCE_TREE_CLEAR_HEIGHT = 24;
    /** How far from its planned place a mob may be put to have room to stand: at first, and if it doesn't fit there. */
    private static final int STAND_SEARCH_NEAR = 2;
    private static final int STAND_SEARCH_FAR = 6;
    /** How far from its trunk a tree can catch snow. */
    private static final int CANOPY_RADIUS = 6;
    /** How many errors of one island are logged; a mod that throws on every block would otherwise flood the log. */
    private static final int MAX_LOGGED_ERRORS = 5;

    /**
     * Ref-count of how many concurrently-growing jobs currently force-load each chunk, per dimension. A chunk is only
     * really un-forced when the LAST job over it finishes, so two islands whose bounding boxes share a chunk column
     * (a cluster / twin / flush case) don't have the first-to-finish job un-force a chunk the other is still draining —
     * which would silently drop that job's later structure/mob/snow content (worst for a twin grown in a player-less
     * dimension, where no other ticket masks the gap). Server-thread-only (island ticks run on the server thread).
     */
    private static final Map<ResourceKey<Level>, Map<Long, Integer>> FORCED_REFS = new HashMap<>();
    /** The chunks in {@link #FORCED_REFS} that we force-loaded ourselves. One that already was (an admin's
     *  {@code /forceload}) is not in here, and stays loaded when the island is done. */
    private static final Map<ResourceKey<Level>, Set<Long>> OWN_FORCED = new HashMap<>();

    private final ServerLevel level;
    private final IslandPlan plan;
    /** The plan's blocks, in the order they are placed (see {@link #waterLast}). */
    private final List<IslandPlan.BlockPlacement> ground;
    /** Crash-resume descriptor (5.2): the re-plan inputs + progress to persist; null for gametests (and twins keep it). */
    private final PendingIsland descriptor;
    private SkyseedWorldData worldData;   // lazily fetched (the overworld's) when a descriptor is present
    private int blockIndex = 0;
    private int treeIndex = 0;
    private int treesPlaced = 0;
    /** The trees this job may still place. At a low growing speed it takes several ticks to earn one. */
    private double treeBudget = 0;
    private int scatterIndex = 0;
    /** Finalization sub-step (0 = structures, 1 = mobs/animals/hives/crops/fluids, 2 = snow + done), spread across ticks. */
    private int finalizeStep = 0;
    /** Whether this job has force-loaded its region (released again on completion). */
    private boolean chunksForced = false;
    /** The last stage that players nearby were told of, or null. */
    private GrowthStage told;
    /** How many errors this island has run into so far (see {@link #reportError}). */
    private int errors = 0;
    /** Where the structures go, and which blocks the island has planned. Worked out when first needed. */
    private Footprint footprint;
    private LongSet plannedBlocks;
    /** Where trees were planted: not always where they were planned (see {@link BuildingSites#clearOfBuildings}). */
    private final List<BlockPos> planted = new ArrayList<>();
    /** Planned blocks that were left out, because something else stood there already. */
    private final LongSet spared = new LongOpenHashSet();
    /** The planned structures, one for each of the plan's jigsaws, put together but not placed (see {@link #buildings}). */
    private List<Jigsaw.Assembly> buildings = List.of();
    private Optional<BuildingSites> sites = Optional.empty();

    /** A one-off grow with no crash-resume tracking (gametests, and any caller that doesn't need resume). */
    public GenerationJob(ServerLevel level, IslandPlan plan) {
        this(level, plan, null);
    }

    /** A grow whose progress is persisted to {@link SkyseedWorldData} so a hard crash can resume it (5.2). */
    public GenerationJob(ServerLevel level, IslandPlan plan, PendingIsland descriptor) {
        this.level = level;
        this.plan = plan;
        this.ground = waterLast(plan.blocks());
        this.descriptor = descriptor;
    }

    /**
     * The blocks from the bottom up as they were, but in every layer the water and lava come last. They start to flow a few
     * ticks after they are placed, so by then the ground around them has to be there.
     */
    private static List<IslandPlan.BlockPlacement> waterLast(List<IslandPlan.BlockPlacement> blocks) {
        final List<IslandPlan.BlockPlacement> out = new ArrayList<>(blocks.size());
        final List<IslandPlan.BlockPlacement> wet = new ArrayList<>();
        int y = Integer.MIN_VALUE;
        for (final IslandPlan.BlockPlacement bp : blocks) {
            if (bp.pos().getY() != y) {
                out.addAll(wet);
                wet.clear();
                y = bp.pos().getY();
            }
            final boolean flows = bp.state() != null && !bp.state().getFluidState().isEmpty(); // a broken block is skipped later on
            (flows ? wet : out).add(bp);
        }
        out.addAll(wet);
        return out;
    }

    /** Rebuild a job for a re-planned island, fast-forwarded to the progress the last world-save captured (CrashRecovery). */
    public static GenerationJob resume(ServerLevel level, IslandPlan plan, PendingIsland saved) {
        final GenerationJob job = new GenerationJob(level, plan, saved);
        job.blockIndex = saved.blockIndex();
        job.treeIndex = saved.treeIndex();
        job.treesPlaced = saved.treesPlaced();
        job.scatterIndex = saved.scatterIndex();
        job.finalizeStep = saved.finalizeStep();
        if (saved.finds().size() != plan.finds().size()) {
            job.blockIndex = 0; // a find is gone, so the blocks count differently: look at all of them again
            job.scatterIndex = 0;
        }
        return job;
    }

    /**
     * Advance one tick. @return true once the whole island has been placed. Wraps {@link #tickInternal()} to keep the
     * crash-resume descriptor in sync every tick: the persisted progress and the placed blocks are BOTH captured at the
     * next world-save, so they stay a consistent snapshot — a hard crash resumes from matching (progress, chunk) state
     * with no lost or doubled content. The descriptor is removed once the island completes.
     *
     * <p>Never throws for a broken block, feature or structure: an error escaping from here would take the server down,
     * and the descriptor would bring it back at every restart. Whatever threw is skipped and the island grows on.
     */
    public boolean tick() {
        final long before = progress();
        boolean done;
        try {
            done = tickInternal();
        } catch (Exception | LinkageError | StackOverflowError e) {
            reportError("placing its blocks", e);
            // The indices move on before each placement, so the next tick continues after the one that threw. If nothing
            // moved, the next tick would only hit the same error: stop here and let the island be.
            done = progress() == before;
            if (done && chunksForced) {
                setRegionForced(false);
            }
        }
        if (done) {
            tell(GrowthStage.DONE);
            if (descriptor != null) {
                GrownIslands.seen(level, Id.of(descriptor.themeId()), descriptor.center());
            }
        }
        if (descriptor != null) {
            final SkyseedWorldData data = worldData();
            if (done) {
                data.removePendingIsland(descriptor.key());
            } else {
                data.putPendingIsland(descriptor.withProgress(blockIndex, treeIndex, treesPlaced, scatterIndex, finalizeStep));
            }
        }
        return done;
    }

    /** How far this island has grown. Only ever goes up, by at least one for every placement or step that is tried. */
    private long progress() {
        return (long) blockIndex + treeIndex + scatterIndex + finalizeStep;
    }

    /** Run one finishing step; if it throws, log it and carry on with the next step. */
    private void attempt(String step, Runnable action) {
        try {
            action.run();
        } catch (Exception | LinkageError | StackOverflowError e) {
            reportError(step, e);
        }
    }

    private void reportError(String step, Throwable e) {
        errors++;
        if (errors > MAX_LOGGED_ERRORS) {
            return;
        }
        final Object where = descriptor != null ? descriptor.themeId() + " at " + descriptor.center().toShortString()
                : plan.blocks().isEmpty() ? "?" : plan.blocks().get(0).pos().toShortString();
        Skyseed.LOGGER.error("[skyseed] error while growing an island ({} in {}), {} — skipping that part{}", where,
                Lookup.dimensionId(level.dimension()), step,
                errors == MAX_LOGGED_ERRORS ? "; further errors on this island are not logged" : "", e);
    }

    private Footprint footprint() {
        if (footprint == null) {
            footprint = Footprint.of(level, plan);
        }
        return footprint;
    }

    /** Whether this island has something planned here, so no other island may take the spot. */
    boolean willBuildAt(ServerLevel where, int x, int y, int z) {
        return where == level && (plannedBlocks().contains(BlockPos.asLong(x, y, z)) || footprint().needs(x, y, z));
    }

    private LongSet plannedBlocks() {
        if (plannedBlocks == null) {
            plannedBlocks = new LongOpenHashSet(plan.blocks().size());
            for (final IslandPlan.BlockPlacement bp : plan.blocks()) {
                plannedBlocks.add(bp.pos().asLong());
            }
        }
        return plannedBlocks;
    }

    /** Whether this island may change the block here: nothing solid is there, or the island put it there itself. */
    private boolean isFreeOrOwn(BlockPos pos) {
        return !IslandClearance.isSolid(level.getBlockState(pos))
                || plannedBlocks().contains(pos.asLong()) && !spared.contains(pos.asLong());
    }

    /** @return the overworld-scoped SavedData holding this job's pending-island + forced-chunk records (5.2 / 5.3). */
    private SkyseedWorldData worldData() {
        if (worldData == null) {
            worldData = SkyseedWorldData.get(level.getServer());
        }
        return worldData;
    }

    private boolean tickInternal() {
        if (blockIndex < ground.size()) {
            tell(GrowthStage.GROUND);
        }
        if (!chunksForced) {
            // Keep the island's chunks loaded for the whole (multi-tick) grow. Critical for a twin grown in a
            // player-less dimension, where nothing else tickets the region: a chunk written on an early tick could
            // otherwise unload before a later pass (structures/mobs/snow) reads it, silently dropping content there.
            setRegionForced(true);
            chunksForced = true;
        }
        final int blockCount = ground.size();
        final double speed = SkyseedCommonConfig.growingSpeed();
        int budget = groundPerTick(blockCount, speed);
        while (budget-- > 0 && blockIndex < blockCount) {
            IslandPlan.BlockPlacement bp = ground.get(blockIndex++);
            if (plan.scatterPositions().contains(bp.pos())) {
                continue; // ground cover — deferred until after the trees so it can't block them
            }
            // An island may touch what is there (see IslandPlacement), but it grows around that and never replaces it.
            final BlockState there = level.getBlockState(bp.pos());
            if (IslandClearance.isSolid(there) && there != bp.state()) {
                spared.add(bp.pos().asLong());
                continue;
            }
            // UPDATE_CLIENTS only: show the block without neighbour/physics cascades.
            level.setBlock(bp.pos(), bp.state(), Block.UPDATE_CLIENTS);
        }
        if (blockIndex < blockCount) {
            return false;
        }
        if (tell(GrowthStage.WAITING)) {
            return false; // one tick of rest: what comes next can keep the server busy, and players should see all of the ground first
        }

        final int treeCount = plan.trees().size();
        if (treeIndex < treeCount) {
            final ChunkGenerator generator = level.getChunkSource().getGenerator();
            treeBudget += TREES_PER_TICK * speed;
            while (treeBudget >= 1 && treeIndex < treeCount) {
                treeBudget--;
                final Optional<IslandPlan.TreeSite> ts = sites().clearOfBuildings(plan.trees().get(treeIndex++));
                if (ts.isPresent() && placeFeatureSafely(generator, ts.get())) {
                    treesPlaced++;
                    planted.add(ts.get().pos());
                }
            }
            if (treeIndex < treeCount) {
                return false;
            }
            // Guarantee at least one tree: a vanilla tree feature returns false if its spot is blocked (a snow layer,
            // a sandy surface, the rim), so an island that asked for trees could come up bare. If every site failed,
            // force one onto a cleared grass+air spot.
            if (treesPlaced == 0) {
                forceOneTree(generator);
            }
        }

        // Ground cover, placed now (after the trees) onto the bare terrain, skipping any spot a tree has taken — so
        // ground cover never makes a tree fail. Same list, re-scanned for the deferred scatter positions.
        if (scatterIndex < blockCount) {
            int scatterBudget = Math.max(1, (int) (MOST_BLOCKS_PER_TICK * speed));
            while (scatterBudget > 0 && scatterIndex < blockCount) {
                IslandPlan.BlockPlacement bp = ground.get(scatterIndex++);
                if (!plan.scatterPositions().contains(bp.pos())) {
                    continue; // terrain, already placed; passing over it costs next to nothing, so it doesn't count
                }
                scatterBudget--;
                // Not where it can't stay, such as a cactus right against a building's raised ground: it would pop off.
                if (level.getBlockState(bp.pos()).isAir() && bp.state().canSurvive(level, bp.pos())) {
                    level.setBlock(bp.pos(), bp.state(), Block.UPDATE_CLIENTS);
                }
            }
            if (scatterIndex < blockCount) {
                return false;
            }
        }

        // Finalize over several ticks instead of one: a big structure island would otherwise run jigsaw assembly +
        // connection-linking + villagers, then mobs/animals/hives/fluids, then a full-island snow scan all in the SAME
        // server tick — a multi-hundred-ms spike. One step per tick keeps each finalize tick bounded.
        switch (finalizeStep) {
            case 0 -> {
                attempt("placing its structures", this::placeStructures);
                attempt("finishing its finds", this::finishFinds);
                attempt("tidying its plants", this::dropLoosePlants);
                finalizeStep++;
                return false;
            }
            case 1 -> {
                tell(GrowthStage.DONE); // by now players see the building
                attempt("spawning its mobs", this::spawnMobs);
                attempt("spawning its animals", this::spawnEnclosureAnimals);
                attempt("bringing who belongs to its finds", () -> plan.finds().forEach(find -> FindGuests.arrive(level, find)));
                attempt("filling its bee nests", this::populateHives);
                attempt("growing its crops", this::growCrops);
                attempt("starting its water", this::kickFluids);
                finalizeStep++;
                return false;
            }
            default -> {
                if (plan.snow() > 0.0f) {
                    // final step: snow-cap the whole island — ground, roofs and tree tops
                    attempt("covering it in snow", this::snowIsland);
                }
                setRegionForced(false); // island complete — release the chunk-load tickets taken on the first tick
                return true;
            }
        }
    }

    /**
     * How many blocks of the ground are placed in a tick: an island takes about two seconds at speed 1, so that one can see it
     * grow, and a huge one up to five. The speed the player has set makes that shorter or longer.
     */
    public static int groundPerTick(int blocks, double speed) {
        return Math.max(1, (int) Math.ceil(Math.min(MOST_BLOCKS_PER_TICK, blocks / (double) GROUND_TICKS) * speed));
    }

    /** Tell the players nearby about a stage they don't know of yet. Says whether there was somebody to tell. */
    private boolean tell(GrowthStage next) {
        if (descriptor == null || told == next || plan.blocks().isEmpty()) {
            return false;
        }
        told = next;
        final BlockPos center = descriptor.center();
        final List<BoundingBox> built = next == GrowthStage.DONE
                ? buildings.stream().flatMap(b -> b.pieces().stream()).map(PoolElementStructurePiece::getBoundingBox).toList() : List.of();
        final BoundingBox where = BoundingBox.encapsulatingBoxes(built)
                .or(() -> BoundingBox.encapsulatingPositions(ground.stream().map(IslandPlan.BlockPlacement::pos).toList())).orElseThrow();
        GrowthNews.tell(level, new IslandGrowingPayload(center, new BlockPos(where.minX(), where.minY(), where.minZ()),
                new BlockPos(where.maxX(), where.maxY(), where.maxZ()), GrowthLook.of(Id.of(descriptor.themeId())), next));
        return true;
    }

    /**
     * Force-load (or release) every chunk column spanning the island's blocks plus any structure reach, so the whole
     * multi-tick job sees a stable, fully-loaded region (see {@link #tick()}'s first-tick call). Forced on the first
     * tick, released on completion. Ref-counted through {@link #acquireChunk}/{@link #releaseChunk} so a chunk shared
     * with another concurrently-growing island stays forced until <em>both</em> jobs finish. A hard crash mid-grow
     * still leaves them forced (recoverable with {@code /forceload remove}) — persistent reconciliation is tracked
     * separately (engineering-debt 5.3). A no-op for a plan with no blocks.
     */
    private void setRegionForced(boolean add) {
        if (plan.blocks().isEmpty()) {
            return;
        }
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (IslandPlan.BlockPlacement bp : plan.blocks()) {
            final BlockPos p = bp.pos();
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
        }
        for (IslandPlan.JigsawSite js : plan.jigsaws()) {
            minX = Math.min(minX, js.origin().getX() - js.reach());
            maxX = Math.max(maxX, js.origin().getX() + js.reach());
            minZ = Math.min(minZ, js.origin().getZ() - js.reach());
            maxZ = Math.max(maxZ, js.origin().getZ() + js.reach());
        }
        // Persist the forced region for real islands (descriptor-backed) so a hard crash can un-force stale chunks on
        // restart (5.3). Recorded/removed at the ref-count 0<->1 transitions inside acquire/releaseChunk, so the stored
        // set is the UNION of currently-forced chunks — a chunk shared by two islands isn't dropped when the first ends.
        final SkyseedWorldData data = descriptor != null ? worldData() : null;
        final String dimId = data != null ? Lookup.dimensionId(level.dimension()) : null;
        int touched = 0;
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                if (add) {
                    acquireChunk(level, cx, cz, data, dimId);
                } else {
                    releaseChunk(level, cx, cz, data, dimId);
                }
                touched++;
            }
        }
        // Observability (engineering-debt #67): one line per island per phase so a force-load acquire/release can be
        // followed without per-chunk spam; a lingering "acquired" with no matching "released" flags a leaked region.
        Skyseed.LOGGER.debug("[skyseed] {} force-load on {} chunk(s) for a growing island in {}",
                add ? "acquired" : "released", touched, Lookup.dimensionId(level.dimension()));
    }

    /** Pack chunk coords into a long map key. Not vanilla's {@code ChunkPos.asLong} (whose name differs across versions)
     *  — this is only ever a private key, so any stable packing works. */
    private static long chunkKey(int cx, int cz) {
        return (((long) cx) << 32) | (cz & 0xFFFFFFFFL);
    }

    /** Force-load chunk {@code (cx,cz)}, ref-counted: only the first holder calls {@code setChunkForced} (and persists). */
    private static void acquireChunk(ServerLevel level, int cx, int cz, SkyseedWorldData data, String dimId) {
        final Map<Long, Integer> counts = FORCED_REFS.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        final long key = chunkKey(cx, cz);
        // setChunkForced returns false if the chunk was force-loaded already: then it is not ours to release or record.
        if (counts.merge(key, 1, Integer::sum) == 1 && level.setChunkForced(cx, cz, true)) {
            OWN_FORCED.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(key);
            if (data != null) {
                data.addForcedChunk(dimId, cx, cz);
            }
        }
    }

    /** Release one force-load ref on {@code (cx,cz)}; un-forced (and un-persisted) only when the last holder releases. */
    private static void releaseChunk(ServerLevel level, int cx, int cz, SkyseedWorldData data, String dimId) {
        final Map<Long, Integer> counts = FORCED_REFS.get(level.dimension());
        if (counts == null) {
            return;
        }
        final long key = chunkKey(cx, cz);
        final Integer c = counts.get(key);
        if (c == null) {
            return;
        }
        if (c <= 1) {
            counts.remove(key);
            final Set<Long> own = OWN_FORCED.get(level.dimension());
            if (own == null || !own.remove(key)) {
                return; // somebody else force-loaded it first — leave it as we found it
            }
            level.setChunkForced(cx, cz, false);
            if (data != null) {
                data.removeForcedChunk(dimId, cx, cz);
            }
        } else {
            counts.put(key, c - 1);
        }
    }

    /** Drop all in-memory force-load refs on server stop, so counts never carry into a later world in the same JVM. */
    static void forgetForcedRegions() {
        FORCED_REFS.clear();
        OWN_FORCED.clear();
    }

    /**
     * Last resort so a tree-bearing island is never bare: grade a real planting clearing at each candidate site and
     * place its feature there, stopping at the first success. The old single-block clear (one grass + one air) was too
     * cramped for the big multi-block NBT trees BWG uses — a wet-wood island (cypress / willow / white-mangrove) whose
     * every normal site was blocked by the packed rim came up with zero trees (#65). Now each site gets a small dirt pad
     * under a tall air column, which those features can actually grow into. Only ever runs when every normal placement
     * already failed ({@code treesPlaced == 0}), so a healthy island is untouched.
     */
    private void forceOneTree(ChunkGenerator generator) {
        for (IslandPlan.TreeSite planned : plan.trees()) {
            final Optional<IslandPlan.TreeSite> ts = sites().clearOfBuildings(planned);
            if (ts.isEmpty()) {
                continue; // no room beside the buildings
            }
            clearPlantingSpot(ts.get().pos());
            if (placeFeatureSafely(generator, ts.get())) {
                treesPlaced++;
                planted.add(ts.get().pos());
                return;
            }
        }
    }

    /**
     * Place a (possibly third-party) configured feature defensively. Vanilla features return {@code false} for a bad
     * spot, but a modded feature can <em>throw</em> — and these {@code place()} calls run inside the tick loop, so an
     * uncaught exception would abort the whole in-progress island. Catch and skip instead, so one misbehaving feature
     * (e.g. a Nether-delight cane over an unexpected surface) can't break generation. Hardens every modded tree/plant
     * feature a theme references.
     */
    private boolean placeFeatureSafely(ChunkGenerator generator, IslandPlan.TreeSite ts) {
        try {
            return ts.feature().place(level, generator, plan.random(), ts.pos());
        } catch (Exception | LinkageError e) {
            Skyseed.LOGGER.warn("[skyseed] feature threw while placing at {} — skipping (modded-feature guard)", ts.pos(), e);
            return false;
        }
    }

    /**
     * Grade a small planting pad under a tall air column at {@code base} (the tree's root cell), so a large tree/plant
     * feature has the vertical + lateral room it needs. The pad is paved with the island's OWN surface block — grass on
     * an overworld island, soul sand / nylium on a Nether one, end stone on an End one — read from the root cell rather
     * than hardcoded overworld dirt+grass. Forcing dirt/grass littered overworld soil onto Nether/End islands AND left
     * modded plants that need their native soil unplantable — My Nether's Delight powdery cane rejects grass, so the pad
     * came up bare (SIGNOFFPLAN B1). Air is only ever cleared <em>above</em> the pad ({@link #FORCE_TREE_CLEAR_HEIGHT}
     * tall), so it can never punch a hole through the island body below. What isn't the island's own stays: every tree may
     * have failed because somebody's base hangs right over the island.
     */
    private void clearPlantingSpot(BlockPos base) {
        BlockState soil = level.getBlockState(base.below());
        if (soil.isAir() || !soil.getFluidState().isEmpty()) {
            soil = Blocks.DIRT.defaultBlockState(); // root cell sits over void/water — fall back to plantable dirt
        }
        for (int dx = -FORCE_TREE_PAD_RADIUS; dx <= FORCE_TREE_PAD_RADIUS; dx++) {
            for (int dz = -FORCE_TREE_PAD_RADIUS; dz <= FORCE_TREE_PAD_RADIUS; dz++) {
                for (int dy = -1; dy < FORCE_TREE_CLEAR_HEIGHT; dy++) {
                    final BlockPos p = base.offset(dx, dy, dz);
                    if (isFreeOrOwn(p)) {
                        level.setBlock(p, dy < 0 ? soil : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }


    /**
     * Nudge planned water sources (a Ladder Island waterfall) into flowing. The block fill places everything with
     * {@code UPDATE_CLIENTS} only, so a source would otherwise sit inert until something disturbs it — scheduling a
     * fluid tick lets physics carry it down the open shaft.
     */
    private void kickFluids() {
        for (final BlockPos pos : plan.fluidTicks()) {
            level.scheduleTick(pos, Fluids.WATER, 1);
        }
    }

    /** Spawn an Animal Island's guaranteed pack inside its enclosure — babies aged down, sheep dyed, fish submerged. */
    private void spawnEnclosureAnimals() {
        for (IslandPlan.AnimalSpawn as : plan.animals()) {
            if (as.inWater()) {
                final BlockPos wet = submergedSpot(level, as.pos());
                if (wet == null) {
                    continue; // no tank water near this spot — skip rather than beach the animal
                }
                final Entity e = Entities.create(as.type(), level);
                if (e instanceof Mob mob) {
                    Entities.place(mob, wet.getX() + 0.5, wet.getY() + 0.5, wet.getZ() + 0.5,
                            plan.random().nextFloat() * 360.0F, 0.0F);
                    applyTraits(mob, as.baby());
                    EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(wet), SPAWNER, null);
                    level.addFreshEntity(mob);
                }
                continue;
            }
            final Entity e = as.type().spawn(level, freeStandSpot(level, as.type(), as.pos()), SPAWNER);
            if (e != null) {
                applyTraits(e, as.baby());
            }
        }
    }

    /**
     * Finds a submerged spot at or below {@code from} for an aquatic mob. The rolled position assumes the tank water
     * sits a block above the pad (a raised surface pond), but a <em>sunk</em> tank — e.g. the flush Ocean Monument,
     * whose water now sits at island level rather than in a raised pool — puts the water lower, so the nominal spot is
     * air and the mob would beach. We walk down to the first water block and one block into it (so the mob spawns
     * inside the water, not bobbing at the surface). Returns {@code null} if there's no water within reach.
     */
    public static BlockPos submergedSpot(ServerLevel level, BlockPos from) {
        for (int dy = 0; dy <= 14; dy++) {
            final BlockPos p = from.below(dy);
            if (!level.getFluidState(p).isEmpty()) {
                final BlockPos deeper = p.below();
                return level.getFluidState(deeper).isEmpty() ? p : deeper;
            }
        }
        return null;
    }

    /**
     * The position a land mob should spawn at (its feet), given the floor block {@code base} it was planned on.
     * If that column is blocked by a kit block (a cauldron, hay, composter), search outward for a clear column
     * so the mob doesn't spawn inside furniture — e.g. a Witch Hut witch cooking herself in her own cauldron.
     * A mob wider than a block (a horse, a spider) also needs its head clear of the walls beside that column, or it
     * suffocates, and one taller than two blocks needs that extra height. If there is no such spot within two blocks, it
     * goes to the nearest one a little further on where it fits entirely. That is no luxury for the Pyromancer Tower's boss,
     * which is 2.1 blocks tall: under a ceiling of two blocks it walked into the wall and broke its way out.
     */
    public static BlockPos freeStandSpot(ServerLevel level, EntityType<?> type, BlockPos base) {
        BlockPos narrow = null;
        for (int r = 0; r <= STAND_SEARCH_FAR; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue; // looked at in an earlier round
                    }
                    final BlockPos p = base.offset(dx, 0, dz);
                    if (!standClear(level, p)) {
                        continue;
                    }
                    if (headClear(level, type, p.above()) && ceilingClear(level, type, p.above())
                            && (r <= STAND_SEARCH_NEAR || bodyClear(level, type, p.above()))) {
                        return p.above();
                    }
                    if (narrow == null && r <= STAND_SEARCH_NEAR) {
                        narrow = p.above();
                    }
                }
            }
        }
        return narrow != null ? narrow : base.above();
    }

    /** True if a {@code type} that is taller than two blocks has nothing in the way above those two either. */
    private static boolean ceilingClear(ServerLevel level, EntityType<?> type, BlockPos feet) {
        for (int dy = 2; dy < type.getHeight(); dy++) {
            final BlockPos p = feet.above(dy);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** True if no part of a {@code type} standing at {@code feet} would be inside a block. */
    private static boolean bodyClear(ServerLevel level, EntityType<?> type, BlockPos feet) {
        return level.noCollision(type.getSpawnAABB(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5));
    }

    /** True if {@code base} is solid footing with two non-colliding blocks above it (room for a standing mob). */
    private static boolean standClear(ServerLevel level, BlockPos base) {
        final BlockPos foot = base.above();
        final BlockPos head = base.above(2);
        return !level.getBlockState(base).getCollisionShape(level, base).isEmpty()
                && level.getBlockState(foot).getCollisionShape(level, foot).isEmpty()
                && level.getBlockState(head).getCollisionShape(level, head).isEmpty();
    }

    /** True if a {@code type} standing at {@code feet} would not have its head in a block (see {@link Entity#isInWall}). */
    private static boolean headClear(ServerLevel level, EntityType<?> type, BlockPos feet) {
        final double reach = type.getWidth() * 0.4;
        final Vec3 eyes = Vec3.atBottomCenterOf(feet).add(0, type.getDimensions().eyeHeight(), 0);
        for (final BlockPos p : BlockPos.betweenClosed(BlockPos.containing(eyes.add(-reach, 0, -reach)), BlockPos.containing(eyes.add(reach, 0, reach)))) {
            if (level.getBlockState(p).isSuffocating(level, p)) {
                return false;
            }
        }
        return true;
    }

    private void applyTraits(Entity e, boolean baby) {
        if (baby && e instanceof AgeableMob ageable) {
            ageable.setBaby(true);
        }
        if (e instanceof Sheep sheep) {
            sheep.setColor(DyeColor.byId(plan.random().nextInt(DyeColor.values().length)));
        }
        // Persist so curated spawns stay put — harmless for farm animals (they don't despawn), and it keeps
        // structure-island mobs (a Witch Hut's witch, an Outpost's pillagers) from despawning when unattended.
        if (e instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
    }

    /** A stilted build's willow wood block ({@code biomeswevegone:willow_<suffix>}), falling back to the vanilla
     *  {@code fallback} when BWG isn't installed — so the stilt/boardwalk pass places plain-oak legs off-BWG (and in CI),
     *  and the swamp village (which only assembles with BWG present) gets its willow set. */
    private static BlockState swampWood(String suffix, Block fallback) {
        final Id id = Id.of("biomeswevegone:willow_" + suffix);
        return Lookup.hasBlock(id) ? Lookup.blockState(id) : fallback.defaultBlockState();
    }

    /**
     * The planned structures, put together on first use: before the trees are planted, so they can keep clear of them.
     * The same world, origin and terrain always give the same layout, so a job that resumes after a crash gets the one
     * its trees made room for. A structure that can't be put together is reported once and has no pieces.
     */
    private List<Jigsaw.Assembly> buildings() {
        if (buildings.size() != plan.jigsaws().size()) {
            final List<Jigsaw.Assembly> assembled = new ArrayList<>();
            for (final IslandPlan.JigsawSite js : plan.jigsaws()) {
                try {
                    assembled.add(assemble(js));
                } catch (Exception | LinkageError | StackOverflowError e) {
                    reportError("putting together its structures", e);
                    assembled.add(Jigsaw.Assembly.NOTHING);
                }
            }
            buildings = assembled;
        }
        return buildings;
    }

    private BuildingSites sites() {
        if (sites.isEmpty()) {
            sites = Optional.of(new BuildingSites(level, plan, buildings()));
        }
        return sites.get();
    }

    private Jigsaw.Assembly assemble(IslandPlan.JigsawSite js) {
        // Gate the data-driven pool id before Lookup.templatePool (which getOrThrows) so a theme referencing a pool
        // from an uninstalled structure mod — or a typo'd id — skips this structure instead of crashing the whole
        // grow job mid-island. Matches the hasTemplatePool gating every other resolve path already uses.
        if (!Lookup.hasTemplatePool(level.registryAccess(), js.pool())) {
            MissingContent.say("jigsaw pool", js.pool(), "skipping this structure");
            return Jigsaw.Assembly.NOTHING;
        }
        final Holder<StructureTemplatePool> pool = Lookup.templatePool(level.registryAccess(), js.pool());
        if (js.rotation().isPresent()) {
            // A Ruined-Portal frame: a single fixed piece at its forced rotation so it faces the same axis
            // as its cross-dimension twin and the two frames link (PORTALTWINPLAN option B). No cap/child assembly.
            return Jigsaw.assembleSinglePiece(level, pool, js.origin(), js.rotation().get());
        }
        // Only the capped assembly uses the filler pool; a forced-rotation single piece never does, so resolve it here.
        final Holder<StructureTemplatePool> fillerPool = (js.capFiller().isEmpty()
                || !Lookup.hasTemplatePool(level.registryAccess(), js.capFiller())) ? null
                : Lookup.templatePool(level.registryAccess(), js.capFiller());
        return Jigsaw.assembleCapped(level, pool, js.target(), js.depth(), js.origin(), js.capPrefix(), js.capCount(),
                fillerPool, level.getSeed(), js.layout());
    }

    /**
     * Place the planned jigsaw structures, then spawn a villager at every bed they placed.
     *
     * <p>Trade-off: unlike the per-block fill, {@link Jigsaw.Assembly#place} runs the whole structure
     * in one tick, un-budgeted — a possible frame spike for the big assemblies (Woodland Mansion + wings,
     * Village Center). It's a single vanilla call so it can't be chunked across ticks without reimplementing
     * jigsaw placement; in practice it fires once per island and the spike is acceptable. If it ever becomes a
     * problem, defer large structures by a tick (place them on a later {@link #tick()} than the blocks/trees).
     */
    private void placeStructures() {
        final BuildingSites sites = sites();
        for (int site = 0; site < plan.jigsaws().size(); site++) {
            final IslandPlan.JigsawSite js = plan.jigsaws().get(site);
            final Jigsaw.Assembly building = buildings().get(site);
            if (building == Jigsaw.Assembly.NOTHING) {
                continue;
            }
            final Footprint area = Footprint.of(level, js); // everything below stays inside this
            final List<BuildingSites.Cover> cover = sites.takeUpCover(building);
            final Map<BlockPos, BlockState> growth = sites.growthInside(building);
            building.place(level, false);
            // Re-add any support-dependent trap blocks the jigsaw path would have popped (plate / tripwire) — but ONLY
            // for a structure that opted in (js.traps()). The markers are plain vanilla wool, so running this on every
            // structure would clobber decorative red/lime/yellow wool (a bandit-camp bedroll, a village bed) near the
            // origin. Only the desert/jungle temples bake trap markers and set the flag.
            if (js.traps()) {
                Traps.applyAfterJigsaw(level, js.origin());
            }
            // Foundation any solid lot floor left over the void FIRST (while the connective lanes are still markers
            // with empty decks, so they're skipped), THEN resolve the lane markers into terrain-aware paths and
            // over-void bridges — the lanes stay floating bridges, only buildings/fields/gardens get a foundation (§3a).
            if (js.reach() > 0) {
                if (js.stiltHeight() > 0) {
                    // A stilted bayou village: hang wooden legs down through the swamp water to the bed under the lots,
                    // and render the street lanes as plank boardwalks over the water (BWGSWAMPVILLAGEPLAN #73).
                    final BlockState post = swampWood("log", Blocks.OAK_LOG);
                    PathSurfacer.supportStilts(level, js.origin(), area, post);
                    PathSurfacer.resolveStilted(level, js.origin(), area,
                            swampWood("slab", Blocks.OAK_SLAB), swampWood("planks", Blocks.OAK_PLANKS),
                            swampWood("fence", Blocks.OAK_FENCE), post);
                } else {
                    if (js.pillars()) {
                        PathSurfacer.lengthenPillars(level, area); // fortress, End City: they carry themselves, and have no lanes
                    } else if (js.trestles()) {
                        PathSurfacer.supportTrestles(level, js.origin(), area); // mineshaft: wooden legs over the void
                        PathSurfacer.resolve(level, js.origin(), area);
                    } else {
                        PathSurfacer.supportFloatingFloors(level, js.origin(), area);
                        PathSurfacer.resolve(level, js.origin(), area);
                    }
                }
            }
            sites.clearIndoors(building, growth);
            sites.putBackCover(cover);
            // Link up any fences / panes / walls (incl. the bridge railings just placed) in their default state.
            linkConnections(level, js.origin(), area);
            spawnVillagersAtBeds(js.origin(), area);
            // A capstone block at the centre, if the theme set one (see centerpieceSpot).
            final var centerpiece = js.centerpiece().filter(Lookup::hasBlock);
            centerpiece.ifPresent(cp -> level.setBlock(centerpieceSpot(level, js.origin()), Lookup.blockState(cp), 3));
            // Guard golems spawn at the centre — unless something holds it (a village square has its lamp there), in which
            // case post them a couple of blocks aside (the start square is 7 wide) so they stand on the floor beside it.
            final boolean centreTaken = centerpiece.isPresent() || golemSpot(js.origin()).isEmpty();
            final BlockPos[] guardSpots = {
                    js.origin().offset(2, 0, 0), js.origin().offset(-2, 0, 0),
                    js.origin().offset(0, 0, 2), js.origin().offset(0, 0, -2)};
            for (int i = 0; i < js.ironGolems(); i++) {
                final IronGolem golem = Entities.create(EntityType.IRON_GOLEM, level);
                if (golem != null) {
                    final BlockPos base = centreTaken ? guardSpots[i % guardSpots.length] : js.origin();
                    final BlockPos spot = golemSpot(base).orElse(base.above());
                    Entities.place(golem, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
                    golem.setPersistenceRequired();
                    level.addFreshEntity(golem);
                }
            }
        }
    }

    /**
     * The finds stand there already, since their blocks came with the ground. What is left is to fill the chests, to write on
     * the signs, and to put back what a tree took: some mods' trees plant themselves right through whatever stands there.
     */
    private void finishFinds() {
        plan.finds().forEach(find -> {
            sites().cutBranches(find);
            find.blocks().forEach((pos, state) -> {
                final BlockState there = level.getBlockState(pos);
                if (!there.is(state.getBlock()) && !spared.contains(pos.asLong()) && (there.isAir() || BuildingSites.isGrowth(there))) {
                    level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                if (there.is(state.getBlock()) && state.getBlock() instanceof IronBarsBlock) { // the ribbon of a kite stays clear of its pole
                    level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                if (state.is(Blocks.NOTE_BLOCK) && BuildingSites.isGrowth(level.getBlockState(pos.above()))) { // a branch would silence it
                    level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            });
            find.contents().forEach((pos, contents) -> BlockEntities.load(level, pos, contents));
            find.bed().ifPresent(this::makeBed);
            FindSigns.write(level, find);
        });
    }

    /** With Sophisticated Backpacks somebody left a real sleeping bag, in the colour of the blanket. */
    private void makeBed(PlacedFind.Bed bed) {
        if (level.getBlockState(bed.pillow()).is(BlockTags.WOOL_CARPETS)
                && level.getBlockState(bed.feet()).getBlock() instanceof WoolCarpetBlock blanket) {
            SleepingBags.layOut(level, bed.pillow(), bed.feet(), bed.backpack(), blanket.getColor().getTextureDiffuseColor() & 0xFFFFFF);
        }
    }

    /**
     * A building can take away what a plant beside it needs, or the rock that something in a cave hangs from. Take such a plant
     * away now, before it pops off as an item.
     */
    private void dropLoosePlants() {
        if (plan.jigsaws().isEmpty()) {
            return;
        }
        final Map<BlockPos, BlockState> held = new HashMap<>();
        for (final IslandPlan.BlockPlacement bp : plan.blocks()) {
            if (DecorationPlanner.needsHold(bp.state())) {
                held.put(bp.pos(), bp.state());
            } else if (plan.scatterPositions().contains(bp.pos())) {
                dropIfLoose(bp.pos(), bp.state());
            }
        }
        DecorationPlanner.fromTheHoldOutwards(held).forEach(pos -> dropIfLoose(pos, held.get(pos)));
    }

    private void dropIfLoose(BlockPos pos, BlockState planned) {
        final BlockState there = level.getBlockState(pos);
        if (DecorationPlanner.isStill(planned, there) && !there.canSurvive(level, pos)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    /**
     * Snow-cap a cold-biome island once everything else is down: a snow layer on the highest block of every column,
     * from the island terrain out to wherever a town's streets/bridges sprawled (the jigsaw reach). The terrain bounds
     * come from the planned blocks; the scan covers a band near the top, deep enough for any roof/canopy and the
     * sloped island edges, so open-void columns inside the box stay cheap.
     */
    private void snowIsland() {
        if (plan.blocks().isEmpty()) {
            return;
        }
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        for (IslandPlan.BlockPlacement bp : plan.blocks()) {
            final BlockPos p = bp.pos();
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
            minY = Math.min(minY, p.getY());
            maxY = Math.max(maxY, p.getY());
        }
        // Only on the island, its structures and its trees: whatever else stands within reach is not ours to cover.
        final Footprint structures = footprint();
        final LongSet own = new LongOpenHashSet();
        for (IslandPlan.BlockPlacement bp : plan.blocks()) {
            own.add(BlockPos.asLong(bp.pos().getX(), 0, bp.pos().getZ()));
        }
        for (BlockPos tree : planted) {
            for (int dx = -CANOPY_RADIUS; dx <= CANOPY_RADIUS; dx++) {
                for (int dz = -CANOPY_RADIUS; dz <= CANOPY_RADIUS; dz++) {
                    own.add(BlockPos.asLong(tree.getX() + dx, 0, tree.getZ() + dz));
                }
            }
        }
        // The path of a find is of gravel here. Whoever walks there keeps it clear.
        final LongSet path = new LongOpenHashSet();
        plan.finds().forEach(find -> find.blocks().forEach((pos, state) -> {
            if (state.is(Blocks.GRAVEL)) {
                path.add(BlockPos.asLong(pos.getX(), 0, pos.getZ()));
            }
        }));
        minX -= CANOPY_RADIUS;
        minZ -= CANOPY_RADIUS;
        maxX += CANOPY_RADIUS;
        maxZ += CANOPY_RADIUS;
        for (IslandPlan.JigsawSite js : plan.jigsaws()) {
            maxY = Math.max(maxY, js.origin().getY());
        }
        if (!structures.isEmpty()) {
            minX = Math.min(minX, structures.minX());
            maxX = Math.max(maxX, structures.maxX());
            minZ = Math.min(minZ, structures.minZ());
            maxZ = Math.max(maxZ, structures.maxZ());
        }
        final int top = maxY + 16;                      // headroom above the tallest roof / tree canopy
        final int bottom = Math.max(minY, maxY - 24);   // a band near the top — covers sloped edges, skips the deep void
        PathSurfacer.snowCover(level, new BlockPos(minX, bottom, minZ), new BlockPos(maxX, top, maxZ),
                (x, z) -> !path.contains(BlockPos.asLong(x, 0, z))
                        && (own.contains(BlockPos.asLong(x, 0, z)) || structures.covers(x, z)), plan.snow(), plan.random());
    }

    /**
     * Re-derive the connection state of any fences, panes/bars or walls in a just-placed structure's footprint.
     * Jigsaw (structure) placement copies each stored blockstate verbatim with no neighbour update, so a connecting
     * block written in its default state renders as an unconnected post; re-running the vanilla shape update links it
     * to its real in-world neighbours (including the island terrain it sits against). Applied to every structure —
     * a no-op wherever there is nothing to link. Scans a box around the jigsaw origin large enough for our templates.
     */
    public static void linkConnections(ServerLevel level, BlockPos origin) {
        linkConnections(level, origin, LINK_RADIUS);
    }

    /** As {@link #linkConnections(ServerLevel, BlockPos)} but scanning {@code radius} out. */
    public static void linkConnections(ServerLevel level, BlockPos origin, int radius) {
        linkConnections(level, origin, Footprint.around(origin, radius));
    }

    /** As above, for the structure at {@code origin}. */
    public static void linkConnections(ServerLevel level, BlockPos origin, Footprint area) {
        final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        // Column-outer so an unloaded column is skipped with ONE isLoaded check instead of paying a getBlockState for
        // every cell in it. A wide structure's reach box is mostly empty void; without this guard (the other passes all
        // have it) the scan did ~(2·radius+1)^2·(LINK_DOWN+LINK_UP+1) unconditional reads — and getBlockState on a cold
        // column can force-load it. Linking only reads neighbour block *types* (not their link flags), so the per-column
        // order is equivalent to the old layer-by-layer order.
        for (int x = area.minX(); x <= area.maxX(); x++) {
            for (int z = area.minZ(); z <= area.maxZ(); z++) {
                p.set(x, origin.getY(), z);
                if (!area.covers(x, z) || !level.isLoaded(p)) {
                    continue;
                }
                for (int dy = -LINK_DOWN; dy <= LINK_UP; dy++) {
                    p.set(x, origin.getY() + dy, z);
                    final BlockState state = level.getBlockState(p);
                    if (state.getBlock() instanceof CrossCollisionBlock || state.getBlock() instanceof WallBlock) {
                        final BlockState linked = Block.updateFromNeighbourShapes(state, level, p);
                        if (linked != state) {
                            level.setBlock(p.immutable(), linked, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    /**
     * Where the capstone of a structure at {@code origin} goes: the centre itself, on the floor there (the jigsaw seats the
     * floor one below {@code origin}, so a falling block won't drop). A lamp post stands in the middle of a village square,
     * so there it goes on the step beside the post.
     */
    public static BlockPos centerpieceSpot(ServerLevel level, BlockPos origin) {
        return level.getBlockState(origin.above()).isAir() ? origin : origin.offset(1, 0, 1);
    }

    /**
     * Feet position for a structure's iron golem. The structure floor sits a block below the jigsaw origin, so
     * the golem stands at the origin itself; but it's ~2.7 tall, so spawning it on the floor of a tight pen (the
     * Outpost cage, a 3-tall box) jams its head into the ceiling and suffocates it. Find the lowest level at/above
     * the floor with three clear blocks, dropping the golem to the floor where there's room and only nudging up
     * when the floor column is blocked. Empty when a post fills the whole column.
     */
    private Optional<BlockPos> golemSpot(BlockPos origin) {
        for (int dy = 0; dy <= 4; dy++) {
            final BlockPos feet = origin.above(dy);
            if (clearForGolem(feet)) {
                return Optional.of(feet);
            }
        }
        return Optional.empty();
    }

    /** True if {@code feet} and the two blocks above it have no collision (room for a ~2.7-tall iron golem). */
    private boolean clearForGolem(BlockPos feet) {
        for (int h = 0; h < 3; h++) {
            final BlockPos p = feet.above(h);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * One villager per bed of the assembled structure — adult, dressed for the biome, persistent, and with that bed as
     * its home, so that no villager ends up without one because another was there first. They
     * arrive unemployed; a villager beside an unclaimed job-site block (the shops carry them) takes up
     * that profession on its own, exactly as in a natural village.
     */
    private void spawnVillagersAtBeds(BlockPos origin, Footprint area) {
        final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = area.minX(); x <= area.maxX(); x++) {
            for (int z = area.minZ(); z <= area.maxZ(); z++) {
                p.set(x, origin.getY(), z);
                if (!area.covers(x, z) || !level.isLoaded(p)) {
                    continue;
                }
                for (int dy = -1; dy <= 6; dy++) {
                    p.set(x, origin.getY() + dy, z);
                    final BlockState state = level.getBlockState(p);
                    if (!state.is(Blocks.RED_BED) || state.getValue(BedBlock.PART) != BedPart.FOOT || !area.contains(p)) {
                        continue;
                    }
                    final Villager villager = Entities.create(EntityType.VILLAGER, level);
                    if (villager != null) {
                        Entities.place(villager, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F, 0.0F);
                        // Assign the biome-appropriate villager type. 1.21.1: VillagerType.byBiome directly. 26.1.2:
                        // VillagerType became a Holder/registry and byBiome was removed, so run vanilla's finalizeMobSpawn
                        // (as the mob-spawn paths above/below do) which sets the type from the spawn biome — addFreshEntity
                        // alone does NOT call it, so without this the villager would keep the default (plains) variant.
                        //? if >=26.1.2 {
                        /*EventHooks.finalizeMobSpawn(villager, level, level.getCurrentDifficultyAt(p), SPAWNER, null);*/
                        //?} else {
                        villager.setVillagerData(villager.getVillagerData().setType(VillagerType.byBiome(level.getBiome(p))));
                        //?}
                        villager.setPersistenceRequired();
                        claimBed(villager, p.relative(state.getValue(BedBlock.FACING)));
                        level.addFreshEntity(villager);
                    }
                }
            }
        }
    }

    /** Make the bed with its pillow at {@code pillow} this villager's own, the way it would claim one by walking up to it. */
    private void claimBed(Villager villager, BlockPos pillow) {
        level.getPoiManager().take(type -> type.is(PoiTypes.HOME), (type, pos) -> pos.equals(pillow), pillow, 1)
                .ifPresent(pos -> villager.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(level.dimension(), pos)));
    }

    /**
     * Advance any planted crops (the Nether powdery cane) by their rolled bonemeal count, so they land at VARIED growth
     * stages instead of all as age-0 stubs. The crop's configured feature won't place through Skyseed's direct call, so
     * the theme plants the base {@link BonemealableBlock} via a {@code ground} entry with {@code grow} and we grow it
     * here with the block's own bonemeal logic (SIGNOFFPLAN B1b). Inert when no crop declared a grow-spot.
     */
    private void growCrops() {
        for (IslandPlan.GrowSpot spot : plan.growSpots()) {
            for (int n = 0; n < spot.times(); n++) {
                final BlockState state = level.getBlockState(spot.pos());
                if (state.getBlock() instanceof BonemealableBlock crop
                        && crop.isValidBonemealTarget(level, spot.pos(), state)) {
                    crop.performBonemeal(level, level.getRandom(), spot.pos(), state);
                } else {
                    break; // fully grown, or the block is gone — stop boosting this spot
                }
            }
        }
    }

    /** Fill any bee nests on the island with a few bees (they emerge to pollinate, then return home). */
    private void populateHives() {
        for (BlockPos hive : plan.hives()) {
            if (!(level.getBlockEntity(hive) instanceof BeehiveBlockEntity beehive)) {
                continue;
            }
            for (int i = 0; i < 3; i++) {
                Bee bee = Entities.create(EntityType.BEE, level);
                if (bee != null) {
                    Entities.place(bee, hive.getX() + 0.5, hive.getY() + 0.5, hive.getZ() + 0.5, 0.0F, 0.0F);
                    beehive.addOccupant(bee);
                }
            }
        }
    }

    /** Spawn the planned mobs: land mobs on top of their surface block, water mobs inside the pond. */
    private void spawnMobs() {
        for (IslandPlan.MobSpawn ms : plan.mobs()) {
            if (ms.inWater()) {
                final BlockPos wp = ms.pos();
                if (level.getFluidState(wp).isEmpty()) {
                    continue; // the pond water at this spot got displaced (e.g. by a plant block)
                }
                // Place submerged, centred in the water block — EntityType#spawn aligns to the block top,
                // which would leave a squid/axolotl out of the water and they'd promptly die.
                final Entity e = Entities.create(ms.type(), level);
                if (e instanceof Mob mob) {
                    Entities.place(mob, wp.getX() + 0.5, wp.getY() + 0.5, wp.getZ() + 0.5, plan.random().nextFloat() * 360.0F, 0.0F);
                    EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(wp), SPAWNER, null);
                    level.addFreshEntity(mob);
                }
                continue;
            }
            final BlockPos surface = ms.pos();
            final BlockPos spawnPos = surface.above();
            // Need solid ground and two blocks of standing room — but plants (flowers, grass, mushrooms)
            // don't block a mob, so allow those; only skip on no ground or a real obstruction (trunk, leaves). A hoglin or a
            // magma cube is wider than its cell and would suffocate in a strip between two walls.
            if (level.getBlockState(surface).isAir() || blocked(spawnPos) || blocked(spawnPos.above())
                    || !headClear(level, ms.type(), spawnPos)) {
                continue;
            }
            ms.type().spawn(level, spawnPos, SPAWNER);
        }
    }

    /** True if a mob can't occupy {@code p}: the block there has a collision shape (air, plants and water don't). */
    private boolean blocked(BlockPos p) {
        return !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }
}
