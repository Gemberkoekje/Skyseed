package dev.gemberkoekje.skyseed.event;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * A tool that sticks in the wood, such as the axe in a tree stump. The game only knows how to show it there, and it would go on
 * hanging in the air once somebody takes the wood away. It falls out instead.
 */
@EventBusSubscriber(modid = Skyseed.MODID)
public final class StuckTools {
    /** The mark on a tool that is stuck in the block below it. */
    public static final String STUCK = "skyseed.stuck";
    /** How often it looks whether the wood is still there, in ticks. */
    private static final int EVERY = 10;

    private StuckTools() {}

    @SubscribeEvent
    static void onEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Display.ItemDisplay tool && tool.tickCount % EVERY == 0
                && tool.level() instanceof ServerLevel level && Entities.tags(tool).contains(STUCK)) {
            final BlockPos wood = tool.blockPosition().below();
            if (!level.getBlockState(wood).isFaceSturdy(level, wood, Direction.UP)) {
                level.addFreshEntity(new ItemEntity(level, tool.getX(), tool.getY(), tool.getZ(), tool.getSlot(0).get().copy()));
                tool.discard();
            }
        }
    }
}
