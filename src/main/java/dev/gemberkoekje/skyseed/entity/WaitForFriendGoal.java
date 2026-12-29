package dev.gemberkoekje.skyseed.entity;

import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * An animal that belongs to a find sits and waits until somebody tames it: the cat on its barrel, the dog at its kennel. By
 * itself only an animal that is tame already does that. While it waits it doesn't run away, doesn't hunt and can't be pushed
 * off its place. It gets up when it is hurt, angry or in the water, and when somebody takes it along on a lead or in a boat.
 */
public final class WaitForFriendGoal extends Goal {
    private final TamableAnimal animal;

    private WaitForFriendGoal(TamableAnimal animal, EnumSet<Flag> keepsFrom) {
        this.animal = animal;
        setFlags(keepsFrom);
    }

    /**
     * Let {@code animal} wait. The game picks what an animal does and what it hunts apart from each other, and a dog that has
     * picked a sheep counts as angry, so it has to be kept from both.
     */
    public static void giveTo(TamableAnimal animal) {
        animal.goalSelector.addGoal(0, new WaitForFriendGoal(animal, EnumSet.of(Flag.JUMP, Flag.MOVE)));
        animal.targetSelector.addGoal(0, new WaitForFriendGoal(animal, EnumSet.of(Flag.TARGET)));
    }

    /** Not a word about standing on the ground: a new animal doesn't for a tick, and that is enough for a dog to pick a sheep. */
    @Override
    public boolean canUse() {
        return !animal.isTame() && !animal.isPassenger() && !animal.isLeashed() && !animal.isInWater() && animal.getLastHurtByMob() == null
                && !(animal instanceof NeutralMob neutral && neutral.isAngry());
    }

    @Override
    public void start() {
        animal.getNavigation().stop();
        animal.setInSittingPose(true);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** It stays where it is: a sheep that walks by would push a cat off its barrel. */
    @Override
    public void tick() {
        animal.setDeltaMovement(0, animal.getDeltaMovement().y, 0);
    }

    @Override
    public void stop() {
        animal.setInSittingPose(false);
    }
}
