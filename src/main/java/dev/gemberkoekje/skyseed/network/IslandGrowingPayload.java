package dev.gemberkoekje.skyseed.network;

import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.growing.GrowthLook;
import dev.gemberkoekje.skyseed.growing.GrowthStage;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent server -> client to who is near a growing island, each time it gets to its next stage. The player's own game draws the
 * particles in between, so they keep coming while the server is busy with a large building.
 *
 * @param center which island it is
 * @param min    with {@code max}: where the particles go. The island, and at the end what has just appeared
 */
public record IslandGrowingPayload(BlockPos center, BlockPos min, BlockPos max, GrowthLook look, GrowthStage stage)
        implements CustomPacketPayload {

    public static final Type<IslandGrowingPayload> TYPE = new Type<>(Ids.mod("island_growing"));

    public static final StreamCodec<ByteBuf, IslandGrowingPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, IslandGrowingPayload::center,
            BlockPos.STREAM_CODEC, IslandGrowingPayload::min,
            BlockPos.STREAM_CODEC, IslandGrowingPayload::max,
            oneOf(GrowthLook.values()), IslandGrowingPayload::look,
            oneOf(GrowthStage.values()), IslandGrowingPayload::stage,
            IslandGrowingPayload::new);

    private static <E extends Enum<E>> StreamCodec<ByteBuf, E> oneOf(E[] all) {
        return ByteBufCodecs.VAR_INT.map(i -> all[Math.floorMod(i, all.length)], Enum::ordinal);
    }

    @Override
    public Type<IslandGrowingPayload> type() {
        return TYPE;
    }
}
