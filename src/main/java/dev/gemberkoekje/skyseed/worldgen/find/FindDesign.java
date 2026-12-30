package dev.gemberkoekje.skyseed.worldgen.find;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * A find before it has a place: the blocks in its structure file, turned and in the right wood, and who is in there with
 * them. Positions start at zero; the lowest layer is that of the ground itself.
 *
 * @param name what the animal of the find is called, if it has a name
 */
record FindDesign(Vec3i size, List<Cell> cells, List<PlacedFind.Guest> guests, Optional<String> name) {
    private static final float QUARTER = 90;

    /** One block, with what it holds and the key of what is written on it. */
    record Cell(BlockPos pos, BlockState state, Optional<CompoundTag> contents, Optional<String> text) {}

    private record Saved(List<Integer> pos, int state, Optional<CompoundTag> nbt) {
        private static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.listOf().fieldOf("pos").forGetter(Saved::pos),
                Codec.INT.fieldOf("state").forGetter(Saved::state),
                CompoundTag.CODEC.optionalFieldOf("nbt").forGetter(Saved::nbt)
        ).apply(i, Saved::new));
    }

    private record SavedGuest(List<Integer> blockPos, CompoundTag nbt) {
        private static final Codec<SavedGuest> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.listOf().fieldOf("blockPos").forGetter(SavedGuest::blockPos),
                CompoundTag.CODEC.fieldOf("nbt").forGetter(SavedGuest::nbt)
        ).apply(i, SavedGuest::new));
        private static final Codec<List<Float>> ROTATION = Codec.FLOAT.listOf().optionalFieldOf("Rotation", List.of(0f)).codec();

        PlacedFind.Guest guest() {
            return new PlacedFind.Guest(new BlockPos(blockPos.get(0), blockPos.get(1), blockPos.get(2)),
                    ROTATION.parse(NbtOps.INSTANCE, nbt).result().filter(turn -> !turn.isEmpty()).map(turn -> turn.get(0)).orElse(0f), nbt);
        }
    }

    private record File(List<BlockState> palette, List<Saved> blocks, List<SavedGuest> entities) {
        private static final Codec<File> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockState.CODEC.listOf().fieldOf("palette").forGetter(File::palette),
                Saved.CODEC.listOf().fieldOf("blocks").forGetter(File::blocks),
                SavedGuest.CODEC.listOf().optionalFieldOf("entities", List.of()).forGetter(File::entities)
        ).apply(i, File::new));
    }

    /** The structure file {@code structure}, or nothing if there is no such file. */
    static Optional<FindDesign> read(ServerLevel level, Id structure) {
        return level.getStructureManager().get(Ids.parse(structure.value())).flatMap(template ->
                File.CODEC.parse(NbtOps.INSTANCE, template.save(new CompoundTag())).result().map(file -> new FindDesign(
                        template.getSize(), file.blocks().stream().map(saved -> new Cell(
                                new BlockPos(saved.pos().get(0), saved.pos().get(1), saved.pos().get(2)),
                                file.palette().get(saved.state()), saved.nbt(), Optional.empty())).toList(),
                        file.entities().stream().map(SavedGuest::guest).toList(), Optional.empty())));
    }

    /** This design with every block changed by {@code change}. */
    FindDesign with(UnaryOperator<BlockState> change) {
        return new FindDesign(size, cells.stream().map(c -> new Cell(c.pos(), change.apply(c.state()), c.contents(), c.text())).toList(), guests, name);
    }

    /** This design with {@code change} made to what its chests, barrels and pots hold. */
    FindDesign holding(UnaryOperator<CompoundTag> change) {
        return new FindDesign(size, cells.stream().map(c -> new Cell(c.pos(), c.state(), c.contents().map(CompoundTag::copy).map(change), c.text())).toList(),
                guests, name);
    }

    /** This design with {@code change} made to everybody in it, and with a name for them. */
    FindDesign with(UnaryOperator<CompoundTag> change, Optional<String> newName) {
        return new FindDesign(size, cells, guests.stream()
                .map(guest -> new PlacedFind.Guest(guest.cell(), guest.yaw(), change.apply(guest.nbt().copy()))).toList(), newName);
    }

    /** This design with {@code texts} on its signs, from right to left. A sign for which there is none stays empty. */
    FindDesign saying(List<String> texts) {
        final List<BlockPos> signs = cells.stream().filter(c -> c.state().getBlock() instanceof SignBlock).map(Cell::pos)
                .sorted(Comparator.comparingInt(p -> -p.getX())).toList();
        return new FindDesign(size, cells.stream().map(c -> new Cell(c.pos(), c.state(), c.contents(),
                texts.stream().skip(signs.contains(c.pos()) ? signs.indexOf(c.pos()) : texts.size()).findFirst())).toList(), guests, name);
    }

    /** The room it takes: its own blocks, and for everybody who stands in it the two blocks they need. */
    Stream<BlockPos> room() {
        return Stream.concat(cells.stream().map(Cell::pos), guests.stream().flatMap(guest -> Stream.of(guest.cell(), guest.cell().above())));
    }

    FindDesign turned(Rotation turn) {
        final boolean across = turn == Rotation.CLOCKWISE_90 || turn == Rotation.COUNTERCLOCKWISE_90;
        final List<Cell> out = new ArrayList<>();
        cells.forEach(c -> out.add(new Cell(turned(c.pos(), turn), c.state().rotate(turn), c.contents(), c.text())));
        return new FindDesign(across ? new Vec3i(size.getZ(), size.getY(), size.getX()) : size, out, guests.stream()
                .map(guest -> new PlacedFind.Guest(turned(guest.cell(), turn), guest.yaw() + QUARTER * turn.ordinal(), guest.nbt())).toList(), name);
    }

    /** Where a cell of this design ends up in {@link #turned}. */
    BlockPos turned(Vec3i cell, Rotation turn) {
        final int lastX = size.getX() - 1;
        final int lastZ = size.getZ() - 1;
        return switch (turn) {
            case CLOCKWISE_90 -> new BlockPos(lastZ - cell.getZ(), cell.getY(), cell.getX());
            case CLOCKWISE_180 -> new BlockPos(lastX - cell.getX(), cell.getY(), lastZ - cell.getZ());
            case COUNTERCLOCKWISE_90 -> new BlockPos(cell.getZ(), cell.getY(), lastX - cell.getX());
            default -> new BlockPos(cell);
        };
    }
}
