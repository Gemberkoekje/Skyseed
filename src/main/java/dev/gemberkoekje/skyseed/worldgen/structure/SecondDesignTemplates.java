package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The second design of the small buildings that come most. Each is in the pool of the first one, so an island gets one or the
 * other, with the same loot and the same mobs. The second desert temple is in {@link DesertTempleTemplates}, because it
 * has the same vault.
 *
 * <p>All of them are laid out round their anchor at (0, 0) with the ground at y = 0 and their front to +Z, and turned round at
 * the end: in the files a front is to −Z, like that of the first design.
 */
public final class SecondDesignTemplates {
    private SecondDesignTemplates() {}

    /** How deep the floor of the trail ruins lies: the {@code sink} of every theme that has them. */
    private static final int DEPTH = 3;
    /** How high the floor of the witch is: the {@code height} of the witch in every theme that has her hut. */
    private static final int LOFT = 3;

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("ruined_chapel/bell_tower.nbt"), bellTower());
        writeIfAbsent(base.resolve("trail_ruins/gate.nbt"), gate());
        writeIfAbsent(base.resolve("cairn/stones.nbt"), standingStones());
        writeIfAbsent(base.resolve("overgrown_well/fountain.nbt"), fountain());
        writeIfAbsent(base.resolve("witch_hut/mushroom.nbt"), mushroom());
    }

    /** Turned half round, with its anchor {@code depth} blocks under the ground, and moved clear of zero. */
    private static Built finished(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int depth, String underAnchor) {
        linkFences(m);
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        final Map<BlockPos, CompoundTag> data = new HashMap<>();
        m.forEach((p, state) -> blocks.put(new BlockPos(-p.getX(), p.getY(), -p.getZ()), state.rotate(Rotation.CLOCKWISE_180)));
        bes.forEach((p, tag) -> data.put(new BlockPos(-p.getX(), p.getY(), -p.getZ()), tag));
        anchor(blocks, data, new BlockPos(0, -depth, 0), underAnchor);
        final BoundingBox box = BoundingBox.encapsulatingPositions(blocks.keySet()).orElseThrow();
        return shifted(new Built(blocks, data), -box.minX(), -box.minY(), -box.minZ());
    }

    private static void chest(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, BlockPos p, Direction front, String loot) {
        m.put(p, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front));
        bes.put(p, lootChest(loot));
    }

    private static BlockState brick(int x, int y, int z) {
        return switch (scatter(x, y, z, 6)) {
            case 1 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case 4 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    /**
     * The <b>Bell Tower</b>, the other ruined chapel: here the tower is what still stands. A ladder goes up to an open belfry
     * with its <b>bell</b>, under a slate roof with one corner gone. Of the church beside it there is a wall with a window,
     * half an arch, a pew and the altar, and in front of it lie three graves. The reliquary chest stands in the foot of the tower,
     * where the undead of the theme's {@code mobs} pack start.
     */
    private static Built bellTower() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        towerWalls(m);
        towerRoof(m);
        churchRuin(m);
        graves(m);
        for (int y = 1; y <= 5; y++) {
            put(m, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -1, y, -1);
        }
        put(m, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, 4, 0);
        put(m, candles(Blocks.WHITE_CANDLE, 2), 1, 1, 1);
        chest(m, bes, new BlockPos(1, 1, -1), Direction.SOUTH, "skyseed:chests/ruined_chapel");
        return finished(m, bes, 0, "minecraft:stone_bricks");
    }

    private static void towerWalls(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.STONE_BRICK_STAIRS;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                m.put(new BlockPos(x, 0, z), brick(x, 0, z));
                final boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
                for (int y = 1; y <= 8; y++) {
                    if (corner || (Math.abs(x) == 2 || Math.abs(z) == 2) && y != 6 && y != 7) { // the belfry is open
                        m.put(new BlockPos(x, y, z), corner && y == 5 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : brick(x, y, z));
                    }
                }
            }
        }
        for (final int side : new int[]{-2, 2}) {
            put(m, stair(stairs, Direction.WEST, Half.TOP), -1, 8, side);
            put(m, stair(stairs, Direction.EAST, Half.TOP), 1, 8, side);
            put(m, stair(stairs, Direction.NORTH, Half.TOP), side, 8, -1);
            put(m, stair(stairs, Direction.SOUTH, Half.TOP), side, 8, 1);
        }
        // A sloping foot, but not where one goes in or where the church was.
        for (int i = -2; i <= 2; i++) {
            put(m, oldCobble(i, 0, -3), i, 0, -3);
            put(m, oldCobble(i, 0, 3), i, 0, 3);
            put(m, oldCobble(-3, 0, i), -3, 0, i);
            put(m, stair(stairs, Direction.SOUTH, Half.BOTTOM), i, 1, -3);
            put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -3, 1, i);
            if (i != 0) {
                put(m, stair(stairs, Direction.NORTH, Half.BOTTOM), i, 1, 3);
            }
        }
        fill(m, -1, 1, 5, 5, -1, 1, Blocks.SPRUCE_PLANKS.defaultBlockState());
        fill(m, -1, 1, 8, 8, 0, 0, along(Blocks.SPRUCE_LOG, Direction.Axis.X));
        put(m, Blocks.BELL.defaultBlockState().setValue(BlockStateProperties.BELL_ATTACHMENT, BellAttachType.CEILING), 0, 7, 0);
        clear(m, 0, 1, 2, 0, 2, 2, 2, 1, 0, 2, 2, 0);
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 0, 3, 2);
        put(m, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), 2, 4, 0, 0, 4, -2);
        put(m, Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), 2, 3, 0, 0, 3, -2);
    }

    /** Slates on boards. The corner between the door and the church has come down. */
    private static void towerRoof(Map<BlockPos, BlockState> m) {
        final Block slates = Blocks.DEEPSLATE_TILE_STAIRS;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (x + z < 3) {
                    m.put(new BlockPos(x, 9, z), (Math.abs(x) == 2 || Math.abs(z) == 2 ? Blocks.DEEPSLATE_TILES : Blocks.SPRUCE_PLANKS).defaultBlockState());
                }
            }
            put(m, stair(slates, Direction.SOUTH, Half.BOTTOM), x, 9, -3);
            put(m, stair(slates, Direction.EAST, Half.BOTTOM), -3, 9, x);
            if (x < 1) {
                put(m, stair(slates, Direction.NORTH, Half.BOTTOM), x, 9, 3);
                put(m, stair(slates, Direction.WEST, Half.BOTTOM), 3, 9, x);
            }
        }
        hipRoofCourse(m, slates, -2, 2, 10, Half.BOTTOM);
        hipRoofCourse(m, slates, -1, 1, 11, Half.BOTTOM);
        clear(m, 2, 10, 2, 1, 10, 2, 2, 10, 1, 1, 11, 1);
        put(m, Blocks.DEEPSLATE_TILES.defaultBlockState(), 0, 10, 0, 0, 11, 0);
        put(m, Blocks.DEEPSLATE_TILE_WALL.defaultBlockState(), 0, 12, 0);
    }

    private static void churchRuin(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.STONE_BRICK_STAIRS;
        for (int x = 3; x <= 5; x++) {
            for (int z = -2; z <= 2; z++) {
                m.put(new BlockPos(x, 0, z), scatter(x, 7, z, 4) == 0 ? Blocks.MOSS_BLOCK.defaultBlockState() : oldCobble(x, 0, z));
            }
            for (int y = 1; y <= new int[]{5, 4, 2}[x - 3]; y++) {
                m.put(new BlockPos(x, y, -2), brick(x, y, -2));
            }
        }
        put(m, Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), 4, 2, -2);
        put(m, Blocks.ORANGE_STAINED_GLASS.defaultBlockState(), 4, 3, -2);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), 4, 5, -2, 5, 3, -2);
        // Half an arch of the other wall, on its pillar.
        put(m, stair(stairs, Direction.WEST, Half.TOP), 3, 4, 2);
        put(m, stair(stairs, Direction.EAST, Half.TOP), 4, 4, 2);
        for (int y = 1; y <= 3; y++) {
            m.put(new BlockPos(5, y, 2), brick(5, y, 2));
        }
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 5, 4, 2, 5, 1, 0);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 5, 5, 2, 5, 1, 1);
        // The altar at the end of its carpet, one pew, and what fell.
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), 5, 2, 0);
        put(m, Blocks.RED_CARPET.defaultBlockState(), 3, 1, 0, 4, 1, 0);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.BOTTOM), 3, 1, 1);
        put(m, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 5, 1, -1);
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 4, 1, -1);
    }

    private static void graves(Map<BlockPos, BlockState> m) {
        final BlockState earth = Blocks.PODZOL.defaultBlockState();
        final BlockState post = Blocks.STONE_BRICK_WALL.defaultBlockState();
        final BlockState slab = Blocks.STONE_BRICK_SLAB.defaultBlockState();
        put(m, earth, 2, 0, 5, 4, 0, 4, -3, 0, 5);
        put(m, oldCobble(2, 0, 4), 2, 0, 4, 4, 0, 3, -3, 0, 4);
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 2, 1, 4);
        put(m, post, 4, 1, 3, -3, 1, 4);
        put(m, slab, 2, 2, 4, 4, 2, 3);
        put(m, Blocks.POPPY.defaultBlockState(), 2, 1, 5);
        put(m, Blocks.FERN.defaultBlockState(), -3, 1, 5);
        put(m, candles(Blocks.WHITE_CANDLE, 3), 4, 1, 4);
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 0, 0, 4, -1, 0, 5);
        put(m, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 0, 0, 5, -4, 0, 3, -5, 0, 1, -5, 0, 0);
        put(m, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(), -4, 1, 3, -5, 1, 1, -5, 1, 0);
    }

    /**
     * The <b>Gate</b>, the other trail ruins: a mud-brick arch over an old tiled street, with pieces of wall along it. Somebody has begun
     * to dig beside the street and in it. The seven {@code suspicious_gravel} are the same as in the first design: five lie open, one
     * is under the street, and the rare one is under the glazed tile in the middle of the gate.
     */
    private static Built gate() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        for (int x = -3; x <= 3; x++) {
            for (int z = -4; z <= 4; z++) {
                if (x * x + z * z > 18) {
                    continue;
                }
                m.put(new BlockPos(x, -3, z), masonry(x, -3, z));
                m.put(new BlockPos(x, -2, z), dirt);
                m.put(new BlockPos(x, -1, z), Math.abs(x) == 3 ? masonry(x, -1, z) : dirt);
                if (Math.abs(x) <= 1) {
                    m.put(new BlockPos(x, 0, z), tile(x, z));
                }
            }
        }
        arch(m);
        streetWalls(m);
        // The pits lie open, the other two finds are under the street.
        for (final int[] find : new int[][]{{-2, -3}, {-2, -2}, {2, 2}, {2, 3}, {0, 2}, {0, -3}, {0, 0}}) {
            final BlockPos p = new BlockPos(find[0], -1, find[1]);
            m.put(p, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState());
            bes.put(p, suspicious("minecraft:archaeology/trail_ruins_" + (find[0] == 0 && find[1] == 0 ? "rare" : "common")));
            if (find[0] != 0 || find[1] == 2) {
                m.put(p.above(), Blocks.AIR.defaultBlockState());
            }
        }
        put(m, Blocks.ORANGE_GLAZED_TERRACOTTA.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 0, 0);
        // What the digger left: a heap, a pot, and some loose tiles.
        put(m, Blocks.GRAVEL.defaultBlockState(), -1, 1, -3, 1, 1, 2);
        put(m, Blocks.DECORATED_POT.defaultBlockState(), 1, 1, -2);
        put(m, Blocks.MUD_BRICK_SLAB.defaultBlockState(), -1, 1, 3);
        put(m, Blocks.BRICK_SLAB.defaultBlockState(), 1, 1, 4);
        return finished(m, bes, DEPTH, "minecraft:mud_bricks");
    }

    private static void arch(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.MUD_BRICK_STAIRS;
        final BlockState mud = Blocks.MUD_BRICKS.defaultBlockState();
        for (final int x : new int[]{-2, 2}) {
            put(m, mud, x, 0, -1, x, 0, 0, x, 0, 1, x, 1, -1, x, 1, 1, x, 2, 0, x, 5, 0);
            put(m, Blocks.CHISELED_TUFF_BRICKS.defaultBlockState(), x, 1, 0);
            put(m, Blocks.BRICKS.defaultBlockState(), x, 3, 0);
            put(m, Blocks.YELLOW_TERRACOTTA.defaultBlockState(), x, 4, 0);
            put(m, stair(stairs, Direction.SOUTH, Half.BOTTOM), x, 2, -1);
            put(m, stair(stairs, Direction.NORTH, Half.BOTTOM), x, 2, 1);
            put(m, stair(stairs, x < 0 ? Direction.WEST : Direction.EAST, Half.TOP), x / 2, 5, 0);
        }
        for (int x = -2; x <= 2; x++) {
            m.put(new BlockPos(x, 6, 0), masonry(x, 6, 0));
        }
        put(m, Blocks.ORANGE_GLAZED_TERRACOTTA.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 6, 0);
        // The gable, broken off on one side.
        put(m, mud, -1, 7, 0, 1, 7, 0);
        put(m, Blocks.BRICKS.defaultBlockState(), 0, 7, 0);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), 2, 7, 0);
        put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -1, 8, 0);
        put(m, Blocks.BRICK_SLAB.defaultBlockState(), 0, 8, 0, -2, 7, 0);
    }

    /** What is left of the houses along the street, each x, z and height. */
    private static void streetWalls(Map<BlockPos, BlockState> m) {
        for (final int[] part : new int[][]{{-3, -3, 2}, {-3, -2, 3}, {-3, -1, 1}, {3, 1, 1}, {3, 2, 2}, {3, 3, 2}}) {
            for (int y = 0; y <= part[2]; y++) {
                m.put(new BlockPos(part[0], y, part[1]), masonry(part[0], y, part[1]));
            }
        }
        put(m, Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(), -3, 2, -2);
        put(m, Blocks.YELLOW_TERRACOTTA.defaultBlockState(), 3, 2, 3);
        put(m, Blocks.MUD_BRICK_WALL.defaultBlockState(), -3, 3, -3);
        put(m, stair(Blocks.MUD_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), -3, 2, -1);
        put(m, Blocks.MUD_BRICK_SLAB.defaultBlockState(), 3, 2, 1);
    }

    private static BlockState tile(int x, int z) {
        return (switch (scatter(x, 0, z, 5)) {
            case 0 -> Blocks.BRICKS;
            case 1, 2 -> Blocks.MUD_BRICKS;
            case 3 -> x == 0 ? Blocks.ORANGE_TERRACOTTA : Blocks.TERRACOTTA;
            default -> Blocks.TERRACOTTA;
        }).defaultBlockState();
    }

    private static BlockState masonry(int x, int y, int z) {
        return (switch (scatter(x, y, z, 6)) {
            case 1 -> Blocks.PACKED_MUD;
            case 3 -> Blocks.BRICKS;
            default -> Blocks.MUD_BRICKS;
        }).defaultBlockState();
    }

    /**
     * The <b>Standing Stones</b>, the other cairn: a ring of old stones, some of them fallen, round an altar with a lantern. At the back
     * two pairs carry a heavy slab, and under that lies the offering: a temple chest between candles. The plants bring their own moss, because most of
     * its islands are bare stone. Peaceful, like the first one.
     */
    private static Built standingStones() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (x * x + z * z <= 11) {
                    m.put(new BlockPos(x, 0, z), switch (scatter(x, 1, z, 5)) {
                        case 0 -> Blocks.COARSE_DIRT.defaultBlockState();
                        case 1 -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                        case 2 -> Blocks.STONE_BRICKS.defaultBlockState();
                        default -> moss;
                    });
                }
            }
        }
        // The table: two pairs of stones and the slab on them.
        for (final int x : new int[]{-2, 2}) {
            for (int z = -3; z <= -2; z++) {
                for (int y = 0; y <= 3; y++) {
                    m.put(new BlockPos(x, y, z), rock(x, y, z));
                }
            }
        }
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= -2; z++) {
                m.put(new BlockPos(x, 4, z), (scatter(x, 4, z, 3) == 0 ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState());
            }
        }
        put(m, stair(Blocks.STONE_STAIRS, Direction.EAST, Half.TOP), -3, 4, -3, -3, 4, -2);
        put(m, stair(Blocks.ANDESITE_STAIRS, Direction.WEST, Half.TOP), 3, 4, -2);
        put(m, moss, 1, 5, -3);
        put(m, Blocks.FERN.defaultBlockState(), 1, 6, -3);
        put(m, Blocks.MOSS_CARPET.defaultBlockState(), -2, 5, -3, 0, 5, -2, 2, 5, -2);
        // The offering under it.
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), -1, 0, -3, 0, 0, -3, 1, 0, -3);
        chest(m, bes, new BlockPos(0, 1, -3), Direction.SOUTH, "minecraft:chests/village/village_temple");
        put(m, candles(Blocks.WHITE_CANDLE, 3), -1, 1, -3);
        put(m, candles(Blocks.WHITE_CANDLE, 2), 1, 1, -3);
        // The ring, each x, z and height, and the one that fell.
        for (final int[] stone : new int[][]{{3, -1, 3}, {3, 2, 2}, {1, 3, 1}, {-2, 3, 3}, {-3, 1, 2}}) {
            for (int y = 0; y <= stone[2]; y++) {
                m.put(new BlockPos(stone[0], y, stone[1]), rock(stone[0], y, stone[1]));
            }
            put(m, (stone[2] == 2 ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.STONE_SLAB).defaultBlockState(), stone[0], stone[2] + 1, stone[1]);
        }
        put(m, Blocks.ANDESITE.defaultBlockState(), 2, 0, 3, 3, 0, 3, 2, 1, 3);
        put(m, Blocks.ANDESITE_SLAB.defaultBlockState(), 3, 1, 3);
        // The altar.
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 0, 1, 0);
        put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), 0, 2, 0);
        put(m, Blocks.LANTERN.defaultBlockState(), 0, 3, 0);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            m.put(new BlockPos(side.getStepX(), 1, side.getStepZ()), stair(Blocks.MOSSY_COBBLESTONE_STAIRS, side.getOpposite(), Half.BOTTOM));
        }
        put(m, moss, -2, 0, 1, 2, 0, 1, -1, 0, 2);
        put(m, Blocks.POPPY.defaultBlockState(), -2, 1, 1);
        put(m, Blocks.FERN.defaultBlockState(), 2, 1, 1);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), -1, 1, 2);
        return finished(m, bes, 0, "minecraft:mossy_cobblestone");
    }

    private static BlockState rock(int x, int y, int z) {
        return (switch (scatter(x, y, z, 6)) {
            case 0 -> Blocks.MOSSY_COBBLESTONE;
            case 1, 2 -> Blocks.ANDESITE;
            case 3 -> Blocks.TUFF;
            default -> Blocks.STONE;
        }).defaultBlockState();
    }

    /**
     * The <b>Fountain</b>, the other overgrown well: a round basin that still runs. One spring on top of the pillar feeds all four falls, and the basin
     * keeps the water in. The posts on its rim have broken off at different heights, one still carries its lantern, and an azalea
     * grows through the steps. The traveller's chest stands where a step is missing. The drowned of the theme's {@code mobs} pack start in
     * the basin.
     */
    private static Built fountain() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Block steps = Blocks.MOSSY_STONE_BRICK_STAIRS;
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                final int out = Math.max(Math.abs(x), Math.abs(z));
                if (Math.abs(x) == 3 && Math.abs(z) == 3) {
                    continue;
                }
                m.put(new BlockPos(x, 0, z), out < 3 ? brick(x, 0, z) : scatter(x, 2, z, 3) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
                m.put(new BlockPos(x, 1, z), out == 3 ? hipRoofStair(steps, x, z, -3, 3)
                        : out == 2 ? (scatter(x, 1, z, 3) == 0 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS).defaultBlockState() : Blocks.WATER.defaultBlockState());
            }
        }
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 0, 1, 0);
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), 0, 2, 0);
        put(m, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 0, 3, 0);
        put(m, Blocks.WATER.defaultBlockState(), 0, 4, 0);
        // The posts on the corners of the rim; the fourth corner has sunk.
        final BlockState post = Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState();
        put(m, post, -2, 2, -2, -2, 3, -2, 2, 2, -2, -2, 2, 2);
        put(m, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState(), -2, 4, -2, 2, 1, 2);
        put(m, Blocks.LANTERN.defaultBlockState(), -2, 3, 2);
        put(m, Blocks.MOSS_CARPET.defaultBlockState(), 2, 2, 1, -2, 2, 0, 0, 2, -2);
        // A step is missing on each side: for the chest, and for what grows there.
        put(m, Blocks.FERN.defaultBlockState(), 0, 1, 3);
        put(m, Blocks.FLOWERING_AZALEA.defaultBlockState(), 3, 1, 0);
        put(m, Blocks.MOSS_BLOCK.defaultBlockState(), 0, 0, 3, 3, 0, 0);
        chest(m, bes, new BlockPos(1, 1, 3), Direction.SOUTH, "minecraft:chests/village/village_plains_house");
        // The azalea at the back.
        put(m, Blocks.ROOTED_DIRT.defaultBlockState(), 2, 0, -3);
        put(m, Blocks.OAK_LOG.defaultBlockState(), 2, 1, -3, 2, 2, -3, 2, 3, -3);
        final BlockState leaves = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        final BlockState flowers = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        put(m, leaves, 1, 4, -3, 2, 4, -3, 3, 3, -3, 3, 4, -2, 2, 3, -2, 1, 3, -3);
        put(m, flowers, 2, 5, -3, 3, 4, -3, 2, 4, -2, 1, 5, -3);
        return finished(m, bes, 0, "minecraft:stone_bricks");
    }

    /**
     * The <b>Mushroom House</b>, the other witch hut: a giant red mushroom that somebody lives in. The door leads to a small kitchen in the stem,
     * and a ladder beside it goes up to the witch's room in the cap, with her brewing stand, a shelf and a window on three sides. The floor
     * up there is as high as that of the first hut, and no hole in it is near the middle, where the witch (and the cat) start. Smoke comes
     * out of the chimney.
     */
    private static Built mushroom() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState stem = Blocks.MUSHROOM_STEM.defaultBlockState();
        final BlockState cap = Blocks.RED_MUSHROOM_BLOCK.defaultBlockState();
        ring(m, 0, 3, 2, Blocks.PODZOL.defaultBlockState());
        ring(m, 0, 2, -1, plank);
        for (int y = 1; y < LOFT; y++) {
            ring(m, y, 2, 1, stem);
        }
        put(m, stem, -2, 1, -2, 2, 1, -2, 2, 1, 2, -2, 1, 2); // the roots
        ring(m, LOFT, 3, 1, gills());
        ring(m, LOFT, 1, -1, plank);
        ring(m, LOFT + 1, 4, 3, cap);
        ring(m, LOFT + 2, 4, 3, cap);
        ring(m, LOFT + 3, 3, 2, cap);
        ring(m, LOFT + 4, 2, -1, cap);
        put(m, Blocks.WHITE_WOOL.defaultBlockState(), 4, 4, 1, -1, 4, 4, -4, 4, -1, 1, 4, -4, 3, 5, 3, -4, 5, 1, -1, 5, -4, 2, 5, 4,
                2, 6, 2, -3, 6, 0, 0, 6, -3, -1, 6, 3, 1, 7, 0, -1, 7, -1);

        // The kitchen in the stem.
        door(m, Blocks.SPRUCE_DOOR, new BlockPos(0, 1, 2), Direction.NORTH, false);
        put(m, plank, 0, 0, 3);
        put(m, Blocks.ORANGE_STAINED_GLASS.defaultBlockState(), 2, 2, 0);
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), 1, 1, -1);
        put(m, standingBarrel(), -1, 1, -1);
        put(m, candles(Blocks.BROWN_CANDLE, 2), -1, 2, -1);

        // The ladder beside the door, and the witch's room.
        put(m, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -1, 1, 3, -1, 2, 3, -1, 3, 3);
        put(m, Blocks.ORANGE_STAINED_GLASS.defaultBlockState(), 4, 5, 0, -4, 5, 0, 0, 5, 4);
        put(m, Blocks.BOOKSHELF.defaultBlockState(), -2, 4, -2);
        put(m, Blocks.BREWING_STAND.defaultBlockState(), -2, 5, -2);
        put(m, standingBarrel(), 2, 4, 2);
        put(m, Blocks.POTTED_RED_MUSHROOM.defaultBlockState(), 2, 5, 2);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), -2, 5, 2);
        put(m, hangingLantern(), 0, 6, 0, 1, 2, 3);
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 2, 4, -2, 2, 5, -2, 2, 6, -2);
        put(m, Blocks.COBBLESTONE_WALL.defaultBlockState(), 2, 7, -2);
        put(m, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(), 2, 8, -2);
        put(m, Blocks.CAMPFIRE.defaultBlockState(), 2, 9, -2);

        // Outside: her cauldron, a lamp, and a small brown mushroom.
        put(m, Blocks.PODZOL.defaultBlockState(), 2, 0, 3, 3, 0, 2, -2, 0, 3, -3, 0, 3, 3, 0, -2, -3, 0, 2);
        put(m, waterCauldron(3), 2, 1, 3);
        put(m, Blocks.RED_MUSHROOM.defaultBlockState(), 3, 1, 2);
        put(m, Blocks.SPRUCE_FENCE.defaultBlockState(), 3, 1, -2);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), 3, 2, -2);
        put(m, stem, -3, 1, 3);
        put(m, Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState(), -3, 2, 3, -4, 2, 3, -2, 2, 3, -3, 2, 4, -3, 2, 2, -4, 2, 2, -2, 2, 4, -2, 2, 2);
        return finished(m, bes, 0, "minecraft:spruce_planks");
    }

    /** A round layer with a radius of {@code r}, without what lies within {@code hole}; −1 is no hole. */
    private static void ring(Map<BlockPos, BlockState> m, int y, int r, int hole, BlockState state) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (round(x, z, r) && (hole < 0 || !round(x, z, hole))) {
                    m.put(new BlockPos(x, y, z), state);
                }
            }
        }
    }

    private static boolean round(int x, int z, int r) {
        return r == 1 ? Math.abs(x) <= 1 && Math.abs(z) <= 1 : x * x + z * z <= r * r + 0.6 * r;
    }

    /** The underside of a mushroom on every side. */
    private static BlockState gills() {
        BlockState state = Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState();
        for (final var side : new net.minecraft.world.level.block.state.properties.BooleanProperty[]{BlockStateProperties.NORTH, BlockStateProperties.SOUTH,
                BlockStateProperties.EAST, BlockStateProperties.WEST, BlockStateProperties.UP, BlockStateProperties.DOWN}) {
            state = state.setValue(side, false);
        }
        return state;
    }
}
