package dev.gemberkoekje.skyseed.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tells whether there is room for a new island in one dimension. In the way are blocks, players, islands that are still
 * growing, and land where the thrower may not build. Both the island itself and its structures ({@link Footprint}) must
 * fit. Make one per throw: it remembers what it asked.
 */
public final class IslandClearance {
    private final ServerLevel level;
    private final ServerPlayer thrower;
    private final List<Vec3> players;
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
    /** Per chunk whether the thrower may not build there. Claims go by chunk, and asking is not free. */
    private final Map<Long, Boolean> refused = new HashMap<>();
    private boolean metRefusal = false;

    /** @param thrower who threw the seed; null if nobody did, and then all land counts as free */
    public IslandClearance(ServerLevel level, Player thrower) {
        this.level = level;
        this.thrower = thrower instanceof ServerPlayer player ? player : null;
        this.players = level.players().stream().map(p -> p.position()).toList();
    }

    /** Whether {@code plan} fits as it is. If not, the result tells where to move away from. */
    public IslandPlacement.Fit check(IslandPlan plan) {
        final IslandPlacement.Fit island = IslandPlacement.check(plan, players, this::isOccupied, this::isRefused);
        if (!island.ok() || plan.jigsaws().isEmpty()) {
            return island;
        }
        return IslandPlacement.check(Footprint.of(level, plan), players, this::isOccupied, this::isRefused);
    }

    /** Whether a single block may still go here, on top of what {@link #check} said about the island. */
    public boolean isFree(BlockPos pos) {
        return !isOccupied(pos.getX(), pos.getY(), pos.getZ()) && !isRefused(pos.getX(), pos.getY(), pos.getZ())
                && players.stream().map(BlockPos::containing).noneMatch(feet -> feet.equals(pos) || feet.above().equals(pos));
    }

    /** Whether the thrower may build here, whatever stands there. */
    public boolean mayBuild(BlockPos pos) {
        return !isRefused(pos.getX(), pos.getY(), pos.getZ());
    }

    /** Whether any check so far ran into land where the thrower may not build. */
    public boolean metRefusal() {
        return metRefusal;
    }

    private boolean isOccupied(int x, int y, int z) {
        return isSolid(level.getBlockState(probe.set(x, y, z))) || IslandGrowth.isPromised(level, x, y, z);
    }

    /** Whether an island has to leave this block alone: anything but air, water, grass and the like. */
    static boolean isSolid(BlockState state) {
        return !state.isAir() && !state.canBeReplaced();
    }

    private boolean isRefused(int x, int y, int z) {
        if (thrower == null) {
            return false;
        }
        final long chunk = BlockPos.asLong(x >> 4, 0, z >> 4);
        final Boolean known = refused.get(chunk);
        final boolean no = known != null ? known : mayNotBuild(new BlockPos(x, y, z));
        if (known == null) {
            refused.put(chunk, no);
        }
        metRefusal |= no;
        return no;
    }

    /**
     * Spawn protection and the world border, and then any mod that guards land: those cancel NeoForge's event for placing
     * a block, so we send one without placing anything. Only in the thrower's own dimension, because such a mod may look up
     * the land by where the player is.
     */
    private boolean mayNotBuild(BlockPos pos) {
        if (!level.mayInteract(thrower, pos)) {
            return true;
        }
        return thrower.level() == level && NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(
                BlockSnapshot.create(level.dimension(), level, pos), level.getBlockState(pos.below()), thrower)).isCanceled();
    }
}
