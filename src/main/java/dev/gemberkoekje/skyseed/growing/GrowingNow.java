package dev.gemberkoekje.skyseed.growing;

import dev.gemberkoekje.skyseed.network.IslandGrowingPayload;
import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The islands growing near the player, as far as the server has told this game. Only used on the player's side. */
public final class GrowingNow {
    /** After this long without news something went wrong, such as a crash of the server. A minute, in ticks. */
    private static final int LONGEST_SILENCE = 1200;

    private static final Map<BlockPos, IslandGrowingPayload> ISLANDS = new HashMap<>();
    private static final Map<BlockPos, Integer> SILENCE = new HashMap<>();

    private GrowingNow() {}

    public static void receive(IslandGrowingPayload news) {
        ISLANDS.put(news.center(), news);
        SILENCE.put(news.center(), 0);
    }

    /** What to draw in this tick. An island that is done comes once more, for its last burst, and is then forgotten. */
    public static List<IslandGrowingPayload> tick() {
        final List<IslandGrowingPayload> now = List.copyOf(ISLANDS.values());
        for (final IslandGrowingPayload island : now) {
            if (island.stage() == GrowthStage.DONE || SILENCE.merge(island.center(), 1, Integer::sum) > LONGEST_SILENCE) {
                ISLANDS.remove(island.center());
                SILENCE.remove(island.center());
            }
        }
        return now;
    }

    /** The stage of the island at {@code center}, if it is growing. */
    public static Optional<GrowthStage> stage(BlockPos center) {
        return Optional.ofNullable(ISLANDS.get(center)).map(IslandGrowingPayload::stage);
    }

    /** When the player leaves the world. */
    public static void forget() {
        ISLANDS.clear();
        SILENCE.clear();
    }
}
