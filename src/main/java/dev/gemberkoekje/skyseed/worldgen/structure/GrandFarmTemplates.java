package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * The large <b>Essence Farm</b>, for huge meadows only: a round terraced field with a harvester that goes round it for ever,
 * an engine cellar below, and a windmill. One spring waters half the field and turns the wheel in the cellar; the other half
 * has run wild, and a wedge of it fell into the cellar. Laid out round its anchor at (0, 0), under the edge of the field.
 *
 * <p>Four parts come in three looks each: the barn, the cloth on the sails, the cellar of the mill and what stands on the
 * harvester. The rest is the core, always the same. {@link LookWriter} cuts them apart.
 */
public final class GrandFarmTemplates {
    private GrandFarmTemplates() {}

    private static final String C = "create:", MA = "mysticalagriculture:";
    /** The middle of the field; the length of the harvester's arms. */
    private static final int FX = 3, FZ = 2, ARM = 7;
    /** The middle of the mill, its balcony and the axle of its sails. */
    private static final int MX = -9, MZ = -8, STAGE = 6, AXLE = 15, SAIL = 6;
    /** The floor of the engine room. */
    private static final int CELLAR = -6;

    /** In the south-west: an open barn full of hay; hives in a garden; or the walls of a byre with a tree in it. */
    private enum Barn { HAY, BEES, RUIN }

    /** How much cloth is left on the sails: nearly all of it; about half; or a few rags. */
    private enum Mill { WHOLE, TORN, BARE }

    /** The cellar of the mill: seed; mushrooms; or a foot of water. */
    private enum Store { SEEDS, MUSHROOMS, FLOODED }

    /** What goes round on the harvester: a mast with lamps; a scarecrow; or a pole with torn ribbons. */
    private enum Mast { LAMPS, SCARECROW, RIBBONS }

    /** One farm: the parts that differ. Everything else is the same in all of them. */
    private record Look(Barn barn, Mill mill, Store store, Mast mast) {}

    public static void generateInto(Path base) throws IOException {
        final Map<LookWriter.Part, Map<String, Built>> looks = new HashMap<>();
        looks.put(new LookWriter.Part("barn", new BoundingBox(-13, 0, 6, -5, 8, 12), new BlockPos(-5, 0, 5), Direction.SOUTH),
                LookWriter.looks(Barn.values(), it -> farm(new Look(it, Mill.WHOLE, Store.SEEDS, Mast.LAMPS))));
        looks.put(new LookWriter.Part("mill", new BoundingBox(-15, 9, -5, -6, 21, -4), new BlockPos(MX, 17, -6), Direction.SOUTH),
                LookWriter.looks(Mill.values(), it -> farm(new Look(Barn.HAY, it, Store.SEEDS, Mast.LAMPS))));
        looks.put(new LookWriter.Part("store", new BoundingBox(-11, CELLAR - 1, -10, -7, -2, -6), new BlockPos(-6, CELLAR, MZ), Direction.WEST),
                LookWriter.looks(Store.values(), it -> farm(new Look(Barn.HAY, Mill.WHOLE, it, Mast.LAMPS))));
        looks.put(new LookWriter.Part("mast", new BoundingBox(1, 1, 0, 5, 9, 4), new BlockPos(0, 1, FZ), Direction.EAST),
                LookWriter.looks(Mast.values(), it -> farm(new Look(Barn.HAY, Mill.WHOLE, Store.SEEDS, it))));
        LookWriter.write(base.resolve("essence_farm"), "grand",
                farm(new Look(Barn.HAY, Mill.WHOLE, Store.SEEDS, Mast.LAMPS)), looks);
    }

    /** The whole farm, laid out round its anchor. */
    private static Built farm(Look look) {
        final MixedBuild b = new MixedBuild();
        engineRoom(b);
        store(b, look.store());
        terrace(b);
        water(b);
        drives(b);
        crops(b);
        harvester(b);
        mast(b, look.mast());
        collapse(b);
        way(b);
        mill(b);
        sails(b, look.mill());
        barn(b, look.barn());
        outside(b);
        rooms(b);
        signs(b);
        linkFences(b.blocks);
        b.settlePaths();
        b.turns(Direction.Axis.Z, MX, AXLE, MZ + 4, SAIL + 1, 0, 1);
        b.turns(Direction.Axis.Y, FX, 2, FZ, ARM + 1.2, 0, 1);
        b.turns(Direction.Axis.Y, FX, 2, FZ, 4, 2, 8); // the mast
        anchor(b.blocks, b.data, BlockPos.ZERO, "minecraft:dirt");
        return b.built();
    }

    private static double off(int x, int z) {
        return Math.hypot(x - FX, z - FZ);
    }

    private static double mill(int x, int z) {
        return Math.hypot(x - MX, z - MZ);
    }

    private static BlockState stone(int x, int y, int z) {
        final Block[] all = {Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.CRACKED_STONE_BRICKS};
        return all[scatter(x, y, z, all.length)].defaultBlockState();
    }

    private static BlockState flow(int level) {
        return Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
    }

    private static BlockState log(Block log, Direction.Axis axis) {
        return log.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    private static BlockState leaves(Block leaves) {
        return leaves.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    // -------------------------------------------------------------------------------------------- under the field

    /** The round engine room under the field, on four pillars. */
    private static void engineRoom(MixedBuild b) {
        for (int x = FX - 8; x <= FX + 8; x++) {
            for (int z = FZ - 8; z <= FZ + 8; z++) {
                final double d = off(x, z);
                if (d < 7.5) {
                    for (int y = CELLAR; y < 0; y++) {
                        final boolean solid = d >= 6.5 || y == CELLAR || y == -1;
                        b.set(x, y, z, !solid ? Blocks.AIR.defaultBlockState() : y == CELLAR && scatter(x, 1, z, 4) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : stone(x, y, z));
                    }
                }
            }
        }
        for (final int dx : new int[]{-3, 3}) {
            for (final int dz : new int[]{-3, 3}) {
                for (int y = CELLAR + 1; y < -1; y++) {
                    b.set(FX + dx, y, FZ + dz, y == CELLAR + 1 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y));
                }
                b.put(stair(Blocks.OAK_STAIRS, Direction.EAST, Half.TOP), FX + dx - 1, -2, FZ + dz);
                b.put(stair(Blocks.OAK_STAIRS, Direction.WEST, Half.TOP), FX + dx + 1, -2, FZ + dz);
                b.put(stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.TOP), FX + dx, -2, FZ + dz - 1);
                b.put(stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.TOP), FX + dx, -2, FZ + dz + 1);
            }
        }
        b.put(standingBarrel(), FX - 5, CELLAR + 1, FZ - 2, FX - 5, CELLAR + 1, FZ - 3, FX - 5, CELLAR + 2, FZ - 3);
        b.put(Blocks.HAY_BLOCK, FX - 1, CELLAR + 1, FZ - 6, FX, CELLAR + 1, FZ - 6);
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), FX - 2, CELLAR + 1, FZ - 5);
        b.data(FX - 2, CELLAR + 1, FZ - 5, StructureParts.lootChest("skyseed:chests/essence_farm_scrap"));
        b.put(Blocks.COBWEB, FX - 4, -2, FZ + 4, FX - 5, -2, FZ - 1, FX + 1, -2, FZ - 5);
        b.put(hangingLantern(), FX - 2, -2, FZ, FX - 1, -2, FZ + 5);
        b.mod(MA + "inferium_growth_accelerator", FX - 3, CELLAR + 1, FZ + 5, FX - 2, CELLAR + 1, FZ + 5);
    }

    /** The round cellar of the mill, with a way through from the engine room: seed; mushrooms; or a foot of water. */
    private static void store(MixedBuild b, Store look) {
        for (int x = MX - 3; x <= MX + 3; x++) {
            for (int z = MZ - 3; z <= MZ + 3; z++) {
                final double d = mill(x, z);
                if (d < 3.5) {
                    for (int y = CELLAR; y < 0; y++) {
                        final boolean solid = d >= 2.6 || y == CELLAR || y == -1;
                        if (y == CELLAR && z == MZ - 3) {
                            continue; // under the wall, on the side where the water of the flooded one doesn't come
                        }
                        b.set(x, y, z, solid ? stone(x, y, z) : Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        for (int k = 0; k <= 5; k++) { // a crooked passage
            final int x = MX + 2 + k;
            for (int z = MZ + 1; z <= MZ + 6; z++) {
                final boolean in = k < 4 ? z >= MZ + 1 + k && z <= MZ + 2 + k : z >= MZ + 4 && z <= MZ + 5;
                if (!in) {
                    continue;
                }
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int y = CELLAR; y <= CELLAR + 4; y++) {
                            if (!b.blocks.containsKey(new BlockPos(x + dx, y, z + dz))) {
                                b.set(x + dx, y, z + dz, stone(x + dx, y, z + dz));
                            }
                        }
                    }
                }
            }
        }
        for (int k = 0; k <= 5; k++) {
            for (int j = 1; j <= 2; j++) {
                final int z = MZ + j + Math.min(k, 3);
                for (int y = CELLAR + 1; y <= CELLAR + 3; y++) {
                    b.put(Blocks.AIR, MX + 2 + k, y, z);
                }
            }
        }
        final int f = CELLAR + 1;
        switch (look) {
            case SEEDS -> {
                b.put(standingBarrel(), MX - 2, f, MZ, MX - 2, f, MZ + 1, MX - 2, f + 1, MZ, MX - 1, f, MZ + 2);
                b.put(Blocks.BROWN_WOOL, MX, f, MZ + 2, MX + 1, f, MZ - 2, MX + 2, f, MZ - 1);
                b.put(Blocks.BROWN_CARPET, MX, f + 1, MZ + 2);
                b.put(Blocks.DECORATED_POT, MX - 1, f, MZ - 2);
                b.put(hangingLantern(), MX, -2, MZ);
            }
            case MUSHROOMS -> {
                for (int x = MX - 2; x <= MX + 2; x++) {
                    for (int z = MZ - 2; z <= MZ + 2; z++) {
                        if (mill(x, z) < 2.6) {
                            b.put(Blocks.MYCELIUM, x, CELLAR, z);
                            final int k = scatter(x, 3, z, 5);
                            if (k < 2 && x < MX + 2 && z > MZ - 1) {
                                b.put(k == 0 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM, x, f, z);
                            }
                        }
                    }
                }
                b.put(Blocks.SHROOMLIGHT, MX - 2, f + 1, MZ);
                b.put(Blocks.MUSHROOM_STEM, MX - 2, f, MZ);
            }
            case FLOODED -> {
                for (int x = MX - 2; x <= MX + 1; x++) {
                    for (int z = MZ - 1; z <= MZ + 2; z++) {
                        if (mill(x, z) < 2.6 && x < MX + 1) {
                            b.put(Blocks.WATER, x, CELLAR, z);
                            b.set(x, CELLAR - 1, z, stone(x, 2, z));
                        }
                    }
                }
                b.put(Blocks.LILY_PAD, MX - 1, f, MZ + 1, MX - 2, f, MZ);
                b.put(standingBarrel(), MX + 1, f, MZ - 2);
                b.put(Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), MX, -2, MZ);
                b.put(Blocks.MOSS_CARPET, MX - 1, f, MZ - 2);
            }
        }
        for (int y = f; y <= 0; y++) {
            b.put(Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), MX, y, MZ - 2);
        }
    }

    // -------------------------------------------------------------------------------------------------- the field

    /** The terrace, one block above the grass, with a stepped rim. */
    private static void terrace(MixedBuild b) {
        for (int x = FX - 10; x <= FX + 10; x++) {
            for (int z = FZ - 10; z <= FZ + 10; z++) {
                final double d = off(x, z);
                if (d >= 9.45) {
                    continue;
                }
                b.put(d < 8.55 ? Blocks.DIRT.defaultBlockState() : stone(x, 0, z), x, 0, z);
                if (d < 1.5) {
                    b.set(x, 1, z, Blocks.POLISHED_ANDESITE.defaultBlockState());
                } else if (d < 7.45) {
                    b.put(Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7), x, 1, z);
                } else if (d < 8.55) {
                    b.set(x, 1, z, stone(x, 1, z));
                } else {
                    final int dx = x - FX;
                    final int dz = z - FZ;
                    final Direction in = Math.abs(dx) > Math.abs(dz) ? dx > 0 ? Direction.WEST : Direction.EAST : dz > 0 ? Direction.NORTH : Direction.SOUTH;
                    if (scatter(x, 5, z, 9) > 0) {
                        b.put(stair(scatter(x, 6, z, 3) == 0 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, in, Half.BOTTOM), x, 1, z);
                    }
                }
            }
        }
    }

    /**
     * Stone in the outer corner of the wheel pit that nobody could ever see: under the walk, and behind the corner that is cut
     * off. It is the part farthest from the middle, and on a thin island it would come out underneath.
     */
    private static boolean hidden(int x, int y, int z) {
        final int z0 = FZ - 10;
        final boolean fall = x == 11 && z == z0; // the water comes down against this
        if (y > -2 || z > z0 || z == z0 && !fall) {
            return false;
        }
        return y == CELLAR && (z < z0 || fall)
                || y == CELLAR + 1 && (z == z0 - 3 || x == 11 && !fall || x == 10 && z == z0 - 2)
                || x == 11 && z < z0 || x == 10 && z == z0 - 3;
    }

    /** One spring in the north: it runs into the field, and east over the wheel pit, where it falls past the wheel. */
    private static void water(MixedBuild b) {
        final int z0 = FZ - 10;
        for (int x = 2; x <= 11; x++) { // the pit
            for (int z = z0 - 3; z <= z0 + 2; z++) {
                final boolean wall = x == 2 || x == 11 || z == z0 - 3 || z == z0 + 2;
                for (int y = CELLAR; y <= 0; y++) {
                    if (hidden(x, y, z)) {
                        continue;
                    }
                    if (wall || y == CELLAR) {
                        if (off(x, z) >= 7.5) {
                            b.set(x, y, z, stone(x, y, z));
                        }
                    } else {
                        b.put(Blocks.AIR, x, y, z);
                    }
                }
            }
        }
        for (int x = 3; x <= 10; x++) {
            for (int z = z0 - 2; z <= z0 + 1; z++) {
                if (z != z0 && !hidden(x, CELLAR + 1, z)) {
                    b.set(x, CELLAR + 1, z, stone(x, 3, z));    // the walks beside the water
                }
            }
        }
        for (int y = CELLAR + 2; y < 0; y++) {
            b.set(10, y, z0 - 2, stone(10, y, z0 - 2)); // cuts off the corner behind the fall
        }
        for (int x = 2; x <= 11; x++) { // the trough over it
            b.set(x, 0, z0, stone(x, 0, z0));
            b.set(x, 1, z0 - 1, stone(x, 1, z0 - 1));
            b.set(x, 1, z0 + 1, stone(x, 1, z0 + 1));
            b.set(x, 0, z0 + 1, stone(x, 0, z0 + 1));
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP), x, 0, z0 - 1);
        }
        b.set(2, 1, z0, stone(2, 1, z0));
        b.set(11, 1, z0, stone(11, 1, z0));
        b.set(3, CELLAR + 1, z0, stone(3, 1, z0));
        for (int y = CELLAR + 1; y <= 0; y++) { // the cheeks of the fall
            b.set(10, y, z0 - 1, stone(10, y, z0 - 1));
            b.set(10, y, z0 + 1, stone(10, y, z0 + 1));
        }
        for (int x = 3; x <= 10; x++) {
            b.put(flow(x - 3), x, 1, z0);
        }
        for (int y = 0; y > CELLAR; y--) {
            b.put(flow(8), 10, y, z0);
        }
        for (int x = 9; x >= 4; x--) {
            b.put(flow(10 - x), x, CELLAR + 1, z0);
        }
        for (int z = z0 + 1; z <= z0 + 7; z++) { // into the field
            b.put(flow(z - z0), FX, 1, z);
            b.set(FX, 0, z, stone(FX, 0, z));
            for (final int x : new int[]{FX - 1, FX + 1}) {
                if (off(x, z) >= 7.45) {
                    b.set(x, 1, z, stone(x, 1, z));
                }
            }
        }
        // The well head: an old arch over the spring.
        b.set(2, 2, z0, stone(2, 2, z0));
        b.set(2, 3, z0, stone(2, 3, z0));
        b.set(4, 2, z0 - 1, stone(4, 2, z0));
        b.set(2, 2, z0 - 1, stone(2, 2, z0 - 1));
        b.set(3, 2, z0 - 1, stone(3, 2, z0 - 1));
        b.set(3, 3, z0 - 1, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        b.put(stair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 4, 3, z0 - 1);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), 3, 4, z0 - 1);
        b.put(Blocks.STONE_BRICK_SLAB, 2, 4, z0);
        // A fence round the opening of the pit.
        for (int x = 3; x <= 10; x++) {
            b.put(Blocks.OAK_FENCE, x, 1, z0 - 3);
        }
        b.clear(6, 1, z0 - 3);
        // The passage from the pit to the engine room.
        for (int z = z0 + 2; z <= 0; z++) {
            for (int x = 6; x <= 10; x++) {
                for (int y = CELLAR; y <= -1; y++) {
                    final boolean open = x > 6 && x < 10 && y > CELLAR && y < -1;
                    if (open) {
                        b.put(Blocks.AIR, x, y, z);
                    } else if (!b.has(x, y, z) && off(x, z) >= 6.5) {
                        b.set(x, y, z, stone(x, y, z));
                    }
                }
            }
        }
    }

    /**
     * From the wheel through the passage to the middle, and up to the harvester. That stands still until somebody turns the
     * lever in the engine room, or it would have mown the field before anybody sees it.
     */
    private static void drives(MixedBuild b) {
        final int z0 = FZ - 10;
        b.mod(C + "large_water_wheel[axis=z,extension=false]", 8, -3, z0);
        for (int z = z0 + 1; z < FZ; z++) {
            b.mod(C + "shaft[axis=z]", 8, -3, z);
        }
        b.mod(C + "shaft[axis=z]", 8, -3, z0 - 1);
        b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y), 8, -3, z0 - 2, 8, -4, z0 - 2);
        b.mod(C + "large_cogwheel[axis=z]", 8, -3, -1);
        b.mod(C + "cogwheel[axis=z]", 7, -2, -1);
        b.mod(C + "gearbox[axis=y]", 8, -3, FZ);
        for (int x = FX + 1; x < 8; x++) {
            b.mod(C + "shaft[axis=x]", x, -3, FZ);
        }
        b.mod(C + "large_cogwheel[axis=x]", 5, -3, FZ);
        b.mod(C + "cogwheel[axis=x]", 5, -4, FZ + 1);
        b.mod(C + "shaft[axis=x]", 4, -4, FZ + 1);
        b.mod(C + "gearbox[axis=z]", FX, -3, FZ);
        b.mod(C + "andesite_casing", FX, -4, FZ, FX, CELLAR + 1, FZ, 8, -4, FZ, 8, CELLAR + 1, FZ);
        b.mod(C + "clutch[axis=y,powered=true]", FX, -2, FZ);
        b.mod(C + "shaft[axis=y]", FX, -1, FZ, FX, 0, FZ);
        b.put(Blocks.POLISHED_ANDESITE, FX, -2, FZ + 1);
        b.put(Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.WALL)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).setValue(BlockStateProperties.POWERED, true), FX, -2, FZ + 2);
        b.mod(C + "mechanical_bearing[facing=up]", FX, 1, FZ);
        final CompoundTag keep = new CompoundTag();
        keep.putInt("ScrollValue", 1);
        b.data(FX, 1, FZ, keep);
    }

    /** Rings of crops: essence round the middle, then grain, then roots. The far half has gone wild. */
    private static void crops(MixedBuild b) {
        for (int x = FX - 8; x <= FX + 8; x++) {
            for (int z = FZ - 8; z <= FZ + 8; z++) {
                final double d = off(x, z);
                if (d < 1.5 || d >= 7.45 || !b.has(x, 1, z) || !b.blocks.get(new BlockPos(x, 1, z)).is(Blocks.FARMLAND)) {
                    continue;
                }
                if (z == FZ) { // where the arms rest
                    b.put(Blocks.COARSE_DIRT, x, 1, z);
                    continue;
                }
                final int luck = scatter(x, 2, z, 8);
                final boolean wild = z > FZ + 1 || x < FX - 4;
                if (wild && luck < 5) {
                    b.put(luck < 2 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK, x, 1, z);
                    if (luck > 0) {
                        b.put(luck == 1 ? Blocks.DEAD_BUSH : luck == 2 ? Blocks.SHORT_GRASS : luck == 3 ? Blocks.POPPY : Blocks.FERN, x, 2, z);
                    }
                    continue;
                }
                if (d < 3.55) {
                    b.mod(MA + "inferium_farmland[moisture=7]", x, 1, z);
                    b.mod(MA + "inferium_crop[age=" + (luck > 2 ? 7 : 3 + luck) + "]", x, 2, z);
                    if (scatter(x, 4, z, 4) == 0) {
                        b.mod(MA + "inferium_growth_accelerator", x, 0, z);
                    }
                } else if (d < 5.55) {
                    b.put(Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7, luck > 1 ? 7 : 4), x, 2, z);
                } else {
                    b.put((x < FX ? Blocks.CARROTS : Blocks.POTATOES).defaultBlockState().setValue(BlockStateProperties.AGE_7, luck > 1 ? 7 : 5), x, 2, z);
                }
            }
        }
    }

    /** Worn signs in the mill, left of its ladder, and in the engine room, under the lever. */
    private static void signs(MixedBuild b) {
        b.sign(Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -10, 2, -10, "flour", 4);
        b.sign(Blocks.OAK_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 1), 3, -5, 3, "harvester", 4);
    }

    /** The machine that goes round: a barrel as its hub, which keeps the harvest, two arms with blades, and a mast with lamps. */
    private static void harvester(MixedBuild b) {
        b.put(standingBarrel(), FX, 2, FZ);
        for (int i = 1; i <= ARM; i++) {
            b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), FX + i, 2, FZ, FX - i, 2, FZ);
            if (i > 1) {
                b.mod(C + "mechanical_harvester[facing=south,waterlogged=false]", FX + i, 2, FZ + 1);
                b.mod(C + "mechanical_harvester[facing=north,waterlogged=false]", FX - i, 2, FZ - 1);
                b.put(Blocks.COARSE_DIRT, FX + i, 1, FZ + 1, FX - i, 1, FZ - 1);
            }
        }
        b.glue(FX - 2, FX + 2, 2, 9, FZ - 2, FZ + 2);
        b.glue(FX - ARM, FX + 1, 2, 2, FZ, FZ); // only the arms: the crops beside them have to stay
        b.glue(FX - 1, FX + ARM, 2, 2, FZ, FZ);
    }

    /** What stands on the hub and goes round with it: a mast with lamps; a scarecrow; or a pole with torn ribbons. */
    private static void mast(MixedBuild b, Mast look) {
        final BlockState pole = log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y);
        switch (look) {
            case LAMPS -> {
                for (int y = 3; y <= 7; y++) {
                    b.put(pole, FX, y, FZ);
                }
                for (final Direction to : Direction.Plane.HORIZONTAL) {
                    for (int i = 1; i <= 2; i++) {
                        b.put(Blocks.OAK_FENCE, FX + i * to.getStepX(), 7, FZ + i * to.getStepZ());
                    }
                    b.put(hangingLantern(), FX + 2 * to.getStepX(), 6, FZ + 2 * to.getStepZ());
                }
                b.put(Blocks.HAY_BLOCK, FX, 8, FZ);
            }
            case SCARECROW -> {
                b.put(Blocks.OAK_FENCE, FX, 3, FZ, FX, 4, FZ);
                b.put(Blocks.HAY_BLOCK, FX, 5, FZ);
                b.put(Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X), FX, 6, FZ);
                b.put(Blocks.OAK_FENCE, FX + 1, 6, FZ, FX - 1, 6, FZ, FX + 2, 6, FZ, FX - 2, 6, FZ);
                b.put(Blocks.JACK_O_LANTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), FX, 7, FZ);
                b.put(Blocks.DARK_OAK_SLAB, FX, 8, FZ);
                b.put(hangingLantern(), FX + 2, 5, FZ);
                b.put(chain(), FX - 2, 5, FZ);
            }
            case RIBBONS -> {
                for (int y = 3; y <= 8; y++) {
                    b.put(pole, FX, y, FZ);
                }
                b.put(Blocks.WHITE_WOOL, FX + 1, 8, FZ, FX + 1, 7, FZ, FX + 2, 7, FZ, FX + 2, 6, FZ);
                b.put(Blocks.RED_WOOL, FX, 8, FZ + 1, FX, 7, FZ + 1, FX, 7, FZ + 2, FX, 6, FZ + 2, FX, 5, FZ + 2);
                b.put(Blocks.WHITE_WOOL, FX - 1, 8, FZ, FX - 1, 7, FZ, FX - 2, 7, FZ);
                b.put(Blocks.RED_WOOL, FX, 8, FZ - 1, FX, 7, FZ - 1, FX, 7, FZ - 2, FX, 6, FZ - 2);
                b.put(leaves(Blocks.FLOWERING_AZALEA_LEAVES), FX, 9, FZ);
            }
        }
    }

    /** The wedge in the south-east that fell into the engine room, and the heap you can climb out over. */
    private static void collapse(MixedBuild b) {
        for (int x = FX; x <= FX + 8; x++) {
            for (int z = FZ; z <= FZ + 8; z++) {
                final double d = off(x, z);
                final double turn = Math.toDegrees(Math.atan2(z - FZ, x - FX));
                final double ragged = scatter(x, 3, z, 3) * .5;
                if (d > 3 + ragged && d < 7.2 && turn > 22 - 6 * ragged && turn < 78 + 6 * ragged) {
                    for (int y = -1; y <= 2; y++) {
                        b.put(Blocks.AIR, x, y, z);
                    }
                }
            }
        }
        for (final int[] h : new int[][]{{5, 7, 2}, {6, 7, 3}, {7, 7, 4}, {6, 6, 2}, {7, 6, 3}, {8, 6, 5}, {8, 5, 4}, {7, 5, 2}, {8, 4, 2}, {6, 5, 1}, {5, 6, 1}, {7, 4, 1}, {9, 5, 6}, {4, 7, 1}}) {
            for (int y = CELLAR + 1; y <= CELLAR + h[2]; y++) {
                b.set(h[0], y, h[1], scatter(h[0], y & 1, h[1], 3) == 0 ? stone(h[0], y, h[1]) : (y == CELLAR + h[2] ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT).defaultBlockState());
            }
        }
        b.put(Blocks.SHORT_GRASS, 7, -1, 7);
    }

    /** The stairs down to the engine room, from the west, under a low roof. */
    private static void way(MixedBuild b) {
        for (int k = 0; k <= 5; k++) {
            final int x = -10 + k;
            for (int z = FZ - 1; z <= FZ + 1; z++) {
                for (int y = -k - 1; y <= Math.min(-k + 3, 0); y++) {
                    if (z != FZ || y == -k - 1) {
                        b.set(x, y, z, stone(x, y, z));
                    }
                }
                if (k > 2) {
                    b.set(x, -k + 4, z, stone(x, 9, z));
                }
            }
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), x, -k, FZ);
            for (int y = -k + 1; y <= -k + 3; y++) {
                b.put(Blocks.AIR, x, y, FZ);
            }
        }
        b.fill(-4, -4, CELLAR + 1, CELLAR + 3, FZ, FZ, Blocks.AIR);
        b.fill(-4, -4, CELLAR, CELLAR, FZ, FZ, Blocks.STONE_BRICKS);
        // A gabled hood over the way in.
        for (final int z : new int[]{FZ - 1, FZ + 1}) {
            for (int x = -10; x <= -7; x++) {
                b.set(x, 1, z, stone(x, 1, z));
                b.set(x, 2, z, x == -10 || x == -7 ? log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y) : stone(x, 2, z));
            }
        }
        for (int x = -11; x <= -7; x++) {
            b.put(stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 3, FZ - 1);
            b.put(stair(Blocks.MANGROVE_STAIRS, Direction.NORTH, Half.BOTTOM), x, 3, FZ + 1);
            b.put(Blocks.MANGROVE_SLAB, x, 4, FZ);
        }
        for (int y = 1; y <= 3; y++) {
            b.set(-6, y, FZ, stone(-6, y, FZ));
        }
        b.put(Blocks.LANTERN, -11, 1, FZ + 1);
    }

    // ------------------------------------------------------------------------------------------------- the windmill

    /** Stone below, a balcony, then dark boards; the mill turns a millstone that a barrel upstairs feeds. */
    private static void mill(MixedBuild b) {
        for (int x = MX - 5; x <= MX + 5; x++) {
            for (int z = MZ - 5; z <= MZ + 5; z++) {
                final double d = mill(x, z);
                if (d < 3.5) {
                    for (int y = 0; y <= 10; y++) {
                        final boolean wall = d >= 2.6;
                        if (y == 0 && x == MX && z == MZ - 2) {
                            continue;
                        }
                        if (y == 0 || wall && y < STAGE) {
                            b.set(x, y, z, stone(x, y, z));
                        } else if (y == STAGE) {
                            b.put(wall ? Blocks.STRIPPED_OAK_LOG : Blocks.OAK_PLANKS, x, y, z);
                        } else if (wall) {
                            final boolean post = Math.abs(x - MX) == 2 && Math.abs(z - MZ) == 2;
                            b.put(post ? log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y) : Blocks.CALCITE.defaultBlockState(), x, y, z);
                        }
                    }
                    b.put(Blocks.DARK_OAK_PLANKS, x, 11, z);
                }
                if (d >= 3.5 && d < 5.45) { // the balcony
                    b.put(topSlab(Blocks.OAK_SLAB), x, STAGE, z);
                }
                if (d >= 4.6 && d < 5.45) {
                    b.put(Blocks.OAK_FENCE, x, STAGE + 1, z);
                }
                final int dx = Math.abs(x - MX);
                final int dz = Math.abs(z - MZ);
                if (Math.max(dx, dz) == 2 && dx + dz < 4) {
                    for (int y = 12; y <= 14; y++) {
                        b.put(Blocks.DARK_OAK_PLANKS, x, y, z);
                    }
                }
                if (d >= 2.6 && d < 3.5) { // a skirt of shingles where it narrows
                    final Direction in = dx > dz ? x < MX ? Direction.EAST : Direction.WEST : z < MZ ? Direction.SOUTH : Direction.NORTH;
                    b.put(stair(Blocks.DARK_OAK_STAIRS, in, Half.BOTTOM), x, 11, z);
                }
            }
        }
        for (final Direction to : Direction.Plane.HORIZONTAL) { // struts under the balcony
            final Direction back = to.getOpposite();
            b.put(stair(Blocks.OAK_STAIRS, back, Half.TOP), MX + 4 * to.getStepX(), STAGE - 1, MZ + 4 * to.getStepZ());
            b.put(Blocks.OAK_PLANKS, MX + 4 * to.getStepX(), STAGE, MZ + 4 * to.getStepZ()); // down to the bracket
            b.put(Blocks.OAK_LOG, MX + 4 * to.getStepX() - to.getStepX(), STAGE - 2, MZ + 4 * to.getStepZ() - to.getStepZ());
        }
        // The cap, a small gable with its ridge along the axle.
        for (int z = MZ - 3; z <= MZ + 3; z++) {
            for (int i = 0; i <= 3; i++) {
                if (i < 3) {
                    b.put(stair(Blocks.MANGROVE_STAIRS, Direction.EAST, Half.BOTTOM), MX - 3 + i, 15 + i, z);
                    b.put(stair(Blocks.MANGROVE_STAIRS, Direction.WEST, Half.BOTTOM), MX + 3 - i, 15 + i, z);
                } else {
                    b.put(Blocks.MANGROVE_SLAB, MX, 18, z);
                    b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), MX, 17, z);
                }
            }
        }
        for (final int z : new int[]{MZ - 2, MZ + 2}) {
            b.put(Blocks.OAK_PLANKS, MX - 1, 15, z, MX, 15, z, MX + 1, 15, z, MX - 2, 15, z, MX + 2, 15, z, MX, 16, z, MX - 1, 16, z, MX + 1, 16, z);
            b.put(stair(Blocks.MANGROVE_STAIRS, Direction.EAST, Half.BOTTOM), MX - 2, 16, z);
            b.put(stair(Blocks.MANGROVE_STAIRS, Direction.WEST, Half.BOTTOM), MX + 2, 16, z);
        }
        for (int x = MX - 1; x <= MX + 1; x++) {
            for (int z = MZ - 1; z <= MZ + 1; z++) {
                b.put(Blocks.OAK_PLANKS, x, 14, z);
            }
        }
        // Doors and windows.
        b.clearBox(MX, MX, 1, 2, MZ + 3, MZ + 3);
        door(b.blocks, Blocks.OAK_DOOR, new BlockPos(MX, 1, MZ + 3), Direction.NORTH, true);
        b.clearBox(MX + 3, MX + 3, STAGE + 1, STAGE + 2, MZ, MZ);
        for (final int[] w : new int[][]{{MX - 3, MZ}, {MX + 1, MZ - 3}}) { // in the north beside the ladder
            b.put(Blocks.GLASS_PANE, w[0], 3, w[1], w[0], STAGE + 2, w[1], w[0], STAGE + 3, w[1]);
        }
        b.put(Blocks.GLASS_PANE, MX, STAGE + 3, MZ + 3, MX - 2, 13, MZ, MX + 2, 13, MZ);
        // Ladders: to the balcony, to the loft, into the cap.
        final BlockState ladder = Blocks.LADDER.defaultBlockState();
        for (int y = 1; y <= 11; y++) {
            b.put(ladder.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), MX, y, MZ - 2);
        }
        for (int y = 12; y <= 14; y++) {
            b.put(ladder.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), MX - 1, y, MZ - 1);
        }
        b.put(Blocks.DARK_OAK_PLANKS, MX, 11, MZ - 3, MX, 12, MZ - 3, MX, 13, MZ - 3, MX, 14, MZ - 2); // a niche over the ladder
        b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), MX, 14, MZ - 3);
        b.put(Blocks.AIR, MX, 12, MZ - 2, MX, 13, MZ - 2);
        // The millstone: from the barrel upstairs through a chute, and out below through a hopper.
        for (int y = 3; y < AXLE; y++) {
            b.mod(C + "shaft[axis=y]", MX, y, MZ);
        }
        b.mod(C + "gearbox[axis=x]", MX, AXLE, MZ);
        b.mod(C + "shaft[axis=z]", MX, AXLE, MZ + 1);
        b.mod(C + "andesite_encased_shaft[axis=z]", MX, AXLE, MZ + 2);
        b.mod(C + "windmill_bearing[facing=south]", MX, AXLE, MZ + 3);
        final CompoundTag go = new CompoundTag();
        go.putBoolean("QueueAssembly", true);
        b.data(MX, AXLE, MZ + 3, go);
        b.mod(C + "cogwheel[axis=y]", MX, 2, MZ);
        b.mod(C + "millstone", MX + 1, 2, MZ);
        b.put(Blocks.HOPPER.defaultBlockState().setValue(BlockStateProperties.FACING_HOPPER, Direction.WEST), MX + 1, 1, MZ);
        b.put(Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST), MX, 1, MZ);
        for (int y = 3; y <= STAGE; y++) {
            b.mod(C + "chute[facing=down,shape=normal,waterlogged=false]", MX + 1, y, MZ);
        }
        b.put(standingBarrel(), MX + 1, STAGE + 1, MZ);
        // What the miller left.
        b.put(Blocks.WHITE_WOOL, MX - 2, 1, MZ + 1, MX - 1, 1, MZ + 2, MX - 2, STAGE + 1, MZ + 1);
        b.put(Blocks.HAY_BLOCK, MX + 2, 1, MZ - 1, MX + 1, 1, MZ - 2, MX - 2, STAGE + 1, MZ - 1);
        b.put(Blocks.WHITE_CARPET, MX - 2, 2, MZ + 1);
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), MX - 2, STAGE + 1, MZ);
        b.data(MX - 2, STAGE + 1, MZ, StructureParts.lootChest("skyseed:chests/essence_farm_scrap"));
        b.put(Blocks.LANTERN, MX + 2, 2, MZ - 1, MX + 1, 12, MZ + 1);
        b.put(Blocks.COBWEB, MX + 1, 13, MZ - 1, MX + 2, STAGE + 3, MZ + 1);
    }

    /** Four sails of six blocks; they put themselves together and turn, whatever they have lost. */
    private static void sails(MixedBuild b, Mill look) {
        final int z = MZ + 4;
        b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), MX, AXLE, z);
        for (int i = 1; i <= SAIL; i++) {
            b.mod(C + "sail_frame[facing=south]", MX + i, AXLE, z, MX - i, AXLE, z, MX, AXLE + i, z, MX, AXLE - i, z);
            if (i > 1) {
                cloth(b, look, i, MX + i, AXLE + 1, z, 0);
                cloth(b, look, i, MX - i, AXLE - 1, z, 1);
                cloth(b, look, i, MX - 1, AXLE + i, z, 2);
                cloth(b, look, i, MX + 1, AXLE - i, z, 3);
            }
        }
    }

    private static void cloth(MixedBuild b, Mill look, int i, int x, int y, int z, int sail) {
        final int torn = look == Mill.WHOLE ? 1 : look == Mill.TORN ? 3 : 6;
        final boolean gone = scatter(i, sail, 3, 8) < torn;
        b.mod(C + (gone ? "sail_frame" : "white_sail") + "[facing=south]", x, y, z);
    }

    // ------------------------------------------------------------------------------------------------- round about

    /** In the south-west: an open barn full of hay; hives in a garden; or the walls of a byre with a tree in it. */
    private static void barn(MixedBuild b, Barn look) {
        final int x0 = -13;
        final int x1 = -7;
        final int z0 = 6;
        final int z1 = 12;
        final BlockState post = log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y);
        // The outer corner is cut off: it would be the farthest of the whole farm, and hang over the edge of a small island.
        final BiPredicate<Integer, Integer> corner = (x, z) -> x - x0 + z1 - z < 2;
        switch (look) {
            case HAY -> {
                for (int z = z0; z <= z1; z++) {
                    for (int x = x0; x <= x1; x++) {
                        if (corner.test(x, z)) {
                            continue;
                        }
                        b.put(scatter(x, 1, z, 3) == 0 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH, x, 0, z);
                    }
                    final int[][] arc = {{0, 5}, {1, 6}, {2, 7}};
                    for (final int[] a : arc) {
                        if (z == z1 && a[0] > 0 || z > z0 + 3 && z < z1 && a[0] == 1) {
                            continue; // sheets that blew off
                        }
                        b.put(stair(Blocks.MANGROVE_STAIRS, Direction.EAST, Half.BOTTOM), x0 + a[0], a[1], z);
                        b.put(stair(Blocks.MANGROVE_STAIRS, Direction.WEST, Half.BOTTOM), x1 - a[0], a[1], z);
                    }
                    b.put(Blocks.MANGROVE_SLAB, x0 + 3, 8, z);
                }
                for (final int z : new int[]{z0 + 1, z1 - 1}) {
                    for (final int x : new int[]{x0 + 1, x1 - 1}) {
                        for (int y = 1; y <= 5; y++) {
                            b.put(y == 1 ? Blocks.STONE_BRICKS.defaultBlockState() : post, x, y, z);
                        }
                    }
                    for (int x = x0 + 2; x < x1 - 1; x++) {
                        b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), x, 5, z);
                    }
                    for (int y = 6; y <= 7; y++) {
                        b.put(post, x0 + 3, y, z);
                    }
                }
                for (int x = x0 + 2; x <= x1 - 2; x++) {
                    for (int z = z0 + 1; z <= z1 - 2; z++) {
                        final int high = z == z1 - 2 ? 1 : 1 + scatter(x, 6, z, 3);
                        for (int y = 1; y <= high; y++) {
                            b.put(Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, scatter(x, y, z, 2) == 0 ? Direction.Axis.X : Direction.Axis.Z), x, y, z);
                        }
                    }
                }
                b.put(hangingLantern(), x0 + 3, 4, z1 - 1);
                b.put(standingBarrel(), x1 - 1, 1, z1 - 2, x1, 1, z1 - 2);
            }
            case BEES -> {
                for (int x = x0; x <= x1; x++) {
                    for (int z = z0; z <= z1; z++) {
                        final boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                        if (corner.test(x, z)) {
                            continue;
                        }
                        if (edge) {
                            b.set(x, 0, z, stone(x, 0, z)); // the wall stands on it where the island slopes away
                            if (scatter(x, 2, z, 6) > 0 && !(x == x1 && z == z0 + 3)) {
                                b.put(scatter(x, 1, z, 2) == 0 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL, x, 1, z);
                            }
                        } else {
                            final Block[] bloom = {Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.SHORT_GRASS, Blocks.PINK_TULIP, Blocks.ALLIUM, Blocks.SHORT_GRASS, Blocks.AIR};
                            final Block flower = bloom[scatter(x, 7, z, bloom.length)];
                            if (flower != Blocks.AIR) {
                                b.put(flower, x, 1, z);
                            }
                        }
                    }
                }
                final BlockState hive = Blocks.BEEHIVE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
                for (final int x : new int[]{x0 + 1, x0 + 3, x0 + 5}) {
                    b.put(topSlab(Blocks.SPRUCE_SLAB), x, 1, z0 + 1);
                    b.put(hive, x, 2, z0 + 1);
                    b.put(Blocks.MANGROVE_SLAB, x, 3, z0 + 1);
                }
                b.put(hive.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), x0 + 1, 1, z0 + 4);
                b.put(hive.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), x0 + 1, 2, z0 + 4);
                b.put(Blocks.MANGROVE_SLAB, x0 + 1, 3, z0 + 4);
                for (int y = 1; y <= 4; y++) { // an old apple tree
                    b.put(Blocks.OAK_LOG, x0 + 4, y, z0 + 4);
                }
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        for (int y = 4; y <= 6; y++) {
                            if (Math.abs(x) + Math.abs(z) + Math.abs(y - 5) * 2 < 4 && (x != 0 || z != 0 || y > 4)) {
                                b.put(leaves(Blocks.OAK_LEAVES), x0 + 4 + x, y, z0 + 4 + z);
                            }
                        }
                    }
                }
            }
            case RUIN -> {
                for (int x = x0; x <= x1; x++) {
                    for (int z = z0; z <= z1; z++) {
                        final boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                        if (corner.test(x, z)) {
                            continue;
                        }
                        if (edge) {
                            int high = 2 + scatter(x, 3, z, 2);
                            if (z == z0) {
                                high = 6 - Math.abs(x - x0 - 3) + 1;       // one gable still stands
                            } else if (x == x1) {
                                high = z == z0 + 1 ? 4 : z > z0 + 2 && z < z0 + 5 ? 0 : 2;
                            }
                            for (int y = 0; y <= high; y++) {
                                b.set(x, y, z, stone(x, y, z));
                            }
                        } else {
                            b.put(scatter(x, 1, z, 3) == 0 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK, x, 0, z);
                            if (scatter(x, 2, z, 3) == 0) {
                                b.put(Blocks.FERN, x, 1, z);
                            }
                        }
                    }
                }
                b.put(Blocks.AIR, x0 + 3, 4, z0, x0 + 3, 5, z0);
                b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), x0 + 1, 4, z0 + 1, x0 + 1, 4, z0 + 2);
                b.put(log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), x0 + 3, 1, z0 + 5, x0 + 4, 1, z0 + 5, x0 + 5, 1, z0 + 5);
                for (int y = 1; y <= 6; y++) {
                    b.put(Blocks.BIRCH_LOG, x0 + 2, y, z0 + 3);
                }
                for (int x = -2; x <= 2; x++) {
                    for (int z = -2; z <= 2; z++) {
                        for (int y = 5; y <= 8; y++) {
                            if (Math.hypot(x, z) < (y < 7 ? 2.6 : 1.5) && (x != 0 || z != 0 || y > 6)) {
                                b.put(leaves(Blocks.BIRCH_LEAVES), x0 + 2 + x, y, z0 + 3 + z);
                            }
                        }
                    }
                }
                b.put(standingBarrel(), x1 - 1, 1, z0 + 1, x1 - 2, 1, z0 + 1);
                b.put(waterCauldron(2), x1 - 1, 1, z1 - 1);
            }
        }
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), x1 - 1, 1, z0 + 2);
        b.data(x1 - 1, 1, z0 + 2, StructureParts.lootChest("skyseed:chests/essence_farm_scrap"));
        b.clear(x1 - 1, 2, z0 + 2);
    }

    /** Paths between the mill, the way down and the barn, and what grows wild. */
    private static void outside(MixedBuild b) {
        for (final int[] p : new int[][]{{-9, -4}, {-9, -3}, {-10, -3}, {-10, -2}, {-11, -1}, {-11, 0}, {-12, 1}, {-12, 2}, {-11, 2}, {-12, 3}, {-12, 4}, {-11, 4}, {-11, 5}, {-8, -4}, {-7, -3}, {-6, -3}, {-5, -2}}) {
            if (!b.has(p[0], 1, p[1])) {
                b.put(scatter(p[0], 1, p[1], 4) == 0 ? Blocks.GRAVEL : Blocks.DIRT_PATH, p[0], 0, p[1]);
            }
        }
        b.put(Blocks.OAK_FENCE, -13, 1, -3, -13, 1, -2, -13, 1, 0, 12, 1, 9, 12, 1, 10, 11, 1, 11, 9, 1, 12);
        b.put(Blocks.OAK_FENCE, 12, 2, 9);
        b.put(Blocks.LANTERN, 12, 3, 9);
        for (final int[] g : new int[][]{{-4, -6}, {-3, -8}, {0, -9}, {-1, 12}, {-4, 10}, {7, 12}, {12, -4}, {13, 3}, {-5, 12}, {2, 13}, {-13, -5}}) {
            if (!b.has(g[0], 1, g[1])) {
                final Block[] wild = {Blocks.SHORT_GRASS, Blocks.OXEYE_DAISY, Blocks.FERN, Blocks.POPPY};
                b.put(wild[scatter(g[0], 2, g[1], 4)], g[0], 1, g[1]);
            }
        }
        b.put(Blocks.PUMPKIN, 12, 1, 7);
        b.put(Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -4, 1, 9);
    }

    /** Air over everything that stands outside. The rooms below have theirs already. */
    private static void rooms(MixedBuild b) {
        for (int x = -13; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                if (b.has(x, 0, z) || b.has(x, 1, z)) {
                    for (int y = 1; y <= 6; y++) {
                        b.blocks.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }
}
