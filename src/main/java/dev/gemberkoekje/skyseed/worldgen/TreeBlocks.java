package dev.gemberkoekje.skyseed.worldgen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Which blocks a tree is made of, without growing one. A tree of Skyseed's own is built on a sheet of paper; what a tree of
 * the game or of another mod is made of stands in its feature, so that is read.
 */
final class TreeBlocks {
    /** About how many leaves and how many other blocks a tree has. Only matters for what a block seldom drops. */
    private static final int LEAVES = 50;
    private static final int LOGS = 5;
    /** Features that name no block, because they can only place one kind. */
    private static final Map<String, List<Block>> UNNAMED = Map.of(
            "minecraft:chorus_plant", List.of(Blocks.CHORUS_PLANT, Blocks.CHORUS_FLOWER),
            "minecraft:basalt_pillar", List.of(Blocks.BASALT));
    /** In the names of fields that say where a tree may stand and what it may push away. */
    private static final List<String> NOT_THE_TREE = List.of("dirt", "below", "placement", "replaceable", "valid", "predicate", "can_");
    /** How often a tree of our own is built, to have seen all it can be made of. */
    private static final int SAMPLES = 16;

    private final RegistryAccess access;
    private final Map<Block, Integer> blocks = new LinkedHashMap<>();
    private final Set<String> seen = new HashSet<>();

    private TreeBlocks(RegistryAccess access) {
        this.access = access;
    }

    /** The blocks of the tree {@code feature}, with about how many of each. Empty if there is no such tree. */
    static Map<Block, Integer> of(RegistryAccess access, Id feature) {
        if (feature.namespace().equals(Skyseed.MODID)) {
            return CustomTrees.ALL.containsKey(feature.path()) ? built(CustomTrees.ALL.get(feature.path())) : Map.of();
        }
        final TreeBlocks tree = new TreeBlocks(access);
        tree.follow(feature.value());
        return tree.blocks;
    }

    private static Map<Block, Integer> built(CustomTrees.Builder tree) {
        final Map<Block, Integer> out = new LinkedHashMap<>();
        for (int i = 0; i < SAMPLES; i++) {
            final Map<BlockPos, BlockState> sheet = new HashMap<>();
            tree.build(sheet, BlockPos.ZERO, RandomSource.create(i));
            sheet.values().forEach(state -> out.merge(state.getBlock(), 1, Integer::sum));
        }
        out.replaceAll((block, count) -> Math.max(1, count / SAMPLES));
        return out;
    }

    /** Reads the feature called {@code id}, if there is one. A feature may be made of others, such as one in ten birches. */
    private void follow(String id) {
        if (!id.contains(":") || !seen.add(id)) {
            return;
        }
        final RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, access);
        final ConfiguredFeature<?, ?> feature = Lookup.byId(Lookup.registry(access, Registries.CONFIGURED_FEATURE), Id.of(id));
        if (feature != null) {
            read(ConfiguredFeature.DIRECT_CODEC, feature, ops);
        }
        final PlacedFeature placed = Lookup.byId(Lookup.registry(access, Registries.PLACED_FEATURE), Id.of(id));
        if (placed != null) {
            read(PlacedFeature.DIRECT_CODEC, placed, ops);
        }
    }

    private <T> void read(Codec<T> codec, T value, RegistryOps<JsonElement> ops) {
        codec.encodeStart(ops, value).result().ifPresent(this::read);
    }

    private void read(JsonElement json) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(this::read);
        } else if (json.isJsonObject()) {
            readObject(json.getAsJsonObject());
        } else if (json.getAsJsonPrimitive().isString()) {
            follow(json.getAsString());
        }
    }

    private void readObject(JsonObject json) {
        if (json.has("Name") && json.get("Name").isJsonPrimitive()) {
            final Id id = Id.of(json.get("Name").getAsString());
            if (Lookup.hasBlock(id)) {
                add(Lookup.block(id));
            }
            return;
        }
        json.entrySet().forEach(field -> {
            final String name = field.getKey();
            if (name.equals("type")) {
                UNNAMED.getOrDefault(field.getValue().isJsonPrimitive() ? field.getValue().getAsString() : "", List.of())
                        .forEach(this::add);
            } else if (NOT_THE_TREE.stream().noneMatch(name::contains)) {
                read(field.getValue());
            }
        });
    }

    private void add(Block block) {
        if (block != Blocks.AIR && block != Blocks.DIRT) {
            blocks.putIfAbsent(block, block instanceof LeavesBlock ? LEAVES : LOGS);
        }
    }
}
