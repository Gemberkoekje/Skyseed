package dev.gemberkoekje.skyseed.worldgen.find;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.SkyseedCommonConfig;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * Gives new islands something to find (SURPRISEPLAN part A). Which one comes is a matter of chance, but of a chance the
 * world has a say in: see {@link FindMemory}. A find that has no room on the island is passed over and keeps its chance for
 * the next throw.
 *
 * <p>It has dice of its own, thrown after the island is planned. So an island is the same to the last block as it would be
 * without its find, apart from the ground the find stands on.
 */
public final class Finds {
    private static final String LARGE = "_large";
    private static final String HUGE = "huge_";
    /** Islands that only exist for testing: a folder of them, and one in the debug seed's menu. */
    private static final String TEST_ISLANDS = "gametest/";
    private static final String STREET_TEST = "debug_streets";
    /** How often a find may try another design or version to fit, if it was asked for or if nothing else fits either. */
    private static final int TRIES = 12;
    /** How many of the new islands get something to find: few enough that it stays special. */
    public static final float CHANCE = 1 / 3f;

    private Finds() {}

    /** The island a find goes on. {@code theme} is its id, {@code island} what it says. */
    public record Where(Id theme, IslandTheme island, Holder<Biome> biome, BlockPos center) {

        /** The kind of island without its size: {@code forest} for the Large and the Huge Forest too. */
        public String terrain() {
            return Finds.terrain(theme);
        }

    }

    /**
     * Whether {@code find} belongs on this kind of island, whatever the biome. An island that is about its building, its
     * shaft or its portal only gets something tiny.
     */
    public static boolean belongs(Find find, Id theme, IslandTheme island) {
        final boolean aboutSomethingElse = island.jigsaw().isPresent() || island.ladderShaft().isPresent() || island.twin().isPresent();
        // There is no room beside the path of a bridge.
        return island.bridge().isEmpty() && !theme.path().startsWith(TEST_ISLANDS) && !theme.path().equals(STREET_TEST)
                && Find.isOn(find.terrains(), terrain(theme)) && (find.size() == Find.Size.TINY || !aboutSomethingElse);
    }

    static String terrain(Id theme) {
        final String path = theme.path();
        return path.startsWith(HUGE) ? path.substring(HUGE.length())
                : path.endsWith(LARGE) ? path.substring(0, path.length() - LARGE.length()) : path;
    }

    /** Every find there is, also those whose mods are missing, by id. */
    public static Map<Id, Find> all(RegistryAccess access) {
        final Registry<Find> registry = Lookup.registry(access, SkyseedRegistries.FIND);
        final Map<Id, Find> out = new TreeMap<>(Comparator.comparing(Id::value));
        registry.forEach(find -> out.put(Id.of(String.valueOf(registry.getKey(find))), find));
        return out;
    }

    /** Whether there is a find with this id, and the mods it needs. */
    public static boolean exists(RegistryAccess access, Id id) {
        return Optional.ofNullable(all(access).get(id)).filter(Find::requiresPresent).isPresent();
    }

    /** What can come here by chance, whether or not there is room for it. */
    public static Map<Id, Find> candidates(ServerLevel level, Where where) {
        final Map<Id, Find> out = all(level.registryAccess());
        final String dim = Lookup.dimensionId(level.dimension());
        out.values().removeIf(find -> !find.requiresPresent() || !belongs(find, where.theme(), where.island())
                || !find.fits(where.biome(), dim));
        return out;
    }

    /**
     * The planned island of a seed that was just thrown, one in three with something to find on it. If it came by chance, the world
     * remembers it from now on, so call this only for an island that really grows.
     *
     * @param wish the id of the find a debug seed asks for, {@link DebugForce#NO_FIND}, or empty for whatever comes. A wish
     *             may be one that never comes here by itself, and the world doesn't remember it
     * @param free whether a block of the world is still free
     */
    public static IslandPlan forThrow(ServerLevel level, IslandPlan plan, Where where, String wish, Predicate<BlockPos> free) {
        if (wish.equals(DebugForce.NO_FIND)) {
            return plan;
        }
        if (wish.isEmpty() && !SkyseedCommonConfig.finds()) {
            return plan;
        }
        try {
            if (!wish.isEmpty()) {
                return wished(level, plan, where, Id.of(wish), level.getRandom().nextLong(), free);
            }
            if (!comesTo(level, where.center())) {
                return plan;
            }
            final SkyseedWorldData data = SkyseedWorldData.get(level.getServer());
            final IslandPlan out = byChance(level, plan, where, data.finds(), free);
            data.setFinds(known(level, data.finds()).after(out.finds().stream().map(placed -> placed.site().find()).toList()));
            return out;
        } catch (RuntimeException | LinkageError e) {
            // Such as a pack's own find with a mistake in it. The island is worth more than what there is to find on it.
            Skyseed.LOGGER.error("[skyseed] could not put anything to find on {} at {}", where.theme(), where.center().toShortString(), e);
            return plan;
        }
    }

    /** Whether an island at {@code center} gets something to find by itself, if there is room. */
    public static boolean comesTo(ServerLevel level, BlockPos center) {
        return IslandDice.at(level, center, "find").nextFloat() < CHANCE;
    }

    /** {@code memory} with every find in it that could ever come with the mods there are now. */
    static FindMemory known(ServerLevel level, FindMemory memory) {
        return memory.knowing(all(level.registryAccess()).entrySet().stream()
                .filter(find -> find.getValue().requiresPresent()).map(Map.Entry::getKey).toList());
    }

    /**
     * The island with one more find, one that {@code memory} makes likely. Changes nothing but the plan. For another find on
     * the same island, call it again with the island it gives back and a memory that knows of the first.
     */
    public static IslandPlan byChance(ServerLevel level, IslandPlan plan, Where where, FindMemory memory, Predicate<BlockPos> free) {
        final FindMemory now = known(level, memory);
        final Map<Id, Find> all = candidates(level, where);
        if (all.isEmpty()) {
            return plan;
        }
        final RandomSource dice = RandomSource.create(level.getSeed()
                ^ where.center().asLong() * 0x9E3779B97F4A7C15L ^ (now.islands() + 1) * 0xC2B2AE3D27D4EB4FL ^ plan.finds().size() * 0x165667B19E3779F9L);
        final FindPlanner planner = new FindPlanner(level, plan, where.terrain(), where.biome());
        // Each of them once, as it happens to come. On a small, full island only a narrow version of something may fit, so if
        // nothing did they all get another turn.
        for (final int tries : new int[]{1, TRIES}) {
            final Map<Id, Find> left = new LinkedHashMap<>(all);
            while (!left.isEmpty()) {
                final Id id = now.pick(left.keySet(), dice.nextDouble());
                final Find find = left.remove(id);
                final Optional<FindSite> site = site(planner, id, find, dice, tries, free);
                if (site.isPresent()) {
                    return planner.add(find, site.get());
                }
            }
        }
        return plan;
    }

    /** The island with the find {@code id} on it as well, if there is such a find and it fits. */
    public static IslandPlan wished(ServerLevel level, IslandPlan plan, Where where, Id id, long seed, Predicate<BlockPos> free) {
        final Optional<Find> find = Optional.ofNullable(all(level.registryAccess()).get(id));
        final FindPlanner planner = new FindPlanner(level, plan, where.terrain(), where.biome());
        final RandomSource dice = RandomSource.create(seed);
        return find.flatMap(it -> site(planner, id, it, dice, TRIES, free)).map(site -> planner.add(find.get(), site)).orElse(plan);
    }

    /** Where {@code find} fits, in the first of {@code tries} versions of it that does. */
    private static Optional<FindSite> site(FindPlanner planner, Id id, Find find, RandomSource dice, int tries, Predicate<BlockPos> free) {
        Optional<FindSite> site = Optional.empty();
        for (int i = 0; i < tries && site.isEmpty(); i++) {
            site = planner.site(id, find, dice.nextLong(), free);
        }
        return site;
    }

    /**
     * The island with a find it had before, to the last block. Without it if there is no such find any more. If it had more
     * than one they have to come back in the same order.
     */
    public static IslandPlan again(ServerLevel level, IslandPlan plan, Where where, FindSite site) {
        return Optional.ofNullable(all(level.registryAccess()).get(site.find()))
                .map(find -> new FindPlanner(level, plan, where.terrain(), where.biome()).add(find, site)).orElse(plan);
    }
}
