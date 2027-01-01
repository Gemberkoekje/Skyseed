package dev.gemberkoekje.skyseed.growing;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;

/**
 * Remembers for every player which islands they have seen grow. The guide shows the picture of an island only after that. It is
 * kept in an advancement without a title, {@code grown_<theme>}, which both guide mods can wait for. An island without a
 * picture has none. {@code first_island} comes with the first island of any kind, also one that another mod or a data pack
 * brings: a quest book can wait for it. {@code first_huge_island} is the same for a huge one.
 */
public final class GrownIslands {
    private GrownIslands() {}

    /** Everybody nearby has seen this island grow, not only who threw it. */
    public static void seen(ServerLevel level, Id theme, BlockPos center) {
        GrowthNews.near(level, center).forEach(player -> remember(player, theme));
    }

    /** Somebody who played before there were pictures: the game kept count of the seeds they threw. */
    public static void thrownBefore(ServerPlayer player) {
        ModItems.SEEDS.values().forEach(seed -> {
            if (player.getStats().getValue(Stats.ITEM_USED.get(seed.get())) > 0) {
                remember(player, seed.get().theme());
            }
        });
    }

    private static void remember(ServerPlayer player, Id theme) {
        award(player, "first_island");
        if (theme.path().startsWith("huge_")) {
            award(player, "first_huge_island");
        }
        if (theme.namespace().equals(Skyseed.MODID)) {
            award(player, "grown_" + theme.path());
        }
    }

    private static void award(ServerPlayer player, String advancement) {
        final var grown = player.level().getServer().getAdvancements().get(Ids.mod(advancement));
        if (grown != null && !player.getAdvancements().getOrStartProgress(grown).isDone()) {
            grown.value().criteria().keySet().forEach(criterion -> player.getAdvancements().award(grown, criterion));
        }
    }
}
