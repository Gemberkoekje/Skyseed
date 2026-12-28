package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Code-authored Dungeon rooms, generated to {@code .nbt} at dev time (see {@link DevStructureGenerator}).
 * A roomier 7×7×5 vault of old masonry (5×5×3 inside) — a vanilla mob spawner in the centre and two loot chests
 * ({@code minecraft:chests/simple_dungeon}); three weighted variants per pool differ in the spawner's mob, like
 * vanilla, and in what it left lying about. The {@code hamlet_weathering} processor mosses more of the cobble. Two pools:
 * <ul>
 *   <li>{@code dungeon/buried} — the sealed box, meant to be sunk (theme {@code sink}) into a big island so
 *       you only find it by digging down into it, or by noticing the sunken patch above it.</li>
 *   <li>{@code dungeon/lair} — the same box with a walled stair down to a door, under a cellar mouth with an arch,
 *       for the dedicated Dungeon island.</li>
 * </ul>
 * See {@code PLANOFPLANS.md}.
 */
public final class DungeonTemplates {
    private DungeonTemplates() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState();
    private static final BlockState MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    private static final BlockState BRICK = Blocks.STONE_BRICKS.defaultBlockState();
    private static final BlockState MOSSY_BRICK = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
    private static final BlockState CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
    private static final BlockState CHISELED = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultBlockState();
    private static final BlockState WALL = Blocks.COBBLESTONE_WALL.defaultBlockState();
    private static final BlockState COBBLE_SLAB = Blocks.COBBLESTONE_SLAB.defaultBlockState();
    private static final BlockState MOSSY_SLAB = Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState();
    /** The outer wall of the 7×7 room, and its middle. */
    private static final int MAX = 6;
    private static final int MID = 3;
    /** The NBT height that {@code sink: 5} puts level with the island's surface. */
    private static final int SURFACE = 5;

    public static void generateInto(Path dir) throws IOException {
        for (final String mob : new String[]{"zombie", "skeleton", "spider"}) {
            writeIfAbsent(dir.resolve("buried_" + mob + ".nbt"), buried(mob));
            writeIfAbsent(dir.resolve("lair_" + mob + ".nbt"), lair(mob));
        }
    }

    /** The sealed room, with a sunken patch and a leaning marker above it as the only hint that something is down there. */
    private static Built buried(String mob) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        room(m, bes, mob);
        if ("skeleton".equals(mob)) {
            m.put(new BlockPos(4, 1, 5), along(Blocks.BONE_BLOCK, Direction.Axis.Z));
        }
        // The vault has sagged: the ground over it is rubble and bare dirt.
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        for (final int[] c : new int[][]{{2, 2}, {4, 2}, {1, 3}, {2, 4}, {3, 5}}) {
            m.put(new BlockPos(c[0], SURFACE, c[1]), dirt);
        }
        m.put(new BlockPos(3, SURFACE, 3), GRAVEL);
        m.put(new BlockPos(4, SURFACE, 3), GRAVEL);
        m.put(new BlockPos(3, SURFACE, 2), COBBLE);
        m.put(new BlockPos(4, SURFACE, 4), COBBLE);
        m.put(new BlockPos(2, SURFACE, 3), MOSSY);
        m.put(new BlockPos(3, SURFACE, 4), MOSSY);
        m.put(new BlockPos(5, SURFACE, 4), MOSSY);
        // The marker, and two stones that came off it.
        m.put(new BlockPos(2, SURFACE + 1, 1), MOSSY_BRICK);
        m.put(new BlockPos(2, SURFACE + 2, 1), Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState());
        m.put(new BlockPos(1, SURFACE + 1, 1), stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(5, SURFACE + 1, 4), MOSSY_SLAB);
        m.put(new BlockPos(4, SURFACE + 1, 5), COBBLE_SLAB);

        anchor(m, bes, new BlockPos(MID, 0, MID), "minecraft:cobblestone"); // sealed box: seat at its own centre
        return new Built(m, bes);
    }

    /** The same room with a door in its south wall, and a walled stair that climbs to a cellar mouth on the surface. */
    private static Built lair(String mob) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        room(m, bes, mob);
        m.put(new BlockPos(MID, 3, 5), stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP));
        addEntrance(m, "zombie".equals(mob) ? Blocks.ZOMBIE_HEAD : Blocks.SKELETON_SKULL);
        anchor(m, bes, new BlockPos(MID, 0, MAX), "minecraft:cobblestone"); // seat at the door wall so the stair stays centred-ish
        return new Built(m, bes);
    }

    /**
     * The dungeon room (7×7 outer, 5×5×3 inside): mixed old masonry, a paved plinth under the spawner, a pier in each
     * corner with a stone-brick vault springing between them, and something of whatever lives there. The interior is
     * explicit air so it carves a hollow when the box is sunk into solid island fill. Nothing in it gives light, and
     * the middle 3×3 stays open to the vault, so the spawner works as before.
     */
    private static void room(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, String mob) {
        for (int x = 0; x <= MAX; x++) {
            for (int z = 0; z <= MAX; z++) {
                final boolean plinth = Math.abs(x - MID) <= 1 && Math.abs(z - MID) <= 1;
                m.put(new BlockPos(x, 0, z), plinth ? mix(x, 1, z, BRICK, CRACKED, MOSSY_BRICK)
                        : mix(x, 0, z, COBBLE, MOSSY, CRACKED, COBBLE, MOSSY, BRICK, COBBLE));
                m.put(new BlockPos(x, 4, z), mix(x, 4, z, COBBLE, COBBLE, MOSSY));
                final boolean wall = x == 0 || x == MAX || z == 0 || z == MAX;
                m.put(new BlockPos(x, 1, z), wall ? mix(x, 1, z, MOSSY, COBBLE, MOSSY_BRICK) : AIR);
                m.put(new BlockPos(x, 2, z), wall ? mix(x, 2, z, COBBLE, COBBLE, MOSSY, COBBLE) : AIR);
                m.put(new BlockPos(x, 3, z), wall ? BRICK : AIR);
            }
        }
        m.put(new BlockPos(MID, 0, MID), CHISELED);
        // The vault: upside-down stairs with their full side against the walls, meeting on the corner piers.
        fill(m, 2, 4, 3, 3, 1, 1, stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.TOP));
        fill(m, 2, 4, 3, 3, 5, 5, stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP));
        fill(m, 1, 1, 3, 3, 2, 4, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP));
        fill(m, 5, 5, 3, 3, 2, 4, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP));
        for (final int x : new int[]{1, 5}) {
            for (final int z : new int[]{1, 5}) {
                fill(m, x, x, 1, 2, z, z, WALL);
                m.put(new BlockPos(x, 3, z), BRICK);
            }
        }
        // Spawner centred on the floor; a loot chest against the west and east walls, facing in.
        m.put(new BlockPos(MID, 1, MID), Blocks.SPAWNER.defaultBlockState());
        bes.put(new BlockPos(MID, 1, MID), mobSpawner("minecraft:" + mob));
        m.put(new BlockPos(1, 1, MID), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(1, 1, MID), lootChest("minecraft:chests/simple_dungeon"));
        m.put(new BlockPos(MAX - 1, 1, MID), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(MAX - 1, 1, MID), lootChest("minecraft:chests/simple_dungeon"));
        // What lives here.
        final BlockState web = Blocks.COBWEB.defaultBlockState();
        switch (mob) {
            case "skeleton" -> {
                m.put(new BlockPos(2, 1, 1), along(Blocks.BONE_BLOCK, Direction.Axis.X));
                m.put(new BlockPos(3, 1, 1), Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 7));
                m.put(new BlockPos(1, 1, 2), MOSSY_SLAB);
            }
            case "spider" -> {
                for (final int[] w : new int[][]{{1, 2, 2}, {2, 2, 1}, {5, 2, 4}, {4, 2, 5}, {5, 1, 2}, {1, 1, 4}, {4, 2, 1}}) {
                    m.put(new BlockPos(w[0], w[1], w[2]), web);
                }
            }
            default -> { // a zombie's slab bed and its washtub
                fill(m, 2, 3, 1, 1, 1, 1, MOSSY_SLAB);
                m.put(new BlockPos(4, 1, 1), Blocks.ZOMBIE_HEAD.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 9));
                m.put(new BlockPos(5, 1, 2), Blocks.CAULDRON.defaultBlockState());
                m.put(new BlockPos(1, 2, 2), web);
            }
        }
    }

    /**
     * A door in the south (+Z) wall and a stair climbing from the room's floor back up to the island's surface
     * ({@link #SURFACE}), between masonry walls. Its lower end is roofed as far as headroom allows; over that lies a low
     * stepped mound with an arch in front, so the way down reads as a cellar mouth from a distance. Kerbs line the open
     * steps, with {@code head} on the one end post still standing.
     */
    private static void addEntrance(Map<BlockPos, BlockState> m, Block head) {
        final BlockState lower = Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                .setValue(BlockStateProperties.DOOR_HINGE, DoorHingeSide.LEFT)
                .setValue(BlockStateProperties.OPEN, false);
        m.put(new BlockPos(MID, 1, MAX), lower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        m.put(new BlockPos(MID, 2, MAX), lower.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));

        // The stair: a landing level with the floor, then five steps up to the surface, open above.
        for (int step = 0; step <= SURFACE; step++) {
            final int z = MAX + 1 + step;
            m.put(new BlockPos(MID, step, z), step == 0 ? mix(MID, 0, z, BRICK, MOSSY_BRICK)
                    : stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM));
            for (int y = step + 1; y <= SURFACE; y++) {
                m.put(new BlockPos(MID, y, z), AIR);
            }
            for (int y = Math.max(0, step - 1); y <= SURFACE; y++) {
                m.put(new BlockPos(MID - 1, y, z), mix(MID - 1, y, z, COBBLE, MOSSY, BRICK, COBBLE, CRACKED));
                m.put(new BlockPos(MID + 1, y, z), mix(MID + 1, y, z, COBBLE, MOSSY, BRICK, COBBLE, CRACKED));
            }
        }
        // The roofed end, and the mound over it.
        final int up = SURFACE + 1;
        for (int x = MID - 1; x <= MID + 1; x++) {
            for (int z = 7; z <= 8; z++) {
                m.put(new BlockPos(x, SURFACE, z), mix(x, SURFACE, z, BRICK, COBBLE, MOSSY_BRICK));
            }
            m.put(new BlockPos(x, up, 7), stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM));
            m.put(new BlockPos(x, up, 8), MOSSY);
            m.put(new BlockPos(x, up + 1, 8), stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM));
        }
        m.put(new BlockPos(MID, up + 1, 8), Blocks.STONE_BRICK_SLAB.defaultBlockState());
        m.put(new BlockPos(1, up, 7), MOSSY_SLAB);
        m.put(new BlockPos(5, up, 7), MOSSY_SLAB);
        m.put(new BlockPos(1, up, 8), stair(Blocks.COBBLESTONE_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(5, up, 8), stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.BOTTOM));
        // The arch.
        m.put(new BlockPos(2, up, 9), BRICK);
        m.put(new BlockPos(4, up, 9), BRICK);
        m.put(new BlockPos(2, up + 1, 9), mix(2, up + 1, 9, CRACKED, MOSSY_BRICK));
        m.put(new BlockPos(3, up + 1, 9), CHISELED);
        m.put(new BlockPos(4, up + 1, 9), mix(4, up + 1, 9, CRACKED, MOSSY_BRICK));
        m.put(new BlockPos(2, up + 2, 9), stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(3, up + 2, 9), Blocks.STONE_BRICK_SLAB.defaultBlockState());
        m.put(new BlockPos(4, up + 2, 9), stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM));
        m.put(new BlockPos(1, up, 9), stair(Blocks.COBBLESTONE_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(5, up, 9), COBBLE_SLAB);
        // Kerbs beside the open steps, and the stones that fell off.
        m.put(new BlockPos(2, up, 10), MOSSY);
        m.put(new BlockPos(2, up + 1, 10), MOSSY_SLAB);
        m.put(new BlockPos(2, up, 11), COBBLE);
        m.put(new BlockPos(2, up, 12), WALL);
        m.put(new BlockPos(2, up + 1, 12), head.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 8)); // looks out, away from the stair
        m.put(new BlockPos(4, up, 10), COBBLE);
        m.put(new BlockPos(4, up, 11), COBBLE_SLAB);
        m.put(new BlockPos(4, up, 12), MOSSY);
        m.put(new BlockPos(5, up, 12), COBBLE);
        m.put(new BlockPos(6, up, 11), MOSSY_SLAB);
        m.put(new BlockPos(1, up, 11), GRAVEL);
    }

    /** One of {@code options}, scattered by position: the same cell always gets the same block. */
    private static BlockState mix(int x, int y, int z, BlockState... options) {
        return options[(x * 7 + y * 5 + z * 3 + x * z) % options.length];
    }
}
