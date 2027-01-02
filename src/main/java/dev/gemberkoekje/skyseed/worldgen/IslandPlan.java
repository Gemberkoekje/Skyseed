package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A fully computed island, ready to be placed into the world over several ticks.
 * Produced by {@link IslandGenerator#planIsland} without touching the world, so it can be
 * overlap-checked and then drained by a {@link GenerationJob}.
 *
 * @param blocks ordered block placements (bottom-up, for a tidy "grows in" animation)
 * @param trees  configured features to place after the solid blocks land
 * @param mobs   animals to spawn on the surface once the island is fully placed
 * @param hives  bee-nest positions to populate with bees once placed
 * @param jigsaws jigsaw structures to assemble on the island once the terrain has landed; a villager is
 *                spawned at every bed found in each one
 * @param animals dedicated Animal Island spawns — a rolled pack of farm animals placed in the enclosure
 * @param random RNG carried over from planning, used for the trees' own shape randomness
 * @param twinTheme if present, grow this theme at the dimension-linked coordinate in the other dimension (the
 *                  Ruined Portal twin — set by the theme's or a rolled rare structure's {@code twin} field)
 * @param fluidTicks water sources (placed physics-free with the rest of the blocks) to nudge into flowing once the
 *                   island has landed — e.g. a Ladder Island waterfall. {@link GenerationJob} schedules each a tick.
 * @param scatterPositions ground-cover positions (a subset of {@code blocks}) that {@link GenerationJob} places AFTER
 *                   the trees, skipping any a tree has taken — so a snow layer can't block a tree from forming.
 * @param snow per-column probability (0–1; 0 = off) that {@link GenerationJob} drapes a snow layer over the highest
 *                   block of a column of the finished island as the final step — ground, building roofs and tree tops
 *                   alike (a cold-biome island); below 1 it leaves icy patches showing
 * @param ground the columns of the terrain, for whatever wants to stand on it or hang from it
 * @param building the pool of the rare building that came, if one did
 * @param finds what there is to find, in the order it came; already part of {@code blocks} (see
 *              {@link dev.gemberkoekje.skyseed.worldgen.find.Finds})
 * @param shape what the island looks like from afar
 * @param snowFree the columns that {@code snow} leaves alone, for an island that lies over warm and cold land: a bridge
 */
public record IslandPlan(List<BlockPlacement> blocks, List<TreeSite> trees, List<MobSpawn> mobs,
                         List<BlockPos> hives, List<JigsawSite> jigsaws, List<AnimalSpawn> animals,
                         RandomSource random, Optional<Id> twinTheme, List<BlockPos> fluidTicks,
                         Set<BlockPos> scatterPositions, float snow, List<GrowSpot> growSpots,
                         Ground ground, Optional<Id> building, List<PlacedFind> finds, IslandShape shape, Set<Long> snowFree) {

    /** An island that is covered in snow everywhere, or nowhere. */
    public IslandPlan(List<BlockPlacement> blocks, List<TreeSite> trees, List<MobSpawn> mobs,
                      List<BlockPos> hives, List<JigsawSite> jigsaws, List<AnimalSpawn> animals,
                      RandomSource random, Optional<Id> twinTheme, List<BlockPos> fluidTicks,
                      Set<BlockPos> scatterPositions, float snow, List<GrowSpot> growSpots,
                      Ground ground, Optional<Id> building, List<PlacedFind> finds, IslandShape shape) {
        this(blocks, trees, mobs, hives, jigsaws, animals, random, twinTheme, fluidTicks, scatterPositions, snow, growSpots,
                ground, building, finds, shape, Set.of());
    }

    /** An ordinary island without a rare building, on which nothing else will be put. */
    public IslandPlan(List<BlockPlacement> blocks, List<TreeSite> trees, List<MobSpawn> mobs,
                      List<BlockPos> hives, List<JigsawSite> jigsaws, List<AnimalSpawn> animals,
                      RandomSource random, Optional<Id> twinTheme, List<BlockPos> fluidTicks,
                      Set<BlockPos> scatterPositions, float snow, List<GrowSpot> growSpots) {
        this(blocks, trees, mobs, hives, jigsaws, animals, random, twinTheme, fluidTicks, scatterPositions, snow, growSpots,
                Ground.NONE, Optional.empty(), List.of(), IslandShape.ORDINARY);
    }

    /** The pools of the small buildings that came along with {@link #building}, see {@link Company}. */
    public List<Id> company() {
        return building.isEmpty() ? List.of() : jigsaws.stream().skip(1).map(JigsawSite::pool).toList();
    }

    /** This plan with one more find, worked into its blocks. Bees move into the hives of it. */
    public IslandPlan with(List<BlockPlacement> newBlocks, Set<BlockPos> newScatterPositions, PlacedFind placed) {
        final List<PlacedFind> all = new ArrayList<>(finds);
        all.add(placed);
        final List<BlockPos> allHives = new ArrayList<>(hives);
        placed.blocks().forEach((pos, state) -> {
            if (state.getBlock() instanceof BeehiveBlock) {
                allHives.add(pos);
            }
        });
        return new IslandPlan(newBlocks, trees, mobs, List.copyOf(allHives), jigsaws, animals, random, twinTheme, fluidTicks, newScatterPositions,
                snow, growSpots.stream().filter(spot -> newScatterPositions.contains(spot.pos())).toList(), ground, building,
                List.copyOf(all), shape, snowFree);
    }

    /**
     * The highest and the lowest block of the terrain in each of its columns. Where a pond, a pit or a building's levelled
     * ground came, the highest is left out. Water that runs over the edge or a shaft may have replaced one since.
     */
    public record Ground(List<BlockPos> surface, List<BlockPos> bottom) {
        static final Ground NONE = new Ground(List.of(), List.of());
    }

    public record BlockPlacement(BlockPos pos, BlockState state) {}

    /**
     * A placed {@link net.minecraft.world.level.block.BonemealableBlock} (the Nether powdery cane) to advance by
     * {@code times} bonemeal steps once the island has landed, so the crop appears at a varied growth stage rather than
     * as an age-0 stub. {@link GenerationJob} applies these in its finalize pass.
     */
    public record GrowSpot(BlockPos pos, int times) {}

    public record TreeSite(ConfiguredFeature<?, ?> feature, BlockPos pos) {}

    /**
     * A mob to spawn once generation finishes. For a land mob {@code pos} is the surface block (it
     * spawns on top); for a water mob ({@code inWater}) {@code pos} is a pond water block (it spawns there).
     */
    public record MobSpawn(EntityType<?> type, BlockPos pos, boolean inWater) {}

    /**
     * A guaranteed Animal Island spawn placed in the enclosure. {@code baby} ages it down; {@code inWater}
     * spawns it submerged (Aquarium). Sheep are given a random wool colour at spawn.
     */
    public record AnimalSpawn(EntityType<?> type, BlockPos pos, boolean baby, boolean inWater) {}

    /**
     * A jigsaw structure to assemble at {@code origin} (the anchor tile) once the terrain is down.
     * {@code pad} is the half-width searched afterwards for beds (one villager spawns per bed);
     * {@code ironGolems} golems are spawned at the centre once assembled; {@code reach} is the half-extent the
     * post-assembly connection-link and (when {@code > 0}) path/bridge surfacing passes scan.
     * {@code centerpiece}, when present, is a block stamped at the centre (the origin) as a capstone.
     * {@code rotation}, when present, forces the start piece to that rotation instead of vanilla's random one — used
     * only for the Ruined-Portal frame so its cross-dimension twin faces the same axis and the two frames link.
     * Empty everywhere else = vanilla's per-position random rotation, unchanged.
     * {@code pillars} and {@code layout} are those of the theme's {@code JigsawConfig}.
     */
    public record JigsawSite(Id pool, Id target,
                             int depth, int pad, int ironGolems, BlockPos origin, int reach,
                             String capPrefix, int capCount, String capFiller, Optional<Id> centerpiece,
                             boolean trestles, int stiltHeight, boolean traps, Optional<Rotation> rotation,
                             boolean pillars, Jigsaw.Layout layout) {

        /** A copy that stands at {@code spot}. */
        public JigsawSite at(BlockPos spot) {
            return new JigsawSite(pool, target, depth, pad, ironGolems, spot, reach, capPrefix, capCount, capFiller,
                    centerpiece, trestles, stiltHeight, traps, rotation, pillars, layout);
        }

        /** A copy with the start-piece {@code rotation} forced — see the {@code rotation} field. */
        public JigsawSite withRotation(Rotation r) {
            return new JigsawSite(pool, target, depth, pad, ironGolems, origin, reach, capPrefix, capCount, capFiller,
                    centerpiece, trestles, stiltHeight, traps, Optional.of(r), pillars, layout);
        }
    }
}
