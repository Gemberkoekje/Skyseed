package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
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
     * [[skyseed-no-boxes]]): a 5×4 shed of patched oak boards on a stone foot, under a steep spruce roof that runs on in a
     * flatter slope over a woodpile. The back-east corner has given way, the roof has a hole, leaves grow on it and vines
     * hang down the back. Out front stand a rain barrel and a chopping stump with the handle still in it. Inside: a
     * toolsmith's chest, a crafting table, a barrel, a seat and cobwebs. All vanilla, so it ships in the base mod. Anchored
     * at the shed's floor; the theme's {@code mobs} pack (a lone spider) starts on the ridge ({@code height} 6): a
     * spider is too wide for the room inside.
     */
    private static Built toolShed() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState logX = along(Blocks.OAK_LOG, Direction.Axis.X);
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        final int xMax = 4, zMax = 3; // the shed proper is 5×4; the woodshed extends it to x = 6

        // Floor, a stone foot, two courses of boards with a spruce one patched in here and there, boards in the gables.
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), plank);
                if (x != 0 && x != xMax && z != 0 && z != zMax) {
                    continue;
                }
                final boolean corner = (x == 0 || x == xMax) && (z == 0 || z == zMax);
                m.put(new BlockPos(x, 1, z), corner ? log : mix(x, 1, z, cobble, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), cobble));
                for (int y = 2; y <= 3; y++) {
                    m.put(new BlockPos(x, y, z), corner ? log : mix(x, y, z, plank, plank, plank, Blocks.SPRUCE_PLANKS.defaultBlockState(), plank));
                }
            }
        }
        for (final int z : new int[]{0, zMax}) {
            put(m, plank, 1, 4, z, 2, 4, z, 3, 4, z, 2, 5, z);
        }
        pitchedRoof(m, -1, 5, -1, 4, 3, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB.defaultBlockState());
        put(m, Blocks.GLASS_PANE.defaultBlockState(), 2, 5, 0, 0, 2, 1);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.SOUTH), 2, 5, 3);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.WEST), -1, 2, 2);

        // The doorway, then the ruin: boards gone, the back-east corner post snapped, a hole in the roof.
        clear(m, 2, 1, 0, 2, 2, 0);
        clear(m, 1, 3, 0, 2, 3, 3, 3, 3, 3, 3, 4, 3, 4, 2, 3, 4, 3, 3, 4, 4, 3, 4, 4, 4, 5, 3, 3, 5, 3, 4, 3, 5, 4);
        clear(m, 0, 4, 1, 0, 4, 2, 1, 5, 1, 1, 5, 2);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), 3, 3, 0);

        // Inside: chest, crafting table with a dead plant on it, a barrel and a seat.
        m.put(new BlockPos(3, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(3, 1, 1), StructureParts.lootChest("minecraft:chests/village/village_toolsmith"));
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), 1, 1, 1);
        put(m, standingBarrel(), 3, 1, 2);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), 1, 1, 2);
        put(m, Blocks.POTTED_DEAD_BUSH.defaultBlockState(), 1, 2, 1, 3, 1, -1);
        put(m, Blocks.COBWEB.defaultBlockState(), 3, 3, 2, 1, 3, 1, 2, 4, 1);

        // Out front: a tool hook by the door, a rain barrel under the eave, a worn step.
        put(m, Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 3, 2, -1);
        put(m, waterCauldron(2), 1, 1, -1);
        put(m, cobble, 2, 0, -1);
        put(m, dirt, 1, 0, -1, 5, 0, 0, 6, 0, 0);

        // The woodshed: the roof runs on over the stacked logs, held up by two posts, with a slab fallen out of its edge.
        for (int z = 1; z <= 3; z++) {
            put(m, Blocks.SPRUCE_SLAB.defaultBlockState(), 6, 3, z);
            put(m, dirt, 5, 0, z, 6, 0, z);
            put(m, logX, 5, 1, z);
        }
        put(m, topSlab(Blocks.SPRUCE_SLAB), 7, 2, 1, 7, 2, 3);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.BOTTOM), 5, 3, 3);
        put(m, Blocks.SPRUCE_FENCE.defaultBlockState(), 6, 1, 1, 6, 2, 1, 6, 1, 3, 6, 2, 3);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), 5, 2, 1);
        put(m, logX, 5, 2, 2);
        put(m, Blocks.OAK_SLAB.defaultBlockState(), 6, 1, 2, 4, 1, 4);
        put(m, Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 6, 1, 0); // the stump, with a handle in it
        put(m, Blocks.LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST).setValue(BlockStateProperties.POWERED, true), 6, 2, 0);

        // The green.
        put(m, Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true), -1, 4, 3, -1, 4, 2, 0, 5, 3);
        put(m, vine(Direction.EAST), -1, 2, 3, -1, 1, 3);
        put(m, vine(Direction.NORTH), 1, 2, 4, 1, 1, 4, 0, 2, 4);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), 0, 1, -1, 3, 1, 4);
        put(m, Blocks.FERN.defaultBlockState(), -1, 1, 1);

        StructureParts.linkFences(m); // join the woodshed posts before the anchor (jigsaw placement skips neighbour updates)
        StructureParts.anchor(m, bes, new BlockPos(2, 0, 2), "minecraft:oak_planks");
        return shifted(new Built(m, bes), 1, 1);
    }

    /** A pitched roof, its ridge along Z over the middle of {@code [x0..x1]}: one course of stairs a step, {@code ridge} on top. */
    private static void pitchedRoof(Map<BlockPos, BlockState> m, int x0, int x1, int z0, int z1, int eaveY, Block stairs, BlockState ridge) {
        final int mid = (x0 + x1) / 2;
        for (int x = x0; x <= x1; x++) {
            final int y = eaveY + mid - x0 - Math.abs(x - mid);
            fill(m, x, x, y, y, z0, z1, x == mid ? ridge : stair(stairs, x < mid ? Direction.EAST : Direction.WEST, Half.BOTTOM));
        }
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
     * The <b>Collapsed Cabin</b> (B2) — a frozen homestead fallen to ruin, <em>not a box</em>: a 7×6 log cabin on a stone
     * foot, under a dark oak roof with spruce verges and snow on it, whose back-east corner has <em>caved in</em>. Fallen
     * timbers and snow lie in the breach and snow has drifted in over the floor and up against the walls. The chimney stands
     * outside the west wall, a wide breast with a stack that lost its cap, over the hearth furnace. Shuttered windows, an open
     * doorway, a snowy-village chest, a barrel with a lantern on it and cobwebs within. All vanilla. Fits Frozen; the theme's
     * {@code mobs} pack (a stray) shelters in it.
     */
    private static Built collapsedCabin() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState logX = along(Blocks.SPRUCE_LOG, Direction.Axis.X);
        final BlockState logZ = along(Blocks.SPRUCE_LOG, Direction.Axis.Z);
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        final BlockState andesite = Blocks.ANDESITE.defaultBlockState();
        final BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();
        final int xMax = 6, zMax = 5;

        // Floor, a stone foot, two courses of logs that cross at the corner posts, boards in the gables.
        for (int x = 0; x <= xMax; x++) {
            for (int z = 0; z <= zMax; z++) {
                m.put(new BlockPos(x, 0, z), plank);
                final boolean end = z == 0 || z == zMax;
                final boolean side = x == 0 || x == xMax;
                if (end || side) {
                    m.put(new BlockPos(x, 1, z), mix(x, 1, z, cobble, cobble, mossy, andesite));
                    fill(m, x, x, 2, 3, z, z, end && side ? Blocks.SPRUCE_LOG.defaultBlockState() : end ? logX : logZ);
                }
                if (end && !side) {
                    fill(m, x, x, 4, 3 + Math.min(x, xMax - x), z, z, plank);
                }
            }
        }
        // A flat ridge, so that snow can lie on it, and a verge of paler boards over the door.
        pitchedRoof(m, -1, 7, -1, 6, 3, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        pitchedRoof(m, -1, 7, -1, -1, 3, Blocks.SPRUCE_STAIRS, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        clear(m, 3, 1, 0, 3, 2, 0); // the doorway
        put(m, cobble, 3, 0, -1);
        put(m, Blocks.GLASS_PANE.defaultBlockState(), 3, 5, 0, 1, 2, 0, 5, 2, 0, 6, 2, 2);
        put(m, shutter(Blocks.DARK_OAK_TRAPDOOR, Direction.EAST), 7, 2, 1, 7, 2, 3);

        // The chimney outside the west wall: a wide breast, shoulders, a stack; the hearth opens into the room.
        for (int y = 1; y <= 3; y++) {
            for (int z = 2; z <= 4; z++) {
                m.put(new BlockPos(-1, y, z), mix(9, y, z, cobble, mossy, cobble, andesite));
            }
        }
        for (int y = 4; y <= 7; y++) {
            m.put(new BlockPos(-1, y, 3), mix(9, y, 3, cobble, cobble, mossy));
        }
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM), -1, 4, 2);
        put(m, stair(Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM), -1, 4, 4);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), -1, 8, 3);
        put(m, cobble, 0, 2, 3, 0, 3, 3, 0, 4, 3);
        put(m, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), 0, 1, 3);

        // THE COLLAPSE (back-east corner): a bite out of walls and roof that narrows towards the ridge, with fallen timbers and
        // snow in it.
        for (final BlockPos p : BlockPos.betweenClosed(3, 2, 3, 7, 7, 6)) {
            final double reach = p.getY() <= 3 ? 3.3 : 3.9 - 0.35 * (p.getY() - 3);
            if (Math.pow(p.getX() - 7, 2) + Math.pow(p.getZ() - 6, 2) <= reach * reach + 0.1) {
                m.remove(p);
            }
        }
        put(m, Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 6, 1, 5);
        put(m, logZ, 6, 2, 3);
        put(m, logX, 5, 1, 4, 6, 1, 4, 7, 1, 4);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM), 4, 1, 4);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), 5, 2, 4);
        put(m, snow, 5, 1, 5);

        // Snow: whole patches of the roof, a cover on the ridge, drifts in the breach, over the floor and round the walls.
        for (final int[] c : new int[][]{{-1, 3, 0}, {-1, 3, 1}, {-1, 3, 2}, {-1, 3, 4}, {-1, 3, 5}, {0, 4, 0}, {0, 4, 1}, {0, 4, 2},
                {0, 4, 4}, {0, 4, 5}, {1, 5, 1}, {1, 5, 2}, {1, 5, 3}, {1, 5, 4}, {2, 6, 2}, {2, 6, 3}, {4, 6, 1}, {4, 6, 2},
                {5, 5, 1}, {5, 5, 2}, {6, 4, 0}, {6, 4, 1}, {7, 3, 0}, {7, 3, 1}, {7, 3, 2}}) {
            m.put(new BlockPos(c[0], c[1], c[2]), snow);
        }
        drift(m, 1, 0, 5, 2, 1, 6, 3, -1, 4, 5, 7, 4, 0, 5, 6, 1, 4, 7, 2, 3, 8, 2, 3, 8, 4);
        drift(m, 2, -1, 4, 0, 2, 7, 2, 0, 5, 4, 6, 5, 1, 3, 8, -1, 3, 8, 1, 3, 8, 3);
        drift(m, 3, 0, 5, 1, 1, 6, 2, 7, 4, 1, 5, 6, 2, 3, 8, 0, 5, 2, 5);
        drift(m, 4, -1, 4, 1);
        drift(m, 1, 2, 1, 4, 3, 1, 3, 4, 1, 6, 7, 1, 1, 0, 1, -1, -1, 1, 5);
        drift(m, 2, 4, 1, 3, 7, 1, 3, 6, 1, 6, 1, 1, -1, 5, 1, -1, -1, 1, 0);
        drift(m, 3, 3, 1, 4, 7, 1, 5, 5, 1, 6, 6, 1, -1, -1, 1, 1);

        // Interior kit under a tie beam (centre clear for the spawned stray).
        fill(m, 1, 5, 3, 3, 2, 2, logX);
        m.put(new BlockPos(5, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(5, 1, 1), StructureParts.lootChest("minecraft:chests/village/village_snowy_house"));
        put(m, standingBarrel(), 1, 1, 2);
        put(m, Blocks.LANTERN.defaultBlockState(), 1, 2, 2);
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), 1, 1, 1);
        put(m, Blocks.COBWEB.defaultBlockState(), 5, 2, 2, 1, 3, 1, 4, 3, 3);

        StructureParts.anchor(m, bes, new BlockPos(3, 0, 2), "minecraft:spruce_planks");
        return shifted(new Built(m, bes), 1, 1);
    }

    /**
     * The <b>Fossil Dig</b> (B12) — a half-excavated skeleton in a real pit, <em>not a box</em>: two steps lead down to a
     * backbone that lies in the floor, with pairs of ribs standing up from it out of the sand, one of them snapped, and a
     * long skull with dark eyes and teeth at the western end. Toward the tail everything is still in the ground. Two
     * suspicious sands and a gravel in the floor wait for a brush. On the edge: a table of finds and a mason's chest under
     * an awning, a scaffold with a lamp, the spoil heap and dead bushes. All vanilla. Fits the arid themes (Desert /
     * Badlands, which reads it through {@code fossil_dig/dig_red} for its red sand); the theme's {@code mobs} pack (a husk)
     * lurks.
     *
     * <p>Seated at {@code sink} 2: the ground's surface is y = 2, the lower step y = 1 and the pit's floor y = 0, and the air
     * above the floor is part of the template. Laid out round its anchor at (0, 0), in the backbone.
     */
    private static Built fossilDig() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        digPit(m);
        digRibs(m);
        digSkull(m);
        digFind(m, bes, 1, 1, Blocks.SUSPICIOUS_SAND, "minecraft:archaeology/desert_pyramid");
        digFind(m, bes, -1, -2, Blocks.SUSPICIOUS_SAND, "minecraft:archaeology/desert_well");
        digFind(m, bes, 1, -2, Blocks.SUSPICIOUS_GRAVEL, "minecraft:archaeology/desert_well");

        // The awning, with the chest and the table of finds.
        put(m, Blocks.OAK_FENCE.defaultBlockState(), 1, 3, -5, 1, 4, -5, 3, 3, -5, 3, 4, -5, 3, 3, -4, 3, 4, -4);
        fill(m, 1, 3, 5, 5, -5, -4, Blocks.WHITE_WOOL.defaultBlockState());
        fill(m, 2, 2, 5, 5, -5, -4, Blocks.LIGHT_GRAY_WOOL.defaultBlockState());
        final BlockPos chest = new BlockPos(2, 3, -5);
        m.put(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        bes.put(chest, StructureParts.lootChest("minecraft:chests/village/village_mason"));
        put(m, topSlab(Blocks.OAK_SLAB), 0, 3, -5, -1, 3, -5);
        put(m, Blocks.DECORATED_POT.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 4, -5);
        put(m, Blocks.LANTERN.defaultBlockState(), -1, 4, -5, -4, 6, -4);

        // The scaffold beside the skull, the spoil heap on the other side, and what grows here.
        put(m, Blocks.SCAFFOLDING.defaultBlockState().setValue(BlockStateProperties.STABILITY_DISTANCE, 0),
                -4, 3, -4, -4, 4, -4, -4, 5, -4, -3, 3, -5);
        put(m, Blocks.SAND.defaultBlockState(), 0, 3, 5, 1, 3, 5);
        put(m, Blocks.SANDSTONE_SLAB.defaultBlockState(), 1, 4, 5, 2, 3, 5, -1, 3, 5);
        put(m, Blocks.DEAD_BUSH.defaultBlockState(), -3, 3, 5, 5, 3, -3);

        linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:bone_block[axis=x]");
        return shifted(new Built(m, bes), 6, 5);
    }

    /** The pit, in two oval steps. Its floor is stone near the rim, where the island is thin and sand would fall out of it. */
    private static void digPit(Map<BlockPos, BlockState> m) {
        final BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = -6; x <= 6; x++) {
            for (int z = -4; z <= 4; z++) {
                if (x * x + z * z > 36) {
                    continue; // past the levelled ground
                }
                if (oval(x + 1, z, 4.6, 3.4)) {
                    m.put(new BlockPos(x, 0, z), digFloor(x, 0, z));
                    m.put(new BlockPos(x, 1, z), air);
                    m.put(new BlockPos(x, 2, z), air);
                } else if (oval(x + 0.8, z, 5.6, 4.5)) {
                    m.put(new BlockPos(x, 1, z), digFloor(x, 1, z));
                    m.put(new BlockPos(x, 2, z), air);
                }
            }
        }
    }

    private static boolean oval(double x, double z, double halfLength, double halfWidth) {
        return x * x / (halfLength * halfLength) + z * z / (halfWidth * halfWidth) <= 1;
    }

    private static BlockState digFloor(int x, int y, int z) {
        final boolean middle = x * x + z * z <= 12;
        return (middle && scatter(x, y, z, 3) != 0 ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState();
    }

    /** The backbone in the floor and three pairs of ribs, lower toward the tail, whose last pair just breaks the surface. */
    private static void digRibs(Map<BlockPos, BlockState> m) {
        final BlockState spine = along(Blocks.BONE_BLOCK, Direction.Axis.X);
        final BlockState across = along(Blocks.BONE_BLOCK, Direction.Axis.Z);
        final BlockState upright = along(Blocks.BONE_BLOCK, Direction.Axis.Y);
        fill(m, -1, 3, 0, 0, 0, 0, spine);
        for (final int side : new int[]{-1, 1}) {
            for (final int[] rib : new int[][]{{0, 5}, {2, 6}, {4, 4}}) {
                final int x = rib[0];
                final int top = rib[1];
                if (x < 4) {
                    put(m, across, x, 0, side, x, 0, 2 * side);
                    put(m, upright, x, 0, 3 * side);
                }
                for (int y = 1; y < top; y++) {
                    put(m, upright, x, y, 3 * side);
                }
                put(m, across, x, top, 3 * side, x, top, 2 * side);
            }
            put(m, across, 6, 3, side);
        }
        // One rib has snapped; its end lies on the step.
        clear(m, 2, 4, -3, 2, 5, -3, 2, 6, -3, 2, 6, -2);
        put(m, spine, 1, 2, -4, 2, 2, -4);
    }

    /** The skull, looking west: a cranium with dark eyes, a snout with its teeth, and the jaw on the pit's floor. */
    private static void digSkull(Map<BlockPos, BlockState> m) {
        final BlockState bone = along(Blocks.BONE_BLOCK, Direction.Axis.X);
        final BlockState tooth = stair(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.EAST, Half.TOP);
        fill(m, -5, -3, 0, 0, -1, 1, bone);
        fill(m, -4, -2, 2, 2, -1, 1, bone);
        fill(m, -3, -2, 3, 4, -1, 1, bone);
        put(m, bone, -4, 3, 0, -5, 2, 0);
        for (final int side : new int[]{-1, 1}) {
            put(m, Blocks.COAL_BLOCK.defaultBlockState(), -3, 3, side);
            put(m, along(Blocks.BONE_BLOCK, Direction.Axis.Y), -2, 1, side);
            put(m, tooth, -4, 1, side, -3, 1, side);
        }
        put(m, tooth, -5, 1, 0);
    }

    /** Something to brush out of the pit's floor. */
    private static void digFind(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, int x, int z, Block block, String loot) {
        m.put(new BlockPos(x, 0, z), block.defaultBlockState());
        bes.put(new BlockPos(x, 0, z), StructureParts.suspicious(loot));
    }

    /**
     * The <b>Overgrown Well</b> (B5) — a mossy old draw-well that the green has taken back, <em>not a box</em>: a raised
     * two-course cobble curb with one corner down, holding a pool of water, and half a canopy. One post stands and carries
     * what is left of the beam, with the winch lantern over the shaft; the other has snapped and its part of the roof lies
     * on the curb and in the grass. Azalea leaves sit on the roof with vines hanging off them. A traveller's chest stands on
     * a worn cobble step. Self-contained (it brings its own walled water). All vanilla. Fits the damp themes (Lush /
     * Mushroom); the theme's {@code mobs} pack (a drowned or two) haunts the shaft and the ground round it. Laid out round its
     * anchor at (0, 0).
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
     * The <b>Beached Fishing Camp</b> (B7) — a fisher's spot gone quiet, <em>not a box</em>: a sandy beach round a little inlet,
     * with a jetty on log posts and a lamp at its end. A spruce rowing boat with flared sides lies hauled up on the sand, a net
     * and the last catch hang on a drying rack, and seats stand round a dead campfire. The stores are at the head of the
     * jetty: barrels, a bale of dried kelp and the fisher's chest. All vanilla. Fits Aquatic; the theme's {@code mobs} pack
     * (a drowned) washed up beside it. Laid out round its anchor at (0, 0).
     */
    private static Built fishingCamp() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState sand = Blocks.SAND.defaultBlockState();
        final BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        final BlockState water = Blocks.WATER.defaultBlockState();
        final BlockState fence = Blocks.SPRUCE_FENCE.defaultBlockState();
        final BlockState slab = Blocks.SPRUCE_SLAB.defaultBlockState();
        final BlockState stump = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();

        // The beach, the gravel the tide left, and the inlet.
        fill(m, -3, 3, 0, 0, -4, 4, sand);
        clear(m, -3, 0, 4, -2, 0, 4, 2, 0, 4, 3, 0, 4);
        fill(m, -4, -4, 0, 0, -3, 0, sand);
        fill(m, 4, 4, 0, 0, -3, 0, sand);
        put(m, sand, -4, 0, 3, 4, 0, 3);
        fill(m, -3, 3, 0, 0, 0, 0, gravel);
        fill(m, -3, -3, 0, 0, 1, 3, gravel);
        fill(m, 2, 2, 0, 0, 1, 3, gravel);
        put(m, gravel, 3, 0, -3, 3, 0, 3);
        fill(m, -2, 2, 0, 0, -3, -1, water);
        put(m, water, -3, 0, -2);
        put(m, Blocks.SEAGRASS.defaultBlockState(), -2, 0, -2, 3, 0, -1);
        put(m, Blocks.LILY_PAD.defaultBlockState(), -1, 1, -2);

        // The jetty: a deck, two posts that stand in the water, a lamp on the outer one.
        fill(m, 1, 2, 1, 1, -3, 0, slab);
        clear(m, 2, 1, -1);
        put(m, Blocks.SPRUCE_LOG.defaultBlockState(), 0, 0, -3, 3, 0, -2);
        put(m, stump, 0, 1, -3, 3, 1, -2);
        put(m, fence, 0, 2, -3);
        put(m, Blocks.LANTERN.defaultBlockState(), 0, 3, -3);

        // The rowing boat: a flat bottom, sides and stern that flare out, the stem, a thwart and the gunwale by the bow.
        fill(m, -3, 0, 1, 1, 3, 3, slab);
        put(m, topSlab(Blocks.SPRUCE_SLAB), -1, 1, 3);
        fill(m, -3, 0, 1, 1, 2, 2, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP));
        fill(m, -3, 0, 1, 1, 4, 4, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP));
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), 1, 1, 3);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), -4, 1, 3);
        put(m, stump, -4, 2, 3);
        put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), -3, 2, 2, -3, 2, 4);

        // The drying rack with a net and the catch.
        fill(m, -4, -4, 1, 3, -2, -2, fence);
        fill(m, -4, -4, 1, 3, 1, 1, fence);
        fill(m, -4, -4, 3, 3, -1, 0, fence);
        put(m, Blocks.COBWEB.defaultBlockState(), -4, 1, -1, -4, 2, -1);
        put(m, shutter(Blocks.BIRCH_TRAPDOOR, Direction.EAST), -4, 2, 0);

        // The dead fire with its seats, the stores, and what grows here.
        put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false), 3, 1, 3);
        put(m, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X), 3, 1, 2);
        put(m, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z), 4, 1, 3);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), 2, 1, 4);
        put(m, standingBarrel(), 4, 1, -2, 4, 1, 1);
        put(m, Blocks.DRIED_KELP_BLOCK.defaultBlockState(), 4, 1, -1);
        m.put(new BlockPos(4, 1, 0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(4, 1, 0), StructureParts.lootChest("minecraft:chests/village/village_fisher"));
        put(m, Blocks.DEAD_BUSH.defaultBlockState(), -2, 1, -4, -3, 1, 1);

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:gravel");
        return shifted(new Built(m, bes), 4, 4);
    }

    /**
     * The <b>Ruined Farmstead</b> (B3) — a homestead's plot gone back to the wild, <em>not a box</em>: a rail fence between log
     * posts, with gaps where rails have fallen and a gate left open; a field of wheat of all ages with dead patches, along a
     * ditch that still holds water, and a row of pumpkins; a scarecrow with a stuffed body; and a lean-to with a hole in its
     * roof over the stores chest and a barrel, with a trough, a compost bin and hay beside it. All vanilla. Fits Meadow; the
     * theme's {@code mobs} pack (a lone surviving cow) grazes it. Laid out round its anchor at (0, 0).
     */
    private static Built ruinedFarmstead() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        final BlockState field = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);

        // The fence all the way round, rails fallen out of it (one still lies there), and the gate.
        fill(m, -4, 4, 1, 1, -3, -3, fence);
        fill(m, -4, 4, 1, 1, 3, 3, fence);
        fill(m, -4, -4, 1, 1, -3, 3, fence);
        fill(m, 4, 4, 1, 1, -3, 3, fence);
        clear(m, 1, 1, -3, 4, 1, 0, 2, 1, 3);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 4, 1, -1);
        put(m, log, -4, 1, -3, -4, 2, -3, 4, 1, -3, -4, 1, 3, 4, 1, 3);
        put(m, Blocks.OAK_SLAB.defaultBlockState(), 4, 2, -3);
        put(m, Blocks.OAK_FENCE_GATE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .setValue(BlockStateProperties.OPEN, true), -2, 1, -3);
        put(m, Blocks.DIRT_PATH.defaultBlockState(), -2, 0, -4, -2, 0, -3, -2, 0, -2, -2, 0, -1, -3, 0, -1, -3, 0, 0, -2, 0, 0);

        // The field: three rows of wheat, the ditch, the pumpkins.
        final int[] ages = {7, 4, 6, 2, 7, 5};
        for (final int x : new int[]{-1, 0, 1, 3}) {
            for (int z = -2; z <= 2; z++) {
                final boolean dead = Math.floorMod(x * 3 + z, 5) == 1;
                m.put(new BlockPos(x, 0, z), dead ? dirt : field);
                if (!dead && x < 3 && Math.floorMod(x * 2 + z * 3, 4) != 0) {
                    m.put(new BlockPos(x, 1, z), Blocks.WHEAT.defaultBlockState()
                            .setValue(BlockStateProperties.AGE_7, ages[Math.floorMod(x * 5 + z * 2 + 20, 6)]));
                }
            }
        }
        fill(m, 2, 2, 0, 0, -1, 1, Blocks.WATER.defaultBlockState());
        put(m, dirt, 2, 0, -2, 2, 0, 2, 3, 0, 0, 3, 0, 2, 1, 0, -2, -3, 0, -2);
        put(m, field, 3, 0, -2, 3, 0, -1, 3, 0, 1);
        put(m, Blocks.PUMPKIN_STEM.defaultBlockState().setValue(BlockStateProperties.AGE_7, 7), 3, 1, -2, 3, 1, -1, 3, 1, 1);
        put(m, Blocks.PUMPKIN.defaultBlockState(), 3, 1, 0, 3, 1, 2);

        // The scarecrow: one leg, a stuffed body, two arms, a head that looks at the gate side.
        put(m, fence, 1, 1, -2, 0, 2, -2, 2, 2, -2);
        put(m, Blocks.HAY_BLOCK.defaultBlockState(), 1, 2, -2, 0, 1, 3);
        put(m, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 1, 3, -2);

        // The lean-to: tall posts at the back, short ones in front, a roof that drops half a block a step.
        for (final int x : new int[]{-4, -2}) {
            fill(m, x, x, 1, 3, 3, 3, log);
            fill(m, x, x, 1, 2, 1, 1, fence);
        }
        put(m, Blocks.SPRUCE_PLANKS.defaultBlockState(), -3, 1, 3, -3, 3, 3);
        put(m, Blocks.OAK_PLANKS.defaultBlockState(), -3, 2, 3, -4, 1, 2);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.WEST), -4, 2, 2);
        fill(m, -5, -2, 4, 4, 3, 3, Blocks.SPRUCE_SLAB.defaultBlockState());
        fill(m, -5, -2, 3, 3, 2, 2, topSlab(Blocks.SPRUCE_SLAB));
        put(m, Blocks.SPRUCE_SLAB.defaultBlockState(), -5, 3, 1, -4, 3, 1, -2, 3, 1); // a hole in the middle
        put(m, topSlab(Blocks.SPRUCE_SLAB), -4, 2, 0, -2, 2, 0);
        fill(m, -4, -2, 0, 0, 1, 2, dirt);
        m.put(new BlockPos(-3, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(new BlockPos(-3, 1, 2), StructureParts.lootChest("minecraft:chests/village/village_plains_house"));
        put(m, standingBarrel(), -2, 1, 2);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), -1, 1, 3);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.Z), -1, 2, 3);
        put(m, waterCauldron(3), -4, 1, 0);
        put(m, Blocks.COMPOSTER.defaultBlockState().setValue(BlockStateProperties.LEVEL_COMPOSTER, 4), -3, 1, -2);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), 3, 1, -4);

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:farmland");
        return shifted(new Built(m, bes), 5, 4);
    }

    /**
     * The <b>Hunter's Blind</b> (B4) — an abandoned hunting stand, <em>not a box</em>: a little hide with a steep roof, up on
     * four thin legs. A ladder on the climbing pole leads to its open side; the other sides are a breastwork of leaves, a
     * fletching table and the fletcher's chest, with a slit to look out over, and branches lie over the roof. Below it the
     * camp has gone cold: a dead campfire with a log to sit on, a barrel, and a rack with a hide on it. All vanilla. Fits
     * Forest; the theme's {@code mobs} pack (a skeleton) keeps the camp. Laid out round its anchor at (0, 0).
     */
    private static Built huntersBlind() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);

        // Thin legs, the climbing pole with its ladder, the deck, and posts that carry the roof.
        for (final int x : new int[]{-1, 1}) {
            for (final int z : new int[]{-1, 1}) {
                fill(m, x, x, 1, 3, z, z, fence);
                fill(m, x, x, 5, 6, z, z, fence);
            }
        }
        fill(m, -1, -1, 1, 3, 0, 0, Blocks.OAK_LOG.defaultBlockState());
        fill(m, -1, 1, 4, 4, -1, 1, plank);
        fill(m, -2, -2, 1, 4, 0, 0, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        fill(m, 0, 1, 4, 4, -2, -2, topSlab(Blocks.SPRUCE_SLAB));

        // The roof, its ridge along X; one end of the ridge has dropped off.
        for (int x = -2; x <= 2; x++) {
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM), x, 6, -2, x, 7, -1);
            put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), x, 6, 2, x, 7, 1);
        }
        fill(m, -2, 1, 8, 8, 0, 0, Blocks.SPRUCE_SLAB.defaultBlockState());
        put(m, plank, 1, 7, 0);

        // Leaves: the breastwork, some that hang over the edge, and branches thrown over the roof.
        put(m, leaves, 0, 5, -1, -1, 5, -2, 0, 5, -2, 1, 5, -2, 2, 5, -1, 2, 4, -1, 2, 5, 1, -2, 5, 1, -1, 4, 2);
        put(m, leaves, 2, 7, -1, 1, 8, -1, 2, 6, -2, 2, 7, -2, -1, 8, 1, -2, 7, 1, -2, 7, 2, -1, 7, 2, -2, 6, 2, 2, 6, 2);
        put(m, Blocks.FLETCHING_TABLE.defaultBlockState(), 1, 5, 0);
        m.put(new BlockPos(0, 5, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(new BlockPos(0, 5, 1), StructureParts.lootChest("minecraft:chests/village/village_fletcher"));

        // The camp below.
        put(m, Blocks.COARSE_DIRT.defaultBlockState(), 2, 0, -2, 1, 0, -2, 2, 0, -1, 1, 0, -3, 0, 0, -1, -3, 0, 0, -2, 0, 0);
        put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false), 2, 1, -2);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 3, 1, -1);
        put(m, standingBarrel(), 1, 1, 0);
        put(m, fence, -1, 1, 3, -1, 2, 3, 1, 1, 3, 1, 2, 3, -1, 3, 3, 0, 3, 3, 1, 3, 3);
        put(m, shutter(Blocks.SPRUCE_TRAPDOOR, Direction.NORTH), 0, 2, 3); // the hide on the rack
        put(m, leaves, 1, 1, 2, 2, 1, 1, -1, 1, -2);
        put(m, Blocks.FERN.defaultBlockState(), -2, 1, -1, -2, 1, 2);
        put(m, Blocks.SHORT_GRASS.defaultBlockState(), 3, 1, 1, 0, 1, -3);

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:grass_block");
        return shifted(new Built(m, bes), 3, 3);
    }

    /**
     * The <b>Collapsed Mine Head</b> (B11) — a played-out mine's entrance, <em>not a box</em>: a rocky mound with bare earth and
     * dead bushes on top, and a real tunnel into it. A braced log frame with a lantern makes the mouth; four blocks in, behind a
     * second frame, the roof has come down in front of dark deepslate. A track runs out to a stop block with a derelict
     * chest-minecart on it, between spoil heaps (cobble, gravel, a lump of coal ore), a barrel and a lamp post. All vanilla.
     * Fits the stone themes (Rocky); the theme's {@code mobs} pack (a cave spider) nests in the tunnel. Laid out round its
     * anchor at (0, 0), the middle of the tunnel floor.
     */
    private static Built mineHead() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final Map<BlockPos, CompoundTag> entities = new HashMap<>();
        final BlockState logX = along(Blocks.OAK_LOG, Direction.Axis.X);
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState gravel = Blocks.GRAVEL.defaultBlockState();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        final BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();

        // The mound, half an egg of rock, with earth and scree on top.
        for (int x = -4; x <= 4; x++) {
            for (int z = -2; z <= 4; z++) {
                int top = 0;
                for (int y = 1; y <= 6; y++) {
                    if (Math.pow(x / 4.4, 2) + Math.pow((z - 1) / 3.9, 2) + Math.pow(y / 5.9, 2) <= 1) {
                        m.put(new BlockPos(x, y, z), rock(x, y, z));
                        top = y;
                    }
                }
                final double patch = Math.sin(x * 0.8 + 2) + Math.sin(z * 0.9 + x * 0.4);
                if (patch > 0.55 && top > 2) {
                    m.put(new BlockPos(x, top, z), dirt);
                    if (Math.floorMod(x * 3 + z * 5, 7) == 0) {
                        m.put(new BlockPos(x, top + 1, z), Blocks.DEAD_BUSH.defaultBlockState());
                    } else if (Math.floorMod(x + z, 3) == 0) {
                        m.put(new BlockPos(x, top + 1, z), Blocks.MOSS_CARPET.defaultBlockState());
                    }
                } else if (patch < -1.1 && top > 1 && Math.abs(x) > 2) {
                    m.put(new BlockPos(x, top, z), gravel);
                }
            }
        }
        // The tunnel: three wide, three high, down to dark deepslate.
        for (int z = -3; z <= 2; z++) {
            for (int x = -1; x <= 1; x++) {
                m.put(new BlockPos(x, 0, z), mix(x + 3, 0, z + 5, gravel, cobble, dirt, gravel));
                m.put(new BlockPos(x, 4, z), rock(x, 4, z));
            }
            fill(m, -1, 1, 1, 3, z, z, Blocks.AIR.defaultBlockState());
            for (int y = 1; y <= 3 && z > -3; y++) {
                m.put(new BlockPos(-2, y, z), rock(-2, y, z));
                m.put(new BlockPos(2, y, z), rock(2, y, z));
            }
        }
        fill(m, -1, 1, 1, 3, 3, 3, Blocks.DEEPSLATE.defaultBlockState());

        // The timbered mouth: two posts under a lintel with braces on both sides, and what is left of a little roof.
        fill(m, -2, -2, 1, 3, -3, -3, Blocks.OAK_LOG.defaultBlockState());
        fill(m, 2, 2, 1, 3, -3, -3, Blocks.OAK_LOG.defaultBlockState());
        fill(m, -3, 3, 4, 4, -3, -3, logX);
        put(m, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.TOP), -1, 3, -3, 3, 3, -3);
        put(m, stair(Blocks.OAK_STAIRS, Direction.EAST, Half.TOP), 1, 3, -3, -3, 3, -3);
        put(m, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, 3, -3);
        put(m, Blocks.SPRUCE_SLAB.defaultBlockState(), -2, 5, -3, -1, 5, -3, 1, 5, -3);

        // The second frame, where the roof gave way.
        put(m, fence, -1, 1, 2, -1, 2, 2, 1, 1, 2, 1, 2, 2);
        fill(m, -1, 1, 3, 3, 2, 2, plank);
        put(m, cobble, 0, 1, 2);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 0, 2, 2);
        put(m, Blocks.COBWEB.defaultBlockState(), -1, 3, 1, 1, 3, -1);

        // The track out to the stop block, with the chest-minecart on it.
        for (int z = -4; z <= 1; z++) {
            m.put(new BlockPos(0, 0, z), mix(2, 0, z + 9, gravel, cobble, dirt));
            m.put(new BlockPos(0, 1, z), Blocks.RAIL.defaultBlockState());
        }
        put(m, dirt, 0, 0, -5, -1, 0, -4);
        put(m, logX, 0, 1, -5);
        entities.put(new BlockPos(0, 1, -4), StructureParts.chestMinecart("minecraft:chests/abandoned_mineshaft"));

        // Spoil heaps on both sides, a barrel and a lamp post.
        put(m, cobble, -3, 1, -3, -3, 0, -4, -2, 0, -4, -4, 0, -3);
        put(m, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 3, 1, -3);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), -3, 2, -3, -1, 1, -4);
        put(m, gravel, -4, 1, -3, -2, 1, -4, 4, 1, -2, 1, 0, -4);
        put(m, Blocks.COAL_ORE.defaultBlockState(), -3, 1, -4);
        put(m, standingBarrel(), 3, 1, -4);
        put(m, fence, 2, 1, -4);
        put(m, Blocks.LANTERN.defaultBlockState(), 2, 2, -4);

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:cobblestone");
        return shifted(new Built(m, bes, entities), 4, 5);
    }

    /** Stone with patches of cobble and andesite that run together, mossy near the ground: the rock of the mine's mound. */
    private static BlockState rock(int x, int y, int z) {
        final double vein = Math.sin(x * 0.95 + z * 0.55 + y * 0.4) + Math.sin(z * 1.15 - y * 0.75 + x * 0.35 + 1);
        if (vein > 0.75) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        if (vein < -0.95) {
            return Blocks.ANDESITE.defaultBlockState();
        }
        return (vein > 0.45 && y < 3 ? Blocks.MOSSY_COBBLESTONE : Blocks.STONE).defaultBlockState();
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
