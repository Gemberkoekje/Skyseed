package dev.gemberkoekje.skyseed.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

/**
 * What blocks and mobs leave behind. Some of them leave nothing, and 26.1.2 says that with an empty {@link Optional} where
 * 1.21.1 has an empty table.
 */
public final class Loot {
    private Loot() {}

    /** The loot table of {@code block} as in its file, or an empty object if it has none. */
    public static JsonObject of(MinecraftServer server, Block block) {
        //? if >=26.1.2 {
        /*return block.getLootTable().map(key -> json(server, key)).orElseGet(JsonObject::new);*/
        //?} else {
        return json(server, block.getLootTable());
        //?}
    }

    /** The loot table of {@code mob} as in its file, or an empty object if it has none. */
    public static JsonObject of(MinecraftServer server, EntityType<?> mob) {
        //? if >=26.1.2 {
        /*return mob.getDefaultLootTable().map(key -> json(server, key)).orElseGet(JsonObject::new);*/
        //?} else {
        return json(server, mob.getDefaultLootTable());
        //?}
    }

    /** The loot table called {@code id}, or an empty object if there is none. */
    public static JsonObject of(MinecraftServer server, String id) {
        final var name = Ids.parse(id);
        return name == null ? new JsonObject() : json(server, ResourceKey.create(Registries.LOOT_TABLE, name));
    }

    private static JsonObject json(MinecraftServer server, ResourceKey<LootTable> key) {
        //? if >=26.1.2 {
        /*final HolderLookup.Provider registries = server.reloadableRegistries().lookup();*/
        //?} else {
        final HolderLookup.Provider registries = server.reloadableRegistries().get();
        //?}
        return LootTable.DIRECT_CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, registries),
                        server.reloadableRegistries().getLootTable(key)).result()
                .filter(JsonElement::isJsonObject).map(JsonElement::getAsJsonObject).orElseGet(JsonObject::new);
    }

    /** The egg that {@code mob} comes out of, if it has one. */
    public static Optional<Item> spawnEgg(EntityType<?> mob) {
        //? if >=26.1.2 {
        /*return SpawnEggItem.byId(mob).map(net.minecraft.core.Holder::value);*/
        //?} else {
        return Optional.ofNullable(SpawnEggItem.byId(mob));
        //?}
    }
}
