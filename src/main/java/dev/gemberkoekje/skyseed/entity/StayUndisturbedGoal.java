package dev.gemberkoekje.skyseed.entity;

import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.event.WaitingAnimals;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.Animal;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.fox.Fox;*/
//?} else {
import net.minecraft.world.entity.animal.Fox;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/**
 * A fox that belongs to a find stays on its log until somebody disturbs it, and a chicken on the scarecrow that should keep it
 * away. In the game a fox wakes up for every cow and chicken nearby, so on an island it would be gone before anybody saw it.
 * This one only minds a player who comes close without sneaking, and being hurt. From then on it is a wild fox like any other:
 * it runs away, and hunts at night. A chicken only minds being hurt, and somebody who comes with seeds.
 */
public final class StayUndisturbedGoal extends Goal {
    /** How close somebody can come. The game's own foxes run from sixteen blocks, but then nobody would ever see this one. */
    private static final double CLOSE = 6;
    private static final double HOP = 0.3;

    private final Animal animal;

    private StayUndisturbedGoal(Animal animal, EnumSet<Flag> keepsFrom) {
        this.animal = animal;
        setFlags(keepsFrom);
    }

    /** Let {@code animal} stay where it is. What it hunts is picked apart from what it does, so it has to be kept from both. */
    public static void giveTo(Animal animal) {
        putFirst(animal.goalSelector, new StayUndisturbedGoal(animal, EnumSet.of(Flag.JUMP, Flag.MOVE)));
        putFirst(animal.targetSelector, new StayUndisturbedGoal(animal, EnumSet.of(Flag.TARGET)));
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
        if (!Entities.tags(animal).contains(WaitingAnimals.WAITS)) {
            return false;
        }
        final boolean disturbed = animal.isPassenger() || animal.isLeashed() || animal.isInWater() || animal.hurtTime > 0 || animal.isInLove()
                || animal.level().getNearestPlayer(animal.getX(), animal.getY(), animal.getZ(), CLOSE,
                        player -> player instanceof Player somebody && minds(somebody)) != null;
        if (disturbed) {
            getUp(); // also if it never got to staying: somebody can be there already when it comes back into the world
        }
        return !disturbed;
    }

    /** A fox is shy of everybody it hears. Any other animal only gets up for something to eat. */
    private boolean minds(Player player) {
        return animal instanceof Fox ? !player.isDiscrete() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
                : EntitySelector.NO_SPECTATORS.test(player) && (animal.isFood(player.getMainHandItem()) || animal.isFood(player.getOffhandItem()));
    }

    @Override
    public void start() {
        animal.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** It can't be pushed off its place. Thunder wakes a fox, and then it sits up. */
    @Override
    public void tick() {
        animal.setDeltaMovement(0, animal.getDeltaMovement().y, 0);
        if (animal instanceof Fox fox && !fox.isSleeping() && !fox.isSitting()) {
            fox.setSitting(true);
        }
    }

    @Override
    public void stop() {
        getUp();
    }

    /**
     * It doesn't come back for more. In the game only the fox's own sleep can wake it. Without that a fox that wants to run away at
     * once would do so asleep, and never get anywhere.
     */
    private void getUp() {
        if (!animal.removeTag(WaitingAnimals.WAITS)) {
            return; // it is up already
        }
        if (animal instanceof Fox fox) {
            if (fox.isSleeping()) {
                final CompoundTag awake = new CompoundTag();
                awake.putBoolean("Sleeping", false);
                Entities.change(fox, awake);
            }
            fox.setSitting(false);
        } else {
            // A hop forward: no animal walks down from something this high.
            animal.setDeltaMovement(Vec3.directionFromRotation(0, animal.yBodyRot).scale(HOP).add(0, HOP, 0));
        }
    }
}
