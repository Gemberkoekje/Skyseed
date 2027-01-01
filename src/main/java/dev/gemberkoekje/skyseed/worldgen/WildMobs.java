package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

import java.util.Map;
import java.util.function.Predicate;

/**
 * In the Nether the game itself brings monsters too, often in packs of three to five. On a small island that is too dangerous, because
 * one is soon pushed over the edge. So in a Skyseed world some of them only come where there is enough ground. Monsters that come with an
 * island, out of a spawner or from breeding have nothing to do with this.
 */
@EventBusSubscriber(modid = Skyseed.MODID)
public final class WildMobs {
    /** More blocks of ground than a tiny island has (up to about 60): what an Overworld seed makes of itself in the Nether. */
    public static final int NORMAL = 100;
    /** More than a normal island has (150 to 270). A Large one has 380 or more. */
    public static final int LARGE = 320;
    /** How much ground there has to be around a monster that comes by itself. Any other monster comes everywhere. */
    private static final Map<EntityType<?>, Integer> ROOM = Map.of(EntityType.HOGLIN, LARGE, EntityType.GHAST, LARGE,
            EntityType.SKELETON, NORMAL, EntityType.MAGMA_CUBE, NORMAL);
    /** How far to look to all sides, in steps of {@link #STEP}. */
    private static final int REACH = 16;
    private static final int STEP = 2;
    private static final int UP = 4;
    private static final int DOWN = 6;

    private WildMobs() {}

    @SubscribeEvent
    static void onSpawn(MobSpawnEvent.PositionCheck event) {
        final ServerLevel level = event.getLevel().getLevel();
        if (level.dimension() == Level.NETHER && event.getSpawnType().name().equals("NATURAL")
                && level.getChunkSource().getGenerator() instanceof SkyseedVoidChunkGenerator
                && !hasRoom(level, event.getEntity().getType(), event.getEntity().blockPosition().below())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    /** Whether there is enough ground around this block for such a monster. */
    public static boolean hasRoom(ServerLevel level, EntityType<?> monster, BlockPos below) {
        final int wanted = ROOM.getOrDefault(monster, 0);
        return wanted == 0 || room(pos -> level.isLoaded(pos) && level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP), below) >= wanted;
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
