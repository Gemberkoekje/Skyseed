package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.Bridge;
import dev.gemberkoekje.skyseed.worldgen.theme.Decoration;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Plans a bridge island: a strip of land about three blocks wide, with ragged points of rock below it. It runs along its
 * {@link Course}, and its ground is that of the biome it is over at that point. Every so often it is a bit wider, for a lantern and
 * sometimes a tree. Nothing grows on the path itself. It has no ores, buildings, animals or finds.
 */
final class BridgePlanner {
    /** Half the width of the path. */
    private static final double HALF = 1.5;
    /** How much is added to that at a resting place, and how far to both sides of it along the path. */
    private static final double WIDER = 0.95;
    private static final double REST_REACH = 3.6;
    /** The round piece of ground that it begins with. */
    private static final double HEAD = 2.9;
    /** What is this far from the middle is beside the path. */
    private static final double VERGE = 1.1;
    private static final double BESIDE = 1.9;
    /** About how far apart the long points of rock are. */
    private static final double POINTS = 7.5;
    /** As far as leaves reach beyond the ground. */
    private static final int CANOPY = 2;

    private BridgePlanner() {}

    static IslandPlan plan(ServerLevel level, BlockPos center, IslandTheme theme, Bridge bridge, Holder<Biome> biome,
                           RandomSource random, DebugForce force) {
        final Course course = force.course().isKnown() ? force.course() : new Course(random.nextFloat() * 360f, Course.WHOLE);
        final int length = course.length() == Course.WHOLE ? bridge.length() : Math.min(course.length(), bridge.length());
        final Outline line = Outline.of(length, course.climb(), bridge.rest(), random);
        // A debug seed can ask for a biome that isn't here. Then all of the bridge is made of that one.
        final boolean asked = !level.getBiome(center).equals(biome);
        final Map<Holder<Biome>, Stretch> stretches = new LinkedHashMap<>();
        final Map<BlockPos, BlockState> blockMap = new LinkedHashMap<>();
        final Map<Long, Column> columns = new HashMap<>();
        final int lowest = level.dimensionType().minY() + 1;
        final int room = (int) Math.ceil(HEAD) + 1;
        final int endX = (int) Math.round(course.east() * length);
        final int endZ = (int) Math.round(course.south() * length);

        for (int dx = Math.min(0, endX) - room; dx <= Math.max(0, endX) + room; dx++) {
            for (int dz = Math.min(0, endZ) - room; dz <= Math.max(0, endZ) + room; dz++) {
                final double along = course.along(dx, dz);
                final double aside = course.aside(dx, dz);
                if (along < -HEAD || along > length - 0.5 || !line.covers(along, aside)) {
                    continue;
                }
                final BlockPos top = center.offset(dx, line.rise(along), dz);
                final Stretch stretch = stretches.computeIfAbsent(asked ? biome : level.getBiome(top), here -> new Stretch(
                        IslandGenerator.resolveConfig(level, force.heightAt(center.getY()), theme, here, random),
                        new TerrainBuffers(blockMap, new ArrayList<>(), new ArrayList<>(), new ArrayList<>()), new ArrayList<>(), new ArrayList<>()));
                final int depth = Math.max(2, (int) Math.round(line.depth(along, aside) + (random.nextDouble() - 0.5) * 1.6));
                ShapeBuilder.fillColumn(top.getX(), top.getZ(), Math.max(lowest, top.getY() - depth + 1), top.getY(),
                        stretch.cfg().layers(), random, stretch.ground());
                if (line.fromPath(along, aside) > VERGE) {
                    stretch.verge().add(top);
                }
                columns.put(key(top.getX(), top.getZ()), new Column(top, stretch));
            }
        }

        final boolean treeFirst = random.nextBoolean();
        for (int n = 0; n < line.rests().size(); n++) {
            final double along = line.rests().get(n);
            beside(columns, center, course, line, along, 1).ifPresent(column -> {
                blockMap.put(column.top().above(), post(column.stretch().cfg().dim(), column.stretch().cfg().snow() > 0).defaultBlockState());
                blockMap.put(column.top().above(2), Blocks.LANTERN.defaultBlockState());
            });
            if (n % 2 == (treeFirst ? 0 : 1)) {
                beside(columns, center, course, line, along, -1).ifPresent(column -> column.stretch().treeSpots().add(column.top()));
            }
        }

        final List<IslandPlan.TreeSite> trees = new ArrayList<>();
        final Set<BlockPos> scatter = new HashSet<>();
        final List<IslandPlan.GrowSpot> growSpots = new ArrayList<>();
        stretches.values().stream().filter(stretch -> stretch.cfg().variant() != null).forEach(stretch -> {
            final Decoration all = stretch.cfg().variant().decoration();
            DecorationPlanner.planDecoration(level, blockMap, trees, stretch.verge(), stretch.treeSpots(), stretch.ground().bottomList(),
                    stretch.treeSpots().isEmpty() ? new Decoration(List.of(), all.ground(), all.underside(), all.mobs()) : all,
                    scatter, growSpots, random);
        });
        DecorationPlanner.dropLoose(blockMap);
        IslandGenerator.supportFallingBlocks(blockMap);

        // It grows away from the player, slice by slice.
        final List<IslandPlan.BlockPlacement> blocks = blockMap.entrySet().stream()
                .map(block -> new IslandPlan.BlockPlacement(block.getKey(), block.getValue()))
                .sorted(Comparator.<IslandPlan.BlockPlacement>comparingInt(block -> (int) Math.floor((block.pos().getX() - center.getX()) * course.east()
                        + (block.pos().getZ() - center.getZ()) * course.south())).thenComparingInt(block -> block.pos().getY())).toList();
        final List<BlockPos> surface = new ArrayList<>();
        final List<BlockPos> bottom = new ArrayList<>();
        stretches.values().forEach(stretch -> {
            surface.addAll(stretch.ground().surfaceList());
            bottom.addAll(stretch.ground().bottomList());
        });
        final float snow = (float) stretches.values().stream().mapToDouble(stretch -> stretch.cfg().snow()).max().orElse(0);
        return new IslandPlan(blocks, trees, List.of(), List.of(), List.of(), List.of(), random, Optional.empty(), List.of(), scatter, snow,
                growSpots, new IslandPlan.Ground(List.copyOf(surface), List.copyOf(bottom)), Optional.empty(), List.of(), IslandShape.ORDINARY,
                snow > 0 ? withoutSnow(columns) : Set.of());
    }

    /** The columns where no snow falls, with what hangs over the edge there. */
    private static Set<Long> withoutSnow(Map<Long, Column> columns) {
        final Set<Long> out = new HashSet<>();
        columns.values().stream().filter(column -> column.stretch().cfg().snow() <= 0).forEach(column -> {
            for (int dx = -CANOPY; dx <= CANOPY; dx++) {
                for (int dz = -CANOPY; dz <= CANOPY; dz++) {
                    out.add(key(column.top().getX() + dx, column.top().getZ() + dz));
                }
            }
        });
        columns.forEach((key, column) -> {
            if (column.stretch().cfg().snow() > 0) {
                out.remove(key);
            }
        });
        return Set.copyOf(out);
    }

    /** The ground next to the path, on the one side (1) or the other (-1). It bends along with the path, and always has a place. */
    private static Optional<Column> beside(Map<Long, Column> columns, BlockPos center, Course course, Outline line, double along, int side) {
        return columns.values().stream().filter(column -> {
            final int dx = column.top().getX() - center.getX();
            final int dz = column.top().getZ() - center.getZ();
            return Math.abs(course.along(dx, dz) - along) < 1.5 && side * line.fromBend(course.along(dx, dz), course.aside(dx, dz)) > VERGE;
        }).min(Comparator.comparingDouble(column -> {
            final int dx = column.top().getX() - center.getX();
            final int dz = column.top().getZ() - center.getZ();
            return Math.abs(side * line.fromBend(course.along(dx, dz), course.aside(dx, dz)) - BESIDE) + 0.1 * Math.abs(course.along(dx, dz) - along);
        }));
    }

    /** What the lantern stands on: something that belongs there. */
    static Block post(String dimension, boolean snowy) {
        return switch (dimension) {
            case "minecraft:the_nether" -> Blocks.NETHER_BRICK_FENCE;
            case "minecraft:the_end" -> Blocks.END_STONE_BRICK_WALL;
            default -> snowy ? Blocks.SPRUCE_FENCE : Blocks.OAK_FENCE;
        };
    }

    private static long key(int x, int z) {
        return BlockPos.asLong(x, 0, z);
    }

    private record Column(BlockPos top, Stretch stretch) {}

    /** The part of the bridge that lies over one biome. */
    private record Stretch(IslandGenerator.Resolved cfg, TerrainBuffers ground, List<BlockPos> verge, List<BlockPos> treeSpots) {}

    /** What it looks like from above and from the side, in blocks along the path and beside it. */
    private record Outline(int length, int climb, List<Double> rests, List<Double> points, double[] phases) {
        static Outline of(int length, int climb, int rest, RandomSource random) {
            return new Outline(length, climb, every(rest, rest - 1, length - REST_REACH, 2, random), every(POINTS, 6, length - 2, 2, random),
                    IntStream.range(0, 5).mapToDouble(n -> random.nextDouble() * 2 * Math.PI).toArray());
        }

        private static List<Double> every(double step, double from, double until, double off, RandomSource random) {
            final List<Double> out = new ArrayList<>();
            for (double at = from; at < until; at += step) {
                out.add(at + (random.nextDouble() * 2 - 1) * off);
            }
            return out;
        }

        boolean covers(double along, double aside) {
            return fromPath(along, aside) <= half(along);
        }

        /** How far this is from the middle of the path, which bends a little. */
        double fromPath(double along, double aside) {
            return Math.abs(fromBend(along, aside));
        }

        /** The same, but less than nothing on the other side. */
        double fromBend(double along, double aside) {
            return aside - 0.45 * wave(along, 9, 0);
        }

        private double half(double along) {
            final double wider = rests.stream().mapToDouble(rest -> Math.max(0, 1 - Math.pow((along - rest) / REST_REACH, 2))).sum();
            final double half = HALF + 0.12 * wave(along, 5, 1) + WIDER * wider;
            return along < HEAD ? Math.max(half, Math.sqrt(HEAD * HEAD - along * along)) : half;
        }

        /** How much higher or lower the path is here. It begins level with where it starts, and ends level with land that lies higher or lower. */
        int rise(double along) {
            final double waves = 0.9 * wave(along, 13, 2) * Math.clamp(along / 8, 0, 1);
            if (climb == 0) {
                return (int) Math.round(waves);
            }
            final double last = Math.max(1, length - 2); // the one before the land itself
            return (int) Math.round(climb * Math.clamp(along / last, 0, 1) + waves * Math.clamp((last - along) / 8, 0, 1));
        }

        double depth(double along, double aside) {
            final double point = points.stream().mapToDouble(at -> Math.max(0, 1 - Math.hypot(along - at, aside * 1.3) / 2.3)).max().orElse(0);
            final double deep = 3.1 + 1.1 * wave(along, 4, 3) + 5.5 * point + 2.5 * Math.max(0, 1 - Math.abs(along) / 4);
            return deep * (1 - 0.55 * Math.pow(fromPath(along, aside) / half(along), 2));
        }

        /** Goes up and down between -1 and 1, about once in every five times {@code slow} blocks, and never quite the same. */
        private double wave(double along, double slow, int which) {
            return 0.65 * Math.sin(along / slow + phases[which]) + 0.35 * Math.sin(along / slow * 2.3 + phases[which] * 3 + phases[4]);
        }
    }
}
