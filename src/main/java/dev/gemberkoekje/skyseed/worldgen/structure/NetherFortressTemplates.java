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
 * The Nether Fortress, put together from pieces: a <em>keep</em> with the one caged blaze spawner in the middle of the
 * island ({@link NetherFortressKeeps} and the oldest one here), <em>spans</em> that run out over the void
 * ({@link NetherFortressBridges}), and an <em>end</em> with a chest behind every one of them ({@link NetherFortressEnds}, and
 * {@link NetherFortressGuardroom} with a spawner of its own).
 *
 * <p>The keep's bridges start with a piece from the pool {@code first}, which has no ends, so there always is a bridge. After
 * that come {@code spans}, where some are ends, and at the theme's {@code depth} its fallback {@code ends}. The theme's
 * {@code layout} takes care that nothing is left open, no end is there twice and it all stays near the island.
 *
 * <p>The pool {@code blaze_room} is what is left of a fortress on the Large Nether islands ({@link NetherFortressBlazeRooms}
 * and the oldest one here). See JIGSAWVARIETYPLAN.md.
 */
public final class NetherFortressTemplates {
    private NetherFortressTemplates() {}

    private static final int DECK = 2;   // the height of the keep's floor, where its bridge docks
    private static final int MAX = 8;    // the 9×9 blaze chamber's far wall, and its middle
    private static final int MID = 4;
    private static final BlockState BRICK = Blocks.NETHER_BRICKS.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        StructureParts.writeIfAbsent(dir.resolve("keep.nbt"), keep());
        StructureParts.writeIfAbsent(dir.resolve("keep_tower.nbt"), NetherFortressKeeps.tower());
        StructureParts.writeIfAbsent(dir.resolve("keep_hall.nbt"), NetherFortressKeeps.hall());
        StructureParts.writeIfAbsent(dir.resolve("keep_viaduct.nbt"), NetherFortressKeeps.viaduct());

        StructureParts.writeIfAbsent(dir.resolve("span_bridge.nbt"), NetherFortressBridges.bridge());
        StructureParts.writeIfAbsent(dir.resolve("span_bridge_worn.nbt"), NetherFortressBridges.bridgeWorn());
        StructureParts.writeIfAbsent(dir.resolve("span_balcony.nbt"), NetherFortressBridges.balcony());
        StructureParts.writeIfAbsent(dir.resolve("span_crossing.nbt"), NetherFortressBridges.crossing());
        StructureParts.writeIfAbsent(dir.resolve("span_stair_down.nbt"), NetherFortressBridges.stairDown());
        StructureParts.writeIfAbsent(dir.resolve("span_broken.nbt"), NetherFortressBridges.broken());
        StructureParts.writeIfAbsent(dir.resolve("span_gate.nbt"), NetherFortressBridges.gate());
        StructureParts.writeIfAbsent(dir.resolve("span_gallery.nbt"), NetherFortressBridges.gallery());
        StructureParts.writeIfAbsent(dir.resolve("span_bend.nbt"), NetherFortressBridges.bend());
        StructureParts.writeIfAbsent(dir.resolve("span_rotunda.nbt"), NetherFortressBridges.rotunda());

        StructureParts.writeIfAbsent(dir.resolve("end.nbt"), NetherFortressEnds.canopy());
        StructureParts.writeIfAbsent(dir.resolve("end_snapped.nbt"), NetherFortressEnds.snapped());
        StructureParts.writeIfAbsent(dir.resolve("end_watchtower.nbt"), NetherFortressEnds.watchtower());
        StructureParts.writeIfAbsent(dir.resolve("end_lava_well.nbt"), NetherFortressEnds.lavaWell());
        StructureParts.writeIfAbsent(dir.resolve("end_garden.nbt"), NetherFortressEnds.garden());
        StructureParts.writeIfAbsent(dir.resolve("end_chapel.nbt"), NetherFortressEnds.chapel());
        StructureParts.writeIfAbsent(dir.resolve("end_guardroom.nbt"), NetherFortressGuardroom.guardroom());

        StructureParts.writeIfAbsent(dir.resolve("blaze_room.nbt"), blazeRoom());
        StructureParts.writeIfAbsent(dir.resolve("blaze_throne.nbt"), NetherFortressBlazeRooms.throne());
        StructureParts.writeIfAbsent(dir.resolve("blaze_tower.nbt"), NetherFortressBlazeRooms.brokenTower());
        StructureParts.writeIfAbsent(dir.resolve("blaze_kiln.nbt"), NetherFortressBlazeRooms.kiln());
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

        bridgeConn(m, bes, new BlockPos(MAX, DECK, MID), FrontAndTop.EAST_UP, NetherFortressStyle.FIRST); // the bridge out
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
