package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A large building of blocks from the game and from other mods, while it is being laid out round its anchor at (0, 0, 0).
 * A block of another mod is written by its name, with its properties behind it: {@code create:shaft[axis=x]}. Without that
 * mod it turns into air, so nothing may lean on it.
 */
final class MixedBuild {
    private static final int SIGN_LINES = 4;

    final Map<BlockPos, BlockState> blocks = new HashMap<>();
    final Map<BlockPos, String> mods = new HashMap<>();
    final Map<BlockPos, CompoundTag> data = new HashMap<>();
    final Map<BlockPos, CompoundTag> entities = new HashMap<>();
    final List<Built.Wire> wires = new ArrayList<>();

    /** Put {@code state} at every x, y, z triple in {@code cells}. */
    void put(BlockState state, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            set(cells[i], cells[i + 1], cells[i + 2], state);
        }
    }

    void put(Block block, int... cells) {
        put(block.defaultBlockState(), cells);
    }

    /** Put a block of another mod at every x, y, z triple in {@code cells}. */
    void mod(String id, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            set(cells[i], cells[i + 1], cells[i + 2], Blocks.STONE.defaultBlockState());
            mods.put(new BlockPos(cells[i], cells[i + 1], cells[i + 2]), id);
        }
    }

    void set(int x, int y, int z, BlockState state) {
        final BlockPos p = new BlockPos(x, y, z);
        blocks.put(p, state);
        mods.remove(p);
        data.remove(p);
    }

    /** Fill a box with one state. */
    void fill(int x0, int x1, int y0, int y1, int z0, int z1, BlockState state) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    set(x, y, z, state);
                }
            }
        }
    }

    void fill(int x0, int x1, int y0, int y1, int z0, int z1, Block block) {
        fill(x0, x1, y0, y1, z0, z1, block.defaultBlockState());
    }

    /** Fill a box with a block of another mod. */
    void fillMod(int x0, int x1, int y0, int y1, int z0, int z1, String id) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    mod(id, x, y, z);
                }
            }
        }
    }

    /** Take away what stands at every x, y, z triple in {@code cells}. */
    void clear(int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            final BlockPos p = new BlockPos(cells[i], cells[i + 1], cells[i + 2]);
            blocks.remove(p);
            mods.remove(p);
            data.remove(p);
        }
    }

    void clearBox(int x0, int x1, int y0, int y1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    clear(x, y, z);
                }
            }
        }
    }

    /**
     * Keep the circle free in which something turns round the axle at x, y, z, {@code radius} blocks wide and {@code from} to
     * {@code to} blocks along the axle. The file says "air" there. Everywhere else it says nothing, and then a branch of the
     * island's own trees stays, which looks good beside a building but not between its sails. Do this last: it only takes what
     * is still empty.
     */
    void turns(Direction.Axis axle, int x, int y, int z, double radius, int from, int to) {
        final int r = (int) radius;
        for (final BlockPos p : BlockPos.betweenClosed(-r, -r, from, r, r, to)) {
            if (Math.hypot(p.getX(), p.getY()) <= radius) {
                final int along = p.getZ();
                final BlockPos at = switch (axle) {
                    case X -> new BlockPos(x + along, y + p.getY(), z + p.getX());
                    case Y -> new BlockPos(x + p.getX(), y + along, z + p.getY());
                    case Z -> new BlockPos(x + p.getX(), y + p.getY(), z + along);
                };
                blocks.putIfAbsent(at, Blocks.AIR.defaultBlockState());
            }
        }
    }

    /**
     * Put a worn sign at x, y, z that explains what is beside it, with {@code lines} lines of text. It keeps the names of the texts
     * ({@code skyseed.sign.<name>.1} and so on), so that everybody reads it in their own language. It is waxed: nobody can change it by
     * accident.
     */
    void sign(BlockState sign, int x, int y, int z, String name, int lines) {
        final ListTag messages = new ListTag();
        for (int line = 1; line <= SIGN_LINES; line++) {
            messages.add(StringTag.valueOf(line <= lines ? "{\"translate\":\"skyseed.sign." + name + "." + line + "\"}" : "\"\""));
        }
        final CompoundTag front = new CompoundTag();
        front.put("messages", messages);
        final CompoundTag tag = new CompoundTag();
        tag.putString("id", "minecraft:sign");
        tag.put("front_text", front);
        tag.putBoolean("is_waxed", true);
        set(x, y, z, sign);
        data(x, y, z, tag);
    }

    /** Give the block at x, y, z its block entity data. */
    void data(int x, int y, int z, CompoundTag tag) {
        data.put(new BlockPos(x, y, z), tag);
    }

    /**
     * Create's glue round everything from the first corner to the second, so that a bearing or a pulley moves it as one piece.
     * There has to be a middle block, so an odd number of blocks both ways.
     */
    void glue(int x0, int x1, int y0, int y1, int z0, int z1) {
        final CompoundTag tag = new CompoundTag();
        tag.putString("id", "create:super_glue");
        final double x = (x1 - x0 + 1) / 2.0;
        final double z = (z1 - z0 + 1) / 2.0;
        tag.put("From", corner(-x, 0, -z));
        tag.put("To", corner(x, y1 - y0 + 1, z));
        entities.put(new BlockPos((x0 + x1) / 2, y0, (z0 + z1) / 2), tag);
    }

    /** Hang a wire of Immersive Engineering between two blocks. */
    void wire(String type, BlockPos from, BlockPos to) {
        wire(type, from, 0, to, 0);
    }

    /** As above, from one point of a block to one of the other. */
    void wire(String type, BlockPos from, int fromPoint, BlockPos to, int toPoint) {
        wires.add(new Built.Wire(type, from, fromPoint, to, toPoint));
    }

    /** Turn the paths with something solid on top into plain dirt, as the game does as soon as anything beside them changes. */
    void settlePaths() {
        blocks.replaceAll((p, state) -> state.is(Blocks.DIRT_PATH) && blocks.getOrDefault(p.above(), Blocks.AIR.defaultBlockState()).isSolid()
                ? Blocks.DIRT.defaultBlockState() : state);
    }

    private static ListTag corner(double x, double y, double z) {
        final ListTag out = new ListTag();
        out.add(DoubleTag.valueOf(x));
        out.add(DoubleTag.valueOf(y));
        out.add(DoubleTag.valueOf(z));
        return out;
    }

    boolean has(int x, int y, int z) {
        final BlockState at = blocks.get(new BlockPos(x, y, z));
        return at != null && !at.isAir();
    }

    Built built() {
        return new Built(blocks, data, entities, mods, wires);
    }
}
