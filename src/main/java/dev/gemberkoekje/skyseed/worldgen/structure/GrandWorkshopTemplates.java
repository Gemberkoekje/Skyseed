package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntBinaryOperator;

/**
 * The large <b>Magitech Workshop</b>, for huge islands only: a paper mill for scrolls. An aqueduct with one spring runs down
 * two water wheels along its east side; they turn a belt press, a millstone and the planets in the tower. The door is in the
 * south. Laid out round its anchor at (0, 0) in the middle of the hall, with the floor at y = 0.
 *
 * <p>Four parts come in three looks each: the top of the tower, the wing in the west, the vault under the tower and the yard by
 * the door. The rest is the core, always the same. {@link LookWriter} cuts them apart.
 */
public final class GrandWorkshopTemplates {
    private GrandWorkshopTemplates() {}

    private static final String C = "create:", IRONS = "irons_spellbooks:";
    /** Half the width of the hall, walls included, and its back and front wall. */
    private static final int HALL = 5, BACK = -6, FRONT = 8;
    /** The floor of the library, the top of the walls and the ridge of the roof. */
    private static final int LOFT = 7, PLATE = 10, RIDGE = 16;
    /** The middle of the tower and the floor of the planetarium. */
    private static final int TX = -8, TZ = -6, SKY = 13;
    /** The floor of the cellar. */
    private static final int CELLAR = -6;
    private static final Block ROOF = Blocks.DARK_OAK_STAIRS;
    private static final BlockState TIMBER = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();

    /** On top of the tower, turned by the upper wheel: planets under a broken dome; a crystal that burst it; or a crown of rods in a tall hat. */
    private enum Tower { PLANETS, CRYSTAL, STORM }

    /** The wing beside the stairs: a glasshouse for sugar cane; a store; or what a fire left of it. */
    private enum Wing { CANE, STORE, BURNT }

    /** The vault under the tower: pedestals round a brazier; crystals that grew through the floor; or a cage, forced from inside. */
    private enum Vault { PEDESTALS, GEODE, CAGE }

    /** The yard by the door: a cart that lost a wheel; a circle somebody drew; or a heap of spare parts. */
    private enum Yard { CART, CIRCLE, SCRAP }

    /** One workshop: the parts that differ. Everything else is the same in all of them. */
    private record Look(Tower tower, Wing wing, Vault vault, Yard yard) {}

    public static void generateInto(Path base) throws IOException {
        final Map<LookWriter.Part, Map<String, Built>> looks = new HashMap<>();
        looks.put(new LookWriter.Part("tower", new BoundingBox(-12, 12, -10, -3, 23, -2), new BlockPos(-2, 12, -6), Direction.WEST),
                LookWriter.looks(Tower.values(), it -> workshop(new Look(it, Wing.CANE, Vault.PEDESTALS, Yard.CART))));
        looks.put(new LookWriter.Part("wing", new BoundingBox(-12, -1, -3, -6, 6, 6), new BlockPos(-HALL, 0, -1), Direction.WEST),
                LookWriter.looks(Wing.values(), it -> workshop(new Look(Tower.PLANETS, it, Vault.PEDESTALS, Yard.CART))));
        looks.put(new LookWriter.Part("vault", new BoundingBox(-9, CELLAR, -8, -6, -2, -4), new BlockPos(-10, CELLAR, -5), Direction.EAST),
                LookWriter.looks(Vault.values(), it -> workshop(new Look(Tower.PLANETS, Wing.CANE, it, Yard.CART))));
        looks.put(new LookWriter.Part("yard", new BoundingBox(-11, 0, FRONT, -4, 6, 13), new BlockPos(-3, 0, FRONT), Direction.WEST),
                LookWriter.looks(Yard.values(), it -> workshop(new Look(Tower.PLANETS, Wing.CANE, Vault.PEDESTALS, it))));
        LookWriter.write(base.resolve("magitech_workshop"), "grand",
                workshop(new Look(Tower.PLANETS, Wing.CANE, Vault.PEDESTALS, Yard.CART)), looks);
    }

    /** The whole workshop, laid out round its anchor. */
    private static Built workshop(Look look) {
        final MixedBuild b = new MixedBuild();
        cellar(b);
        vault(b, look.vault());
        hall(b);
        roof(b);
        aqueduct(b);
        tower(b);
        sky(b, look.tower());
        chimney(b);
        drives(b);
        ground(b);
        library(b);
        wing(b, look.wing());
        yard(b, look.yard());
        ruin(b);
        outside(b);
        rooms(b);
        signs(b);
        linkFences(b.blocks);
        b.settlePaths();
        b.turns(Direction.Axis.X, 9, 6, -4, 2.3, 0, 1); // a wheel breaks when it has no room to put itself together
        b.turns(Direction.Axis.X, 9, 2, 3, 2.3, 0, 1);
        b.turns(Direction.Axis.Y, TX, SKY, TZ, 4, 1, 9); // what goes round on the tower
        anchor(b.blocks, b.data, BlockPos.ZERO, "minecraft:polished_andesite");
        return b.built();
    }

    // ------------------------------------------------------------------------------------------------- the masonry

    private static BlockState stone(int x, int y, int z) {
        final Block[] low = {Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.STONE_BRICKS};
        final Block[] high = {Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS};
        final Block[] options = y <= 1 ? low : high;
        return options[scatter(x, y, z, options.length)].defaultBlockState();
    }

    private static BlockState towerStone(int x, int y, int z) {
        final Block[] options = {Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.POLISHED_DEEPSLATE};
        final Block[] foot = {Blocks.STONE_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.ANDESITE, Blocks.DEEPSLATE_BRICKS};
        final Block[] all = y <= 2 ? foot : options;
        return all[scatter(x, y, z, all.length)].defaultBlockState();
    }

    private static BlockState log(Direction.Axis axis) {
        return TIMBER.setValue(BlockStateProperties.AXIS, axis);
    }

    private static BlockState bud(Block amethyst, Direction to) {
        return amethyst.defaultBlockState().setValue(BlockStateProperties.FACING, to);
    }

    private static BlockState water(int level) {
        return Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
    }

    private static BlockState leaves(Block leaves) {
        return leaves.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    private static double off(int x, int z) {
        return Math.hypot(x - TX, z - TZ);
    }

    // ---------------------------------------------------------------------------------------------------- the hall

    /** Floors, the walls (stone below, white between dark timbers above) and the two gables. */
    private static void hall(MixedBuild b) {
        final Block[] tiles = {Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.ANDESITE, Blocks.STONE};
        for (int x = -HALL; x <= HALL; x++) {
            for (int z = BACK; z <= FRONT; z++) {
                b.set(x, 0, z, tiles[scatter(x, 0, z, tiles.length)].defaultBlockState());
                if (Math.abs(x) == HALL || z == BACK || z == FRONT) {
                    for (int y = 1; y <= PLATE; y++) {
                        b.set(x, y, z, wall(x, y, z));
                    }
                    b.set(x, -1, z, stone(x, 1, z));
                }
                if (z == BACK || z == FRONT) {
                    for (int y = PLATE + 1; y < RIDGE - Math.abs(x); y++) {
                        b.set(x, y, z, x == 0 || y == PLATE + 3 ? log(x == 0 ? Direction.Axis.Y : Direction.Axis.X) : Blocks.CALCITE.defaultBlockState());
                    }
                }
            }
        }
        // The upper floor: the north half, and a walk along the west wall to the front.
        for (int x = -HALL + 1; x < HALL; x++) {
            for (int z = BACK + 1; z <= 0; z++) {
                b.put(z == 0 ? log(Direction.Axis.X) : Blocks.SPRUCE_PLANKS.defaultBlockState(), x, LOFT, z);
            }
        }
        for (final int z : new int[]{-3, 0}) { // beams under it, and the posts that carry them
            for (int x = -HALL + 1; x < HALL; x++) {
                b.put(log(Direction.Axis.X), x, LOFT, z);
            }
        }
        for (int y = 1; y < LOFT; y++) {
            b.put(log(Direction.Axis.Y), -2, y, 0, 2, y, 0);
        }
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), -1, LOFT - 1, 0, 3, LOFT - 1, 0);
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), 1, LOFT - 1, 0, -3, LOFT - 1, 0);
        // The door, with an arch.
        b.clearBox(-1, 1, 1, 3, FRONT, FRONT);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), -1, 3, FRONT);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), 1, 3, FRONT);
        b.put(Blocks.CHISELED_STONE_BRICKS, 0, 4, FRONT);
        // The round window over it, and the wheel in its middle.
        for (int x = -2; x <= 2; x++) {
            for (int y = 9; y <= 13; y++) {
                final double d = Math.hypot(x, y - 11);
                if (d < 2.4) {
                    b.put(d < 1.1 ? Blocks.MAGENTA_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS, x, y, FRONT);
                }
            }
        }
        b.mod(C + "shaft[axis=z]", 0, 11, FRONT);
        b.mod(C + "large_cogwheel[axis=z]", 0, 11, FRONT + 1);
        for (final int[] w : new int[][]{{HALL, 0}, {HALL, 7}, {-HALL, 7}, {-HALL, -2}}) {
            b.put(Blocks.PURPLE_STAINED_GLASS_PANE, w[0], 2, w[1], w[0], 3, w[1]);
        }
        b.put(Blocks.PURPLE_STAINED_GLASS_PANE, -3, 2, FRONT, -3, 3, FRONT, 3, 2, FRONT, 3, 3, FRONT);
        for (final int x : new int[]{-HALL, HALL}) {
            for (final int z : new int[]{-4, 0, 3, 4, 6, 7}) {
                b.put(Blocks.PURPLE_STAINED_GLASS_PANE, x, 8, z, x, 9, z);
            }
        }
        b.put(Blocks.PURPLE_STAINED_GLASS_PANE, -3, 8, BACK, -3, 9, BACK, -2, 8, BACK, -2, 9, BACK);
        // The stairs along the west wall.
        for (int k = 1; k <= LOFT; k++) {
            for (int x = -4; x <= -3; x++) {
                b.put(stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), x, k, LOFT - k);
                if (k > 1) {
                    b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), x, k - 1, LOFT - k);
                }
            }
        }
    }

    private static BlockState wall(int x, int y, int z) {
        final boolean side = Math.abs(x) == HALL;
        final boolean post = side ? z == BACK || z == -2 || z == 2 || z == 5 || z == FRONT : Math.abs(x) == 2;
        if (y <= 3) {
            return side && (z == BACK || z == FRONT) ? Blocks.POLISHED_ANDESITE.defaultBlockState() : stone(x, y, z);
        }
        if (y == 4 || y == LOFT || y == PLATE) {
            return log(side ? Direction.Axis.Z : Direction.Axis.X);
        }
        return post ? log(Direction.Axis.Y) : Blocks.CALCITE.defaultBlockState();
    }

    /** The steep roof with its ridge along z, a dormer over the wheels, and the beams under it. */
    private static void roof(MixedBuild b) {
        for (int z = BACK - 1; z <= FRONT + 1; z++) {
            for (int i = 0; i <= HALL + 1; i++) {
                final int x = HALL + 1 - i;
                final int y = PLATE + i;
                if (x == 0) {
                    b.put(Blocks.DARK_OAK_PLANKS, 0, y, z);
                    b.put(Blocks.DARK_OAK_SLAB, 0, y + 1, z);
                    continue;
                }
                final Block cover = scatter(x, y, z, 11) == 0 ? Blocks.SPRUCE_STAIRS : ROOF;
                b.put(stair(cover, Direction.WEST, Half.BOTTOM), x, y, z);
                b.put(stair(cover, Direction.EAST, Half.BOTTOM), -x, y, z);
                if (z < BACK || z > FRONT) { // the eaves
                    b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), x - 1, y, z);
                    b.put(stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), -x + 1, y, z);
                }
            }
        }
        for (final int z : new int[]{BACK - 1, FRONT + 1}) {
            b.put(Blocks.DARK_OAK_PLANKS, 0, RIDGE, z);
            b.put(Blocks.DARK_OAK_FENCE, 0, RIDGE + 1, z);
            b.put(Blocks.DARK_OAK_FENCE, 0, RIDGE + 2, z);
        }
        for (final int z : new int[]{-2, 2, 5}) { // the trusses
            for (int x = -HALL + 1; x < HALL; x++) {
                b.put(log(Direction.Axis.X), x, PLATE + 1, z);
            }
            for (int y = PLATE + 2; y < RIDGE; y++) {
                b.put(log(Direction.Axis.Y), 0, y, z);
            }
        }
        // The dormer on the east side.
        for (int z = -1; z <= 1; z++) {
            for (int x = 3; x <= HALL; x++) {
                b.clear(x, RIDGE - x, z);
            }
        }
        for (int x = 2; x <= HALL; x++) {
            b.put(Blocks.DARK_OAK_PLANKS, x, 14, 0);
            b.put(stair(ROOF, Direction.SOUTH, Half.BOTTOM), x, 13, -1);
            b.put(stair(ROOF, Direction.NORTH, Half.BOTTOM), x, 13, 1);
            b.put(Blocks.DARK_OAK_SLAB, x, 15, 0);
        }
        b.put(Blocks.CALCITE, HALL, 11, -1, HALL, 12, -1, HALL, 11, 1, HALL, 12, 1, 4, 12, -1, 4, 12, 1);
        b.put(Blocks.PURPLE_STAINED_GLASS_PANE, HALL, 11, 0, HALL, 12, 0);
        b.put(Blocks.CALCITE, HALL, 13, 0);
    }

    // ---------------------------------------------------------------------------------------- the water and the wheels

    /** One spring at the north end; the water falls past one wheel, runs on, falls past the other and ends in a closed ditch. */
    private static void aqueduct(MixedBuild b) {
        for (int z = -12; z <= 8; z++) {
            final int bed = z <= -7 ? 7 : z <= 0 ? 3 : -1;      // what the water runs on
            for (int x = 8; x <= 10; x++) {
                b.set(x, bed, z, stone(x, 2, z));
                if (x != 9 || z == -12 || z == 8) {
                    b.set(x, bed + 1, z, stone(x, 3, z));
                }
            }
        }
        for (int x = 8; x <= 10; x++) { // the piers, and the walls behind the falls
            for (final int z : new int[]{-12, -11, -7, -6}) {
                for (int y = 0; y < 7; y++) {
                    b.set(x, y, z, stone(x, y, z));
                }
            }
            for (final int z : new int[]{0, 1}) {
                for (int y = -1; y < 3; y++) {
                    b.set(x, y, z, stone(x, y, z));
                }
            }
        }
        for (final int x : new int[]{8, 10}) { // arches between them, and the cheeks of the falls
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.TOP), x, 6, -10);
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP), x, 6, -8);
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.TOP), x, 2, -5);
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP), x, 2, -1);
            for (int y = 7; y <= 8; y++) {
                b.set(x, y, -6, stone(x, y, -6));
            }
            b.set(x, 3, 1, stone(x, 3, 1));
            b.set(x, 4, 1, stone(x, 4, 1));
        }
        for (int z = -11; z <= -7; z++) {
            b.put(water(z + 11), 9, 8, z);
        }
        for (int y = 8; y >= 4; y--) {
            b.put(water(8), 9, y, -6);
        }
        for (int z = -5; z <= 0; z++) {
            b.put(water(z + 6), 9, 4, z);
        }
        for (int y = 4; y >= 0; y--) {
            b.put(water(8), 9, y, 1);
        }
        for (int z = 2; z <= 7; z++) {
            b.put(water(z - 1), 9, 0, z);
        }
        b.mod(C + "large_water_wheel[axis=x,extension=false]", 9, 6, -4, 9, 2, 3);
        // A bearing block on the outer side of each wheel.
        b.put(Blocks.STONE_BRICK_WALL, 11, 0, 3, 11, 1, 3);
        b.mod(C + "shaft[axis=x]", 10, 6, -4, 10, 2, 3);
        b.put(log(Direction.Axis.Y), 11, 2, 3);
        for (int y = 0; y <= 6; y++) {
            b.put(y < 2 ? stone(11, y, -4) : log(Direction.Axis.Y), 11, y, -4);
        }
        // The head of the water: a basin in a broken niche.
        b.put(Blocks.STONE_BRICKS, 8, 9, -12, 9, 9, -12, 10, 9, -12, 8, 10, -12, 9, 10, -12);
        b.put(Blocks.CHISELED_STONE_BRICKS, 9, 11, -12);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), 8, 11, -12);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 10, 10, -12);
        b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), 8, 9, -11);
    }

    /** Worn signs at the machines somebody can use: the press by the door, and the millstone by the forge. */
    private static void signs(MixedBuild b) {
        b.sign(Blocks.SPRUCE_SIGN.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 5), 2, 1, 7, "press", 4);
        b.sign(Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 4, 2, -2, "millstone", 4);
    }

    /** What the wheels turn: the belt and its press in the hall, and overhead the long axle to the millstone and the tower. */
    private static void drives(MixedBuild b) {
        // The lower wheel. Two pairs of gears make its 4 turns a minute 16.
        b.mod(C + "shaft[axis=x]", 8, 2, 3);
        b.mod(C + "large_cogwheel[axis=x]", 7, 2, 3);
        b.mod(C + "cogwheel[axis=x]", 7, 3, 4);
        b.mod(C + "shaft[axis=x]", 6, 3, 4);
        b.mod(C + "andesite_encased_shaft[axis=x]", HALL, 3, 4);
        b.mod(C + "large_cogwheel[axis=x]", 4, 3, 4);
        b.mod(C + "cogwheel[axis=x]", 4, 4, 3, 4, 2, 5);
        b.mod(C + "mechanical_press[facing=east]", 3, 4, 3);
        b.mod(C + "belt[casing=false,facing=north,part=start,slope=horizontal,waterlogged=false]", 3, 2, 5);
        b.mod(C + "belt[casing=false,facing=north,part=middle,slope=horizontal,waterlogged=false]", 3, 2, 4, 3, 2, 3, 3, 2, 2, 3, 2, 1);
        b.mod(C + "belt[casing=false,facing=north,part=end,slope=horizontal,waterlogged=false]", 3, 2, 0);
        b.mod(C + "andesite_casing", 3, 1, 5, 3, 1, 3, 3, 1, 1, 3, 1, -1, 3, 2, -1, 3, 1, 6, 3, 2, 6);
        b.put(Blocks.SPRUCE_FENCE, 3, 1, 4, 3, 1, 2, 3, 1, 0);
        b.put(standingBarrel(), 3, 3, 6, 3, 3, -1);
        b.mod(C + "andesite_belt_funnel[facing=north,powered=false,shape=retracted,waterlogged=false]", 3, 3, 5);
        b.mod(C + "andesite_belt_funnel[facing=south,powered=false,shape=retracted,waterlogged=false]", 3, 3, 0);
        // The upper wheel: an axle right through the hall, under the floor of the library.
        b.mod(C + "shaft[axis=x]", 8, 6, -4, 7, 6, -4, 6, 6, -4);
        b.mod(C + "andesite_encased_shaft[axis=x]", HALL, 6, -4, -HALL, 6, -4, -6, 6, -4);
        for (int x = -4; x <= 4; x++) {
            b.mod(C + "shaft[axis=x]", x, 6, -4);
        }
        b.mod(C + "shaft[axis=x]", -7, 6, -4);
        b.mod(C + "gearbox[axis=z]", TX, 6, -4, 4, 6, -4);
        for (int y = LOFT; y < SKY - 1; y++) {
            b.mod(C + "shaft[axis=y]", TX, y, -4);
        }
        b.mod(C + "gearbox[axis=x]", TX, SKY - 1, -4, TX, SKY - 1, TZ);
        b.mod(C + "shaft[axis=z]", TX, SKY - 1, -5);
        // The millstone in the corner by the forge.
        b.mod(C + "shaft[axis=y]", 4, 5, -4, 4, 4, -4, 4, 3, -4);
        b.mod(C + "cogwheel[axis=y]", 4, 2, -4);
        b.mod(C + "millstone", 4, 2, -3);
        b.mod(C + "andesite_casing", 4, 1, -4, 4, 1, -3);
    }

    // ---------------------------------------------------------------------------------------------------- the tower

    private static void tower(MixedBuild b) {
        for (int x = TX - 4; x <= TX + 4; x++) {
            for (int z = TZ - 4; z <= TZ + 4; z++) {
                final double d = off(x, z);
                if (d < 3.5) {
                    b.set(x, 0, z, d < 2.6 ? (scatter(x, 3, z, 3) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState() : towerStone(x, 0, z));
                    b.set(x, -1, z, towerStone(x, -1, z));
                    for (int y = 1; y <= SKY; y++) {
                        if (d >= 2.6) {
                            b.set(x, y, z, towerStone(x, y, z));
                        } else if (y == LOFT || y == SKY) {
                            b.put(y == SKY ? Blocks.POLISHED_DEEPSLATE : Blocks.SPRUCE_PLANKS, x, y, z);
                        } else {
                            b.clear(x, y, z);
                        }
                    }
                }
                if (d >= 3.5 && d < 4.3 && x < -4) { // the planetarium is a little wider than what carries it
                    final Direction in = Math.abs(x - TX) > Math.abs(z - TZ) ? x < TX ? Direction.EAST : Direction.WEST : z < TZ ? Direction.SOUTH : Direction.NORTH;
                    b.put(stair(Blocks.DEEPSLATE_BRICK_STAIRS, in, Half.TOP), x, SKY - 1, z);
                    b.put(Blocks.DEEPSLATE_BRICK_SLAB, x, SKY, z);
                }
            }
        }
        ladder(b, 1, SKY);
        b.clearBox(-5, -5, 1, 2, -5, -5);     // to the hall, below and above
        b.clearBox(-5, -5, LOFT + 1, LOFT + 2, -5, -5);
        for (final int y : new int[]{3, 9, 10}) { // slits
            b.put(Blocks.PURPLE_STAINED_GLASS_PANE, TX, y, TZ - 3);
            if (y > 3) {
                b.put(Blocks.PURPLE_STAINED_GLASS_PANE, TX - 2, y, TZ + 2, TX - 2, y, TZ - 2);
            }
        }
        for (int x = TX - 3; x <= TX + 3; x++) { // a band of lighter stone at every floor
            for (int z = TZ - 3; z <= TZ + 3; z++) {
                if (off(x, z) >= 2.6 && off(x, z) < 3.5) {
                    b.put(Blocks.POLISHED_ANDESITE, x, LOFT, z);
                }
            }
        }
    }

    /** The ladder up the west side of the tower. */
    private static void ladder(MixedBuild b, int from, int to) {
        for (int y = from; y <= to; y++) {
            b.put(Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), TX - 2, y, TZ);
        }
    }

    /** The top of the tower: planets that turn under a broken dome; a crystal that burst it; or a tall hat that still holds. */
    private static void sky(MixedBuild b, Tower look) {
        b.mod(C + "mechanical_bearing[facing=up]", TX, SKY, TZ);
        switch (look) {
            case PLANETS -> planets(b);
            case CRYSTAL -> crystal(b);
            case STORM -> storm(b);
        }
    }

    /** The wall round the top floor: piers with windows of purple glass, as far as they still stand. */
    private static void lantern(MixedBuild b, IntBinaryOperator height, BlockState window) {
        for (int x = TX - 3; x <= TX + 3; x++) {
            for (int z = TZ - 3; z <= TZ + 3; z++) {
                final double d = off(x, z);
                if (d >= 2.6 && d < 3.5) {
                    final boolean pier = Math.abs(x - TX) == 2 && Math.abs(z - TZ) == 2;
                    for (int y = SKY + 1; y <= SKY + height.applyAsInt(x, z); y++) {
                        b.set(x, y, z, pier || y == SKY + 4 || y == SKY + 1 ? towerStone(x, y, z) : window);
                    }
                }
            }
        }
    }

    private static boolean fallen(int x, int z) { // the south-east side has come down
        final int dx = x - TX;
        final int dz = z - TZ;
        return dx + dz > 2 || dx > 1 && dz > -2;
    }

    private static void planets(MixedBuild b) {
        lantern(b, (x, z) -> !fallen(x, z) ? 4 : Math.abs(x - TX) == 2 && Math.abs(z - TZ) == 2 ? 3 : 1, Blocks.PURPLE_STAINED_GLASS.defaultBlockState());
        final double[] dome = {3.9, 3.5, 2.9, 2.1, 1.1};
        for (int x = TX - 4; x < -4; x++) {
            for (int z = TZ - 4; z <= TZ + 4; z++) {
                for (int i = 1; i < dome.length; i++) {
                    final double inner = i + 1 < dome.length ? dome[i + 1] - .7 : -1;
                    if (off(x, z) < dome[i] && off(x, z) > inner && !fallen(x, z)) {
                        final Block[] copper = {Blocks.EXPOSED_CUT_COPPER, Blocks.WEATHERED_CUT_COPPER, Blocks.OXIDIZED_CUT_COPPER};
                        b.put(copper[scatter(x, i, z, 3)], x, SKY + 4 + i, z);
                    }
                }
            }
        }
        b.put(Blocks.LIGHTNING_ROD, TX, SKY + 9, TZ);
        b.put(Blocks.CHISELED_DEEPSLATE, TX, SKY + 1, TZ);
        final BlockState rod = chain();
        b.put(Blocks.IRON_BARS, TX, SKY + 2, TZ, TX, SKY + 3, TZ);
        b.put(Blocks.GLOWSTONE, TX, SKY + 4, TZ);
        b.put(rod.setValue(BlockStateProperties.AXIS, Direction.Axis.X), TX + 1, SKY + 4, TZ, TX - 1, SKY + 4, TZ);
        b.put(rod.setValue(BlockStateProperties.AXIS, Direction.Axis.Z), TX, SKY + 4, TZ + 1, TX, SKY + 4, TZ - 1);
        b.put(Blocks.AMETHYST_BLOCK, TX + 2, SKY + 4, TZ);
        b.put(Blocks.BLUE_CONCRETE, TX - 2, SKY + 4, TZ);
        b.put(Blocks.WAXED_OXIDIZED_COPPER, TX, SKY + 4, TZ + 2);
        b.put(Blocks.ORANGE_TERRACOTTA, TX, SKY + 4, TZ - 2);
        b.glue(TX - 2, TX + 2, SKY + 1, SKY + 4, TZ - 2, TZ + 2);
    }

    /** A crystal taller than the dome that was here, turning slowly on its bearing among what is left of the wall. */
    private static void crystal(MixedBuild b) {
        lantern(b, (x, z) -> Math.abs(x - TX) == 2 && Math.abs(z - TZ) == 2 ? 2 + scatter(x, 1, z, 4) : fallen(x, z) ? 1 : 1 + scatter(x, 2, z, 2), Blocks.PURPLE_STAINED_GLASS.defaultBlockState());
        b.put(Blocks.CHISELED_DEEPSLATE, TX, SKY + 1, TZ);
        for (int y = 2; y <= 8; y++) {
            b.put(y == 4 || y == 7 ? Blocks.BUDDING_AMETHYST : Blocks.AMETHYST_BLOCK, TX, SKY + y, TZ);
        }
        for (int y = 3; y <= 8; y++) {
            for (final Direction to : Direction.Plane.HORIZONTAL) {
                final boolean in = y <= 6 - to.get2DDataValue() % 3;
                final int x = TX + to.getStepX();
                final int z = TZ + to.getStepZ();
                if (in) {
                    b.put(scatter(x, y, z, 3) == 0 ? Blocks.SMOOTH_BASALT : Blocks.AMETHYST_BLOCK, x, SKY + y, z);
                } else if (y == 7 - to.get2DDataValue() % 3) {
                    b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.UP), x, SKY + y, z);
                } else if (!b.has(x, SKY + y, z)) {
                    b.put(bud(scatter(x, y, z, 2) == 0 ? Blocks.AMETHYST_CLUSTER : Blocks.LARGE_AMETHYST_BUD, to), x, SKY + y, z);
                }
            }
        }
        b.put(Blocks.AMETHYST_BLOCK, TX, SKY + 4, TZ);
        b.put(Blocks.AMETHYST_BLOCK, TX, SKY + 7, TZ);
        b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.UP), TX, SKY + 9, TZ);
        b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.EAST), TX + 2, SKY + 5, TZ);
        b.put(bud(Blocks.LARGE_AMETHYST_BUD, Direction.WEST), TX - 2, SKY + 5, TZ);
        b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.SOUTH), TX, SKY + 4, TZ + 2);
        b.put(bud(Blocks.MEDIUM_AMETHYST_BUD, Direction.NORTH), TX, SKY + 4, TZ - 2);
        b.glue(TX - 2, TX + 2, SKY + 1, SKY + 9, TZ - 2, TZ + 2);
    }

    /** A witch's hat of slate, bent at the tip, with a crown of rods under it that turns and waits for a storm. */
    private static void storm(MixedBuild b) {
        lantern(b, (x, z) -> 4, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
        b.clear(TX + 1, SKY + 2, TZ + 3, TX + 1, SKY + 3, TZ + 3, TX, SKY + 3, TZ + 3);
        final double[] hat = {4.3, 3.6, 2.6, 2.3, 1.5, 1.1};
        for (int i = 0; i < hat.length; i++) {
            for (int x = TX - 4; x < -4 + (i > 0 ? 1 : 0); x++) {
                for (int z = TZ - 4; z <= TZ + 4; z++) {
                    final int ax = Math.abs(x - TX);
                    final int az = Math.abs(z - TZ);
                    final double d = off(x, z);
                    if (d < hat[i] && (d >= hat[i] - 1.35 || i > 3) && !(i == 1 && x == TX + 1 && z > TZ + 1)) {
                        final Direction in = ax > az ? x < TX ? Direction.EAST : Direction.WEST : z < TZ ? Direction.SOUTH : Direction.NORTH;
                        final Block tile = scatter(x, i, z, 9) == 0 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS;
                        final boolean covered = d < .5 || i + 1 < hat.length && d < hat[i + 1]; // the next ring lies on it
                        b.put(covered ? Blocks.DEEPSLATE_TILES.defaultBlockState() : stair(tile, in, Half.BOTTOM), x, SKY + 4 + i, z);
                    }
                }
            }
        }
        b.put(Blocks.DEEPSLATE_TILE_WALL, TX, SKY + 10, TZ);
        b.put(Blocks.CHISELED_DEEPSLATE, TX, SKY + 1, TZ);
        b.put(Blocks.WAXED_EXPOSED_COPPER, TX, SKY + 2, TZ, TX, SKY + 3, TZ);
        b.put(Blocks.WAXED_CUT_COPPER, TX, SKY + 4, TZ);
        for (final Direction to : Direction.Plane.HORIZONTAL) {
            final int x = TX + to.getStepX();
            final int z = TZ + to.getStepZ();
            b.put(Blocks.WAXED_CUT_COPPER, x, SKY + 4, z);
            b.put(Blocks.LIGHTNING_ROD, x, SKY + 5, z);
        }
        b.glue(TX - 1, TX + 1, SKY + 1, SKY + 5, TZ - 1, TZ + 1);
    }

    /** The forge chimney behind the north wall, with crystals growing out of it, and smoke. */
    private static void chimney(MixedBuild b) {
        final Block[] brick = {Blocks.BRICKS, Blocks.BRICKS, Blocks.BRICKS, Blocks.GRANITE};
        for (int y = 0; y <= 20; y++) {
            final int half = y <= 4 ? 2 : 1;
            for (int x = 2 - half; x <= 2 + half; x++) {
                for (int z = -9; z <= -7; z++) {
                    final boolean core = x == 2 && z == -8;
                    final boolean gone = y > 17 && scatter(x, y, z, 5) < y - 17 || y >= 19 && x > 2;
                    if (!core && !gone) {
                        b.set(x, y, z, brick[scatter(x, y, z, brick.length)].defaultBlockState());
                    }
                }
            }
        }
        for (int z = -9; z <= -7; z++) { // the shoulders, and a band
            b.put(stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.BOTTOM), 0, 5, z);
            b.put(stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 4, 5, z);
            b.put(stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.TOP), 0, 16, z);
            b.put(stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.TOP), 4, 16, z);
        }
        for (int x = 1; x <= 3; x++) {
            b.put(stair(Blocks.BRICK_STAIRS, Direction.SOUTH, Half.TOP), x, 16, -10);
        }
        b.put(Blocks.BRICKS, 2, 15, -8);
        b.put(Blocks.CAMPFIRE, 2, 16, -8);
        b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.NORTH), 2, 11, -10);
        b.put(bud(Blocks.LARGE_AMETHYST_BUD, Direction.EAST), 4, 13, -8);
        b.put(bud(Blocks.MEDIUM_AMETHYST_BUD, Direction.WEST), 0, 10, -9, 0, 18, -7);
        // The hearth inside.
        b.fill(1, 3, 1, 3, BACK, BACK, Blocks.BRICKS);
        b.put(Blocks.BRICKS, 1, 1, -5, 1, 2, -5, 3, 1, -5, 3, 2, -5, 1, 3, -5, 2, 3, -5, 3, 3, -5);
        b.clear(2, 1, BACK, 2, 2, BACK, 2, 1, -5, 2, 2, -5);
        b.put(Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 2, 1, BACK);
    }

    // --------------------------------------------------------------------------------------------- under the floor

    /** The paper cellar under the hall: a low vault on two rows of pillars, and the rubble under the hole in the floor. */
    private static void cellar(MixedBuild b) {
        for (int x = -HALL; x <= HALL; x++) {
            for (int z = BACK; z <= 6; z++) {
                b.set(x, CELLAR, z, (scatter(x, 7, z, 4) == 0 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS).defaultBlockState());
                for (int y = CELLAR + 1; y < 0; y++) {
                    if (Math.abs(x) == HALL || z == BACK || z == 6) {
                        b.set(x, y, z, stone(x, 2, z + y));
                    } else {
                        b.put(Blocks.AIR, x, y, z);
                    }
                }
            }
        }
        for (final int x : new int[]{-2, 2}) {
            for (final int z : new int[]{-3, 0, 3}) {
                if (x == -2 && z == 3) {
                    continue; // where the floor came down
                }
                for (int y = CELLAR + 1; y < 0; y++) {
                    b.put(y == CELLAR + 1 || y == -1 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS, x, y, z);
                }
                b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), x + 1, -1, z);
                b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), x - 1, -1, z);
            }
        }
        // Reams of paper, ink and rags.
        b.put(Blocks.WHITE_WOOL, 4, -5, -5, 4, -5, -4, 3, -5, -5, 4, -4, -5);
        b.put(Blocks.WHITE_CARPET, 4, -4, -4, 3, -4, -5, 4, -3, -5);
        b.put(standingBarrel(), 4, -5, 3, 4, -5, 4, 4, -4, 4, 3, -5, 5);
        b.put(Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST), 4, -5, -1, 4, -5, 0, 4, -4, 0);
        b.put(waterCauldron(2), 4, -5, 1);
        b.put(Blocks.COBWEB, -4, -1, -4, 4, -1, 5, -4, -2, 5, 3, -1, 1);
        b.put(Blocks.PODZOL, -4, CELLAR, 4, -3, CELLAR, 5);
        b.put(Blocks.BROWN_MUSHROOM, -4, -5, 4, -3, -5, 5);
        b.put(hangingLantern(), 0, -1, -3);
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 1, -5, 5);
        b.data(1, -5, 5, lootChest("skyseed:chests/magitech_scrap"));
        // The hole, and what fell through it; you can climb out over it.
        heap(b, -3, 2, 1);
        heap(b, -2, 2, 2);
        heap(b, -1, 2, 3);
        heap(b, -1, 3, 4);
        heap(b, -1, 4, 5);
        heap(b, -2, 3, 3);
        heap(b, 0, 3, 3);
        heap(b, 0, 4, 2);
        heap(b, -2, 4, 2);
        heap(b, 1, 3, 1);
        heap(b, -3, 4, 1);
        b.put(log(Direction.Axis.Z), 0, -2, 3, 0, -2, 2, 0, -2, 4);
        b.put(Blocks.DARK_OAK_SLAB, 1, -4, 3, -3, -4, 4);
    }

    private static void heap(MixedBuild b, int x, int z, int high) {
        for (int y = CELLAR + 1; y <= CELLAR + high; y++) {
            b.set(x, y, z, stone(x, y & 3, z));
        }
    }

    /** The round vault under the tower: a ring of pedestals; crystals that grew right through it; or a cage, forced from inside. */
    private static void vault(MixedBuild b, Vault look) {
        for (int x = TX - 3; x <= TX + 3; x++) {
            for (int z = TZ - 3; z <= TZ + 3; z++) {
                final double d = off(x, z);
                if (d < 3.5) {
                    for (int y = CELLAR; y < 0; y++) {
                        final boolean solid = d >= 2.6 || y == CELLAR || y == -1;
                        b.set(x, y, z, !solid ? Blocks.AIR.defaultBlockState() : towerStone(x, 5, z + y));
                    }
                }
            }
        }
        b.fill(-5, -5, CELLAR + 1, CELLAR + 2, -5, -5, Blocks.AIR);
        ladder(b, CELLAR + 1, 0);
        final int f = CELLAR + 1;
        switch (look) {
            case PEDESTALS -> {
                b.put(Blocks.CHISELED_DEEPSLATE, TX, CELLAR, TZ);
                b.put(Blocks.PURPLE_GLAZED_TERRACOTTA, TX + 1, CELLAR, TZ, TX - 1, CELLAR, TZ, TX, CELLAR, TZ + 1, TX, CELLAR, TZ - 1);
                b.mod(IRONS + "pedestal", TX + 1, f, TZ + 1, TX - 1, f, TZ + 1, TX + 1, f, TZ - 1, TX - 1, f, TZ - 1);
                b.mod(IRONS + "brazier_soul[hanging=false,lit=true,waterlogged=false]", TX, f, TZ);
                b.put(candles(Blocks.PURPLE_CANDLE, 3), TX, f, TZ + 2, TX, f, TZ - 2);
                b.put(chain(), TX, -2, TZ);
                b.put(Blocks.AMETHYST_BLOCK, TX, -3, TZ);
            }
            case GEODE -> {
                for (int x = TX - 2; x <= TX + 2; x++) {
                    for (int z = TZ - 2; z <= TZ + 2; z++) {
                        if (off(x, z) < 2.6 && x > TX - 2 && scatter(x, 3, z, 3) > 0) {
                            b.put(scatter(x, 4, z, 2) == 0 ? Blocks.AMETHYST_BLOCK : Blocks.CALCITE, x, CELLAR, z);
                            if (scatter(x, 5, z, 3) > 0) {
                                b.put(bud(scatter(x, 6, z, 2) == 0 ? Blocks.AMETHYST_CLUSTER : Blocks.MEDIUM_AMETHYST_BUD, Direction.UP), x, f, z);
                            }
                        }
                    }
                }
                b.put(Blocks.AMETHYST_BLOCK, TX, f, TZ, TX, f + 1, TZ, TX + 1, f, TZ, TX, f, TZ - 1);
                b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.UP), TX, f + 2, TZ, TX + 1, f + 1, TZ, TX, f + 1, TZ - 1);
                b.put(Blocks.AIR, TX + 2, f, TZ + 1, TX + 1, f, TZ + 1);
            }
            case CAGE -> {
                for (int y = f; y <= f + 2; y++) {
                    b.put(Blocks.IRON_BARS, TX, y, TZ - 1, TX + 1, y, TZ - 1, TX - 1, y, TZ - 1, TX - 1, y, TZ, TX - 1, y, TZ + 1, TX, y, TZ + 1);
                }
                b.put(Blocks.AIR, TX, f, TZ + 1, TX, f + 1, TZ + 1);
                b.put(Blocks.IRON_BARS, TX + 1, f + 2, TZ);
                b.put(Blocks.BONE_BLOCK, TX, f, TZ);
                b.put(skull(Blocks.SKELETON_SKULL, Direction.SOUTH), TX, f + 1, TZ);
                b.put(chain(), TX, -2, TZ);
                b.put(Blocks.COBWEB, TX + 1, f, TZ + 2, TX - 1, f + 2, TZ - 2);
            }
        }
    }

    // --------------------------------------------------------------------------------------------- inside the hall

    /** The ground floor: chests under the stairs, vats, the forge and the way in. */
    private static void ground(MixedBuild b) {
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), -4, 1, 2);
        b.data(-4, 1, 2, lootChest("skyseed:chests/magitech_scrap"));
        b.put(standingBarrel(), -4, 1, 3, -4, 2, 3, -4, 1, 1);
        b.put(Blocks.COBWEB, -4, 3, 3, -4, 5, -2, 4, 6, 7);
        b.put(waterCauldron(3), 0, 1, -5);
        b.put(waterCauldron(1), -1, 1, -5);
        b.put(Blocks.SMITHING_TABLE, 4, 1, -5);
        b.put(Blocks.ANVIL.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), 1, 1, -3);
        b.put(topSlab(Blocks.SPRUCE_SLAB), -4, 1, -2);
        b.put(Blocks.HAY_BLOCK, 4, 1, 7, 4, 2, 7, 4, 1, 6);
        b.put(Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, LOFT - 1, 0);
        b.mod(IRONS + "brazier[hanging=false,lit=true,waterlogged=false]", -1, 1, 7);
        b.mod(IRONS + "book_stack[facing=east]", -4, 2, -2);
        b.mod(C + "andesite_casing", 4, 1, 1, 4, 1, 0);
        b.mod(C + "cogwheel[axis=y]", 4, 2, 0);
        b.mod(C + "shaft[axis=y]", 4, 2, 1);
        // A door ajar, two steps and lanterns by them.
        door(b.blocks, Blocks.DARK_OAK_DOOR, new BlockPos(-1, 1, FRONT), Direction.NORTH, true);
        for (int x = -1; x <= 1; x++) {
            b.put(stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), x, 0, FRONT + 1);
        }
    }

    /** The library upstairs, round an amethyst dais: the way from paper to scrolls ends here. */
    private static void library(MixedBuild b) {
        final int f = LOFT + 1;
        for (int x = -1; x <= 4; x++) {
            for (int y = f; y <= f + 2; y++) {
                final int k = scatter(x, y, 3, 5);
                if (k == 0) {
                    b.mod(IRONS + "wisewood_bookshelf", x, y, -5);
                } else {
                    b.put(k == 1 ? Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                            : Blocks.BOOKSHELF.defaultBlockState(), x, y, -5);
                }
            }
        }
        b.put(Blocks.BOOKSHELF, 4, f, -2, 4, f, -1, 4, f + 1, -1, 4, f + 2, -2, 4, f + 1, -2);
        b.put(Blocks.POLISHED_DEEPSLATE_SLAB, 0, f, -3, 2, f, -3, 0, f, -1, 2, f, -1, 1, f, -1, 1, f, -3, 0, f, -2, 2, f, -2);
        b.put(Blocks.AMETHYST_BLOCK, 1, f, -2);
        b.put(Blocks.ENCHANTING_TABLE, 1, f + 1, -2);
        b.put(Blocks.POLISHED_DEEPSLATE, 0, f, -3, 2, f, -1);
        b.put(candles(Blocks.PURPLE_CANDLE, 2), 0, f + 1, -3, 2, f + 1, -1);
        b.mod(IRONS + "inscription_table[facing=east,type=right,waterlogged=false]", -4, f, -3);
        b.mod(IRONS + "inscription_table[facing=east,type=left,waterlogged=false]", -4, f, -2);
        b.put(Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -4, f, -1);
        b.mod(IRONS + "book_stack[facing=south]", -2, f, -4, 3, f, -4);
        b.mod(IRONS + "firefly_jar", 4, f + 3, -5);
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 4, f, -4);
        b.data(4, f, -4, lootChest("skyseed:chests/magitech_scrap"));
        b.put(Blocks.SPRUCE_FENCE, -1, f, 0, 1, f, 0, 2, f, 0, 3, f, 0); // a piece of the roof broke the first one
        b.put(Blocks.PURPLE_CARPET, -3, f, -2, -3, f, -3, -2, f, -2, -2, f, -3);
        b.put(chain(), 0, PLATE, -2);
        b.put(hangingLantern(), 0, PLATE - 1, -2);
        b.put(Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, PLATE, 5);
        b.put(Blocks.COBWEB, -4, PLATE, -5, 4, PLATE + 1, 7, -1, RIDGE - 2, -4, 1, PLATE + 2, 5);
        // In the tower: a bed below, a study above.
        b.put(Blocks.BOOKSHELF, TX + 1, f, TZ - 2, TX, f, TZ - 2, TX, f + 1, TZ - 2);
        b.put(Blocks.CARTOGRAPHY_TABLE, TX - 1, f, TZ - 2);
        b.mod(IRONS + "book_stack[facing=west]", TX + 1, f + 1, TZ - 2);
        b.put(Blocks.CRAFTING_TABLE, TX + 1, 1, TZ - 2);
        b.put(Blocks.BREWING_STAND, TX, 1, TZ - 2);
        b.put(standingBarrel(), TX - 1, 1, TZ - 2, TX - 1, 1, TZ + 2);
        b.put(Blocks.LANTERN, TX - 1, 2, TZ + 2);
        b.put(candles(Blocks.CANDLE, 3), TX, f + 2, TZ - 2);
    }

    // ----------------------------------------------------------------------------------------------- the west wing

    /** The wing beside the stairs: a glasshouse for sugar cane; a store; or what a fire left of it. */
    private static void wing(MixedBuild b, Wing look) {
        for (int x = -11; x <= -6; x++) {
            for (int z = -2; z <= 5; z++) {
                if (off(x, z) < 3.5) {
                    continue;
                }
                final boolean edge = x == -11 || z == -2 || z == 5;
                b.set(x, 0, z, edge ? stone(x, 1, z) : Blocks.PACKED_MUD.defaultBlockState());
                if (edge) {
                    b.set(x, -1, z, stone(x, 1, z));
                    b.set(x, 1, z, stone(x, 1, z));
                }
            }
        }
        b.put(Blocks.AIR, -5, 1, -1, -5, 2, -1);
        switch (look) {
            case CANE -> glasshouse(b);
            case STORE -> store(b);
            case BURNT -> burnt(b);
        }
    }

    private static boolean post(int x, int z) {
        return x == -11 && (z == -2 || z == 1 || z == 5) || x == -6 && z == 5 || x == -8 && z == 5;
    }

    private static void glasshouse(MixedBuild b) {
        for (int x = -11; x <= -6; x++) {
            for (int z = -2; z <= 5; z++) {
                if (off(x, z) < 3.5) {
                    continue;
                }
                final int top = x >= -7 ? 6 : x >= -9 ? 5 : 4;
                if (x == -11 || z == -2 || z == 5) {
                    for (int y = 2; y < top; y++) {
                        b.put(post(x, z) ? log(Direction.Axis.Y) : Blocks.GLASS_PANE.defaultBlockState(), x, y, z);
                    }
                }
                b.put(z == -2 || z == 1 || z == 5 ? Blocks.SPRUCE_PLANKS : Blocks.GLASS, x, top, z);
            }
        }
        // Cane on both sides of a trough.
        for (int z = 0; z <= 4; z++) {
            b.put(Blocks.WATER, -9, 0, z);
            b.set(-9, -1, z, stone(-9, 2, z));
            b.put(Blocks.GRASS_BLOCK, -10, 0, z, -8, 0, z);
            for (int y = 1; y <= 1 + scatter(-10, 1, z, 3); y++) {
                b.put(Blocks.SUGAR_CANE, -10, y, z);
            }
            for (int y = 1; y <= scatter(-8, 2, z, 4) && z < 4; y++) {
                b.put(Blocks.SUGAR_CANE, -8, y, z);
            }
        }
        b.set(-9, 0, -1, stone(-9, 2, 0));
        b.put(standingBarrel(), -6, 1, 4);
        b.put(waterCauldron(2), -7, 1, 4);
        b.put(Blocks.LANTERN, -6, 2, 4);
        b.clear(-9, 5, 3, -10, 4, 3, -10, 4, 4, -11, 3, 3, -8, 5, 3, -11, 2, 3); // panes that broke
        b.put(vine(Direction.EAST), -12, 3, 1, -12, 2, 1, -12, 3, -2);
    }

    /** A store under a low roof of its own: bales, crates, and a hoist that nobody lowered any more. */
    private static void store(MixedBuild b) {
        for (int x = -11; x <= -6; x++) {
            for (int z = -2; z <= 5; z++) {
                if (off(x, z) < 3.5) {
                    continue;
                }
                final int top = x == -6 ? 6 : Math.min(5, 14 + x);
                if (x == -11 || z == -2 || z == 5) {
                    for (int y = 2; y < top; y++) {
                        b.put(post(x, z) ? log(Direction.Axis.Y) : y == 2 || scatter(x, y, z, 5) > 0 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState(), x, y, z);
                    }
                }
            }
        }
        for (int z = -3; z <= 6; z++) {
            for (int k = 0; k <= 5; k++) {
                final int x = -12 + k;
                if (off(x, z) >= 3.5 && !(z > 1 && z < 4 && k > 1 && k < 4)) {
                    b.put(k % 2 == 0 ? stair(ROOF, Direction.EAST, Half.BOTTOM) : topSlab(Blocks.DARK_OAK_SLAB), x, 4 + k / 2, z);
                }
            }
        }
        b.put(Blocks.SPRUCE_TRAPDOOR, -11, 3, 3);
        b.put(Blocks.WHITE_WOOL, -10, 1, 4, -10, 1, 3, -10, 2, 4, -9, 1, 4, -10, 1, 0, -10, 1, -1);
        b.put(Blocks.WHITE_CARPET, -10, 2, 3, -9, 2, 4, -10, 2, 0);
        b.put(standingBarrel(), -6, 1, 4, -7, 1, 4, -6, 2, 4, -6, 1, 3);
        b.put(Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST), -10, 1, 1, -10, 1, 2, -10, 2, 2);
        b.put(hangingLantern(), -8, 4, 1);
        b.put(log(Direction.Axis.X), -8, 5, 1, -9, 5, 1);
        b.put(Blocks.COBWEB, -10, 3, 4, -7, 4, -1);
        b.put(Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true), -12, 1, 2, -12, 1, 3, -12, 2, 3);
    }

    /** Black posts, ash on the floor, and a corner that still smoulders. */
    private static void burnt(MixedBuild b) {
        final BlockState coal = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        for (final int[] p : new int[][]{{-11, -2, 3}, {-11, 1, 5}, {-11, 5, 2}, {-8, 5, 4}, {-6, 5, 6}, {-8, 1, 3}}) {
            for (int y = 1; y <= p[2]; y++) {
                b.put(y == p[2] ? Blocks.COAL_BLOCK.defaultBlockState() : coal, p[0], y, p[1]);
            }
        }
        b.put(coal.setValue(BlockStateProperties.AXIS, Direction.Axis.X), -10, 5, 1, -9, 5, 1, -7, 5, 5, -6, 5, 5);
        b.put(coal.setValue(BlockStateProperties.AXIS, Direction.Axis.Z), -9, 1, 2, -9, 1, 3, -9, 2, 4);
        for (int x = -10; x <= -6; x++) {
            for (int z = -1; z <= 4; z++) {
                if (off(x, z) < 3.5) {
                    continue;
                }
                final int k = scatter(x, 11, z, 7);
                b.put(k < 2 ? Blocks.GRAY_CONCRETE_POWDER : k == 2 ? Blocks.COAL_BLOCK : k == 3 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD, x, 0, z);
                if (!b.has(x, 1, z) && k == 4) {
                    b.put(Blocks.GRAY_CARPET, x, 1, z);
                }
            }
        }
        b.clear(-11, 1, 3, -9, 1, 5);
        b.put(Blocks.COBBLESTONE_SLAB, -11, 1, 3);
        b.put(Blocks.CAMPFIRE, -10, 1, 0);
        b.put(Blocks.FERN, -7, 1, 2);
        b.put(Blocks.GRASS_BLOCK, -7, 0, 2);
        b.put(standingBarrel(), -6, 1, 4);
    }

    /** The yard by the door: a cart of cane that lost a wheel; a circle somebody drew; or a heap of spare parts. */
    private static void yard(MixedBuild b, Yard look) {
        final BlockState wheel = Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.OPEN, true);
        switch (look) {
            case CART -> {
                for (int x = -9; x <= -6; x++) {
                    b.put(topSlab(Blocks.SPRUCE_SLAB), x, 1, 10, x, 1, 11);
                }
                b.put(wheel.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), -9, 1, 12, -6, 1, 12);
                b.put(wheel.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), -9, 1, 9);
                b.put(Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X), -8, 2, 10, -8, 2, 11, -7, 2, 11, -7, 2, 10, -8, 3, 11);
                b.put(Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -9, 2, 10, -9, 2, 11);
                b.put(Blocks.SPRUCE_FENCE, -5, 1, 10, -4, 1, 10);
            }
            case CIRCLE -> {
                for (int x = -10; x <= -4; x++) {
                    for (int z = 9; z <= 13; z++) {
                        final double d = Math.hypot((x + 7) * .8, z - 11);
                        if (d < 2.5) {
                            b.put(d < .5 ? Blocks.CRYING_OBSIDIAN : d < 1.6 ? Blocks.POLISHED_DEEPSLATE : scatter(x, 1, z, 3) == 0 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES, x, 0, z);
                        }
                    }
                }
                b.put(candles(Blocks.PURPLE_CANDLE, 3), -7, 1, 9, -7, 1, 13);
                b.put(candles(Blocks.PURPLE_CANDLE, 1), -9, 1, 10, -5, 1, 12);
                b.put(bud(Blocks.AMETHYST_CLUSTER, Direction.UP), -9, 1, 12, -5, 1, 10);
                b.put(skull(Blocks.SKELETON_SKULL, Direction.SOUTH), -7, 1, 11);
                b.put(Blocks.DEEPSLATE_BRICK_WALL, -10, 1, 11, -10, 2, 11, -4, 1, 11);
                b.put(Blocks.SOUL_LANTERN, -10, 3, 11);
            }
            case SCRAP -> {
                b.put(Blocks.SPRUCE_LOG, -10, 1, 10, -10, 2, 10, -10, 3, 10, -6, 1, 10, -6, 2, 10, -6, 3, 10);
                for (int x = -11; x <= -5; x++) {
                    if (x != -7) {
                        b.put(Blocks.DARK_OAK_SLAB, x, 4, 9, x, 4, 10);
                    }
                    if (x < -7) {
                        b.put(stair(ROOF, Direction.NORTH, Half.BOTTOM), x, 3, 11);
                    }
                }
                b.put(Blocks.POLISHED_ANDESITE, -9, 1, 10, -8, 1, 10, -8, 2, 10);
                b.put(Blocks.ANDESITE_SLAB, -7, 1, 10);
                b.mod(C + "large_cogwheel[axis=y]", -8, 1, 12);
                b.mod(C + "large_cogwheel[axis=z]", -5, 1, 11);
                b.mod(C + "andesite_casing", -9, 1, 9, -9, 2, 9);
                b.mod(C + "cogwheel[axis=x]", -9, 2, 10);
                b.mod(C + "shaft[axis=x]", -7, 1, 13, -6, 1, 13);
                b.mod(C + "copper_casing", -4, 1, 10);
                b.put(standingBarrel(), -7, 1, 9);
            }
        }
    }

    // --------------------------------------------------------------------------------------------------- the ruin

    /** The west slope of the roof over the stairs has come down, with a piece of the wall under it. */
    private static void ruin(MixedBuild b) {
        for (int z = 1; z <= 7; z++) {
            for (int i = 0; i <= HALL; i++) {
                final int x = i - HALL - 1;
                final int y = PLATE + i;
                final int left = new int[]{0, 1, 3, 2, 4, 3, 1, 1}[z];     // how many steps are left from the ridge
                final boolean rafter = z == 2 || z == 5;
                if (i <= HALL - left && !(rafter && i > 1)) {
                    b.clear(x, y, z);
                } else if (rafter) {
                    b.put(stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), x, y, z);
                    b.put(stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), x + 1, y, z);
                } else {
                    b.put(stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), Math.min(x + 1, -1), y, z);
                }
            }
        }
        b.clear(-HALL, 10, 3, -HALL, 10, 4, -HALL, 9, 3, -HALL, 9, 4, -HALL, 8, 3, -HALL, 8, 4, -HALL, 10, 2, -HALL, 10, 5, -HALL, 10, 6, -HALL, 9, 6, -HALL, 7, 4);
        b.put(stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), -HALL, 7, 4);
        b.put(Blocks.SPRUCE_FENCE, -HALL, 8, 6);
        // The floor went with it, over the paper cellar; and the way down in the tower.
        b.put(Blocks.AIR, -2, 0, 3, -1, 0, 3, 0, 0, 3, -2, 0, 4, -1, 0, 4, 0, 0, 4, -1, 0, 2, -2, 0, 2);
        ladder(b, -1, 0);
        // What came down lies beside the stairs, on the floor and on the wing.
        b.put(stair(ROOF, Direction.NORTH, Half.BOTTOM), -2, 1, 6);
        b.put(Blocks.DARK_OAK_SLAB, -2, 1, 5, 1, 1, 5, 1, 1, 2);
        b.put(Blocks.SPRUCE_SLAB, -2, 8, 0);
        b.put(log(Direction.Axis.X), -7, 7, 3, -6, 7, 3);
        b.put(Blocks.DARK_OAK_SLAB, -7, 7, 2, -6, 7, 4);
    }

    /** What stands and grows round it. */
    private static void outside(MixedBuild b) {
        for (int z = FRONT + 2; z <= 12; z++) {
            for (int x = -1; x <= 1; x++) {
                if (scatter(x, 9, z, 4) > 0) {
                    b.put(scatter(x, 8, z, 3) == 0 ? Blocks.GRAVEL : Blocks.DIRT_PATH, x, 0, z);
                }
            }
        }
        b.put(Blocks.COBBLESTONE_WALL, 2, 1, FRONT + 1, 2, 1, 12);
        b.put(Blocks.LANTERN, 2, 2, FRONT + 1);
        b.put(Blocks.SPRUCE_FENCE, 2, 2, 12);
        b.put(Blocks.SOUL_LANTERN, 2, 3, 12);
        b.put(leaves(Blocks.AZALEA_LEAVES), 5, 1, 9, 4, 1, 9, 5, 2, 9, -3, 1, 9);
        b.put(leaves(Blocks.FLOWERING_AZALEA_LEAVES), 6, 1, 9, 6, 1, 8, -4, 1, 9);
        b.put(Blocks.FERN, 7, 1, 10, -2, 1, 11, 6, 1, 11, -11, 1, 7);
        b.put(Blocks.SHORT_GRASS, 4, 1, 11, 7, 1, -9, 6, 1, -10, -1, 1, -9, -3, 1, -10, -11, 1, 8);
        for (final int[] v : new int[][]{{11, 6, -7}, {11, 5, -7}, {11, 7, -12}, {11, 6, -12}, {11, 5, -12}, {11, 4, -6}}) {
            b.put(vine(Direction.WEST), v[0], v[1], v[2]);
        }
        for (int y = 5; y <= 9; y++) {
            b.put(vine(Direction.SOUTH), TX, y, TZ - 4);
        }
    }

    /** Air in every room, and over everything that stands outside. */
    private static void rooms(MixedBuild b) {
        for (int x = -HALL + 1; x < HALL; x++) {
            for (int z = BACK + 1; z < FRONT; z++) {
                for (int y = 1; y <= PLATE; y++) {
                    air(b, x, y, z);
                }
            }
        }
        for (int x = -11; x <= 11; x++) {
            for (int z = -12; z <= 12; z++) {
                if (b.has(x, 0, z) || b.has(x, 1, z)) {
                    for (int y = 1; y <= 6; y++) {
                        air(b, x, y, z);
                    }
                }
            }
        }
    }

    private static void air(MixedBuild b, int x, int y, int z) {
        b.blocks.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
    }
}
