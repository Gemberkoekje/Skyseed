package dev.gemberkoekje.skyseed.entity;

import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.event.WaitingAnimals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.fox.Fox;*/
//?} else {
import net.minecraft.world.entity.animal.Fox;
//?}

import java.util.EnumSet;
import java.util.List;

/**
 * A fox that belongs to a find stays on its log until somebody disturbs it. In the game a fox wakes up for every cow and
 * chicken nearby, so on an island it would be gone before anybody saw it. This one only minds a player who comes close without
 * sneaking, and being hurt. From then on it is a wild fox like any other: it runs away, and hunts at night.
 */
public final class StayUndisturbedGoal extends Goal {
    /** How close somebody can come. The game's own foxes run from sixteen blocks, but then nobody would ever see this one. */
    private static final double CLOSE = 6;

    private final Fox fox;

    private StayUndisturbedGoal(Fox fox, EnumSet<Flag> keepsFrom) {
        this.fox = fox;
        setFlags(keepsFrom);
    }

    /** Let {@code fox} stay where it is. What it hunts is picked apart from what it does, so it has to be kept from both. */
    public static void giveTo(Fox fox) {
        putFirst(fox.goalSelector, new StayUndisturbedGoal(fox, EnumSet.of(Flag.JUMP, Flag.MOVE)));
        putFirst(fox.targetSelector, new StayUndisturbedGoal(fox, EnumSet.of(Flag.TARGET)));
    }

    /**
     * The game looks at what an animal can do in the order in which it learned it, also when something else matters more. So a fox
     * that sleeps would first go on with the game's own sleep, and wake up when this one takes over.
     */
    private static void putFirst(GoalSelector goals, StayUndisturbedGoal stay) {
        final List<WrappedGoal> others = List.copyOf(goals.getAvailableGoals());
        goals.removeAllGoals(goal -> true);
        goals.addGoal(0, stay);
        others.forEach(other -> goals.addGoal(other.getPriority(), other.getGoal()));
    }

    @Override
    public boolean canUse() {
        if (!Entities.tags(fox).contains(WaitingAnimals.WAITS)) {
            return false;
        }
        final boolean disturbed = fox.isPassenger() || fox.isLeashed() || fox.isInWater() || fox.hurtTime > 0
                || fox.level().getNearestPlayer(fox.getX(), fox.getY(), fox.getZ(), CLOSE,
                        player -> !player.isDiscrete() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) != null;
        if (disturbed) {
            wakeUp(); // also if it never got to staying: somebody can be there already when the fox comes back into the world
        }
        return !disturbed;
    }

    @Override
    public void start() {
        fox.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** It can't be pushed off its log. Thunder wakes it, and then it sits up. */
    @Override
    public void tick() {
        fox.setDeltaMovement(0, fox.getDeltaMovement().y, 0);
        if (!fox.isSleeping() && !fox.isSitting()) {
            fox.setSitting(true);
        }
    }

    @Override
    public void stop() {
        wakeUp();
    }

    /**
     * It doesn't come back for more. In the game only the fox's own sleep can wake it. Without that a fox that wants to run away at
     * once would do so asleep, and never get anywhere.
     */
    private void wakeUp() {
        fox.removeTag(WaitingAnimals.WAITS);
        if (fox.isSleeping()) {
            final CompoundTag awake = new CompoundTag();
            awake.putBoolean("Sleeping", false);
            Entities.change(fox, awake);
        }
        fox.setSitting(false);
    }
}
