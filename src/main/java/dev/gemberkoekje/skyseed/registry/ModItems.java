package dev.gemberkoekje.skyseed.registry;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Ae2Compat;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.item.IslandSeedItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Mod items. Each island theme is its own Skyseed item ({@code <theme>_skyseed}), registered from
 * {@link #SEED_THEMES} — distinct items so they show up individually in JEI/REI and so add-on mods can
 * register their own. The thrown seed's island is fixed by {@link IslandSeedItem#theme()}. All seeds
 * share the {@code skyseed:skyseeds} item tag (used by the guide recipe). See README → The Skyseed item.
 */
public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Skyseed.MODID);

    /** Base theme ids (in catalogue/creative-tab order), each a distinct {@code <id>_skyseed} item. The AE2-compat
     *  Meteorite family is appended by {@link #SEED_THEMES} only when AE2 is present. */
    private static final List<String> BASE_SEED_THEMES = List.of(
            // The Wild Skyseed — the DEFAULT adaptive starter: grows the local biome's own dedicated island (desert over
            // desert, rocky over mountains, …) with only the theme's ordinary ~5% building roll. Like Explore it carries
            // an adaptive sentinel theme (skyseed:wild) resolved at germination (ExploreThemes / IslandSeedEntity), but it
            // does NOT force a build (ExploreThemes.forcesRare == false). Listed first as the primary seed.
            "wild", "wild_large", "huge_wild",
            "forest", "forest_large", "rocky", "rocky_large", "desert", "desert_large",
            "mushroom", "mushroom_large", "frozen", "frozen_large", "meadow", "meadow_large",
            "badlands", "badlands_large", "ancient", "ancient_large", "lush", "lush_large",
            "aquatic", "aquatic_large",
            // The Explore Skyseed — one ADAPTIVE seed that grows the local biome's island and forces a rare structure
            // onto it (see ExploreThemes / IslandSeedEntity). Its item theme is the skyseed:explore sentinel; the
            // explore.json theme backs it as the fallback for unmapped biomes. Full seed onboarding like any other.
            "explore",
            // The Large / Huge Explore Skyseeds — the same adaptive idea at the _large and huge_ tiers, where the bigger
            // (and most Iron's) structures live, so the exploration seed can reach buildings a small isle can't host.
            "explore_large", "huge_explore",
            // (Pale Garden is no longer a dedicated seed — it's a pale_garden biome override on the forest/forest_large/
            // huge_forest seeds, with the Creaking folded in; the pale content ships to both nodes, inert on 1.21.1.)
            "huge_forest", "huge_aquatic", "huge_rocky", "huge_desert", "huge_mushroom", "huge_frozen",
            "huge_meadow", "huge_badlands", "huge_ancient", "huge_lush",
            "ladder_small", "ladder_large",
            // The Nether Wild Skyseed (SKYNETHERENDBIOMEPLAN §9b) — the adaptive Nether starter, leading the Nether
            // group like Wild leads the overworld one. Carries the skyseed:wild_nether / wild_nether_large sentinel
            // (ExploreThemes), resolved to the local Nether biome's dedicated nether_* seed at germination; no huge
            // tier, no forced build (~5% roll on the resolved theme). Registered normally (recipe/tag/guide/advancements).
            "wild_nether", "wild_nether_large",
            "nether_rocky", "nether_rocky_large", "nether_lava", "nether_lava_large", "nether_forest", "nether_forest_large",
            "nether_soul", "nether_soul_large", "nether_basalt", "nether_basalt_large", "nether_fortress", "bastion",
            "piglin_trading_post", "wither_arena",
            "hamlet", "trade_post", "village_center",
            "pasture", "poultry", "wool_farm", "stable", "aquarium",
            "dungeon", "dungeon_large", "ruined_portal", "desert_temple", "jungle_temple", "witch_hut", "outpost", "trial_chamber",
            "woodland_mansion", "ocean_monument", "end_portal", "return_portal", "chorus_forest", "end_city",
            "dragon_trophy");

    /**
     * Theme ids registered as seed items. The Meteorite Skyseed family is a Skyseed↔AE2 <b>compat</b> feature
     * (METEORPLAN Phase 2) — appended only when AE2 is installed ({@link Ae2Compat#LOADED}), so without AE2 the seed
     * items simply don't exist (not craftable, not in the creative tab, skipped by the seed-coverage gametest). The
     * meteorite <em>theme</em> JSON still ships (harmless dead data; {@code MeteorPlacer} skips its AE2 blocks).
     */
    public static final List<String> SEED_THEMES = Ae2Compat.LOADED
            ? java.util.stream.Stream.concat(BASE_SEED_THEMES.stream(),
                    java.util.stream.Stream.of("meteorite", "meteorite_large", "huge_meteorite")).toList()
            : BASE_SEED_THEMES;

    /** theme id → its seed item, in {@link #SEED_THEMES} order. */
    public static final Map<String, DeferredItem<IslandSeedItem>> SEEDS = new LinkedHashMap<>();

    /**
     * End-chapter crafting components (the Phase-1 collect-a-thon, see PLANOFPLANS.md): the Portal Frame Shard, the
     * eight structure relics, and the four portal edges. Plain items (not seeds) that combine — shard + 2 relics → an
     * edge, four edges → the End Portal Seed. No {@code skyseeds} tag (they aren't seeds).
     */
    public static final List<String> END_PORTAL_PARTS = List.of(
            "portal_frame_shard",
            "mansion_relic", "monument_relic", "desert_relic", "jungle_relic",
            "trial_relic", "outpost_relic", "fortress_relic", "bastion_relic",
            "grand_edge", "temple_edge", "camp_edge", "nether_edge");

    /** part id → its item, in {@link #END_PORTAL_PARTS} order. */
    public static final Map<String, DeferredItem<Item>> PARTS = new LinkedHashMap<>();

    static {
        registerSeeds(SEED_THEMES, SEEDS);
        for (final String part : END_PORTAL_PARTS) {
            // 26.1.2 registerItem takes a Supplier/UnaryOperator<Item.Properties> (or none) rather than an instance.
            //? if >=26.1.2 {
            /*PARTS.put(part, ITEMS.registerItem(part, Item::new));*/
            //?} else {
            PARTS.put(part, ITEMS.registerItem(part, Item::new, new Item.Properties()));
            //?}
        }
    }

    /** The debug seed: one item with a menu, for testing every island, biome and building. No recipe, tag or guide page. */
    //? if >=26.1.2 {
    /*public static final DeferredItem<DebugSeedItem> DEBUG_SEED = ITEMS.registerItem("debug_skyseed",
            DebugSeedItem::new, () -> new Item.Properties().stacksTo(16));*/
    //?} else {
    public static final DeferredItem<DebugSeedItem> DEBUG_SEED = ITEMS.registerItem("debug_skyseed",
            DebugSeedItem::new, new Item.Properties().stacksTo(16));
    //?}

    static {
        // Up to 0.232.0 every biome and building had a debug seed of its own. In a world that still has some, they turn
        // into the one above, with nothing chosen yet.
        Stream.concat(Stream.of("debug_streets"), ThemeScanner.scan().stream().map(ThemeScanner.DebugSeedSpec::id))
                .forEach(old -> ITEMS.addAlias(Ids.mod(old + "_skyseed"), DEBUG_SEED.getId()));
    }

    /** The seed whose picture stands for the island {@code theme}. */
    public static Item seedOf(Id theme) {
        final DeferredItem<IslandSeedItem> seed = SEEDS.get(theme.path());
        return seed == null ? DEBUG_SEED.get() : seed.get();
    }

    private static void registerSeeds(List<String> themes, Map<String, DeferredItem<IslandSeedItem>> into) {
        for (String theme : themes) {
            final Id themeId = Id.of(Ids.mod(theme).toString());
            //? if >=26.1.2 {
            /*into.put(theme, ITEMS.registerItem(theme + "_skyseed",
                    props -> new IslandSeedItem(props, themeId), () -> new Item.Properties().stacksTo(16)));*/
            //?} else {
            into.put(theme, ITEMS.registerItem(theme + "_skyseed",
                    props -> new IslandSeedItem(props, themeId), new Item.Properties().stacksTo(16)));
            //?}
        }
    }

    /** The canonical seed — the creative-tab icon and the fallback display item for a themeless thrown entity. The
     *  Forest Skyseed is the mod's visual face; the adaptive Wild Skyseed remains the starter you actually craft. */
    public static final DeferredItem<IslandSeedItem> DEFAULT_SEED = SEEDS.get("forest");

    /** Every Skyseed item — the guide recipe accepts any one of these; add-on seeds should join this tag. */
    public static final TagKey<Item> SKYSEEDS =
            TagKey.create(Registries.ITEM, Ids.mod("skyseeds"));

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
