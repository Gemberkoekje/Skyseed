package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The Nether Fortress as a small jigsaw network (SKYJIGSAWPLAN §4d), modelled on vanilla's NetherFortressPieces but
 * with a tight, BOUNDED vocabulary so one seed doesn't sprawl to the horizon. A <em>keep</em> with the caged blaze
 * spawner is the start; self-connecting arcaded <em>bridge spans</em> (a 5-wide deck on arches over a glowing magma
 * channel) march out over the void; and a railed wart-garden <em>end</em> caps each run. The theme bounds it with a
 * low {@code depth} and a {@code span_} cap (surplus spans become ends), so the fortress stays a compact, varied
 * branching bridge rather than vanilla's depth-30 sprawl. The standalone {@code blaze_room} (the 5% rare roll on Large
 * Nether seeds) is kept too. Every deck/connector sits at {@link #DECK}, two blocks up on the arch base, so the pieces
 * tile cleanly. See PLANOFPLANS.md.
 */
public final class NetherFortressTemplates {
    private NetherFortressTemplates() {}

    private static final int DECK = 2;   // walkway deck height — connectors sit here so pieces tile
    private static final int BAY = 4;    // one arcade bay: a span is x = 0..3, the next pillar lands at x = 4
    private static final int MAX = 8;    // the 9×9 blaze chamber's far wall, and its middle
    private static final int MID = 4;
    private static final BlockState BRICK = Blocks.NETHER_BRICKS.defaultBlockState();
    private static final String SPANS = "skyseed:nether_fortress/spans";

    public static void generateInto(Path dir) throws IOException {
        StructureParts.writeIfAbsent(dir.resolve("keep.nbt"), keep());
        StructureParts.writeIfAbsent(dir.resolve("span_bridge.nbt"), spanBridge());
        StructureParts.writeIfAbsent(dir.resolve("span_balcony.nbt"), spanBalcony());
        StructureParts.writeIfAbsent(dir.resolve("span_crossing.nbt"), spanCrossing());
        StructureParts.writeIfAbsent(dir.resolve("span_stair_down.nbt"), spanStairDown());
        StructureParts.writeIfAbsent(dir.resolve("end.nbt"), end());
        StructureParts.writeIfAbsent(dir.resolve("blaze_room.nbt"), blazeRoom());
    }

    /**
     * The start: the blaze {@link #chamber} on a short arch base, with its gate on the {@code bridge} connector out the +X
     * side. The bridges end over the void, so steps on the other side lead up from the ground to a second gate. The island
     * anchor ({@code bottom}) sits at its base.
     */
    private static Built keep() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        chamber(m, bes, DECK, true);
        // Arch base: a pillar at every corner and mid-side, arches between them; a magma brazier glows under the centre.
        for (int i = 0; i <= MAX; i += MID) {
            for (final int edge : new int[]{0, MAX}) {
                StructureParts.fill(m, i, i, 0, 1, edge, edge, BRICK);
                StructureParts.fill(m, edge, edge, 0, 1, i, i, BRICK);
            }
        }
        for (int i = 1; i < MAX; i += 2) {
            final boolean springs = i % MID == 1; // rises off the pillar before it, else comes down on the one after it
            for (final int edge : new int[]{0, MAX}) {
                m.put(new BlockPos(i, 1, edge), corbel(springs ? Direction.WEST : Direction.EAST));
                m.put(new BlockPos(edge, 1, i), corbel(springs ? Direction.NORTH : Direction.SOUTH));
            }
        }
        m.put(new BlockPos(MID, 1, MID), Blocks.MAGMA_BLOCK.defaultBlockState());
        for (int z = MID - 1; z <= MID + 1; z++) { // the way up from the ground
            m.put(new BlockPos(-2, 0, z), BRICK);
            m.put(new BlockPos(-2, 1, z), stair(Direction.EAST));
            StructureParts.fill(m, -1, -1, 0, 1, z, z, BRICK);
            m.put(new BlockPos(-1, DECK, z), stair(Direction.EAST));
        }
        lamp(m, 7, DECK + 1, 1);
        lamp(m, 1, DECK + 1, 7);

        bridgeConn(m, bes, new BlockPos(MAX, DECK, MID), FrontAndTop.EAST_UP, SPANS); // the bridge out
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(MID, 0, MID), "minecraft:nether_bricks");
        return StructureParts.shifted(new Built(m, bes), 2, 1); // room for the steps and the buttresses
    }

    /**
     * The 9×9 open-top blaze chamber on a floor at height {@code floor}, shared by the keep and the standalone
     * {@code blaze_room}: arched fence windows under a red-brick band, battlements, corner turrets, buttresses, and the
     * caged spawner on a stepped plinth. The gate is in the +X wall. On the keep a bridge docks there
     * ({@code bridgeSide}), so nothing may reach past that wall: the jigsaw would drop the bridge. The keep has another
     * gate in the −X wall.
     */
    private static void chamber(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int floor, boolean bridgeSide) {
        final BlockState fence = Blocks.NETHER_BRICK_FENCE.defaultBlockState();
        final BlockState red = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_NETHER_BRICKS.defaultBlockState();
        StructureParts.fill(m, 0, MAX, floor, floor, 0, MAX, BRICK);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            final boolean gate = side == Direction.EAST || bridgeSide && side == Direction.WEST;
            for (int i = 0; i <= MAX; i++) { // the wall, its red band, and a merlon on every other block
                for (int y = 1; y <= 3; y++) {
                    m.put(along(side, i, 0, floor + y), BRICK);
                }
                m.put(along(side, i, 0, floor + 4), i % MAX == 0 ? chiseled : red);
                if (i % 2 == 0) {
                    m.put(along(side, i, 0, floor + 5), BRICK);
                }
            }
            if (gate) { // in red brick, between two slit windows
                for (final int i : new int[]{2, 6}) {
                    m.put(along(side, i, 0, floor + 2), fence);
                    m.put(along(side, i, 0, floor + 3), fence);
                }
                for (int y = 1; y <= 3; y++) {
                    m.put(along(side, 3, 0, floor + y), red);
                    m.put(along(side, 5, 0, floor + y), red);
                }
                m.remove(along(side, MID, 0, floor + 1));
                m.remove(along(side, MID, 0, floor + 2));
                m.put(along(side, MID, 0, floor + 3), chiseled);
                m.put(along(side, MID, 0, floor + 6), Blocks.RED_NETHER_BRICK_SLAB.defaultBlockState());
            } else {
                final Direction low = side.getAxis() == Direction.Axis.Z ? Direction.WEST : Direction.NORTH;
                for (final int i : new int[]{1, 5}) { // two arched windows, three wide
                    for (int j = 0; j < 3; j++) {
                        m.put(along(side, i + j, 0, floor + 2), fence);
                    }
                    m.put(along(side, i, 0, floor + 3), corbel(low));
                    m.put(along(side, i + 1, 0, floor + 3), fence);
                    m.put(along(side, i + 2, 0, floor + 3), corbel(low.getOpposite()));
                }
            }
            for (int i = 0; i <= MAX; i += MID) { // buttresses, down to the ground
                if (gate && i == MID || bridgeSide && side == Direction.EAST) {
                    continue;
                }
                for (int y = 0; y <= floor + 2; y++) {
                    m.put(along(side, i, 1, y), BRICK);
                }
                m.put(along(side, i, 1, floor + 3), stair(side.getOpposite()));
            }
        }
        for (final int x : new int[]{0, MAX}) { // corner turrets
            for (final int z : new int[]{0, MAX}) {
                StructureParts.fill(m, x, x, floor + 5, floor + 6, z, z, BRICK);
                m.put(new BlockPos(x, floor + 7, z), fence);
            }
        }
        // Caged blaze spawner on a stepped plinth, dead centre, open to the sky above; wart braziers in two corners.
        final BlockPos plinth = new BlockPos(MID, floor + 1, MID);
        m.put(plinth, chiseled);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            m.put(plinth.relative(side), stair(side.getOpposite()));
        }
        m.put(plinth.above(), Blocks.SPAWNER.defaultBlockState());
        bes.put(plinth.above(), StructureParts.mobSpawner("minecraft:blaze"));
        for (final int c : new int[]{1, 7}) {
            m.put(new BlockPos(c, floor + 1, c), Blocks.SOUL_SAND.defaultBlockState());
            m.put(new BlockPos(c, floor + 2, c), grownWart());
        }
    }

    /** The cell {@code i} along the chamber's {@code side} wall, {@code out} blocks out from it, at height {@code y}. */
    private static BlockPos along(Direction side, int i, int out, int y) {
        return switch (side) {
            case NORTH -> new BlockPos(i, y, -out);
            case SOUTH -> new BlockPos(i, y, MAX + out);
            case WEST -> new BlockPos(-out, y, i);
            default -> new BlockPos(MAX + out, y, i);
        };
    }

    /** A soul lantern on a red-brick post. */
    private static void lamp(Map<BlockPos, BlockState> m, int x, int y, int z) {
        m.put(new BlockPos(x, y, z), Blocks.RED_NETHER_BRICK_WALL.defaultBlockState());
        m.put(new BlockPos(x, y + 1, z), Blocks.SOUL_LANTERN.defaultBlockState());
    }

    /** One arcaded bridge bay (x = 0..3): a 5-wide deck on an arch springing off a pillar, over a magma channel. */
    private static void arcadeBay(Map<BlockPos, BlockState> m, BlockState nb, BlockState fence) {
        for (int z = 1; z <= 5; z += 4) {
            m.put(new BlockPos(0, 0, z), nb);                 // a pillar at the near end
            m.put(new BlockPos(0, 1, z), nb);
            m.put(new BlockPos(1, 1, z), stair(Direction.WEST));   // arch springs back to this pillar
            m.put(new BlockPos(3, 1, z), stair(Direction.EAST));   // and forward to the next bay's pillar
        }
        for (int x = 0; x < BAY; x++) {
            m.put(new BlockPos(x, 1, 3), Blocks.MAGMA_BLOCK.defaultBlockState()); // magma channel under the deck
            for (int z = 1; z <= 5; z++) {
                m.put(new BlockPos(x, DECK, z), nb);          // the 5-wide deck
            }
            m.put(new BlockPos(x, DECK + 1, 1), fence);       // edge railings
            m.put(new BlockPos(x, DECK + 1, 5), fence);
        }
        m.put(new BlockPos(0, DECK + 1, 1), nb);              // taller posts over the pillar
        m.put(new BlockPos(0, DECK + 2, 1), nb);
        m.put(new BlockPos(0, DECK + 1, 5), nb);
        m.put(new BlockPos(0, DECK + 2, 5), nb);
    }

    /** A straight span: one arcade bay, self-connecting via a {@code bridge} connector at each end — the staple. */
    private static Built spanBridge() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState nb = Blocks.NETHER_BRICKS.defaultBlockState();
        arcadeBay(m, nb, Blocks.NETHER_BRICK_FENCE.defaultBlockState());
        bridgeConn(m, bes, new BlockPos(0, DECK, 3), FrontAndTop.WEST_UP, SPANS);       // entry
        bridgeConn(m, bes, new BlockPos(BAY - 1, DECK, 3), FrontAndTop.EAST_UP, SPANS); // onward
        StructureParts.linkFences(m);
        return new Built(m, bes);
    }

    /**
     * A garden span: one arcade bay with soul-sand/wart braziers and a bridge-loot chest set along its edges — a little
     * wart garden hung on the bridge (models vanilla's stalk room). A {@code span_} piece, so the cap counts it.
     */
    private static Built spanBalcony() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState nb = Blocks.NETHER_BRICKS.defaultBlockState();
        arcadeBay(m, nb, Blocks.NETHER_BRICK_FENCE.defaultBlockState());
        m.put(new BlockPos(1, DECK + 1, 1), Blocks.SOUL_SAND.defaultBlockState());  // braziers on the edges
        m.put(new BlockPos(1, DECK + 2, 1), grownWart());
        m.put(new BlockPos(2, DECK + 1, 5), Blocks.SOUL_SAND.defaultBlockState());
        m.put(new BlockPos(2, DECK + 2, 5), grownWart());
        m.put(new BlockPos(1, DECK + 1, 5), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(new BlockPos(1, DECK + 1, 5), StructureParts.lootChest("minecraft:chests/nether_bridge"));
        bridgeConn(m, bes, new BlockPos(0, DECK, 3), FrontAndTop.WEST_UP, SPANS);
        bridgeConn(m, bes, new BlockPos(BAY - 1, DECK, 3), FrontAndTop.EAST_UP, SPANS);
        StructureParts.linkFences(m);
        return new Built(m, bes);
    }

    /**
     * A 4-way bridge junction: a 5×5 deck on a corner-pillared arch base with a {@code bridge} connector on each side,
     * so the fortress branches (models vanilla's BridgeCrossing). A {@code span_} piece capped low so it can't fork
     * endlessly — that, with the cap on the total span count, is what bounds the sprawl.
     */
    private static Built spanCrossing() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState nb = Blocks.NETHER_BRICKS.defaultBlockState();
        for (int x = 0; x <= 4; x += 4) {
            for (int z = 1; z <= 5; z += 4) {
                m.put(new BlockPos(x, 0, z), nb);             // corner pillars
                m.put(new BlockPos(x, 1, z), nb);
            }
        }
        m.put(new BlockPos(2, 1, 3), Blocks.MAGMA_BLOCK.defaultBlockState());
        for (int x = 0; x <= 4; x++) {
            for (int z = 1; z <= 5; z++) {
                m.put(new BlockPos(x, DECK, z), nb);          // 5×5 deck
            }
        }
        for (int[] c : new int[][] { {0, 1}, {0, 5}, {4, 1}, {4, 5} }) {
            m.put(new BlockPos(c[0], DECK + 1, c[1]), nb);    // corner posts (sides stay open for the bridges)
            m.put(new BlockPos(c[0], DECK + 2, c[1]), nb);
        }
        bridgeConn(m, bes, new BlockPos(0, DECK, 3), FrontAndTop.WEST_UP, SPANS);
        bridgeConn(m, bes, new BlockPos(4, DECK, 3), FrontAndTop.EAST_UP, SPANS);
        bridgeConn(m, bes, new BlockPos(2, DECK, 1), FrontAndTop.NORTH_UP, SPANS);
        bridgeConn(m, bes, new BlockPos(2, DECK, 5), FrontAndTop.SOUTH_UP, SPANS);
        StructureParts.linkFences(m);
        return new Built(m, bes);
    }

    /**
     * A descending span: the deck steps down a level over its length (a stair on the central walkway), so the fortress
     * walks down toward the lava sea (models vanilla's stairs room). The exit connector sits one block below the entry,
     * so every span after it hangs a level deeper. A {@code span_} piece, capped like the rest.
     */
    private static Built spanStairDown() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState nb = Blocks.NETHER_BRICKS.defaultBlockState();
        final BlockState fence = Blocks.NETHER_BRICK_FENCE.defaultBlockState();
        final BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();
        // High half (x = 0..1) at y = DECK, on a near pillar.
        for (int z = 1; z <= 5; z += 4) {
            m.put(new BlockPos(0, 0, z), nb);
            m.put(new BlockPos(0, 1, z), nb);
        }
        for (int x = 0; x <= 1; x++) {
            m.put(new BlockPos(x, 1, 3), magma);
            for (int z = 1; z <= 5; z++) {
                m.put(new BlockPos(x, DECK, z), nb);
            }
            m.put(new BlockPos(x, DECK + 1, 1), fence);
            m.put(new BlockPos(x, DECK + 1, 5), fence);
        }
        m.put(new BlockPos(0, DECK + 1, 1), nb);
        m.put(new BlockPos(0, DECK + 2, 1), nb);
        m.put(new BlockPos(0, DECK + 1, 5), nb);
        m.put(new BlockPos(0, DECK + 2, 5), nb);
        // Low half (x = 2..3) at y = DECK - 1, on a pillar; a stair on the central walkway makes the drop walkable.
        for (int z = 1; z <= 5; z += 4) {
            m.put(new BlockPos(2, 0, z), nb);
        }
        for (int x = 2; x <= 3; x++) {
            m.put(new BlockPos(x, 0, 3), magma);
            for (int z = 1; z <= 5; z++) {
                m.put(new BlockPos(x, DECK - 1, z), nb);
            }
            m.put(new BlockPos(x, DECK, 1), fence);
            m.put(new BlockPos(x, DECK, 5), fence);
        }
        for (int z = 2; z <= 4; z++) {
            m.put(new BlockPos(2, DECK - 1, z), stair(Direction.WEST));
        }
        bridgeConn(m, bes, new BlockPos(0, DECK, 3), FrontAndTop.WEST_UP, SPANS);       // entry (high)
        bridgeConn(m, bes, new BlockPos(3, DECK - 1, 3), FrontAndTop.EAST_UP, SPANS);   // exit (one lower)
        StructureParts.linkFences(m);
        return new Built(m, bes);
    }

    /**
     * A run's end (x = 0..2): a short railed deck with a nether-wart garden and a bridge-loot chest under a stair
     * canopy. Its lone {@code bridge} connector only receives (pool {@code empty}), so the branch stops cleanly. This
     * is the {@code cap_filler} the span cap re-stamps surplus spans into, which is what bounds the sprawl.
     */
    private static Built end() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState nb = Blocks.NETHER_BRICKS.defaultBlockState();
        final BlockState fence = Blocks.NETHER_BRICK_FENCE.defaultBlockState();

        for (int z = 1; z <= 5; z += 4) {
            m.put(new BlockPos(0, 0, z), nb);
            m.put(new BlockPos(0, 1, z), nb);
        }
        for (int x = 0; x <= 2; x++) {
            for (int z = 1; z <= 5; z++) {
                m.put(new BlockPos(x, DECK, z), nb);
            }
            m.put(new BlockPos(x, DECK + 1, 1), fence);
            m.put(new BlockPos(x, DECK + 1, 5), fence);
        }
        // Railed cap across the far end (x = 2), flanking the loot chest at z = 3 — the cells at z = 1 / z = 5 already
        // got their fence above. (Placing the rail at z = 3 here was a dead write: the chest below overwrites that cell.)
        m.put(new BlockPos(2, DECK + 1, 2), fence);
        m.put(new BlockPos(2, DECK + 1, 4), fence);
        // A nether-wart garden and a loot chest under a small stair canopy.
        for (int z = 2; z <= 4; z += 2) {
            m.put(new BlockPos(1, DECK + 1, z), Blocks.SOUL_SAND.defaultBlockState());
            m.put(new BlockPos(1, DECK + 2, z), grownWart());
        }
        m.put(new BlockPos(2, DECK + 1, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(2, DECK + 1, 3), StructureParts.lootChest("minecraft:chests/nether_bridge"));
        m.put(new BlockPos(2, DECK + 2, 2), fence); // the canopy stands on two posts
        m.put(new BlockPos(2, DECK + 2, 4), fence);
        m.put(new BlockPos(2, DECK + 3, 2), stair(Direction.SOUTH));
        m.put(new BlockPos(2, DECK + 3, 3), Blocks.RED_NETHER_BRICKS.defaultBlockState());
        m.put(new BlockPos(2, DECK + 3, 4), stair(Direction.NORTH));
        m.put(new BlockPos(1, DECK + 3, 3), corbel(Direction.EAST));
        m.put(new BlockPos(2, DECK + 4, 3), Blocks.NETHER_BRICK_SLAB.defaultBlockState());

        // Receive-only connector (pool empty), name "bridge" so it mates with a span's onward connector.
        m.put(new BlockPos(0, DECK, 3), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.WEST_UP));
        bes.put(new BlockPos(0, DECK, 3), StructureParts.jig("bridge", "empty", "minecraft:empty", "minecraft:nether_bricks"));
        StructureParts.linkFences(m);
        return new Built(m, bes);
    }

    /** A {@code bridge} jigsaw connector (name = target = "bridge") that pulls/continues from {@code pool}. */
    private static void bridgeConn(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, BlockPos pos,
                                   FrontAndTop dir, String pool) {
        m.put(pos, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, dir));
        bes.put(pos, StructureParts.jig("bridge", "bridge", pool, "minecraft:nether_bricks"));
    }

    /**
     * The standalone surprise: the keep's blaze {@link #chamber} pulled out of the fortress and set on the ground, with a
     * bridge-loot chest. The 5% rare roll on Large Nether seeds, and the debug seed.
     */
    private static Built blazeRoom() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        chamber(m, bes, 0, false);
        lamp(m, 1, 1, 7);
        // A bridge-loot chest in a corner.
        m.put(new BlockPos(7, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(7, 1, 1), StructureParts.lootChest("minecraft:chests/nether_bridge"));

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(MID, 0, MID), "minecraft:nether_bricks");
        return StructureParts.shifted(new Built(m, bes), 1, 1); // room for the buttresses
    }

    private static BlockState stair(Direction facing) {
        return Blocks.NETHER_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing);
    }

    /** An upside-down stair with its full side toward {@code wall}: half of an arch. */
    private static BlockState corbel(Direction wall) {
        return StructureParts.stair(Blocks.NETHER_BRICK_STAIRS, wall, Half.TOP);
    }

    private static BlockState grownWart() {
        return Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 3);
    }
}
