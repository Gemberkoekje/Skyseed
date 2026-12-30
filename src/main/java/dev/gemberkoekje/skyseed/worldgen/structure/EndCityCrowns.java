package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.octagon;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.rim;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.util.function.BiPredicate;

/** What the End City's main tower ends in. The stair comes up in every one of them. */
final class EndCityCrowns {
    private EndCityCrowns() {}

    /** The stepped roof there always was, now with a room under it. */
    static Built ziggurat() {
        final Draft d = new Draft();
        d.lip(0, 10);
        d.course(STAIRS, 0, 10, 1, Half.BOTTOM);
        d.walls(1, 9, 1, 3, (side, i, y) -> i == 1 || i == 9 || i == 3 || i == 7 ? PILLAR
                : y == 2 && i != 5 ? PANE : y == 1 ? BRICK : PURPUR);
        for (final int side : new int[]{1, 9}) {        // a small dormer over every side
            d.set(5, 2, side, GLASS);
            d.set(side, 2, 5, GLASS);
        }
        d.course(STAIRS, 0, 10, 4, Half.TOP);
        d.course(STAIRS, 1, 9, 4, Half.BOTTOM);
        for (int k = 0; k <= 3; k++) {
            d.course(k % 2 == 0 ? STAIRS : BRICK_STAIRS, 1 + k, 9 - k, 4 + k, Half.BOTTOM);
        }
        d.set(5, 7, 5, PURPUR);
        d.fill(5, 5, 8, 10, 5, 5, PILLAR);
        d.rod(5, 11, 5);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            d.step(5 + side.getStepX(), 8, 5 + side.getStepZ(), side.getOpposite());
        }
        d.set(5, 6, 5, CHAIN);
        d.rod(5, 5, 5, Direction.DOWN);
        cornerRods(d, 1);
        // Somebody slept up here, on wool: a bed is no good in the End.
        d.set(2, 1, 8, DARK_WOOL);
        d.set(3, 1, 8, DARK_WOOL);
        d.set(4, 1, 8, WOOL);
        d.set(2, 1, 7, PILLAR);
        d.set(2, 2, 7, StructureParts.candles(Blocks.PURPLE_CANDLE, 1));
        d.set(8, 1, 8, Blocks.BARREL.defaultBlockState());
        d.set(8, 1, 7, BOOKS);
        d.fill(4, 6, 1, 1, 5, 6, DARK_CARPET);
        d.set(5, 1, 5, CARPET);
        d.seat();
        return d.built();
    }

    private static void cornerRods(Draft d, int y) {
        for (final int x : new int[]{0, 10}) {
            for (final int z : new int[]{0, 10}) {
                d.rod(x, y, z);
            }
        }
    }

    /** The observatory: a glass dome between ribs of purpur, with a great telescope. */
    static Built observatory() {
        final Draft d = new Draft();
        d.lip(0, 10);
        final int[][] rings = {{5, 7}, {5, 7}, {5, 7}, {5, 6}, {4, 6}, {3, 5}, {2, 3}};
        for (int k = 0; k < rings.length; k++) {
            final BiPredicate<Integer, Integer> now = octagon(rings[k][0], rings[k][1]);
            final BiPredicate<Integer, Integer> above = k + 1 < rings.length ? octagon(rings[k + 1][0], rings[k + 1][1]) : octagon(0, 0);
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    if (now.test(x, z) && (rim(now, x, z) || !above.test(x, z))) {
                        final boolean rib = x == 0 || z == 0 || Math.abs(x) == Math.abs(z) && k > 2;
                        d.set(5 + x, 1 + k, 5 + z, k == 0 ? BRICK : rib ? PURPUR : (x + z + k) % 3 == 0 ? DARK_GLASS : GLASS);
                    }
                }
            }
        }
        d.fill(4, 6, 8, 8, 4, 6, PURPUR);
        d.course(BRICK_STAIRS, 4, 6, 8, Half.BOTTOM);
        d.set(5, 8, 5, PURPUR);
        d.set(5, 9, 5, PILLAR);
        d.rod(5, 10, 5);
        // The telescope looks out through a slit in the south of the dome.
        d.set(5, 1, 6, BRICK);
        d.set(5, 2, 6, PILLAR);
        d.set(5, 3, 6, lying(Direction.Axis.Z));
        d.set(5, 3, 7, lying(Direction.Axis.Z));
        d.set(5, 4, 8, lying(Direction.Axis.Z));
        d.set(5, 3, 8, TOP_SLAB);
        d.rod(5, 4, 9, Direction.SOUTH);
        d.clear(5, 4, 10);
        d.set(5, 3, 5, Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH));
        d.step(5, 1, 5, Direction.SOUTH);
        d.set(2, 1, 6, BOOKS);
        d.set(2, 1, 7, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        d.set(2, 2, 6, StructureParts.candles(Blocks.MAGENTA_CANDLE, 3));
        d.set(8, 1, 7, POST);                           // a globe
        d.set(8, 2, 7, Blocks.AMETHYST_BLOCK.defaultBlockState());
        for (final int x : new int[]{0, 10}) {
            for (final int z : new int[]{0, 10}) {
                d.set(x, 1, z, PILLAR);
                d.rod(x, 2, z);
            }
        }
        d.seat();
        return d.built();
    }

    /** The roof garden, between horns that bend outward. */
    static Built garden() {
        final Draft d = new Draft();
        d.lip(0, 10);
        for (int i = 1; i <= 9; i++) {
            for (final int e : new int[]{0, 10}) {
                d.set(i, 1, e, POST);
                d.set(e, 1, i, POST);
            }
        }
        for (final int x : new int[]{0, 10}) {
            for (final int z : new int[]{0, 10}) {
                final Direction in = x == 0 ? Direction.EAST : Direction.WEST;
                final int ix = x == 0 ? 1 : 9;
                final int iz = z == 0 ? 1 : 9;
                d.set(ix, 1, iz, BRICK);
                d.set(ix, 2, iz, PURPUR);
                d.set(ix, 3, iz, PILLAR);
                d.step(ix, 4, iz, in.getOpposite());
                d.set(x, 1, z, BRICK);
                d.set(x, 2, z, POST);
                d.corbel(x, 4, iz, in);
                d.set(x, 5, iz, PILLAR);
                d.set(x, 6, iz, PILLAR);
                d.set(x, 7, iz, POST);
                d.rod(x, 8, iz);
            }
        }
        // The bed in the middle: one great chorus tree with a bench round it.
        for (int x = 3; x <= 7; x++) {
            for (int z = 4; z <= 8; z++) {
                final boolean edge = x == 3 || x == 7 || z == 4 || z == 8;
                if (edge && !((x == 3 || x == 7) && (z == 4 || z == 8))) {
                    d.step(BRICK_STAIRS, x, 1, z, x == 3 ? Direction.EAST : x == 7 ? Direction.WEST : z == 4 ? Direction.SOUTH : Direction.NORTH);
                } else if (!edge) {
                    d.set(x, 1, z, STONE);
                }
            }
        }
        d.chorus(5, 2, 6, "uu(euu(eu*)(nu*))(wuuu(w*)u*)(nuu*)(su(s*)uu*)");
        d.chorus(4, 2, 7, "*");
        d.chorus(6, 2, 5, "u*");
        d.rod(8, 1, 8);
        d.rod(2, 1, 8);
        d.seat();
        return d.built();
    }

    /** Four claws that hold a glowing crystal. You see it from far away. */
    static Built claws() {
        final Draft d = new Draft();
        d.lip(0, 10);
        d.course(BRICK_STAIRS, 0, 10, 1, Half.BOTTOM);
        for (final int sx : new int[]{-1, 1}) {
            for (final int sz : new int[]{-1, 1}) {
                final Direction in = sx < 0 ? Direction.EAST : Direction.WEST;
                final int[][] claw = {{4, 1}, {4, 2}, {4, 3}, {4, 4}, {5, 4}, {5, 5}, {5, 6}, {5, 7}, {5, 8}, {4, 8}, {4, 9}, {4, 10}, {3, 10}, {3, 11}, {2, 11}};
                for (int i = 0; i < claw.length; i++) {
                    final int a = claw[i][0];
                    final int y = claw[i][1];
                    d.set(5 + sx * a, y, 5 + sz * a, y == 1 || y == 6 ? BRICK : y == 2 || y == 3 || y == 5 || y == 7 ? PILLAR : PURPUR);
                    if (i > 0 && claw[i - 1][0] != a) { // a step to the side goes round the corner, so the claw stays in one piece
                        d.set(5 + sx * claw[i - 1][0], y, 5 + sz * a, PURPUR);
                        d.set(5 + sx * a, y, 5 + sz * claw[i - 1][0], PURPUR);
                    }
                }
                d.set(5 + sx * 5, 9, 5 + sz * 5, SLAB);
                d.set(5 + sx * 2, 10, 5 + sz * 2, POST);
                d.rod(5 + sx * 2, 9, 5 + sz * 2, Direction.DOWN);
            }
        }
        // The crystal hangs free between them.
        for (int y = -3; y <= 3; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    final int away = Math.abs(x) + Math.abs(z) + Math.max(0, Math.abs(y) - 1);
                    if (away <= 2) {
                        d.set(5 + x, 8 + y, 5 + z, away == 2 ? (x + y + z) % 2 == 0 ? GLASS : DARK_GLASS : Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState());
                    }
                }
            }
        }
        // Under it the floor glows along: a star of brick with a seat to look up from.
        for (int i = 2; i <= 8; i++) {
            if (i > 3) {
                d.set(5, 0, i, BRICK);
            }
            d.set(i, 0, 5, BRICK);
        }
        d.step(5, 1, 8, Direction.SOUTH);
        d.step(4, 1, 8, Direction.SOUTH);
        d.step(6, 1, 8, Direction.SOUTH);
        d.seat();
        return d.built();
    }

    /** The needle: a tall pointed roof over an open gallery. */
    static Built needle() {
        final Draft d = new Draft();
        d.lip(0, 10);
        for (int i = 0; i <= 10; i++) {
            for (final int e : new int[]{0, 10}) {
                d.set(i, 1, e, i % 5 == 0 ? BRICK : POST);
                d.set(e, 1, i, i % 5 == 0 ? BRICK : POST);
            }
        }
        final BiPredicate<Integer, Integer> posts = octagon(4, 6);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                if (rim(posts, x, z)) {
                    if (Math.abs(x) + Math.abs(z) == 6 && Math.abs(x) != 3) { // the stair comes up in a corner
                        d.set(5 + x, 1, 5 + z, BRICK);
                        d.fill(5 + x, 5 + x, 2, 3, 5 + z, 5 + z, PILLAR);
                    }
                    d.set(5 + x, 4, 5 + z, BRICK);
                }
            }
        }
        d.spire(5, 5, 5, 4, 3, STAIRS);
        d.fill(5, 5, 6, 15, 5, 5, CHAIN);
        d.set(5, 5, 5, Blocks.AMETHYST_BLOCK.defaultBlockState());
        d.rod(5, 4, 5, Direction.DOWN);
        for (int x = 4; x <= 6; x++) {
            for (int z = 5; z <= 7; z++) {
                d.set(x, 1, z, (x + z) % 2 == 0 ? DARK_CARPET : CARPET);
            }
        }
        d.step(2, 1, 6, Direction.WEST);
        d.step(2, 1, 5, Direction.WEST);
        d.step(8, 1, 6, Direction.EAST);
        d.seat();
        return d.built();
    }
}
