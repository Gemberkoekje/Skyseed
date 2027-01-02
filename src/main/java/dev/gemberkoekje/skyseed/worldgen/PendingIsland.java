package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.worldgen.find.FindSite;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.Optional;

/**
 * A resumable descriptor for an in-progress island grow. It
 * carries the deterministic re-plan <em>inputs</em> — dimension, the RESOLVED theme id, the chosen centre (which keys
 * the {@link IslandDice}), and the debug forced-biome + {@link DebugForce} flags — plus the live
 * <em>progress</em> indices. So after a hard crash mid-grow, {@code CrashRecovery} can re-plan the identical island and
 * resume it exactly where the last world-save left off, instead of losing the (already-consumed) seed's island. What was
 * settled by chance is kept as well where chance would not give the same answer again: the {@code building}, because its
 * chance follows from the mods that are there, the {@code finds}, because the world remembers by now that they came, and
 * in {@code force} the shape, because an update of the mod may bring others.
 *
 * <p>Kept a plain record: the version-specific persistence lives in {@link SkyseedWorldData} (a 1.21.1 {@code CompoundTag}
 * path and a 26.1.2 {@code Codec}), because the {@code CompoundTag} get/put API differs across the two nodes.
 *
 * @param building the pool of its rare building, an empty string for an island without one, and nothing for an island
 *                 that was saved before this was kept
 * @param finds what there is to find on it, in the order it came
 * @param company the pools of the small buildings that came along with its rare building, in the order they came
 * @param dice which dice it was planned with, and by which version of the mod, see {@link IslandDice}
 */
public record PendingIsland(String dimId, String themeId, int centerX, int centerY, int centerZ,
                            String forcedBiome, DebugForce force,
                            int blockIndex, int treeIndex, int treesPlaced, int scatterIndex, int finalizeStep,
                            Optional<String> building, List<FindSite> finds, int dice, List<String> company) {

    /** An island nothing more is known of than what it grows from. */
    public PendingIsland(String dimId, String themeId, int centerX, int centerY, int centerZ, String forcedBiome, DebugForce force,
                         int blockIndex, int treeIndex, int treesPlaced, int scatterIndex, int finalizeStep) {
        this(dimId, themeId, centerX, centerY, centerZ, forcedBiome, force, blockIndex, treeIndex, treesPlaced, scatterIndex,
                finalizeStep, Optional.empty(), List.of(), IslandDice.NOW, List.of());
    }

    /** This descriptor with what came by chance on {@code plan}. */
    public PendingIsland of(IslandPlan plan) {
        return new PendingIsland(dimId, themeId, centerX, centerY, centerZ, forcedBiome, force.withShape(plan.shape().code()),
                blockIndex, treeIndex, treesPlaced, scatterIndex, finalizeStep, Optional.of(plan.building().map(Id::value).orElse("")),
                plan.finds().stream().map(PlacedFind::site).toList(), dice, plan.company().stream().map(Id::value).toList());
    }

    /** A fresh descriptor at progress 0. {@code forcedBiome} is {@code ""} for the normal planting biome. */
    public static PendingIsland fresh(String dimId, String themeId, BlockPos center, String forcedBiome,
                                      DebugForce force) {
        return new PendingIsland(dimId, themeId, center.getX(), center.getY(), center.getZ(),
                forcedBiome, force, 0, 0, 0, 0, 0);
    }

    /** A copy with updated progress indices, every input field preserved — written each tick as the grow advances. */
    public PendingIsland withProgress(int blockIndex, int treeIndex, int treesPlaced, int scatterIndex, int finalizeStep) {
        return new PendingIsland(dimId, themeId, centerX, centerY, centerZ, forcedBiome, force,
                blockIndex, treeIndex, treesPlaced, scatterIndex, finalizeStep, building, finds, dice, company);
    }

    public BlockPos center() {
        return new BlockPos(centerX, centerY, centerZ);
    }

    /** Stable identity — one growing island per (dimension, centre) — used to replace/remove the persisted entry. */
    public String key() {
        return dimId + ";" + centerX + ";" + centerY + ";" + centerZ;
    }
}
