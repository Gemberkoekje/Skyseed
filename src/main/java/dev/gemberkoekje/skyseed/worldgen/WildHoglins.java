package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

import java.util.function.Predicate;

/**
 * Over a Crimson Forest the game itself brings hoglins, in packs of three or four. That is too dangerous for a tiny or a normal island,
 * so in a Skyseed world they only come where there is as much ground as on a Large one. Hoglins that are bred, or that come with an
 * island, have nothing to do with this.
 */
@EventBusSubscriber(modid = Skyseed.MODID)
public final class WildHoglins {
    /** How many blocks of ground there have to be around it. A normal island has fewer, a Large one has more. */
    public static final int ROOM = 320;
    /** How far to look to all sides, in steps of {@link #STEP}. */
    private static final int REACH = 16;
    private static final int STEP = 2;
    private static final int UP = 4;
    private static final int DOWN = 6;

    private WildHoglins() {}

    @SubscribeEvent
    static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity().getType() == EntityType.HOGLIN && event.getSpawnType().name().equals("NATURAL")
                && event.getLevel().getLevel().getChunkSource().getGenerator() instanceof SkyseedVoidChunkGenerator
                && !hasRoom(event.getLevel().getLevel(), event.getEntity().blockPosition().below())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    /** Whether a hoglin that stands on this block has the ground of a Large island around it. */
    public static boolean hasRoom(ServerLevel level, BlockPos below) {
        return room(pos -> level.isLoaded(pos) && level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP), below) >= ROOM;
    }

    /** About how many blocks of ground there are around this one, at most a few blocks higher or lower. */
    public static int room(Predicate<BlockPos> ground, BlockPos below) {
        int found = 0;
        for (int dx = -REACH; dx <= REACH; dx += STEP) {
            for (int dz = -REACH; dz <= REACH; dz += STEP) {
                for (int dy = UP; dy >= -DOWN; dy--) {
                    if (ground.test(below.offset(dx, dy, dz))) {
                        found++;
                        break;
                    }
                }
            }
        }
        return found * STEP * STEP;
    }
}
