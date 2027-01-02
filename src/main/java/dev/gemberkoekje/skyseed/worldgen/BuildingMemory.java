package dev.gemberkoekje.skyseed.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;

/**
 * What a world remembers of its rare buildings, so that nobody gets the same one twice in a row, on whatever islands. The one
 * that came last can't come next, as long as there is another one that can. After that its chance grows back, until
 * {@link #REST} other buildings have come. How often a building comes doesn't change, only which one it is.
 *
 * <p>The large and the small version of a building count as the same one, see {@link #kind}. There is one memory for the whole
 * world, and a building that a debug seed asked for isn't in it. Never changes itself; every step gives a new one.
 *
 * @param buildings how many rare buildings this world got
 * @param last      for every kind of building that came the number of the last one
 */
public record BuildingMemory(int buildings, Map<String, Integer> last) {
    /** What a new world remembers, and one from before there was a memory. All buildings come as their weight says. */
    public static final BuildingMemory EMPTY = new BuildingMemory(0, Map.of());

    /** Saved with the world. Both Minecraft versions read and write it with this, so a world can move on. */
    public static final Codec<BuildingMemory> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("Buildings", 0).forGetter(BuildingMemory::buildings),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("Last", Map.of()).forGetter(BuildingMemory::last)
    ).apply(i, BuildingMemory::new));

    /** After so many other buildings one has its full chance again. */
    public static final int REST = 8;

    /** How many of the buildings on a huge island are big ones, if both sizes can come. */
    public static final float BIG = 0.8f;

    /** What a building counts as: {@code skyseed:distillery} for both {@code skyseed:distillery/distillery} and its large version. */
    public static String kind(Id pool) {
        final int slash = pool.value().indexOf('/');
        return slash < 0 ? pool.value() : pool.value().substring(0, slash);
    }

    /** This memory after an island that got the building {@code pool}. */
    public BuildingMemory after(Id pool) {
        return after(pool, List.of());
    }

    /** This memory after an island that got the building {@code pool} and its {@code company}. Together they count as one. */
    public BuildingMemory after(Id pool, List<Id> company) {
        final Map<String, Integer> came = new TreeMap<>(last);
        came.put(kind(pool), buildings + 1);
        company.forEach(one -> came.put(kind(one), buildings + 1));
        return new BuildingMemory(buildings + 1, came);
    }

    /** How much of its chance {@code pool} has back: 0 if it was the last one that came, 1 if it never did or not for long. */
    public float rested(Id pool) {
        final int since = buildings - last.getOrDefault(kind(pool), buildings - REST);
        final float part = Math.min(1f, Math.max(0, since) / (float) REST);
        return part * part;
    }

    /**
     * What each of {@code choices} weighs now, in the same order: its own {@code weight}, less if it came lately. If none of them
     * would weigh anything, because the only one that can come here was the last one, they all weigh what they always do.
     */
    public float[] weights(List<RareStructure> choices, ToDoubleFunction<RareStructure> weight) {
        final float[] out = new float[choices.size()];
        float total = 0f;
        for (int i = 0; i < out.length; i++) {
            out[i] = (float) weight.applyAsDouble(choices.get(i)) * rested(choices.get(i).jigsaw().pool());
            total += out[i];
        }
        for (int i = 0; i < out.length && total <= 0f; i++) {
            out[i] = (float) weight.applyAsDouble(choices.get(i));
        }
        return out;
    }

    /**
     * The place in the row of the building that comes, or -1 if there are none.
     *
     * @param sizeFirst whether the size is chosen before the building: {@link #BIG} of them are big. So the big ones come as often as they
     *                  should, also while most of them rest. Is there nothing of one size but what came last, then it is the other size
     * @param roll      a number from 0 to 1
     */
    public int choose(List<RareStructure> choices, ToDoubleFunction<RareStructure> weight, boolean sizeFirst, float roll) {
        final float[] now = weights(choices, weight);
        final float[] big = now.clone();
        final float[] small = now.clone();
        for (int i = 0; i < now.length; i++) {
            (choices.get(i).isBig() ? small : big)[i] = 0f;
        }
        if (!sizeFirst || pick(big, 0f) < 0 || pick(small, 0f) < 0) {
            return pick(now, roll);
        }
        return roll < BIG ? pick(big, roll / BIG) : pick(small, (roll - BIG) / (1f - BIG));
    }

    /**
     * The one of {@code weights} that {@code roll}, a number from 0 to 1, falls on: its place in the row, or -1 if there are none.
     */
    public static int pick(float[] weights, float roll) {
        float total = 0f;
        for (final float weight : weights) {
            total += weight;
        }
        final float at = roll * total;
        float sum = 0f;
        int last = -1;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] > 0f) {
                sum += weights[i];
                last = i;
                if (at < sum) {
                    return i;
                }
            }
        }
        return last; // only by rounding, at the very end
    }
}
