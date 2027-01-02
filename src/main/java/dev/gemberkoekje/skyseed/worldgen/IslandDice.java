package dev.gemberkoekje.skyseed.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;

/**
 * The dice of an island. They follow from the world and the place alone, so an island that was still growing when the game
 * stopped can be planned again, to the last block.
 *
 * <p>Minecraft's dice only use the last 48 bits of the number they start with, and most of a place's x is in the bits before
 * those. Started with the place itself, islands 64 blocks apart nearly always got the same first throws, and islands 1024
 * blocks apart all of them. So every bit of the place is mixed through the whole number first.
 */
public final class IslandDice {
    private IslandDice() {}

    /** The dice from before 0.235.0, for the islands that were growing when the mod was updated. */
    static final int UNMIXED = 0;
    /** The dice since 0.235.0. */
    static final int MIXED = 1;
    /** The same ones, since 0.235.1: water, oil and lava stay where they belong, see {@link IslandGenerator.Planned#SINCE_LIQUIDS_STAY}. */
    static final int LIQUIDS_STAY = 2;
    /** The same ones, since 0.236.0: the ground of a building leaves the bank of a pond alone, see {@link IslandGenerator.Planned#SINCE_BANKS_HOLD}. */
    static final int NOW = 3;

    /** The dice of an island that is thrown at {@code center}. */
    public static RandomSource at(ServerLevel level, BlockPos center) {
        return RandomSource.create(seed(level, center));
    }

    /** Dice of their own for one thing about that island, so that the rest of it stays as it was. */
    public static RandomSource at(ServerLevel level, BlockPos center, String what) {
        return RandomSource.create(RandomSupport.mixStafford13(seed(level, center) ^ what.hashCode()));
    }

    /** The number the first ones start with. */
    public static long seed(ServerLevel level, BlockPos center) {
        return RandomSupport.mixStafford13(level.getSeed() ^ RandomSupport.mixStafford13(center.asLong()));
    }

    /** The dice that the island {@code growing} was planned with. */
    static RandomSource of(ServerLevel level, PendingIsland growing) {
        return growing.dice() == UNMIXED ? RandomSource.create(level.getSeed() ^ growing.center().asLong()) : at(level, growing.center());
    }
}
