package dev.gemberkoekje.skyseed.worldgen.find;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.Footprint;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan.BlockPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Looks for a place for a find on one planned island, and works the find into the plan. The island is not in the world yet:
 * all of this happens before the first block is placed. Everything follows from the plan, the find and a seed, so an island
 * that was interrupted gets the same find in the same place.
 *
 * <p>A find on the ground gets level ground of its own: a block that sticks out is taken away and a hole of one block is
 * filled up. It stays away from water, buildings and trees that are part of the terrain. Ordinary trees are planted later
 * and keep out of its way.
 *
 * <p>A find at the edge needs three blocks of the rim in a row, and nothing but air outside them.
 */
final class FindPlanner {
    /** How many places are looked at. Enough for every column of an ordinary island. */
    private static final int MOST_PLACES = 300;
    /** How far a tree must stay from a find; one that is closer has to move. */
    private static final int TREE_ROOM = 3;
    /** The ground that is too dry or too cold for moss. */
    private static final List<TagKey<Block>> NO_MOSS = List.of(BlockTags.SAND, BlockTags.TERRACOTTA, BlockTags.ICE, BlockTags.SNOW);
    private static final String LOOT_TABLE = "LootTable";
    /** How far out over the edge it matters whether there is island on either side. */
    private static final int VIEW = 3;
    /** From this much snow on, nobody left bare earth. */
    private static final float SNOWY = 0.5f;

    // What a place costs that isn't perfect.
    private static final int MOVE_EARTH = 3;
    private static final int MOVE_TREE = 4;

    private final ServerLevel level;
    private final IslandPlan plan;
    private final String terrain;
    private final Surroundings surroundings;
    private final Holder<Biome> biome;
    /** What is taken already: the buildings, and the finds that came before, with a block of room on every side of those. */
    private final List<BoundingBox> taken = new ArrayList<>();

    private final Map<BlockPos, BlockState> blocks = new HashMap<>();
    /** The top and the bottom block of every column of the terrain, without what grows on it or hangs from it. */
    private final Map<Long, BlockPos> tops = new LinkedHashMap<>();
    private final Map<Long, BlockPos> bottoms = new LinkedHashMap<>();
    /** The columns with water or lava one can see, and those beside them. */
    private final Set<Long> wet = new HashSet<>();
    /** The columns with a ladder, and those in front of one: whoever climbs there needs the room. */
    private final Set<Long> climbed = new HashSet<>();

    FindPlanner(ServerLevel level, IslandPlan plan, String terrain, Holder<Biome> biome) {
        this.level = level;
        this.plan = plan;
        this.terrain = terrain;
        this.biome = biome;
        plan.blocks().forEach(bp -> blocks.put(bp.pos(), bp.state()));
        plan.ground().surface().stream().filter(this::isGround).forEach(p -> tops.put(column(p), p));
        plan.ground().bottom().forEach(p -> bottoms.put(column(p), bottom(p)));
        blocks.forEach(this::addWater);
        blocks.forEach((p, state) -> {
            if (state.is(Blocks.LADDER)) {
                climbed.add(column(p));
                climbed.add(column(p.relative(state.getValue(LadderBlock.FACING))));
            }
        });
        taken.addAll(Footprint.of(level, plan).room());
        plan.finds().forEach(find -> taken.add(find.box().inflatedBy(1, 0, 1)));
        this.surroundings = Surroundings.of(terrain, biome, ground(), plan.snow() >= SNOWY);
    }

    private static long column(BlockPos p) {
        return column(p.getX(), p.getZ());
    }

    private static long column(int x, int z) {
        return BlockPos.asLong(x, 0, z);
    }

    /** Whether something can stand here: the ground is still there, and nothing but ground cover is on it. */
    private boolean isGround(BlockPos p) {
        final BlockState state = blocks.getOrDefault(p, Blocks.AIR.defaultBlockState());
        return state.isFaceSturdy(EmptyBlockGetter.INSTANCE, p, Direction.UP) && state.getFluidState().isEmpty() && isFree(p.above());
    }

    /** Whether there is nothing here, or nothing but ground cover. */
    private boolean isFree(BlockPos p) {
        return !blocks.containsKey(p) || plan.scatterPositions().contains(p);
    }

    /** Sand gets something solid under it at the very end, so the lowest block may be lower than it was at first. */
    private BlockPos bottom(BlockPos p) {
        BlockPos at = p;
        while (blocks.containsKey(at.below()) && blocks.get(at.below()).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, at.below())) {
            at = at.below();
        }
        return at;
    }

    private void addWater(BlockPos p, BlockState state) {
        final BlockPos top = tops.get(column(p));
        if (state.getFluidState().isEmpty() || top != null && p.getY() < top.getY() - 1) {
            return; // deep inside the island it is no concern of ours
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                wet.add(column(p.getX() + dx, p.getZ() + dz));
            }
        }
    }

    /** What most of the island is covered with. */
    private BlockState ground() {
        return tops.values().stream().map(blocks::get).collect(Collectors.groupingBy(BlockState::getBlock, Collectors.counting()))
                .entrySet().stream().max(Map.Entry.<Block, Long>comparingByValue()
                        .thenComparing(e -> Lookup.blockId(e.getKey()))).map(e -> e.getKey().defaultBlockState())
                .orElse(Blocks.GRASS_BLOCK.defaultBlockState());
    }

    // --- The design -------------------------------------------------------------------------------------------------

    /** One of the designs of {@code find} in one of its versions, made of what there is around. Not turned yet. */
    private Optional<FindDesign> design(Find find, long seed) {
        final RandomSource dice = RandomSource.create(seed);
        final List<Find.Design> designs = find.designs().stream().filter(one -> Find.isOn(one.terrains(), terrain)).toList();
        int roll = dice.nextInt(Math.max(1, designs.stream().mapToInt(Find.Design::weight).sum()));
        Optional<FindDesign> design = Optional.empty();
        for (final Find.Design one : designs) {
            if (roll >= 0 && roll < one.weight()) {
                design = FindDesign.read(level, one.structure());
            }
            roll -= one.weight();
        }
        final Map<Id, Id> swap = new HashMap<>();
        final CompoundTag guest = new CompoundTag();
        final List<String> names = new ArrayList<>(find.names());
        final List<String> signs = new ArrayList<>();
        for (final List<Find.Version> part : find.vary()) {
            final List<Find.Version> here = part.stream().filter(v -> Find.isOn(v.terrains(), terrain)).toList();
            if (!here.isEmpty()) {
                final Find.Version version = here.get(dice.nextInt(here.size()));
                swap.putAll(version.swap());
                guest.merge(version.guest());
                if (!version.names().isEmpty()) {
                    names.clear();
                    names.addAll(version.names());
                }
                signs.addAll(version.signs());
            }
        }
        final Optional<String> name = names.isEmpty() ? Optional.empty() : Optional.of(names.get(dice.nextInt(names.size())));
        return design.map(d -> d.with(state -> {
            final Id id = Id.of(Lookup.blockId(state.getBlock()));
            return surroundings.adapt(swap.containsKey(id) ? Surroundings.swapped(state, swap.get(id)) : state, find.staysOak());
        }).holding(nbt -> withLoot(nbt, swap)).with(nbt -> FindGuests.suited(level, nbt, biome).merge(guest), name).saying(signs));
    }

    /** {@code nbt} with the loot table that {@code swap} has for its own, if there is one. */
    private static CompoundTag withLoot(CompoundTag nbt, Map<Id, Id> swap) {
        swap.forEach((from, to) -> {
            if (nbt.contains(LOOT_TABLE) && nbt.get(LOOT_TABLE).equals(StringTag.valueOf(from.value()))) {
                nbt.putString(LOOT_TABLE, to.value());
            }
        });
        return nbt;
    }

    // --- The place --------------------------------------------------------------------------------------------------

    private record Spot(BlockPos corner, Rotation turn, FindDesign design, int cost) {}

    /**
     * Where {@code find} can stand, or nothing if there is no room for it.
     *
     * @param free whether a block of the world is still free, for what may be next to the island
     */
    Optional<FindSite> site(Id id, Find find, long seed, Predicate<BlockPos> free) {
        final RandomSource dice = RandomSource.create(seed ^ id.value().hashCode());
        return design(find, seed).flatMap(design -> {
            final List<Spot> spots = new ArrayList<>();
            for (final Rotation turn : Rotation.values()) {
                spots.addAll(switch (find.place()) {
                    case GROUND -> onGround(design.turned(turn), turn);
                    case UNDER -> under(design.turned(turn), turn);
                    case EDGE -> atTheEdge(design, turn);
                });
            }
            // The most suitable places in any order, and then the rest. The first where the world leaves room gets it.
            final int best = spots.stream().mapToInt(Spot::cost).min().orElse(0);
            final Map<Spot, Integer> order = new HashMap<>();
            spots.forEach(spot -> order.put(spot, dice.nextInt()));
            spots.sort(Comparator.<Spot>comparingInt(spot -> spot.cost() <= best + 1 ? 0 : spot.cost()).thenComparing(order::get));
            return spots.stream().filter(spot -> spot.design().room().allMatch(p -> p.getY() == 0 && find.place() == Find.Place.GROUND
                            || free.test(p.offset(spot.corner()))))
                    .findFirst().map(spot -> new FindSite(id, seed, spot.corner(), spot.turn()));
        });
    }

    /** Up to {@link #MOST_PLACES} of {@code all}, spread evenly over them. */
    private static List<BlockPos> some(Collection<BlockPos> all) {
        final List<BlockPos> list = List.copyOf(all);
        final int step = Math.max(1, (list.size() + MOST_PLACES - 1) / MOST_PLACES);
        final List<BlockPos> out = new ArrayList<>();
        for (int i = 0; i < list.size(); i += step) {
            out.add(list.get(i));
        }
        return out;
    }

    /** The columns, from zero, that must be ground: where the find touches it, or somebody stands on it. */
    private static Set<Long> feet(FindDesign design) {
        return design.room().filter(p -> p.getY() <= 1).map(FindPlanner::column).collect(Collectors.toSet());
    }

    private List<Spot> onGround(FindDesign design, Rotation turn) {
        final Set<Long> feet = feet(design);
        final List<Spot> out = new ArrayList<>();
        for (final BlockPos middle : some(tops.values())) {
            final BlockPos corner = middle.offset(-(design.size().getX() / 2), 0, -(design.size().getZ() / 2));
            final int cost = cost(design, feet, corner);
            if (cost >= 0) {
                out.add(new Spot(corner, turn, design, cost));
            }
        }
        return out;
    }

    /** What it takes to put the design here, or -1 if it can't be done. */
    private int cost(FindDesign design, Set<Long> feet, BlockPos corner) {
        int cost = 0;
        int lowest = corner.getY();
        for (int dx = 0; dx < design.size().getX(); dx++) {
            for (int dz = 0; dz < design.size().getZ(); dz++) {
                final BlockPos top = tops.get(column(corner.getX() + dx, corner.getZ() + dz));
                final int step = top == null ? 0 : Math.abs(top.getY() - corner.getY());
                if (!feet.contains(column(dx, dz))) {
                    cost += top == null || step > 1 ? 2 : step;
                } else if (top == null || step > 1 || wet.contains(column(top))) {
                    return -1;
                } else {
                    lowest = Math.min(lowest, top.getY());
                    cost += step * MOVE_EARTH;
                }
            }
        }
        if (isTaken(design, corner, lowest, corner.getY() + design.size().getY(), 1)) {
            return -1;
        }
        if (!design.room().filter(cell -> cell.getY() > 0).allMatch(cell -> {
            final BlockPos p = cell.offset(corner);
            final boolean takenAway = p.equals(tops.get(column(p))) && feet.contains(column(cell));
            return (isFree(p) || takenAway) && !climbed.contains(column(p));
        }) || !design.cells().stream().filter(cell -> cell.pos().getY() <= 0 && !cell.state().getFluidState().isEmpty())
                .allMatch(cell -> holdsWater(cell.pos().offset(corner)))) {
            return -1;
        }
        return cost + trees(design, corner);
    }

    /** What the trees cost that stand too close and have to move. */
    private int trees(FindDesign design, BlockPos corner) {
        return MOVE_TREE * (int) plan.trees().stream().map(tree -> tree.pos().subtract(corner))
                .filter(root -> root.getX() > -TREE_ROOM && root.getX() < design.size().getX() - 1 + TREE_ROOM
                        && root.getZ() > -TREE_ROOM && root.getZ() < design.size().getZ() - 1 + TREE_ROOM).count();
    }

    /**
     * Whether a building or another find stands where the design would come, from height to height, or less than {@code apart}
     * blocks beside it. What stands on the ground needs that, so that a door stays free. What hangs below the island doesn't,
     * and it is often the only thing there is room for.
     */
    private boolean isTaken(FindDesign design, BlockPos corner, int from, int to, int apart) {
        final BoundingBox box = new BoundingBox(corner.getX() - apart, from, corner.getZ() - apart,
                corner.getX() + design.size().getX() - 1 + apart, to, corner.getZ() + design.size().getZ() - 1 + apart);
        return taken.stream().anyMatch(box::intersects);
    }

    /** Whether water in the ground here would stay there. */
    private boolean holdsWater(BlockPos p) {
        final BlockPos below = p.below();
        return blocks.containsKey(below) && blocks.get(below).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, below)
                && Direction.Plane.HORIZONTAL.stream().allMatch(side -> tops.containsKey(column(p.relative(side))));
    }

    /** The ground a find at the edge stands on, from one side to the other: below its row at the north side. Not turned yet. */
    private static List<BlockPos> rim(FindDesign design) {
        final int ground = design.cells().stream().map(FindDesign.Cell::pos).filter(p -> p.getZ() == 0).mapToInt(BlockPos::getY).min().orElse(0) - 1;
        return IntStream.range(0, design.size().getX()).mapToObj(x -> new BlockPos(x, ground, 0)).toList();
    }

    private List<Spot> atTheEdge(FindDesign plain, Rotation turn) {
        final FindDesign design = plain.turned(turn);
        final List<BlockPos> rim = rim(plain).stream().map(p -> plain.turned(p, turn)).toList();
        final BlockPos middle = rim.get(rim.size() / 2);
        final Direction out = turn.rotate(Direction.SOUTH);
        final List<Spot> spots = new ArrayList<>();
        for (final BlockPos top : some(tops.values().stream().filter(p -> !tops.containsKey(column(p.relative(out)))).toList())) {
            final BlockPos corner = top.subtract(middle);
            final int cost = costAtTheEdge(design, corner, rim.stream().map(p -> p.offset(corner)).toList(), out);
            if (cost >= 0) {
                spots.add(new Spot(corner, turn, design, cost));
            }
        }
        return spots;
    }

    /** What it takes to put the design on this part of the rim, or -1 if it can't be done. */
    private int costAtTheEdge(FindDesign design, BlockPos corner, List<BlockPos> rim, Direction out) {
        int cost = 0;
        for (final BlockPos p : rim) {
            final BlockPos top = tops.get(column(p));
            if (top == null || Math.abs(top.getY() - p.getY()) > 1) {
                return -1;
            }
            cost += Math.abs(top.getY() - p.getY()) * MOVE_EARTH;
        }
        // Whoever wants to go down comes from the island.
        final BlockPos middle = rim.get(rim.size() / 2);
        final BlockPos before = middle.relative(out.getOpposite());
        final BlockPos ground = tops.get(column(before));
        if (ground == null || Math.abs(ground.getY() - before.getY()) > 1
                || !Stream.of(ground, tops.get(column(middle))).flatMap(p -> Stream.of(p.above(), p.above(2))).allMatch(this::isOpen)
                || isTaken(design, corner, corner.getY(), corner.getY() + design.size().getY(), 1)) {
            return -1;
        }
        final Set<Long> own = rim.stream().map(FindPlanner::column).collect(Collectors.toSet());
        final boolean open = design.room().map(cell -> cell.offset(corner)).allMatch(p -> !wet.contains(column(p)) && !climbed.contains(column(p))
                && (own.contains(column(p)) ? isFree(p) || p.equals(tops.get(column(p))) : !tops.containsKey(column(p)) && !blocks.containsKey(p)));
        return open ? cost + earthBeside(rim, out) + trees(design, corner) : -1;
    }

    /** Whether one can walk through here: air, or a plant that gives way. A big dripleaf doesn't. */
    private boolean isOpen(BlockPos p) {
        return !blocks.containsKey(p) || blocks.get(p).getCollisionShape(EmptyBlockGetter.INSTANCE, p).isEmpty();
    }

    /** How much of the island is right beside what hangs outside it, as in a notch of the rim. The less, the freer the view. */
    private int earthBeside(List<BlockPos> rim, Direction out) {
        final BlockPos middle = rim.get(rim.size() / 2);
        return (int) Stream.of(rim.get(0), rim.get(rim.size() - 1)).map(end -> end.offset(end.subtract(middle)))
                .flatMap(beside -> IntStream.rangeClosed(1, VIEW).mapToObj(i -> beside.relative(out, i))).filter(p -> tops.containsKey(column(p))).count();
    }

    private static BlockPos hook(FindDesign design) {
        return design.cells().stream().map(FindDesign.Cell::pos).max(Comparator.comparingInt(BlockPos::getY)).orElse(BlockPos.ZERO);
    }

    private List<Spot> under(FindDesign design, Rotation turn) {
        final BlockPos hook = hook(design);
        final List<Spot> out = new ArrayList<>();
        for (final BlockPos rock : some(bottoms.values())) {
            final BlockPos corner = rock.below().subtract(hook);
            if (isRock(rock) && isThick(rock) && !wet.contains(column(rock))
                    && design.cells().stream().map(cell -> cell.pos().offset(corner)).allMatch(this::isUnder)
                    && !isTaken(design, corner, corner.getY(), rock.getY(), 0)) {
                out.add(new Spot(corner, turn, design, 0));
            }
        }
        return out;
    }

    private boolean isRock(BlockPos p) {
        return blocks.containsKey(p) && blocks.get(p).isFaceSturdy(EmptyBlockGetter.INSTANCE, p, Direction.DOWN);
    }

    /** Whether there are two more blocks on top of the lowest one. Also under a building, where the ground was levelled. */
    private boolean isThick(BlockPos rock) {
        return Stream.of(rock.above(), rock.above(2)).allMatch(p -> blocks.containsKey(p)
                && blocks.get(p).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, p));
    }

    /** Whether this is open air below the island. What hangs there by nature makes room. */
    private boolean isUnder(BlockPos p) {
        final Optional<BlockPos> rock = Optional.ofNullable(bottoms.get(column(p)));
        final boolean open = !blocks.containsKey(p)
                || tops.containsKey(column(p)) && !blocks.get(p).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, p);
        return open && rock.filter(r -> p.getY() >= r.getY()).isEmpty() && !wet.contains(column(p)) && !climbed.contains(column(p));
    }

    // --- Into the plan ----------------------------------------------------------------------------------------------

    /** Nobody camps between these. A cactus would also come off as soon as something stands right beside it. */
    private static boolean hurts(BlockState state) {
        return state.is(Blocks.CACTUS) || state.is(Blocks.SWEET_BERRY_BUSH);
    }

    /** The plan with {@code find} on it, or the plan as it is if the find can't be built any more. */
    IslandPlan add(Find find, FindSite site) {
        final Optional<FindDesign> plain = design(find, site.seed());
        if (plain.isEmpty()) {
            return plan;
        }
        final FindDesign design = plain.get().turned(site.rotation());
        final BlockPos corner = site.corner();
        final Map<BlockPos, BlockState> earth = new LinkedHashMap<>(); // blocks of the island that become something else
        final Set<BlockPos> gone = new HashSet<>();
        switch (find.place()) {
            case GROUND -> feet(design).forEach(foot -> level(BlockPos.of(foot).offset(corner), earth, gone));
            case EDGE -> rim(plain.get()).forEach(p -> level(plain.get().turned(p, site.rotation()).offset(corner), earth, gone));
            case UNDER -> {
                final Set<Long> columns = design.cells().stream().map(c -> column(c.pos().offset(corner))).collect(Collectors.toSet());
                blocks.keySet().stream().filter(p -> columns.contains(column(p)) && isUnder(p)).forEach(gone::add);
            }
        }

        final Map<BlockPos, BlockState> own = new LinkedHashMap<>();
        final Map<BlockPos, CompoundTag> contents = new HashMap<>();
        final Map<BlockPos, String> signs = new HashMap<>();
        design.cells().stream().sorted(Comparator.comparing(FindDesign.Cell::pos)).forEach(cell -> {
            final BlockPos p = cell.pos().offset(corner);
            (find.place() == Find.Place.GROUND ? here(cell, p, earth) : Optional.of(cell.state())).ifPresent(state -> {
                own.put(p, state);
                cell.contents().ifPresent(nbt -> contents.put(p, nbt));
                cell.text().ifPresent(text -> signs.put(p, text));
            });
        });
        gone.addAll(own.keySet());
        if (find.place() != Find.Place.UNDER) {
            plan.scatterPositions().stream().filter(p -> hurts(blocks.get(p))
                    && p.getX() >= corner.getX() - 1 && p.getX() <= corner.getX() + design.size().getX()
                    && p.getZ() >= corner.getZ() - 1 && p.getZ() <= corner.getZ() + design.size().getZ()).forEach(gone::add);
        }
        plan.scatterPositions().stream().filter(p -> otherHalf(p).filter(gone::contains).isPresent()).toList().forEach(gone::add);

        final List<BlockPlacement> out = new ArrayList<>();
        for (final BlockPlacement bp : plan.blocks()) {
            if (earth.containsKey(bp.pos()) && !own.containsKey(bp.pos())) {
                out.add(new BlockPlacement(bp.pos(), earth.remove(bp.pos())));
            } else if (!gone.contains(bp.pos())) {
                out.add(bp);
            }
        }
        earth.forEach((p, state) -> {
            if (!own.containsKey(p)) {
                out.add(new BlockPlacement(p, state));
            }
        });
        own.forEach((p, state) -> out.add(new BlockPlacement(p, state)));
        final Set<BlockPos> cover = plan.scatterPositions().stream().filter(p -> !gone.contains(p)).collect(Collectors.toSet());

        final BoundingBox box = new BoundingBox(corner.getX(), corner.getY(), corner.getZ(), corner.getX() + design.size().getX() - 1,
                corner.getY() + design.size().getY() - 1, corner.getZ() + design.size().getZ() - 1);
        final Optional<PlacedFind.Bed> bed = find.bedroll().map(roll -> new PlacedFind.Bed(
                plain.get().turned(roll.pillow(), site.rotation()).offset(corner), plain.get().turned(roll.feet(), site.rotation()).offset(corner),
                plain.get().turned(roll.backpack(), site.rotation()).offset(corner)));
        return plan.with(out, cover, new PlacedFind(site, box, own, contents, bed, design.guests().stream()
                .map(guest -> new PlacedFind.Guest(guest.cell().offset(corner), guest.yaw(), guest.nbt())).toList(), design.name(), signs));
    }

    /** Bring the ground to {@code p}, if there is any in that column, with the same surface as before and nothing on it. */
    private void level(BlockPos p, Map<BlockPos, BlockState> earth, Set<BlockPos> gone) {
        final int y = p.getY();
        final BlockPos top = tops.get(column(p));
        if (top == null) {
            return;
        }
        final BlockState surface = blocks.get(top);
        gone.add(top.above());
        if (top.getY() > y) {
            gone.add(top);
            earth.put(top.below(), surface);
        } else if (top.getY() < y) {
            earth.put(top, surface.is(Blocks.GRASS_BLOCK) || surface.is(Blocks.PODZOL) || surface.is(Blocks.MYCELIUM)
                    ? Blocks.DIRT.defaultBlockState() : surface);
            earth.put(top.above(), surface);
        }
    }

    /**
     * What a block of a find becomes at {@code p}, or nothing if it doesn't belong there. Bare earth and what grows wild are only
     * for ground that has them. A path goes on over sand and snow, but then of gravel, and only where that can't fall.
     */
    private Optional<BlockState> here(FindDesign.Cell cell, BlockPos p, Map<BlockPos, BlockState> earth) {
        final BlockPos ground = p.below(cell.pos().getY());
        if (cell.state().is(Blocks.MOSS_CARPET)) { // it also grows on what lies there, and on bare rock
            final BlockState below = earth.getOrDefault(ground, blocks.getOrDefault(ground, Blocks.AIR.defaultBlockState()));
            return plan.snow() < SNOWY && NO_MOSS.stream().noneMatch(below::is) ? Optional.of(cell.state()) : Optional.empty();
        }
        final boolean ofTheGround = cell.pos().getY() <= 0 ? isTrodden(cell.state())
                : cell.pos().getY() == 1 && (cell.state().is(BlockTags.SMALL_FLOWERS) || cell.state().is(Blocks.FERN) || isMushroom(cell.state()));
        if (!ofTheGround || showsTracks(earth.getOrDefault(ground, blocks.get(ground)))) {
            return Optional.of(cell.state());
        }
        final BlockState below = earth.getOrDefault(p.below(), blocks.getOrDefault(p.below(), Blocks.AIR.defaultBlockState()));
        return cell.state().is(Blocks.DIRT_PATH) && below.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, p.below())
                ? Optional.of(Blocks.GRAVEL.defaultBlockState()) : Optional.empty();
    }

    /** Ground that somebody walked on, or that lies below a tree. */
    private static boolean isTrodden(BlockState state) {
        return state.is(Blocks.COARSE_DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.DIRT_PATH) || state.is(Blocks.PODZOL);
    }

    private static boolean isMushroom(BlockState state) {
        return state.is(Blocks.RED_MUSHROOM) || state.is(Blocks.BROWN_MUSHROOM);
    }

    private boolean showsTracks(BlockState ground) {
        return plan.snow() < SNOWY && (ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT) || ground.is(Blocks.PODZOL)
                || ground.is(Blocks.COARSE_DIRT) || ground.is(Blocks.MYCELIUM) || ground.is(Blocks.ROOTED_DIRT) || ground.is(Blocks.MOSS_BLOCK));
    }

    /** The other half of a tall plant. */
    private Optional<BlockPos> otherHalf(BlockPos p) {
        final BlockState state = blocks.get(p);
        if (state == null || !(state.getBlock() instanceof DoublePlantBlock)) {
            return Optional.empty();
        }
        return Optional.of(DoublePlantBlock.HALF).map(state::getValue)
                .map(half -> half == DoubleBlockHalf.LOWER ? p.above() : p.below());
    }
}
