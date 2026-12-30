package dev.gemberkoekje.skyseed.where;

import dev.gemberkoekje.skyseed.worldgen.IslandContents.Spot;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * What grows on which island, ready to show: the two pages in JEI. Only the server can work this out, because a player's
 * game has no island files and no loot tables, so the server sends it ({@link WhereSync}).
 *
 * @param rows for "where do I find this item", the island that gives the most of it first
 * @param pages for "what grows from this seed"
 */
public record WhereItGrows(List<Row> rows, List<Page> pages) {
    public static final WhereItGrows NOTHING = new WhereItGrows(List.of(), List.of());

    /**
     * Where a seed has to be thrown.
     *
     * @param dimension such as {@code minecraft:the_nether}, or an empty string if that goes without saying
     * @param lowest the lowest height, or {@link #ANY_LOW}
     * @param highest the highest height, or {@link #ANY_HIGH}
     * @param biomes the only biomes it is so in; empty if it is so in all, or in all but {@code except}
     * @param except the biomes it isn't so in
     */
    public record When(String dimension, int lowest, int highest, List<String> biomes, List<String> except) {
        public static final int ANY_LOW = Integer.MIN_VALUE;
        public static final int ANY_HIGH = Integer.MAX_VALUE;

        private static final StreamCodec<ByteBuf, List<String>> NAMES = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list());
        static final StreamCodec<ByteBuf, When> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, When::dimension, ByteBufCodecs.INT, When::lowest, ByteBufCodecs.INT, When::highest,
                NAMES, When::biomes, NAMES, When::except, When::new);
    }

    /**
     * How much there is of something.
     *
     * @param spot where on the island
     * @param source the block or the mob it comes from
     * @param chance the part of the islands that have it
     * @param least the smallest number of veins or mobs on an island that has it
     * @param most the largest number of them
     * @param average how many of the item an island gives on average, counting those that have none
     */
    public record Amount(Spot spot, String source, float chance, int least, int most, float average) {
        private static final StreamCodec<ByteBuf, Spot> SPOT = ByteBufCodecs.idMapper(i -> Spot.values()[i], Spot::ordinal);
        static final StreamCodec<ByteBuf, Amount> CODEC = StreamCodec.composite(
                SPOT, Amount::spot, ByteBufCodecs.STRING_UTF8, Amount::source, ByteBufCodecs.FLOAT, Amount::chance,
                ByteBufCodecs.VAR_INT, Amount::least, ByteBufCodecs.VAR_INT, Amount::most, ByteBufCodecs.FLOAT, Amount::average,
                Amount::new);

        Odds odds() {
            return Odds.of(chance);
        }
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, Item> ITEM = ByteBufCodecs.registry(Registries.ITEM);

    /** One way to get {@code item}. {@code seeds} are the sizes of one island that are alike in this, the smallest first. */
    public record Row(Item item, List<Item> seeds, When when, Amount amount) {
        static final StreamCodec<RegistryFriendlyByteBuf, Row> CODEC = StreamCodec.composite(
                ITEM, Row::item, ITEM.apply(ByteBufCodecs.list()), Row::seeds, When.CODEC, Row::when, Amount.CODEC, Row::amount,
                Row::new);
    }

    /** Something that grows from a seed. */
    public record Grown(Item item, Amount amount) {
        static final StreamCodec<RegistryFriendlyByteBuf, Grown> CODEC = StreamCodec.composite(
                ITEM, Grown::item, Amount.CODEC, Grown::amount, Grown::new);
    }

    /** Everything that grows from {@code seed} if it is thrown there. */
    public record Page(Item seed, When when, List<Grown> grown) {
        static final StreamCodec<RegistryFriendlyByteBuf, Page> CODEC = StreamCodec.composite(
                ITEM, Page::seed, When.CODEC, Page::when, Grown.CODEC.apply(ByteBufCodecs.list()), Page::grown, Page::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, WhereItGrows> CODEC = StreamCodec.composite(
            Row.CODEC.apply(ByteBufCodecs.list()), WhereItGrows::rows,
            Page.CODEC.apply(ByteBufCodecs.list()), WhereItGrows::pages, WhereItGrows::new);
}
