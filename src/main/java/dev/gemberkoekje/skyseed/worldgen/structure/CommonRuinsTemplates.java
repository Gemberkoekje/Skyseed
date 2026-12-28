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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * The <b>Band 1</b> common, all-vanilla ruins of {@code VARIETYSTRUCTUREPLAN.md} §3 — the humble surprise buildings
 * that dilute the flagships: a derelict shed, a collapsed cabin, a ruined farmstead, and so on. Each is a small,
 * self-contained single-piece jigsaw (all vanilla blocks, so it ships in the base mod), authored in code and written
 * to {@code .nbt} at dev time — see {@link DevStructureGenerator}. They ride the same {@code rare_structures} table as
 * the older rare structures; a theme lists one at a {@code weight} (common ≈ 6) under its {@code rare_structure_chance}
 * gate. Reward-bearing (a loot chest/barrel) so they are {@code explorable}.
 */
public final class CommonRuinsTemplates {
    private CommonRuinsTemplates() {}

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("tool_shed/shed.nbt"), toolShed());
        writeIfAbsent(base.resolve("cairn/shrine.nbt"), cairn());
        writeIfAbsent(base.resolve("graveyard/plot.nbt"), graveyard());
        writeIfAbsent(base.resolve("collapsed_cabin/cabin.nbt"), collapsedCabin());
        writeIfAbsent(base.resolve("fossil_dig/dig.nbt"), fossilDig());
        writeIfAbsent(base.resolve("overgrown_well/well.nbt"), overgrownWell());
        writeIfAbsent(base.resolve("fishing_camp/camp.nbt"), fishingCamp());
        writeIfAbsent(base.resolve("farmstead/plot.nbt"), ruinedFarmstead());
        writeIfAbsent(base.resolve("hunters_blind/blind.nbt"), huntersBlind());
        writeIfAbsent(base.resolve("mine_head/adit.nbt"), mineHead());
        writeIfAbsent(base.resolve("prospectors_camp/camp.nbt"), prospectorsCamp());
        writeIfAbsent(base.resolve("bandit_camp/camp.nbt"), banditCamp());
    }

    /**
     * The <b>Tool Shed</b> (B1) — a derelict homestead outbuilding, deliberately <em>not a box</em> (see
     * [[skyseed-no-boxes]]): a 5×4 oak shed with an irregular silhouette (an open lean-to woodshed juts off the east
     * wall, a chopping stump sits out front), a pitched oak-stair gable that has <em>caved in</em>, planks missing
     * from the walls and a half-collapsed back corner post. Inside, light falls through the roof hole onto a
     * toolsmith's chest, a crafting table, a barrel and a dead potted plant, with a floor lantern and cobwebs in the
     * corners. All vanilla, so it ships in the base mod. Anchored at the shed's floor centre; the theme's {@code mobs}
     * pack (a lone spider) haunts it.
     */
    private static Built toolShed() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState logX = Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        final int xMax = 4, zMax = 3; // the shed proper is 5×4; the lean-to extends it to x=6

        // Shed floor + walls: oak-plank walls, oak-log corner posts, two courses tall.
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), plank); // floor
                final boolean perim = x == 0 || x == xMax || z == 0 || z == zMax;
                final boolean corner = (x == 0 || x == xMax) && (z == 0 || z == zMax);
                if (perim) {
                    m.put(new BlockPos(x, 1, z), corner ? log : plank);
                    m.put(new BlockPos(x, 2, z), corner ? log : plank);
                }
            }
        }
        // Pitched oak gable roof (ridge along Z at the centre column), flush eaves.
        gableRoof(m, 0, xMax, 0, zMax, 3, plank, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, 0);

        // Break the box — RUIN: an open doorway (front, z=0), a glass-pane window (west, x=0), planks fallen from the
        // walls, a half-collapsed back-east corner post, and a caved-in patch of roof that lets the weather in.
        m.remove(new BlockPos(2, 1, 0));
        m.remove(new BlockPos(2, 2, 0));                              // doorway
        m.put(new BlockPos(0, 2, 1), Blocks.GLASS_PANE.defaultBlockState()); // grimy window
        for (final BlockPos gap : new BlockPos[]{new BlockPos(1, 2, 0), new BlockPos(4, 2, 2), new BlockPos(2, 2, 3)}) {
            m.remove(gap);                                           // fallen wall planks
        }
        m.remove(new BlockPos(xMax, 2, zMax));                       // the back-east corner post, snapped short
        m.remove(new BlockPos(1, 4, 1));
        m.remove(new BlockPos(1, 4, 2));                             // caved-in roof patch

        // Interior kit (centre kept clear for the spider): toolsmith's chest, crafting table, barrel, a dead potted
        // plant, a knocked-over floor lantern, and cobwebs strung in the corners under the broken roof.
        m.put(new BlockPos(3, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(3, 1, 1), StructureParts.lootChest("minecraft:chests/village/village_toolsmith"));
        m.put(new BlockPos(1, 1, 1), Blocks.CRAFTING_TABLE.defaultBlockState());
        m.put(new BlockPos(3, 1, 2), Blocks.BARREL.defaultBlockState());
        m.put(new BlockPos(1, 1, 2), Blocks.POTTED_DEAD_BUSH.defaultBlockState());
        m.put(new BlockPos(2, 1, 1), Blocks.LANTERN.defaultBlockState());
        m.put(new BlockPos(1, 2, 1), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(3, 2, 2), Blocks.COBWEB.defaultBlockState());

        // The lean-to WOODSHED off the east wall (x=5..6, z=1..2): a worn dirt patch, two oak-fence corner posts, a
        // flat oak-slab awning resting on them and the shed eave, and a stacked woodpile sheltering beneath. This is
        // what breaks the rectangular silhouette.
        for (final int[] c : new int[][]{{5, 1}, {5, 2}, {6, 1}, {6, 2}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.COARSE_DIRT.defaultBlockState());
        }
        for (final int[] c : new int[][]{{6, 1}, {6, 2}}) {
            m.put(new BlockPos(c[0], 1, c[1]), Blocks.OAK_FENCE.defaultBlockState());
            m.put(new BlockPos(c[0], 2, c[1]), Blocks.OAK_FENCE.defaultBlockState());
        }
        for (final int[] c : new int[][]{{5, 1}, {5, 2}, {6, 1}, {6, 2}}) {
            m.put(new BlockPos(c[0], 3, c[1]), Blocks.OAK_SLAB.defaultBlockState()); // awning
        }
        m.put(new BlockPos(5, 1, 1), logX);
        m.put(new BlockPos(5, 1, 2), logX);
        m.put(new BlockPos(5, 2, 1), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        // A chopping stump out front of the woodshed — a last bit of yard clutter past the walls.
        m.put(new BlockPos(6, 1, 0), Blocks.STRIPPED_OAK_LOG.defaultBlockState());

        StructureParts.linkFences(m); // join the lean-to posts before the anchor (jigsaw placement skips neighbour updates)
        StructureParts.anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:oak_planks");
        return new Built(m, bes);
    }

    /**
     * The <b>Roadside Shrine / Cairn</b> (B6) — a wayside shrine gone to ruin, <em>not a box</em>: one stack of old stone
     * that draws in at every course up to a wall post with a lantern, inside a broken ring of low stones, some of them
     * toppled. The offering lies at its foot: a temple chest let into the stack, candles, a pot and flowers. The plants
     * bring their own moss to stand on, because most of its islands are bare stone. All vanilla. Fits the stone themes
     * (Rocky / Ancient). Peaceful — no guardian. Laid out round its anchor at (0, 0).
     */
    private static Built cairn() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        final BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        final BlockState carpet = Blocks.MOSS_CARPET.defaultBlockState();
        final BlockState brickSlab = Blocks.STONE_BRICK_SLAB.defaultBlockState();
        final BlockState mossySlab = Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState();
        final BlockState brickPost = Blocks.STONE_BRICK_WALL.defaultBlockState();

        // Worn paving under it, longest on the side you come from.
        apron(m);
        put(m, cobble, -2, 0, 0, 0, 0, 2, 0, 0, -3);
        put(m, mossy, 2, 0, 0, 0, 0, -2);
        put(m, moss, 1, 0, -2, -2, 0, 1, 2, 0, 2, -2, 0, -2, -2, 0, 2, 2, 0, -1);
        // The stack: rough stone below, dressed brick above, each course a step in from the one under it.
        put(m, cobble, 0, 1, 0, 1, 1, 0, -1, 1, 1);
        put(m, mossy, -1, 1, 0, 0, 1, 1, 1, 1, 1);
        put(m, stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.EAST, Half.BOTTOM), -2, 1, 0);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.BOTTOM), 2, 1, 0);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM), 0, 1, 2);
        put(m, mossySlab, 1, 1, 2, -1, 2, 1);
        put(m, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 0, 2, 0, 0, 4, 0);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.BOTTOM), -1, 2, 0);
        put(m, stair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM), 1, 2, 0);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), 0, 2, 1);
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), 0, 3, 0);
        put(m, brickSlab, -1, 3, 0);
        put(m, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState(), 0, 3, 1);
        put(m, brickPost, 0, 5, 0);
        put(m, Blocks.LANTERN.defaultBlockState(), 0, 6, 0);

        // The offering at its foot.
        m.put(new BlockPos(0, 1, -1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(new BlockPos(0, 1, -1), StructureParts.lootChest("minecraft:chests/village/village_temple"));
        put(m, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), -1, 1, -1);
        put(m, litCandle().setValue(BlockStateProperties.CANDLES, 3), -1, 2, -1);
        put(m, litCandle(), -1, 1, -2);
        put(m, Blocks.DECORATED_POT.defaultBlockState(), 1, 1, -1);
        put(m, Blocks.POTTED_AZURE_BLUET.defaultBlockState(), 1, 1, -2);

        // The ring: low stones, open to the north. One of the front pair still has its cap.
        put(m, brickPost, -2, 1, -3, 3, 1, 1);
        put(m, Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState(), 2, 1, -3);
        put(m, brickSlab, -2, 2, -3, 3, 1, -1);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), -3, 1, -1);
        put(m, mossy, -3, 1, 1);
        put(m, Blocks.ANDESITE_WALL.defaultBlockState(), -1, 1, 3);
        put(m, mossySlab, 1, 1, 3);
        put(m, carpet, -2, 1, 1, 2, 1, 2, -2, 1, -2, 1, 2, 1);
        put(m, Blocks.FERN.defaultBlockState(), -2, 1, 2);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), 2, 1, -1);

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:mossy_cobblestone");
        return shifted(new Built(m, bes), 3, 3);
    }

    /** The 3×3 of old cobble round (0, 0) that the cairn and the well stand on, level with the ground. */
    private static void apron(Map<BlockPos, BlockState> m) {
        final BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                m.put(new BlockPos(x, 0, z), mix(x + 3, 0, z + 3, mossy, Blocks.COBBLESTONE.defaultBlockState(), mossy));
            }
        }
    }

    /** Put {@code state} at every x, y, z triple in {@code cells}. */
    private static void put(Map<BlockPos, BlockState> m, BlockState state, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            m.put(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), state);
        }
    }

    /**
     * The <b>Graveyard Corner</b> (B10) — a small overgrown boneyard, <em>not a box</em>: two rows of leaning headstones
     * over podzol mounds, one grave dug open from below, a bare dead tree, a wither rose, and at the back a stone-brick
     * crypt with a fallen roof corner and its iron door standing open on the coffin chest. A broken fence with a gate
     * that hangs open runs round it, corners cut to fit the round pad. Vanilla. Fits any spooky theme (wired to Forest);
     * the theme's {@code mobs} pack (a zombie or two) rises from the open middle 3×3, so nothing solid stands there.
     * Laid out round its anchor at (0, 0).
     */
    private static Built graveyard() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        final BlockState chiseled = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        final BlockState slab = Blocks.STONE_BRICK_SLAB.defaultBlockState();
        final BlockState mossySlab = Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState();
        final BlockState fence = Blocks.SPRUCE_FENCE.defaultBlockState();
        final BlockState coarse = Blocks.COARSE_DIRT.defaultBlockState();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState cobbleSlab = Blocks.COBBLESTONE_SLAB.defaultBlockState();
        final BlockState web = Blocks.COBWEB.defaultBlockState();

        // The crypt, in the middle of the back, its door to the graves.
        final int x0 = -1, x1 = 3, back = -5, front = -2, mid = 1;
        for (int z = back; z <= front; z++) {
            final boolean gable = z == back || z == front;
            for (int x = x0; x <= x1; x++) {
                m.put(new BlockPos(x, 0, z), graveBrick(x, 0, z));
                for (int y = 1; y <= 3; y++) {
                    if (x == x0 || x == x1 || gable) {
                        m.put(new BlockPos(x, y, z), (x == x0 || x == x1) && gable ? brick : graveBrick(x, y, z));
                    }
                }
            }
            for (int course = 0; course < 3; course++) { // the stair roof, a third of it mossy
                m.put(new BlockPos(x0 - 1 + course, 3 + course, z), cryptRoof(x0 - 1 + course, z, Direction.EAST));
                m.put(new BlockPos(x1 + 1 - course, 3 + course, z), cryptRoof(x1 + 1 - course, z, Direction.WEST));
            }
            m.put(new BlockPos(mid, 6, z), slab);
            if (gable) {
                for (int x = x0 + 1; x < x1; x++) {
                    m.put(new BlockPos(x, 4, z), graveBrick(x, 4, z));
                }
                m.put(new BlockPos(mid, 5, z), chiseled);
            }
        }
        m.put(new BlockPos(mid, 6, front), stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM));
        m.remove(new BlockPos(4, 3, back)); // the back corner of the roof has come down
        m.remove(new BlockPos(4, 3, back + 1));
        m.remove(new BlockPos(3, 4, back));
        m.put(new BlockPos(3, 4, back + 1), slab);
        m.put(new BlockPos(4, 1, -4), cobbleSlab);
        m.put(new BlockPos(4, 1, -3), stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.BOTTOM));
        final BlockState door = Blocks.IRON_DOOR.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).setValue(BlockStateProperties.OPEN, true);
        m.put(new BlockPos(mid, 1, front), door);
        m.put(new BlockPos(mid, 2, front), door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
        m.put(new BlockPos(mid, 3, front), chiseled);
        // Inside: the coffin chest between two shoved-aside lids.
        m.put(new BlockPos(mid, 1, -4), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(new BlockPos(mid, 1, -4), StructureParts.lootChest("minecraft:chests/village/village_temple"));
        m.put(new BlockPos(0, 1, -4), slab);
        m.put(new BlockPos(2, 1, -4), mossySlab.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP)); // carries the candles
        m.put(new BlockPos(2, 2, -4), Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 2));
        m.put(new BlockPos(0, 1, -3), web);
        m.put(new BlockPos(2, 3, -3), web);
        // Its doorstep, between two posts with one lantern still lit.
        m.put(new BlockPos(mid, 0, -1), cobble);
        m.put(new BlockPos(0, 1, -1), Blocks.STONE_BRICK_WALL.defaultBlockState());
        m.put(new BlockPos(2, 1, -1), Blocks.STONE_BRICK_WALL.defaultBlockState());
        m.put(new BlockPos(2, 2, -1), Blocks.SOUL_LANTERN.defaultBlockState());

        // The graves: a headstone, no two alike, and a mound in front of it.
        grave(m, -3, -1, stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM));
        grave(m, 4, -1, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
        grave(m, -3, 2, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
        grave(m, -1, 2, Blocks.STONE_BRICK_WALL.defaultBlockState());
        grave(m, 2, 2, stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM));
        m.put(new BlockPos(4, 2, -1), mossySlab);
        m.put(new BlockPos(-3, 1, 0), Blocks.WITHER_ROSE.defaultBlockState());
        m.put(new BlockPos(-1, 1, 3), Blocks.DEAD_BUSH.defaultBlockState());
        m.put(new BlockPos(2, 0, 3), Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 1)); // dug open
        m.put(new BlockPos(2, 0, 4), Blocks.AIR.defaultBlockState());
        m.put(new BlockPos(3, 1, 3), coarse);
        m.put(new BlockPos(3, 1, 4), cobbleSlab);

        // The fence: brick posts with wood between them, broken here and there, and a gate at the front.
        gravePost(m, -4, -4, 1);
        gravePost(m, -5, 0, 1);
        gravePost(m, 5, 1, 1);
        for (final int[] p : new int[][]{{-4, 4}, {4, 4}, {-1, 5}, {1, 5}}) {
            gravePost(m, p[0], p[1], 2);
        }
        for (final int[] f : new int[][]{{-3, -5}, {-2, -5}, {-5, -3}, {-5, -2}, {-5, -1}, {-5, 1}, {-5, 3}, {-3, 5}, {-2, 5},
                {2, 5}, {5, 3}, {5, 2}, {5, 0}, {5, -2}, {5, -3}}) {
            m.put(new BlockPos(f[0], 1, f[1]), fence);
        }
        m.put(new BlockPos(-5, 1, 2), Blocks.COBBLESTONE_WALL.defaultBlockState());
        m.put(new BlockPos(3, 1, 5), Blocks.SPRUCE_SLAB.defaultBlockState());
        m.put(new BlockPos(0, 1, 5), Blocks.SPRUCE_FENCE_GATE.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH).setValue(BlockStateProperties.OPEN, true));

        // The dead tree: a straight trunk with one arm per level, bare twigs at the ends.
        final BlockState twig = Blocks.DARK_OAK_FENCE.defaultBlockState();
        fill(m, -3, -3, 1, 5, -4, -4, along(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
        fill(m, -3, -3, 6, 7, -4, -4, twig);
        m.put(new BlockPos(-3, 3, -3), along(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
        fill(m, -3, -3, 3, 4, -2, -2, twig);
        m.put(new BlockPos(-4, 4, -4), along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        fill(m, -5, -5, 4, 5, -4, -4, twig);
        m.put(new BlockPos(-2, 5, -4), along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        m.put(new BlockPos(-2, 6, -4), twig);
        m.put(new BlockPos(-3, 1, -3), stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM)); // roots
        m.put(new BlockPos(-2, 1, -4), stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM));

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(0, 0, 0), "minecraft:coarse_dirt");
        return shifted(new Built(m, bes), 5, 5);
    }

    /** The graveyard's masonry: stone brick, some of it mossy or cracked. */
    private static BlockState graveBrick(int x, int y, int z) {
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        return mix(x + 9, y, z + 9, brick, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), brick, Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
    }

    private static BlockState cryptRoof(int x, int z, Direction uphill) {
        return stair(Math.floorMod(x + z, 3) == 0 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, uphill, Half.BOTTOM);
    }

    /** A grave: {@code headstone} at {@code (x, z)} on a cobble foot, and a two-long mound south of it. */
    private static void grave(Map<BlockPos, BlockState> m, int x, int z, BlockState headstone) {
        m.put(new BlockPos(x, 1, z), headstone);
        m.put(new BlockPos(x, 0, z), Blocks.COBBLESTONE.defaultBlockState());
        m.put(new BlockPos(x, 0, z + 1), Blocks.PODZOL.defaultBlockState());
        m.put(new BlockPos(x, 0, z + 2), Blocks.COARSE_DIRT.defaultBlockState());
    }

    private static void gravePost(Map<BlockPos, BlockState> m, int x, int z, int height) {
        for (int y = 1; y <= height; y++) {
            m.put(new BlockPos(x, y, z), graveBrick(x, y, z));
        }
        m.put(new BlockPos(x, height + 1, z), Blocks.STONE_BRICK_SLAB.defaultBlockState());
    }

    /**
     * The <b>Collapsed Cabin</b> (B2) — a frozen homestead fallen to ruin, <em>not a box</em>: a 7×6 spruce cabin whose
     * back-east corner has <em>caved in</em> (walls and roof breached, fallen timbers and snow spilling inside), with a
     * cobblestone chimney breast whose stack punches up past the low eave and has lost its cap. Frosted-glass windows,
     * an open doorway, a hearth furnace, a snowy-village chest, a barrel and cobwebs within; snow has drifted in through
     * the breach. All vanilla. Fits Frozen; the theme's {@code mobs} pack (a stray) shelters in it.
     */
    private static Built collapsedCabin() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
        final BlockState logX = Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final int xMax = 6, zMax = 5;

        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), plank);
                final boolean perim = x == 0 || x == xMax || z == 0 || z == zMax;
                final boolean corner = (x == 0 || x == xMax) && (z == 0 || z == zMax);
                if (perim) {
                    m.put(new BlockPos(x, 1, z), corner ? log : plank);
                    m.put(new BlockPos(x, 2, z), corner ? log : plank);
                }
            }
        }
        gableRoof(m, 0, xMax, 0, zMax, 3, plank, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, 0);

        // Doorway (front) + two frosted windows.
        m.remove(new BlockPos(3, 1, 0));
        m.remove(new BlockPos(3, 2, 0));
        m.put(new BlockPos(0, 2, 2), Blocks.GLASS_PANE.defaultBlockState());
        m.put(new BlockPos(xMax, 2, 2), Blocks.GLASS_PANE.defaultBlockState());

        // A cobblestone chimney breast on the west wall, its stack punched up past the low eave, the cap fallen away.
        for (int y = 1; y <= 5; y++) {
            m.put(new BlockPos(0, y, 3), cobble);
        }
        m.put(new BlockPos(0, 6, 3), Blocks.COBBLESTONE_SLAB.defaultBlockState());
        m.put(new BlockPos(1, 1, 3), Blocks.FURNACE.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST)); // the hearth

        // THE COLLAPSE (back-east corner): walls + roof caved in, spilling fallen timbers and snow inside — the ruin
        // that breaks the rectangular silhouette.
        for (final BlockPos gone : new BlockPos[]{
                new BlockPos(6, 1, 4), new BlockPos(6, 2, 4), new BlockPos(6, 2, 5), new BlockPos(5, 2, 5),
                new BlockPos(4, 2, 5), new BlockPos(4, 5, 5), new BlockPos(5, 4, 5), new BlockPos(5, 4, 4),
                new BlockPos(6, 3, 5), new BlockPos(6, 3, 4)}) {
            m.remove(gone);
        }
        m.put(new BlockPos(5, 1, 5), logX);           // fallen timbers
        m.put(new BlockPos(5, 1, 4), logX);
        m.put(new BlockPos(6, 1, 5), log);
        for (final BlockPos drift : new BlockPos[]{
                new BlockPos(4, 1, 4), new BlockPos(3, 1, 4), new BlockPos(4, 1, 3), new BlockPos(2, 1, 4)}) {
            m.put(drift, Blocks.SNOW.defaultBlockState());  // snow blown in through the breach
        }

        // Interior kit (centre clear for the spawned stray): a snowy-village chest, a barrel, a crafting table, cobwebs.
        m.put(new BlockPos(5, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(5, 1, 1), StructureParts.lootChest("minecraft:chests/village/village_snowy_house"));
        m.put(new BlockPos(1, 1, 2), Blocks.BARREL.defaultBlockState());
        m.put(new BlockPos(1, 1, 1), Blocks.CRAFTING_TABLE.defaultBlockState());
        m.put(new BlockPos(1, 2, 1), Blocks.COBWEB.defaultBlockState());
        m.put(new BlockPos(5, 2, 2), Blocks.COBWEB.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:spruce_planks");
        return new Built(m, bes);
    }

    /**
     * The <b>Fossil Dig</b> (B12) — a half-excavated paleontology site, <em>not a box</em>: a sandy patch (with exposed
     * sandstone bedrock) where a fossil skeleton lies part-unearthed — a broken spine with ribs arcing up and a skull —
     * beside brushable suspicious sand/gravel (archaeology finds). A scaffold tower with a lantern, a short scaffold
     * walkway, a mason's tools chest, a fallen support beam and dead bushes make the excavation clutter. All vanilla.
     * Fits the arid themes (Desert / Badlands); the theme's {@code mobs} pack (a husk) lurks.
     */
    private static Built fossilDig() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState boneX = Blocks.BONE_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        final BlockState boneZ = Blocks.BONE_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
        final int xMax = 6, zMax = 4;

        // Sandy dig floor with a little exposed sandstone bedrock.
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), (x * 3 + z) % 5 == 0
                        ? Blocks.SANDSTONE.defaultBlockState() : Blocks.SAND.defaultBlockState());
            }
        }
        // The fossil: a broken spine (a gap at x=3 where the centre mob spawns), grounded rib pairs arcing up, a skull.
        for (final int sx : new int[]{1, 2, 4, 5}) {
            m.put(new BlockPos(sx, 1, 2), boneX);
        }
        for (final BlockPos rib : new BlockPos[]{
                new BlockPos(2, 1, 1), new BlockPos(2, 2, 1), new BlockPos(2, 3, 1),
                new BlockPos(2, 1, 3), new BlockPos(2, 2, 3), new BlockPos(2, 3, 3),
                new BlockPos(4, 1, 1), new BlockPos(4, 2, 1), new BlockPos(4, 1, 3), new BlockPos(4, 2, 3)}) {
            m.put(rib, boneZ);
        }
        m.put(new BlockPos(5, 2, 2), boneX); // skull, on the last vertebra

        // Brushable finds (archaeology) sunk in the sand.
        m.put(new BlockPos(1, 1, 1), Blocks.SUSPICIOUS_SAND.defaultBlockState());
        bes.put(new BlockPos(1, 1, 1), StructureParts.suspicious("minecraft:archaeology/desert_pyramid"));
        m.put(new BlockPos(3, 1, 3), Blocks.SUSPICIOUS_SAND.defaultBlockState());
        bes.put(new BlockPos(3, 1, 3), StructureParts.suspicious("minecraft:archaeology/desert_well"));
        m.put(new BlockPos(5, 1, 3), Blocks.SUSPICIOUS_GRAVEL.defaultBlockState());
        bes.put(new BlockPos(5, 1, 3), StructureParts.suspicious("minecraft:archaeology/desert_well"));

        // The dig frame: a scaffold tower + lantern, a short scaffold walkway, a mason's chest, a fallen beam, dead bushes.
        for (int y = 1; y <= 3; y++) {
            m.put(new BlockPos(6, y, 0), Blocks.SCAFFOLDING.defaultBlockState());
        }
        m.put(new BlockPos(6, 4, 0), Blocks.LANTERN.defaultBlockState());
        m.put(new BlockPos(5, 1, 0), Blocks.SCAFFOLDING.defaultBlockState());
        m.put(new BlockPos(4, 1, 0), Blocks.SCAFFOLDING.defaultBlockState());
        m.put(new BlockPos(0, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST)); // back to the spine
        bes.put(new BlockPos(0, 1, 2), StructureParts.lootChest("minecraft:chests/village/village_mason"));
        m.put(new BlockPos(1, 1, 4), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        m.put(new BlockPos(2, 1, 4), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        m.put(new BlockPos(0, 1, 0), Blocks.DEAD_BUSH.defaultBlockState());
        m.put(new BlockPos(6, 1, 4), Blocks.DEAD_BUSH.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:sand");
        return new Built(m, bes);
    }

    /**
     * The <b>Overgrown Well</b> (B5) — a mossy old draw-well that the green has taken back, <em>not a box</em>: a raised
     * two-course cobble curb with one corner down, holding a pool of water, and half a canopy. One post stands and carries
     * what is left of the beam, with the winch lantern over the shaft; the other has snapped and its part of the roof lies
     * on the curb and in the grass. Azalea leaves sit on the roof with vines hanging off them. A traveller's chest stands on
     * a worn cobble step. Self-contained (it brings its own walled water). All vanilla. Fits the damp themes (Lush /
     * Mushroom); the theme's {@code mobs} pack (a drowned or two, at {@code height} 2) climbs out onto the curb, so the
     * space over the curb stays open. Laid out round its anchor at (0, 0).
     */
    private static Built overgrownWell() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState plank = Blocks.OAK_SLAB.defaultBlockState();
        final BlockState beam = along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X);

        // Paving with moss round it, a worn cobble step on each side, and the two-course curb round the shaft.
        apron(m);
        put(m, cobble, -2, 0, 0, 2, 0, 0, 0, 0, -2, 0, 0, 2);
        put(m, Blocks.MOSS_BLOCK.defaultBlockState(), -2, 0, -1, -2, 0, 1, -2, 0, 2, -1, 0, 2, 1, 0, -2, 2, 0, -1, -3, 0, 0,
                2, 0, 2, 1, 0, 2, 1, 0, -3, -3, 0, 2, 3, 0, 1, -2, 0, -2);
        for (int y = 1; y <= 2; y++) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    m.put(new BlockPos(x, y, z), x == 0 && z == 0 ? Blocks.WATER.defaultBlockState()
                            : (x + z + y + 4) % 3 == 0 ? mossy : cobble);
                }
            }
        }
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 1, 2, 1); // the corner that has come down
        put(m, stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.WEST, Half.BOTTOM), 2, 1, 2);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 1, 1, 2);

        // The canopy: a whole post under half a roof, a snapped one, and the rest of the wood where it fell.
        put(m, fence, -1, 3, 0, -1, 4, 0, 1, 3, 0);
        put(m, beam, -1, 5, 0, 0, 5, 0, 2, 1, -2);
        put(m, plank, -1, 5, -1, 0, 5, -1, -1, 5, 1, 0, 5, 1, 1, 3, -1, 3, 1, -2);
        put(m, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, 4, 0);

        // The green: leaves on the roof and over its edge, vines off the leaves and up the curb, moss and ferns below.
        put(m, Blocks.AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true),
                -1, 6, 0, -1, 6, 1, -2, 5, 1, -2, 4, 1, -2, 5, 0);
        put(m, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true),
                -2, 6, 0, 0, 6, 1, -2, 5, -1);
        put(m, vine(Direction.EAST), -3, 3, 0, -3, 4, 0, -3, 5, 0, -3, 5, 1, -3, 4, 1, -2, 1, 1, -2, 2, 1);
        put(m, vine(Direction.NORTH), -2, 5, 2, -2, 4, 2, -2, 3, 2, -1, 1, 2, -1, 2, 2);
        put(m, vine(Direction.WEST), 2, 2, -1, 2, 1, -1);
        put(m, vine(Direction.SOUTH), 1, 2, -2, -1, 1, -2, -1, 2, -2);
        put(m, Blocks.MOSS_CARPET.defaultBlockState(), -1, 3, -1, 0, 3, 1, -1, 3, 1, 0, 1, -2, 0, 1, 2, -3, 1, 0, -2, 1, -1);
        put(m, Blocks.FLOWERING_AZALEA.defaultBlockState(), -2, 1, 2);
        put(m, Blocks.FERN.defaultBlockState(), 1, 1, -3, 3, 1, 1);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), -3, 1, 2, -2, 1, -2);
        m.put(new BlockPos(2, 1, 0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST)); // back to the well
        bes.put(new BlockPos(2, 1, 0), StructureParts.lootChest("minecraft:chests/village/village_plains_house"));

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:mossy_cobblestone");
        return shifted(new Built(m, bes), 3, 3);
    }

    /**
     * The <b>Beached Fishing Camp</b> (B7) — a fisher's spot gone quiet, <em>not a box</em>: a small spruce rowboat
     * hauled up on a sandy-and-gravel beach (raked gunwale stairs, a prow post, a thwart seat), with a dead campfire
     * ringed by log seats, a lantern post, a bale of dried kelp, a decorative barrel and the fisher's chest. Nothing
     * encloses it — all open, scattered clutter. All vanilla. Fits Aquatic; the theme's {@code mobs} pack (a drowned)
     * washed up beside it.
     */
    private static Built fishingCamp() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final int xMax = 6, zMax = 4;

        // A sandy beach with a little gravel washed up.
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), (x * 5 + z) % 4 == 0
                        ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState());
            }
        }
        // The beached rowboat: keel along X (bow at x=1, stern x=5), gunwale stairs raked inward, a prow post + a seat.
        for (int x = 1; x <= 5; x++) {
            m.put(new BlockPos(x, 1, 2), plank);
        }
        for (int x = 2; x <= 4; x++) {
            m.put(new BlockPos(x, 1, 1), Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
            m.put(new BlockPos(x, 1, 3), Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        }
        m.put(new BlockPos(1, 2, 2), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState()); // prow post
        m.put(new BlockPos(3, 2, 2), Blocks.SPRUCE_SLAB.defaultBlockState());          // a thwart seat

        // The camp clutter: the fisher's chest + a decorative barrel, a dead campfire ringed by log-stump seats, a
        // lantern post, a bale of dried kelp and a washed-up dead bush.
        m.put(new BlockPos(0, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST)); // back to the prow
        bes.put(new BlockPos(0, 1, 2), StructureParts.lootChest("minecraft:chests/village/village_fisher"));
        m.put(new BlockPos(0, 1, 3), Blocks.BARREL.defaultBlockState());
        m.put(new BlockPos(5, 1, 0), Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
        m.put(new BlockPos(4, 1, 0), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        m.put(new BlockPos(6, 1, 0), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        m.put(new BlockPos(6, 1, 4), Blocks.OAK_FENCE.defaultBlockState());
        m.put(new BlockPos(6, 2, 4), Blocks.OAK_FENCE.defaultBlockState());
        m.put(new BlockPos(6, 3, 4), Blocks.LANTERN.defaultBlockState());
        m.put(new BlockPos(1, 1, 4), Blocks.DRIED_KELP_BLOCK.defaultBlockState());
        m.put(new BlockPos(0, 1, 0), Blocks.DEAD_BUSH.defaultBlockState());

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:sand");
        return new Built(m, bes);
    }

    /**
     * The <b>Ruined Farmstead</b> (B3) — a homestead's plot gone back to the wild, <em>not a box</em>: a broken
     * split-rail fence pen (gaps where the rails have fallen), overgrown crop rows (young wheat on farmland, dead
     * coarse-dirt patches), a leaning scarecrow (a carved-pumpkin head on a fence-post body with fence arms), a
     * toppled hay-bale stack and a stores chest. All open, all irregular. All vanilla. Fits Meadow; the theme's
     * {@code mobs} pack (a lone surviving cow) grazes it.
     */
    private static Built ruinedFarmstead() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        // A broken split-rail pen: front (z=0) with gaps at x=2,4; the west side (x=0) with a gap at z=3.
        for (final int fx : new int[]{0, 1, 3, 5, 6}) {
            m.put(new BlockPos(fx, 1, 0), fence);
        }
        for (final int fz : new int[]{1, 2, 4}) {
            m.put(new BlockPos(0, 1, fz), fence);
        }
        // Overgrown crop rows: farmland with young wheat, dead coarse-dirt patches worked back in.
        for (int x = 1; x <= 5; x++) {
            for (int z = 2; z <= 4; z++) {
                if (Math.floorMod(x * 3 + z, 4) == 0) {
                    m.put(new BlockPos(x, 0, z), Blocks.COARSE_DIRT.defaultBlockState());
                } else {
                    m.put(new BlockPos(x, 0, z), Blocks.FARMLAND.defaultBlockState());
                    if (Math.floorMod(x * 3 + z, 4) == 1) {
                        m.put(new BlockPos(x, 1, z), Blocks.WHEAT.defaultBlockState());
                    }
                }
            }
        }
        // A leaning scarecrow (front-centre), a toppled hay stack, and the stores chest.
        m.put(new BlockPos(3, 1, 5), fence);
        m.put(new BlockPos(3, 2, 5), fence);
        m.put(new BlockPos(2, 2, 5), fence); // arm
        m.put(new BlockPos(4, 2, 5), fence); // arm
        m.put(new BlockPos(3, 3, 5), Blocks.CARVED_PUMPKIN.defaultBlockState());
        m.put(new BlockPos(6, 1, 4), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(new BlockPos(6, 1, 3), Blocks.HAY_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        m.put(new BlockPos(6, 2, 4), Blocks.HAY_BLOCK.defaultBlockState());
        m.put(new BlockPos(1, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH)); // into the field, not the barrel
        bes.put(new BlockPos(1, 1, 1), StructureParts.lootChest("minecraft:chests/village/village_plains_house"));
        m.put(new BlockPos(2, 1, 1), Blocks.BARREL.defaultBlockState());

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:farmland");
        return new Built(m, bes);
    }

    /**
     * The <b>Hunter's Blind</b> (B4) — an abandoned hunting stand, <em>not a box</em>: a raised plank platform up on
     * four oak-log legs (the whole thing elevated is the anti-box), reached by a ladder up one leg, ringed by a fence
     * railing with an open access gap, part-shaded by a slab lean-to canopy. A fletcher's chest sits on the deck; a
     * cold campfire and a barrel wait on the ground below. All vanilla. Fits Forest; the theme's {@code mobs} pack (a
     * skeleton) keeps the stand.
     */
    private static Built huntersBlind() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();

        // Four log legs (3 tall) + a 3×3 plank deck at y4.
        for (final int[] leg : new int[][]{{1, 1}, {3, 1}, {1, 3}, {3, 3}}) {
            for (int y = 1; y <= 3; y++) {
                m.put(new BlockPos(leg[0], y, leg[1]), log);
            }
        }
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                m.put(new BlockPos(x, 4, z), Blocks.OAK_PLANKS.defaultBlockState());
            }
        }
        // Fence railing around the deck (y5), with the front-left corner left open for the ladder access.
        for (final int[] r : new int[][]{{2, 1}, {3, 1}, {1, 2}, {3, 2}, {1, 3}, {2, 3}, {3, 3}}) {
            m.put(new BlockPos(r[0], 5, r[1]), fence);
        }
        // A ladder up the west face of the front-left leg.
        for (int y = 1; y <= 4; y++) {
            m.put(new BlockPos(0, y, 1), Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        }
        // A slab lean-to canopy shading the back of the deck (held on the back railing).
        for (int x = 1; x <= 3; x++) {
            m.put(new BlockPos(x, 6, 3), Blocks.OAK_SLAB.defaultBlockState());
        }
        // The fletcher's chest on the deck; a cold campfire + a barrel on the ground below.
        m.put(new BlockPos(2, 5, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(new BlockPos(2, 5, 2), StructureParts.lootChest("minecraft:chests/village/village_fletcher"));
        m.put(new BlockPos(2, 1, 2), Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
        m.put(new BlockPos(1, 1, 2), Blocks.BARREL.defaultBlockState());

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:grass_block");
        return new Built(m, bes);
    }

    /**
     * The <b>Collapsed Mine Head</b> (B11) — a played-out mine's entrance, <em>not a box</em>: a timbered adit mouth
     * (oak-log frame + lintel over a dark deepslate opening) set into the ground, a stub of rail running out of it to
     * a derelict chest-minecart, spoil heaps of cobble/coal/gravel tumbled to the sides, and a lantern on a support
     * post. All open, irregular. All vanilla. Fits the stone themes (Rocky); the theme's {@code mobs} pack (a cave
     * spider) nests in the shaft.
     */
    private static Built mineHead() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Map<BlockPos, CompoundTag> entities = new HashMap<>();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();

        // The timbered adit mouth at the back (z=4): two log posts + a lintel over a dark deepslate opening.
        m.put(new BlockPos(2, 1, 4), log);
        m.put(new BlockPos(2, 2, 4), log);
        m.put(new BlockPos(4, 1, 4), log);
        m.put(new BlockPos(4, 2, 4), log);
        for (int x = 2; x <= 4; x++) {
            m.put(new BlockPos(x, 3, 4), Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X)); // lintel
        }
        m.put(new BlockPos(3, 1, 4), Blocks.DEEPSLATE.defaultBlockState());
        m.put(new BlockPos(3, 2, 4), Blocks.DEEPSLATE.defaultBlockState()); // the dark tunnel, going nowhere
        m.put(new BlockPos(3, 3, 4), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));

        // A rail stub running out of the mouth (along Z, the default shape) to a derelict chest-minecart.
        for (int z = 0; z <= 3; z++) {
            m.put(new BlockPos(3, 0, z), Blocks.RAIL.defaultBlockState());
        }
        m.put(new BlockPos(3, 0, 4), cobble); // the rail bed at the mouth
        entities.put(new BlockPos(3, 0, 1), StructureParts.chestMinecart("minecraft:chests/abandoned_mineshaft"));

        // Spoil heaps tumbled to the sides: cobble, a chunk of coal ore, gravel.
        m.put(new BlockPos(1, 1, 3), cobble);
        m.put(new BlockPos(1, 1, 2), Blocks.COAL_ORE.defaultBlockState());
        m.put(new BlockPos(2, 1, 2), Blocks.GRAVEL.defaultBlockState());
        m.put(new BlockPos(5, 1, 3), Blocks.GRAVEL.defaultBlockState());
        m.put(new BlockPos(5, 1, 2), cobble);
        m.put(new BlockPos(1, 1, 0), Blocks.COBWEB.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(3, 0, 4), "minecraft:cobblestone");
        return new Built(m, bes, entities);
    }

    /**
     * The <b>Prospector's Camp</b> (B8) — a lone digger's camp gone cold, <em>not a box</em>: a striped canvas tent with
     * a bedroll and a lantern inside, a spoil heap showing the coal it was dug for, a short track to the ore tub, an
     * awning over the tools chest and stores, a dead campfire with log seats and a lamp on a post. The middle stays
     * clear for the theme's {@code mobs} pack (a husk). All vanilla. Fits the arid themes (Desert).
     */
    private static Built prospectorsCamp() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        final BlockState barrel = Blocks.BARREL.defaultBlockState();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();

        tent(m, new BlockPos(2, 0, 2), Direction.NORTH, Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL,
                Blocks.LIGHT_BLUE_CARPET, Blocks.WHITE_CARPET);
        m.put(new BlockPos(3, 1, 1), barrel.setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(2, 2, 1), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        // The dig: a heap of spoil stepping down from the corner, and a track to the ore tub.
        m.put(new BlockPos(8, 1, 0), Blocks.STONE.defaultBlockState());
        m.put(new BlockPos(8, 2, 0), cobble);
        m.put(new BlockPos(8, 3, 0), gravel);
        m.put(new BlockPos(7, 1, 0), cobble);
        m.put(new BlockPos(7, 2, 0), Blocks.COAL_ORE.defaultBlockState());
        m.put(new BlockPos(8, 1, 1), Blocks.ANDESITE.defaultBlockState());
        m.put(new BlockPos(8, 2, 1), cobble);
        m.put(new BlockPos(7, 1, 1), cobble);
        m.put(new BlockPos(6, 1, 0), gravel);
        m.put(new BlockPos(8, 1, 2), gravel);
        fill(m, 6, 6, 1, 1, 1, 3, Blocks.RAIL.defaultBlockState());
        m.put(new BlockPos(6, 1, 4), Blocks.CAULDRON.defaultBlockState());
        m.put(new BlockPos(7, 1, 4), barrel.setValue(BlockStateProperties.FACING, Direction.UP));
        // The stores, under an awning.
        fill(m, 0, 0, 1, 2, 5, 5, fence);
        fill(m, 0, 0, 1, 2, 8, 8, fence);
        fill(m, 0, 0, 3, 3, 5, 8, Blocks.SPRUCE_SLAB.defaultBlockState());
        m.put(new BlockPos(0, 1, 6), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(0, 1, 6), StructureParts.lootChest("minecraft:chests/village/village_mason"));
        fill(m, 0, 0, 1, 2, 7, 7, barrel.setValue(BlockStateProperties.FACING, Direction.EAST));
        // The cold campfire with its stones and seats, a lamp on an arm, dead bushes.
        m.put(new BlockPos(5, 1, 6), Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
        for (final int[] c : new int[][] {{4, 6}, {6, 6}, {5, 5}}) {
            m.put(new BlockPos(c[0], 1, c[1]), Blocks.COBBLESTONE_SLAB.defaultBlockState());
        }
        fill(m, 5, 6, 1, 1, 8, 8, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
        m.put(new BlockPos(8, 1, 6), along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
        fill(m, 2, 2, 1, 3, 8, 8, fence);
        m.put(new BlockPos(3, 3, 8), fence);
        m.put(new BlockPos(3, 2, 8), Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        m.put(new BlockPos(8, 1, 8), Blocks.DEAD_BUSH.defaultBlockState());
        m.put(new BlockPos(5, 1, 1), Blocks.DEAD_BUSH.defaultBlockState());

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(4, 0, 4), "minecraft:sand");
        return new Built(m, bes);
    }

    /**
     * The <b>Bandit Camp</b> (B9) — an outlaws' hideout, <em>not a box</em>: two striped tents with bedrolls, facing a
     * trodden fire ring with a spit and log seats, under a black-and-red flag. Stolen barrels are stacked by a spoils
     * chest of pillager-outpost loot; stakes, a skull on a pole and the bones of a past victim warn visitors off. The
     * middle stays clear for the theme's {@code mobs} pack (a pair of pillagers). All vanilla. Fits the arid/rugged
     * themes (Badlands).
     */
    private static Built banditCamp() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState barrel = Blocks.BARREL.defaultBlockState();
        final BlockState fence = Blocks.SPRUCE_FENCE.defaultBlockState();

        tent(m, new BlockPos(2, 0, 2), Direction.NORTH, Blocks.RED_WOOL, Blocks.BLACK_WOOL, Blocks.BROWN_CARPET, Blocks.GRAY_CARPET);
        tent(m, new BlockPos(6, 0, 5), Direction.EAST, Blocks.BLACK_WOOL, Blocks.BROWN_WOOL, Blocks.RED_CARPET, Blocks.GRAY_CARPET);
        m.put(new BlockPos(3, 1, 1), barrel.setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(7, 1, 6), barrel.setValue(BlockStateProperties.FACING, Direction.UP));
        // The cold fire under its spit, stones and log seats round it, the ground trodden bare.
        m.put(new BlockPos(2, 1, 6), Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
        fill(m, 1, 1, 1, 2, 6, 6, fence);
        fill(m, 3, 3, 1, 2, 6, 6, fence);
        m.put(new BlockPos(2, 2, 6), fence);
        m.put(new BlockPos(2, 1, 5), Blocks.COBBLESTONE_SLAB.defaultBlockState());
        m.put(new BlockPos(2, 1, 7), Blocks.COBBLESTONE_SLAB.defaultBlockState());
        fill(m, 1, 2, 1, 1, 8, 8, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
        fill(m, 0, 0, 1, 1, 4, 5, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
        for (final int[] c : new int[][] {{3, 4}, {3, 5}, {4, 6}, {5, 4}, {4, 3}, {1, 7}}) {
            m.put(new BlockPos(c[0], 0, c[1]), Blocks.COARSE_DIRT.defaultBlockState());
        }
        // The flag, and the spoils beside it.
        fill(m, 5, 5, 1, 5, 1, 1, fence);
        fill(m, 6, 7, 4, 5, 1, 1, Blocks.BLACK_WOOL.defaultBlockState());
        m.put(new BlockPos(6, 4, 1), Blocks.RED_WOOL.defaultBlockState());
        m.put(new BlockPos(7, 1, 0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(new BlockPos(7, 1, 0), StructureParts.lootChest("minecraft:chests/pillager_outpost"));
        m.put(new BlockPos(8, 1, 0), barrel.setValue(BlockStateProperties.FACING, Direction.UP));
        m.put(new BlockPos(8, 2, 0), barrel.setValue(BlockStateProperties.FACING, Direction.SOUTH));
        m.put(new BlockPos(8, 1, 1), barrel.setValue(BlockStateProperties.FACING, Direction.WEST));
        // The warning at the far edge: a skull on a pole, picked-clean bones, sharpened stakes.
        fill(m, 4, 4, 1, 2, 8, 8, fence);
        m.put(new BlockPos(4, 3, 8), Blocks.SKELETON_SKULL.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, 8)); // looks out
        fill(m, 5, 6, 1, 1, 8, 8, along(Blocks.BONE_BLOCK, Direction.Axis.X));
        m.put(new BlockPos(6, 2, 8), Blocks.COBWEB.defaultBlockState());
        for (final int[] stake : new int[][] {{0, 2}, {7, 3}, {8, 2}}) {
            fill(m, stake[0], stake[0], 1, stake[1], 8, 8, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
            m.put(new BlockPos(stake[0], stake[1] + 1, 8), fence);
        }

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(4, 0, 4), "minecraft:coarse_dirt");
        return new Built(m, bes);
    }

    /**
     * An A-frame tent of wool, five wide and three long: open at {@code door}, closed at the far end, with a bedroll
     * along its left side. The canvas runs {@code canvas}, {@code stripe}, {@code canvas} from front to back.
     *
     * @param door   the ground cell in the middle of the open end
     * @param inward the way you walk in
     */
    private static void tent(Map<BlockPos, BlockState> m, BlockPos door, Direction inward, Block canvas, Block stripe,
                             Block bed, Block pillow) {
        final Direction across = inward.getClockWise();
        for (int depth = 0; depth <= 2; depth++) {
            final BlockPos middle = door.relative(inward, depth);
            for (int side = -2; side <= 2; side++) {
                m.put(middle.relative(across, side).above(3 - Math.abs(side)), (depth == 1 ? stripe : canvas).defaultBlockState());
            }
        }
        final BlockPos back = door.relative(inward, 2);
        for (int side = -1; side <= 1; side++) {
            m.put(back.relative(across, side).above(), canvas.defaultBlockState());
        }
        m.put(back.above(2), canvas.defaultBlockState());
        final BlockPos feet = door.relative(across, -1).above();
        m.put(feet, bed.defaultBlockState());
        m.put(feet.relative(inward), pillow.defaultBlockState());
    }

    /** A lit candle (a single taper) for a shrine. */
    private static BlockState litCandle() {
        return Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true);
    }

    /** A deterministic weathered stone-brick mix (plain / mossy / cracked) for a ruined look. */
    private static BlockState weatheredBrick(int a, int b) {
        return switch (Math.floorMod(a * 7 + b * 13, 5)) {
            case 0 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            case 1 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }
}
