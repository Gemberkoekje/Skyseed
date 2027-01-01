package dev.gemberkoekje.skyseed.gametest_common;

import com.mojang.authlib.GameProfile;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.event.StuckTools;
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
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.fox.Fox;*/
//?} else {
import net.minecraft.world.entity.animal.Fox;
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

import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.places;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.planned;

/**
 * The finds of the forest on really grown islands: whether one can climb into the hut, whether the leaves live and die with
 * their tree, what grows by a stump, how long a fox stays, and what becomes of an axe (SURPRISEPLAN, batch 7).
 */
final class ForestFindRules {
    private static final int HUT_PLACE = -13;
    private static final int TREE_PLACE = -14;
    private static final int FLOOR_PLACE = -15;
    private static final int FOX_PLACE = -16;
    private static final int AXE_PLACE = -17;
    private static final int DEN_PLACE = -18;
    private static final int FRONT_PLACE = -19;
    /** How far from the front of a find no tree may stand. */
    private static final int VIEW = 3;
    private static final String FOREST = "minecraft:forest";
    private static final String SNOW = "minecraft:snowy_plains";
    private static final String DESERT = "minecraft:desert";
    /** How deep something may lie that one still walks over, such as a carpet. */
    private static final double LOW = 0.2;
    /** How many foxes are disturbed, and how many ticks each of them has to get away. Most need less than twenty. */
    private static final int FOXES = 40;
    /**
     * So many may stay. A fox chooses for itself, and one that is slow is no mistake. But keep it this low: once one in five ran in
     * its sleep and never left its log, and of forty that would be about eight.
     */
    private static final int MAY_STAY = 2;
    private static final int IN_TIME = 400;
    /** How far from a log leaves can live. */
    private static final int LIVES = 6;

    private ForestFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("one_can_climb_into_a_hut_in_a_tree", ForestFindRules::oneCanClimbIntoAHutInATree);
        out.put("the_leaves_of_a_find_live_with_its_tree", ForestFindRules::theLeavesOfAFindLiveWithItsTree);
        out.put("trees_leave_the_front_of_a_find_free", ForestFindRules::treesLeaveTheFrontOfAFindFree);
        out.put("mushrooms_only_grow_on_the_forest_floor", ForestFindRules::mushroomsOnlyGrowOnTheForestFloor);
        out.put("a_fox_stays_until_somebody_disturbs_it", ForestFindRules::aFoxStaysUntilSomebodyDisturbsIt);
        out.put("an_axe_falls_out_when_the_wood_goes", ForestFindRules::anAxeFallsOutWhenTheWoodGoes);
        out.put("a_den_tells_others_to_keep_out", ForestFindRules::aDenTellsOthersToKeepOut);
        return out;
    }

    private static PlacedFind grown(GameTestHelper helper, String biome, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        return grown(helper, "forest", biome, name, center, wanted);
    }

    /** Grow the first {@code terrain} in {@code biome} on which the find comes in a version that {@code wanted} says yes to. */
    static PlacedFind grown(GameTestHelper helper, String terrain, String biome, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        final IslandPlan plan = planned(helper.getLevel(), terrain, biome, name, center, wanted);
        // Without the trees and the animals of the island itself, so that it is only about the find.
        final IslandPlan quiet = new IslandPlan(plan.blocks(), List.of(), List.of(), List.of(), plan.jigsaws(), List.of(), plan.random(),
                plan.twinTheme(), plan.fluidTicks(), plan.scatterPositions(), plan.snow(), plan.growSpots(), plan.ground(), plan.building(), plan.finds(), plan.shape());
        WorldRules.grow(helper, helper.getLevel(), quiet);
        return plan.finds().get(0);
    }

    static boolean has(PlacedFind find, Block block) {
        return !places(find, block).isEmpty();
    }

    // --- The hut ----------------------------------------------------------------------------------------------------

    public static void oneCanClimbIntoAHutInATree(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Predicate<PlacedFind>> huts = Map.of(
                "round", it -> has(it, Blocks.SPRUCE_TRAPDOOR) || has(it, Blocks.DARK_OAK_TRAPDOOR) && !has(it, Blocks.GLASS_PANE),
                "lookout", it -> has(it, Blocks.WHITE_WOOL), "two_trunks", it -> has(it, Blocks.GLASS_PANE));
        int n = 0;
        for (final Map.Entry<String, Predicate<PlacedFind>> hut : huts.entrySet()) {
            for (final String biome : List.of(FOREST, "minecraft:taiga", "minecraft:dark_forest", SNOW)) {
                final PlacedFind find = grown(helper, biome, "tree_hut", WorldRules.farAway(helper, HUT_PLACE).offset(0, 0, -64 * n++), hut.getValue());
                wayUp(level, find).ifPresent(fault -> helper.fail(hut.getKey() + " in " + biome + ": " + fault));
                helper.assertTrue(find.contents().size() == 2, "there is no barrel for whoever climbs up, or none for whoever doesn't");
            }
        }
        helper.succeed();
    }

    /** What is wrong on the way from the island up to the barrel in the hut, if anything is. */
    private static Optional<String> wayUp(ServerLevel level, PlacedFind find) {
        final Direction out = find.site().rotation().rotate(Direction.SOUTH);
        final List<BlockPos> rungs = places(find, Blocks.LADDER);
        final BlockPos lowest = rungs.stream().min((a, b) -> Integer.compare(a.getY(), b.getY())).orElseThrow();
        for (int i = 0; i < rungs.size(); i++) {
            final BlockState ladder = level.getBlockState(lowest.above(i));
            if (!ladder.is(Blocks.LADDER) || !ladder.canSurvive(level, lowest.above(i)) || ladder.getValue(LadderBlock.FACING) != out) {
                return Optional.of("rung " + i + " is " + ladder);
            }
        }
        final BlockPos foot = lowest.relative(out);
        if (!canStand(level, foot)) {
            return Optional.of("one can't stand before the ladder: " + level.getBlockState(foot) + " on " + level.getBlockState(foot.below()));
        }
        final int around = walk(level, foot).size();
        if (around < 30) {
            return Optional.of("from the ladder one only gets to " + around + " blocks");
        }
        final BlockPos head = lowest.above(rungs.size());
        if (!isFree(level, head) || !isFree(level, head.above())) {
            return Optional.of("above the ladder is " + level.getBlockState(head) + " and " + level.getBlockState(head.above()));
        }
        final Set<BlockPos> inside = new HashSet<>();
        Direction.Plane.HORIZONTAL.stream().map(head::relative).filter(p -> canStand(level, p)).forEach(p -> inside.addAll(walk(level, p)));
        final BlockPos barrel = find.contents().keySet().stream().filter(p -> p.getY() >= head.getY()).findFirst().orElseThrow();
        return inside.stream().anyMatch(p -> p.distManhattan(barrel) <= 2) && inside.size() >= 2 ? Optional.empty()
                : Optional.of("one can't get from the ladder to the barrel, only to " + inside);
    }

    static boolean isFree(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    static boolean canStand(ServerLevel level, BlockPos p) {
        final VoxelShape there = level.getBlockState(p).getCollisionShape(level, p);
        return (there.isEmpty() || there.max(Direction.Axis.Y) <= LOW) && isFree(level, p.above())
                && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP);
    }

    /** Where one gets on foot from {@code start}, with at most one block up or down at a time. */
    private static Set<BlockPos> walk(ServerLevel level, BlockPos start) {
        final Set<BlockPos> been = new HashSet<>(Set.of(start));
        final Deque<BlockPos> next = new ArrayDeque<>(been);
        while (!next.isEmpty()) {
            final BlockPos from = next.remove();
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                for (int up = -1; up <= 1; up++) {
                    final BlockPos to = from.relative(side).above(up);
                    if (to.closerThan(start, 10) && canStand(level, to) && been.add(to)) {
                        next.add(to);
                    }
                }
            }
        }
        return been;
    }

    // --- Trees ------------------------------------------------------------------------------------------------------

    public static void theLeavesOfAFindLiveWithItsTree(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, List<Block>> trees = Map.of("swing", List.of(Blocks.FERN), "tree_stump", List.of(Blocks.OAK_FENCE, Blocks.FERN),
                "tree_hut", List.of(Blocks.WHITE_WOOL, Blocks.GLASS_PANE, Blocks.POPPY), "fox_log", List.of(Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM));
        int n = 0;
        for (final Map.Entry<String, List<Block>> tree : trees.entrySet()) {
            for (final Block part : tree.getValue()) {
                final PlacedFind find = grown(helper, FOREST, tree.getKey(), WorldRules.farAway(helper, TREE_PLACE).offset(0, 0, -64 * n++),
                        it -> has(it, part) && has(it, Blocks.OAK_LEAVES));
                final List<BlockPos> leaves = places(find, Blocks.OAK_LEAVES);
                final String name = tree.getKey() + " with " + part;
                helper.assertTrue(farthest(level, leaves) <= LIVES, "some leaves would fall of the " + name);
                find.blocks().keySet().stream().filter(p -> level.getBlockState(p).is(BlockTags.LOGS))
                        .forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
                helper.assertTrue(leaves.stream().map(level::getBlockState).noneMatch(state -> state.getValue(BlockStateProperties.PERSISTENT))
                        && farthest(level, leaves) > LIVES, "the leaves would stay in the air without the tree of the " + name);
            }
        }
        final PlacedFind den = grown(helper, FOREST, "branch_den", WorldRules.farAway(helper, TREE_PLACE).offset(0, 0, -64 * n), it -> true);
        helper.assertTrue(places(den, Blocks.OAK_LEAVES).stream().map(level::getBlockState).allMatch(state -> state.getValue(BlockStateProperties.PERSISTENT)),
                "somebody cut the branches of a den, so they should stay");
        helper.succeed();
    }

    /** How far the farthest of the leaves is from a log, once the game has worked it out. */
    private static int farthest(ServerLevel level, List<BlockPos> leaves) {
        for (int round = 0; round <= LIVES; round++) {
            leaves.stream().filter(p -> level.getBlockState(p).getBlock() instanceof LeavesBlock)
                    .forEach(p -> level.getBlockState(p).tick(level, p, level.getRandom()));
        }
        return leaves.stream().map(level::getBlockState).mapToInt(state -> state.getValue(BlockStateProperties.DISTANCE)).max().orElseThrow();
    }

    /** Cherry trees have the widest crowns, and their branches hang low. */
    public static void treesLeaveTheFrontOfAFindFree(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        int n = 0;
        for (final String biome : List.of("minecraft:cherry_grove", FOREST, "minecraft:dark_forest")) {
            for (final String name : List.of("swing", "tree_stump", "branch_den")) {
                final IslandPlan plan = planned(level, "forest", biome, name, WorldRules.farAway(helper, FRONT_PLACE).offset(0, 0, -64 * n++), it -> true);
                WorldRules.grow(helper, level, plan);
                final PlacedFind find = plan.finds().get(0);
                final BoundingBox box = find.box();
                final Map<Long, Integer> covered = new HashMap<>();
                find.blocks().keySet().forEach(p -> covered.merge(BlockPos.asLong(p.getX(), 0, p.getZ()), p.getY(), Math::max));
                final String which = name + " in " + biome;
                for (final BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY() + 1, box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                    helper.assertTrue(find.blocks().containsKey(p) || p.getY() > covered.getOrDefault(BlockPos.asLong(p.getX(), 0, p.getZ()), 0)
                            || !isOfATree(level.getBlockState(p)), "a branch hangs in the " + which + " at " + p.toShortString());
                }
                final Direction out = find.site().rotation().rotate(Direction.SOUTH);
                final BoundingBox before = box.moved(out.getStepX() * VIEW, 0, out.getStepZ() * VIEW);
                final List<BlockPos> trunks = plan.blocks().stream().map(IslandPlan.BlockPlacement::pos).map(BlockPos::above)
                        .filter(p -> before.isInside(p) && !find.blocks().containsKey(p) && level.getBlockState(p).is(BlockTags.LOGS)).toList();
                helper.assertTrue(trunks.isEmpty(), "a tree stands before the " + which + " at " + trunks);
            }
        }
        helper.succeed();
    }

    private static boolean isOfATree(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES);
    }

    public static void mushroomsOnlyGrowOnTheForestFloor(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<Block> wild = List.of(Blocks.RED_MUSHROOM, Blocks.BROWN_MUSHROOM, Blocks.PODZOL, Blocks.MOSS_CARPET, Blocks.FERN);
        int n = 0;
        for (final String biome : List.of(FOREST, SNOW, DESERT)) {
            for (final String name : List.of("tree_stump", "fox_log")) {
                final PlacedFind find = grown(helper, biome, name, WorldRules.farAway(helper, FLOOR_PLACE).offset(0, 0, -64 * n++), it -> true);
                final List<Block> there = wild.stream().filter(plant -> has(find, plant)).toList();
                final List<BlockPos> mushrooms = new ArrayList<>(places(find, Blocks.RED_MUSHROOM));
                mushrooms.addAll(places(find, Blocks.BROWN_MUSHROOM));
                // A forest in the desert is half sand and half grass, so there it depends on the spot.
                helper.assertTrue(switch (biome) {
                    case FOREST -> !mushrooms.isEmpty() && there.contains(Blocks.PODZOL);
                    case SNOW -> there.isEmpty();
                    default -> true;
                }, "by the " + name + " in " + biome + " are " + there);
                helper.assertTrue(mushrooms.stream().allMatch(p -> level.getBlockState(p.below()).is(Blocks.PODZOL)),
                        "a mushroom by the " + name + " in " + biome + " would come off by day");
            }
        }
        helper.succeed();
    }

    // --- The fox ----------------------------------------------------------------------------------------------------

    private static Optional<Fox> fox(ServerLevel level, PlacedFind find) {
        return level.getEntitiesOfClass(Fox.class, AABB.of(find.box()).inflate(24), fox -> !fox.isRemoved()).stream().findFirst();
    }

    /** What the fox of {@code find} does that it shouldn't, as long as nobody disturbs it. */
    private static Optional<String> restless(ServerLevel level, PlacedFind find) {
        final PlacedFind.Guest guest = find.guests().get(0);
        final boolean asleep = guest.nbt().contains("Sleeping");
        final Optional<Fox> fox = fox(level, find);
        if (fox.isEmpty()) {
            return Optional.of("there is no fox");
        }
        return fox.filter(it -> !it.blockPosition().equals(guest.cell()) || it.isSleeping() != asleep || it.isSitting() == asleep
                        || !Entities.tags(it).contains(WaitingAnimals.WAITS))
                .map(it -> "it is at " + it.blockPosition().toShortString() + " and not at " + guest.cell().toShortString() + ", asleep: "
                        + it.isSleeping() + ", sitting: " + it.isSitting() + ", in the open: " + level.canSeeSky(guest.cell()));
    }

    public static void aFoxStaysUntilSomebodyDisturbsIt(GameTestHelper helper) {
        if (LivingFindRules.skippedOnGitHub(helper, "a_fox_stays_until_somebody_disturbs_it")) {
            return;
        }
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, FOX_PLACE);
        final PlacedFind onTop = grown(helper, FOREST, "fox_log", center, it -> asleepAt(it, 3));
        final PlacedFind inside = grown(helper, "minecraft:taiga", "fox_log", center.offset(0, 0, -100), it -> asleepAt(it, 1));
        final PlacedFind white = grown(helper, SNOW, "fox_log", center.offset(0, 0, -200), it -> it.guests().get(0).nbt().contains("Sitting"));
        final List<PlacedFind> all = List.of(onTop, inside, white);
        all.forEach(find -> {
            LivingFindRules.awake(level, find.box().getCenter(), true);
            // Any of these would wake an ordinary fox, and the chicken it would hunt.
            for (final EntityType<?> type : List.of(EntityType.CHICKEN, EntityType.SHEEP)) {
                final Entity other = Entities.create(type, level);
                final BlockPos beside = find.guests().get(0).cell().above(3);
                Entities.place(other, beside.getX() + 0.5, beside.getY(), beside.getZ() + 1.5, 0, 0);
                level.addFreshEntity(other);
            }
        });
        final CompoundTag[] saved = new CompoundTag[1];
        helper.runAfterDelay(80, () -> {
            all.forEach(find -> restless(level, find).ifPresent(fault -> helper.fail("with a chicken and a sheep around: " + fault)));
            all.forEach(find -> helper.assertTrue(String.valueOf(Entities.save(fox(level, find).orElseThrow()).get("Type"))
                    .contains(find == white ? "snow" : "red"), "a fox of the wrong colour"));
            // As if everybody left and came back.
            final Fox fox = fox(level, onTop).orElseThrow();
            saved[0] = Entities.save(fox);
            fox.discard();
        });
        helper.runAfterDelay(85, () -> LivingFindRules.back(level, EntityType.FOX, saved[0]));
        helper.runAfterDelay(125, () -> {
            restless(level, onTop).ifPresent(fault -> helper.fail("after everybody came back: " + fault));
            visit(helper, onTop);
            restless(level, inside).ifPresent(fault -> helper.fail("a hundred blocks away: " + fault));
            all.forEach(find -> LivingFindRules.awake(level, find.box().getCenter(), false));
            helper.succeed();
        });
    }

    /**
     * Somebody comes to the fox of {@code find}, first sneaking and then not. Only for the fox does time go by meanwhile: a player
     * without a game at the other end has to be gone again before the server goes on.
     */
    private static void visit(GameTestHelper helper, PlacedFind find) {
        final ServerLevel level = helper.getLevel();
        final BlockPos cell = find.guests().get(0).cell();
        final Fox fox = fox(level, find).orElseThrow();
        final ServerPlayer visitor = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "fox-watcher"));
        try {
            visitor.setGameMode(GameType.SURVIVAL);
            visitor.setShiftKeyDown(true);
            // It hears somebody behind the stump of its tree, and wakes up. But it only runs from whom it sees.
            final List<Direction> inSight = Direction.Plane.HORIZONTAL.stream().filter(side -> {
                standBeside(visitor, cell, side);
                return fox.hasLineOfSight(visitor);
            }).toList();
            Skyseed.LOGGER.info("[skyseed] a fox on its log sees somebody in the {}", inSight);
            helper.assertTrue(!inSight.isEmpty(), "the fox can't see anybody from its log");
            standBeside(visitor, cell, inSight.get(0));
            letLive(fox, 40);
            restless(level, find).ifPresent(fault -> helper.fail("with somebody who sneaks: " + fault));
            // More than one, for now and then a fox made up its mind to run before it was awake. Half of them come back into the
            // world with somebody already there, and never got to staying.
            final CompoundTag asleep = Entities.save(fox);
            fox.discard();
            final List<String> stayed = new ArrayList<>();
            for (int n = 0; n < FOXES; n++) {
                final Fox another = (Fox) Entities.create(EntityType.FOX, level);
                Entities.change(another, asleep);
                level.addFreshEntity(another);
                visitor.setShiftKeyDown(n % 2 == 0);
                letLive(another, 4);
                visitor.setShiftKeyDown(false);
                for (int tick = 0; tick < IN_TIME && another.blockPosition().equals(cell); tick++) {
                    letLive(another, 1);
                }
                if (another.isSleeping() || another.blockPosition().equals(cell) || Entities.tags(another).contains(WaitingAnimals.WAITS)) {
                    stayed.add("fox " + n + (another.isSleeping() ? " asleep" : " awake"));
                }
                another.discard();
            }
            helper.assertTrue(stayed.size() <= MAY_STAY, stayed.size() + " of " + FOXES + " didn't run away from somebody who doesn't sneak: " + stayed);
        } finally {
            level.getServer().getPlayerList().remove(visitor);
        }
    }

    /** Three blocks beside {@code cell}, on the {@code side} of it. */
    private static void standBeside(ServerPlayer visitor, BlockPos cell, Direction side) {
        Entities.place(visitor, cell.getX() + 0.5 + 3 * side.getStepX(), cell.getY(), cell.getZ() + 0.5 + 3 * side.getStepZ(), 0, 0);
    }

    static void letLive(Entity animal, int ticks) {
        for (int i = 0; i < ticks; i++) {
            animal.tickCount++;
            animal.tick();
        }
    }

    /** Whether a fox sleeps {@code up} blocks above the ground. */
    private static boolean asleepAt(PlacedFind find, int up) {
        final PlacedFind.Guest guest = find.guests().get(0);
        return guest.nbt().contains("Sleeping") && guest.cell().getY() == find.box().minY() + up;
    }

    // --- The axe ----------------------------------------------------------------------------------------------------

    public static void anAxeFallsOutWhenTheWoodGoes(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = WorldRules.farAway(helper, AXE_PLACE);
        final List<PlacedFind> stumps = List.of(grown(helper, FOREST, "tree_stump", center, it -> has(it, Blocks.OAK_FENCE)),
                grown(helper, FOREST, "tree_stump", center.offset(0, 0, -100), it -> !has(it, Blocks.OAK_FENCE) && !it.guests().isEmpty()));
        stumps.forEach(find -> LivingFindRules.awake(level, find.box().getCenter(), true));
        helper.runAfterDelay(40, () -> stumps.forEach(find -> {
            final List<Display.ItemDisplay> axes = axes(level, find);
            helper.assertTrue(axes.size() == 1 && axes.get(0).getSlot(0).get().is(Items.IRON_AXE) && Entities.tags(axes.get(0)).contains(StuckTools.STUCK),
                    "in the stump are " + axes);
            final BlockPos wood = axes.get(0).blockPosition().below();
            helper.assertTrue(level.getBlockState(wood).is(BlockTags.LOGS), "the axe is in " + level.getBlockState(wood));
            level.setBlockAndUpdate(wood, Blocks.AIR.defaultBlockState());
        }));
        helper.runAfterDelay(80, () -> {
            stumps.forEach(find -> {
                final List<ItemStack> fallen = level.getEntitiesOfClass(ItemEntity.class, AABB.of(find.box()).inflate(3)).stream()
                        .map(ItemEntity::getItem).filter(stack -> stack.is(Items.IRON_AXE)).toList();
                helper.assertTrue(axes(level, find).isEmpty() && fallen.size() == 1 && fallen.get(0).getDamageValue() > 0,
                        "without the wood there are " + axes(level, find) + " and on the ground " + fallen);
                LivingFindRules.awake(level, find.box().getCenter(), false);
            });
            helper.succeed();
        });
    }

    static List<Display.ItemDisplay> axes(ServerLevel level, PlacedFind find) {
        return level.getEntitiesOfClass(Display.ItemDisplay.class, AABB.of(find.box()).inflate(3), axe -> !axe.isRemoved());
    }

    // --- The den ----------------------------------------------------------------------------------------------------

    public static void aDenTellsOthersToKeepOut(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final PlacedFind den = grown(helper, FOREST, "branch_den", WorldRules.farAway(helper, DEN_PLACE), it -> has(it, Blocks.OAK_HANGING_SIGN));
        final SignBlockEntity sign = (SignBlockEntity) level.getBlockEntity(places(den, Blocks.OAK_HANGING_SIGN).get(0));
        final List<String> lines = List.of("skyseed.sign.secret", "skyseed.sign.keep_out");
        for (int n = 0; n < lines.size(); n++) {
            final var line = sign.getText(true).getMessage(n + 1, false);
            helper.assertTrue(HomelyFindRules.key(line).equals(Optional.of(lines.get(n))), "line " + n + " of the sign is " + line);
            HomelyFindRules.fits(helper, sign, lines.get(n));
        }
        final Direction out = den.site().rotation().rotate(Direction.SOUTH);
        final BlockPos mouth = places(den, Blocks.OAK_HANGING_SIGN).get(0).below();
        helper.assertTrue(canStand(level, mouth) && canStand(level, mouth.relative(out.getOpposite())), "one can't get into the den");
        helper.succeed();
    }
}
