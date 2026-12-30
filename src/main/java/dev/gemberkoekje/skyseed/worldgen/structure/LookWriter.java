package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Writes a large building of which some parts come in several looks (EPICSTRUCTUREPLAN D5): one file for the core, which is
 * always the same, and one for every look of every part. The builder makes the <em>whole</em> building for each look; this
 * cuts the part's box out of it. So a part can share its walls, floors and roofs with the core.
 *
 * <p>The game drops a piece that overlaps another one beside it, but a piece completely inside the box of the piece it hangs
 * on may stand there. For that the boxes have to lie inside the building and may not touch each other, and a look may not
 * change anything outside its box. All of that is checked here.
 *
 * <p>Blocks of other mods and entities go along with the part their cell belongs to. A moving contraption and the glue that
 * holds it may lie in several parts: everything is placed in the same tick, before any of it can move. A wire can't go from
 * one piece to another.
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

    /** The building once for each value of {@code all}, by the name its file gets. */
    static <T extends Enum<T>> Map<String, Built> looks(T[] all, Function<T, Built> building) {
        final Map<String, Built> built = new HashMap<>();
        for (final T one : all) {
            built.put(one.name().toLowerCase(Locale.ROOT), building.apply(one));
        }
        return built;
    }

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
        final Set<BlockPos> cells = new HashSet<>(whole.blocks().keySet());
        looks.values().forEach(built -> built.values().forEach(look -> cells.addAll(look.blocks().keySet())));
        final BoundingBox all = BoundingBox.encapsulatingPositions(cells).orElseThrow();
        final List<Part> parts = List.copyOf(looks.keySet());
        for (final Part part : parts) {
            require(inside(all, corner(part.box(), false)) && inside(all, corner(part.box(), true)), part.name() + " reaches out of the building");
            require(parts.stream().noneMatch(other -> other != part && other.box().intersects(part.box())), part.name() + " overlaps another part");
            require(parts.stream().noneMatch(other -> inside(other.box(), part.door())) && inside(part.box(), part.door().relative(part.into())),
                    part.name() + " has its door in the wrong place");
        }
        final Set<BlockPos> anchor = whole.blocks().entrySet().stream().filter(cell -> cell.getValue().is(Blocks.JIGSAW)).map(Map.Entry::getKey)
                .collect(Collectors.toSet());
        require(anchor.size() == 1 && parts.stream().noneMatch(part -> anchor.stream().anyMatch(p -> inside(part.box(), p))),
                "the core has to keep the one anchor, but it is at " + anchor);
        final String pool = "skyseed:" + folder.getFileName() + "/" + name + "/";
        final Built core = only(whole, p -> parts.stream().noneMatch(part -> inside(part.box(), p)));
        for (final Part part : parts) {
            connect(core, part.door(), part.into(), pool + part.name(), pool + part.name());
        }
        // The core has to be as large as the whole building, or the parts don't lie inside it. Its low corner is zero already.
        core.blocks().putIfAbsent(corner(all, true), Blocks.AIR.defaultBlockState());
        StructureParts.writeIfAbsent(folder.resolve(name + ".nbt"), moved(core, corner(all, false)));
        for (final Part part : parts) {
            for (final Map.Entry<String, Built> look : looks.get(part).entrySet()) {
                final String file = part.name() + "_" + look.getKey();
                changesOnly(part.box(), whole, look.getValue(), file);
                final Built own = only(look.getValue(), p -> inside(part.box(), p));
                connect(own, part.door().relative(part.into()), part.into().getOpposite(), "minecraft:empty", pool + part.name());
                StructureParts.writeIfAbsent(folder.resolve(name).resolve(file + ".nbt"), moved(own, corner(part.box(), false)));
            }
        }
    }

    /** A copy of {@code b} with only the cells that {@code mine} says yes to. */
    private static Built only(Built b, Predicate<BlockPos> mine) {
        b.wires().forEach(wire -> require(mine.test(wire.from()) == mine.test(wire.to()),
                "a wire goes to another piece, from " + wire.from().toShortString() + " to " + wire.to().toShortString()));
        return new Built(only(b.blocks(), mine), only(b.blockEntities(), mine), only(b.entities(), mine), only(b.modNames(), mine),
                b.wires().stream().filter(wire -> mine.test(wire.from())).toList());
    }

    private static <T> Map<BlockPos, T> only(Map<BlockPos, T> cells, Predicate<BlockPos> mine) {
        final Map<BlockPos, T> own = new HashMap<>(cells);
        own.keySet().removeIf(mine.negate());
        return own;
    }

    /** Put a connector at {@code p}. It turns into the block that was there, which has to be one of the game itself. */
    private static void connect(Built b, BlockPos p, Direction to, String pool, String name) {
        final BlockState was = b.blocks().get(p);
        require(was != null && !was.isAir() && !b.blockEntities().containsKey(p) && !b.modNames().containsKey(p),
                name + " needs a plain block at " + p.toShortString());
        b.blocks().put(p, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(to, Direction.UP)));
        b.blockEntities().put(p, StructureParts.jig(name, name, pool, BlockStateParser.serialize(was)));
    }

    private static void changesOnly(BoundingBox box, Built whole, Built look, String name) {
        final Set<BlockPos> cells = new HashSet<>();
        for (final Built b : List.of(whole, look)) {
            cells.addAll(b.blocks().keySet());
            cells.addAll(b.entities().keySet());
        }
        cells.removeIf(p -> inside(box, p) || Objects.equals(whole.blocks().get(p), look.blocks().get(p))
                && Objects.equals(whole.blockEntities().get(p), look.blockEntities().get(p))
                && Objects.equals(whole.entities().get(p), look.entities().get(p))
                && Objects.equals(whole.modNames().get(p), look.modNames().get(p)));
        require(cells.isEmpty(), name + " changes something outside its box: " + cells.stream().limit(5).map(Vec3i::toShortString).toList());
        require(only(whole, p -> !inside(box, p)).wires().equals(only(look, p -> !inside(box, p)).wires()), name + " changes a wire outside its box");
    }

    private static Built moved(Built b, BlockPos corner) {
        return StructureParts.shifted(b, -corner.getX(), -corner.getY(), -corner.getZ());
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
