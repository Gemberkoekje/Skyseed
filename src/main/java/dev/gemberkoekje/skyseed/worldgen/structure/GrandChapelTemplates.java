package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * The large <b>Ruined Chapel</b>, for huge islands only: a small cathedral whose spire broke off, came down through the
 * nave and stuck in the crypt. The portal looks north, the altar stands in the south; the tower is the north-west corner.
 * Laid out round its anchor at (0, 0), in the open middle of the nave, with the floor at y = 0.
 *
 * <p>Four parts come in three looks each: the tower, the east arm, the side room of the crypt and the churchyard. The rest is
 * the core, always the same. {@link LookWriter} cuts them apart.
 */
public final class GrandChapelTemplates {
    private GrandChapelTemplates() {}

    /** Half the width of the nave, wall included; the outer wall of the aisles; the end of the transept. */
    private static final int NAVE = 4, AISLE = 7, ARM = 11;
    /** The front wall; the two walls of the transept (the crossing lies between them). */
    private static final int FRONT = -11, CROSS_N = 1, CROSS_S = 7;
    /** The floor of the gallery and the organ loft; the last course of the high walls. */
    private static final int LOFT = 6, WALL = 12;
    /** The floor of the crypt. */
    private static final int CRYPT = -6;
    private static final Block STEP = Blocks.STONE_BRICK_STAIRS;
    private static final Block SLATE = Blocks.DEEPSLATE_TILE_STAIRS;

    /** What is left of the tower: one side of the spire; the arches that carried it; or no top at all, and the bell on the ground. */
    private enum Tower { SPIRE, CROWN, BELL }

    /** The east arm: a stump; only its end wall, up to the gable; or a stump that somebody began to repair. */
    private enum Arm { STUMP, GABLE, MASONS }

    /** The side room of the crypt: bones and a spawner; what the thieves left of the treasure; or where somebody hid. */
    private enum Vault { BONES, TREASURE, HIDEOUT }

    /** The churchyard in the south-west: graves; one that is open; or the herb garden. */
    private enum Yard { GRAVES, OPEN_GRAVE, GARDEN }

    /** One chapel: the parts that differ. Everything else is the same in all of them. */
    private record Look(Tower tower, Arm arm, Vault vault, Yard yard) {}

    public static void generateInto(Path base) throws IOException {
        final Map<LookWriter.Part, Map<String, Built>> looks = new HashMap<>();
        looks.put(new LookWriter.Part("tower", new BoundingBox(-12, -4, -14, -3, 23, -6), new BlockPos(-2, 0, -9), Direction.WEST),
                looks(Tower.values(), it -> new Look(it, Arm.STUMP, Vault.BONES, Yard.GRAVES)));
        looks.put(new LookWriter.Part("arm", new BoundingBox(5, -4, 1, ARM, 16, 8), new BlockPos(4, 0, 4), Direction.EAST),
                looks(Arm.values(), it -> new Look(Tower.SPIRE, it, Vault.BONES, Yard.GRAVES)));
        looks.put(new LookWriter.Part("vault", new BoundingBox(-9, CRYPT, -5, -4, -2, 1), new BlockPos(-3, CRYPT, -2), Direction.WEST),
                looks(Vault.values(), it -> new Look(Tower.SPIRE, Arm.STUMP, it, Yard.GRAVES)));
        looks.put(new LookWriter.Part("yard", new BoundingBox(-12, -4, 8, -5, 8, 14), new BlockPos(-ARM, 1, CROSS_S), Direction.SOUTH),
                looks(Yard.values(), it -> new Look(Tower.SPIRE, Arm.STUMP, Vault.BONES, it)));
        LookWriter.write(base.resolve("ruined_chapel"), "grand",
                chapel(new Look(Tower.SPIRE, Arm.STUMP, Vault.BONES, Yard.GRAVES)), looks);
    }

    private static <T extends Enum<T>> Map<String, Built> looks(T[] all, Function<T, Look> look) {
        final Map<String, Built> built = new HashMap<>();
        for (final T one : all) {
            built.put(one.name().toLowerCase(Locale.ROOT), chapel(look.apply(one)));
        }
        return built;
    }

    /** The whole chapel, laid out round its anchor. */
    private static Built chapel(Look look) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        crypt(m, bes);
        vault(m, bes, look.vault());
        final Map<BlockPos, BlockState> church = new HashMap<>();
        floors(church);
        for (final int side : new int[]{-1, 1}) {
            naveWall(church, side);
            aisle(church, side);
            transept(church, side);
        }
        choir(church);
        church.putAll(roofs());
        church.keySet().removeIf(p -> fell(p, look.arm()));
        m.putAll(church);
        ribs(m);
        front(m);
        tower(m);
        switch (look.tower()) {
            case SPIRE -> spire(m);
            case CROWN -> crown(m);
            case BELL -> fallenBell(m);
        }
        loft(m, bes);
        altar(m, bes);
        nave(m);
        rubble(m);
        green(m);
        yard(m, look.yard());
        arm(m, look.arm());
        details(m);
        footing(m);
        rooms(m);
        linkFences(m);
        anchor(m, bes, BlockPos.ZERO, "minecraft:polished_andesite");
        return new Built(m, bes);
    }

    /**
     * Air in every room, and over everything that stands outside, for the corners that reach past the levelled ground: the
     * island may be a little higher there.
     */
    private static void rooms(Map<BlockPos, BlockState> m) {
        for (final BlockPos p : new ArrayList<>(m.keySet())) {
            for (int y = 1; y < LOFT && (p.getY() == 0 || p.getY() == 1) && !m.get(p).isAir(); y++) {
                m.putIfAbsent(p.atY(y), Blocks.AIR.defaultBlockState());
            }
        }
        for (int x = -ARM; x <= ARM; x++) {
            for (int z = -13; z <= 13; z++) {
                for (int y = 1; y < LOFT; y++) {
                    if (inside(x, z) || x >= -10 && x <= -4 && z <= -7) {
                        m.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------- the masonry

    /** Weathered stone: brick, here and there cracked; mossy towards the ground. The same cell always gets the same block. */
    private static BlockState stone(int x, int y, int z) {
        final int n = scatter(x, y, z, 24);
        if (n < 3) {
            return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        }
        if (n < (y <= 2 ? 11 : y <= 6 ? 6 : 4)) {
            return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        }
        return y == 1 && n > 14 ? (n % 2 == 0 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE).defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
    }

    private static void walls(Map<BlockPos, BlockState> m, int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    m.put(new BlockPos(x, y, z), stone(x, y, z));
                }
            }
        }
    }

    private static BlockState band() {
        return Blocks.POLISHED_ANDESITE.defaultBlockState();
    }

    private static BlockState key() {
        return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
    }

    private static BlockState pane() {
        return Blocks.GLASS_PANE.defaultBlockState();
    }

    private static Direction east(int side) {
        return side > 0 ? Direction.EAST : Direction.WEST;
    }

    /**
     * A pointed window three wide in a wall along Z, from {@code y0}, {@code high} blocks of glass beside a mullion and one
     * more in its point.
     */
    private static void windowZ(Map<BlockPos, BlockState> m, int x, int y0, int high, int z, BlockState glass) {
        for (int y = y0; y < y0 + high; y++) {
            put(m, glass, x, y, z - 1, x, y, z + 1);
            put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), x, y, z);
        }
        put(m, stair(STEP, Direction.NORTH, Half.TOP), x, y0 + high, z - 1);
        put(m, stair(STEP, Direction.SOUTH, Half.TOP), x, y0 + high, z + 1);
        put(m, glass, x, y0 + high, z);
    }

    private static void windowX(Map<BlockPos, BlockState> m, int x, int y0, int high, int z, BlockState glass) {
        for (int y = y0; y < y0 + high; y++) {
            put(m, glass, x - 1, y, z, x + 1, y, z);
            put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), x, y, z);
        }
        put(m, stair(STEP, Direction.WEST, Half.TOP), x - 1, y0 + high, z);
        put(m, stair(STEP, Direction.EAST, Half.TOP), x + 1, y0 + high, z);
        put(m, glass, x, y0 + high, z);
    }

    /** Whether the falling spire took this cell with it: a wound that starts in the east aisle and widens towards the sky. */
    private static boolean fell(BlockPos p, Arm arm) {
        final int x = p.getX();
        final int y = p.getY();
        final int z = p.getZ();
        if (y <= 0) {
            return false;
        }
        final double jag = (scatter(x, y / 2, z, 5) - 2) * 0.45;
        final double reach = 1.7 + 0.5 * y + jag;
        final double dx = x - 4.5;
        final double dz = (z + 4.5) * 0.95;
        if (dx * dx + dz * dz < reach * reach && x > -4) {
            return true;
        }
        if (x < 5 || z < CROSS_N || z > CROSS_S) {
            return false;
        }
        final double stump = 13.5 - (x - 4) * 1.25 - (z - 1) * 0.35 + jag * 1.6; // lower and lower towards its outer corner
        return y > switch (arm) {
            case STUMP -> stump;
            case GABLE -> x == ARM ? 99 : 1.5 + (x - 4) * 1.5 + jag;        // only the end wall stands, and holds up its corners
            case MASONS -> x >= 7 ? LOFT : Math.min(stump, 9);
        };
    }

    // ------------------------------------------------------------------------------------------------------ the church

    private static void floors(Map<BlockPos, BlockState> m) {
        final BlockState[] worn = {Blocks.STONE_BRICKS.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(),
                Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState()};
        for (int x = -ARM; x <= ARM; x++) {
            for (int z = FRONT; z <= 13; z++) {
                if (inside(x, z)) {
                    final boolean aisle = Math.abs(x) <= 1;
                    m.put(new BlockPos(x, 0, z), aisle ? (Math.floorMod(x + z, 2) == 0 ? band() : Blocks.POLISHED_DEEPSLATE.defaultBlockState())
                            : worn[scatter(x, 0, z, worn.length)]);
                }
            }
        }
    }

    /** The whole floor plan, walls included. */
    private static boolean inside(int x, int z) {
        final int w = Math.abs(x);
        return z >= FRONT && z <= CROSS_N && w <= AISLE || z >= CROSS_N && z <= CROSS_S && w <= ARM
                || z > CROSS_S && z <= 11 && w <= NAVE || z == 12 && w <= 3 || z == 13 && w <= 2;
    }

    /** The high wall of the nave: an arcade, the walk of the gallery behind it, and a tall window over every arch. */
    private static void naveWall(Map<BlockPos, BlockState> m, int side) {
        final int x = NAVE * side;
        walls(m, x, x, 1, WALL, FRONT, CROSS_N);
        for (final int z : new int[]{-9, -5, -1}) {
            for (int dz = -1; dz <= 1; dz++) {
                clear(m, x, 1, z + dz, x, 2, z + dz, x, 3, z + dz, x, 4, z + dz);
            }
            clear(m, x, 5, z);
            put(m, stair(STEP, Direction.NORTH, Half.TOP), x, 5, z - 1);
            put(m, stair(STEP, Direction.SOUTH, Half.TOP), x, 5, z + 1);
            windowZ(m, x, 8, 2, z, pane());
        }
        for (int z = FRONT; z <= CROSS_N; z++) {
            put(m, band(), x, LOFT, z);
        }
        for (final int z : new int[]{-7, -3}) {
            put(m, Blocks.STONE_BRICKS.defaultBlockState(), x, 1, z);
            put(m, band(), x, 2, z, x, 3, z);
            put(m, key(), x, 4, z);
            shaft(m, 3 * side, side, z);
        }
        put(m, key(), x, 4, CROSS_N);
    }

    /** A slender shaft against the high wall, from its corbel over the arcade up to the arch it carries. */
    private static void shaft(Map<BlockPos, BlockState> m, int x, int side, int z) {
        put(m, stair(STEP, east(side), Half.TOP), x, 5, z);
        fill(m, x, x, 6, 11, z, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
        put(m, stair(STEP, east(side), Half.TOP), x, WALL, z);
    }

    /** The aisle: vaulted, with the gallery on top of the vault, and a buttress that leans over the gallery. */
    private static void aisle(Map<BlockPos, BlockState> m, int side) {
        final int x = AISLE * side;
        walls(m, x, x, 1, LOFT, FRONT, CROSS_N);
        walls(m, 5 * side, 6 * side, 1, LOFT, FRONT, FRONT);
        for (final int z : new int[]{-9, -5, -1}) {
            windowZ(m, x, 2, 2, z, pane());
        }
        for (int z = FRONT; z <= CROSS_N; z++) {
            put(m, band(), x, LOFT, z);
            put(m, z % 2 == 0 ? Blocks.STONE_BRICK_SLAB.defaultBlockState() : stone(x, 7, z), x, 7, z);
            if (z > FRONT && z < CROSS_N) {
                put(m, scatter(x, 6, z, 4) == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState(), 5 * side, LOFT, z);
                put(m, Blocks.STONE_BRICKS.defaultBlockState(), 6 * side, LOFT, z);
                put(m, stair(STEP, east(-side), Half.TOP), 5 * side, 5, z);
                put(m, stair(STEP, east(side), Half.TOP), 6 * side, 5, z);
            }
        }
        put(m, band(), 5 * side, LOFT, FRONT, 6 * side, LOFT, FRONT);
        put(m, stone(5 * side, 7, FRONT), 5 * side, 7, FRONT, 6 * side, 7, FRONT);
        windowX2(m, 5 * side, FRONT);
        for (final int z : new int[]{-7, -3}) {
            buttress(m, side, z, true);
        }
    }

    /** The narrow window at the end of an aisle, two lights wide. */
    private static void windowX2(Map<BlockPos, BlockState> m, int x, int z) {
        final int a = Math.min(x, x + Integer.signum(x));
        fill(m, a, a + 1, 2, 3, z, z, pane());
        put(m, stair(STEP, Direction.WEST, Half.TOP), a, 4, z);
        put(m, stair(STEP, Direction.EAST, Half.TOP), a + 1, 4, z);
    }

    /** A pier outside the aisle wall with a pinnacle; the flying arch climbs from it over the gallery to the high wall. */
    private static void buttress(Map<BlockPos, BlockState> m, int side, int z, boolean flying) {
        final Direction in = east(-side);
        walls(m, 8 * side, 8 * side, 1, 8, z, z);
        walls(m, 9 * side, 9 * side, 1, 4, z, z);
        put(m, stair(STEP, in, Half.BOTTOM), 9 * side, 5, z);
        put(m, band(), 8 * side, LOFT, z);
        if (flying) {
            for (int i = 0; i < 4; i++) {
                put(m, stair(STEP, in, Half.BOTTOM), side * (8 - i), 9 + i, z);
                if (i > 0) {
                    put(m, stair(STEP, in.getOpposite(), Half.TOP), side * (8 - i), 8 + i, z);
                }
            }
        }
        put(m, key(), 8 * side, 9, z);
        put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), 8 * side, 10, z);
    }

    /** One arm of the transept, as high as the nave: three tall lights in its end, a buttress on each corner. */
    private static void transept(Map<BlockPos, BlockState> m, int side) {
        final int end = ARM * side;
        for (final int z : new int[]{CROSS_N, CROSS_S}) {
            walls(m, NAVE * side, end, 1, WALL, z, z);
            for (int x = NAVE; x <= ARM; x++) {
                put(m, band(), x * side, LOFT, z);
            }
            if (z == CROSS_S) {
                windowX(m, 7 * side, 3, 2, z, pane());
            }
            windowX(m, (z == CROSS_S ? 7 : 8) * side, 8, 2, z, pane());
        }
        walls(m, end, end, 1, WALL, CROSS_N, CROSS_S);
        for (int z = 2; z <= 6; z++) {                                   // the gable
            final int top = WALL + 3 - Math.abs(z - 4);
            walls(m, end, end, WALL + 1, top, z, z);
        }
        final BlockState[] lights = {Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), Blocks.BLUE_STAINED_GLASS.defaultBlockState(),
                Blocks.PURPLE_STAINED_GLASS.defaultBlockState()};
        for (int i = -1; i <= 1; i++) {
            fill(m, end, end, 4, i == 0 ? 11 : 9, 4 + i, 4 + i, lights[i + 1]);
        }
        put(m, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), end, 6, 4, end, 9, 4);
        put(m, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), end, 5, 3, end, 8, 5, end, 7, 3, end, 6, 5);
        put(m, stair(STEP, Direction.NORTH, Half.TOP), end, 10, 3);
        put(m, stair(STEP, Direction.SOUTH, Half.TOP), end, 10, 5);
        for (final int z : new int[]{CROSS_N, CROSS_S}) {                // stepped buttresses on the corners
            final Direction to = z == CROSS_N ? Direction.SOUTH : Direction.NORTH;
            final int out = z == CROSS_N ? z - 1 : z + 1;
            walls(m, end, end, 1, 7, out, out);
            put(m, stair(STEP, to, Half.BOTTOM), end, 8, out);
        }
    }

    /** The choir and its eight-sided end, with the great window behind the altar. */
    private static void choir(Map<BlockPos, BlockState> m) {
        for (int z = CROSS_S; z <= 13; z++) {
            for (int x = -NAVE; x <= NAVE; x++) {
                if (apse(x, z)) {
                    walls(m, x, x, 1, WALL, z, z);
                    put(m, band(), x, LOFT, z);
                }
            }
        }
        for (final int side : new int[]{-1, 1}) {
            windowZ(m, NAVE * side, 4, 1, 9, pane());
            windowZ(m, NAVE * side, 8, 2, 9, pane());
            for (final int y : new int[]{4, 5, 8, 9, 10}) {               // a narrow light in each slanting side
                put(m, (y % 2 == 0 ? Blocks.PURPLE_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS).defaultBlockState(), 3 * side, y, 12);
            }
        }
        // Three lights: purple, red and gold, orange, like those of the small chapel, only taller.
        fill(m, -1, -1, 3, 9, 13, 13, Blocks.PURPLE_STAINED_GLASS.defaultBlockState());
        fill(m, 0, 0, 3, 11, 13, 13, Blocks.RED_STAINED_GLASS.defaultBlockState());
        fill(m, 1, 1, 3, 9, 13, 13, Blocks.ORANGE_STAINED_GLASS.defaultBlockState());
        fill(m, 0, 0, 5, 8, 13, 13, Blocks.YELLOW_STAINED_GLASS.defaultBlockState());
        put(m, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), -1, 7, 13, 1, 7, 13);
        put(m, Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(), -1, 4, 13, -1, 9, 13);
        put(m, Blocks.RED_STAINED_GLASS.defaultBlockState(), 1, 4, 13, 1, 9, 13);
        put(m, stair(STEP, Direction.WEST, Half.TOP), -1, 10, 13);
        put(m, stair(STEP, Direction.EAST, Half.TOP), 1, 10, 13);
        for (final int side : new int[]{-1, 1}) {                         // buttresses round the end
            walls(m, 5 * side, 5 * side, 1, 7, 11, 11);
            put(m, stair(STEP, east(-side), Half.BOTTOM), 5 * side, 8, 11);
        }
    }

    /** The wall of the choir: straight sides, then eight-sided. */
    private static boolean apse(int x, int z) {
        final int w = Math.abs(x);
        return z <= 10 ? w == NAVE : z == 11 ? w == NAVE || w == 3 : z == 12 ? w == 3 || w == 2 : w <= 2;
    }

    /** The slate roofs as they were, over nave, transept and choir. What fell is taken out afterwards. */
    private static Map<BlockPos, BlockState> roofs() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int i = 0; i <= NAVE + 1; i++) {
            final int y = WALL + i;
            for (int z = FRONT + 1; z <= 10; z++) {
                for (final int side : new int[]{-1, 1}) {
                    final int x = side * (NAVE + 1 - i);
                    put(m, x == 0 ? Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState() : stair(SLATE, east(-side), Half.BOTTOM), x, y, z);
                }
            }
        }
        // The half pyramid over the end of the choir.
        for (int i = 0; i <= NAVE; i++) {
            final int w = NAVE + 1 - i;
            for (int x = -w; x <= w; x++) {
                for (int z = 11; z <= 14 - i; z++) {
                    final int d = Math.max(Math.abs(x), z - 9);
                    if (d == w && (Math.abs(x) + z - 9 <= w + 3)) {
                        put(m, stair(SLATE, z - 9 == d && Math.abs(x) < d ? Direction.NORTH : x < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM), x, WALL + i, z);
                    }
                }
            }
        }
        for (final int side : new int[]{-1, 1}) {
            for (int i = 0; i <= 4; i++) {
                for (int x = NAVE + 1 - Math.min(i, 4); x <= ARM; x++) {
                    put(m, stair(SLATE, Direction.SOUTH, Half.BOTTOM), side * x, WALL + i, i);
                    put(m, stair(SLATE, Direction.NORTH, Half.BOTTOM), side * x, WALL + i, 8 - i);
                    if (i == 4) {
                        put(m, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), side * x, WALL + i, 4);
                    }
                }
            }
        }
        // The crossing lies open; so do most of the roofs, long before the spire came down.
        m.keySet().removeIf(GrandChapelTemplates::roofGone);
        clear(m, -6, WALL + 4, 4);
        return m;
    }

    private static boolean roofGone(BlockPos p) {
        final int x = p.getX();
        final int z = p.getZ();
        final int jag = scatter(x, 0, z, 3);
        final boolean choir = z >= 9 - (jag == 0 ? 1 : 0) && Math.abs(x) <= NAVE + 1;
        final boolean nave = x <= -2 && z >= -3 + (x + 5 + jag) / 2 && z <= 0;
        final boolean arm = x <= -8 + jag && z >= 0 && z <= 8;
        return !(choir || nave || arm);
    }

    /** The arches that carried the roof: whole over the choir and the crossing, broken over the nave. */
    private static void ribs(Map<BlockPos, BlockState> m) {
        for (final int z : new int[]{CROSS_N, CROSS_S}) {
            rib(m, z, 1);
            rib(m, z, -1);
            put(m, key(), 0, 16, z);
            put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 0, 17, z);
        }
        rib(m, -3, -1);
        put(m, key(), 0, 16, -3);
        clear(m, 0, 16, -3);
    }

    private static void rib(Map<BlockPos, BlockState> m, int z, int side) {
        final Direction in = east(-side);
        for (int i = 0; i < 4; i++) {
            put(m, stair(STEP, in, Half.BOTTOM), side * (NAVE - i), 13 + i, z);
            if (i < 3) {
                put(m, stair(STEP, in.getOpposite(), Half.TOP), side * (3 - i), 13 + i, z);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------- the front

    /** The gable with its rose window over a deep portal. */
    private static void front(Map<BlockPos, BlockState> m) {
        for (int x = -NAVE; x <= NAVE; x++) {
            walls(m, x, x, 1, WALL + NAVE - Math.abs(x) + 1, FRONT, FRONT);
            put(m, band(), x, LOFT, FRONT);
        }
        for (int i = 0; i < NAVE; i++) {                                  // its coping, and a cross on top
            put(m, stair(STEP, Direction.WEST, Half.BOTTOM), NAVE - i + 1, 13 + i, FRONT);
            if (i > 0) {
                put(m, stair(STEP, Direction.EAST, Half.BOTTOM), i - NAVE - 1, 13 + i, FRONT);
            }
        }
        fill(m, 0, 0, 18, 20, FRONT, FRONT, Blocks.STONE_BRICK_WALL.defaultBlockState());
        put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), -1, 19, FRONT, 1, 19, FRONT);
        // The rose: purple round magenta round gold, a few pieces out of it.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                final int d = Math.abs(dx) + Math.abs(dy);
                if (d == 4) {
                    put(m, stair(STEP, dx < 0 ? Direction.WEST : Direction.EAST, dy > 0 ? Half.TOP : Half.BOTTOM), dx, 10 + dy, FRONT);
                } else {
                    put(m, (d == 0 ? Blocks.YELLOW_STAINED_GLASS : dx == 0 || dy == 0 ? (d == 1 ? Blocks.ORANGE_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS)
                            : Math.abs(dx) == Math.abs(dy) ? Blocks.RED_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS).defaultBlockState(), dx, 10 + dy, FRONT);
                }
            }
        }
        clear(m, 2, 11, FRONT, 1, 12, FRONT);
        // The portal: three arches deep, each narrower than the one before it.
        for (int x = -1; x <= 1; x++) {
            clear(m, x, 1, FRONT, x, 2, FRONT, x, 3, FRONT);
        }
        clear(m, 0, 4, FRONT);
        put(m, stair(STEP, Direction.WEST, Half.TOP), -1, 4, FRONT);
        put(m, stair(STEP, Direction.EAST, Half.TOP), 1, 4, FRONT);
        for (final int side : new int[]{-1, 1}) {
            walls(m, 2 * side, 3 * side, 1, 4, FRONT - 1, FRONT - 1);
            put(m, stair(STEP, east(side), Half.TOP), side, 5, FRONT - 1);
            put(m, stone(2, 5, 0), 2 * side, 5, FRONT - 1);
            put(m, stair(STEP, east(-side), Half.BOTTOM), 3 * side, 5, FRONT - 1, 2 * side, 6, FRONT - 1, side, 7, FRONT - 1);
            put(m, stone(1, 6, 0), side, 6, FRONT - 1);
            put(m, Blocks.STONE_BRICKS.defaultBlockState(), 3 * side, 1, FRONT - 2);
            put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), 3 * side, 2, FRONT - 2, 3 * side, 3, FRONT - 2);
            put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 3 * side, 4, FRONT - 2);
        }
        put(m, key(), 0, 6, FRONT - 1);
        put(m, stone(0, 7, 0), 0, 7, FRONT - 1);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 0, 8, FRONT - 1);
        for (int x = -2; x <= 2; x++) {
            put(m, Blocks.STONE_BRICKS.defaultBlockState(), x, 0, FRONT - 1);
        }
    }

    // ------------------------------------------------------------------------------------------------------- the tower

    /** Seven by seven at the north-west corner: the font below, the ringers' floor, and the great bell in open arches. */
    private static void tower(Map<BlockPos, BlockState> m) {
        final int x0 = -10, x1 = -4, z0 = -13, z1 = -7;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                final boolean wall = x == x0 || x == x1 || z == z0 || z == z1;
                for (int y = 0; y <= 17; y++) {
                    if (wall) {
                        put(m, y == LOFT || y == WALL ? band() : stone(x, y, z), x, y, z);
                    } else if (y == 0 || y == LOFT || y == WALL) {
                        put(m, Blocks.STONE_BRICKS.defaultBlockState(), x, y, z);
                    } else {
                        clear(m, x, y, z);
                    }
                }
            }
        }
        for (final int x : new int[]{x0, x1}) {                           // clasping buttresses, stepped in at each floor
            for (final int z : new int[]{z0, z1}) {
                final int dx = x == x0 ? -1 : 1;
                final int dz = z == z0 ? -1 : 1;
                // The corner farthest from the anchor may be at the very edge of an island: there they stand on corbels.
                final boolean corner = x == x0 && z == z0;
                if (corner) {
                    put(m, stair(STEP, Direction.EAST, Half.TOP), x + dx, 4, z);
                    put(m, stair(STEP, Direction.SOUTH, Half.TOP), x, 4, z + dz);
                }
                if (x == x0) {
                    walls(m, x + dx, x + dx, corner ? 5 : 1, 9, z, z);
                    put(m, stair(STEP, Direction.EAST, Half.BOTTOM), x + dx, 10, z);
                }
                if (z == z0) {
                    walls(m, x, x, corner ? 5 : 1, 9, z + dz, z + dz);
                    put(m, stair(STEP, Direction.SOUTH, Half.BOTTOM), x, 10, z + dz);
                }
            }
        }
        for (final int y : new int[]{2, 8}) {                             // slits on the way up
            windowX(m, -7, y, 1, z0, pane());
            windowZ(m, x0, y, 1, -10, pane());
        }
        // The belfry: an open pointed arch on every side.
        for (int y = 13; y <= 16; y++) {
            for (int d = -1; d <= 1; d++) {
                if (y < 16 || d == 0) {
                    clear(m, -7 + d, y, z0, -7 + d, y, z1, x0, y, -10 + d, x1, y, -10 + d);
                }
            }
        }
        for (final int z : new int[]{z0, z1}) {
            put(m, stair(STEP, Direction.WEST, Half.TOP), -8, 16, z);
            put(m, stair(STEP, Direction.EAST, Half.TOP), -6, 16, z);
            put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), -8, 13, z, -7, 13, z, -6, 13, z);
        }
        for (final int x : new int[]{x0, x1}) {
            put(m, stair(STEP, Direction.NORTH, Half.TOP), x, 16, -11);
            put(m, stair(STEP, Direction.SOUTH, Half.TOP), x, 16, -9);
            put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), x, 13, -11, x, 13, -10, x, 13, -9);
        }
        hipRoofCourse(m, STEP, x0 - 1, x1 + 1, z0 - 1, z1 + 1, 17, Half.TOP);
        stairsUp(m);
        // Doors: from the nave, to the organ loft, to the gallery.
        for (int y = 1; y <= 2; y++) {
            clear(m, x1, y, -9, x1, y + LOFT, -9, -6, y + LOFT, z1);
        }
        put(m, stair(STEP, Direction.NORTH, Half.TOP), x1, 3, -9, x1, 9, -9);
        put(m, stair(STEP, Direction.WEST, Half.TOP), -6, 9, z1);
        put(m, Blocks.COBWEB.defaultBlockState(), -9, 11, -8, -5, 5, -12);
    }

    /** One turn round the wall from the ground to the belfry, clockwise, with a landing in every corner. */
    private static void stairsUp(Map<BlockPos, BlockState> m) {
        final int[][] steps = {{-6, 1, -8}, {-7, 2, -8}, {-8, 3, -8}, {-9, 4, -9}, {-9, 5, -10}, {-9, 6, -11},
                {-8, 7, -12}, {-7, 8, -12}, {-6, 9, -12}, {-5, 10, -11}, {-5, 11, -10}, {-5, 12, -9}};
        final Direction[] up = {Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH};
        for (int i = 0; i < steps.length; i++) {
            step(m, steps[i][0], steps[i][1], steps[i][2], stair(STEP, up[i / 3], Half.BOTTOM));
            if (i % 6 != 0 && i / 3 != 0) {
                put(m, stair(STEP, up[i / 3].getOpposite(), Half.TOP), steps[i][0], steps[i][1] - 1, steps[i][2]);
            }
        }
        step(m, -9, 3, -8, Blocks.STONE_BRICKS.defaultBlockState());
        step(m, -5, 9, -12, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, -9, -9, 1, 2, -8, -8, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, -8, -8, 1, 2, -8, -8, Blocks.STONE_BRICKS.defaultBlockState());
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), -7, 1, -8);
        put(m, Blocks.DARK_OAK_FENCE.defaultBlockState(), -8, 7, -9, -8, 7, -10, -7, 7, -8,
                -6, 13, -11, -6, 13, -10, -7, 13, -12);
    }

    private static void step(Map<BlockPos, BlockState> m, int x, int y, int z, BlockState state) {
        clear(m, x, y + 1, z, x, y + 2, z, x, y + 3, z);
        put(m, state, x, y, z);
    }

    /** The great bell: weathered copper round a real bell, which is its clapper. */
    private static void greatBell(Map<BlockPos, BlockState> m) {
        put(m, waterCauldron(3), -7, 1, -10);                             // the font below, the rope in between
        put(m, chain(), -7, 11, -10, -7, 10, -10, -7, 9, -10);
        fill(m, -9, -5, 17, 17, -10, -10, along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        put(m, Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState(), -7, 16, -10);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    final Direction in = dx < 0 ? Direction.EAST : dx > 0 ? Direction.WEST : dz < 0 ? Direction.SOUTH : Direction.NORTH;
                    put(m, stair(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, in, Half.BOTTOM), -7 + dx, 15, -10 + dz);
                }
            }
        }
        hipRoofCourse(m, Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, -8, -6, -11, -9, 15, Half.BOTTOM);
        put(m, Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState(), -7, 15, -10);
        put(m, Blocks.BELL.defaultBlockState().setValue(BlockStateProperties.BELL_ATTACHMENT, BellAttachType.CEILING), -7, 14, -10);
    }

    /** What is left of the spire: four pinnacles, and one side of slate standing like a broken tooth. */
    private static void spire(Map<BlockPos, BlockState> m) {
        greatBell(m);
        loftFloor(m);
        final int cx = -7, cz = -10;
        for (final int dx : new int[]{-3, 3}) {
            for (final int dz : new int[]{-3, 3}) {
                pinnacle(m, cx + dx, 18, cz + dz, dx < 0 || dz < 0 ? 2 : 1);
            }
        }
        final int[][] half = {{3, 2}, {2}, {2}, {2, 1}, {1}, {1}};
        for (int i = 0; i < half.length; i++) {
            for (final int h : half[i]) {
                for (int dx = -h; dx <= h; dx++) {
                    for (int dz = -h; dz <= h; dz++) {
                        final boolean corner = Math.abs(dx) == h && Math.abs(dz) == h;
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != h || corner && h > 1
                                || dx + dz > 2.4 - i * 1.15 + scatter(dx, i, dz, 2) * 0.9) {
                            continue;                                     // eight-sided, and broken off towards the nave
                        }
                        put(m, h == 3 || h == 2 && i == 3 ? hipRoofStair(SLATE, cx + dx, cz + dz, cx - h, cx + h, cz - h, cz + h)
                                : slate(cx + dx, 18 + i, cz + dz), cx + dx, 18 + i, cz + dz);
                    }
                }
            }
        }
        fill(m, cx, cx, 18, 21, cz, cz, Blocks.DARK_OAK_LOG.defaultBlockState());
        put(m, Blocks.DARK_OAK_FENCE.defaultBlockState(), cx, 22, cz, cx, 23, cz, cx + 1, 19, cz, cx, 19, cz + 1, cx + 2, 18, cz, cx, 18, cz + 2, cx + 1, 18, cz, cx, 18, cz + 1);
    }

    /** The boards over the bell. */
    private static void loftFloor(Map<BlockPos, BlockState> m) {
        for (int x = -9; x <= -5; x++) {
            for (int z = -12; z <= -8; z++) {
                if (z != -10) {
                    put(m, topSlab(Blocks.DARK_OAK_SLAB), x, 17, z);
                }
            }
        }
    }

    private static void pinnacle(Map<BlockPos, BlockState> m, int x, int y, int z, int high) {
        put(m, key(), x, y, z);
        fill(m, x, x, y + 1, y + high, z, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
    }

    /** The spire is gone; three of the four arches that carried it still hold up its foot. A ladder leads to the lookout under them. */
    private static void crown(Map<BlockPos, BlockState> m) {
        greatBell(m);
        loftFloor(m);
        final int cx = -7, cz = -10;
        for (int a = -3; a <= 3; a++) {
            for (final int s : new int[]{-3, 3}) {
                if (Math.abs(a) == 3) {
                    pinnacle(m, cx + a, 18, cz + s, a > 0 && s > 0 ? 1 : 3);
                } else if (a != 0) {
                    put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), cx + a, 18, cz + s, cx + s, 18, cz + a);
                }
            }
        }
        for (final Direction out : Direction.Plane.HORIZONTAL) {
            final int dx = out.getStepX();
            final int dz = out.getStepZ();
            put(m, key(), cx + 3 * dx, 18, cz + 3 * dz);
            for (int i = 0; i < (out == Direction.EAST ? 1 : 3); i++) {
                put(m, stair(STEP, out.getOpposite(), Half.BOTTOM), cx + (3 - i) * dx, 19 + i, cz + (3 - i) * dz);
                if (i < 2) {
                    put(m, stair(STEP, out, Half.TOP), cx + (2 - i) * dx, 19 + i, cz + (2 - i) * dz);
                }
            }
        }
        put(m, key(), cx, 21, cz);
        put(m, Blocks.POLISHED_ANDESITE.defaultBlockState(), cx, 22, cz);
        put(m, slate(cx, 23, cz), cx, 23, cz);
        put(m, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), cx, 20, cz);
        clear(m, -9, 17, -8);
        fill(m, -9, -9, 13, 17, -8, -8, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        put(m, Blocks.BARREL.defaultBlockState(), -5, 18, -12);
        put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false), -8, 18, -12);
    }

    /** The bell went the same way as the spire: through two floors, down to the font. The top of the tower went with it. */
    private static void fallenBell(Map<BlockPos, BlockState> m) {
        for (int x = -11; x <= -3; x++) {
            for (int z = -14; z <= -6; z++) {
                for (int y = 13; y <= 17; y++) {
                    if ((x < -3 || y == 17) && y > 17.6 - (x + z + 23) * 0.42 + (scatter(x, y / 2, z, 3) - 1) * 0.5) {
                        clear(m, x, y, z);
                    }
                }
            }
        }
        pinnacle(m, -10, 18, -13, 2);
        for (int x = -8; x <= -6; x++) {
            clear(m, x, LOFT, -10, x, LOFT, -9, x, WALL, -11, x, WALL, -10, x, WALL, -9);
        }
        clear(m, -8, 7, -9, -8, 7, -10, -6, 13, -11, -6, 13, -10);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), -8, WALL, -11);
        put(m, stair(STEP, Direction.EAST, Half.TOP), -6, LOFT, -10);
        final Block copper = Blocks.WAXED_WEATHERED_CUT_COPPER;
        fill(m, -8, -6, 1, 1, -11, -9, copper.defaultBlockState());
        for (int y = 2; y <= 3; y++) {
            hipRoofCourse(m, Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, -8, -6, -11, -9, y, y == 2 ? Half.TOP : Half.BOTTOM);
            put(m, copper.defaultBlockState(), -7, y, -10);
        }
        put(m, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB.defaultBlockState(), -7, 4, -10);
        clear(m, -6, 3, -9);
        put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.X), -8, 1, -12, -7, 1, -12);
        put(m, waterCauldron(2), -9, 1, -11);
        put(m, debris(-5, 1, -12), -5, 1, -12);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), -6, 1, -12, -9, 1, -10);
        put(m, debris(-9, 13, -12), -9, 13, -12);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), -8, 13, -12, -9, 13, -11);
    }

    private static BlockState slate(int x, int y, int z) {
        return scatter(x, y, z, 5) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
    }

    // ------------------------------------------------------------------------------------------------- inside the church

    /** The organ loft over the entrance: two towers of pipes beside the rose window, and what the last organist left. */
    private static void loft(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        fill(m, -3, 3, LOFT, LOFT, -10, -8, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        fill(m, -3, 3, 5, 5, -8, -8, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.TOP));
        put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.Z), -3, 5, -9, 3, 5, -9, -3, 5, -10, 3, 5, -10);
        fill(m, -3, 3, 7, 7, -8, -8, Blocks.DARK_OAK_FENCE.defaultBlockState());
        for (final int side : new int[]{-1, 1}) {
            put(m, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3 * side, 7, -10, 2 * side, 7, -10);
            fill(m, 3 * side, 3 * side, 8, side < 0 ? 13 : 11, -10, -10, Blocks.SANDSTONE_WALL.defaultBlockState());
            put(m, Blocks.SANDSTONE_WALL.defaultBlockState(), 2 * side, 8, -10);
        }
        put(m, Blocks.NOTE_BLOCK.defaultBlockState(), 0, 7, -10);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.TOP), -1, 7, -10);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.TOP), 1, 7, -10);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), 0, 7, -9);
        put(m, candles(Blocks.CANDLE, 2).setValue(BlockStateProperties.LIT, false), 0, 8, -10);
        // The way through to the east gallery, as far as it still goes.
        clear(m, 4, 7, -9, 4, 8, -9);
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 5, 7, -10);
        bes.put(new BlockPos(5, 7, -10), lootChest("skyseed:chests/ruined_chapel"));
    }

    /** The choir: two steps up, stalls along the walls, the altar under a soul light, the reliquary before it. */
    private static void altar(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int z = CROSS_S; z <= 12; z++) {
            for (int x = -3; x <= 3; x++) {
                if (!apse(x, z)) {
                    put(m, z == CROSS_S ? stair(STEP, Direction.SOUTH, Half.BOTTOM) : Math.abs(x) <= 1 ? band() : stone(x, 9, z), x, 1, z);
                }
            }
        }
        fill(m, -2, 2, 2, 2, 11, 11, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, -1, 1, 2, 2, 10, 10, stair(STEP, Direction.SOUTH, Half.BOTTOM));
        put(m, stair(STEP, Direction.EAST, Half.BOTTOM), -2, 2, 10);
        put(m, stair(STEP, Direction.WEST, Half.BOTTOM), 2, 2, 10);
        fill(m, -1, 1, 2, 2, 12, 12, Blocks.STONE_BRICKS.defaultBlockState());
        put(m, key(), 0, 3, 12);
        put(m, stair(STEP, Direction.EAST, Half.TOP), -1, 3, 12);
        put(m, stair(STEP, Direction.WEST, Half.TOP), 1, 3, 12);
        put(m, candles(Blocks.CANDLE, 3).setValue(BlockStateProperties.LIT, false), -1, 4, 12);
        put(m, candles(Blocks.CANDLE, 1), 0, 4, 12);
        put(m, candles(Blocks.CANDLE, 2).setValue(BlockStateProperties.LIT, false), 1, 4, 12);
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 0, 3, 11);
        bes.put(new BlockPos(0, 3, 11), lootChest("skyseed:chests/ruined_chapel"));
        for (final int side : new int[]{-1, 1}) {
            for (int z = 8; z <= 9; z++) {
                put(m, stair(Blocks.DARK_OAK_STAIRS, east(side), Half.BOTTOM), 3 * side, 2, z);
            }
            put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), 3 * side, 2, 10);
            put(m, candles(Blocks.CANDLE, side < 0 ? 2 : 3).setValue(BlockStateProperties.LIT, side < 0), 3 * side, 3, 10);
        }
        clear(m, 3, 3, 10);
        put(m, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), -2, 2, 8);
        fill(m, 0, 0, 12, 15, 7, 7, chain());
        put(m, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, 11, 7);
    }

    /** Pews, a worn carpet, the stairs down to the crypt with their railing. */
    private static void nave(Map<BlockPos, BlockState> m) {
        for (final int z : new int[]{-10, -9, -1, 1, 2, 3, 5, 6}) {
            put(m, Blocks.RED_CARPET.defaultBlockState(), 0, 1, z);
        }
        for (final int[] pew : new int[][]{{-3, -7}, {-3, -5}, {-2, -5}, {-3, -3}, {-2, -3}, {-3, -1}, {-2, -1}, {2, -1}, {3, -1}}) {
            put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), pew[0], 1, pew[1]);
        }
        // Down to the crypt from the west arm, two wide.
        for (int i = 0; i < 6; i++) {
            for (int z = 5; z <= 6; z++) {
                for (int y = -i + 1; y <= Math.min(-i + 3, 0); y++) {
                    put(m, Blocks.AIR.defaultBlockState(), -9 + i, y, z);
                }
                put(m, stair(STEP, Direction.WEST, Half.BOTTOM), -9 + i, -i, z);
            }
        }
        fill(m, -8, -5, 1, 1, 4, 4, Blocks.STONE_BRICK_WALL.defaultBlockState());
        fill(m, -5, -5, 1, 1, 5, 6, Blocks.STONE_BRICK_WALL.defaultBlockState());
        put(m, Blocks.LANTERN.defaultBlockState(), -5, 2, 4);
    }

    // ------------------------------------------------------------------------------------------------------- the crypt

    /** Low vaults under the nave: tombs in the walls, a founder's grave under the altar, and a bone room that isn't empty. */
    private static void crypt(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        hall(m, -3, 3, -7, 11);
        for (final int side : new int[]{-1, 1}) {
            for (final int z : new int[]{-1, 3, 7}) {
                walls(m, 2 * side, 2 * side, CRYPT + 1, -2, z, z);
                put(m, key(), 2 * side, -2, z);
                put(m, stair(STEP, Direction.SOUTH, Half.TOP), 2 * side, -1, z - 1);
                put(m, stair(STEP, Direction.NORTH, Half.TOP), 2 * side, -1, z + 1);
                put(m, stair(STEP, east(side), Half.TOP), side, -1, z);
                put(m, stair(STEP, east(-side), Half.TOP), 3 * side, -1, z);
                put(m, stone(2 * side, -1, z), 2 * side, -1, z);
            }
            for (final int z : new int[]{1, 5, 9}) {
                if (side < 0 && z == 5) {
                    continue;                                             // the stairs come in here
                }
                tomb(m, side, z);
            }
        }
        // The founder lies under the altar.
        fill(m, -1, 1, CRYPT + 1, CRYPT + 1, 10, 11, Blocks.POLISHED_ANDESITE.defaultBlockState());
        fill(m, -1, 1, CRYPT + 1, CRYPT + 1, 9, 9, stair(STEP, Direction.SOUTH, Half.BOTTOM));
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 0, CRYPT + 2, 11);
        bes.put(new BlockPos(0, CRYPT + 2, 11), lootChest("skyseed:chests/ruined_chapel"));
        put(m, stair(STEP, Direction.EAST, Half.TOP), -1, CRYPT + 2, 11);
        put(m, stair(STEP, Direction.WEST, Half.TOP), 1, CRYPT + 2, 11);
        put(m, candles(Blocks.CANDLE, 3), -1, CRYPT + 3, 11);
        put(m, skull(Blocks.SKELETON_SKULL, Direction.NORTH), 1, CRYPT + 3, 11);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, -1, 5);
        // A side room, behind a low door in the west wall.
        hall(m, -8, -5, -4, 0);
        fill(m, -4, -4, CRYPT + 1, CRYPT + 2, -2, -2, Blocks.AIR.defaultBlockState());
        put(m, Blocks.COBWEB.defaultBlockState(), -5, -2, -4, -8, -2, 0, 3, -2, 2, -3, -2, 8);
    }

    /** What is in the side room of the crypt. */
    private static void vault(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Vault vault) {
        switch (vault) {
            case BONES -> bones(m, bes);
            case TREASURE -> treasure(m, bes);
            case HIDEOUT -> hideout(m);
        }
    }

    private static void bones(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int z = -4; z <= 0; z++) {
            put(m, along(Blocks.BONE_BLOCK, Direction.Axis.X), -8, CRYPT + 1, z);
            if (z != -2) {
                put(m, along(Blocks.BONE_BLOCK, Direction.Axis.X), -8, CRYPT + 2, z);
            }
        }
        put(m, skull(Blocks.SKELETON_SKULL, Direction.EAST), -8, CRYPT + 2, -2);
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.Z), -7, CRYPT + 1, -4, -5, CRYPT + 1, 0);
        put(m, Blocks.SPAWNER.defaultBlockState(), -6, CRYPT + 1, -2);
        bes.put(new BlockPos(-6, CRYPT + 1, -2), mobSpawner("minecraft:skeleton"));
    }

    /** The church silver lay behind bars; the thieves missed a chest and a dish. */
    private static void treasure(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int z = -4; z <= 0; z++) {
            if (z != -2) { // joined up here: the pass that does it on the island doesn't look this deep
                fill(m, -6, -6, CRYPT + 1, z == -1 ? CRYPT + 2 : -2, z, z, Blocks.IRON_BARS.defaultBlockState()
                        .setValue(BlockStateProperties.NORTH, z != -1).setValue(BlockStateProperties.SOUTH, z != -3));
            }
            put(m, band(), -8, CRYPT + 1, z);
        }
        put(m, key(), -8, CRYPT + 1, -2);
        put(m, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), -8, CRYPT + 2, -2);
        bes.put(new BlockPos(-8, CRYPT + 2, -2), lootChest("skyseed:chests/ruined_chapel"));
        put(m, Blocks.DECORATED_POT.defaultBlockState(), -8, CRYPT + 2, -4, -7, CRYPT + 1, 0, -5, CRYPT + 1, -4);
        put(m, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.defaultBlockState(), -8, CRYPT + 2, -3);
        put(m, candles(Blocks.CANDLE, 4), -8, CRYPT + 2, -1);
        put(m, Blocks.BARREL.defaultBlockState(), -8, CRYPT + 2, 0);
        put(m, topSlab(Blocks.STONE_BRICK_SLAB), -8, CRYPT + 4, -4, -8, CRYPT + 4, -3);
    }

    /** Somebody lived here after the church was given up, and did not leave. */
    private static void hideout(Map<BlockPos, BlockState> m) {
        final BlockState bed = Blocks.GRAY_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        put(m, bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD), -8, CRYPT + 1, -4);
        put(m, bed.setValue(BlockStateProperties.BED_PART, BedPart.FOOT), -8, CRYPT + 1, -3);
        put(m, Blocks.BOOKSHELF.defaultBlockState(), -8, CRYPT + 1, 0, -8, CRYPT + 2, 0, -8, CRYPT + 1, -1);
        put(m, candles(Blocks.CANDLE, 2), -8, CRYPT + 2, -1);
        put(m, topSlab(Blocks.DARK_OAK_SLAB), -7, CRYPT + 1, 0, -6, CRYPT + 1, 0);
        put(m, Blocks.BREWING_STAND.defaultBlockState(), -7, CRYPT + 2, 0);
        put(m, Blocks.POTTED_DEAD_BUSH.defaultBlockState(), -6, CRYPT + 2, 0);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), -7, CRYPT + 1, -1);
        put(m, waterCauldron(1), -5, CRYPT + 1, -4);
        put(m, Blocks.BROWN_CARPET.defaultBlockState(), -7, CRYPT + 1, -3, -6, CRYPT + 1, -3);
        put(m, skull(Blocks.SKELETON_SKULL, Direction.SOUTH), -7, CRYPT + 1, -4);
    }

    /** A walled room under the ground, its air included. */
    private static void hall(Map<BlockPos, BlockState> m, int x0, int x1, int z0, int z1) {
        for (int x = x0 - 1; x <= x1 + 1; x++) {
            for (int z = z0 - 1; z <= z1 + 1; z++) {
                final boolean wall = x < x0 || x > x1 || z < z0 || z > z1;
                for (int y = CRYPT; y <= -1; y++) {
                    final BlockPos p = new BlockPos(x, y, z);
                    if (y == CRYPT) {
                        m.put(p, scatter(x, y, z, 4) == 0 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState());
                    } else if (wall) {
                        m.putIfAbsent(p, stone(x, y, z));
                    } else {
                        m.put(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    /** A grave in the wall, three long, under a low arch. */
    private static void tomb(Map<BlockPos, BlockState> m, int side, int z) {
        final int x = 4 * side;
        walls(m, 5 * side, 5 * side, CRYPT, -1, z - 1, z + 1);
        for (int dz = -1; dz <= 1; dz++) {
            put(m, Blocks.POLISHED_ANDESITE.defaultBlockState(), x, CRYPT + 1, z + dz);
            put(m, Blocks.AIR.defaultBlockState(), x, CRYPT + 2, z + dz, x, CRYPT + 3, z + dz);
        }
        put(m, stair(STEP, Direction.NORTH, Half.TOP), x, CRYPT + 3, z - 1);
        put(m, stair(STEP, Direction.SOUTH, Half.TOP), x, CRYPT + 3, z + 1);
        put(m, skull(Blocks.SKELETON_SKULL, east(-side)), x, CRYPT + 2, z - 1);
        put(m, candles(Blocks.CANDLE, 1 + Math.floorMod(z + side, 3)).setValue(BlockStateProperties.LIT, (z + side) % 4 == 0), x, CRYPT + 2, z + 1);
    }

    // ---------------------------------------------------------------------------------------- what came down, what grew

    /** The hole in the nave with the point of the spire in it, and the heap of the wall that lies across it. */
    private static void rubble(Map<BlockPos, BlockState> m) {
        // How high the rubble lies: a slope from the aisle down to the floor of the crypt.
        for (int x = -2; x <= 11; x++) {
            for (int z = -9; z <= 0; z++) {
                final double d = Math.hypot((x - 5.5) * 0.8, z + 4.8);
                final int top = (int) Math.round(2.6 - d * 1.15);
                final boolean hole = hole(x, z);
                if (hole) {
                    put(m, Blocks.AIR.defaultBlockState(), x, 0, z, x, -1, z);
                    for (int y = CRYPT + 1; y <= -1; y++) {
                        if (y <= pile(x, z)) {
                            put(m, debris(x, y, z), x, y, z);
                        } else {
                            put(m, Blocks.AIR.defaultBlockState(), x, y, z);
                        }
                    }
                    if (pile(x, z) == 0) {
                        put(m, debris(x, 0, z), x, 0, z);
                    }
                } else if (x >= 4) {
                    for (int y = 1; y <= top; y++) {
                        m.putIfAbsent(new BlockPos(x, y, z), debris(x, y, z));
                    }
                }
            }
        }
        needle(m);
    }

    private static boolean hole(int x, int z) {
        final double a = (x - 1.9) / 2.6;
        final double b = (z + 4.4) / 2.7;
        return x <= 3 && a * a + b * b <= 1.02;
    }

    /** The height of the heap under the hole: level with the floor in the east, down to the crypt in the south-west. */
    private static int pile(int x, int z) {
        return Math.max(CRYPT, Math.min(0, (int) Math.round(-0.4 - (3 - x) * 1.05 - (z + 6) * 0.75)));
    }

    private static BlockState debris(int x, int y, int z) {
        return switch (scatter(x, y, z, 7)) {
            case 0, 1 -> Blocks.COBBLESTONE.defaultBlockState();
            case 2 -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case 3 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            case 4 -> Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState();
            case 5 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    /** The point of the spire, head down in the hole. */
    private static void needle(Map<BlockPos, BlockState> m) {
        for (int t = 0; t <= 8; t++) {                                    // every course one higher and one further back
            final int y = CRYPT + 1 + t;
            final int z = -2 - Math.max(0, t - 1);
            final int r = t < 2 ? 0 : 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (t < 5 && Math.abs(dx) + Math.abs(dz) == 2 || t >= 7 && dx == 0 && dz == 0
                            || t == 8 && (dz != 0 || dx == 0)) {
                        continue;
                    }
                    put(m, dz == 1 && t > 4 ? stair(SLATE, Direction.NORTH, Half.BOTTOM) : slate(1 + dx, y, z + dz), 1 + dx, y, z + dz);
                }
            }
        }
        put(m, Blocks.DARK_OAK_LOG.defaultBlockState(), 1, 2, -8);
    }

    /** An azalea that took root where the wall fell, and vines and moss. */
    private static void green(Map<BlockPos, BlockState> m) {
        put(m, Blocks.ROOTED_DIRT.defaultBlockState(), 9, 0, -4, 9, 1, -4, 8, 0, -4, 9, 0, -5);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.X), 8, 1, -4);
        fill(m, 9, 9, 2, 4, -4, -4, Blocks.OAK_LOG.defaultBlockState());
        fill(m, 8, 8, 4, 6, -4, -4, Blocks.OAK_LOG.defaultBlockState());
        put(m, along(Blocks.OAK_LOG, Direction.Axis.Z), 9, 5, -5, 9, 5, -6);
        crown(m, 7, 8, -3, 3.1);
        crown(m, 9, 6, -7, 2.3);
        crown(m, 9, 7, -2, 2.2);
    }

    /** One rounded, ragged mass of leaves. */
    private static void crown(Map<BlockPos, BlockState> m, int x, int y, int z, double r) {
        final BlockState leaves = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        final BlockState flowers = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    final double d = Math.sqrt(dx * dx + dz * dz + dy * dy * (dy < 0 ? 4.5 : 2.2));
                    if (d <= r - 0.35 + 0.3 * scatter(x + dx, y + dy, z + dz, 4)) {
                        m.putIfAbsent(new BlockPos(x + dx, y + dy, z + dz), scatter(x + dx, y + dy, z + dz, 3) == 0 ? flowers : leaves);
                    }
                }
            }
        }
    }

    /** A few graves between the transept and the choir. */
    private static void yard(Map<BlockPos, BlockState> m, Yard yard) {
        final int[][] graves = {{-7, 10}, {-9, 10}, {-11, 9}, {7, 10}, {9, 9}, {-12, -1}, {-12, -4}};
        for (int i = yard == Yard.GARDEN ? 3 : 0; i < graves.length; i++) {
            final int x = graves[i][0];
            final int z = graves[i][1];
            put(m, (i % 3 == 1 ? Blocks.MOSS_BLOCK : Blocks.COARSE_DIRT).defaultBlockState(), x, 0, z, x, 0, z - 1);
            put(m, Blocks.COARSE_DIRT.defaultBlockState(), x, 0, z + 1);
            put(m, (i % 2 == 0 ? Blocks.MOSSY_STONE_BRICK_WALL : Blocks.STONE_BRICK_WALL).defaultBlockState(), x, 1, z + 1);
            if (i % 3 == 0) {
                put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), x, 2, z + 1);
            }
        }
        put(m, Blocks.POPPY.defaultBlockState(), -12, 1, -1);
        switch (yard) {
            case GRAVES -> {
                put(m, Blocks.POPPY.defaultBlockState(), -7, 1, 10);
                put(m, Blocks.FERN.defaultBlockState(), -9, 1, 10);
                put(m, candles(Blocks.CANDLE, 1), -11, 1, 9);
            }
            case OPEN_GRAVE -> openGrave(m);
            case GARDEN -> garden(m);
        }
        for (final int[] p : new int[][]{{-1, -13}, {0, -13}, {1, -13}, {0, -14}, {-1, -14}}) {
            put(m, Blocks.GRAVEL.defaultBlockState(), p[0], 0, p[1]);
        }
    }

    /** One of the graves is open, and what was in it isn't. A dead tree with a lantern stands over it. */
    private static void openGrave(Map<BlockPos, BlockState> m) {
        for (int z = 8; z <= 11; z++) {
            for (int x = -8; x <= -6; x++) {
                put(m, Blocks.COARSE_DIRT.defaultBlockState(), x, -2, z);
                put(m, x == -7 && (z == 9 || z == 10) ? Blocks.AIR.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState(), x, -1, z);
            }
        }
        put(m, Blocks.AIR.defaultBlockState(), -7, 0, 9, -7, 0, 10);
        put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.Z), -7, -2, 9, -7, -2, 10);
        put(m, skull(Blocks.SKELETON_SKULL, Direction.NORTH), -7, -1, 10);
        put(m, Blocks.COARSE_DIRT.defaultBlockState(), -6, 1, 9, -6, 1, 10, -6, 0, 9, -6, 0, 10);
        put(m, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState(), -8, 1, 10, -8, 1, 9);
        put(m, Blocks.FERN.defaultBlockState(), -9, 1, 9);
        fill(m, -10, -10, -1, 5, 10, 10, Blocks.DARK_OAK_LOG.defaultBlockState());
        put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.X), -9, 5, 10);
        put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.Z), -10, 4, 11);
        put(m, Blocks.DARK_OAK_FENCE.defaultBlockState(), -8, 5, 10, -8, 6, 10, -7, 6, 10, -7, 7, 10, -10, 6, 10, -10, 7, 10, -10, 7, 9, -10, 8, 9,
                -10, 4, 12, -10, 5, 12, -11, 3, 10, -11, 4, 10, -11, 5, 10);
        put(m, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), -8, 4, 10);
    }

    /** The herb garden of the priests, gone wild: two paths that cross at a basin, and four beds. */
    private static void garden(Map<BlockPos, BlockState> m) {
        for (int z = 9; z <= 11; z++) {
            for (int x = -10; x <= -6; x++) {
                put(m, (x == -8 || z == 10 ? Blocks.GRAVEL : scatter(x, 0, z, 3) == 0 ? Blocks.ROOTED_DIRT : Blocks.COARSE_DIRT).defaultBlockState(), x, 0, z);
            }
        }
        put(m, key(), -8, 0, 10);
        put(m, waterCauldron(3), -8, 1, 10);
        final BlockState berries = Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(BlockStateProperties.AGE_3, 3);
        put(m, Blocks.PUMPKIN.defaultBlockState(), -10, 1, 9, -9, 1, 11);
        put(m, berries, -9, 1, 9, -7, 1, 11);
        put(m, Blocks.FERN.defaultBlockState(), -10, 1, 11);
        put(m, Blocks.ALLIUM.defaultBlockState(), -7, 1, 9);
        put(m, Blocks.FLOWERING_AZALEA.defaultBlockState(), -6, 1, 9);
        put(m, Blocks.COMPOSTER.defaultBlockState(), -6, 1, 11);
        put(m, Blocks.ROOTED_DIRT.defaultBlockState(), -11, 0, 9, -11, 0, 10); // a bit of hedge
        put(m, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), -11, 1, 9);
        put(m, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), -11, 1, 10, -11, 2, 9);
        put(m, stair(STEP, Direction.EAST, Half.BOTTOM), -5, 1, 9, -5, 1, 10);
    }

    /** What stands in the ruin of the east arm. */
    private static void arm(Map<BlockPos, BlockState> m, Arm arm) {
        switch (arm) {
            case STUMP -> smallBell(m);
            case GABLE -> gable(m);
            case MASONS -> masons(m);
        }
    }

    private static void smallBell(Map<BlockPos, BlockState> m) {
        // A smaller bell that came down with the spire, on its side in the east arm.
        final Block copper = Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS;
        put(m, stair(copper, Direction.SOUTH, Half.TOP), 7, 1, 3, 8, 1, 3);
        put(m, stair(copper, Direction.NORTH, Half.TOP), 7, 1, 5, 8, 1, 5);
        put(m, Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState(), 7, 1, 4, 7, 2, 4);
        put(m, stair(copper, Direction.SOUTH, Half.BOTTOM), 7, 2, 3, 8, 2, 3);
        put(m, stair(copper, Direction.NORTH, Half.BOTTOM), 7, 2, 5, 8, 2, 5);
        put(m, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB.defaultBlockState(), 7, 3, 4, 8, 3, 4);
        put(m, chain().setValue(BlockStateProperties.AXIS, Direction.Axis.X), 8, 1, 4);
    }

    /** The end wall alone, window and gable and all, with a wild garden where the floor was. */
    private static void gable(Map<BlockPos, BlockState> m) {
        for (int z = 2; z <= 6; z++) {                                    // coping
            final int top = WALL + 4 - Math.abs(z - 4);
            put(m, z == 4 ? Blocks.STONE_BRICK_SLAB.defaultBlockState() : stair(STEP, z < 4 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM), ARM, top, z);
        }
        pinnacle(m, ARM, 13, CROSS_N, 2);
        pinnacle(m, ARM, 13, CROSS_S, 2);
        final BlockState[] wild = {Blocks.POPPY.defaultBlockState(), Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.FERN.defaultBlockState(),
                Blocks.ALLIUM.defaultBlockState(), Blocks.FERN.defaultBlockState(), Blocks.AZALEA.defaultBlockState()};
        for (int x = 6; x <= 10; x++) {
            for (int z = 2; z <= 6; z++) {
                if (z != 4 && scatter(x, 0, z, 5) < 4) {
                    put(m, (scatter(x, 1, z, 3) == 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState(), x, 0, z);
                    if (x < 10 && scatter(x, 2, z, 4) > 0) {
                        put(m, wild[scatter(x, 3, z, wild.length)], x, 1, z);
                    }
                }
            }
        }
        // A saint without a head under the window.
        put(m, key(), 10, 1, 4);
        put(m, Blocks.POLISHED_ANDESITE.defaultBlockState(), 10, 2, 4);
        put(m, Blocks.ANDESITE_WALL.defaultBlockState(), 10, 3, 4);
        put(m, topSlab(Blocks.STONE_BRICK_SLAB), 10, 1, 3, 10, 1, 5);
        put(m, candles(Blocks.CANDLE, 3), 10, 2, 3);
        put(m, candles(Blocks.CANDLE, 1).setValue(BlockStateProperties.LIT, false), 10, 2, 5);
    }

    /** Somebody began to put the wall up again: a scaffold, a hoist with a stone still in it, a wooden arch for the window. */
    private static void masons(Map<BlockPos, BlockState> m) {
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        for (int x = 7; x <= ARM; x++) {
            put(m, brick, x, 5, CROSS_S, x, LOFT, CROSS_S);
            if (x > 8) {
                put(m, brick, x, 5, CROSS_N, x, LOFT, CROSS_N);
            }
        }
        for (int z = CROSS_N; z <= CROSS_S; z++) {
            put(m, brick, ARM, 5, z, ARM, LOFT, z);
        }
        put(m, brick, ARM, 7, 6, ARM, 7, CROSS_S, 10, 7, CROSS_S, ARM, 8, CROSS_S, ARM, 7, CROSS_N);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 9, 7, CROSS_S, 10, 7, CROSS_N);
        for (int y = 4; y <= LOFT; y++) {
            clear(m, ARM, y, 3, ARM, y, 4, ARM, y, 5);
        }
        final Block wood = Blocks.SPRUCE_PLANKS;
        fill(m, ARM, ARM, 4, 5, 4, 4, Blocks.SPRUCE_FENCE.defaultBlockState());
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP), ARM, 6, 3);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), ARM, 6, 5);
        put(m, wood.defaultBlockState(), ARM, 6, 4);
        // The scaffold, two floors of it.
        for (final int z : new int[]{2, 6}) {
            fill(m, 10, 10, 1, 3, z, z, Blocks.SPRUCE_FENCE.defaultBlockState());
            fill(m, 10, 10, 5, 7, z, z, Blocks.SPRUCE_FENCE.defaultBlockState());
        }
        fill(m, 9, 9, 1, 3, 6, 6, Blocks.SPRUCE_FENCE.defaultBlockState());
        fill(m, 9, 10, 4, 4, 2, 6, topSlab(Blocks.SPRUCE_SLAB));
        fill(m, 9, 10, 8, 8, 2, 6, topSlab(Blocks.SPRUCE_SLAB));
        clear(m, 9, 8, 6);
        fill(m, 9, 9, 1, 9, 2, 2, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        fill(m, 9, 9, 1, 8, 3, 3, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        // The hoist.
        fill(m, 10, 10, 9, 12, 4, 4, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        fill(m, 7, 9, 12, 12, 4, 4, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), 9, 11, 4);
        fill(m, 7, 7, 8, 11, 4, 4, chain());
        put(m, band(), 7, 7, 4);
        // What they left lying about.
        put(m, brick, 6, 1, 6, 6, 1, 5, 7, 1, 6, 6, 2, 6);
        put(m, band(), 8, 1, 6);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 7, 2, 6);
        put(m, Blocks.STONECUTTER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 7, 1, 2);
        put(m, Blocks.BARREL.defaultBlockState(), 10, 5, 5);
        put(m, brick, 10, 9, 6);
    }

    /** Small things that make it worth walking round: a confessional, a balcony, a bell that fell, a desk under the ropes. */
    private static void details(Map<BlockPos, BlockState> m) {
        // A confessional in the west aisle.
        final BlockState oak = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        fill(m, -6, -6, 1, 3, -2, -2, oak);
        fill(m, -6, -6, 1, 3, 0, 0, oak);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), -6, 1, -1);
        put(m, topSlab(Blocks.DARK_OAK_SLAB), -6, 3, -1);
        put(m, Blocks.COBWEB.defaultBlockState(), -6, 2, -1);
        // From the gallery through the wall to a balcony over the west arm.
        clear(m, -6, 7, CROSS_N, -6, 8, CROSS_N);
        put(m, stair(STEP, Direction.WEST, Half.TOP), -6, 9, CROSS_N);
        fill(m, -7, -5, LOFT, LOFT, 2, 2, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, -7, -5, LOFT, LOFT, 3, 3, topSlab(Blocks.STONE_BRICK_SLAB));
        fill(m, -7, -5, 5, 5, 2, 2, stair(STEP, Direction.NORTH, Half.TOP));
        fill(m, -7, -5, 7, 7, 3, 3, Blocks.STONE_BRICK_WALL.defaultBlockState());
        put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), -7, 7, 2, -5, 7, 2);
        put(m, candles(Blocks.CANDLE, 2), -7, 8, 2);
        // The ringers' desk.
        put(m, Blocks.BOOKSHELF.defaultBlockState(), -5, 7, -8);
        put(m, topSlab(Blocks.DARK_OAK_SLAB), -5, 7, -12);
        // Green on the old stone.
        ivy(m, -11, 6, -11, Direction.EAST, 4);
        ivy(m, -12, 9, 6, Direction.EAST, 3);
        ivy(m, -12, 5, 2, Direction.EAST, 2);
        ivy(m, -5, 8, 8, Direction.EAST, 2);
        ivy(m, 3, 13, -12, Direction.SOUTH, 2);
        ivy(m, -4, 9, -12, Direction.SOUTH, 2);
        ivy(m, 6, 6, -12, Direction.SOUTH, 2);
        ivy(m, -9, 12, -14, Direction.SOUTH, 3);
        ivy(m, -8, 7, 8, Direction.NORTH, 4);
        ivy(m, 6, 8, 8, Direction.NORTH, 4);
        for (final int[] p : new int[][]{{-5, -4}, {-6, -5}, {-5, -2}, {-6, -1}}) {
            m.putIfAbsent(new BlockPos(p[0], 7, p[1]), Blocks.MOSS_CARPET.defaultBlockState());
        }
        put(m, Blocks.AZALEA.defaultBlockState(), 5, 1, -13, 9, 1, -8);
        put(m, Blocks.MOSS_BLOCK.defaultBlockState(), 5, 0, -13, 9, 0, -8, 6, 0, -5, 5, 0, -4, 7, 0, -3, 6, 0, -3);
        put(m, Blocks.FERN.defaultBlockState(), 4, 1, -13);
    }

    /** Ivy round a cell on the outside of a wall: longest in the middle, ragged at the edges, and only on whole blocks. */
    private static void ivy(Map<BlockPos, BlockState> m, int x, int y, int z, Direction wall, int wide) {
        for (int i = -wide; i <= wide; i++) {
            final int cx = wall.getAxis() == Direction.Axis.X ? x : x + i;
            final int cz = wall.getAxis() == Direction.Axis.X ? z + i : z;
            final int top = y - scatter(cx, y, cz, 3) - Math.abs(i) / 2;
            final int length = 2 + scatter(cx, 7, cz, 4) + (wide - Math.abs(i)) * 2;
            for (int cy = top; cy > Math.max(top - length, 0); cy--) {
                final BlockPos p = new BlockPos(cx, cy, cz);
                final BlockState behind = m.get(p.relative(wall));
                if (behind == null || !masonry(behind) || m.containsKey(p)) {
                    break;
                }
                m.put(p, vine(wall));
            }
        }
    }

    /** Stone under every outer wall, for islands that slope away from it. */
    private static void footing(Map<BlockPos, BlockState> m) {
        for (final BlockPos p : new ArrayList<>(m.keySet())) {
            if (p.getY() == 1 && !m.get(p).isAir() && masonry(m.get(p))) {
                final double d = Math.hypot(p.getX(), p.getZ());
                for (int y = 0; y >= (d > 14 ? -4 : d > 11 ? -2 : 0); y--) {
                    m.putIfAbsent(new BlockPos(p.getX(), y, p.getZ()), stone(p.getX(), y, p.getZ()));
                }
            }
        }
    }

    /** Whole blocks of the walls; tags are not loaded yet when a building is made, so it names them. */
    private static boolean masonry(BlockState state) {
        return state.is(Blocks.STONE_BRICKS) || state.is(Blocks.MOSSY_STONE_BRICKS) || state.is(Blocks.CRACKED_STONE_BRICKS)
                || state.is(Blocks.MOSSY_COBBLESTONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.POLISHED_ANDESITE);
    }
}
