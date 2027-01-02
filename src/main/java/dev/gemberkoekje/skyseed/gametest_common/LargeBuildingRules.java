package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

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
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The large buildings of the huge islands (EPICSTRUCTUREPLAN): a core that is always the same, with parts that come in several
 * looks. A new one needs its own line in {@link #LARGE}, with the places somebody must be able to get to.
 */
final class LargeBuildingRules {
    /** How often a building is put together to see all its looks; the chance that one of twelve never comes is one in a million. */
    private static final int TRIES = 40;
    /**
     * How many islands of every kind get each of their large buildings. Six only show that nothing broke: for a new building,
     * try 40 or 100 once.
     */
    private static final int ISLANDS = 6;
    /**
     * Where they grow. Always the same places, for every building, because the shape of an island follows from its place: a
     * test's own place is another one in every run. It is farther out than the game ever puts a test.
     */
    private static final BlockPos ISLANDS_AT = new BlockPos(20_000_000, 120, 0);
    private static final double JUMP = 1.25;
    private static final double TALL = 1.8;
    /** So many steps make a staircase. */
    private static final int STAIRCASE = 3;
    /** How deep the walls of a large building go without a cellar. The island has no caves up to here either. */
    private static final int SKIN = 4;
    /** What a machine of Create saves while it turns. When it stands still, the speed is 0.0 or isn't there. */
    private static final Pattern TURNS = Pattern.compile("\\bSpeed:(?!-?0\\.0f)");
    /** How the block of a machine of another mod shows that it is on. */
    private static final Pattern ON = Pattern.compile("\\b(?:active|powered)=true");
    private static final BlockPos PULLEY = new BlockPos(7, 13, -1);
    private static final Pattern SPEED = Pattern.compile("\\bSpeed:(-?[0-9.]+)f");
    private static final BlockPos NO_LEVER = BlockPos.ZERO;
    /** How high the eyes of a player are, and how far they can reach from there. */
    private static final double EYES = 1.62;
    private static final double REACH = 4.5;
    private static final Pattern PIECE = Pattern.compile("skyseed:([a-z0-9_/]+)");

    /** A place somebody must be able to get to, seen from the anchor, and the piece it is in ("" for the core). */
    private record Place(String name, String piece, BlockPos at) {}

    /**
     * A machine. One of Create turns; one of another mod says in its block whether it is on, and is off in the file.
     *
     * @param mods  what has to be there for it to run
     * @param at    what turns or goes on, seen from the anchor
     * @param lever the lever or switch somebody has to use before it runs, or {@link #NO_LEVER} if it runs by itself
     * @param moves where something stood that goes round with it, so that these places are empty once it runs
     */
    private record Machine(String name, Set<String> mods, BlockPos at, BlockPos lever, List<BlockPos> moves) {
        /** One of Create. */
        Machine(String name, BlockPos at, BlockPos lever, List<BlockPos> moves) {
            this(name, Set.of("create"), at, lever, moves);
        }

        /** One that runs by itself and only goes on. */
        Machine(String name, Set<String> mods, BlockPos at) {
            this(name, mods, at, NO_LEVER, List.of());
        }

        boolean here() {
            return mods.stream().allMatch(Lookup::modLoaded);
        }
    }

    /**
     * What to know about a large building.
     *
     * @param mods     the mods it needs, or it doesn't come
     * @param parts    how many parts it has besides its core
     * @param looks    how many pieces there are for those parts
     * @param outside  where somebody comes in, seen from the anchor
     * @param water    where its water may be, seen from the anchor
     * @param machines what runs in it
     * @param onPurpose slabs with half a block of air over them that belong there, seen from the anchor
     */
    private record Large(Set<String> mods, int parts, int looks, BlockPos outside, List<Place> places, List<BoundingBox> water, List<Machine> machines,
                         Set<BlockPos> onPurpose) {
        Large(Set<String> mods, int parts, int looks, BlockPos outside, List<Place> places, List<BoundingBox> water, List<Machine> machines) {
            this(mods, parts, looks, outside, places, water, machines, Set.of());
        }
    }

    private static final Map<String, Large> LARGE = Map.of(
            "ruined_chapel/grand", new Large(Set.of(), 4, 12, new BlockPos(0, 1, -13), List.of(
                    new Place("the nave", "", new BlockPos(0, 1, 0)),
                    new Place("the organ loft", "", new BlockPos(0, 7, -9)),
                    new Place("the chest on the loft", "", new BlockPos(5, 7, -9)),
                    new Place("the west gallery", "", new BlockPos(-6, 7, -4)),
                    new Place("the choir's chest", "", new BlockPos(0, 3, 10)),
                    new Place("the crypt", "", new BlockPos(0, -5, 5)),
                    new Place("the founder's chest", "", new BlockPos(0, -4, 10)),
                    new Place("the east arm", "", new BlockPos(8, 1, 4)),
                    new Place("the side room of the crypt", "", new BlockPos(-6, -5, -2)),
                    new Place("the ringers' floor", "", new BlockPos(-5, 7, -9)),
                    new Place("the belfry", "", new BlockPos(-5, 13, -8)),
                    new Place("the churchyard", "", new BlockPos(-9, 1, 11)),
                    new Place("the lookout", "tower_crown", new BlockPos(-7, 18, -11)),
                    new Place("the scaffold", "arm_masons", new BlockPos(9, 5, 5)),
                    new Place("the top of the scaffold", "arm_masons", new BlockPos(9, 9, 4))),
                    List.of(), List.of()),
            "magitech_workshop/grand", new Large(Set.of("create", "irons_spellbooks"), 4, 12, new BlockPos(-1, 1, 11), List.of(
                    new Place("the hall", "", new BlockPos(-1, 1, 1)),
                    new Place("the hall's chest", "", new BlockPos(-3, 1, 2)),
                    new Place("the library", "", new BlockPos(-1, 8, -3)),
                    new Place("the chest in the library", "", new BlockPos(3, 8, -4)),
                    new Place("the foot of the tower", "", new BlockPos(-8, 1, -6)),
                    new Place("the study", "", new BlockPos(-8, 8, -6)),
                    new Place("the top of the tower", "", new BlockPos(-8, 14, -7)),
                    new Place("the cellar", "", new BlockPos(0, -5, 0)),
                    new Place("the chest in the cellar", "", new BlockPos(1, -5, 4)),
                    new Place("the vault", "", new BlockPos(-9, -5, -6)),
                    new Place("the west wing", "", new BlockPos(-8, 1, 1))),
                    List.of(new BoundingBox(9, 0, -11, 9, 8, 7), new BoundingBox(-9, 0, 0, -9, 0, 4)), List.of(
                    new Machine("the upper wheel", new BlockPos(9, 6, -4), NO_LEVER, List.of()),
                    new Machine("the lower wheel", new BlockPos(9, 2, 3), NO_LEVER, List.of()),
                    new Machine("the press", new BlockPos(3, 4, 3), NO_LEVER, List.of()),
                    new Machine("the millstone", new BlockPos(4, 2, -3), NO_LEVER, List.of()),
                    new Machine("the top of the tower", new BlockPos(-8, 13, -6), NO_LEVER, List.of(new BlockPos(-8, 14, -6))))),
            "essence_farm/grand", new Large(Set.of("create", "mysticalagriculture"), 4, 12, new BlockPos(-2, 1, 11), List.of(
                    new Place("the field", "", new BlockPos(3, 2, 1)),
                    new Place("the way down", "", new BlockPos(-7, -2, 2)),
                    new Place("the engine room", "", new BlockPos(3, -5, 1)),
                    new Place("the chest in the engine room", "", new BlockPos(1, -5, -2)),
                    new Place("the water wheel", "", new BlockPos(6, -4, -9)),
                    new Place("the mill", "", new BlockPos(-10, 1, -8)),
                    new Place("the cellar of the mill", "", new BlockPos(-9, -5, -8)),
                    new Place("the stage of the mill", "", new BlockPos(-9, 7, -9)),
                    new Place("the cap of the mill", "", new BlockPos(-9, 12, -9)),
                    new Place("the barn", "", new BlockPos(-10, 2, 10))),
                    List.of(new BoundingBox(3, 1, -8, 3, 1, -1), new BoundingBox(3, 1, -8, 10, 1, -8), new BoundingBox(3, -5, -8, 10, 0, -8),
                            new BoundingBox(-11, -6, -10, -7, -6, -6)), List.of(
                    new Machine("the water wheel", new BlockPos(8, -3, -8), NO_LEVER, List.of()),
                    new Machine("the sails", new BlockPos(-9, 15, -5), NO_LEVER, List.of(new BlockPos(-9, 15, -4), new BlockPos(-9, 21, -4))),
                    new Machine("the millstone", new BlockPos(-8, 2, -8), NO_LEVER, List.of()),
                    new Machine("the harvester", new BlockPos(3, 1, 2), new BlockPos(3, -2, 4),
                            List.of(new BlockPos(3, 2, 2), new BlockPos(10, 2, 2), new BlockPos(10, 2, 3), new BlockPos(-4, 2, 1))))),
            "freight_depot/grand", new Large(Set.of("create", "immersiveengineering"), 4, 12, new BlockPos(4, 1, 10), List.of(
                    new Place("the platform", "", new BlockPos(0, 2, -5)),
                    new Place("the hall", "", new BlockPos(1, 2, 1)),
                    new Place("the west end", "", new BlockPos(-6, 3, 1)),
                    new Place("the chest in the west end", "", new BlockPos(-3, 2, 3)),
                    new Place("the cellar", "", new BlockPos(-1, -5, 2)),
                    new Place("the chest in the cellar", "", new BlockPos(3, -5, 6)),
                    new Place("the shaft of the lift", "", new BlockPos(8, -5, 1)),
                    new Place("the loft", "", new BlockPos(1, 9, 1)),
                    new Place("the chest in the loft", "", new BlockPos(4, 9, -1)),
                    new Place("the terrace", "", new BlockPos(7, 9, 3)),
                    new Place("the pulley", "", new BlockPos(7, 14, -1)),
                    new Place("the arm of the crane", "", new BlockPos(7, 14, -8)),
                    new Place("the train", "", new BlockPos(-6, 4, -9)),
                    new Place("the covered wagon", "", new BlockPos(7, 4, -9))),
                    List.of(new BoundingBox(10, 1, -1, 10, 8, 8)), List.of(
                    new Machine("the water wheel", new BlockPos(10, 3, 2), NO_LEVER, List.of()),
                    new Machine("the lift", new BlockPos(7, 13, -1), NO_LEVER, List.of()))),
            "substation/grand", new Large(Set.of("immersiveengineering", "ae2"), 4, 12, new BlockPos(-2, 1, 14), List.of(
                    new Place("the hall", "", new BlockPos(-6, 1, 5)),
                    new Place("the empty place", "", new BlockPos(-2, 1, 4)),
                    new Place("the gallery", "", new BlockPos(-8, 7, 3)),
                    new Place("the chest where the mast came in", "", new BlockPos(1, 7, 8)),
                    new Place("the control room", "", new BlockPos(-2, 7, -9)),
                    new Place("the chest in the control room", "", new BlockPos(-4, 7, -9)),
                    new Place("the cellar", "", new BlockPos(-6, -5, 2)),
                    new Place("the chest in the cellar", "", new BlockPos(-6, -5, -3)),
                    new Place("the west room", "", new BlockPos(-13, 1, 2)),
                    new Place("the yard", "", new BlockPos(7, 1, -5)),
                    new Place("the platform of the windmill", "", new BlockPos(9, 18, -7)),
                    new Place("the mast that fell", "", new BlockPos(8, 8, 2))),
                    List.of(), List.of(
                    new Machine("the lamp in the yard", Set.of("immersiveengineering"), new BlockPos(4, 8, -12)),
                    new Machine("the lamp behind the switch", Set.of("immersiveengineering"), new BlockPos(-3, 9, -8), new BlockPos(0, 8, -10), List.of()),
                    new Machine("what makes the crystals grow", Set.of("immersiveengineering", "ae2"), new BlockPos(-8, -6, 2)))),
            "distillery/grand", new Large(Set.of("immersiveengineering", "irons_spellbooks"), 4, 12, new BlockPos(1, 1, 13), List.of(
                    new Place("the bottling room", "", new BlockPos(1, 1, -1)),
                    new Place("the fire", "", new BlockPos(-5, 1, -1)),
                    new Place("the pot", "", new BlockPos(-9, 5, 2)),
                    new Place("the chest in the pot", "", new BlockPos(-7, 5, -4)),
                    new Place("the neck", "", new BlockPos(-2, 16, -1)),
                    new Place("the study", "", new BlockPos(1, 6, -3)),
                    new Place("the chest in the study", "", new BlockPos(3, 6, -5)),
                    new Place("the cellar", "", new BlockPos(-1, -5, -1)),
                    new Place("the west end of the cellar", "", new BlockPos(-4, -5, -1)),
                    new Place("the chest in the cellar", "", new BlockPos(2, -5, -5)),
                    new Place("the foot of the tower", "", new BlockPos(7, 1, -1)),
                    new Place("the top of the tower", "", new BlockPos(7, 20, -2))),
                    List.of(new BoundingBox(9, 7, -1, 9, 20, -1), new BoundingBox(9, 7, 0, 9, 7, 5), new BoundingBox(9, 0, 5, 9, 6, 5),
                            new BoundingBox(3, 0, 5, 9, 0, 5), new BoundingBox(3, -2, 5, 3, -1, 5)), List.of(
                    new Machine("the lamp by the path", Set.of("immersiveengineering"), new BlockPos(3, 5, 8)),
                    new Machine("the last lamp", Set.of("immersiveengineering"), new BlockPos(-3, 5, 8))),
                    Set.of(new BlockPos(9, 19, -2), // a step of the winding stairs, under what is left of the roof
                            new BlockPos(-3, -3, -3)))); // the cage in the cellar is open at the top

    /** The lift of the Sky-Freight Depot with all that stands on it, hanging at the loft as in the file, seen from the anchor. */
    private static final BoundingBox LIFT = new BoundingBox(6, 8, -2, 8, 12, 0);
    /** The floors it comes past, from top to bottom, and how high somebody stands there. */
    private static final Map<String, Integer> FLOORS = new LinkedHashMap<>();
    static {
        FLOORS.put("the loft", 9);
        FLOORS.put("the hall", 2);
        FLOORS.put("the cellar", -5);
    }

    private LargeBuildingRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        tests.put("large_buildings_come_in_every_look", LargeBuildingRules::largeBuildingsComeInEveryLook);
        tests.put("large_buildings_hold_together", LargeBuildingRules::largeBuildingsHoldTogether);
        tests.put("large_buildings_keep_running", LargeBuildingRules::largeBuildingsKeepRunning);
        tests.put("large_buildings_stand_on_their_island", LargeBuildingRules::largeBuildingsStandOnTheirIsland);
        tests.put("the_large_distillery_stands_on_the_sand_of_its_island", LargeBuildingRules::theLargeDistilleryStandsOnTheSandOfItsIsland);
        tests.put("the_lift_of_the_large_depot_has_its_levers_in_reach", LargeBuildingRules::theLiftOfTheLargeDepotHasItsLeversInReach);
        tests.put("no_tree_grows_where_a_large_building_turns", LargeBuildingRules::noTreeGrowsWhereALargeBuildingTurns);
        tests.put("the_signs_in_the_large_buildings_can_be_read", LargeBuildingRules::theSignsInTheLargeBuildingsCanBeRead);
        return tests;
    }

    // ------------------------------------------------------------------------------------------------- putting it together

    /** A large building that has been put together: where its anchor is, and which way it is turned. */
    private record Built(String name, Jigsaw.Assembly assembly, BlockPos anchor) {
        List<PoolElementStructurePiece> pieces() {
            return assembly.pieces();
        }

        BoundingBox box() {
            return pieces().get(0).getBoundingBox();
        }

        /** The files of its parts, without the folder. */
        Set<String> looks() {
            final Set<String> looks = new TreeSet<>();
            pieces().stream().skip(1).forEach(piece -> looks.add(file(piece).substring(name.length() + 1)));
            return looks;
        }

        BlockPos at(BlockPos seenFromTheAnchor) {
            return anchor.offset(seenFromTheAnchor.rotate(pieces().get(0).getRotation()));
        }

        /** A place in the building as its builder sees it, whichever way it is turned. */
        BlockPos seenFromTheAnchor(BlockPos p) {
            return p.subtract(anchor).rotate(switch (pieces().get(0).getRotation()) {
                case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
                case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
                default -> pieces().get(0).getRotation();
            });
        }
    }

    private static String file(PoolElementStructurePiece piece) {
        final Matcher file = PIECE.matcher(piece.getElement().toString());
        return file.find() ? file.group(1) : piece.getElement().toString();
    }

    private static Built build(ServerLevel level, String name, int depth, Jigsaw.Layout layout, BlockPos origin, long seed) {
        final Jigsaw.Assembly assembly = Jigsaw.assembleCapped(level, Lookup.templatePool(level.registryAccess(), Ids.mod(name)),
                Id.of("minecraft:bottom"), depth, origin, "", 0, null, seed, layout);
        final BlockPos anchor = level.getStructureManager().get(Ids.mod(name)).orElseThrow()
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW).stream()
                .filter(jigsaw -> jigsaw.nbt().toString().contains("minecraft:bottom")).findFirst().orElseThrow().pos();
        return new Built(name, assembly, origin.atY(assembly.pieces().get(0).getBoundingBox().minY() + anchor.getY()));
    }

    private static Built build(ServerLevel level, RareStructure entry, BlockPos origin, long seed) {
        return build(level, entry.jigsaw().pool().path(), entry.jigsaw().depth(), entry.jigsaw().layout(), origin, seed);
    }

    /** Every large building, with one of the entries it has on an island. */
    private static Map<String, RareStructure> entries(ServerLevel level) {
        final Map<String, RareStructure> entries = new TreeMap<>();
        islands(level).forEach((island, theme) -> theme.rareStructures().stream().filter(rare -> LARGE.containsKey(rare.jigsaw().pool().path()))
                .forEach(rare -> entries.put(rare.jigsaw().pool().path(), rare)));
        return entries;
    }

    /** The same on both islands, except for its weight: that depends on what else can come there. */
    private static boolean sameBuilding(RareStructure one, RareStructure other) {
        return new RareStructure(one.chance(), other.weight(), one.jigsaw(), one.mobs(), one.suppressPond(), one.pondRadius(), one.biomes(), one.twin(),
                one.dimension(), one.requires(), one.explorable()).equals(other);
    }

    private static Map<String, IslandTheme> islands(ServerLevel level) {
        final Map<String, IslandTheme> islands = new TreeMap<>();
        for (final var key : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME).keySet()) {
            islands.put(Id.of(key.toString()).path(), Themes.resolve(level.registryAccess(), Id.of(key.toString())));
        }
        return islands;
    }

    private static void fill(ServerLevel level, BoundingBox box, int top, BlockState state) {
        for (final BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), top, box.maxZ())) {
            level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static Iterable<BlockPos> cells(BoundingBox box) {
        return BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }

    // ------------------------------------------------------------------------------------------------------- the tests

    /** Every part is there every time, inside its building, and every look comes at some time. Only huge islands have one. */
    public static void largeBuildingsComeInEveryLook(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        islands(level).forEach((island, theme) -> theme.rareStructures().stream().map(rare -> rare.jigsaw().pool().path())
                .filter(pool -> LARGE.containsKey(pool) && !island.startsWith("huge_")).forEach(pool -> wrong.add(pool + " on " + island)));
        final var entries = entries(level);
        helper.assertTrue(entries.keySet().equals(LARGE.keySet()), "large buildings without an island: " + entries.keySet());
        islands(level).forEach((island, theme) -> theme.rareStructures().stream()
                .filter(rare -> LARGE.containsKey(rare.jigsaw().pool().path()) && !sameBuilding(rare, entries.get(rare.jigsaw().pool().path())))
                .forEach(rare -> wrong.add(rare.jigsaw().pool() + " is another one on " + island)));
        entries.forEach((name, entry) -> {
            final Large large = LARGE.get(name);
            if (!large.mods().equals(Set.copyOf(entry.requires())) || entry.requiresPresent() != large.mods().stream().allMatch(Lookup::modLoaded)) {
                wrong.add(name + " comes with " + entry.requires());
            }
            final Set<String> looks = new TreeSet<>();
            final Set<Rotation> turned = new TreeSet<>();
            for (int n = 0; n < TRIES; n++) {
                final Built built = build(level, entry, WorldRules.farAway(helper, 40).offset(64 * n, 0, 0), n);
                looks.addAll(built.looks());
                turned.add(built.pieces().get(0).getRotation());
                if (built.pieces().size() != 1 + large.parts()) {
                    wrong.add(name + " has " + built.looks());
                }
                built.pieces().stream().skip(1).filter(part -> !contains(built.box(), part.getBoundingBox()))
                        .forEach(part -> wrong.add(file(part) + " sticks out"));
            }
            if (looks.size() != large.looks()) {
                wrong.add(name + " only comes with " + looks);
            }
            if (!turned.equals(ways(entry))) {
                wrong.add(name + " stands " + turned);
            }
        });
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** Which ways a building may be turned. A machine of Immersive Engineering stops when it is. */
    private static Set<Rotation> ways(RareStructure entry) {
        return entry.jigsaw().layout().unturned() ? Set.of(Rotation.NONE) : Set.of(Rotation.values());
    }

    private static boolean contains(BoundingBox outer, BoundingBox inner) {
        return inner.minX() >= outer.minX() && inner.maxX() <= outer.maxX() && inner.minY() >= outer.minY()
                && inner.maxY() <= outer.maxY() && inner.minZ() >= outer.minZ() && inner.maxZ() <= outer.maxZ();
    }

    /**
     * Every look of every part, built for real: nothing in it can fall or pop off, its chests open, its mobs have room, its
     * spawners are in the dark, and there is a way in and out again to every floor.
     */
    public static void largeBuildingsHoldTogether(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        int place = 0;
        for (final var entry : entries(level).entrySet()) {
            final Set<String> seen = new HashSet<>();
            for (int n = 0; n < TRIES; n++) {
                final Built built = build(level, entry.getValue(), WorldRules.farAway(helper, 41).offset(0, 0, 64 * place), n);
                if (!seen.addAll(built.looks())) {
                    continue; // nothing new
                }
                place++;
                final BoundingBox box = built.box();
                fill(level, box.inflatedBy(1), built.anchor().getY(), Blocks.DIRT.defaultBlockState());
                built.assembly().place(level, false);
                GenerationJob.linkConnections(level, built.anchor().above());
                faults(level, built, entry.getValue()).forEach(fault -> wrong.add(entry.getKey() + " " + built.looks() + ": " + fault));
                fill(level, box.inflatedBy(1), box.maxY() + 1, Blocks.AIR.defaultBlockState());
            }
            if (seen.size() != LARGE.get(entry.getKey()).looks()) {
                wrong.add(entry.getKey() + " was only looked at with " + seen);
            }
        }
        wrong.forEach(fault -> Skyseed.LOGGER.error("[skyseed] large building: {}", fault));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong, see the log. The first: " + wrong.stream().limit(4).toList());
        helper.succeed();
    }

    /**
     * Every large building a while after it was built, turned every way it may be: its water is where it belongs, nothing came
     * off, and with their mods its machines run. Without them there are no wheels to stop the water, and it has to stay in its
     * place too.
     */
    public static void largeBuildingsKeepRunning(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<Built> all = new ArrayList<>();
        entries(level).forEach((name, entry) -> {
            final Set<Rotation> turned = new HashSet<>();
            for (int n = 0; n < TRIES; n++) {
                final Built built = build(level, entry, WorldRules.farAway(helper, 42).offset(0, 0, 64 * all.size()), n);
                if (!turned.add(built.pieces().get(0).getRotation())) {
                    continue; // seen it from this side
                }
                fill(level, built.box().inflatedBy(1), built.anchor().getY(), Blocks.DIRT.defaultBlockState());
                built.assembly().place(level, false);
                GenerationJob.linkConnections(level, built.anchor().above());
                LivingFindRules.awake(level, built.anchor(), true);
                all.add(built);
            }
        });
        helper.assertTrue(all.size() == entries(level).values().stream().mapToInt(entry -> ways(entry).size()).sum(),
                "only looked at " + all.size() + " buildings");
        final Set<String> wrong = new TreeSet<>();
        helper.runAfterDelay(80, () -> {
            for (final Built built : all) {
                for (final Machine machine : LARGE.get(built.name()).machines()) {
                    final BlockPos lever = built.at(machine.lever());
                    if (!machine.lever().equals(NO_LEVER) && machine.here()) {
                        if (runs(level, built.at(machine.at()))) {
                            wrong.add(built.name() + ": " + machine.name() + " didn't wait for its lever");
                        }
                        if (!use(helper, lever)) {
                            wrong.add(built.name() + ": nothing to pull for " + machine.name());
                        }
                    }
                }
            }
        });
        helper.runAfterDelay(194, () -> { // a windmill of Immersive Engineering only looks every 128 ticks whether it can turn, and then AE2 takes 50
            for (final Built built : all) {
                stopped(level, built).forEach(fault -> wrong.add(built.name() + " " + built.pieces().get(0).getRotation() + " " + built.looks()
                        + ": " + fault));
                level.getEntitiesOfClass(Entity.class, around(built), it -> !(it instanceof Player)).forEach(Entity::discard);
                fill(level, built.box().inflatedBy(1), built.box().maxY() + 1, Blocks.AIR.defaultBlockState());
                LivingFindRules.awake(level, built.anchor(), false);
            }
            wrong.forEach(fault -> Skyseed.LOGGER.error("[skyseed] large building after a while: {}", fault));
            helper.assertTrue(wrong.isEmpty(), wrong.size() + " things went wrong, see the log. The first: " + wrong.stream().limit(4).toList());
            helper.succeed();
        });
    }

    /** The orange and brown ground round the Distillery becomes sand on an island of sand, and stays as it is on Badlands. */
    public static void theLargeDistilleryStandsOnTheSandOfItsIsland(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final String name = "distillery/grand";
        final RareStructure entry = entries(level).get(name);
        int seed = 0;
        while (!build(level, entry, BlockPos.ZERO, seed).looks().contains("yard_cacti")) {
            seed++; // this one has red sand of its own
        }
        final Map<Block, Map<Block, Integer>> ground = new HashMap<>();
        for (final Block sand : List.of(Blocks.SAND, Blocks.RED_SAND)) {
            final Built built = build(level, entry, WorldRules.farAway(helper, 60).offset(0, 0, 64 * ground.size()), seed);
            final int floor = built.anchor().getY();
            final BoundingBox around = built.box().inflatedBy(1);
            fill(level, around, floor - 1, Blocks.SANDSTONE.defaultBlockState());
            for (final BlockPos p : BlockPos.betweenClosed(around.minX(), floor, around.minZ(), around.maxX(), floor, around.maxZ())) {
                level.setBlock(p, sand.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            built.assembly().place(level, false);
            final Map<Block, Integer> count = new HashMap<>();
            for (final BlockPos p : BlockPos.betweenClosed(around.minX(), floor, around.minZ(), around.maxX(), floor, around.maxZ())) {
                count.merge(level.getBlockState(p).getBlock(), 1, Integer::sum);
            }
            ground.put(sand, count);
            fill(level, around, around.maxY() + 1, Blocks.AIR.defaultBlockState());
        }
        final Map<Block, Integer> desert = ground.get(Blocks.SAND);
        final Map<Block, Integer> badlands = ground.get(Blocks.RED_SAND);
        helper.assertTrue(Stream.of(Blocks.ORANGE_TERRACOTTA, Blocks.RED_SAND, Blocks.RED_TERRACOTTA, Blocks.COARSE_DIRT).noneMatch(desert::containsKey),
                "orange or brown ground on an island of sand: " + desert);
        helper.assertTrue(badlands.getOrDefault(Blocks.ORANGE_TERRACOTTA, 0) > 10 && !badlands.containsKey(Blocks.RED_TERRACOTTA)
                && badlands.getOrDefault(Blocks.COARSE_DIRT, 0) > 10
                && badlands.get(Blocks.TERRACOTTA) > desert.get(Blocks.TERRACOTTA) + 10, "the ground on Badlands changed: " + badlands);
        helper.succeed();
    }

    /** A worn sign that explains a machine: where it is, what its texts are called, and how many lines it has. */
    private record Sign(BlockPos at, String name, int lines) {}

    private static final Map<String, List<Sign>> SIGNS = Map.of(
            "ruined_chapel/grand", List.of(),
            "magitech_workshop/grand", List.of(new Sign(new BlockPos(2, 1, 7), "press", 4), new Sign(new BlockPos(4, 2, -2), "millstone", 4)),
            "essence_farm/grand", List.of(new Sign(new BlockPos(-10, 2, -10), "flour", 4), new Sign(new BlockPos(3, -5, 3), "harvester", 4)),
            "freight_depot/grand", List.of(new Sign(new BlockPos(4, 3, 1), "lift", 4), new Sign(new BlockPos(5, 10, 0), "loft_lever", 4)),
            "substation/grand", List.of(new Sign(new BlockPos(0, 7, -10), "light_switch", 3), new Sign(new BlockPos(-9, -4, 1), "crystals", 4)),
            "distillery/grand", List.of(new Sign(new BlockPos(0, 2, 0), "steam", 4)));

    /**
     * Every sign hangs in its place in every look and whichever way the building is turned, with its own texts, which fit in every
     * language. Nobody can write over it, and there is a place in front of it where somebody can stand and read it.
     */
    public static void theSignsInTheLargeBuildingsCanBeRead(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        int place = 0;
        for (final var entry : entries(level).entrySet()) {
            final List<Sign> signs = SIGNS.get(entry.getKey());
            final Set<Object> seen = new HashSet<>();
            for (int n = 0; n < TRIES && !signs.isEmpty(); n++) {
                final Built built = build(level, entry.getValue(), WorldRules.farAway(helper, 63).offset(0, 0, 64 * place), n);
                if (!(seen.addAll(built.looks()) | seen.add(built.pieces().get(0).getRotation()))) {
                    continue; // nothing new
                }
                place++;
                fill(level, built.box().inflatedBy(1), built.anchor().getY(), Blocks.DIRT.defaultBlockState());
                built.assembly().place(level, false);
                final Set<Spot> reached = reached(level, built);
                signs.forEach(sign -> unreadable(helper, built, sign, reached).ifPresent(fault -> wrong.add(entry.getKey() + ", the sign "
                        + sign.name() + ", " + built.pieces().get(0).getRotation() + " " + built.looks() + ": " + fault)));
                final long all = BlockPos.betweenClosedStream(built.box()).filter(p -> level.getBlockEntity(p) instanceof SignBlockEntity).count();
                if (all != signs.size()) {
                    wrong.add(entry.getKey() + " has " + all + " signs");
                }
                clear(level, built);
            }
            if (!signs.isEmpty() && seen.size() != LARGE.get(entry.getKey()).looks() + ways(entry.getValue()).size()) {
                wrong.add(entry.getKey() + " was only looked at with " + seen);
            }
        }
        wrong.forEach(fault -> Skyseed.LOGGER.error("[skyseed] a sign in a large building: {}", fault));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong, see the log. The first: " + wrong.stream().limit(4).toList());
        helper.succeed();
    }

    private static Optional<String> unreadable(GameTestHelper helper, Built built, Sign sign, Set<Spot> reached) {
        final ServerLevel level = helper.getLevel();
        final BlockPos p = built.at(sign.at());
        final BlockState state = level.getBlockState(p);
        if (!(level.getBlockEntity(p) instanceof SignBlockEntity written) || !(state.getBlock() instanceof SignBlock block)) {
            return Optional.of("there is " + state);
        }
        if (!written.isWaxed()) {
            return Optional.of("anybody can write on it");
        }
        final List<String> texts = Stream.of(written.getFrontText().getMessages(false)).flatMap(line -> HomelyFindRules.key(line).stream()).toList();
        final List<String> wanted = IntStream.rangeClosed(1, sign.lines()).mapToObj(line -> "skyseed.sign." + sign.name() + "." + line).toList();
        if (!texts.equals(wanted)) {
            return Optional.of("it says " + Stream.of(written.getFrontText().getMessages(false)).toList());
        }
        wanted.forEach(key -> HomelyFindRules.fits(helper, written, key));
        final Vec3 middle = state.getShape(level, p).bounds().getCenter().add(Vec3.atLowerCornerOf(p));
        final Vec3 front = Vec3.directionFromRotation(0, block.getYRotationDegrees(state));
        return reached.stream().map(spot -> new Vec3(spot.x() + 0.5, spot.y() + EYES, spot.z() + 0.5)).anyMatch(eyes ->
                eyes.distanceTo(middle) <= REACH && eyes.subtract(middle).normalize().dot(front) > 0.6
                        && level.clip(new ClipContext(eyes, middle, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty())).getBlockPos().equals(p))
                ? Optional.empty() : Optional.of("nobody can stand where they can read it");
    }

    /**
     * Something that turns in the open: the block in the middle of it, its axle, how far it reaches with one block of room, how
     * thick it is with the layer in front of it, and where a tree could stand nearest to it.
     */
    private record Turning(String building, BlockPos middle, Direction.Axis axle, double radius, int from, int to, BlockPos root) {
        List<BlockPos> circle() {
            final int r = (int) radius;
            final List<BlockPos> circle = new ArrayList<>();
            for (final BlockPos p : BlockPos.betweenClosed(-r, -r, from, r, r, to)) {
                if (Math.hypot(p.getX(), p.getY()) <= radius) {
                    circle.add(middle.offset(switch (axle) {
                        case X -> new BlockPos(p.getZ(), p.getY(), p.getX());
                        case Y -> new BlockPos(p.getX(), p.getZ(), p.getY());
                        case Z -> p.immutable();
                    }));
                }
            }
            return circle;
        }
    }

    private static final List<Turning> TURNING = List.of(
            new Turning("essence_farm/grand", new BlockPos(-9, 15, -4), Direction.Axis.Z, 7, 0, 1, new BlockPos(-18, 1, -4)),
            new Turning("essence_farm/grand", new BlockPos(3, 2, 2), Direction.Axis.Y, 8, 0, 1, new BlockPos(15, 1, 2)),
            new Turning("substation/grand", new BlockPos(9, 19, -11), Direction.Axis.Z, 5, -1, 0, new BlockPos(17, 1, -11)),
            new Turning("magitech_workshop/grand", new BlockPos(9, 6, -4), Direction.Axis.X, 2.3, 0, 1, new BlockPos(13, 1, -4)),
            new Turning("magitech_workshop/grand", new BlockPos(-8, 14, -6), Direction.Axis.Y, 4, 0, 8, new BlockPos(-14, 1, -6)),
            new Turning("freight_depot/grand", new BlockPos(10, 3, 2), Direction.Axis.X, 2.3, 0, 1, new BlockPos(15, 1, 2)),
            new Turning("distillery/grand", new BlockPos(6, 3, 5), Direction.Axis.Z, 3.2, 0, 1, new BlockPos(16, 1, 5)));

    /**
     * A tree with a wide crown stands as near as it can to every machine that turns in the open, whichever way the building is
     * turned. None of it may be in the circle, the rest of the tree stays, and no leaf that is left withers away later.
     */
    public static void noTreeGrowsWhereALargeBuildingTurns(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        int place = 0; // nothing stands where another building was: its chests spill when it is cleared away
        for (final Turning turning : TURNING) {
            final RareStructure entry = entries(level).get(turning.building());
            final Set<Rotation> seen = new HashSet<>();
            for (int n = 0; n < TRIES && !seen.equals(ways(entry)); n++) {
                final BlockPos origin = WorldRules.farAway(helper, 62).offset(0, 0, 80 * place++);
                final Built built = build(level, entry, origin, level.getSeed());
                if (seen.add(built.pieces().get(0).getRotation())) {
                    besideATree(level, entry, origin, built, turning).forEach(fault -> wrong.add(turning.building() + " round "
                            + turning.middle().toShortString() + ", " + built.pieces().get(0).getRotation() + ": " + fault));
                }
            }
            if (!seen.equals(ways(entry))) {
                wrong.add("only saw " + turning.building() + " " + seen);
            }
        }
        wrong.forEach(fault -> Skyseed.LOGGER.error("[skyseed] a tree beside a large building: {}", fault));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong, see the log. The first: " + wrong.stream().limit(4).toList());
        helper.succeed();
    }

    private static List<String> besideATree(ServerLevel level, RareStructure entry, BlockPos origin, Built built, Turning turning) {
        final List<String> wrong = new ArrayList<>();
        final List<BlockPos> trunk = new ArrayList<>();
        final Map<BlockPos, BlockState> tree = cherryTree(turning, trunk);
        final Map<BlockPos, BlockState> planted = new HashMap<>();
        tree.forEach((p, state) -> planted.put(built.at(p), state));
        final BoundingBox ground = built.box().inflatedBy(3);
        final List<IslandPlan.BlockPlacement> blocks = new ArrayList<>();
        for (final BlockPos p : BlockPos.betweenClosed(ground.minX(), built.anchor().getY() - 1, ground.minZ(), ground.maxX(), built.anchor().getY(), ground.maxZ())) {
            blocks.add(new IslandPlan.BlockPlacement(p.immutable(), Blocks.DIRT.defaultBlockState()));
        }
        planted.forEach((p, state) -> blocks.add(new IslandPlan.BlockPlacement(p, state)));
        final IslandPlan.JigsawSite site = new IslandPlan.JigsawSite(entry.jigsaw().pool(), Id.of("minecraft:bottom"), entry.jigsaw().depth(),
                0, 0, origin, 0, "", 0, "", Optional.empty(), false, 0, false, Optional.empty(), false, entry.jigsaw().layout());
        final GenerationJob job = new GenerationJob(level, new IslandPlan(blocks, List.of(), List.of(), List.of(), List.of(site), List.of(),
                RandomSource.create(5L), Optional.empty(), List.of(), Set.of(), 0.0f, List.of()));
        int guard = 0;
        while (!job.tick() && guard++ < 2000) {
            // grow it all at once
        }

        final List<BlockPos> circle = turning.circle().stream().map(built::at).toList();
        if (circle.stream().noneMatch(planted::containsKey)) {
            wrong.add("the tree doesn't reach it");
        }
        circle.stream().filter(p -> cherry(level.getBlockState(p)))
                .forEach(p -> wrong.add("a branch at " + built.seenFromTheAnchor(p).toShortString()));
        trunk.stream().filter(p -> !level.getBlockState(built.at(p)).is(Blocks.CHERRY_LOG)).forEach(p -> wrong.add("the trunk is cut at " + p.toShortString()));
        final List<BlockPos> leaves = planted.keySet().stream().filter(p -> level.getBlockState(p).is(Blocks.CHERRY_LEAVES)).toList();
        if (leaves.size() < planted.size() / 3) {
            wrong.add("only " + leaves.size() + " of its " + planted.size() + " blocks are left");
        }
        for (int step = 0; step < LeavesBlock.DECAY_DISTANCE; step++) { // count again how far the wood is, as the leaves do
            leaves.forEach(p -> level.getBlockState(p).tick(level, p, RandomSource.create(0L)));
        }
        leaves.stream().filter(p -> level.getBlockState(p).getValue(LeavesBlock.DISTANCE) == LeavesBlock.DECAY_DISTANCE)
                .forEach(p -> wrong.add("a leaf without wood at " + built.seenFromTheAnchor(p).toShortString()));
        level.getEntitiesOfClass(ItemEntity.class, AABB.of(ground.inflatedBy(8))).forEach(it -> wrong.add(it.getItem()
                + " popped off at " + built.seenFromTheAnchor(it.blockPosition()).toShortString()));
        clear(level, built);
        planted.keySet().forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        fill(level, ground, built.anchor().getY(), Blocks.AIR.defaultBlockState());
        level.getEntitiesOfClass(ItemEntity.class, AABB.of(ground.inflatedBy(8))).forEach(Entity::discard);
        return wrong;
    }

    private static boolean cherry(BlockState state) {
        return state.is(Blocks.CHERRY_LEAVES) || state.is(Blocks.CHERRY_LOG);
    }

    /** A tree at the root of {@code turning}, with a branch towards the machine and leaves round that. No building has cherry in it. */
    private static Map<BlockPos, BlockState> cherryTree(Turning turning, List<BlockPos> trunk) {
        final BlockPos root = turning.root();
        final int top = turning.middle().getY() + (turning.axle() == Direction.Axis.Y ? 3 : 1);
        for (int y = root.getY(); y <= top; y++) {
            trunk.add(root.atY(y));
        }
        final Map<BlockPos, BlockState> tree = new HashMap<>();
        final int towards = Integer.signum(turning.middle().getX() - root.getX());
        for (int i = 0; i <= 4; i++) {
            final BlockPos branch = root.atY(top).offset(towards * i, 0, 0);
            final int reach = LeavesBlock.DECAY_DISTANCE - 2;
            for (final BlockPos p : BlockPos.betweenClosed(branch.offset(-reach, -reach, -reach), branch.offset(reach, reach, reach))) {
                final int far = p.distManhattan(branch);
                if (far > 0 && far <= reach && p.getY() > root.getY()) {
                    tree.merge(p.immutable(), Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, far),
                            (a, b) -> a.getValue(LeavesBlock.DISTANCE) <= b.getValue(LeavesBlock.DISTANCE) ? a : b);
                }
            }
        }
        for (int i = 0; i <= 4; i++) {
            tree.put(root.atY(top).offset(towards * i, 0, 0), Blocks.CHERRY_LOG.defaultBlockState());
        }
        trunk.forEach(p -> tree.put(p, Blocks.CHERRY_LOG.defaultBlockState()));
        return tree;
    }

    /**
     * On every floor there is a lever that somebody can pull from wherever they stand on the lift, and also from the floor in front
     * of it. In every look, turned every way. With Create each of them turns the lift round. And nobody needs the lift: every place
     * can be reached without it.
     */
    public static void theLiftOfTheLargeDepotHasItsLeversInReach(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final String name = "freight_depot/grand";
        final RareStructure entry = entries(level).get(name);
        final BlockPos place = WorldRules.farAway(helper, 61);
        final Set<String> wrong = new TreeSet<>();
        final Set<String> seen = new HashSet<>();
        final Map<String, Set<BlockPos>> levers = new LinkedHashMap<>();
        final Map<Rotation, Long> turned = new TreeMap<>();
        for (long seed = 0; seed < TRIES; seed++) {
            final Built built = build(level, entry, place, seed);
            final Rotation way = built.pieces().get(0).getRotation();
            if (turned.putIfAbsent(way, seed) != null && seen.containsAll(built.looks())) {
                continue; // nothing new
            }
            seen.addAll(built.looks());
            fill(level, built.box().inflatedBy(1), built.anchor().getY(), Blocks.DIRT.defaultBlockState());
            built.assembly().place(level, false);
            FLOORS.forEach((floor, feet) -> {
                final Set<BlockPos> here = leversInReach(level, built, feet);
                if (here.size() != 1) {
                    wrong.add(floor + ", " + way + " " + built.looks() + ": levers in reach from everywhere on the lift and from the floor: " + here);
                }
                levers.computeIfAbsent(floor, it -> new HashSet<>()).addAll(here);
            });
            cells(LIFT).forEach(p -> set(level, built.at(p), Blocks.AIR.defaultBlockState())); // it is somewhere else now
            outOfReach(built, reached(level, built)).forEach(to -> wrong.add("without the lift there is no way to " + to + ", " + way + " " + built.looks()));
            clear(level, built);
        }
        helper.assertTrue(turned.size() == ways(entry).size() && seen.size() == LARGE.get(name).looks(), "only looked at " + turned.keySet() + " " + seen);
        levers.forEach((floor, all) -> helper.assertTrue(all.size() <= 1, floor + " has its lever in different places: " + all));
        wrong.forEach(fault -> Skyseed.LOGGER.error("[skyseed] the lift of the large depot: {}", fault));
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " things are wrong, see the log. The first: " + wrong.stream().limit(4).toList());
        if (!Lookup.modLoaded("create")) {
            helper.succeed();
            return;
        }

        final List<Built> all = new ArrayList<>();
        turned.values().forEach(seed -> {
            final Built built = build(level, entry, place.offset(0, 0, 64 * (all.size() + 1)), seed);
            built.assembly().place(level, false);
            LivingFindRules.awake(level, built.anchor(), true);
            all.add(built);
        });
        // Every lever turns it round, and it doesn't fall apart into blocks when it was on its way.
        final Set<Built> onTheirWay = new HashSet<>();
        final Map<Built, Double> speeds = new HashMap<>();
        int after = 81;
        for (final Set<BlockPos> lever : levers.values()) {
            final BlockPos at = lever.iterator().next();
            helper.runAfterDelay(after, () -> all.forEach(built -> {
                speeds.put(built, speed(level, built));
                if (moves(level, built)) {
                    onTheirWay.add(built);
                }
                if (!use(helper, built.at(at))) {
                    wrong.add("nothing to pull at " + at.toShortString());
                }
            }));
            for (int later = 1; later <= 8; later++) {
                helper.runAfterDelay(after + later, () -> onTheirWay.stream().filter(built -> !moves(level, built))
                        .forEach(built -> wrong.add("the lift stops when somebody pulls the lever at " + at.toShortString() + " on its way")));
            }
            helper.runAfterDelay(after + 9, () -> all.forEach(built -> {
                if (speeds.get(built) * speed(level, built) >= 0) {
                    wrong.add("the lever at " + at.toShortString() + " made " + speed(level, built) + " of " + speeds.get(built) + ", " + built.pieces().get(0).getRotation());
                }
                if (!moves(level, built)) {
                    wrong.add("the lift doesn't go after the lever at " + at.toShortString() + ", " + built.pieces().get(0).getRotation());
                }
            }));
            after += after == 81 ? 30 : 15; // so that it is still on its way at the next one
        }
        helper.runAfterDelay(after, () -> {
            all.forEach(built -> {
                clear(level, built);
                LivingFindRules.awake(level, built.anchor(), false);
            });
            wrong.forEach(fault -> Skyseed.LOGGER.error("[skyseed] the lift of the large depot: {}", fault));
            helper.assertTrue(wrong.isEmpty(), wrong.size() + " things went wrong, see the log. The first: " + wrong.stream().limit(4).toList());
            helper.succeed();
        });
    }

    /** How fast the pulley of the lift turns; below 0 the other way round. */
    private static double speed(ServerLevel level, Built built) {
        final Matcher speed = SPEED.matcher(pulley(level, built));
        return speed.find() ? Double.parseDouble(speed.group(1)) : 0;
    }

    private static boolean moves(ServerLevel level, Built built) {
        return pulley(level, built).contains("Running:1b");
    }

    private static String pulley(ServerLevel level, Built built) {
        final BlockEntity pulley = level.getBlockEntity(built.at(PULLEY));
        return pulley == null ? "" : pulley.saveWithoutMetadata(level.registryAccess()).toString();
    }

    /**
     * The levers that can be pulled from every place on the lift when it is at a floor, and from that floor in front of it. The lift is
     * put there for a moment, with its rope, for it can be in the way.
     */
    private static Set<BlockPos> leversInReach(ServerLevel level, Built built, int feet) {
        final int down = LIFT.minY() + 1 - feet;
        final Map<BlockPos, BlockState> lift = new HashMap<>();
        cells(LIFT).forEach(p -> lift.put(p.immutable(), level.getBlockState(built.at(p))));
        lift.keySet().forEach(p -> set(level, built.at(p), Blocks.AIR.defaultBlockState()));
        lift.forEach((p, state) -> set(level, built.at(p.below(down)), state));
        final BlockPos middle = new BlockPos(LIFT.getCenter().getX(), LIFT.maxY(), LIFT.getCenter().getZ());
        for (int n = 0; n < down; n++) {
            set(level, built.at(middle.below(n)), Blocks.SPRUCE_FENCE.defaultBlockState());
        }

        final Set<BlockPos> levers = new HashSet<>();
        cells(LIFT).forEach(p -> levers.addAll(leversInReach(level, built, p.immutable().atY(feet))));
        final List<BlockPos> stands = new ArrayList<>(List.of(new BlockPos(LIFT.minX() - 2, feet, middle.getZ()))); // in front of the gate
        for (int x = LIFT.minX(); x <= LIFT.maxX(); x++) {
            for (int z = LIFT.minZ(); z <= LIFT.maxZ(); z++) {
                final BlockPos p = new BlockPos(x, feet, z);
                if (shape(level, built.at(p)).isEmpty() && shape(level, built.at(p.above())).isEmpty()) {
                    stands.add(p);
                }
            }
        }
        stands.forEach(p -> levers.retainAll(leversInReach(level, built, p)));

        cells(LIFT).forEach(p -> set(level, built.at(p.below(down)), Blocks.AIR.defaultBlockState()));
        for (int n = 0; n < down; n++) {
            set(level, built.at(middle.below(n)), Blocks.AIR.defaultBlockState());
        }
        lift.forEach((p, state) -> set(level, built.at(p), state));
        return stands.size() < 5 ? Set.of() : levers; // no lift to stand on
    }

    /** The levers that somebody who stands at {@code feet} can pull: near enough, and nothing in between. All seen from the anchor. */
    private static Set<BlockPos> leversInReach(ServerLevel level, Built built, BlockPos feet) {
        final Vec3 eyes = Vec3.atBottomCenterOf(built.at(feet)).add(0, EYES, 0);
        final Set<BlockPos> levers = new HashSet<>();
        for (final BlockPos p : BlockPos.betweenClosed(BlockPos.containing(eyes).offset(-5, -5, -5), BlockPos.containing(eyes).offset(5, 5, 5))) {
            if (level.getBlockState(p).getBlock() instanceof LeverBlock) {
                final Vec3 lever = level.getBlockState(p).getShape(level, p).bounds().getCenter().add(Vec3.atLowerCornerOf(p));
                final BlockHitResult hit = level.clip(new ClipContext(eyes, lever, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
                if (eyes.distanceTo(lever) <= REACH && hit.getBlockPos().equals(p)) {
                    levers.add(built.seenFromTheAnchor(p).immutable());
                }
            }
        }
        return levers;
    }

    private static void set(ServerLevel level, BlockPos p, BlockState state) {
        level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void clear(ServerLevel level, Built built) {
        level.getEntitiesOfClass(Entity.class, around(built), it -> !(it instanceof Player)).forEach(Entity::discard);
        fill(level, built.box().inflatedBy(1), built.box().maxY() + 1, Blocks.AIR.defaultBlockState());
    }

    /** Click on a block with an empty hand, and say whether that did something. */
    private static boolean use(GameTestHelper helper, BlockPos p) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockHitResult hit = new BlockHitResult(p.getCenter(), Direction.UP, p, false);
        return level.getBlockState(p).useItemOn(ItemStack.EMPTY, level, player, InteractionHand.MAIN_HAND, hit).consumesAction()
                || level.getBlockState(p).useWithoutItem(level, player, hit).consumesAction();
    }

    /** What went wrong with a building that stood for a while. */
    private static Set<String> stopped(ServerLevel level, Built built) {
        final Large large = large(built);
        final Set<String> out = new TreeSet<>();
        if (!level.isPositionEntityTicking(built.anchor())) {
            out.add("it was asleep");
        }
        for (final BlockPos p : cells(built.box().inflatedBy(1))) {
            if (!level.getFluidState(p).isEmpty() && large.water().stream().noneMatch(box -> box.isInside(built.seenFromTheAnchor(p)))) {
                out.add("water at " + built.seenFromTheAnchor(p).toShortString());
            }
        }
        level.getEntitiesOfClass(ItemEntity.class, around(built)).forEach(item -> out.add(item.getItem() + " came off at "
                + built.seenFromTheAnchor(item.blockPosition()).toShortString()));
        for (final Machine machine : large.machines()) {
            if (machine.here()) {
                if (!runs(level, built.at(machine.at()))) {
                    out.add(machine.name() + " stands still");
                }
                machine.moves().stream().filter(p -> !level.getBlockState(built.at(p)).isAir())
                        .forEach(p -> out.add(machine.name() + " leaves behind what is at " + p.toShortString()));
            }
        }
        return out;
    }

    /** Whether a machine runs. */
    private static boolean runs(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        if (!Lookup.blockId(state.getBlock()).startsWith("create:")) {
            return ON.matcher(state.toString()).find();
        }
        final BlockEntity machine = level.getBlockEntity(p);
        return machine != null && TURNS.matcher(machine.saveWithoutMetadata(level.registryAccess()).toString()).find();
    }

    private static AABB around(Built built) {
        final BoundingBox box = built.box();
        return new AABB(box.minX(), box.minY(), box.minZ(), box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1).inflate(2);
    }

    private static Set<String> faults(ServerLevel level, Built built, RareStructure entry) {
        final Set<String> out = new TreeSet<>();
        final Set<BlockPos> spawners = new HashSet<>();
        final Set<BlockPos> lanterns = new HashSet<>();
        for (final BlockPos p : cells(built.box())) {
            final BlockState state = level.getBlockState(p);
            final String where = Lookup.blockId(state.getBlock()) + " at " + built.seenFromTheAnchor(p).toShortString();
            if (state.getBlock() instanceof LeverBlock && !entry.requiresPresent()) {
                continue; // its machine isn't there
            }
            if (!state.canSurvive(level, p)) {
                out.add(where + " has nothing to hold it");
            } else if (WorldRules.hangsLoose(level, p)) {
                out.add(where + " hangs loose");
            } else if (state.is(Blocks.JIGSAW)) {
                out.add(where + " was left behind");
            } else if (state.is(Blocks.CHEST) && (full(level, p.above()) || full(level, p.relative(state.getValue(ChestBlock.FACING))))) {
                out.add(where + " can't be opened");
            } else if (state.is(Blocks.SPAWNER)) {
                spawners.add(p.immutable());
            } else if (gap(level, p) && !large(built).onPurpose().contains(built.seenFromTheAnchor(p))) {
                out.add("half a block of air over " + where);
            } else if (state.getBlock() instanceof ChainBlock && state.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y
                    && !comesDown(level, p.above(), 0.5) && entry.requiresPresent()) { // without its mods, what it hangs from may not be there
                out.add(where + " hangs from nothing");
            } else if (state.getBlock() instanceof LanternBlock && state.getValue(LanternBlock.HANGING)) {
                lanterns.add(p.immutable());
            }
        }
        level.getEntitiesOfClass(ItemEntity.class, around(built)).forEach(item -> out.add(item.getItem() + " came off"));

        entry.mobs().stream().flatMap(pack -> pack.entries().stream()).filter(mob -> Lookup.hasEntityType(mob.entity())).forEach(mob -> {
            final EntityType<?> type = Lookup.entityType(mob.entity());
            for (final BlockPos ground : BlockPos.betweenClosed(built.anchor().offset(-1, 0, -1), built.anchor().offset(1, 0, 1))) {
                final BlockPos feet = GenerationJob.freeStandSpot(level, type, ground.immutable());
                final VoxelShape there = shape(level, feet); // a carpet is fine
                if (!there.isEmpty() && there.max(Direction.Axis.Y) > 0.5 || !shape(level, feet.above()).isEmpty()) {
                    out.add("no room for a " + mob.entity() + " at " + built.seenFromTheAnchor(ground).toShortString());
                }
            }
        });

        if (!spawners.isEmpty()) {
            final Map<BlockPos, Integer> light = light(level, built.box());
            for (final BlockPos spawner : spawners) {
                int spots = 0;
                for (final BlockPos p : BlockPos.betweenClosed(spawner.offset(-4, -1, -4), spawner.offset(4, 1, 4))) {
                    if (level.getBlockState(p).isAir() && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) {
                        spots += light.getOrDefault(p, 0) == 0 ? 1 : 0;
                    }
                }
                if (spots < 12) {
                    out.add("the spawner at " + built.seenFromTheAnchor(spawner).toShortString() + " has only " + spots + " dark places for its mobs");
                }
            }
        }

        final Set<Spot> reached = reached(level, built);
        outOfReach(built, reached).forEach(place -> out.add("no way to " + place));
        lanterns.stream().filter(p -> inTheWay(level, p, reached)).forEach(p -> out.add("a lantern hangs at head height at " + built.seenFromTheAnchor(p).toShortString()));
        blockedSteps(level, built, reached).forEach(p -> out.add("one can't walk on the step at " + built.seenFromTheAnchor(p).toShortString()
                + ", on it is " + Lookup.blockId(level.getBlockState(p.above()).getBlock())));
        return out;
    }

    private static Large large(Built built) {
        return LARGE.get(built.name());
    }

    /** Where somebody can go who comes from outside. */
    private static Set<Spot> reached(ServerLevel level, Built built) {
        return walk(level, built.box().inflatedBy(1), built.at(large(built).outside()));
    }

    /** The places that aren't {@code reached}. */
    private static Set<String> outOfReach(Built built, Set<Spot> reached) {
        final Set<String> out = new TreeSet<>();
        for (final Place place : large(built).places()) {
            final BlockPos at = built.at(place.at());
            if ((place.piece().isEmpty() || built.looks().contains(place.piece())) && reached.stream().noneMatch(spot ->
                    Math.abs(spot.x() - at.getX()) <= 1 && Math.abs(spot.z() - at.getZ()) <= 1 && Math.abs(spot.y() - at.getY()) <= 1)) {
                out.add(place.name());
            }
        }
        return out;
    }

    /**
     * The steps nobody can walk on, of the staircases somebody can climb. A free side isn't enough for whoever walks on the other
     * side: what lies on a step there makes them jump. A staircase is three steps or more, side by side as far as they go the same way.
     */
    private static Set<BlockPos> blockedSteps(ServerLevel level, Built built, Set<Spot> reached) {
        final Set<BlockPos> out = new HashSet<>();
        final Set<BlockPos> seen = new HashSet<>();
        for (final BlockPos start : cells(built.box())) {
            final Direction up = stairs(level, start);
            if (up == Direction.DOWN || seen.contains(start)) {
                continue;
            }
            final Set<BlockPos> steps = new HashSet<>();
            final Deque<BlockPos> todo = new ArrayDeque<>(List.of(start.immutable()));
            while (!todo.isEmpty()) {
                final BlockPos p = todo.poll();
                if (stairs(level, p) == up && steps.add(p)) {
                    todo.addAll(List.of(p.relative(up).above(), p.relative(up.getOpposite()).below(), p.relative(up.getClockWise()), p.relative(up.getCounterClockWise())));
                }
            }
            seen.addAll(steps);
            final Map<Integer, List<BlockPos>> sides = steps.stream().collect(Collectors.groupingBy(p -> up.getAxis() == Direction.Axis.X ? p.getZ() : p.getX()));
            final Predicate<BlockPos> walked = p -> reached.contains(new Spot(p.getX(), p.getY() + 1, p.getZ()));
            if (sides.values().stream().anyMatch(side -> side.size() >= STAIRCASE && side.stream().allMatch(walked))) {
                steps.stream().filter(walked.negate()).forEach(out::add);
            }
        }
        return out;
    }

    /** Whether somebody who walks beside the lantern at {@code p} can't go on under it. */
    private static boolean inTheWay(ServerLevel level, BlockPos p, Set<Spot> reached) {
        final VoxelShape floor = shape(level, p.below(2));
        if (floor.isEmpty() || !shape(level, p.below()).isEmpty()) {
            return false;
        }
        final double feet = p.getY() - 2 + floor.max(Direction.Axis.Y);
        return Direction.Plane.HORIZONTAL.stream().anyMatch(way -> reached.contains(new Spot(p.getX() + way.getStepX(), feet, p.getZ() + way.getStepZ())));
    }

    /** Which way the stairs at {@code p} go up; down if there are none. */
    private static Direction stairs(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        return state.getBlock() instanceof StairBlock && state.getValue(StairBlock.HALF) == Half.BOTTOM ? state.getValue(StairBlock.FACING) : Direction.DOWN;
    }

    /**
     * Whether there is half a block of air between {@code p} and what is on top of it: a low slab with something on it that starts
     * at the next block, or a post that ends under a high slab.
     */
    private static boolean gap(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        final BlockState above = level.getBlockState(p.above());
        if (state.getBlock() instanceof SlabBlock) {
            return state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM && !(above.getBlock() instanceof LeavesBlock)
                    && !above.getCollisionShape(level, p.above()).isEmpty() && comesDown(level, p.above(), 0.01);
        }
        final boolean post = state.getBlock() instanceof FenceBlock || state.getBlock() instanceof WallBlock || state.getBlock() instanceof IronBarsBlock;
        return post && above.getBlock() instanceof SlabBlock && above.getValue(SlabBlock.TYPE) == SlabType.TOP;
    }

    /** Whether there is less than {@code room} between the block at {@code p} and the one under it. */
    private static boolean comesDown(ServerLevel level, BlockPos p, double room) {
        final VoxelShape shape = level.getBlockState(p).getShape(level, p);
        return !shape.isEmpty() && shape.min(Direction.Axis.Y) < room;
    }

    private static boolean full(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        return state.canOcclude() && state.isCollisionShapeFullBlock(level, p);
    }

    /** How much light the blocks in {@code box} give. Worked out here, since the game does that in its own time. */
    static Map<BlockPos, Integer> light(ServerLevel level, BoundingBox box) {
        final Map<BlockPos, Integer> light = new HashMap<>();
        final Deque<BlockPos> todo = new ArrayDeque<>();
        for (final BlockPos p : cells(box)) {
            final int own = level.getBlockState(p).getLightEmission(level, p);
            if (own > 0) {
                light.put(p.immutable(), own);
                todo.add(p.immutable());
            }
        }
        while (!todo.isEmpty()) {
            final BlockPos p = todo.poll();
            final int next = light.get(p) - 1;
            for (final Direction way : Direction.values()) {
                final BlockPos q = p.relative(way);
                if (next > light.getOrDefault(q, 0) && box.isInside(q) && !full(level, q)) {
                    light.put(q, next);
                    todo.add(q);
                }
            }
        }
        return light;
    }

    // -------------------------------------------------------------------------------------------------------- the way

    /** Where somebody can stand: a column and the height of their feet. */
    private record Spot(int x, double y, int z) {}

    /** Every spot in {@code box} that can be reached from {@code start} and left again: with steps, jumps and ladders. */
    private static Set<Spot> walk(ServerLevel level, BoundingBox box, BlockPos start) {
        final Set<Spot> seen = new HashSet<>();
        final Deque<Spot> todo = new ArrayDeque<>();
        todo.add(new Spot(start.getX(), start.getY(), start.getZ()));
        while (!todo.isEmpty()) {
            final Spot at = todo.poll();
            if (!box.isInside(new BlockPos(at.x(), box.minY(), at.z())) || !seen.add(at)) {
                continue;
            }
            for (final int step : new int[]{1, -1}) {
                final Spot next = new Spot(at.x(), Math.floor(at.y()) + step, at.z());
                if ((ladder(level, at) || ladder(level, next)) && free(level, next, Math.max(at.y(), next.y()))) {
                    todo.add(next);
                }
            }
            for (final Direction way : Direction.Plane.HORIZONTAL) {
                final int x = at.x() + way.getStepX();
                final int z = at.z() + way.getStepZ();
                final Spot onLadder = new Spot(x, Math.floor(at.y() + 0.01), z);
                if (ladder(level, onLadder) && free(level, onLadder, at.y())) {
                    todo.add(onLadder);
                }
                for (int y = (int) Math.floor(at.y()) - 3; y <= at.y() + JUMP; y++) {
                    final BlockPos p = new BlockPos(x, y, z);
                    final VoxelShape shape = shape(level, p);
                    if (shape.isEmpty()) {
                        continue;
                    }
                    final Spot next = new Spot(x, y + shape.max(Direction.Axis.Y), z);
                    final double feet = Math.max(at.y(), next.y());
                    if (Math.abs(next.y() - at.y()) <= JUMP && free(level, next, feet) && free(level, at, feet)) {
                        todo.add(next);
                    }
                }
            }
        }
        return seen;
    }

    private static boolean ladder(ServerLevel level, Spot spot) {
        return level.getBlockState(BlockPos.containing(spot.x(), spot.y() + 0.01, spot.z())).getBlock() instanceof LadderBlock;
    }

    /** Whether a player fits in this column, from the feet at {@code spot} to a head above feet at {@code feet}. */
    private static boolean free(ServerLevel level, Spot spot, double feet) {
        for (int y = (int) Math.floor(spot.y()) - 1; y < feet + TALL; y++) { // a fence is higher than its own block
            final VoxelShape shape = shape(level, new BlockPos(spot.x(), y, spot.z()));
            if (!shape.isEmpty() && y + shape.max(Direction.Axis.Y) > spot.y() + 0.01 && y + shape.min(Direction.Axis.Y) < feet + TALL) {
                return false;
            }
        }
        return true;
    }

    private static VoxelShape shape(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        final boolean opens = state.getBlock() instanceof DoorBlock || state.getBlock() instanceof FenceGateBlock;
        return opens || state.getBlock() instanceof LadderBlock ? Shapes.empty() : state.getCollisionShape(level, p);
    }

    // ------------------------------------------------------------------------------------------------------ the island

    /**
     * On every island a large building can come on: no wall stands over the edge or ends above the ground, its cellar doesn't
     * come out underneath, no hill comes in and no water. A cellar may break into a cave.
     */
    public static void largeBuildingsStandOnTheirIsland(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> wrong = new TreeSet<>();
        final List<String> found = new ArrayList<>();
        for (final var island : islands(level).entrySet()) {
            final List<RareStructure> buildings = island.getValue().rareStructures();
            for (int rare = 0; rare < buildings.size(); rare++) {
                final String name = buildings.get(rare).jigsaw().pool().path();
                for (int n = 0; n < ISLANDS && LARGE.containsKey(name); n++) {
                    final BlockPos center = ISLANDS_AT.offset(0, 0, 96 * n);
                    final IslandPlan plan = IslandGenerator.planIsland(level, center, island.getValue(),
                            Lookup.biomeHolder(level.registryAccess(), Id.of("minecraft:plains")), RandomSource.create(n), DebugForce.rare(rare));
                    if (plan.jigsaws().isEmpty()) {
                        continue; // its mod isn't there
                    }
                    final IslandPlan.JigsawSite site = plan.jigsaws().get(0);
                    final Stand stand = stand(level, plan, build(level, name, site.depth(), site.layout(), site.origin(), level.getSeed()));
                    final String what = name + " on " + island.getKey() + " " + n + ": " + stand;
                    found.add(what);
                    if (stand.wrong()) {
                        wrong.add(what);
                    }
                }
            }
        }
        found.forEach(what -> Skyseed.LOGGER.info("[skyseed] {}", what));
        helper.assertTrue(!found.isEmpty() && wrong.isEmpty(), wrong.size() + " of " + found.size() + " stand wrong: "
                + wrong.stream().limit(4).toList());
        helper.succeed();
    }

    /**
     * How a building stands on its island, in numbers of blocks.
     *
     * @param edge   columns with a wall in them, over the edge of the island and not on the ledge of the levelled plot
     * @param low    columns with a wall that ends above the ground, where one can see it from outside
     * @param under  blocks of a cellar that come out of the island underneath, or have the open air next to them there
     * @param cave   columns with a wall that ends in a cave, which is fine
     * @param buried cells between its walls that have the island in them
     * @param wet    places where water or lava can run in
     * @param where  the columns that are over the edge or too low, and how far above the ground they end, and what comes out
     *               underneath; seen from the anchor
     */
    private record Stand(int edge, int low, int under, int cave, int buried, int wet, List<String> where) {
        boolean wrong() {
            return edge + low + under + buried + wet > 0;
        }
    }

    private static Stand stand(ServerLevel level, IslandPlan plan, Built built) {
        final Set<BlockPos> ground = new HashSet<>();
        plan.blocks().stream().filter(b -> !plan.scatterPositions().contains(b.pos()) && b.state().isCollisionShapeFullBlock(level, b.pos()))
                .forEach(b -> ground.add(b.pos()));
        final Map<BlockPos, Integer> bottoms = new HashMap<>();
        plan.ground().bottom().forEach(p -> bottoms.merge(p.atY(0), p.getY(), Math::min));
        final Set<BlockPos> water = new HashSet<>();
        plan.blocks().stream().filter(b -> !b.state().getFluidState().isEmpty()).forEach(b -> water.add(b.pos()));
        final BoundingBox box = built.box();
        final BlockState marker = Blocks.STRUCTURE_VOID.defaultBlockState(); // to tell the air of the building from the air around it
        fill(level, box, box.maxY(), marker);
        built.assembly().place(level, false);
        final int floor = built.anchor().getY();
        int edge = 0;
        int low = 0;
        int under = 0;
        int cave = 0;
        int buried = 0;
        int wet = 0;
        final List<String> where = new ArrayList<>();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int z = box.minZ(); z <= box.maxZ(); z++) {
                final int bottom = bottoms.getOrDefault(new BlockPos(x, 0, z), Integer.MAX_VALUE);
                boolean first = true;
                boolean stands = false;
                for (int y = box.minY(); y <= box.maxY(); y++) {
                    final BlockPos p = new BlockPos(x, y, z);
                    final BlockState state = level.getBlockState(p);
                    if (state.is(marker.getBlock())) {
                        buried += y > floor + 1 && y < floor + 6 && !first && ground.contains(p) ? 1 : 0;
                        continue;
                    }
                    if (!stands && y <= floor + 1 && !shape(level, p).isEmpty() && !state.is(BlockTags.LEAVES)) {
                        stands = true;
                        int gap = 0;
                        while (gap < box.getYSpan() && !ground.contains(p.below(gap + 1))) {
                            gap++;
                        }
                        final boolean over = gap > 0 && bottom == Integer.MAX_VALUE;
                        final boolean seen = !over && gap > 0 && y >= floor - SKIN && besideOpenSky(level, p.below(), ground, box, marker);
                        edge += over ? 1 : 0;
                        low += seen ? 1 : 0;
                        cave += !over && gap > 0 && !seen ? 1 : 0;
                        if (over || seen) {
                            where.add(built.seenFromTheAnchor(p).toShortString() + (over ? " over the edge" : " by " + gap));
                        }
                    }
                    if (!full(level, p)) {
                        for (final Direction way : Direction.values()) {
                            wet += water.contains(p.relative(way)) && (!box.isInside(p.relative(way))
                                    || level.getBlockState(p.relative(way)).is(marker.getBlock())) ? 1 : 0;
                        }
                    }
                    if (y < floor - SKIN && bottom != Integer.MAX_VALUE) {
                        int out = y <= bottom ? 1 : 0;
                        for (final Direction way : Direction.Plane.HORIZONTAL) {
                            final BlockPos q = p.relative(way);
                            out += y < bottoms.getOrDefault(q.atY(0), Integer.MAX_VALUE) && !box.isInside(q) ? 1 : 0;
                        }
                        if (out > 0) {
                            where.add(built.seenFromTheAnchor(p).toShortString() + " comes out underneath");
                        }
                        under += out;
                    }
                    first = false;
                }
            }
        }
        fill(level, box, box.maxY(), Blocks.AIR.defaultBlockState());
        return new Stand(edge, low, under, cave, buried, wet, where);
    }

    /** Whether the open sky is right beside a gap, so that one can see it from outside. */
    private static boolean besideOpenSky(ServerLevel level, BlockPos gap, Set<BlockPos> ground, BoundingBox box, BlockState marker) {
        for (final Direction way : Direction.Plane.HORIZONTAL) {
            BlockPos p = gap.relative(way);
            while (p.getY() <= box.maxY() && !ground.contains(p)
                    && (level.getBlockState(p).isAir() || level.getBlockState(p).is(marker.getBlock()))) {
                p = p.above();
            }
            if (p.getY() > box.maxY()) {
                return true;
            }
        }
        return false;
    }
}
