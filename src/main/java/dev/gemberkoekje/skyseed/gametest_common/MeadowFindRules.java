package dev.gemberkoekje.skyseed.gametest_common;

import com.mojang.authlib.GameProfile;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.compat.SleepingBags;
import dev.gemberkoekje.skyseed.event.WaitingAnimals;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.sheep.Sheep;*/
//?} else {
import net.minecraft.world.entity.animal.Sheep;
//?}

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static dev.gemberkoekje.skyseed.gametest_common.ForestFindRules.canStand;
import static dev.gemberkoekje.skyseed.gametest_common.ForestFindRules.has;
import static dev.gemberkoekje.skyseed.gametest_common.ForestFindRules.isFree;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.places;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.planned;

/**
 * The finds of the meadow on really grown islands: whether a maze has a way to its middle, whom the scarecrow scares, whether
 * its field stays wet, whose bees and sheep these are, and whether one can sleep at the shepherd's (SURPRISEPLAN, batch 8).
 */
final class MeadowFindRules {
    private static final int MAZE_PLACE = -20;
    private static final int CHICKEN_PLACE = -21;
    private static final int FIELD_PLACE = -22;
    private static final int HIVE_PLACE = -23;
    private static final int SHEEP_PLACE = -24;
    private static final int CART_PLACE = -25;
    private static final String PLAINS = "minecraft:plains";
    private static final String SNOW = "minecraft:snowy_plains";
    private static final String DESERT = "minecraft:desert";
    /** How many blocks it is at least from the entrance of a maze to its middle. Straight through the flowers it is three. */
    private static final int DETOUR = 9;
    /** Water with this much light of a lantern doesn't freeze. */
    private static final int WARM = 10;

    private MeadowFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("every_maze_has_a_way_to_its_middle", MeadowFindRules::everyMazeHasAWayToItsMiddle);
        out.put("a_scarecrow_doesnt_scare_every_chicken", MeadowFindRules::aScarecrowDoesntScareEveryChicken);
        out.put("the_field_of_a_scarecrow_stays_wet", MeadowFindRules::theFieldOfAScarecrowStaysWet);
        out.put("every_hive_in_a_row_has_bees_and_flowers", MeadowFindRules::everyHiveInARowHasBeesAndFlowers);
        out.put("a_shepherds_sheep_has_the_color_of_its_flowers", MeadowFindRules::aShepherdsSheepHasTheColorOfItsFlowers);
        out.put("one_can_sleep_in_a_shepherds_cart", MeadowFindRules::oneCanSleepInAShepherdsCart);
        return out;
    }

    private static PlacedFind grown(GameTestHelper helper, String biome, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        return ForestFindRules.grown(helper, "meadow", biome, name, center, wanted);
    }

    // --- The maze ---------------------------------------------------------------------------------------------------

    public static void everyMazeHasAWayToItsMiddle(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Predicate<PlacedFind>> mazes = Map.of("gate", it -> has(it, Blocks.OAK_HANGING_SIGN) || has(it, Blocks.ACACIA_HANGING_SIGN)
                || has(it, Blocks.SPRUCE_HANGING_SIGN), "lookout", it -> has(it, Blocks.LADDER), "snail shell", it -> it.box().getYSpan() == 3);
        int n = 0;
        for (final Map.Entry<String, Predicate<PlacedFind>> maze : mazes.entrySet()) {
            for (final String biome : List.of(PLAINS, SNOW, DESERT)) {
                final PlacedFind find = grown(helper, biome, "sunflower_maze", WorldRules.farAway(helper, MAZE_PLACE).offset(0, 0, -64 * n++), maze.getValue());
                wayIn(level, find).ifPresent(fault -> helper.fail(maze.getKey() + " in " + biome + ": " + fault));
                places(find, Blocks.OAK_HANGING_SIGN).forEach(pos -> greets(helper, (SignBlockEntity) level.getBlockEntity(pos)));
            }
        }
        helper.succeed();
    }

    private static void greets(GameTestHelper helper, SignBlockEntity sign) {
        final List<String> lines = List.of("skyseed.sign.maze", "skyseed.sign.good_luck");
        for (int n = 0; n < lines.size(); n++) {
            final var line = sign.getText(true).getMessage(n + 1, false);
            helper.assertTrue(HomelyFindRules.key(line).equals(Optional.of(lines.get(n))), "line " + n + " of the sign is " + line);
            HomelyFindRules.fits(helper, sign, lines.get(n));
        }
    }

    /** What is wrong on the way from outside to the barrel, for somebody who doesn't walk through the flowers. */
    private static Optional<String> wayIn(ServerLevel level, PlacedFind find) {
        final BoundingBox box = find.box();
        final int floor = box.minY() + 1;
        final Set<BlockPos> open = BlockPos.betweenClosedStream(box.minX(), floor, box.minZ(), box.maxX(), floor, box.maxZ()).map(BlockPos::immutable)
                .filter(p -> isFree(level, p) && isFree(level, p.above()) && !level.getBlockState(p).is(Blocks.SUNFLOWER)).collect(Collectors.toSet());
        final List<BlockPos> entrances = open.stream().filter(p -> p.getX() == box.minX() || p.getX() == box.maxX()
                || p.getZ() == box.minZ() || p.getZ() == box.maxZ()).toList();
        if (entrances.size() != 1) {
            return Optional.of("one can come in at " + entrances);
        }
        final Map<BlockPos, Integer> far = new HashMap<>(Map.of(entrances.get(0), 0));
        final Deque<BlockPos> next = new ArrayDeque<>(entrances);
        while (!next.isEmpty()) {
            final BlockPos from = next.remove();
            Direction.Plane.HORIZONTAL.stream().map(from::relative).filter(to -> open.contains(to) && !far.containsKey(to)).forEach(to -> {
                far.put(to, far.get(from) + 1);
                next.add(to);
            });
        }
        if (far.size() != open.size()) {
            return Optional.of("one can't get everywhere: " + far.size() + " of " + open.size() + " blocks");
        }
        final BlockPos barrel = find.contents().keySet().iterator().next();
        final List<BlockPos> rungs = places(find, Blocks.LADDER);
        final BlockPos goal = rungs.isEmpty() ? barrel : rungs.stream().min((a, b) -> Integer.compare(a.getY(), b.getY())).orElseThrow();
        final int steps = Direction.Plane.HORIZONTAL.stream().map(goal::relative).filter(far::containsKey).mapToInt(far::get).min().orElse(0);
        if (steps < DETOUR) {
            return Optional.of("from the entrance to " + goal.toShortString() + " it is only " + steps + " blocks");
        }
        return rungs.isEmpty() ? Optional.empty() : wayUp(level, goal, rungs.size(), barrel);
    }

    private static Optional<String> wayUp(ServerLevel level, BlockPos lowest, int rungs, BlockPos barrel) {
        final Direction out = level.getBlockState(lowest).getValue(LadderBlock.FACING);
        for (int i = 0; i < rungs; i++) {
            final BlockState ladder = level.getBlockState(lowest.above(i));
            if (!ladder.is(Blocks.LADDER) || !ladder.canSurvive(level, lowest.above(i)) || !isFree(level, lowest.above(i).relative(out))) {
                return Optional.of("rung " + i + " is " + ladder + " behind " + level.getBlockState(lowest.above(i).relative(out)));
            }
        }
        final BlockPos head = lowest.above(rungs);
        final BlockPos platform = head.relative(out.getOpposite());
        return isFree(level, head) && isFree(level, head.above()) && canStand(level, platform) && platform.distManhattan(barrel) <= 2 ? Optional.empty()
                : Optional.of("one can't get off the ladder, at " + level.getBlockState(platform) + " below " + level.getBlockState(platform.above()));
    }

    // --- The scarecrow ----------------------------------------------------------------------------------------------

    private static List<Entity> chickens(ServerLevel level, PlacedFind find, boolean sits) {
        return level.getEntitiesOfClass(Entity.class, AABB.of(find.box()).inflate(12), e -> e.getType() == EntityType.CHICKEN && !e.isRemoved()
                && Entities.tags(e).contains(WaitingAnimals.WAITS) == sits);
    }

    public static void aScarecrowDoesntScareEveryChicken(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final PlacedFind find = grown(helper, PLAINS, "scarecrow", WorldRules.farAway(helper, CHICKEN_PLACE), it -> it.guests().size() == 3);
        final BlockPos perch = find.guests().stream().map(PlacedFind.Guest::cell).filter(p -> p.getY() > find.box().minY() + 1).findFirst().orElseThrow();
        LivingFindRules.awake(level, find.box().getCenter(), true);
        helper.runAfterDelay(100, () -> {
            final List<Entity> sitting = chickens(level, find, true);
            helper.assertTrue(sitting.size() == 1 && sitting.get(0).blockPosition().equals(perch) && level.getBlockState(perch.below()).is(Blocks.CARVED_PUMPKIN),
                    "on the scarecrow are " + sitting);
            helper.assertTrue(chickens(level, find, false).size() == 2, "in the field are " + chickens(level, find, false));
            visit(helper, sitting.get(0), perch);
            LivingFindRules.awake(level, find.box().getCenter(), false);
            helper.succeed();
        });
    }

    /** Somebody comes close, first with nothing and then with seeds. Within one tick, see {@link ForestFindRules}. */
    private static void visit(GameTestHelper helper, Entity chicken, BlockPos perch) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer visitor = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "farmer"));
        try {
            visitor.setGameMode(GameType.SURVIVAL);
            Entities.place(visitor, perch.getX() + 3.5, perch.getY() - 4, perch.getZ() + 0.5, 0, 0);
            ForestFindRules.letLive(chicken, 40);
            helper.assertTrue(chicken.blockPosition().equals(perch), "a chicken that isn't afraid of a scarecrow is afraid of a farmer");
            final CompoundTag sitting = Entities.save(chicken);
            visitor.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT_SEEDS));
            comesDown(helper, chicken, perch);
            // And one that comes back into the world while the farmer is there already.
            chicken.discard();
            final Entity another = Entities.create(EntityType.CHICKEN, level);
            Entities.change(another, sitting);
            level.addFreshEntity(another);
            comesDown(helper, another, perch);
        } finally {
            level.getServer().getPlayerList().remove(visitor);
        }
    }

    private static void comesDown(GameTestHelper helper, Entity chicken, BlockPos perch) {
        ForestFindRules.letLive(chicken, 100);
        helper.assertTrue(chicken.getY() < perch.getY() - 2 && !Entities.tags(chicken).contains(WaitingAnimals.WAITS) && chicken.isAlive(),
                "the chicken doesn't come down for seeds, but stays at " + chicken.position().subtract(perch.getX(), perch.getY(), perch.getZ()));
    }

    public static void theFieldOfAScarecrowStaysWet(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<PlacedFind> fields = new ArrayList<>();
        final Set<String> crops = new HashSet<>();
        for (final String biome : List.of(PLAINS, SNOW, DESERT)) {
            for (final Block crop : List.of(Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS)) {
                fields.add(grown(helper, biome, "scarecrow", WorldRules.farAway(helper, FIELD_PLACE).offset(0, 0, -64 * fields.size()), it -> has(it, crop)));
                crops.add(Lookup.blockId(crop));
            }
        }
        fields.forEach(find -> LivingFindRules.awake(level, find.box().getCenter(), true));
        helper.runAfterDelay(60, () -> {
            for (final PlacedFind find : fields) {
                final BlockPos water = places(find, Blocks.WATER).get(0);
                helper.assertTrue(level.getFluidState(water).isSource() && level.getBrightness(LightLayer.BLOCK, water) >= WARM,
                        "the water would freeze with " + level.getBrightness(LightLayer.BLOCK, water) + " light");
                places(find, Blocks.FARMLAND).forEach(p -> {
                    for (int i = 0; i < 20; i++) {
                        level.getBlockState(p).randomTick(level, p, level.getRandom());
                    }
                    helper.assertTrue(level.getBlockState(p).is(Blocks.FARMLAND) && level.getBlockState(p).getValue(BlockStateProperties.MOISTURE) == 7,
                            "the field dries out: " + level.getBlockState(p));
                });
                final long growing = find.blocks().entrySet().stream().filter(e -> e.getValue().getBlock() instanceof CropBlock
                        && level.getBlockState(e.getKey()).is(e.getValue().getBlock())).count();
                helper.assertTrue(growing >= 14, "only " + growing + " plants are left");
                LivingFindRules.awake(level, find.box().getCenter(), false);
            }
            helper.assertTrue(crops.size() == 4, "only these grow: " + crops);
            helper.succeed();
        });
    }

    // --- The hives --------------------------------------------------------------------------------------------------

    public static void everyHiveInARowHasBeesAndFlowers(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<Integer, Predicate<PlacedFind>> rows = Map.of(4, it -> it.box().getXSpan() + it.box().getZSpan() == 11, 3, it -> has(it, Blocks.BEE_NEST));
        rows.forEach((count, row) -> {
            final PlacedFind find = grownWithBees(helper, WorldRules.farAway(helper, HIVE_PLACE).offset(0, 0, -64 * count), row);
            final List<Integer> bees = find.blocks().entrySet().stream().filter(e -> e.getValue().getBlock() instanceof BeehiveBlock)
                    .map(e -> ((BeehiveBlockEntity) level.getBlockEntity(e.getKey())).getOccupantCount()).toList();
            helper.assertTrue(bees.size() == count && bees.stream().allMatch(n -> n == 3), "the hives have this many bees: " + bees);
            final long flowers = find.blocks().values().stream().filter(state -> state.is(BlockTags.SMALL_FLOWERS)).count();
            helper.assertTrue(flowers >= 5, "there are only " + flowers + " flowers for " + count + " hives");
        });
        helper.succeed();
    }

    private static PlacedFind grownWithBees(GameTestHelper helper, BlockPos center, Predicate<PlacedFind> wanted) {
        final IslandPlan plan = planned(helper.getLevel(), "meadow", PLAINS, "hive_row", center, wanted);
        WorldRules.grow(helper, helper.getLevel(), plan);
        return plan.finds().get(0);
    }

    // --- The shepherd -----------------------------------------------------------------------------------------------

    /** The colour of the cloths and the wool that belong to {@code find}, but not of the sheets of the bed. */
    private static Set<DyeColor> colors(PlacedFind find) {
        return find.blocks().values().stream().map(BlockState::getBlock).filter(block -> block instanceof WoolCarpetBlock && block != Blocks.WHITE_CARPET)
                .map(block -> ((WoolCarpetBlock) block).getColor()).collect(Collectors.toSet());
    }

    public static void aShepherdsSheepHasTheColorOfItsFlowers(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<DyeColor, Block> flowers = Map.of(DyeColor.PINK, Blocks.PINK_TULIP, DyeColor.LIGHT_BLUE, Blocks.BLUE_ORCHID, DyeColor.YELLOW, Blocks.DANDELION,
                DyeColor.ORANGE, Blocks.ORANGE_TULIP, DyeColor.MAGENTA, Blocks.ALLIUM, DyeColor.RED, Blocks.RED_TULIP);
        final Map<DyeColor, PlacedFind> finds = new LinkedHashMap<>();
        flowers.forEach((color, flower) -> finds.put(color, grown(helper, PLAINS, "shepherd",
                WorldRules.farAway(helper, SHEEP_PLACE).offset(0, 0, -64 * finds.size()), it -> has(it, flower) && has(it, Blocks.OAK_FENCE)
                        && isShorn(it) == (color.getId() % 2 == 0))));
        finds.values().forEach(find -> LivingFindRules.awake(level, find.box().getCenter(), true));
        // As it came: a sheep that eats grass has its wool back, and it can do that any moment.
        final Map<DyeColor, Boolean> shorn = new HashMap<>();
        helper.onEachTick(() -> finds.forEach((color, find) -> sheepOf(level, find).forEach(it -> shorn.putIfAbsent(color, it.isSheared()))));
        helper.runAfterDelay(100, () -> {
            finds.forEach((color, find) -> {
                final List<Sheep> sheep = sheepOf(level, find);
                helper.assertTrue(sheep.size() == 1 && sheep.get(0).getColor() == color && colors(find).equals(Set.of(color)),
                        "between " + color + " flowers and " + colors(find) + " cloths is " + sheep.stream().map(Sheep::getColor).toList());
                helper.assertTrue(Optional.of(isShorn(find)).equals(Optional.ofNullable(shorn.get(color))), "the " + color + " sheep came shorn: " + shorn.get(color));
                LivingFindRules.awake(level, find.box().getCenter(), false);
            });
            helper.succeed();
        });
    }

    private static List<Sheep> sheepOf(ServerLevel level, PlacedFind find) {
        return level.getEntitiesOfClass(Sheep.class, AABB.of(find.box()).inflate(8), it -> !it.isRemoved());
    }

    private static boolean isShorn(PlacedFind find) {
        return String.valueOf(find.guests().get(0).nbt().get("Sheared")).startsWith("1");
    }

    public static void oneCanSleepInAShepherdsCart(GameTestHelper helper) {
        // With Sophisticated Backpacks in a real sleeping bag, as in a camp.
        final ServerLevel level = helper.getLevel();
        final PlacedFind cart = grown(helper, PLAINS, "shepherd", WorldRules.farAway(helper, CART_PLACE), it -> has(it, Blocks.GLASS_PANE));
        final PlacedFind.Bed bed = cart.bed().orElseThrow();
        LivingFindRules.awake(level, bed.pillow(), true);
        helper.runAfterDelay(60, () -> {
            final boolean real = SleepingBags.exist();
            for (final BlockPos p : List.of(bed.pillow(), bed.feet())) {
                final BlockState there = level.getBlockState(p);
                helper.assertTrue(real ? Lookup.blockId(there.getBlock()).equals("sophisticatedbackpacks:sleeping_bag") : there.getBlock() instanceof WoolCarpetBlock,
                        "after three seconds the bed is " + there);
            }
            helper.assertTrue(level.getBlockState(bed.backpack()).is(Blocks.POTTED_PINK_TULIP) != real || colors(cart).stream().noneMatch(DyeColor.PINK::equals),
                    "beside the bed is " + level.getBlockState(bed.backpack()));
            // From the meadow over the step to the bed.
            final Direction out = cart.site().rotation().rotate(Direction.SOUTH);
            final BlockPos door = bed.feet().relative(out);
            helper.assertTrue(isFree(level, door) && isFree(level, door.above()) && isFree(level, door.relative(out)) && isFree(level, door.relative(out).above()),
                    "one can't get to the bed, past " + level.getBlockState(door) + " and " + level.getBlockState(door.relative(out)));
            LivingFindRules.awake(level, bed.pillow(), false);
            helper.succeed();
        });
    }
}
