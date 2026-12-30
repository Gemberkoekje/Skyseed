package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

/**
 * A code-authored structure template: its block states, per-position block-entity NBT, (optionally) baked entities
 * keyed by their cell (e.g. a chest minecart on a mineshaft rail), and (optionally) per-position <b>mod block ids</b>
 * that override the serialised palette {@code Name} (see {@link StructureWriter}). Most pieces have neither entities nor
 * mod ids — the two-arg form defaults them to none. A few have wires of Immersive Engineering too.
 */
public record Built(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> blockEntities,
                    Map<BlockPos, CompoundTag> entities, Map<BlockPos, String> modNames, List<Wire> wires) {
    /**
     * A wire of Immersive Engineering. Most things have one point to fasten it to, a switch has two.
     *
     * @param type      what it is made of, such as {@code COPPER_INS}; one that isn't insulated can hurt
     * @param from      the block at one end
     * @param fromPoint which point of that block, counted from 0
     * @param to        the block at the other end
     * @param toPoint   which point of that block, counted from 0
     */
    public record Wire(String type, BlockPos from, int fromPoint, BlockPos to, int toPoint) {
        Wire shifted(int dx, int dy, int dz) {
            return new Wire(type, from.offset(dx, dy, dz), fromPoint, to.offset(dx, dy, dz), toPoint);
        }
    }

    public Built(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> blockEntities,
                 Map<BlockPos, CompoundTag> entities, Map<BlockPos, String> modNames) {
        this(blocks, blockEntities, entities, modNames, List.of());
    }

    public Built(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> blockEntities,
                 Map<BlockPos, CompoundTag> entities) {
        this(blocks, blockEntities, entities, Map.of());
    }

    public Built(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> blockEntities) {
        this(blocks, blockEntities, Map.of(), Map.of());
    }
}
