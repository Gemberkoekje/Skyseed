package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The large <b>Distillery</b>, for huge islands only: the building is the still itself. One can go the way of the steam: from the
 * firebox into the copper pot, up into its neck, over the roof of the house to the cooling tower, and down round the water to the
 * cellar with the casks. One spring at the top of the tower falls down the middle, runs out through the wall and turns a water
 * wheel, which lights two lamps. Laid out round its anchor at (0, 0) in the house, with the floor at y = 0 and the door in the
 * south.
 *
 * <p>Four parts come in three looks each: the top of the tower, the fire, the west end of the cellar and the yard. The rest is
 * the core, always the same. {@link LookWriter} cuts them apart.
 *
 * <p>The water wheel of Immersive Engineering can't be turned, so the building always stands as it is laid out here: see
 * {@code unturned} in its entry on the island.
 */
public final class GrandDistilleryTemplates {
    private GrandDistilleryTemplates() {}

    private static final String IE = "immersiveengineering:", IRONS = "irons_spellbooks:", WATERMILL = "immersiveengineering:watermill";
    /** The pot and the cooling tower lie in one line, with the house between them. */
    private static final Round POT = new Round(-8, -1), TOWER = new Round(9, -1);
    private static final int PX = POT.x(), TX = TOWER.x(), Z = POT.z();
    /** How far the copper reaches at each height, from the bottom of the pot to its shoulder, and the height it starts at. */
    private static final double[] BELLY = {5.4, 6.1, 6.4, 6.4, 6.1, 5.5, 4.6, 3.6, 2.9};
    private static final int BOTTOM = 4, SHOULDER = BOTTOM + BELLY.length - 1;
    /** The neck: its floor over the pot, and how wide it is outside and inside. */
    private static final int NECK = 15;
    private static final double NECK_OUT = 2.55, NECK_IN = 1.6;
    /**
     * The orange ground outside. The processor list {@code distillery_ground} makes terracotta of it, or sand where the island is
     * of sand, as it does with the coarse dirt between it. It is a block of its own so that the terracotta in the walls and floors stays what it is.
     */
    private static final Block GROUND = Blocks.RED_TERRACOTTA;
    /** The floor of the cellar and the floor at the top of the tower. */
    private static final int CELLAR = -6, SKY = 19;
    /** The tower: how far it reaches inside and outside its wall. */
    private static final double IN = 3.4, OUT = 4.4;
    /** How many half steps the spiral has in one turn. */
    private static final int HALF_STEPS = 14;
    /** The walls of the house, its upper floor and its eaves. */
    private static final int WEST = -1, EAST = 4, NORTH = -6, SOUTH = 3, LOFT = 5, EAVES = 9;
    /** The channel under the water wheel. */
    private static final int WHEEL_X = 6, WHEEL_Y = 3, CHANNEL = 5;
    private static final Block COPPER = Blocks.WAXED_CUT_COPPER, AGED = Blocks.WAXED_EXPOSED_CUT_COPPER, OLD = Blocks.WAXED_WEATHERED_CUT_COPPER,
            GREEN = Blocks.WAXED_OXIDIZED_CUT_COPPER, SOOT = Blocks.POLISHED_BLACKSTONE_BRICKS;

    /** On top of the tower: a copper cap with a hole in it, a garden, or what the pressure left. */
    private enum Top { CAP, GARDEN, BURST }

    /** Under the pot: embers that still glow, somebody's camp in the ashes, or soul fire. */
    private enum Fire { EMBERS, CAMP, SOULS }

    /** The west end of the cellar: more casks, mushrooms, or a cell. */
    private enum Store { CASKS, MUSHROOMS, CELL }

    /** The yard: a cart that lost a wheel, a spill that grew crystals, or cacti. */
    private enum Yard { CART, SPILL, CACTI }

    /** One distillery: the parts that differ. Everything else is the same in all of them. */
    private record Look(Top top, Fire fire, Store store, Yard yard) {}

    public static void generateInto(Path base) throws IOException {
        final Map<LookWriter.Part, Map<String, Built>> looks = new HashMap<>();
        looks.put(new LookWriter.Part("top", new BoundingBox(TX - 4, NECK, Z - 4, TX + 5, 26, Z + 5), new BlockPos(TX - 5, 16, Z + 2), Direction.EAST),
                LookWriter.looks(Top.values(), it -> distillery(new Look(it, Fire.EMBERS, Store.CASKS, Yard.CART))));
        looks.put(new LookWriter.Part("fire", new BoundingBox(PX - 3, 0, Z - 3, PX + 3, 2, Z + 3), new BlockPos(PX + 4, 0, Z), Direction.WEST),
                LookWriter.looks(Fire.values(), it -> distillery(new Look(Top.CAP, it, Store.CASKS, Yard.CART))));
        looks.put(new LookWriter.Part("store", new BoundingBox(-5, CELLAR, NORTH + 1, -2, -3, SOUTH - 1), new BlockPos(-1, CELLAR, Z), Direction.WEST),
                LookWriter.looks(Store.values(), it -> distillery(new Look(Top.CAP, Fire.EMBERS, it, Yard.CART))));
        looks.put(new LookWriter.Part("yard", new BoundingBox(-9, 0, 9, -2, 3, 13), new BlockPos(-1, 0, 10), Direction.WEST),
                LookWriter.looks(Yard.values(), it -> distillery(new Look(Top.CAP, Fire.EMBERS, Store.CASKS, it))));
        LookWriter.write(base.resolve("distillery"), "grand", distillery(new Look(Top.CAP, Fire.EMBERS, Store.CASKS, Yard.CART)), looks);
    }

    /** The whole distillery, laid out round its anchor. */
    private static Built distillery(Look look) {
        final MixedBuild b = new MixedBuild();
        cellar(b);
        firebox(b);
        pot(b);
        house(b);
        roof(b);
        front(b);
        upstairs(b);
        tower(b);
        neck(b);
        spiral(b);
        passages(b);
        spring(b);
        wheel(b);
        chimney(b);
        top(b, look.top());
        fire(b, look.fire());
        store(b, look.store());
        cellarThings(b);
        bottlingRoom(b);
        study(b);
        dregs(b);
        hole(b);
        fallenRoof(b);
        ground(b);
        yard(b, look.yard());
        lamps(b);
        signs(b);
        linkFences(b.blocks);
        b.turns(Direction.Axis.Z, WHEEL_X, WHEEL_Y, CHANNEL, 3.2, 0, 1); // with anything in there the wheel stands still
        anchor(b.blocks, b.data, BlockPos.ZERO, "minecraft:bricks");
        return b.built();
    }

    // -------------------------------------------------------------------------------------------------------- helpers

    private static BlockState any(int x, int y, int z, Block... all) {
        return all[scatter(x, y, z, all.length)].defaultBlockState();
    }

    private static BlockState brick(int x, int y, int z) {
        return any(x, y, z, Blocks.BRICKS, Blocks.BRICKS, Blocks.BRICKS, Blocks.GRANITE, Blocks.BRICKS, Blocks.TERRACOTTA);
    }

    /** Copper that aged in large patches. It is oldest at the top, where the rain falls. All of it is cut, so it can't become ingots again. */
    private static BlockState copper(int x, int y, int z) {
        final double age = y * 0.05 + 0.55 * Math.sin(x * 0.55 + y * 0.31 + 1) + 0.55 * Math.sin(z * 0.6 - y * 0.27 + 2)
                + 0.35 * Math.sin((x + z) * 0.9) + scatter(x, y, z, 5) * 0.05;
        return (age > 1.55 ? OLD : age > 0.75 ? AGED : COPPER).defaultBlockState();
    }

    private static BlockState log(Direction.Axis axis) {
        return along(Blocks.STRIPPED_DARK_OAK_LOG, axis);
    }

    private static BlockState water(int level) {
        return Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
    }

    private static BlockState falling() {
        return water(8);
    }

    private static BlockState towards(Block block, Direction to) {
        return block.defaultBlockState().setValue(BlockStateProperties.FACING, to);
    }

    private static BlockState facing(Block block, Direction to) {
        return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, to);
    }

    private static BlockState leaves(Block leaves) {
        return leaves.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    private static BlockState ladder() {
        return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST);
    }

    private static void chest(MixedBuild b, int x, int y, int z, Direction to) {
        b.put(Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, to), x, y, z);
        b.data(x, y, z, lootChest("skyseed:chests/distillery_scrap"));
    }

    /** Whether the pot or the tower is here, so that the house has to leave room for it. */
    private static boolean taken(int x, int y, int z, double room) {
        return POT.off(x, z) <= belly(y) + room || TOWER.off(x, z) <= OUT;
    }

    // ------------------------------------------------------------------------------------------------------ the still

    /** The round firebox under the pot, on dark feet, with a stoke hole in the south. */
    private static void firebox(MixedBuild b) {
        for (final BlockPos p : POT.columns(7)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (POT.off(p) > 5.95) {
                continue;
            }
            final boolean inside = POT.off(p) < 4.5;
            b.set(x, 0, z, inside ? any(x, 0, z, Blocks.BRICKS, SOOT, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS) : brick(x, 0, z));
            for (int y = 1; y < BOTTOM; y++) {
                b.set(x, y, z, POT.off(p) > 4.5 ? brick(x, y, z) : Blocks.AIR.defaultBlockState());
            }
        }
        for (int i = 0; i < 8; i++) {
            final BlockPos foot = POT.at(22.5 + 45 * i, 6.4, 0);
            if (foot.getX() < -2) { // the house stands against the others
                b.fill(foot.getX(), foot.getX(), 0, BOTTOM - 2, foot.getZ(), foot.getZ(), SOOT);
                b.put(Blocks.CHISELED_POLISHED_BLACKSTONE, foot.getX(), BOTTOM - 1, foot.getZ());
                b.put(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, foot.getX(), BOTTOM, foot.getZ());
            }
        }
        final int wall = Z + 5;
        b.clearBox(PX - 1, PX + 1, 1, 2, wall, wall + 1);
        b.fill(PX - 1, PX + 1, 3, 3, wall, wall, Blocks.POLISHED_BLACKSTONE);
        b.put(stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.WEST, Half.TOP), PX - 1, 2, wall);
        b.put(stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.EAST, Half.TOP), PX + 1, 2, wall);
        b.put(Blocks.IRON_BARS, PX - 1, 1, wall);
        b.fill(PX - 1, PX + 1, 0, 0, wall + 1, wall + 1, Blocks.POLISHED_BLACKSTONE_SLAB);
    }

    /** How far the pot reaches at a height; -1 where it isn't. */
    private static double belly(int y) {
        return y < BOTTOM || y > SHOULDER ? -1 : BELLY[y - BOTTOM];
    }

    /** The copper pot. Its shoulder is rounded off with stairs. */
    private static void pot(MixedBuild b) {
        for (int y = BOTTOM; y <= SHOULDER; y++) {
            for (final BlockPos p : POT.columns(7)) {
                final int x = p.getX();
                final int z = p.getZ();
                final double off = POT.off(p);
                if (off <= belly(y)) {
                    final boolean skin = off > belly(y) - 1;
                    if (y > BOTTOM && !skin && (y == SHOULDER || off <= belly(y + 1))) {
                        b.put(Blocks.AIR, x, y, z);
                    } else {
                        b.set(x, y, z, y == BOTTOM ? AGED.defaultBlockState() : y == 6 ? OLD.defaultBlockState()
                                : y == 10 && skin ? GREEN.defaultBlockState() : copper(x, y, z));
                    }
                }
            }
        }
        for (int y = 8; y <= SHOULDER; y++) {
            for (final BlockPos p : POT.columns(7)) {
                if (POT.off(p) <= belly(y) || POT.off(p) > belly(y - 1) || b.has(p.getX(), y, p.getZ())) {
                    continue;
                }
                Direction up = null;
                for (final Direction to : Direction.Plane.HORIZONTAL) {
                    up = POT.off(p.relative(to)) <= belly(y) ? to : up;
                }
                if (up != null) {
                    b.put(stair(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, up, Half.BOTTOM), p.getX(), y, p.getZ());
                }
            }
        }
    }

    /** The height of the middle of the neck: level over the pot, then gently down to the tower. */
    private static double neckHeight(int x) {
        return x <= -5 ? 17.4 : 17.4 - (x + 5) * 0.13;
    }

    /** Whether a cell is within {@code r} of the middle of the neck: straight up, round the bend, or along. */
    private static boolean inNeck(int x, int y, int z, double r) {
        final double off = POT.off(x, z);
        return off <= r && y >= SHOULDER && y <= 17 || Math.hypot(off, y - 17) <= r + 0.35
                || x >= PX && x <= 6 && Math.hypot(z - Z, y - neckHeight(x)) <= r;
    }

    /** The neck of the still, a tunnel one can walk through. It leans on the roof of the house. */
    private static void neck(MixedBuild b) {
        for (final BlockPos p : BlockPos.betweenClosed(PX - 4, SHOULDER, Z - 4, 6, 21, Z + 4)) {
            final int x = p.getX();
            final int y = p.getY();
            final int z = p.getZ();
            if (!inNeck(x, y, z, NECK_OUT) || x > 3 && TOWER.off(x, z) <= IN) {
                continue;
            }
            if (inNeck(x, y, z, NECK_IN)) {
                b.put(Blocks.AIR, x, y, z);
            } else {
                b.set(x, y, z, x == -4 || x == 1 || y == 14 && x < -5 ? OLD.defaultBlockState() : copper(x, y, z));
            }
        }
        b.fill(PX, PX + 1, NECK, NECK, Z - 1, Z + 1, Blocks.WAXED_COPPER_GRATE);
        b.put(COPPER, PX - 1, NECK, Z - 1, PX - 1, NECK, Z + 1);
        for (int y = BOTTOM + 1; y <= NECK; y++) { // a pipe with a ladder on it
            b.set(PX - 2, y, Z, y < SHOULDER ? AGED.defaultBlockState() : copper(PX - 2, y, Z));
            b.put(ladder(), PX - 1, y, Z);
        }
        for (int x = -4; x <= 6; x++) {
            final double floor = neckHeight(x) - 1.9;
            final int y = (int) Math.floor(floor);
            for (int z = Z - 1; z <= Z + 1; z++) {
                if (x > 3 && TOWER.off(x, z) <= IN) {
                    continue;
                }
                b.set(x, y, z, copper(x, y, z));
                if (floor - y >= 0.5) {
                    b.put(Blocks.WAXED_CUT_COPPER_SLAB, x, y + 1, z);
                    if (z != Z) {
                        b.set(x, y + 1, 2 * z - Z, copper(x, y + 1, z));
                    }
                }
            }
        }
        b.put(Blocks.ORANGE_STAINED_GLASS, -2, 17, Z + 2, -1, 17, Z + 2, 2, 17, Z + 2, 3, 17, Z + 2, -2, 17, Z - 2, -1, 17, Z - 2);
        b.put(Blocks.BRICKS, 1, 12, Z, 1, 13, Z);
        b.put(stair(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, Direction.SOUTH, Half.TOP), 1, 14, Z);
    }

    // ------------------------------------------------------------------------------------- the house under the neck

    private static void house(MixedBuild b) {
        for (int x = WEST; x <= EAST; x++) {
            for (int z = NORTH; z <= SOUTH; z++) {
                b.set(x, 0, z, any(x, 0, z, Blocks.BRICKS, Blocks.TERRACOTTA, Blocks.BRICKS, Blocks.GRANITE));
                final boolean gable = z == NORTH || z == SOUTH;
                final boolean side = x == WEST || x == EAST;
                for (int y = 1; y <= EAVES; y++) {
                    if (taken(x, y, z, 0)) {
                        continue;
                    }
                    if (!gable && !side) {
                        b.put(y == LOFT ? Blocks.DARK_OAK_PLANKS : Blocks.AIR, x, y, z);
                    } else if (y == LOFT || y == EAVES) {
                        b.put(log(gable ? Direction.Axis.X : Direction.Axis.Z), x, y, z);
                    } else if (side && (gable || z == -2)) {
                        b.put(log(Direction.Axis.Y), x, y, z);
                    } else {
                        b.set(x, y, z, y < LOFT ? brick(x, y, z)
                                : any(x, y, z, Blocks.WHITE_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.WHITE_TERRACOTTA));
                    }
                }
            }
        }
    }

    /** A steep roof with its ridge from north to south, of dark oak patched with copper. */
    private static void roof(MixedBuild b) {
        for (int z = NORTH - 1; z <= SOUTH + 1; z++) {
            for (int i = 0; i <= 3; i++) {
                final int y = EAVES + i;
                for (final Direction up : new Direction[]{Direction.EAST, Direction.WEST}) {
                    final int x = up == Direction.EAST ? WEST - 1 + i : EAST + 1 - i;
                    if (taken(x, y, z, 0.4)) {
                        continue;
                    }
                    final Block tiles = scatter(x, y, z, 6) == 0 ? Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS : Blocks.DARK_OAK_STAIRS;
                    b.put(stair(tiles, up, Half.BOTTOM), x, y, z);
                }
            }
        }
        for (int z = NORTH + 1; z < SOUTH; z++) {
            for (int x = 0; x <= 3; x++) {
                for (int y = EAVES; y <= EAVES + 2; y++) {
                    if (!b.has(x, y, z)) {
                        b.put(Blocks.AIR, x, y, z);
                    }
                }
            }
        }
        for (final int z : new int[]{NORTH, SOUTH}) {
            b.fill(0, 3, EAVES + 1, EAVES + 1, z, z, Blocks.WHITE_TERRACOTTA);
            b.fill(1, 2, EAVES + 2, EAVES + 2, z, z, Blocks.WHITE_TERRACOTTA);
        }
    }

    /** The front: a wide door under a hoist with a barrel, and windows of amber glass. */
    private static void front(MixedBuild b) {
        b.clearBox(1, 2, 1, 3, SOUTH, SOUTH);
        b.put(stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.TOP), 1, 3, SOUTH);
        b.put(stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.TOP), 2, 3, SOUTH);
        for (int y = 7; y <= 8; y++) {
            b.put(Blocks.ORANGE_STAINED_GLASS_PANE, 1, y, SOUTH, 2, y, SOUTH, 0, y, NORTH, 3, y, NORTH);
        }
        b.put(Blocks.ORANGE_STAINED_GLASS_PANE, 1, 10, SOUTH, 2, 10, SOUTH, 1, 2, NORTH, 2, 2, NORTH, 1, 3, NORTH, 2, 3, NORTH);
        b.put(log(Direction.Axis.Z), 1, 11, SOUTH + 1, 1, 11, SOUTH + 2);
        b.fill(1, 1, 8, 10, SOUTH + 2, SOUTH + 2, chain());
        b.put(standingBarrel(), 1, 7, SOUTH + 2);
    }

    /** The stairs along the east wall. The way to the tower goes under them. */
    private static void upstairs(MixedBuild b) {
        for (int i = 1; i <= LOFT; i++) {
            b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), 3, i, 3 - i);
            if (i > 1) {
                b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.TOP), 3, i - 1, 3 - i);
            }
        }
        b.fill(3, 3, LOFT, LOFT, -1, 1, Blocks.AIR);
        b.fill(2, 2, LOFT + 1, LOFT + 1, -1, 1, Blocks.DARK_OAK_FENCE);
        for (final int z : new int[]{-4, -2, 1}) { // beams under the floor
            for (int x = 0; x <= 3; x++) {
                if (!b.has(x, LOFT - 1, z) && !(x == 3 && z > -3)) {
                    b.put(topSlab(Blocks.DARK_OAK_SLAB), x, LOFT - 1, z);
                }
            }
        }
    }

    /** The ways between the house, the firebox, the tower and the cellar. */
    private static void passages(MixedBuild b) {
        for (int x = PX + 4; x <= WEST; x++) { // to the fire
            b.set(x, 0, Z, brick(x, 0, Z));
            b.fill(x, x, 1, 2, Z, Z, Blocks.AIR);
            if (x > -3) {
                for (int y = 1; y <= 2; y++) {
                    b.put(brick(x, y, Z - 1), x, y, Z - 1, x, y, Z + 1);
                }
                b.fill(x, x, 3, 3, Z - 1, Z + 1, brick(x, 3, Z));
            }
        }
        b.put(Blocks.POLISHED_BLACKSTONE, -3, 3, Z);
        for (int x = EAST; x <= TX - 4; x++) { // to the tower, and from the cellar to the tower
            b.put(Blocks.BRICKS, x, 0, Z, x, -3, Z, x, CELLAR, Z);
            b.set(x, 3, Z, brick(x, 3, Z));
            b.fill(x, x, 1, 2, Z, Z, Blocks.AIR);
            b.fill(x, x, CELLAR + 1, CELLAR + 2, Z, Z, Blocks.AIR);
            for (final int z : new int[]{Z - 1, Z + 1}) {
                for (int y = CELLAR + 1; y <= CELLAR + 2 && TOWER.off(x, z) > IN; y++) {
                    b.set(x, y, z, brick(x, y, z));
                }
            }
        }
        for (int x = 4; x <= 6; x++) { // from the neck to the tower
            for (int z = Z - 1; z <= Z + 1; z++) {
                if (TOWER.off(x, z) > IN) {
                    b.fill(x, x, NECK, z == Z ? 17 : 16, z, z, Blocks.AIR);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the tower

    /** The cooling tower: a foot of brick with four buttresses, then copper between green bands, with strips of amber glass. */
    private static void tower(MixedBuild b) {
        for (final BlockPos p : TOWER.columns(5)) {
            final int x = p.getX();
            final int z = p.getZ();
            final double off = TOWER.off(p);
            if (off > OUT) {
                if (off <= 5.3 && TOWER.turned(p, 45, 90) < 9) {
                    for (int y = 0; y <= 6; y++) {
                        b.set(x, y, z, brick(x, y, z));
                    }
                    b.put(Blocks.BRICK_SLAB, x, 7, z);
                }
                continue;
            }
            b.set(x, CELLAR, z, brick(x, 1, z));
            for (int y = CELLAR + 1; y <= SKY + 1; y++) {
                final boolean window = TOWER.turned(p, 0, 90) < 8 && (y >= 9 && y <= 12 || y >= 14 && y <= 17);
                if (off <= IN) {
                    b.put(Blocks.AIR, x, y, z);
                } else if (y == 8 || y == 13 || y == 18) {
                    b.put(GREEN, x, y, z);
                } else if (window) {
                    b.put(Blocks.ORANGE_STAINED_GLASS, x, y, z);
                } else {
                    b.set(x, y, z, y <= 7 ? brick(x, y, z) : copper(x, y, z));
                }
            }
        }
    }

    /**
     * The spiral round the water, which is the cooling coil: from the cellar past the door and the neck up to the top. Seven
     * blocks a turn. The top of half step n lies n / 2 blocks above the floor of the house.
     */
    private static void spiral(MixedBuild b) {
        for (final BlockPos p : TOWER.columns(3)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (TOWER.off(p) > IN || TOWER.off(p) < 1) {
                continue;
            }
            final int first = (int) Math.floor((540 - TOWER.angle(p)) % 360 / 360 * HALF_STEPS) - 1; // counted from the door in the west
            for (int half = first - HALF_STEPS; half < first + 3 * HALF_STEPS; half += HALF_STEPS) {
                if (half >= 2 * CELLAR && half < 2 * SKY) {
                    b.put(Math.floorMod(half, 2) == 1 ? Blocks.WAXED_CUT_COPPER_SLAB.defaultBlockState() : topSlab(Blocks.WAXED_CUT_COPPER_SLAB),
                            x, Math.floorDiv(half + 1, 2), z);
                }
            }
            final int last = first + 2 * HALF_STEPS;
            if (last < 32 || last >= 2 * SKY) { // the floor at the top leaves room for a head over the last steps
                b.put(Blocks.WAXED_COPPER_GRATE, x, SKY, z);
            }
        }
    }

    /**
     * All the water comes from one spring in a bowl at the top. It falls down the middle, goes out through the south wall, falls
     * again beside the wheel, and runs under it to a drain, where it dries up.
     */
    private static void spring(MixedBuild b) {
        final int out = 7;
        for (int y = CELLAR + 1; y < out; y++) { // the pillar under the water
            b.put(y % 3 == 0 ? GREEN : COPPER, TX, y, Z);
        }
        b.put(water(0), TX, SKY + 1, Z);
        b.fill(TX, TX, out, SKY, Z, Z, falling());
        for (final Direction to : Direction.Plane.HORIZONTAL) {
            b.put(stair(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, to.getOpposite(), Half.TOP), TX + to.getStepX(), SKY + 1, Z + to.getStepZ());
        }
        b.put(AGED, TX - 1, out, Z, TX + 1, out, Z, TX, out, Z - 1);
        for (int z = Z + 1; z <= CHANNEL; z++) {
            b.put(water(z - Z), TX, out, z);
            b.put(AGED, TX - 1, out, z, TX + 1, out, z);
            if (z < CHANNEL) {
                b.put(AGED, TX, out - 1, z);
            }
            if (z < Z + 4) {
                b.put(COPPER, TX, out + 1, z);
            }
        }
        b.put(AGED, TX, out, CHANNEL + 1);
        b.put(stair(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, Direction.NORTH, Half.TOP), TX, out - 1, CHANNEL + 1);
        final int drain = 3;
        for (int x = drain - 1; x <= TX + 1; x++) {
            b.set(x, 0, CHANNEL - 1, brick(x, 0, CHANNEL - 1));
            b.set(x, 0, CHANNEL + 1, brick(x, 0, CHANNEL + 1));
        }
        b.fill(drain + 1, TX, -1, -1, CHANNEL, CHANNEL, Blocks.BRICKS);
        b.set(TX + 1, 0, CHANNEL, brick(TX + 1, 0, CHANNEL));
        b.put(Blocks.BRICKS, TX + 1, -1, CHANNEL, drain - 1, 0, CHANNEL);
        b.fill(TX, TX, 0, out - 1, CHANNEL, CHANNEL, falling());
        for (int x = TX - 1; x >= drain; x--) {
            b.put(water(TX - x), x, 0, CHANNEL);
        }
        b.fill(drain, drain, -2, -1, CHANNEL - 1, CHANNEL + 1, Blocks.BRICKS);
        b.fill(drain - 1, drain - 1, -2, -1, CHANNEL, CHANNEL, Blocks.BRICKS);
        b.put(Blocks.BRICKS, drain + 1, -2, CHANNEL, drain, -3, CHANNEL);
        b.fill(drain, drain, -2, -1, CHANNEL, CHANNEL, falling());
    }

    /** A worn sign beside the passage to the fire tells the way of the steam, which is also the way through the building. */
    private static void signs(MixedBuild b) {
        b.sign(Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), 0, 2, 0, "steam", 4);
    }

    /** The water wheel, five by five without its corners, with a dynamo behind it. */
    private static void wheel(MixedBuild b) {
        for (int up = -2; up <= 2; up++) {
            for (int right = -2; right <= 2; right++) {
                if (Math.abs(up) == 2 && Math.abs(right) == 2) {
                    continue;
                }
                b.mod(WATERMILL + "[facing=south,multiblockslave=" + (up != 0 || right != 0) + "]", WHEEL_X + right, WHEEL_Y + up, CHANNEL);
                final CompoundTag part = new CompoundTag();
                part.putString("id", WATERMILL);
                part.putIntArray("offset", new int[]{right, up});
                b.data(WHEEL_X + right, WHEEL_Y + up, CHANNEL, part);
            }
        }
        b.put(Blocks.BRICKS, WHEEL_X, 1, CHANNEL - 1, WHEEL_X, 2, CHANNEL - 1);
        b.mod(IE + "dynamo[facing=south]", WHEEL_X, WHEEL_Y, CHANNEL - 1);
        b.mod(IE + "connector_lv[facing=down,waterlogged=false]", WHEEL_X, WHEEL_Y + 1, CHANNEL - 1);
        b.fill(WHEEL_X, WHEEL_X, 0, 2, CHANNEL + 2, CHANNEL + 2, Blocks.BRICKS); // the bearing on the other side
        b.put(Blocks.BRICK_SLAB, WHEEL_X, 3, CHANNEL + 2);
    }

    private static void chimney(MixedBuild b) {
        final int z = -9;
        for (int y = 0; y <= 15; y++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (y < 4 || dx == 0 || dz == 0) {
                        b.set(PX + dx, y, z + dz, y == 11 || y == 14 ? SOOT.defaultBlockState() : brick(PX + dx, y, z + dz));
                    }
                }
            }
        }
        for (final int side : new int[]{-1, 1}) {
            b.put(stair(Blocks.BRICK_STAIRS, side < 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM), PX - 1, 4, z + side, PX + 1, 4, z + side);
        }
        for (int y = 1; y < BOTTOM; y++) { // the flue
            b.set(PX, y, z + 2, brick(PX, y, z + 2));
        }
        b.put(Blocks.CAMPFIRE, PX, 15, z);
        for (final Direction to : Direction.Plane.HORIZONTAL) {
            b.put(stair(Blocks.BRICK_STAIRS, to.getOpposite(), Half.TOP), PX + to.getStepX(), 15, z + to.getStepZ());
        }
    }

    // ----------------------------------------------------------------------------------------------------- the cellar

    /** One long vault under the house, with two ribs. */
    private static void cellar(MixedBuild b) {
        final int west = -6;
        for (int x = west; x <= EAST; x++) {
            for (int z = NORTH; z <= SOUTH; z++) {
                b.set(x, CELLAR, z, any(x, CELLAR, z, Blocks.BRICKS, Blocks.PACKED_MUD, Blocks.TERRACOTTA, Blocks.BRICKS));
                for (int y = CELLAR + 1; y < 0; y++) {
                    final boolean wall = x == west || x == EAST || z == NORTH || z == SOUTH;
                    b.set(x, y, z, wall ? brick(x, y, z) : Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int x = west + 1; x < EAST; x++) {
            b.fill(x, x, -1, -1, NORTH + 1, SOUTH - 1, Blocks.BRICKS);
            b.put(stair(Blocks.BRICK_STAIRS, Direction.NORTH, Half.TOP), x, -2, NORTH + 1);
            b.put(stair(Blocks.BRICK_STAIRS, Direction.SOUTH, Half.TOP), x, -2, SOUTH - 1);
        }
        for (final int x : new int[]{-3, 1}) {
            b.fill(x, x, -2, -2, NORTH + 2, SOUTH - 2, topSlab(Blocks.BRICK_SLAB));
            b.put(Blocks.BRICKS, x, -2, NORTH + 1, x, -2, SOUTH - 1);
        }
    }

    /** A cask of three by three, lying on the floor with its tap {@code front}. */
    private static void cask(MixedBuild b, int x, int z, Direction front, boolean burst) {
        for (int back = 0; back < 2; back++) {
            for (int side = -1; side <= 1; side++) {
                for (int up = 0; up <= 2; up++) {
                    if (burst && back == 0 && up == 2) {
                        continue;
                    }
                    final BlockState state;
                    if (side != 0 && up != 1) {
                        state = stair(back == 0 ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS, side < 0 ? Direction.EAST : Direction.WEST,
                                up == 0 ? Half.TOP : Half.BOTTOM);
                    } else if (side == 0 && up == 1) {
                        state = along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z);
                    } else {
                        state = (back == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS).defaultBlockState();
                    }
                    b.put(state, x + side, CELLAR + 1 + up, z - front.getStepZ() * back);
                }
            }
        }
        b.put(facing(Blocks.TRIPWIRE_HOOK, front), x, CELLAR + 1, z + front.getStepZ());
    }

    private static void cellarThings(MixedBuild b) {
        final int y = CELLAR + 1;
        cask(b, 0, -4, Direction.SOUTH, false);
        cask(b, 0, 1, Direction.NORTH, false);
        chest(b, 2, y, -5, Direction.SOUTH);
        b.put(Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2), 3, y, 1);
        b.mod(IE + "metal_barrel", 3, y, 2, 3, y, -3);
        b.put(hangingLantern(), -2, -2, -1);
        b.put(Blocks.COBWEB, 3, -3, -5, -5, -3, 2);
    }

    // ------------------------------------------------------------------------------------------------ what is in the rooms

    private static void bottlingRoom(MixedBuild b) {
        b.put(towards(Blocks.BARREL, Direction.EAST), 0, 1, 1, 0, 2, 1, 0, 1, 2);
        b.fill(0, 2, 1, 1, -5, -5, COPPER);
        b.put(Blocks.BREWING_STAND, 0, 2, -5);
        b.put(candles(Blocks.ORANGE_CANDLE, 3), 1, 2, -5);
        b.put(Blocks.POTTED_WITHER_ROSE, 2, 2, -5);
        b.mod(IE + "wooden_barrel", 3, 1, -4, 3, 1, -5, 3, 2, -5);
        b.put(hangingLantern(), 1, LOFT - 1, 0, 1, LOFT - 1, -3);
    }

    private static void study(MixedBuild b) {
        final int y = LOFT + 1;
        b.fill(0, 0, y, y + 2, 2, 2, Blocks.BOOKSHELF);
        b.fill(0, 0, y, y + 1, 1, 1, Blocks.BOOKSHELF);
        b.mod(IRONS + "book_stack[facing=south]", 2, y, -5, 0, y + 2, 1);
        b.mod(IRONS + "inscription_table[facing=east,type=right,waterlogged=false]", 0, y, -4);
        b.mod(IRONS + "inscription_table[facing=east,type=left,waterlogged=false]", 0, y, -3);
        b.put(facing(Blocks.LECTERN, Direction.SOUTH), 1, y, -5);
        b.mod(IRONS + "pedestal", 1, y, -2);
        b.put(Blocks.PURPLE_CARPET, 1, y, -3, 1, y, -1, 2, y, -3);
        b.mod(IRONS + "firefly_jar", 3, y, 2);
        chest(b, 3, y, -5, Direction.SOUTH);
        b.fill(0, 3, EAVES, EAVES, 0, 0, log(Direction.Axis.X));
        b.put(hangingLantern(), 2, EAVES - 1, 0);
    }

    /** What the last batch left in the pot: a hard crust that shines, and crystals. A ladder comes up through it from the fire. */
    private static void dregs(MixedBuild b) {
        for (final BlockPos p : POT.columns(5)) {
            if (POT.off(p) < 5 && scatter(p.getX(), BOTTOM, p.getZ(), 3) > 0) {
                b.set(p.getX(), BOTTOM, p.getZ(), any(p.getX(), BOTTOM, p.getZ(), Blocks.AMETHYST_BLOCK, Blocks.PURPLE_CONCRETE,
                        Blocks.CRYING_OBSIDIAN, Blocks.MAGENTA_CONCRETE, Blocks.PURPLE_CONCRETE));
            }
        }
        final int[][] crystals = {{3, -3, 1}, {4, -1, 2}, {2, -4, 3}, {-3, -3, 1}, {4, 1, 2}}; // x, z, how high
        for (final int[] crystal : crystals) {
            final int x = PX + crystal[0];
            final int z = Z + crystal[1];
            b.fill(x, x, BOTTOM + 1, BOTTOM + crystal[2], z, z, Blocks.AMETHYST_BLOCK);
            b.put(towards(Blocks.AMETHYST_CLUSTER, Direction.UP), x, BOTTOM + 1 + crystal[2], z);
        }
        chest(b, PX + 1, BOTTOM + 1, Z - 3, Direction.SOUTH);
        b.put(skull(Blocks.SKELETON_SKULL, Direction.NORTH), PX + 2, BOTTOM + 1, Z + 2);
        b.put(hangingLantern(), PX + 1, NECK - 1, Z);
        b.put(Blocks.COBWEB, PX - 4, 8, Z - 2, 2, 17, Z - 1);
        b.fill(PX - 2, PX - 2, 1, BOTTOM, Z, Z, SOOT);
        b.fill(PX - 1, PX - 1, 1, BOTTOM, Z, Z, ladder());
    }

    // --------------------------------------------------------------------------------------------------- what came down

    /** The pot burst on its south-west side. A slope of rubble goes up to the hole. */
    private static void hole(MixedBuild b) {
        final double way = 124;
        for (final BlockPos p : BlockPos.betweenClosed(PX - 7, 5, Z, PX, 10, Z + 7)) {
            final double from = Math.abs(POT.angle(p) - way) + Math.abs(p.getY() - 6.6) * 5 + scatter(p.getX(), p.getY(), p.getZ(), 3) * 4;
            if (POT.off(p) > 3.9 && from < 30) {
                b.clear(p.getX(), p.getY(), p.getZ());
            }
        }
        final double cos = Math.cos(Math.toRadians(way));
        final double sin = Math.sin(Math.toRadians(way));
        for (int i = 0; i < 5; i++) {
            final double off = 6 + i * 1.05;
            final int top = BOTTOM - i;
            for (int side = -1; side <= 1; side++) {
                final int x = (int) Math.round(PX + off * cos - side * sin);
                final int z = (int) Math.round(Z + off * sin + side * cos);
                for (int y = 1; y <= top; y++) {
                    if (y == top || !b.has(x, y, z)) {
                        b.set(x, y, z, any(x, y, z, Blocks.RED_SANDSTONE, Blocks.BRICKS, AGED, Blocks.GRANITE));
                    }
                }
                if (!b.has(x, top + 1, z)) {
                    b.set(x, top + 1, z, any(x, 9, z, Blocks.RED_SANDSTONE_SLAB, Blocks.BRICK_SLAB));
                }
            }
        }
        final Block plate = Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS; // bent outwards
        b.put(stair(plate, Direction.EAST, Half.TOP), -13, 6, 4, -14, 7, 4);
        b.put(stair(plate, Direction.NORTH, Half.TOP), -9, 7, 6, -9, 8, 7);
    }

    /** The north end of the roof fell in, and there is a hole in the neck. */
    private static void fallenRoof(MixedBuild b) {
        for (final BlockPos p : BlockPos.betweenClosed(1, EAVES, NORTH - 1, EAST + 1, EAVES + 4, -4)) {
            final boolean gone = p.getX() - (p.getZ() + 7) + scatter(p.getX(), p.getY(), p.getZ(), 3) > -1;
            if (gone && !(p.getZ() == NORTH && p.getY() == EAVES)) {
                b.clear(p.getX(), p.getY(), p.getZ());
            }
        }
        b.put(log(Direction.Axis.Z), 2, 12, -4, 2, 12, -5);
        b.put(Blocks.DARK_OAK_SLAB, 2, LOFT + 1, -4, 4, 1, -8);
        b.put(stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), 5, 1, -7, 3, 1, -8);
        b.clear(-3, 19, -2, -2, 19, -2, -3, 19, -1, -2, 19, -1, -1, 19, -1, -3, 19, 0, -2, 19, 0, -3, 18, 1, -2, 18, 1);
    }

    // ----------------------------------------------------------------------------------------------------- the parts

    private static void top(MixedBuild b, Top top) {
        switch (top) {
            case CAP -> {
                for (int y = SKY + 2; y <= SKY + 6; y++) {
                    final double reach = OUT - (y - SKY - 2) * 0.95;
                    for (final BlockPos p : TOWER.columns(4)) {
                        final double off = TOWER.off(p);
                        final double angle = TOWER.angle(p);
                        final boolean gone = angle > 280 || angle < 15 && y < SKY + 5;
                        final boolean open = y == SKY + 2 && Math.min(TOWER.turned(p, 45, 360), Math.min(TOWER.turned(p, 135, 360), TOWER.turned(p, 225, 360))) > 14;
                        if (off <= reach && (off > reach - 1.1 || y == SKY + 6) && !gone && !open) {
                            b.put(y == SKY + 2 ? COPPER : y % 2 == 0 ? OLD : GREEN, p.getX(), y, p.getZ());
                        }
                    }
                }
                b.put(towards(Blocks.LIGHTNING_ROD, Direction.UP), TX, SKY + 7, Z);
            }
            case GARDEN -> garden(b);
            case BURST -> {
                for (final BlockPos p : TOWER.columns(4)) {
                    final double angle = TOWER.angle(p);
                    if (TOWER.off(p) > OUT || TOWER.off(p) <= IN) {
                        continue;
                    }
                    final int up = (int) (2.5 + 2.5 * Math.sin(Math.toRadians(angle * 2 + 40)));
                    for (int y = SKY + 2; y < SKY + 2 + up; y++) {
                        b.set(p.getX(), y, p.getZ(), copper(p.getX(), y, p.getZ()));
                    }
                    if (angle > 20 && angle < 75) {
                        b.clear(p.getX(), SKY + 1, p.getZ());
                    }
                }
                final int[][] pipes = {{-2, -2, 23}, {2, -3, 23}, {-3, 1, 22}}; // x, z, how high
                for (final int[] pipe : pipes) {
                    final Direction bent = pipe[0] < 0 ? Direction.WEST : Direction.EAST;
                    b.fill(TX + pipe[0], TX + pipe[0], SKY + 1, pipe[2], Z + pipe[1], Z + pipe[1], Blocks.LIGHTNING_ROD);
                    b.put(towards(Blocks.LIGHTNING_ROD, bent), TX + pipe[0] + bent.getStepX(), pipe[2], Z + pipe[1]);
                }
            }
        }
    }

    /** A garden on the wall of the tower, with an acacia and vines. */
    private static void garden(MixedBuild b) {
        for (final BlockPos p : TOWER.columns(4)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (TOWER.off(p) <= OUT && TOWER.off(p) > IN) {
                b.put(Blocks.ROOTED_DIRT, x, SKY + 1, z);
                b.put(leaves(scatter(x, SKY + 2, z, 3) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES), x, SKY + 2, z);
                if (scatter(x, SKY + 3, z, 3) == 0) {
                    b.put(leaves(Blocks.AZALEA_LEAVES), x, SKY + 3, z);
                }
            }
        }
        final Round tree = new Round(TX + 3, Z + 2);
        b.fill(tree.x(), tree.x(), SKY + 2, SKY + 5, tree.z(), tree.z(), Blocks.ACACIA_LOG);
        for (final BlockPos p : tree.columns(2)) {
            if (tree.off(p) < 2.9) {
                b.put(leaves(Blocks.ACACIA_LEAVES), p.getX(), SKY + 6, p.getZ());
            }
        }
        b.fill(TX, TX, 17, SKY + 1, Z + 5, Z + 5, vine(Direction.NORTH));
    }

    private static void fire(MixedBuild b, Fire fire) {
        for (final BlockPos p : POT.columns(2)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (POT.off(p) > 2.4 || x == PX - 1 && z == Z) { // the ladder
                continue;
            }
            if (POT.off(p) > 1.5) {
                b.put(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, x, 1, z);
                continue;
            }
            final int kind = scatter(x, 1, z, 3);
            switch (fire) {
                case EMBERS -> {
                    b.put(kind == 0 ? SOOT : Blocks.MAGMA_BLOCK, x, 1, z);
                    if (kind == 0) {
                        b.put(Blocks.CAMPFIRE, x, 2, z);
                    }
                }
                case CAMP -> b.put(Blocks.GRAY_CONCRETE_POWDER, x, 1, z);
                case SOULS -> {
                    b.put(Blocks.SOUL_SOIL, x, 1, z);
                    if (kind != 1) {
                        b.put(Blocks.SOUL_CAMPFIRE, x, 2, z);
                    }
                }
            }
        }
        if (fire == Fire.CAMP) {
            final BlockState bed = facing(Blocks.LIGHT_GRAY_BED, Direction.WEST);
            b.put(bed.setValue(BedBlock.PART, BedPart.HEAD), PX - 1, 1, Z + 3);
            b.put(bed.setValue(BedBlock.PART, BedPart.FOOT), PX, 1, Z + 3);
            b.put(Blocks.CAMPFIRE, PX + 1, 2, Z);
            b.put(Blocks.BARREL, PX + 2, 1, Z + 3);
            b.put(skull(Blocks.SKELETON_SKULL, Direction.NORTH), PX, 2, Z - 1);
        } else if (fire == Fire.SOULS) {
            b.put(Blocks.WITHER_ROSE, PX - 1, 2, Z + 1);
        }
    }

    private static void store(MixedBuild b, Store store) {
        final int y = CELLAR + 1;
        switch (store) {
            case CASKS -> {
                cask(b, -4, -4, Direction.SOUTH, false);
                cask(b, -4, 1, Direction.NORTH, true);
            }
            case MUSHROOMS -> {
                for (int x = -5; x <= -3; x++) {
                    for (int z = NORTH + 1; z < SOUTH; z++) {
                        if (scatter(x, 0, z, 3) > 0) {
                            b.put(Blocks.MYCELIUM, x, CELLAR, z);
                        }
                    }
                }
                cask(b, -4, -4, Direction.SOUTH, true);
                b.put(Blocks.MYCELIUM, -5, CELLAR, 1, -4, CELLAR, 2, -3, CELLAR, 1);
                b.put(Blocks.RED_MUSHROOM, -5, y, 1, -3, y, 1);
                b.put(Blocks.BROWN_MUSHROOM, -4, y, 2);
                b.put(Blocks.SHROOMLIGHT, -5, y, 2);
            }
            case CELL -> {
                for (int up = y; up <= y + 2; up++) {
                    b.put(Blocks.IRON_BARS, -5, up, -3, -3, up, -3, -2, up, -3, -2, up, -4, -2, up, -5);
                }
                b.put(Blocks.IRON_BARS, -4, y + 2, -3); // over the way in
                b.put(Blocks.HAY_BLOCK, -5, y, -5);
                b.put(skull(Blocks.SKELETON_SKULL, Direction.SOUTH), -4, y, -5);
                b.put(chain(), -3, y + 2, -5);
                cask(b, -4, 1, Direction.NORTH, false);
            }
        }
    }

    /** What is on the ground outside: a path to the door, one to the yard, and rubble round the walls. */
    private static void ground(MixedBuild b) {
        for (final BlockPos p : new Round(0, 0).columns(16)) {
            final int x = p.getX();
            final int z = p.getZ();
            if (b.blocks.containsKey(p) || Math.hypot(x, z) > 16) {
                continue;
            }
            if (x >= 0 && x <= 2 && z > SOUTH || z >= 7 && z <= 9 && x < 1 && x > -12 && scatter(x, 0, z, 4) > 0) {
                b.set(x, 0, z, any(x, 0, z, Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.PACKED_MUD, Blocks.BRICKS));
            } else if (POT.off(p) < 7.6 || TOWER.off(p) < 6) {
                b.set(x, 0, z, any(x, 0, z, GROUND, Blocks.ORANGE_TERRACOTTA, Blocks.COARSE_DIRT));
            }
        }
        b.put(Blocks.PACKED_MUD, -1, 0, 10, -2, 0, 10);
        for (final int[] bush : new int[][]{{12, 6}, {-14, -5}, {6, -9}}) {
            b.put(Blocks.RED_SAND, bush[0], 0, bush[1]);
            b.put(Blocks.DEAD_BUSH, bush[0], 1, bush[1]);
        }
    }

    private static void yard(MixedBuild b, Yard yard) {
        switch (yard) {
            case CART -> {
                b.fill(-7, -4, 1, 1, 10, 11, topSlab(Blocks.SPRUCE_SLAB));
                b.put(shutter(Blocks.SPRUCE_TRAPDOOR, Direction.NORTH), -7, 1, 9, -4, 1, 9);
                b.put(shutter(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH), -7, 1, 12);
                b.put(standingBarrel(), -7, 2, 10, -6, 2, 10, -6, 2, 11, -7, 3, 10);
                b.put(towards(Blocks.BARREL, Direction.WEST), -4, 1, 13);
                b.put(Blocks.SPRUCE_FENCE, -3, 1, 10, -2, 1, 10);
            }
            case SPILL -> {
                for (int x = -9; x <= -3; x++) {
                    for (int z = 9; z <= 13; z++) {
                        if (Math.hypot((x + 6) * 0.8, z - 11) < 2.6 && Math.hypot(x, z) < 15.5) {
                            b.set(x, 0, z, any(x, 0, z, Blocks.PURPLE_CONCRETE_POWDER, Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_BLOCK,
                                    Blocks.MAGENTA_CONCRETE_POWDER));
                        }
                    }
                }
                b.put(Blocks.AMETHYST_BLOCK, -6, 1, 11, -6, 2, 11, -5, 1, 12, -7, 1, 11);
                b.put(towards(Blocks.AMETHYST_CLUSTER, Direction.UP), -6, 3, 11, -5, 2, 12, -7, 2, 11);
                b.put(towards(Blocks.AMETHYST_CLUSTER, Direction.EAST), -5, 2, 11);
                b.put(Blocks.SOUL_SOIL, -4, 0, 10);
                b.put(Blocks.WITHER_ROSE, -4, 1, 10);
            }
            case CACTI -> {
                for (final int[] cactus : new int[][]{{-8, 11, 3}, {-5, 11, 2}, {-4, 13, 3}, {-6, 12, 1}}) { // x, z, how high
                    b.put(Blocks.RED_SAND, cactus[0], 0, cactus[1]);
                    b.fill(cactus[0], cactus[0], 1, cactus[2], cactus[1], cactus[1], Blocks.CACTUS);
                }
                b.fill(-9, -7, 1, 1, 9, 9, Blocks.SPRUCE_FENCE);
                b.fill(-5, -4, 1, 1, 9, 9, Blocks.SPRUCE_FENCE); // a lamp stands right behind the next cell
                b.put(Blocks.RED_SAND, -7, 0, 13);
                b.put(Blocks.DEAD_BUSH, -7, 1, 13);
            }
        }
    }

    /** Two lamps by the path, fed by the wheel. */
    private static void lamps(MixedBuild b) {
        final BlockPos east = new BlockPos(3, 5, 8);
        final BlockPos west = new BlockPos(-3, 5, 8);
        for (final BlockPos lamp : new BlockPos[]{east, west}) {
            b.put(GROUND, lamp.getX(), 0, lamp.getZ());
            b.fill(lamp.getX(), lamp.getX(), 1, 4, lamp.getZ(), lamp.getZ(), Blocks.DARK_OAK_FENCE);
            b.mod(IE + "electric_lantern[active=false,facing=down,waterlogged=false]", lamp.getX(), lamp.getY(), lamp.getZ());
        }
        b.wire("COPPER_INS", new BlockPos(WHEEL_X, WHEEL_Y + 1, CHANNEL - 1), east);
        b.wire("COPPER_INS", east, west);
    }
}
