package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.contents;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.places;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.planned;

/**
 * The finds where nobody is any more, on really grown islands: what lies under the moss, whether the missing stones are of the
 * same kind as the wall, who sits on the seesaw, and whether one gets down the rope ladder and up again (SURPRISEPLAN, batch 5).
 */
final class QuietFindRules {
    private static final int COLUMN_PLACE = -9;
    private static final int WALL_PLACE = -10;
    private static final int SEESAW_PLACE = -11;
    private static final int LADDER_PLACE = -12;
    private static final Map<String, String> BIOMES = Map.of("meadow", "minecraft:plains", "forest", "minecraft:taiga", "desert", "minecraft:desert",
            "badlands", "minecraft:badlands", "frozen", "minecraft:snowy_plains", "mushroom", "minecraft:mushroom_fields", "lush", "minecraft:jungle");

    private QuietFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("something_lies_under_the_moss_by_a_column", QuietFindRules::somethingLiesUnderTheMossByAColumn);
        out.put("the_missing_stones_of_a_wall_are_in_the_barrel", QuietFindRules::theMissingStonesOfAWallAreInTheBarrel);
        out.put("a_seesaw_has_a_friend_who_stays", QuietFindRules::aSeesawHasAFriendWhoStays);
        out.put("one_can_climb_down_over_the_edge_and_up_again", QuietFindRules::oneCanClimbDownOverTheEdgeAndUpAgain);
        return out;
    }

    /** Grow the first island of {@code terrain} on which the find comes in a version that {@code wanted} says yes to. */
    private static PlacedFind grown(GameTestHelper helper, String terrain, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        final IslandPlan plan = planned(helper.getLevel(), terrain, BIOMES.get(terrain), name, center, wanted);
        WorldRules.grow(helper, helper.getLevel(), plan);
        return plan.finds().get(0);
    }

    private static boolean has(PlacedFind find, Block block) {
        return !places(find, block).isEmpty();
    }

    private static int count(List<ItemStack> stacks, Item item) {
        return stacks.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    // --- The column -------------------------------------------------------------------------------------------------

    public static void somethingLiesUnderTheMossByAColumn(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, List<Block>> stones = Map.of("meadow", List.of(Blocks.QUARTZ_PILLAR, Blocks.POLISHED_ANDESITE),
                "frozen", List.of(Blocks.QUARTZ_PILLAR, Blocks.POLISHED_ANDESITE), "desert", List.of(Blocks.CUT_SANDSTONE),
                "badlands", List.of(Blocks.CUT_RED_SANDSTONE));
        int n = 0;
        for (final Map.Entry<String, List<Block>> island : stones.entrySet()) {
            final String terrain = island.getKey();
            for (final Block stone : island.getValue()) {
                final PlacedFind find = grown(helper, terrain, "fallen_column", WorldRules.farAway(helper, COLUMN_PLACE).offset(0, 0, -64 * n++),
                        it -> has(it, stone) && places(it, Blocks.BARREL).stream().allMatch(p -> p.getY() == it.box().minY()));
                final BlockPos barrel = places(find, Blocks.BARREL).get(0);
                final BlockState above = level.getBlockState(barrel.above());
                helper.assertTrue(terrain.equals("meadow") ? above.is(Blocks.MOSS_CARPET) : above.isAir() || above.is(Blocks.SNOW),
                        "on " + terrain + " there is " + above + " on the barrel");
                final List<Block> wild = List.of(Blocks.MOSS_CARPET, Blocks.FERN, Blocks.POPPY, Blocks.PINK_TULIP, Blocks.OXEYE_DAISY, Blocks.AZURE_BLUET);
                helper.assertTrue(wild.stream().anyMatch(plant -> has(find, plant)) == terrain.equals("meadow"), "on " + terrain + " this grows: "
                        + wild.stream().filter(plant -> has(find, plant)).toList());
                helper.assertTrue(count(contents(level, find), Items.GOLD_NUGGET) >= 3, "nothing worth to look for: " + contents(level, find));
            }
        }
        helper.assertTrue(n == 6, "only " + n + " columns");
        helper.succeed();
    }

    // --- The wall ---------------------------------------------------------------------------------------------------

    public static void theMissingStonesOfAWallAreInTheBarrel(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<Block, String> walls = Map.of(Blocks.BRICKS, "meadow", Blocks.STONE_BRICKS, "forest", Blocks.CUT_SANDSTONE, "desert",
                Blocks.CUT_RED_SANDSTONE, "badlands", Blocks.CALCITE, "lush");
        int n = 0;
        for (final Map.Entry<Block, String> wall : walls.entrySet()) {
            final PlacedFind find = grown(helper, wall.getValue(), "half_wall", WorldRules.farAway(helper, WALL_PLACE).offset(0, 0, -64 * n++),
                    it -> has(it, wall.getKey()));
            final List<ItemStack> spare = contents(level, find);
            helper.assertTrue(count(spare, wall.getKey().asItem()) >= 4 && count(spare, Items.SCAFFOLDING) >= 2,
                    "by a wall of " + wall.getKey() + " there is only " + spare);
            final List<BlockPos> scaffolding = places(find, Blocks.SCAFFOLDING);
            helper.assertTrue(scaffolding.size() >= 4 && scaffolding.stream().map(level::getBlockState)
                    .allMatch(state -> state.is(Blocks.SCAFFOLDING) && state.getValue(BlockStateProperties.STABILITY_DISTANCE) == 0),
                    "the scaffolding would come down: " + scaffolding.stream().map(level::getBlockState).toList());
        }
        helper.succeed();
    }

    // --- The seesaw -------------------------------------------------------------------------------------------------

    public static void aSeesawHasAFriendWhoStays(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Block> bodies = Map.of("meadow", Blocks.HAY_BLOCK, "frozen", Blocks.SNOW_BLOCK, "mushroom", Blocks.MUSHROOM_STEM);
        int n = 0;
        for (final Map.Entry<String, Block> island : bodies.entrySet()) {
            for (int friends = 1; friends <= 2; friends++) {
                final int many = friends;
                final PlacedFind find = grown(helper, island.getKey(), "seesaw", WorldRules.farAway(helper, SEESAW_PLACE).offset(0, 0, -64 * n++),
                        it -> places(it, island.getValue()).size() == many);
                final Block head = island.getKey().equals("mushroom") ? Blocks.RED_MUSHROOM_BLOCK : Blocks.CARVED_PUMPKIN;
                final BlockPos middle = find.box().getCenter();
                for (final BlockPos body : places(find, island.getValue())) {
                    final BlockState above = level.getBlockState(body.above());
                    helper.assertTrue(level.getBlockState(body).is(island.getValue()) && above.is(head), "the friend is " + level.getBlockState(body) + " and " + above);
                    if (head == Blocks.CARVED_PUMPKIN) { // it looks at whoever comes to play
                        final BlockPos seen = body.relative(above.getValue(BlockStateProperties.HORIZONTAL_FACING));
                        helper.assertTrue(seen.distManhattan(new BlockPos(middle.getX(), body.getY(), middle.getZ()))
                                < body.distManhattan(new BlockPos(middle.getX(), body.getY(), middle.getZ())), "the friend looks away");
                    }
                }
                final long free = find.blocks().values().stream().filter(state -> state.is(BlockTags.WOOL_CARPETS)).count();
                helper.assertTrue(free == 2 - friends, "with " + friends + " friends there are " + free + " free seats");
                helper.assertTrue(level.getEntitiesOfClass(LivingEntity.class, AABB.of(find.box()).inflate(4)).stream()
                        .noneMatch(it -> it.getType().toString().contains("golem")), "the friend came alive");
            }
        }
        helper.succeed();
    }

    // --- Over the edge ----------------------------------------------------------------------------------------------

    public static void oneCanClimbDownOverTheEdgeAndUpAgain(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Predicate<PlacedFind>> seats = Map.of("seat", it -> it.blocks().values().stream().anyMatch(state -> state.is(BlockTags.WOOL_CARPETS)),
                "fishing", it -> has(it, Blocks.WATER_CAULDRON), "garden", it -> has(it, Blocks.CAVE_VINES));
        int n = 0;
        for (final Map.Entry<String, Predicate<PlacedFind>> seat : seats.entrySet()) {
            for (final String terrain : seat.getKey().equals("garden") ? List.of("meadow", "lush") : List.of("forest", "desert", "frozen", "badlands")) {
                final BlockPos center = WorldRules.farAway(helper, LADDER_PLACE).offset(0, 0, -64 * n++);
                final IslandPlan plan = planned(level, terrain, BIOMES.get(terrain), "rope_ladder", center, seat.getValue());
                WorldRules.grow(helper, level, plan);
                final PlacedFind find = plan.finds().get(0);
                wayDown(level, find).ifPresent(fault -> helper.fail(seat.getKey() + " on " + terrain + ": " + fault));
                // Outside the row of posts there is nothing of the island.
                final Direction out = find.site().rotation().rotate(Direction.SOUTH);
                final Set<BlockPos> island = plan.blocks().stream().map(IslandPlan.BlockPlacement::pos).collect(Collectors.toCollection(HashSet::new));
                island.removeAll(find.blocks().keySet());
                final BlockPos rung = places(find, Blocks.LADDER).get(0);
                helper.assertTrue(island.stream().noneMatch(p -> find.box().isInside(new BlockPos(p.getX(), find.box().minY(), p.getZ()))
                        && (p.getX() - rung.getX()) * out.getStepX() + (p.getZ() - rung.getZ()) * out.getStepZ() > -2), "a part of the island is in the way");
                if (seat.getKey().equals("seat")) {
                    helper.assertTrue(count(contents(level, find), Items.BREAD) >= 1, "nothing to eat down there");
                } else if (seat.getKey().equals("fishing")) {
                    helper.assertTrue(count(contents(level, find), Items.FISHING_ROD) == 1, "nothing to fish with");
                }
            }
        }
        // Where something else hangs in the air already there is no place for it.
        final BlockPos center = WorldRules.farAway(helper, LADDER_PLACE).offset(0, 0, -64 * n);
        final IslandPlan alone = WorldRules.plan(level, "meadow", BIOMES.get("meadow"), center);
        final Set<BlockPos> ground = alone.blocks().stream().map(b -> b.pos().atY(0)).collect(Collectors.toSet());
        final IslandPlan crowded = Finds.wished(level, alone, FindRules.where(level, "meadow", BIOMES.get("meadow"), center),
                Id.of("skyseed:rope_ladder"), 1, p -> ground.contains(p.atY(0)));
        helper.assertTrue(crowded.finds().isEmpty(), "it hangs in another island");
        helper.succeed();
    }

    /** What is wrong on the way from the island down to the seat, if anything is. */
    private static Optional<String> wayDown(ServerLevel level, PlacedFind find) {
        final Direction out = find.site().rotation().rotate(Direction.SOUTH);
        final Direction in = out.getOpposite();
        final List<BlockPos> rungs = places(find, Blocks.LADDER);
        final BlockPos lowest = rungs.stream().min((a, b) -> Integer.compare(a.getY(), b.getY())).orElseThrow();
        final BlockPos top = lowest.above(rungs.size() - 1);
        for (final BlockPos rung : rungs) {
            final BlockState ladder = level.getBlockState(rung);
            final BlockState behind = level.getBlockState(rung.relative(in));
            if (!ladder.is(Blocks.LADDER) || !ladder.canSurvive(level, rung) || ladder.getValue(LadderBlock.FACING) != out
                    || rung.getX() != lowest.getX() || rung.getZ() != lowest.getZ() || rung.getY() > top.getY()) {
                return Optional.of("a rung is " + ladder);
            }
            if (rung != lowest && !level.getBlockState(rung.relative(out)).isAir()) {
                return Optional.of("no room to climb beside " + level.getBlockState(rung.relative(out)));
            }
            if (!(behind.getBlock() instanceof TrapDoorBlock) && !rung.equals(top)) {
                return Optional.of("behind the ladder is " + behind);
            }
        }
        final BlockPos step = top.relative(in); // the block between the ladder and the island
        final BlockPos rim = step.relative(in);
        for (final BlockPos floor : List.of(step, rim, lowest.below(), lowest.below().relative(out))) {
            if (!level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
                return Optional.of("nothing to stand on: " + level.getBlockState(floor));
            }
        }
        for (final BlockPos air : List.of(top.above(), top.above(2), step.above(), step.above(2), rim.above(), rim.above(2))) {
            if (!level.getBlockState(air).getCollisionShape(level, air).isEmpty()) {
                return Optional.of("no way through " + level.getBlockState(air));
            }
        }
        final BlockPos inland = rim.relative(in);
        final boolean reached = List.of(inland.above(), inland, inland.below()).stream().anyMatch(p -> level.getBlockState(p).isFaceSturdy(level, p, Direction.UP)
                && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty());
        if (!reached) {
            return Optional.of("one can't get there from the island: " + level.getBlockState(inland.above()) + " on " + level.getBlockState(inland));
        }
        for (final Direction side : List.of(out.getClockWise(), out.getCounterClockWise())) {
            final BlockPos post = rim.relative(side);
            if (!(level.getBlockState(post.above()).getBlock() instanceof FenceBlock) || !level.getBlockState(post).isFaceSturdy(level, post, Direction.UP)) {
                return Optional.of("a post is " + level.getBlockState(post.above()) + " on " + level.getBlockState(post));
            }
        }
        return Optional.empty();
    }
}
