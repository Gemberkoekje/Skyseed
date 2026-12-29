package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the structures of an island are built: the boxes of all their pieces — a village's shops, lanes and fields, a
 * mansion's wings. They reach far beyond the island itself, so the room for a new island is checked against this as well
 * ({@link IslandClearance}), and everything that finishes a structure (lanes, foundations, villagers, snow) stays inside
 * it. Before, those passes worked on a square around the centre and changed whatever else stood in it.
 */
public final class Footprint {
    /** How far outside its lane a bridge puts its railing. */
    private static final int RAIL = 1;
    /** How far below a floor that hangs over the edge the foundation looks for ground to stand on. */
    private static final int FOUNDATION = 8;
    /** How far above a lane tree trunks and leaves are cleared away. */
    private static final int LANE_HEADROOM = 9;

    private final List<BoundingBox> pieces;
    private final List<BoundingBox> room;
    private final LongSet columns = new LongOpenHashSet();
    private int minX = Integer.MAX_VALUE;
    private int minZ = Integer.MAX_VALUE;
    private int maxX = Integer.MIN_VALUE;
    private int maxZ = Integer.MIN_VALUE;

    private Footprint(List<BoundingBox> pieces, List<BoundingBox> room) {
        this.pieces = List.copyOf(pieces);
        this.room = List.copyOf(room);
        for (final BoundingBox box : room) {
            minX = Math.min(minX, box.minX());
            minZ = Math.min(minZ, box.minZ());
            maxX = Math.max(maxX, box.maxX());
            maxZ = Math.max(maxZ, box.maxZ());
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    columns.add(BlockPos.asLong(x, 0, z));
                }
            }
        }
    }

    /** The footprint of every structure of {@code plan}. Always the same for the same plan, whatever is in the world. */
    public static Footprint of(ServerLevel level, IslandPlan plan) {
        final List<BoundingBox> pieces = new ArrayList<>();
        final List<BoundingBox> room = new ArrayList<>();
        for (final IslandPlan.JigsawSite site : plan.jigsaws()) {
            final Footprint one = of(level, site);
            pieces.addAll(one.pieces);
            room.addAll(one.room);
        }
        return new Footprint(pieces, room);
    }

    /** The footprint of one structure; empty if its pool isn't there, since nothing is built then either. */
    public static Footprint of(ServerLevel level, IslandPlan.JigsawSite site) {
        if (!Lookup.hasTemplatePool(level.registryAccess(), site.pool())) {
            return new Footprint(List.of(), List.of());
        }
        final var pool = Lookup.templatePool(level.registryAccess(), site.pool());
        final List<BoundingBox> pieces = site.rotation().isPresent()
                ? Jigsaw.singlePieceBoxes(level, pool, site.origin(), site.rotation().get())
                : Jigsaw.pieceBoxes(level, pool, site.target(), site.depth(), site.origin(), site.layout());
        if (site.reach() == 0) {
            return new Footprint(pieces, pieces);
        }
        // Only a structure with a reach gets lanes, bridges and foundations, and those go a little outside its pieces.
        // A home that takes the place of a surplus shop can be taller than that shop, and which lots get one isn't known yet.
        final int filler = site.capFiller().isEmpty() || !Lookup.hasTemplatePool(level.registryAccess(), site.capFiller()) ? 0
                : Jigsaw.tallest(level, Lookup.templatePool(level.registryAccess(), site.capFiller()));
        final int height = Math.max(LANE_HEADROOM, filler - 1);
        final List<BoundingBox> room = new ArrayList<>();
        for (final BoundingBox b : pieces) {
            room.add(new BoundingBox(b.minX() - RAIL, b.minY() - FOUNDATION, b.minZ() - RAIL,
                    b.maxX() + RAIL, Math.max(b.maxY(), b.minY() + height), b.maxZ() + RAIL));
        }
        return new Footprint(pieces, room);
    }

    /** One square of {@code reach} blocks to each side of {@code origin}, for finishing a structure without a plan. */
    public static Footprint around(BlockPos origin, int reach) {
        final List<BoundingBox> box = List.of(new BoundingBox(origin.getX() - reach, origin.getY() - FOUNDATION,
                origin.getZ() - reach, origin.getX() + reach, origin.getY() + LANE_HEADROOM, origin.getZ() + reach));
        return new Footprint(box, box);
    }

    public boolean isEmpty() {
        return pieces.isEmpty();
    }

    /** The box of every piece of the structures. */
    public List<BoundingBox> pieces() {
        return pieces;
    }

    /** Every box the structures may change something in: their pieces, and the room for railings and foundations. */
    public List<BoundingBox> room() {
        return room;
    }

    /** Whether the structures may change something in this column. */
    public boolean covers(int x, int z) {
        return columns.contains(BlockPos.asLong(x, 0, z));
    }

    /** Whether the structures may change something in this block. */
    public boolean needs(int x, int y, int z) {
        return covers(x, z) && isInOneOf(room, x, y, z);
    }

    /** Whether this block is part of one of the pieces themselves. */
    public boolean contains(BlockPos p) {
        return covers(p.getX(), p.getZ()) && isInOneOf(pieces, p.getX(), p.getY(), p.getZ());
    }

    private static boolean isInOneOf(List<BoundingBox> boxes, int x, int y, int z) {
        for (final BoundingBox b : boxes) {
            if (x >= b.minX() && x <= b.maxX() && y >= b.minY() && y <= b.maxY() && z >= b.minZ() && z <= b.maxZ()) {
                return true;
            }
        }
        return false;
    }

    public int minX() {
        return minX;
    }

    public int minZ() {
        return minZ;
    }

    public int maxX() {
        return maxX;
    }

    public int maxZ() {
        return maxZ;
    }
}
