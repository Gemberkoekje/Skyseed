package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.theme.GroundEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Pond;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Carves a contained water feature (pond blob or meandering river) into the island top, walls any open edge into a
 * containing ring so the pool can't sheet off the rim, dresses the bed/shore with sand/clay/gravel, and scatters
 * water plants and shore banks across the exact carved columns.
 */
final class PondCarver {
    private PondCarver() {}

    private static final int[][] NEIGHBORS_8 = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    /** Strength of the pond's harmonic edge wobble (up to ~28%). */
    private static final double POND_RIM_WOBBLE = 0.28;

    /**
     * Water surface for a pond: flush with the island's top at the pond's rim, not the un-domed base
     * ({@code center.getY()}). The top is domed up by {@code topDome} at the centre, so filling to the
     * base would leave the pool recessed several blocks below the surface; this lifts it to the surface
     * and only digs {@code depth} down from there.
     */
    static int pondWaterY(BlockPos center, int topDome, int baseRadius, Pond pond) {
        final int r = Math.max(1, pond.radius());
        final double t = Math.min(1.0, (double) r / Math.max(1, baseRadius));
        final double bulge = Math.max(0.0, 1.0 - t * t);
        return center.getY() + (int) Math.round(topDome * bulge);
    }

    private static long colKey(int dx, int dz) {
        return (((long) dx) << 32) | (dz & 0xffffffffL);
    }

    /** The lowest carved-fluid Y in a column (its floor), scanned down from the surface — so the bed and plants follow
     *  a sloped basin's per-column depth, not a single uniform bottom. {@code deepest} bounds the scan. Tests any fluid,
     *  not just water, so a LAVA lake's bed is lined on its real floor too (a water-only check returned {@code waterY}
     *  immediately for lava, stamping the bed one block under the lava surface instead of on the floor). */
    private static int pondFloorY(Map<BlockPos, BlockState> blockMap, int wx, int wz, int waterY, int deepest) {
        int f = waterY;
        while (f - 1 >= deepest && isFluid(blockMap, new BlockPos(wx, f - 1, wz))) {
            f--;
        }
        return f;
    }

    /**
     * Carve a contained water feature. A {@code pond} is an irregular blob in the centre; a
     * {@code river} is a meandering channel across the island. Each candidate column is only carved
     * where the island body reaches below the pool floor, so the water can never hang off the rim
     * (the fix for islands losing a side). Returns the carved columns (packed dx,dz) so plants, banks
     * and water mobs match the exact carved shape.
     */
    static Set<Long> carvePond(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList, BlockPos center,
                               int topDome, int waterY, int baseRadius, Pond pond, BlockState water, RandomSource random) {
        final int bottomY = waterY - Math.max(0, pond.depth() - 1);
        final int ceil = center.getY() + topDome + 1; // strip the dome cap above the water surface
        final Set<Long> carved = new HashSet<>();

        final List<int[]> candidates = pond.isRiver()
                ? riverColumns(pond, baseRadius, random)
                : pondColumns(pond, baseRadius, random);

        // For a sloped basin, the floor rises toward the rim: full depth across a flat centre, then shallowing to 1 at
        // the edge — matching the island body's teardrop taper, so the shore is shallow (rests on the rim) not sheer.
        double maxDist = 1.0;
        if (pond.slope()) {
            for (int[] c : candidates) maxDist = Math.max(maxDist, Math.sqrt((double) c[0] * c[0] + (double) c[1] * c[1]));
        }
        final double flatTo = maxDist * 0.55; // the central this-fraction stays full depth

        for (int[] c : candidates) {
            final int wx = center.getX() + c[0];
            final int wz = center.getZ() + c[1];
            int colBottomY = bottomY;
            if (pond.slope()) {
                final double dist = Math.sqrt((double) c[0] * c[0] + (double) c[1] * c[1]);
                final int depth = dist <= flatTo ? pond.depth()
                        : Math.max(1, (int) Math.round(pond.depth() * (maxDist - dist) / Math.max(1.0, maxDist - flatTo)));
                colBottomY = waterY - Math.max(0, depth - 1);
            }
            // Containment: only carve where the island body sits below this column's floor, so water always rests
            // on solid ground (no carving past the rim, no floating slabs).
            if (!blockMap.containsKey(new BlockPos(wx, colBottomY - 1, wz))) {
                continue;
            }
            for (int y = waterY + 1; y <= ceil; y++) {
                blockMap.remove(new BlockPos(wx, y, wz));
            }
            for (int y = colBottomY; y <= waterY; y++) {
                blockMap.put(new BlockPos(wx, y, wz), water);
            }
            carved.add(colKey(c[0], c[1]));
        }
        surfaceList.removeIf(p -> carved.contains(colKey(p.getX() - center.getX(), p.getZ() - center.getZ())));
        return carved;
    }

    /**
     * Contain a carved pool and dress it with water-side materials. Every land column touching the water has
     * any gap below the surface walled up to {@code waterY} (the "ring of dirt" that keeps the pool from
     * sheeting off the edge); the bed gets sand/clay/gravel, and the shore gets sandy/gravelly patches. Runs
     * before plants and banks so decorations sit on the finished, contained edge.
     */
    static void containPond(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList, BlockPos center,
                            int waterY, int bottomY, BlockState surface, BlockState fill, Set<Long> carved, RandomSource random,
                            boolean contain) {
        // 1) Pond bed: the block the water rests on, seen through the surface (per-column floor for a sloped basin).
        for (long k : carved) {
            final int bx = center.getX() + (int) (k >> 32), bz = center.getZ() + (int) k;
            final BlockPos floor = new BlockPos(bx, pondFloorY(blockMap, bx, bz, waterY, bottomY) - 1, bz);
            if (blockMap.containsKey(floor)) {
                final BlockState bed = pondBed(random);
                if (bed != null) {
                    blockMap.put(floor, bed);
                }
            }
        }
        // 2) Containing ring + shore: every land column touching the water.
        // A river/contained pool runs to the rim and would otherwise sheet off all along its banks; wall it into a
        // contained basin, keeping only a few coarse stretches open as deliberate falls. Rolled only when containing, so
        // a plain pond's later RNG (and generation) is unchanged.
        final long riverSalt = contain ? random.nextLong() : 0L;
        final Set<Long> handled = new HashSet<>();
        final List<BlockPos> newRim = new ArrayList<>();
        for (long k : carved) {
            final int dx = (int) (k >> 32);
            final int dz = (int) k;
            for (int[] n : NEIGHBORS_8) {
                final int ndx = dx + n[0];
                final int ndz = dz + n[1];
                final long nk = colKey(ndx, ndz);
                if (carved.contains(nk) || !handled.add(nk)) {
                    continue;
                }
                final int nx = center.getX() + ndx;
                final int nz = center.getZ() + ndz;
                // The ring needs island body beneath the floor to rest on. With none: a plain POND leaves it open (a
                // rare, acceptable small waterfall); a RIVER or CONTAINED pool would otherwise spill all along the rim,
                // so it gets walled (a thin lip hung over the void) except at a few coarse stretches kept open as falls.
                if (!blockMap.containsKey(new BlockPos(nx, bottomY - 1, nz)) && (!contain || waterfallHere(ndx, ndz, riverSalt))) {
                    continue;
                }
                final BlockPos top = new BlockPos(nx, waterY, nz);
                if (blockMap.containsKey(top)) {
                    // A flush/higher bank — already contains the water; just give the waterline a sandy touch.
                    final BlockState shore = pondShore(random, null);
                    if (shore != null) {
                        blockMap.put(top, shore);
                    }
                    continue;
                }
                // An open, lower edge: wall it up to the water surface so the pool can't spill here.
                for (int y = bottomY; y < waterY; y++) {
                    final BlockPos p = new BlockPos(nx, y, nz);
                    if (!blockMap.containsKey(p)) {
                        blockMap.put(p, fill);
                    }
                }
                blockMap.put(top, pondShore(random, surface));
                newRim.add(top);
            }
        }
        surfaceList.addAll(newRim); // decorations may grow on the new ring; stale lower entries are skipped (now buried)
    }

    /**
     * Fill the columns of a pool that are open at a side, where it reaches the very edge of the island: no water runs off an
     * island with a shape of its own.
     *
     * @return the columns that are still water
     */
    static Set<Long> closeRim(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList, BlockPos center, int waterY,
                              BlockState surface, BlockState fill, Set<Long> carved) {
        final Set<Long> open = carved.stream().filter(k -> {
            BlockPos p = new BlockPos(center.getX() + (int) (k >> 32), waterY, center.getZ() + (int) (long) k);
            for (; isFluid(blockMap, p); p = p.below()) {
                if (isOpen(blockMap, p)) {
                    return true;
                }
            }
            return false;
        }).collect(Collectors.toSet());
        for (final long k : open) {
            final BlockPos top = new BlockPos(center.getX() + (int) (k >> 32), waterY, center.getZ() + (int) k);
            for (BlockPos p = top; isFluid(blockMap, p); p = p.below()) {
                blockMap.put(p, p.equals(top) ? surface : fill);
            }
            surfaceList.add(top);
        }
        return carved.stream().filter(k -> !open.contains(k)).collect(Collectors.toSet());
    }

    /** Whether water or lava at {@code p} would run out of the island, to a side or down. */
    static boolean isOpen(Map<BlockPos, BlockState> blockMap, BlockPos p) {
        return !blockMap.containsKey(p.below()) || Direction.Plane.HORIZONTAL.stream().anyMatch(side -> !blockMap.containsKey(p.relative(side)));
    }

    /**
     * Soften the banks of a carved pool: step the land down toward the waterline in concentric rings, turning a
     * sheer channel into a gentle slope. For natural variation, each island leaves its banks <em>steep</em>, fully
     * <em>sloped</em>, or a coherent <em>mix</em> of the two. Only ever lowers land that sits above the water surface,
     * so it can't spill the pool — and the flush inner ring it creates is exactly where sugar cane can then grow.
     */
    static void terraceBanks(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList, BlockPos center,
                             int waterY, Set<Long> carved, BlockState surface, RandomSource random, boolean river) {
        if (carved.isEmpty()) {
            return;
        }
        final float style = random.nextFloat();
        if (!river && style < 0.34f) {
            return; // STEEP island — leave the carve sheer (ponds only; a river always softens so it never reads as a trench)
        }
        final boolean mixed = !river && style >= 0.67f; // a river fully slopes; a pond may be STEEP / SLOPED / MIXED
        final int steps = 2 + random.nextInt(2); // slope length: 2-3 rings out from the water
        final long salt = random.nextLong(); // a per-island pattern for the mixed style

        // Current surface height per column, from the contained surface list.
        final Map<Long, Integer> topByCol = new HashMap<>();
        for (BlockPos p : surfaceList) {
            topByCol.merge(colKey(p.getX() - center.getX(), p.getZ() - center.getZ()), p.getY(), Math::max);
        }

        final Map<Long, BlockPos> lowered = new HashMap<>(); // column -> its new (lowered) surface block
        final Set<Long> seen = new HashSet<>(carved);
        Set<Long> prev = carved;
        for (int d = 1; d <= steps; d++) {
            final int targetY = waterY + (d - 1); // ring 1 sits flush with the water; each ring out rises one block
            final Set<Long> ring = new HashSet<>();
            for (long k : prev) {
                final int dx = (int) (k >> 32);
                final int dz = (int) k;
                for (int[] n : NEIGHBORS_8) {
                    final long nk = colKey(dx + n[0], dz + n[1]);
                    if (!seen.add(nk)) {
                        continue;
                    }
                    ring.add(nk);
                    final int wx = center.getX() + dx + n[0];
                    final int wz = center.getZ() + dz + n[1];
                    if (mixed && !slopeHere(wx, wz, salt)) {
                        continue; // this stretch stays steep
                    }
                    final Integer top = topByCol.get(nk);
                    if (top == null || top <= targetY) {
                        continue; // off-island, or already at/below the step height (only ever lower, never raise)
                    }
                    for (int y = targetY + 1; y <= top; y++) {
                        blockMap.remove(new BlockPos(wx, y, wz));
                    }
                    final BlockPos newTop = new BlockPos(wx, targetY, wz);
                    blockMap.put(newTop, surface);
                    lowered.put(nk, newTop);
                    topByCol.put(nk, targetY);
                }
            }
            prev = ring;
        }

        if (!lowered.isEmpty()) {
            surfaceList.removeIf(p -> lowered.containsKey(colKey(p.getX() - center.getX(), p.getZ() - center.getZ())));
            surfaceList.addAll(lowered.values());
        }
    }

    /** Coherent ~8-block-region gate for the "mixed" bank style: some stretches slope, others stay steep. */
    private static boolean slopeHere(int wx, int wz, long salt) {
        long h = (((long) (wx >> 3)) * 0x9E3779B97F4A7C15L) ^ (((long) (wz >> 3)) * 0xC2B2AE3D27D4EB4FL) ^ salt;
        h ^= h >>> 31;
        return (h & 1L) == 0L;
    }

    /** Coarse ~8-block-region gate for the few rim stretches where a contained river is still left open as a waterfall. */
    private static boolean waterfallHere(int wx, int wz, long salt) {
        long h = (((long) (wx >> 3)) * 0x85EBCA77C2B2AE63L) ^ (((long) (wz >> 3)) * 0x9E3779B97F4A7C15L) ^ salt;
        h ^= h >>> 29;
        return Math.floorMod(h, 4L) == 0L; // ~1 in 4 rim regions spills; the rest is walled into the channel
    }

    /** Pond-bed material: mostly sand, some gravel and clay. @return the bed block, or {@code null} to keep the island's own block. */
    static BlockState pondBed(RandomSource random) {
        final float x = random.nextFloat();
        if (x < 0.30f) {
            return Blocks.SAND.defaultBlockState();
        }
        if (x < 0.50f) {
            return Blocks.GRAVEL.defaultBlockState();
        }
        if (x < 0.62f) {
            return Blocks.CLAY.defaultBlockState();
        }
        return null; // keep the existing island body
    }

    /** Shore material at the waterline: sandy/gravelly patches, otherwise {@code fallback}. @return the shore block, or {@code fallback} (which may be {@code null} = leave as-is). */
    static BlockState pondShore(RandomSource random, BlockState fallback) {
        final float x = random.nextFloat();
        if (x < 0.22f) {
            return Blocks.SAND.defaultBlockState();
        }
        if (x < 0.35f) {
            return Blocks.GRAVEL.defaultBlockState();
        }
        return fallback;
    }

    /** How far a pond reaches from the middle at most, with the ring of ground around it. */
    static double reach(Pond pond, int baseRadius) {
        return pondRadius(pond, baseRadius) * (1 + POND_RIM_WOBBLE) + 2;
    }

    private static int pondRadius(Pond pond, int baseRadius) {
        return Math.max(1, Math.min(pond.radius(), (int) Math.round(baseRadius * pond.extent())));
    }

    /** Candidate columns for an irregular radial pond — a few angular harmonics give it a blobby, non-round edge. */
    private static List<int[]> pondColumns(Pond pond, int baseRadius, RandomSource random) {
        final List<int[]> out = new ArrayList<>();
        // Keep the pool inside the island (extent·baseRadius, default 0.5) so its rim always has solid ground for the
        // containment ring to wall against — overshooting the rim is what made it overflow. A theme can raise extent
        // for a near island-filling lake (huge water islands), trading rim width for a bigger pool.
        final int r = pondRadius(pond, baseRadius);
        final RimNoise edge = RimNoise.sample(random, POND_RIM_WOBBLE);
        final int maxR = (int) Math.ceil(r * 1.25) + 1;
        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dz = -maxR; dz <= maxR; dz++) {
                final double dist = Math.sqrt((double) dx * dx + (double) dz * dz);
                final double angle = Math.atan2(dz, dx);
                if (dist <= edge.rim(r, angle)) {
                    out.add(new int[]{dx, dz});
                }
            }
        }
        return out;
    }

    /** Candidate columns for a meandering river channel cut across the island ({@code radius} = half-width). */
    private static List<int[]> riverColumns(Pond pond, int baseRadius, RandomSource random) {
        final List<int[]> out = new ArrayList<>();
        final double half = Math.max(1.0, pond.radius());
        final double phi = random.nextDouble() * Math.PI * 2;
        final double dirX = Math.cos(phi), dirZ = Math.sin(phi);
        final double perpX = -dirZ, perpZ = dirX;
        final double mAmp = half * 1.6;
        final double mFreq = 0.16 + random.nextDouble() * 0.12;
        final double mPhase = random.nextDouble() * Math.PI * 2;
        final int maxR = (int) Math.ceil(baseRadius * 1.5) + 2;
        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dz = -maxR; dz <= maxR; dz++) {
                final double along = dx * dirX + dz * dirZ;
                final double perp = dx * perpX + dz * perpZ;
                final double centerline = mAmp * Math.sin(along * mFreq + mPhase);
                if (Math.abs(perp - centerline) <= half) {
                    out.add(new int[]{dx, dz});
                }
            }
        }
        return out;
    }

    /** Scatter water plants through the carved water columns: lily pads on the surface, kelp/seagrass/coral on the floor. */
    static void placePondPlants(Map<BlockPos, BlockState> blockMap, BlockPos center, int waterY, Pond pond, Set<Long> carved, RandomSource random) {
        if (pond.plants().isEmpty()) {
            return;
        }
        final int bottomY = waterY - Math.max(0, pond.depth() - 1);
        for (long k : carved) {
            final int wx = center.getX() + (int) (k >> 32);
            final int wz = center.getZ() + (int) k;
            final int floorY = pondFloorY(blockMap, wx, wz, waterY, bottomY); // per-column floor for a sloped basin
            float roll = random.nextFloat();
            for (GroundEntry g : pond.plants()) {
                roll -= g.chance();
                if (roll < 0) {
                    if (Lookup.hasBlock(g.block())) {
                        plantInPond(blockMap, wx, wz, waterY, floorY, g.block());
                    }
                    break;
                }
            }
        }
    }

    /** Place one water plant in a pond column; type decides placement (surface lily vs floor-rooted vs coral). */
    private static void plantInPond(Map<BlockPos, BlockState> blockMap, int wx, int wz, int waterY, int bottomY, Id id) {
        final BlockPos floor = new BlockPos(wx, bottomY, wz); // lowest water block, resting on the island body
        switch (id.path()) {
            // The last three are of Biomes We've Gone; they float too.
            case "lily_pad", "tiny_lily_pads", "flowering_tiny_lily_pads", "water_silk" ->
                    blockMap.put(new BlockPos(wx, waterY + 1, wz), Lookup.blockState(id));
            case "ice", "packed_ice" -> { // a floe; what grows below it stays there, so only where there is room
                final BlockPos top = new BlockPos(wx, waterY, wz);
                if (waterY > bottomY && blockMap.getOrDefault(top, Blocks.WATER.defaultBlockState()).is(Blocks.WATER)) {
                    blockMap.put(top, Lookup.blockState(id));
                }
            }
            case "kelp", "kelp_plant" -> {
                for (int y = bottomY; y <= waterY; y++) {
                    blockMap.put(new BlockPos(wx, y, wz), (y == waterY ? Blocks.KELP : Blocks.KELP_PLANT).defaultBlockState());
                }
            }
            case "tall_seagrass" -> {
                if (bottomY + 1 <= waterY) {
                    blockMap.put(floor, Blocks.TALL_SEAGRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
                    blockMap.put(floor.above(), Blocks.TALL_SEAGRASS.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
                } else {
                    // A depth-1 column (floor == water surface) has no room for a two-tall plant; a lone LOWER half is an
                    // invalid state that pops on the next block update. Fall back to short seagrass so the column still
                    // gets a plant.
                    blockMap.put(floor, Blocks.SEAGRASS.defaultBlockState());
                }
            }
            case "wild_rice" -> {
                // Farmer's Delight wild rice: a two-tall waterlogged plant that stands at the water SURFACE (panicles
                // above the waterline), NOT floor-rooted like seagrass. Lower half occupies the top water block
                // (waterlogged, water still below/around it); upper half sits in the air above. Written generically via
                // the HALF property so it isn't hard-coupled to FD — any two-tall waterlogged plant placed here reads the
                // same. Reached only when the block resolves (placePondPlants gates on Lookup.hasBlock), so it's inert
                // without Farmer's Delight.
                BlockState rice = Lookup.blockState(id);
                BlockState lower = rice.hasProperty(DoublePlantBlock.HALF)
                        ? rice.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER) : rice;
                if (lower.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    lower = lower.setValue(BlockStateProperties.WATERLOGGED, Boolean.TRUE);
                }
                blockMap.put(new BlockPos(wx, waterY, wz), lower);
                if (rice.hasProperty(DoublePlantBlock.HALF)) {
                    blockMap.put(new BlockPos(wx, waterY + 1, wz),
                            rice.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
                }
            }
            default -> {
                BlockState st = Lookup.blockState(id);
                if (st.hasProperty(BlockStateProperties.WATERLOGGED)) {
                    st = st.setValue(BlockStateProperties.WATERLOGGED, Boolean.TRUE); // coral fans, sea pickle, …
                }
                blockMap.put(floor, st);
            }
        }
    }

    /** Grow shore plants (e.g. sugar cane) on the ring of land right at the carved water's edge. */
    static void placePondBanks(Map<BlockPos, BlockState> blockMap, List<BlockPos> surfaceList,
                               BlockPos center, Pond pond, Set<Long> carved, RandomSource random) {
        if (pond.bank().isEmpty() || carved.isEmpty()) {
            return;
        }
        for (BlockPos col : surfaceList) { // carved columns were already removed from surfaceList
            final int dx = col.getX() - center.getX();
            final int dz = col.getZ() - center.getZ();
            // The bank ring: a column whose 4-neighbour is carved water. (Sugar cane gets a stricter, exact check in
            // bankPlant — water must sit beside its *supporting* block at the same Y, or it pops on a steep bank.)
            final boolean waterAdjacent = carved.contains(colKey(dx + 1, dz)) || carved.contains(colKey(dx - 1, dz))
                    || carved.contains(colKey(dx, dz + 1)) || carved.contains(colKey(dx, dz - 1));
            if (!waterAdjacent) {
                continue;
            }
            final BlockPos above = col.above();
            if (blockMap.containsKey(above)) {
                continue;
            }
            float roll = random.nextFloat();
            for (GroundEntry g : pond.bank()) {
                roll -= g.chance();
                if (roll < 0) {
                    if (Lookup.hasBlock(g.block())) {
                        bankPlant(blockMap, above, g.block(), random);
                    }
                    break;
                }
            }
        }
    }

    /** Place a bank plant; sugar cane stacks 1-3 tall, everything else is a single block. */
    private static void bankPlant(Map<BlockPos, BlockState> blockMap, BlockPos above, Id id, RandomSource random) {
        final BlockState state = Lookup.blockState(id);
        if (id.path().equals("sugar_cane")) {
            final int h = 1 + random.nextInt(3); // 1-3 tall (rolled regardless of placement, to keep generation deterministic)
            if (!caneCanStand(blockMap, above.below())) {
                return; // would pop on the first tick — only grow cane where water sits beside its supporting block
            }
            for (int i = 0; i < h; i++) {
                blockMap.put(above.above(i), state);
            }
        } else {
            blockMap.put(above, state);
        }
    }

    /** Sugar cane survives only on dirt/sand-type ground with water at the same Y horizontally beside it — else it pops. */
    private static boolean caneCanStand(Map<BlockPos, BlockState> blockMap, BlockPos support) {
        final BlockState soil = blockMap.get(support);
        if (soil == null || !(soil.is(BlockTags.DIRT) || soil.is(Blocks.SAND) || soil.is(Blocks.RED_SAND))) {
            return false;
        }
        return isWater(blockMap, support.east()) || isWater(blockMap, support.west())
                || isWater(blockMap, support.north()) || isWater(blockMap, support.south());
    }

    /**
     * Remove every sugar cane that can no longer stand, the whole stalk at once. {@link #bankPlant} only plants cane that
     * can, but the passes after the pond may dig out or replace the block under it or the water beside that block.
     * A lily pad goes too if its water has gone, to the roots of a mangrove for example.
     * Consumes no randomness, so an island where all of it stands is unchanged.
     */
    static void dropStranded(Map<BlockPos, BlockState> blockMap) {
        final List<BlockPos> stranded = new ArrayList<>();
        final List<BlockPos> pads = new ArrayList<>();
        for (final Map.Entry<BlockPos, BlockState> e : blockMap.entrySet()) {
            final BlockPos below = e.getKey().below();
            if (e.getValue().is(Blocks.SUGAR_CANE) && !isCane(blockMap, below) && !caneCanStand(blockMap, below)) {
                stranded.add(e.getKey());
            } else if (e.getValue().is(Blocks.LILY_PAD) && !isWater(blockMap, below)
                    && !(blockMap.getOrDefault(below, Blocks.AIR.defaultBlockState()).getBlock() instanceof IceBlock)) {
                pads.add(e.getKey());
            }
        }
        pads.forEach(blockMap::remove);
        for (final BlockPos foot : stranded) {
            for (BlockPos p = foot; isCane(blockMap, p); p = p.above()) {
                blockMap.remove(p);
            }
        }
    }

    private static boolean isCane(Map<BlockPos, BlockState> blockMap, BlockPos p) {
        final BlockState s = blockMap.get(p);
        return s != null && s.is(Blocks.SUGAR_CANE);
    }

    private static boolean isWater(Map<BlockPos, BlockState> blockMap, BlockPos p) {
        final BlockState s = blockMap.get(p);
        return s != null && s.getFluidState().is(FluidTags.WATER);
    }

    /** Any carved fluid (water or lava). Used by {@link #pondFloorY} so a lava lake's floor is found like a pond's. */
    private static boolean isFluid(Map<BlockPos, BlockState> blockMap, BlockPos p) {
        final BlockState s = blockMap.get(p);
        return s != null && !s.getFluidState().isEmpty();
    }
}
