package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Writes a large building of which some parts come in several looks (EPICSTRUCTUREPLAN D5): one file for the core, which is
 * always the same, and one for every look of every part. The builder makes the <em>whole</em> building for each look; this
 * cuts the part's box out of it. So a part can share its walls, floors and roofs with the core.
 *
 * <p>The game drops a piece that overlaps another one beside it, but a piece completely inside the box of the piece it hangs
 * on may stand there. For that the boxes have to lie inside the building and may not touch each other, and a look may not
 * change anything outside its box. All of that is checked here.
 */
final class LookWriter {
    private LookWriter() {}

    /**
     * A part with several looks. All positions are those of the whole building.
     *
     * @param name what its files, its pool and its connection are called
     * @param box  the cells that belong to it, both corners included
     * @param door a cell of the core right beside the box, with a block in it, where the part is connected
     * @param into the way from {@code door} into the box; the next cell that way has a block in every look
     */
    record Part(String name, BoundingBox box, BlockPos door, Direction into) {}

    /**
     * Write the files that aren't there yet: {@code <folder>/<name>.nbt} and {@code <folder>/<name>/<part>_<look>.nbt}.
     *
     * @param folder the folder of the building, such as {@code ruined_chapel}
     * @param name   what this building is called in there; its pool has the same name
     * @param whole  the building with the first look of every part, laid out round its anchor
     * @param looks  the building with one part in another look (or the same one), for every look of every part
     * @throws IOException           if a file can't be written
     * @throws IllegalStateException if the parts can't be cut out of the building like this
     */
    static void write(Path folder, String name, Built whole, Map<Part, Map<String, Built>> looks) throws IOException {
        final BoundingBox all = BoundingBox.encapsulatingPositions(whole.blocks().keySet()).orElseThrow();
        final List<Part> parts = List.copyOf(looks.keySet());
        for (final Part part : parts) {
            require(inside(all, corner(part.box(), false)) && inside(all, corner(part.box(), true)), part.name() + " reaches out of the building");
            require(parts.stream().noneMatch(other -> other != part && other.box().intersects(part.box())), part.name() + " overlaps another part");
            require(parts.stream().noneMatch(other -> inside(other.box(), part.door())) && inside(part.box(), part.door().relative(part.into())),
                    part.name() + " has its door in the wrong place");
        }
        final String pool = "skyseed:" + folder.getFileName() + "/" + name + "/";
        final Map<BlockPos, BlockState> blocks = new HashMap<>(whole.blocks());
        final Map<BlockPos, CompoundTag> bes = new HashMap<>(whole.blockEntities());
        blocks.keySet().removeIf(p -> parts.stream().anyMatch(part -> inside(part.box(), p)));
        bes.keySet().retainAll(blocks.keySet());
        for (final Part part : parts) {
            connect(blocks, bes, part.door(), part.into(), pool + part.name(), pool + part.name());
        }
        // The core has to be as large as the whole building, or the parts don't lie inside it. Its low corner is zero already.
        blocks.putIfAbsent(corner(all, true), Blocks.AIR.defaultBlockState());
        StructureParts.writeIfAbsent(folder.resolve(name + ".nbt"), moved(blocks, bes, corner(all, false)));
        for (final Part part : parts) {
            for (final Map.Entry<String, Built> look : looks.get(part).entrySet()) {
                final String file = part.name() + "_" + look.getKey();
                changesOnly(part.box(), whole, look.getValue(), file);
                final Map<BlockPos, BlockState> own = new HashMap<>(look.getValue().blocks());
                own.keySet().removeIf(p -> !inside(part.box(), p));
                final Map<BlockPos, CompoundTag> ownBes = new HashMap<>(look.getValue().blockEntities());
                ownBes.keySet().retainAll(own.keySet());
                connect(own, ownBes, part.door().relative(part.into()), part.into().getOpposite(), "minecraft:empty", pool + part.name());
                StructureParts.writeIfAbsent(folder.resolve(name).resolve(file + ".nbt"), moved(own, ownBes, corner(part.box(), false)));
            }
        }
    }

    /** Put a connector at {@code p}. It turns into the block that was there. */
    private static void connect(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> bes, BlockPos p, Direction to, String pool, String name) {
        final BlockState was = blocks.get(p);
        require(was != null && !was.isAir() && !bes.containsKey(p), name + " needs a plain block at " + p.toShortString());
        blocks.put(p, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(to, Direction.UP)));
        bes.put(p, StructureParts.jig(name, name, pool, BlockStateParser.serialize(was)));
    }

    private static void changesOnly(BoundingBox box, Built whole, Built look, String name) {
        final Set<BlockPos> cells = new HashSet<>(whole.blocks().keySet());
        cells.addAll(look.blocks().keySet());
        cells.removeIf(p -> inside(box, p) || Objects.equals(whole.blocks().get(p), look.blocks().get(p))
                && Objects.equals(whole.blockEntities().get(p), look.blockEntities().get(p)));
        require(cells.isEmpty(), name + " changes something outside its box: " + cells.stream().limit(5).map(Vec3i::toShortString).toList());
    }

    private static Built moved(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> bes, BlockPos corner) {
        return StructureParts.shifted(new Built(blocks, bes), -corner.getX(), -corner.getY(), -corner.getZ());
    }

    private static boolean inside(BoundingBox box, BlockPos p) {
        return box.isInside(p);
    }

    private static BlockPos corner(BoundingBox box, boolean high) {
        return high ? new BlockPos(box.maxX(), box.maxY(), box.maxZ()) : new BlockPos(box.minX(), box.minY(), box.minZ());
    }

    private static void require(boolean so, String problem) {
        if (!so) {
            throw new IllegalStateException(problem);
        }
    }
}
