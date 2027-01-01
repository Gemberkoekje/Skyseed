package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.block.MeteoriteCoreBlock;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.ModBlocks;
import dev.gemberkoekje.skyseed.worldgen.theme.AnimalPack;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.Caves;
import dev.gemberkoekje.skyseed.worldgen.theme.Decoration;
import dev.gemberkoekje.skyseed.worldgen.theme.GroundEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.IntRange;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import dev.gemberkoekje.skyseed.worldgen.theme.Lava;
import dev.gemberkoekje.skyseed.worldgen.theme.MobEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.OreEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Palette;
import dev.gemberkoekje.skyseed.worldgen.theme.Pond;
import dev.gemberkoekje.skyseed.worldgen.theme.Shape;
import dev.gemberkoekje.skyseed.worldgen.theme.TreeEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.function.ToDoubleFunction;

/**
 * What there can be on an island and how likely that is, worked out from the island's file without growing one. It goes
 * through the same steps as {@link IslandGenerator}: a step there that places something new belongs in here too. The test
 * {@code where_it_grows_is_what_really_grows} grows islands and compares.
 *
 * <p>Left out: what is inside buildings, the bridge that can start at one, and the small things to find.
 */
public final class IslandContents {
    /** Where on an island something is, in the order in which a list of everything on an island shows it. */
    public enum Spot { ORE, CRATER, MOB, TREE, SURFACE, UNDERSIDE, CAVE, SHORE, WATER, POOL, BODY, ISLAND }

    /** A block in one of those spots, or a mob; then {@code block} is air. */
    public record Thing(Spot spot, BlockState block, Optional<EntityType<?>> mob) {
        static Thing block(Spot spot, BlockState block) {
            return new Thing(spot, block, Optional.empty());
        }

        static Thing mob(EntityType<?> mob) {
            return new Thing(Spot.MOB, Blocks.AIR.defaultBlockState(), Optional.of(mob));
        }
    }

    /**
     * How much of something there is.
     *
     * @param chance the chance that it is there at all
     * @param number how many blocks or mobs there are if it is there, on average
     * @param least the smallest number of veins or mobs, if it is there
     * @param most the largest number of them
     */
    public record Found(double chance, double number, int least, int most) {
        /** This and {@code other} on the same island, each with a chance of its own. */
        Found and(Found other) {
            final double either = 1 - (1 - chance) * (1 - other.chance);
            return either <= 0 ? this : new Found(either, (chance * number + other.chance * other.number) / either,
                    Math.min(least, other.least), most + other.most);
        }
    }

    /** One of the looks an island can get: grassy, stony and so on. {@code share} is the part of the islands that get it. */
    public record Look(double share, Map<Thing, Found> things) {}

    /**
     * What decides how an island comes out, besides chance: which of its theme's overrides counts, and which chance of a
     * lava lake. Both by their place in the theme's list, or {@link #NONE}.
     */
    public record Kind(int override, int lake) {}

    public static final int NONE = -1;

    /** About how much of a river lies inside the island's edge. */
    private static final double RIVER_PART = 0.8;
    /** Trees never take so much of the ground that there is no chance left for another one. */
    private static final double MOST_TAKEN = 0.95;
    private static final int SAMPLES = 1000;
    private static final Id WATER = Id.of("minecraft:water");

    private final RegistryAccess access;
    private final IslandTheme theme;
    private final BiomeOverride override;
    private final boolean home;
    private final String dimension;
    private final Pond lake;
    private final double lakeChance;

    private IslandContents(RegistryAccess access, IslandTheme theme, String dimension, Kind kind) {
        this.access = access;
        this.theme = theme;
        this.dimension = dimension;
        this.home = theme.baseValidIn(dimension);
        this.override = kind.override() == NONE ? null : theme.biomeOverrides().get(kind.override());
        this.lake = kind.lake() == NONE ? null : theme.lava().map(lava -> lava.lakes().get(kind.lake()).toPond()).orElse(null);
        this.lakeChance = kind.lake() == NONE ? 0 : theme.lava().map(lava -> lava.lakes().get(kind.lake()).chance()).orElse(0f);
    }

    /**
     * How large the islands of a shape are, on average.
     *
     * @param columns how many blocks the top layer has
     * @param fill    how many blocks lie right under that
     * @param core    how many blocks lie deeper, where the ores are
     * @param left    which part of that is still there after the caves
     * @param veins   how many times the veins of an ore's {@code count} the islands get
     * @param fewest  the same for the smallest island
     * @param most    the same for the largest island
     */
    private record Size(double columns, double fill, double core, double left, double veins, double fewest, double most) {
        private static final Map<List<Object>, Size> KNOWN = new ConcurrentHashMap<>();
        /** Up to this many sizes are all looked at. Of more, only the smallest, the middle one and the largest. */
        private static final int FEW_SIZES = 4;

        private static Size of(Shape shape, int fillDepth, Optional<Caves> caves) {
            return KNOWN.computeIfAbsent(List.of(shape, fillDepth, caves), key -> {
                final IntRange radius = shape.radius();
                if (radius.max() - radius.min() < FEW_SIZES) {
                    return average(IntStream.rangeClosed(radius.min(), Math.max(radius.min(), radius.max()))
                            .mapToObj(r -> build(shape, r, fillDepth, caves)).toList());
                }
                final Size middle = build(shape, (radius.min() + radius.max()) / 2, fillDepth, caves);
                return average(List.of(build(shape, radius.min(), fillDepth, caves), middle, middle, middle, middle,
                        build(shape, radius.max(), fillDepth, caves))); // 1-4-1 is the average of anything that grows by the third power
            });
        }

        /** Builds the bare island on paper, with its caves, and counts. */
        private static Size build(Shape shape, int radius, int fillDepth, Optional<Caves> caves) {
            final RandomSource random = RandomSource.create(radius * 7919L);
            final TerrainBuffers paper = TerrainBuffers.create();
            final BlockState rock = Blocks.STONE.defaultBlockState();
            final Shape one = new Shape(new IntRange(radius, radius), shape.rimNoise(), shape.underside(), shape.topDome(),
                    shape.maxUnderDepth(), List.of());
            ShapeBuilder.build(BlockPos.ZERO, one, rock, rock, rock, List.of(), List.of(), 1, fillDepth, random, paper);
            final double islands = Math.max(1, shape.clusterOffsets().size());
            final double columns = paper.surfaceList().size();
            final double core = paper.coreList().size();
            final double fill = Math.max(0, paper.blockMap().size() - columns - core);
            caves.ifPresent(c -> CaveCarver.carve(paper.blockMap(), paper.surfaceList(), paper.bottomList(), BlockPos.ZERO, radius, c,
                    List.of(), false, random));
            final double left = core == 0 ? 1 : paper.coreList().stream().filter(p -> paper.blockMap().get(p) == rock).count() / core;
            final double veins = OrePlanner.volumeScale(core * islands);
            return new Size(columns * islands, fill * islands, core * islands, left, veins, veins, veins);
        }

        private static Size average(List<Size> sizes) {
            return new Size(mean(sizes, Size::columns), mean(sizes, Size::fill), mean(sizes, Size::core), mean(sizes, Size::left),
                    mean(sizes, Size::veins), sizes.get(0).veins(), sizes.get(sizes.size() - 1).veins());
        }

        private static double mean(List<Size> sizes, ToDoubleFunction<Size> number) {
            return sizes.stream().mapToDouble(number).average().orElse(0);
        }
    }

    /** The heights at which {@code theme} may change in this dimension: each is the first height of something else. */
    public static Set<Integer> steps(IslandTheme theme, String dimension) {
        final boolean home = theme.baseValidIn(dimension);
        final Set<Integer> steps = new TreeSet<>();
        for (final BiomeOverride o : theme.biomeOverrides()) {
            if (IslandGenerator.canMatch(o, home) && o.dimension().map(dimension::equals).orElse(true)) {
                o.minY().ifPresent(steps::add);
                o.maxY().ifPresent(y -> steps.add(y + 1));
            }
        }
        if (home) {
            for (final Lava.Lake lake : theme.lava().map(Lava::lakes).orElse(List.of())) {
                lake.minY().ifPresent(steps::add);
                lake.maxY().ifPresent(y -> steps.add(y + 1));
            }
        }
        return steps;
    }

    /** What an island of {@code theme} comes out like here, or empty if the seed doesn't grow here at all. */
    public static Optional<Kind> kind(IslandTheme theme, String dimension, Holder<Biome> biome, int height) {
        final boolean home = theme.baseValidIn(dimension);
        int override = NONE;
        for (int i = 0; i < theme.biomeOverrides().size() && override == NONE; i++) {
            final BiomeOverride o = theme.biomeOverrides().get(i);
            if (IslandGenerator.canMatch(o, home) && o.matches(biome, height, dimension)) {
                override = i;
            }
        }
        if (theme.fizzlesIn(biome) || !home && override == NONE) {
            return Optional.empty();
        }
        int lake = NONE;
        final List<Lava.Lake> lakes = home ? theme.lava().map(Lava::lakes).orElse(List.of()) : List.of();
        for (int i = 0; i < lakes.size() && lake == NONE; i++) {
            lake = lakes.get(i).matches(height) ? i : NONE;
        }
        return Optional.of(new Kind(override, lake));
    }

    /** Everything there can be on an island of this kind, for each of the looks it can get. */
    public static List<Look> of(RegistryAccess access, IslandTheme theme, String dimension, Kind kind) {
        final IslandContents contents = new IslandContents(access, theme, dimension, kind);
        final List<Variant> variants = IslandGenerator.eff(contents.override, BiomeOverride::variants, contents.home,
                theme::variants, List.of());
        final double weights = variants.stream().mapToInt(Variant::weight).sum();
        if (weights <= 0) {
            return List.of(new Look(1, contents.things(Optional.empty())));
        }
        return variants.stream().filter(v -> v.weight() > 0)
                .map(v -> new Look(v.weight() / weights, contents.things(Optional.of(v)))).toList();
    }

    private Map<Thing, Found> things(Optional<Variant> variant) {
        final Map<Thing, Found> out = new LinkedHashMap<>();
        final Shape shape = IslandGenerator.eff(override, BiomeOverride::shape, home, theme::shape, IslandGenerator.NEUTRAL_SHAPE);
        final double radius = middle(shape.radius());
        final Size size = Size.of(shape, IslandGenerator.eff(override, BiomeOverride::fillDepth, home, theme.palette()::fillDepth, 2),
                theme.caves());
        final double columns = size.columns();
        final Decoration decoration = variant.map(Variant::decoration).orElse(Decoration.EMPTY);

        body(out, variant, size);
        for (final OreEntry ore : IslandGenerator.eff(override, BiomeOverride::ores, home, theme::ores, List.<OreEntry>of())) {
            vein(out, ore.block(), ore.chance(), ore.count(), ore.veinSize(), size);
        }
        if (home) {
            theme.lava().ifPresent(lava -> vein(out, Id.of("minecraft:lava"), lava.veinChance(), new IntRange(1, 1), lava.veinSize(), size));
        }
        final double dry = Math.max(0, columns - water(out, radius) - building());
        if (dry > 0) {
            trees(out, decoration.trees(), dry);
            plants(out, Spot.SURFACE, decoration.ground(), 1, dry);
        }
        plants(out, Spot.UNDERSIDE, decoration.underside(), 1, columns);
        if (theme.caves().isPresent()) {
            block(out, Spot.CAVE, Id.of("minecraft:pointed_dripstone"), 1, columns / 10); // what stands on the floor of a cave
            plants(out, Spot.CAVE, decoration.underside().isEmpty() ? CaveCarver.DEFAULT_DECO : List.of(), 1, columns);
        }
        theme.ladderShaft().ifPresent(shaft -> {
            block(out, Spot.BODY, Id.of("minecraft:ladder"), 1 - shaft.waterfallChance(), shaft.depth());
            block(out, Spot.BODY, Id.of("minecraft:cobblestone"), 1, shaft.depth());
        });
        theme.bridge().ifPresent(bridge -> {
            final int lanterns = Math.max(1, bridge.length() / bridge.rest());
            final boolean snowy = IslandGenerator.eff(override, BiomeOverride::snow, home, theme.palette()::snow, 0f) > 0;
            block(out, Spot.SURFACE, Id.of("minecraft:lantern"), 1, lanterns);
            block(out, Spot.SURFACE, Id.of(Lookup.blockId(BridgePlanner.post(dimension, snowy))), 1, lanterns);
        });
        theme.meteor().ifPresent(meteor -> crater(out, middle(meteor.radius()), meteor.coreTier()));

        mobs(out, IslandGenerator.eff(override, BiomeOverride::mobs, home, theme::mobs, List.<MobEntry>of()), 1);
        mobs(out, decoration.mobs(), 1);
        if (theme.jigsaw().isPresent()) {
            animals(out);
        }
        return out;
    }

    /** What the island itself is made of. */
    private void body(Map<Thing, Found> out, Optional<Variant> variant, Size size) {
        final double columns = size.columns();
        final Palette palette = theme.palette();
        final Id neutral = IslandGenerator.neutralBlock(dimension);
        final Id surface = IslandGenerator.eff(override, BiomeOverride::surface, home, palette::surface, neutral);
        final Id fill = IslandGenerator.eff(override, BiomeOverride::fill, home, palette::fill, neutral);
        final Id core = IslandGenerator.eff(override, BiomeOverride::core, home, palette::core, neutral);
        final List<Id> bands = IslandGenerator.eff(override, BiomeOverride::fillBands, home, palette::fillBands, List.<Id>of())
                .stream().filter(Lookup::hasBlock).toList();
        block(out, Spot.BODY, variant.flatMap(Variant::surfaceOverride).orElse(surface), 1, columns);
        if (bands.isEmpty()) {
            block(out, Spot.BODY, variant.flatMap(Variant::fillOverride).orElse(fill), 1, size.fill());
            block(out, Spot.BODY, variant.flatMap(Variant::coreOverride).orElse(core), 1, size.core() * size.left());
        } else {
            bands.forEach(band -> block(out, Spot.BODY, band, 1, (size.fill() + size.core() * size.left()) / bands.size()));
        }
        plants(out, Spot.SURFACE, IslandGenerator.eff(override, BiomeOverride::surfaceScatter, home, palette::surfaceScatter,
                List.<GroundEntry>of()), 1, columns);
        final float snow = variant.flatMap(Variant::snow)
                .orElseGet(() -> IslandGenerator.eff(override, BiomeOverride::snow, home, palette::snow, 0f));
        spread(out, Spot.SURFACE, Id.of("minecraft:snow"), 1, snow * columns);
    }

    /** Larger islands get more veins than the file says, and caves take some of the ore away. */
    private static void vein(Map<Thing, Found> out, Id block, double chance, IntRange count, IntRange veinSize, Size size) {
        if (chance > 0 && Lookup.hasBlock(block)) {
            add(out, Thing.block(Spot.ORE, Lookup.blockState(block)),
                    new Found(Math.min(1, chance), middle(count) * size.veins() * middle(veinSize) * size.left(),
                            (int) Math.round(count.min() * size.fewest()), (int) Math.round(count.max() * size.most())));
        }
    }

    /** The lava lake, pond or river, with what grows and lives there. Returns how much of the ground it takes, on average. */
    private double water(Map<Thing, Found> out, double radius) {
        if (lakeChance > 0) {
            block(out, Spot.POOL, Id.of("minecraft:lava"), lakeChance, lakeBlocks(radius));
        }
        final Optional<Pond> pond = override != null && override.pond().isPresent() ? override.pond()
                : home ? theme.pond() : Optional.empty();
        double taken = 0;
        if (pond.isPresent()) {
            final double chance = Math.min(1, pond.get().chance()) * (1 - lakeChance);
            final Optional<Pond> river = pond.get().river();
            taken += water(out, pond.get(), river.isPresent() ? chance / 2 : chance, radius);
            if (river.isPresent()) {
                taken += water(out, river.get(), chance / 2, radius);
            }
        }
        return taken;
    }

    private double lakeBlocks(double radius) {
        final double reach = Math.max(1, Math.min(lake.radius(), radius * lake.extent()));
        return Math.PI * reach * reach * lake.depth();
    }

    private double water(Map<Thing, Found> out, Pond pond, double chance, double radius) {
        final double reach = Math.max(1, Math.min(pond.radius(), radius * pond.extent()));
        final double wet = pond.isRiver() ? 2 * pond.radius() * 2 * radius * RIVER_PART : Math.PI * reach * reach;
        final double shore = pond.isRiver() ? 4 * radius * RIVER_PART : 2 * Math.PI * (reach + 1);
        block(out, Spot.POOL, pond.block(), chance, wet * pond.depth());
        plants(out, Spot.WATER, pond.plants(), chance, wet);
        plants(out, Spot.SHORE, pond.bank(), chance, shore);
        mobs(out, pond.waterMobs(), chance);
        if (pond.block().equals(WATER)) { // nobody digs for clay at the bottom of a pool of lava
            mixed(out, Spot.WATER, chance, wet, PondCarver::pondBed);
            mixed(out, Spot.SHORE, chance, shore, random -> PondCarver.pondShore(random, null));
        }
        return wet * chance;
    }

    /** How much of the ground the island's building takes, with the row of blocks around it: nothing else grows there. */
    private double building() {
        final Optional<JigsawConfig> building = override != null && override.jigsaw().isPresent() ? override.jigsaw() : theme.jigsaw();
        return building.map(b -> b.stiltHeight() > 0 ? Double.MAX_VALUE : Math.PI * (b.pad() + 0.5) * (b.pad() + 0.5)).orElse(0.0);
    }

    private void trees(Map<Thing, Found> out, List<TreeEntry> trees, double ground) {
        double planted = 0;
        for (final TreeEntry tree : trees) {
            final Map<Block, Integer> blocks = TreeBlocks.of(access, tree.feature());
            if (blocks.isEmpty() || tree.tries() <= 0) {
                continue;
            }
            final double room = Math.PI * tree.spacing() * tree.spacing();
            final double taken = Math.min(MOST_TAKEN, planted * room / ground);
            final double chance = 1 - Math.pow(taken, tree.tries());
            final double number = Math.max(1, Math.min(tree.tries() * (1 - taken), Math.max(1, ground / Math.max(1, room))));
            planted += number * chance;
            blocks.forEach((block, count) -> add(out, Thing.block(Spot.TREE, block.defaultBlockState()),
                    new Found(chance, number * count, 1, 1)));
        }
    }

    /** Things that each have a chance per column of the island. {@code there} is the chance of the place they grow in. */
    private static void plants(Map<Thing, Found> out, Spot spot, List<GroundEntry> plants, double there, double columns) {
        double left = 1; // the entries share one roll, so what doesn't fit in it any more never comes
        for (final GroundEntry plant : plants) {
            final double chance = Math.min(left, plant.chance());
            left -= chance;
            spread(out, spot, plant.block(), there, chance * columns);
        }
    }

    /** {@code number} blocks on average, each with a chance of its own, so there may be none. */
    private static void spread(Map<Thing, Found> out, Spot spot, Id block, double there, double number) {
        if (Lookup.hasBlock(block)) {
            spread(out, spot, Lookup.blockState(block), there, number);
        }
    }

    private static void spread(Map<Thing, Found> out, Spot spot, BlockState block, double there, double number) {
        if (number > 0 && there > 0 && !block.isAir()) {
            final double any = 1 - Math.exp(-number);
            add(out, Thing.block(spot, block), new Found(there * any, number / any, 1, 1));
        }
    }

    private static void crater(Map<Thing, Found> out, double radius, int coreTier) {
        if (Lookup.hasBlock(MeteorPlacer.SKY_STONE)) {
            block(out, Spot.CRATER, MeteorPlacer.SKY_STONE, 1, 4 * radius * radius * radius);
            add(out, Thing.block(Spot.CRATER, ModBlocks.METEORITE_CORE.get().defaultBlockState()
                    .setValue(MeteoriteCoreBlock.TIER, coreTier)), new Found(1, 1, 1, 1));
        }
        mixed(out, Spot.CRATER, 1, Math.PI * 4 * radius * radius, MeteorPlacer::scorched);
    }

    /** {@code number} blocks that {@code mix} each picks out of a few kinds; null is a block that stays as it was. */
    private static void mixed(Map<Thing, Found> out, Spot spot, double there, double number, Function<RandomSource, BlockState> mix) {
        final Map<Block, Integer> kinds = new LinkedHashMap<>();
        final RandomSource random = RandomSource.create(0);
        for (int i = 0; i < SAMPLES; i++) {
            Optional.ofNullable(mix.apply(random)).ifPresent(block -> kinds.merge(block.getBlock(), 1, Integer::sum));
        }
        kinds.forEach((block, count) -> spread(out, spot, block.defaultBlockState(), there, number * count / SAMPLES));
    }

    private void mobs(Map<Thing, Found> out, List<MobEntry> mobs, double there) {
        for (final MobEntry mob : mobs) {
            mob(out, mob.entity(), there * Math.min(1, mob.chance()), mob.count());
        }
    }

    /** The animals in the building's pen: one of the packs. */
    private void animals(Map<Thing, Found> out) {
        final double weights = theme.animals().stream().mapToInt(AnimalPack::weight).sum();
        final Map<Id, Found> pen = new LinkedHashMap<>();
        for (final AnimalPack pack : theme.animals()) {
            for (final AnimalPack.Entry animal : pack.entries()) {
                final int number = animal.adults() + animal.babies();
                pen.merge(animal.entity(), new Found(pack.weight() / weights, number, number, number), (a, b) ->
                        new Found(a.chance() + b.chance(), (a.chance() * a.number() + b.chance() * b.number()) / (a.chance() + b.chance()),
                                Math.min(a.least(), b.least()), Math.max(a.most(), b.most())));
            }
        }
        pen.forEach((animal, found) -> {
            if (found.chance() > 0 && Lookup.hasEntityType(animal)) {
                add(out, Thing.mob(Lookup.entityType(animal)), found);
            }
        });
    }

    private static void mob(Map<Thing, Found> out, Id mob, double chance, IntRange count) {
        if (chance > 0 && Lookup.hasEntityType(mob)) {
            add(out, Thing.mob(Lookup.entityType(mob)), new Found(chance, middle(count), count.min(), count.max()));
        }
    }

    private static void block(Map<Thing, Found> out, Spot spot, Id block, double chance, double number) {
        if (chance > 0 && Lookup.hasBlock(block) && !Lookup.blockState(block).isAir()) {
            add(out, Thing.block(spot, Lookup.blockState(block)), new Found(chance, number, 1, 1));
        }
    }

    private static void add(Map<Thing, Found> out, Thing thing, Found found) {
        out.merge(thing, found, Found::and);
    }

    private static double middle(IntRange range) {
        return (range.min() + range.max()) / 2.0;
    }
}
