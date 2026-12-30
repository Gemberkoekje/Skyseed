package dev.gemberkoekje.skyseed.network;

import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.where.WhereItGrows;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent server -> client when a player joins and after {@code /reload}: what grows on which island. Only for players who have
 * a mod that shows it.
 */
public record WhereItGrowsPayload(WhereItGrows list) implements CustomPacketPayload {

    public static final Type<WhereItGrowsPayload> TYPE = new Type<>(Ids.mod("where_it_grows"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WhereItGrowsPayload> STREAM_CODEC =
            WhereItGrows.CODEC.map(WhereItGrowsPayload::new, WhereItGrowsPayload::list);

    @Override
    public Type<WhereItGrowsPayload> type() {
        return TYPE;
    }
}
