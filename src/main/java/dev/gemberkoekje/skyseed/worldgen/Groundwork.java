package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.theme.JigsawConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * The ground a building stands on. It is level under the building and one to four blocks around it, so it has the shape of the
 * building. From there it slopes down, steep in one place and gentle in another, and soon goes over into the island's own ground.
 * In front of the entrance it is the most gentle. There, and on the side where most of the island lies, it goes on for as long as it
 * takes, never more than one block at a time: you can always walk up to the building, also on a steep hill. Where the entrance is at
 * the rim, sometimes what is left of a bridge starts there.
 */
public final class Groundwork {
    /** How far the ground is made free above the floor. */
    private static final int HEADROOM = 10;
    /** How thick the ground under the building is at least, also where the island has a hole. */
    private static final int THICKNESS = 3;
    /** How far under the ground a part of the building still counts as standing on it. */
    private static final int JUST_UNDER = 3;
    /** How much the ground goes down for every block away from the building, at least and at most. */
    private static final double GENTLE = 0.7;
    private static final double STEEP = 0.99;
    /** The same in front of the entrance: a step every three blocks. */
    private static final double GENTLEST = 0.35;
    /** But steeper where the island falls away faster, over so many blocks: a gentle slope would end in a wall at the rim. */
    private static final double KEEPS_UP = 6;
    /** Half the width of the way to the entrance at the building, how much that grows for every block, and how wide its edge is. */
    private static final double WAY_IN = 2;
    private static final double WAY_IN_WIDENS = 0.33;
    private static final double WAY_IN_EDGE = 3;
    /** How much later the slope begins in one place than in another. It makes the edge of the level ground ragged. */
    private static final double RAGGED = 1.8;
    /** How far from the building the slope starts to go over into the island's own ground, and how far that takes for every block between them. */
    private static final double FADES_FROM = 2.5;
    private static final double FADES_OVER = 3;
    /** How wide the side is where it doesn't: the cosine of the angle where that begins, and where the slope is whole. */
    private static final double WAY_UP_BEGINS = 0.75;
    private static final double WAY_UP_WHOLE = 0.92;
    /** How much ground there is in front of the entrance at most, for a broken bridge to start at its end. */
    private static final int AT_THE_RIM = 3;
    /** And then it comes one time in so many: it has to stay something special. */
    private static final int ONE_BRIDGE_IN = 3;
    /** How long that bridge is, at least and at most. */
    private static final int SHORTEST = 3;
    private static final int LONGEST = 7;
    /** From what width a building has a bridge of three planks wide, and how high it stands above the ground at least to have one. */
    private static final int WIDE = 15;
    private static final int STANDS = 2;
    /** How large the places are that slope the same way. */
    private static final int PATCH = 4;
    /** How deep the slope goes at most. */
    private static final int MOST_DOWN = 16;
    /** How far plants stay away from the building, so that they don't grow into a wall or a door. */
    private static final double PLANTS_FROM = 2;
    /** How far trees stay away from the level ground. */
    private static final double TREES_FROM = 2;

    private final Map<BlockPos, BlockState> blocks;
    private final List<BlockPos> surface;
    private final BlockPos spot;
    private final int floor;
    private final int pad;
    private final Optional<Front> front;
    private final Map<Long, BlockPos> tops = new HashMap<>();
    /** Every column of the island, also where a cave, a pond or a crater took the top away. */
    private final Set<Long> island = new HashSet<>();
    /** The columns under the building itself. */
    private final Set<Long> under = new HashSet<>();
    /** The columns beside water, which stay as they are. */
    private final Set<Long> banks = new HashSet<>();
    /** How far the ground has gone down in each column, and how far from the building that is. Down by less than one is level. */
    private final Map<Long, Step> steps = new HashMap<>();
    private final long noise;

    private record Step(int x, int z, double down, double away) {}

    /** Where one goes into a building: the middle of its front, the way that looks out, and the box of the building. */
    public record Front(BlockPos at, Direction side, BoundingBox box) {

        /** The front of the building at {@code site}, or none if it isn't built. {@code asBuilt} is where it has its front before it is turned. */
        public static Optional<Front> of(ServerLevel level, IslandPlan.JigsawSite site, Direction asBuilt) {
            final List<BoundingBox> pieces = Footprint.of(level, site).pieces();
            if (pieces.isEmpty()) {
                return Optional.empty();
            }
            final Direction side = Jigsaw.startRotation(level, Lookup.templatePool(level.registryAccess(), site.pool()), site.target(),
                    site.depth(), site.origin(), site.layout()).rotate(asBuilt);
            final BoundingBox box = pieces.get(0);
            final BlockPos middle = box.getCenter();
            return Optional.of(new Front(switch (side) {
                case NORTH -> middle.atY(0).offset(0, 0, box.minZ() - middle.getZ());
                case SOUTH -> middle.atY(0).offset(0, 0, box.maxZ() - middle.getZ());
                case WEST -> middle.atY(0).offset(box.minX() - middle.getX(), 0, 0);
                case EAST -> middle.atY(0).offset(box.maxX() - middle.getX(), 0, 0);
                default -> middle.atY(0);
            }, side, box));
        }

        private int width() {
            return side.getAxis() == Direction.Axis.X ? box.getZSpan() : box.getXSpan();
        }
    }

    private Groundwork(TerrainBuffers buffers, BlockPos spot, int floor, int pad, Optional<Front> front, RandomSource dice) {
        this.blocks = buffers.blockMap();
        this.surface = buffers.surfaceList();
        this.spot = spot;
        this.floor = floor;
        this.pad = pad;
        this.front = front;
        this.noise = dice.nextLong();
        surface.forEach(p -> tops.put(column(p.getX(), p.getZ()), p));
        buffers.bottomList().forEach(p -> island.add(column(p.getX(), p.getZ())));
    }

    /**
     * Makes the ground for a building.
     *
     * @param spot   where the building's middle comes
     * @param floor  how high the level ground is
     * @param pieces the boxes of the building, or none for a round plot: under a village, whose lanes bring their own ground, and
     *               under a building that is let down into it
     * @param front  where the entrance is, if there is one
     * @param nether whether a bridge there is made of the wood of the Nether
     * @param banks  whether the bank of a pond stays, also where the level ground would reach it. An island from before 0.236.0 is finished without
     * @return the columns where no tree may stand
     */
    static Set<Long> lay(TerrainBuffers buffers, BlockPos spot, int floor, JigsawConfig building, List<BoundingBox> pieces,
                         Optional<Front> front, BlockState top, BlockState fill, boolean nether, boolean banks, RandomSource dice) {
        final Groundwork ground = new Groundwork(buffers, spot, floor, building.pad(), front, dice);
        if (banks) {
            ground.findBanks();
        }
        ground.outline(pieces);
        ground.slope();
        ground.level(top, fill);
        ground.bank(fill);
        ground.bridge(nether ? Blocks.CRIMSON_PLANKS : Blocks.OAK_PLANKS, nether ? Blocks.CRIMSON_SLAB : Blocks.OAK_SLAB,
                nether ? Blocks.CRIMSON_FENCE : Blocks.OAK_FENCE, dice);
        return ground.treeless();
    }

    /** What holds water in that stands higher than the floor. */
    private void findBanks() {
        blocks.forEach((p, state) -> {
            if (p.getY() > floor && !state.getFluidState().isEmpty()) {
                Direction.Plane.HORIZONTAL.forEach(side -> banks.add(column(p.getX() + side.getStepX(), p.getZ() + side.getStepZ())));
            }
        });
    }

    private void outline(List<BoundingBox> pieces) {
        under.add(column(spot.getX(), spot.getZ()));
        for (final BoundingBox box : pieces) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    final BlockPos top = tops.get(column(x, z));
                    // A cellar deep down leaves the ground over it alone, unless it would stick out.
                    final boolean near = box.maxY() >= floor - JUST_UNDER || top != null && top.getY() < box.maxY() + 2;
                    // Where the building hangs over the edge there is no ground, except close to its middle.
                    if (near && (top != null || inPlot(x, z, pad))) {
                        under.add(column(x, z));
                    }
                }
            }
        }
        if (pieces.isEmpty()) {
            for (int x = spot.getX() - pad; x <= spot.getX() + pad; x++) {
                for (int z = spot.getZ() - pad; z <= spot.getZ() + pad; z++) {
                    if (inPlot(x, z, pad - 1)) {
                        under.add(column(x, z));
                    }
                }
            }
        }
    }

    private boolean inPlot(int x, int z, int radius) {
        final int dx = x - spot.getX();
        final int dz = z - spot.getZ();
        return dx * dx + dz * dz < radius * radius; // without the four blocks that would stick out of the circle
    }

    /** From the building outward, always the nearest column first. */
    private void slope() {
        final PriorityQueue<Step> next = new PriorityQueue<>(Comparator.comparingDouble(Step::down));
        for (final long c : under) {
            final int x = BlockPos.getX(c);
            final int z = BlockPos.getZ(c);
            final Step start = new Step(x, z, -RAGGED * unevenness(x - 57, z - 57) * (1 - wayIn(x, z)), 0);
            steps.put(c, start);
            next.add(start);
        }
        while (!next.isEmpty()) {
            final Step at = next.remove();
            if (at != steps.get(column(at.x(), at.z())) || at.down() > MOST_DOWN) {
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    final double length = Math.sqrt(dx * dx + dz * dz);
                    final int x = at.x() + dx;
                    final int z = at.z() + dz;
                    final Step there = new Step(x, z, at.down() + steepness(x, z, at.down()) * length, at.away() + length);
                    final Step best = steps.get(column(x, z));
                    if (best == null || there.down() < best.down()) {
                        steps.put(column(x, z), there);
                        next.add(there);
                    }
                }
            }
        }
    }

    /** How much the ground goes down in a column, coming from one that lies {@code down} under the floor. */
    private double steepness(int x, int z, double down) {
        final double elsewhere = GENTLE + (STEEP - GENTLE) * unevenness(x, z);
        final double wayIn = wayIn(x, z);
        final BlockPos own = tops.get(column(x, z));
        final double tooHigh = own == null ? 0 : floor - down - own.getY() - 1;
        final double gentlest = GENTLEST + (STEEP - GENTLEST) * Math.clamp(tooHigh / KEEPS_UP, 0, 1);
        return elsewhere + Math.min(0, gentlest - elsewhere) * wayIn;
    }

    /** From 0 to 1, how much a column is on the way to the entrance. */
    private double wayIn(int x, int z) {
        if (front.isEmpty()) {
            return 0;
        }
        final Direction side = front.get().side();
        final int dx = x - front.get().at().getX();
        final int dz = z - front.get().at().getZ();
        final int out = dx * side.getStepX() + dz * side.getStepZ();
        final int beside = Math.abs(dx * side.getStepZ()) + Math.abs(dz * side.getStepX());
        return out < 0 ? 0 : 1 - smooth(Math.clamp((beside - WAY_IN - out * WAY_IN_WIDENS) / WAY_IN_EDGE, 0, 1));
    }

    /** From 0 to 1, slowly changing from place to place. */
    private double unevenness(int x, int z) {
        final int px = Math.floorDiv(x, PATCH);
        final int pz = Math.floorDiv(z, PATCH);
        final double fx = smooth((x - px * PATCH) / (double) PATCH);
        final double fz = smooth((z - pz * PATCH) / (double) PATCH);
        final double near = random(px, pz) * (1 - fx) + random(px + 1, pz) * fx;
        final double far = random(px, pz + 1) * (1 - fx) + random(px + 1, pz + 1) * fx;
        return near * (1 - fz) + far * fz;
    }

    private static double smooth(double f) {
        return f * f * (3 - 2 * f);
    }

    private double random(int px, int pz) {
        return RandomSource.create(noise ^ px * 0x9E3779B97F4A7C15L ^ pz * 0xC2B2AE3D27D4EB4FL).nextDouble();
    }

    private boolean isLevel(BlockPos p) {
        final long c = column(p.getX(), p.getZ());
        return steps.containsKey(c) && isLevel(c, steps.get(c));
    }

    private boolean isLevel(long c, Step step) {
        return step.down() < 1 && !banks.contains(c);
    }

    /** Level under the building and beside it: free above, and solid down to the island. */
    private void level(BlockState top, BlockState fill) {
        steps.forEach((c, step) -> {
            final BlockPos was = tops.get(c);
            final boolean level = isLevel(c, step);
            if (was != null && level) {
                // Beside the building the island keeps its own ground, the odd patch of gravel included.
                final BlockState own = under.contains(c) ? top : blocks.getOrDefault(was, top);
                free(step);
                for (int y = Math.min(floor - THICKNESS + 1, was.getY()); y < floor; y++) {
                    blocks.put(new BlockPos(step.x(), y, step.z()), fill);
                }
                blocks.put(new BlockPos(step.x(), floor, step.z()), own);
            } else if (was == null && (under.contains(c) || inPlot(step.x(), step.z(), pad) && (level || island.contains(c)))) {
                // A hole in the ground close to the building is covered, and so is the edge of a small island.
                final int y = floor - (int) Math.max(0, Math.floor(step.down()));
                free(step);
                blocks.put(new BlockPos(step.x(), y, step.z()), top);
                for (int below = 1; below < THICKNESS; below++) {
                    blocks.put(new BlockPos(step.x(), y - below, step.z()), fill);
                }
            }
        });
        surface.removeIf(p -> isLevel(p) && steps.get(column(p.getX(), p.getZ())).away() < PLANTS_FROM);
        surface.replaceAll(p -> isLevel(p) ? p.atY(floor) : p);
    }

    private void free(Step step) {
        for (int y = floor + 1; y <= floor + HEADROOM; y++) {
            blocks.remove(new BlockPos(step.x(), y, step.z()));
        }
    }

    /** Raises the ground around that, where the island lies lower. Not where something stands on it. */
    private void bank(BlockState fill) {
        final double[] wayUp = wayUp();
        for (int i = 0; i < surface.size(); i++) {
            final BlockPos p = surface.get(i);
            final Step step = steps.get(column(p.getX(), p.getZ()));
            final BlockState ground = blocks.get(p);
            if (step == null || isLevel(p) || ground == null || blocks.containsKey(p.above())) {
                continue;
            }
            final int lower = floor - (int) Math.floor(step.down()) - p.getY();
            final int top = p.getY() + (int) Math.round(lower * share(step, lower, wayUp));
            if (top <= p.getY()) {
                continue;
            }
            for (int y = p.getY(); y < top; y++) {
                blocks.put(p.atY(y), fill);
            }
            blocks.put(p.atY(top), ground);
            surface.set(i, p.atY(top));
        }
    }

    /** How much of the slope is left in a place: all of it beside the building and on the ways up, less and less further on. */
    private double share(Step step, int lower, double[] wayUp) {
        final double dx = step.x() - spot.getX();
        final double dz = step.z() - spot.getZ();
        final double side = (dx * wayUp[0] + dz * wayUp[1]) / Math.max(1, Math.sqrt(dx * dx + dz * dz));
        final double whole = smooth(Math.clamp((side - WAY_UP_BEGINS) / (WAY_UP_WHOLE - WAY_UP_BEGINS), 0, 1));
        final double faded = (step.away() - FADES_FROM) / (FADES_OVER * Math.max(1, lower)) + unevenness(step.x() + 31, step.z() + 31) / 2 - 0.25;
        return Math.max(Math.max(whole, wayIn(step.x(), step.z())), 1 - smooth(Math.clamp(faded, 0, 1)));
    }

    /** The direction in which most of the island lies, seen from the building. */
    private double[] wayUp() {
        final double x = surface.stream().mapToInt(BlockPos::getX).average().orElse(0) - spot.getX();
        final double z = surface.stream().mapToInt(BlockPos::getZ).average().orElse(0) - spot.getZ();
        final double length = Math.sqrt(x * x + z * z);
        return length < 0.01 ? new double[]{1, 0} : new double[]{x / length, z / length};
    }

    /** What is left of a bridge, from the entrance over the edge: planks between two beams with a rail, like those of a village. */
    private void bridge(Block planks, Block slab, Block fence, RandomSource dice) {
        if (front.isEmpty() || front.get().box().maxY() < floor + STANDS || dice.nextInt(ONE_BRIDGE_IN) > 0) {
            return; // nothing stands here but the lid of a cellar, or there just is no bridge
        }
        final BlockPos door = front.get().at().atY(floor);
        final Direction out = front.get().side();
        final Direction beside = out.getClockWise();
        int start = 1;
        int height = floor;
        while (top(door.relative(out, start)).isPresent()) {
            height = top(door.relative(out, start)).getAsInt();
            if (++start > AT_THE_RIM + 1) {
                return;
            }
        }
        final BlockPos first = door.relative(out, start).atY(height);
        final int half = front.get().width() >= WIDE ? 1 : 0;
        final int length = SHORTEST + dice.nextInt(LONGEST - SHORTEST + 1);
        for (int across = -half - 1; across <= half + 1; across++) {
            final boolean beam = Math.abs(across) > half;
            final int until = length - dice.nextInt(3);
            BlockPos railed = null;
            for (int n = 0; n < until; n++) {
                final BlockPos p = first.relative(out, n).relative(beside, across);
                if (island.contains(column(p.getX(), p.getZ())) || blocks.containsKey(p)) {
                    continue;
                }
                if (!beam) {
                    if (n < 2 || dice.nextInt(5) > 0) { // a plank is gone here and there
                        blocks.put(p, slab.defaultBlockState());
                    }
                    continue;
                }
                blocks.put(p, planks.defaultBlockState());
                if (n > 0 && dice.nextInt(4) == 0) {
                    continue; // and so is a piece of the rail
                }
                blocks.put(p.above(), fence.defaultBlockState());
                if (p.relative(out.getOpposite()).equals(railed)) {
                    blocks.computeIfPresent(p.above(), (at, rail) -> rail.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(out.getOpposite()), true));
                    blocks.computeIfPresent(railed.above(), (at, rail) -> rail.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(out), true));
                }
                railed = p;
            }
        }
    }

    /** How high the ground in the column of {@code p} is, if there is any near the floor. */
    private OptionalInt top(BlockPos p) {
        return IntStream.rangeClosed(floor - THICKNESS, floor).filter(y -> blocks.containsKey(p.atY(y))).max();
    }

    private Set<Long> treeless() {
        final Set<Long> near = new HashSet<>();
        steps.forEach((c, step) -> {
            if (step.down() < TREES_FROM || inPlot(step.x(), step.z(), pad)) {
                near.add(c);
            }
        });
        return near;
    }

    /**
     * The ground from before 0.235.0, for the islands that were growing when the mod was updated: a round plot of {@code pad} blocks
     * to each side, and rings around it that each go down one block.
     */
    static void layRound(TerrainBuffers buffers, BlockPos center, int gy, int pad, BlockState surface, BlockState fill) {
        final Map<BlockPos, BlockState> blockMap = buffers.blockMap();
        final List<BlockPos> surfaceList = buffers.surfaceList();
        final int pad2 = pad * pad;
        for (int dx = -pad; dx <= pad; dx++) {
            for (int dz = -pad; dz <= pad; dz++) {
                if (dx * dx + dz * dz > pad2) {
                    continue;
                }
                final int wx = center.getX() + dx;
                final int wz = center.getZ() + dz;
                for (int y = gy + 1; y <= gy + HEADROOM; y++) {
                    blockMap.remove(new BlockPos(wx, y, wz));
                }
                blockMap.put(new BlockPos(wx, gy, wz), surface);
                blockMap.put(new BlockPos(wx, gy - 1, wz), fill);
                blockMap.put(new BlockPos(wx, gy - 2, wz), fill);
            }
        }
        surfaceList.removeIf(p -> {
            final int dx = p.getX() - center.getX();
            final int dz = p.getZ() - center.getZ();
            if (dx * dx + dz * dz > pad2) {
                return false;
            }
            // The pad is three blocks thick. Where the island lies lower, the gap would be a dark cave under the building.
            for (int y = p.getY(); y < gy - 2; y++) {
                blockMap.put(new BlockPos(p.getX(), y, p.getZ()), fill);
            }
            return true;
        });
        bankRound(blockMap, surfaceList, center, gy, pad, fill);
    }

    private static void bankRound(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList, BlockPos center,
                                int gy, int pad, BlockState fill) {
        for (int i = 0; i < surfaceList.size(); i++) {
            final BlockPos p = surfaceList.get(i);
            final int dx = p.getX() - center.getX();
            final int dz = p.getZ() - center.getZ();
            final int top = gy - (int) Math.ceil(Math.sqrt(dx * dx + dz * dz) - pad);
            final BlockState ground = blockMap.get(p);
            if (p.getY() >= top || ground == null || blockMap.containsKey(p.above())) {
                continue;
            }
            for (int y = p.getY(); y < top; y++) {
                blockMap.put(new BlockPos(p.getX(), y, p.getZ()), fill);
            }
            final BlockPos raised = new BlockPos(p.getX(), top, p.getZ());
            blockMap.put(raised, ground);
            surfaceList.set(i, raised);
        }
    }

    static long column(int x, int z) {
        return BlockPos.asLong(x, 0, z);
    }
}
