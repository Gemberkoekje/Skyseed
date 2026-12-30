package dev.gemberkoekje.skyseed.event;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.entity.StayUndisturbedGoal;
import dev.gemberkoekje.skyseed.entity.WaitForFriendGoal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Tells the animals of a find to wait for somebody who tames them. One that can't be tamed, such as a fox or a chicken, stays
 * until it is disturbed. The game doesn't save what an animal is up to, only the mark that says it waits, so it is told again
 * every time it is loaded.
 */
@EventBusSubscriber(modid = Skyseed.MODID)
public final class WaitingAnimals {
    /** The mark on an animal that waits, among the tags every entity can have. */
    public static final String WAITS = "skyseed.waits";

    private WaitingAnimals() {}

    @SubscribeEvent
    static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !Entities.tags(event.getEntity()).contains(WAITS)) {
            return;
        }
        if (event.getEntity() instanceof TamableAnimal animal) {
            if (!animal.isTame()) {
                WaitForFriendGoal.giveTo(animal);
            }
        } else if (event.getEntity() instanceof Animal animal) {
            StayUndisturbedGoal.giveTo(animal);
        }
    }
}
