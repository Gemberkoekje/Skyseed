package dev.gemberkoekje.skyseed.worldgen.find;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

/**
 * What a find is made of where it stands: spruce in a taiga, acacia and sandstone in a desert. The structure files are all
 * oak and cobblestone; {@link #adapt} turns those into what there is around.
 *
 * @param wood the kind of wood, as in {@code spruce_planks}
 * @param stone the kind of stone, as in {@code sandstone_slab}
 * @param otherStone what stands between it: weathered or cut
 */
record Surroundings(String wood, String stone, String otherStone) {
    /** Islands that have a wood of their own, whatever biome they grow in. */
    private static final Map<String, String> WOOD_OF_TERRAIN =
            Map.of("desert", "acacia", "badlands", "acacia", "frozen", "spruce", "lush", "jungle", "ancient", "dark_oak");
    /** The biomes that have a wood of their own. The first that fits counts. */
    private static final List<Map.Entry<String, String>> WOOD_OF_BIOME = List.of(
            Map.entry("minecraft:cherry_grove", "cherry"), Map.entry("minecraft:mangrove_swamp", "mangrove"),
            Map.entry("minecraft:pale_garden", "pale_oak"), Map.entry("minecraft:dark_forest", "dark_oak"),
            Map.entry("minecraft:birch_forest", "birch"), Map.entry("minecraft:old_growth_birch_forest", "birch"),
            Map.entry("#minecraft:is_jungle", "jungle"), Map.entry("#minecraft:is_savanna", "acacia"),
            Map.entry("#minecraft:is_badlands", "acacia"), Map.entry("#minecraft:is_taiga", "spruce"));
    private static final float COLD = 0.3f;
    private static final float HOT = 1.5f;

    static Surroundings of(String terrain, Holder<Biome> biome, BlockState ground, boolean snowy) {
        final String wood = wood(terrain, biome);
        final boolean known = Lookup.hasBlock(Id.of("minecraft:" + wood + "_planks"));
        final String[] stone = stone(terrain, ground, snowy);
        return new Surroundings(known ? wood : "oak", stone[0], stone[1]);
    }

    private static String wood(String terrain, Holder<Biome> biome) {
        if (WOOD_OF_TERRAIN.containsKey(terrain)) {
            return WOOD_OF_TERRAIN.get(terrain);
        }
        for (final Map.Entry<String, String> entry : WOOD_OF_BIOME) {
            if (Lookup.biomeMatches(biome, entry.getKey())) {
                return entry.getValue();
            }
        }
        final float warmth = biome.value().getBaseTemperature();
        return warmth < COLD ? "spruce" : warmth >= HOT ? "acacia" : "oak";
    }

    private static String[] stone(String terrain, BlockState ground, boolean snowy) {
        if (ground.is(Blocks.RED_SAND) || ground.is(BlockTags.TERRACOTTA)) {
            return new String[]{"red_sandstone", "cut_red_sandstone"};
        }
        if (ground.is(BlockTags.SAND)) {
            return new String[]{"sandstone", "cut_sandstone"};
        }
        if (ground.is(Blocks.MOSS_BLOCK)) {
            return new String[]{"mossy_cobblestone", "cobblestone"};
        }
        if (terrain.equals("ancient")) {
            return new String[]{"cobbled_deepslate", "deepslate_bricks"};
        }
        return new String[]{"cobblestone", snowy ? "cobblestone" : "mossy_cobblestone"};
    }

    /** {@code state} in the wood and stone of these surroundings, if there is such a block. */
    BlockState adapt(BlockState state, Map<String, List<Id>> staysOak) {
        final String id = Lookup.blockId(state.getBlock());
        final String path = Id.of(id).path();
        if (!Id.of(id).namespace().equals("minecraft") || staysOak.getOrDefault(wood, List.of()).contains(Id.of(id))) {
            return state;
        }
        if (path.startsWith("oak_")) {
            return become(state, wood + path.substring("oak".length()));
        }
        if (path.startsWith("stripped_oak_")) {
            return become(state, "stripped_" + wood + path.substring("stripped_oak".length()));
        }
        if (path.startsWith("mossy_cobblestone")) {
            final String part = path.substring("mossy_cobblestone".length());
            final BlockState other = become(state, otherStone + part);
            return other != state || otherStone.equals("mossy_cobblestone") ? other : become(state, stone + part); // not every stone is cut as a wall
        }
        return path.startsWith("cobblestone") ? become(state, stone + path.substring("cobblestone".length())) : state;
    }

    private static BlockState become(BlockState state, String path) {
        return swapped(state, Id.of("minecraft:" + path));
    }

    /** {@code state} as the block {@code id}, with everything they have in common; itself if there is no such block. */
    static BlockState swapped(BlockState state, Id id) {
        return Lookup.hasBlock(id) ? Lookup.block(id).withPropertiesOf(state) : state;
    }
}
