package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>Band 2</b> Iron's Spells & Spellbooks buildings of {@code VARIETYSTRUCTUREPLAN.md} §3 (B20–B22) — three
 * {@code requires}-gated "rare" surprise builds that germinate on an ordinary island only when <b>Iron's Spells</b> is
 * installed: a small <b>Wizard's Hut</b>, a <b>Wizard's Tower</b>, and a <b>Cursed Obelisk</b>.
 *
 * <p><b>Unlike the Create/IE/AE2 batches, these are all-vanilla architecture</b> (stone/wood/bookshelves/candles/
 * blackstone). Iron's Spells is a mob-and-item mod, not a block mod, so the "Iron's" flavour comes from (1) the
 * {@code requires: ["irons_spellbooks"]} gate — they only appear with the mod — (2) the theme {@code mobs} pack (mages,
 * resolve-then-skipped without the mod), and (3) the loot: {@code skyseed:chests/irons_wizard} (vanilla arcane scrap) +
 * inert {@code add_drop} GLMs layering a token <b>Arcane Essence</b> / <b>Common Ink</b>. So there is no {@code modNames}
 * side-map here, and the assembly gametests assert the vanilla structure directly.
 *
 * <p><b>D4 gate-safety (IRONSPELLSPLAN / §5).</b> Loot is the low tier only — arcane essence + common ink (common crafting
 * mats) — never an <b>Upgrade Orb</b>, a top-tier ink, or a high-tier/named scroll (those stay the reward of the mod's
 * own deadly explore structures via the existing {@code irons_upgrade_orb} GLM).
 */
public final class IronsRuinsTemplates {
    private IronsRuinsTemplates() {}

    private static final String SCRAP = "skyseed:chests/irons_wizard";

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("wizard_hut/hut.nbt"), wizardHut());
        writeIfAbsent(base.resolve("wizard_tower/tower.nbt"), wizardTower());
        writeIfAbsent(base.resolve("cursed_obelisk/obelisk.nbt"), cursedObelisk());
    }

    /**
     * The <b>Small Wizard's Hut</b> (B20) — a hedge-wizard's cottage under a <em>wizard's hat</em>, not a box: a timber frame on
     * a cobble foot with white walls between, glowing windows with shutters, and a roof with a wide brim, a purple band with a
     * lit buckle and a tip that has bent over and carries a lantern. Vines climb the walls and mushrooms grow by the door.
     * Inside, a bookshelf wall, a brewing stand beside a water cauldron, a lectern, an amethyst focus, a rug, candles, a cobweb
     * and the wizard's chest, with the lantern behind the buckle overhead. All vanilla. Fits Forest / Meadow; the theme's
     * {@code mobs} pack (an apprentice mage) keeps it. Laid out round its anchor at (0, 0).
     */
    private static Built wizardHut() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState mossyCobble = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        final BlockState white = Blocks.CALCITE.defaultBlockState();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();

        // The floor, and the walls: a cobble foot, white above it, logs at the corners, a plate on top.
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                put(m, mix(x + 3, 0, z + 3, brick, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), brick,
                        Blocks.CRACKED_STONE_BRICKS.defaultBlockState()), x, 0, z);
                if (!roofRing(x, z, -2, 2)) {
                    continue;
                }
                put(m, plank, x, 4, z);
                if (Math.abs(x) == 2 && Math.abs(z) == 2) {
                    fill(m, x, x, 1, 3, z, z, log);
                } else {
                    put(m, mix(x + 3, 1, z + 3, cobble, mossyCobble, cobble), x, 1, z);
                    fill(m, x, x, 2, 3, z, z, white);
                }
            }
        }
        // The door under its hood, and a tall window on both sides.
        clear(m, 0, 1, -2, 0, 2, -2);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.X), 0, 3, -2);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), 0, 3, -3);
        put(m, Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState(), -2, 2, 0, -2, 3, 0, 2, 2, 0, 2, 3, 0);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.EAST), 3, 2, -1, 3, 2, 1);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.WEST), -3, 2, -1, -3, 2, 1);

        // The hat: a wide brim, the band with its buckle, the cone and the bent tip.
        hipRoofCourse(m, Blocks.SPRUCE_STAIRS, -3, 3, 4, Half.BOTTOM);
        hipRoofCourse(m, Blocks.SPRUCE_STAIRS, -2, 2, 5, Half.BOTTOM);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM), -2, 5, 1);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), 3, 4, -1);
        cove(m, Blocks.SPRUCE_STAIRS, -1, 1, 5);
        fill(m, -1, 1, 6, 6, -1, 1, Blocks.PURPLE_WOOL.defaultBlockState());
        put(m, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), 0, 6, -1);
        put(m, hangingLantern(), 0, 6, 0, 2, 8, 0);
        hipRoofCourse(m, Blocks.SPRUCE_STAIRS, -1, 1, 7, Half.BOTTOM);
        put(m, plank, 0, 7, 0, 0, 8, 0, 1, 9, 0);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), 1, 8, 0);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), 0, 9, 0);
        put(m, Blocks.SPRUCE_SLAB.defaultBlockState(), 2, 9, 0);

        // Inside, the middle kept clear for the mage.
        put(m, Blocks.BOOKSHELF.defaultBlockState(), -1, 1, 1, -1, 2, 1, 1, 1, 1);
        put(m, candles(Blocks.CANDLE, 3), -1, 3, 1);
        put(m, Blocks.AMETHYST_BLOCK.defaultBlockState(), 1, 2, 1);
        put(m, Blocks.AMETHYST_CLUSTER.defaultBlockState(), 1, 3, 1);
        put(m, Blocks.BREWING_STAND.defaultBlockState(), -1, 1, -1);
        put(m, waterCauldron(3), -1, 1, 0);
        put(m, Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 1, 1, -1);
        put(m, Blocks.COBWEB.defaultBlockState(), -1, 4, -1);
        put(m, Blocks.PURPLE_CARPET.defaultBlockState(), 0, 1, 0, 0, 1, 1);
        m.put(new BlockPos(1, 1, 0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(1, 1, 0), StructureParts.lootChest(SCRAP));

        // Outside: the path, pots by the door, mushrooms, a log, vines.
        put(m, mossyCobble, 0, 0, -3, 0, 0, -4);
        put(m, Blocks.GRAVEL.defaultBlockState(), 1, 0, -3);
        put(m, Blocks.POTTED_RED_MUSHROOM.defaultBlockState(), -1, 1, -3);
        put(m, Blocks.POTTED_FERN.defaultBlockState(), 2, 1, -3);
        put(m, Blocks.PODZOL.defaultBlockState(), -2, 0, -3, -3, 0, -2);
        put(m, Blocks.RED_MUSHROOM.defaultBlockState(), -2, 1, -3);
        put(m, Blocks.BROWN_MUSHROOM.defaultBlockState(), -3, 1, -2);
        put(m, along(Blocks.SPRUCE_LOG, Direction.Axis.X), 1, 1, 3);
        put(m, Blocks.FERN.defaultBlockState(), 3, 1, -2, 2, 1, 3);
        put(m, vine(Direction.EAST), -3, 1, 2, -3, 2, 2, -3, 3, 2);
        put(m, vine(Direction.WEST), 3, 2, 2, 3, 3, 2);
        put(m, vine(Direction.NORTH), -1, 1, 3, -1, 2, 3, -1, 3, 3, 1, 3, 3);

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:cracked_stone_bricks");
        return shifted(new Built(m, bes), 3, 4);
    }

    /**
     * The <b>Wizard's Tower</b> (B21) — a mage's study risen over the land, <em>not a box</em> by nature: a 5×5
     * stone-brick tower six courses tall (two storeys split by a plank floor, joined by a ladder), arrow-slit + glass
     * windows, a small railed balcony, and a tall dark-oak <b>witch's hat</b> of a roof: a brim flaring out on a stone
     * cornice, a lit window in the crown, a bent tip with a soul lantern on it, and one corner of the brim torn off.
     * Mossy buttresses seat the shaft and a stone hood covers the door. The lower floor holds a
     * bookshelf study; the upper the wizard's alchemy — a brewing stand, an amethyst focus, candles, and the chest. All
     * vanilla, weathered with moss + cobwebs. Fits Rocky / Ancient; the theme's {@code mobs} pack (two mages) holds it.
     */
    private static Built wizardTower() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final int max = 4, mid = 2;

        // The shaft: 5×5 weathered stone-brick walls, six courses (y1..6), with a doorway and windows.
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                m.put(new BlockPos(x, 0, z), Blocks.STONE_BRICKS.defaultBlockState());
                final boolean perim = x == 0 || x == max || z == 0 || z == max;
                if (perim) {
                    for (int y = 1; y <= 6; y++) {
                        m.put(new BlockPos(x, y, z), weathered(x, y + z));
                    }
                }
            }
        }
        m.remove(new BlockPos(mid, 1, 0));
        m.remove(new BlockPos(mid, 2, 0)); // doorway
        for (final BlockPos slit : new BlockPos[]{
                new BlockPos(0, 3, 2), new BlockPos(2, 4, max), new BlockPos(0, 5, 2)}) {
            m.put(slit, Blocks.GLASS_PANE.defaultBlockState());
        }
        // A mid floor at y3 (splits the two storeys) with a ladder hatch, and a ladder up the west wall.
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                if (!(x == 1 && z == 1)) { // the ladder hatch
                    m.put(new BlockPos(x, 3, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
                }
            }
        }
        for (int y = 1; y <= 5; y++) {
            m.put(new BlockPos(1, y, 1), Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        }
        // A railed balcony off the east wall (the anti-box protrusion): a 2-tall doorway in the wall and a stone ledge
        // under it, carried by the wall as upside-down stairs.
        m.remove(new BlockPos(max, 4, 2));
        m.remove(new BlockPos(max, 5, 2)); // the balcony doorway
        for (int z = 1; z <= 3; z++) {
            m.put(new BlockPos(max + 1, 3, z), stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP));
            m.put(new BlockPos(max + 1, 4, z), Blocks.SPRUCE_FENCE.defaultBlockState());
        }
        // Mossy buttresses against both faces of every corner, a hood over the door, a barrel to set a light on.
        for (final int c : new int[]{0, max}) {
            buttress(m, -1, c, Direction.EAST);
            buttress(m, max + 1, c, Direction.WEST);
            buttress(m, c, -1, Direction.SOUTH);
            buttress(m, c, max + 1, Direction.NORTH);
        }
        for (int x = 1; x <= 3; x++) {
            m.put(new BlockPos(x, 3, -1), stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.TOP));
        }
        m.put(new BlockPos(3, 1, -1), Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(3, 2, -1), litCandle(Blocks.CANDLE));
        for (int y = 3; y <= 5; y++) {
            m.put(new BlockPos(-1, y, 3), vine(Direction.EAST));
            m.put(new BlockPos(1, y, max + 1), vine(Direction.NORTH));
        }
        m.put(new BlockPos(-1, 5, 1), vine(Direction.EAST));
        m.put(new BlockPos(-1, 4, 1), vine(Direction.EAST));
        m.put(new BlockPos(1, 2, max + 1), vine(Direction.NORTH));

        // The witch's hat (y6+), hollow up to the crown: stone cornice, wide brim, straight crown with patched boards and
        // a window lit from inside, then a peak that bends over to the east.
        final BlockState hat = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        final BlockState patch = Blocks.SPRUCE_PLANKS.defaultBlockState();
        hipRoofCourse(m, Blocks.STONE_BRICK_STAIRS, -1, max + 1, 6, Half.TOP);
        hipRoofCourse(m, Blocks.DARK_OAK_STAIRS, -1, max + 1, 7, Half.BOTTOM);
        hipRoofCourse(m, Blocks.DARK_OAK_STAIRS, 0, max, 8, Half.BOTTOM);
        fill(m, 1, 3, 9, 9, 1, 3, hat);
        m.put(new BlockPos(1, 9, 1), patch);
        m.put(new BlockPos(2, 9, 3), patch);
        m.put(new BlockPos(3, 9, 3), patch);
        m.put(new BlockPos(mid, 9, 1), Blocks.GLASS_PANE.defaultBlockState());
        hipRoofCourse(m, Blocks.DARK_OAK_STAIRS, 1, 3, 10, Half.BOTTOM);
        fill(m, mid, mid, 10, 12, mid, mid, hat);
        m.put(new BlockPos(mid, 9, mid), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        m.put(new BlockPos(mid, 13, mid), stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(3, 13, mid), hat);
        m.put(new BlockPos(3, 14, mid), Blocks.DARK_OAK_FENCE.defaultBlockState());
        m.put(new BlockPos(3, 12, mid), Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        m.remove(new BlockPos(max, 7, -1)); // the torn corner of the brim
        m.remove(new BlockPos(max + 1, 7, -1));

        // Lower floor — the study (bookshelves + a lectern); upper floor — the alchemy (brewing + amethyst + the chest).
        m.put(new BlockPos(1, 1, 3), Blocks.BOOKSHELF.defaultBlockState());
        m.put(new BlockPos(1, 2, 3), Blocks.BOOKSHELF.defaultBlockState());
        m.put(new BlockPos(3, 1, 3), Blocks.BOOKSHELF.defaultBlockState());
        m.put(new BlockPos(3, 1, 1), Blocks.LECTERN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        m.put(new BlockPos(1, 1, 2), litCandle(Blocks.CANDLE));
        m.put(new BlockPos(3, 4, 3), Blocks.BREWING_STAND.defaultBlockState());
        m.put(new BlockPos(3, 4, 2), Blocks.AMETHYST_BLOCK.defaultBlockState());
        m.put(new BlockPos(2, 4, 3), litCandle(Blocks.CANDLE));
        m.put(new BlockPos(2, 5, 2), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(3, 4, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(3, 4, 1), StructureParts.lootChest(SCRAP)); // air above at (3,5,1)

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:stone_bricks");
        return shifted(new Built(m, bes), 1, 1);
    }

    /** A two-high stone buttress at {@code (x, z)}, its sloped top leaning on the wall on its {@code wall} side. */
    private static void buttress(Map<BlockPos, BlockState> m, int x, int z, Direction wall) {
        final boolean mossy = x < z; // the damp side: west and south
        m.put(new BlockPos(x, 1, z), (mossy ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState());
        m.put(new BlockPos(x, 2, z), stair(mossy ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, wall, Half.BOTTOM));
    }

    /**
     * The <b>Cursed Obelisk</b> (B22) — a necromancer's dark monument: a spire of blackstone brick and deepslate on a stepped
     * foot, with a band of runes that weep crying obsidian and a shaft that has snapped off at a slant. The tip lies in pieces
     * behind it, on ground that has died in a ragged ring. In front stands the altar, with a skull between black candles and
     * a soul lantern at both ends, one of them on a post that has lost its top; the niche behind it is where the necromancer
     * presides. Bones, a wither rose and the grave-goods chest lie at the sides. All vanilla. Fits Ancient / Badlands; the
     * theme's {@code mobs} pack (a necromancer) presides. Laid out round its anchor at (0, 0).
     */
    private static Built cursedObelisk() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Block stairs = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS;
        final BlockState brick = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        final BlockState cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        final BlockState stone = Blocks.BLACKSTONE.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        final BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        final BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        final BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState();
        final BlockState post = Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();

        // Dead ground round a paved floor.
        put(m, Blocks.SOUL_SOIL.defaultBlockState(), -2, 0, -3, -1, 0, -3, 1, 0, -3, 2, 0, -3, -3, 0, -2, 3, 0, -2, -3, 0, -1, 3, 0, -1,
                -4, 0, 0, 3, 0, 0, -3, 0, 1, 3, 0, 1, 3, 0, 2, -2, 0, 3, -1, 0, 3, 1, 0, 3, 2, 0, 3, 0, 0, 4);
        put(m, Blocks.COARSE_DIRT.defaultBlockState(), -3, 0, 0, 0, 0, 3);
        put(m, stone, 0, 0, -3);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                put(m, mix(x + 3, 0, z + 3, brick, stone, cracked, Blocks.POLISHED_BLACKSTONE.defaultBlockState()), x, 0, z);
            }
        }

        // The spire: a stepped foot, a core three high with its runes, a shoulder that draws in, and the snapped shaft.
        hipRoofCourse(m, stairs, -2, 2, 1, Half.BOTTOM);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 1; y <= 4; y++) {
                    put(m, mix(x, y, z, brick, deepslate, cracked, brick, stone), x, y, z);
                }
                if (x != 0 && z != 0) {
                    put(m, hipRoofStair(stairs, x, z, -1, 1), x, 4, z);
                }
            }
        }
        clear(m, 1, 4, 1);
        put(m, hipRoofStair(stairs, 1, 1, -1, 1), 1, 3, 1);
        put(m, chiseled, -1, 2, 0, 1, 2, 0, 0, 2, 1, -1, 1, -1, 1, 1, -1);
        put(m, crying, -1, 3, 0, 1, 3, 0, 0, 3, 1, 0, 4, -1, 0, 7, 0);
        put(m, obsidian, 0, 3, 0, 0, 4, 0);
        put(m, stair(stairs, Direction.SOUTH, Half.BOTTOM), 0, 5, -1);
        put(m, stair(stairs, Direction.NORTH, Half.BOTTOM), 0, 5, 1);
        put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -1, 5, 0);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), 1, 5, 0, 0, 9, 0);
        put(m, deepslate, 0, 5, 0);
        put(m, Blocks.POLISHED_BASALT.defaultBlockState(), 0, 6, 0, 0, 8, 0);

        // The niche, open to the front, and the altar before it.
        clear(m, 0, 1, -2, 0, 1, -1, 0, 2, -1, 0, 1, 0, 0, 2, 0);
        put(m, stair(stairs, Direction.SOUTH, Half.TOP), 0, 3, -1);
        put(m, brick, -1, 2, -1);
        put(m, cracked, 1, 2, -1);
        fill(m, -1, 1, 1, 1, -3, -3, topSlab(Blocks.POLISHED_BLACKSTONE_SLAB));
        put(m, Blocks.SKELETON_SKULL.defaultBlockState(), 0, 2, -3); // rotation 0 looks north, away from the spire
        put(m, candles(Blocks.BLACK_CANDLE, 3), -1, 2, -3);
        put(m, candles(Blocks.BLACK_CANDLE, 2), 1, 2, -3);
        put(m, post, -2, 1, -3, -2, 2, -3, 2, 1, -3);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), -2, 3, -3, 2, 2, -3);

        // The tip, where it came down, and rubble.
        put(m, along(Blocks.POLISHED_BASALT, Direction.Axis.X), -1, 1, 3, 0, 1, 3);
        put(m, crying, 1, 1, 3);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), 2, 1, 3);
        put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -2, 1, 3);
        put(m, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState(), -3, 1, 1);
        put(m, Blocks.BLACKSTONE_SLAB.defaultBlockState(), 3, 1, -1, 3, 1, 2);

        // Bones, a rose, and the grave goods with their back to the spire.
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.X), -3, 1, 0);
        put(m, along(Blocks.BONE_BLOCK, Direction.Axis.Z), 3, 1, 1);
        put(m, Blocks.WITHER_ROSE.defaultBlockState(), -3, 1, -1);
        m.put(new BlockPos(3, 1, 0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(3, 1, 0), StructureParts.lootChest(SCRAP));

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:polished_blackstone");
        return shifted(new Built(m, bes), 4, 3);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------------------------------------------

    /** Whether {@code (x, z)} is on the rim of the {@code [lo, hi]} square (a roof-ring cell, i.e. a sloped stair). */
    private static boolean roofRing(int x, int z, int lo, int hi) {
        return x == lo || x == hi || z == lo || z == hi;
    }

    /** A lit single candle of the given candle block. */
    private static BlockState litCandle(Block candle) {
        return candle.defaultBlockState().setValue(BlockStateProperties.LIT, true);
    }

    /** A deterministic weathered stone-brick mix (plain / mossy / cracked). */
    private static BlockState weathered(int a, int b) {
        return switch (Math.floorMod(a * 7 + b * 13, 5)) {
            case 0 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case 1 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    /** {@code count} lit candles of the given block. */
    private static BlockState candles(Block candle, int count) {
        return litCandle(candle).setValue(BlockStateProperties.CANDLES, count);
    }

    /** A lantern on the underside of the block above it. */
    private static BlockState hangingLantern() {
        return Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true);
    }

    /** A ring of upside-down stairs under the ceiling of a room {@code [lo, hi]}, their full side against the wall. */
    private static void cove(Map<BlockPos, BlockState> m, Block stairs, int lo, int hi, int y) {
        for (int x = lo; x <= hi; x++) {
            for (int z = lo; z <= hi; z++) {
                if (!roofRing(x, z, lo, hi)) {
                    continue;
                }
                final boolean north = z == lo;
                final boolean corner = (x == lo || x == hi) && (north || z == hi);
                final Direction wall = north ? Direction.NORTH : z == hi ? Direction.SOUTH : x == lo ? Direction.WEST : Direction.EAST;
                put(m, stair(stairs, wall, Half.TOP).setValue(StairBlock.SHAPE, !corner ? StairsShape.STRAIGHT
                        : north == (x == hi) ? StairsShape.INNER_RIGHT : StairsShape.INNER_LEFT), x, y, z);
            }
        }
    }
}
