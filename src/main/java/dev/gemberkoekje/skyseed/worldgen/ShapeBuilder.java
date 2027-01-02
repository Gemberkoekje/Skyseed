package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.shape.ShapedGround;
import dev.gemberkoekje.skyseed.worldgen.theme.Pond;
import dev.gemberkoekje.skyseed.worldgen.theme.Shape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pass 1 of generation: samples the radius/dome, gives the rim an irregular edge from a few
 * angular harmonics, and fills a domed, layered body (surface / fill / core, or banded strata) into {@code blockMap}.
 * Populates the core/surface/bottom column lists the later planners work from and returns the shape values
 * ({@code baseRadius}, {@code topDome}) and core Y-range the orchestrator still needs.
 */
final class ShapeBuilder {
    private ShapeBuilder() {}

    /** Falloff exponent for the body's depth vs. the centre bulge: lower = a flatter, more plateau-like underside. */
    private static final double DEPTH_BULGE_EXP = 0.85;
    /** How far from an edge a tree stands on an island with a shape of its own: on the third block from it, or the second on a small one. */
    private static final double ROOM_FOR_A_TREE = 2.5;
    private static final double LITTLE_ROOM_FOR_A_TREE = 2;
    private static final int LARGE = 11;

    /**
     * The shape values the orchestrator reuses after pass 1: the rolled radius/dome and the core Y-range (for ores), and the depth
     * and the rim, for an island that gets a shape of its own after all.
     */
    record Result(int baseRadius, int topDome, int minCoreY, int maxCoreY, double maxDepth, RimNoise edge) {}

    /** What an island is made of, from its surface down. */
    record Layers(BlockState surface, BlockState fill, BlockState core, List<Scatter> scatter, List<BlockState> bands,
                  int bandThickness, int baseFill) {}

    static Result build(BlockPos center, Shape shape, BlockState surface, BlockState fill, BlockState core,
                        List<Scatter> scatter, List<BlockState> bands, int bandThickness, int baseFill, RandomSource random,
                        TerrainBuffers buffers) {
        final Layers layers = new Layers(surface, fill, core, scatter, bands, bandThickness, baseFill);
        // --- shape parameters ---
        final int baseRadius = Math.max(1, shape.radius().sample(random));
        final double rimNoise = shape.rimNoise();
        final int topDome = shape.topDome().sample(random);
        // The teardrop normally hangs ~radius deep; a per-shape cap keeps a huge island a wide plateau, not a deep cone.
        final double maxDepth = Math.min(baseRadius * 1.05, shape.maxUnderDepth().orElse(Integer.MAX_VALUE));

        // Irregular rim from a few angular harmonics (decorrelated per island via the RandomSource).
        final RimNoise edge = RimNoise.sample(random, rimNoise);

        final int maxR = (int) Math.ceil(baseRadius * (1.0 + rimNoise)) + 1;
        final int before = buffers.coreList().size();

        // --- pass 1: solid island, layered fill ---
        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dz = -maxR; dz <= maxR; dz++) {
                final double dist = Math.sqrt((double) dx * dx + (double) dz * dz);
                final double angle = Math.atan2(dz, dx);

                final double rim = edge.rim(baseRadius, angle);
                if (dist > rim) {
                    continue;
                }

                final double t = Math.min(1.0, dist / Math.max(0.001, rim));
                final double bulge = 1.0 - t * t;

                final int dome = (int) Math.round(topDome * bulge);
                int depth = (int) Math.round(maxDepth * Math.pow(bulge, DEPTH_BULGE_EXP));
                if (random.nextFloat() < 0.3) {
                    depth += random.nextInt(2);
                }

                final int wx = center.getX() + dx;
                final int wz = center.getZ() + dz;
                final int surfaceY = center.getY() + dome;
                final int bottomY = center.getY() - depth;
                fillColumn(wx, wz, bottomY, surfaceY, layers, random, buffers);
            }
        }
        return result(baseRadius, topDome, maxDepth, edge, buffers.coreList().subList(before, buffers.coreList().size()));
    }

    /**
     * The same island with a shape of its own instead of the round hill that {@code ordinary} was. Fills {@code buffers}, which
     * have to be empty.
     *
     * @param pond    the pond that will be dug in it, if there is one
     * @param deepest how many blocks there are below {@code center} before the world ends
     * @param dice    dice of its own, so that the ordinary islands come out as they always did
     * @return its values, and what the later steps have to know about the shape
     */
    static Shaped buildShaped(BlockPos center, IslandShape shape, Result ordinary, Layers layers, Optional<Pond> pond, int deepest,
                              RandomSource dice, TerrainBuffers buffers) {
        final ShapedGround ground = ShapedGround.of(shape, ordinary.baseRadius(), ordinary.topDome(), ordinary.maxDepth(),
                ordinary.edge()::rim, pond.map(Pond::depth).orElse(0),
                pond.map(p -> PondCarver.reach(p, ordinary.baseRadius())).orElse(0.0), deepest, dice::nextDouble);
        final Map<Long, Integer> tops = new HashMap<>();
        ground.columns().forEach(c -> tops.put(BlockPos.asLong(c.x(), 0, c.z()), c.top()));
        // An island that is narrow everywhere has its trees where it is widest.
        final double inland = Math.min(ordinary.baseRadius() < LARGE ? LITTLE_ROOM_FOR_A_TREE : ROOM_FOR_A_TREE, ground.columns().stream().mapToDouble(ShapedGround.Column::edge).max().orElse(0));
        final List<BlockPos> treeGround = new ArrayList<>();
        for (final ShapedGround.Column c : ground.columns()) {
            final BlockPos top = center.offset(c.x(), c.top(), c.z());
            fillColumn(top.getX(), top.getZ(), center.getY() + c.bottom(), top.getY(), layers, dice, buffers);
            if (!buffers.blockMap().get(top).getFluidState().isEmpty() && Direction.Plane.HORIZONTAL.stream().anyMatch(side ->
                    tops.getOrDefault(BlockPos.asLong(c.x() + side.getStepX(), 0, c.z() + side.getStepZ()), Integer.MIN_VALUE) < c.top())) {
                buffers.blockMap().put(top, layers.surface()); // a pool of lava on a step would run down
            }
            if (c.edge() >= inland) {
                treeGround.add(top);
            }
        }
        return new Shaped(result(ordinary.baseRadius(), ordinary.topDome(), ordinary.maxDepth(), ordinary.edge(), buffers.coreList()),
                ground.bridge(), treeGround);
    }

    /**
     * An island with a shape of its own.
     *
     * @param treeGround the ground that is far enough from every edge for a tree
     */
    record Shaped(Result result, Optional<ShapedGround.Bridge> bridge, List<BlockPos> treeGround) {}

    private static Result result(int baseRadius, int topDome, double maxDepth, RimNoise edge, List<BlockPos> core) {
        return new Result(baseRadius, topDome, core.stream().mapToInt(BlockPos::getY).min().orElse(Integer.MAX_VALUE),
                core.stream().mapToInt(BlockPos::getY).max().orElse(Integer.MIN_VALUE), maxDepth, edge);
    }

    /** One column of the island, from its lowest block up to the ground one walks on. */
    static void fillColumn(int wx, int wz, int bottomY, int surfaceY, Layers layers, RandomSource random, TerrainBuffers buffers) {
        final Map<BlockPos, BlockState> blockMap = buffers.blockMap();
        final List<BlockState> bands = layers.bands();
        final int fillThickness = layers.baseFill() + random.nextInt(3) - 1;
        for (int y = bottomY; y <= surfaceY; y++) {
            final BlockPos p = new BlockPos(wx, y, wz);
            if (y == surfaceY) {
                blockMap.put(p, scatterSurface(layers.surface(), layers.scatter(), p, random));
                buffers.surfaceList().add(p);
            } else if (y >= surfaceY - fillThickness) {
                blockMap.put(p, bands.isEmpty() ? layers.fill() : bandAt(bands, y, layers.bandThickness()));
            } else {
                blockMap.put(p, bands.isEmpty() ? layers.core() : bandAt(bands, y, layers.bandThickness()));
                buffers.coreList().add(p);
            }
        }
        buffers.bottomList().add(new BlockPos(wx, bottomY, wz));
    }

    /** The band block for a given world Y: strata {@code thickness} tall, cycling through the list. */
    static BlockState bandAt(List<BlockState> bands, int y, int thickness) {
        return bands.get(Math.floorMod(Math.floorDiv(y, thickness), bands.size()));
    }

    /** The surface block for a column: the default, unless a surface-scatter entry rolls in. */
    static BlockState scatterSurface(BlockState surface, List<Scatter> scatter, BlockPos at, RandomSource random) {
        if (scatter.isEmpty()) {
            return surface;
        }
        float roll = random.nextFloat();
        for (Scatter s : scatter) {
            if (s.strips()) {
                if (s.isStripAt(at.getX(), at.getY(), at.getZ())) {
                    return s.state();
                }
                continue;
            }
            roll -= s.chance();
            if (roll < 0) {
                return s.state();
            }
        }
        return surface;
    }
}
