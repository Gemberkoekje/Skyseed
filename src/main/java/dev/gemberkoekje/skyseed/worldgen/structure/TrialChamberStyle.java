package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;

import java.util.Map;

/**
 * What all pieces of the Trial Chamber have in common: its masonry, a builder that raises walls round any floor plan,
 * the trial spawners and vaults, and the connectors.
 */
final class TrialChamberStyle {
    private TrialChamberStyle() {}

    static final BlockState AIR = Blocks.AIR.defaultBlockState();
    static final BlockState BRICK = Blocks.TUFF_BRICKS.defaultBlockState();
    static final BlockState POLISHED = Blocks.POLISHED_TUFF.defaultBlockState();
    static final BlockState CARVED = Blocks.CHISELED_TUFF_BRICKS.defaultBlockState();
    static final BlockState SPIRAL = Blocks.CHISELED_TUFF.defaultBlockState();
    static final BlockState WARM = Blocks.WAXED_CUT_COPPER.defaultBlockState();
    static final BlockState WARM_PLATE = Blocks.WAXED_COPPER_BLOCK.defaultBlockState();
    static final BlockState WARM_STUD = Blocks.WAXED_CHISELED_COPPER.defaultBlockState();
    static final BlockState WARM_GRATE = Blocks.WAXED_COPPER_GRATE.defaultBlockState();
    static final BlockState GREEN = Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();
    static final BlockState GREEN_PLATE = Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState();
    static final BlockState GREEN_STUD = Blocks.WAXED_OXIDIZED_CHISELED_COPPER.defaultBlockState();
    static final BlockState GREEN_GRATE = Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState();
    static final BlockState LAMP = Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(BlockStateProperties.LIT, true);
    static final BlockState WEB = Blocks.COBWEB.defaultBlockState();
    static final BlockState MOSS = Blocks.MOSS_BLOCK.defaultBlockState();
    static final BlockState POST = Blocks.TUFF_BRICK_WALL.defaultBlockState();
    static final Block BRICK_STAIRS = Blocks.TUFF_BRICK_STAIRS;
    static final Block WARM_STAIRS = Blocks.WAXED_CUT_COPPER_STAIRS;
    static final Block GREEN_STAIRS = Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS;

    /** Which cells belong to a room. */
    @FunctionalInterface
    interface Plan {
        boolean at(int x, int z);
    }

    /** The height of a floor or a ceiling. */
    @FunctionalInterface
    interface Height {
        int at(int x, int z);
    }

    /** A pattern: along a wall and up, or across a floor. */
    @FunctionalInterface
    interface Tile {
        BlockState at(int a, int b);
    }

    /**
     * Floor, walls and ceiling round any floor plan. Where a floor or ceiling steps, the step is closed. A cell that is
     * neither inside nor next to it isn't touched, so the ground stays in cut corners.
     *
     * @param sizeX how wide the box is; cells outside the box count as open, so a room can go on in the piece next to it
     */
    static void room(Map<BlockPos, BlockState> m, int sizeX, int sizeZ, Plan inside, Height floor, Height ceiling,
                     Tile wall, Tile ground, Tile lid) {
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                final boolean in = inside.at(x, z);
                int low = in ? floor.at(x, z) : Integer.MAX_VALUE;
                int high = in ? ceiling.at(x, z) : Integer.MIN_VALUE;
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        final int nx = x + dx;
                        final int nz = z + dz;
                        if (nx >= 0 && nx < sizeX && nz >= 0 && nz < sizeZ && inside.at(nx, nz) && (!in || dx == 0 || dz == 0)) {
                            low = Math.min(low, floor.at(nx, nz));
                            high = Math.max(high, ceiling.at(nx, nz));
                        }
                    }
                }
                if (low == Integer.MAX_VALUE) {
                    continue;
                }
                final boolean alongX = z > 0 && inside.at(x, z - 1) || z < sizeZ - 1 && inside.at(x, z + 1);
                for (int y = low; y <= high; y++) {
                    final BlockState s;
                    if (!in) {
                        s = wall.at(alongX ? x : z, y);
                    } else if (y < floor.at(x, z)) {
                        s = BRICK;
                    } else if (y == floor.at(x, z)) {
                        s = ground.at(x, z);
                    } else if (y < ceiling.at(x, z)) {
                        s = AIR;
                    } else {
                        s = lid.at(x, z);
                    }
                    m.put(new BlockPos(x, y, z), s);
                }
            }
        }
    }

    // ===== masonry =====

    /**
     * A wall in storeys: a plain base course, framed panels of one copper tone with a motif in the middle, an orange belt
     * at {@code belt}, and calm brick above it with a carved stone here and there.
     */
    static Tile storeyWall(int belt, int shift) {
        return (along, y) -> {
            final int u = along + shift;
            if (y <= 0) {
                return BRICK;
            }
            if (y == belt) {
                return WARM;
            }
            if (y > belt) {
                return Math.floorMod(u, 4) == 0 ? CARVED : y == belt + 2 && Math.floorMod(u, 4) == 2 ? SPIRAL : BRICK;
            }
            return panel(u, y);
        };
    }

    /** Framed panels: a lattice of brick, and in every 3 by 3 field one copper tone round a motif. */
    static BlockState panel(int u, int y) {
        final int fu = Math.floorMod(u, 4);
        final int fv = Math.floorMod(y, 4);
        if (fu == 0 || fv == 0) {
            return fu == 0 && fv != 0 ? CARVED : BRICK;
        }
        final int field = Math.floorMod(Math.floorDiv(u, 4) * 2 + Math.floorDiv(y, 4), 4);
        if (fu == 2 && fv == 2) {
            return field % 2 == 0 ? GREEN_STUD : WARM_STUD;
        }
        return switch (field) {
            case 0 -> GREEN_PLATE;
            case 1 -> Blocks.WAXED_EXPOSED_COPPER.defaultBlockState();
            case 2 -> Blocks.WAXED_WEATHERED_COPPER.defaultBlockState();
            default -> WARM_PLATE;
        };
    }

    /** Brick and carved stone without copper, for the older rooms. */
    static Tile stoneWall(int belt) {
        return (along, y) -> y == belt ? POLISHED : Math.floorMod(along, 4) == 0 && y > 0 ? CARVED
                : scatter(along, y, 3, 9) == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : scatter(along, y, 5, 7) == 0 ? POLISHED : BRICK;
    }

    /** Laid floor in fields of green copper between bands of polished tuff, with a stud in the middle of each. */
    static BlockState copperFloor(int x, int z) {
        final int fx = Math.floorMod(x, 4);
        final int fz = Math.floorMod(z, 4);
        return fx == 0 || fz == 0 ? (fx == fz ? CARVED : POLISHED) : fx == 2 && fz == 2 ? GREEN_STUD : GREEN;
    }

    /** The stone floor and ceiling the Trial Chamber always had: a checker with a copper stud at every fourth cell. */
    static BlockState stoneFloor(int x, int z) {
        if (Math.floorMod(x, 4) == 0 && Math.floorMod(z, 4) == 0) {
            return GREEN_STUD;
        }
        return Math.floorMod(x + z, 2) == 0 ? BRICK : POLISHED;
    }

    static BlockState up(Block stairs, Direction full) {
        return stair(stairs, full, Half.TOP);
    }

    static BlockState step(Block stairs, Direction high) {
        return stair(stairs, high, Half.BOTTOM);
    }

    /** Upside-down stairs along the top of the walls of any floor plan, corners included; doorways stay free. */
    static void cornice(Map<BlockPos, BlockState> m, int sizeX, int sizeZ, Plan inside, int y, Block stairs) {
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                if (!inside.at(x, z) || !AIR.equals(m.get(new BlockPos(x, y, z)))) {
                    continue;
                }
                final boolean n = z > 0 && !inside.at(x, z - 1);
                final boolean s = z < sizeZ - 1 && !inside.at(x, z + 1);
                final boolean w = x > 0 && !inside.at(x - 1, z);
                final boolean e = x < sizeX - 1 && !inside.at(x + 1, z);
                if (!(n || s || w || e)) {
                    continue;
                }
                BlockState stair = up(stairs, w ? Direction.WEST : e ? Direction.EAST : n ? Direction.NORTH : Direction.SOUTH);
                if ((w || e) && (n || s)) {
                    stair = stair.setValue(StairBlock.SHAPE, w == n ? StairsShape.INNER_RIGHT : StairsShape.INNER_LEFT);
                }
                m.put(new BlockPos(x, y, z), stair);
            }
        }
    }

    /** A lamp on a chain of {@code length} links under the ceiling at {@code ceiling}. */
    static void hangLamp(Map<BlockPos, BlockState> m, int x, int ceiling, int z, int length) {
        fill(m, x, x, ceiling - length, ceiling - 1, z, z, chain());
        m.put(new BlockPos(x, ceiling - length - 1, z), LAMP);
    }

    // ===== what is in the rooms =====

    static void pot(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int... cells) {
        put(m, Blocks.DECORATED_POT.defaultBlockState(), cells);
        for (int i = 0; i < cells.length; i += 3) {
            final CompoundTag be = new CompoundTag();
            be.putString("id", "minecraft:decorated_pot");
            bes.put(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), be);
        }
    }

    static void dig(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int... cells) {
        put(m, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), cells);
        for (int i = 0; i < cells.length; i += 3) {
            bes.put(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), suspicious("minecraft:archaeology/trial_chambers"));
        }
    }

    static void vault(Map<BlockPos, BlockState> m, int x, int y, int z, Direction front) {
        m.put(new BlockPos(x, y, z), Blocks.VAULT.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
    }

    /** A vault for an ominous trial key, with the ominous reward (the heavy core among them). */
    static void ominousVault(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, Direction front) {
        m.put(new BlockPos(x, y, z), Blocks.VAULT.defaultBlockState().setValue(BlockStateProperties.OMINOUS, true)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, front));
        final CompoundTag key = new CompoundTag();
        key.putString("id", "minecraft:ominous_trial_key");
        key.putInt("count", 1);
        final CompoundTag config = new CompoundTag();
        config.putString("loot_table", "minecraft:chests/trial_chambers/reward_ominous");
        config.put("key_item", key);
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:vault");
        be.put("config", config);
        bes.put(new BlockPos(x, y, z), be);
    }

    /** A trial spawner with waves of {@code mob}, normal and ominous. */
    static void spawner(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, String mob) {
        m.put(new BlockPos(x, y, z), Blocks.TRIAL_SPAWNER.defaultBlockState());
        final CompoundTag entity = new CompoundTag();
        entity.putString("id", mob);
        final CompoundTag spawnData = new CompoundTag();
        spawnData.put("entity", entity);
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:trial_spawner");
        be.put("spawn_data", spawnData);
        be.put("normal_config", waves(mob, 5, 2));
        be.put("ominous_config", waves(mob, 8, 3));
        bes.put(new BlockPos(x, y, z), be);
    }

    private static CompoundTag waves(String mob, int total, int simultaneous) {
        final CompoundTag entity = new CompoundTag();
        entity.putString("id", mob);
        final CompoundTag data = new CompoundTag();
        data.put("entity", entity);
        final CompoundTag potential = new CompoundTag();
        potential.put("data", data);
        potential.putInt("weight", 1);
        final ListTag potentials = new ListTag();
        potentials.add(potential);
        final CompoundTag config = new CompoundTag();
        config.put("spawn_potentials", potentials);
        config.putFloat("total_mobs", total);
        config.putFloat("simultaneous_mobs", simultaneous);
        return config;
    }

    // ===== connectors =====

    /**
     * A connector in the threshold of a doorway. {@code name} is what it is, {@code target} what fits on it, and
     * {@code pool} where that comes from; an empty pool only lets itself be found.
     */
    static void connector(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, FrontAndTop way,
                          String name, String target, String pool, String becomes) {
        m.put(new BlockPos(x, y, z), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, way));
        bes.put(new BlockPos(x, y, z), jig("skyseed:" + name, "skyseed:" + target,
                pool.isEmpty() ? "minecraft:empty" : "skyseed:trial_chamber/" + pool, becomes));
    }
}
