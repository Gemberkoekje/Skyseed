package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.worldgen.theme.IntRange;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The small buildings that come along with a small one on a huge island, so that a huge seed always pays off. All of them are
 * different, and each gets a place of its own ({@link BuildingSpot#besides}). One that finds none stays away, and the next one is tried.
 *
 * @param choices what may come, in the order in which it is tried
 * @param most    how many of them come, if there is room
 */
record Company(List<RareStructure> choices, int most) {
    static final Company NONE = new Company(List.of(), 0);

    /**
     * Who comes along with {@code first}.
     *
     * @param together how many small buildings there are on such an island, the first one included
     * @param fitting  what can come here
     */
    static Company of(RareStructure first, IntRange together, List<RareStructure> fitting, BuildingMemory memory, RandomSource dice) {
        if (first.isBig() || first.twin().isPresent()) {
            return NONE;
        }
        final int most = together.sample(dice) - 1;
        final Set<String> kinds = new HashSet<>(Set.of(BuildingMemory.kind(first.jigsaw().pool())));
        final List<RareStructure> left = new ArrayList<>(fitting.stream()
                .filter(one -> !one.isBig() && one.explorable() && one.twin().isEmpty() && BuildingSpot.mayMove(one.jigsaw())).toList());
        final List<RareStructure> choices = new ArrayList<>();
        while (true) {
            left.removeIf(one -> kinds.contains(BuildingMemory.kind(one.jigsaw().pool())));
            if (left.isEmpty()) {
                return new Company(List.copyOf(choices), most);
            }
            final RareStructure next = left.get(BuildingMemory.pick(memory.weights(left, one -> Math.max(1, one.weight())), dice.nextFloat()));
            kinds.add(BuildingMemory.kind(next.jigsaw().pool()));
            choices.add(next);
        }
    }

    /** The buildings with these {@code pools}, for an island that was planned before. One that isn't there any more is left out. */
    static Company again(List<RareStructure> all, List<String> pools) {
        final List<RareStructure> choices = pools.stream().flatMap(pool -> all.stream().filter(one -> one.jigsaw().pool().value().equals(pool)).limit(1)).toList();
        return new Company(choices, choices.size());
    }
}
