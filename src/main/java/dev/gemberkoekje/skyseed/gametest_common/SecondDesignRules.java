package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Lookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The small buildings that come in two designs: an island gets one or the other, and it may not matter for what you find there. */
public final class SecondDesignRules {
    /** Every building with a second design, by its first one. The pool has the name of the first. */
    public static final Map<String, String> SECOND = Map.of("ruined_chapel/chapel", "ruined_chapel/bell_tower", "trail_ruins/ruins", "trail_ruins/gate",
            "cairn/shrine", "cairn/stones", "overgrown_well/well", "overgrown_well/fountain", "witch_hut/hut", "witch_hut/mushroom",
            "desert_temple/chamber", "desert_temple/pyramid");

    private static final Pattern LOOT = Pattern.compile("LootTable:\"([^\"]+)\"");
    private static final int THROWS = 400;
    /** How high the witch starts, in every theme that has her hut. */
    private static final int WITCH = 3;

    private SecondDesignRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("both_designs_have_the_same_loot", SecondDesignRules::bothDesignsHaveTheSameLoot);
        tests.put("both_designs_come_equally_often", SecondDesignRules::bothDesignsComeEquallyOften);
        tests.put("the_witch_fits_in_her_mushroom", SecondDesignRules::theWitchFitsInHerMushroom);
        tests.put("a_ladder_ends_where_you_can_stand", SecondDesignRules::aLadderEndsWhereYouCanStand);
        return tests;
    }

    /** The same chests and the same finds to brush, so that nobody has to hope for one of the two. */
    private static void bothDesignsHaveTheSameLoot(GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        SECOND.forEach((first, second) -> {
            final List<String> one = loot(template(helper, first));
            final List<String> other = loot(template(helper, second));
            if (!one.equals(other)) {
                wrong.add(first + " has " + one + " and " + second + " has " + other);
            }
        });
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    private static void bothDesignsComeEquallyOften(GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        final RandomSource dice = RandomSource.create(helper.getLevel().getSeed());
        SECOND.forEach((first, second) -> {
            final var pool = Lookup.templatePool(helper.getLevel().registryAccess(), Ids.mod(first));
            int seconds = 0;
            for (int i = 0; i < THROWS; i++) {
                final String came = pool.value().getRandomTemplate(dice).toString();
                helper.assertTrue(came.contains(first) || came.contains(second), "the pool of " + first + " gives " + came);
                seconds += came.contains(second) ? 1 : 0;
            }
            if (seconds < THROWS * 0.3 || seconds > THROWS * 0.7) {
                wrong.add(second + " came " + seconds + " times out of " + THROWS);
            }
        });
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** She starts in the middle, one block to a side at most: there must be floor everywhere, and room to stand. */
    private static void theWitchFitsInHerMushroom(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final StructureTemplate house = template(helper, "witch_hut/mushroom");
        final BlockPos corner = helper.absolutePos(new BlockPos(2, 2, 2));
        house.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        final BlockPos floor = corner.offset(house.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW).get(0).pos()).above(WITCH);
        for (final BlockPos p : BlockPos.betweenClosed(floor.offset(-1, 0, -1), floor.offset(1, 0, 1))) {
            helper.assertTrue(level.getBlockState(p).isCollisionShapeFullBlock(level, p), "a hole in the floor of the witch");
            helper.assertTrue(level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                    && level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty(), "no room for the witch");
        }
        helper.succeed();
    }

    /** The ladders to the belfry and to the witch: free all the way, and a floor beside the top. */
    private static void aLadderEndsWhereYouCanStand(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(2, 2, 2));
        for (final String name : List.of("ruined_chapel/bell_tower", "witch_hut/mushroom")) {
            final StructureTemplate building = template(helper, name);
            building.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            final List<BlockPos> ladder = building.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.LADDER).stream().map(one -> corner.offset(one.pos())).toList();
            final BlockPos top = ladder.stream().max(Comparator.comparingInt(BlockPos::getY)).orElseThrow();
            helper.assertTrue(ladder.stream().allMatch(p -> level.getBlockState(p).canSurvive(level, p)), "a ladder in " + name + " hangs on nothing");
            helper.assertTrue(isFree(level, top.above()) && isFree(level, top.above(2)), "the ladder in " + name + " ends under something");
            helper.assertTrue(Direction.Plane.HORIZONTAL.stream().map(top::relative).anyMatch(p -> level.getBlockState(p).isCollisionShapeFullBlock(level, p)
                    && isFree(level, p.above()) && isFree(level, p.above(2))), "no floor beside the top of the ladder in " + name);
            BlockPos.betweenClosed(corner, corner.offset(building.getSize())).forEach(p ->
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        }
        helper.succeed();
    }

    private static boolean isFree(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
    }

    private static StructureTemplate template(GameTestHelper helper, String name) {
        final StructureTemplate template = helper.getLevel().getStructureManager().get(Ids.mod(name)).orElseThrow();
        helper.assertTrue(template.getSize().getX() > 0, name + " is missing");
        return template;
    }

    private static List<String> loot(StructureTemplate template) {
        final List<String> loot = new ArrayList<>();
        for (final Block block : List.of(Blocks.CHEST, Blocks.BARREL, Blocks.SUSPICIOUS_GRAVEL, Blocks.SUSPICIOUS_SAND)) {
            template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block).forEach(one -> {
                final Matcher table = LOOT.matcher(String.valueOf(one.nbt()));
                loot.add(block + " " + (table.find() ? table.group(1) : ""));
            });
        }
        loot.sort(null);
        return loot;
    }
}
