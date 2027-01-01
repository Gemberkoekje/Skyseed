package dev.gemberkoekje.skyseed.gametest_common;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.compat.SleepingBags;
import dev.gemberkoekje.skyseed.entity.IslandSeedEntity;
import dev.gemberkoekje.skyseed.registry.ModEntities;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.registry.ThemeScanner;
import dev.gemberkoekje.skyseed.worldgen.CrashRecovery;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.find.Find;
import dev.gemberkoekje.skyseed.worldgen.find.FindMemory;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Tests of the small things to find on an island, and of the chance of a rare building (SURPRISEPLAN). Written once for
 * both Minecraft versions, see {@link WorldRules#TESTS}. A new find needs no test of its own: whatever has a file in
 * {@code data/skyseed/skyseed/find/} is grown on every kind of island it belongs on.
 */
final class FindRules {
    private static final String OVERWORLD = "minecraft:overworld";
    /** The islands of the normal size without a building of their own, with a biome that suits them. */
    private static final Map<String, String> TERRAINS = new LinkedHashMap<>();
    static {
        TERRAINS.put("forest", "minecraft:forest");
        TERRAINS.put("meadow", "minecraft:plains");
        TERRAINS.put("rocky", "minecraft:windswept_hills");
        TERRAINS.put("desert", "minecraft:desert");
        TERRAINS.put("badlands", "minecraft:badlands");
        TERRAINS.put("frozen", "minecraft:snowy_plains");
        TERRAINS.put("aquatic", "minecraft:ocean");
        TERRAINS.put("lush", "minecraft:jungle");
        TERRAINS.put("mushroom", "minecraft:mushroom_fields");
        TERRAINS.put("ancient", "minecraft:dark_forest");
    }

    /**
     * What no find may hold or be made of: diamonds and what is beyond them, emeralds (one makes a Hamlet seed), everything from the Nether and the End, and the
     * things of other mods that a player has to work for.
     */
    private static final Pattern STEP_UP = Pattern.compile("diamond|emerald|netherite|ancient_debris|nether|blaze|ghast|quartz|glowstone"
            + "|shroomlight|soul_|crimson|warped|piglin|ender|(?<![a-z])end_|shulker|elytra|chorus|purpur|obsidian|beacon|conduit|totem|trident"
            + "|spawner|vault|enchant|experience_bottle|sky_stone|_press$|essence|upgrade_orb|steel|waystone|certus|fluix");
    /** White stone to build with. It comes from the Nether, but nothing at all can be made from it but more white stone. Quark cuts it upright too. */
    private static final Set<String> ONLY_TO_LOOK_AT = Set.of("minecraft:quartz_pillar", "minecraft:chiseled_quartz_block",
            "minecraft:quartz_stairs", "minecraft:quartz_slab", "quark:quartz_vertical_slab");
    private static final Pattern ITEM = Pattern.compile("\"name\":\\s*\"([a-z0-9_.-]+:[a-z0-9_./-]+)\"");

    /** What the first islands give anybody: wood, stone, the ordinary ores, animals and plants. */
    private static final Set<String> FIRST_ISLANDS = Stream.of("oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log", "dark_oak_log",
            "dirt", "grass_block", "sand", "red_sand", "gravel", "clay_ball", "cobblestone", "stone", "andesite", "diorite", "granite",
            "cobbled_deepslate", "flint", "coal", "raw_iron", "raw_copper", "raw_gold", "redstone", "lapis_lazuli", "string", "leather",
            "feather", "white_wool", "egg", "bone", "rotten_flesh", "gunpowder", "slime_ball", "ink_sac", "wheat", "wheat_seeds", "carrot",
            "potato", "beetroot", "sugar_cane", "melon_slice", "pumpkin", "cactus", "kelp", "vine", "moss_block", "honeycomb", "honey_bottle",
            "poppy", "dandelion", "cornflower", "allium", "lily_of_the_valley", "red_mushroom", "brown_mushroom", "water_bucket", "milk_bucket",
            "snowball", "ice", "terracotta", "sweet_berries", "cocoa_beans", "bamboo", "apple").map(item -> "minecraft:" + item)
            .collect(Collectors.toUnmodifiableSet());

    /** Kinds of ground and wood that the biomes of {@link #TERRAINS} don't show on an island that suits another one. */
    private static final List<String> OTHER_BIOMES = List.of("minecraft:taiga", "minecraft:birch_forest", "minecraft:dark_forest",
            "minecraft:cherry_grove", "minecraft:jungle", "minecraft:savanna", "minecraft:desert", "minecraft:mushroom_fields");

    private FindRules() {}

    /** The tests by their names, with one for every find. */
    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("the_chance_of_a_building_grows_along", FindRules::theChanceOfABuildingGrowsAlong);
        out.put("nobody_can_tell_which_find_comes", FindRules::nobodyCanTellWhichFindComes);
        out.put("every_throw_brings_a_find", FindRules::everyThrowBringsAFind);
        out.put("the_world_remembers_its_finds", FindRules::theWorldRemembersItsFinds);
        out.put("a_find_survives_a_crash", FindRules::aFindSurvivesACrash);
        out.put("no_find_is_a_step_up", FindRules::noFindIsAStepUp);
        out.put("a_camp_has_a_bed_that_stays", FindRules::aCampHasABedThatStays);
        out.put("a_building_and_a_find_keep_apart", FindRules::aBuildingAndAFindKeepApart);
        out.putAll(LivingFindRules.tests());
        out.putAll(PastimeFindRules.tests());
        out.putAll(HomelyFindRules.tests());
        out.putAll(QuietFindRules.tests());
        out.putAll(ForestFindRules.tests());
        out.putAll(MeadowFindRules.tests());
        out.putAll(RockyFindRules.tests());
        int n = 0;
        for (final String find : names()) {
            final int place = 100 + n++; // more finds come all the time, and other tests have the places up to 45
            out.put("find_" + find.replace('/', '_') + "_fits_everywhere", helper -> fitsEverywhere(helper, find));
            out.put("find_" + find.replace('/', '_') + "_stands_well", helper -> standsWell(helper, find, place));
        }
        return out;
    }

    private static Set<String> names() {
        try {
            return ThemeScanner.files("find").keySet();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static Finds.Where where(ServerLevel level, String theme, String biome, BlockPos center) {
        final Id id = Id.of("skyseed:" + theme);
        return new Finds.Where(id, Themes.resolve(level.registryAccess(), id), Lookup.biomeHolder(level.registryAccess(), Id.of(biome)), center);
    }

    static Find find(ServerLevel level, String name) {
        return Finds.all(level.registryAccess()).get(Id.of("skyseed:" + name));
    }

    // --- How often something comes -----------------------------------------------------------------------------------

    public static void theChanceOfABuildingGrowsAlong(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        // Every different building adds 1.5%, from 5% up to 20%.
        final List<RareStructure> all = Themes.resolve(level.registryAccess(), Id.of("skyseed:huge_rocky")).rareStructures();
        final List<RareStructure> different = new ArrayList<>();
        final Set<Id> pools = new HashSet<>();
        all.stream().filter(rare -> pools.add(rare.jigsaw().pool())).forEach(different::add);
        helper.assertTrue(different.size() >= 14, "the test needs an island with many buildings");
        final Map<Integer, Float> expected = Map.of(0, 0.05f, 2, 0.05f, 4, 0.06f, 7, 0.105f, 11, 0.165f, 14, 0.2f);
        expected.forEach((count, chance) -> helper.assertTrue(
                Math.abs(IslandGenerator.buildingChance(0.05f, different.subList(0, count)) - chance) < 0.0001f,
                count + " buildings give a chance of " + IslandGenerator.buildingChance(0.05f, different.subList(0, count))));
        helper.assertTrue(IslandGenerator.buildingChance(0.05f, List.of(different.get(0), different.get(0))) == 0.05f
                && IslandGenerator.buildingChance(1f, different) == 1f, "a theme that asks for more should get it");

        // And the islands keep to it: as many buildings in 500 throws as the chance says, give or take.
        final IslandTheme rocky = Themes.resolve(level.registryAccess(), Id.of("skyseed:rocky"));
        final var biome = Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains"));
        final float chance = IslandGenerator.buildingChance(level, rocky, biome);
        int came = 0;
        for (int n = 0; n < 500; n++) {
            came += IslandGenerator.planIsland(level, new BlockPos(0, 120, 0), rocky, biome, RandomSource.create(n * 7919L)).building().isPresent() ? 1 : 0;
        }
        final double spread = Math.sqrt(500 * chance * (1 - chance));
        helper.assertTrue(Math.abs(came - 500 * chance) < 4 * spread, came + " buildings in 500 throws, with a chance of " + chance);
        helper.succeed();
    }

    public static void nobodyCanTellWhichFindComes(GameTestHelper helper) {
        final List<Id> first = ids(0, 12);
        final List<Id> all = ids(0, 14);
        final RandomSource dice = RandomSource.create(42);
        FindMemory memory = FindMemory.EMPTY.knowing(first);
        final Map<Id, Integer> count = new TreeMap<>(Comparator.comparing(Id::value));
        double before = 0;
        for (int n = 0; n < 400; n++) {
            final List<Id> now = n < 200 ? first : all;
            memory = memory.knowing(now);
            final Map<Id, Double> chances = memory.chances(now);
            final double most = chances.values().stream().mapToDouble(c -> c).max().orElseThrow();
            final double sum = chances.values().stream().mapToDouble(c -> c).sum();
            helper.assertTrue(Math.abs(sum - 1) < 1e-9 && most <= 0.5 + 1e-9, "throw " + n + " has the chances " + chances);
            if (n == 200) { // two that came with an update take their turn among the others
                helper.assertTrue(chances.get(all.get(13)) < 0.05, "a find that was just added has a chance of " + chances.get(all.get(13)));
                before = chances.get(all.get(13));
            } else if (n > 200 && !count.containsKey(all.get(13)) && n < 206) {
                helper.assertTrue(chances.get(all.get(13)) > before, "the chance of what didn't come should grow");
                before = chances.get(all.get(13));
            }
            final Id came = memory.pick(now, dice.nextDouble());
            memory = memory.after(List.of(came));
            count.merge(came, 1, Integer::sum);
            helper.assertTrue(memory.chances(now).get(came) == 0, "the same find can come twice in a row");
        }
        helper.assertTrue(count.size() == 14 && count.values().stream().allMatch(c -> c >= 10), "some finds hardly ever come: " + count);
        // A few finds leave little choice, but never none and never certainty.
        for (int size = 1; size <= 3; size++) {
            FindMemory few = FindMemory.EMPTY.knowing(ids(0, size));
            for (int n = 0; n < 50; n++) {
                final Map<Id, Double> chances = few.chances(ids(0, size));
                helper.assertTrue(size == 1 || chances.values().stream().allMatch(c -> c <= 0.5 + 1e-9), size + " finds have the chances " + chances);
                few = few.after(List.of(few.pick(ids(0, size), dice.nextDouble())));
            }
        }
        helper.succeed();
    }

    private static List<Id> ids(int from, int to) {
        final List<Id> out = new ArrayList<>();
        for (int n = from; n < to; n++) {
            out.add(Id.of("test:find_" + (char) ('a' + n)));
        }
        return out;
    }

    public static void everyThrowBringsAFind(GameTestHelper helper) {
        // 300 throws of every island there is except the huge ones, with one memory.
        final ServerLevel level = helper.getLevel();
        final List<String[]> throwable = new ArrayList<>();
        TERRAINS.forEach((theme, biome) -> throwable.add(new String[]{theme, biome}));
        Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME).keySet().stream().map(key -> Id.of(key.toString()))
                .filter(theme -> !TERRAINS.containsKey(theme.path()) && !theme.path().startsWith("huge_"))
                .sorted(Comparator.comparing(Id::value)).forEach(theme -> {
                    final IslandTheme island = Themes.resolve(level.registryAccess(), theme);
                    if (island.baseValidIn(OVERWORLD) && !Finds.candidates(level, where(level, theme.path(), "minecraft:plains", BlockPos.ZERO)).isEmpty()) {
                        throwable.add(new String[]{theme.path(), TERRAINS.getOrDefault(theme.path().replace("_large", ""), "minecraft:plains")});
                    }
                });
        FindMemory memory = FindMemory.EMPTY;
        final Map<String, Integer> count = new TreeMap<>();
        final List<String> none = new ArrayList<>();
        for (int n = 0; n < 300; n++) {
            final String[] island = throwable.get(n % throwable.size());
            final BlockPos center = WorldRules.farAway(helper, 10).offset(n * 16, 0, 0);
            final IslandPlan plan = Finds.byChance(level, WorldRules.plan(level, island[0], island[1], center),
                    where(level, island[0], island[1], center), memory, p -> true);
            if (plan.finds().isEmpty()) {
                none.add(island[0] + " (throw " + n + ")");
                continue;
            }
            final Id came = plan.finds().get(0).site().find();
            memory = memory.knowing(Finds.all(level.registryAccess()).keySet()).after(List.of(came));
            count.merge(came.path(), 1, Integer::sum);
        }
        // The smallest and fullest islands, where only a narrow version of something fits.
        for (int n = 0; n < 800; n++) {
            final String island = List.of("poultry", "ladder_small", "pasture", "stable").get(n % 4);
            final BlockPos center = WorldRules.farAway(helper, 10).offset(n * 16, 0, 16);
            if (Finds.byChance(level, WorldRules.plan(level, island, "minecraft:plains", center), where(level, island, "minecraft:plains", center),
                    memory, p -> true).finds().isEmpty()) {
                none.add(island + " (full, " + n + ")");
            }
        }
        Skyseed.LOGGER.info("[skyseed] 300 throws of {} islands brought {}", throwable.size(), count);
        helper.assertTrue(none.isEmpty(), none.size() + " throws brought nothing to find: " + none);
        final long finds = Finds.all(level.registryAccess()).values().stream().filter(Find::requiresPresent).count();
        helper.assertTrue(count.size() >= finds * 3 / 4, "only these came: " + count);
        helper.succeed();
    }

    public static void theWorldRemembersItsFinds(GameTestHelper helper) {
        // A real throw: the seed grows an island with a find, and only then the world remembers it.
        final ServerLevel level = helper.getLevel();
        final SkyseedWorldData data = SkyseedWorldData.get(level.getServer());
        // Only one island in three gets one, so first past those without, and they change nothing.
        final BlockPos far = WorldRules.farAway(helper, 11);
        final BlockPos without = IntStream.range(0, 100).mapToObj(n -> far.offset(0, 0, -n)).filter(at -> !Finds.comesTo(level, at)).findFirst().orElseThrow();
        final FindMemory first = data.finds();
        throwSeed(level, "skyseed:forest", without, DebugForce.NONE);
        helper.assertTrue(data.finds().equals(first), "an island without a find changed what the world remembers");
        final BlockPos center = IntStream.range(0, 100).mapToObj(n -> far.offset(0, 0, 200 + n)).filter(at -> Finds.comesTo(level, at)).findFirst().orElseThrow();
        final int before = data.finds().islands();
        throwSeed(level, "skyseed:forest", center, DebugForce.NONE);
        helper.assertTrue(data.finds().islands() == before + 1, "the world didn't notice the find");
        helper.assertTrue(data.finds().last().containsValue(before + 1), "the world forgot which find it was: " + data.finds());
        // What a debug seed asks for says nothing about the game, so it doesn't count.
        final FindMemory now = data.finds();
        for (final String wish : List.of("skyseed:lantern_post", DebugForce.NO_FIND)) {
            throwSeed(level, "skyseed:forest", center.offset(0, 0, 60 * (wish.length() + 4)), new DebugForce(DebugForce.NO_BUILDING, false, DebugForce.REAL_HEIGHT, wish));
            helper.assertTrue(data.finds().equals(now), "a debug seed changed what comes next: " + data.finds());
        }
        helper.succeed();
    }

    static void throwSeed(ServerLevel level, String theme, BlockPos at, DebugForce force) {
        final IslandSeedEntity seed = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
        seed.setTheme(Id.of(theme));
        seed.setForce(force);
        seed.setPos(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);
        seed.setNoGravity(true);
        for (int tick = 0; tick < 100 && !seed.isRemoved(); tick++) { // nobody is near, so it doesn't tick by itself
            seed.tickCount++;
            seed.tick();
        }
    }

    // --- Saving -----------------------------------------------------------------------------------------------------

    public static void aFindSurvivesACrash(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final SkyseedWorldData data = new SkyseedWorldData();
        final Map<String, IslandPlan> plans = new HashMap<>();
        final Set<String> wrong = new TreeSet<>();
        int buildings = 0;
        int two = 0;
        for (int n = 0; n < 40; n++) {
            final BlockPos center = WorldRules.farAway(helper, 12).offset(0, 0, n * 64);
            final String island = n % 2 == 0 ? "rocky" : "forest_large";
            final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + island));
            final DebugForce force = n < 4 ? DebugForce.rare(0) : DebugForce.NONE;
            final IslandPlan bare = IslandGenerator.planIsland(level, center, theme, Lookup.biomeHolder(level.registryAccess(),
                    Id.of("minecraft:plains")), IslandDice.at(level, center), force);
            final Finds.Where where = where(level, island, "minecraft:plains", center);
            FindMemory memory = data.finds().knowing(Finds.all(level.registryAccess()).keySet());
            IslandPlan plan = bare;
            for (int find = 0; find <= n % 4 / 2; find++) { // some with two finds, for a throw never brings more than one yet
                plan = Finds.byChance(level, plan, where, memory, p -> true);
                memory = memory.after(plan.finds().stream().map(it -> it.site().find()).toList());
            }
            two += plan.finds().size() == 2 ? 1 : 0;
            keepApart(level, plan).forEach(fault -> wrong.add(island + ": " + fault));
            buildings += plan.building().isPresent() ? 1 : 0;
            final PendingIsland growing = PendingIsland.fresh(OVERWORLD, "skyseed:" + island, center, "minecraft:plains", force).of(plan);
            helper.assertTrue(!growing.finds().isEmpty() && growing.building().isPresent(), "the island doesn't say what it got");
            data.putPendingIsland(growing.withProgress(n, 0, 0, 0, 0));
            data.setFinds(memory);
            plans.put(growing.key(), plan);
        }
        helper.assertTrue(buildings >= 4 && two >= 8, "the test needs islands with a building and with two finds: " + buildings + ", " + two);
        helper.assertTrue(wrong.isEmpty(), "wrong with two finds on one island: " + wrong);

        final SkyseedWorldData loaded = savedAndLoaded(level, data);
        helper.assertTrue(loaded.finds().equals(data.finds()), "the world remembers " + loaded.finds() + " and not " + data.finds());
        helper.assertTrue(loaded.pendingIslands().size() == plans.size(), "only " + loaded.pendingIslands().size() + " islands came back");
        for (final PendingIsland growing : loaded.pendingIslands()) {
            final IslandPlan again = CrashRecovery.replan(level, growing).orElseThrow();
            final IslandPlan first = plans.get(growing.key());
            helper.assertTrue(again.blocks().equals(first.blocks()) && again.scatterPositions().equals(first.scatterPositions())
                    && again.building().equals(first.building()), "the island at " + growing.key() + " comes back different");
            helper.assertTrue(again.finds().equals(first.finds()), "what is to be found at " + growing.key() + " comes back different");
        }

        // A world from before there were finds.
        final SkyseedWorldData old = savedAndLoaded(level, new SkyseedWorldData());
        helper.assertTrue(old.finds().equals(FindMemory.EMPTY), "a new world remembers " + old.finds());
        final PendingIsland plain = PendingIsland.fresh(OVERWORLD, "skyseed:forest", WorldRules.farAway(helper, 12), "", DebugForce.NONE);
        helper.assertTrue(CrashRecovery.replan(level, plain).orElseThrow().finds().isEmpty(), "an island from before got a find it never had");
        helper.succeed();
    }

    /** The world's data as it comes back from the disk. If no island is growing: as from a world without any memory. */
    static SkyseedWorldData savedAndLoaded(ServerLevel level, SkyseedWorldData data) {
        //? if >=26.1.2 {
        /*final var saved = SkyseedWorldData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        if (data.pendingIslands().isEmpty()) {
            ((CompoundTag) saved).remove("Finds");
            ((CompoundTag) saved).remove("Buildings");
        }
        return SkyseedWorldData.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();*/
        //?} else {
        final CompoundTag saved = data.save(new CompoundTag(), level.registryAccess());
        if (data.pendingIslands().isEmpty()) {
            saved.remove("Finds");
            saved.remove("Buildings");
        }
        return SkyseedWorldData.load(saved, level.registryAccess());
        //?}
    }

    // --- What a find is made of -------------------------------------------------------------------------------------

    public static void noFindIsAStepUp(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var files = level.getServer().getResourceManager();
        final Set<String> wrong = new TreeSet<>();
        final Set<String> used = new HashSet<>();
        final List<Recipe> recipes = recipes(level);
        final Set<String> without = makeable(recipes, FIRST_ISLANDS);
        try {
            for (final Map.Entry<Id, Find> entry : Finds.all(level.registryAccess()).entrySet()) {
                final Find find = entry.getValue();
                final Set<String> names = new TreeSet<>();
                for (final Find.Design design : find.designs()) {
                    final Id id = design.structure();
                    final Optional<Resource> file = files.getResource(Ids.parse(id.namespace() + ":structure/" + id.path() + ".nbt"));
                    if (file.isEmpty()) {
                        wrong.add(entry.getKey() + " has no file " + id);
                        continue;
                    }
                    used.add(id.path());
                    try (InputStream in = file.get().open()) {
                        final String nbt = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()).toString();
                        final Matcher blocks = Pattern.compile("Name:\\s*\"([^\"]+)\"").matcher(nbt);
                        while (blocks.find()) {
                            names.add(blocks.group(1));
                            if (!blocks.group(1).startsWith("minecraft:")) {
                                wrong.add(id + " holds a block of a mod: " + blocks.group(1) + ". Swap it in the find's own file");
                            }
                        }
                        final Matcher tables = Pattern.compile("LootTable:\\s*\"([^\"]+)\"").matcher(nbt);
                        while (tables.find()) {
                            names.addAll(items(level, Id.of(tables.group(1)), wrong));
                        }
                        final Matcher sherds = Pattern.compile("\"(minecraft:[a-z_]+_pottery_sherd)\"").matcher(nbt); // a pot falls apart into these
                        while (sherds.find()) {
                            names.addAll(List.of(sherds.group(1), "minecraft:brick"));
                        }
                        final Matcher worn = Pattern.compile("\\bid:\\s*\"([^\"]+)\"").matcher(nbt); // and what an armour stand has
                        while (worn.find()) {
                            if (Lookup.hasItem(Id.of(worn.group(1)))) {
                                names.add(worn.group(1));
                            }
                        }
                    }
                }
                find.vary().forEach(part -> part.forEach(version -> version.swap().forEach((from, to) -> {
                    if (from.path().startsWith("chests/")) {
                        names.addAll(itemsOf(level, to, wrong));
                        return;
                    }
                    names.add(to.value());
                    if (!to.namespace().equals("minecraft") && !find.requires().contains(to.namespace()) && !Lookup.modLoaded(to.namespace())
                            && Lookup.hasBlock(to)) {
                        wrong.add(entry.getKey() + " swaps in " + to + " without its mod");
                    }
                    if ((to.namespace().equals("minecraft") || Lookup.modLoaded(to.namespace())) && !Lookup.hasBlock(to)) {
                        wrong.add(entry.getKey() + " swaps in " + to + ", which doesn't exist");
                    }
                })));
                names.stream().filter(FindRules::isStepUp).forEach(name -> wrong.add(entry.getKey() + " has " + name));
                if (names.contains("minecraft:lightning_rod")) { // it looks like the end of a telescope, but wooden islands burn
                    wrong.add(entry.getKey() + " attracts lightning");
                }
                final Set<String> with = new TreeSet<>(names);
                with.addAll(FIRST_ISLANDS);
                final List<String> more = makeable(recipes, with).stream().filter(item -> !without.contains(item)).toList();
                more.stream().filter(FindRules::isStepUp)
                        .forEach(item -> wrong.add("with " + entry.getKey() + " you can make " + item));
                // Lucky is fine, but whoever adds a find should know which seeds it brings within reach.
                Skyseed.LOGGER.info("[skyseed] with {} you can also make the seeds {}", entry.getKey(),
                        more.stream().filter(item -> item.startsWith("skyseed:")).toList());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        files.listResources("structure/find", id -> id.getNamespace().equals("skyseed")).keySet().stream()
                .map(id -> id.getPath().substring("structure/".length(), id.getPath().length() - ".nbt".length()))
                .filter(path -> !used.contains(path)).forEach(path -> wrong.add("nothing uses the file " + path));
        // The sum must be able to find something: with a diamond you can make a diamond pickaxe.
        final Set<String> diamond = new TreeSet<>(FIRST_ISLANDS);
        diamond.add("minecraft:diamond");
        helper.assertTrue(without.contains("minecraft:iron_pickaxe") && !without.contains("minecraft:diamond_pickaxe")
                && makeable(recipes, diamond).contains("minecraft:diamond_pickaxe"), "the sum of what you can make is wrong: " + without);
        helper.assertTrue(!used.isEmpty() && wrong.isEmpty(), "wrong with the finds: " + wrong);
        helper.succeed();
    }

    /** What it takes to make something: for every part the items that will do. A part that can't be read counts as there. */
    private record Recipe(String result, List<Set<String>> parts) {}

    private static List<Recipe> recipes(ServerLevel level) {
        final List<Recipe> out = new ArrayList<>();
        level.getServer().getResourceManager().listResources("recipe", id -> id.getPath().endsWith(".json")).forEach((id, file) -> {
            try (Reader in = file.openAsReader()) {
                final JsonObject json = JsonParser.parseReader(in).getAsJsonObject();
                final Set<String> result = json.has("result") ? options(json.get("result")) : Set.of();
                final List<Set<String>> parts = new ArrayList<>();
                if (json.has("key")) {
                    json.getAsJsonObject("key").entrySet().forEach(part -> parts.add(options(part.getValue())));
                }
                if (json.has("ingredients") && json.get("ingredients").isJsonArray()) {
                    json.getAsJsonArray("ingredients").forEach(part -> parts.add(options(part)));
                }
                Stream.of("ingredient", "input", "template", "base", "addition").filter(json::has).forEach(part -> parts.add(options(json.get(part))));
                parts.removeIf(Set::isEmpty);
                if (!result.isEmpty() && !parts.isEmpty()) {
                    out.add(new Recipe(result.iterator().next(), parts));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        return out;
    }

    /** The items a part of a recipe names, by themselves or with a tag. The two versions of Minecraft write them differently. */
    private static Set<String> options(JsonElement part) {
        final Set<String> out = new HashSet<>();
        if (part.isJsonArray()) {
            part.getAsJsonArray().forEach(option -> out.addAll(options(option)));
        } else if (part.isJsonPrimitive()) {
            final String name = part.getAsString();
            out.addAll(name.startsWith("#") ? tagged(name.substring(1)) : Set.of(name));
        } else if (part.isJsonObject()) {
            final JsonObject json = part.getAsJsonObject();
            Stream.of("item", "id").filter(json::has).limit(1).forEach(key -> out.addAll(options(json.get(key))));
            if (json.has("tag") && json.get("tag").isJsonPrimitive()) {
                out.addAll(tagged(json.get("tag").getAsString()));
            }
        }
        return out;
    }

    private static Set<String> tagged(String tag) {
        final Set<String> out = new HashSet<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, Ids.parse(tag)))
                .forEach(item -> out.add(BuiltInRegistries.ITEM.getKey(item.value()).toString()));
        return out;
    }

    /** Everything you can make from {@code start}, and from what you make of that, and so on. */
    private static Set<String> makeable(List<Recipe> recipes, Set<String> start) {
        final Set<String> out = new TreeSet<>(start);
        boolean more = true;
        while (more) {
            more = false;
            for (final Recipe recipe : recipes) {
                if (!out.contains(recipe.result()) && recipe.parts().stream().allMatch(part -> part.stream().anyMatch(out::contains))) {
                    out.add(recipe.result());
                    more = true;
                }
            }
        }
        return out;
    }

    private static boolean isStepUp(String item) {
        return STEP_UP.matcher(Id.of(item).path()).find() && !ONLY_TO_LOOK_AT.contains(item);
    }

    private static Set<String> itemsOf(ServerLevel level, Id table, Set<String> wrong) {
        try {
            return items(level, table, wrong);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Everything that can be in a chest with this loot table. */
    private static Set<String> items(ServerLevel level, Id table, Set<String> wrong) throws IOException {
        final Set<String> out = new TreeSet<>();
        final Optional<Resource> file = level.getServer().getResourceManager()
                .getResource(Ids.parse(table.namespace() + ":loot_table/" + table.path() + ".json"));
        if (file.isEmpty()) {
            wrong.add("there is no loot table " + table);
            return out;
        }
        try (InputStream in = file.get().open()) {
            final Matcher items = ITEM.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            while (items.find()) {
                out.add(items.group(1));
                if (Lookup.modLoaded(Id.of(items.group(1)).namespace()) && !Lookup.hasItem(Id.of(items.group(1)))) {
                    wrong.add(table + " has " + items.group(1) + ", which doesn't exist");
                }
            }
        }
        if (out.isEmpty()) {
            wrong.add(table + " holds nothing");
        }
        return out;
    }

    // --- Where it stands --------------------------------------------------------------------------------------------

    /** On every island it belongs on, of every size, a find has room and leaves the rest of the island as it was. */
    private static void fitsEverywhere(GameTestHelper helper, String name) {
        final ServerLevel level = helper.getLevel();
        final Find find = find(level, name);
        if (!find.requiresPresent()) {
            helper.succeed();
            return;
        }
        final BlockPos center = WorldRules.farAway(helper, 13);
        final Set<String> wrong = new TreeSet<>();
        final Map<String, String> rooms = new TreeMap<>();
        final var themes = Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME);
        for (final var key : themes.keySet()) {
            final Id theme = Id.of(key.toString());
            final IslandTheme island = Themes.resolve(level.registryAccess(), theme);
            if (!Finds.belongs(find, theme, island) || !island.baseValidIn(OVERWORLD)) {
                continue;
            }
            final String terrain = theme.path().replace("huge_", "").replace("_large", "");
            final String biome = TERRAINS.getOrDefault(terrain, "minecraft:plains");
            final int tries = TERRAINS.containsKey(theme.path()) ? 12 : island.ladderShaft().isPresent() ? 30 : 3;
            final boolean built = island.jigsaw().isPresent();
            int fits = 0;
            int ladders = 0;
            // How a building of the island's own is laid out depends on where it stands. On one and the same spot three tries
            // are really only one, so each gets another, and a full village a few more until there is room once.
            for (int n = 0; n < tries || built && fits == 0 && n < 4 * tries; n++) {
                final BlockPos spot = built ? center.offset(0, 0, 160 * n) : center;
                final IslandPlan bare = IslandGenerator.planIsland(level, spot, island, Lookup.biomeHolder(level.registryAccess(), Id.of(biome)),
                        RandomSource.create(n * 31L + theme.path().hashCode()));
                ladders += bare.blocks().stream().anyMatch(bp -> bp.state().is(Blocks.LADDER)) ? 1 : 0;
                final IslandPlan plan = Finds.wished(level, bare, where(level, theme.path(), biome, spot), Id.of("skyseed:" + name), n, p -> true);
                if (!plan.finds().isEmpty()) {
                    fits++;
                    changes(bare, plan).forEach(change -> wrong.add(theme.path() + ": " + change));
                }
            }
            rooms.put(theme.path(), fits + "/" + tries);
            if (island.ladderShaft().isPresent() && ladders < tries / 2) {
                wrong.add("only " + ladders + " ladders to keep clear of on " + theme.path());
            }
            // A small meteorite island is nearly all crater, so only something tiny is sure of a place there. On an island with
            // a building of its own or a ladder there may be no room for one of those, but there is for another: the test of
            // the throws is about that. A rare building may also take the whole middle of an island.
            final boolean ordinary = island.jigsaw().isEmpty() && island.ladderShaft().isEmpty() && island.twin().isEmpty();
            if (find.size() == Find.Size.TINY ? fits < (ordinary ? tries * 3 / 4 : 1) : TERRAINS.containsKey(terrain) && fits == 0) {
                wrong.add("room on " + theme.path() + " only " + fits + " times in " + tries);
            }
        }
        Skyseed.LOGGER.info("[skyseed] room for {}: {}", name, rooms);
        helper.assertTrue(!rooms.isEmpty() && wrong.isEmpty(), wrong.size() + " things are wrong with " + name + ": "
                + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** What a find did to an island that it shouldn't have. */
    private static Set<String> changes(IslandPlan bare, IslandPlan plan) {
        final PlacedFind find = plan.finds().get(0);
        final Map<BlockPos, BlockState> before = new HashMap<>();
        final Map<BlockPos, BlockState> after = new HashMap<>();
        bare.blocks().forEach(bp -> before.put(bp.pos(), bp.state()));
        plan.blocks().forEach(bp -> after.put(bp.pos(), bp.state()));
        final Set<String> out = new TreeSet<>();
        if (plan.blocks().size() != after.size() && bare.blocks().size() == before.size()) {
            out.add("two blocks in one place");
        }
        final Set<BlockPos> all = new HashSet<>(before.keySet());
        all.addAll(after.keySet());
        for (final BlockPos p : all) {
            final Optional<BlockState> was = Optional.ofNullable(before.get(p));
            if (was.equals(Optional.ofNullable(after.get(p)))) {
                continue;
            }
            if (was.filter(FindRules::hurts).isEmpty() && !find.box().inflatedBy(0, 100, 0).isInside(p)) {
                out.add("it changes " + was + " beside it");
            }
            if (was.filter(s -> s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES) || !s.getFluidState().isEmpty()).isPresent()) {
                out.add("it takes away " + was);
            }
        }
        before.forEach((p, state) -> {
            if (state.is(Blocks.LADDER)) {
                final BlockPos front = p.relative(state.getValue(LadderBlock.FACING));
                if (!state.equals(after.get(p)) || find.blocks().containsKey(front)) {
                    out.add("it is in the way of a ladder");
                }
            }
        });
        plan.fluidTicks().stream().filter(water -> find.blocks().keySet().stream().anyMatch(p -> p.getY() <= water.getY()
                && Math.abs(p.getX() - water.getX()) <= 1 && Math.abs(p.getZ() - water.getZ()) <= 1))
                .forEach(water -> out.add("it is in the way of a waterfall"));
        if (!after.entrySet().containsAll(find.blocks().entrySet())) {
            out.add("it isn't all there");
        }
        plan.growSpots().stream().filter(spot -> !after.containsKey(spot.pos())).forEach(spot -> out.add("a plant would grow in the air"));
        return out;
    }

    /**
     * What is wrong with where the finds of an island are. Each of them stays a block away from the others and, unless it hangs
     * below the island, from the buildings.
     */
    private static Set<String> keepApart(ServerLevel level, IslandPlan plan) {
        final Set<String> out = new TreeSet<>();
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        plan.blocks().forEach(bp -> blocks.put(bp.pos(), bp.state()));
        final List<BoundingBox> buildings = Footprint.of(level, plan).room();
        final List<BoundingBox> others = new ArrayList<>();
        for (final PlacedFind find : plan.finds()) {
            final int apart = Finds.all(level.registryAccess()).get(find.site().find()).place() == Find.Place.UNDER ? 0 : 1;
            if (Stream.concat(buildings.stream().map(box -> box.inflatedBy(apart, 0, apart)), others.stream().map(box -> box.inflatedBy(1, 0, 1)))
                    .anyMatch(box -> find.blocks().keySet().stream().anyMatch(box::isInside))) {
                out.add(find.site().find() + " is in the way of a building or another find");
            }
            if (!blocks.entrySet().containsAll(find.blocks().entrySet())) {
                out.add(find.site().find() + " isn't all there");
            }
            others.add(find.box());
        }
        return out;
    }

    /** Every rare building there is with every find that can come beside it. One pair of each island is grown for real. */
    public static void aBuildingAndAFindKeepApart(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> beside = new TreeMap<>();
        int buildings = 0;
        final Map<String, String> grown = new TreeMap<>();
        for (final String terrain : TERRAINS.keySet()) {
            for (final String theme : List.of(terrain, terrain + "_large")) {
                final BlockPos center = WorldRules.farAway(helper, 10).offset(0, 0, -800 - 96 * grown.size());
                final Finds.Where where = where(level, theme, TERRAINS.get(terrain), center);
                for (int rare = 0; rare < where.island().rareStructures().size(); rare++) {
                    final IslandPlan built = IslandGenerator.planIsland(level, center, where.island(), where.biome(),
                            RandomSource.create(rare), DebugForce.rare(rare));
                    if (built.building().isEmpty()) {
                        continue; // not in this biome, or without its mod
                    }
                    buildings++;
                    final String name = built.building().get().path() + " on " + theme;
                    boolean any = false;
                    for (final Map.Entry<Id, Find> find : Finds.candidates(level, where).entrySet()) {
                        final IslandPlan plan = Finds.wished(level, built, where, find.getKey(), rare, p -> true);
                        if (plan.finds().isEmpty()) {
                            continue;
                        }
                        any = true;
                        final PlacedFind placed = plan.finds().get(0);
                        beside.merge(find.getKey().path(), 1, Integer::sum);
                        keepApart(level, plan).forEach(fault -> wrong.add(name + ": " + fault));
                        if (!grown.containsKey(theme) && find.getValue().size() == Find.Size.MEDIUM) {
                            WorldRules.grow(helper, level, plan);
                            faults(level, find.getValue(), placed).forEach(fault -> wrong.add(name + ": " + fault));
                            grown.put(theme, find.getKey().path() + " beside " + built.building().get().path());
                        }
                    }
                    if (!any) {
                        wrong.add("no room for anything beside " + name);
                    }
                }
            }
        }
        Skyseed.LOGGER.info("[skyseed] beside {} buildings there was room for {}, and these were grown: {}", buildings, beside, grown);
        helper.assertTrue(grown.size() >= 5 && wrong.isEmpty(), grown.size() + " grown, " + wrong.size() + " things are wrong: "
                + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** Grown for real, a find is whole, stands on the ground or hangs from it, and nothing of it comes off. */
    private static void standsWell(GameTestHelper helper, String name, int place) {
        final ServerLevel level = helper.getLevel();
        final Find find = find(level, name);
        final Set<String> wrong = new TreeSet<>();
        final List<PlacedFind> grown = new ArrayList<>();
        int n = 0;
        for (final Map.Entry<String, String> terrain : TERRAINS.entrySet()) {
            // What only comes on one kind of island has to do with all the ground and the kinds of wood there are.
            final Stream<String> more = find.terrains().size() == 1 ? OTHER_BIOMES.stream() : Stream.empty();
            for (final String biome : Stream.concat(Stream.of(terrain.getValue(), "minecraft:snowy_plains"), more).toList()) {
                final BlockPos center = WorldRules.farAway(helper, place).offset(0, 0, 64 * n++);
                final Finds.Where where = where(level, terrain.getKey(), biome, center);
                if (!find.requiresPresent() || !Finds.candidates(level, where).containsKey(Id.of("skyseed:" + name))) {
                    continue;
                }
                final IslandPlan plan = Finds.wished(level, IslandGenerator.planIsland(level, center, where.island(), where.biome(),
                        RandomSource.create(n), DebugForce.NONE), where, Id.of("skyseed:" + name), n, p -> true);
                if (plan.finds().isEmpty()) {
                    continue; // that is what the other test is about
                }
                WorldRules.grow(helper, level, plan);
                grown.add(plan.finds().get(0));
                faults(level, find, plan.finds().get(0)).forEach(fault -> wrong.add(terrain.getKey() + " in " + biome + ": " + fault));
            }
        }
        if (!find.requiresPresent()) {
            helper.succeed();
            return;
        }
        helper.assertTrue(grown.size() >= 3, name + " only grew on " + grown.size() + " islands");
        grown.forEach(it -> LivingFindRules.awake(level, it.box().getCenter(), true)); // the game only shows mobs in chunks that are awake
        helper.runAfterDelay(20, () -> {
            grown.forEach(it -> {
                faults(level, find, it).forEach(fault -> wrong.add("a second later: " + fault));
                LivingFindRules.missing(level, it).forEach(fault -> wrong.add("a second later: " + fault));
                LivingFindRules.awake(level, it.box().getCenter(), false);
            });
            helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong with " + name + ": " + wrong.stream().limit(6).toList());
            helper.succeed();
        });
    }

    private static boolean hurts(BlockState state) {
        return state.is(Blocks.CACTUS) || state.is(Blocks.SWEET_BERRY_BUSH);
    }

    private static Set<String> faults(ServerLevel level, Find find, PlacedFind placed) {
        final Set<String> out = new TreeSet<>();
        final Set<BlockPos> bed = new HashSet<>();
        placed.bed().filter(b -> SleepingBags.exist()).ifPresent(b -> bed.addAll(List.of(b.pillow(), b.feet(), b.backpack())));
        final BlockPos hook = placed.blocks().keySet().stream().max(Comparator.comparingInt(BlockPos::getY)).orElseThrow();
        placed.blocks().forEach((p, state) -> {
            final BlockState there = level.getBlockState(p);
            if (!there.is(state.getBlock()) && !bed.contains(p)) {
                out.add(Lookup.blockId(there.getBlock()) + " in the place of " + Lookup.blockId(state.getBlock()));
            } else if (!there.canSurvive(level, p)) {
                out.add(Lookup.blockId(there.getBlock()) + " can't stay where it is");
            } else if (WorldRules.hangsLoose(level, p)) {
                out.add(Lookup.blockId(there.getBlock()) + " hangs loose");
            }
            final BlockState below = level.getBlockState(p.below());
            if (find.place() == Find.Place.GROUND && p.getY() == placed.box().minY() + 1 && below.getFluidState().isEmpty() && !(there.getBlock() instanceof CropBlock)
                    && !below.isFaceSturdy(level, p.below(), Direction.UP)) {
                out.add(Lookup.blockId(there.getBlock()) + " stands on " + Lookup.blockId(below.getBlock()));
            }
        });
        if (find.place() == Find.Place.UNDER && !level.getBlockState(hook.above()).isFaceSturdy(level, hook.above(), Direction.DOWN)) {
            out.add("it hangs from " + Lookup.blockId(level.getBlockState(hook.above()).getBlock()));
        }
        if (find.place() == Find.Place.GROUND) {
            BlockPos.betweenClosedStream(placed.box().inflatedBy(1)).map(level::getBlockState).filter(FindRules::hurts)
                    .forEach(state -> out.add(Lookup.blockId(state.getBlock()) + " is in the way"));
        }
        placed.contents().forEach((p, nbt) -> { // a decorated pot can also be just that
            if (nbt.contains("LootTable") && (!(level.getBlockEntity(p) instanceof RandomizableContainer chest) || chest.getLootTable() == null)) {
                out.add("nothing in the " + Lookup.blockId(level.getBlockState(p).getBlock()));
            }
        });
        final AABB around = new AABB(placed.box().minX(), placed.box().minY(), placed.box().minZ(),
                placed.box().maxX() + 1, placed.box().maxY() + 1, placed.box().maxZ() + 1).inflate(3);
        level.getEntitiesOfClass(ItemEntity.class, around).forEach(item -> out.add(item.getItem() + " came off"));
        return out;
    }

    public static void aCampHasABedThatStays(GameTestHelper helper) {
        // With Sophisticated Backpacks a real sleeping bag. The mod takes away a bag that isn't laid out as it should be.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, 12).offset(0, 0, -200);
        final Finds.Where where = where(level, "meadow", "minecraft:plains", center);
        // Not every island has room for it, so take the first one that does.
        final IslandPlan plan = IntStream.range(0, 20).mapToObj(n -> Finds.wished(level, IslandGenerator.planIsland(level, center, where.island(),
                where.biome(), RandomSource.create(n), new DebugForce(DebugForce.NO_BUILDING, false)), where, Id.of("skyseed:camp"), n, p -> true))
                .filter(it -> !it.finds().isEmpty()).findFirst().orElseThrow();
        final PlacedFind.Bed bed = plan.finds().get(0).bed().orElseThrow();
        WorldRules.grow(helper, level, plan);
        LivingFindRules.awake(level, bed.pillow(), true); // on ground that sleeps nothing would happen to the bed
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(level.isPositionEntityTicking(bed.pillow()), "the ground is asleep");
            final boolean real = SleepingBags.exist();
            for (final BlockPos p : List.of(bed.pillow(), bed.feet())) {
                final BlockState there = level.getBlockState(p);
                helper.assertTrue(real ? Lookup.blockId(there.getBlock()).equals("sophisticatedbackpacks:sleeping_bag") : there.is(BlockTags.WOOL_CARPETS),
                        "after three seconds the bed is " + there);
            }
            final BlockState last = level.getBlockState(bed.backpack());
            helper.assertTrue(real ? Lookup.blockId(last.getBlock()).equals("sophisticatedbackpacks:backpack") : last.is(BlockTags.WOOL_CARPETS),
                    "beside the bed is " + last);
            helper.assertTrue(!level.getBlockState(bed.pillow().below()).is(Blocks.AIR), "the bed is in the air");
            LivingFindRules.awake(level, bed.pillow(), false);
            helper.succeed();
        });
    }
}
