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
 * The <b>Band 3</b> multi-mod <em>epic</em> set-pieces of {@code VARIETYSTRUCTUREPLAN.md} §3 (B26–B30) — the rarest
 * surprise buildings, each gated on <b>two</b> mods ({@code requires: [modA, modB]}) so they only germinate where the
 * whole combo is installed. Like the Band-2 batches, any modded machinery is authored with the {@code modNames} side-map
 * (a vanilla analog carries the property serialisation; the emitted {@code .nbt} palette {@code Name} is swapped to the
 * real mod id — see {@link StructureWriter} / {@link CreateRuinsTemplates}). Because a mod-heavy build resolves to AIR
 * without its mods, each carries a deliberate <b>vanilla shell</b> as the assertable gametest anchor.
 *
 * <p><b>D4 — the compounding gate (§5).</b> A two-mod build must be gate-safe against <em>both</em> mods' progressions:
 * every machine/forge/controller is an empty <b>husk</b> and the loot is scrap + flavour from each mod (never a working
 * setup, never a gate-key). Per build, the loot is audited against both deny-lists.
 */
public final class MultiModRuinsTemplates {
    private MultiModRuinsTemplates() {}

    private static final String CREATE = "create:";
    private static final String MA = "mysticalagriculture:";
    private static final String IE = "immersiveengineering:";
    private static final String AE = "ae2:";
    private static final String TREATED_STAIRS = IE + "stairs_treated_wood_horizontal";

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("magitech_workshop/workshop.nbt"), magitechWorkshop());
        writeIfAbsent(base.resolve("essence_farm/farm.nbt"), automatedEssenceFarm());
        writeIfAbsent(base.resolve("substation/substation.nbt"), feToMeSubstation());
        writeIfAbsent(base.resolve("distillery/distillery.nbt"), alchemistsDistillery());
        writeIfAbsent(base.resolve("freight_depot/depot.nbt"), skyFreightDepot());
    }

    /**
     * The <b>Magitech Workshop</b> (B26, <b>Create + Iron's Spells</b>) — an arcane-forge workshop where a mage once
     * married cogwork to spellcraft, long abandoned. <em>Not a box</em>: a stone house on casing corner posts under a
     * steep dark roof, a great cogwheel hung over the door as the guild's sign. The middle of its east side has come down:
     * the wall lies outside, and over the gap only broken rafters are left. Inside, a hand crank turns an axle through the
     * wall to a cogwheel and a {@code mechanical_press} (one free block above its bed, as Create wants it); the
     * <b>arcane</b> half has an enchanting table under a purple skylight, amethyst, books, a lectern and a brewing stand,
     * and a forge with a blue fire under a tall brick flue on which crystals have taken root. Iron's Spells is a mob/item
     * mod, so the arcane fittings are all vanilla (and the assertable gametest shell); the "Iron's" flavour is the two
     * mages of the theme {@code mobs} pack and the loot. Fits Rocky. Laid out round its anchor at (0, 0), the door to +Z.
     *
     * <p><b>D4.</b> Create side: only {@code andesite_casing}, shafts, cogwheels, a crank and one {@code mechanical_press}
     * — nothing past andesite; loot tops out at {@code andesite_alloy} (never brass / precision mechanisms).
     * Iron's side: loot is {@code arcane_essence} + a {@code blank_rune} (an uninscribed base rune, inert without a gated
     * Upgrade Orb) — never a spellbook, a named scroll or an Upgrade Orb.
     */
    private static Built magitechWorkshop() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        workshopWalls(m, mods);
        workshopRoof(m, mods);
        workshopForge(m, mods);
        workshopCollapse(m, mods);
        workshopInside(m, mods);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), null, 2, 1, -1);
        bes.put(new BlockPos(2, 1, -1), StructureParts.lootChest("skyseed:chests/magitech_scrap"));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:andesite");
        return shifted(built(m, bes, mods), 4, 5);
    }

    /** The floor, the stone walls between casing posts, the door and the purple windows, and what stands by the doorstep. */
    private static void workshopWalls(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState[] floor = {Blocks.ANDESITE.defaultBlockState(), Blocks.POLISHED_ANDESITE.defaultBlockState(),
                Blocks.POLISHED_ANDESITE.defaultBlockState(), Blocks.STONE.defaultBlockState()};
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                lay(m, mods, floor[scatter(x, 0, z, floor.length)], null, x, 0, z);
                if (Math.abs(x) < 3 && Math.abs(z) < 3) {
                    continue;
                }
                final boolean post = Math.abs(x) == 3 && Math.abs(z) == 3;
                for (int y = 1; y <= 3; y++) {
                    lay(m, mods, post ? cube() : workshopStone(x, y, z), post ? CREATE + "andesite_casing" : null, x, y, z);
                }
            }
        }
        clear(m, 0, 1, 3, 0, 2, 3);
        lay(m, mods, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X), null, 0, 3, 3);
        lay(m, mods, Blocks.PURPLE_STAINED_GLASS_PANE.defaultBlockState(), null,
                -3, 2, -1, -3, 3, -1, -3, 2, 1, -3, 3, 1, -2, 2, 3, 2, 2, 3);

        lay(m, mods, Blocks.POLISHED_ANDESITE.defaultBlockState(), null, 0, 0, 4);
        lay(m, mods, Blocks.SPRUCE_FENCE.defaultBlockState(), null, -1, 1, 4);
        lay(m, mods, Blocks.LANTERN.defaultBlockState(), null, -1, 2, 4);
        lay(m, mods, standingBarrel(), null, -2, 1, 4);
        lay(m, mods, cube(), CREATE + "andesite_casing", -3, 1, 4);
    }

    /** The gables, white between dark timbers, and the steep roof with its purple skylight and a patched hole. */
    private static void workshopRoof(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState calcite = Blocks.CALCITE.defaultBlockState();
        for (final int z : new int[]{-3, 3}) {
            for (int x = -1; x <= 1; x++) {
                lay(m, mods, calcite, null, x, 4, z, x, 5, z);
            }
            lay(m, mods, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y), null, -2, 4, z, 2, 4, z);
        }
        for (int z = -4; z <= 3; z++) {
            for (int i = 0; i < 4; i++) {
                lay(m, mods, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM), null, i - 4, 3 + i, z);
                lay(m, mods, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), null, 4 - i, 3 + i, z);
            }
            lay(m, mods, Blocks.DARK_OAK_SLAB.defaultBlockState(), null, 0, 7, z);
            if (z > -4) {
                lay(m, mods, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z), null, 0, 6, z);
            }
        }
        lay(m, mods, Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), null, -2, 5, -1, -2, 5, 0, -2, 5, 1);
        clear(m, -4, 3, -3, -4, 3, -4, -4, 3, 2);
        lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.BOTTOM), null, -3, 4, -3);
        lay(m, mods, calcite, null, -2, 5, -3);
        // The sign: the wheel hangs free before the gable, on an axle through it.
        lay(m, mods, shaft(Direction.Axis.Z), CREATE + "shaft", 0, 5, 3);
        lay(m, mods, shaft(Direction.Axis.Z), CREATE + "large_cogwheel", 0, 5, 4);
    }

    /** The forge against the north wall: a hearth with a blue fire, a stepped breast and a tall flue with crystals on it. */
    private static void workshopForge(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState bricks = Blocks.BRICKS.defaultBlockState();
        for (int x = -2; x <= 0; x++) {
            lay(m, mods, bricks, null, x, 1, -4, x, 2, -4, x, 1, -3, x, 2, -3);
        }
        for (int y = 3; y <= 9; y++) {
            lay(m, mods, bricks, null, -1, y, -4);
        }
        lay(m, mods, bricks, null, -1, 3, -3);
        clear(m, -1, 2, -3);
        lay(m, mods, Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), null, -1, 1, -3);
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.BOTTOM), null, -2, 3, -4);
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), null, 0, 3, -4);
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), null, -1, 10, -4);
        lay(m, mods, crystal(Blocks.MEDIUM_AMETHYST_BUD, Direction.NORTH), null, -1, 7, -5);
        lay(m, mods, crystal(Blocks.SMALL_AMETHYST_BUD, Direction.EAST), null, 0, 8, -4);
        lay(m, mods, crystal(Blocks.LARGE_AMETHYST_BUD, Direction.WEST), null, -2, 8, -4);
    }

    /** The middle of the east side: rafters broken off at different lengths, the stump of the wall, and what fell outside. */
    private static void workshopCollapse(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (final int[] rafter : new int[][]{{-2, 2}, {-1, 1}, {0, 3}, {1, 1}, {2, 2}}) { // z, how many steps are left from the ridge
            final int z = rafter[0];
            for (int i = 0; i < 4; i++) {
                clear(m, 4 - i, 3 + i, z);
            }
            for (int i = 4 - rafter[1]; i < 4; i++) {
                lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.BOTTOM), null, 4 - i, 3 + i, z);
                if (i < 3) { // the underside, which also ties one step to the next
                    lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), null, 3 - i, 3 + i, z);
                }
            }
        }
        clear(m, 4, 3, 3, 3, 4, 3, 3, 3, 3, 3, 3, 0, 3, 1, 1, 3, 2, 1, 3, 3, 1, 3, 3, 2);
        final Block brickStairs = Blocks.STONE_BRICK_STAIRS;
        lay(m, mods, stair(brickStairs, Direction.NORTH, Half.BOTTOM), null, 3, 3, -1, 3, 2, 0);
        lay(m, mods, stair(brickStairs, Direction.SOUTH, Half.BOTTOM), null, 3, 2, 2);

        final BlockState timber = along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X);
        lay(m, mods, timber, null, 4, 1, 0, 5, 1, 0);
        lay(m, mods, Blocks.COBBLESTONE.defaultBlockState(), null, 4, 1, 1);
        lay(m, mods, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), null, 5, 1, 2);
        lay(m, mods, Blocks.COBBLESTONE_SLAB.defaultBlockState(), null, 5, 1, 1, 3, 1, 1);
        lay(m, mods, Blocks.STONE_BRICK_SLAB.defaultBlockState(), null, 4, 1, 3);
        lay(m, mods, Blocks.DARK_OAK_SLAB.defaultBlockState(), null, 5, 1, -1, 4, 2, 1);
        lay(m, mods, stair(brickStairs, Direction.WEST, Half.BOTTOM), null, 4, 1, -1);
        lay(m, mods, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), null, 4, 1, 2);
        lay(m, mods, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM), null, 2, 1, 1);
        // The tie beam, snapped over the hole, still carries the lantern.
        lay(m, mods, timber, null, -2, 4, 0, -1, 4, 0, 0, 4, 0);
        lay(m, mods, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), null, 0, 3, 0);
    }

    /** The press with its drive in the north-east, the arcane half along the west wall, and webs. */
    private static void workshopInside(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, facing(Direction.EAST), CREATE + "hand_crank", 4, 3, -2);
        lay(m, mods, shaft(Direction.Axis.X), CREATE + "shaft", 3, 3, -2);
        lay(m, mods, shaft(Direction.Axis.X), CREATE + "cogwheel", 2, 3, -2);
        lay(m, mods, turned(Direction.WEST), CREATE + "mechanical_press", 1, 3, -2);
        lay(m, mods, cube(), CREATE + "andesite_casing", 1, 1, -2, 2, 1, -2);

        lay(m, mods, Blocks.ENCHANTING_TABLE.defaultBlockState(), null, -2, 1, 0);
        lay(m, mods, Blocks.BOOKSHELF.defaultBlockState(), null, -2, 1, 1, -2, 2, 1, -2, 1, 2);
        lay(m, mods, Blocks.PURPLE_CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3), null, -2, 2, 2);
        lay(m, mods, Blocks.LECTERN.defaultBlockState(), null, -1, 1, 2);
        lay(m, mods, Blocks.AMETHYST_BLOCK.defaultBlockState(), null, -2, 1, -1);
        lay(m, mods, crystal(Blocks.AMETHYST_CLUSTER, Direction.UP), null, -2, 2, -1);
        lay(m, mods, Blocks.GLOWSTONE.defaultBlockState(), null, -2, 1, -2);
        lay(m, mods, Blocks.CAULDRON.defaultBlockState(), null, 1, 1, 2);
        lay(m, mods, Blocks.BREWING_STAND.defaultBlockState(), null, 2, 1, 2);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, -2, 3, 2, -2, 3, -2);
    }

    /** The workshop's masonry: cobblestone at the foot, stone brick and andesite above it, both weathered. */
    private static BlockState workshopStone(int x, int y, int z) {
        final Block[] options = y == 1
                ? new Block[]{Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE}
                : new Block[]{Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS,
                        Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS};
        return options[scatter(x, y, z, options.length)].defaultBlockState();
    }

    /**
     * The <b>Automated Essence Farm</b> (B27, <b>Create + Mystical Agriculture</b>) — a mechanised inferium field seized
     * up mid-harvest. <em>Not a box</em>: a light pergola of fence posts, rails and slats stands over the beds of inferium
     * farmland, some trampled back to coarse dirt, with crops at mixed growth and a scarecrow. A <b>Create</b> bridge rides
     * the rails (one log beam with a cogwheel) and hangs two {@code mechanical_harvester}s into the south beds, stopped
     * halfway. In the west a round tub on four posts holds the farm's one spring: it falls through the spout and runs down
     * the ditch between the beds, which keeps them wet. Beside it a lean-to with a casing panel, a lantern and the scrap
     * chest; at the far end a derelict inferium {@code growth_accelerator} and a cauldron. Fits Meadow; the theme
     * {@code mobs} pack (1–2 zombies) shambles the rows. Laid out round its anchor at (0, 0) on the path between the beds,
     * the ditch along X.
     *
     * <p><b>D4 (both mods).</b> Create: only casing, shafts, a cogwheel and two harvesters — nothing past andesite; loot
     * tops out at {@code andesite_alloy}. Mystical Agriculture: <b>tier-1 inferium only</b> — the farmland/crops and a
     * tier-1 growth accelerator; loot is a little {@code inferium_essence} (the mineable base tier) — never a seed, a
     * higher-tier essence, a prosperity block or an infusion component.
     */
    private static Built automatedEssenceFarm() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        farmBeds(m, mods);
        farmTower(m, mods);
        farmPergola(m, mods);
        farmHarvester(m, mods);
        farmHut(m, mods);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), null, -5, 1, 2);
        bes.put(new BlockPos(-5, 1, 2), StructureParts.lootChest("skyseed:chests/essence_farm_scrap"));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:coarse_dirt");
        return shifted(built(m, bes, mods), 5, 4);
    }

    /** The ground, the three beds with their crops, the path, the ditch with its running water, and what stands at the far end. */
    private static void farmBeds(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -5; x <= 5; x++) {
            for (int z = -3; z <= 3; z++) {
                lay(m, mods, Blocks.GRASS_BLOCK.defaultBlockState(), null, x, 0, z);
            }
        }
        final BlockState wet = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
        for (int x = -2; x <= 3; x++) {
            lay(m, mods, wet, MA + "inferium_farmland", x, 0, -2, x, 0, 1, x, 0, 2);
        }
        lay(m, mods, Blocks.COARSE_DIRT.defaultBlockState(), null, 1, 0, -2, -2, 0, 2, 3, 0, 1, // trampled
                1, 0, 1, 1, 0, 2, 2, 0, 1, 2, 0, 2); // and under the harvester, where a bed would turn to dirt
        for (final int[] crop : new int[][]{{-2, -2, 7}, {-1, -2, 5}, {0, -2, 7}, {2, -2, 3}, {3, -2, 7},
                {-2, 1, 7}, {-1, 1, 7}, {0, 1, 5}, {-1, 2, 7}, {0, 2, 7}}) {
            lay(m, mods, Blocks.WHEAT.defaultBlockState().setValue(BlockStateProperties.AGE_7, crop[2]), MA + "inferium_crop",
                    crop[0], 1, crop[1]);
        }
        for (int x = -3; x <= 4; x++) {
            lay(m, mods, Blocks.DIRT_PATH.defaultBlockState(), null, x, 0, 0);
        }
        for (int x = -3; x <= 3; x++) { // from under the spout at x -4: one level lower every block
            lay(m, mods, water(x + 4), null, x, 0, -1);
        }
        lay(m, mods, Blocks.COBBLESTONE.defaultBlockState(), null, 4, 0, -1, -3, 0, -2);

        lay(m, mods, cube(), MA + "inferium_growth_accelerator", 4, 1, 1);
        lay(m, mods, waterCauldron(3), null, 4, 1, 2);
        lay(m, mods, along(Blocks.HAY_BLOCK, Direction.Axis.X), null, 4, 1, -2);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, 4, 2, 1);
        lay(m, mods, Blocks.OAK_FENCE.defaultBlockState(), null, 1, 1, -2);             // the scarecrow
        lay(m, mods, Blocks.HAY_BLOCK.defaultBlockState(), null, 1, 2, -2);
        lay(m, mods, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), null, 1, 3, -2);
        lay(m, mods, Blocks.SHORT_GRASS.defaultBlockState(), null, 3, 1, -3, 2, 1, 3, 5, 1, -1);
        lay(m, mods, Blocks.FERN.defaultBlockState(), null, -1, 1, -3);
        lay(m, mods, Blocks.OXEYE_DAISY.defaultBlockState(), null, 0, 1, 3);
    }

    /** The water tower: a round tub hung between four posts; its spring falls through the spout into the head of the ditch. */
    private static void farmTower(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        for (final int x : new int[]{-5, -3}) {
            for (final int z : new int[]{-2, 0}) {
                lay(m, mods, cobble, null, x, 0, z);
                lay(m, mods, Blocks.COBBLESTONE_WALL.defaultBlockState(), null, x, 1, z);
                lay(m, mods, Blocks.SPRUCE_FENCE.defaultBlockState(), null, x, 2, z, x, 3, z, x, 4, z, x, 5, z);
                lay(m, mods, Blocks.SPRUCE_SLAB.defaultBlockState(), null, x, 6, z);
            }
        }
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            final BlockPos p = new BlockPos(-4, 0, -1).relative(side);
            final int x = p.getX();
            final int z = p.getZ();
            lay(m, mods, topSlab(Blocks.SPRUCE_SLAB), null, x, 3, z);
            lay(m, mods, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), null, x, 4, z, x, 5, z);
            lay(m, mods, stair(Blocks.SPRUCE_STAIRS, side.getOpposite(), Half.BOTTOM), null, x, 6, z);
        }
        lay(m, mods, cobble, null, -5, 0, -1, -4, 0, -2, -4, 0, 0);
        lay(m, mods, Blocks.SPRUCE_PLANKS.defaultBlockState(), null, -4, 6, -1);
        lay(m, mods, Blocks.SPRUCE_SLAB.defaultBlockState(), null, -4, 7, -1);
        lay(m, mods, water(0), null, -4, 4, -1);                                       // the one spring
        lay(m, mods, water(8), null, -4, 3, -1, -4, 2, -1, -4, 1, -1, -4, 0, -1);      // falling
    }

    /** Thin posts on stone feet, two rails of fence and three slats of slab, with azalea growing over them. */
    private static void farmPergola(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        for (final int z : new int[]{-3, 3}) {
            for (int x = -2; x <= 4; x++) {
                if ((x + 2) % 3 == 0) {
                    lay(m, mods, Blocks.COBBLESTONE_WALL.defaultBlockState(), null, x, 1, z);
                    lay(m, mods, fence, null, x, 2, z, x, 3, z);
                }
                lay(m, mods, fence, null, x, 4, z);
            }
        }
        lay(m, mods, fence, null, 5, 4, 3);
        for (int z = -4; z <= 4; z++) {
            lay(m, mods, Blocks.OAK_SLAB.defaultBlockState(), null, -2, 5, z, 0, 5, z);
            if (z >= 0) { // the last slat has broken off
                lay(m, mods, Blocks.OAK_SLAB.defaultBlockState(), null, 4, 5, z);
            }
        }
        final BlockState leaves = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        final BlockState flowering = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
        lay(m, mods, leaves, null, -1, 5, 3, -1, 5, -3, 3, 5, -3);
        lay(m, mods, flowering, null, -2, 6, 3, 3, 5, 3, -3, 5, 3);
    }

    /** The bridge on the rails with two harvesters in the south beds, and a chain where the north one hung. */
    private static void farmHarvester(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int z = -3; z <= 3; z++) {
            lay(m, mods, along(Blocks.OAK_LOG, Direction.Axis.Z), null, 2, 5, z);
        }
        lay(m, mods, shaft(Direction.Axis.X), CREATE + "cogwheel", 2, 6, 0);
        lay(m, mods, shaft(Direction.Axis.Y), CREATE + "shaft", 2, 4, 1, 2, 3, 1, 2, 2, 1);
        lay(m, mods, chain(), null, 2, 4, 2, 2, 3, 2, 2, 2, 2, 2, 4, -2);
        lay(m, mods, cube(), CREATE + "andesite_casing", 2, 1, 1, 2, 1, 2);
        lay(m, mods, turned(Direction.WEST), CREATE + "mechanical_harvester", 1, 1, 1, 1, 1, 2); // fixed to the casing behind it
    }

    /** The lean-to beside the tower: a plank floor, a back wall with an opening, a red roof, the panel and the lantern. */
    private static void farmHut(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
        for (int z = 1; z <= 3; z++) {
            lay(m, mods, planks, null, -5, 0, z, -4, 0, z, -3, 0, z);
            lay(m, mods, topSlab(Blocks.MANGROVE_SLAB), null, -5, 3, z);
            lay(m, mods, Blocks.MANGROVE_SLAB.defaultBlockState(), null, -4, 3, z, -3, 3, z);
        }
        lay(m, mods, planks, null, -5, 1, 3, -5, 2, 3, -4, 1, 3);
        lay(m, mods, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.NORTH), null, -4, 2, 3);
        lay(m, mods, Blocks.SPRUCE_FENCE.defaultBlockState(), null, -3, 1, 3, -3, 2, 3);
        lay(m, mods, cube(), CREATE + "andesite_casing", -5, 1, 1);
        lay(m, mods, Blocks.LANTERN.defaultBlockState(), null, -5, 2, 1);
    }

    /**
     * The <b>FE→ME Substation</b> (B28, <b>Immersive Engineering + AE2</b>) — the sharpest D4 case in the catalog: a
     * derelict power-conversion station where IE high-voltage power once fed an AE2 ME network. <em>Not a box</em>: both
     * mods are in every wall (a foot of concrete brick, piers and windows of certus quartz, a plate of treated wood), and
     * half of a dark timber roof is left; the east end has burst open. There a scorched <b>conversion core</b> of deepslate
     * rises through the hole into a quartz mast with bent antennas. Before it lies the <b>empty socket</b> the ME Controller
     * was torn out of, between the last two blocks of fluix. The switchgear stands along the west wall, and in front of the
     * door two lattice masts carry the insulators and what is left of the lines.
     *
     * <p><b>D4 — the AE2 gate is the sharpest (AE2PLAN / [[skyseed-ae2-curated-set]]).</b> There is <b>NO</b>
     * {@code sky_stone_*} (harvestable ⇒ a Controller), <b>NO</b> {@code ae2:controller}, and <b>NO</b> inscriber
     * press/processor anywhere — the socket is deliberately <em>empty</em>. Built only from certus/fluix cubes (mid-game,
     * renewable, not gating) + IE concrete, a little sheetmetal and aluminium. Loot is fluix + a copper wire coil — never
     * sky stone, a press, a processor or a working multiblock. The two mods' blocks resolve to air without them, so the
     * vanilla shell (the deepslate core and its socket, the antennas, the chest, the lanterns) is the assertable gametest
     * anchor. Fits Rocky; the theme {@code mobs} pack (a creeper) lurks. Laid out round its anchor at (0, 0), the door to −Z.
     */
    private static Built feToMeSubstation() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        substationWalls(m, mods);
        substationRoof(m, mods);
        substationCollapse(m, mods);
        substationCore(m, mods);
        substationGantry(m, mods);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), null, -2, 1, -1);
        bes.put(new BlockPos(-2, 1, -1), StructureParts.lootChest("skyseed:chests/substation_scrap"));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:deepslate_tiles");
        return shifted(built(m, bes, mods), 4, 4);
    }

    /** The floor and the walls: concrete with lines and piers of quartz, quartz glass, and steel where a pane was patched. */
    private static void substationWalls(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 4; z++) {
                final boolean line = Math.abs(x) == 1 && Math.abs(z - 1) < 3 || z == 1 && Math.abs(x) < 3;
                lay(m, mods, cube(), line ? AE + "cut_quartz_block" : IE + (Math.floorMod(x + z, 2) == 1 ? "concrete_tile" : "concrete"), x, 0, z);
                final boolean end = z == -2 || z == 4;
                if (Math.abs(x) < 3 && !end) {
                    continue;
                }
                final boolean corner = Math.abs(x) == 3 && end;
                final boolean pier = corner || Math.abs(x) == 1 && end || Math.abs(x) == 3 && z == 1;
                lay(m, mods, cube(), corner ? IE + "concrete_pillar" : concreteBrick(x, 1, z), x, 1, z);
                lay(m, mods, pier ? shaft(Direction.Axis.Y) : Blocks.GLASS.defaultBlockState(), AE + (pier ? "quartz_pillar" : "quartz_glass"), x, 2, z);
                lay(m, mods, corner ? shaft(Direction.Axis.Y) : cube(), corner ? AE + "quartz_pillar" : IE + "treated_wood_horizontal", x, 3, z);
            }
        }
        lay(m, mods, cube(), IE + "sheetmetal_steel", -3, 2, 3, 2, 2, 4, -3, 2, -1);
        clear(m, 0, 1, -2, 0, 2, -2);
    }

    /** The west half of the roof, ridge along X, with a quartz gable; its beam and one pair of rafters reach over the hole. */
    private static void substationRoof(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final BlockState south = stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM);
        final BlockState north = stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.BOTTOM);
        for (int x = -4; x <= 0; x++) {
            for (int i = 0; i < 4; i++) {
                if (x < 0 || i < 2) {
                    lay(m, mods, south, TREATED_STAIRS, x, 3 + i, i - 3);
                }
                if (x < -1 || x == -1 && i < 2) {
                    lay(m, mods, north, TREATED_STAIRS, x, 3 + i, 5 - i);
                }
            }
            if (x < 0) {
                lay(m, mods, Blocks.OAK_SLAB.defaultBlockState(), IE + "slab_treated_wood_horizontal", x, 7, 1);
            }
        }
        for (int y = 4; y <= 6; y++) {
            for (int z = y - 5; z <= 7 - y; z++) {
                final boolean glass = z == 1 && y > 4;
                lay(m, mods, glass ? Blocks.GLASS.defaultBlockState() : cube(), AE + (glass ? "quartz_glass" : "quartz_bricks"), -3, y, z);
            }
        }
        lay(m, mods, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), null, -2, 6, 1, -1, 6, 1, 0, 6, 1);
        lay(m, mods, south, TREATED_STAIRS, 1, 4, -2, 1, 5, -1);
        lay(m, mods, stair(Blocks.OAK_STAIRS, Direction.NORTH, Half.TOP), TREATED_STAIRS, 1, 4, -1);
    }

    /** The burst east end and what lies outside it. */
    private static void substationCollapse(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        clear(m, 3, 3, -2, 3, 3, -1, 3, 3, 0, 3, 3, 1, 3, 3, 2, 3, 2, -1, 3, 2, 0, 3, 1, 0, 2, 3, -2);
        final BlockState quartzStairs = Blocks.STONE_BRICK_STAIRS.defaultBlockState();
        lay(m, mods, quartzStairs.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), AE + "quartz_brick_stairs", 3, 2, 2);
        lay(m, mods, Blocks.OAK_SLAB.defaultBlockState(), IE + "slab_treated_wood_horizontal", 3, 3, 3);
        lay(m, mods, Blocks.STONE_SLAB.defaultBlockState(), IE + "slab_concrete_brick", 3, 1, 0);
        lay(m, mods, cube(), concreteBrick(4, 1, 0), 4, 1, 0);
        lay(m, mods, Blocks.STONE_SLAB.defaultBlockState(), AE + "quartz_brick_slab", 4, 1, 1);
        lay(m, mods, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM), TREATED_STAIRS, 4, 1, -1);
        lay(m, mods, stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM), TREATED_STAIRS, 4, 1, 2);
    }

    /** Where the two powers met: the scorched core with its mast, the empty socket before it, the switchgear and the light. */
    private static void substationCore(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final Block[] burnt = {Blocks.CRACKED_DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES, Blocks.BLACKSTONE};
        for (int x = 0; x <= 2; x++) {
            for (int z = 2; z <= 3; z++) {
                lay(m, mods, burnt[scatter(x, 0, z, burnt.length)].defaultBlockState(), null, x, 0, z);
            }
        }
        lay(m, mods, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), null, 1, 1, 3);
        lay(m, mods, Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState(), null, 1, 2, 3);
        lay(m, mods, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), null, 1, 3, 3);
        lay(m, mods, shaft(Direction.Axis.Y), AE + "quartz_pillar", 1, 4, 3, 1, 5, 3);
        lay(m, mods, cube(), AE + "chiseled_quartz_block", 1, 6, 3);
        lay(m, mods, Blocks.STONE_BRICK_WALL.defaultBlockState(), AE + "quartz_brick_wall", 1, 7, 3);
        lay(m, mods, cube(), AE + "quartz_bricks", 1, 3, 4);
        lay(m, mods, facing(Direction.UP), null, 1, 8, 3, 1, 9, 3, 0, 2, 3);
        lay(m, mods, facing(Direction.WEST), null, 0, 6, 3);
        lay(m, mods, facing(Direction.EAST), null, 2, 6, 3);
        lay(m, mods, facing(Direction.NORTH), null, 1, 6, 2);

        // The EMPTY CONTROLLER SOCKET (D4): the Controller was torn out — nothing stands on it.
        final BlockState quartzStairs = Blocks.STONE_BRICK_STAIRS.defaultBlockState();
        lay(m, mods, Blocks.DEEPSLATE.defaultBlockState(), null, 1, 0, 2);
        lay(m, mods, cube(), AE + "fluix_block", 0, 1, 3, 2, 1, 3);
        lay(m, mods, quartzStairs.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), AE + "quartz_brick_stairs", 0, 1, 2);
        lay(m, mods, quartzStairs.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), AE + "quartz_brick_stairs", 2, 1, 2);

        lay(m, mods, cube(), IE + "capacitor_hv", -2, 1, 3);
        lay(m, mods, facing(Direction.DOWN), IE + "connector_hv", -2, 2, 3); // DOWN = standing on the block below
        lay(m, mods, cube(), IE + "sheetmetal_steel", -2, 1, 2);
        lay(m, mods, standingBarrel(), null, 2, 1, -1);
        lay(m, mods, chain(), null, 0, 5, 1);
        lay(m, mods, hangingLantern(), null, 0, 4, 1);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, 2, 2, 3, -2, 3, 2, -2, 3, -1);
    }

    /** The gantry before the door: two lattice masts with a beam, its insulators, and the loose ends of the lines. */
    private static void substationGantry(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (final int x : new int[]{-3, 3}) {
            lay(m, mods, cube(), IE + "concrete", x, 0, -4, x, 1, -4);
            for (int y = 2; y <= 7; y++) {
                lay(m, mods, cube(), IE + "alu_scaffolding_standard", x, y, -4);
            }
        }
        for (int x = -2; x <= 2; x++) {
            lay(m, mods, Blocks.OAK_FENCE.defaultBlockState(), IE + "alu_fence", x, 7, -4);
        }
        lay(m, mods, Blocks.LANTERN.defaultBlockState(), null, -3, 8, -4);
        lay(m, mods, facing(Direction.UP), IE + "connector_hv", -2, 6, -4, 0, 6, -4, 2, 6, -4); // UP = hanging from the block above
        lay(m, mods, facing(Direction.DOWN), IE + "connector_hv", 3, 8, -4, -2, 2, -4);
        lay(m, mods, chain(), null, -2, 5, -4, -2, 4, -4, -2, 3, -4, 2, 5, -4, 2, 4, -4);
        lay(m, mods, cube(), IE + "sheetmetal_steel", -2, 1, -4);
        lay(m, mods, cube(), IE + "concrete", -2, 0, -4);
        lay(m, mods, turned(Direction.NORTH), IE + "post_transformer", 3, 3, -3);
        lay(m, mods, Blocks.STONE_SLAB.defaultBlockState(), IE + "slab_concrete", 2, 1, -4);
        lay(m, mods, Blocks.GRAVEL.defaultBlockState(), null, 0, 0, -3, 0, 0, -4);
    }

    /**
     * The <b>Alchemist's Distillery</b> (B29, <b>Immersive Engineering + Iron's Spells</b>) — an IE refinery repurposed as
     * an arcane still, gone cold in the badlands. <em>Not a box</em>: beside a small house of concrete and dark planks
     * under a green copper roof, open to the yard and broken at one corner, stands the great <b>still</b>: a copper belly
     * with a shoulder and a neck on a brick firebox, a pipe that runs over to the cooling barrel and down into it, and a tall
     * banded copper chimney with a fire in its open top. In the house the brewing stand, an amethyst focus, books, a lectern
     * of alchemy notes and the essence-scrap chest. Iron's Spells is a mob/item mod, so the arcane fittings are all vanilla
     * (and the assertable gametest shell); the "Iron's" flavour is the mage of the theme {@code mobs} pack and the loot.
     * Fits Badlands. Laid out round its anchor at (0, 0), the door to −Z and the yard to −X.
     *
     * <p><b>D4 (both mods).</b> IE: only concrete, planks, two barrels and a capacitor — no working multiblock; loot is an
     * iron plate. The copper is cut or weathered, so none of it goes back into ingots. Iron's Spells: loot is
     * {@code arcane_essence} (the common crafting mat) — never a spellbook, a named scroll or an Upgrade Orb.
     */
    private static Built alchemistsDistillery() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        distilleryHouse(m, mods);
        distilleryRoof(m, mods);
        distilleryStill(m, mods);
        distilleryChimney(m, mods);
        distilleryRoom(m, mods);
        distilleryCorner(m, mods);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), null, 1, 1, 1);
        bes.put(new BlockPos(1, 1, 1), StructureParts.lootChest("skyseed:chests/distillery_scrap"));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, IE + "concrete_tile");
        return shifted(built(m, bes, mods), 4, 4);
    }

    /** The concrete slab under house and yard, and the walls: a concrete foot, dark posts and beams, treated planks. */
    private static void distilleryHouse(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -4; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (x > -4 || z > -3) {
                    lay(m, mods, cube(), IE + (Math.floorMod(x + z, 3) == 0 ? "concrete_tile" : "concrete"), x, 0, z);
                }
            }
        }
        lay(m, mods, cube(), IE + "concrete", 0, 0, -4);
        final BlockState post = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        for (int x = -1; x <= 3; x++) {
            for (int z = -3; z <= 2; z++) {
                if (x > -1 && x < 3 && z > -3 && z < 2) {
                    continue;
                }
                lay(m, mods, cube(), concreteBrick(x, 1, z), x, 1, z);
                final boolean timber = (x == -1 || x == 3) && (z == -3 || z == 2) || x == 1 && z == -3 || x == -1 && (z == -2 || z == 1);
                lay(m, mods, timber ? post : cube(), timber ? null : IE + "treated_wood_horizontal", x, 2, z, x, 3, z);
            }
        }
        for (int x = -1; x <= 3; x++) {
            lay(m, mods, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), null, x, 3, -3, x, 3, 2);
        }
        clear(m, 0, 1, -3, 0, 2, -3, -1, 1, -1, -1, 2, -1, -1, 1, 0, -1, 2, 0); // the door, and the way to the yard
        lay(m, mods, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z), null, -1, 3, -1, -1, 3, 0);
        lay(m, mods, Blocks.ORANGE_STAINED_GLASS_PANE.defaultBlockState(), null, 3, 2, 0, 3, 2, -1, 1, 2, 2);
    }

    /** The roof of cut copper in all its colours, ridge along Z, on plank gables. */
    private static void distilleryRoof(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int z = -4; z <= 3; z++) {
            for (int i = 0; i < 3; i++) {
                lay(m, mods, stair(copperStairs(i - 2, 3 + i, z), Direction.EAST, Half.BOTTOM), null, i - 2, 3 + i, z);
                lay(m, mods, stair(copperStairs(4 - i, 3 + i, z), Direction.WEST, Half.BOTTOM), null, 4 - i, 3 + i, z);
            }
            lay(m, mods, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB.defaultBlockState(), null, 1, 6, z);
        }
        for (final int z : new int[]{-3, 2}) {
            lay(m, mods, cube(), IE + "treated_wood_horizontal", 0, 4, z, 1, 4, z, 2, 4, z, 1, 5, z);
        }
        lay(m, mods, Blocks.ORANGE_STAINED_GLASS_PANE.defaultBlockState(), null, 1, 4, -3);
    }

    /** The still on its firebox, the pipe over to the cooling barrel, and what stands round it. */
    private static void distilleryStill(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -4; x <= -2; x++) {
            for (int z = 0; z <= 2; z++) {
                final BlockState belly = copper(x, 2, z);
                lay(m, mods, Blocks.BRICKS.defaultBlockState(), null, x, 1, z);
                lay(m, mods, belly, null, x, 2, z, x, 3, z);
            }
        }
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), null, -4, 1, 0, -2, 1, 0);
        lay(m, mods, Blocks.LAVA_CAULDRON.defaultBlockState(), null, -3, 1, 0); // the fire behind its door
        hipRoofCourse(m, Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, -4, -2, 0, 2, 4, Half.BOTTOM);
        lay(m, mods, Blocks.WEATHERED_COPPER.defaultBlockState(), null, -3, 4, 1, -3, 6, 1);
        lay(m, mods, Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState(), null, -3, 5, 1);

        final BlockState pipe = Blocks.LIGHTNING_ROD.defaultBlockState();
        lay(m, mods, pipe.setValue(BlockStateProperties.FACING, Direction.NORTH), null, -3, 6, 0, -3, 6, -1);
        lay(m, mods, Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState(), null, -3, 6, -2);
        lay(m, mods, pipe.setValue(BlockStateProperties.FACING, Direction.DOWN), null, -3, 5, -2, -3, 4, -2, -3, 3, -2);
        lay(m, mods, cube(), IE + "metal_barrel", -3, 1, -2, -3, 2, -2);
        lay(m, mods, waterCauldron(3), null, -2, 1, -2);
        lay(m, mods, standingBarrel(), null, -4, 1, -2);
        lay(m, mods, cube(), IE + "capacitor_hv", -2, 1, -3);
    }

    /** The chimney behind the still: a brick foot with shoulders, a banded copper pipe, a fire in the crown. */
    private static void distilleryChimney(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, Blocks.BRICKS.defaultBlockState(), null, -4, 1, 3, -3, 1, 3, -3, 2, 3, -3, 3, 3, -2, 1, 3, -2, 2, 3);
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.EAST, Half.BOTTOM), null, -4, 2, 3);
        lay(m, mods, stair(Blocks.BRICK_STAIRS, Direction.WEST, Half.BOTTOM), null, -2, 3, 3);
        for (int y = 4; y <= 9; y++) {
            lay(m, mods, y == 7 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : copper(-3, y, 3), null, -3, y, 3);
        }
        final BlockPos fire = new BlockPos(-3, 10, 3);
        m.put(fire, Blocks.CAMPFIRE.defaultBlockState());
        for (final Direction side : Direction.Plane.HORIZONTAL) {
            m.put(fire.relative(side), shutter(Blocks.WAXED_WEATHERED_COPPER_TRAPDOOR, side));
        }
    }

    /** The brewing bench by the window, the crystal, the books and notes, a beam with a lantern, and webs. */
    private static void distilleryRoom(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState(), null, 2, 1, -1);
        lay(m, mods, Blocks.BREWING_STAND.defaultBlockState(), null, 2, 2, -1);
        lay(m, mods, standingBarrel(), null, 2, 1, -2, 4, 1, -1);
        lay(m, mods, Blocks.ORANGE_CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 2), null, 2, 2, -2);
        lay(m, mods, Blocks.AMETHYST_BLOCK.defaultBlockState(), null, 2, 1, 0);
        lay(m, mods, crystal(Blocks.AMETHYST_CLUSTER, Direction.UP), null, 2, 2, 0);
        lay(m, mods, Blocks.LECTERN.defaultBlockState(), null, 0, 1, 1);
        lay(m, mods, Blocks.BOOKSHELF.defaultBlockState(), null, 2, 1, 1, 2, 2, 1);
        lay(m, mods, Blocks.GLOWSTONE.defaultBlockState(), null, 2, 3, 1);
        lay(m, mods, along(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X), null, 0, 4, 0, 1, 4, 0, 2, 4, 0);
        lay(m, mods, hangingLantern(), null, 1, 3, 0);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, 0, 3, 1, 2, 3, -2);
    }

    /** The north-east corner, gone, with its rafters bare, some of the roof on the ground and the desert blowing in. */
    private static void distilleryCorner(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        clear(m, 3, 2, -3, 3, 3, -3, 2, 3, -3, 3, 3, -2, 4, 3, -4, 4, 3, -3, 4, 3, -2, 4, 3, -1,
                3, 4, -4, 3, 4, -3, 3, 4, -2, 2, 5, -4, 2, 5, -3);
        lay(m, mods, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), null, 2, 4, -3, 3, 4, -1);
        lay(m, mods, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM), TREATED_STAIRS, 2, 2, -3);
        lay(m, mods, stair(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, Direction.SOUTH, Half.BOTTOM), null, 3, 1, -4);
        lay(m, mods, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB.defaultBlockState(), null, 2, 1, -4);
        lay(m, mods, Blocks.RED_SANDSTONE_SLAB.defaultBlockState(), null, 4, 1, 0);
        lay(m, mods, Blocks.RED_SAND.defaultBlockState(), null, 4, 0, 1);
        lay(m, mods, Blocks.DEAD_BUSH.defaultBlockState(), null, 4, 1, 1);
    }

    /** Cut copper in one of its colours; the same cell always gets the same one. */
    private static BlockState copper(int x, int y, int z) {
        return switch (scatter(x, y, z, 4)) {
            case 0 -> Blocks.WEATHERED_CUT_COPPER.defaultBlockState();
            case 2 -> Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
            default -> Blocks.WAXED_WEATHERED_CUT_COPPER.defaultBlockState();
        };
    }

    /** As {@link #copper}, for the stairs of the roof. */
    private static Block copperStairs(int x, int y, int z) {
        return switch (scatter(x, y, z, 5)) {
            case 0 -> Blocks.WEATHERED_CUT_COPPER_STAIRS;
            case 2 -> Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS;
            case 4 -> Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS;
            default -> Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS;
        };
    }

    /**
     * The <b>Sky-Freight Depot</b> (B30, <b>Create + Immersive Engineering</b>) — a freight yard where a Create train sits
     * stalled at its loading dock, long abandoned. <em>Not a box</em>: a siding of Create {@code track} on a gravel bed
     * carries a small engine (a boiler of brass and copper casing, a cab, a stack) and a flat wagon on {@code small_bogey}s.
     * Beside it a plank platform with a red-roofed canopy over an IE conveyor line, crates and the scrap chest, and a
     * timber <b>crane</b>: a mast with a winch and a counterweight, its arm over the siding, a barrel still on the chain. A
     * cobblestone signal with a lantern stands by the line. The modded parts resolve to air without their mods, so the
     * vanilla yard, crane, signal and chest are the assertable gametest shell. Fits Rocky; the theme {@code mobs} pack (two
     * zombies) shambles the yard. Laid out round its anchor at (0, 0), the track to −Z.
     *
     * <p><b>D4 (both mods).</b> Create: only casing / bogey husks on a stretch of track, a cogwheel and a crank — no working
     * contraption, no station, no controls; loot is {@code andesite_alloy}. Immersive Engineering: conveyor / crate / barrel
     * husks — no working multiblock; loot is an iron plate. Neither skips its grind.
     */
    private static Built skyFreightDepot() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, String> mods = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        depotYard(m, mods);
        depotCanopy(m, mods);
        depotCrane(m, mods);
        depotWagon(m, mods);
        depotEngine(m, mods);

        lay(m, mods, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), null, -1, 2, 4);
        bes.put(new BlockPos(-1, 2, 4), StructureParts.lootChest("skyseed:chests/freight_scrap"));
        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:cobblestone");
        return shifted(built(m, bes, mods), 5, 3);
    }

    /** The gravel bed with the siding, the paved yard, the platform with its steps, and the signal by the line. */
    private static void depotYard(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        final Block[] bed = {Blocks.GRAVEL, Blocks.GRAVEL, Blocks.GRAVEL, Blocks.ANDESITE};
        final Block[] paving = {Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.POLISHED_ANDESITE};
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        for (int x = -5; x <= 5; x++) {
            for (int z = -3; z <= -1; z++) {
                lay(m, mods, bed[scatter(x, 0, z, bed.length)].defaultBlockState(), null, x, 0, z);
            }
            lay(m, mods, cube(), CREATE + "track[shape=xo,turn=false]", x, 1, -2);
        }
        for (int x = -4; x <= 4; x++) {
            for (int z = 0; z <= 1; z++) {
                lay(m, mods, paving[scatter(x, 0, z, paving.length)].defaultBlockState(), null, x, 0, z);
            }
            lay(m, mods, cobble, null, x, 0, 2, x, 0, 3, x, 0, 4);
            lay(m, mods, (x % 2 == 0 ? Blocks.ANDESITE : Blocks.STONE_BRICKS).defaultBlockState(), null, x, 1, 2);
            lay(m, mods, Blocks.SPRUCE_PLANKS.defaultBlockState(), null, x, 1, 3, x, 1, 4);
        }
        lay(m, mods, stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, Half.BOTTOM), null, 1, 1, 1, 2, 1, 1);

        lay(m, mods, cobble, null, 5, 0, 0, 5, 0, 1, 5, 1, 1);
        lay(m, mods, Blocks.COBBLESTONE_WALL.defaultBlockState(), null, 5, 2, 1, 5, 3, 1);
        lay(m, mods, Blocks.LANTERN.defaultBlockState(), null, 5, 4, 1);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, 4, 1, 1);
    }

    /** The canopy over the west end of the platform, two corners of its red roof gone, and the freight under it. */
    private static void depotCanopy(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = -5; x <= 1; x++) {
            lay(m, mods, stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, Half.BOTTOM), null, x, 4, 1, x, 5, 2);
            lay(m, mods, stair(Blocks.MANGROVE_STAIRS, Direction.NORTH, Half.BOTTOM), null, x, 5, 4, x, 4, 5);
            lay(m, mods, Blocks.MANGROVE_SLAB.defaultBlockState(), null, x, 6, 3);
        }
        clear(m, -5, 4, 1, -4, 4, 1, -5, 5, 2, -5, 6, 3, 1, 4, 5, 0, 4, 5, 1, 5, 4);
        final BlockState alongX = along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X);
        final BlockState alongZ = along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z);
        for (int x = -4; x <= 0; x++) {
            lay(m, mods, alongX, null, x, 4, 2, x, 4, 4);
            if (x == -4 || x == 0) {
                lay(m, mods, alongZ, null, x, 4, 3, x, 5, 3);
                lay(m, mods, Blocks.SPRUCE_FENCE.defaultBlockState(), null, x, 2, 2, x, 3, 2, x, 2, 4, x, 3, 4);
            } else {
                lay(m, mods, alongX, null, x, 5, 3);
            }
        }
        lay(m, mods, chain(), null, -2, 4, 3);
        lay(m, mods, hangingLantern(), null, -2, 3, 3);
        lay(m, mods, Blocks.COBWEB.defaultBlockState(), null, -4, 3, 3);

        lay(m, mods, turned(Direction.WEST), IE + "conveyor_basic", -3, 2, 2, -2, 2, 2, -1, 2, 2);
        lay(m, mods, cube(), IE + "crate", -3, 2, 4, -2, 2, 4);
        lay(m, mods, cube(), IE + "reinforced_crate", -3, 3, 4);
        lay(m, mods, cube(), IE + "metal_barrel", 4, 2, 2);
    }

    /** The crane on its stone foot: the mast, the braced arm over the siding, the counterweight, the winch and the load. */
    private static void depotCrane(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        for (int x = 2; x <= 4; x++) {
            lay(m, mods, Blocks.STONE_BRICK_SLAB.defaultBlockState(), null, x, 2, 3, x, 2, 4);
        }
        lay(m, mods, Blocks.COBBLESTONE.defaultBlockState(), null, 3, 2, 3, 3, 6, 5);
        for (int z = -3; z <= 5; z++) {
            lay(m, mods, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z), null, 3, 8, z);
        }
        for (int y = 3; y <= 10; y++) {
            lay(m, mods, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), null, 3, y, 3);
        }
        lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), null, 3, 7, 2);
        lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP), null, 3, 7, 4);
        lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), null, 3, 9, 2);
        lay(m, mods, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), null, 3, 9, 4);
        lay(m, mods, Blocks.SPRUCE_SLAB.defaultBlockState(), null, 3, 11, 3);
        lay(m, mods, Blocks.POLISHED_ANDESITE.defaultBlockState(), null, 3, 7, 5);
        lay(m, mods, shaft(Direction.Axis.X), CREATE + "cogwheel", 2, 4, 3);
        lay(m, mods, facing(Direction.EAST), CREATE + "hand_crank", 4, 4, 3);
        lay(m, mods, chain(), null, 3, 7, -2, 3, 6, -2);
        lay(m, mods, standingBarrel(), null, 3, 5, -2);
    }

    /** The flat wagon under the crane: a deck with a broken corner, a rail at one end, one barrel left. */
    private static void depotWagon(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, shaft(Direction.Axis.X), CREATE + "small_bogey", 3, 2, -2);
        lay(m, mods, cube(), CREATE + "andesite_casing", 2, 2, -2, 4, 2, -2);
        for (int x = 1; x <= 5; x++) {
            lay(m, mods, Blocks.SPRUCE_SLAB.defaultBlockState(), null, x, 3, -3, x, 3, -2);
            if (x < 5) {
                lay(m, mods, Blocks.SPRUCE_SLAB.defaultBlockState(), null, x, 3, -1);
            }
        }
        lay(m, mods, Blocks.SPRUCE_FENCE.defaultBlockState(), null, 1, 4, -3, 1, 4, -2, 1, 4, -1, 5, 4, -3);
        lay(m, mods, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST), null, 5, 4, -2);
    }

    /** The engine, looking west: a deck on two bogeys, the boiler with its stack, and the cab behind it. */
    private static void depotEngine(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods) {
        lay(m, mods, shaft(Direction.Axis.X), CREATE + "small_bogey", -4, 2, -2, -1, 2, -2);
        lay(m, mods, cube(), CREATE + "andesite_casing", -3, 2, -2);
        lay(m, mods, cube(), CREATE + "railway_casing", -2, 2, -2);
        for (int x = -5; x <= -1; x++) {
            lay(m, mods, Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState(), null, x, 3, -3, x, 3, -2, x, 3, -1);
        }
        lay(m, mods, cube(), CREATE + "copper_casing", -5, 4, -2, -3, 4, -2);
        lay(m, mods, cube(), CREATE + "brass_casing", -4, 4, -2);
        lay(m, mods, Blocks.WAXED_CUT_COPPER_SLAB.defaultBlockState(), null, -3, 5, -2);
        lay(m, mods, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState(), null, -5, 5, -2, -5, 6, -2);

        final BlockState cab = Blocks.GREEN_TERRACOTTA.defaultBlockState();
        lay(m, mods, cab, null, -2, 4, -3, -2, 4, -2, -2, 4, -1, -1, 4, -3, -1, 4, -1, -1, 5, -3, -1, 5, -1);
        lay(m, mods, Blocks.GLASS_PANE.defaultBlockState(), null, -2, 5, -3, -2, 5, -2, -2, 5, -1);
        for (int x = -2; x <= -1; x++) {
            lay(m, mods, Blocks.MANGROVE_SLAB.defaultBlockState(), null, x, 6, -3, x, 6, -2, x, 6, -1);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Helpers (mirror of CreateRuinsTemplates).
    // ------------------------------------------------------------------------------------------------------------

    /** {@link #set} at every x, y, z triple in {@code cells}; {@code id} is {@code null} for a vanilla block. */
    private static void lay(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockState analog, String id, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            set(m, mods, new BlockPos(cells[i], cells[i + 1], cells[i + 2]), analog, id);
        }
    }

    private static void set(Map<BlockPos, BlockState> m, Map<BlockPos, String> mods, BlockPos p, BlockState analog, String id) {
        m.put(p, analog);
        if (id != null) {
            mods.put(p, id);
        } else {
            mods.remove(p);
        }
    }

    /** A propertyless full-cube analog (Create's casing blocks — no blockstate properties). */
    private static BlockState cube() {
        return Blocks.STONE.defaultBlockState();
    }

    /** An {@code axis}-carrying log analog (Create's {@code shaft} / {@code cogwheel}). */
    private static BlockState shaft(Direction.Axis axis) {
        return Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    /** An analog for a mod block that faces one of six ways (a hand crank, a connector). */
    private static BlockState facing(Direction to) {
        return Blocks.END_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, to);
    }

    /** An analog for a mod block that faces one of the four winds (a press, a harvester, a conveyor). */
    private static BlockState turned(Direction to) {
        return Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, to);
    }

    /** A bud or a cluster of amethyst growing {@code to} that side. */
    private static BlockState crystal(Block amethyst, Direction to) {
        return amethyst.defaultBlockState().setValue(BlockStateProperties.FACING, to);
    }

    /** Water at a level as the game counts it: 0 a spring, 1 to 7 running ever lower, 8 falling. */
    private static BlockState water(int level) {
        return Blocks.WATER.defaultBlockState().setValue(BlockStateProperties.LEVEL, level);
    }

    /** Immersive Engineering's concrete brick, some of it cracked. */
    private static String concreteBrick(int x, int y, int z) {
        return IE + (scatter(x, y, z, 3) == 0 ? "concrete_brick_cracked" : "concrete_brick");
    }

    /** Finish a build: a jigsaw cell must never carry a mod palette name, so strip mod ids from every jigsaw cell. */
    private static Built built(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, Map<BlockPos, String> mods) {
        mods.keySet().removeIf(p -> m.get(p) != null && m.get(p).is(Blocks.JIGSAW));
        return new Built(m, bes, Map.of(), mods);
    }
}
