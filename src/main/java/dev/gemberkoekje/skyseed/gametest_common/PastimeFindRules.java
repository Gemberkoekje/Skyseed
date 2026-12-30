package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import dev.gemberkoekje.skyseed.worldgen.structure.PathSurfacer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.NoteBlockEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** The finds one can do something with, on really grown islands: a tune, a record and a game to finish (SURPRISEPLAN, batch 3). */
final class PastimeFindRules {
    /** Places nobody else uses, so no other test lets go of the chunks under the walker. */
    private static final int MUSIC_PLACE = -2;
    private static final int GAME_PLACE = -3;
    /** How far a player walks in one tick. */
    private static final double PACE = 0.2158;
    /** How many ticks it takes to walk past the four plates. */
    private static final int STEPS = (int) Math.ceil(4.4 / PACE);

    private PastimeFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("a_walk_over_the_planks_plays_a_tune", PastimeFindRules::aWalkOverThePlanksPlaysATune);
        out.put("a_board_game_can_be_finished", PastimeFindRules::aBoardGameCanBeFinished);
        return out;
    }

    /** The first island on which the find {@code name} comes in a version that {@code wanted} says yes to, not grown yet. */
    private static IslandPlan planned(ServerLevel level, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        return planned(level, "meadow", "minecraft:plains", name, center, wanted);
    }

    static IslandPlan planned(ServerLevel level, String terrain, String biome, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        final Finds.Where where = FindRules.where(level, terrain, biome, center);
        return IntStream.range(0, 200).mapToObj(n -> Finds.wished(level, IslandGenerator.planIsland(level, center, where.island(), where.biome(),
                RandomSource.create(n % 10), new DebugForce(DebugForce.NO_BUILDING, false)), where, Id.of("skyseed:" + name), n, p -> true))
                .filter(plan -> plan.finds().stream().anyMatch(wanted)).findFirst().orElseThrow();
    }

    /** The same island without its animals and bees: a sheep that steps on a plate plays a note as well. */
    private static IslandPlan quiet(IslandPlan plan) {
        return new IslandPlan(plan.blocks(), plan.trees(), List.of(), List.of(), plan.jigsaws(), List.of(), plan.random(), plan.twinTheme(),
                plan.fluidTicks(), plan.scatterPositions(), plan.snow(), plan.growSpots(), plan.ground(), plan.building(), plan.finds(), plan.shape());
    }

    /** The places of {@code block} in a find. */
    static List<BlockPos> places(PlacedFind find, Block block) {
        return find.blocks().entrySet().stream().filter(e -> e.getValue().is(block)).map(Map.Entry::getKey).sorted().toList();
    }

    /** What is in the only barrel of a find that holds something. */
    static List<ItemStack> contents(ServerLevel level, PlacedFind find) {
        final Container barrel = (Container) level.getBlockEntity(find.contents().keySet().iterator().next());
        return IntStream.range(0, barrel.getContainerSize()).mapToObj(barrel::getItem).filter(stack -> !stack.isEmpty()).toList();
    }

    // --- Music ------------------------------------------------------------------------------------------------------

    public static void aWalkOverThePlanksPlaysATune(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<NoteBlockInstrument> instruments = List.of(NoteBlockInstrument.BANJO, NoteBlockInstrument.GUITAR, NoteBlockInstrument.CHIME);
        final Map<NoteBlockInstrument, List<BlockPos>> keys = new LinkedHashMap<>(); // from left to right, as one stands in front
        final Map<BlockPos, String> heard = new LinkedHashMap<>();
        final List<BlockPos> order = new ArrayList<>();
        final List<Entity> walkers = new ArrayList<>();
        final List<Direction> ways = new ArrayList<>();
        final List<BlockPos> middles = new ArrayList<>();
        for (final NoteBlockInstrument instrument : instruments) {
            final BlockPos center = WorldRules.farAway(helper, MUSIC_PLACE).offset(0, 0, -100 * keys.size());
            final IslandPlan plan = quiet(planned(level, "music_corner", center, it -> it.blocks().values().stream()
                    .anyMatch(state -> state.is(Blocks.NOTE_BLOCK) && state.getValue(BlockStateProperties.NOTEBLOCK_INSTRUMENT) == instrument)));
            WorldRules.grow(helper, level, plan);
            final PlacedFind find = plan.finds().get(0);
            // As on a snowy island, but with snow wherever it can lie: a note block with something on top stays silent.
            final BlockPos corner = new BlockPos(find.box().minX(), find.box().minY(), find.box().minZ());
            PathSurfacer.snowCover(level, corner, corner.offset(find.box().getXSpan(), 12, find.box().getZSpan()), 1.0f, RandomSource.create(1));
            LivingFindRules.awake(level, find.box().getCenter(), true);
            middles.add(find.box().getCenter());
            helper.assertTrue(contents(level, find).stream().filter(stack -> stack.has(DataComponents.JUKEBOX_PLAYABLE)).count() == 1,
                    "a music corner should have one record, and has " + contents(level, find));

            final Direction way = find.site().rotation().rotate(Direction.EAST);
            final Direction front = find.site().rotation().rotate(Direction.SOUTH);
            final List<BlockPos> row = places(find, Blocks.NOTE_BLOCK).stream()
                    .sorted(Comparator.comparingInt(p -> p.getX() * way.getStepX() + p.getZ() * way.getStepZ())).toList();
            keys.put(instrument, row);
            // Somebody who walks along at the pace of a player, from a block before the first plate.
            final Entity walker = Entities.create(EntityType.ARMOR_STAND, level);
            final BlockPos start = row.get(0).relative(front).relative(way.getOpposite());
            if (level.getBlockState(start.below()).isAir()) { // a corner can stand at the edge of its island
                level.setBlockAndUpdate(start.below(), Blocks.OAK_PLANKS.defaultBlockState());
            }
            Entities.place(walker, start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0, 0);
            level.addFreshEntity(walker);
            walkers.add(walker);
            ways.add(way);
        }
        final Consumer<NoteBlockEvent.Play> listener = event -> {
            order.add(event.getPos().immutable());
            heard.put(event.getPos().immutable(), event.getVanillaNoteId() + " " + event.getInstrument());
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, NoteBlockEvent.Play.class, listener);
        final Set<String> others = new TreeSet<>(); // whoever else is there, for the message if it goes wrong
        final int[] steps = new int[1];
        for (int tick = 5; tick < 80; tick++) {
            helper.runAfterDelay(tick, () -> {
                // The two halves of a corner can be in two chunks, and a busy server wakes them one after the other.
                if (steps[0] == STEPS || !keys.values().stream().flatMap(List::stream).allMatch(level::isPositionEntityTicking)) {
                    return;
                }
                steps[0]++;
                middles.forEach(middle -> level.getEntities((Entity) null, new AABB(middle).inflate(6), e -> !walkers.contains(e))
                        .forEach(e -> others.add(EntityType.getKey(e.getType()).toString())));
                for (int n = 0; n < walkers.size(); n++) {
                    final Entity walker = walkers.get(n);
                    walker.setPos(walker.getX() + ways.get(n).getStepX() * PACE, walker.getY(), walker.getZ() + ways.get(n).getStepZ() * PACE);
                }
            });
        }
        helper.runAfterDelay(85, () -> {
            NeoForge.EVENT_BUS.unregister(listener);
            walkers.forEach(Entity::discard);
            helper.assertTrue(steps[0] == STEPS, "the ground was asleep, so there were only " + steps[0] + " steps");
            keys.forEach((instrument, row) -> {
                final List<BlockPos> played = order.stream().filter(row::contains).toList();
                helper.assertTrue(played.equals(row), "whoever walks past the " + instrument + " hears " + played + " and not " + row
                        + ", and these were there too: " + others);
                final List<String> notes = row.stream().map(heard::get).toList();
                final List<String> tune = Stream.of(6, 8, 10, 6).map(note -> note + " " + instrument).toList();
                helper.assertTrue(notes.equals(tune), "the tune is " + notes + " and not " + tune);
            });
            middles.forEach(middle -> LivingFindRules.awake(level, middle, false));
            helper.succeed();
        });
    }

    // --- The game ---------------------------------------------------------------------------------------------------

    /** Whether {@code piece} has three in a row on the nine squares. */
    private static boolean wins(char[] board, char piece) {
        final int[][] lines = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}};
        return Stream.of(lines).anyMatch(line -> IntStream.of(line).allMatch(n -> board[n] == piece));
    }

    private static boolean winsAfter(char[] board, char piece, int square) {
        final char[] next = board.clone();
        next[square] = piece;
        return wins(next, piece);
    }

    public static void aBoardGameCanBeFinished(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, Block> colors = Map.of("white", Blocks.WHITE_CANDLE, "orange", Blocks.ORANGE_CANDLE, "red", Blocks.RED_CANDLE);
        final Map<Integer, String> boards = new TreeMap<>();
        colors.forEach((color, candle) -> {
            for (int pieces = 2; pieces <= 4; pieces++) { // of the candles: just begun, one move to win, won
                final int count = pieces;
                final IslandPlan plan = planned(level, "board_game", WorldRules.farAway(helper, GAME_PLACE).offset(0, 0, -64 * boards.size()),
                        find -> places(find, candle).size() == count);
                final PlacedFind find = plan.finds().get(0);
                final char[] board = board(find);
                final boolean candles = wins(board, 'C');
                final boolean pots = wins(board, 'P');
                final long potted = new String(board).chars().filter(c -> c == 'P').count();
                helper.assertTrue(candles == (count == 4) && !pots && potted == (count == 4 ? 3 : count), "this board is wrong: " + new String(board));
                helper.assertTrue(count != 3 || board[8] == ' ' && winsAfter(board, 'C', 8) && winsAfter(board, 'P', 8),
                        "the front corner should win for both: " + new String(board));
                if (boards.put(count, new String(board)) == null) { // the pieces to finish it with are in the barrel, in the right colour
                    WorldRules.grow(helper, level, plan);
                    final List<ItemStack> spare = contents(level, find);
                    helper.assertTrue(spare.stream().filter(stack -> stack.is(candle.asItem())).mapToInt(ItemStack::getCount).sum() >= 4
                            && spare.stream().anyMatch(stack -> stack.is(Items.FLOWER_POT)), "with " + color + " candles there is only " + spare);
                }
            }
        });
        helper.succeed();
    }

    /** The nine squares of the board as one sees them from the front, row by row: {@code C} for candles, {@code P} for a pot. */
    private static char[] board(PlacedFind find) {
        final Direction right = find.site().rotation().rotate(Direction.EAST);
        final Direction front = find.site().rotation().rotate(Direction.SOUTH);
        final BlockPos middle = new BlockPos(find.box().getCenter().getX(), find.box().minY() + 2, find.box().getCenter().getZ());
        final char[] out = new char[9];
        for (int n = 0; n < 9; n++) {
            final BlockState there = find.blocks().getOrDefault(middle.relative(right, n % 3 - 1).relative(front, n / 3 - 1), Blocks.AIR.defaultBlockState());
            out[n] = there.getBlock() instanceof CandleBlock ? 'C' : there.getBlock() instanceof FlowerPotBlock ? 'P' : ' ';
        }
        return out;
    }
}
