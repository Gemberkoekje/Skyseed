package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.SkyseedCommonConfig;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan.BlockPlacement;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan.TreeSite;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.AnimalPack;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.GroundEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.IntRange;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.Lava;
import dev.gemberkoekje.skyseed.worldgen.theme.MobEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.OreDepth;
import dev.gemberkoekje.skyseed.worldgen.theme.OreEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Palette;
import dev.gemberkoekje.skyseed.worldgen.theme.Pond;
import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Shape;
import dev.gemberkoekje.skyseed.worldgen.theme.Underside;
import dev.gemberkoekje.skyseed.worldgen.theme.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Computes an island (the steps are in {@code MAP.md}) from an {@link IslandTheme}, with the theme's base config overlaid
 * by the first matching {@link BiomeOverride} for the biome the seed landed in. Near-pure: returns an
 * {@link IslandPlan} without writing the world (a {@link GenerationJob} drains it over ticks).
 *
 * <p>This class is the orchestrator: it resolves the effective config, then drives the generation passes — terrain
 * ({@link ShapeBuilder}), ores ({@link OrePlanner}), ponds/rivers ({@link PondCarver}), curated structures + animal
 * packs, decoration ({@link DecorationPlanner}, with {@link CustomTrees}), and mobs ({@link MobPlanner}) — threading a
 * single {@link RandomSource} through them in a fixed order so a given seed always yields the same island.
 */
public final class IslandGenerator {
    private IslandGenerator() {}

    /** How much every different building that can come adds to the chance of one, and the most that adds up to. */
    private static final float CHANCE_PER_BUILDING = 0.015f;
    private static final float MOST_BUILDINGS = 0.2f;
    /** The fixed rotation forced on a Ruined-Portal frame so both sides of a cross-dimension pair share an axis and
     *  link. Any single value works — the point is that source and twin agree. */
    private static final Rotation PORTAL_ROTATION = Rotation.NONE;
    /** Fallback shape for a dimension override that omits one — small, so it never inherits the overworld silhouette. */
    static final Shape NEUTRAL_SHAPE = new Shape(new IntRange(3, 3), 0.2f, Underside.TEARDROP,
            new IntRange(1, 1), java.util.Optional.empty(), java.util.List.of());

    public static IslandPlan planIsland(ServerLevel level, BlockPos center, IslandTheme theme,
                                        Holder<Biome> biome, RandomSource random) {
        return planIsland(level, center, theme, biome, random, DebugForce.NONE);
    }

    /**
     * As above, but {@code force} lets a debug seed pin otherwise chance-based variants: a rare structure (by index
     * into {@code rare_structures}, bypassing its chance), the ladder shaft's waterfall, and/or the height the theme's
     * height bands go by. See {@link #rollRare} and {@link ShaftPlanner}.
     */
    public static IslandPlan planIsland(ServerLevel level, BlockPos center, IslandTheme theme,
                                        Holder<Biome> biome, RandomSource random, DebugForce force) {
        return planIsland(level, center, theme, biome, random, force, BuildingMemory.EMPTY);
    }

    /** As above, for a world that remembers which rare buildings came before: the last one doesn't come again right away. */
    public static IslandPlan planIsland(ServerLevel level, BlockPos center, IslandTheme theme, Holder<Biome> biome,
                                        RandomSource random, DebugForce force, BuildingMemory memory) {
        return planIsland(level, center, theme, biome, random, force, memory, Optional.empty(), Optional.empty(), Planned.NOW);
    }

    /** How an island places its building, and its water, oil and lava, by the version of the mod that planned it. */
    public enum Planned {
        WITH_BUILDINGS_IN_THE_MIDDLE, SINCE_BUILDINGS_MOVE, SINCE_THE_GROUND_FITS, SINCE_LIQUIDS_STAY, SINCE_BANKS_HOLD;

        static final Planned NOW = SINCE_BANKS_HOLD;
    }

    /**
     * As above, for an island that was planned before and has to come out the same.
     *
     * @param building the pool of the rare building it got then, or an empty string for none. The chance of one follows from
     *                 the mods that are there and from the buildings that came before, and those can change while an island is
     *                 waiting to be finished
     * @param company  the pools of the small buildings that came along with it then
     * @param planned  how buildings and liquids were placed then
     */
    public static IslandPlan planIsland(ServerLevel level, BlockPos center, IslandTheme theme, Holder<Biome> biome,
                                        RandomSource random, DebugForce force, BuildingMemory memory, Optional<String> building,
                                        Optional<List<String>> company, Planned planned) {
        if (theme.bridge().isPresent()) {
            return BridgePlanner.plan(level, center, theme, theme.bridge().get(), biome, random, force);
        }
        // Pass 0: resolve the per-island config (palette/shape/variant/snow…) from the theme + matching biome override.
        final int height = force.heightAt(center.getY());
        final Resolved cfg = resolveConfig(level, height, theme, biome, random);
        final boolean useBase = cfg.useBase(); // false off the theme's home dimension — gates the home-only lava pass
        final List<OreEntry> ores = cfg.ores();
        final float snow = cfg.snow();

        // --- pass 1: solid island terrain. The buffers (block map + per-column lists the later passes read) are shared
        // across a cluster's stamps; blockMap/coreList are aliased for the ore + ladder + assembly passes still inline. ---
        final TerrainBuffers buffers = TerrainBuffers.create();
        final Map<BlockPos, BlockState> blockMap = buffers.blockMap();
        final List<BlockPos> coreList = buffers.coreList();
        ShapeBuilder.Result sh = buildTerrain(center, cfg, random, buffers);
        final int baseRadius = sh.baseRadius();
        final int topDome = sh.topDome();

        // Lava content (orthogonal to the override bands): a vein appended to the ore pass, plus the Y-banded
        // lava lakes rolled below before the normal pond.
        // The theme's lava veins/lakes are tuned for its home (overworld) dimension and would swamp a tiny adapted
        // island; an adaptation supplies its own lava (e.g. Aquatic's lava pond), so the field is home-dimension only.
        final Lava lava = useBase ? theme.lava().orElse(null) : null;
        final List<OreEntry> oreList = (lava != null && lava.veinChance() > 0f) ? withLavaVein(ores, lava) : ores;
        final boolean liquidsStay = planned.compareTo(Planned.SINCE_LIQUIDS_STAY) >= 0;
        final Optional<Set<BlockPos>> pockets = liquidsStay ? Optional.of(new LinkedHashSet<>()) : Optional.empty();
        if (!coreList.isEmpty()) {
            OrePlanner.planOres(blockMap, oreList, coreList, sh.minCoreY(), sh.maxCoreY(), pockets, random);
        }

        // Rare structures: at most one germinates in place of the usual island. Rolled here, before the pond, so a
        // flooded ruin can suppress the pond it stands in for.
        final RareStructure rare = rollRare(level, theme, biome, cfg, random, force, memory, building);

        // Water: a Y-banded lava lake (rolled first; a hit suppresses the pond) or the theme/override pond/river.
        final WaterRoll rolled = rollWater(cfg, theme, height, lava, rare, random);
        final OptionalInt wildMeteor = rollWildMeteor(theme, cfg, center);

        // Shape: only now is it certain that there is no building, and whether there is a pond. An island with a shape of its
        // own is built once more, with dice of its own, so an ordinary one comes out as it always did.
        final IslandShape shape = rollShape(level, theme, cfg, center, baseRadius, rare, rolled, wildMeteor.isPresent(), force);
        final WaterRoll wet = shape == IslandShape.ORDINARY || shape.holdsPond() && !rolled.runs() ? rolled : WaterRoll.DRY;
        final List<BlockPos> treeGround;
        if (shape == IslandShape.ORDINARY) {
            treeGround = buffers.surfaceList();
        } else {
            final RandomSource dice = RandomSource.create(center.asLong() * 0x9E3779B97F4A7C15L ^ level.getSeed() ^ shape.code().hashCode());
            final double deepShare = OrePlanner.deepShare(coreList, sh.minCoreY(), sh.maxCoreY());
            buffers.clear();
            pockets.ifPresent(Set::clear);
            final ShapeBuilder.Shaped shaped = ShapeBuilder.buildShaped(center, shape, sh, cfg.layers(), wet.pool(),
                    center.getY() - level.dimensionType().minY(), dice, buffers);
            sh = shaped.result();
            treeGround = shaped.treeGround();
            if (!coreList.isEmpty()) {
                OrePlanner.planOres(blockMap, oreList, coreList, deepShare, pockets, dice);
                if (!liquidsStay) {
                    // Lava that came to lie in a cliff would run down it.
                    blockMap.replaceAll((p, state) -> !state.getFluidState().isEmpty() && PondCarver.isOpen(blockMap, p) ? cfg.core() : state);
                }
            }
            shaped.bridge().ifPresent(bridge -> FallenTrunk.lay(buffers, treeGround, center, bridge, cfg.variant(), cfg.core()));
        }
        final Water water = planWater(buffers, cfg, theme, center, topDome, baseRadius, wet, shape != IslandShape.ORDINARY, liquidsStay, random);

        // Caves (huge islands): hollow the interior, keeping a solid skin below the surface + above the underside, and
        // roll a reachability (hidden / sinkhole / gash). Before the structure/decoration so a breach drops those columns.
        final List<GroundEntry> caveDeco = cfg.variant() != null ? cfg.variant().decoration().underside() : List.of();
        theme.caves().ifPresent(caves -> CaveCarver.carve(blockMap, buffers.surfaceList(), buffers.bottomList(),
                center, baseRadius, caves, caveDeco, shape != IslandShape.ORDINARY, random));
        if (theme.caves().isPresent() && shape != IslandShape.ORDINARY) {
            buffers.dropCrumbs();
        }

        // Meteor. The dedicated meteorite island (theme has a `meteor`) always gets one WITH a Meteorite Core (tiered).
        // Otherwise a NATURAL overworld island has a small chance (wildMeteorChance) of a WILD meteor — a sky-stone
        // globe with NO cube, the standalone way to find sky stone (the modpack disables it via config). Before the
        // structure/decoration passes so nothing grows in the crater. Inert without AE2. See MeteorPlacer.
        theme.meteor().ifPresentOrElse(
                m -> MeteorPlacer.place(blockMap, buffers.surfaceList(), center, baseRadius, m.radius().sample(random), m.coreTier(), random),
                // coreTier -1: sky-stone globe only, no Meteorite Core (no free presses from a wild meteor).
                () -> {
                    if (wildMeteor.isPresent() && shape == IslandShape.ORDINARY) {
                        MeteorPlacer.place(blockMap, buffers.surfaceList(), center, baseRadius, wildMeteor.getAsInt(), -1, wildMeteorDice(center, 2));
                    }
                });

        // Curated structure: a jigsaw building/cluster on a levelled pad (assembled later by GenerationJob), or a rare
        // structure's jigsaw + animal packs in its place.
        final Company others = company.map(pools -> Company.again(theme.rareStructures(), pools))
                .orElseGet(() -> rollCompany(level, theme, biome, cfg, rare, memory, center));
        final StructurePlan structure = planStructure(level, buffers, cfg, theme, rare, others, center, topDome, baseRadius, random, planned);
        final List<IslandPlan.JigsawSite> jigsaws = structure.jigsaws();
        final List<IslandPlan.AnimalSpawn> animals = structure.animals();

        // Decoration: the variant's trees + ground cover, then any rim waterfalls.
        final Decor decor = planDecoration(level, buffers, treeGround, structure.treeless(), cfg, center, baseRadius, wet.waterfalls(), liquidsStay, random);

        // Mobs: theme/override + variant sprinkles, plus pond/river mobs for a carved pool.
        final List<IslandPlan.MobSpawn> mobs = planMobs(cfg, theme, buffers, center, water, random);

        // Ladder shaft: punch a climbable way down through the centre to a landing far below — a "home-grown" route
        // to mining level. Applied in every dimension the seed grows in (it's structure, not biome content), and
        // carved last so it cuts cleanly through the finished terrain.
        final List<BlockPos> fluidTicks = new ArrayList<>();
        theme.ladderShaft().ifPresent(shaft -> ShaftPlanner.carve(blockMap, center, shaft, random, fluidTicks, force));

        // Standing rule: no sugar cane may be left where it would pop. The banks are planted with the pond, and any pass
        // since (meteor crater, structure pad, mangrove roots, waterfall) may have taken a cane's soil or its water.
        PondCarver.dropStranded(blockMap);

        // The same for what hangs under the island and in its caves, dripstone above all: it would come down.
        DecorationPlanner.dropLoose(blockMap);

        // Standing rule: no oil or lava may run out of the island. Anything above may have opened a place with it, also the dripstone that came down.
        pockets.ifPresent(all -> OrePlanner.shutIn(blockMap, all, cfg.core()));

        // Standing rule: no sand/gravel-type block may hang over the void. Stamp a solid base under any that would
        // (the island underside, a carved pond/cave/shaft floor). Runs last, so it sees every block any pass placed.
        supportFallingBlocks(blockMap);
        final List<BlockPlacement> blocks = sortedBlocks(blockMap);
        final List<BlockPos> hives = beeNests(blockMap);

        // Cross-dimension twin (Ruined Portal): a rolled rare structure's twin wins, else the theme's own.
        final Optional<Id> twinTheme =
                (rare != null && rare.twin().isPresent()) ? rare.twin() : theme.twin();
        // A twin-carrying island's sole jigsaw IS the Ruined-Portal frame. Force it to a fixed rotation so the frame
        // on the far side of the divide faces the SAME axis: otherwise each side gets its own position-seeded random
        // rotation, and lighting one frame forges/links a portal on that axis beside the differently-oriented twin
        // ("facing the wrong way"). The opening already sits over the island-centre anchor (the jigsaw seats the
        // `minecraft:bottom` anchor at the centre), so the centre-based 8:1 link maths lands both openings block-exact
        // in XZ; only the axis needed pinning. A fixed rotation stays matched even if a twin is nudged off the link
        // spot. Both sides are twin-flagged, so both pick up the identical rotation.
        final List<IslandPlan.JigsawSite> placedJigsaws = twinTheme.isPresent()
                ? jigsaws.stream().map(j -> j.withRotation(PORTAL_ROTATION)).toList()
                : jigsaws;
        return new IslandPlan(blocks, decor.trees(), mobs, hives, placedJigsaws, animals, random, twinTheme, fluidTicks,
                decor.scatterPositions(), snow, decor.growSpots(),
                new IslandPlan.Ground(List.copyOf(buffers.surfaceList()), List.copyOf(buffers.bottomList())),
                Optional.ofNullable(rare).map(r -> r.jigsaw().pool()), List.of(), shape);
    }

    /**
     * Which shape an island has. A shape is for an island that is about itself: not around a building, a village, a portal, a ladder
     * shaft or a meteor, nor for the tiny one that a seed makes of itself in a dimension that isn't its own. Beside a pond only the
     * shapes come that can hold one, and beside water that runs to the rim none does. What a debug seed asks for goes before the
     * water and the wild meteor: that island comes up without. Dice of its own, so that the rest of the island comes out as it would have.
     */
    private static IslandShape rollShape(ServerLevel level, IslandTheme theme, Resolved cfg, BlockPos center, int baseRadius,
                                         RareStructure rare, WaterRoll water, boolean meteor, DebugForce force) {
        final boolean byChance = force.shape().equals(DebugForce.SHAPE_BY_CHANCE);
        final IslandShape wish = byChance ? IslandShape.ORDINARY : IslandShape.of(force.shape());
        if (rare != null || !mayHaveShape(theme) || meteor && byChance
                || baseRadius < (byChance ? IslandShape.LEAST_RADIUS : IslandShape.LEAST_RADIUS_ON_REQUEST)
                || !byChance && wish == IslandShape.ORDINARY || byChance && water.runs()) {
            return IslandShape.ORDINARY;
        }
        return !byChance ? wish : IslandShape.pick(RandomSource.create(center.asLong() * 0xC2B2AE3D27D4EB4FL ^ level.getSeed()).nextFloat(),
                water.pool().isPresent());
    }

    /** Whether islands of {@code theme} come in different shapes at all. */
    public static boolean mayHaveShape(IslandTheme theme) {
        return theme.jigsaw().isEmpty() && theme.ladderShaft().isEmpty() && theme.twin().isEmpty() && theme.meteor().isEmpty()
                && theme.bridge().isEmpty() && theme.shape().clusterOffsets().isEmpty();
    }

    /**
     * The radius of the wild meteor that hits this island, if one does. Rolled from a POSITION-derived RNG (not the shared
     * stream), so the 99% of islands WITHOUT a wild meteor generate byte-identically.
     */
    private static OptionalInt rollWildMeteor(IslandTheme theme, Resolved cfg, BlockPos center) {
        final double chance = SkyseedCommonConfig.wildMeteorChance();
        if (chance <= 0 || !"minecraft:overworld".equals(cfg.dim()) || theme.meteor().isPresent() || theme.jigsaw().isPresent()
                || theme.ladderShaft().isPresent()) {
            return OptionalInt.empty();
        }
        return wildMeteorDice(center, 0).nextFloat() < chance ? OptionalInt.of(1 + wildMeteorDice(center, 1).nextInt(2)) : OptionalInt.empty();
    }

    /** The dice of a wild meteor, from which {@code taken} numbers have been drawn: whether it comes, and then how large it is. */
    private static RandomSource wildMeteorDice(BlockPos center, int taken) {
        final RandomSource wild = RandomSource.create(center.asLong() * 0x9E3779B97F4A7C15L);
        if (taken > 0) {
            wild.nextFloat();
        }
        if (taken > 1) {
            wild.nextInt(2);
        }
        return wild;
    }

    /** The per-island config resolved from the theme + the matching biome override (see {@link #resolveConfig}). */
    record Resolved(BiomeOverride ov, boolean useBase, String dim, Shape shape, List<OreEntry> ores,
                            Variant variant, BlockState surface, BlockState fill, BlockState core, float snow,
                            List<Scatter> scatter, List<BlockState> bands, int bandThickness, int baseFill) {

        ShapeBuilder.Layers layers() {
            return new ShapeBuilder.Layers(surface, fill, core, scatter, bands, bandThickness, baseFill);
        }

        /** How many waterfalls run over the rim. */
        int waterfalls() {
            return ov != null && ov.waterfalls().isPresent() ? ov.waterfalls().get() : 0;
        }
    }

    /**
     * Pass 0: resolve every per-island field from the theme and the matching biome override (each via {@link #eff}),
     * roll the variant, and turn the block ids into states. {@code useBase} is false off the theme's home dimension, so
     * an unset field falls to a neutral default rather than leaking overworld content across the portal.
     */
    static Resolved resolveConfig(ServerLevel level, int height, IslandTheme theme, Holder<Biome> biome,
                                  RandomSource random) {
        final String dim = Lookup.dimensionId(level.dimension());
        final boolean useBase = theme.baseValidIn(dim);
        final BiomeOverride ov = matchOverride(theme.biomeOverrides(), biome, height, dim, useBase);
        final Id neutralBlock = neutralBlock(dim);
        final Palette pal = theme.palette();
        final Shape shape = eff(ov, BiomeOverride::shape, useBase, theme::shape, NEUTRAL_SHAPE);
        final List<OreEntry> ores = eff(ov, BiomeOverride::ores, useBase, theme::ores, List.<OreEntry>of());
        final List<Variant> variants = eff(ov, BiomeOverride::variants, useBase, theme::variants, List.<Variant>of());
        Id fillId = eff(ov, BiomeOverride::fill, useBase, pal::fill, neutralBlock);
        Id coreId = eff(ov, BiomeOverride::core, useBase, pal::core, neutralBlock);
        final int baseFill = eff(ov, BiomeOverride::fillDepth, useBase, pal::fillDepth, 2);
        final List<GroundEntry> scatterCfg = eff(ov, BiomeOverride::surfaceScatter, useBase, pal::surfaceScatter, List.<GroundEntry>of());

        final Variant variant = pickVariant(variants, random);
        Id surfaceId = eff(ov, BiomeOverride::surface, useBase, pal::surface, neutralBlock);
        if (variant != null) {
            // A variant can re-skin the whole body, not just the surface (e.g. a stony island rolling diorite/granite).
            if (variant.surfaceOverride().isPresent()) surfaceId = variant.surfaceOverride().get();
            if (variant.fillOverride().isPresent()) fillId = variant.fillOverride().get();
            if (variant.coreOverride().isPresent()) coreId = variant.coreOverride().get();
        }
        final BlockState surface = resolveBlock(surfaceId, Blocks.GRASS_BLOCK).defaultBlockState();
        final BlockState fill = resolveBlock(fillId, Blocks.DIRT).defaultBlockState();
        final BlockState core = resolveBlock(coreId, Blocks.STONE).defaultBlockState();
        final float snow = variant != null && variant.snow().isPresent() ? variant.snow().get()
                : eff(ov, BiomeOverride::snow, useBase, pal::snow, 0f);
        final List<Scatter> scatter = resolveScatter(scatterCfg);
        final List<BlockState> bands = resolveBands(
                eff(ov, BiomeOverride::fillBands, useBase, pal::fillBands, List.<Id>of()));
        final int bandThickness = Math.max(1, pal.bandThickness());
        return new Resolved(ov, useBase, dim, shape, ores, variant, surface, fill, core, snow, scatter, bands,
                bandThickness, baseFill);
    }

    /** What an island is made of in a dimension that isn't the theme's own, unless the override says otherwise. */
    static Id neutralBlock(String dim) {
        return Id.of(Id.of(dim).path().equals("the_end") ? "minecraft:end_stone" : "minecraft:netherrack");
    }

    /**
     * Pass 1: stamp the island body into {@code buffers}. A ring cluster ({@code cluster_offsets} set) stamps the shape
     * at each offset and leaves the centre void; a normal island stamps once at the centre. The first stamp gives the
     * shape {@link ShapeBuilder.Result} (rolled radius/dome + core Y-range) the later passes reuse.
     */
    private static ShapeBuilder.Result buildTerrain(BlockPos center, Resolved cfg, RandomSource random,
                                                    TerrainBuffers buffers) {
        final List<BlockPos> clusterOffsets = cfg.shape().clusterOffsets();
        final BlockPos firstCentre = clusterOffsets.isEmpty() ? center
                : center.offset(clusterOffsets.get(0).getX(), 0, clusterOffsets.get(0).getZ());
        final ShapeBuilder.Result sh = ShapeBuilder.build(firstCentre, cfg.shape(), cfg.surface(), cfg.fill(),
                cfg.core(), cfg.scatter(), cfg.bands(), cfg.bandThickness(), cfg.baseFill(), random, buffers);
        for (int k = 1; k < clusterOffsets.size(); k++) {
            final BlockPos off = clusterOffsets.get(k);
            ShapeBuilder.build(center.offset(off.getX(), 0, off.getZ()), cfg.shape(), cfg.surface(), cfg.fill(),
                    cfg.core(), cfg.scatter(), cfg.bands(), cfg.bandThickness(), cfg.baseFill(), random, buffers);
        }
        return sh;
    }

    /**
     * Roll for a rare structure that germinates in place of the usual island. Two models: a
     * theme that declares a {@code rare_structure_chance} uses {@link #rollWeighted} (one per-seed gate, then a weighted
     * pick); one that doesn't uses {@link #rollLegacy} (the first whose own chance hits — kept byte-identical for the
     * unmigrated Nether/End themes). Gated to the theme's home dimension unless the structure names its own. The player's
     * setting ({@link DebugForce#rareBuildings}) makes either chance larger or smaller. Which building it is also depends on
     * the ones that came before ({@code memory}); whether one comes doesn't. An island that was planned before gets the
     * building it had ({@code before}).
     */
    private static RareStructure rollRare(ServerLevel level, IslandTheme theme, Holder<Biome> biome, Resolved cfg,
                                          RandomSource random, DebugForce force, BuildingMemory memory,
                                          Optional<String> before) {
        final List<RareStructure> declared = theme.rareStructures();
        final int forcedRare = force.rareIndex();
        // A debug seed can force a specific rare structure (bypassing the gate + dimension/biome/mod gates entirely).
        if (forcedRare >= 0 && forcedRare < declared.size()) {
            return declared.get(forcedRare);
        }
        if (forcedRare == DebugForce.NO_BUILDING) {
            return null;
        }
        final Optional<Float> gate = theme.rareStructureChance();
        return gate.isPresent()
                ? rollWeighted(level, declared, biome, cfg, random, force, gate.get(), theme.smallBuildings().isPresent(), memory, before)
                : rollLegacy(level, declared, biome, cfg, random, force, memory, before);
    }

    /**
     * Legacy per-entry model: the first rare whose own {@code chance} hits. Used by any theme that declares no
     * {@code rare_structure_chance} (the Nether/End themes + anything unmigrated), so their generation is byte-identical
     * to before the weighted-gate model landed. Consumes one RNG roll per candidate up to the hit. If the hit is the building
     * that came last, the first other one that can come here takes its place.
     */
    private static RareStructure rollLegacy(ServerLevel level, List<RareStructure> rares, Holder<Biome> biome,
                                            Resolved cfg, RandomSource random, DebugForce force, BuildingMemory memory,
                                            Optional<String> before) {
        for (final RareStructure rs : rares) {
            // The eligibility gate (dimension/biome/mod/pool) is checked BEFORE the chance roll, so an absent-pool or
            // absent-mod rare consumes no RNG — the same inert tolerance the theme system gives an unknown block id.
            if (eligible(level, rs, biome, cfg.dim(), cfg.useBase()) && random.nextFloat() < force.rareChance(rs.chance())) {
                if (before.isPresent()) {
                    return named(rares, before.get());
                }
                return memory.rested(rs.jigsaw().pool()) > 0f ? rs : rares.stream()
                        .filter(other -> other.chance() > 0f && memory.rested(other.jigsaw().pool()) > 0f
                                && eligible(level, other, biome, cfg.dim(), cfg.useBase())).findFirst().orElse(rs);
            }
        }
        return null;
    }

    /**
     * Weighted-gate model: one per-seed roll against {@link #buildingChance} and the
     * player's setting, then a pick among the eligible candidates weighted by {@code weight} and by how long ago each of them
     * came ({@link BuildingMemory#choose}). To hold the
     * inert-without-the-mod / determinism-parity invariant, the gate float is drawn whenever the theme <em>declares</em>
     * rares (not per eligibility), and on a hit exactly one selection float is drawn regardless of how many candidates are
     * eligible — so an absent mod changes only which structure is picked, never the RNG stream. Zero eligible on a hit →
     * nothing (it "would have" been there w/ the mod).
     */
    private static RareStructure rollWeighted(ServerLevel level, List<RareStructure> rares, Holder<Biome> biome,
                                              Resolved cfg, RandomSource random, DebugForce force, float gate,
                                              boolean sizeFirst, BuildingMemory memory, Optional<String> before) {
        if (rares.isEmpty()) {
            return null;
        }
        final float roll = random.nextFloat();
        final List<RareStructure> candidates = rares.stream()
                .filter(rs -> eligible(level, rs, biome, cfg.dim(), cfg.useBase())).toList();
        if (before.map(String::isEmpty).orElse(roll >= force.rareChance(buildingChance(gate, candidates)))) {
            return null;
        }
        final float pick = random.nextFloat(); // drawn on every hit → constant RNG cost, mod-independent
        if (before.isPresent()) {
            return named(rares, before.get());
        }
        final int chosen = memory.choose(candidates, rs -> Math.max(1, rs.weight()), sizeFirst, pick);
        return chosen < 0 ? null : candidates.get(chosen); // null: no eligible candidate
    }

    /** The small buildings that come along with {@code rare}: only on an island whose file says how many there are together. */
    private static Company rollCompany(ServerLevel level, IslandTheme theme, Holder<Biome> biome, Resolved cfg, RareStructure rare,
                                       BuildingMemory memory, BlockPos center) {
        if (rare == null || theme.smallBuildings().isEmpty()) {
            return Company.NONE;
        }
        return Company.of(rare, theme.smallBuildings().get(), theme.rareStructures().stream()
                .filter(rs -> eligible(level, rs, biome, cfg.dim(), cfg.useBase())).toList(), memory, IslandDice.at(level, center, "company"));
    }

    /** The one of {@code rares} with this pool, or null if it isn't there any more. */
    private static RareStructure named(List<RareStructure> rares, String pool) {
        return rares.stream().filter(rs -> rs.jigsaw().pool().value().equals(pool)).findFirst().orElse(null);
    }

    /**
     * The chance that a building comes: {@link #CHANCE_PER_BUILDING} for every different one that can come here, but never
     * below the theme's own {@code rare_structure_chance} and never above {@link #MOST_BUILDINGS} (SURPRISEPLAN part B). So
     * a new building hardly makes the others rarer. A theme that asks for more than that itself gets what it asks for.
     */
    public static float buildingChance(float least, List<RareStructure> candidates) {
        final long different = candidates.stream().map(rs -> rs.jigsaw().pool()).distinct().count();
        return Math.max(least, Math.min(MOST_BUILDINGS, CHANCE_PER_BUILDING * different));
    }

    /** The chance of a building on an island of {@code theme} in this biome, for a theme with a {@code rare_structure_chance}. */
    public static float buildingChance(ServerLevel level, IslandTheme theme, Holder<Biome> biome) {
        final String dim = Lookup.dimensionId(level.dimension());
        return buildingChance(theme.rareStructureChance().orElse(0f), theme.rareStructures().stream()
                .filter(rs -> eligible(level, rs, biome, dim, theme.baseValidIn(dim))).toList());
    }

    /**
     * Whether a rare structure may germinate here: right dimension, matching biome, required mods present, and its
     * jigsaw pool registered — all checked BEFORE any RNG so an absent pool/mod costs no roll (inert-without-the-mod).
     */
    private static boolean eligible(ServerLevel level, RareStructure rs, Holder<Biome> biome, String dim, boolean useBase) {
        return rs.rollsIn(dim, useBase) && rs.matchesBiome(biome) && rs.requiresPresent()
                && Lookup.hasTemplatePool(level.registryAccess(), rs.jigsaw().pool());
    }

    /**
     * Guarantee that every sand/gravel-type block has a solid block directly beneath it, so none falls off the
     * island's underside or into a carved pocket. Any gravity block sitting over air/void gets its natural base
     * stamped under it (sand → sandstone, red sand → red sandstone, gravel → stone). Only the bottom of a stack is
     * unsupported (the block above it rests on the one below), so exactly that cell gets a base. Placement is
     * bottom-up ({@link #sortedBlocks}), so the base lands before the block it holds — nothing falls mid-grow.
     */
    static void supportFallingBlocks(Map<BlockPos, BlockState> blockMap) {
        final List<BlockPos> unsupported = new ArrayList<>();
        for (final Map.Entry<BlockPos, BlockState> e : blockMap.entrySet()) {
            if (!isFallingType(e.getValue())) continue;
            final BlockState under = blockMap.get(e.getKey().below());
            if (under == null || under.isAir()) unsupported.add(e.getKey());
        }
        for (final BlockPos p : unsupported) {
            blockMap.put(p.below(), supportFor(blockMap.get(p)));
        }
    }

    /** A gravity-affected terrain block (falls when the cell below is empty), also the sand of other mods. */
    private static boolean isFallingType(BlockState s) {
        return s.getBlock() instanceof Fallable
                && (s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.SUSPICIOUS_GRAVEL));
    }

    /** The solid base to stamp under a falling block: its own sandstone if it has one, else an ordinary one, and stone for gravel. */
    private static BlockState supportFor(BlockState s) {
        if (!s.is(BlockTags.SAND)) return Blocks.STONE.defaultBlockState();
        final Id sand = Id.of(Lookup.blockId(s.getBlock()));
        final Id own = Id.of(sand.value() + "stone");
        if (Lookup.hasBlock(own)) return Lookup.blockState(own);
        return (sand.path().startsWith("red_") || sand.path().contains("_red_") ? Blocks.RED_SANDSTONE : Blocks.SANDSTONE).defaultBlockState();
    }

    /** Materialise the block map into the plan's placement list, sorted bottom-up so the grow-in animation rises. */
    private static List<BlockPlacement> sortedBlocks(Map<BlockPos, BlockState> blockMap) {
        final List<BlockPlacement> blocks = new ArrayList<>(blockMap.size());
        for (final Map.Entry<BlockPos, BlockState> e : blockMap.entrySet()) {
            blocks.add(new BlockPlacement(e.getKey(), e.getValue()));
        }
        blocks.sort(Comparator.comparingInt(bp -> bp.pos().getY()));
        return blocks;
    }

    /** The positions of every bee nest/hive in the block map (populated with bees once placed in the world). */
    private static List<BlockPos> beeNests(Map<BlockPos, BlockState> blockMap) {
        final List<BlockPos> hives = new ArrayList<>();
        for (final Map.Entry<BlockPos, BlockState> e : blockMap.entrySet()) {
            if (e.getValue().is(Blocks.BEE_NEST) || e.getValue().is(Blocks.BEEHIVE)) {
                hives.add(e.getKey());
            }
        }
        return hives;
    }

    /**
     * What water or lava an island gets, before any of it is dug.
     *
     * @param lake the lava lake that takes the place of the pond
     * @param pond the pond or the river
     * @param waterfalls how many waterfalls run over the rim
     */
    private record WaterRoll(Optional<Pond> lake, Optional<Pond> pond, int waterfalls) {
        static final WaterRoll DRY = new WaterRoll(Optional.empty(), Optional.empty(), 0);

        /** Whether some of it runs to the rim. */
        boolean runs() {
            return waterfalls > 0 || pond.filter(Pond::isRiver).isPresent();
        }

        /** The pool in the middle, of water or lava. */
        Optional<Pond> pool() {
            return lake.or(() -> pond);
        }
    }

    /**
     * Roll for the island's water. A rare structure that suppresses the pond gets none. After a lava lake the dice of the pond are
     * still rolled, by {@link #planWater}.
     */
    private static WaterRoll rollWater(Resolved cfg, IslandTheme theme, int height, Lava lava, RareStructure rare, RandomSource random) {
        final boolean suppressed = rare != null && rare.suppressPond();
        // Only the first matching height band rolls.
        final Optional<Pond> lake = lava == null || suppressed ? Optional.empty()
                : lava.lakes().stream().filter(lk -> lk.matches(height)).findFirst().filter(lk -> random.nextFloat() < lk.chance())
                        .map(Lava.Lake::toPond);
        final Optional<Pond> pond = lake.isPresent() ? Optional.empty() : rollPond(cfg, theme, random).filter(p -> !suppressed)
                .map(p -> rare == null ? p : rare.pondRadius().map(p::noLargerThan).orElse(p));
        // The waterfalls are the water of the pond, so an island that could have one and hasn't got it stays dry.
        return new WaterRoll(lake, pond, pond.isPresent() || pondOf(cfg, theme).isEmpty() ? cfg.waterfalls() : 0);
    }

    private static Optional<Pond> rollPond(Resolved cfg, IslandTheme theme, RandomSource random) {
        return rollWaterFeature(pondOf(cfg, theme), random);
    }

    /** The pond that such an island can have. */
    private static Optional<Pond> pondOf(Resolved cfg, IslandTheme theme) {
        return cfg.ov() != null && cfg.ov().pond().isPresent() ? cfg.ov().pond() : cfg.useBase() ? theme.pond() : Optional.empty();
    }

    /** The carved water the mob pass needs: the resolved pond config + its carved columns + the water surface Y. */
    private record Water(Optional<Pond> pondCfg, Set<Long> pondColumns, int pondSurfaceY) {}

    /**
     * Carve the island's water. A Y-banded lava lake (home dimension only) rolls first and, on a hit, carves a lava pool
     * and suppresses the water pond — so a sub-zero Aquatic comes up with a lava lake, not a pond. Otherwise the
     * theme/override pond (or river) is carved, contained and dressed. {@link #rollWater} has said which of them comes.
     * Returns what the later mob pass needs to seed pond/river mobs.
     *
     * @param closed     whether nothing may run over the edge of the island
     * @param onlyWater  whether nothing but water may
     */
    private static Water planWater(TerrainBuffers buffers, Resolved cfg, IslandTheme theme, BlockPos center, int topDome, int baseRadius,
                                   WaterRoll rolled, boolean closed, boolean onlyWater, RandomSource random) {
        final Map<BlockPos, BlockState> blockMap = buffers.blockMap();
        final List<BlockPos> surfaceList = buffers.surfaceList();
        if (rolled.lake().isPresent()) {
            final Pond pool = rolled.lake().get();
            final int lakeY = PondCarver.pondWaterY(center, topDome, baseRadius, pool);
            final int lakeBottom = lakeY - Math.max(0, pool.depth() - 1);
            final BlockState lavaState = resolveBlock(pool.block(), Blocks.LAVA).defaultBlockState();
            final Set<Long> carved = PondCarver.carvePond(blockMap, surfaceList, center, topDome, lakeY, baseRadius, pool, lavaState, random);
            PondCarver.containPond(blockMap, surfaceList, center, lakeY, lakeBottom, cfg.surface(), cfg.fill(), carved, random, false);
            if (closed || onlyWater) {
                PondCarver.closeRim(blockMap, surfaceList, center, lakeY, cfg.surface(), cfg.fill(), carved);
            }
            // The pond would have come if the lake hadn't: roll its dice too, so that the rest of the island stays the same.
            rollPond(cfg, theme, random);
        }

        final Set<Long> pondColumns = new HashSet<>();
        int pondSurfaceY = center.getY();
        if (rolled.pond().isPresent()) {
            final Pond pond = rolled.pond().get();
            // Ponds sit flush with the surface; rivers cut a channel down through it.
            final int waterY = pond.isRiver() ? center.getY() : PondCarver.pondWaterY(center, topDome, baseRadius, pond);
            pondSurfaceY = waterY;
            final int bottomY = waterY - Math.max(0, pond.depth() - 1);
            final BlockState pondWater = resolveBlock(pond.block(), Blocks.WATER).defaultBlockState();
            Set<Long> carved = PondCarver.carvePond(blockMap, surfaceList, center, topDome, waterY, baseRadius, pond, pondWater, random);
            // Wall up any open edge to the water surface (a containing ring) and dress the bed/shore with
            // sand/clay/gravel — before decorations, so cane and lily pads sit on contained ground.
            PondCarver.containPond(blockMap, surfaceList, center, waterY, bottomY, cfg.surface(), cfg.fill(), carved, random,
                    pond.isRiver() || pond.contained());
            if (closed || onlyWater && !pondWater.is(Blocks.WATER)) {
                carved = PondCarver.closeRim(blockMap, surfaceList, center, waterY, cfg.surface(), cfg.fill(), carved);
            }
            // Soften the banks (steep / sloped / mixed per island) so a sheer channel can become a gentle shore.
            PondCarver.terraceBanks(blockMap, surfaceList, center, waterY, carved, cfg.surface(), random, pond.isRiver());
            PondCarver.placePondPlants(blockMap, center, waterY, pond, carved, random);
            PondCarver.placePondBanks(blockMap, surfaceList, center, pond, carved, random);
            pondColumns.addAll(carved);
        }
        return new Water(rolled.pond(), pondColumns, pondSurfaceY);
    }

    /**
     * Roll a theme/override pond's optional water feature. A pond with {@code chance < 1} is carved only that often (a
     * miss returns empty — the island comes up dry, and more wooded since it over-plants trees); when it also carries a
     * {@code river} alternative, a hit is a 50/50 pick between the two ({@code chance 0.5} + a river = 25% pond / 25%
     * river / 50% dry). A plain pond (chance 1, no river) returns unchanged WITHOUT consuming {@code random}, so every
     * existing theme stays byte-identical.
     */
    private static Optional<Pond> rollWaterFeature(Optional<Pond> pondCfg, RandomSource random) {
        if (pondCfg.isEmpty()) {
            return pondCfg;
        }
        final Pond p = pondCfg.get();
        if (p.chance() >= 1.0f && p.river().isEmpty()) {
            return pondCfg;
        }
        if (random.nextFloat() >= p.chance()) {
            return Optional.empty();
        }
        if (p.river().isPresent() && random.nextBoolean()) {
            return p.river();
        }
        return pondCfg;
    }

    /** The curated structure pass's output: the jigsaw site(s) to assemble and any guaranteed animal spawns. */
    private record StructurePlan(List<IslandPlan.JigsawSite> jigsaws, List<IslandPlan.AnimalSpawn> animals, Set<Long> treeless) {}

    /**
     * Curated structure: level a pad and reserve a jigsaw building (or cluster) somewhere on the island, assembled later
     * by {@link GenerationJob}. {@link BuildingSpot} chooses where. A village, a portal and whatever shares its island with
     * a ladder shaft always stand in the middle. A rolled rare structure replaces the theme's jigsaw + animal packs;
     * otherwise a matching biome override may swap the jigsaw build. The shop/lot cap is rolled here from the island RNG so
     * it's reproducible. After that {@code company} comes, where there is room for it.
     */
    private static StructurePlan planStructure(ServerLevel level, TerrainBuffers buffers, Resolved cfg,
                                               IslandTheme theme, RareStructure rare, Company company, BlockPos center, int topDome,
                                               int baseRadius, RandomSource random, Planned planned) {
        final List<IslandPlan.JigsawSite> jigsaws = new ArrayList<>();
        final List<IslandPlan.AnimalSpawn> animals = new ArrayList<>();
        final Set<Long> treeless = new HashSet<>();
        final JigsawConfig jcBase = (cfg.ov() != null && cfg.ov().jigsaw().isPresent()) ? cfg.ov().jigsaw().get()
                : theme.jigsaw().orElse(null);
        final JigsawConfig jcRaw = rare != null ? rare.jigsaw() : jcBase;
        final JigsawConfig jc = jcRaw != null ? dimensionVariant(level, jcRaw) : null;
        final List<AnimalPack> animalPacks = rare != null ? rare.mobs() : theme.animals();
        if (jc != null) {
            // The cap: a fixed cap_count, or — when cap_min is set below it — a target rolled in [cap_min, cap_count] now, so a
            // trade post lands a reproducible-but-varied 2–4 shops.
            final int cap = jc.capMin() > 0 && jc.capMin() < jc.capCount()
                    ? jc.capMin() + random.nextInt(jc.capCount() - jc.capMin() + 1)
                    : jc.capCount();
            // JigsawPlacement lands the start piece's anchor block at origin.y - 1, so it starts one above the pad to seat the
            // floor flush on it; `sink` buries it further. A stilted (bayou) build seats stilt_height blocks ABOVE the pad, so
            // its floors clear the swamp water and PathSurfacer.supportStilts can hang the legs down to the bed.
            final BlockPos middle = center.above(topDome);
            final IslandPlan.JigsawSite inTheMiddle = inTheMiddle(jc, middle, cap);
            // Both sides of a portal have to line up, and a ladder shaft comes up in the middle.
            final boolean anywhere = planned != Planned.WITH_BUILDINGS_IN_THE_MIDDLE && BuildingSpot.mayMove(jc) && theme.ladderShaft().isEmpty() && theme.twin().isEmpty()
                    && (rare == null || rare.twin().isEmpty()) && cfg.shape().clusterOffsets().isEmpty();
            // Dice of its own, so that the rest of the island comes out the same wherever the building stands.
            final BlockPos move = !anywhere ? BlockPos.ZERO : BuildingSpot.choose(level, buffers, inTheMiddle, middle.getY(),
                    RandomSource.create(center.asLong() * 0x9E3779B97F4A7C15L ^ jc.pool().value().hashCode()));
            final BlockPos spot = middle.offset(move);
            final IslandPlan.JigsawSite site = inTheMiddle.at(inTheMiddle.origin().offset(move));
            treeless.addAll(makeGround(level, buffers, cfg, jc, site, spot, theme.twin().isPresent() || rare != null && rare.twin().isPresent(),
                    center, baseRadius, planned, IslandDice.at(level, center, "ground")));
            jigsaws.add(site);
            // An Animal Island (or a rare structure's mobs): roll one weighted pack onto the pad, a block above its floor.
            if (!animalPacks.isEmpty()) {
                MobPlanner.rollAnimals(animalPacks, spot, animals, random);
            }
            final List<BuildingSpot.Plot> taken = new ArrayList<>(List.of(new BuildingSpot.Plot(spot, jc.pad())));
            for (final RareStructure other : company.choices()) {
                if (taken.size() > company.most()) {
                    break;
                }
                // Dice of its own, so that it comes out the same whoever was tried before it.
                final RandomSource dice = IslandDice.at(level, center, other.jigsaw().pool().value());
                final IslandPlan.JigsawSite there = inTheMiddle(other.jigsaw(), middle, other.jigsaw().capCount());
                BuildingSpot.besides(level, buffers, there, middle.getY(), taken, dice).ifPresent(away -> {
                    final BlockPos place = middle.offset(away);
                    final IslandPlan.JigsawSite built = there.at(there.origin().offset(away));
                    treeless.addAll(makeGround(level, buffers, cfg, other.jigsaw(), built, place, false, center, baseRadius, planned, dice));
                    jigsaws.add(built);
                    MobPlanner.rollAnimals(other.mobs(), place, animals, dice);
                    taken.add(new BuildingSpot.Plot(place, other.jigsaw().pad()));
                });
            }
        }
        return new StructurePlan(jigsaws, animals, treeless);
    }

    private static IslandPlan.JigsawSite inTheMiddle(JigsawConfig jc, BlockPos middle, int cap) {
        return new IslandPlan.JigsawSite(jc.pool(), jc.target(), jc.depth(), jc.pad(),
                jc.ironGolems(), middle.above(1 - jc.sink() + jc.stiltHeight()), jc.reach(), jc.capPrefix(), cap, jc.capFiller(),
                jc.centerpiece(), jc.trestles(), jc.stiltHeight(), jc.traps(), Optional.empty(), jc.pillars(), jc.layout());
    }

    /**
     * The ground for one building: rock around it if it lies in the ground, and a level plot.
     *
     * @param portal whether it faces a way that isn't known yet, because the other side of a portal decides that
     * @return the columns where no tree may stand
     */
    private static Set<Long> makeGround(ServerLevel level, TerrainBuffers buffers, Resolved cfg, JigsawConfig jc, IslandPlan.JigsawSite site, BlockPos spot,
                                        boolean portal, BlockPos center, int baseRadius, Planned planned, RandomSource dice) {
        final Set<Long> treeless = new HashSet<>();
        final int gy = spot.getY();
        // A building in the ground that asks for it gets rock on all sides. Before the pad: what the pad has to fill up
        // is all one kind of block, and it would show in a cliff.
        final Optional<RockCasing> casing = jc.encase() <= 0 ? Optional.empty() : Optional.of(new RockCasing(buffers,
                Footprint.of(level, site).room(), gy, jc.encase(), new RockCasing.Rock(cfg.surface(), cfg.fill(), cfg.core(),
                cfg.baseFill(), cfg.bands(), cfg.bandThickness())));
        casing.ifPresent(RockCasing::grow);
        // A stilted (bayou) build skips the levelled pad entirely — no solid "footing" disc under the centre that
        // would displace the swamp water; the village stands on stilts over the open pond instead. But it must still
        // drop the island's surface decoration: the village is LIFTED, so a tree/plant rooted on the surface below
        // would grow straight up into a house (killing its villager). Clear every surface column on the island so no
        // trees/ground cover/ambient mobs are planned under the elevated village (the pond banks are already placed).
        // Everything else levels a pad.
        if (jc.stiltHeight() > 0) {
            final int clear2 = (baseRadius + 2) * (baseRadius + 2);
            buffers.surfaceList().removeIf(pp -> {
                final int dx = pp.getX() - center.getX(), dz = pp.getZ() - center.getZ();
                return dx * dx + dz * dz <= clear2;
            });
        } else {
            // Normally the pad levels at the island surface (gy) and `sink` buries the structure below it (a temple
            // hidden under the sand). But a reused MOD structure with an open courtyard doesn't carve its own air, so
            // sinking it would fill that courtyard with the pad's surface layer. `excavate` instead drops the whole
            // pad to the sunk floor level, setting the structure into the ground with its interior left clear.
            final int padY = jc.excavate() ? gy - jc.sink() : gy;
            if (planned.compareTo(Planned.SINCE_THE_GROUND_FITS) < 0) {
                Groundwork.layRound(buffers, spot, padY, jc.pad(), cfg.surface(), cfg.fill());
            } else {
                // A village's lanes bring their own ground, and which way a portal faces isn't known yet.
                final boolean round = jc.reach() > 0 || jc.excavate() || jc.pad() == 0 || portal;
                treeless.addAll(Groundwork.lay(buffers, spot, padY, jc, round ? List.of() : Footprint.of(level, site).pieces(),
                        round ? Optional.empty() : Groundwork.Front.of(level, site, jc.front()), cfg.surface(), cfg.fill(),
                        level.dimension() == Level.NETHER, planned.compareTo(Planned.SINCE_BANKS_HOLD) >= 0, dice));
            }
        }
        casing.ifPresent(c -> c.cover(cfg.scatter(), RandomSource.create(spot.asLong())));
        return treeless;
    }

    /** The decoration pass's output: the planned trees, the surface-scatter positions reserved from later passes, and
     *  any bonemeal grow-spots (crops to advance to a varied stage after the island lands). */
    private record Decor(List<TreeSite> trees, Set<BlockPos> scatterPositions, List<IslandPlan.GrowSpot> growSpots) {}

    /**
     * Decoration: the rolled variant's trees + ground cover (placed before water-side passes have run their course), then
     * any rim waterfalls. Both are no-ops when the variant/override doesn't ask for them. On an island with a shape of its own,
     * trees only stand on {@code treeGround}, and no water runs over the edge.
     */
    private static Decor planDecoration(ServerLevel level, TerrainBuffers buffers, List<BlockPos> treeGround, Set<Long> treeless,
                                        Resolved cfg, BlockPos center, int baseRadius, int waterfalls, boolean atTheEdge, RandomSource random) {
        final List<TreeSite> trees = new ArrayList<>();
        final Set<BlockPos> scatterPositions = new HashSet<>();
        final List<IslandPlan.GrowSpot> growSpots = new ArrayList<>();
        if (cfg.variant() != null) {
            if (treeGround != buffers.surfaceList()) {
                treeGround.retainAll(Set.copyOf(buffers.surfaceList())); // where the ground is still as it was
            }
            final List<BlockPos> forTrees = treeGround.isEmpty() ? buffers.surfaceList() : treeGround;
            DecorationPlanner.planDecoration(level, buffers.blockMap(), trees, buffers.surfaceList(), treeless.isEmpty() ? forTrees
                    : forTrees.stream().filter(p -> !treeless.contains(Groundwork.column(p.getX(), p.getZ()))).toList(), buffers.bottomList(), cfg.variant().decoration(), scatterPositions, growSpots, random);
        }
        // Waterfalls: short static cascades off the rim (block placements, no flow physics).
        if (waterfalls > 0 && atTheEdge) {
            final Set<BlockPos> taken = trees.stream().map(tree -> tree.pos().below()).collect(Collectors.toSet());
            DecorationPlanner.placeWaterfalls(buffers.blockMap(), buffers.surfaceList().stream().filter(p -> !taken.contains(p)
                    && !treeless.contains(Groundwork.column(p.getX(), p.getZ()))).toList(), waterfalls, random);
        } else if (waterfalls > 0) {
            DecorationPlanner.placeWaterfallsAnywhere(buffers.blockMap(), buffers.surfaceList(), center, baseRadius, waterfalls, random);
        }
        return new Decor(trees, scatterPositions, growSpots);
    }

    /**
     * Mobs: the theme/override sprinkles plus any variant-specific ones, then pond/river mobs for a carved pool. Spawned
     * (by {@link GenerationJob}) once the island lands.
     */
    private static List<IslandPlan.MobSpawn> planMobs(Resolved cfg, IslandTheme theme, TerrainBuffers buffers,
                                                      BlockPos center, Water water, RandomSource random) {
        final List<MobEntry> mobCfg = new ArrayList<>(
                eff(cfg.ov(), BiomeOverride::mobs, cfg.useBase(), theme::mobs, List.<MobEntry>of()));
        if (cfg.variant() != null) {
            mobCfg.addAll(cfg.variant().decoration().mobs());
        }
        final List<IslandPlan.MobSpawn> mobs = new ArrayList<>(MobPlanner.planMobs(mobCfg, buffers.surfaceList(), random));
        if (water.pondCfg().isPresent() && !water.pondColumns().isEmpty()) {
            mobs.addAll(MobPlanner.planPondMobs(buffers.blockMap(), center, water.pondSurfaceY(), water.pondCfg().get(),
                    water.pondColumns(), random));
        }
        return mobs;
    }

    /**
     * The effective value of one per-island field: the matching biome override's value when it sets that field, else
     * the base theme's value when the base config is valid in this dimension ({@code useBase}), else a dimension-neutral
     * default — so a foreign-dimension override is a complete spec and never inherits overworld content. The single
     * place planIsland's per-field "override over base over neutral" resolution lives (one call per overridable field).
     */
    static <T> T eff(BiomeOverride ov, Function<BiomeOverride, Optional<T>> field,
                     boolean useBase, Supplier<T> base, T neutral) {
        final Optional<T> overridden = ov != null ? field.apply(ov) : Optional.empty();
        return overridden.orElseGet(() -> useBase ? base.get() : neutral);
    }

    /** The ore list with a one-off lava vein appended (rolled last, so it doesn't shift the real ores' RNG). */
    private static List<OreEntry> withLavaVein(List<OreEntry> ores, Lava lava) {
        final List<OreEntry> out = new ArrayList<>(ores);
        out.add(new OreEntry(Id.of("minecraft:lava"), lava.veinChance(),
                new IntRange(1, 1), lava.veinSize(), OreDepth.CORE));
        return out;
    }

    /** @return the first override matching {@code biome}/{@code y}, or {@code null} if none match (use the base theme). */
    private static BiomeOverride matchOverride(List<BiomeOverride> overrides, Holder<Biome> biome, int y,
                                               String dim, boolean baseValidHere) {
        for (BiomeOverride o : overrides) {
            if (canMatch(o, baseValidHere) && o.matches(biome, y, dim)) {
                return o;
            }
        }
        return null;
    }

    /**
     * A non-dimensioned override belongs to the base config's home dimension(s); it must not leak into a foreign dimension
     * (e.g. an overworld biome tweak applying to a seed thrown in the Nether). Only dimension-keyed overrides for the
     * current dimension are eligible there.
     */
    static boolean canMatch(BiomeOverride override, boolean baseValidHere) {
        return baseValidHere || override.dimension().isPresent();
    }

    /**
     * Whether {@code theme} can grow an island in dimension {@code dim} at {@code biome}/{@code y}: true if the base
     * config is declared for {@code dim}, or a dimension-keyed override for {@code dim} matches here. False means the
     * seed must <em>fizzle</em> — it has no implementation for this dimension and must not fall back to the foreign
     * base form (e.g. an overworld seed thrown in the Nether). See {@code IslandSeedEntity}.
     */
    public static boolean formValidFor(IslandTheme theme, Holder<Biome> biome, int y, String dim) {
        if (theme.fizzlesIn(biome)) {
            return false; // a hard biome exclusion (e.g. bastions never form in the basalt deltas)
        }
        if (theme.baseValidIn(dim)) {
            return true;
        }
        return matchOverride(theme.biomeOverrides(), biome, y, dim, false) != null;
    }

    /**
     * In the Nether, prefer a {@code <pool>_nether} variant of a theme's jigsaw pool if one is registered — so e.g.
     * the Ruined Portal places its no-goodies Nether frame ({@code skyseed:ruined_portal/portal_nether}) instead of
     * the Overworld treasure version. A general convention: any structure can ship a Nether variant by providing the
     * suffixed template pool.
     */
    private static JigsawConfig dimensionVariant(ServerLevel level, JigsawConfig jc) {
        if (level.dimension() != Level.NETHER) {
            return jc;
        }
        final Id netherPool = Id.of(jc.pool().namespace() + ":" + jc.pool().path() + "_nether");
        if (Lookup.hasTemplatePool(level.registryAccess(), netherPool)) {
            return jc.withPool(netherPool);
        }
        return jc;
    }

    private static List<Scatter> resolveScatter(List<GroundEntry> cfg) {
        if (cfg.isEmpty()) {
            return List.of();
        }
        List<Scatter> out = new ArrayList<>(cfg.size());
        for (GroundEntry g : cfg) {
            if (Lookup.hasBlock(g.block())) {
                out.add(new Scatter(Lookup.blockState(g.block()), g.chance(), g.strips()));
            } else {
                MissingContent.say("surface_scatter block", g.block(), "skipping");
            }
        }
        return out;
    }

    private static List<BlockState> resolveBands(List<Id> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        List<BlockState> out = new ArrayList<>(ids.size());
        for (Id id : ids) {
            if (Lookup.hasBlock(id)) {
                out.add(Lookup.blockState(id));
            } else {
                MissingContent.say("fill_bands block", id, "skipping");
            }
        }
        return out;
    }

    /** @return a weighted-random variant, or {@code null} if the theme has no variants. */
    private static Variant pickVariant(List<Variant> variants, RandomSource random) {
        if (variants.isEmpty()) {
            return null;
        }
        int total = 0;
        for (Variant v : variants) {
            total += Math.max(0, v.weight());
        }
        if (total <= 0) {
            return variants.get(random.nextInt(variants.size()));
        }
        int roll = random.nextInt(total);
        for (Variant v : variants) {
            roll -= Math.max(0, v.weight());
            if (roll < 0) {
                return v;
            }
        }
        return variants.get(variants.size() - 1);
    }

    private static Block resolveBlock(Id id, Block fallback) {
        if (id != null && Lookup.hasBlock(id)) {
            return Lookup.block(id);
        }
        MissingContent.say("block", id, "using " + Lookup.blockId(fallback));
        return fallback;
    }
}
