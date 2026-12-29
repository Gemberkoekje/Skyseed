package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The Nether Fortress: how it is put together, how it stands on its island, and that you can get everywhere and out again. */
final class NetherFortressRules {
    private static final Pattern PIECE = Pattern.compile("nether_fortress/(\\w+)");
    private static final String FORTRESS = "nether_fortress";
    /** How many fortresses are put together to look at their layout. */
    private static final int LAYOUTS = 300;
    /** How many of those are planned on an island, to choose the ones to grow from. */
    private static final int ISLANDS = 100;
    /** How many islands each of the rooms on the Large islands is walked through on: the ground round it is never the same. */
    private static final int ROOM_ISLANDS = 4;

    private NetherFortressRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("nether_fortresses_are_whole_and_varied", NetherFortressRules::netherFortressesAreWholeAndVaried);
        tests.put("nether_fortresses_ask_for_the_room_they_take", NetherFortressRules::netherFortressesAskForTheRoomTheyTake);
        tests.put("you_can_walk_through_a_nether_fortress", NetherFortressRules::youCanWalkThroughANetherFortress);
        tests.put("you_can_walk_through_a_blaze_room", NetherFortressRules::youCanWalkThroughABlazeRoom);
        return tests;
    }

    private static IslandTheme theme(ServerLevel level, String name) {
        return Themes.resolve(level.registryAccess(), Id.of("skyseed:" + name));
    }

    private static String name(PoolElementStructurePiece piece) {
        final Matcher name = PIECE.matcher(piece.getElement().toString());
        return name.find() ? name.group(1) : piece.getElement().toString();
    }

    /** Every piece there is a file of: the main buildings, the bridges and the ends, or the rooms on the Large islands. */
    private static Set<String> all(ServerLevel level, boolean rooms) {
        return level.getStructureManager().listTemplates().map(t -> PIECE.matcher(t.toString())).filter(Matcher::find)
                .map(m -> m.group(1)).filter(n -> n.startsWith("blaze_") == rooms).collect(Collectors.toCollection(TreeSet::new));
    }

    private static int count(ServerLevel level, String piece, Block block) {
        final StructureTemplate template = level.getStructureManager().get(Ids.mod("nether_fortress/" + piece)).orElseThrow();
        return template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block).size();
    }

    /**
     * A fortress has one main building with one blaze spawner, a bridge out of every gate of it, something at the end of every
     * bridge and never the same thing twice, a chest, and room for it all on its island's patch. Every piece gets its turn,
     * and every main building about as often as the others.
     */
    private static void netherFortressesAreWholeAndVaried(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final JigsawConfig config = theme(level, FORTRESS).jigsaw().orElseThrow();
        final var pool = Lookup.templatePool(level.registryAccess(), config.pool());
        final Set<String> wrong = new TreeSet<>();
        final Map<String, Integer> seen = new TreeMap<>();
        double chests = 0;
        double wart = 0;
        for (int place = 0; place < LAYOUTS; place++) {
            // One world and many places, as in the game. With seeds in a row instead, the first thing it chooses is always the same.
            final BlockPos at = new BlockPos(1717 * place, 0, 971 * place);
            final List<PoolElementStructurePiece> pieces = Jigsaw.assembleCapped(level, pool, config.target(), config.depth(),
                    at, "", 0, null, level.getSeed(), config.layout()).pieces();
            final List<String> names = pieces.stream().map(NetherFortressRules::name).toList();
            new HashSet<>(names).forEach(name -> seen.merge(name, 1, Integer::sum));
            final String fortress = "fortress " + place + " of " + names;
            final int spans = (int) names.stream().filter(n -> n.startsWith("span_")).count();
            final List<String> ends = names.stream().filter(n -> n.startsWith("end")).toList();
            if (!names.get(0).startsWith("keep") || spans + ends.size() != names.size() - 1) {
                wrong.add(fortress + " should be one main building, bridges and ends");
            }
            final int gates = count(level, names.get(0), Blocks.JIGSAW) - 1; // and one that sets it on its island
            if (spans < gates || ends.size() < gates) {
                wrong.add(fortress + " has a gate without a whole bridge");
            }
            // Every piece hangs on one connector of its own and one of the piece before it. What is left over leads nowhere.
            final int connectors = names.stream().mapToInt(n -> count(level, n, Blocks.JIGSAW)).sum() - 1;
            if (connectors != 2 * (names.size() - 1)) {
                wrong.add(fortress + " has " + (connectors - 2 * (names.size() - 1)) + " open sides");
            }
            if (new HashSet<>(ends).size() != ends.size()) {
                wrong.add(fortress + " has the same end twice");
            }
            for (final PoolElementStructurePiece piece : pieces) {
                final BoundingBox b = piece.getBoundingBox().moved(-at.getX(), 0, -at.getZ());
                if (Math.max(Math.max(-b.minX(), b.maxX()), Math.max(-b.minZ(), b.maxZ())) > config.layout().within()) {
                    wrong.add(fortress + " reaches too far: " + b);
                }
            }
            final int spawners = names.stream().mapToInt(n -> count(level, n, Blocks.SPAWNER)).sum();
            final int prizes = names.stream().mapToInt(n -> count(level, n, Blocks.CHEST)).sum();
            if (spawners != 1 || prizes < 1) {
                wrong.add(fortress + " has " + spawners + " spawners and " + prizes + " chests");
            }
            chests += prizes / (double) LAYOUTS;
            wart += names.stream().mapToInt(n -> count(level, n, Blocks.NETHER_WART)).sum() / (double) LAYOUTS;
        }
        Skyseed.LOGGER.info("[skyseed] an average nether fortress has {} chests and {} nether wart; pieces {}", chests, wart, seen);
        // Before it had these pieces a fortress held 1.7 chests and 5.4 wart. Now it is about 2.3 and 7.
        helper.assertTrue(chests > 1.7 && chests < 2.7 && wart > 5.4 && wart < 8.5,
                "a fortress has much more or less in it than it should: " + chests + " chests and " + wart + " nether wart");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(4).toList());
        final Set<String> never = all(level, false);
        helper.assertTrue(never.size() >= 20, "the test needs the pieces of the fortress, but found " + never);
        never.removeAll(seen.keySet());
        helper.assertTrue(never.isEmpty(), "no fortress ever has " + never);
        seen.forEach((name, times) -> helper.assertTrue(!name.startsWith("keep") || times > LAYOUTS / 7 && times < LAYOUTS / 2.5,
                name + " is the main building of " + times + " in " + LAYOUTS + " fortresses, and each should be of about a quarter"));
        for (final String room : all(level, true)) {
            helper.assertTrue(count(level, room, Blocks.SPAWNER) == 1 && count(level, room, Blocks.CHEST) == 1,
                    room + " should have one spawner and one chest");
        }
        helper.succeed();
    }

    /** The room for an island is checked before anything of it stands there, so that has to be the room of the same layout. */
    private static void netherFortressesAskForTheRoomTheyTake(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandPlan.JigsawSite first = plan(level, FORTRESS, new BlockPos(300_000, 120, 300_000), 1).jigsaws().get(0);
        final var pool = Lookup.templatePool(level.registryAccess(), first.pool());
        final Set<Integer> sizes = new TreeSet<>();
        for (int n = 0; n < ISLANDS; n++) {
            final IslandPlan.JigsawSite site = first.at(first.origin().offset(173 * n, 0, 411 * n));
            final List<BoundingBox> built = Jigsaw.assembleCapped(level, pool, site.target(), site.depth(), site.origin(),
                    site.capPrefix(), site.capCount(), null, level.getSeed(), site.layout()).pieces().stream()
                    .map(PoolElementStructurePiece::getBoundingBox).toList();
            helper.assertTrue(built.equals(Footprint.of(level, site).pieces()), "the fortress at " + site.origin() + " is built in "
                    + built + " but asked for " + Footprint.of(level, site).pieces());
            sizes.add(built.size());
        }
        helper.assertTrue(sizes.size() > 3, "the test needs many different fortresses");
        helper.succeed();
    }

    private static IslandPlan plan(ServerLevel level, String island, BlockPos center, long seed) {
        final IslandTheme theme = theme(level, island);
        int rare = DebugForce.NO_BUILDING;
        for (int i = 0; i < theme.rareStructures().size(); i++) {
            rare = theme.rareStructures().get(i).jigsaw().pool().path().startsWith("nether_fortress/") ? i : rare;
        }
        return IslandGenerator.planIsland(level, center, theme, Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:nether_wastes")),
                RandomSource.create(seed), island.equals(FORTRESS) ? DebugForce.NONE : DebugForce.rare(rare));
    }

    private static Set<String> pieces(ServerLevel level, IslandPlan plan) {
        final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
        return Jigsaw.assembleCapped(level, Lookup.templatePool(level.registryAccess(), site.pool()), site.target(), site.depth(),
                site.origin(), site.capPrefix(), site.capCount(), null, level.getSeed(), site.layout()).pieces().stream()
                .map(NetherFortressRules::name).collect(Collectors.toCollection(TreeSet::new));
    }

    /** Islands that have every one of {@code pieces} at least {@code times} times between them, and not many more than that takes. */
    private static List<IslandPlan> islandsWith(GameTestHelper helper, String island, int row, Set<String> pieces, int times) {
        final ServerLevel level = helper.getLevel();
        final Map<IslandPlan, Set<String>> on = new LinkedHashMap<>();
        for (int n = 0; n < ISLANDS; n++) {
            // The tests of the finds and of the Trial Chamber have their own rows of places; this is beyond them.
            final IslandPlan plan = plan(level, island, WorldRules.farAway(helper, row).offset(0, 0, 8000 + 120 * n), n);
            on.put(plan, pieces(level, plan));
        }
        final List<IslandPlan> chosen = new ArrayList<>();
        for (int time = 0; time < times; time++) {
            final Set<String> missing = new TreeSet<>(pieces);
            while (!missing.isEmpty()) {
                final IslandPlan next = on.keySet().stream().max(Comparator.comparingLong((IslandPlan p) ->
                        on.get(p).stream().filter(missing::contains).count())).orElseThrow();
                helper.assertTrue(missing.removeAll(on.remove(next)), "not enough of " + ISLANDS + " islands have " + missing);
                chosen.add(next);
            }
        }
        return chosen;
    }

    /**
     * Walks a player's box over really grown fortresses with every piece there is: from the ground onto every piece, to the
     * blaze and to every chest, without a jump and without the lava, and back out. No dirt hangs below them, and a pillar is
     * only broken off where there is nothing below it.
     */
    private static void youCanWalkThroughANetherFortress(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final List<IslandPlan> islands = islandsWith(helper, FORTRESS, 0, all(level, false), 1);
        int pillars = 0;
        for (final IslandPlan plan : islands) {
            walk(helper, plan, wrong);
            for (final BoundingBox b : Footprint.of(level, plan).pieces()) {
                for (final BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY() - 8, b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
                    final BlockState there = level.getBlockState(p);
                    if (there.is(Blocks.DIRT)) {
                        wrong.add("dirt at " + p.toShortString() + " of " + plan.jigsaws().get(0).origin());
                    }
                    if (there.getBlock() instanceof WallBlock && level.getBlockState(p.below()).isAir()
                            && level.getBlockState(p.above()).is(Blocks.NETHER_BRICKS)) {
                        final BlockPos tip = p.immutable();
                        pillars++;
                        if (Stream.iterate(1, d -> d <= 12, d -> d + 1).anyMatch(d -> !level.getBlockState(tip.below(d)).isAir())) {
                            wrong.add("a broken pillar with ground below it at " + tip.toShortString() + " of " + plan.jigsaws().get(0).origin());
                        }
                    }
                }
            }
        }
        helper.assertTrue(pillars > islands.size() * 4, "the test needs broken pillars (got " + pillars + ")");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    /** The same walk through each of the rooms that are left of a fortress on the Large Nether islands. */
    private static void youCanWalkThroughABlazeRoom(GameTestHelper helper) {
        final Set<String> wrong = new TreeSet<>();
        islandsWith(helper, "nether_rocky_large", 1, all(helper.getLevel(), true), ROOM_ISLANDS)
                .forEach(plan -> walk(helper, plan, wrong));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(6).toList());
        helper.succeed();
    }

    private static void walk(GameTestHelper helper, IslandPlan plan, Set<String> wrong) {
        final ServerLevel level = helper.getLevel();
        WorldRules.grow(helper, level, plan);
        final Footprint area = Footprint.of(level, plan);
        final Walk walk = new Walk(level, area.pieces(), Set.of(Blocks.LAVA, Blocks.FIRE));
        walk.from(plan.jigsaws().get(0).origin().getY() - 1, cell -> !area.contains(cell));
        final String name = pieces(level, plan) + " at " + plan.jigsaws().get(0).origin().toShortString() + ": ";
        helper.assertTrue(!walk.seen.isEmpty(), name + "no open ground to start from");
        for (final BoundingBox b : area.pieces()) {
            if (walk.seen.keySet().stream().filter(b::isInside).count() < 4) {
                wrong.add(name + "no way onto the piece at " + b);
            }
            BlockPos.betweenClosedStream(b).filter(p -> level.getBlockState(p).is(Blocks.CHEST) || level.getBlockState(p).is(Blocks.SPAWNER))
                    .map(BlockPos::immutable).filter(p -> !walk.reaches(p))
                    .forEach(p -> wrong.add(name + "no way to the " + Lookup.blockId(level.getBlockState(p).getBlock()) + " at " + p.toShortString()));
        }
        final Set<BlockPos> trapped = walk.trapped(plan.blocks().stream().filter(b -> level.getBlockState(b.pos()).equals(b.state()))
                .map(IslandPlan.BlockPlacement::pos).collect(Collectors.toSet()));
        if (!trapped.isEmpty()) {
            wrong.add(name + "no way out from " + trapped.size() + " places, like " + trapped.stream().sorted().limit(3).map(p ->
                    level.getBlockState(p) + " on " + level.getBlockState(p.below()) + " at " + p.toShortString()).toList());
        }
    }
}
