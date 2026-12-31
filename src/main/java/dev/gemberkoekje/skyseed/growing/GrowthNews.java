package dev.gemberkoekje.skyseed.growing;

import dev.gemberkoekje.skyseed.network.IslandGrowingPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Tells the players near an island how far it has grown, for the particles around it. */
public final class GrowthNews {
    /** From how far an island is still worth looking at. A seed goes up to 40 blocks, and a huge island is 40 blocks wide. */
    public static final int NEAR = 128;

    private GrowthNews() {}

    public static List<ServerPlayer> near(ServerLevel level, BlockPos center) {
        return level.players().stream().filter(player -> player.blockPosition().closerThan(center, NEAR)).toList();
    }

    public static void tell(ServerLevel level, IslandGrowingPayload news) {
        near(level, news.center()).stream().filter(player -> player.connection.hasChannel(IslandGrowingPayload.TYPE))
                .forEach(player -> PacketDistributor.sendToPlayer(player, news));
    }
}
