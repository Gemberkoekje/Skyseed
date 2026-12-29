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
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * The blocks of a find before it has a place: what is in its structure file, turned and in the right wood. Positions start
 * at zero; the lowest layer is that of the ground itself.
 */
record FindDesign(Vec3i size, List<Cell> cells) {
    /** One block, with what it holds. */
    record Cell(BlockPos pos, BlockState state, Optional<CompoundTag> contents) {}

    private record Saved(List<Integer> pos, int state, Optional<CompoundTag> nbt) {
        private static final Codec<Saved> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.listOf().fieldOf("pos").forGetter(Saved::pos),
                Codec.INT.fieldOf("state").forGetter(Saved::state),
                CompoundTag.CODEC.optionalFieldOf("nbt").forGetter(Saved::nbt)
        ).apply(i, Saved::new));
    }

    private record File(List<BlockState> palette, List<Saved> blocks) {
        private static final Codec<File> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockState.CODEC.listOf().fieldOf("palette").forGetter(File::palette),
                Saved.CODEC.listOf().fieldOf("blocks").forGetter(File::blocks)
        ).apply(i, File::new));
    }

    /** The structure file {@code structure}, or nothing if there is no such file. */
    static Optional<FindDesign> read(ServerLevel level, Id structure) {
        return level.getStructureManager().get(Ids.parse(structure.value())).flatMap(template ->
                File.CODEC.parse(NbtOps.INSTANCE, template.save(new CompoundTag())).result().map(file -> new FindDesign(
                        template.getSize(), file.blocks().stream().map(saved -> new Cell(
                                new BlockPos(saved.pos().get(0), saved.pos().get(1), saved.pos().get(2)),
                                file.palette().get(saved.state()), saved.nbt())).toList())));
    }

    /** This design with every block changed by {@code change}. */
    FindDesign with(UnaryOperator<BlockState> change) {
        return new FindDesign(size, cells.stream().map(c -> new Cell(c.pos(), change.apply(c.state()), c.contents())).toList());
    }

    FindDesign turned(Rotation turn) {
        final boolean across = turn == Rotation.CLOCKWISE_90 || turn == Rotation.COUNTERCLOCKWISE_90;
        final List<Cell> out = new ArrayList<>();
        cells.forEach(c -> out.add(new Cell(turned(c.pos(), turn), c.state().rotate(turn), c.contents())));
        return new FindDesign(across ? new Vec3i(size.getZ(), size.getY(), size.getX()) : size, out);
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
