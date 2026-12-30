package dev.gemberkoekje.skyseed.where;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Amount;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Grown;
import dev.gemberkoekje.skyseed.where.WhereItGrows.Row;
import dev.gemberkoekje.skyseed.where.WhereItGrows.When;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Spot;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Says a part of {@link WhereItGrows} in the player's language. */
public final class WhereText {
    private static final String KEY = "skyseed.where.";
    /** How many biomes a list names before it says how many more there are. */
    private static final int NAMES = 10;

    /** What a larger island has more of. Its mobs and ponds are the same, and what it is made of goes without saying. */
    private static final Set<Spot> MORE_ON_LARGER = Set.of(Spot.ORE, Spot.TREE, Spot.SURFACE, Spot.UNDERSIDE);

    private WhereText() {}

    /** One of the pages' own texts. */
    public static MutableComponent text(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }

    /** How high to throw the seed: "At height 8 or below". */
    public static Component height(When when) {
        if (when.lowest() == When.ANY_LOW) {
            return when.highest() == When.ANY_HIGH ? text("any_height") : text("height.below", when.highest());
        }
        return when.highest() == When.ANY_HIGH ? text("height.above", when.lowest())
                : text("height.between", when.lowest(), when.highest());
    }

    /** In which biomes, on one line: "In every biome (Nether)", or "Taiga and 2 more". {@link #biomes} names them all. */
    public static Component biome(When when) {
        final MutableComponent biomes;
        if (when.biomes().isEmpty()) {
            biomes = text(when.except().isEmpty() ? "every_biome" : "most_biomes");
        } else {
            final MutableComponent first = biome(when.biomes().get(0));
            biomes = when.biomes().size() == 1 ? first : text("biomes", first, when.biomes().size() - 1);
        }
        return when.dimension().isEmpty() ? biomes
                : biomes.append(" (").append(text("dimension." + Id.of(when.dimension()).path())).append(")");
    }

    /** "2 to 4 veins", "1–2 × Shulker", or where on the island to look. */
    public static Component amount(Amount amount) {
        final int least = amount.least();
        final int most = amount.most();
        if (amount.spot() == Spot.ORE) {
            return most <= 1 ? text("vein") : least == most ? text("veins", most)
                    : text(most == least + 1 ? "veins.or" : "veins.to", least, most);
        }
        if (amount.spot() == Spot.MOB) {
            return text("mobs", least == most ? String.valueOf(most) : least + "–" + most, source(amount));
        }
        return text("spot." + amount.spot().name().toLowerCase(Locale.ROOT));
    }

    /** "9 in 10 islands". */
    public static Component chance(Amount amount) {
        final Odds odds = amount.odds();
        return odds.equals(Odds.ALWAYS) ? text("always") : odds.equals(Odds.OVER_HALF) ? text("over_half")
                : text("odds", odds.hits(), odds.islands());
    }

    /** What a row has no room for. */
    public static List<Component> details(Row row) {
        final List<Component> out = new ArrayList<>();
        final String itself = Lookup.itemId(row.item());
        if (row.amount().spot() != Spot.MOB && !row.amount().source().equals(itself)) {
            out.add(text("from", source(row.amount())));
        }
        average(out, row.amount());
        biomes(out, row.when());
        if (row.seeds().size() > 1 && MORE_ON_LARGER.contains(row.amount().spot())) {
            out.add(text("larger"));
        }
        return out;
    }

    /** "About 75 per island", which is what the order of the rows goes by. Less than one says less than the chance does. */
    private static void average(List<Component> out, Amount amount) {
        if (amount.average() >= 1) {
            final int digits = Math.max(0, (int) Math.log10(amount.average()) - 1); // 1234 reads as 1200
            final long round = Math.round(Math.pow(10, digits));
            out.add(text("average", Math.round(amount.average() / round) * round));
        }
    }

    /** What to know about one of the things that grow from a seed. */
    public static List<Component> details(Grown grown) {
        return List.of(chance(grown.amount()), amount(grown.amount()));
    }

    /** The biomes that make a difference, if any. */
    public static void biomes(List<Component> out, When when) {
        if (when.biomes().size() > 1) {
            out.add(text("only_in", names(when.biomes())));
        }
        if (!when.except().isEmpty()) {
            out.add(text("not_in", names(when.except())));
        }
    }

    private static Component names(List<String> biomes) {
        final List<Component> names = new ArrayList<>(biomes.stream().limit(NAMES).map(WhereText::biome).toList());
        final Component list = joined(names, ", ");
        return biomes.size() <= NAMES ? list : text("biomes", list, biomes.size() - NAMES);
    }

    private static MutableComponent biome(String biome) {
        final Id id = Id.of(biome);
        return Component.translatable("biome." + id.namespace() + "." + id.path());
    }

    private static Component source(Amount amount) {
        final Id id = Id.of(amount.source());
        return amount.spot() == Spot.MOB ? Lookup.entityType(id).getDescription() : Lookup.block(id).getName();
    }

    private static Component joined(List<Component> parts, String between) {
        final MutableComponent out = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                out.append(between);
            }
            out.append(parts.get(i));
        }
        return out;
    }

    /** The name of the seed that a row shows at the moment. */
    public static Component name(Item seed) {
        return new ItemStack(seed).getHoverName();
    }
}
