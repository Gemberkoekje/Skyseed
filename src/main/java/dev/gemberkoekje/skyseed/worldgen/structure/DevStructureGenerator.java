package dev.gemberkoekje.skyseed.worldgen.structure;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Dev-only: writes Skyseed's code-authored building templates (Hamlet/Trade Post/Village Center) into the source
 * {@code data/skyseed/structure/} tree on startup, so they are committed and shipped as real {@code .nbt}.
 * Never runs in production (the templates load from the jar there) and never overwrites an existing file,
 * so a structure-block-authored replacement is safe. Registered on the mod event bus in {@link Skyseed}.
 */
public final class DevStructureGenerator {
    private DevStructureGenerator() {}

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        // 26.1.2 turned FMLEnvironment.production (a field) into FMLEnvironment.isProduction() (a method).
        //? if >=26.1.2 {
        /*if (FMLEnvironment.isProduction()) {
            return;
        }*/
        //?} else {
        if (FMLEnvironment.production) {
            return;
        }
        //?}
        try {
            // build.gradle passes the repo-root structure dir as a system property — needed under Stonecutter, where
            // the run executes in the per-version node and a user.dir guess would write to the node's throwaway src
            // copy. Fall back to the old "run/ is a sibling of src/" guess for a plain run without the property.
            final String override = System.getProperty("skyseed.structureDir");
            final Path base = (override != null && !override.isBlank())
                    ? Path.of(override)
                    : Path.of(System.getProperty("user.dir"))
                            .resolveSibling("src").resolve("main/resources/data/skyseed/structure");
            generateInto(base);
        } catch (Exception e) {
            Skyseed.LOGGER.warn("[skyseed] dev structure template generation skipped: {}", e.toString());
        }
    }

    /**
     * Writes every template that {@code base} doesn't have yet. The gametest {@code structureFilesMatchTheirCode} runs this
     * into an empty folder, to see whether the committed files still are what the code makes.
     *
     * @param base the {@code data/skyseed/structure} folder to write to
     * @throws IOException if a file can't be written
     */
    public static void generateInto(Path base) throws IOException {
        HamletTemplates.generateInto(base.resolve("hamlet"));
        TradePostTemplates.generateInto(base.resolve("trade_post"), TradePostTemplates.PLAINS);
        TradePostTemplates.generateInto(base.resolve("trade_post_desert"), TradePostTemplates.DESERT);
        TradePostTemplates.generateInto(base.resolve("trade_post_savanna"), TradePostTemplates.SAVANNA);
        TradePostTemplates.generateInto(base.resolve("trade_post_spruce"), TradePostTemplates.SPRUCE);
        // BWG-styled villages (BWGVILLAGEPLAN) — our jigsaw set in BWG's block palettes; inert without BWG.
        BwgVillageTemplates.generateInto(base.resolve("village_skyris"), BwgVillageTemplates.SKYRIS);
        BwgVillageTemplates.generateInto(base.resolve("village_forgotten"), BwgVillageTemplates.FORGOTTEN);
        BwgVillageTemplates.generateInto(base.resolve("village_pumpkin_patch"), BwgVillageTemplates.PUMPKIN_PATCH);
        BwgVillageTemplates.generateInto(base.resolve("village_red_rock"), BwgVillageTemplates.RED_ROCK);
        BwgVillageTemplates.generateInto(base.resolve("village_salem"), BwgVillageTemplates.SALEM);
        BwgVillageTemplates.generateInto(base.resolve("village_swamp"), BwgVillageTemplates.SWAMP);
        VillageCenterTemplates.generateInto(base.resolve("village_center"));
        AnimalTemplates.generateInto(base.resolve("animal"));
        DungeonTemplates.generateInto(base.resolve("dungeon"));
        DungeonComplexTemplates.generateInto(base.resolve("dungeon_complex")); // SKYDUNGEONPLAN Part A — sprawling dungeon
        MineshaftTemplates.generateInto(base); // SKYDUNGEONPLAN Part B/Phase 4 — abandoned mineshaft (oak + dark-oak mesa)
        RuinedPortalTemplates.generateInto(base.resolve("ruined_portal"));
        NetherFortressTemplates.generateInto(base.resolve("nether_fortress"));
        BastionTemplates.generateInto(base.resolve("bastion"));
        DebugStreetTemplates.generateInto(base.resolve("debug_streets")); // SKYJIGSAWPLAN Phase 0 spike
        PiglinTradingPostTemplates.generateInto(base.resolve("piglin_trading_post"));
        WitherArenaTemplates.generateInto(base.resolve("wither_arena"));
        DesertTempleTemplates.generateInto(base.resolve("desert_temple"));
        JungleTempleTemplates.generateInto(base.resolve("jungle_temple"));
        WitchHutTemplates.generateInto(base.resolve("witch_hut"));
        OutpostTemplates.generateInto(base.resolve("outpost"));
        TrailRuinsTemplates.generateInto(base.resolve("trail_ruins"));
        TrialChamberTemplates.generateInto(base.resolve("trial_chamber"));
        WoodlandMansionTemplates.generateInto(base.resolve("woodland_mansion"));
        OceanMonumentTemplates.generateInto(base.resolve("ocean_monument"));
        AncientCityTemplates.generateInto(base.resolve("ancient_city")); // SKYHUGEPLAN §3 — huge Ancient's deep-dark ruin
        PortalChamberTemplates.generateInto(base.resolve("end_portal")); // SKYENDPLAN Phase 1
        ReturnPortalTemplates.generateInto(base.resolve("return_portal")); // SKYENDPLAN — the way home
        EndCityTemplates.generateInto(base.resolve("end_city")); // SKYENDPLAN Phase 3 — the flagship
        DragonTrophyTemplates.generateInto(base.resolve("dragon_trophy")); // SKYENDPLAN Phase 6 — the capstone trophy
        RareStructureTemplates.generateInto(base);
        GrandChapelTemplates.generateInto(base); // EPICSTRUCTUREPLAN batch A — the large Ruined Chapel
        CommonRuinsTemplates.generateInto(base); // VARIETYSTRUCTUREPLAN Band 1 — common vanilla surprise ruins
        CreateRuinsTemplates.generateInto(base);  // VARIETYSTRUCTUREPLAN Band 2 — Create-gated rare surprise ruins
        IeRuinsTemplates.generateInto(base);      // VARIETYSTRUCTUREPLAN Band 2 — Immersive Engineering-gated rare ruins
        AeRuinsTemplates.generateInto(base);      // VARIETYSTRUCTUREPLAN Band 2 — Applied Energistics 2-gated rare ruin
        IronsRuinsTemplates.generateInto(base);   // VARIETYSTRUCTUREPLAN Band 2 — Iron's Spells-gated wizard builds
        MysticalRuinsTemplates.generateInto(base); // VARIETYSTRUCTUREPLAN Band 2 — Mystical Agriculture-gated essence plot
        FarmersRuinsTemplates.generateInto(base);  // VARIETYSTRUCTUREPLAN Band 2 — Farmer's Delight-gated cook's homestead
        MultiModRuinsTemplates.generateInto(base);  // VARIETYSTRUCTUREPLAN Band 3 — multi-mod epic set-pieces
        GrandWorkshopTemplates.generateInto(base); // EPICSTRUCTUREPLAN batch B — the large Magitech Workshop
        GrandFarmTemplates.generateInto(base);     // EPICSTRUCTUREPLAN batch B — the large Essence Farm
        GrandDepotTemplates.generateInto(base);    // EPICSTRUCTUREPLAN batch B — the large Sky-Freight Depot
        GrandSubstationTemplates.generateInto(base); // EPICSTRUCTUREPLAN batch C — the large Substation
        GrandDistilleryTemplates.generateInto(base); // EPICSTRUCTUREPLAN batch C — the large Distillery

        FrozenWarrenTemplates.generateInto(base.resolve("frozen_warren")); // IRONSTRUCTUREREBUILDPLAN §Den — Ice Spider Den rebuild
        WarBarrowTemplates.generateInto(base.resolve("war_barrow"));       // IRONSTRUCTUREREBUILDPLAN §Battleground — Ancient Battleground rebuild
        CitadelTemplates.generateInto(base.resolve("citadel"));            // IRONSTRUCTUREREBUILDPLAN §Citadel — Citadel rebuild (Mage's Sanctum)
        CatacombsTemplates.generateInto(base.resolve("catacombs"));         // IRONSCONTENTGAPPLAN §Catacombs — grand crypt + Dead King
        FindTemplates.generateInto(base.resolve("find")); // SURPRISEPLAN part A — small things to come across
        LivingFindTemplates.generateInto(base.resolve("find"));
        PastimeFindTemplates.generateInto(base.resolve("find")); // a picnic, a telescope, a game, music, a workbench
        HomelyFindTemplates.generateInto(base.resolve("find")); // firewood, a signpost, pots, a grave, a kite
        QuietFindTemplates.generateInto(base.resolve("find")); // a fallen column, half a wall, a seesaw, a rope ladder
        ForestFindTemplates.generateInto(base.resolve("find")); // a swing, a stump, a hut in a tree, a den, a fox on its log
        MeadowFindTemplates.generateInto(base.resolve("find")); // hay, a scarecrow, a row of hives, a shepherd, a maze
        writeGameTestRegion(base.resolve("gametest").resolve("region.nbt"));
        writeBigGameTestRegion(base.resolve("gametest").resolve("big_region.nbt"));
    }

    /** An empty 16×24×16 box (stone floor + air) used as the test region for {@code SkyseedGameTests}. */
    private static void writeGameTestRegion(Path file) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final BlockState stone = Blocks.STONE.defaultBlockState();
        final BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                m.put(new BlockPos(x, 0, z), stone);
                for (int y = 1; y < 24; y++) {
                    m.put(new BlockPos(x, y, z), air);
                }
            }
        }
        StructureWriter.write(m, file);
        Skyseed.LOGGER.info("[skyseed] generated gametest region template");
    }

    /** A 48×24×48 solid-dirt platform (3 deep) + air, for assembling sprawling jigsaw structures in a gametest. */
    private static void writeBigGameTestRegion(Path file) throws IOException {
        if (Files.exists(file)) {
            return;
        }
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final BlockState dirt = Blocks.DIRT.defaultBlockState();
        final BlockState air = Blocks.AIR.defaultBlockState();
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 0; y <= 2; y++) {
                    m.put(new BlockPos(x, y, z), dirt);
                }
                for (int y = 3; y < 24; y++) {
                    m.put(new BlockPos(x, y, z), air);
                }
            }
        }
        StructureWriter.write(m, file);
        Skyseed.LOGGER.info("[skyseed] generated big gametest region template");
    }
}
