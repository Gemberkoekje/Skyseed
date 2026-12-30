package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.find.Find;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.contents;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.places;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.planned;

/**
 * The finds that look as if somebody lives nearby, on really grown islands: what is on their signs, where a path shows, what
 * is in a pot and whether the kite can be fetched (SURPRISEPLAN, batch 4).
 */
final class HomelyFindRules {
    private static final int SIGN_PLACE = -4;
    private static final int PATH_PLACE = -5;
    private static final int GRAVE_PLACE = -6;
    private static final int POT_PLACE = -7;
    private static final int KITE_PLACE = -8;
    private static final String PLAINS = "minecraft:plains";
    private static final String DESERT = "minecraft:desert";

    private HomelyFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("a_signpost_can_be_read_in_every_language", HomelyFindRules::aSignpostCanBeReadInEveryLanguage);
        out.put("a_path_shows_in_sand_and_snow", HomelyFindRules::aPathShowsInSandAndSnow);
        out.put("a_pet_has_its_name_on_its_grave", HomelyFindRules::aPetHasItsNameOnItsGrave);
        out.put("one_pot_holds_something_to_eat", HomelyFindRules::onePotHoldsSomethingToEat);
        out.put("a_kite_can_be_fetched", HomelyFindRules::aKiteCanBeFetched);
        return out;
    }

    /** Grow the first island of {@code terrain} on which the find comes in a version that {@code wanted} says yes to. */
    private static PlacedFind grown(GameTestHelper helper, String terrain, String biome, String name, BlockPos center, Predicate<PlacedFind> wanted) {
        final IslandPlan plan = planned(helper.getLevel(), terrain, biome, name, center, wanted);
        WorldRules.grow(helper, helper.getLevel(), plan);
        return plan.finds().get(0);
    }

    // --- Signs ------------------------------------------------------------------------------------------------------

    /** How wide the game draws {@code text}, in pixels. Letters it isn't told about count as the widest there are. */
    private static int width(String text) {
        return text.codePoints().map(c -> c > 0x2E7F ? 9 : "i!',.:;|".indexOf(c) >= 0 ? 2 : c == 'l' ? 3 : " It[]".indexOf(c) >= 0 ? 4
                : "fk".indexOf(c) >= 0 ? 5 : 6).sum();
    }

    /** The key of what stands on one line of a sign, if that is a text everybody reads in their own language. */
    private static Optional<String> key(Component line) {
        return Optional.of(line.getContents()).filter(TranslatableContents.class::isInstance).map(it -> ((TranslatableContents) it).getKey());
    }

    /** The game cuts off what doesn't fit on a line, in whatever language. */
    private static void fits(GameTestHelper helper, SignBlockEntity sign, String key) {
        Stream.concat(Stream.of("en_us"), SettingRules.LANGUAGES.stream()).forEach(language -> {
            final String text = SettingRules.texts(language).getOrDefault(key, "");
            helper.assertTrue(!text.isBlank() && width(text) <= sign.getMaxTextLineWidth(), language + " has \"" + text + "\" for " + key
                    + ", which is " + width(text) + " pixels wide. There is room for " + sign.getMaxTextLineWidth());
        });
    }

    public static void aSignpostCanBeReadInEveryLanguage(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        int n = 0;
        for (final Find.Version version : FindRules.find(level, "signpost").vary().get(0)) {
            final boolean desert = !version.terrains().isEmpty();
            for (int arms = 1; arms <= 2; arms++) { // one of them may have fallen off
                final List<String> texts = version.signs().subList(0, arms);
                final PlacedFind find = grown(helper, desert ? "desert" : "meadow", desert ? DESERT : PLAINS, "signpost",
                        WorldRules.farAway(helper, SIGN_PLACE).offset(0, 0, -64 * n++),
                        it -> it.signs().size() == texts.size() && it.signs().values().containsAll(texts));
                final Direction left = find.site().rotation().rotate(Direction.WEST);
                final List<BlockPos> signs = find.signs().keySet().stream()
                        .sorted(Comparator.comparingInt(p -> p.getX() * left.getStepX() + p.getZ() * left.getStepZ())).toList();
                for (int arm = 0; arm < arms; arm++) {
                    final SignBlockEntity sign = (SignBlockEntity) level.getBlockEntity(signs.get(arm));
                    for (final boolean front : new boolean[]{true, false}) {
                        final Component line = sign.getText(front).getMessage(1, false);
                        helper.assertTrue(key(line).equals(Optional.of(texts.get(arm))), "the sign says " + line + " and not " + texts.get(arm));
                    }
                    fits(helper, sign, texts.get(arm));
                }
            }
        }
        helper.assertTrue(n >= 8, "only " + n + " signposts");
        helper.succeed();
    }

    public static void aPathShowsInSandAndSnow(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<String, String> islands = Map.of("meadow", PLAINS, "desert", DESERT, "frozen", "minecraft:snowy_plains");
        int n = 0;
        for (final Map.Entry<String, String> island : islands.entrySet()) {
            final String terrain = island.getKey();
            final PlacedFind find = grown(helper, terrain, island.getValue(), "signpost", WorldRules.farAway(helper, PATH_PLACE).offset(0, 0, -64 * n++), it -> true);
            final Block ground = terrain.equals("meadow") ? Blocks.DIRT_PATH : Blocks.GRAVEL;
            final List<BlockPos> path = places(find, ground);
            helper.assertTrue(path.size() >= 5, "on " + terrain + " only " + path.size() + " blocks of the path are there");
            path.forEach(p -> helper.assertTrue(level.getBlockState(p).is(ground) && level.getBlockState(p.above()).isAir()
                            && level.getBlockState(p.below()).isCollisionShapeFullBlock(level, p.below()),
                    "on " + terrain + " the path is " + level.getBlockState(p) + " between " + level.getBlockState(p.above()) + " and " + level.getBlockState(p.below())));
            if (terrain.equals("frozen")) {
                helper.assertTrue(BlockPos.betweenClosedStream(find.box().inflatedBy(3)).anyMatch(p -> level.getBlockState(p).is(Blocks.SNOW)),
                        "there is no snow, so this says nothing about it");
            }
        }
        helper.succeed();
    }

    // --- The grave --------------------------------------------------------------------------------------------------

    public static void aPetHasItsNameOnItsGrave(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Map<Block, String> loved = Map.of(Blocks.BONE_BLOCK, "skyseed.sign.best_dog", Blocks.LIGHT_BLUE_WOOL, "skyseed.sign.best_cat",
                Blocks.HAY_BLOCK, "skyseed.sign.fastest");
        int n = 0;
        for (final Map.Entry<Block, String> pet : loved.entrySet()) {
            final PlacedFind find = grown(helper, "meadow", PLAINS, "grave", WorldRules.farAway(helper, GRAVE_PLACE).offset(0, 0, -64 * n++),
                    it -> places(it, pet.getKey()).size() == 1);
            final SignBlockEntity sign = (SignBlockEntity) level.getBlockEntity(find.signs().keySet().iterator().next());
            final List<String> names = FindRules.find(level, "grave").vary().get(0).stream().filter(v -> v.signs().contains(pet.getValue()))
                    .flatMap(v -> v.names().stream()).toList();
            final String name = sign.getText(true).getMessage(1, false).getString();
            helper.assertTrue(names.contains(name) && key(sign.getText(true).getMessage(2, false)).equals(Optional.of(pet.getValue())),
                    "beside " + pet.getKey() + " the sign says " + name + " and " + sign.getText(true).getMessage(2, false));
            names.forEach(it -> helper.assertTrue(width(it) <= sign.getMaxTextLineWidth(), it + " doesn't fit on the sign"));
            fits(helper, sign, pet.getValue());
            helper.assertTrue(find.contents().isEmpty(), "there should be nothing to take from a grave");
        }
        // Wild flowers can't live in sand, and would come off.
        final PlacedFind desert = grown(helper, "desert", DESERT, "grave", WorldRules.farAway(helper, GRAVE_PLACE).offset(0, 0, -64 * n), it -> true);
        helper.assertTrue(desert.blocks().values().stream().noneMatch(state -> state.is(BlockTags.SMALL_FLOWERS))
                && places(desert, Blocks.CUT_SANDSTONE).size() == 1, "a grave in the desert is " + desert.blocks().values());
        helper.succeed();
    }

    // --- Pots -------------------------------------------------------------------------------------------------------

    public static void onePotHoldsSomethingToEat(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        int n = 0;
        for (final Block part : List.of(Blocks.OAK_TRAPDOOR, Blocks.OAK_STAIRS, Blocks.COBBLESTONE_SLAB)) { // a shelf, steps, a wall
            final PlacedFind find = grown(helper, "meadow", PLAINS, "pots", WorldRules.farAway(helper, POT_PLACE).offset(0, 0, -64 * n++),
                    it -> !places(it, part).isEmpty());
            int full = 0;
            final List<BlockPos> pots = places(find, Blocks.DECORATED_POT);
            for (final BlockPos p : pots) {
                final DecoratedPotBlockEntity pot = (DecoratedPotBlockEntity) level.getBlockEntity(p);
                // The front of a pot is on the other side than where its block looks.
                helper.assertTrue(pot.getDecorations().front().filter(it -> it != Items.BRICK).isPresent()
                                && level.getBlockState(p).getValue(BlockStateProperties.HORIZONTAL_FACING) == find.site().rotation().rotate(Direction.NORTH),
                        "a pot without a pattern in front: " + pot.getDecorations() + " on " + level.getBlockState(p));
                final ItemStack inside = pot.getTheItem();
                helper.assertTrue(inside.isEmpty() || inside.has(DataComponents.FOOD), "there is " + inside + " in a pot");
                full += inside.isEmpty() ? 0 : 1;
            }
            helper.assertTrue(pots.size() >= 4 && full == 1, full + " of " + pots.size() + " pots hold something");
        }
        helper.succeed();
    }

    // --- The kite ---------------------------------------------------------------------------------------------------

    public static void aKiteCanBeFetched(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        int n = 0;
        for (final boolean carp : new boolean[]{false, true}) {
            final PlacedFind find = grown(helper, "meadow", PLAINS, "kite", WorldRules.farAway(helper, KITE_PLACE).offset(0, 0, -64 * n++),
                    it -> it.blocks().values().stream().anyMatch(state -> state.is(BlockTags.WOOL_CARPETS)) == carp);
            find.blocks().forEach((p, state) -> helper.assertTrue(!(state.getBlock() instanceof IronBarsBlock) || level.getBlockState(p) == state,
                    "a pane of the kite is " + level.getBlockState(p) + " and not " + state));
            final List<BlockPos> rungs = places(find, Blocks.LADDER);
            helper.assertTrue(rungs.size() == 3 && rungs.get(0).getY() == find.box().minY() + 3, "the ladder should miss two rungs: " + rungs);
            for (final BlockPos rung : rungs) {
                final BlockState ladder = level.getBlockState(rung);
                helper.assertTrue(ladder.is(Blocks.LADDER) && level.getBlockState(rung.relative(ladder.getValue(LadderBlock.FACING).getOpposite())).is(BlockTags.LOGS)
                        && level.getBlockState(rung.relative(ladder.getValue(LadderBlock.FACING))).isAir(), "nobody can climb here: " + ladder);
            }
            final List<ItemStack> spare = contents(level, find);
            helper.assertTrue(spare.stream().filter(stack -> stack.is(Items.LADDER)).mapToInt(ItemStack::getCount).sum() >= 2
                    && spare.stream().anyMatch(stack -> stack.is(Items.STRING)), "there should be new rungs and some string in the barrel: " + spare);
        }
        // Between trees one has to see it. The trees stand clear of whatever is this high.
        for (final String biome : List.of("minecraft:forest", "minecraft:taiga", "minecraft:birch_forest")) {
            for (final String name : List.of("kite", "signpost")) {
                final PlacedFind find = grown(helper, "forest", biome, name, WorldRules.farAway(helper, KITE_PLACE).offset(0, 0, -64 * n++), it -> true);
                final List<BlockPos> leaves = BlockPos.betweenClosedStream(find.box()).filter(p -> level.getBlockState(p).is(BlockTags.LEAVES))
                        .map(BlockPos::immutable).toList();
                helper.assertTrue(leaves.isEmpty(), "in " + biome + " there are leaves in the " + name + ": " + leaves);
            }
        }
        helper.succeed();
    }
}
