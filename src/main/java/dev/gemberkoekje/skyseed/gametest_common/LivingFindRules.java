package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.entity.WaitForFriendGoal;
import dev.gemberkoekje.skyseed.event.WaitingAnimals;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.FindGuests;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;*/
//?} else {
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.npc.WanderingTrader;
//?}

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Tests of the finds with somebody at home (SURPRISEPLAN, batch 2): whether the animals wait, the trader keeps his llama, the
 * hives have bees and the armour stands wear what they should. {@link FindRules} looks at the rest of these finds.
 */
final class LivingFindRules {
    /** Far from the places the finds are grown in by themselves. */
    private static final int PLACE = 12;
    /** Others of these may walk by that came with the island. */
    private static final Set<EntityType<?>> LIVE_ON_ISLANDS = Set.of(EntityType.SHEEP, EntityType.CHICKEN);

    private LivingFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("a_cat_and_a_dog_wait_for_a_friend", LivingFindRules::aCatAndADogWaitForAFriend);
        out.put("a_waiting_cat_and_dog_stay_between_sheep", LivingFindRules::aWaitingCatAndDogStayBetweenSheep);
        out.put("a_dog_has_the_coat_of_its_island", LivingFindRules::aDogHasTheCoatOfItsIsland);
        out.put("a_trader_rests_with_his_llama", LivingFindRules::aTraderRestsWithHisLlama);
        out.put("every_hive_of_a_bee_stand_has_bees", LivingFindRules::everyHiveOfABeeStandHasBees);
        out.put("every_armor_stand_shows_its_odd_piece", LivingFindRules::everyArmorStandShowsItsOddPiece);
        return out;
    }

    /** The first island that has room for the find {@code name}, grown for real, with its animals awake. */
    private static PlacedFind grown(GameTestHelper helper, String name, String theme, String biome, BlockPos center, int seed) {
        final ServerLevel level = helper.getLevel();
        final Finds.Where where = FindRules.where(level, theme, biome, center);
        final IslandPlan plan = IntStream.range(0, 20).mapToObj(n -> Finds.wished(level, IslandGenerator.planIsland(level, center, where.island(),
                where.biome(), RandomSource.create(n), new DebugForce(DebugForce.NO_BUILDING, false)), where, Id.of("skyseed:" + name), seed, p -> true))
                .filter(it -> !it.finds().isEmpty()).findFirst().orElseThrow();
        WorldRules.grow(helper, level, plan);
        awake(level, plan.finds().get(0).box().getCenter(), true); // after the island let go of its chunks
        return plan.finds().get(0);
    }

    /**
     * Keep the chunks round {@code center} loaded, with the mobs in them, or let go of them again. A chunk is only awake when
     * everything within two chunks of it is loaded. That takes real time, and the ticks of a test server don't wait for it. So
     * this does: whoever counts ticks after it can be sure that the mobs live through them.
     */
    static void awake(ServerLevel level, BlockPos center, boolean on) {
        final int x = center.getX() >> 4;
        final int z = center.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setChunkForced(x + dx, z + dz, on);
            }
        }
        for (int n = 0; on && n < 49; n++) {
            level.getChunk(x + n % 7 - 3, z + n / 7 - 3);
        }
    }

    /**
     * Whether {@code test} is skipped because this runs on GitHub. A few tests in which animals live for a while failed there now
     * and then and never here, so they only run here (Arie, 30 December 2026). The log says so, for GitHub counts it as passed.
     */
    static boolean skippedOnGitHub(GameTestHelper helper, String test) {
        final boolean there = "true".equals(System.getenv("GITHUB_ACTIONS"));
        if (there) {
            Skyseed.LOGGER.warn("[skyseed] SKIPPED on GitHub, this test only runs on a PC at home: {}", test);
            helper.succeed();
        }
        return there;
    }

    /** Everybody of this type at {@code find}, but not the wild cats, wolves and foxes that came with the island. */
    private static <T extends Entity> List<T> near(ServerLevel level, Class<T> type, PlacedFind find) {
        return level.getEntitiesOfClass(type, new AABB(find.box().minX(), find.box().minY(), find.box().minZ(),
                find.box().maxX() + 1, find.box().maxY() + 1, find.box().maxZ() + 1).inflate(8),
                e -> !(e instanceof TamableAnimal || e instanceof Fox) || Entities.tags(e).contains(WaitingAnimals.WAITS));
    }

    private static boolean sitsStill(PlacedFind.Guest guest) {
        return FindGuests.type(guest.nbt()).orElseThrow() == EntityType.ARMOR_STAND || String.valueOf(guest.nbt().get("Tags")).contains(WaitingAnimals.WAITS);
    }

    /** Who should be at {@code find} a second after it grew and isn't, or stands in something. Whoever isn't told to wait may walk. */
    static Set<String> missing(ServerLevel level, PlacedFind find) {
        final Set<String> out = new TreeSet<>();
        for (final PlacedFind.Guest guest : find.guests()) {
            final EntityType<?> type = FindGuests.type(guest.nbt()).orElseThrow();
            final String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            final List<Entity> here = near(level, Entity.class, find).stream().filter(e -> e.getType() == type)
                    .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(guest.cell().getCenter()))).toList();
            final long wanted = find.guests().stream().filter(it -> FindGuests.type(it.nbt()).orElseThrow() == type).count();
            if (here.size() < wanted || here.size() > wanted && !LIVE_ON_ISLANDS.contains(type)) {
                out.add(here.size() + " of " + name + " and not " + wanted + ", in a chunk that is "
                        + (level.isPositionEntityTicking(guest.cell()) ? "awake" : "asleep"));
            }
            here.stream().limit(1).forEach(entity -> {
                if (!level.noCollision(entity)) {
                    out.add(name + " stands in something");
                }
                if ((entity instanceof ArmorStand || Entities.tags(entity).contains(WaitingAnimals.WAITS)) != sitsStill(guest)
                        || sitsStill(guest) && !entity.blockPosition().equals(guest.cell())) {
                    out.add(name + " left its place");
                }
            });
        }
        return out;
    }

    // --- Animals ----------------------------------------------------------------------------------------------------

    public static void aCatAndADogWaitForAFriend(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos catsIsland = WorldRules.farAway(helper, PLACE).offset(0, 0, -400);
        final BlockPos dogsIsland = catsIsland.offset(0, 0, -100);
        final PlacedFind catsPlace = grown(helper, "barrel_cat", "meadow", "minecraft:plains", catsIsland, 1);
        final PlacedFind kennel = grown(helper, "kennel", "frozen", "minecraft:snowy_plains", dogsIsland, 2);
        final CompoundTag[] saved = new CompoundTag[2];
        helper.runAfterDelay(80, () -> {
            final Cat cat = waiting(helper, Cat.class, catsPlace);
            final Wolf dog = waiting(helper, Wolf.class, kennel);
            final String name = kennel.name().orElseThrow();
            helper.assertTrue(FindRules.find(level, "kennel").names().contains(name) && dog.getCustomName() != null
                    && dog.getCustomName().getString().equals(name), "the dog is called " + dog.getCustomName() + " and not " + name);
            final List<String> signs = kennel.blocks().keySet().stream().map(level::getBlockEntity).filter(SignBlockEntity.class::isInstance)
                    .map(sign -> ((SignBlockEntity) sign).getFrontText().getMessage(1, false).getString()).toList();
            helper.assertTrue(signs.equals(List.of(name)), "on the kennel stands " + signs + " and not " + name);
            final String coat = String.valueOf(Entities.save(dog).get("variant"));
            helper.assertTrue(coat.contains("minecraft:snowy") || coat.contains("minecraft:ashen"), "a dog in the snow has the coat " + coat);
            helper.assertTrue(dog.getHealth() == dog.getMaxHealth() && cat.getHealth() == cat.getMaxHealth(), "they aren't well");
            // As if everybody left and came back.
            saved[0] = Entities.save(cat);
            saved[1] = Entities.save(dog);
            cat.discard();
            dog.discard();
        });
        helper.runAfterDelay(85, () -> {
            back(level, EntityType.CAT, saved[0]);
            back(level, EntityType.WOLF, saved[1]);
        });
        helper.runAfterDelay(140, () -> {
            for (final TamableAnimal animal : List.of(waiting(helper, Cat.class, catsPlace), waiting(helper, Wolf.class, kennel))) {
                animal.tame(FakePlayerFactory.getMinecraft(level));
            }
        });
        helper.runAfterDelay(160, () -> {
            for (final TamableAnimal animal : List.of(near(level, Cat.class, catsPlace).get(0), near(level, Wolf.class, kennel).get(0))) {
                helper.assertTrue(animal.isTame() && waits(animal).noneMatch(goal -> goal),
                        animal.getType() + " still waits, though it has a friend");
            }
            awake(level, catsPlace.box().getCenter(), false);
            awake(level, kennel.box().getCenter(), false);
            helper.succeed();
        });
    }

    public static void aWaitingCatAndDogStayBetweenSheep(GameTestHelper helper) {
        if (skippedOnGitHub(helper, "a_waiting_cat_and_dog_stay_between_sheep")) {
            return;
        }
        // A wild dog hunts sheep, and a sheep that walks by pushes whoever sits there.
        final ServerLevel level = helper.getLevel();
        final BlockPos catsIsland = WorldRules.farAway(helper, PLACE).offset(0, 0, -600);
        final PlacedFind catsPlace = grown(helper, "barrel_cat", "meadow", "minecraft:plains", catsIsland, 3);
        final PlacedFind kennel = grown(helper, "kennel", "meadow", "minecraft:plains", catsIsland.offset(0, 0, -100), 4);
        final List<PlacedFind> finds = List.of(catsPlace, kennel);
        final List<Entity> sheep = new ArrayList<>();
        finds.forEach(find -> find.guests().forEach(guest -> {
            final Entity one = Entities.create(EntityType.SHEEP, level);
            Entities.place(one, guest.cell().getX() + 0.9, guest.cell().getY() + 0.1, guest.cell().getZ() + 0.6, 0, 0);
            one.setNoGravity(true);
            ((Mob) one).setNoAi(true);
            level.addFreshEntity(one);
            sheep.add(one);
        }));
        // Only one in two animals gets to choose what it does in the second tick of its life, so this takes a few dogs in a row.
        final List<TamableAnimal> more = IntStream.range(0, 4).mapToObj(n -> FindGuests.arrive(level, kennel)).flatMap(List::stream)
                .map(TamableAnimal.class::cast).toList();
        final Set<String> gotUp = new TreeSet<>();
        helper.onEachTick(() -> more.stream().filter(dog -> !dog.isRemoved() && dog.tickCount > 0 && !waits(dog).allMatch(goal -> goal))
                .forEach(dog -> gotUp.add("tick " + dog.tickCount)));
        helper.runAfterDelay(80, () -> {
            helper.assertTrue(more.stream().allMatch(dog -> dog.tickCount > 20), "the dogs weren't awake");
            helper.assertTrue(gotUp.isEmpty(), "a dog that should wait got up in " + gotUp);
            more.forEach(Entity::discard);
        });
        helper.runAfterDelay(160, () -> {
            final Set<String> wrong = finds.stream().flatMap(find -> missing(level, find).stream()).collect(Collectors.toCollection(TreeSet::new));
            if (!sheep.stream().allMatch(Entity::isAlive)) {
                wrong.add("the dog killed a sheep");
            }
            helper.assertTrue(wrong.isEmpty(), "with a sheep next to it " + wrong);
            waiting(helper, Cat.class, catsPlace);
            waiting(helper, Wolf.class, kennel);
            finds.forEach(find -> awake(level, find.box().getCenter(), false));
            helper.succeed();
        });
    }

    public static void aDogHasTheCoatOfItsIsland(GameTestHelper helper) {
        // Whatever the biome of the world is there: a debug seed can grow the island of another one.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, PLACE);
        final Map<String, Set<String>> expected = Map.of("meadow minecraft:savanna", Set.of("spotted"), "meadow minecraft:plains", Set.of("pale"),
                "forest minecraft:forest", Set.of("woods"), "lush minecraft:jungle", Set.of("rusty"), "frozen minecraft:snowy_plains", Set.of("snowy", "ashen"),
                "desert minecraft:desert", Set.of("striped", "spotted"));
        expected.forEach((island, coats) -> {
            final Finds.Where where = FindRules.where(level, island.split(" ")[0], island.split(" ")[1], center);
            final Set<String> came = IntStream.range(0, 24).mapToObj(n -> Finds.wished(level, IslandGenerator.planIsland(level, center, where.island(),
                    where.biome(), RandomSource.create(n)), where, Id.of("skyseed:kennel"), n, p -> true)).flatMap(plan -> plan.finds().stream())
                    .map(find -> Id.of(find.guests().get(0).nbt().get("variant").toString().replace("\"", "")).path()).collect(Collectors.toSet());
            helper.assertTrue(came.equals(coats), "the dogs on " + island + " are " + came);
        });
        helper.succeed();
    }

    static void back(ServerLevel level, EntityType<?> type, CompoundTag saved) {
        final Entity again = Entities.create(type, level);
        Entities.change(again, saved);
        level.addFreshEntity(again);
    }

    /** Whether it is waiting right now: once for what it does and once for what it hunts, for every time it was told to wait. */
    private static Stream<Boolean> waits(TamableAnimal animal) {
        return Stream.of(animal.goalSelector, animal.targetSelector).flatMap(goals -> goals.getAvailableGoals().stream())
                .filter(goal -> goal.getGoal() instanceof WaitForFriendGoal).map(goal -> goal.isRunning());
    }

    private static <T extends TamableAnimal> T waiting(GameTestHelper helper, Class<T> type, PlacedFind find) {
        final List<T> here = near(helper.getLevel(), type, find);
        helper.assertTrue(here.size() == 1, "at the find are " + here);
        final T animal = here.get(0);
        final PlacedFind.Guest guest = find.guests().get(0);
        helper.assertTrue(animal.blockPosition().equals(guest.cell()), animal + " left its place at " + guest.cell().toShortString());
        helper.assertTrue(waits(animal).toList().equals(List.of(true, true)) && animal.isInSittingPose() && !animal.isTame(),
                animal + " doesn't sit and wait: " + waits(animal).toList());
        helper.assertTrue(animal.isPersistenceRequired(), animal + " would disappear when nobody is near");
        return animal;
    }

    public static void aTraderRestsWithHisLlama(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, PLACE).offset(0, 0, -600);
        final PlacedFind stall = grown(helper, "trader_rest", "meadow", "minecraft:plains", center, 3);
        helper.runAfterDelay(100, () -> {
            final List<WanderingTrader> traders = near(level, WanderingTrader.class, stall);
            final List<TraderLlama> llamas = near(level, TraderLlama.class, stall);
            helper.assertTrue(traders.size() == 1 && llamas.size() == 1, "at the stall are " + traders + " and " + llamas);
            final WanderingTrader trader = traders.get(0);
            helper.assertTrue(trader.getDespawnDelay() > 47000 && trader.getDespawnDelay() < 48000, "the trader leaves in " + trader.getDespawnDelay());
            helper.assertTrue(llamas.get(0).getLeashHolder() == trader, "the llama is on the lead of " + llamas.get(0).getLeashHolder());
            helper.assertTrue(!trader.getOffers().isEmpty(), "the trader has nothing for sale");
            awake(level, stall.box().getCenter(), false);
            helper.succeed();
        });
    }

    public static void everyHiveOfABeeStandHasBees(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<Integer> hives = new TreeSet<>();
        for (int n = 0; n < 12 && hives.size() < 3; n++) {
            final BlockPos center = WorldRules.farAway(helper, PLACE).offset(0, 0, -700 - 64 * n);
            final PlacedFind stand = grown(helper, "bee_stand", "meadow", "minecraft:plains", center, n);
            final List<Integer> bees = stand.blocks().entrySet().stream().filter(e -> e.getValue().getBlock() instanceof BeehiveBlock)
                    .map(e -> ((BeehiveBlockEntity) level.getBlockEntity(e.getKey())).getOccupantCount()).toList();
            helper.assertTrue(!bees.isEmpty() && bees.stream().allMatch(count -> count == 3), "the hives have this many bees: " + bees);
            hives.add(bees.size());
            awake(level, stand.box().getCenter(), false);
        }
        helper.assertTrue(hives.equals(Set.of(1, 2, 3)), "only stands with this many hives came: " + hives);
        helper.succeed();
    }

    // --- Armour stands ----------------------------------------------------------------------------------------------

    public static void everyArmorStandShowsItsOddPiece(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<PlacedFind> niches = IntStream.range(0, 16).mapToObj(n -> grown(helper, "odd_armor_stand", "meadow", "minecraft:plains",
                WorldRules.farAway(helper, PLACE).offset(0, 0, -1600 - 64 * n), n)).toList();
        helper.runAfterDelay(20, () -> {
            final Map<String, Float> arms = new TreeMap<>();
            niches.forEach(niche -> look(helper, level, niche, arms));
            helper.assertTrue(arms.equals(Map.of("carved_pumpkin", -85f, "leather_helmet f38baa and poppy", -65f, "golden_boots and wooden_sword", -165f,
                    "turtle_helmet and fishing_rod", -55f)), "the stands have and do this: " + arms);
            helper.succeed();
        });
    }

    /** Write down in {@code arms} what the armour stand of {@code niche} has, and how it holds its right arm. */
    private static void look(GameTestHelper helper, ServerLevel level, PlacedFind niche, Map<String, Float> arms) {
        final List<ArmorStand> stands = near(level, ArmorStand.class, niche);
        helper.assertTrue(stands.size() == 1, "in the niche are " + stands);
        final ArmorStand stand = stands.get(0);
        final String has = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND,
                EquipmentSlot.OFFHAND).stream().map(stand::getItemBySlot).filter(stack -> !stack.isEmpty())
                .map(LivingFindRules::name).collect(Collectors.joining(" and "));
        //? if >=26.1.2 {
        /*helper.assertTrue(stand.showArms(), "a stand without arms has " + has);
        arms.put(has, stand.getRightArmPose().x());*/
        //?} else {
        helper.assertTrue(stand.isShowArms(), "a stand without arms has " + has);
        arms.put(has, stand.getRightArmPose().getX());
        //?}
        awake(level, niche.box().getCenter(), false);
    }

    private static String name(ItemStack stack) {
        final String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return stack.has(DataComponents.DYED_COLOR) ? item + " " + Integer.toHexString(stack.get(DataComponents.DYED_COLOR).rgb()) : item;
    }
}
