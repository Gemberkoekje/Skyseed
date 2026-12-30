package dev.gemberkoekje.skyseed.worldgen.structure;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

/** Shared building blocks for the code-authored structure-island templates: the jigsaw anchor, loot chests, roofs. */
public final class StructureParts {
    private StructureParts() {}

    /**
     * The stair for rim cell {@code (x, z)} of a square {@code [lo, hi]} hip-roof course. A stair's {@code FACING} is its
     * HIGH side, so it points <b>inward</b>, uphill to the ridge — facing the rim instead turns the course into a raised
     * lip. The corner cells carry their outer-corner shape explicitly: jigsaw placement keeps a template's block shapes
     * as authored, so nothing works them out in the world.
     */
    static BlockState hipRoofStair(Block stairs, int x, int z, int lo, int hi) {
        return hipRoofStair(stairs, x, z, lo, hi, lo, hi);
    }

    /** As {@link #hipRoofStair(Block, int, int, int, int)}, for a course round an oblong {@code [x0..x1]×[z0..z1]}. */
    static BlockState hipRoofStair(Block stairs, int x, int z, int x0, int x1, int z0, int z1) {
        final boolean west = x == x0;
        final boolean east = x == x1;
        final Direction facing = z == z0 ? Direction.SOUTH : z == z1 ? Direction.NORTH : west ? Direction.EAST : Direction.WEST;
        final BlockState stair = stairs.defaultBlockState().setValue(StairBlock.FACING, facing);
        if ((z != z0 && z != z1) || !(west || east)) {
            return stair;
        }
        return stair.setValue(StairBlock.SHAPE, (z == z0) == west ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT);
    }

    /** One square {@code [lo, hi]} hip-roof course at {@code y} (see {@link #hipRoofStair}). {@link Half#TOP} turns it
     *  upside down, which makes a cornice: the full side against the wall, the lip hanging out over the drop. */
    static void hipRoofCourse(Map<BlockPos, BlockState> m, Block stairs, int lo, int hi, int y, Half half) {
        hipRoofCourse(m, stairs, lo, hi, lo, hi, y, half);
    }

    /** One hip-roof course round an oblong {@code [x0..x1]×[z0..z1]} (see {@link #hipRoofStair}). */
    static void hipRoofCourse(Map<BlockPos, BlockState> m, Block stairs, int x0, int x1, int z0, int z1, int y, Half half) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (x == x0 || x == x1 || z == z0 || z == z1) {
                    m.put(new BlockPos(x, y, z), hipRoofStair(stairs, x, z, x0, x1, z0, z1).setValue(StairBlock.HALF, half));
                }
            }
        }
    }

    /** A stair whose high side is toward {@code high}. */
    static BlockState stair(Block stairs, Direction high, Half half) {
        return stairs.defaultBlockState().setValue(StairBlock.FACING, high).setValue(StairBlock.HALF, half);
    }

    /**
     * Turn the edge of a round or eight-sided platform into steps that climb inward from every side, corner shapes
     * included. {@code inside} says which cells the platform has, {@code r} how far it reaches from (0, 0).
     *
     * @param inner whether the cell behind a cut corner becomes a stair too, so that several platforms on top of each
     *              other make one unbroken flight; otherwise it stays whole
     */
    static void steps(Map<BlockPos, BlockState> m, Block stairs, int y, int r, BiPredicate<Integer, Integer> inside, boolean inner) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (inside.test(x, z)) {
                    final BlockState step = step(stairs, x, z, inside, inner);
                    if (step != null) {
                        m.put(new BlockPos(x, y, z), step);
                    }
                }
            }
        }
    }

    /** The stair for one cell of {@link #steps}, or {@code null} where the platform is whole. */
    private static BlockState step(Block stairs, int x, int z, BiPredicate<Integer, Integer> inside, boolean inner) {
        final boolean north = !inside.test(x, z - 1);
        final boolean south = !inside.test(x, z + 1);
        final boolean west = !inside.test(x - 1, z);
        final boolean east = !inside.test(x + 1, z);
        if (north || south || west || east) {
            final BlockState stair = stair(stairs, north ? Direction.SOUTH : south ? Direction.NORTH : west ? Direction.EAST : Direction.WEST, Half.BOTTOM);
            return !(north || south) || !(west || east) ? stair
                    : stair.setValue(StairBlock.SHAPE, north == west ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT);
        }
        for (final int dx : new int[]{-1, 1}) {
            for (final int dz : new int[]{-1, 1}) {
                if (inner && !inside.test(x + dx, z + dz)) {
                    return stair(stairs, dx > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM)
                            .setValue(StairBlock.SHAPE, dx == dz ? StairsShape.INNER_RIGHT : StairsShape.INNER_LEFT);
                }
            }
        }
        return null;
    }

    /** A log or hay bale lying along {@code axis}. */
    static BlockState along(Block pillar, Direction.Axis axis) {
        return pillar.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    /** A vine clinging to the block on its {@code wall} side. */
    static BlockState vine(Direction wall) {
        return Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(wall), true);
    }

    /** One of {@code options}, scattered by position: the same cell always gets the same block. */
    static BlockState mix(int x, int y, int z, BlockState... options) {
        return options[Math.floorMod(x * 7 + y * 5 + z * 3 + x * z, options.length)];
    }

    /** A number below {@code n} for a cell, without the stripes {@link #mix} makes on a large wall: always the same one. */
    static int scatter(int x, int y, int z, int n) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        return Math.floorMod(h ^ (h >>> 16), n);
    }

    /** Fill the box {@code [x0..x1]×[y0..y1]×[z0..z1]} with one state. */
    static void fill(Map<BlockPos, BlockState> m, int x0, int x1, int y0, int y1, int z0, int z1, BlockState state) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    m.put(new BlockPos(x, y, z), state);
                }
            }
        }
    }

    /** Put {@code state} at every x, y, z triple in {@code cells}. */
    static void put(Map<BlockPos, BlockState> m, BlockState state, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            m.put(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), state);
        }
    }

    /** The cells of an eight-sided floor round (0, 0): {@code r} is how far it reaches, {@code sum} cuts the corners off. */
    static BiPredicate<Integer, Integer> octagon(int r, int sum) {
        return (x, z) -> Math.abs(x) <= r && Math.abs(z) <= r && Math.abs(x) + Math.abs(z) <= sum;
    }

    /** Whether (x, z) is in {@code cells} but has a neighbour that isn't. */
    static boolean rim(BiPredicate<Integer, Integer> cells, int x, int z) {
        return cells.test(x, z) && !(cells.test(x - 1, z) && cells.test(x + 1, z) && cells.test(x, z - 1) && cells.test(x, z + 1));
    }

    /** The way out of an eight-sided floor from a cell on its rim. */
    static Direction outward(int x, int z) {
        return Math.abs(x) >= Math.abs(z) ? x > 0 ? Direction.EAST : Direction.WEST : z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** Take away what stands at every x, y, z triple in {@code cells}. */
    static void clear(Map<BlockPos, BlockState> m, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            m.remove(new BlockPos(cells[i], cells[i + 1], cells[i + 2]));
        }
    }

    /** The slab in the upper half of its cell. */
    static BlockState topSlab(Block slab) {
        return slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
    }

    /** An open trapdoor against the wall it faces away from. */
    static BlockState shutter(Block trapdoor, Direction facing) {
        return trapdoor.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.OPEN, true);
    }

    /** A barrel with its lid up. */
    static BlockState standingBarrel() {
        return Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP);
    }

    /** A cauldron with {@code level} of 3 parts water: a rain barrel, a trough. */
    static BlockState waterCauldron(int level) {
        return Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, level);
    }

    /** {@code count} lit candles of the given block. */
    static BlockState candles(Block candle, int count) {
        return candle.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, count);
    }

    /** A head standing on the block below it and looking {@code to}. Unlike a sign, a head at rotation 0 looks north. */
    static BlockState skull(Block head, Direction to) {
        return head.defaultBlockState().setValue(BlockStateProperties.ROTATION_16, switch (to) {
            case EAST -> 4;
            case SOUTH -> 8;
            case WEST -> 12;
            default -> 0;
        });
    }

    /** Old masonry: cobblestone, here and there mossy or patched with stone brick; the same cell always gets the same block. */
    static BlockState oldCobble(int x, int y, int z) {
        return switch (scatter(x, y, z, 6)) {
            case 1 -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case 3 -> Blocks.STONE_BRICKS.defaultBlockState();
            default -> Blocks.COBBLESTONE.defaultBlockState();
        };
    }

    /** A wooden door, both halves, hinge on the left. Closed, it fills the side of its cell opposite {@code facing}. */
    static void door(Map<BlockPos, BlockState> m, Block door, BlockPos foot, Direction facing, boolean open) {
        final BlockState leaf = door.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.OPEN, open);
        m.put(foot, leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        m.put(foot.above(), leaf.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
    }

    /**
     * The canvas of an A-frame tent, five wide and three long: open at {@code door}, closed at the far end. It runs
     * {@code canvas}, {@code stripe}, {@code canvas} from front to back.
     *
     * @param door   the ground cell in the middle of the open end
     * @param inward the way you walk in
     */
    static void tent(Map<BlockPos, BlockState> m, BlockPos door, Direction inward, Block canvas, Block stripe) {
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
    }

    /** The illagers' own banner on the wall behind it, hanging {@code facing} away from that wall. */
    static void illagerBanner(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes, BlockPos p, Direction facing) {
        m.put(p, Blocks.WHITE_WALL_BANNER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
        bes.put(p, illagerBanner());
    }

    /**
     * What makes a white banner the illagers' own: the eight patterns and the name, as vanilla's watchtower stores them.
     */
    static CompoundTag illagerBanner() {
        final ListTag patterns = new ListTag();
        for (final String[] layer : new String[][]{{"rhombus", "cyan"}, {"stripe_bottom", "light_gray"}, {"stripe_center", "gray"},
                {"border", "light_gray"}, {"stripe_middle", "black"}, {"half_horizontal", "light_gray"}, {"circle", "light_gray"},
                {"border", "black"}}) {
            final CompoundTag pattern = new CompoundTag();
            pattern.putString("pattern", "minecraft:" + layer[0]);
            pattern.putString("color", layer[1]);
            patterns.add(pattern);
        }
        final CompoundTag components = new CompoundTag();
        components.put("minecraft:hide_additional_tooltip", new CompoundTag());
        components.putString("minecraft:item_name", "{\"color\":\"gold\",\"translate\":\"block.minecraft.ominous_banner\"}");
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:banner");
        be.put("patterns", patterns);
        be.put("components", components);
        return be;
    }

    /** A lantern on the underside of the block above it. */
    static BlockState hangingLantern() {
        return Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true);
    }

    /** The chain block, renamed {@code IRON_CHAIN} on the 26.1.2 node. */
    static BlockState chain() {
        //? if >=26.1.2 {
        /*return Blocks.IRON_CHAIN.defaultBlockState();*/
        //?} else {
        return Blocks.CHAIN.defaultBlockState();
        //?}
    }

    /** Snow {@code layers} of 8 deep at every x, y, z triple in {@code cells}. */
    static void drift(Map<BlockPos, BlockState> m, int layers, int... cells) {
        put(m, Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, layers), cells);
    }

    /**
     * The finished piece moved by {@code (dx, dz)}. Structure NBT can't hold negative positions, so a building whose
     * eaves, porch or buttresses reach past its walls is laid out around its walls (0-based, overhangs negative) and
     * moved clear of zero at the very end.
     */
    static Built shifted(Built b, int dx, int dz) {
        return shifted(b, dx, 0, dz);
    }

    /** As {@link #shifted(Built, int, int)}, for a piece that also reaches below its own zero, such as a dig. */
    static Built shifted(Built b, int dx, int dy, int dz) {
        return new Built(shift(b.blocks(), dx, dy, dz), shift(b.blockEntities(), dx, dy, dz), shift(b.entities(), dx, dy, dz),
                shift(b.modNames(), dx, dy, dz), b.wires().stream().map(wire -> wire.shifted(dx, dy, dz)).toList());
    }

    private static <T> Map<BlockPos, T> shift(Map<BlockPos, T> cells, int dx, int dy, int dz) {
        final Map<BlockPos, T> moved = new HashMap<>();
        cells.forEach((p, v) -> moved.put(p.offset(dx, dy, dz), v));
        return moved;
    }

    /**
     * Add a pitched gable roof of stairs over a building footprint {@code [x0..x1]×[z0..z1]}: the ridge runs
     * along Z at the centre X column (a solid plank beam), the roof slopes down in X with stairs facing uphill
     * toward the ridge (so the eave edges taper thin), and the two gable ends (z0 / z1) are filled to the
     * roofline. The ridge line is capped with a {@code slab} (a slimmer peak than a full block). {@code eaveY}
     * is the lowest roof course (sit it on the wall top). Pass {@code ov = 1} for a one-block overhang on every
     * side (the building must be inset so {@code x0-1} and {@code z0-1} stay ≥ 0 — structure NBT can't hold
     * negative positions) leaving an open stepped eave, or {@code ov = 0} for flush eaves.
     */
    public static void gableRoof(Map<BlockPos, BlockState> m, int x0, int x1, int z0, int z1, int eaveY,
                                 BlockState planks, Block stairs, Block slab, int ov) {
        final int mid = (x0 + x1) / 2;
        final int ridgeY = eaveY + (mid - x0) + ov;
        for (int x = x0 - ov; x <= x1 + ov; x++) {
            final int ry = ridgeY - Math.abs(x - mid);
            final BlockState roof = x == mid ? slab.defaultBlockState()
                    : stairs.defaultBlockState().setValue(StairBlock.FACING, x < mid ? Direction.EAST : Direction.WEST);
            for (int z = z0 - ov; z <= z1 + ov; z++) {
                m.put(new BlockPos(x, ry, z), roof);
            }
        }
        // Gable triangles: fill the front/back walls (z0, z1) up to the roofline with planks.
        for (int x = x0; x <= x1; x++) {
            final int top = ridgeY - Math.abs(x - mid);
            for (int y = eaveY + 1; y < top; y++) {
                m.put(new BlockPos(x, y, z0), planks);
                m.put(new BlockPos(x, y, z1), planks);
            }
        }
        // Smooth the gable rake: tuck an upside-down stair (facing downhill) under each overhanging rake stair
        // — out on the overhang plane (z0-ov / z1+ov), not in the wall — so the diagonal edge reads as solid.
        // Covers every sloped column including the lowest one at the eave.
        if (ov > 0) {
            for (int x = x0; x <= x1; x++) { // skip the eave-corner overhang columns (x0-ov / x1+ov)
                if (x == mid) {
                    continue;
                }
                final int ry = ridgeY - Math.abs(x - mid);
                final BlockState rake = stairs.defaultBlockState()
                        .setValue(StairBlock.FACING, x < mid ? Direction.WEST : Direction.EAST)
                        .setValue(StairBlock.HALF, Half.TOP);
                m.put(new BlockPos(x, ry - 1, z0 - ov), rake);
                m.put(new BlockPos(x, ry - 1, z1 + ov), rake);
            }
            // A full block under the ridge slab at the gable-overhang peak — a touch nicer than slab-over-air.
            m.put(new BlockPos(mid, ridgeY - 1, z0 - ov), planks);
            m.put(new BlockPos(mid, ridgeY - 1, z1 + ov), planks);
        }
    }

    /**
     * Place the "bottom" anchor jigsaw at {@code p} (the piece centres on the island here, then becomes
     * {@code finalState} after assembly). Call this LAST so a floor loop doesn't overwrite the jigsaw block.
     */
    public static void anchor(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> bes, BlockPos p, String finalState) {
        blocks.put(p, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.DOWN_SOUTH));
        bes.put(p, jig("minecraft:bottom", "minecraft:empty", "minecraft:empty", finalState));
    }

    /** A chest block-entity bound to a vanilla loot table id (filled on first open). */
    public static CompoundTag lootChest(String lootTable) {
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:chest");
        be.putString("LootTable", lootTable);
        return be;
    }

    /**
     * A brushable (suspicious sand/gravel) block-entity bound to an archaeology loot table — the player
     * brushes it for a single drop. Pair with a {@code minecraft:suspicious_sand}/{@code _gravel} block.
     */
    public static CompoundTag suspicious(String lootTable) {
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:brushable_block");
        be.putString("LootTable", lootTable);
        return be;
    }

    /** Write {@code b} to {@code file} as a structure {@code .nbt}, unless the file already exists (dev-time gen). */
    public static void writeIfAbsent(Path file, Built b) throws IOException {
        if (!Files.exists(file)) {
            StructureWriter.write(b, file);
            Skyseed.LOGGER.info("[skyseed] generated structure template {}", file.getFileName());
        }
    }

    /** A jigsaw connector block-entity; the piece becomes {@code finalState} once the jigsaw assembles. */
    public static CompoundTag jig(String name, String target, String pool, String finalState) {
        final CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:jigsaw");
        t.putString("name", name);
        t.putString("target", target);
        t.putString("pool", pool);
        t.putString("final_state", finalState);
        t.putString("joint", "rollable");
        return t;
    }

    /**
     * Resolve fence connection states from the assembled block map. Structure (jigsaw) placement copies each
     * stored blockstate verbatim with no neighbour update, so a fence written with its default state renders as
     * an unconnected post; this links every fence in {@code m} to its adjacent fences and full-block neighbours
     * (logs, planks) before the template is written, so railings and cage walls join up in-world. Call it after
     * the whole map is built, before the anchor.
     */
    public static void linkFences(Map<BlockPos, BlockState> m) {
        final Map<BlockPos, BlockState> linked = new HashMap<>();
        for (final Map.Entry<BlockPos, BlockState> e : m.entrySet()) {
            if (!(e.getValue().getBlock() instanceof FenceBlock)) {
                continue;
            }
            final BlockPos p = e.getKey();
            linked.put(p, e.getValue()
                    .setValue(BlockStateProperties.NORTH, fenceLinks(m.get(p.north())))
                    .setValue(BlockStateProperties.SOUTH, fenceLinks(m.get(p.south())))
                    .setValue(BlockStateProperties.EAST, fenceLinks(m.get(p.east())))
                    .setValue(BlockStateProperties.WEST, fenceLinks(m.get(p.west()))));
        }
        m.putAll(linked);
    }

    /** A fence connects to a neighbour that is itself a fence or presents a full square face (a log, plank, …). */
    private static boolean fenceLinks(BlockState neighbor) {
        return neighbor != null && (neighbor.getBlock() instanceof FenceBlock
                || Block.isShapeFullBlock(neighbor.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)));
    }

    /** A vanilla mob-spawner block-entity that spawns {@code mobId}. */
    public static CompoundTag mobSpawner(String mobId) {
        final CompoundTag entity = new CompoundTag();
        entity.putString("id", mobId);
        final CompoundTag spawnData = new CompoundTag();
        spawnData.put("entity", entity.copy());
        final CompoundTag potData = new CompoundTag();
        potData.put("entity", entity.copy());
        final CompoundTag potential = new CompoundTag();
        potential.putInt("weight", 1);
        potential.put("data", potData);
        final ListTag potentials = new ListTag();
        potentials.add(potential);
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:mob_spawner");
        be.put("SpawnData", spawnData);
        be.put("SpawnPotentials", potentials);
        return be;
    }

    /** A chest-minecart <em>entity</em> NBT (for {@link Built#entities()}) bound to a loot table — fills on first open,
     *  like a vanilla mineshaft's. Pair with a rail under it so it sits. */
    public static CompoundTag chestMinecart(String lootTable) {
        final CompoundTag e = new CompoundTag();
        e.putString("id", "minecraft:chest_minecart");
        e.putString("LootTable", lootTable);
        return e;
    }
}
