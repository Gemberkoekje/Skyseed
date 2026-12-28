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
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>Mage's Sanctum</b> — skyseed's home-curated rebuild of Iron's Spells' <b>Citadel</b> (its flagship fortress,
 * far too large to reuse 1:1). Grand at a fraction of the scale, and it uses the huge island's room: a 21×21 rampart with
 * a tower on every corner and a gatehouse, round a keep of four tall levels — an <b>entrance hall</b> (pillars, long
 * tables, a grand gate), the <b>double-height library</b> (bookshelf walls, a two-wide <b>mezzanine</b> balcony, four
 * hanging chandeliers, lecterns — the showpiece), a set-back <b>keeper's chamber</b> (a throne on a dais, an
 * ominous-reward chest) behind battlements with a turret on each corner, a steep <b>slate spire</b>, and a buried
 * <b>vault</b> (a trial Vault + a mansion chest). A single ladder core links every floor and climbs out into the keeper's
 * chamber with real headroom. No boxes: buttressed + windowed + set-back massing outside, multi-level carved interiors
 * within. Centred by its central anchor; {@code sink 5} seats the hall floor at the surface and buries the vault below.
 *
 * <p>The boss is a single Iron's <b>citadel_keeper</b> (via the theme {@code mobs} pack — no mixed factions that fight
 * each other, no oversized mob that shatters the floor). Inert-safe; all vanilla blocks. See {@code IRONSTRUCTUREREBUILDPLAN.md} §Citadel.
 */
public final class CitadelTemplates {
    private CitadelTemplates() {}

    private static final int MID = 10;          // 21×21 footprint (0..20), anchor at the centre
    private static final int LO = 3, HI = 17;   // keep wall square (15×15)
    private static final int ILO = 4, IHI = 16; // keep interior (13×13)
    private static final int LX = 6, LZ = 6;    // ladder cell; backing pillar one to the west

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("keep.nbt"), keep());
    }

    private static Built keep() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        vault(m, bes);          // y0-4 (buried)
        hall(m);                // y5-10
        library(m, bes);        // y10-19 (double height)
        keepOutside(m);         // y6-20 buttresses, windows, battlements
        keeperChamber(m, bes);  // y19-24
        spire(m);               // y24-35
        for (final int x : new int[]{LO, HI}) {
            for (final int z : new int[]{LO, HI}) {
                turret(m, x, z); // y16-26
            }
        }
        ramparts(m);            // y5-11 wall, corner towers, gatehouse
        circulation(m);         // ladder core through every floor (placed last → cuts its own floor holes)

        StructureParts.linkFences(m); // mezzanine + rampart railings
        StructureParts.anchor(m, bes, new BlockPos(MID, 0, MID), "minecraft:deepslate_bricks");
        return shifted(new Built(m, bes), 0, 1); // the gatehouse banners hang one block out
    }

    // ===================================================================================================== VAULT (y0-4)
    /** A buried deepslate vault under the keep (11×11): a trial Vault + a mansion chest, sculk-lit, candle sconces set
     *  into the walls so nothing blocks the floor. Carved into the island (explicit air), reached by the ladder core. */
    private static void vault(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = 5; x <= 15; x++) {
            for (int z = 5; z <= 15; z++) {
                m.put(new BlockPos(x, 0, z), darkMix(x, z));       // floor
                m.put(new BlockPos(x, 4, z), darkMix(x, z + 1));   // ceiling (hall floor sits above)
                final boolean perim = x == 5 || x == 15 || z == 5 || z == 15;
                for (int y = 1; y <= 3; y++) {
                    m.put(new BlockPos(x, y, z), perim ? darkMix(x, y + z) : Blocks.AIR.defaultBlockState());
                }
            }
        }
        m.put(new BlockPos(MID, 1, MID), Blocks.VAULT.defaultBlockState());
        m.put(new BlockPos(MID, 1, MID - 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(new BlockPos(MID, 1, MID - 2), StructureParts.lootChest("minecraft:chests/woodland_mansion"));
        // Candle sconces at the far corners (a candle atop a chiseled plinth) — off the ladder drop (6,6) and clear of
        // the walk from the ladder to the central Vault, so nothing blocks the way down.
        for (final int[] c : new int[][]{{13, 7}, {7, 13}, {13, 13}}) {
            m.put(new BlockPos(c[0], 1, c[1]), Blocks.CHISELED_DEEPSLATE.defaultBlockState());
            m.put(new BlockPos(c[0], 2, c[1]), candle());
        }
        m.put(new BlockPos(MID + 3, 1, MID + 3), Blocks.SCULK.defaultBlockState()); // a touch of dread, off the path
    }

    // ================================================================================================= ENTRANCE HALL (y5-10)
    /** The ground floor (surface): a pillared entrance hall with a grand arched gate and a hearth. */
    private static void hall(Map<BlockPos, BlockState> m) {
        for (int x = LO; x <= HI; x++) {
            for (int z = LO; z <= HI; z++) {
                m.put(new BlockPos(x, 5, z), floorMix(x, z)); // hall floor (at the island surface)
            }
        }
        keepWalls(m, 6, 9);
        windowRow(m, 8);
        // Grand front gate (−Z), 3 wide × 4 tall, arched, with a hood over it.
        for (int x = MID - 1; x <= MID + 1; x++) {
            for (int y = 6; y <= 9; y++) {
                m.remove(new BlockPos(x, y, LO));
            }
        }
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), MID - 1, 9, LO);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), MID + 1, 9, LO);
        fill(m, MID - 1, MID + 1, 10, 10, LO - 1, LO - 1, stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM));
        // Four chiseled pillars carrying the library above, and a central hearth (clear of the ladder core at 6,6).
        for (final int[] p : new int[][]{{7, 7}, {13, 7}, {7, 13}, {13, 13}}) {
            for (int y = 6; y <= 9; y++) {
                m.put(new BlockPos(p[0], y, p[1]), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
        }
        for (final int z : new int[]{7, 13}) { // the start of an arch from pillar to pillar
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), 8, 9, z);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), 12, 9, z);
        }
        put(m, Blocks.CAMPFIRE.defaultBlockState(), MID, 6, MID);
        // A carpet from the gate to the hearth, a banner on the pillars beside it, a long table with benches on each side.
        fill(m, MID, MID, 6, 6, ILO, 8, Blocks.RED_CARPET.defaultBlockState());
        put(m, banner(Direction.NORTH), 7, 8, 6, 13, 8, 6);
        for (final int x : new int[]{6, 14}) {
            fill(m, x, x, 6, 6, 8, 12, topSlab(Blocks.DARK_OAK_SLAB));
            fill(m, x - 1, x - 1, 6, 6, 8, 12, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM));
            fill(m, x + 1, x + 1, 6, 6, 8, 12, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM));
            put(m, candles(Blocks.CANDLE, x < MID ? 3 : 2), x, 7, 9, x, 7, 11);
        }
    }

    // ==================================================================================================== LIBRARY (y10-19)
    /** The showpiece: a big double-height library — bookshelf-lined walls both storeys, a two-wide mezzanine balcony
     *  with a railing, four hanging chandeliers, and lecterns that actually sit on a floor. */
    private static void library(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = ILO; x <= IHI; x++) {
            for (int z = ILO; z <= IHI; z++) {
                m.put(new BlockPos(x, 10, z), Blocks.DARK_OAK_PLANKS.defaultBlockState()); // library floor
            }
        }
        keepWalls(m, 11, 18);
        // Bookshelf-line the interior wall faces, both storeys (skip the mezzanine band and the gate approach).
        for (int y = 11; y <= 17; y++) {
            if (y == 14) {
                continue; // mezzanine walkway level
            }
            for (int t = ILO; t <= IHI; t++) {
                shelf(m, ILO, y, t);
                shelf(m, IHI, y, t);
                shelf(m, t, y, ILO);
                shelf(m, t, y, IHI);
            }
        }
        // Two-wide mezzanine balcony at y14, railing at y15 on the inner edge, around a central double-height void.
        for (int x = ILO + 1; x <= IHI - 1; x++) {
            for (int z = ILO + 1; z <= IHI - 1; z++) {
                final boolean ring = x <= ILO + 2 || x >= IHI - 2 || z <= ILO + 2 || z >= IHI - 2;
                if (!ring) {
                    continue; // the open central void
                }
                m.put(new BlockPos(x, 14, z), Blocks.DARK_OAK_PLANKS.defaultBlockState());
                // Railing only along the void boundary (the inner rectangle) — never across the outer walkway — with a
                // gap where the ladder lands so you can step off onto the balcony and walk the whole loop.
                final boolean voidEdge = x >= ILO + 2 && x <= IHI - 2 && z >= ILO + 2 && z <= IHI - 2
                        && (x == ILO + 2 || x == IHI - 2 || z == ILO + 2 || z == IHI - 2);
                final boolean byLadder = Math.abs(x - LX) <= 1 && Math.abs(z - LZ) <= 1;
                if (voidEdge && !byLadder) {
                    m.put(new BlockPos(x, 15, z), Blocks.DARK_OAK_FENCE.defaultBlockState());
                }
            }
        }
        // Four chandeliers hanging into the void from the ceiling, and warm lecterns on the ground + mezzanine floors.
        chandelier(m, MID - 3, MID - 3, 18);
        chandelier(m, MID + 3, MID - 3, 18);
        chandelier(m, MID - 3, MID + 3, 18);
        chandelier(m, MID + 3, MID + 3, 18);
        m.put(new BlockPos(MID, 11, MID), Blocks.LECTERN.defaultBlockState());
        m.put(new BlockPos(MID - 1, 11, MID + 1), Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        m.put(new BlockPos(MID, 11, MID - 1), Blocks.RED_CARPET.defaultBlockState());
        m.put(new BlockPos(MID, 11, MID + 1), Blocks.RED_CARPET.defaultBlockState());
        // A reading desk on the mezzanine — a lectern on an actual balcony cell (ILO+2 is mezzanine floor, y14).
        m.put(new BlockPos(ILO + 2, 15, MID), Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        m.put(new BlockPos(IHI - 2, 15, MID), Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
    }

    // ================================================================================================ OUTSIDE OF THE KEEP (y6-20)
    /** Buttresses between tall windows, and a ledge with battlements where the keeper's chamber steps back. */
    private static void keepOutside(Map<BlockPos, BlockState> m) {
        final int out = LO - 1, far = HI + 1;
        stoneRing(m, LO, HI, 10, false);                      // stone over the edge of the library floor
        for (final int t : new int[]{5, 8, 12, 15}) {
            final boolean middle = t == 8 || t == 12;
            for (int y = 6; y <= 14; y++) {
                if (!middle || y > 9) {
                    put(m, weathered(t, y, out), t, y, out);   // the two over the gate start above the gatehouse
                }
                put(m, weathered(t, y, far), t, y, far);
                put(m, weathered(out, y, t), out, y, t);
                put(m, weathered(far, y, t), far, y, t);
            }
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), t, 15, out);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), t, 15, far);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), out, 15, t);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), far, 15, t);
        }
        for (final int y : new int[]{12, 13, 16, 17}) {
            windowRow(m, y);
        }
        for (final int y : new int[]{10, 14}) {               // a sill and a hood for the middle windows
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.TOP), MID, y, far);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), out, y, MID);
            put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), far, y, MID);
        }
        hipRoofCourse(m, Blocks.STONE_BRICK_STAIRS, out, far, 18, Half.TOP);
        stoneRing(m, out, far, 19, false);
        stoneRing(m, out, far, 20, true);
        fill(m, LO, HI, 19, 19, LO, LO, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, LO, HI, 19, 19, HI, HI, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, LO, LO, 19, 19, LO, HI, Blocks.STONE_BRICKS.defaultBlockState());
        fill(m, HI, HI, 19, 19, LO, HI, Blocks.STONE_BRICKS.defaultBlockState());
    }

    /** A turret hung out over the corner {@code (cx, cz)} of the keep, under a slate cone. */
    private static void turret(Map<BlockPos, BlockState> m, int cx, int cz) {
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                if (x == cx && z == cz) {
                    continue;
                }
                for (int y = 17; y <= 22; y++) {
                    put(m, weathered(x, y, z), x, y, z);
                }
                if (x < LO || x > HI || z < LO || z > HI) {
                    put(m, towerStair(Blocks.STONE_BRICK_STAIRS, x - cx, z - cz, Half.TOP), x, 16, z);
                    if (x == cx || z == cz) {
                        clear(m, x, 21, z);                   // an arrow slit
                    }
                }
                put(m, towerStair(Blocks.DEEPSLATE_TILE_STAIRS, x - cx, z - cz, Half.BOTTOM), x, 23, z);
            }
        }
        put(m, Blocks.DEEPSLATE_TILES.defaultBlockState(), cx, 23, cz, cx, 24, cz);
        put(m, Blocks.DEEPSLATE_TILE_WALL.defaultBlockState(), cx, 25, cz);
        put(m, Blocks.LIGHTNING_ROD.defaultBlockState(), cx, 26, cz);
    }

    /** The stair for the cell {@code (dx, dz)} beside the middle of a 3×3 tower, its high side inward. */
    private static BlockState towerStair(Block stairs, int dx, int dz, Half half) {
        return hipRoofStair(stairs, dx, dz, -1, 1).setValue(BlockStateProperties.HALF, half);
    }

    /** The square ring {@code [lo..hi]} at {@code y} in weathered stone, whole or as battlements. */
    private static void stoneRing(Map<BlockPos, BlockState> m, int lo, int hi, int y, boolean battlements) {
        for (int x = lo; x <= hi; x++) {
            for (int z = lo; z <= hi; z++) {
                if ((x == lo || x == hi || z == lo || z == hi) && (!battlements || (x + z) % 2 == 0)) {
                    put(m, weathered(x, y, z), x, y, z);
                }
            }
        }
    }

    // =============================================================================================== KEEPER'S CHAMBER (y19-24)
    /** The set-back top chamber: a throne on a dais, an ominous-reward chest, banners. The ladder climbs out here with headroom. */
    private static void keeperChamber(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = ILO; x <= IHI; x++) {
            for (int z = ILO; z <= IHI; z++) {
                m.put(new BlockPos(x, 19, z), ((x + z) % 2 == 0) ? Blocks.DEEPSLATE_TILES.defaultBlockState()
                        : Blocks.POLISHED_DEEPSLATE.defaultBlockState()); // coffered floor over the library
            }
        }
        final int lo = LO + 2, hi = HI - 2; // set-back turret room; wide enough that the ladder corner (6,6) opens into it
        for (int y = 20; y <= 23; y++) {
            for (int t = lo; t <= hi; t++) {
                m.put(new BlockPos(t, y, lo), weathered(t, y, lo));
                m.put(new BlockPos(t, y, hi), weathered(t, y, hi));
                m.put(new BlockPos(lo, y, t), weathered(lo, y, t));
                m.put(new BlockPos(hi, y, t), weathered(hi, y, t));
            }
        }
        for (final int[] w : new int[][]{{MID, 21, lo}, {MID, 21, hi}, {lo, 21, MID}, {hi, 21, MID},
                {MID, 22, lo}, {MID, 22, hi}, {lo, 22, MID}, {hi, 22, MID}}) {
            m.put(new BlockPos(w[0], w[1], w[2]), Blocks.GLASS_PANE.defaultBlockState()); // tall arched windows
        }
        // The dais at the back: the throne between two posts, a banner over it, a carpet up to it and pillars in the corners.
        fill(m, 8, 12, 20, 20, 13, 14, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        fill(m, 8, 12, 20, 20, 12, 12, stair(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        put(m, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), MID, 21, 14);
        put(m, Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(), 9, 21, 14, 11, 21, 14);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), 9, 22, 14, 11, 22, 14);
        put(m, banner(Direction.NORTH), MID, 23, 14);
        fill(m, MID, MID, 20, 20, 6, 11, Blocks.RED_CARPET.defaultBlockState());
        put(m, Blocks.RED_CARPET.defaultBlockState(), MID, 21, 13);
        for (final int[] c : new int[][]{{6, 14}, {14, 14}, {14, 6}}) { // the ladder comes up in the fourth
            fill(m, c[0], c[0], 21, 22, c[1], c[1], Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), c[0], 20, c[1], c[0], 23, c[1]);
        }
        m.put(new BlockPos(MID - 1, 20, MID - 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(MID - 1, 20, MID - 1), StructureParts.lootChest("minecraft:chests/trial_chambers/reward_ominous"));
        put(m, banner(Direction.SOUTH), MID - 1, 23, lo + 1, MID + 1, 23, lo + 1);
        for (int x = lo; x <= hi; x++) {
            for (int z = lo; z <= hi; z++) {
                m.put(new BlockPos(x, 24, z), Blocks.DEEPSLATE_TILES.defaultBlockState()); // ceiling; the spire rises here
            }
        }
    }

    // ===================================================================================================== SPIRE (y24-35)
    /** A steep slate roof: at every step in, an upright course and a course of stairs. Each stair course has tiles behind
     *  it for the next upright one to stand on, so the roof is closed and nothing floats. */
    private static void spire(Map<BlockPos, BlockState> m) {
        hipRoofCourse(m, Blocks.DEEPSLATE_TILE_STAIRS, ILO, IHI, 24, Half.BOTTOM);
        int y = 25;
        for (int r = 5; r >= 1; r--) {
            if (r < 5) {
                tileRing(m, r, y++);
            }
            if (r > 1) {
                tileRing(m, r - 1, y);
            }
            hipRoofCourse(m, Blocks.DEEPSLATE_TILE_STAIRS, MID - r, MID + r, y++, Half.BOTTOM);
        }
        put(m, Blocks.DEEPSLATE_TILES.defaultBlockState(), MID, y - 1, MID);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), MID, 25, MID); // in the closed loft, so no monster appears there
        put(m, Blocks.DEEPSLATE_TILE_WALL.defaultBlockState(), MID, y, MID);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), MID, y + 1, MID); // the beacon finial
    }

    /** A square ring of roof tiles {@code r} from the middle, one in five of them cracked. */
    private static void tileRing(Map<BlockPos, BlockState> m, int r, int y) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (Math.abs(dx) == r || Math.abs(dz) == r) {
                    put(m, (scatter(dx, y, dz, 5) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES).defaultBlockState(),
                            MID + dx, y, MID + dz);
                }
            }
        }
    }

    // ================================================================================================= RAMPARTS (y5-11)
    private static void ramparts(Map<BlockPos, BlockState> m) {
        final int hi = 20;
        for (int y = 2; y <= 6; y++) {      // y2-4 a buried foundation skirt (roots the base into the island), y5-6 the wall
            stoneRing(m, 0, hi, y, false);
        }
        stoneRing(m, 0, hi, 7, true);
        for (final int cx : new int[]{1, hi - 1}) {
            for (final int cz : new int[]{1, hi - 1}) {
                cornerTower(m, cx, cz);
            }
        }
        gatehouse(m);
    }

    /** A 3×3 tower footed 3 deep in the island, with slits to the outside and a soul lantern between its merlons. */
    private static void cornerTower(Map<BlockPos, BlockState> m, int cx, int cz) {
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                for (int y = 2; y <= 10; y++) {
                    put(m, weathered(x, y, z), x, y, z);
                }
                put(m, x != cx && z != cz ? weathered(x, 11, z) : Blocks.STONE_BRICK_SLAB.defaultBlockState(), x, 11, z);
            }
        }
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), cx, 11, cz);
        put(m, Blocks.IRON_BARS.defaultBlockState(), cx, 8, cz < MID ? 0 : 20, cx < MID ? 0 : 20, 8, cz);
    }

    /** The way through the rampart, in line with the keep's gate: two piers, a raised portcullis, banners. */
    private static void gatehouse(Map<BlockPos, BlockState> m) {
        for (int x = 7; x <= 13; x++) {
            final boolean passage = Math.abs(x - MID) <= 1;
            for (int z = 0; z <= 1; z++) {
                for (int y = 2; y <= 9; y++) {
                    if (!passage || y == 9) {
                        put(m, weathered(x, y, z), x, y, z);
                    } else if (y >= 6) {
                        clear(m, x, y, z);
                    }
                }
                put(m, passage || (x + z) % 2 == 0 ? Blocks.STONE_BRICK_SLAB.defaultBlockState() : weathered(x, 10, z), x, 10, z);
            }
            if (passage) {
                put(m, Blocks.IRON_BARS.defaultBlockState(), x, 8, 0);
                for (int z = 0; z <= LO; z++) {
                    put(m, mix(x, 5, z, Blocks.STONE_BRICKS.defaultBlockState(), Blocks.POLISHED_ANDESITE.defaultBlockState(),
                            Blocks.CRACKED_STONE_BRICKS.defaultBlockState()), x, 5, z);
                }
            }
        }
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), MID - 1, 8, 1);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), MID + 1, 8, 1);
        put(m, banner(Direction.NORTH), 8, 8, -1, 12, 8, -1);
    }

    // ================================================================================================= CIRCULATION (ladder core)
    /** A single ladder core (a backing pillar with ladders on its east face) from the vault up into the keeper's
     *  chamber. Placed last, so it overwrites each floor it crosses — cutting the hole it passes through — and it runs
     *  one course above the keeper floor so the climb ends with a full 2-block headroom to step off (not a 1-block crawl). */
    private static void circulation(Map<BlockPos, BlockState> m) {
        for (int y = 1; y <= 20; y++) {
            m.put(new BlockPos(LX - 1, y, LZ), Blocks.DEEPSLATE_BRICKS.defaultBlockState()); // backing pillar (west)
            m.put(new BlockPos(LX, y, LZ), Blocks.LADDER.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        }
        // Guarantee the step-off cell in the keeper's chamber is clear (floor below at y19, two blocks of air above).
        m.put(new BlockPos(LX + 1, 20, LZ), Blocks.AIR.defaultBlockState());
        m.put(new BlockPos(LX + 1, 21, LZ), Blocks.AIR.defaultBlockState());
    }

    // ===================================================================================================== helpers
    /** The keep's square wall (perimeter of [LO,HI]) for y in [y0,y1], with chiseled inner corner buttresses. */
    private static void keepWalls(Map<BlockPos, BlockState> m, int y0, int y1) {
        for (int y = y0; y <= y1; y++) {
            for (int t = LO; t <= HI; t++) {
                m.put(new BlockPos(t, y, LO), weathered(t, y, LO));
                m.put(new BlockPos(t, y, HI), weathered(t, y, HI));
                m.put(new BlockPos(LO, y, t), weathered(LO, y, t));
                m.put(new BlockPos(HI, y, t), weathered(HI, y, t));
            }
            for (final int[] c : new int[][]{{LO + 1, LO + 1}, {LO + 1, HI - 1}, {HI - 1, LO + 1}, {HI - 1, HI - 1}}) {
                m.put(new BlockPos(c[0], y, c[1]), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
        }
    }

    /** Glass-pane windows in the middle + flanks of each keep face at height {@code y}. */
    private static void windowRow(Map<BlockPos, BlockState> m, int y) {
        for (final int[] w : new int[][]{{MID, y, LO}, {MID, y, HI}, {LO, y, MID}, {HI, y, MID},
                {MID - 3, y, LO}, {MID + 3, y, LO}, {MID - 3, y, HI}, {MID + 3, y, HI},
                {LO, y, MID - 3}, {LO, y, MID + 3}, {HI, y, MID - 3}, {HI, y, MID + 3}}) {
            m.put(new BlockPos(w[0], w[1], w[2]), Blocks.GLASS_PANE.defaultBlockState());
        }
    }

    /** A bookshelf on an interior-edge cell (some chiseled, their one open side to the room), keeping the front-gate
     *  approach clear. */
    private static void shelf(Map<BlockPos, BlockState> m, int x, int y, int z) {
        if (z == ILO && x >= MID - 1 && x <= MID + 1) {
            return; // clear the path in from the front gate
        }
        final boolean corner = (x == ILO || x == IHI) && (z == ILO || z == IHI); // no side of a corner shelf can be seen
        final Direction toRoom = x == ILO ? Direction.EAST : x == IHI ? Direction.WEST
                : z == ILO ? Direction.SOUTH : Direction.NORTH;
        m.put(new BlockPos(x, y, z), !corner && Math.floorMod(x * 7 + y * 13 + z * 5, 4) == 0
                ? Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, toRoom)
                : Blocks.BOOKSHELF.defaultBlockState());
    }

    /** A hanging chandelier: a chain from {@code ceilY} to a cross of fences, a lantern under each of its five ends. */
    private static void chandelier(Map<BlockPos, BlockState> m, int x, int z, int ceilY) {
        put(m, chain(), x, ceilY, z);
        for (final int[] d : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            put(m, Blocks.DARK_OAK_FENCE.defaultBlockState(), x + d[0], ceilY - 1, z + d[1]);
            put(m, hangingLantern(), x + d[0], ceilY - 2, z + d[1]);
        }
    }

    /** A red banner on the wall it faces away from. */
    private static BlockState banner(Direction facing) {
        return Blocks.RED_WALL_BANNER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }

    private static BlockState candle() {
        return Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true);
    }

    /** Weathered fortress stone: moss near the ground, cracks anywhere, patches of darker stone. */
    private static BlockState weathered(int x, int y, int z) {
        final int roll = scatter(x, y, z, 20);
        if (roll < (y < 9 ? 5 : 1)) {
            return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        }
        if (roll == 7 || y >= 9 && roll < 3) {
            return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        }
        if (roll < 14 && scatter(Math.floorDiv(x, 3), Math.floorDiv(y, 3), Math.floorDiv(z, 3), 5) == 0) {
            return (roll % 2 == 0 ? Blocks.TUFF_BRICKS : Blocks.COBBLED_DEEPSLATE).defaultBlockState();
        }
        return Blocks.STONE_BRICKS.defaultBlockState();
    }

    /** Deepslate vault mix. */
    private static BlockState darkMix(int a, int b) {
        return switch (Math.floorMod(a * 7 + b * 13, 5)) {
            case 0 -> Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState();
            case 1 -> Blocks.COBBLED_DEEPSLATE.defaultBlockState();
            default -> Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        };
    }

    /** Hall floor mix: stone bricks + polished andesite. */
    private static BlockState floorMix(int a, int b) {
        return (Math.floorMod(a * 3 + b * 5, 4) == 0)
                ? Blocks.POLISHED_ANDESITE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
    }
}
