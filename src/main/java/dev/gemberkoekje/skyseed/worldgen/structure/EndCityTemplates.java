package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>End City</b> (SKYENDPLAN Phase 3 flagship; SKYENDCITYPLAN) — a recursing <b>jigsaw</b> tileset modelled on
 * Mojang's {@code minecraft:end_city}, so each spawn is a stepped, overhanging purpur tower rather than one box. A
 * {@code start} base section (the vanilla {@code base_floor}: hollow purpur shell, doorway, an {@code end_city_treasure}
 * chest, and — interim until Phase 4 — the cantilevered End ship carrying the guaranteed <b>elytra</b>) roots the stack;
 * overhanging {@code floor_a}/{@code floor_b} tiers (vanilla {@code second_/third_floor}) stack on top through vertical
 * up/down jigsaw connectors, and a terraced {@code roof} (vanilla {@code third_roof}) caps it. Shulkers spawn on the
 * island as theme mobs. End-only; grown from the End City Seed. Phases 2–5 (towers, bridges, the fat-tower ship,
 * detailing) extend the same pools — see PLANOFPLANS.md.
 */
public final class EndCityTemplates {
    private EndCityTemplates() {}

    /** Tiers + the roof self-stack through this pool: an UP connector (target {@code ec_tier}) mates a DOWN one (name {@code ec_tier}). */
    private static final String FLOOR_POOL = "skyseed:end_city/floor";
    /** A tier's outward side branch draws from here: a {@code tower_base} (a spire), a {@code bridge_end} (a span to a
     *  new section), or empty. */
    private static final String BRANCH_POOL = "skyseed:end_city/branch";
    /** A tower then rises through here: {@code tower_piece} (stacks) / {@code tower_top} (caps) / empty. */
    private static final String TOWER_PIECE_POOL = "skyseed:end_city/tower_piece";
    /** A bridge spans across here: {@code bridge_piece} / {@code bridge_stairs} (continue) / {@code wing} (a new section) / empty. */
    private static final String BRIDGE_POOL = "skyseed:end_city/bridge";
    /** The start's guaranteed east arm leads here (one element, no empty) → the fat tower that bears the ship. */
    private static final String FAT_TOWER_POOL = "skyseed:end_city/fat_tower";
    /** The fat tower's deck leads here (one element) → the End ship with the guaranteed elytra. */
    private static final String SHIP_POOL = "skyseed:end_city/ship";

    private static final BlockState PURPUR = Blocks.PURPUR_BLOCK.defaultBlockState();
    private static final BlockState PILLAR = Blocks.PURPUR_PILLAR.defaultBlockState();
    private static final BlockState SLAB = Blocks.PURPUR_SLAB.defaultBlockState();
    private static final BlockState END_BRICK = Blocks.END_STONE_BRICKS.defaultBlockState();
    private static final BlockState GLASS = Blocks.MAGENTA_STAINED_GLASS.defaultBlockState();
    private static final BlockState ROD = Blocks.END_ROD.defaultBlockState();   // FACING up by default
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public static void generateInto(Path dir) throws IOException {
        writeIfAbsent(dir.resolve("start.nbt"), start());
        writeIfAbsent(dir.resolve("floor_a.nbt"), floorTier(5, false));
        writeIfAbsent(dir.resolve("floor_b.nbt"), floorTier(6, true));
        writeIfAbsent(dir.resolve("roof.nbt"), roof());
        writeIfAbsent(dir.resolve("tower_base.nbt"), towerBase());
        writeIfAbsent(dir.resolve("tower_piece.nbt"), towerPiece());
        writeIfAbsent(dir.resolve("tower_top.nbt"), towerTop());
        writeIfAbsent(dir.resolve("bridge_end.nbt"), bridgeEnd());
        writeIfAbsent(dir.resolve("bridge_piece.nbt"), bridgePiece());
        writeIfAbsent(dir.resolve("bridge_stairs.nbt"), bridgeStairs());
        writeIfAbsent(dir.resolve("wing.nbt"), wing());
        writeIfAbsent(dir.resolve("fat_tower.nbt"), fatTower());
        writeIfAbsent(dir.resolve("ship.nbt"), ship());
    }

    // ---- shared helpers ----------------------------------------------------------------------------------------

    private static BlockState stair(Direction face) {
        return Blocks.PURPUR_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, face);
    }

    /** An upside-down (top-half) purpur stair — used as a corbel to bevel the underside of an overhang. */
    private static BlockState upStair(Direction face) {
        return stair(face).setValue(BlockStateProperties.HALF, Half.TOP);
    }

    /** Place a jigsaw connector. A <em>vertical</em> seam uses the {@code aligned} joint (the parent UP and child DOWN
     *  connectors share the {@code north} top vector, so they mate with no spin); a <em>horizontal</em> seam stays
     *  {@code rollable} (free to spin), as {@link StructureParts#jig} bakes. */
    private static void jigAt(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z,
                              FrontAndTop orient, String name, String target, String pool, String finalState, boolean aligned) {
        m.put(new BlockPos(x, y, z), Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, orient));
        final CompoundTag t = jig(name, target, pool, finalState);
        if (aligned) {
            t.putString("joint", "aligned");
        }
        bes.put(new BlockPos(x, y, z), t);
    }

    /** A tier/roof's UP seat that stacks the next tier/roof on top (becomes purpur if nothing rolls). */
    private static void upJig(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z) {
        jigAt(m, bes, x, y, z, FrontAndTop.UP_NORTH, "skyseed:ec_up", "skyseed:ec_tier", FLOOR_POOL, "minecraft:purpur_block", true);
    }

    /** A tier/roof's DOWN underside seat, matching a parent's {@link #upJig}. */
    private static void downJig(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z) {
        jigAt(m, bes, x, y, z, FrontAndTop.DOWN_NORTH, "skyseed:ec_tier", "skyseed:ec_cap", FLOOR_POOL, "minecraft:purpur_block", true);
    }

    /** A tier's outward side branch (horizontal) that may sprout a tower or a bridge; unused → air (no floating wart). */
    private static void sideJig(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, FrontAndTop dir) {
        jigAt(m, bes, x, y, z, dir, "skyseed:ec_wall", "skyseed:ec_branch", BRANCH_POOL, "minecraft:air", false);
    }

    /** The stem (horizontal) on a tower_base / bridge_end that mates a tier's {@link #sideJig}. */
    private static void branchStem(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, FrontAndTop dir) {
        jigAt(m, bes, x, y, z, dir, "skyseed:ec_branch", "skyseed:ec_dead", BRANCH_POOL, "minecraft:air", false);
    }

    /** A bridge segment's outward connector (horizontal) that draws the next span/wing from the bridge pool. */
    private static void bridgeOut(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, FrontAndTop dir) {
        jigAt(m, bes, x, y, z, dir, "skyseed:ec_seam", "skyseed:ec_bridge", BRIDGE_POOL, "minecraft:air", false);
    }

    /** A bridge segment's / wing's incoming connector (horizontal), matching a parent's {@link #bridgeOut}. */
    private static void bridgeIn(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z, FrontAndTop dir) {
        jigAt(m, bes, x, y, z, dir, "skyseed:ec_bridge", "skyseed:ec_dead", BRIDGE_POOL, "minecraft:air", false);
    }

    /** A tower segment's UP seat (vertical) — stacks the next tower piece/top. */
    private static void towerUp(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z) {
        jigAt(m, bes, x, y, z, FrontAndTop.UP_NORTH, "skyseed:ec_up", "skyseed:ec_spire", TOWER_PIECE_POOL, "minecraft:air", true);
    }

    /** A tower segment's DOWN underside seat, matching a parent's {@link #towerUp}. */
    private static void towerDown(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int y, int z) {
        jigAt(m, bes, x, y, z, FrontAndTop.DOWN_NORTH, "skyseed:ec_spire", "skyseed:ec_dead", TOWER_PIECE_POOL, "minecraft:air", true);
    }

    /** A hollow purpur shell over {@code [x0..x1] × [z0..z1]}, floor {@code y0}, ceiling {@code y1}, corner pillars. */
    private static void shell(Map<BlockPos, BlockState> m, int x0, int x1, int z0, int z1, int y0, int y1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                m.put(new BlockPos(x, y0, z), PURPUR);
                m.put(new BlockPos(x, y1, z), PURPUR);
                final boolean perim = x == x0 || x == x1 || z == z0 || z == z1;
                final boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);
                for (int y = y0 + 1; y < y1; y++) {
                    m.put(new BlockPos(x, y, z), perim ? (corner ? PILLAR : PURPUR) : AIR);
                }
            }
        }
    }

    /** The four walls of a square {@code [0..hi]} section, {@code y1..top}, dressed like the tiers: purpur-pillar corners
     *  and {@code pilasters}, end-stone-brick bands on the two lowest courses and the highest, purpur between. */
    private static void bandedWalls(Map<BlockPos, BlockState> m, int hi, int top, int... pilasters) {
        for (int i = 0; i <= hi; i++) {
            boolean pillar = i == 0 || i == hi;
            for (final int p : pilasters) {
                pillar |= i == p;
            }
            for (int y = 1; y <= top; y++) {
                final BlockState b = pillar ? PILLAR : y <= 2 || y == top ? END_BRICK : PURPUR;
                m.put(new BlockPos(i, y, 0), b);
                m.put(new BlockPos(i, y, hi), b);
                m.put(new BlockPos(0, y, i), b);
                m.put(new BlockPos(hi, y, i), b);
            }
        }
    }

    /** An indoor cornice in the square room {@code [lo..hi]}: upside-down stairs under the ceiling, their full side
     *  against the walls (the other way round from {@link StructureParts#hipRoofCourse}), mitred in the corners. */
    private static void cornice(Map<BlockPos, BlockState> m, int lo, int hi, int y) {
        for (int i = lo + 1; i < hi; i++) {
            m.put(new BlockPos(i, y, lo), upStair(Direction.NORTH));
            m.put(new BlockPos(i, y, hi), upStair(Direction.SOUTH));
            m.put(new BlockPos(lo, y, i), upStair(Direction.WEST));
            m.put(new BlockPos(hi, y, i), upStair(Direction.EAST));
        }
        m.put(new BlockPos(lo, y, lo), upStair(Direction.NORTH).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.INNER_LEFT));
        m.put(new BlockPos(hi, y, lo), upStair(Direction.NORTH).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.INNER_RIGHT));
        m.put(new BlockPos(lo, y, hi), upStair(Direction.SOUTH).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.INNER_RIGHT));
        m.put(new BlockPos(hi, y, hi), upStair(Direction.SOUTH).setValue(BlockStateProperties.STAIRS_SHAPE, StairsShape.INNER_LEFT));
    }

    /** The treasure chest of a section on a stepped plinth, facing {@code front}, at floor cell {@code (x, z)}. */
    private static void treasure(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, Direction front) {
        final BlockPos plinth = new BlockPos(x, 1, z);
        m.put(plinth, END_BRICK);
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            m.put(plinth.relative(side), stair(side.getOpposite()));
        }
        m.put(plinth.above(), Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
        bes.put(plinth.above(), lootChest("minecraft:chests/end_city_treasure"));
    }

    /** End rods on pillar stubs in the four corners of the room {@code [lo..hi]}. */
    private static void cornerLights(Map<BlockPos, BlockState> m, int lo, int hi) {
        for (final int x : new int[]{lo, hi}) {
            for (final int z : new int[]{lo, hi}) {
                m.put(new BlockPos(x, 1, z), PILLAR);
                m.put(new BlockPos(x, 2, z), ROD);
            }
        }
    }

    /** A purpur-stair parapet ringing the 11×11 lip's outer edge at height {@code y}, each stair facing inward. */
    private static void parapet(Map<BlockPos, BlockState> m, int y) {
        for (int z = 0; z <= 10; z++) {
            m.put(new BlockPos(0, y, z), stair(Direction.EAST));
            m.put(new BlockPos(10, y, z), stair(Direction.WEST));
        }
        for (int x = 0; x <= 10; x++) {
            m.put(new BlockPos(x, y, 0), stair(Direction.SOUTH));
            m.put(new BlockPos(x, y, 10), stair(Direction.NORTH));
        }
    }

    /** A corbel ring under the 11×11 lip's outer edge (the lip floor itself, y0): upside-down purpur stairs facing
     *  inward, so the overhang's underside bevels back to the wall — the iconic End City lip. The top half stays solid,
     *  so the lip is still a walkable balcony. */
    private static void corbel(Map<BlockPos, BlockState> m) {
        for (int i = 0; i <= 10; i++) {
            m.put(new BlockPos(0, 0, i), upStair(Direction.EAST));
            m.put(new BlockPos(10, 0, i), upStair(Direction.WEST));
            m.put(new BlockPos(i, 0, 0), upStair(Direction.SOUTH));
            m.put(new BlockPos(i, 0, 10), upStair(Direction.NORTH));
        }
    }

    // ---- pieces ------------------------------------------------------------------------------------------------

    /** The base section (vanilla {@code base_floor}): a 9×9 hollow shell on the island, treasure inside, a low east arm
     *  out to the fat-tower ship, and an UP connector that roots the stacking tower. */
    private static Built start() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        shell(m, 0, 8, 0, 8, 0, 8);                    // floor y0, walls y1..7, ceiling y8
        bandedWalls(m, 8, 7, 2, 6);                    // pilasters at the wall quarter points, as on the tiers above
        fill(m, 4, 4, 1, 2, 0, 0, AIR);                // south doorway
        for (int y = 4; y <= 5; y++) {                 // one tall window per wall
            for (final int[] w : new int[][]{{4, 0}, {4, 8}, {0, 4}, {8, 4}}) {
                m.put(new BlockPos(w[0], y, w[1]), GLASS);
            }
        }
        // Outside: a foot course like the tiers' parapets, and corners clasped by pillars that carry the lip above. They
        // reach one block past the walls; nothing else may, or the side towers and bridges would collide with the base.
        hipRoofCourse(m, Blocks.PURPUR_STAIRS, -1, 9, 1, Half.BOTTOM);
        for (final int x : new int[]{-1, 9}) {
            for (final int z : new int[]{-1, 9}) {
                final int inX = x < 0 ? x + 1 : x - 1;
                final int inZ = z < 0 ? z + 1 : z - 1;
                for (final int[] c : new int[][]{{x, z}, {inX, z}, {x, inZ}}) {
                    fill(m, c[0], c[0], 0, 1, c[1], c[1], END_BRICK);
                    fill(m, c[0], c[0], 2, 7, c[1], c[1], PILLAR);
                    m.put(new BlockPos(c[0], 8, c[1]), PURPUR);
                }
            }
        }
        // The front door: a step, two pillars and a hood.
        fill(m, 3, 5, 0, 0, -1, -1, END_BRICK);
        fill(m, 3, 3, 1, 2, -1, -1, PILLAR);
        fill(m, 5, 5, 1, 2, -1, -1, PILLAR);
        m.remove(new BlockPos(4, 1, -1));
        fill(m, 3, 5, 3, 3, -1, -1, stair(Direction.SOUTH));
        // Inside.
        treasure(m, bes, 4, 4, Direction.NORTH);
        cornerLights(m, 1, 7);
        cornice(m, 1, 7, 7);
        // No rods above the ceiling here: the base is capped by the tier that stacks on it, and a block at y9 would
        // push the base's bounding box up into that tier's floor (y9) and make the jigsaw reject it as a collision.

        // A low east arm (kept at y0-1, below the stacking tiers, so the base's bounding box never reaches them) leads
        // out to a guaranteed fat tower bearing the ship — pushed clear east so the tower can't collide with the tier lip.
        fill(m, 8, 8, 1, 2, 4, 4, AIR);                // east doorway out of the shell
        m.remove(new BlockPos(9, 1, 4));               // the foot course stops for it
        for (int x = 9; x <= 10; x++) {
            m.put(new BlockPos(x, 0, 4), PURPUR);      // walkway
            m.put(new BlockPos(x, 1, 3), PURPUR);      // rails
            m.put(new BlockPos(x, 1, 5), PURPUR);
        }
        jigAt(m, bes, 10, 1, 4, FrontAndTop.EAST_UP, "skyseed:ec_fatwall", "skyseed:ec_fattower", FAT_TOWER_POOL, "minecraft:air", false);

        anchor(m, bes, new BlockPos(4, 0, 4), "minecraft:end_stone");   // seats on the island (target minecraft:bottom)
        upJig(m, bes, 4, 8, 4);                                          // stacks the first tier directly above
        return shifted(new Built(m, bes), 1, 1);                         // room for the clasped corners
    }

    /** {@code fat_tower} (vanilla {@code fat_tower_base/middle/top}): a wide 5×5 climbable shaft reached by the start's
     *  east arm and pushed clear east of the tier lip (so it can't collide). An internal ladder climbs to its deck,
     *  where the End ship docks. */
    private static Built fatTower() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        shell(m, 0, 4, 0, 4, 0, 8);                 // floor y0, walls y1-7, deck (ceiling) y8
        bandedWalls(m, 4, 7);                       // the main tower's bands, so it reads as the same building
        m.remove(new BlockPos(3, 8, 2));            // ladder hole through the deck (east side, by the ship gangway)
        fill(m, 0, 0, 1, 2, 2, 2, AIR);             // the west doorway (the arm side)
        // Fins and a cornice on the two free sides only. West is the arm and east is the ship: one block further out on
        // either side and the jigsaw would reject this piece, and the ship with its elytra would go with it.
        for (final int z : new int[]{-1, 5}) {
            final Direction in = z < 0 ? Direction.SOUTH : Direction.NORTH;
            fill(m, 0, 4, 8, 8, z, z, upStair(in));
            fill(m, 0, 4, 9, 9, z, z, stair(in));
            for (final int x : new int[]{0, 4}) {
                m.put(new BlockPos(x, 0, z), END_BRICK);
                fill(m, x, x, 1, 7, z, z, PILLAR);
                m.put(new BlockPos(x, 8, z), PURPUR);
                m.put(new BlockPos(x, 9, z), ROD);
            }
        }
        // A parapet round the rest of the deck, open at the gangway.
        fill(m, 0, 0, 9, 9, 0, 4, stair(Direction.EAST));
        fill(m, 4, 4, 9, 9, 0, 4, stair(Direction.WEST));
        // The ladder climbs the EAST wall (by the ship), not the west wall: it used to run up z=2 of the west wall,
        // which is the doorway you enter through (so it blocked entry), and its deck exit faced the main stack — where
        // a side spire can grow a block off it and trap you on the ladder. On the east face you step in clear, and the
        // exit pops up beside the ship, away from the stack's spires.
        final BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
        for (int y = 1; y <= 8; y++) m.put(new BlockPos(3, y, 2), ladder);   // backed by the east wall, climbs to the deck
        fill(m, 2, 2, 3, 5, 0, 0, GLASS);           // tall magenta windows on the side walls and over the door
        fill(m, 2, 2, 3, 5, 4, 4, GLASS);
        fill(m, 0, 0, 4, 5, 2, 2, GLASS);
        m.put(new BlockPos(1, 9, 2), ROD);          // deck light, clear of the exit and the ship gangway
        jigAt(m, bes, 0, 1, 2, FrontAndTop.WEST_UP, "skyseed:ec_fattower", "skyseed:ec_dead", SHIP_POOL, "minecraft:air", false);  // the arm docks here
        jigAt(m, bes, 4, 9, 2, FrontAndTop.EAST_UP, "skyseed:ec_shipwall", "skyseed:ec_ship", SHIP_POOL, "minecraft:air", false);  // the ship docks here
        return shifted(new Built(m, bes), 0, 1);         // room for the north fins
    }

    /**
     * {@code ship} (vanilla {@code ship}): the End ship, docked level with the fat tower's deck. A 12-long hull on a
     * keel, tapering to a dragon-head bow; amidships a mast with two yards and a bellying sail; forward a cabin with the
     * brewing stand and the {@code end_ship} chest, which holds the guaranteed elytra. The keel hangs two blocks below
     * the deck, clear of the tower beside it.
     */
    private static Built ship() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState slab = SLAB.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
        final int deck = 2;
        final int rail = deck + 1;

        // Hull: keel, bottom, bevelled sides under the deck's edge, a planked deck; the bow narrows to one block.
        fill(m, 2, 7, 0, 0, 2, 2, along(Blocks.PURPUR_PILLAR, Direction.Axis.X));
        m.put(new BlockPos(1, 0, 2), upStair(Direction.EAST));
        m.put(new BlockPos(8, 0, 2), upStair(Direction.WEST));
        fill(m, 1, 8, 1, 1, 1, 3, PURPUR);
        fill(m, 0, 0, 1, 1, 1, 3, upStair(Direction.EAST));
        m.put(new BlockPos(9, 1, 1), upStair(Direction.SOUTH));
        m.put(new BlockPos(9, 1, 2), upStair(Direction.WEST));
        m.put(new BlockPos(9, 1, 3), upStair(Direction.NORTH));
        fill(m, 0, 9, deck, deck, 1, 3, END_BRICK);
        fill(m, 0, 8, deck, deck, 0, 0, upStair(Direction.SOUTH));
        fill(m, 0, 8, deck, deck, 4, 4, upStair(Direction.NORTH));
        m.put(new BlockPos(10, deck, 1), upStair(Direction.SOUTH));
        m.put(new BlockPos(10, deck, 2), PURPUR);
        m.put(new BlockPos(10, deck, 3), upStair(Direction.NORTH));
        m.put(new BlockPos(11, deck, 2), upStair(Direction.WEST));
        // Gunwales, stern lights, and the bow with its dragon head.
        for (final int z : new int[]{0, 4}) {
            for (int x = 0; x <= 8; x++) {
                m.put(new BlockPos(x, rail, z), x == 2 || x == 4 || x == 6 ? PILLAR : PURPUR);
            }
            m.put(new BlockPos(0, rail + 1, z), ROD);
        }
        m.put(new BlockPos(10, rail, 2), PURPUR);
        m.put(new BlockPos(10, rail + 1, 2), SLAB);
        m.put(new BlockPos(11, rail, 2), along(Blocks.PURPUR_PILLAR, Direction.Axis.X));
        m.put(new BlockPos(11, rail + 1, 2), Blocks.DRAGON_HEAD.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 4));   // looking east off the bow (4 = E for a head)

        // The cabin in the bow: open to the deck, windows either side, a railed roof.
        fill(m, 6, 6, rail, rail + 1, 1, 1, PILLAR);
        fill(m, 6, 6, rail, rail + 1, 3, 3, PILLAR);
        fill(m, 9, 9, rail, rail + 1, 1, 3, PURPUR);
        fill(m, 6, 8, rail + 2, rail + 2, 1, 3, slab);
        m.put(new BlockPos(6, rail + 2, 1), PURPUR);
        m.put(new BlockPos(6, rail + 2, 3), PURPUR);
        fill(m, 9, 9, rail + 2, rail + 2, 1, 3, stair(Direction.WEST));
        for (final int z : new int[]{0, 4}) {
            m.put(new BlockPos(7, rail + 1, z), GLASS);
            m.put(new BlockPos(8, rail + 1, z), PURPUR);
            fill(m, 7, 8, rail + 2, rail + 2, z, z, stair(z == 0 ? Direction.SOUTH : Direction.NORTH));
        }
        m.put(new BlockPos(8, rail, 1), Blocks.BREWING_STAND.defaultBlockState());
        m.put(new BlockPos(8, rail, 2), Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        bes.put(new BlockPos(8, rail, 2), lootChest("skyseed:chests/end_ship"));
        m.put(new BlockPos(8, rail, 3), ROD);

        // Mast, two yards, and a sail that bellies out toward the bow.
        fill(m, 3, 3, rail, rail + 8, 2, 2, PILLAR);
        m.put(new BlockPos(3, rail + 9, 2), ROD);
        for (final int z : new int[]{0, 1, 3, 4}) {
            m.put(new BlockPos(3, rail + 3, z), along(Blocks.PURPUR_PILLAR, Direction.Axis.Z));
            m.put(new BlockPos(3, rail + 7, z), along(Blocks.PURPUR_PILLAR, Direction.Axis.Z));
        }
        for (int row = 3; row <= 7; row++) {
            final BlockState cloth = (row == 3 || row == 5 ? Blocks.PURPLE_WOOL : Blocks.MAGENTA_WOOL).defaultBlockState();
            for (int z = 0; z <= 4; z++) {
                final boolean belly = row > 3 && row < 7 && z > 0 && z < 4;
                m.put(new BlockPos(belly ? 5 : 4, rail + row, z), cloth);
            }
        }
        jigAt(m, bes, 0, rail, 2, FrontAndTop.WEST_UP, "skyseed:ec_ship", "skyseed:ec_dead", SHIP_POOL, "minecraft:air", false);  // docks at the fat tower deck
        return new Built(m, bes);
    }

    /** A stacking tier (vanilla {@code second_/third_floor}): an 11×11 lip floor overhanging 9×9 walls (the stepped
     *  silhouette), a stair parapet, magenta windows, corner rods, and DOWN/UP connectors so tiers chain vertically.
     *  {@code wallTop} sets the wall height; {@code accents} bands the walls with end-stone brick (the floor_b variant). */
    private static Built floorTier(int wallTop, boolean accents) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int ceil = wallTop + 1;

        for (int x = 0; x <= 10; x++) for (int z = 0; z <= 10; z++) m.put(new BlockPos(x, 0, z), PURPUR);  // 11×11 lip floor
        corbel(m);                                                                                         // bevel the overhang underside
        for (int x = 1; x <= 9; x++) {                                                                     // 9×9 walls (overhang 1)
            for (int z = 1; z <= 9; z++) {
                m.put(new BlockPos(x, ceil, z), PURPUR);                                                   // ceiling
                final boolean perim = x == 1 || x == 9 || z == 1 || z == 9;
                final boolean corner = (x == 1 || x == 9) && (z == 1 || z == 9);
                // Purpur-pillar pilasters at each wall's quarter points split the flat 9-wide face into vertical bays.
                final boolean pilaster = perim && !corner && (x == 3 || x == 7 || z == 3 || z == 7);
                for (int y = 1; y <= wallTop; y++) {
                    // An end-stone-brick foundation course (y1) on every tier; floor_b bands more courses (accents).
                    final BlockState w = corner || pilaster ? PILLAR
                            : (y == 1 || (accents && (y == 2 || y == wallTop)) ? END_BRICK : PURPUR);
                    if (perim) m.put(new BlockPos(x, y, z), w);
                    else m.put(new BlockPos(x, y, z), AIR);
                }
            }
        }
        // Tall magenta windows centred in each wall bay (2 high) break up the vertical face.
        for (final int[] g : new int[][]{{5, 1}, {5, 9}, {1, 5}, {9, 5}}) {
            m.put(new BlockPos(g[0], 3, g[1]), GLASS);
            m.put(new BlockPos(g[0], 4, g[1]), GLASS);
        }
        parapet(m, 1);
        for (final int[] c : new int[][]{{0, 1, 0}, {10, 1, 0}, {0, 1, 10}, {10, 1, 10}}) m.put(new BlockPos(c[0], c[1], c[2]), ROD);

        // Outward branches at the lip edges (their destination cells are clear of the lip, so a tower won't collide).
        sideJig(m, bes, 0, 3, 5, FrontAndTop.WEST_UP);
        sideJig(m, bes, 10, 3, 5, FrontAndTop.EAST_UP);
        downJig(m, bes, 5, 0, 5);        // underside seat — mates the tier below
        upJig(m, bes, 5, ceil, 5);       // stacks the next tier/roof
        return new Built(m, bes);
    }

    /** The cap (vanilla {@code third_roof}): the lip + parapet, then a stepped purpur ziggurat crowned with an end rod. */
    private static Built roof() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();

        for (int x = 0; x <= 10; x++) for (int z = 0; z <= 10; z++) m.put(new BlockPos(x, 0, z), PURPUR);  // lip floor
        corbel(m);                                                                                         // bevel the overhang underside
        parapet(m, 1);
        for (final int[] c : new int[][]{{0, 1, 0}, {10, 1, 0}, {0, 1, 10}, {10, 1, 10}}) m.put(new BlockPos(c[0], c[1], c[2]), ROD);
        // Stepped ziggurat: each ring inset 1 and a block higher.
        for (int step = 1; step <= 3; step++) {
            final int lo = step, hi = 10 - step, y = step;
            for (int x = lo; x <= hi; x++) for (int z = lo; z <= hi; z++) m.put(new BlockPos(x, y, z), step == 3 ? SLAB : PURPUR);
        }
        for (int y = 4; y <= 6; y++) m.put(new BlockPos(5, y, 5), PILLAR);   // central spire
        m.put(new BlockPos(5, 7, 5), ROD);                                  // crowning light

        downJig(m, bes, 5, 0, 5);        // underside seat only — no UP connector, so the roof caps the stack
        return new Built(m, bes);
    }

    // ---- thin side towers (Phase 2) --------------------------------------------------------------------------------

    /** A purpur perimeter ring of the 3×3 footprint at height {@code y} (the 1×1 core stays a hollow shaft). */
    private static void tube(Map<BlockPos, BlockState> m, int y) {
        for (int x = 0; x <= 2; x++) {
            for (int z = 0; z <= 2; z++) {
                if (x != 1 || z != 1) {
                    // Pillar grain on the four corners gives the slender spires a vertical line instead of a flat shaft.
                    final boolean corner = (x == 0 || x == 2) && (z == 0 || z == 2);
                    m.put(new BlockPos(x, y, z), corner ? PILLAR : PURPUR);
                }
            }
        }
    }

    /** {@code tower_base} (vanilla {@code tower_base}): a slender 3×3 shaft that stems off a tier's side and rises into
     *  a spire. The stem is rotated to whatever side it attaches; the body cantilevers over the void like vanilla. */
    private static Built towerBase() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        for (int x = 0; x <= 2; x++) for (int z = 0; z <= 2; z++) m.put(new BlockPos(x, 0, z), PURPUR);  // floor
        for (int y = 1; y <= 4; y++) tube(m, y);                                                          // shaft walls
        branchStem(m, bes, 2, 2, 1, FrontAndTop.EAST_UP);   // stems toward the tier (the jigsaw spins it to any side)
        towerUp(m, bes, 1, 4, 1);                            // rises into tower_piece / tower_top
        return new Built(m, bes);
    }

    /** {@code tower_piece} (vanilla {@code tower_piece}): a stacking 3×3 shaft segment with a window and an inner rod. */
    private static Built towerPiece() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        for (int y = 0; y <= 3; y++) tube(m, y);
        m.put(new BlockPos(0, 2, 1), GLASS);    // a magenta window
        m.put(new BlockPos(1, 1, 1), ROD);      // inner light
        towerDown(m, bes, 1, 0, 1);
        towerUp(m, bes, 1, 3, 1);
        return new Built(m, bes);
    }

    /** {@code tower_top} (vanilla {@code tower_top}): caps the spire with a roof and crowning end rods. */
    private static Built towerTop() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        for (int y = 0; y <= 2; y++) tube(m, y);
        for (int x = 0; x <= 2; x++) for (int z = 0; z <= 2; z++) m.put(new BlockPos(x, 3, z), PURPUR);  // cap
        for (final int[] c : new int[][]{{0, 4, 0}, {2, 4, 0}, {0, 4, 2}, {2, 4, 2}, {1, 4, 1}}) m.put(new BlockPos(c[0], c[1], c[2]), ROD);
        towerDown(m, bes, 1, 0, 1);             // no UP — caps the spire
        return new Built(m, bes);
    }

    // ---- bridges + a second section (Phase 3) ----------------------------------------------------------------------

    /** A 3-wide walkway from {@code x0..x1} at height {@code y}: an end-stone-brick path flanked by purpur kerbs + rails. */
    private static void deck(Map<BlockPos, BlockState> m, int x0, int x1, int y) {
        for (int x = x0; x <= x1; x++) {
            m.put(new BlockPos(x, y, 1), END_BRICK);
            m.put(new BlockPos(x, y, 0), PURPUR);
            m.put(new BlockPos(x, y, 2), PURPUR);
            m.put(new BlockPos(x, y + 1, 0), PURPUR);
            m.put(new BlockPos(x, y + 1, 2), PURPUR);
        }
        m.put(new BlockPos(x0, y + 2, 0), ROD);     // an end-rod lamp on each rail at the span's near end
        m.put(new BlockPos(x0, y + 2, 2), ROD);
    }

    /** {@code bridge_end} (vanilla {@code bridge_end}): the span that leaves a tier and heads out over the void. */
    private static Built bridgeEnd() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        deck(m, 0, 3, 0);
        branchStem(m, bes, 3, 1, 1, FrontAndTop.EAST_UP);   // mates a tier's side branch
        bridgeOut(m, bes, 0, 1, 1, FrontAndTop.WEST_UP);    // continues the span outward
        return new Built(m, bes);
    }

    /** {@code bridge_piece} (vanilla {@code bridge_piece}): a straight span segment. */
    private static Built bridgePiece() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        deck(m, 0, 3, 0);
        bridgeIn(m, bes, 3, 1, 1, FrontAndTop.EAST_UP);
        bridgeOut(m, bes, 0, 1, 1, FrontAndTop.WEST_UP);
        return new Built(m, bes);
    }

    /** {@code bridge_stairs} (vanilla {@code bridge_gentle/steep_stairs}): a span that steps down two blocks. */
    private static Built bridgeStairs() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        deck(m, 3, 3, 2);   // east step (enters high)
        deck(m, 2, 2, 1);   // middle step
        deck(m, 0, 1, 0);   // west (leaves low)
        bridgeIn(m, bes, 3, 3, 1, FrontAndTop.EAST_UP);
        bridgeOut(m, bes, 0, 1, 1, FrontAndTop.WEST_UP);
        return new Built(m, bes);
    }

    /** {@code wing} (a bridge-reached {@code base_floor}): a second 7×7 section out over the void — its own treasure
     *  and an UP seat, so it stacks its own tiers (and may sprout more spires/spans). */
    private static Built wing() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        shell(m, 0, 6, 0, 6, 0, 7);
        bandedWalls(m, 6, 6, 2, 4);                         // as the tiers it stacks, framing the windows and the bridge door
        for (final int[] g : new int[][]{{3, 0}, {3, 6}, {0, 3}}) {    // a tall magenta window in the other three walls
            fill(m, g[0], g[0], 3, 4, g[1], g[1], GLASS);
        }
        hipRoofCourse(m, Blocks.PURPUR_STAIRS, 0, 6, 0, Half.TOP);     // it hangs over the void: bevel the underside
        fill(m, 6, 6, 1, 2, 3, 3, AIR);         // the east-wall opening where the bridge lands (the bridgeIn below is its
                                                // lower half): a 2-tall doorway
        m.put(new BlockPos(6, 0, 3), PURPUR);   // and a full sill under it
        treasure(m, bes, 2, 3, Direction.EAST);
        cornerLights(m, 1, 5);
        cornice(m, 1, 5, 6);
        bridgeIn(m, bes, 6, 1, 3, FrontAndTop.EAST_UP);     // the bridge lands on the east wall
        upJig(m, bes, 3, 7, 3);                             // stacks its own tiers
        return new Built(m, bes);
    }
}
