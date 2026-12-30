package dev.gemberkoekje.skyseed.where;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.compat.Loot;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Spot;
import dev.gemberkoekje.skyseed.worldgen.IslandContents.Thing;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.stream.StreamSupport;

/**
 * Which items you get from a block or a mob, how likely each is per block or mob, and how many you get. It reads the loot
 * tables, so it knows the additions of other mods and of a pack. A plant counts as fully grown, and where the tool makes a
 * difference every tool counts: with silk touch you get the ore itself.
 */
final class Drops {
    /** Things that grow on a block later on, and are what you want it for. */
    private static final Map<Block, Block> GROWS_ON = Map.of(Blocks.BUDDING_AMETHYST, Blocks.AMETHYST_CLUSTER);
    /** Mobs with a loot table per kind of mob, with the one of the most common kind. */
    private static final Map<EntityType<?>, String> KINDS = Map.of(EntityType.SHEEP, "minecraft:entities/sheep/white");

    /**
     * What one block or mob gives of an item.
     *
     * @param chance the chance to get any
     * @param number how many you get on average, counting the times that you get none
     */
    record Drop(double chance, double number) {
        static final Drop ONE = new Drop(1, 1);

        /** This and {@code other}, each with a chance of its own. */
        private Drop and(Drop other) {
            return new Drop(1 - (1 - chance) * (1 - other.chance), number + other.number);
        }

        /** Either this or {@code other}; the player sees to it that it is the best one. */
        private Drop or(Drop other) {
            return new Drop(Math.max(chance, other.chance), Math.max(number, other.number));
        }

        private Drop times(double times, double number) {
            return new Drop(chance * times, this.number * number);
        }
    }

    private final MinecraftServer server;
    private final Map<Thing, Map<Item, Drop>> known = new HashMap<>();

    Drops(MinecraftServer server) {
        this.server = server;
    }

    /** What {@code thing} gives, per block or mob. The block or spawn egg itself is always in it. */
    Map<Item, Drop> of(Thing thing) {
        return known.computeIfAbsent(thing, t -> {
            final Map<Item, Drop> out = new LinkedHashMap<>();
            final Reader reader = new Reader(t);
            itself(t).ifPresent(item -> out.put(item, Drop.ONE));
            if (t.mob().isPresent()) {
                merge(out, reader.table(Loot.of(server, t.mob().get())), Drop::or);
                Optional.ofNullable(KINDS.get(t.mob().get())).ifPresent(table -> merge(out, reader.table(Loot.of(server, table)), Drop::and));
            } else {
                merge(out, reader.table(Loot.of(server, t.block().getBlock())), Drop::or);
                Optional.ofNullable(GROWS_ON.get(t.block().getBlock())).ifPresent(block ->
                        merge(out, reader.table(Loot.of(server, block)), Drop::and));
            }
            return out;
        });
    }

    private static void merge(Map<Item, Drop> out, Map<Item, Drop> more, BinaryOperator<Drop> how) {
        more.forEach((item, drop) -> out.merge(item, drop, how));
    }

    /**
     * What stands for {@code thing} in a list of everything on an island: what you go there for. That is what an ore gives,
     * and otherwise the block itself. A mob is its spawn egg.
     */
    Optional<Item> symbol(Thing thing) {
        final Optional<Item> itself = itself(thing);
        final boolean ore = thing.spot() == Spot.ORE;
        final Optional<Item> given = of(thing).entrySet().stream().filter(e -> itself.isEmpty() || e.getKey() != itself.get())
                .max(Comparator.comparingDouble(e -> e.getValue().chance())).filter(e -> e.getValue().chance() > 0.5).map(Map.Entry::getKey);
        return ore && given.isPresent() || itself.isEmpty() ? given : itself;
    }

    private static Optional<Item> itself(Thing thing) {
        if (thing.mob().isPresent()) {
            return Loot.spawnEgg(thing.mob().get());
        }
        final Item item = thing.block().getBlock().asItem();
        if (item != Items.AIR) {
            return Optional.of(item);
        }
        final var fluid = thing.block().getFluidState().getType();
        return fluid == Fluids.EMPTY || fluid.getBucket() == Items.AIR ? Optional.empty() : Optional.of(fluid.getBucket());
    }

    /** Reads a loot table, with the tables it refers to. */
    private final class Reader {
        private final BlockState state;
        private final boolean mob;
        private final Set<String> read = new HashSet<>();

        private Reader(Thing thing) {
            this.state = ripe(thing.block());
            this.mob = thing.mob().isPresent();
        }

        private Map<Item, Drop> table(JsonObject table) {
            final Map<Item, Drop> out = new LinkedHashMap<>();
            for (final JsonElement element : list(table, "pools")) {
                final JsonObject pool = element.getAsJsonObject();
                final double chance = conditions(pool);
                final double rolls = middle(pool.get("rolls"), 1);
                final JsonArray entries = list(pool, "entries");
                double weights = 0;
                for (final JsonElement entry : entries) {
                    weights += weight(entry);
                }
                for (final JsonElement entry : entries) {
                    final double share = chance * weight(entry) / Math.max(1, weights);
                    final Map<Item, Drop> given = entry(entry.getAsJsonObject());
                    given.replaceAll((item, drop) -> new Drop(1 - Math.pow(1 - share * drop.chance() * Math.min(1, rolls), Math.max(1, rolls)),
                            share * rolls * drop.number()));
                    merge(out, given, Drop::and);
                }
            }
            return out;
        }

        private Map<Item, Drop> entry(JsonObject entry) {
            final Map<Item, Drop> out = new LinkedHashMap<>();
            final double chance = conditions(entry);
            if (chance <= 0) {
                return out;
            }
            final String type = Id.of(text(entry, "type")).path();
            list(entry, "children").forEach(child -> merge(out, entry(child.getAsJsonObject()), type.equals("alternatives") ? Drop::or : Drop::and));
            switch (type) {
                case "item" -> {
                    final Id item = Id.of(text(entry, "name"));
                    if (Lookup.hasItem(item)) {
                        out.put(Lookup.item(item), Drop.ONE);
                    }
                }
                case "tag" -> tag(out, entry);
                case "loot_table" -> {
                    final JsonElement other = entry.get("value");
                    if (other != null && other.isJsonObject()) {
                        merge(out, table(other.getAsJsonObject()), Drop::and);
                    } else if (other != null && read.add(other.getAsString())) {
                        merge(out, table(Loot.of(server, other.getAsString())), Drop::and);
                    }
                }
                default -> { }
            }
            out.remove(Items.AIR);
            final Drop count = count(entry);
            out.replaceAll((item, drop) -> drop.times(chance * count.chance(), chance * count.number()));
            return out;
        }

        /** A tag gives all of its items, or one of them. Not for mobs: that is a creeper's music disc, too rare a trick. */
        private void tag(Map<Item, Drop> out, JsonObject entry) {
            final var name = Ids.parse(text(entry, "name"));
            if (mob || name == null) {
                return;
            }
            final var items = StreamSupport.stream(
                    BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, name)).spliterator(), false).toList();
            final double share = entry.has("expand") && entry.get("expand").getAsBoolean() ? 1.0 / items.size() : 1;
            items.forEach(item -> out.put(item.value(), Drop.ONE.times(share, share)));
        }

        private double conditions(JsonObject json) {
            double chance = 1;
            for (final JsonElement condition : list(json, "conditions")) {
                chance *= condition(condition.getAsJsonObject());
            }
            return chance;
        }

        /** The chance that a condition holds. What the player can see to, such as the right tool, counts as done. */
        private double condition(JsonObject condition) {
            return switch (Id.of(text(condition, "condition")).path()) {
                case "random_chance" -> middle(condition.get("chance"), 1);
                case "random_chance_with_enchanted_bonus" -> middle(condition.get("unenchanted_chance"), 1);
                case "table_bonus" -> list(condition, "chances").isEmpty() ? 1 : middle(list(condition, "chances").get(0), 1);
                case "damage_source_properties" -> 0; // a frog has to eat it, or a skeleton shoot it: not what an island gives
                case "block_state_property" -> fits(condition) ? 1 : 0;
                case "all_of" -> {
                    double chance = 1;
                    for (final JsonElement term : list(condition, "terms")) {
                        chance *= condition(term.getAsJsonObject());
                    }
                    yield chance;
                }
                default -> 1;
            };
        }

        /** Whether the block is in the state that {@code condition} asks for. */
        private boolean fits(JsonObject condition) {
            if (!(condition.get("properties") instanceof JsonObject wanted)) {
                return true;
            }
            for (final Property<?> property : state.getProperties()) {
                final JsonElement value = wanted.get(property.getName());
                if (value != null && value.isJsonPrimitive() && !value.getAsString().equals(name(property))) {
                    return false;
                }
            }
            return true;
        }

        private <T extends Comparable<T>> String name(Property<T> property) {
            return property.getName(state.getValue(property));
        }
    }

    /** {@code state} as ripe as it gets: that is when you pick it. */
    private static BlockState ripe(BlockState state) {
        BlockState out = state;
        for (final Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty number && property.getName().equals("age")) {
                out = out.setValue(number, number.getPossibleValues().stream().mapToInt(i -> i).max().orElse(0));
            } else if (property == BlockStateProperties.BERRIES) {
                out = out.setValue(BlockStateProperties.BERRIES, true);
            }
        }
        return out;
    }

    /** How many an entry gives, and the chance that it isn't 0: a zombie has 0 to 2 pieces of flesh. */
    private static Drop count(JsonObject entry) {
        Drop out = Drop.ONE;
        for (final JsonElement element : list(entry, "functions")) {
            final JsonObject function = element.getAsJsonObject();
            if (!Id.of(text(function, "function")).path().equals("set_count")) {
                continue;
            }
            final double middle = middle(function.get("count"), 1);
            double any = Math.min(1, middle);
            if (function.get("count") instanceof JsonObject count && isRange(count)) {
                final double least = count.get("min").getAsDouble();
                final double most = count.get("max").getAsDouble();
                any = least >= 1 ? 1 : Math.max(0, most) / (most - least + 1);
            }
            out = function.has("add") && function.get("add").getAsBoolean() ? new Drop(1, out.number() + middle) : new Drop(any, Math.max(0, middle));
        }
        return out;
    }

    private static double weight(JsonElement entry) {
        return middle(entry.getAsJsonObject().get("weight"), 1);
    }

    /** A number, or the middle of a range of them; {@code otherwise} if it is something that can't be read. */
    private static double middle(JsonElement number, double otherwise) {
        if (number != null && number.isJsonPrimitive()) {
            return number.getAsDouble();
        }
        if (number instanceof JsonObject json && isRange(json)) {
            return (json.get("min").getAsDouble() + json.get("max").getAsDouble()) / 2;
        }
        if (number instanceof JsonObject json && json.has("n") && json.has("p")) { // so many tries, each with a chance
            return middle(json.get("n"), 1) * middle(json.get("p"), 1);
        }
        return otherwise;
    }

    private static boolean isRange(JsonObject json) {
        return json.has("min") && json.has("max") && json.get("min").isJsonPrimitive() && json.get("max").isJsonPrimitive();
    }

    private static String text(JsonObject json, String field) {
        return json.has(field) && json.get(field).isJsonPrimitive() ? json.get(field).getAsString() : "";
    }

    private static JsonArray list(JsonObject json, String field) {
        return json.get(field) instanceof JsonArray list ? list : new JsonArray();
    }
}
