package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.EndCityStyle.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** The ships. Every one of them has a dragon's head at the bow and the one chest with the elytra. You board from the west. */
final class EndCityShips {
    private EndCityShips() {}

    private static final String LOOT = "skyseed:chests/end_ship";

    /** The dragon's head at the bow, looking where the ship goes. */
    private static BlockState head(Direction to) {
        return StructureParts.skull(Blocks.DRAGON_HEAD, to);
    }

    /** The ship there always was: twelve long, with one sail and a cabin in the bow. */
    static Built sloop() {
        final Draft d = new Draft();
        final int deck = 2;
        final int rail = deck + 1;
        d.fill(2, 7, 0, 0, 2, 2, lying(Direction.Axis.X));
        d.corbel(1, 0, 2, Direction.EAST);
        d.corbel(8, 0, 2, Direction.WEST);
        d.fill(1, 8, 1, 1, 1, 3, PURPUR);
        for (int z = 1; z <= 3; z++) {
            d.corbel(0, 1, z, Direction.EAST);
        }
        d.corbel(9, 1, 1, Direction.SOUTH);
        d.corbel(9, 1, 2, Direction.WEST);
        d.corbel(9, 1, 3, Direction.NORTH);
        d.fill(0, 9, deck, deck, 1, 3, BRICK);
        for (int x = 0; x <= 8; x++) {
            d.corbel(x, deck, 0, Direction.SOUTH);
            d.corbel(x, deck, 4, Direction.NORTH);
        }
        d.corbel(10, deck, 1, Direction.SOUTH);
        d.set(10, deck, 2, PURPUR);
        d.corbel(10, deck, 3, Direction.NORTH);
        d.corbel(11, deck, 2, Direction.WEST);
        for (final int z : new int[]{0, 4}) {
            for (int x = 0; x <= 8; x++) {
                d.set(x, rail, z, x == 2 || x == 4 || x == 6 ? PILLAR : PURPUR);
            }
            d.rod(0, rail + 1, z);
        }
        d.set(10, rail, 2, PURPUR);
        d.set(10, rail + 1, 2, SLAB);
        d.set(10, rail, 1, POST);
        d.set(10, rail, 3, POST);
        d.set(11, rail, 2, lying(Direction.Axis.X));
        d.set(11, rail + 1, 2, head(Direction.EAST));
        d.fill(6, 6, rail, rail + 1, 1, 1, PILLAR);
        d.fill(6, 6, rail, rail + 1, 3, 3, PILLAR);
        d.fill(9, 9, rail, rail + 1, 1, 3, PURPUR);
        d.fill(6, 8, rail + 2, rail + 2, 1, 3, TOP_SLAB);
        d.set(6, rail + 2, 1, PURPUR);
        d.set(6, rail + 2, 3, PURPUR);
        for (int z = 1; z <= 3; z++) {
            d.step(9, rail + 2, z, Direction.WEST);
        }
        for (final int z : new int[]{0, 4}) {
            d.set(7, rail + 1, z, GLASS);
            d.set(8, rail + 1, z, PURPUR);
            d.step(7, rail + 2, z, z == 0 ? Direction.SOUTH : Direction.NORTH);
            d.step(8, rail + 2, z, z == 0 ? Direction.SOUTH : Direction.NORTH);
        }
        d.set(8, rail, 1, Blocks.BREWING_STAND.defaultBlockState());
        d.chest(8, rail, 2, Direction.WEST, LOOT);
        d.rod(8, rail, 3);
        d.fill(3, 3, rail, rail + 8, 2, 2, PILLAR);
        d.rod(3, rail + 9, 2);
        for (final int z : new int[]{0, 1, 3, 4}) {
            d.set(3, rail + 3, z, lying(Direction.Axis.Z));
            d.set(3, rail + 7, z, lying(Direction.Axis.Z));
        }
        for (int row = 3; row <= 7; row++) {
            for (int z = 0; z <= 4; z++) {
                final boolean belly = row > 3 && row < 7 && z > 0 && z < 4;
                d.set(belly ? 5 : 4, rail + row, z, row == 3 || row == 5 ? DARK_WOOL : WOOL);
            }
        }
        d.lastDock(0, deck, 2);
        return d.built();
    }

    /** The galleon lies along the quay: a hold below deck, a cabin in the stern, two masts. */
    static Built galleon() {
        final Draft d = new Draft();
        final int deck = 5;
        final int c = 3;
        final int[] half = {2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2, 1, 0}; // how wide it is, from the stern to the bow
        for (int l = 0; l < half.length; l++) {
            final int w = half[l];
            for (int b = -w; b <= w; b++) {
                final boolean side = Math.abs(b) == w || l == 0;
                d.set(c + b, deck, l, side ? PURPUR : BRICK);
                if (side || Math.abs(b) > half[Math.min(l + 1, half.length - 1)]) {
                    d.set(c + b, 4, l, l % 4 == 1 ? PILLAR : BRICK);
                    d.set(c + b, 3, l, l % 4 == 1 ? PILLAR : PURPUR);
                }
                if (Math.abs(b) < w || w == 0) {
                    d.set(c + b, 2, l, PURPUR);
                } else {
                    d.corbel(c + b, 2, l, b < 0 ? Direction.EAST : Direction.WEST);
                }
                if (Math.abs(b) <= w - 2) {
                    d.set(c + b, 1, l, Math.abs(b) == w - 2 && b != 0 ? StructureParts.stair(BRICK_STAIRS, b < 0 ? Direction.EAST : Direction.WEST, Half.TOP) : PURPUR);
                }
            }
            if (l >= 1 && l <= 13) {
                d.set(c, 0, l, lying(Direction.Axis.Z));
            }
            if (w > 0 && l > 4) {                       // the gunwale rises toward the bow
                for (final int b : new int[]{-w, w}) {
                    d.set(c + b, deck + 1, l, l % 4 == 1 ? PILLAR : POST);
                    if (l >= 12) {
                        d.set(c + b, deck + 1, l, PURPUR);
                        d.set(c + b, deck + 2, l, l == 12 ? BRICK_SLAB : POST);
                    }
                }
            }
        }
        // The bow with its bowsprit.
        d.set(c, deck + 1, 16, PURPUR);
        d.set(c, deck + 2, 16, PURPUR);
        d.corbel(c, deck + 1, 17, Direction.NORTH);
        d.set(c, deck + 2, 17, lying(Direction.Axis.Z));
        d.set(c, deck + 3, 17, head(Direction.SOUTH));
        d.set(c, deck + 3, 16, SLAB);
        // Down into the hold.
        d.clear(c, c, deck, deck, 7, 9);
        d.step(BRICK_STAIRS, c, 5, 6, Direction.NORTH);
        d.step(BRICK_STAIRS, c, 4, 7, Direction.NORTH);
        d.step(BRICK_STAIRS, c, 3, 8, Direction.NORTH);
        d.set(c, 4, 6, PURPUR);
        d.set(c, 3, 7, PURPUR);
        d.set(c, 3, 6, PURPUR);
        for (final int b : new int[]{-2, 2}) {
            d.set(c + b, 3, 10, StructureParts.standingBarrel());
            d.set(c + b, 3, 11, b < 0 ? WOOL : DARK_WOOL);
            d.set(c + b, 4, 11, b < 0 ? DARK_WOOL : Blocks.BARREL.defaultBlockState());
            d.set(c + b, 3, 5, StructureParts.standingBarrel());
            d.rod(c + b, 4, 8, Direction.DOWN);
        }
        d.set(c, 3, 4, BOOKS);
        d.rod(c, 4, 4);
        d.set(c, 3, 12, PILLAR);
        d.rod(c, 4, 12);
        // The stern: a cabin with a deck on top, and a stair up to that on the far side.
        final int roof = deck + 4;
        for (int l = 0; l <= 4; l++) {
            final int w = half[l];
            for (int b = -w; b <= w; b++) {
                final boolean wall = Math.abs(b) == w || l == 0 || l == 4;
                for (int y = deck + 1; wall && y < roof; y++) {
                    final boolean pane = y == deck + 2 && (l == 0 && Math.abs(b) <= 1 || l == 2 && Math.abs(b) == w);
                    d.set(c + b, y, l, pane ? GLASS : Math.abs(b) == w && (l == 0 || l == 1 || l == 4) ? PILLAR : PURPUR);
                }
                d.set(c + b, roof, l, wall ? BRICK : PURPUR);
                if (Math.abs(b) == w || l == 0) {
                    d.set(c + b, roof + 1, l, POST);
                }
            }
        }
        d.clear(c, c, deck + 1, deck + 2, 4, 4);
        d.fill(c - 2, c + 2, deck, deck, 1, 3, BRICK);
        for (int b = -2; b <= 2; b++) {
            d.corbel(c + b, roof, 0, Direction.SOUTH);
        }
        for (int k = 0; k <= 3; k++) {                  // up to the stern deck, along the east side
            d.step(BRICK_STAIRS, c + 2, deck + 1 + k, 8 - k, Direction.NORTH);
            if (k > 0) {
                d.corbel(BRICK_STAIRS, c + 2, deck + k, 8 - k, Direction.SOUTH);
            }
        }
        d.chest(c, deck + 1, 1, Direction.SOUTH, LOOT);
        d.set(c - 1, deck + 1, 1, Blocks.BREWING_STAND.defaultBlockState());
        d.set(c + 1, deck + 1, 1, BOOKS);
        d.set(c + 1, deck + 2, 1, StructureParts.candles(Blocks.PURPLE_CANDLE, 2));
        d.set(c - 2, deck + 1, 3, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        d.set(c, deck + 1, 2, DARK_CARPET);
        d.set(c, deck + 1, 3, DARK_CARPET);
        d.rod(c, deck + 3, 2, Direction.DOWN);
        d.rod(c - 2, roof + 2, 0);
        d.rod(c + 2, roof + 2, 0);
        // The masts.
        mast(d, c, 11, deck + 1, 14, new int[][]{{deck + 4, deck + 8, 3}, {deck + 10, deck + 12, 2}});
        mast(d, c, 2, roof + 1, 9, new int[][]{{roof + 3, roof + 6, 2}});
        d.clear(0, 0, deck + 1, deck + 1, 8, 10);       // the gangway
        d.lastDock(0, deck, 9);
        return d.built();
    }

    /** A mast with a yard above every sail; the sails belly out toward the bow, to the south. */
    private static void mast(Draft d, int x, int z, int foot, int tall, int[][] sails) {
        d.fill(x, x, foot, foot + tall - 1, z, z, PILLAR);
        d.rod(x, foot + tall, z);
        for (final int[] s : sails) {
            for (int b = -s[2]; b <= s[2]; b++) {
                if (b != 0) {
                    d.set(x + b, s[1], z, lying(Direction.Axis.X));
                }
                for (int y = s[0]; y <= s[1]; y++) {
                    final boolean belly = y < s[1] && y > s[0] && Math.abs(b) < s[2];
                    d.set(x + b, y, z + (belly ? 2 : 1), (y - s[0]) % 2 == 0 ? DARK_WOOL : WOOL);
                }
            }
        }
    }

    /** The winged ship: no sails, but two great wings like those of the dragon. */
    static Built wings() {
        final Draft d = new Draft();
        final int deck = 4;
        final int c = 9;
        final int[] half = {1, 2, 2, 2, 2, 2, 2, 2, 1, 1, 0};
        for (int x = 0; x < half.length; x++) {
            final int w = half[x];
            for (int b = -w; b <= w; b++) {
                d.set(x, deck, c + b, Math.abs(b) == w && w > 0 ? PURPUR : BRICK);
                if (Math.abs(b) < w || w == 0) {
                    d.set(x, deck - 1, c + b, PURPUR);
                } else {
                    d.corbel(x, deck - 1, c + b, b < 0 ? Direction.SOUTH : Direction.NORTH);
                }
                if (Math.abs(b) == w && w > 0 && x > 0) {
                    d.set(x, deck + 1, c + b, x % 3 == 1 ? PILLAR : POST);
                }
            }
            if (x > 1 && x < 9) {
                d.set(x, deck - 2, c, lying(Direction.Axis.X));
            }
        }
        for (int x = 2; x <= 7; x++) {                  // ribs along the belly, and rods under it
            if (x % 2 == 0) {
                d.corbel(x, deck - 2, c - 1, Direction.SOUTH);
                d.corbel(x, deck - 2, c + 1, Direction.NORTH);
            }
        }
        d.rod(3, deck - 3, c, Direction.DOWN);
        d.rod(6, deck - 3, c, Direction.DOWN);
        // A neck that rises to the head.
        d.set(10, deck + 1, c, PURPUR);
        d.corbel(11, deck + 1, c, Direction.WEST);
        d.set(11, deck + 2, c, PURPUR);
        d.set(10, deck + 2, c, PURPUR);
        d.corbel(12, deck + 2, c, Direction.WEST);
        d.set(11, deck + 3, c, PURPUR);
        d.set(12, deck + 3, c, PURPUR);
        d.set(12, deck + 4, c, head(Direction.EAST));
        d.step(10, deck + 3, c, Direction.EAST);
        // The cabin before the neck.
        for (int y = deck + 1; y <= deck + 3; y++) {
            for (int x = 6; x <= 9; x++) {
                final int w = x < 8 ? 2 : 1;
                for (int b = -w; b <= w; b++) {
                    final boolean wall = Math.abs(b) == w || x == 9 || x == 6;
                    if (y == deck + 3) {
                        d.set(x, y, c + b, Math.abs(b) == w ? StructureParts.stair(STAIRS, b < 0 ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM) : PURPUR);
                    } else if (wall) {
                        d.set(x, y, c + b, x == 7 && y == deck + 2 ? GLASS : x == 6 && Math.abs(b) == 2 ? PILLAR : PURPUR);
                    }
                }
            }
        }
        d.clear(6, 6, deck + 1, deck + 2, c - 1, c + 1);
        d.chest(8, deck + 1, c, Direction.WEST, LOOT);
        d.set(7, deck + 1, c - 1, Blocks.BREWING_STAND.defaultBlockState());
        d.rod(7, deck + 1, c + 1);
        // The wings are raised, like those of a dragon that is about to land: a bone along the front, fingers of darker wool.
        final int[] out = {3, 3, 4, 4, 5, 6, 6, 7, 8, 8, 9};
        final int[] front = {6, 7, 8, 9, 9, 9, 8, 7, 6, 5, 3};
        final int[] back = {4, 3, 2, 0, 1, 2, 0, -1, 1, 2, 3};
        for (final int s : new int[]{-1, 1}) {
            for (int h = 0; h < out.length; h++) {
                final int y = deck + 1 + h;
                final int z = c + s * out[h];
                for (int x = Math.max(back[h], 0); x <= front[h]; x++) {
                    d.set(x, y, z, x == front[h] ? PURPUR : (2 * x + h) % 7 < 2 ? DARK_WOOL : WOOL);
                }
                if (h > 0 && out[h] != out[h - 1]) {    // the bone has no gaps
                    d.set(front[h], y, c + s * out[h - 1], PURPUR);
                }
                if (h > 0 && front[h] < front[h - 1]) {
                    d.set(front[h - 1], y, c + s * out[h - 1], PURPUR);
                    d.set(front[h - 1], y, z, PURPUR);
                }
            }
            d.set(10, deck + 5, c + s * 5, POST);       // the claw on the joint
            d.set(10, deck + 4, c + s * 5, PURPUR);
            d.set(10, deck + 4, c + s * 4, PURPUR);
            d.rod(10, deck + 6, c + s * 5);
            d.rod(3, deck + 12, c + s * 9);
        }
        // A tail: two fins at the stern, clear of the gangway.
        for (final int b : new int[]{-2, 2}) {
            d.set(1, deck + 2, c + b, PURPUR);
            d.set(1, deck + 3, c + b, PILLAR);
            d.rod(1, deck + 4, c + b);
        }
        d.lastDock(0, deck, c);
        return d.built();
    }

    /** The shipyard: a ship on the stocks, planked as far as they got. */
    static Built yard() {
        final Draft d = new Draft();
        final int deck = 5;
        final int c = 4;
        // Where you come on board, and the keel.
        d.fill(0, 0, deck, deck, c - 2, c + 2, BRICK);
        d.fill(1, 1, deck, deck, c - 1, c + 1, BRICK);
        d.fill(2, 12, 1, 1, c, c, lying(Direction.Axis.X));
        for (int x = 2; x <= 11; x++) {
            final int w = x < 9 ? 3 : x == 9 ? 2 : x == 10 ? 2 : 1;
            final boolean rib = x % 2 == 0;
            final boolean planked = x <= 6;
            for (final int s : new int[]{-1, 1}) {
                final Direction in = s < 0 ? Direction.SOUTH : Direction.NORTH;
                if (rib || planked) {
                    d.set(x, 2, c + s, planked && !rib ? BRICK : PURPUR);
                    d.set(x, 3, c + s * (w - 1), PURPUR);
                    d.corbel(x, 2, c + s * (w - 1), in);
                    d.corbel(x, 3, c + s * w, in);
                    d.set(x, 4, c + s * w, rib ? PILLAR : BRICK);
                    d.set(x, 5, c + s * w, rib ? PILLAR : PURPUR);
                    if (rib) {
                        d.set(x, 6, c + s * w, PILLAR);
                        if (!planked) {
                            d.set(x, 7, c + s * w, POST);
                        }
                    }
                }
            }
            if (rib || planked) {
                d.set(x, 2, c, PURPUR);
            }
            if (planked) {                              // the deck is laid this far
                for (int z = c - w + 1; z <= c + w - 1; z++) {
                    d.set(x, deck, z, BRICK);
                }
            } else {
                d.set(x, deck, c, x % 2 == 0 ? BRICK : TOP_SLAB); // from here a gangplank
                if (rib) {
                    for (int z = c - w + 1; z <= c + w - 1; z++) {
                        d.set(x, deck, z, z == c ? BRICK : lying(Direction.Axis.Z));
                    }
                }
            }
        }
        // The stem, and the head that waits to be put on it.
        d.set(12, 2, c, PURPUR);
        d.set(12, 3, c, PURPUR);
        d.set(12, 4, c, PURPUR);
        d.set(12, deck, c, PURPUR);
        d.set(13, 4, c, StructureParts.stair(STAIRS, Direction.WEST, Half.TOP));
        d.set(13, deck, c, PURPUR);
        d.set(13, deck + 1, c, PILLAR);
        d.set(13, deck + 2, c, head(Direction.EAST));
        // Two gallows over it, with a mast on the hook.
        for (final int x : new int[]{4, 10}) {
            for (final int z : new int[]{c - 4, c + 4}) {
                d.set(x, 0, z, BRICK);
                d.fill(x, x, 1, 10, z, z, PILLAR);
                d.set(x, 11, z, BRICK);
                d.rod(x, 12, z);
                d.rod(x, -1, z, Direction.DOWN);
                d.corbel(x, 10, z < c ? z + 1 : z - 1, z < c ? Direction.NORTH : Direction.SOUTH);
                for (int zz = Math.min(z, c); zz <= Math.max(z, c); zz++) {
                    if (zz != z) {
                        d.set(x, 11, zz, lying(Direction.Axis.Z));
                    }
                }
                final int side = z < c ? z + 1 : z - 1;
                d.set(x, 4, side, lying(Direction.Axis.Z)); // props against the hull
            }
            for (int z = c - 3; z <= c + 3; z++) {      // the stocks it stands on
                d.set(x, 0, z, lying(Direction.Axis.Z));
            }
            d.set(x, 10, c, CHAIN);
        }
        d.fill(2, 11, 9, 9, c, c, lying(Direction.Axis.X));
        // Tools, wool for the sail, and the chest.
        d.set(3, deck + 1, c - 2, Blocks.CRAFTING_TABLE.defaultBlockState());
        d.set(5, deck + 1, c - 2, WOOL);
        d.set(6, deck + 1, c - 2, DARK_WOOL);
        d.set(5, deck + 2, c - 2, DARK_WOOL);
        d.set(3, deck + 1, c + 2, Blocks.BREWING_STAND.defaultBlockState());
        d.chest(5, deck + 1, c + 2, Direction.NORTH, LOOT);
        d.rod(6, deck + 1, c + 2);
        d.rod(2, deck + 1, c - 2);
        d.rod(0, deck + 1, c - 2);
        d.rod(0, deck + 1, c + 2);
        d.lastDock(0, deck, c);
        return d.built();
    }
}
