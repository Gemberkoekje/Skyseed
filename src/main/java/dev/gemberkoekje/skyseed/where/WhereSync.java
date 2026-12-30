package dev.gemberkoekje.skyseed.where;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.network.WhereItGrowsPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;

/**
 * Sends players what grows on which island: when they join, and to everybody after {@code /reload}. The list is only worked
 * out when the first player who can use it is there, and kept until something may have changed.
 */
@EventBusSubscriber(modid = Skyseed.MODID)
public final class WhereSync {
    private static Optional<WhereItGrows> known = Optional.empty();

    private WhereSync() {}

    @SubscribeEvent
    static void onSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) { // not somebody who joins, but /reload
            known = Optional.empty();
        }
        final List<ServerPlayer> players = event.getRelevantPlayers()
                .filter(player -> player.connection.hasChannel(WhereItGrowsPayload.TYPE)).toList();
        if (!players.isEmpty()) {
            final WhereItGrowsPayload payload = new WhereItGrowsPayload(known(event.getPlayerList().getServer()));
            players.forEach(player -> PacketDistributor.sendToPlayer(player, payload));
        }
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        known = Optional.empty();
    }

    /** What grows where in this world. A mistake in somebody's data must never keep a player out, so then it is nothing. */
    private static WhereItGrows known(MinecraftServer server) {
        if (known.isEmpty()) {
            final long start = System.nanoTime();
            try {
                known = Optional.of(WhereFinder.find(server));
                Skyseed.LOGGER.debug("[skyseed] worked out what grows where in {} ms", (System.nanoTime() - start) / 1_000_000);
            } catch (RuntimeException e) {
                Skyseed.LOGGER.error("[skyseed] could not work out what grows where, so JEI won't show it", e);
                known = Optional.of(WhereItGrows.NOTHING);
            }
        }
        return known.get();
    }
}
