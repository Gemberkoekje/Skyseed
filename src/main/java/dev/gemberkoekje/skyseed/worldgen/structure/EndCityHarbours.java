package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** Between the main building and the ship. The jetty comes in from the west at {@link #F}, the ship lies to the east. */
final class EndCityHarbours {
    private EndCityHarbours() {}

    /** The height of the jetty in a piece. */
    private static final int F = 5;

    /** The dock tower there always was: a ladder up to its deck, and the ship moored to that. */
    static Built tower() {
        final Draft d = new Draft();
        final int deck = F + 8;
        EndCityBridges.deck(d, 0, 0, F, true);
        d.fill(1, 5, F, F, 0, 4, PURPUR);
        for (int i = 1; i <= 2; i++) {                  // it hangs over the edge, so it ends in a point
            d.fill(i, 6 - i, F - i, F - i, i - 1, 5 - i, PURPUR);
            d.course(i, 6 - i, i - 1, 5 - i, F - i, Half.TOP);
        }
        d.set(3, F - 3, 2, PURPUR);
        d.set(3, F - 4, 2, PILLAR);
        d.rod(3, F - 5, 2, Direction.DOWN);
        for (int y = F + 1; y <= deck; y++) {
            for (int i = 0; i <= 4; i++) {
                for (final int[] p : new int[][]{{1 + i, 0}, {1 + i, 4}, {1, i}, {5, i}}) {
                    final boolean corner = (p[0] == 1 || p[0] == 5) && (p[1] == 0 || p[1] == 4);
                    d.set(p[0], y, p[1], corner ? PILLAR : y <= F + 2 || y == deck - 1 ? BRICK : y >= F + 4 && y <= F + 5 && i == 2 ? GLASS : PURPUR);
                }
            }
        }
        d.fill(1, 5, deck, deck, 0, 4, PURPUR);
        for (final int z : new int[]{-1, 5}) {          // fins on the free sides
            final Direction in = z < 0 ? Direction.SOUTH : Direction.NORTH;
            for (int x = 1; x <= 5; x++) {
                d.corbel(x, deck, z, in);
                d.step(x, deck + 1, z, in);
            }
            for (final int x : new int[]{1, 5}) {
                d.corbel(x, F, z, in);
                d.fill(x, x, F + 1, deck - 1, z, z, PILLAR);
                d.set(x, deck, z, PURPUR);
                d.set(x, deck + 1, z, PILLAR);
                d.rod(x, deck + 2, z);
            }
        }
        for (int z = 0; z <= 4; z++) {
            d.step(1, deck + 1, z, Direction.EAST);
        }
        d.clear(1, 1, F + 1, F + 2, 2, 2);
        d.fill(4, 4, F + 1, deck, 2, 2, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        d.rod(2, F + 1, 1);
        d.set(2, deck + 1, 3, StructureParts.standingBarrel());
        d.rod(2, deck + 2, 3);
        d.lastDock(0, F, 2);
        d.dock(5, deck, 2, Direction.EAST, SHIP);
        return d.built();
    }

    /** The quay: a long pier with a crane that still has a load on its hook. */
    static Built quay() {
        final Draft d = new Draft();
        EndCityBridges.deck(d, 0, 8, F, true);
        for (final int x : new int[]{1, 5}) {
            for (int z = 1; z <= 3; z++) {
                d.set(x, F - 1, z, PURPUR);
                d.corbel(x - 1, F - 1, z, Direction.EAST);
                d.corbel(x + 1, F - 1, z, Direction.WEST);
            }
            d.set(x, F - 2, 2, PURPUR);
            d.set(x, F - 3, 2, PILLAR);
            d.rod(x, F - 4, 2, Direction.DOWN);
        }
        for (final int x : new int[]{2, 5, 8}) {        // bollards
            d.set(x, F + 1, 4, PILLAR);
            d.rod(x, F + 2, 4);
        }
        d.set(8, F + 1, 0, PILLAR);
        d.rod(8, F + 2, 0);
        // The crane swings out over the void to the north.
        d.set(5, F + 1, 0, BRICK);
        d.fill(5, 5, F + 2, F + 7, 0, 0, PILLAR);
        d.set(5, F + 8, 0, BRICK);
        for (int z = -5; z <= 2; z++) {
            if (z != 0) {
                d.set(5, F + 7, z, lying(Direction.Axis.Z));
            }
        }
        d.corbel(5, F + 6, -1, Direction.SOUTH);
        d.corbel(5, F + 6, 1, Direction.NORTH);
        d.set(5, F + 8, -1, SLAB);
        d.set(5, F + 8, 1, SLAB);
        d.rod(5, F + 6, -2, Direction.DOWN);
        d.set(5, F + 6, 2, BRICK);                      // the counterweight
        d.fill(5, 5, F + 5, F + 6, -4, -4, CHAIN);
        d.set(5, F + 4, -4, DARK_WOOL);
        d.set(5, F + 3, -4, StructureParts.standingBarrel());
        d.set(5, F + 2, -4, WOOL);
        d.rod(5, F + 1, -4, Direction.DOWN);
        d.set(3, F + 1, 1, StructureParts.standingBarrel());
        d.set(4, F + 1, 1, StructureParts.standingBarrel());
        d.set(3, F + 2, 1, DARK_WOOL);
        d.lastDock(0, F, 2);
        d.dock(8, F, 2, Direction.EAST, SHIP);
        return d.built();
    }

    /** The great stair: up on ever higher arches, to a landing between two lamps. */
    static Built stair() {
        final Draft d = new Draft();
        final int rise = 6;
        EndCityBridges.deck(d, 0, 0, F, true);
        for (int k = 1; k <= rise; k++) {
            final int y = F + k;
            for (int z = 1; z <= 3; z++) {
                d.step(z == 2 ? STAIRS : BRICK_STAIRS, k, y, z, Direction.EAST);
                d.set(k, y - 1, z, PURPUR);
                d.corbel(k, y - 2, z, Direction.WEST);
            }
            for (final int z : new int[]{0, 4}) {
                d.set(k, y, z, BRICK);
                d.set(k, y + 1, z, POST);
                d.corbel(k, y - 1, z, Direction.WEST);
            }
        }
        final int top = F + rise;
        EndCityBridges.deck(d, rise + 1, rise + 2, top, true);
        for (final int z : new int[]{0, 4}) {
            final int x = rise + 1;
            d.set(x, top, z, BRICK);
            d.fill(x, x, top + 1, top + 4, z, z, PILLAR);
            d.set(x, top + 5, z, BRICK);
            d.rod(x, top + 6, z);
            d.set(x, top - 1, z, PILLAR);
            d.set(x, top - 2, z, POST);
            d.rod(x, top - 3, z, Direction.DOWN);
            d.set(0, F + 1, z, PILLAR);
            d.rod(0, F + 2, z);
        }
        d.fill(rise + 1, rise + 1, top - 1, top - 1, 1, 3, PURPUR);
        d.set(rise + 1, top - 2, 2, PILLAR);
        d.set(rise + 1, top - 3, 2, PILLAR);
        d.rod(rise + 1, top - 4, 2, Direction.DOWN);
        d.lastDock(0, F, 2);
        d.dock(rise + 2, top, 2, Direction.EAST, SHIP);
        return d.built();
    }
}
