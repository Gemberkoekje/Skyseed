package dev.gemberkoekje.skyseed.network;

import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.debugmenu.DebugChoice;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent client -> server when the menu of the debug seed is closed: what the seed in the player's main hand should grow
 * from now on. The server checks both the seed and the choice.
 */
public record ChooseDebugSeedPayload(DebugChoice choice) implements CustomPacketPayload {

    public static final Type<ChooseDebugSeedPayload> TYPE = new Type<>(Ids.mod("choose_debug_seed"));

    public static final StreamCodec<ByteBuf, ChooseDebugSeedPayload> STREAM_CODEC =
            DebugChoice.STREAM_CODEC.map(ChooseDebugSeedPayload::new, ChooseDebugSeedPayload::choice);

    @Override
    public Type<ChooseDebugSeedPayload> type() {
        return TYPE;
    }
}
