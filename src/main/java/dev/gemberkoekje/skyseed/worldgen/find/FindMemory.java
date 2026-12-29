package dev.gemberkoekje.skyseed.worldgen.find;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * What a world remembers of its finds, so that a throw usually brings one it hasn't had yet, while nobody can tell which.
 * Every throw that doesn't bring a find makes that find likelier the next time: its weight is the square of the number of
 * throws since it last came. One that never came weighs three times as much, and none ever gets more than half the chance.
 *
 * <p>There is one memory for the whole world. Never changes itself; every step gives a new one.
 *
 * @param islands how many islands of this world got a find
 * @param known for every find the number of islands there were when the world first knew it: one that is added later starts
 *              counting there, so that new finds mix in among the others
 * @param last for every find that came the number of the island it last came on
 */
public record FindMemory(int islands, Map<String, Integer> known, Map<String, Integer> last) {
    /** What a new world remembers, and one from before there were finds. */
    public static final FindMemory EMPTY = new FindMemory(0, Map.of(), Map.of());

    /** Saved with the world. Both Minecraft versions read and write it with this, so a world can move on. */
    public static final Codec<FindMemory> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("Islands", 0).forGetter(FindMemory::islands),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("Known", Map.of()).forGetter(FindMemory::known),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("Last", Map.of()).forGetter(FindMemory::last)
    ).apply(i, FindMemory::new));

    /** How much more a find weighs that this world never had. */
    private static final double NEW = 3;
    /** No find gets more than this chance, as long as there is another one. */
    private static final double MOST = 0.5;

    /** This memory with {@code finds} in it; those it knows already stay as they are. */
    public FindMemory knowing(Collection<Id> finds) {
        final Map<String, Integer> all = new TreeMap<>(known);
        finds.forEach(find -> all.putIfAbsent(find.value(), islands));
        return all.size() == known.size() ? this : new FindMemory(islands, all, last);
    }

    /** Whether this world never had {@code find}. */
    public boolean isNew(Id find) {
        return !last.containsKey(find.value());
    }

    /** This memory after an island that got {@code finds}. An island without any leaves it as it is. */
    public FindMemory after(Collection<Id> finds) {
        if (finds.isEmpty()) {
            return this;
        }
        final Map<String, Integer> came = new TreeMap<>(last);
        finds.forEach(find -> came.put(find.value(), islands + 1));
        return new FindMemory(islands + 1, known, came);
    }

    private double weight(Id find) {
        if (isNew(find)) {
            final double since = islands - known.getOrDefault(find.value(), islands) + 1;
            return since * since * NEW;
        }
        final double since = islands - last.get(find.value());
        return since * since;
    }

    /** The chance of each of {@code finds} to be the next one, in the order of their names. Together they make 1. */
    public Map<Id, Double> chances(Collection<Id> finds) {
        final List<Id> all = finds.stream().sorted(Comparator.comparing(Id::value)).toList();
        final Map<Id, Double> weights = new LinkedHashMap<>();
        all.forEach(find -> weights.put(find, weight(find)));
        final double total = weights.values().stream().mapToDouble(w -> w).sum();
        if (total == 0) {
            weights.replaceAll((find, w) -> 1.0 / all.size());
            return weights;
        }
        weights.replaceAll((find, w) -> w / total);
        final Optional<Id> first = all.stream().filter(find -> weights.get(find) > MOST).findFirst();
        if (first.isPresent() && all.size() > 1) {
            final double rest = 1 - weights.get(first.get());
            weights.replaceAll((find, w) -> find.equals(first.get()) ? MOST
                    : rest > 0 ? w / rest * (1 - MOST) : (1 - MOST) / (all.size() - 1));
        }
        return weights;
    }

    /** The find that {@code roll}, a number from 0 to 1, falls on. {@code finds} may not be empty. */
    public Id pick(Collection<Id> finds, double roll) {
        double left = roll;
        Id at = Id.of("");
        for (final Map.Entry<Id, Double> chance : chances(finds).entrySet()) {
            if (chance.getValue() > 0) {
                at = chance.getKey();
                left -= chance.getValue();
            }
            if (left < 0) {
                break;
            }
        }
        return at;
    }
}
