package dev.gemberkoekje.skyseed.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.command.SkyseedCommands;
import dev.gemberkoekje.skyseed.entity.IslandSeedEntity;
import dev.gemberkoekje.skyseed.item.SkyseedGuide;
import dev.gemberkoekje.skyseed.registry.ModEntities;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandGrowth;
import dev.gemberkoekje.skyseed.worldgen.IslandPlacement;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.StartIsland;
import dev.gemberkoekje.skyseed.worldgen.TwinPlacer;
import dev.gemberkoekje.skyseed.worldgen.structure.PathSurfacer;
import dev.gemberkoekje.skyseed.worldgen.theme.AnimalPack;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.ThemeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import dev.gemberkoekje.skyseed.worldgen.theme.TreeEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.Set;

/**
 * Behavioural guard rail for the generation + structure pipeline (see {@code PLANOFPLANS.md}). These run on the
 * {@code gameTestServer} run (or {@code /test runall}) with a live server, so {@link IslandGenerator#planIsland}
 * has the registry + biome access it needs. They assert invariants — not exact byte output — so they survive
 * refactors (the {@code IslandGenerator} split, the structure-template de-duplication) while still catching a
 * real regression (no blocks, lost determinism, a structure that lost its spawner/cage/vault).
 *
 * <p>All tests use the empty {@code skyseed:gametest/region} template (16×24×16, emitted by
 * {@link dev.gemberkoekje.skyseed.worldgen.structure.DevStructureGenerator} at dev time).
 */
@GameTestHolder(Skyseed.MODID)
@PrefixGameTestTemplate(false)
public final class SkyseedGameTests {
    private SkyseedGameTests() {}

    // The @GameTestHolder namespace (skyseed) is prepended automatically → skyseed:gametest/region.
    private static final String REGION = "gametest/region";
    private static final String BIG_REGION = "gametest/big_region";

    private static ResourceLocation skyseed(String path) {
        return ResourceLocation.fromNamespaceAndPath(Skyseed.MODID, path);
    }

    private static IslandTheme theme(ServerLevel level, String name) {
        final IslandTheme t = level.registryAccess().registryOrThrow(SkyseedRegistries.THEME).get(skyseed(name));
        if (t == null) {
            throw new IllegalStateException("theme '" + name + "' is not loaded");
        }
        return t;
    }

    /** The first resolved biome_override band whose {@code biomes} list contains {@code biomeId}, or null. */
    private static BiomeOverride bandFor(IslandTheme theme, String biomeId) {
        for (BiomeOverride b : theme.biomeOverrides()) {
            if (b.biomes().contains(biomeId)) {
                return b;
            }
        }
        return null;
    }

    /** The id ("namespace:path") of the first tree feature on the first variant of {@code band}, or null if none. */
    private static String firstTreeFeature(BiomeOverride band) {
        if (band == null || band.variants().isEmpty()) {
            return null;
        }
        for (Variant v : band.variants().get()) {
            for (TreeEntry t : v.decoration().trees()) {
                return t.feature().namespace() + ":" + t.feature().path();
            }
        }
        return null;
    }

    /** True if any variant of {@code band} places at least one ground block in the {@code namespace} (e.g. a BWG
     *  millable flower). Uses {@code var} for the ground entry to avoid a GroundEntry import. */
    private static boolean groundHasNamespace(BiomeOverride band, String namespace) {
        if (band == null || band.variants().isEmpty()) {
            return false;
        }
        for (Variant v : band.variants().get()) {
            for (var g : v.decoration().ground()) {
                if (namespace.equals(g.block().namespace())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True if any TOP-LEVEL variant of {@code theme} places a ground block in {@code namespace} (e.g. an FD wild crop
     *  appended to a theme that has no matching biome band, like Meadow/Desert). */
    private static boolean topGroundHasNamespace(IslandTheme theme, String namespace) {
        for (Variant v : theme.variants()) {
            for (var g : v.decoration().ground()) {
                if (namespace.equals(g.block().namespace())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Plan an island for {@code themeName} around the test region, with a fixed seed for reproducibility. */
    private static IslandPlan plan(GameTestHelper helper, String themeName, long seed) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        return IslandGenerator.planIsland(level, center, theme(level, themeName),
                level.getBiome(center), RandomSource.create(seed));
    }

    // --- generation invariants (guard the IslandGenerator split) ---

    @GameTest(template = REGION)
    public static void islandGeneratesBlocks(GameTestHelper helper) {
        final IslandPlan p = plan(helper, "rocky", 1L);
        helper.assertTrue(!p.blocks().isEmpty(), "planIsland produced no blocks for 'rocky'");
        helper.assertTrue(p.blocks().size() > 100, "a rocky island should be more than 100 blocks");
        helper.succeed();
    }

    /** The Skyfarer's Almanac tracks whichever optional guide backend is installed: with Modonomicon/Patchouli present
     *  (the default run) {@link SkyseedGuide#book()} hands out the rich illustrated book; with none installed (the
     *  {@code -PnoOptionalDeps} stand-alone run) it must degrade to the plain vanilla written book — the "works with no
     *  optional mod" no-op contract. Keyed only on {@code SkyseedGuide.book()} + vanilla {@link Items} so this test never
     *  links a backend class directly, staying load-safe when the backend is off the classpath. Runs in BOTH modes and
     *  asserts the matching side, so the with- and without-backend paths are each covered exactly once per run. */
    @GameTest(template = REGION)
    public static void guideBookMatchesInstalledBackends(GameTestHelper helper) {
        final boolean anyBackend = ModList.get().isLoaded("modonomicon") || ModList.get().isLoaded("patchouli");
        final ItemStack book = SkyseedGuide.book();
        helper.assertTrue(!book.isEmpty(), "SkyseedGuide.book() must always hand out a book");
        if (anyBackend) {
            helper.assertTrue(!book.is(Items.WRITTEN_BOOK),
                    "with a guide backend installed the Almanac should be the rich book, not the vanilla written book");
        } else {
            helper.assertTrue(book.is(Items.WRITTEN_BOOK),
                    "with no guide backend installed the Almanac must degrade to the vanilla written book (stand-alone no-op path)");
        }
        helper.succeed();
    }

    /** Theme-override merge: a patch appends to list fields and an empty patch is a strict no-op (golden-master safety). */
    @GameTest(template = REGION)
    public static void themeOverrideMergesOntoBase(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme base = theme(level, "rocky");
        final int baseOres = base.ores().size();

        // Decoded from JSON (also exercises the flattened ThemeOverride codec): appends one ore, touching nothing else.
        final String json = "{\"target\":\"skyseed:rocky\",\"ores\":[{\"block\":\"minecraft:diamond_ore\","
                + "\"chance\":0.5,\"count\":{\"min\":1,\"max\":2},\"vein_size\":{\"min\":1,\"max\":2},\"depth\":\"core\"}]}";
        final ThemeOverride ov = ThemeOverride.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
        helper.assertTrue(ov.target().equals(Id.of("skyseed:rocky")), "override target mis-parsed");

        final IslandTheme merged = ov.applyTo(base);
        helper.assertTrue(merged.ores().size() == baseOres + 1, "override should append exactly one ore");
        helper.assertTrue(merged.mobs() == base.mobs(), "untouched lists should stay the same reference");

        // An empty patch (only a target) must be a strict no-op — this is what keeps the golden master byte-identical.
        final ThemeOverride empty = ThemeOverride.CODEC
                .parse(JsonOps.INSTANCE, JsonParser.parseString("{\"target\":\"skyseed:rocky\"}")).getOrThrow();
        helper.assertTrue(empty.applyTo(base).equals(base), "an empty override must leave the theme unchanged");

        helper.succeed();
    }

    /** STRUCTURELONGTAILPLAN #26 — the aspen-manor override: the woodland-mansion seed's resolved biome_overrides gain a
     *  biomeswevegone:aspen_boreal band whose jigsaw builds skyseed:aspen_manor/start (BWG's own manor, both designs),
     *  replacing the vanilla dark-oak mansion + swapping the decoration to BWG aspen trees. Inert without BWG: the band
     *  never matches (aspen_boreal can't exist), so the base mansion grows byte-identical. */
    @GameTest(template = REGION)
    public static void aspenManorOverrideTargetsWoodlandMansion(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:woodland_mansion"));
        helper.assertTrue(resolved != null, "woodland_mansion must resolve");
        final BiomeOverride aspen = bandFor(resolved, "biomeswevegone:aspen_boreal");
        helper.assertTrue(aspen != null, "woodland_mansion should gain a biomeswevegone:aspen_boreal band (the aspen manor)");
        helper.assertTrue(aspen.jigsaw().isPresent()
                        && aspen.jigsaw().get().pool().value().equals("skyseed:aspen_manor/start"),
                "the aspen_boreal band must build skyseed:aspen_manor/start");
        helper.assertTrue("biomeswevegone:aspen_trees".equals(firstTreeFeature(aspen)),
                "the aspen manor band should decorate with biomeswevegone:aspen_trees");
        helper.succeed();
    }

    /** STRUCTURELONGTAILPLAN #27 — the bog-trial override: the trial-chamber seed's resolved biome_overrides gain a
     *  biomeswevegone:pale_bog band whose jigsaw builds BWG's own biomeswevegone:bog_trial, seated at sink 1 (the
     *  throw-test tune), replacing the Skyseed deep warren. Inert without BWG: the band never matches. */
    @GameTest(template = REGION)
    public static void bogTrialOverrideTargetsTrialChamber(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:trial_chamber"));
        helper.assertTrue(resolved != null, "trial_chamber must resolve");
        final BiomeOverride bog = bandFor(resolved, "biomeswevegone:pale_bog");
        helper.assertTrue(bog != null, "trial_chamber should gain a biomeswevegone:pale_bog band (the bog trial)");
        helper.assertTrue(bog.jigsaw().isPresent()
                        && bog.jigsaw().get().pool().value().equals("biomeswevegone:bog_trial"),
                "the pale_bog band must build biomeswevegone:bog_trial");
        helper.assertTrue(bog.jigsaw().get().sink() == 1, "the bog trial must seat at sink 1 (throw-test tune)");
        helper.succeed();
    }

    /** STRUCTURELONGTAILPLAN #49 — the prairie-house override: the hamlet seed's resolved biome_overrides gain a
     *  biomeswevegone:prairie band whose jigsaw builds skyseed:prairie_house/start (BWG's own farmhouse, intact/abandoned)
     *  in place of a hamlet, with a shape override enlarging the small hamlet island. Inert without BWG. */
    @GameTest(template = REGION)
    public static void prairieHouseOverrideTargetsHamlet(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:hamlet"));
        helper.assertTrue(resolved != null, "hamlet must resolve");
        final BiomeOverride prairie = bandFor(resolved, "biomeswevegone:prairie");
        helper.assertTrue(prairie != null, "hamlet should gain a biomeswevegone:prairie band (the prairie house)");
        helper.assertTrue(prairie.jigsaw().isPresent()
                        && prairie.jigsaw().get().pool().value().equals("skyseed:prairie_house/start"),
                "the prairie band must build skyseed:prairie_house/start");
        helper.assertTrue(prairie.shape().isPresent(),
                "the prairie band should enlarge the small hamlet island to host the 15×16 house");
        helper.succeed();
    }

    /** The shipped first-party Create compat datapack: rocky's resolved ores gain create:zinc_ore (inert without Create). */
    @GameTest(template = REGION)
    public static void createZincCompatTargetsRocky(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme baseRocky = theme(level, "rocky");
        final IslandTheme resolved = Themes.resolve(level.registryAccess(), Id.of("skyseed:rocky"));
        helper.assertTrue(resolved != null, "rocky must resolve");
        helper.assertTrue(resolved.ores().size() > baseRocky.ores().size(),
                "the shipped create_rocky theme_override should add an ore to rocky");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("create:zinc_ore")),
                "rocky's resolved ores should include create:zinc_ore");
        helper.succeed();
    }

    /** Band-merge: the deep-band patch selector-matches rocky's max_y:8 band, so resolved rocky's deep band gains deepslate zinc. */
    @GameTest(template = REGION)
    public static void createZincReachesRockyDeepBand(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:rocky"));
        helper.assertTrue(resolved != null, "rocky must resolve");
        final var deepBand = resolved.biomeOverrides().stream()
                .filter(b -> b.maxY().equals(java.util.Optional.of(8)) && b.biomes().isEmpty() && b.minY().isEmpty())
                .findFirst();
        helper.assertTrue(deepBand.isPresent(), "rocky should keep its single max_y=8 deep band (merged, not duplicated)");
        helper.assertTrue(deepBand.get().ores().isPresent() && deepBand.get().ores().get().stream()
                        .anyMatch(o -> o.block().value().equals("create:deepslate_zinc_ore")),
                "the deep band should include create:deepslate_zinc_ore after the selector band-merge");
        helper.succeed();
    }

    /** The "actually placed" counterpart to {@link #createZincCompatTargetsRocky} (which only checks the id is in the
     *  resolved ore LIST). With Create installed — the opt-in {@code ./gradlew :1.21.1:runGameTestServer -PwithCreate}
     *  run / the create-integration CI job — the shipped create_rocky override's {@code create:zinc_ore} resolves to
     *  Create's REAL block and OrePlanner grows it into the core, so a planned rocky island contains an actual placed
     *  Create zinc-ore {@link net.minecraft.world.level.block.state.BlockState} — create:deepslate_zinc_ore at the
     *  gametest region's deepslate depth (Y≈-60, where rocky's max_y:8 deep band is active), or create:zinc_ore in a
     *  shallower core. Chance 0.80–0.90 per island, so scanning 12 seeds makes a miss astronomically unlikely. Self-skips when Create isn't
     *  loaded (the default/CI run), since {@code @GameTest} methods are always discovered — there the positive assertion
     *  can't hold and {@link #createZincIsInertWithoutCreate} covers the absent case instead. */
    @GameTest(template = REGION)
    public static void createZincOreActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("create")) {
            helper.succeed(); // only meaningful under -PwithCreate; a deliberate no-op in the normal run
            return;
        }
        final ServerLevel level = helper.getLevel();
        final IslandTheme rocky = Themes.resolve(level.registryAccess(), Id.of("skyseed:rocky"));
        helper.assertTrue(rocky != null, "rocky must resolve");
        boolean placedRealZinc = false;
        for (long seed = 1; seed <= 12 && !placedRealZinc; seed++) {
            final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
            final IslandPlan p = IslandGenerator.planIsland(level, center, rocky, level.getBiome(center),
                    RandomSource.create(seed));
            for (IslandPlan.BlockPlacement bp : p.blocks()) {
                // The gametest region sits at deepslate depth (Y≈-60), so rocky's max_y:8 deep band is active and the
                // shipped create_rocky override supplies create:deepslate_zinc_ore there; a shallower core would carry
                // the top-level create:zinc_ore. Match any create:*zinc* ore block so either variant counts (and a Create
                // id rename can't silently break the test) — the point is that a REAL Create block was placed.
                final String id = Lookup.blockId(bp.state().getBlock());
                if (id != null && id.startsWith("create:") && id.contains("zinc")) {
                    placedRealZinc = true;
                    break;
                }
            }
        }
        helper.assertTrue(placedRealZinc,
                "with Create installed a rocky island must place a REAL Create zinc ore block (not just list the id)");
        helper.succeed();
    }

    /** The other half of {@link #createZincOreActuallyPlaces}, verifiable in the normal run: with Create ABSENT,
     *  {@code create:zinc_ore} is an unregistered block, so OrePlanner skips it (before any RNG) and no such
     *  block is ever placed — the "inert without the mod, no fake block" contract. The resolved ore LIST still carries
     *  the id ({@link #createZincCompatTargetsRocky}), proving the skip happens at placement, not at data resolution.
     *  Self-skips under {@code -PwithCreate}, where {@link #createZincOreActuallyPlaces} asserts the positive side. */
    @GameTest(template = REGION)
    public static void createZincIsInertWithoutCreate(GameTestHelper helper) {
        if (ModList.get().isLoaded("create")) {
            helper.succeed(); // with Create present, createZincOreActuallyPlaces owns the assertion
            return;
        }
        helper.assertTrue(!Lookup.hasBlock(Id.of("create:zinc_ore")),
                "test premise: without Create, create:zinc_ore must be an unregistered block");
        final ServerLevel level = helper.getLevel();
        final IslandTheme rocky = Themes.resolve(level.registryAccess(), Id.of("skyseed:rocky"));
        helper.assertTrue(rocky != null, "rocky must resolve");
        for (long seed = 1; seed <= 4; seed++) {
            final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
            final IslandPlan p = IslandGenerator.planIsland(level, center, rocky, level.getBiome(center),
                    RandomSource.create(seed));
            for (IslandPlan.BlockPlacement bp : p.blocks()) {
                final String id = Lookup.blockId(bp.state().getBlock());
                helper.assertTrue(id == null || !(id.startsWith("create:") && id.contains("zinc")),
                        "without Create, no Create zinc ore block should be placed (OrePlanner skips the unknown id)");
            }
        }
        helper.succeed();
    }

    // --- "Actually placed" integration tests for optional-mod blocks (MODPLACEMENTTESTPLAN.md). Each loads the REAL mod
    //     under the matching -Pwith<Mod> profile (1.21.1 only) and asserts a real mod block LANDS in a generated island —
    //     as opposed to the id merely being in the resolved data (the *CompatTargets*/*Reaches* tests above). Each
    //     self-skips when its mod is absent (the normal/CI run), since @GameTest methods are always discovered. Create
    //     has its own pair (createZincOreActuallyPlaces / createZincIsInertWithoutCreate) above. ---

    /** Mining-island themes whose overrides add modded ORES (Create/IE/MA/AE2/Iron's/Quark). */
    private static final String[] MINING_THEMES = {
            "skyseed:rocky", "skyseed:rocky_large", "skyseed:huge_rocky",
            "skyseed:ancient", "skyseed:ancient_large", "skyseed:huge_ancient", "skyseed:lush",
    };
    /** Surface themes whose overrides add modded ground DECORATIONS (Farmer's Delight crops, BWG flowers). */
    private static final String[] SURFACE_THEMES = {
            "skyseed:forest", "skyseed:forest_large", "skyseed:huge_forest",
            "skyseed:meadow", "skyseed:aquatic", "skyseed:lush", "skyseed:mushroom",
    };

    /** Scan planned islands of the given RESOLVED themes for a placed block in {@code namespace} — the "a REAL mod block
     *  landed" check (vs. the id merely being in the resolved data). Plans at TWO centres — a high one (where a theme's
     *  top-level ores apply) and the deep gametest centre (Y≈-60, where the max_y:8 deepslate band applies) — over
     *  {@code seeds} seeds each, so it catches the block whichever Y-band/biome carries it. Unknown theme ids are skipped.
     *  Callers gate on {@code ModList.isLoaded} (the mod's blocks must be registered for any of them to resolve). */
    private static boolean placesModBlock(GameTestHelper helper, String[] themeIds, String namespace, int seeds) {
        final ServerLevel level = helper.getLevel();
        final BlockPos[] centers = { new BlockPos(0, 80, 0), helper.absolutePos(new BlockPos(8, 8, 8)) };
        for (final BlockPos center : centers) {
            for (final String themeId : themeIds) {
                final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of(themeId));
                if (theme == null) {
                    continue;
                }
                if (placesModBlock(level, center, theme, level.getBiome(center), namespace, seeds)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** As above, for one theme in one biome. */
    private static boolean placesModBlock(ServerLevel level, BlockPos center, IslandTheme theme,
                                          net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome, String namespace, int seeds) {
        for (long seed = 1; seed <= seeds; seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, center, theme, biome, RandomSource.create(seed));
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                final String id = Lookup.blockId(bp.state().getBlock());
                if (id != null && id.startsWith(namespace + ":")) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Immersive Engineering ores (ore_aluminum/lead/nickel + deepslate variants) land in a mining island. */
    @GameTest(template = REGION)
    public static void immersiveEngineeringOreActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("immersiveengineering")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(placesModBlock(helper, MINING_THEMES, "immersiveengineering", 8),
                "with Immersive Engineering installed, a real immersiveengineering ore block must be placed in a mining island");
        helper.succeed();
    }

    /** Mystical Agriculture ores (inferium/prosperity/soulium + deepslate variants) land in a mining island. */
    @GameTest(template = REGION)
    public static void mysticalAgricultureOreActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("mysticalagriculture")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(placesModBlock(helper, MINING_THEMES, "mysticalagriculture", 8),
                "with Mystical Agriculture installed, a real mysticalagriculture ore block must be placed in a mining island");
        helper.succeed();
    }

    /** Applied Energistics 2 certus quartz lands in a mining island. */
    @GameTest(template = REGION)
    public static void appliedEnergisticsBlockActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("ae2")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(placesModBlock(helper, MINING_THEMES, "ae2", 8),
                "with AE2 installed, a real ae2 block (certus quartz) must be placed in a mining island");
        helper.succeed();
    }

    /** Iron's Spells mithril ore (+ deepslate variant), referenced by the base rocky/ancient themes, lands in a mining island. */
    @GameTest(template = REGION)
    public static void ironsSpellsOreActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("irons_spellbooks")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(placesModBlock(helper, MINING_THEMES, "irons_spellbooks", 8),
                "with Iron's Spells installed, a real irons_spellbooks mithril ore block must be placed in a mining island");
        helper.succeed();
    }

    /** Quark stones/geodes (limestone/jasper/shale/corundum/myalite) land in a mining island. */
    @GameTest(template = REGION)
    public static void quarkBlockActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("quark")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(placesModBlock(helper, MINING_THEMES, "quark", 8),
                "with Quark installed, a real quark block (stone/geode) must be placed in a mining island");
        helper.succeed();
    }

    /** Farmer's Delight wild crops (a ground decoration) land on a surface tier. */
    @GameTest(template = REGION)
    public static void farmersDelightCropActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("farmersdelight")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(placesModBlock(helper, SURFACE_THEMES, "farmersdelight", 10),
                "with Farmer's Delight installed, a real farmersdelight wild-crop block must be placed on a surface island");
        helper.succeed();
    }

    /** Oh The Biomes We've Gone flowers (a ground decoration) land on a surface tier. They only belong to the mod's own
     *  biomes, so this plans islands there: every band that names one of its plants must really grow one. */
    @GameTest(template = REGION)
    public static void biomesWeveGoneFlowerActuallyPlaces(GameTestHelper helper) {
        if (!ModList.get().isLoaded("biomeswevegone")) {
            helper.succeed();
            return;
        }
        final ServerLevel level = helper.getLevel();
        final java.util.List<String> bare = new java.util.ArrayList<>();
        int bands = 0;
        for (final String themeId : SURFACE_THEMES) {
            final IslandTheme theme = Themes.resolve(level.registryAccess(), Id.of(themeId));
            for (final BiomeOverride band : theme.biomeOverrides()) {
                final String biomeId = band.biomes().stream().filter(b -> b.startsWith("biomeswevegone:")).findFirst().orElse(null);
                if (biomeId == null || !groundHasNamespace(band, "biomeswevegone")) {
                    continue;
                }
                final var biome = Lookup.biomeHolder(level.registryAccess(), Id.of(biomeId));
                helper.assertTrue(biome != null, themeId + " has a band for " + biomeId + ", which isn't in the mod");
                bands++;
                if (!placesModBlock(level, new BlockPos(0, 80, 0), theme, biome, "biomeswevegone", 10)) {
                    bare.add(themeId + " in " + biomeId);
                }
            }
        }
        helper.assertTrue(bands > 0, "no surface theme has a band with plants of BWG");
        helper.assertTrue(bare.isEmpty(), "with BWG installed, these must grow a plant of BWG: " + bare);
        helper.succeed();
    }

    /** SIGNOFFPLAN B3 — the {@code canAbsorb} superset-merge + Part-2 band order on the Rocky tiers. The mod-override
     *  snowy bands (Quark / IE / AE2) list only the vanilla snowy biomes; the base snowy band also folds in
     *  {@code biomeswevegone:howling_peaks}. Each override must MERGE into that superset base band — keeping the base
     *  ores AND gaining the mod ores — not prepend an ore-only shadow band that replaces the base ores (the bug where
     *  frozen-biome Rocky islands lost iron/coal and grew only mod ores). And the deepslate {@code max_y:8} band must
     *  precede the snowy band, so a low throw grows deepslate regardless of biome (Part 2). Inert-safe: the mod ores are
     *  in the resolved list whether or not the mod is present. */
    @GameTest(template = REGION)
    public static void rockySnowyBandsMergeModOresAndDeepslateWins(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        for (final String id : new String[]{"skyseed:rocky", "skyseed:rocky_large", "skyseed:huge_rocky"}) {
            final IslandTheme t = Themes.resolve(level.registryAccess(), Id.of(id));
            helper.assertTrue(t != null, id + " must resolve");
            final java.util.List<BiomeOverride> bands = t.biomeOverrides();
            // The band a snowy throw resolves to is the FIRST one matching snowy_plains — a prepended shadow would win here.
            final int snowyIdx = indexOfBand(bands, b -> b.biomes().contains("minecraft:snowy_plains"));
            helper.assertTrue(snowyIdx >= 0, id + " must have a snowy band");
            final BiomeOverride snowy = bands.get(snowyIdx);
            // It must be the base (superset) band, i.e. it still carries howling_peaks — proves the override merged in
            // rather than prepending a vanilla-only shadow band ahead of it.
            helper.assertTrue(snowy.biomes().contains("biomeswevegone:howling_peaks"),
                    id + ": the resolved snowy band must be the howling_peaks base band, not a prepended override band");
            // Base ores kept (a prepend-clobber would have replaced them with mod-only ores).
            helper.assertTrue(bandCarriesOre(snowy, "minecraft:coal_ore"),
                    id + ": the snowy band must keep its base ores (coal) after the merge");
            // All three mods' ores merged into the same band.
            for (final String ore : new String[]{"quark:limestone", "immersiveengineering:ore_aluminum", "ae2:quartz_block"}) {
                helper.assertTrue(bandCarriesOre(snowy, ore),
                        id + ": the snowy band must carry the merged mod ore " + ore);
            }
            // Part 2: the deepslate max_y:8 band precedes the snowy band (low throw = deepslate, any biome).
            final int deepIdx = indexOfBand(bands, b -> b.maxY().equals(java.util.Optional.of(8)) && b.biomes().isEmpty());
            helper.assertTrue(deepIdx >= 0 && deepIdx < snowyIdx,
                    id + ": the deepslate max_y:8 band must precede the snowy band (SIGNOFFPLAN Part 2)");
        }
        helper.succeed();
    }

    /** The shipped first-party Mystical Agriculture compat datapack: ancient's resolved ores gain MA deepslate inferium/prosperity (inert without MA). */
    @GameTest(template = REGION)
    public static void mysticalAgricultureCompatTargetsAncient(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme baseAncient = theme(level, "ancient");
        final IslandTheme resolved = Themes.resolve(level.registryAccess(), Id.of("skyseed:ancient"));
        helper.assertTrue(resolved != null, "ancient must resolve");
        helper.assertTrue(resolved.ores().size() > baseAncient.ores().size(),
                "the shipped mysticalagriculture_ancient theme_override should add ores to ancient");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("mysticalagriculture:deepslate_prosperity_ore")),
                "ancient's resolved ores should include mysticalagriculture:deepslate_prosperity_ore");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("mysticalagriculture:deepslate_inferium_ore")),
                "ancient's resolved ores should include mysticalagriculture:deepslate_inferium_ore");
        helper.succeed();
    }

    /** First-party Quark compat (QUARKISLANDPLAN #71, Phase 1): rocky's resolved ores gain Quark stone types + a
     *  corundum geode (inert without Quark). */
    @GameTest(template = REGION)
    public static void quarkStonesCompatTargetsRocky(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme baseRocky = theme(level, "rocky");
        final IslandTheme resolved = Themes.resolve(level.registryAccess(), Id.of("skyseed:rocky"));
        helper.assertTrue(resolved != null, "rocky must resolve");
        helper.assertTrue(resolved.ores().size() > baseRocky.ores().size(),
                "the shipped quark_rocky theme_override should add ores to rocky");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("quark:limestone")),
                "rocky's resolved ores should include quark:limestone");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("quark:blue_corundum")),
                "rocky's resolved ores should include the quark:blue_corundum geode");
        helper.succeed();
    }

    /** First-party Quark compat (QUARKISLANDPLAN #71, Phase 1): ancient's resolved ores gain jasper/shale + a corundum
     *  geode on the deepslate-bodied island (inert without Quark). */
    @GameTest(template = REGION)
    public static void quarkStonesCompatTargetsAncient(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme baseAncient = theme(level, "ancient");
        final IslandTheme resolved = Themes.resolve(level.registryAccess(), Id.of("skyseed:ancient"));
        helper.assertTrue(resolved != null, "ancient must resolve");
        helper.assertTrue(resolved.ores().size() > baseAncient.ores().size(),
                "the shipped quark_ancient theme_override should add ores to ancient");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("quark:shale")),
                "ancient's resolved ores should include quark:shale");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("quark:blue_corundum")),
                "ancient's resolved ores should include the quark:blue_corundum geode");
        helper.succeed();
    }

    /** First-party Quark compat (QUARKISLANDPLAN #71 fix): the Quark veins must reach the Y-BANDED ore lists, not just
     *  the top-level. A matched biome_override replaces the ore list (IslandGenerator.eff), so without a same-selector
     *  band patch the stones only appear at rocky Y 8-70 / ancient Y 20-96. Assert the deep bands carry them. */
    @GameTest(template = REGION)
    public static void quarkStonesReachYBands(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        // Checks all THREE tiers (base + large + huge) so the fix is mirrored to _large/huge (per the mirror rule).
        for (final String r : new String[]{"skyseed:rocky", "skyseed:rocky_large", "skyseed:huge_rocky"}) {
            final IslandTheme t = Themes.resolve(level.registryAccess(), Id.of(r));
            helper.assertTrue(t != null, r + " must resolve");
            helper.assertTrue(bandHasOre(t, ov -> ov.maxY().map(y -> y == 8).orElse(false), "quark:limestone"),
                    r + "'s deepslate band (max_y 8) should carry quark:limestone after the #71 fix");
            helper.assertTrue(bandHasOre(t, ov -> ov.minY().map(y -> y == 70).orElse(false), "quark:limestone"),
                    r + "'s high band (min_y 70) should carry quark:limestone after the #71 fix");
        }
        for (final String a : new String[]{"skyseed:ancient", "skyseed:ancient_large", "skyseed:huge_ancient"}) {
            final IslandTheme t = Themes.resolve(level.registryAccess(), Id.of(a));
            helper.assertTrue(t != null, a + " must resolve");
            helper.assertTrue(bandHasOre(t, ov -> ov.maxY().map(y -> y == 20).orElse(false), "quark:shale"),
                    a + "'s deep band (max_y 20) should carry quark:shale after the #71 fix");
        }
        helper.succeed();
    }

    /** True if some overworld (non-dimensioned) band of {@code theme} selected by {@code sel} lists ore {@code id}. */
    private static boolean bandHasOre(IslandTheme theme, java.util.function.Predicate<BiomeOverride> sel, String id) {
        return theme.biomeOverrides().stream()
                .filter(ov -> ov.dimension().isEmpty()).filter(sel)
                .anyMatch(ov -> ov.ores().map(list -> list.stream().anyMatch(o -> o.block().value().equals(id))).orElse(false));
    }

    /** True if {@code band}'s own ore list carries {@code id} (a single-band check, unlike {@link #bandHasOre}). */
    private static boolean bandCarriesOre(BiomeOverride band, String id) {
        return band.ores().map(list -> list.stream().anyMatch(o -> o.block().value().equals(id))).orElse(false);
    }

    /** Index of the first band matching {@code p}, or -1 — mirrors resolution's first-match, so it catches a band that
     *  a prepended shadow would win ahead of. */
    private static int indexOfBand(java.util.List<BiomeOverride> bands, java.util.function.Predicate<BiomeOverride> p) {
        for (int i = 0; i < bands.size(); i++) {
            if (p.test(bands.get(i))) {
                return i;
            }
        }
        return -1;
    }

    /** First-party Quark compat (QUARKISLANDPLAN #71, Phase 2): the blossom bands MERGE into the matching biome band of
     *  every forest tier (append a variant), rather than prepending a shadow band — checked for all 5 blossom biomes ×
     *  3 tiers. A merged band keeps its base variant(s) AND gains the blossom one (size >= 2). Inert without Quark. */
    @GameTest(template = REGION)
    public static void quarkBlossomBandsMergeOntoForestTiers(GameTestHelper helper) {
        final java.util.List<java.util.List<String>> selectors = java.util.List.of(
                java.util.List.of("minecraft:snowy_plains", "minecraft:snowy_taiga", "minecraft:ice_spikes",
                        "minecraft:snowy_slopes", "minecraft:frozen_peaks", "minecraft:jagged_peaks", "minecraft:snowy_beach"),
                java.util.List.of("minecraft:swamp"),
                java.util.List.of("minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow"),
                java.util.List.of("#minecraft:is_savanna"),
                java.util.List.of("minecraft:desert", "#minecraft:is_badlands"));
        for (final String tier : java.util.List.of("forest", "forest_large", "huge_forest")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            for (final java.util.List<String> sel : selectors) {
                final var band = resolved.biomeOverrides().stream().filter(b -> b.biomes().equals(sel)).findFirst();
                helper.assertTrue(band.isPresent() && band.get().variants().isPresent()
                                && band.get().variants().get().size() >= 2,
                        tier + ": band " + sel + " should have merged in the appended blossom variant (not prepended a shadow)");
            }
        }
        helper.succeed();
    }

    /** First-party Farmer's Delight compat (FARMERSDELIGHTPLAN #16): the wild-crop bands MERGE into the matching biome
     *  band of every forest tier (append a variant carrying farmersdelight: ground), rather than prepending a shadow —
     *  checked for all 5 farmable selectors × 3 tiers. A merged band keeps its base variant(s) AND gains the crop one
     *  (size >= 2). Inert without Farmer's Delight (the farmersdelight: ids are skipped at gen time by Lookup.hasBlock). */
    @GameTest(template = REGION)
    public static void farmersDelightCropsMergeOntoForestTiers(GameTestHelper helper) {
        final java.util.List<java.util.List<String>> selectors = java.util.List.of(
                java.util.List.of("#minecraft:is_forest"),
                java.util.List.of("minecraft:birch_forest", "minecraft:old_growth_birch_forest"),
                java.util.List.of("minecraft:flower_forest"),
                java.util.List.of("minecraft:dark_forest"),
                java.util.List.of("#minecraft:is_taiga"),
                java.util.List.of("#minecraft:is_jungle"),
                java.util.List.of("minecraft:plains", "minecraft:sunflower_plains", "minecraft:meadow"),
                java.util.List.of("minecraft:desert", "#minecraft:is_badlands"),
                java.util.List.of("#minecraft:is_beach"),
                java.util.List.of("#minecraft:is_savanna"));
        for (final String tier : java.util.List.of("forest", "forest_large", "huge_forest")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            for (final java.util.List<String> sel : selectors) {
                final var band = resolved.biomeOverrides().stream().filter(b -> b.biomes().equals(sel)).findFirst();
                helper.assertTrue(band.isPresent() && band.get().variants().isPresent()
                                && band.get().variants().get().size() >= 2,
                        tier + ": band " + sel + " should have merged in the appended FD crop variant");
                helper.assertTrue(groundHasNamespace(band.get(), "farmersdelight"),
                        tier + ": band " + sel + " should carry a farmersdelight wild crop after the merge");
            }
        }
        helper.succeed();
    }

    /** First-party Farmer's Delight compat (FARMERSDELIGHTPLAN #16): Meadow has no overworld biome bands, so the veg
     *  patch appends as a TOP-LEVEL variant on every meadow tier. Inert without FD. */
    @GameTest(template = REGION)
    public static void farmersDelightCropsReachMeadowTiers(GameTestHelper helper) {
        for (final String tier : java.util.List.of("meadow", "meadow_large", "huge_meadow")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            helper.assertTrue(topGroundHasNamespace(resolved, "farmersdelight"),
                    tier + ": a top-level variant should carry a farmersdelight wild crop");
        }
        helper.succeed();
    }

    /** First-party Farmer's Delight compat (FARMERSDELIGHTPLAN #16): Desert grows wild tomatoes/beetroots on both the
     *  plain-desert (top-level) and badlands (merged is_badlands band) forms, on every desert tier. Inert without FD. */
    @GameTest(template = REGION)
    public static void farmersDelightCropsReachDesertTiers(GameTestHelper helper) {
        for (final String tier : java.util.List.of("desert", "desert_large", "huge_desert")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            helper.assertTrue(topGroundHasNamespace(resolved, "farmersdelight"),
                    tier + ": a top-level variant should carry a farmersdelight desert crop");
            final var badlands = resolved.biomeOverrides().stream()
                    .filter(b -> b.biomes().equals(java.util.List.of("#minecraft:is_badlands"))).findFirst();
            helper.assertTrue(badlands.isPresent() && groundHasNamespace(badlands.get(), "farmersdelight"),
                    tier + ": the is_badlands band should carry a farmersdelight crop after the merge");
        }
        helper.succeed();
    }

    /** First-party Applied Energistics 2 compat (AE2PLAN #18d): the FINITE certus deposit (ae2:quartz_block) reaches the
     *  top-level ores AND the deep Y-band of every rocky + ancient tier, so it doesn't vanish on low/high throws. This is
     *  the gate ingredient the meteorite-island seed recipe consumes; inert without AE2 (id skipped before RNG). */
    @GameTest(template = REGION)
    public static void appliedEnergisticsCertusReachesMiningTiers(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        for (final String r : new String[]{"skyseed:rocky", "skyseed:rocky_large", "skyseed:huge_rocky"}) {
            final IslandTheme t = Themes.resolve(level.registryAccess(), Id.of(r));
            helper.assertTrue(t != null, r + " must resolve");
            helper.assertTrue(t.ores().stream().anyMatch(o -> o.block().value().equals("ae2:quartz_block")),
                    r + "'s top-level ores should include the ae2:quartz_block certus deposit");
            helper.assertTrue(bandHasOre(t, ov -> ov.maxY().map(y -> y == 8).orElse(false), "ae2:quartz_block"),
                    r + "'s deepslate band (max_y 8) should carry the certus deposit");
        }
        for (final String a : new String[]{"skyseed:ancient", "skyseed:ancient_large", "skyseed:huge_ancient"}) {
            final IslandTheme t = Themes.resolve(level.registryAccess(), Id.of(a));
            helper.assertTrue(t != null, a + " must resolve");
            helper.assertTrue(t.ores().stream().anyMatch(o -> o.block().value().equals("ae2:quartz_block")),
                    a + "'s top-level ores should include the ae2:quartz_block certus deposit");
            helper.assertTrue(bandHasOre(t, ov -> ov.maxY().map(y -> y == 20).orElse(false), "ae2:quartz_block"),
                    a + "'s deep band (max_y 20) should carry the certus deposit");
        }
        helper.succeed();
    }

    /** First-party Applied Energistics 2 endgame island (AE2PLAN #18a, METEORPLAN #18e): the meteorite theme resolves
     *  on every tier and carries a `meteor` config (the crater / sky-stone globe / Meteorite Core feature) with the
     *  right core_tier per tier (0/1/2). Base-tier build smoke: the meteor pass carves + skins a crater, so OBSIDIAN
     *  appears even in the AE2-less dev env (the globe + core skip via Lookup.hasBlock) — validating the pass runs
     *  without AE2. Guards a large + huge tier. */
    @GameTest(template = REGION)
    public static void meteorIslandFormsCrater(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final String[] tiers = {"skyseed:meteorite", "skyseed:meteorite_large", "skyseed:huge_meteorite"};
        final int[] expectedCoreTier = {0, 1, 2}; // core_tier per tier: base/large/huge = 0/1/2 (yielding 1/2/4 presses)
        for (int i = 0; i < tiers.length; i++) {
            final String m = tiers[i];
            final IslandTheme t = Themes.resolve(level.registryAccess(), Id.of(m));
            helper.assertTrue(t != null, m + " must resolve");
            helper.assertTrue(t.meteor().isPresent(), m + " must carry a meteor config");
            helper.assertTrue(t.meteor().get().coreTier() == expectedCoreTier[i],
                    m + " meteor core_tier should be " + expectedCoreTier[i] + ", was " + t.meteor().get().coreTier());
        }
        final IslandPlan p = plan(helper, "meteorite", 1L);
        helper.assertTrue(p.blocks().size() > 100, "a meteorite island should be > 100 blocks, was " + p.blocks().size());
        helper.assertTrue(p.blocks().stream().anyMatch(b -> b.state().is(Blocks.OBSIDIAN)),
                "the meteor crater should skin its bowl with obsidian (found none in the plan)");
        helper.succeed();
    }

    /** First-party Farmer's Delight compat (FARMERSDELIGHTPLAN #16): wild_rice reaches the Lush pond on every lush tier
     *  (pond is scalar-replaced with the base pond + rice; PondCarver has a dedicated wild_rice surface case). Inert
     *  without FD (placePondPlants gates on Lookup.hasBlock). */
    @GameTest(template = REGION)
    public static void farmersDelightRiceReachesLushPonds(GameTestHelper helper) {
        for (final String tier : java.util.List.of("lush", "lush_large", "huge_lush")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            helper.assertTrue(resolved.pond().isPresent(), tier + " must keep a pond");
            boolean rice = false;
            for (var g : resolved.pond().get().plants()) {
                if ("farmersdelight".equals(g.block().namespace())) {
                    rice = true;
                    break;
                }
            }
            helper.assertTrue(rice, tier + ": the pond's plant list should include farmersdelight:wild_rice");
        }
        helper.succeed();
    }

    /** First-party Farmer's Delight compat (FARMERSDELIGHTPLAN #16): wild_rice reaches the Aquatic freshwater pond AND
     *  the #is_river / swamp band ponds on every aquatic tier (each pond scalar-replaced with base + rice). Inert w/o FD. */
    @GameTest(template = REGION)
    public static void farmersDelightRiceReachesAquaticPonds(GameTestHelper helper) {
        for (final String tier : java.util.List.of("aquatic", "aquatic_large", "huge_aquatic")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            boolean fresh = false;
            if (resolved.pond().isPresent()) {
                for (var g : resolved.pond().get().plants()) {
                    if ("farmersdelight".equals(g.block().namespace())) {
                        fresh = true;
                    }
                }
            }
            helper.assertTrue(fresh, tier + ": the freshwater pond should carry farmersdelight:wild_rice");
            for (final java.util.List<String> sel : java.util.List.of(
                    java.util.List.of("#minecraft:is_river"), java.util.List.of("minecraft:swamp"))) {
                final var band = resolved.biomeOverrides().stream().filter(b -> b.biomes().equals(sel)).findFirst();
                boolean riced = band.isPresent() && band.get().pond().isPresent();
                if (riced) {
                    boolean r = false;
                    for (var g : band.get().pond().get().plants()) {
                        if ("farmersdelight".equals(g.block().namespace())) {
                            r = true;
                        }
                    }
                    riced = r;
                }
                helper.assertTrue(riced, tier + ": the " + sel + " band pond should carry farmersdelight:wild_rice");
            }
        }
        helper.succeed();
    }

    /** First-party End's Delight compat (FARMERSDELIGHTPLAN #16): chorus_succulent appends as a top-level ground plant
     *  on the Chorus Forest island. Inert without End's Delight. */
    @GameTest(template = REGION)
    public static void endsDelightSucculentReachesChorusForest(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:chorus_forest"));
        helper.assertTrue(resolved != null, "chorus_forest must resolve");
        helper.assertTrue(topGroundHasNamespace(resolved, "ends_delight"),
                "chorus_forest should carry an ends_delight ground plant (chorus_succulent)");
        helper.succeed();
    }

    /** First-party My Nether's Delight compat (FARMERSDELIGHTPLAN #16): powdery_cane appends as a top-level ground plant
     *  on the Nether Soul & Nether Forest seeds (+ their large tiers). Inert without MND. */
    @GameTest(template = REGION)
    public static void myNethersDelightCaneReachesNetherSeeds(GameTestHelper helper) {
        for (final String tier : java.util.List.of("nether_soul", "nether_soul_large", "nether_forest", "nether_forest_large")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            helper.assertTrue(topGroundHasNamespace(resolved, "mynethersdelight"),
                    tier + ": should carry the mynethersdelight powdery cane as a ground crop");
        }
        helper.succeed();
    }

    /** First-party Quark compat (QUARKISLANDPLAN #71, Phase 1): myalite reaches the End form of the rocky & ancient
     *  islands — the {@code dimension: the_end} patch selector-merges into the base End band (which off-home-dim must
     *  supply the ores itself). Inert without Quark. */
    @GameTest(template = REGION)
    public static void quarkMyaliteReachesEndForm(GameTestHelper helper) {
        for (final String tier : java.util.List.of("rocky", "ancient")) {
            final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:" + tier));
            helper.assertTrue(resolved != null, tier + " must resolve");
            final long endBands = resolved.biomeOverrides().stream()
                    .filter(b -> b.dimension().equals(java.util.Optional.of("minecraft:the_end")) && b.biomes().isEmpty())
                    .count();
            helper.assertTrue(endBands == 1, tier + ": the_end band must be merged (one band), not duplicated");
            final var endBand = resolved.biomeOverrides().stream()
                    .filter(b -> b.dimension().equals(java.util.Optional.of("minecraft:the_end")) && b.biomes().isEmpty())
                    .findFirst();
            helper.assertTrue(endBand.isPresent() && endBand.get().ores().isPresent() && endBand.get().ores().get().stream()
                            .anyMatch(o -> o.block().value().equals("quark:myalite")),
                    tier + ": the End band should include quark:myalite after the selector band-merge");
        }
        helper.succeed();
    }

    /** The shipped first-party Mystical Agriculture compat datapack: lush's resolved ores gain the STONE MA inferium/prosperity
     *  (the accessible bootstrap source; Ancient carries the deepslate variants). Inert without MA. */
    @GameTest(template = REGION)
    public static void mysticalAgricultureCompatTargetsLush(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme baseLush = theme(level, "lush");
        final IslandTheme resolved = Themes.resolve(level.registryAccess(), Id.of("skyseed:lush"));
        helper.assertTrue(resolved != null, "lush must resolve");
        helper.assertTrue(resolved.ores().size() > baseLush.ores().size(),
                "the shipped mysticalagriculture_lush theme_override should add ores to lush");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("mysticalagriculture:prosperity_ore")),
                "lush's resolved ores should include the STONE mysticalagriculture:prosperity_ore");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("mysticalagriculture:inferium_ore")),
                "lush's resolved ores should include the STONE mysticalagriculture:inferium_ore");
        // Guard the deliberate stone/deepslate split: Lush must NOT get the deepslate variants (those live on Ancient).
        helper.assertTrue(resolved.ores().stream().noneMatch(o -> o.block().value().equals("mysticalagriculture:deepslate_inferium_ore")),
                "lush should carry the stone inferium ore, not the deepslate variant (that is Ancient's)");
        helper.succeed();
    }

    /** The shipped first-party Mystical Agriculture compat datapack: nether_soul's resolved ores gain MA soulium (inert without MA). */
    @GameTest(template = REGION)
    public static void mysticalAgricultureCompatTargetsNetherSoul(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:nether_soul"));
        helper.assertTrue(resolved != null, "nether_soul must resolve");
        helper.assertTrue(resolved.ores().stream().anyMatch(o -> o.block().value().equals("mysticalagriculture:soulium_ore")),
                "nether_soul's resolved ores should include mysticalagriculture:soulium_ore");
        helper.succeed();
    }

    /** The shipped first-party BWG compat datapack: forest's resolved biome_overrides gain BWG wood bands, PREPENDED
     *  ahead of the base #is_forest catch-all so they win the first-match (BWG biomes are transitively in #is_forest via
     *  #biomeswevegone:forest, so an APPENDED band would be silently shadowed). Inert without BWG. */
    @GameTest(template = REGION)
    public static void biomeswevegoneCompatPrependsForestBands(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:forest"));
        helper.assertTrue(resolved != null, "forest must resolve");
        final var bands = resolved.biomeOverrides();
        int bwgIdx = -1, catchAllIdx = -1;
        for (int i = 0; i < bands.size(); i++) {
            final var b = bands.get(i);
            if (bwgIdx < 0 && b.biomes().contains("biomeswevegone:aspen_boreal")) bwgIdx = i;
            if (catchAllIdx < 0 && b.biomes().contains("#minecraft:is_forest")) catchAllIdx = i;
        }
        helper.assertTrue(bwgIdx >= 0, "the shipped biomeswevegone_forest theme_override should add a biomeswevegone:aspen_boreal band");
        helper.assertTrue(catchAllIdx >= 0, "forest must keep its base #minecraft:is_forest catch-all band");
        helper.assertTrue(bwgIdx < catchAllIdx,
                "the BWG band (idx " + bwgIdx + ") must be PREPENDED ahead of the #is_forest catch-all (idx " + catchAllIdx + ") to win the first-match");
        // Guard against a stale staged datapack copy: the last wood band added must be present too (else only an old
        // subset was loaded). ironwood_gour is the final band in the shipped biomeswevegone_forest override.
        helper.assertTrue(bands.stream().anyMatch(b -> b.biomes().contains("biomeswevegone:ironwood_gour")),
                "the biomeswevegone_forest override should include all wood bands through ironwood_gour");
        // Fantasy-wood bands (BWG 2.6.0 id verification, 2026-07): enchanted/skyris are their own biomes; spirit grows
        // in pale_bog (there is NO biomeswevegone:spirit_woods biome — regression guard for the corrected id).
        helper.assertTrue(bandFor(resolved, "biomeswevegone:enchanted_tangle") != null,
                "forest should include the enchanted_tangle fantasy band");
        helper.assertTrue(bandFor(resolved, "biomeswevegone:skyris_vale") != null,
                "forest should include the skyris_vale fantasy band");
        helper.assertTrue(bands.stream().noneMatch(b -> b.biomes().contains("biomeswevegone:spirit_woods")),
                "spirit must NOT be keyed to the nonexistent biomeswevegone:spirit_woods biome");
        final BiomeOverride spirit = bandFor(resolved, "biomeswevegone:pale_bog");
        helper.assertTrue(spirit != null, "spirit wood must be keyed to biomeswevegone:pale_bog (its real host biome)");
        helper.assertTrue("biomeswevegone:spirit_trees".equals(firstTreeFeature(spirit)),
                "the pale_bog band must grow biomeswevegone:spirit_trees");
        // Plank-coverage woods (#63): the 5 previously-uncovered growable planks. Each keys its DEDICATED configured
        // feature (BWG 2.6.0 verified) so a single clean plank drops — regression guard against a stale staged copy
        // or a wrong feature id.
        final BiomeOverride florus = bandFor(resolved, "biomeswevegone:forgotten_forest");
        helper.assertTrue(florus != null && "biomeswevegone:florus_trees".equals(firstTreeFeature(florus)),
                "forest should grow florus via forgotten_forest → florus_trees");
        final BiomeOverride holly = bandFor(resolved, "biomeswevegone:dacite_ridges");
        helper.assertTrue(holly != null && "biomeswevegone:holly_trees".equals(firstTreeFeature(holly)),
                "forest should grow holly via dacite_ridges → holly_trees");
        // pine has NO *_trees aggregate in 2.6.0 — the band targets pine_tree1 (+ pine_tree2) directly.
        final BiomeOverride pine = bandFor(resolved, "biomeswevegone:black_forest");
        helper.assertTrue(pine != null && "biomeswevegone:pine_tree1".equals(firstTreeFeature(pine)),
                "forest should grow pine via black_forest → pine_tree1 (no pine_trees aggregate exists)");
        final BiomeOverride mahogany = bandFor(resolved, "biomeswevegone:tropical_rainforest");
        helper.assertTrue(mahogany != null && "biomeswevegone:mahogany_trees".equals(firstTreeFeature(mahogany)),
                "forest should grow mahogany via tropical_rainforest → mahogany_trees");
        final BiomeOverride eucalyptus = bandFor(resolved, "biomeswevegone:fragment_jungle");
        helper.assertTrue(eucalyptus != null && "biomeswevegone:rainbow_eucalyptus_trees".equals(firstTreeFeature(eucalyptus)),
                "forest should grow rainbow_eucalyptus via fragment_jungle → rainbow_eucalyptus_trees");
        // fir is intentionally non-growable (BWG 2.6.0 ships fir_planks but NO configured fir tree feature): no band tries it.
        boolean anyFir = false;
        for (BiomeOverride b : resolved.biomeOverrides()) {
            if (b.variants().isEmpty()) continue;
            for (Variant v : b.variants().get()) {
                for (TreeEntry t : v.decoration().trees()) {
                    if (t.feature().path().startsWith("fir_")) anyFir = true;
                }
            }
        }
        helper.assertTrue(!anyFir, "no BWG band should reference a fir tree feature (fir is non-growable in BWG 2.6.0)");
        // Flower sprinkle (v0.175.0): the exotic-wood bands carry a light biome-authentic BWG flower as ground cover
        // for colour. Spot-check a representative sample — incl. the two bands that SWAPPED a vanilla placeholder for a
        // BWG bloom (enchanted_tangle allium→fairy_slipper+cyan_rose; forgotten_forest poppy→pink_daffodil+angelica) —
        // so a regressed swap or a stale staged datapack copy is caught. baobab/redwood/cypress intentionally have none.
        for (String biome : new String[]{"biomeswevegone:aspen_boreal", "biomeswevegone:enchanted_tangle",
                "biomeswevegone:forgotten_forest", "biomeswevegone:black_forest", "biomeswevegone:fragment_jungle"}) {
            final BiomeOverride flowered = bandFor(resolved, biome);
            helper.assertTrue(flowered != null && groundHasNamespace(flowered, "biomeswevegone"),
                    "the " + biome + " forest band should sprinkle a biomeswevegone flower as ground cover");
        }
        helper.succeed();
    }

    /** The shipped first-party BWG compat datapack (WET-WOODS): aquatic's resolved biome_overrides gain the BWG wet-wood
     *  bands, PREPENDED ahead of the base #minecraft:is_ocean catch-all. Guards the id verification (BWG 2.6.0): willow
     *  grows via the bayou biome's bayou_trees (there is no willow_trees feature) and white_mangrove via the dedicated
     *  white_mangrove_marshes biome (not pale_bog). Inert without BWG. */
    @GameTest(template = REGION)
    public static void biomeswevegoneCompatPrependsAquaticBands(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:aquatic"));
        helper.assertTrue(resolved != null, "aquatic must resolve");
        final var bands = resolved.biomeOverrides();
        int bwgIdx = -1, catchAllIdx = -1;
        for (int i = 0; i < bands.size(); i++) {
            final var b = bands.get(i);
            if (bwgIdx < 0 && b.biomes().contains("biomeswevegone:cypress_swamplands")) bwgIdx = i;
            if (catchAllIdx < 0 && b.biomes().contains("#minecraft:is_ocean")) catchAllIdx = i;
        }
        helper.assertTrue(bwgIdx >= 0, "the shipped biomeswevegone_aquatic theme_override should add a cypress_swamplands band");
        helper.assertTrue(catchAllIdx >= 0, "aquatic must keep its base #minecraft:is_ocean catch-all band");
        helper.assertTrue(bwgIdx < catchAllIdx,
                "the BWG band (idx " + bwgIdx + ") must be PREPENDED ahead of the #is_ocean catch-all (idx " + catchAllIdx + ")");
        // willow → bayou biome, feature bayou_trees (NOT the nonexistent willow_trees) — the subtlest verified fix.
        final BiomeOverride willow = bandFor(resolved, "biomeswevegone:bayou");
        helper.assertTrue(willow != null, "aquatic should include the bayou (willow) band");
        helper.assertTrue("biomeswevegone:bayou_trees".equals(firstTreeFeature(willow)),
                "the bayou band must grow biomeswevegone:bayou_trees (there is no biomeswevegone:willow_trees feature)");
        // white_mangrove → the dedicated white_mangrove_marshes biome, not pale_bog (which is the spirit biome).
        helper.assertTrue(bandFor(resolved, "biomeswevegone:white_mangrove_marshes") != null,
                "white_mangrove must be keyed to biomeswevegone:white_mangrove_marshes");
        helper.assertTrue(bands.stream().noneMatch(b -> b.biomes().contains("biomeswevegone:pale_bog")),
                "aquatic must not key white_mangrove to pale_bog (that is the spirit biome)");
        helper.succeed();
    }

    /** #64: every AQUATIC wet-wood band, on all three tiers, carves a BROAD SHALLOW swamp/marsh (depth <= 2, sloped to a
     *  shallow shore, extent >= 0.6) instead of the old deep round pond. Reads the resolved theme config, so it holds
     *  without BWG installed (the bands are prepended regardless). */
    @GameTest(template = REGION)
    public static void biomeswevegoneWetWoodPondsAreShallowMarshes(GameTestHelper helper) {
        final var reg = helper.getLevel().registryAccess();
        for (final String theme : new String[]{"skyseed:aquatic", "skyseed:aquatic_large", "skyseed:huge_aquatic"}) {
            final IslandTheme resolved = Themes.resolve(reg, Id.of(theme));
            helper.assertTrue(resolved != null, theme + " must resolve");
            for (final String biome : new String[]{"biomeswevegone:cypress_swamplands", "biomeswevegone:bayou",
                    "biomeswevegone:white_mangrove_marshes", "biomeswevegone:rainbow_beach"}) {
                final BiomeOverride band = bandFor(resolved, biome);
                helper.assertTrue(band != null, theme + " should include the wet-wood band for " + biome);
                helper.assertTrue(band.pond().isPresent(), biome + " (" + theme + ") must carve a water feature");
                final var pond = band.pond().get();
                helper.assertTrue(pond.depth() <= 2,
                        biome + " (" + theme + ") must be a SHALLOW marsh (depth <= 2), got depth " + pond.depth());
                helper.assertTrue(pond.slope(),
                        biome + " (" + theme + ") marsh must slope to a shallow shore (slope:true)");
                helper.assertTrue(pond.extent() >= 0.6f,
                        biome + " (" + theme + ") marsh must be broad (extent >= 0.6), got " + pond.extent());
            }
        }
        helper.succeed();
    }

    /** The shipped first-party BWG MILLABLE-FLOWERS compat (Meadow family, backlog #9): a Meadow seed over a BWG floral
     *  grassland grows a flower-field island whose ground cover is that biome's create-otbwg-millable flowers. Guards
     *  that the bands are present and actually place biomeswevegone: flora (so the create-otbwg compat has inputs).
     *  Inert without BWG (unknown flower ids resolve to nothing → byte-identical generation). */
    @GameTest(template = REGION)
    public static void biomeswevegoneCompatPlacesMeadowFlowers(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:meadow"));
        helper.assertTrue(resolved != null, "meadow must resolve");
        // Each floral-grassland band must exist AND place at least one BWG flower as ground cover (the milling input).
        for (String biome : new String[]{
                "biomeswevegone:allium_shrubland", "biomeswevegone:amaranth_grassland", "biomeswevegone:rose_fields",
                "biomeswevegone:coconino_meadow", "biomeswevegone:orchard", "biomeswevegone:prairie",
                "biomeswevegone:temperate_grove", "biomeswevegone:firecracker_chaparral"}) {
            final BiomeOverride band = bandFor(resolved, biome);
            helper.assertTrue(band != null, "meadow should include the BWG floral band for " + biome);
            helper.assertTrue(groundHasNamespace(band, "biomeswevegone"),
                    "the " + biome + " band must place a biomeswevegone millable flower as ground cover");
        }
        helper.succeed();
    }

    /** The shipped first-party BWG MILLABLE-FLOWERS compat (Lush family, backlog #9): a Lush seed over a BWG jungle
     *  biome grows a flora-first island dense with tropical millable blooms. tropical_rainforest / fragment_jungle also
     *  ride the Forest family (trees-first) — the deliberate Q2 multi-seed overlap; here they are flora-first. */
    @GameTest(template = REGION)
    public static void biomeswevegoneCompatPlacesLushFlowers(GameTestHelper helper) {
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:lush"));
        helper.assertTrue(resolved != null, "lush must resolve");
        for (String biome : new String[]{
                "biomeswevegone:crag_gardens", "biomeswevegone:tropical_rainforest", "biomeswevegone:fragment_jungle"}) {
            final BiomeOverride band = bandFor(resolved, biome);
            helper.assertTrue(band != null, "lush should include the BWG jungle-flora band for " + biome);
            helper.assertTrue(groundHasNamespace(band, "biomeswevegone"),
                    "the " + biome + " band must place a biomeswevegone millable flower as ground cover");
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void rockyAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, the Rocky seed adapts (SKYNETHERPLAN): a netherrack body over a blackstone core
        // instead of overworld stone/cobblestone. Plan against the live the_nether level so planIsland reads
        // dimension = the_nether and the dimension-gated biome override wins.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var netherWastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "rocky"), netherWastes, RandomSource.create(7L));
        boolean netherrack = false;
        boolean blackstone = false;
        boolean cobblestone = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
            if (bp.state().is(Blocks.BLACKSTONE)) blackstone = true;
            if (bp.state().is(Blocks.COBBLESTONE)) cobblestone = true;
        }
        helper.assertTrue(netherrack, "rocky in the Nether should be built from netherrack");
        helper.assertTrue(blackstone, "rocky in the Nether should have a blackstone core");
        helper.assertTrue(!cobblestone, "rocky in the Nether should not use overworld cobblestone");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void rockyRollsWholeBodyStoneTypeVariants(GameTestHelper helper) {
        // The Rocky line carries stone-type variants (stone/diorite/granite/andesite/tuff). A non-stone roll must
        // re-skin the WHOLE body through fill_override/core_override — not just the surface — so mining it actually
        // yields that block. Plan plains islands at a mid-altitude Y (clear of the deepslate/snow bands, which set
        // their own variants) across a deterministic seed range: plain stone stays the common case, and at least one
        // alternative appears with a fully converted body (no leftover cobblestone fill or stone core).
        final ServerLevel level = helper.getLevel();
        final var plains = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        int stoneIslands = 0, altIslands = 0;
        boolean sawFullyConvertedAlt = false;
        for (long seed = 1; seed <= 40; seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 64, 40),
                    theme(level, "rocky"), plains, RandomSource.create(seed));
            boolean cobble = false, stone = false, alt = false;
            for (IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().is(Blocks.COBBLESTONE)) cobble = true;
                else if (bp.state().is(Blocks.STONE)) stone = true;
                else if (bp.state().is(Blocks.DIORITE) || bp.state().is(Blocks.GRANITE)
                        || bp.state().is(Blocks.ANDESITE) || bp.state().is(Blocks.TUFF)) alt = true;
            }
            if (alt) {
                altIslands++;
                if (!cobble && !stone) sawFullyConvertedAlt = true;  // fill+core were overridden, not just the surface
            } else if (stone && cobble) {
                stoneIslands++;
            }
        }
        helper.assertTrue(stoneIslands > 0, "expected plain-stone Rocky islands (stone + cobblestone) across the range");
        helper.assertTrue(altIslands > 0, "expected stone-type-alternative Rocky islands (diorite/granite/andesite/tuff)");
        helper.assertTrue(sawFullyConvertedAlt,
                "an alternative Rocky island must convert its whole body (no leftover cobblestone fill / stone core)");
        helper.assertTrue(stoneIslands > altIslands,
                "plain stone must stay more common than the alternatives, got stone=" + stoneIslands + " alt=" + altIslands);
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void sandAndGravelAlwaysHaveSolidSupport(GameTestHelper helper) {
        // Standing rule: no sand/gravel-type block may hang over the void. Plan islands that lay down sand/gravel
        // (desert = sand body, badlands = red sand, aquatic = gravel/clay veins + sandy pond beds) across seeds and
        // assert every gravity block has a non-air block directly below it in the plan (the supportFallingBlocks pass).
        int seen = 0;
        for (final String themeName : new String[]{"desert", "badlands", "aquatic", "aquatic_large"}) {
            for (long seed = 1; seed <= 6; seed++) {
                final IslandPlan p = plan(helper, themeName, seed);
                final Set<BlockPos> solid = new HashSet<>();
                for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                    if (!bp.state().isAir()) solid.add(bp.pos());
                }
                for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                    if (bp.state().is(Blocks.SAND) || bp.state().is(Blocks.RED_SAND) || bp.state().is(Blocks.GRAVEL)
                            || bp.state().is(Blocks.SUSPICIOUS_SAND) || bp.state().is(Blocks.SUSPICIOUS_GRAVEL)) {
                        seen++;
                        helper.assertTrue(solid.contains(bp.pos().below()),
                                themeName + " seed " + seed + ": " + bp.state().getBlock() + " at " + bp.pos()
                                        + " hangs over the void (no solid block below)");
                    }
                }
            }
        }
        helper.assertTrue(seen > 0, "test planted no sand/gravel to check — themes/biome no longer produce it");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void desertAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Desert adapts (SKYNETHERPLAN): a Soul Sand Valley — soul sand over soul soil and a
        // basalt core — not the overworld sand island.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var ssv = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.SOUL_SAND_VALLEY);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "desert"), ssv, RandomSource.create(11L));
        boolean soulSand = false;
        boolean soulSoil = false;
        boolean sand = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.SOUL_SAND)) soulSand = true;
            if (bp.state().is(Blocks.SOUL_SOIL)) soulSoil = true;
            if (bp.state().is(Blocks.SAND) || bp.state().is(Blocks.SANDSTONE)) sand = true;
        }
        helper.assertTrue(soulSand, "desert in the Nether should have soul sand on top");
        helper.assertTrue(soulSoil, "desert in the Nether should have a soul soil fill");
        helper.assertTrue(!sand, "desert in the Nether should not use overworld sand/sandstone");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void badlandsAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Badlands adapts (SKYNETHERPLAN): a Basalt Deltas fragment — blackstone + basalt,
        // with the overworld terracotta strata dropped (the override clears fill_bands).
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var deltas = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.BASALT_DELTAS);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "badlands"), deltas, RandomSource.create(5L));
        boolean blackstone = false;
        boolean basalt = false;
        boolean terracotta = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.BLACKSTONE)) blackstone = true;
            if (bp.state().is(Blocks.BASALT)) basalt = true;
            if (bp.state().is(Blocks.TERRACOTTA) || bp.state().is(Blocks.ORANGE_TERRACOTTA)) terracotta = true;
        }
        helper.assertTrue(blackstone, "badlands in the Nether should have blackstone");
        helper.assertTrue(basalt, "badlands in the Nether should have a basalt fill");
        helper.assertTrue(!terracotta, "badlands in the Nether should drop the overworld terracotta bands");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void aquaticAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Aquatic adapts (SKYNETHERPLAN): a Lava Lagoon — the pond becomes a contained lava
        // basin on a basalt island, not the overworld water lake.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "aquatic"), wastes, RandomSource.create(3L));
        boolean lava = false;
        boolean basalt = false;
        boolean water = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.LAVA)) lava = true;
            if (bp.state().is(Blocks.BASALT)) basalt = true;
            if (bp.state().is(Blocks.WATER)) water = true;
        }
        helper.assertTrue(lava, "aquatic in the Nether should carve a lava lagoon");
        helper.assertTrue(basalt, "aquatic in the Nether should be a basalt island");
        helper.assertTrue(!water, "aquatic in the Nether should not place water");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void ancientAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Ancient adapts (SKYNETHERPLAN): a haunted deep — a dark blackstone island over a
        // basalt core, not the overworld moss/deepslate.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var ssv = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.SOUL_SAND_VALLEY);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "ancient"), ssv, RandomSource.create(9L));
        boolean blackstone = false;
        boolean basalt = false;
        boolean moss = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.BLACKSTONE)) blackstone = true;
            if (bp.state().is(Blocks.BASALT)) basalt = true;
            if (bp.state().is(Blocks.MOSS_BLOCK)) moss = true;
        }
        helper.assertTrue(blackstone, "ancient in the Nether should be a blackstone island");
        helper.assertTrue(basalt, "ancient in the Nether should have a basalt core");
        helper.assertTrue(!moss, "ancient in the Nether should not use the overworld moss surface");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void mushroomAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Mushroom adapts (SKYNETHERPLAN): a calm mycelium pocket over netherrack (the
        // mooshroom food island), not the overworld dirt-and-stone island.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "mushroom"), wastes, RandomSource.create(13L));
        boolean mycelium = false;
        boolean netherrack = false;
        boolean dirt = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.MYCELIUM)) mycelium = true;
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
            if (bp.state().is(Blocks.DIRT)) dirt = true;
        }
        helper.assertTrue(mycelium, "mushroom in the Nether should keep its mycelium surface");
        helper.assertTrue(netherrack, "mushroom in the Nether should have a netherrack body");
        helper.assertTrue(!dirt, "mushroom in the Nether should not use the overworld dirt fill");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void forestAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Forest adapts (SKYNETHERPLAN): a fungal forest — crimson nylium over netherrack in a
        // crimson_forest biome — not the overworld grass-and-trees island.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var crimson = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.CRIMSON_FOREST);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "forest"), crimson, RandomSource.create(17L));
        boolean crimsonNylium = false;
        boolean netherrack = false;
        boolean grass = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.CRIMSON_NYLIUM)) crimsonNylium = true;
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
            if (bp.state().is(Blocks.GRASS_BLOCK)) grass = true;
        }
        helper.assertTrue(crimsonNylium, "forest in the Nether should have a crimson nylium surface");
        helper.assertTrue(netherrack, "forest in the Nether should have a netherrack body");
        helper.assertTrue(!grass, "forest in the Nether should not use the overworld grass surface");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void lushAdaptsInTheNether(GameTestHelper helper) {
        // Thrown in the Nether, Lush adapts (SKYNETHERPLAN): a warped-nylium vine grotto over netherrack, with no
        // pond (the override omits one, so the base water pond is dropped, not evaporated to a dry hole).
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var warped = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.WARPED_FOREST);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "lush"), warped, RandomSource.create(21L));
        boolean warpedNylium = false;
        boolean netherrack = false;
        boolean water = false;
        boolean moss = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.WARPED_NYLIUM)) warpedNylium = true;
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
            if (bp.state().is(Blocks.WATER)) water = true;
            if (bp.state().is(Blocks.MOSS_BLOCK)) moss = true;
        }
        helper.assertTrue(warpedNylium, "lush in the Nether should have a warped nylium surface");
        helper.assertTrue(netherrack, "lush in the Nether should have a netherrack body");
        helper.assertTrue(!water, "lush in the Nether should drop the overworld water pond");
        helper.assertTrue(!moss, "lush in the Nether should not use the overworld moss surface");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void largeSeedsAdaptInTheNether(GameTestHelper helper) {
        // Each Large terrain seed gets the same Nether form as its normal seed (just bigger). Spot-check that each
        // grows its Nether island — the expected Nether block present, no overworld block — when thrown in the Nether.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        record L(String theme, Block present, Block absent) {}
        final L[] cases = {
            new L("rocky_large", Blocks.NETHERRACK, Blocks.COBBLESTONE),
            new L("desert_large", Blocks.SOUL_SAND, Blocks.SAND),
            new L("badlands_large", Blocks.BLACKSTONE, Blocks.ORANGE_TERRACOTTA),
            new L("aquatic_large", Blocks.BASALT, Blocks.GRASS_BLOCK),
            new L("ancient_large", Blocks.BLACKSTONE, Blocks.MOSS_BLOCK),
            new L("mushroom_large", Blocks.MYCELIUM, Blocks.DIRT),
            new L("forest_large", Blocks.CRIMSON_NYLIUM, Blocks.GRASS_BLOCK),
            new L("lush_large", Blocks.WARPED_NYLIUM, Blocks.MOSS_BLOCK),
        };
        long seed = 100L;
        for (L c : cases) {
            final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                    theme(nether, c.theme()), wastes, RandomSource.create(seed++));
            boolean present = false;
            boolean absent = false;
            for (IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().is(c.present())) present = true;
                if (bp.state().is(c.absent())) absent = true;
            }
            helper.assertTrue(present, c.theme() + " should carry its Nether block " + c.present());
            helper.assertTrue(!absent, c.theme() + " must not carry the overworld block " + c.absent());
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherRockyIsNetherNativeAndFullSize(GameTestHelper helper) {
        // The first Tier-2 Nether-NATIVE seed (SKYNETHERPLAN): unlike an overworld seed's tiny Nether foothold, this
        // grows a FULL-SIZE mining island in the Nether (radius 6-9, like an overworld normal seed). Its BASE config
        // is the_nether only (the overworld form is just an easter-egg override — see netherRockySeedMakesTinyOverworldIsland).
        final IslandTheme nr = theme(helper.getLevel(), "nether_rocky");
        helper.assertTrue(nr.baseValidIn(Level.NETHER.location().toString()), "nether_rocky must implement the_nether");
        helper.assertTrue(!nr.baseValidIn(Level.OVERWORLD.location().toString()), "nether_rocky's BASE must not be an overworld implementation");

        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);

        // Germination gate: valid (full base form) in the Nether.
        helper.assertTrue(IslandGenerator.formValidFor(nr, wastes, 64, Level.NETHER.location().toString()),
                "nether_rocky should grow in the Nether");

        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "nether_rocky"), wastes, RandomSource.create(303L));
        helper.assertTrue(p.blocks().size() > 500,
                "a Nether Rocky island should be full-size (>500 blocks, vs a tiny adaptation's ~150), was " + p.blocks().size());
        boolean netherrack = false;
        boolean blackstone = false;
        boolean quartz = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
            if (bp.state().is(Blocks.BLACKSTONE)) blackstone = true;
            if (bp.state().is(Blocks.NETHER_QUARTZ_ORE)) quartz = true;
        }
        helper.assertTrue(netherrack, "nether_rocky should have a netherrack body");
        helper.assertTrue(blackstone, "nether_rocky should have a blackstone core");
        helper.assertTrue(quartz, "nether_rocky should carry nether quartz ore");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherRockySeedMakesTinyOverworldIsland(GameTestHelper helper) {
        // Easter egg (SKYNETHERPLAN): thrown in the OVERWORLD a Nether Rocky seed does NOT fizzle — it grows a TINY
        // plain rocky island (sparse iron + gold), and deepslate if thrown low enough. "Yeah, I figured that'd happen."
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme nr = theme(overworld, "nether_rocky");
        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);

        // It grows (does not fizzle) in the overworld via the easter-egg override.
        helper.assertTrue(IslandGenerator.formValidFor(nr, plains, 80, Level.OVERWORLD.location().toString()),
                "nether_rocky should grow a tiny island in the overworld (easter egg), not fizzle");

        // High up: a tiny stone island, never netherrack.
        final IslandPlan high = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), nr, plains,
                RandomSource.create(11L));
        helper.assertTrue(high.blocks().size() < 500,
                "the overworld easter-egg island should be tiny, was " + high.blocks().size());
        boolean stone = false;
        boolean netherrack = false;
        for (IslandPlan.BlockPlacement bp : high.blocks()) {
            if (bp.state().is(Blocks.STONE)) stone = true;
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
        }
        helper.assertTrue(stone, "the overworld easter-egg island should be made of stone");
        helper.assertTrue(!netherrack, "the overworld easter-egg island should not be netherrack");

        // Thrown low (Y <= 8): the same tiny island, but deepslate.
        boolean deepslate = false;
        for (IslandPlan.BlockPlacement bp : IslandGenerator.planIsland(overworld, new BlockPos(40, 4, 40), nr, plains,
                RandomSource.create(12L)).blocks()) {
            if (bp.state().is(Blocks.DEEPSLATE) || bp.state().is(Blocks.COBBLED_DEEPSLATE)) deepslate = true;
        }
        helper.assertTrue(deepslate, "thrown low, the overworld easter-egg island should turn to deepslate");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherLavaIsFullSizeInBothDimensions(GameTestHelper helper) {
        // Tier-2 Lava (SKYNETHERPLAN): a full-size lava-lagoon island. Nether-native, but because the overworld has
        // no real lava island it ALSO grows full-size topside (a stone-bodied volcanic isle, NOT the tiny easter egg
        // nether_rocky makes). Base is the_nether-only; the overworld form is a full dimension override.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme nl = theme(overworld, "nether_lava");
        helper.assertTrue(nl.baseValidIn(Level.NETHER.location().toString()), "nether_lava base must implement the_nether");
        helper.assertTrue(!nl.baseValidIn(Level.OVERWORLD.location().toString()),
                "nether_lava base must be the_nether-only (the overworld form is an override)");

        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);
        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);

        helper.assertTrue(IslandGenerator.formValidFor(nl, wastes, 64, Level.NETHER.location().toString()),
                "nether_lava should grow in the Nether");
        helper.assertTrue(IslandGenerator.formValidFor(nl, plains, 80, Level.OVERWORLD.location().toString()),
                "nether_lava should ALSO grow (full-size) in the overworld");

        // Nether: full-size lava lagoon over a netherrack body.
        final IslandPlan inNether = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), nl, wastes,
                RandomSource.create(51L));
        helper.assertTrue(inNether.blocks().size() > 500,
                "the Nether lava island should be full-size (>500 blocks), was " + inNether.blocks().size());
        boolean nBasalt = false;
        boolean nLava = false;
        boolean nNetherrack = false;
        for (IslandPlan.BlockPlacement bp : inNether.blocks()) {
            if (bp.state().is(Blocks.BASALT)) nBasalt = true;
            if (bp.state().is(Blocks.LAVA)) nLava = true;
            if (bp.state().is(Blocks.NETHERRACK)) nNetherrack = true;
        }
        helper.assertTrue(nBasalt, "Nether lava island should have a basalt surface");
        helper.assertTrue(nLava, "Nether lava island should have a lava lagoon");
        helper.assertTrue(nNetherrack, "Nether lava island should have a netherrack body");

        // Overworld: full-size lava island too, but stone-bodied (never netherrack).
        final IslandPlan inOverworld = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), nl, plains,
                RandomSource.create(52L));
        helper.assertTrue(inOverworld.blocks().size() > 500,
                "the overworld lava island should be full-size (>500 blocks), was " + inOverworld.blocks().size());
        boolean oBasalt = false;
        boolean oLava = false;
        boolean oNetherrack = false;
        for (IslandPlan.BlockPlacement bp : inOverworld.blocks()) {
            if (bp.state().is(Blocks.BASALT)) oBasalt = true;
            if (bp.state().is(Blocks.LAVA)) oLava = true;
            if (bp.state().is(Blocks.NETHERRACK)) oNetherrack = true;
        }
        helper.assertTrue(oBasalt, "overworld lava island should have a basalt surface");
        helper.assertTrue(oLava, "overworld lava island should have a lava lake");
        helper.assertTrue(!oNetherrack, "overworld lava island should NOT be netherrack (it is stone-bodied)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherForestIsCrimsonWarpedWithTinyOverworld(GameTestHelper helper) {
        // Tier-2 Crimson/Warped (SKYNETHERPLAN): a full-size fungal forest. Crimson by default; warped nylium in a
        // warped_forest biome (a same-dimension biome override). Thrown topside it shrugs into a TINY grass island.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme nf = theme(overworld, "nether_forest");
        helper.assertTrue(nf.baseValidIn(Level.NETHER.location().toString()), "nether_forest base must implement the_nether");
        helper.assertTrue(!nf.baseValidIn(Level.OVERWORLD.location().toString()), "nether_forest base must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var biomes = nether.registryAccess().registryOrThrow(Registries.BIOME);
        final var crimson = biomes.getHolderOrThrow(Biomes.CRIMSON_FOREST);
        final var warped = biomes.getHolderOrThrow(Biomes.WARPED_FOREST);
        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);

        // Crimson is the default Nether form: crimson nylium over a netherrack body, full-size.
        final IslandPlan c = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), nf, crimson,
                RandomSource.create(61L));
        helper.assertTrue(c.blocks().size() > 500, "the crimson forest island should be full-size, was " + c.blocks().size());
        boolean crimsonNylium = false;
        boolean cNetherrack = false;
        for (IslandPlan.BlockPlacement bp : c.blocks()) {
            if (bp.state().is(Blocks.CRIMSON_NYLIUM)) crimsonNylium = true;
            if (bp.state().is(Blocks.NETHERRACK)) cNetherrack = true;
        }
        helper.assertTrue(crimsonNylium, "the default Nether forest should have a crimson nylium surface");
        helper.assertTrue(cNetherrack, "the Nether forest should have a netherrack body");

        // In a warped_forest biome the same seed goes warped.
        final IslandPlan w = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), nf, warped,
                RandomSource.create(62L));
        boolean warpedNylium = false;
        for (IslandPlan.BlockPlacement bp : w.blocks()) {
            if (bp.state().is(Blocks.WARPED_NYLIUM)) warpedNylium = true;
        }
        helper.assertTrue(warpedNylium, "in a warped_forest biome the island should have a warped nylium surface");

        // Topside: a tiny grass island, no nylium, no netherrack.
        final IslandPlan o = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), nf, plains,
                RandomSource.create(63L));
        helper.assertTrue(o.blocks().size() < 500, "the overworld easter-egg island should be tiny, was " + o.blocks().size());
        boolean grass = false;
        boolean oNylium = false;
        boolean oNetherrack = false;
        for (IslandPlan.BlockPlacement bp : o.blocks()) {
            if (bp.state().is(Blocks.GRASS_BLOCK)) grass = true;
            if (bp.state().is(Blocks.CRIMSON_NYLIUM) || bp.state().is(Blocks.WARPED_NYLIUM)) oNylium = true;
            if (bp.state().is(Blocks.NETHERRACK)) oNetherrack = true;
        }
        helper.assertTrue(grass, "the overworld easter-egg island should be a grass island");
        helper.assertTrue(!oNylium, "the overworld easter-egg island should not be nylium");
        helper.assertTrue(!oNetherrack, "the overworld easter-egg island should not be netherrack");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherSoulIsFullSizeWithTinyDesertOverworld(GameTestHelper helper) {
        // Tier-2 Soul (SKYNETHERPLAN): a full-size Soul Sand Valley — soul sand riddled with bone fossils. Thrown
        // topside it makes a TINY desert island instead. Nether-native base; the overworld form is a dimension override.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme ns = theme(overworld, "nether_soul");
        helper.assertTrue(ns.baseValidIn(Level.NETHER.location().toString()), "nether_soul base must implement the_nether");
        helper.assertTrue(!ns.baseValidIn(Level.OVERWORLD.location().toString()), "nether_soul base must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);

        helper.assertTrue(IslandGenerator.formValidFor(ns, wastes, 64, Level.NETHER.location().toString()),
                "nether_soul should grow in the Nether");
        helper.assertTrue(IslandGenerator.formValidFor(ns, plains, 80, Level.OVERWORLD.location().toString()),
                "nether_soul should grow a tiny desert in the overworld");

        // Nether: full-size soul sand valley with bone fossils.
        final IslandPlan inNether = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), ns, wastes,
                RandomSource.create(71L));
        helper.assertTrue(inNether.blocks().size() > 500, "the soul valley should be full-size, was " + inNether.blocks().size());
        boolean soulSand = false;
        boolean bone = false;
        boolean sand = false;
        for (IslandPlan.BlockPlacement bp : inNether.blocks()) {
            if (bp.state().is(Blocks.SOUL_SAND)) soulSand = true;
            if (bp.state().is(Blocks.BONE_BLOCK)) bone = true;
            if (bp.state().is(Blocks.SAND)) sand = true;
        }
        helper.assertTrue(soulSand, "the soul valley should have a soul sand surface");
        helper.assertTrue(bone, "the soul valley should have bone fossils");
        helper.assertTrue(!sand, "the soul valley should not have overworld sand");

        // Overworld: a tiny desert island, never soul sand.
        final IslandPlan o = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), ns, plains,
                RandomSource.create(72L));
        helper.assertTrue(o.blocks().size() < 500, "the overworld easter-egg island should be tiny, was " + o.blocks().size());
        boolean oSand = false;
        boolean oSoulSand = false;
        for (IslandPlan.BlockPlacement bp : o.blocks()) {
            if (bp.state().is(Blocks.SAND)) oSand = true;
            if (bp.state().is(Blocks.SOUL_SAND)) oSoulSand = true;
        }
        helper.assertTrue(oSand, "the overworld easter-egg island should be a desert (sand)");
        helper.assertTrue(!oSoulSand, "the overworld easter-egg island should not be soul sand");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherBasaltIsFullSizeWithTinyBadlandsOverworld(GameTestHelper helper) {
        // Tier-2 Basalt (SKYNETHERPLAN): a full-size Basalt Deltas — basalt over blackstone, gilded blackstone in the
        // core. Thrown topside it makes a TINY badlands island. Nether-native base; the overworld form is an override.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme nb = theme(overworld, "nether_basalt");
        helper.assertTrue(nb.baseValidIn(Level.NETHER.location().toString()), "nether_basalt base must implement the_nether");
        helper.assertTrue(!nb.baseValidIn(Level.OVERWORLD.location().toString()), "nether_basalt base must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);

        helper.assertTrue(IslandGenerator.formValidFor(nb, wastes, 64, Level.NETHER.location().toString()),
                "nether_basalt should grow in the Nether");
        helper.assertTrue(IslandGenerator.formValidFor(nb, plains, 80, Level.OVERWORLD.location().toString()),
                "nether_basalt should grow a tiny badlands in the overworld");

        // Nether: full-size basalt deltas with gilded blackstone.
        final IslandPlan inNether = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), nb, wastes,
                RandomSource.create(81L));
        helper.assertTrue(inNether.blocks().size() > 500, "the basalt deltas should be full-size, was " + inNether.blocks().size());
        boolean basalt = false;
        boolean gilded = false;
        boolean redSand = false;
        for (IslandPlan.BlockPlacement bp : inNether.blocks()) {
            if (bp.state().is(Blocks.BASALT)) basalt = true;
            if (bp.state().is(Blocks.GILDED_BLACKSTONE)) gilded = true;
            if (bp.state().is(Blocks.RED_SAND)) redSand = true;
        }
        helper.assertTrue(basalt, "the basalt deltas should have a basalt surface");
        helper.assertTrue(gilded, "the basalt deltas should have gilded blackstone in the core");
        helper.assertTrue(!redSand, "the basalt deltas should not have overworld red sand");

        // Overworld: a tiny badlands island, never basalt.
        final IslandPlan o = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), nb, plains,
                RandomSource.create(82L));
        helper.assertTrue(o.blocks().size() < 500, "the overworld easter-egg island should be tiny, was " + o.blocks().size());
        boolean oRedSand = false;
        boolean oBasalt = false;
        for (IslandPlan.BlockPlacement bp : o.blocks()) {
            if (bp.state().is(Blocks.RED_SAND)) oRedSand = true;
            if (bp.state().is(Blocks.BASALT)) oBasalt = true;
        }
        helper.assertTrue(oRedSand, "the overworld easter-egg island should be a badlands (red sand)");
        helper.assertTrue(!oBasalt, "the overworld easter-egg island should not be basalt");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void ruinedPortalHasNetherVariantAndTwins(GameTestHelper helper) {
        // SKYNETHERPLAN (Ruined Portal twins): the ruined portal now grows in BOTH dimensions. Overworld = the
        // treasure frame (goodies pool); Nether = a small netherrack island with the no-goodies _nether frame. It is
        // flagged a twin theme, and the 8:1 linked-coordinate maths is the vanilla portal map.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme rp = theme(overworld, "ruined_portal");
        helper.assertTrue(rp.twin().isPresent(), "ruined_portal should be flagged as a cross-dimension twin theme");
        helper.assertTrue(rp.baseValidIn(Level.OVERWORLD.location().toString()), "ruined_portal should grow in the overworld");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);
        helper.assertTrue(IslandGenerator.formValidFor(rp, wastes, 64, Level.NETHER.location().toString()),
                "ruined_portal should now also grow in the Nether");

        // Overworld form: the jigsaw uses the goodies pool.
        final IslandPlan ow = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), rp, plains,
                RandomSource.create(91L));
        helper.assertTrue(ow.jigsaws().stream().anyMatch(j -> j.pool().path().equals("ruined_portal/portal")),
                "the overworld ruined portal should use the goodies pool ruined_portal/portal");
        helper.assertTrue(ow.twinTheme().isPresent(), "the overworld ruined portal plan should carry a twin theme");
        // PORTALTWINPLAN option B: the portal jigsaw is pinned to a fixed rotation so the frame across the divide faces
        // the SAME axis and the two link (an ordinary structure jigsaw keeps vanilla's random rotation — empty here).
        helper.assertTrue(ow.jigsaws().stream().allMatch(j -> j.rotation().isPresent()),
                "the overworld ruined portal jigsaw should carry a forced rotation (twin-axis match)");

        // A ruined portal that rolls on a big island via rare_structures pairs too: the rare structure carries the
        // same twin theme, so planIsland routes it into the plan exactly like the dedicated seed does.
        final IslandTheme rockyLarge = theme(overworld, "rocky_large");
        helper.assertTrue(rockyLarge.rareStructures().stream().anyMatch(
                        rs -> rs.jigsaw().pool().path().equals("ruined_portal/portal") && rs.twin().isPresent()),
                "rocky_large's ruined-portal rare structure should carry the twin theme");

        // Nether form: a netherrack island whose jigsaw swaps to the no-goodies _nether pool.
        final IslandPlan nv = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), rp, wastes,
                RandomSource.create(92L));
        boolean netherrack = false;
        for (IslandPlan.BlockPlacement bp : nv.blocks()) {
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
        }
        helper.assertTrue(netherrack, "the Nether ruined portal should be a netherrack island");
        helper.assertTrue(nv.jigsaws().stream().anyMatch(j -> j.pool().path().equals("ruined_portal/portal_nether")),
                "the Nether ruined portal should swap to the no-goodies pool ruined_portal/portal_nether");
        helper.assertTrue(nv.jigsaws().stream().allMatch(j -> j.rotation().isPresent()),
                "the Nether ruined portal jigsaw should carry the same forced rotation as its overworld twin");

        // Linked-coordinate maths: overworld/8 and nether*8 (vanilla's portal map).
        final BlockPos toNether = TwinPlacer.linkedPortalPos(new BlockPos(800, 80, 80), Level.NETHER, nether);
        helper.assertTrue(toNether.getX() == 100 && toNether.getZ() == 10,
                "overworld->nether twin should divide X/Z by 8, was " + toNether);
        final BlockPos toOverworld = TwinPlacer.linkedPortalPos(new BlockPos(100, 70, 10), Level.OVERWORLD, overworld);
        helper.assertTrue(toOverworld.getX() == 800 && toOverworld.getZ() == 80,
                "nether->overworld twin should multiply X/Z by 8, was " + toOverworld);
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void ruinedPortalFrameSeatsOnCentre(GameTestHelper helper) {
        // PORTALTWINPLAN option B: Jigsaw.placeSinglePiece stamps the Ruined-Portal frame at an EXPLICIT rotation and
        // seats the opening over the island centre (origin) — that centring is what makes the centre-based 8:1 twin
        // maths land a cross-dimension frame block-exact in XZ. For EVERY rotation the bottom bar must sit AT origin and
        // the opening column must be air one block up (the opening is directly above the anchor, which seats at origin,
        // so this holds for all rotations). The frame must also stay a REPAIRABLE ruin: crying obsidian present, no lit
        // nether-portal block. This is the CI-checkable half of the fix (the cross-dimension traversal is a manual verify).
        final ServerLevel level = helper.getLevel();
        final Id poolId = Id.of("skyseed:ruined_portal/portal");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "ruined_portal/portal pool must be registered");
        for (final Rotation rot : Rotation.values()) {
            final BlockPos origin = helper.absolutePos(new BlockPos(8, 3, 8));
            // Wipe the work area between rotations so a previous stamp can't mask a gap in this one.
            for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-4, -2, -4), origin.offset(4, 8, 4))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            Jigsaw.placeSinglePiece(level, Lookup.templatePool(level.registryAccess(), poolId), origin, rot);
            final BlockState atOrigin = level.getBlockState(origin);
            helper.assertTrue(atOrigin.is(Blocks.OBSIDIAN) || atOrigin.is(Blocks.CRYING_OBSIDIAN),
                    "the frame's bottom bar should seat AT origin for rotation " + rot + ", was " + atOrigin);
            helper.assertTrue(level.getBlockState(origin.above()).isAir(),
                    "the portal opening should sit one block above origin for rotation " + rot);
            boolean crying = false, obsidian = false, litPortal = false;
            for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-3, -1, -3), origin.offset(3, 6, 3))) {
                final BlockState st = level.getBlockState(p);
                crying |= st.is(Blocks.CRYING_OBSIDIAN);
                obsidian |= st.is(Blocks.OBSIDIAN);
                litPortal |= st.is(Blocks.NETHER_PORTAL);
            }
            helper.assertTrue(obsidian, "the ruined portal should place its obsidian frame for rotation " + rot);
            helper.assertTrue(crying, "the ruined portal should stay a repairable ruin (crying obsidian) for rotation " + rot);
            helper.assertTrue(!litPortal, "the ruined portal must stay unlit (no nether-portal block) for rotation " + rot);
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void largeNetherSeedsAreFullSizeNetherNative(GameTestHelper helper) {
        // The Large variants of the 5 Tier-2 Nether-native seeds (SKYNETHERPLAN): same biome content, much bigger
        // (radius 11-17). Each is the_nether-only and grows a LARGE island carrying its surface block.
        final ServerLevel overworld = helper.getLevel();
        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        record L(String theme, Block surface) {}
        final L[] cases = {
            new L("nether_rocky_large", Blocks.NETHERRACK),
            new L("nether_lava_large", Blocks.BASALT),
            new L("nether_forest_large", Blocks.CRIMSON_NYLIUM),
            new L("nether_soul_large", Blocks.SOUL_SAND),
            new L("nether_basalt_large", Blocks.BASALT),
        };
        long seed = 200L;
        for (L c : cases) {
            final IslandTheme t = theme(nether, c.theme());
            helper.assertTrue(t.baseValidIn(Level.NETHER.location().toString()), c.theme() + " must implement the_nether");
            helper.assertTrue(!t.baseValidIn(Level.OVERWORLD.location().toString()), c.theme() + " must be the_nether-only");
            final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), t, wastes,
                    RandomSource.create(seed++));
            helper.assertTrue(p.blocks().size() > 1500,
                    c.theme() + " should be a LARGE island (>1500 blocks), was " + p.blocks().size());
            boolean surface = false;
            for (IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().is(c.surface())) surface = true;
            }
            helper.assertTrue(surface, c.theme() + " should carry its surface block " + c.surface());
        }
        helper.succeed();
    }

    /** The index of the first rare structure in {@code theme} whose jigsaw pool path equals {@code poolPath}, or -1. */
    private static int rareIndex(IslandTheme theme, String poolPath) {
        final var list = theme.rareStructures();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).jigsaw().pool().path().equals(poolPath)) {
                return i;
            }
        }
        return -1;
    }

    @GameTest(template = REGION)
    public static void blazeRoomRollsOnLargeNetherSeeds(GameTestHelper helper) {
        // The surprise blaze spawner room (SKYNETHERPLAN): a 5% rare_structures roll on each of the 5 Large Nether
        // seeds. (Its on-demand debug seed is auto-generated from these hosts now, not a hand-made theme.)
        final ServerLevel overworld = helper.getLevel();
        for (String t : new String[] { "nether_rocky_large", "nether_lava_large", "nether_forest_large",
                "nether_soul_large", "nether_basalt_large" }) {
            final IslandTheme nt = theme(overworld, t);
            helper.assertTrue(nt.rareStructures().stream().anyMatch(
                            rs -> rs.jigsaw().pool().path().equals("nether_fortress/blaze_room")),
                    t + " should carry the 5% blaze spawner room rare structure");
        }
        // forcedRare germinates it on demand on a host theme — the same path the auto debug seed drives.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.NETHER_WASTES);
        final IslandTheme host = theme(nether, "nether_rocky_large");
        final int idx = rareIndex(host, "nether_fortress/blaze_room");
        helper.assertTrue(idx >= 0, "nether_rocky_large should host the blaze room rare structure");
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), host, wastes,
                RandomSource.create(140L), DebugForce.rare(idx));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("nether_fortress/blaze_room")),
                "forcing the blaze-room rare structure should assemble its jigsaw");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bastionRemnantRollsOnBastionBiomeLargeSeeds(GameTestHelper helper) {
        // A ruined bastion remnant (crying obsidian + cracked polished blackstone) is a 5% rare_structures roll on the
        // three bastion-biome Large Nether seeds — the Nether-wastes Rocky, the crimson/warped Forest and the soul-sand
        // Soul — but NOT the basalt deltas or the lava sea (the vanilla rule). Its on-demand debug seed is auto-generated.
        final ServerLevel overworld = helper.getLevel();
        for (String t : new String[] { "nether_rocky_large", "nether_forest_large", "nether_soul_large" }) {
            helper.assertTrue(theme(overworld, t).rareStructures().stream().anyMatch(
                            rs -> rs.jigsaw().pool().path().equals("bastion/remnant")),
                    t + " should carry the 5% bastion remnant rare structure");
        }
        for (String t : new String[] { "nether_basalt_large", "nether_lava_large" }) {
            helper.assertTrue(theme(overworld, t).rareStructures().stream().noneMatch(
                            rs -> rs.jigsaw().pool().path().equals("bastion/remnant")),
                    t + " must not carry the bastion remnant (no bastions in the basalt deltas or the lava sea)");
        }
        // forcedRare germinates it on demand on a host theme — the same path the auto debug seed drives.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.NETHER_WASTES);
        final IslandTheme host = theme(nether, "nether_rocky_large");
        final int idx = rareIndex(host, "bastion/remnant");
        helper.assertTrue(idx >= 0, "nether_rocky_large should host the bastion remnant rare structure");
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), host, wastes,
                RandomSource.create(77L), DebugForce.rare(idx));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("bastion/remnant")),
                "forcing the bastion-remnant rare structure should assemble its jigsaw");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void debugStreetsSeedIsADeepJigsawSpike(GameTestHelper helper) {
        // SKYJIGSAWPLAN Phase 0 spike: a throwaway creative seed whose jigsaw recurses (depth 6) through a
        // self-connecting street pool, so the network branches, twists and — on a real island — runs out over the
        // void. The over-void sprawl and its reach are an in-world smoke test (throw the seed); here we just guard
        // the wiring — a deep jigsaw into the start pool, carried as a jigsaw site on the plan.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme streets = theme(overworld, "debug_streets");
        helper.assertTrue(streets.jigsaw().isPresent(), "debug_streets must have a jigsaw config");
        helper.assertTrue(streets.jigsaw().get().pool().path().equals("debug_streets/start"),
                "debug_streets must start from its start pool");
        helper.assertTrue(streets.jigsaw().get().depth() >= 5,
                "debug_streets must recurse deep enough to sprawl (got depth " + streets.jigsaw().get().depth() + ")");
        helper.assertTrue(streets.jigsaw().get().reach() > 0,
                "debug_streets must set reach > 0 so the path/bridge surfacing pass runs");
        final BlockPos c = new BlockPos(40, 80, 40);
        final IslandPlan p = IslandGenerator.planIsland(overworld, c, streets, overworld.getBiome(c),
                RandomSource.create(42L));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("debug_streets/start")),
                "the debug streets seed should carry its start jigsaw site");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void pathSurfacerResolvesMarkersIntoPathsAndBridges(GameTestHelper helper) {
        // SKYJIGSAWPLAN §3a: a connective piece leaves a PURPLE_WOOL marker one block above each path tile;
        // PathSurfacer turns a marker over ground into a dirt path and a marker over void into a self-railing
        // wooden bridge, then clears the markers. Hand-build a strip: ground for x=5..7, open void for x=8..9.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0));
        final int y = 5, z = 7;
        for (int x = 5; x <= 7; x++) { // ground: dirt fill under a grass deck tile
            level.setBlock(base.offset(x, y - 1, z), Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(base.offset(x, y, z), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        for (int x = 5; x <= 9; x++) { // a marker one block above every path tile (ground x5..7, void x8..9)
            level.setBlock(base.offset(x, y + 1, z), PathSurfacer.MARKER.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        // A tree trunk left standing over a ground path tile (trees are placed before structures) — resolve must strip it.
        level.setBlock(base.offset(6, y + 2, z), Blocks.OAK_LOG.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(base.offset(6, y + 3, z), Blocks.OAK_LOG.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(base.offset(6, y + 4, z), Blocks.OAK_LEAVES.defaultBlockState(), Block.UPDATE_CLIENTS);

        PathSurfacer.resolve(level, base.offset(7, y, z), 6);

        for (int x = 5; x <= 7; x++) { // ground tiles -> a worn dirt path
            helper.assertTrue(level.getBlockState(base.offset(x, y, z)).is(Blocks.DIRT_PATH),
                    "ground deck x=" + x + " should be a dirt path");
        }
        // The tree trunk/canopy over the road is gone.
        helper.assertTrue(level.getBlockState(base.offset(6, y + 2, z)).isAir(), "a tree trunk over a road should be stripped");
        helper.assertTrue(level.getBlockState(base.offset(6, y + 4, z)).isAir(), "the tree canopy over a road should be stripped");
        helper.assertTrue(level.getBlockState(base.offset(8, y, z)).is(Blocks.OAK_SLAB), "void deck should be a slab");
        helper.assertTrue(level.getBlockState(base.offset(9, y, z)).is(Blocks.OAK_SLAB), "void deck should be a slab");
        // The exposed (over-void) side of a bridge tile gets an edge beam + a fence railing.
        helper.assertTrue(level.getBlockState(base.offset(8, y, z + 1)).is(Blocks.OAK_PLANKS), "bridge edge beam");
        helper.assertTrue(level.getBlockState(base.offset(8, y + 1, z + 1)).is(Blocks.OAK_FENCE), "bridge railing");
        // Markers are all gone.
        for (int x = 5; x <= 9; x++) {
            helper.assertTrue(!level.getBlockState(base.offset(x, y + 1, z)).is(PathSurfacer.MARKER),
                    "marker at x=" + x + " should be cleared");
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void pathSurfacerSupportsFloatingFloors(GameTestHelper helper) {
        // A solid lot floor over the void gets a dirt foundation (any material — here sandstone, proving it is not
        // oak-specific). Over PURE void it's a short stub (no long pillar into nothing); over ground within reach it
        // connects down to that ground. A floor already on solid ground is left alone, and an empty (air) lane deck
        // gets NO foundation, so the bridges stay floating.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0));
        final int deckY = 11; // supportFloatingFloors reads origin.Y - 1 as the floor level
        level.setBlock(base.offset(18, deckY, 20), Blocks.SANDSTONE.defaultBlockState(), Block.UPDATE_CLIENTS); // pure void below
        level.setBlock(base.offset(14, deckY, 20), Blocks.SPRUCE_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS); // over ground
        level.setBlock(base.offset(14, deckY - 5, 20), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);  // the ground below it
        level.setBlock(base.offset(22, deckY - 1, 20), Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);  // ground
        level.setBlock(base.offset(22, deckY, 20), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS); // on ground
        level.setBlock(base.offset(16, deckY, 20), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS); // a lane deck (air) over void

        PathSurfacer.supportFloatingFloors(level, base.offset(20, deckY + 1, 20), 6);

        helper.assertTrue(level.getBlockState(base.offset(18, deckY - 2, 20)).is(Blocks.DIRT),
                "the pure-void floor should get a short stub foundation");
        helper.assertTrue(level.getBlockState(base.offset(18, deckY - 3, 20)).isAir(),
                "the pure-void stub should stop short, not pillar into nothing");
        helper.assertTrue(level.getBlockState(base.offset(14, deckY - 4, 20)).is(Blocks.DIRT),
                "a floor over ground should connect its foundation down to that ground");
        helper.assertTrue(level.getBlockState(base.offset(22, deckY - 2, 20)).isAir(),
                "a floor already on solid ground should not be stilted");
        helper.assertTrue(level.getBlockState(base.offset(16, deckY - 1, 20)).isAir(),
                "an empty lane deck over the void should NOT be stilted (it stays a floating bridge)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void pathSurfacerStiltsDescendThroughWater(GameTestHelper helper) {
        // BWGSWAMPVILLAGEPLAN #73: a stilted bayou lot floor over WATER hangs wooden legs down THROUGH the water to the
        // bed — unlike supportFloatingFloors/supportTrestles, which stop at the first non-air block (the water surface).
        // Build a 2×2 floor patch (so at least one even/even stilt column falls inside it) over a water column on a mud bed.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(2, 0, 2));
        final int floorY = 12, bedY = 7;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                level.setBlock(base.offset(dx, floorY, dz), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS); // lot floor
                for (int wy = bedY + 1; wy < floorY; wy++) {
                    level.setBlock(base.offset(dx, wy, dz), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS); // swamp water
                }
                level.setBlock(base.offset(dx, bedY, dz), Blocks.MUD.defaultBlockState(), Block.UPDATE_CLIENTS); // the bed (solid)
            }
        }
        // A second 2×2 floor patch over PURE void (nothing solid within the search) — a stilt must NOT dangle a leg here.
        for (int dx = 3; dx <= 4; dx++) {
            for (int dz = 3; dz <= 4; dz++) {
                level.setBlock(base.offset(dx, floorY, dz), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }

        PathSurfacer.supportStilts(level, base.offset(0, floorY + 1, 0), 4, Blocks.OAK_LOG.defaultBlockState());

        boolean legInWater = false, legAtBedTop = false, voidLeg = false;
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                if (level.getBlockState(base.offset(dx, floorY - 1, dz)).is(Blocks.OAK_LOG)) legInWater = true;   // just under the floor
                if (level.getBlockState(base.offset(dx, bedY + 1, dz)).is(Blocks.OAK_LOG)) legAtBedTop = true;    // resting on the bed
            }
        }
        for (int dx = 3; dx <= 4; dx++) {
            for (int dz = 3; dz <= 4; dz++) {
                if (level.getBlockState(base.offset(dx, floorY - 1, dz)).is(Blocks.OAK_LOG)) voidLeg = true;
            }
        }
        helper.assertTrue(legInWater, "a stilt leg should fill the water column just under the floor");
        helper.assertTrue(legAtBedTop, "the stilt leg should descend through the water to rest on the bed");
        helper.assertTrue(!voidLeg, "a floor over pure void must NOT hang a stilt leg (no dangling into the void)");
        // The bed itself is untouched and the leg does not pillar below it.
        helper.assertTrue(level.getBlockState(base.offset(0, bedY, 0)).is(Blocks.MUD), "the bed should be left intact");
        helper.assertTrue(!level.getBlockState(base.offset(0, bedY - 1, 0)).is(Blocks.OAK_LOG), "the leg must stop at the bed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void pathSurfacerBoardwalksOverWater(GameTestHelper helper) {
        // BWGSWAMPVILLAGEPLAN #73: resolveStilted lays a plank boardwalk on posts and rails ONLY the open-water edges —
        // never a lane tile (kept walkable) and never a solid block (a house floor/plaza the walkway meets), so it can
        // neither overwrite a house nor fence a road shut. 2×2 marker patch over water on a mud bed; a "house floor"
        // abuts the −X edge and must be left untouched (no beam over it, no rail into it), while an open edge IS railed.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(2, 0, 2));
        final int deckY = 11, bedY = 7;
        for (int dx = 3; dx <= 4; dx++) {
            for (int dz = 5; dz <= 6; dz++) {
                for (int wy = bedY + 1; wy < deckY; wy++) {
                    level.setBlock(base.offset(dx, wy, dz), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                level.setBlock(base.offset(dx, bedY, dz), Blocks.MUD.defaultBlockState(), Block.UPDATE_CLIENTS);
                level.setBlock(base.offset(dx, deckY + 1, dz), PathSurfacer.MARKER.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        level.setBlock(base.offset(2, deckY, 5), Blocks.SPRUCE_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS); // a house floor

        PathSurfacer.resolveStilted(level, base.offset(3, deckY, 5), 4,
                Blocks.OAK_SLAB.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                Blocks.OAK_FENCE.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState());

        boolean anyPost = false;
        for (int dx = 3; dx <= 4; dx++) {
            for (int dz = 5; dz <= 6; dz++) {
                helper.assertTrue(level.getBlockState(base.offset(dx, deckY, dz)).is(Blocks.OAK_SLAB),
                        "every lane tile over water should become a plank boardwalk deck (slab)");
                if (level.getBlockState(base.offset(dx, deckY - 1, dz)).is(Blocks.OAK_LOG)) {
                    anyPost = true; // a sparse pier post under the walkway
                }
            }
        }
        helper.assertTrue(anyPost, "the boardwalk should drop a sparse pier post under the walkway");
        // Rails DO appear along the open-water perimeter of the patch.
        boolean anyFence = false;
        for (int x = 1; x <= 7 && !anyFence; x++) {
            for (int zz = 3; zz <= 8; zz++) {
                if (level.getBlockState(base.offset(x, deckY + 1, zz)).is(Blocks.OAK_FENCE)) {
                    anyFence = true;
                    break;
                }
            }
        }
        helper.assertTrue(anyFence, "an over-water boardwalk should be railed along its open-water edges");
        // ...but the solid house-floor neighbour is untouched: not overwritten, and no rail intrudes above it.
        helper.assertTrue(level.getBlockState(base.offset(2, deckY, 5)).is(Blocks.SPRUCE_PLANKS),
                "an adjacent house floor must NOT be overwritten by the boardwalk");
        helper.assertTrue(level.getBlockState(base.offset(2, deckY + 1, 5)).isAir(),
                "no rail should intrude above an adjacent house floor (that would fence the road/door)");
        helper.assertTrue(!level.getBlockState(base.offset(3, deckY + 1, 5)).is(PathSurfacer.MARKER),
                "the markers should be cleared");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void snowCoverCapsHighestBlock(GameTestHelper helper) {
        // The snow post-pass lays a layer on the HIGHEST block of every column — so it lands on a building roof and a
        // tree canopy, not just the open ground beneath them. Full blocks / stairs / leaves receive it; a fence
        // (thin) does not, and an open-void column gets nothing.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0)); // region is 16x24x16 — keep everything inside
        final int y = 6;
        level.setBlock(base.offset(4, y, 4), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS); // open ground
        level.setBlock(base.offset(6, y + 4, 4), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS); // a roof, higher up
        level.setBlock(base.offset(8, y + 3, 4), Blocks.OAK_LEAVES.defaultBlockState(), Block.UPDATE_CLIENTS); // a tree canopy
        level.setBlock(base.offset(10, y, 4), Blocks.OAK_FENCE.defaultBlockState(), Block.UPDATE_CLIENTS); // thin — no snow

        PathSurfacer.snowCover(level, base.offset(2, y - 2, 2), base.offset(13, y + 12, 6), 1.0f, level.getRandom());

        helper.assertTrue(level.getBlockState(base.offset(4, y + 1, 4)).is(Blocks.SNOW),
                "snow should cap the open ground");
        helper.assertTrue(level.getBlockState(base.offset(6, y + 5, 4)).is(Blocks.SNOW),
                "snow should land on the roof (the column's highest block), not the ground below it");
        helper.assertTrue(level.getBlockState(base.offset(8, y + 4, 4)).is(Blocks.SNOW),
                "snow should land on a tree canopy (leaves)");
        helper.assertTrue(level.getBlockState(base.offset(10, y + 1, 4)).isAir(),
                "a thin fence should not hold a snow layer");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void tradePostBlacksmithPlaces(GameTestHelper helper) {
        // The two large-section landmarks — the L-shaped forge and the great hall — are the FAVOURED pieces on the
        // village's large lots (weight 3 each, above the weight-1 shops), so a large lot reliably builds one of them.
        // We assert this on the pool WEIGHTS, deterministically: counting anvils/bells across an assembled village is
        // far too noisy to test reliably (the gametest origin varies per run, so the jigsaw — which seeds its assembly
        // RNG from the origin's chunk — builds a different village each run, and the rare landmark can miss all of a
        // small sample). getShuffledTemplates expands each element by its weight, so a piece's count is its weight.
        final var reg = helper.getLevel().registryAccess();
        final RandomSource rng = RandomSource.create(0L);
        final var lots = Lookup.templatePool(reg, Ids.mod("trade_post/large_lots")).value().getShuffledTemplates(rng);
        final long forge = lots.stream().filter(e -> e.toString().contains("trade_post/forge")).count();
        final long hall = lots.stream().filter(e -> e.toString().contains("trade_post/great_hall")).count();
        helper.assertTrue(forge > 0 && hall > 0,
                "the forge and great hall must both be large-lot pieces (forge=" + forge + ", hall=" + hall + ")");
        helper.assertTrue(forge > 1 && hall > 1,
                "the forge and great hall must outweigh a single (weight-1) shop on the large lots, so a large lot "
                        + "favours the bigger footprints (forge=" + forge + ", hall=" + hall + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void tradePostOverVoidUsesPiers(GameTestHelper helper) {
        // A surplus lot that lands over the void gets a plank pier (its signature: a mooring chain) from the _void
        // filler pool, instead of a floating farm; the same lot on solid ground gets the normal fields (no chain).
        // Sample several seeds (a small village may place no surplus at all) — over the void at least one should pier,
        // and on the island none ever should.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post/start"));
        final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post/fillers"));
        int voidChains = 0;
        int islandChains = 0;
        for (int iter = 0; iter < 8; iter++) {
            // (1) over the void — clear the whole region to air (incl. y0, so nothing solid sits below a lot)
            fillRegion(helper, true);
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "shop_", 4, fillers, iter);
            voidChains += countChains(helper);
            // (2) on solid ground — surplus lots should be fields, never piers
            fillRegion(helper, false);
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "shop_", 4, fillers, iter);
            islandChains += countChains(helper);
        }
        helper.assertTrue(voidChains > 0, "over the void, surplus lots should be piers (chain count=" + voidChains + ")");
        helper.assertTrue(islandChains == 0, "on the island, surplus lots should be fields, not piers (chain=" + islandChains + ")");
        helper.succeed();
    }

    /** Reset the big region: {@code void} clears every block to air; otherwise a solid dirt floor (y≤2) under air. */
    private static void fillRegion(GameTestHelper helper, boolean toVoid) {
        for (int x = 0; x <= 47; x++) {
            for (int z = 0; z <= 47; z++) {
                for (int y = 0; y <= 14; y++) {
                    helper.setBlock(new BlockPos(x, y, z), toVoid ? Blocks.AIR : (y <= 2 ? Blocks.DIRT : Blocks.AIR));
                }
            }
        }
    }

    private static int countChains(GameTestHelper helper) {
        int chains = 0;
        for (int x = 0; x <= 47; x++) {
            for (int z = 0; z <= 47; z++) {
                for (int y = 1; y <= 14; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.CHAIN)) {
                        chains++;
                    }
                }
            }
        }
        return chains;
    }

    @GameTest(template = REGION)
    public static void tradePostIsAStreetVillage(GameTestHelper helper) {
        // SKYJIGSAWPLAN Phase 1: the Trade Post is now a street village — a square radiating a depth-4 street
        // network with shops + fields hung off lot connectors, surfaced by PathSurfacer (dirt paths on the island,
        // self-railing bridges over the void). Guard the wiring; the village's look is an in-world smoke test. The
        // streets/lots pools are validated by the datapack load (a bad element reference fails the run).
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme tp = theme(overworld, "trade_post");
        helper.assertTrue(tp.jigsaw().isPresent() && tp.jigsaw().get().pool().path().equals("trade_post/start"),
                "trade_post must start from its start pool");
        helper.assertTrue(tp.jigsaw().get().depth() >= 4, "trade_post must recurse into a street network");
        helper.assertTrue(tp.jigsaw().get().reach() > 0, "trade_post must set reach for surfacing + the bed scan");
        final BlockPos c = new BlockPos(40, 80, 40);
        final IslandPlan p = IslandGenerator.planIsland(overworld, c, tp, overworld.getBiome(c), RandomSource.create(8L));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("trade_post/start")),
                "trade_post should carry its start jigsaw site");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void villageCenterIsABigVillage(GameTestHelper helper) {
        // The village_center seed is "a bigger Trade Post" laid out as a CLUSTER: the SAME building pieces via a
        // denser street skeleton (trade_post/start_dense, whose lanes weight the large/big-building section higher),
        // a deeper street network and a guaranteed 4+ shops, spread over 3 small islands ringed around a void centre
        // (cluster_offsets). Like the trade post it's biome-styled -- a desert one pulls the desert pieces.
        final ServerLevel level = helper.getLevel();
        final IslandTheme vc = theme(level, "village_center");
        helper.assertTrue(vc.jigsaw().isPresent() && vc.jigsaw().get().pool().path().equals("trade_post/start_dense"),
                "village_center must reuse the trade post village pieces (via the denser start_dense skeleton)");
        helper.assertTrue(vc.jigsaw().get().depth() > 4, "village_center must run a deeper street network than the trade post (depth 4)");
        helper.assertTrue(vc.jigsaw().get().capMin() >= 4, "village_center must guarantee at least 4 shops");
        helper.assertTrue(!vc.shape().clusterOffsets().isEmpty(),
                "village_center must be a cluster of small islands (cluster_offsets), not one huge island");
        helper.assertTrue(vc.jigsaw().get().centerpiece().map(cp -> cp.path().equals("anvil")).orElse(false),
                "village_center must set an anvil centerpiece (the capstone at the cluster's centre)");
        final var desert = level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:desert")));
        final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 80, 40), vc, desert, RandomSource.create(8L));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("trade_post_desert/start_dense")),
                "a desert village_center must use the desert village pieces (biome-styled like the trade post)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void villageCenterFavoursBigBuildings(GameTestHelper helper) {
        // The village_center assembles from start_dense, whose streets pool weights the large (big-building) section
        // higher than the trade post's — so it reads as having more forges / great halls. We assert this on the pool
        // WEIGHTS, deterministically: a per-village big-building count is far too noisy to test reliably (the gametest
        // origin varies per run; the ~1.7x bias needs a huge sample to clear the variance). getShuffledTemplates
        // expands each element by its weight, so counting the large section in that list yields exactly its weight.
        final var reg = helper.getLevel().registryAccess();
        final RandomSource rng = RandomSource.create(0L);
        final long dense = Lookup.templatePool(reg, Ids.mod("trade_post/streets_dense")).value()
                .getShuffledTemplates(rng).stream().filter(e -> e.toString().contains("street_large")).count();
        final long normal = Lookup.templatePool(reg, Ids.mod("trade_post/streets")).value()
                .getShuffledTemplates(rng).stream().filter(e -> e.toString().contains("street_large")).count();
        helper.assertTrue(dense > normal, "the village_center's dense streets must weight the large (big-building) "
                + "section higher than the trade post's (dense=" + dense + " vs trade post=" + normal + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void villageCenterpieceLandsOnSquareCentre(GameTestHelper helper) {
        // The capstone (the village center's anvil) goes by the jigsaw origin, which must be the start square's centre tile.
        // The square's lamp post stands there, so the anvil goes on the step beside it, on the square's floor: it is a
        // falling block. Without a post the centre itself is free.
        final ServerLevel level = helper.getLevel();
        final BlockPos centre = new BlockPos(24, 3, 24);
        final BlockPos origin = helper.absolutePos(centre);
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post/start"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        helper.assertTrue(helper.getBlockState(centre).is(Blocks.STONE_BRICKS) && helper.getBlockState(centre.above()).is(Blocks.OAK_FENCE),
                "the start square's lamp post must stand at origin (got " + helper.getBlockState(centre) + ")");
        final BlockPos capstone = GenerationJob.centerpieceSpot(level, origin);
        helper.assertTrue(level.getBlockState(capstone).is(Blocks.STONE_BRICK_SLAB), "the capstone must take a cell of the step beside the post (got "
                + level.getBlockState(capstone) + ")");
        helper.assertTrue(!level.getBlockState(capstone.below()).isAir() && level.getBlockState(capstone.above()).isAir(),
                "the capstone needs the floor under it and room above it");
        for (int y = 0; y <= 6; y++) {
            helper.setBlock(centre.above(y), Blocks.AIR);
        }
        helper.assertTrue(GenerationJob.centerpieceSpot(level, origin).equals(origin), "with nothing in the middle the capstone goes there");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void jigsawConfigWithPoolSwapsOnlyThePool(GameTestHelper helper) {
        // Backs JigsawConfig.withPool (the wither dimensionVariant uses to swap in a _nether pool): it must change ONLY
        // the pool. Round-trip — withPool(other).withPool(original) equalling the original — proves every other field
        // (depth, cap, golems, centerpiece, …) survived the copy.
        final var jc = theme(helper.getLevel(), "village_center").jigsaw().orElseThrow();
        final Id other = Id.of("skyseed:trade_post_desert/start");
        final var swapped = jc.withPool(other);
        helper.assertTrue(swapped.pool().equals(other), "withPool must set the new pool");
        helper.assertTrue(swapped.withPool(jc.pool()).equals(jc),
                "withPool must change only the pool (round-trip to the original pool must equal the original)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void tradePostDesertBiomeSelectsDesertPool(GameTestHelper helper) {
        // Biome-override wiring — what a forced-biome debug seed exercises. Planning the trade post in a desert biome
        // must select the desert jigsaw pool (and a sand surface), not the default plains/oak start.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme tp = theme(overworld, "trade_post");
        final var desert = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:desert")));
        final BlockPos c = new BlockPos(40, 80, 40);
        final IslandPlan p = IslandGenerator.planIsland(overworld, c, tp, desert, RandomSource.create(8L));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("trade_post_desert/start")),
                "a trade post in a desert biome should use the desert jigsaw pool");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void tradePostBiomeStylesSelectTheirPools(GameTestHelper helper) {
        // The remaining village styles: savanna gets its acacia pool; taiga and snowy share the spruce pool.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme tp = theme(overworld, "trade_post");
        final BlockPos c = new BlockPos(40, 80, 40);
        final String[][] cases = {
                {"minecraft:savanna", "trade_post_savanna/start"},
                {"minecraft:taiga", "trade_post_spruce/start"},
                {"minecraft:snowy_plains", "trade_post_spruce/start"}};
        for (String[] cs : cases) {
            final var biome = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                    .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(cs[0])));
            final IslandPlan p = IslandGenerator.planIsland(overworld, c, tp, biome, RandomSource.create(8L));
            helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals(cs[1])),
                    cs[0] + " trade post should use pool " + cs[1]);
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void hamletBiomeStylesSelectTheirPools(GameTestHelper helper) {
        // The hamlet is biome-aware like the trade post: each biome selects its own hamlet hub pool (which in turn
        // pulls that biome's trade-post shops).
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme h = theme(overworld, "hamlet");
        final BlockPos c = new BlockPos(40, 80, 40);
        final String[][] cases = {
                {"minecraft:plains", "hamlet/start"},
                {"minecraft:desert", "hamlet_desert/start"},
                {"minecraft:savanna", "hamlet_savanna/start"},
                {"minecraft:taiga", "hamlet_spruce/start"},
                {"minecraft:snowy_plains", "hamlet_spruce/start"}};
        for (String[] cs : cases) {
            final var biome = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                    .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(cs[0])));
            final IslandPlan p = IslandGenerator.planIsland(overworld, c, h, biome, RandomSource.create(8L));
            helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals(cs[1])),
                    cs[0] + " hamlet should use pool " + cs[1]);
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void hamletReusesTradePostShops(GameTestHelper helper) {
        // The hamlet starts from a small green whose lot connectors pull the trade post's lots pool, so it places the
        // same diverse profession shops, capped to 1–2. The placement is position-seeded and the gametest origin
        // varies per run, so pass each iteration as an explicit seed → five DIFFERENT hamlets; at least one lands a shop.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("hamlet/start"));
        final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post/fillers"));
        int beds = 0;
        for (int iter = 0; iter < 5; iter++) {
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 2, origin, false, "shop_", 2, fillers, iter);
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.RED_BED)) {
                            beds++;
                        }
                    }
                }
            }
        }
        helper.assertTrue(beds > 0, "5 hamlets placed no shops (red_bed=" + beds + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void tradePostBiomePiecesUseTheirWood(GameTestHelper helper) {
        // The savanna set is acacia and the shared spruce set is spruce — confirm the palette produced the right wood
        // (not oak) and the villages still place shops via the same cap/filler machinery.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        checkWood(helper, level, origin, "trade_post_savanna", Blocks.ACACIA_PLANKS);
        checkWood(helper, level, origin, "trade_post_spruce", Blocks.SPRUCE_PLANKS);
        helper.succeed();
    }

    private static void checkWood(GameTestHelper helper, ServerLevel level, BlockPos origin, String pool, Block wood) {
        final var startPool = Lookup.templatePool(level.registryAccess(), Ids.mod(pool + "/start"));
        final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod(pool + "/fillers"));
        int beds = 0;
        int rightWood = 0;
        int oak = 0;
        // The village is position-seeded AND the gametest origin varies per run, so a single placement sometimes rolls
        // zero shops; sample several explicit seeds and assert across them (a shop lands in at least one, oak never).
        for (long seed = 1; seed <= 4; seed++) {
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, startPool, Id.of("minecraft:bottom"), 5, origin, false, "shop_", 3, fillers, seed);
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                        if (s.is(Blocks.RED_BED)) {
                            beds++;
                        } else if (s.is(wood)) {
                            rightWood++;
                        } else if (s.is(Blocks.OAK_PLANKS)) {
                            oak++;
                        }
                    }
                }
            }
        }
        helper.assertTrue(beds > 0, pool + " placed no shops across 4 seeds (red_bed=" + beds + ")");
        helper.assertTrue(rightWood > 0, pool + " has no " + wood + " walls (count=" + rightWood + ")");
        helper.assertTrue(oak == 0, pool + " still has oak plank walls (oak=" + oak + ")");
    }

    @GameTest(template = BIG_REGION)
    public static void tradePostVillagePlacesShops(GameTestHelper helper) {
        // Regression for the shop cap. A shop carries a job-site block (composter/lectern/barrel/fletching); the cap
        // keeps the `cap` shops nearest the centre and re-stamps the surplus lots as fields/gardens. Asserting an exact
        // count off ONE assembled village is fragile — the jigsaw is seeded from the (grid-allocated) origin chunk, so
        // which village lands, and where its shops fall relative to the scan, shifts whenever the gametest SET changes.
        // Instead sample a few deterministic villages per cap, scan the WHOLE template, and assert the two robust halves
        // of the guarantee: no village ever EXCEEDS the cap (the trim), and the cap IS reachable when enough lots place
        // (the fill). (Loads dev-generated .nbt; syncDevStructures keeps the node copy current.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post/start"));
        final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post/fillers"));
        int crops = 0;
        for (int cap = 2; cap <= 4; cap++) {
            int best = 0;
            for (long seed = 1; seed <= 3; seed++) {
                for (int x = 0; x < 48; x++) {
                    for (int z = 0; z < 48; z++) {
                        for (int y = 1; y <= 14; y++) {
                            helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR); // reset platform
                        }
                    }
                }
                Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 6, origin, false, "shop_", cap, fillers, seed);
                int villageShops = 0;
                for (int x = 0; x < 48; x++) {
                    for (int z = 0; z < 48; z++) {
                        for (int y = 1; y <= 14; y++) {
                            final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                            // One job-site block per capped small shop (all TWELVE professions). The forge (furnace /
                            // smithing table / anvil), the great hall (bell) and the fillers use none of these, so the
                            // count is exactly the kept shops. Decorations must not reuse a job site (the market stall
                            // sells produce; the animal pen's trough is now WATER, not a cauldron), or they'd be
                            // miscounted as shops.
                            if (s.is(Blocks.COMPOSTER) || s.is(Blocks.LECTERN) || s.is(Blocks.BARREL)
                                    || s.is(Blocks.FLETCHING_TABLE) || s.is(Blocks.SMOKER) || s.is(Blocks.LOOM)
                                    || s.is(Blocks.STONECUTTER) || s.is(Blocks.CARTOGRAPHY_TABLE)
                                    || s.is(Blocks.BLAST_FURNACE) || s.is(Blocks.BREWING_STAND)
                                    || s.is(Blocks.GRINDSTONE) || s.is(Blocks.CAULDRON)) {
                                villageShops++;
                            } else if (s.is(Blocks.WHEAT) || s.is(Blocks.POTATOES) || s.is(Blocks.CARROTS)) {
                                crops++; // a wheat / potato / carrot field tile
                            }
                        }
                    }
                }
                helper.assertTrue(villageShops <= cap,
                        "cap " + cap + " exceeded — kept more shops than the cap (shops=" + villageShops + ")");
                best = Math.max(best, villageShops);
            }
            helper.assertTrue(best == cap,
                    "no sampled village reached the capped " + cap + " shops (best=" + best + ") — the fill is unreachable");
        }
        helper.assertTrue(crops > 0, "villages placed no crop fields (crops=" + crops + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void tradePostDesertVillageIsSandstone(GameTestHelper helper) {
        // Biome diversity: a desert biome override swaps in the sand/sandstone piece set (its own jigsaw pool), built
        // by the same generator from a desert palette. Assemble it and confirm the buildings are sandstone — not oak —
        // while the shop cap + filler machinery still place shops and fields. (Loads dev-generated .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post_desert/start"));
        final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod("trade_post_desert/fillers"));
        int beds = 0;
        int sandstone = 0;
        int oakWall = 0;
        // Position-seeded AND the gametest origin varies per run, so a single placement sometimes rolls zero shops;
        // sample several explicit seeds and assert across them (a shop in at least one, oak in none).
        for (long seed = 1; seed <= 4; seed++) {
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "shop_", 3, fillers, seed);
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                        if (s.is(Blocks.RED_BED)) {
                            beds++;
                        } else if (s.is(Blocks.SMOOTH_SANDSTONE)) {
                            sandstone++;
                        } else if (s.is(Blocks.OAK_PLANKS)) {
                            oakWall++;
                        }
                    }
                }
            }
        }
        helper.assertTrue(beds > 0, "desert village placed no shops across 4 seeds (red_bed=" + beds + ")");
        helper.assertTrue(sandstone > 0, "desert village has no sandstone walls (smooth_sandstone=" + sandstone + ")");
        helper.assertTrue(oakWall == 0, "desert village still has oak plank walls (oak_planks=" + oakWall + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bwgAllVillageBandsWiredOnTradePost(GameTestHelper helper) {
        // First-party BWG village compat (BWGVILLAGEPLAN): the trade_post theme gains a band for each of BWG's 6 village
        // styles, each swapping the jigsaw to its own village_<style> pool set, PREPENDED ahead of the base vanilla
        // catch-alls so it wins the first-match. Inert without BWG (the biome ids never match). Regression guard for the
        // style↔biome map + a stale staged datapack copy.
        final IslandTheme resolved = Themes.resolve(helper.getLevel().registryAccess(), Id.of("skyseed:trade_post"));
        helper.assertTrue(resolved != null, "trade_post must resolve");
        final String[][] map = {
            {"biomeswevegone:skyris_vale", "village_skyris/start"},
            {"biomeswevegone:forgotten_forest", "village_forgotten/start"},
            {"biomeswevegone:cika_woods", "village_pumpkin_patch/start"},
            {"biomeswevegone:pumpkin_valley", "village_pumpkin_patch/start"},
            {"biomeswevegone:red_rock_valley", "village_red_rock/start"},
            {"biomeswevegone:weeping_witch_forest", "village_salem/start"},
            {"biomeswevegone:cypress_swamplands", "village_swamp/start"},
            {"biomeswevegone:cypress_wetlands", "village_swamp/start"},
        };
        for (final String[] pair : map) {
            final BiomeOverride b = bandFor(resolved, pair[0]);
            helper.assertTrue(b != null, "trade_post should gain a " + pair[0] + " village band");
            helper.assertTrue(b.jigsaw().isPresent() && b.jigsaw().get().pool().path().equals(pair[1]),
                    pair[0] + " band must assemble skyseed:" + pair[1]);
        }
        // Prepended ahead of the base desert band (a vanilla catch-all in trade_post).
        final var bands = resolved.biomeOverrides();
        int bwgIdx = -1, baseIdx = -1;
        for (int i = 0; i < bands.size(); i++) {
            if (bwgIdx < 0 && bands.get(i).biomes().contains("biomeswevegone:skyris_vale")) bwgIdx = i;
            if (baseIdx < 0 && bands.get(i).biomes().contains("minecraft:desert")) baseIdx = i;
        }
        helper.assertTrue(bwgIdx >= 0 && baseIdx >= 0 && bwgIdx < baseIdx,
                "the BWG bands (skyris idx " + bwgIdx + ") must be prepended ahead of the base desert band (idx " + baseIdx + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void bwgVillageStylesAssemble(GameTestHelper helper) {
        // Every BWG village style's jigsaw pool assembles cleanly on a flat pad (validates the per-style pool refs +
        // that the mod-id .nbt load): each places buildings (beds → villagers). BWG blocks resolve to AIR without BWG,
        // so we assert the vanilla-surviving beds. skyris is covered by bwgSkyrisVillageAssembles.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        for (final String style : new String[]{"village_forgotten", "village_pumpkin_patch", "village_red_rock",
                "village_salem", "village_swamp"}) {
            final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod(style + "/start"));
            final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod(style + "/fillers"));
            int beds = 0;
            for (long seed = 1; seed <= 8 && beds == 0; seed++) {
                for (int x = 4; x <= 44; x++) {
                    for (int z = 4; z <= 44; z++) {
                        for (int y = 1; y <= 14; y++) {
                            helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                        }
                    }
                }
                Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "shop_", 3, fillers, seed);
                for (int x = 4; x <= 44; x++) {
                    for (int z = 4; z <= 44; z++) {
                        for (int y = 1; y <= 14; y++) {
                            if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.RED_BED)) beds++;
                        }
                    }
                }
            }
            helper.assertTrue(beds > 0, style + " placed no buildings (beds=0) across 8 seeds — pool ref or .nbt broken");
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bwgHamletAndCenterBandsWired(GameTestHelper helper) {
        // BWGVILLAGEPLAN Phase 3: the Hamlet + Village-Center tiers gain the same 6 BWG style bands as the trade post,
        // each wired to that style's hamlet_start (hamlet) / start_dense (village_center) pool. Inert without BWG.
        final var reg = helper.getLevel().registryAccess();
        final IslandTheme hamlet = Themes.resolve(reg, Id.of("skyseed:hamlet"));
        final IslandTheme center = Themes.resolve(reg, Id.of("skyseed:village_center"));
        helper.assertTrue(hamlet != null && center != null, "hamlet + village_center must resolve");
        final String[][] styleBiome = {
            {"village_skyris", "biomeswevegone:skyris_vale"},
            {"village_forgotten", "biomeswevegone:forgotten_forest"},
            {"village_pumpkin_patch", "biomeswevegone:cika_woods"},
            {"village_red_rock", "biomeswevegone:red_rock_valley"},
            {"village_salem", "biomeswevegone:weeping_witch_forest"},
            {"village_swamp", "biomeswevegone:cypress_swamplands"},
        };
        for (final String[] sb : styleBiome) {
            final BiomeOverride hb = bandFor(hamlet, sb[1]);
            helper.assertTrue(hb != null && hb.jigsaw().isPresent()
                            && hb.jigsaw().get().pool().path().equals(sb[0] + "/hamlet_start"),
                    "hamlet " + sb[1] + " must wire skyseed:" + sb[0] + "/hamlet_start");
            final BiomeOverride cb = bandFor(center, sb[1]);
            helper.assertTrue(cb != null && cb.jigsaw().isPresent()
                            && cb.jigsaw().get().pool().path().equals(sb[0] + "/start_dense"),
                    "village_center " + sb[1] + " must wire skyseed:" + sb[0] + "/start_dense");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void bwgHamletAndCenterAssemble(GameTestHelper helper) {
        // The hamlet_start (a green + capped shops) and start_dense (the dense street network) pools assemble on a flat
        // pad. Covers skyris (vanilla foundation) + pumpkin_patch (a BWG dacite foundation — the style whose square
        // anchor cell needed the jigsaw-mod-name strip). Asserts buildings (beds) place. BWG blocks resolve to AIR here.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        for (final String style : new String[]{"village_skyris", "village_pumpkin_patch"}) {
            for (final String[] pc : new String[][]{{"hamlet_start", "2"}, {"start_dense", "6"}}) {
                final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod(style + "/" + pc[0]));
                final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod(style + "/fillers"));
                final int cap = Integer.parseInt(pc[1]);
                int beds = 0;
                for (long seed = 1; seed <= 8 && beds == 0; seed++) {
                    for (int x = 4; x <= 44; x++) {
                        for (int z = 4; z <= 44; z++) {
                            for (int y = 1; y <= 14; y++) {
                                helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                            }
                        }
                    }
                    Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 6, origin, false, "shop_", cap, fillers, seed);
                    for (int x = 4; x <= 44; x++) {
                        for (int z = 4; z <= 44; z++) {
                            for (int y = 1; y <= 14; y++) {
                                if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.RED_BED)) beds++;
                            }
                        }
                    }
                }
                helper.assertTrue(beds > 0, style + "/" + pc[0] + " placed no buildings (beds=0) — pool ref or anchor broken");
            }
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bwgVillageDecorVariety(GameTestHelper helper) {
        // BWGVILLAGEPLAN Phase 4: the enriched fillers pool registers the new Phase-4 decorations for a style. Checked
        // on the pool CONTENTS (deterministic) — asserting a specific decoration lands in an assembled village is too
        // noisy (the gametest origin varies per run, so the random filler draw differs; the flora even flaked across 8
        // seeds). getShuffledTemplates expands each element by its weight, so the new pieces just have to appear.
        // (The pieces' .nbt actually assembling is covered by bwg_village_styles_assemble drawing the cap fillers.)
        final var reg = helper.getLevel().registryAccess();
        final RandomSource rng = RandomSource.create(0L);
        final var fillers = Lookup.templatePool(reg, Ids.mod("village_skyris/fillers")).value().getShuffledTemplates(rng);
        for (final String piece : new String[]{"house_porch", "house_long", "grove", "animal_pen", "market_stall"}) {
            helper.assertTrue(fillers.stream().anyMatch(e -> e.toString().contains("village_skyris/" + piece)),
                    "the skyris fillers pool must include the new Phase-4 decoration " + piece);
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void villageOffersEveryProfession(GameTestHelper helper) {
        // Every vanilla villager job profession is obtainable in principle: 12 small shops in the `lots` pool (each a
        // distinct job site) + toolsmith (the forge in large_lots). Checked deterministically on the pool contents, for
        // both the vanilla trade post and a BWG village. Guards against a profession being dropped from the roster.
        final var reg = helper.getLevel().registryAccess();
        final RandomSource rng = RandomSource.create(0L);
        final String[] shops = {"shop_farmer", "shop_librarian", "shop_fisherman", "shop_fletcher", "shop_mason",
            "shop_cartographer", "shop_shepherd", "shop_butcher", "shop_armorer", "shop_cleric",
            "shop_weaponsmith", "shop_leatherworker"};
        for (final String pool : new String[]{"trade_post", "village_skyris"}) {
            final var lots = Lookup.templatePool(reg, Ids.mod(pool + "/lots")).value().getShuffledTemplates(rng);
            for (final String shop : shops) {
                helper.assertTrue(lots.stream().anyMatch(e -> e.toString().contains(pool + "/" + shop)),
                        pool + " lots must include " + shop + " — every profession must be obtainable in principle");
            }
            final var large = Lookup.templatePool(reg, Ids.mod(pool + "/large_lots")).value().getShuffledTemplates(rng);
            helper.assertTrue(large.stream().anyMatch(e -> e.toString().contains(pool + "/forge")),
                    pool + " large_lots must include the forge (the toolsmith)");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void bwgSkyrisVillageAssembles(GameTestHelper helper) {
        // The skyris village jigsaw assembles on a flat pad: the cap places buildings (beds → villagers) on the
        // skyris-styled square (polished andesite) with light-blue glass windows. The BWG blocks (skyris_planks/…)
        // resolve to AIR without BWG on the classpath, so we assert only the vanilla-surviving markers + the village
        // MECHANICS, and that it is NOT the plains set (no oak planks). This validates the pool refs + the mod-id .nbt
        // load cleanly. (Loads dev-generated .nbt; syncDevStructures keeps the node copy current.)
        // The assembly is seeded from (featureSeed ^ ABSOLUTE origin), and the runner drops this test somewhere else
        // whenever the suite's layout shifts, so a few fixed seeds sample DIFFERENT villages between runs and now and then
        // none seats a house in the scan box. So sample until every positive marker has appeared (as on the 26.1.2 node);
        // oak (the plains set) is checked on every seed we sample, so a wrong-style wiring still fails.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("village_skyris/start"));
        final var fillers = Lookup.templatePool(level.registryAccess(), Ids.mod("village_skyris/fillers"));
        int beds = 0, andesite = 0, blueGlass = 0, oak = 0;
        for (long seed = 1; seed <= 16 && (beds == 0 || andesite == 0 || blueGlass == 0); seed++) {
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "shop_", 3, fillers, seed);
            for (int x = 4; x <= 44; x++) {
                for (int z = 4; z <= 44; z++) {
                    for (int y = 1; y <= 14; y++) {
                        final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                        if (s.is(Blocks.RED_BED)) beds++;
                        else if (s.is(Blocks.POLISHED_ANDESITE)) andesite++;
                        else if (s.is(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE)) blueGlass++;
                        else if (s.is(Blocks.OAK_PLANKS)) oak++;
                    }
                }
            }
        }
        helper.assertTrue(beds > 0, "skyris village placed no beds across the sampled seeds (buildings/villagers missing)");
        helper.assertTrue(andesite > 0, "skyris village square/foundation (polished_andesite) missing");
        helper.assertTrue(blueGlass > 0, "skyris village windows (light_blue_stained_glass_pane) missing — wrong style assembled");
        helper.assertTrue(oak == 0, "skyris village must not use the plains oak set (oak_planks=" + oak + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherFortressIsNetherNativeWithFortressJigsaw(GameTestHelper helper) {
        // Nether-native fortress island (SKYNETHERPLAN): a netherrack island that assembles the fortress jigsaw — a keep
        // with a caged blaze spawner, self-connecting arcaded bridge spans out over the void, wart-garden ends. The
        // structure itself is placed later by the generation job, so the plan carries it as a jigsaw site.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme nf = theme(overworld, "nether_fortress");
        helper.assertTrue(nf.baseValidIn(Level.NETHER.location().toString()), "nether_fortress must implement the_nether");
        helper.assertTrue(!nf.baseValidIn(Level.OVERWORLD.location().toString()), "nether_fortress must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        helper.assertTrue(IslandGenerator.formValidFor(nf, wastes, 64, Level.NETHER.location().toString()),
                "nether_fortress should grow in the Nether");

        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), nf, wastes,
                RandomSource.create(131L));
        boolean netherrack = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
        }
        helper.assertTrue(netherrack, "the nether fortress island should be a netherrack island");
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("nether_fortress/start")),
                "the nether fortress island should assemble the fortress jigsaw (start pool = the keep)");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void netherFortressAssemblesABoundedBridge(GameTestHelper helper) {
        // Assemble the fortress jigsaw with the production span_ cap, in a dozen layouts, and confirm the pieces chain AND
        // stay bounded: the keep places exactly one (blaze) spawner, something is docked at its gate, and the cap (≤ 8
        // span_ pieces, surplus re-stamped as wart-garden ends) keeps it a compact fortress — not a runaway sprawl that
        // fills the 48² template. (Loads dev-generated .nbt; syncDevStructures keeps the node copy current.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("nether_fortress/start"));
        final var ends = Lookup.templatePool(level.registryAccess(), Ids.mod("nether_fortress/ends"));
        int longest = 0;
        for (long seed = 1; seed <= 12; seed++) {
            for (final BlockPos p : BlockPos.betweenClosed(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(47, 23, 47)))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "span_", 8, ends, seed);
            int spawners = 0, netherBrick = 0, beyondTheKeep = 0;
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 1; y <= 16; y++) {
                        final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                        if (s.is(Blocks.SPAWNER)) {
                            spawners++;
                        } else if (s.is(Blocks.NETHER_BRICKS)) {
                            netherBrick++;
                            beyondTheKeep += Math.max(Math.abs(x - 24), Math.abs(z - 24)) > 5 ? 1 : 0; // the keep reaches 5 out
                        }
                    }
                }
            }
            final String where = "seed " + seed + " at " + origin.toShortString() + ": ";
            helper.assertTrue(spawners == 1, where + "the keep must place exactly one blaze spawner (got " + spawners + ")");
            // A short bridge end docks straight onto the keep in 2 layouts out of 11, so this counts any piece. A keep that
            // reached past its gate would have none, without an error: the jigsaw drops a piece that touches another one.
            helper.assertTrue(beyondTheKeep > 0, where + "the keep must have a bridge at its gate");
            helper.assertTrue(netherBrick < 1400, where + "the span_ cap should keep it bounded, not sprawling (got " + netherBrick + ")");
            longest = Math.max(longest, beyondTheKeep);
        }
        helper.assertTrue(longest > 60, "no layout grew a real bridge (most nether brick beyond the keep: " + longest + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bastionIsNetherNativeWithBastionJigsaw(GameTestHelper helper) {
        // Nether-native bastion remnant island: a blackstone island that assembles the hand-built bastion (a
        // lodestone treasure plinth, a magma-cube spawner, bastion loot). The structure is placed later by the
        // generation job, so the plan carries it as a jigsaw site.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme bastion = theme(overworld, "bastion");
        helper.assertTrue(bastion.baseValidIn(Level.NETHER.location().toString()), "bastion must implement the_nether");
        helper.assertTrue(!bastion.baseValidIn(Level.OVERWORLD.location().toString()), "bastion must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        helper.assertTrue(IslandGenerator.formValidFor(bastion, wastes, 64, Level.NETHER.location().toString()),
                "bastion should grow in the Nether");
        final var deltas = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.BASALT_DELTAS);
        helper.assertTrue(!IslandGenerator.formValidFor(bastion, deltas, 64, Level.NETHER.location().toString()),
                "the bastion should fizzle in the basalt deltas (the vanilla rule)");

        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), bastion, wastes,
                RandomSource.create(7L));
        boolean blackstone = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.BLACKSTONE)) {
                blackstone = true;
            }
        }
        helper.assertTrue(blackstone, "the bastion island should be a blackstone island");
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("bastion/bastion")),
                "the bastion should assemble the bastion jigsaw");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void piglinTradingPostIsNetherNativeWithItsJigsaw(GameTestHelper helper) {
        // Nether-native Piglin Trading Post: a blackstone island that assembles the hand-built trading-post hall and
        // grows anywhere in the Nether — including the basalt deltas, since (unlike the bastion) it has no fizzle rule.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme post = theme(overworld, "piglin_trading_post");
        helper.assertTrue(post.baseValidIn(Level.NETHER.location().toString()), "trading post must implement the_nether");
        helper.assertTrue(!post.baseValidIn(Level.OVERWORLD.location().toString()), "trading post must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        helper.assertTrue(IslandGenerator.formValidFor(post, wastes, 64, Level.NETHER.location().toString()),
                "trading post should grow in the Nether");
        final var deltas = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.BASALT_DELTAS);
        helper.assertTrue(IslandGenerator.formValidFor(post, deltas, 64, Level.NETHER.location().toString()),
                "the trading post has no fizzle rule — it should grow in the basalt deltas too");

        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), post, wastes,
                RandomSource.create(11L));
        boolean blackstone = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.BLACKSTONE)) {
                blackstone = true;
            }
        }
        helper.assertTrue(blackstone, "the trading post island should be a blackstone island");
        helper.assertTrue(p.jigsaws().stream()
                        .anyMatch(j -> j.pool().path().equals("piglin_trading_post/trading_post")),
                "the trading post should assemble its jigsaw");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void piglinTradingPostOverworldEasterEggGrowsTheCottage(GameTestHelper helper) {
        // Easter egg: thrown topside the Nether-native trading post doesn't fizzle — an overworld biome_override grows
        // a grass island and an overworld-dimensioned rare structure (chance 1.0) swaps the hall for the abandoned
        // cottage (the Hamlet's 10% rare structure).
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme post = theme(overworld, "piglin_trading_post");
        final var plains = overworld.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);
        helper.assertTrue(IslandGenerator.formValidFor(post, plains, 80, Level.OVERWORLD.location().toString()),
                "the trading post should grow (not fizzle) in the overworld");

        final IslandPlan p = IslandGenerator.planIsland(overworld, new BlockPos(40, 80, 40), post, plains,
                RandomSource.create(5L));
        boolean grass = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.GRASS_BLOCK)) {
                grass = true;
            }
        }
        helper.assertTrue(grass, "the overworld easter egg should be a grass island");
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("abandoned/cottage")),
                "the overworld easter egg should assemble the abandoned cottage");
        helper.assertTrue(p.jigsaws().stream()
                        .noneMatch(j -> j.pool().path().equals("piglin_trading_post/trading_post")),
                "the trading-post hall must not appear in the overworld");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void witherArenaIsNetherNativeWithItsJigsaw(GameTestHelper helper) {
        // Nether-native Wither Arena: the capstone venue. A blackstone island that assembles the hand-built obsidian
        // arena jigsaw, and (like the other nether structures) grows only in the Nether.
        final ServerLevel overworld = helper.getLevel();
        final IslandTheme arena = theme(overworld, "wither_arena");
        helper.assertTrue(arena.baseValidIn(Level.NETHER.location().toString()), "wither arena must implement the_nether");
        helper.assertTrue(!arena.baseValidIn(Level.OVERWORLD.location().toString()), "wither arena must be the_nether-only");

        final ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        helper.assertTrue(IslandGenerator.formValidFor(arena, wastes, 64, Level.NETHER.location().toString()),
                "wither arena should grow in the Nether");

        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40), arena, wastes,
                RandomSource.create(13L));
        boolean blackstone = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.BLACKSTONE)) {
                blackstone = true;
            }
        }
        helper.assertTrue(blackstone, "the wither arena island should be a blackstone island");
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().equals("wither_arena/wither_arena")),
                "the wither arena should assemble its jigsaw");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void forestInSnowDefersGroundCoverPastTrees(GameTestHelper helper) {
        // Regression: a Forest seed on snowy_plains came up bare — the 90% snow ground cover was placed before the
        // (deferred) spruce sites, and a snow layer fails the vanilla tree feature's valid-position check. Ground cover
        // is now recorded as scatter and placed AFTER the trees (GenerationJob), so it can never block one.
        final ServerLevel level = helper.getLevel();
        final IslandTheme forest = theme(level, "forest");
        final var snowy = level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.SNOWY_PLAINS);
        final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 80, 40), forest, snowy,
                RandomSource.create(3L));
        helper.assertTrue(!p.trees().isEmpty(), "a Forest island must always plan at least one tree");
        // every snow layer must be deferred scatter (placed after the trees), never an eager block that blocks them
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.SNOW)) {
                helper.assertTrue(p.scatterPositions().contains(bp.pos()),
                        "snow at " + bp.pos() + " is not deferred scatter — it would be placed before the trees");
            }
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void structureConnectionsLinkAfterPlacement(GameTestHelper helper) {
        // Jigsaw placement copies blockstates verbatim, so panes/fences land unconnected; GenerationJob.linkConnections
        // re-derives them. Place three default-state glass panes in a row and confirm the middle one links E/W.
        final ServerLevel level = helper.getLevel();
        final BlockPos mid = helper.absolutePos(new BlockPos(5, 2, 8));
        // UPDATE_KNOWN_SHAPE suppresses the neighbour-shape update, leaving the panes unconnected the way a pasted
        // structure does (plain UPDATE_CLIENTS would re-link them on placement).
        for (int dx = -1; dx <= 1; dx++) {
            level.setBlock(mid.offset(dx, 0, 0), Blocks.GLASS_PANE.defaultBlockState(),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        final BlockState before = level.getBlockState(mid);
        helper.assertTrue(!before.getValue(BlockStateProperties.EAST) && !before.getValue(BlockStateProperties.WEST),
                "a pane placed with UPDATE_CLIENTS should start unconnected");
        GenerationJob.linkConnections(level, mid);
        final BlockState after = level.getBlockState(mid);
        helper.assertTrue(after.getValue(BlockStateProperties.EAST) && after.getValue(BlockStateProperties.WEST),
                "linkConnections should connect the middle pane to both neighbours");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void dimensionGateGrowsOrFizzlesByImplementation(GameTestHelper helper) {
        // The adapt-or-fizzle matrix (SKYNETHERPLAN): a seed grows only in dimensions it implements — its base
        // `dimensions` or a dimension-keyed override — and fizzles elsewhere rather than growing the foreign base.
        final ServerLevel level = helper.getLevel();
        final var biome = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        final String ow = Level.OVERWORLD.location().toString();
        final String nether = Level.NETHER.location().toString();
        final String end = Level.END.location().toString();

        record Case(String theme, boolean ow, boolean nether, boolean end) {}
        final Case[] cases = {
            new Case("gametest/dim_overworld", true, false, false),
            new Case("gametest/dim_nether", false, true, false),
            new Case("gametest/dim_end", false, false, true),
            new Case("gametest/dim_ow_nether", true, true, false),
            new Case("gametest/dim_all", true, true, true),
        };
        for (Case c : cases) {
            final IslandTheme t = theme(level, c.theme());
            helper.assertTrue(IslandGenerator.formValidFor(t, biome, 100, ow) == c.ow(),
                    c.theme() + ": overworld should " + (c.ow() ? "grow" : "fizzle"));
            helper.assertTrue(IslandGenerator.formValidFor(t, biome, 100, nether) == c.nether(),
                    c.theme() + ": nether should " + (c.nether() ? "grow" : "fizzle"));
            helper.assertTrue(IslandGenerator.formValidFor(t, biome, 100, end) == c.end(),
                    c.theme() + ": end should " + (c.end() ? "grow" : "fizzle"));
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void dimensionOverrideNeverInheritsOverworld(GameTestHelper helper) {
        // A Nether/End override is a complete spec — an unset field must NOT fall back to the overworld base. This
        // theme's base has coal ore + grass; its bare Nether override sets only the surface, so the Nether island
        // must carry none of that overworld content (neutral netherrack body, no coal, no grass).
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var wastes = nether.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.NETHER_WASTES);
        final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                theme(nether, "gametest/dim_leak"), wastes, RandomSource.create(1L));
        boolean netherrack = false;
        boolean coal = false;
        boolean grass = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
            if (bp.state().is(Blocks.COAL_ORE)) coal = true;
            if (bp.state().is(Blocks.GRASS_BLOCK)) grass = true;
        }
        helper.assertTrue(netherrack, "a bare nether override should give a neutral netherrack body");
        helper.assertTrue(!coal, "a nether override must NOT inherit the base's overworld coal ore");
        helper.assertTrue(!grass, "a nether override must NOT inherit the base's overworld grass");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void biomeOverrideReplacesBodyFields(GameTestHelper helper) {
        // planIsland's per-field resolution, OVERRIDE-WINS branch (the merge that Finding 2 collapses into a helper):
        // a matching biome override replaces the base palette's surface/fill/core and the snow chance, while a
        // non-matching biome keeps the base. (The no-leak NEUTRAL branch is covered by dimensionOverrideNeverInherits-
        // Overworld; the BASE branch by everyThemePlansWithoutError and the plains tests.)
        final ServerLevel level = helper.getLevel();
        final IslandTheme t = theme(level, "gametest/override_wins");
        final var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        final var desert = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:desert")));
        final var plains = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:plains")));

        // Desert matches the override: sand surface, sandstone fill, red_sandstone core, snow 1.0 — and no base blocks.
        final IslandPlan d = IslandGenerator.planIsland(level, new BlockPos(40, 80, 40), t, desert, RandomSource.create(3L));
        boolean sand = false, sandstone = false, redSandstone = false, baseLeakInDesert = false;
        for (IslandPlan.BlockPlacement bp : d.blocks()) {
            if (bp.state().is(Blocks.SAND)) sand = true;
            else if (bp.state().is(Blocks.SANDSTONE)) sandstone = true;
            else if (bp.state().is(Blocks.RED_SANDSTONE)) redSandstone = true;
            else if (bp.state().is(Blocks.GRASS_BLOCK) || bp.state().is(Blocks.DIRT) || bp.state().is(Blocks.STONE)) baseLeakInDesert = true;
        }
        helper.assertTrue(sand && sandstone && redSandstone,
                "desert override must replace surface/fill/core (sand=" + sand + " sandstone=" + sandstone + " red_sandstone=" + redSandstone + ")");
        helper.assertTrue(!baseLeakInDesert, "desert override must replace the base palette entirely (found grass/dirt/stone)");
        helper.assertTrue(d.snow() == 1.0f, "desert override must set snow=1.0 (got " + d.snow() + ")");

        // Plains does NOT match: the base palette stands, no desert blocks, snow stays off.
        final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 80, 40), t, plains, RandomSource.create(3L));
        boolean grass = false, dirt = false, stone = false, desertLeakInPlains = false;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.GRASS_BLOCK)) grass = true;
            else if (bp.state().is(Blocks.DIRT)) dirt = true;
            else if (bp.state().is(Blocks.STONE)) stone = true;
            else if (bp.state().is(Blocks.SAND) || bp.state().is(Blocks.SANDSTONE) || bp.state().is(Blocks.RED_SANDSTONE)) desertLeakInPlains = true;
        }
        helper.assertTrue(grass && dirt && stone, "plains (no override) must keep the base grass/dirt/stone palette");
        helper.assertTrue(!desertLeakInPlains, "plains must not pick up the desert override's blocks");
        helper.assertTrue(p.snow() == 0.0f, "plains must keep the base snow=0 (got " + p.snow() + ")");
        helper.succeed();
    }

    /** huge_forest's pond rolls 25% lake / 25% river / 50% dry (Pond.chance + .river). Over many seeds both a dry and a
     *  watered island must appear — confirms the chance roll fires (and that a plain pond, chance 1, is unaffected). */
    @GameTest(template = REGION)
    public static void hugeForestWaterFeatureRolls(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme t = theme(level, "huge_forest");
        final var plains = level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:plains")));
        boolean sawDry = false, sawWater = false;
        for (long seed = 0; seed < 120 && !(sawDry && sawWater); seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 80, 40), t, plains, RandomSource.create(seed));
            boolean water = false;
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().is(Blocks.WATER)) { water = true; break; }
            }
            if (water) sawWater = true; else sawDry = true;
        }
        helper.assertTrue(sawWater, "some huge_forest seeds should roll a water feature (lake or river)");
        helper.assertTrue(sawDry, "some huge_forest seeds should roll dry (no water feature)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void shapeBuilderCapsSurfaceAndBuriesCore(GameTestHelper helper) {
        // Backs ShapeBuilder.build's terrain + column-list outputs (the buffers a parameter-object refactor bundles and
        // must keep distinct): the SURFACE block caps each column (never buried), and ORE — placed by OrePlanner from
        // the CORE column list — is always buried inside the body, never surfaced. A core/surface list mix-up would
        // expose the ore (or bury the grass), so this guards the refactor without reaching into the package-private
        // builder. (dim_leak in the overworld = grass/dirt/stone body, coal in the core, no decoration to muddy it.)
        final ServerLevel level = helper.getLevel();
        final IslandTheme t = theme(level, "gametest/dim_leak");
        final var plains = level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("minecraft:plains")));
        final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 80, 40), t, plains, RandomSource.create(5L));
        final java.util.Set<BlockPos> solid = new java.util.HashSet<>();
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            solid.add(bp.pos());
        }
        int grass = 0, coal = 0;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.GRASS_BLOCK)) {
                grass++;
                helper.assertTrue(!solid.contains(bp.pos().above()),
                        "a surface (grass) block must cap its column — found one buried under solid");
            } else if (bp.state().is(Blocks.COAL_ORE)) {
                coal++;
                helper.assertTrue(solid.contains(bp.pos().above()),
                        "a core ore block must be buried (solid above it), never surfaced");
            }
        }
        helper.assertTrue(grass > 0 && coal > 0,
                "expected a grass-capped body with buried coal (grass=" + grass + " coal=" + coal + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void islandIsDeterministic(GameTestHelper helper) {
        final IslandPlan a = plan(helper, "rocky", 42L);
        final IslandPlan b = plan(helper, "rocky", 42L);
        helper.assertTrue(a.blocks().size() == b.blocks().size(),
                "same seed gave different block counts (" + a.blocks().size() + " vs " + b.blocks().size() + ")");
        helper.assertTrue(a.blocks().get(0).pos().equals(b.blocks().get(0).pos()),
                "same seed gave a different first block position");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void islandBlocksSortedBottomUp(GameTestHelper helper) {
        final IslandPlan p = plan(helper, "rocky", 7L);
        int prevY = Integer.MIN_VALUE;
        for (IslandPlan.BlockPlacement bp : p.blocks()) {
            helper.assertTrue(bp.pos().getY() >= prevY, "block list is not sorted bottom-up (grow-in animation relies on it)");
            prevY = bp.pos().getY();
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void rockyHasOre(GameTestHelper helper) {
        // Rocky carries ores; the exact set varies with germination Y (deepslate variants when deep), so match
        // any "*_ore" block rather than a fixed list. Over several seeds at least one vein should land.
        boolean anyOre = false;
        for (long seed = 0; seed < 6 && !anyOre; seed++) {
            for (IslandPlan.BlockPlacement bp : plan(helper, "rocky", seed).blocks()) {
                if (BuiltInRegistries.BLOCK.getKey(bp.state().getBlock()).getPath().endsWith("_ore")) {
                    anyOre = true;
                    break;
                }
            }
        }
        helper.assertTrue(anyOre, "rocky islands produced no ore across 6 seeds");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void placementRejectsOverlapAndPlayers(GameTestHelper helper) {
        // The fit check must allow open sky (so islands can sit adjacent), reject real overlap (engulfment), and
        // reject burying a player.
        final IslandPlan island = plan(helper, "rocky", 1L);
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        final java.util.List<Vec3> noPlayers = java.util.List.of();

        helper.assertTrue(IslandPlacement.check(island, noPlayers, (x, y, z) -> false).ok(),
                "an island in open sky was wrongly rejected");

        // A solid column through the centre = real overlap (e.g. another island). Even though it's small relative to
        // the island, it must be rejected — the old 5%-of-size tolerance let big islands swallow small ones — and the
        // blocked centroid must point back at the column so the caller can push off it.
        final IslandPlacement.Occupancy column = (x, y, z) ->
                Math.abs(x - center.getX()) <= 3 && Math.abs(z - center.getZ()) <= 3;
        final IslandPlacement.Fit blocked = IslandPlacement.check(island, noPlayers, column);
        helper.assertTrue(!blocked.ok(), "an island overlapping solid was not rejected (engulfment)");
        helper.assertTrue(Math.abs(blocked.blockedX() - center.getX()) <= 3 && Math.abs(blocked.blockedZ() - center.getZ()) <= 3,
                "the blocked centroid did not point at the obstruction");

        // A player whose body is where the island would place a block -> buried, must not fit. Use an actual planned
        // block on the germination centre column (falling back to any planned block) rather than the exact centre
        // voxel: plan() reads the germination Y + biome from the gametest structure's position, which vary per run, so
        // a block doesn't always land at the precise centre voxel — which flaked this check. Any block the island
        // plants is a valid "block on the player".
        final BlockPos onPlayer = island.blocks().stream().map(IslandPlan.BlockPlacement::pos)
                .filter(p -> p.getX() == center.getX() && p.getZ() == center.getZ())
                .findFirst().orElse(island.blocks().get(0).pos());
        helper.assertTrue(!IslandPlacement.check(island, java.util.List.of(Vec3.atCenterOf(onPlayer)), (x, y, z) -> false).ok(),
                "germinating with a block on the player was not rejected");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bankSugarCaneStandsInWater(GameTestHelper helper) {
        // Every sugar cane the carver places must be able to survive — stacked on cane, or on dirt/sand with water
        // horizontally beside its *supporting* block. (The bug placed it on steep banks 3 up from the water, where
        // it instantly pops.)
        int totalCane = 0;
        for (long seed = 1; seed <= 8; seed++) {
            totalCane += assertCaneStands(helper, plan(helper, "gametest/water", seed), "gametest/water seed " + seed);
        }
        helper.assertTrue(totalCane > 0, "no sugar cane grew across 8 water-island seeds to verify");
        helper.succeed();
    }

    /** A position whose wild-meteor roll hits at the default config. The roll comes from the island's position, so at a
     *  test's own (random) position it hits about 1 run in 100. */
    private static final BlockPos METEOR_CENTRE = new BlockPos(-943555, -52, -14989068);

    @GameTest(template = REGION)
    public static void bankSugarCaneStandsBesideAMeteorCrater(GameTestHelper helper) {
        // The banks are planted with the pond, before the crater is dug: whatever stood on a dug-out column must go too.
        final ServerLevel level = helper.getLevel();
        final var plains = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        int cane = 0;
        boolean crater = false;
        for (long seed = 1; seed <= 8; seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, METEOR_CENTRE, theme(level, "gametest/water"),
                    plains, RandomSource.create(seed));
            crater |= planHas(p, Blocks.OBSIDIAN);
            cane += assertCaneStands(helper, p, "gametest/water seed " + seed);
            final Set<BlockPos> filled = new HashSet<>();
            p.blocks().forEach(bp -> filled.add(bp.pos()));
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                helper.assertTrue(!bp.state().is(Blocks.SHORT_GRASS) || filled.contains(bp.pos().below()),
                        "gametest/water seed " + seed + ": the crater left bank grass hanging at " + bp.pos());
            }
        }
        helper.assertTrue(crater, "no wild meteor at " + METEOR_CENTRE + ", so this test checks nothing");
        helper.assertTrue(cane > 0, "no sugar cane grew beside the craters to verify");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bankSugarCaneStandsBesideAStructurePad(GameTestHelper helper) {
        // A structure's levelled pad comes after the pond and can pave over the water beside a cane's soil.
        final ServerLevel level = helper.getLevel();
        final var plains = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        final IslandTheme aquatic = theme(level, "aquatic_large");
        int cane = 0;
        for (int rare = 0; rare < aquatic.rareStructures().size(); rare++) {
            for (long seed = 1; seed <= 6; seed++) {
                cane += assertCaneStands(helper, IslandGenerator.planIsland(level, new BlockPos(0, 80, 0), aquatic,
                        plains, RandomSource.create(seed), DebugForce.rare(rare)),
                        "aquatic_large with rare structure " + rare + ", seed " + seed);
            }
        }
        helper.assertTrue(cane > 0, "no sugar cane grew beside the structure pads to verify");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bankSugarCaneStandsBesideAMangrove(GameTestHelper helper) {
        // A hand-built mangrove comes after the pond and its roots can replace a cane's soil.
        final ServerLevel level = helper.getLevel();
        final var swamp = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.MANGROVE_SWAMP);
        int cane = 0;
        for (long seed = 1; seed <= 6; seed++) {
            cane += assertCaneStands(helper, IslandGenerator.planIsland(level, new BlockPos(0, 80, 0),
                    theme(level, "aquatic"), swamp, RandomSource.create(seed)), "aquatic in a mangrove swamp, seed " + seed);
        }
        helper.assertTrue(cane > 0, "no sugar cane grew beside the mangroves to verify");
        helper.succeed();
    }

    /** Fails if any sugar cane in {@code plan} would pop. @return how many cane blocks were checked. */
    private static int assertCaneStands(GameTestHelper helper, IslandPlan plan, String what) {
        final java.util.Map<BlockPos, BlockState> map = new java.util.HashMap<>();
        for (IslandPlan.BlockPlacement bp : plan.blocks()) {
            map.put(bp.pos(), bp.state());
        }
        int cane = 0;
        for (var e : map.entrySet()) {
            if (!e.getValue().is(Blocks.SUGAR_CANE)) {
                continue;
            }
            cane++;
            final BlockPos below = e.getKey().below();
            final BlockState ground = map.get(below);
            final boolean onCane = ground != null && ground.is(Blocks.SUGAR_CANE);
            final boolean onWetSoil = ground != null
                    && (ground.is(BlockTags.DIRT) || ground.is(Blocks.SAND) || ground.is(Blocks.RED_SAND))
                    && (isWaterAt(map, below.east()) || isWaterAt(map, below.west())
                        || isWaterAt(map, below.north()) || isWaterAt(map, below.south()));
            helper.assertTrue(onCane || onWetSoil, what + ": sugar cane at " + e.getKey()
                    + " would pop — no cane below and no water beside its support");
        }
        return cane;
    }

    private static boolean isWaterAt(java.util.Map<BlockPos, BlockState> map, BlockPos p) {
        final BlockState s = map.get(p);
        return s != null && s.getFluidState().is(FluidTags.WATER);
    }

    @GameTest(template = REGION)
    public static void everySeedRecipeAndBookEntryMatchesSeedKind(GameTestHelper helper) {
        // Auto-discovered from the registry maps, so a new seed is covered with no test edit. A regular seed must be
        // craftable, have a field-notes entry that carries its recipe, and a `gathered_<seed>` advancement (the page
        // gate that reveals the recipe once the player holds the makings); a debug seed must have none of those.
        final ServerLevel level = helper.getLevel();
        final java.util.Set<Item> craftable = new java.util.HashSet<>();
        for (var r : level.getRecipeManager().getRecipes()) {
            craftable.add(r.value().getResultItem(level.registryAccess()).getItem());
        }
        for (var e : ModItems.SEEDS.entrySet()) {
            final String theme = e.getKey();
            helper.assertTrue(craftable.contains(e.getValue().get()), "seed '" + theme + "' has no crafting recipe");
            final String entry = readResource(entryPath(theme));
            helper.assertTrue(entry != null, "seed '" + theme + "' has no field-notes entry (" + entryPath(theme) + ")");
            helper.assertTrue(entry.contains(theme + "_skyseed"),
                    "seed '" + theme + "' field-notes entry does not carry its crafting recipe");
            helper.assertTrue(resourceExists(gatheredPath(theme)),
                    "seed '" + theme + "' has no gathered-materials advancement (" + gatheredPath(theme) + ")");
            // Every seed but the Wild root is gated by a reveal advancement (crafted prereq OR held all ingredients).
            if (theme.equals("wild")) {
                helper.assertTrue(!resourceExists(revealPath(theme)), "the Wild root must not be reveal-gated");
            } else {
                helper.assertTrue(resourceExists(revealPath(theme)),
                        "seed '" + theme + "' has no reveal advancement (" + revealPath(theme) + ")");
                helper.assertTrue(entry.contains("reveal_" + theme),
                        "seed '" + theme + "' entry is not gated by its reveal advancement");
            }
        }
        for (var e : ModItems.DEBUG_SEEDS.entrySet()) {
            final String theme = e.getKey();
            helper.assertTrue(!craftable.contains(e.getValue().get()), "debug seed '" + theme + "' must not be craftable");
            helper.assertTrue(!resourceExists(entryPath(theme)), "debug seed '" + theme + "' must not have a field-notes entry");
            helper.assertTrue(!resourceExists(gatheredPath(theme)), "debug seed '" + theme + "' must not have a gathered advancement");
            helper.assertTrue(!resourceExists(revealPath(theme)), "debug seed '" + theme + "' must not have a reveal advancement");
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void everyCraftableSeedHasUniqueIcon(GameTestHelper helper) {
        // Each regular seed's item model must point at its own texture (no two share one — that is how the Ocean
        // Monument seed slipped through reusing the generic island_seed icon), and that texture must exist.
        final java.util.Map<String, String> byTexture = new java.util.HashMap<>();
        for (String theme : ModItems.SEEDS.keySet()) {
            final String layer0 = modelLayer0(theme);
            helper.assertTrue(layer0 != null, "seed '" + theme + "' item model has no layer0 texture");
            helper.assertTrue(resourceExists(texturePath(layer0)), "seed '" + theme + "' icon texture is missing (" + layer0 + ")");
            final String other = byTexture.put(layer0, theme);
            helper.assertTrue(other == null, "seeds '" + theme + "' and '" + other + "' share the icon '" + layer0 + "'");
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void exploreSeedResolvesBiomesToDedicatedThemes(GameTestHelper helper) {
        // The Explore Skyseed grows the dedicated island the local biome's own seed would (ExploreThemes), so a desert
        // throw is a Desert isle, a snowy throw a Frozen one; an unmapped biome falls to the explore fallback theme.
        assertExplore(helper, "minecraft:desert", "skyseed:desert");
        assertExplore(helper, "minecraft:ocean", "skyseed:aquatic");
        assertExplore(helper, "minecraft:river", "skyseed:aquatic");
        assertExplore(helper, "minecraft:snowy_plains", "skyseed:frozen");
        assertExplore(helper, "minecraft:badlands", "skyseed:badlands");
        assertExplore(helper, "minecraft:mushroom_fields", "skyseed:mushroom");
        assertExplore(helper, "minecraft:plains", "skyseed:meadow");
        assertExplore(helper, "minecraft:savanna", "skyseed:meadow");
        assertExplore(helper, "minecraft:dark_forest", "skyseed:forest");
        assertExplore(helper, "minecraft:jungle", "skyseed:forest");
        // Every theme the resolver can pick (dedicated targets + the explore fallback) must actually resolve, so the
        // seed never dead-ends into a null theme.
        for (final String t : new String[]{"skyseed:desert", "skyseed:aquatic", "skyseed:frozen", "skyseed:badlands",
                "skyseed:mushroom", "skyseed:meadow", "skyseed:forest", "skyseed:rocky", "skyseed:lush", "skyseed:explore"}) {
            helper.assertTrue(Themes.resolve(helper.getLevel().registryAccess(), Id.of(t)) != null,
                    "Explore target theme must resolve: " + t);
        }
        // The Large/Huge Explore seeds resolve the same family's _large / huge_ theme (Forest is the unmapped fallback).
        final var d = Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of("minecraft:desert"));
        helper.assertTrue(d != null, "desert biome missing from registry");
        helper.assertTrue("skyseed:desert_large".equals(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveLarge(d).value()),
                "explore_large over desert should grow desert_large");
        helper.assertTrue("skyseed:huge_desert".equals(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveHuge(d).value()),
                "huge_explore over desert should grow huge_desert");
        // WILDSEEDPLAN: the Wild seed shares the adaptive biome->theme resolution but never forces a build, and its base
        // fallback is Forest (a plain wooded island), not the build-forcing explore.json.
        helper.assertTrue("skyseed:desert".equals(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveFor(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.WILD, d).value()), "wild over desert should grow desert");
        helper.assertTrue("skyseed:huge_desert".equals(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveFor(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.WILD_HUGE, d).value()), "huge_wild over desert should grow huge_desert");
        final var voidBiome = Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of("minecraft:the_void"));
        if (voidBiome != null) {
            helper.assertTrue("skyseed:forest".equals(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveWildBase(voidBiome).value()),
                    "wild over an unmapped biome should fall back to forest, not explore");
        }
        helper.assertTrue(!dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.forcesRare(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.WILD), "wild must NOT force a build");
        helper.assertTrue(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.forcesRare(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.MARKER), "explore MUST force a build");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void netherWildResolvesBiomesToDedicatedNetherThemes(GameTestHelper helper) {
        // SKYNETHERENDBIOMEPLAN §9b: the Nether Wild seed resolves the germination Nether biome to that biome's
        // dedicated nether_* seed (crimson/warped→nether_forest, soul→nether_soul, deltas→nether_basalt), with the
        // wastes / any unmapped biome falling to nether_rocky. Large tier → the _large theme. Never forces a build.
        assertNetherWild(helper, "minecraft:crimson_forest", "skyseed:nether_forest");
        assertNetherWild(helper, "minecraft:warped_forest", "skyseed:nether_forest");
        assertNetherWild(helper, "minecraft:soul_sand_valley", "skyseed:nether_soul");
        assertNetherWild(helper, "minecraft:basalt_deltas", "skyseed:nether_basalt");
        assertNetherWild(helper, "minecraft:nether_wastes", "skyseed:nether_rocky");
        final var crimson = Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of("minecraft:crimson_forest"));
        helper.assertTrue(crimson != null, "crimson_forest biome missing from registry");
        helper.assertTrue("skyseed:nether_forest_large".equals(dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveFor(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.WILD_NETHER_LARGE, crimson).value()),
                "large nether wild over crimson_forest should grow nether_forest_large");
        helper.assertTrue(!dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.forcesRare(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.WILD_NETHER), "nether wild must NOT force a build");
        // Every nether family the resolver can pick must actually resolve to a loaded theme (no dead-end nulls).
        for (final String t : new String[]{"skyseed:nether_forest", "skyseed:nether_soul", "skyseed:nether_basalt",
                "skyseed:nether_rocky", "skyseed:nether_forest_large", "skyseed:nether_soul_large",
                "skyseed:nether_basalt_large", "skyseed:nether_rocky_large"}) {
            helper.assertTrue(Themes.resolve(helper.getLevel().registryAccess(), Id.of(t)) != null,
                    "nether wild target theme must resolve: " + t);
        }
        helper.succeed();
    }

    /** Assert the Nether Wild seed's biome→theme resolver maps {@code biomeId} to {@code expectedTheme}. */
    private static void assertNetherWild(GameTestHelper helper, String biomeId, String expectedTheme) {
        final var biome = Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of(biomeId));
        helper.assertTrue(biome != null, "test biome missing from registry: " + biomeId);
        final Id got = dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolveFor(
                dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.WILD_NETHER, biome);
        helper.assertTrue(expectedTheme.equals(got.value()),
                "Nether Wild in " + biomeId + " resolved " + got.value() + " (expected " + expectedTheme + ")");
    }

    @GameTest(template = REGION)
    public static void netherSeedsPickUpBiomeKits(GameTestHelper helper) {
        // SKYNETHERENDBIOMEPLAN model A: a dedicated nether_* seed thrown in a DIFFERENT Nether biome keeps its own
        // body (identity) but takes on that biome's surface flavor + a hand-built stem tree. Nether Rocky (a bare
        // netherrack mining rock) in a crimson_forest → still netherrack, now dusted crimson nylium with a huge
        // crimson fungus (skyseed:crimson_tree). Plan against the live the_nether level so the dimension override wins.
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no the_nether level on the server");
        final var crimson = nether.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.CRIMSON_FOREST);
        boolean netherrack = false, nylium = false, stem = false;
        for (long seed = 1; seed <= 12 && !(netherrack && nylium && stem); seed++) {
            final IslandPlan p = IslandGenerator.planIsland(nether, new BlockPos(40, 64, 40),
                    theme(nether, "nether_rocky"), crimson, RandomSource.create(seed));
            for (IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().is(Blocks.NETHERRACK)) netherrack = true;
                if (bp.state().is(Blocks.CRIMSON_NYLIUM)) nylium = true;
                if (bp.state().is(Blocks.CRIMSON_STEM)) stem = true;
            }
        }
        helper.assertTrue(netherrack, "nether_rocky keeps its netherrack body in a crimson_forest (identity)");
        helper.assertTrue(nylium, "nether_rocky in a crimson_forest should be dusted with crimson nylium (kit scatter)");
        helper.assertTrue(stem, "nether_rocky in a crimson_forest should grow a hand-built crimson stem tree");
        helper.succeed();
    }

    /** Assert the Explore seed's biome→theme resolver maps {@code biomeId} to {@code expectedTheme}. */
    private static void assertExplore(GameTestHelper helper, String biomeId, String expectedTheme) {
        final var biome = Lookup.biomeHolder(helper.getLevel().registryAccess(), Id.of(biomeId));
        helper.assertTrue(biome != null, "test biome missing from registry: " + biomeId);
        final Id got = dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes.resolve(biome);
        helper.assertTrue(expectedTheme.equals(got.value()),
                "Explore in " + biomeId + " resolved " + got.value() + " (expected " + expectedTheme + ")");
    }

    @GameTest(template = REGION)
    public static void modItemLootModifiersAreInertWithoutTheMod(GameTestHelper helper) {
        // The Iron's Spells loot GLMs (irons_arcane_essence / irons_upgrade_orb) name modded item ids. Without the mod
        // (most runs) AddDropModifier's Lookup.hasItem gate keeps them inert: they still LOAD — the datapack parsed and
        // this server started — and resolve to no item. Guards the tolerant-codec change (a strict item codec would
        // have failed the whole global_loot_modifiers load, taking the server down before any test ran).
        // With the mod (-PwithIronsSpells) the same ids must resolve, or the loot would silently never drop.
        final boolean irons = ModList.get().isLoaded("irons_spellbooks");
        for (final String item : new String[]{"irons_spellbooks:arcane_essence", "irons_spellbooks:upgrade_orb"}) {
            helper.assertTrue(Lookup.hasItem(Id.of(item)) == irons,
                    item + (irons ? " must exist in Iron's Spells" : " resolved without Iron's Spells"));
        }
        helper.assertTrue(!Lookup.hasItem(Id.of("skyseed:definitely_not_a_real_item")), "an unknown id must resolve to no item");
        helper.assertTrue(Lookup.hasItem(Id.of("minecraft:diamond")), "Lookup.hasItem must resolve a present vanilla item");
        helper.assertTrue(resourceExists("/data/skyseed/loot_modifiers/irons_arcane_essence.json"),
                "the irons_arcane_essence loot modifier must ship");
        helper.assertTrue(resourceExists("/data/skyseed/loot_modifiers/irons_upgrade_orb.json"),
                "the irons_upgrade_orb loot modifier must ship");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void exploreBiomeThemesForceTheirRareStructure(GameTestHelper helper) {
        // The base biome themes the Explore seed resolves to each carry a biome-fitting rare structure now. Forcing it
        // (as the Explore seed does, DebugForce.rare(0)) must record a jigsaw site — i.e. the pool resolves and the pad
        // is planned — so a thrown Explore seed reliably raises a building there, not an empty island.
        assertForcedRareRecordsJigsaw(helper, "desert", "minecraft:desert");
        assertForcedRareRecordsJigsaw(helper, "badlands", "minecraft:badlands");
        assertForcedRareRecordsJigsaw(helper, "rocky", "minecraft:stony_peaks");
        assertForcedRareRecordsJigsaw(helper, "meadow", "minecraft:meadow");
        assertForcedRareRecordsJigsaw(helper, "mushroom", "minecraft:mushroom_fields");
        assertForcedRareRecordsJigsaw(helper, "lush", "minecraft:jungle");
        helper.succeed();
    }

    /** Plan {@code theme} at {@code biomeId} with its first rare structure forced, and assert a jigsaw site was recorded. */
    private static void assertForcedRareRecordsJigsaw(GameTestHelper helper, String theme, String biomeId) {
        final ServerLevel level = helper.getLevel();
        final IslandTheme resolved = Themes.resolve(level.registryAccess(), Id.of("skyseed:" + theme));
        helper.assertTrue(resolved != null, theme + " must resolve");
        helper.assertTrue(!resolved.rareStructures().isEmpty(), theme + " must declare a rare structure");
        final var biome = Lookup.biomeHolder(level.registryAccess(), Id.of(biomeId));
        helper.assertTrue(biome != null, "test biome missing: " + biomeId);
        final IslandPlan p = IslandGenerator.planIsland(level, new BlockPos(40, 64, 40), resolved, biome,
                RandomSource.create(1234L), DebugForce.rare(0));
        helper.assertTrue(!p.jigsaws().isEmpty(), "Explore-forced rare on '" + theme + "' recorded no jigsaw site");
    }

    @GameTest(template = REGION)
    public static void modStructureRaresAreInertWithoutTheMod(GameTestHelper helper) {
        // The Iron's Spells structures added as rares (mangrove_hut on lush_large; mountain_tower on huge_rocky; the full
        // icebreaker ship + big dungeons on huge_) all name jigsaw pools from that mod. Without it (most runs) rollRare's
        // Lookup.hasTemplatePool gate skips them — no bald pad for a building that can't assemble. Assert every such pool is
        // absent so they stay inert, and that with the mod (-PwithIronsSpells) every one exists, so the building can come.
        final boolean irons = ModList.get().isLoaded("irons_spellbooks");
        final var access = helper.getLevel().registryAccess();
        for (final String pool : new String[]{
                "irons_spellbooks:mangrove_hut_pool", "irons_spellbooks:mountain_tower_pool",
                "irons_spellbooks:impaled_icebreaker_pool", "irons_spellbooks:evoker_fort/start_pool",
                "irons_spellbooks:ice_spider_den/start_pool", "irons_spellbooks:pyromancer_tower/start_pool",
                "irons_spellbooks:battleground/start_pool", "irons_spellbooks:citadel/start_pool" }) {
            helper.assertTrue(Lookup.hasTemplatePool(access, Id.of(pool)) == irons,
                    pool + (irons ? " must exist in Iron's Spells" : " resolved without Iron's Spells"));
        }
        // And a host theme still DECLARES the inert Iron's rare (so the guard keeps it inert, not omission).
        // ...and with an EMPTY start-jigsaw target: the mod pools have no `minecraft:bottom` jigsaw (that's skyseed's own
        // convention), so a non-empty target makes vanilla find no start piece and place nothing. Guards that fix.
        helper.assertTrue(Themes.resolve(access, Id.of("skyseed:huge_forest")).rareStructures().stream()
                        .anyMatch(rs -> rs.jigsaw().pool().value().equals("irons_spellbooks:evoker_fort/start_pool")
                                && rs.jigsaw().target().value().isEmpty()),
                "huge_forest's evoker_fort rare must use an empty start-jigsaw target (mod pools lack skyseed's minecraft:bottom)");
        helper.assertTrue(Themes.resolve(access, Id.of("skyseed:huge_aquatic")).rareStructures().stream()
                        .anyMatch(rs -> rs.jigsaw().pool().value().equals("irons_spellbooks:impaled_icebreaker_pool")
                                && rs.jigsaw().target().value().isEmpty()),
                "huge_aquatic's impaled_icebreaker rare must use an empty start-jigsaw target");
        // The pyromancer tower has an open courtyard, so it seats into the ground with `excavate` (drop the pad to the
        // sunk level) rather than a plain `sink` that would bury the courtyard in sand. Guard that config (can't be
        // exercised in CI — the mod pool is inert — so assert the data).
        helper.assertTrue(Themes.resolve(access, Id.of("skyseed:huge_desert")).rareStructures().stream()
                        .anyMatch(rs -> rs.jigsaw().pool().value().equals("irons_spellbooks:pyromancer_tower/start_pool")
                                && rs.jigsaw().excavate() && rs.jigsaw().sink() == 1),
                "huge_desert's pyromancer rare must excavate at sink 1 (set into the ground, courtyard not buried)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void emptyTargetJigsawUsesPoolDefaultStart(GameTestHelper helper) {
        // A BLANK jigsaw target means "use the pool's own default start element" — the path the reused mod structures
        // depend on. Assemble a skyseed pool with an EMPTY target and confirm pieces actually place, rather than the
        // "No starting jigsaw minecraft: found" error (Ids.parse("") yields minecraft:, not null). Guards the Jigsaw fix.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(8, 3, 8));
        final Id poolId = Id.of("skyseed:trail_ruins/ruins");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "trail_ruins pool must be registered");
        Jigsaw.placeCapped(level, Lookup.templatePool(level.registryAccess(), poolId), Id.of(""), 1, origin, false, "", 0, null);
        int placed = 0;
        long sumX = 0, sumZ = 0;
        for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-7, -2, -7), origin.offset(7, 7, 7))) {
            if (!level.getBlockState(p).isAir()) {
                placed++;
                sumX += p.getX();
                sumZ += p.getZ();
            }
        }
        helper.assertTrue(placed > 5, "an empty-target jigsaw should place the pool's default start element (got " + placed + " blocks)");
        // A blank target also means "reused mod pool" → the assembled footprint is auto-recentred on origin (so a
        // corner-anchored mod build sits on the island, not off an edge). The placed-block centroid must land near origin.
        helper.assertTrue(Math.abs(sumX / placed - origin.getX()) <= 4 && Math.abs(sumZ / placed - origin.getZ()) <= 4,
                "an empty-target (mod-pool) placement must be re-centred on origin (centroid drifted off the island centre)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void impaledBoatAssembles(GameTestHelper helper) {
        // The custom Impaled Boat (skyseed's small frozen-sea wreck — the cold-water/_large answer to the mod's
        // oversized Impaled Icebreaker) assembles from its own minecraft:bottom start, lays down its sea-ice floe and
        // places its underwater-ruin loot chest. Pure-vanilla blocks, so it ships in the base mod (unlike the mod ship).
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(8, 3, 8));
        final Id poolId = Id.of("skyseed:impaled_boat/wreck");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "impaled_boat pool must be registered");
        Jigsaw.placeCapped(level, Lookup.templatePool(level.registryAccess(), poolId), Id.of("minecraft:bottom"), 1, origin, false, "", 0, null);
        int ice = 0;
        boolean chest = false;
        for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -2, -6), origin.offset(6, 8, 6))) {
            final var st = level.getBlockState(p);
            if (st.is(Blocks.PACKED_ICE) || st.is(Blocks.BLUE_ICE)) {
                ice++;
            }
            if (st.is(Blocks.CHEST)) {
                chest = true;
            }
        }
        helper.assertTrue(ice > 10, "the impaled boat should lay down a sea-ice floe (got " + ice + " ice blocks)");
        helper.assertTrue(chest, "the impaled boat should place its loot chest");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void frozenWarrenAssembles(GameTestHelper helper) {
        // Frozen Warren (skyseed's bounded rebuild of Iron's Spells' Ice Spider Den): a surface ice-fort mouth + a ladder
        // shaft + a single buried ice cavern. Assemble it and confirm it lays its ice shell, cuts the ladder shaft, and
        // places the reward chest + spider spawner — the bits that make it a den rather than an empty hole.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(8, 3, 8));
        final Id poolId = Id.of("skyseed:frozen_warren/warren");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "frozen_warren pool must be registered");
        Jigsaw.placeCapped(level, Lookup.templatePool(level.registryAccess(), poolId), Id.of("minecraft:bottom"), 1, origin, false, "", 0, null);
        int ice = 0;
        boolean chest = false, ladder = false, spawner = false;
        for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-7, -2, -7), origin.offset(7, 16, 7))) {
            final var st = level.getBlockState(p);
            if (st.is(Blocks.PACKED_ICE) || st.is(Blocks.BLUE_ICE)) {
                ice++;
            }
            chest |= st.is(Blocks.CHEST);
            ladder |= st.is(Blocks.LADDER);
            spawner |= st.is(Blocks.SPAWNER);
        }
        helper.assertTrue(ice > 40, "the frozen warren should lay a substantial ice shell (got " + ice + ")");
        helper.assertTrue(chest, "the frozen warren should place its reward chest");
        helper.assertTrue(ladder, "the frozen warren should cut a ladder shaft");
        helper.assertTrue(spawner, "the frozen warren should place its spider spawner");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void warBarrowAssembles(GameTestHelper helper) {
        // War Barrow (skyseed's bounded rebuild of Iron's Spells' Ancient Battleground): a surface graveyard-camp — barrow
        // mound + crypt, a necromancer's altar, gravestones, tents, a palisade. Assemble it (BIG_REGION — it's ~19×19)
        // and confirm the earthworks land, the altar's soul-lantern + reward chest build, and the crypt spawner places.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 3, 24));
        final Id poolId = Id.of("skyseed:war_barrow/barrow");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "war_barrow pool must be registered");
        Jigsaw.placeCapped(level, Lookup.templatePool(level.registryAccess(), poolId), Id.of("minecraft:bottom"), 1, origin, false, "", 0, null);
        int dirt = 0;
        boolean chest = false, spawner = false, lantern = false;
        for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -2, -10), origin.offset(10, 9, 10))) {
            final var st = level.getBlockState(p);
            if (st.is(Blocks.COARSE_DIRT) || st.is(Blocks.PACKED_MUD)) {
                dirt++;
            }
            chest |= st.is(Blocks.CHEST);
            spawner |= st.is(Blocks.SPAWNER);
            lantern |= st.is(Blocks.SOUL_LANTERN);
        }
        helper.assertTrue(dirt > 30, "the war barrow should lay its earthworks (got " + dirt + ")");
        helper.assertTrue(chest, "the war barrow should place its reward chest");
        helper.assertTrue(spawner, "the war barrow crypt should place its skeleton spawner");
        helper.assertTrue(lantern, "the war barrow altar should raise its soul-lantern posts");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void citadelKeepAssembles(GameTestHelper helper) {
        // Mage's Sanctum (skyseed's bounded rebuild of Iron's Spells' Citadel) — the flagship keep: buried vault, hall,
        // double-height library, keeper's chamber, spire, ladder core. Assemble it (BIG_REGION, seated low so the tall
        // keep fits) and confirm the library bookshelves, the Vault + reward chests, a chandelier lantern and the ladder
        // core land — the grandeur cues.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final Id poolId = Id.of("skyseed:citadel/keep");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "citadel pool must be registered");
        Jigsaw.placeCapped(level, Lookup.templatePool(level.registryAccess(), poolId), Id.of("minecraft:bottom"), 1, origin, false, "", 0, null);
        int shelves = 0;
        boolean vault = false, chest = false, lantern = false, ladder = false;
        for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -2, -10), origin.offset(10, 20, 10))) {
            final var st = level.getBlockState(p);
            if (st.is(Blocks.BOOKSHELF) || st.is(Blocks.CHISELED_BOOKSHELF)) {
                shelves++;
            }
            vault |= st.is(Blocks.VAULT);
            chest |= st.is(Blocks.CHEST);
            lantern |= st.is(Blocks.LANTERN);
            ladder |= st.is(Blocks.LADDER);
        }
        helper.assertTrue(shelves > 20, "the citadel library should be bookshelf-lined (got " + shelves + ")");
        helper.assertTrue(vault, "the citadel should place its buried Vault");
        helper.assertTrue(chest, "the citadel should place a reward chest");
        helper.assertTrue(lantern, "the citadel library should hang a chandelier lantern");
        helper.assertTrue(ladder, "the citadel should thread its ladder core between floors");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void catacombsAssembles(GameTestHelper helper) {
        // Catacombs (skyseed's grand crypt restoring Iron's Spells' Dead King): a surface mausoleum → antechamber →
        // ossuary → Crypt of the Dead King, descending ~16 into the body on a winding stair. Assemble it (BIG_REGION —
        // it's 17×17 × ~21 tall) and confirm the deepslate masonry, the descent stairs, the crypt-zombie spawners and
        // the reward chest land — the bits that make it a multi-level crypt rather than a hole.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final Id poolId = Id.of("skyseed:catacombs/crypt");
        helper.assertTrue(Lookup.hasTemplatePool(level.registryAccess(), poolId), "catacombs pool must be registered");
        Jigsaw.placeCapped(level, Lookup.templatePool(level.registryAccess(), poolId), Id.of("minecraft:bottom"), 1, origin, false, "", 0, null);
        int deepslate = 0;
        boolean chest = false, spawner = false, stairs = false, lantern = false;
        for (final BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -1, -10), origin.offset(10, 20, 10))) {
            final var st = level.getBlockState(p);
            if (st.is(Blocks.DEEPSLATE_BRICKS) || st.is(Blocks.DEEPSLATE_TILES) || st.is(Blocks.CRACKED_DEEPSLATE_BRICKS)) {
                deepslate++;
            }
            chest |= st.is(Blocks.CHEST);
            spawner |= st.is(Blocks.SPAWNER);
            stairs |= st.is(Blocks.DEEPSLATE_BRICK_STAIRS);
            lantern |= st.is(Blocks.SOUL_LANTERN);
        }
        helper.assertTrue(deepslate > 80, "the catacombs should lay a substantial deepslate crypt (got " + deepslate + ")");
        helper.assertTrue(stairs, "the catacombs should thread its descent stairs");
        helper.assertTrue(spawner, "the catacombs crypt levels should place their zombie spawners");
        helper.assertTrue(chest, "the catacombs should place a reward chest");
        helper.assertTrue(lantern, "the catacombs boss chamber should light its soul-lantern sconces");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void legacyDimensionResetRewritesGeneratorSettings(GameTestHelper helper) {
        // /emptynether|/emptyend rewrite one settings string in level.dat; guard the NBT navigation (the bit that
        // would silently no-op or, worse, corrupt a save, if the path were wrong) against a synthetic level.dat.
        CompoundTag root = legacyLevelDat("minecraft:the_nether", "minecraft:nether");
        helper.assertTrue(SkyseedCommands.swapDimensionSettings(root, "minecraft:the_nether", "skyseed:void_nether"),
                "swap should report a change when the generator is still vanilla");
        String now = root.getCompound("Data").getCompound("WorldGenSettings").getCompound("dimensions")
                .getCompound("minecraft:the_nether").getCompound("generator").getString("settings");
        helper.assertTrue("skyseed:void_nether".equals(now), "settings should now be skyseed:void_nether but was " + now);
        // Idempotent: a second run is a no-op (so a re-armed reset never re-wipes already-void chunks).
        helper.assertTrue(!SkyseedCommands.swapDimensionSettings(root, "minecraft:the_nether", "skyseed:void_nether"),
                "swap should report no change when already void");
        // Safe: an unexpected structure is left alone rather than half-written.
        helper.assertTrue(!SkyseedCommands.swapDimensionSettings(new CompoundTag(), "minecraft:the_nether", "skyseed:void_nether"),
                "swap should refuse an empty/foreign level.dat");
        helper.succeed();
    }

    /** A minimal {@code level.dat} root holding one dimension's generator, mirroring the real nesting. */
    private static CompoundTag legacyLevelDat(String dimKey, String settingsId) {
        CompoundTag generator = new CompoundTag();
        generator.putString("settings", settingsId);
        CompoundTag dimension = new CompoundTag();
        dimension.put("generator", generator);
        CompoundTag dimensions = new CompoundTag();
        dimensions.put(dimKey, dimension);
        CompoundTag worldGen = new CompoundTag();
        worldGen.put("dimensions", dimensions);
        CompoundTag data = new CompoundTag();
        data.put("WorldGenSettings", worldGen);
        CompoundTag root = new CompoundTag();
        root.put("Data", data);
        return root;
    }

    // --- book/icon coverage helpers ---

    /** Patchouli field-notes entry path for a theme — note large variants flip to a {@code large_} prefix. */
    private static String entryPath(String theme) {
        final String name = theme.endsWith("_large")
                ? "large_" + theme.substring(0, theme.length() - "_large".length()) + "_island"
                : theme + "_island";
        return "/assets/skyseed/patchouli_books/guide/en_us/entries/" + name + ".json";
    }

    /** Path to a seed's gathered-materials advancement — the Patchouli page gate that reveals its recipe. */
    private static String gatheredPath(String theme) {
        return "/data/skyseed/advancement/gathered_" + theme + ".json";
    }

    /** Path to a seed's reveal advancement — the gate that unhides its book entry (crafted prereq or held makings). */
    private static String revealPath(String theme) {
        return "/data/skyseed/advancement/reveal_" + theme + ".json";
    }

    /** The {@code layer0} texture id from a seed's item model, or {@code null}. */
    private static String modelLayer0(String theme) {
        final String json = readResource("/assets/skyseed/models/item/" + theme + "_skyseed.json");
        if (json == null) {
            return null;
        }
        final com.google.gson.JsonObject root = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
        if (!root.has("textures")) {
            return null;
        }
        final com.google.gson.JsonObject tex = root.getAsJsonObject("textures");
        return tex.has("layer0") ? tex.get("layer0").getAsString() : null;
    }

    /** Resource path of the PNG a {@code namespace:item/name} texture id refers to. */
    private static String texturePath(String textureId) {
        final int colon = textureId.indexOf(':');
        return "/assets/" + textureId.substring(0, colon) + "/textures/" + textureId.substring(colon + 1) + ".png";
    }

    private static boolean resourceExists(String path) {
        return SkyseedGameTests.class.getResource(path) != null;
    }

    private static String readResource(String path) {
        try (java.io.InputStream in = SkyseedGameTests.class.getResourceAsStream(path)) {
            return in == null ? null : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException ex) {
            return null;
        }
    }

    @GameTest(template = REGION)
    public static void structureThemeRecordsJigsaw(GameTestHelper helper) {
        // Hamlet is a jigsaw village; planning it must record a JigsawSite for GenerationJob to assemble.
        final IslandPlan p = plan(helper, "hamlet", 3L);
        helper.assertTrue(!p.jigsaws().isEmpty(), "hamlet plan recorded no jigsaw site");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void mansionGarrisonPlanned(GameTestHelper helper) {
        // The Woodland Mansion's evoker→totem garrison comes from the theme animals pack; it must be planned.
        final IslandPlan p = plan(helper, "woodland_mansion", 5L);
        boolean evoker = false;
        for (IslandPlan.AnimalSpawn a : p.animals()) {
            if (a.type() == net.minecraft.world.entity.EntityType.EVOKER) {
                evoker = true;
                break;
            }
        }
        helper.assertTrue(evoker, "woodland mansion planned no evoker (the guaranteed totem source)");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void mansionAssemblesWithFlushWings(GameTestHelper helper) {
        // Assemble the mansion jigsaw and confirm the wings attach FLUSH (the overlap fix): the core lays a birch floor,
        // dark-oak walls and glass-pane windows, and the wings actually connect — the jigsaw only accepts a wing whose
        // box doesn't overlap the core's, so a wing-specific block (iron bars / lectern / barrel) landing beyond the
        // core proves the connection resolved instead of being rejected. (Loads dev-generated .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("woodland_mansion/start"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 2, origin, false, "", 0, null, 1L);
        int birch = 0, darkOak = 0, glass = 0, wingBlocks = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 18; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.BIRCH_PLANKS)) birch++;
                    else if (s.is(Blocks.DARK_OAK_LOG)) darkOak++;
                    else if (s.is(Blocks.GLASS_PANE)) glass++;
                    else if (s.is(Blocks.IRON_BARS) || s.is(Blocks.LECTERN) || s.is(Blocks.BARREL)) wingBlocks++;
                }
            }
        }
        helper.assertTrue(birch > 80, "the mansion should lay a birch-plank floor (got " + birch + ")");
        helper.assertTrue(darkOak > 80, "the mansion should have a dark-oak timber frame (got " + darkOak + ")");
        helper.assertTrue(glass > 0, "the mansion should have glass-pane windows (got " + glass + ")");
        helper.assertTrue(wingBlocks > 0,
                "at least one wing must attach flush — no wing block found means the wings were rejected for overlap");
        helper.succeed();
    }

    /** Every doorway of the mansion must lead into a wing. The jigsaw silently drops a wing that would touch another
     *  piece, and then the doorway opens onto the grass: the long hall used to lose one on each side that way. */
    @GameTest(template = BIG_REGION)
    public static void mansionHasAWingAtEveryDoorway(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final var wrong = new java.util.ArrayList<String>();
        for (final var core : java.util.Map.of("core_square", 3, "core_long", 4, "core_wide", 4).entrySet()) {
            final var pool = net.minecraft.core.Holder.direct(new net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool(
                    Lookup.templatePool(level.registryAccess(), Id.of("minecraft:empty")),
                    java.util.List.of(com.mojang.datafixers.util.Pair.of(net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement
                            .single("skyseed:woodland_mansion/" + core.getKey()), 1)),
                    net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection.RIGID));
            for (long seed = 1; seed <= 4; seed++) {
                for (final BlockPos p : BlockPos.betweenClosed(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(47, 23, 47)))) {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 2, origin, false, "", 0, null, seed);
                int chests = 0; // three in the house, one in every wing
                for (final BlockPos p : BlockPos.betweenClosed(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(47, 23, 47)))) {
                    chests += level.getBlockState(p).is(Blocks.CHEST) ? 1 : 0;
                }
                if (chests != 3 + core.getValue()) {
                    wrong.add(core.getKey() + " with seed " + seed + " has " + (chests - 3) + " wings at " + core.getValue() + " doorways");
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void mansionCoresHaveDistinctFootprints(GameTestHelper helper) {
        // Real footprint variety: the start pool offers three core shapes, so the silhouette differs each throw.
        // Load each core template and require three distinct X×Z footprints. (Loads dev-generated .nbt.)
        final var mgr = helper.getLevel().getServer().getStructureManager();
        final var footprints = new java.util.HashSet<String>();
        for (final String name : new String[]{"core_square", "core_long", "core_wide"}) {
            final var t = mgr.get(Ids.mod("woodland_mansion/" + name));
            helper.assertTrue(t.isPresent(), "missing mansion core template: " + name);
            final var sz = t.get().getSize();
            footprints.add(sz.getX() + "x" + sz.getZ());
        }
        helper.assertTrue(footprints.size() == 3,
                "the three mansion cores must have distinct footprints, saw " + footprints);
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void villageHousesUseVanillaBlocks(GameTestHelper helper) {
        // The village houses follow the vanilla village frame: stripped-log corner posts, a cobblestone foundation,
        // and glass-pane windows. Assemble a hamlet cottage and confirm all three landed. (Loads dev-generated .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("hamlet/cottages"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean strippedPost = false, pane = false, cobble = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.STRIPPED_OAK_LOG) || s.is(Blocks.STRIPPED_SPRUCE_LOG) || s.is(Blocks.STRIPPED_BIRCH_LOG)) strippedPost = true;
                    else if (s.is(Blocks.GLASS_PANE)) pane = true;
                    else if (s.is(Blocks.COBBLESTONE)) cobble = true;
                }
            }
        }
        helper.assertTrue(strippedPost, "village house must use stripped-log corner posts (the vanilla frame)");
        helper.assertTrue(pane, "village house windows must be glass panes");
        helper.assertTrue(cobble, "village house must sit on a cobblestone foundation");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void toolShedAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the common Tool Shed: assemble its single-piece pool and confirm the derelict
        // kit landed (oak-log corner posts, the loot chest, a cobweb, the glass-pane window). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("tool_shed/shed"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean log = false, chest = false, web = false, pane = false, fence = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.OAK_LOG)) log = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.COBWEB)) web = true;
                    else if (s.is(Blocks.GLASS_PANE)) pane = true;
                    else if (s.is(Blocks.SPRUCE_FENCE)) fence = true;
                }
            }
        }
        helper.assertTrue(log, "tool shed must have oak-log corner posts");
        helper.assertTrue(chest, "tool shed must place its loot chest");
        helper.assertTrue(web, "tool shed must be cobwebbed (derelict)");
        helper.assertTrue(pane, "tool shed must have a glass-pane window");
        helper.assertTrue(fence, "tool shed must have its lean-to woodshed posts (not a plain box)");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void cairnAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Roadside Shrine/Cairn: assemble its pool and confirm the shrine kit landed
        // (stone-brick columns, the wall-post altar, its lantern, the offering chest). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("cairn/shrine"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean bricks = false, altar = false, lantern = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.STONE_BRICKS)) bricks = true;
                    else if (s.is(Blocks.STONE_BRICK_WALL)) altar = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(bricks, "cairn must have stone-brick columns");
        helper.assertTrue(altar, "cairn must have its wall-post altar");
        helper.assertTrue(lantern, "cairn must be lit by a lantern");
        helper.assertTrue(chest, "cairn must place its offering chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void graveyardAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Graveyard Corner: assemble its pool and confirm the boneyard landed
        // (headstone wall posts, the broken fence rail, a wither rose, the coffin chest). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("graveyard/plot"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean headstone = false, fence = false, rose = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.COBBLESTONE_WALL) || s.is(Blocks.ANDESITE_WALL)) headstone = true;
                    else if (s.is(Blocks.SPRUCE_FENCE)) fence = true;
                    else if (s.is(Blocks.WITHER_ROSE)) rose = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(headstone, "graveyard must have headstone wall posts");
        helper.assertTrue(fence, "graveyard must have its broken fence rail (not a plain box)");
        helper.assertTrue(rose, "graveyard must have a wither rose");
        helper.assertTrue(chest, "graveyard must place its coffin chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void collapsedCabinAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Collapsed Cabin: assemble its pool and confirm the frame + the collapse
        // landed (spruce-log posts, the cobblestone chimney, the snowy-village chest, snow blown in). Loads dev .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("collapsed_cabin/cabin"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean logs = false, chimney = false, chest = false, snow = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.SPRUCE_LOG)) logs = true;
                    else if (s.is(Blocks.COBBLESTONE)) chimney = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.SNOW)) snow = true;
                }
            }
        }
        helper.assertTrue(logs, "cabin must have spruce-log corner posts");
        helper.assertTrue(chimney, "cabin must have its cobblestone chimney");
        helper.assertTrue(chest, "cabin must place its loot chest");
        helper.assertTrue(snow, "cabin must have snow blown in through the collapse (not a plain box)");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void fossilDigAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Fossil Dig: assemble its pool and confirm the site landed (bone fossil,
        // brushable suspicious sand, the scaffold dig-frame, the tools chest), and that the badlands' one is the same site in
        // red sand. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        for (final boolean red : new boolean[]{false, true}) {
            final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod(red ? "fossil_dig/dig_red" : "fossil_dig/dig"));
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
            boolean bone = false, dig = false, scaffold = false, chest = false, wrongSand = false;
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 1; y <= 12; y++) {
                        final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                        if (s.is(Blocks.BONE_BLOCK)) bone = true;
                        else if (s.is(Blocks.SUSPICIOUS_SAND) || s.is(Blocks.SUSPICIOUS_GRAVEL)) dig = true;
                        else if (s.is(Blocks.SCAFFOLDING)) scaffold = true;
                        else if (s.is(Blocks.CHEST)) chest = true;
                        else if (s.is(red ? Blocks.SAND : Blocks.RED_SAND) || s.is(red ? Blocks.SANDSTONE : Blocks.RED_SANDSTONE)) wrongSand = true;
                    }
                }
            }
            helper.assertTrue(bone, "fossil dig must have its bone-block skeleton");
            helper.assertTrue(dig, "fossil dig must have brushable archaeology blocks");
            helper.assertTrue(scaffold, "fossil dig must have its scaffold dig-frame (not a plain box)");
            helper.assertTrue(chest, "fossil dig must place its tools chest");
            helper.assertTrue(!wrongSand, "the dig must be in the sand of its own land");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void overgrownWellAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Overgrown Well: assemble its pool and confirm the well landed (a walled
        // cobble curb, its contained water pool, the chain winch, the traveller's chest). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("overgrown_well/well"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean curb = false, water = false, lantern = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.COBBLESTONE)) curb = true;
                    else if (s.is(Blocks.WATER)) water = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(curb, "well must have its cobble curb");
        helper.assertTrue(water, "well must hold its contained water pool");
        helper.assertTrue(lantern, "well must have its winch lantern (not a plain box)");
        helper.assertTrue(chest, "well must place its traveller's chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void fishingCampAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Beached Fishing Camp: assemble its pool and confirm the camp landed (the
        // rowboat gunwale stairs, the fisher's chest, the dead campfire, a bale of dried kelp). Loads dev .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("fishing_camp/camp"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean boat = false, chest = false, campfire = false, kelp = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.SPRUCE_STAIRS)) boat = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.CAMPFIRE)) campfire = true;
                    else if (s.is(Blocks.DRIED_KELP_BLOCK)) kelp = true;
                }
            }
        }
        helper.assertTrue(boat, "fishing camp must have its rowboat gunwale stairs");
        helper.assertTrue(chest, "fishing camp must place its fisher's chest");
        helper.assertTrue(campfire, "fishing camp must have its campfire (not a plain box)");
        helper.assertTrue(kelp, "fishing camp must have a bale of dried kelp");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void ruinedFarmsteadAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Ruined Farmstead: assemble its pool and confirm the plot landed (the broken
        // fence pen, the carved-pumpkin scarecrow, a hay bale, the stores chest). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("farmstead/plot"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean pen = false, scarecrow = false, hay = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.OAK_FENCE)) pen = true;
                    else if (s.is(Blocks.CARVED_PUMPKIN)) scarecrow = true;
                    else if (s.is(Blocks.HAY_BLOCK)) hay = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(pen, "farmstead must have its split-rail fence pen");
        helper.assertTrue(scarecrow, "farmstead must have its carved-pumpkin scarecrow (not a plain box)");
        helper.assertTrue(hay, "farmstead must have a hay bale");
        helper.assertTrue(chest, "farmstead must place its stores chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void huntersBlindAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Hunter's Blind: assemble its pool and confirm the raised stand landed (the
        // log legs, the access ladder, the fletcher's chest, the ground campfire). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("hunters_blind/blind"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean legs = false, ladder = false, chest = false, campfire = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.OAK_LOG)) legs = true;
                    else if (s.is(Blocks.LADDER)) ladder = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.CAMPFIRE)) campfire = true;
                }
            }
        }
        helper.assertTrue(legs, "hunter's blind must stand on log legs");
        helper.assertTrue(ladder, "hunter's blind must have its access ladder (raised, not a plain box)");
        helper.assertTrue(chest, "hunter's blind must place its fletcher's chest");
        helper.assertTrue(campfire, "hunter's blind must have its ground campfire");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void mineHeadAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Collapsed Mine Head: assemble its pool and confirm the adit landed (the
        // log frame, the dark deepslate opening, the rail stub, the coal-ore spoil). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("mine_head/adit"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean frame = false, opening = false, rail = false, spoil = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.OAK_LOG)) frame = true;
                    else if (s.is(Blocks.DEEPSLATE)) opening = true;
                    else if (s.is(Blocks.RAIL)) rail = true;
                    else if (s.is(Blocks.COAL_ORE)) spoil = true;
                }
            }
        }
        helper.assertTrue(frame, "mine head must have its timber frame");
        helper.assertTrue(opening, "mine head must have its dark deepslate opening");
        helper.assertTrue(rail, "mine head must have its rail stub (not a plain box)");
        helper.assertTrue(spoil, "mine head must have its coal-ore spoil");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void prospectorsCampAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Prospector's Camp: assemble its pool and confirm the camp landed (the wool
        // bedroll, the cold campfire, the coal-ore spoil, the tools chest). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("prospectors_camp/camp"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean bedroll = false, campfire = false, spoil = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.LIGHT_BLUE_WOOL)) bedroll = true;
                    else if (s.is(Blocks.CAMPFIRE)) campfire = true;
                    else if (s.is(Blocks.COAL_ORE)) spoil = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(bedroll, "prospector's camp must have its wool bedroll (not a plain box)");
        helper.assertTrue(campfire, "prospector's camp must have its campfire");
        helper.assertTrue(spoil, "prospector's camp must have its coal-ore spoil");
        helper.assertTrue(chest, "prospector's camp must place its tools chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void banditCampAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 1 — the Bandit Camp: assemble its pool and confirm the hideout landed (a wool
        // bedroll/banner, the cold campfire, the bone-block carcass, the spoils chest). Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("bandit_camp/camp"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean wool = false, campfire = false, bones = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.RED_WOOL)) wool = true;
                    else if (s.is(Blocks.CAMPFIRE)) campfire = true;
                    else if (s.is(Blocks.BONE_BLOCK)) bones = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(wool, "bandit camp must have its wool bedrolls/banner (not a plain box)");
        helper.assertTrue(campfire, "bandit camp must have its campfire");
        helper.assertTrue(bones, "bandit camp must have its bone-block carcass");
        helper.assertTrue(chest, "bandit camp must place its spoils chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void windmillAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Create Broken Windmill. Assemble on the vanilla gametest classpath (no
        // Create): the create: machinery (casing/shaft/cogwheel) resolves to AIR, so we assert the VANILLA shell — the
        // stone-brick tower, its cap, the fence arms of the sails (the anti-box silhouette), the scrap chest, a cobweb.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("windmill/mill"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean brick = false, cap = false, chest = false, web = false;
        int arms = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 16; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.STONE_BRICKS) || s.is(Blocks.MOSSY_STONE_BRICKS) || s.is(Blocks.CRACKED_STONE_BRICKS)) brick = true;
                    else if (s.is(Blocks.DARK_OAK_STAIRS)) cap = true;
                    else if (s.is(Blocks.SPRUCE_FENCE)) arms++;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.COBWEB)) web = true;
                }
            }
        }
        helper.assertTrue(brick, "windmill must have its stone-brick tower");
        helper.assertTrue(cap, "windmill must have its wooden cap");
        helper.assertTrue(arms >= 16, "windmill must have the arms of its sails (not a plain box; got " + arms + " fences)");
        helper.assertTrue(chest, "windmill must place its scrap chest");
        helper.assertTrue(web, "windmill must be cobwebbed (derelict)");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void watermillAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Create Derelict Watermill. Without Create the wheel, shaft, press and casing
        // are AIR; assert the vanilla shell: the stone walls, the plank gables, the steep roof, the scrap chest.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("watermill/mill"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean cobble = false, plank = false, chest = false;
        int roof = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.COBBLESTONE) || s.is(Blocks.MOSSY_COBBLESTONE)) cobble = true;
                    else if (s.is(Blocks.SPRUCE_PLANKS)) plank = true;
                    else if (s.is(Blocks.DARK_OAK_STAIRS)) roof++;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(cobble, "watermill must have its field-stone walls");
        helper.assertTrue(plank, "watermill must have its plank gables");
        helper.assertTrue(roof >= 40, "watermill must have its steep roof, holes and all (got " + roof + " stairs)");
        helper.assertTrue(chest, "watermill must place its scrap chest");
        helper.succeed();
    }

    /** The race under the mill's wheel has one spring, at the sluice, and must run from there to the far end, in its channel,
     *  also after the water has had time to settle. With Create ({@code -PwithCreate}) that turns the wheel and the press. */
    @GameTest(template = BIG_REGION, timeoutTicks = 200)
    public static void watermillWaterRuns(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(8, 4, 8));
        final var size = placeOnPad(helper, "watermill/mill", corner, 0).getSize();
        for (int x = 1; x <= 7; x++) { // the first tick a neighbour gives it, as when a player breaks something there
            final BlockPos p = corner.offset(x, 0, 1);
            level.scheduleTick(p, level.getFluidState(p).getType(), 1);
        }
        helper.startSequence().thenIdle(80).thenWaitUntil(() -> {
            int wet = 0;
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(size))) {
                wet += level.getFluidState(p).isEmpty() ? 0 : 1;
            }
            helper.assertTrue(wet == 7, "the water must stay in its channel of 7 cells (got " + wet + ")");
            for (int x = 1; x <= 7; x++) {
                final var water = level.getFluidState(corner.offset(x, 0, 1));
                helper.assertTrue(water.isSource() == (x == 1) && water.getAmount() == 9 - x,
                        "the water must run from the sluice to the far end (cell " + x + " is " + water + ")");
            }
            if (!ModList.get().isLoaded("create")) {
                return;
            }
            int ring = 0;
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(3, 1, 1), corner.offset(5, 3, 1))) {
                ring += blockId(level, p).equals("create:water_wheel_structure") ? 1 : 0;
            }
            helper.assertTrue(blockId(level, corner.offset(4, 2, 1)).equals("create:large_water_wheel") && ring == 8,
                    "the great wheel must stand, with its rim round it (got " + ring + " of 8)");
            helper.assertTrue(speed(level, corner.offset(4, 2, 1)) != 0, "the water must turn the wheel");
            helper.assertTrue(speed(level, corner.offset(4, 2, 3)) != 0, "the wheel must drive the press inside");
        }).thenSucceed();
    }

    private static String blockId(ServerLevel level, BlockPos p) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).toString();
    }

    /** The speed of a Create machine, which it only saves while it turns. */
    private static float speed(ServerLevel level, BlockPos p) {
        final var machine = level.getBlockEntity(p);
        return machine == null ? 0 : machine.saveWithoutMetadata(level.registryAccess()).getFloat("Speed");
    }

    @GameTest(template = BIG_REGION)
    public static void trainShedAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Create Abandoned Train Shed. Without Create the shaft bogies + brass/copper
        // casing cars are AIR; assert the vanilla shell — the rail stub, the gravel yard, the open-sided timber shed's
        // log posts, the scrap chest.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("train_shed/shed"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean rail = false, gravel = false, log = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.RAIL)) rail = true;
                    else if (s.is(Blocks.GRAVEL)) gravel = true;
                    else if (s.is(Blocks.OAK_LOG)) log = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(rail, "train shed must have its rail stub");
        helper.assertTrue(gravel, "train shed must have its gravel rail-yard");
        helper.assertTrue(log, "train shed must have its open-sided shed's log posts (not a plain box)");
        helper.assertTrue(chest, "train shed must place its scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void drillRigAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Create Rusted Drill Rig. Without Create the drill/gearbox/shaft/casing are
        // AIR; assert the vanilla shell — the scaffold derrick, the ruptured fluid works' cauldron, the spoil gravel,
        // the scrap chest.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("drill_rig/rig"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean scaffold = false, cauldron = false, gravel = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.SCAFFOLDING)) scaffold = true;
                    else if (s.is(Blocks.CAULDRON)) cauldron = true;
                    else if (s.is(Blocks.GRAVEL)) gravel = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(scaffold, "drill rig must have its scaffold derrick (not a plain box)");
        helper.assertTrue(cauldron, "drill rig must have its ruptured fluid works");
        helper.assertTrue(gravel, "drill rig must have its spoil heaps");
        helper.assertTrue(chest, "drill rig must place its scrap chest");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void createRareGateIsInertWithoutMod(GameTestHelper helper) {
        if (ModList.get().isLoaded("create")) {
            helper.succeed(); // this asserts the requires-mod gate's ABSENT-mod path; under -PwithCreate Create IS
            return;           // loaded, so requires:[create] correctly reports present — skip (createZincOreActuallyPlaces covers that run)
        }
        // VARIETYSTRUCTUREPLAN Band 2 (A3) — the requires-mod gate: a rare structure requiring an absent mod is filtered
        // out (requiresPresent() == false) BEFORE any RNG, so it consumes no roll (inert-without-the-mod / determinism
        // parity). Create is normally not on the gametest classpath (the guard above skips this under -PwithCreate), so a
        // requires:["create"] build must report NOT present, while a no-requires build is always eligible.
        final var gated = new dev.gemberkoekje.skyseed.worldgen.theme.RareStructure(
                0.05f, 3, null, java.util.List.of(), false, java.util.List.of(),
                java.util.Optional.empty(), java.util.Optional.empty(), java.util.List.of("create"), true);
        final var plain = new dev.gemberkoekje.skyseed.worldgen.theme.RareStructure(
                0.05f, 6, null, java.util.List.of(), false, java.util.List.of(),
                java.util.Optional.empty(), java.util.Optional.empty(), java.util.List.of(), true);
        helper.assertTrue(!gated.requiresPresent(), "a requires:[create] build must be filtered out when Create is absent");
        helper.assertTrue(plain.requiresPresent(), "a no-requires build must always be eligible");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void ieFactoryAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Immersive Engineering Dilapidated Factory. Without IE the concrete/sheetmetal/
        // treated-wood/crate/machinery blocks are AIR, so we assert the vanilla parts — the copper of the
        // sawtooth roof, the rubble, the lantern, a cobweb, and the scrap chest.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("ie_factory/factory"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean cobble = false, lantern = false, web = false, chest = false;
        int roof = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.COBBLESTONE)) cobble = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                    else if (s.is(Blocks.COBWEB)) web = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.WAXED_CUT_COPPER_STAIRS) || s.is(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS)) roof++;
                }
            }
        }
        helper.assertTrue(cobble, "IE factory must have its cobblestone rubble (vanilla shell)");
        helper.assertTrue(roof >= 50, "IE factory must have its sawtooth roof, holes and all (got " + roof + " stairs)");
        helper.assertTrue(lantern, "IE factory must have its lantern");
        helper.assertTrue(web, "IE factory must be cobwebbed (derelict)");
        helper.assertTrue(chest, "IE factory must place its scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void powerlineAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Immersive Engineering Fallen Powerline. Without IE the mast/arms/connectors/
        // transformer are AIR, so we assert the vanilla shell — the cobble footings/rubble, the warning lantern, a
        // cobweb, and the wire-scrap chest.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("powerline/pylon"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean cobble = false, lantern = false, web = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 20; y++) { // the lantern is on top of the mast
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.COBBLESTONE)) cobble = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                    else if (s.is(Blocks.COBWEB)) web = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(cobble, "powerline must have its cobblestone footings/rubble (vanilla shell)");
        helper.assertTrue(lantern, "powerline must have its warning lantern");
        helper.assertTrue(web, "powerline must be cobwebbed (derelict)");
        helper.assertTrue(chest, "powerline must place its wire-scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void ae2LabAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Gutted AE2 Lab. Without AE2 the certus/fluix quartz blocks resolve to AIR, so
        // the test asserts the vanilla parts: the dark plinth and dome ribs, the rubble, the scrap chest, the scorched mount
        // of the empty cradle and the end-rod conduits. With AE2 ({@code -PwithAe2}) it also looks for the glass dome, and that
        // nothing the player has to earn (D4) stands here. Loads dev .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("ae2_lab/lab"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean rubble = false, chest = false, pit = false, conduit = false;
        int ribs = 0, glass = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.COBBLED_DEEPSLATE)) rubble = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.DEEPSLATE)) pit = true;
                    else if (s.is(Blocks.END_ROD)) conduit = true;
                    else if (s.is(Blocks.POLISHED_DEEPSLATE)) ribs++;
                    final String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();
                    glass += id.equals("ae2:quartz_glass") ? 1 : 0;
                    helper.assertTrue(!id.startsWith("ae2:sky_stone") && !id.equals("ae2:controller"), "the AE2 lab gives away " + id);
                }
            }
        }
        helper.assertTrue(rubble, "AE2 lab must have the rubble of its fallen corner");
        helper.assertTrue(ribs >= 20, "AE2 lab must have its plinth, door frame and dome ribs (got " + ribs + " blocks)");
        helper.assertTrue(glass >= 30 || !ModList.get().isLoaded("ae2"), "AE2 lab must have its glass dome (got " + glass + " blocks)");
        helper.assertTrue(chest, "AE2 lab must place its scrap chest");
        helper.assertTrue(pit, "AE2 lab must have its scorched-deepslate mount in the empty cradle (D4: no controller placed)");
        helper.assertTrue(conduit, "AE2 lab must have its conduits and antenna");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void wizardHutAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Iron's Spells Small Wizard's Hut (all-vanilla; the mage comes from the theme
        // mobs pack). Assert the arcane kit + the pointed witch-hat spire: a bookshelf, the brewing stand, the chest, and
        // the spruce-stair roof. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("wizard_hut/hut"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean shelf = false, brew = false, chest = false, spire = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.BOOKSHELF)) shelf = true;
                    else if (s.is(Blocks.BREWING_STAND)) brew = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.SPRUCE_STAIRS)) spire = true;
                }
            }
        }
        helper.assertTrue(shelf, "wizard hut must have a bookshelf");
        helper.assertTrue(brew, "wizard hut must have its brewing stand");
        helper.assertTrue(chest, "wizard hut must place its chest");
        helper.assertTrue(spire, "wizard hut must have its pointed witch-hat roof (not a plain box)");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void wizardTowerAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Iron's Spells Wizard's Tower. Assert the stone shaft, the multi-storey ladder,
        // a bookshelf study, and the chest. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("wizard_tower/tower"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean bricks = false, ladder = false, shelf = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.STONE_BRICKS)) bricks = true;
                    else if (s.is(Blocks.LADDER)) ladder = true;
                    else if (s.is(Blocks.BOOKSHELF)) shelf = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(bricks, "wizard tower must have its stone-brick shaft");
        helper.assertTrue(ladder, "wizard tower must have its multi-storey ladder (not a plain box)");
        helper.assertTrue(shelf, "wizard tower must have a bookshelf study");
        helper.assertTrue(chest, "wizard tower must place its chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void cursedObeliskAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Iron's Spells Cursed Obelisk. Assert the dark spire + the cursed altar: a
        // deepslate block, the soul lantern, a wither rose, and the grave-goods chest. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("cursed_obelisk/obelisk"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean spire = false, beacon = false, rose = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.DEEPSLATE)) spire = true;
                    else if (s.is(Blocks.SOUL_LANTERN)) beacon = true;
                    else if (s.is(Blocks.WITHER_ROSE)) rose = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(spire, "cursed obelisk must have its dark-stone spire");
        helper.assertTrue(beacon, "cursed obelisk must have the soul lanterns at its altar");
        helper.assertTrue(rose, "cursed obelisk must have its wither rose (necrotic)");
        helper.assertTrue(chest, "cursed obelisk must place its grave-goods chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void inferiumPlotAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Mystical Agriculture Abandoned Inferium Plot. The farmland/crops/accelerator
        // are mod blocks (air without Mystical Agriculture), so assert the deliberate vanilla shell: the scarecrow's
        // carved-pumpkin head, the broken oak-fence perimeter, the water-cauldron trough, and the scrap chest. Loads .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("inferium_plot/plot"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean scarecrow = false, fence = false, trough = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.CARVED_PUMPKIN)) scarecrow = true;
                    else if (s.is(Blocks.OAK_FENCE)) fence = true;
                    else if (s.is(Blocks.WATER_CAULDRON)) trough = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(scarecrow, "inferium plot must have its scarecrow (carved-pumpkin head; not a plain box)");
        helper.assertTrue(fence, "inferium plot must have its broken oak-fence perimeter");
        helper.assertTrue(trough, "inferium plot must have its water-cauldron trough");
        helper.assertTrue(chest, "inferium plot must place its scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void cookHomesteadAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 2 — the Farmer's Delight Overgrown Cook's Homestead. The kitchen fittings + crops are
        // mod blocks (air without Farmer's Delight), so assert the deliberate vanilla shell: a corner oak-log post, the
        // cobblestone hearth-chimney, the cold campfire hearth, and the scrap chest. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("cook_homestead/homestead"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean log = false, chimney = false, hearth = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.OAK_LOG)) log = true;
                    else if (s.is(Blocks.COBBLESTONE)) chimney = true;
                    else if (s.is(Blocks.CAMPFIRE)) hearth = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(log, "cook homestead must have its oak-log corner posts");
        helper.assertTrue(chimney, "cook homestead must have its cobblestone hearth-chimney (not a plain box)");
        helper.assertTrue(hearth, "cook homestead must have its cold campfire hearth");
        helper.assertTrue(chest, "cook homestead must place its scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void ruinedChapelAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 3 (B25) — the vanilla Ruined Chapel epic. Assert the ruin's signature features: the
        // stone-brick shell, the bell-cote bell, the soul-lantern over the altar, and the reliquary chest. Loads .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("ruined_chapel/chapel"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean brick = false, bell = false, lantern = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 16; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.STONE_BRICKS)) brick = true;
                    else if (s.is(Blocks.BELL)) bell = true;
                    else if (s.is(Blocks.SOUL_LANTERN)) lantern = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(brick, "ruined chapel must have its stone-brick shell");
        helper.assertTrue(bell, "ruined chapel must hang its bell-cote bell (not a plain box)");
        helper.assertTrue(lantern, "ruined chapel must light its altar with a soul lantern");
        helper.assertTrue(chest, "ruined chapel must place its reliquary chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void magitechWorkshopAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 3 (B26) — the Create + Iron's Spells Magitech Workshop. The Create machinery is mod
        // blocks (air without Create) and Iron's contributes no blocks, so assert the vanilla arcane shell: the enchanting
        // table, a bookshelf, the amethyst focus, and the scrap chest. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("magitech_workshop/workshop"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean table = false, shelf = false, amethyst = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.ENCHANTING_TABLE)) table = true;
                    else if (s.is(Blocks.BOOKSHELF)) shelf = true;
                    else if (s.is(Blocks.AMETHYST_BLOCK)) amethyst = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(table, "magitech workshop must have its arcane enchanting table");
        helper.assertTrue(shelf, "magitech workshop must have a bookshelf study");
        helper.assertTrue(amethyst, "magitech workshop must have its amethyst focus (not a plain box)");
        helper.assertTrue(chest, "magitech workshop must place its scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void essenceFarmAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 3 (B27) — the Create + Mystical Agriculture Automated Essence Farm. The Create
        // machinery + the MA farmland/crops are mod blocks (air without their mods), so assert the vanilla shell:
        // the oak-log beam of the harvester, the fence rails of the pergola, the lantern, and the control chest. Loads .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("essence_farm/farm"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean gantry = false, fence = false, lantern = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.OAK_LOG)) gantry = true;
                    else if (s.is(Blocks.OAK_FENCE)) fence = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(gantry, "essence farm must have its oak-log harvester beam (not a plain box)");
        helper.assertTrue(fence, "essence farm must have the oak-fence rails of its pergola");
        helper.assertTrue(lantern, "essence farm must have the lantern of its lean-to");
        helper.assertTrue(chest, "essence farm must place its control chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void feToMeSubstationAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 3 (B28) — the Immersive Engineering + AE2 FE→ME Substation. The IE + AE2 machinery is
        // mod blocks (air without their mods), so assert the vanilla shell: the scorched floor under the core with
        // the empty controller socket (deepslate), the END_ROD antennas, the chest, and the lantern. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("substation/substation"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean deepslate = false, antenna = false, chest = false, lantern = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.DEEPSLATE)) deepslate = true;
                    else if (s.is(Blocks.END_ROD)) antenna = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                }
            }
        }
        helper.assertTrue(deepslate, "substation must have its empty deepslate controller socket");
        helper.assertTrue(antenna, "substation must have the antennas of its mast (not a plain box)");
        helper.assertTrue(chest, "substation must place its scrap chest");
        helper.assertTrue(lantern, "substation must have its lantern");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void alchemistsDistilleryAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 3 (B29) — the Immersive Engineering + Iron's Spells Alchemist's Distillery. The IE
        // machinery is mod blocks (air without IE) and Iron's contributes no blocks, so assert the vanilla arcane still:
        // the weathered-copper neck of the still, the brewing stand, the amethyst focus, and the chest. Loads .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("distillery/distillery"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean copper = false, still = false, amethyst = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.WEATHERED_COPPER)) copper = true;
                    else if (s.is(Blocks.BREWING_STAND)) still = true;
                    else if (s.is(Blocks.AMETHYST_BLOCK)) amethyst = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(copper, "distillery must have its weathered-copper still (not a plain box)");
        helper.assertTrue(still, "distillery must have its brewing stand");
        helper.assertTrue(amethyst, "distillery must have its amethyst focus");
        helper.assertTrue(chest, "distillery must place its essence-scrap chest");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void skyFreightDepotAssembles(GameTestHelper helper) {
        // VARIETYSTRUCTUREPLAN Band 3 (B30) — the Create + Immersive Engineering Sky-Freight Depot. The Create train + IE
        // conveyors/crates are mod blocks (air without their mods), so assert the vanilla depot shell: the gravel bed of the
        // siding, the mast of the crane, the lanterns and the freight-scrap chest. Loads dev-generated .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("freight_depot/depot"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        boolean bed = false, crane = false, lantern = false, chest = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 16; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.GRAVEL)) bed = true;
                    else if (s.is(Blocks.STRIPPED_SPRUCE_LOG) && y >= 13) crane = true;
                    else if (s.is(Blocks.LANTERN)) lantern = true;
                    else if (s.is(Blocks.CHEST)) chest = true;
                }
            }
        }
        helper.assertTrue(bed, "freight depot must have the gravel bed of its siding");
        helper.assertTrue(crane, "freight depot must have its tall crane (not a plain box)");
        helper.assertTrue(lantern, "freight depot must have its signal lantern");
        helper.assertTrue(chest, "freight depot must place its freight-scrap chest");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void endPortalEdgesCraftFromShardAndRelics(GameTestHelper helper) {
        // Phase-1 (End chapter) collect-a-thon: each of the four portal edges is a shapeless craft of one Portal Frame
        // Shard + two structure relics. Resolving the recipe also proves every ingredient id is a registered item.
        final ServerLevel level = helper.getLevel();
        final String[][] edges = {
                {"grand_edge", "mansion_relic", "monument_relic"}, {"temple_edge", "desert_relic", "jungle_relic"},
                {"camp_edge", "trial_relic", "outpost_relic"}, {"nether_edge", "fortress_relic", "bastion_relic"}};
        for (final String[] e : edges) {
            final net.minecraft.world.item.crafting.CraftingInput input =
                    net.minecraft.world.item.crafting.CraftingInput.of(3, 1, java.util.List.of(
                            new net.minecraft.world.item.ItemStack(ModItems.PARTS.get("portal_frame_shard").get()),
                            new net.minecraft.world.item.ItemStack(ModItems.PARTS.get(e[1]).get()),
                            new net.minecraft.world.item.ItemStack(ModItems.PARTS.get(e[2]).get())));
            final var recipe = level.getRecipeManager().getRecipeFor(
                    net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
            helper.assertTrue(recipe.isPresent(), "no crafting recipe for " + e[0] + " (shard + " + e[1] + " + " + e[2] + ")");
            helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess()).is(ModItems.PARTS.get(e[0]).get()),
                    e[0] + " recipe did not produce the edge");
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void endPortalSeedCraftsFromFourEdges(GameTestHelper helper) {
        // Phase-1 payoff: the four portal edges set in a cross forge the End Portal Seed (which grows the portal chamber).
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack none = net.minecraft.world.item.ItemStack.EMPTY;
        final java.util.function.Function<String, net.minecraft.world.item.ItemStack> part =
                id -> new net.minecraft.world.item.ItemStack(ModItems.PARTS.get(id).get());
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(
                        none, part.apply("grand_edge"), none,
                        part.apply("camp_edge"), none, part.apply("temple_edge"),
                        none, part.apply("nether_edge"), none));
        final var recipe = level.getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the End Portal Seed from the four edges");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess())
                        .is(ModItems.SEEDS.get("end_portal").get()),
                "the edge cross did not produce the End Portal Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void endPortalDropsSeedIntoStructureLoot(GameTestHelper helper) {
        // Phase-1 collect-a-thon: a global loot modifier seeds the Portal Frame Shard into dungeon loot and each relic
        // into its structure's loot table. Roll a couple of the targeted tables across fixed seeds (deterministic) and
        // confirm the modifier's item appears — proving the GLM is registered, loaded, and gated to the right table.
        final ServerLevel level = helper.getLevel();
        final String[][] cases = {
                {"minecraft:chests/simple_dungeon", "portal_frame_shard"},
                {"minecraft:chests/woodland_mansion", "mansion_relic"}};
        for (final String[] c : cases) {
            final var table = level.getServer().reloadableRegistries().getLootTable(
                    net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                            net.minecraft.resources.ResourceLocation.parse(c[0])));
            final var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
                            net.minecraft.world.phys.Vec3.ZERO)
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            boolean found = false;
            for (long seed = 1; seed <= 80 && !found; seed++) {
                for (final net.minecraft.world.item.ItemStack s : table.getRandomItems(params, seed)) {
                    if (s.is(ModItems.PARTS.get(c[1]).get())) { found = true; break; }
                }
            }
            helper.assertTrue(found, "the loot modifier never added " + c[1] + " to " + c[0] + " over 80 rolls");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void endPortalChamberHasTwelveEmptyFrames(GameTestHelper helper) {
        // The End Portal Seed grows the portal chamber: a stronghold room with the vanilla 12-frame End portal ring,
        // frames empty so the player lights it with Eyes of Ender. Assert exactly 12 frames, all empty, AND that every
        // frame faces the ring's centre — the inward-facing layout vanilla requires, so dropping the 12th eye in-game
        // actually opens the portal (a flipped frame would leave 12 frames that never form a portal). (Loads .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("end_portal/chamber"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        final java.util.List<BlockPos> frames = new java.util.ArrayList<>();
        final java.util.List<net.minecraft.core.Direction> facings = new java.util.ArrayList<>();
        int eyed = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 12; y++) {
                    final BlockState s = helper.getBlockState(new BlockPos(x, y, z));
                    if (s.is(Blocks.END_PORTAL_FRAME)) {
                        frames.add(new BlockPos(x, y, z));
                        facings.add(s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING));
                        if (s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EYE)) {
                            eyed++;
                        }
                    }
                }
            }
        }
        helper.assertTrue(frames.size() == 12, "the portal chamber must have exactly 12 end-portal frames (got " + frames.size() + ")");
        helper.assertTrue(eyed == 0, "the frames must start empty so the player lights the portal (eyed=" + eyed + ")");
        double sx = 0;
        double sz = 0;
        for (final BlockPos p : frames) {
            sx += p.getX();
            sz += p.getZ();
        }
        final double cx = sx / frames.size(); // the ring centre (rotation-invariant — works at any placed orientation)
        final double cz = sz / frames.size();
        for (int i = 0; i < frames.size(); i++) {
            final BlockPos p = frames.get(i);
            final double dx = p.getX() - cx;
            final double dz = p.getZ() - cz;
            final net.minecraft.core.Direction want = Math.abs(dz) > Math.abs(dx)
                    ? (dz < 0 ? net.minecraft.core.Direction.SOUTH : net.minecraft.core.Direction.NORTH)
                    : (dx < 0 ? net.minecraft.core.Direction.EAST : net.minecraft.core.Direction.WEST);
            helper.assertTrue(facings.get(i) == want,
                    "frame at " + p + " faces " + facings.get(i) + " but must face the ring centre (" + want + ") to form the portal");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void returnPortalShrineHasEndPortal(GameTestHelper helper) {
        // The Return Portal Seed (End-only) grows an end-stone shrine around an End exit portal; in the End that
        // end_portal block sends the player home to the overworld. Verify the 3x3 portal assembles. (Loads .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("return_portal/shrine"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        int portal = 0;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 1; y <= 6; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.END_PORTAL)) {
                        portal++;
                    }
                }
            }
        }
        helper.assertTrue(portal == 9, "the return shrine should hold a 3x3 End exit portal (got " + portal + ")");
        // Rods stand round the pool and on the three spires that are still up, each of another height. Nothing hangs over it.
        final var rods = new java.util.TreeSet<Integer>();
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                boolean under = false;
                for (int y = 1; y <= 16; y++) {
                    final var st = helper.getBlockState(new BlockPos(x, y, z));
                    helper.assertTrue(!under || st.isAir(), "nothing may hang over the pool (" + st.getBlock() + ")");
                    under |= st.is(Blocks.END_PORTAL);
                    if (st.is(Blocks.END_ROD)) {
                        rods.add(y);
                    }
                }
            }
        }
        helper.assertTrue(rods.size() == 4, "the shrine should have three spires of different height (got end rods at " + rods + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void endCityHasPurpurTowerAndShipChest(GameTestHelper helper) {
        // Full jigsaw (SKYENDCITYPLAN Phases 1+4): a base section + stacking overhanging tiers + a terraced roof, and a
        // guaranteed fat tower off the base's east arm carrying the End ship. Verify it assembles AND stacks vertically
        // (not one box) — purpur built, magenta-glass windows, two loot chests (tower treasure + ship reward), and the
        // ship's dragon-head bow riding ELEVATED on the fat tower (not down at the base). Placed low to fit the scan.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("end_city/start"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 3, origin, false, "", 0, null, 1L);
        int purpur = 0, chests = 0, maxPurpurY = Integer.MIN_VALUE, dragonY = Integer.MIN_VALUE;
        boolean glass = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 0; y < 24; y++) {
                    final var st = helper.getBlockState(new BlockPos(x, y, z));
                    if (st.is(Blocks.PURPUR_BLOCK) || st.is(Blocks.PURPUR_PILLAR) || st.is(Blocks.PURPUR_STAIRS) || st.is(Blocks.PURPUR_SLAB)) {
                        purpur++;
                        if (Math.abs(x - 24) <= 5 && Math.abs(z - 24) <= 5) {
                            maxPurpurY = Math.max(maxPurpurY, y); // the tower itself, not the mast of the ship beside it
                        }
                    } else if (st.is(Blocks.CHEST)) {
                        chests++;
                    } else if (st.is(Blocks.DRAGON_HEAD)) {
                        dragonY = Math.max(dragonY, y);
                    } else if (st.is(Blocks.MAGENTA_STAINED_GLASS)) {
                        glass = true;
                    }
                }
            }
        }
        helper.assertTrue(purpur > 80, "the End City should be built of purpur (got " + purpur + ")");
        helper.assertTrue(chests >= 2, "the End City needs a tower chest and a ship chest (got " + chests + ")");
        helper.assertTrue(glass, "the tiers should carry magenta-glass windows");
        // The base shell's ceiling sits ~8 above its floor (region y2); a stacked tier/roof puts purpur well above that.
        helper.assertTrue(maxPurpurY > 13, "the End City should stack tiers above its base, not be one box "
                + "(top purpur Y " + maxPurpurY + ")");
        // The ship now rides the fat tower's deck, well above the base floor (region y2) — not cantilevered at ground level.
        helper.assertTrue(dragonY > 8, "the End ship (dragon-head bow) should ride the elevated fat tower, not the base "
                + "(dragon head Y " + dragonY + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void endCitySproutsTowers(GameTestHelper helper) {
        // Phase 2: the spire pieces (tower_piece -> ... -> tower_top) assemble into a tall, end-rod-lit purpur tower.
        // Place the tower_piece pool directly — its down 'ec_spire' seat roots it — so the ship/tiers/bridges of a full
        // assembly don't confound the measurement. The assembly RNG is featureSeed ^ origin and the gametest engine
        // relocates this test per run, so any one seed's spire height varies run to run; sample plenty of seeds and
        // assert the BEST rises well past a single segment, lit by end rods (the wide sample is what keeps it robust).
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("end_city/tower_piece"));
        int bestSpan = 0;
        boolean rods = false;
        for (long seed = 1; seed <= 24; seed++) {
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("skyseed:ec_spire"), 6, origin, false, "", 0, null, seed);
            int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        final var st = helper.getBlockState(new BlockPos(x, y, z));
                        if (st.is(Blocks.PURPUR_BLOCK)) {
                            minY = Math.min(minY, y);
                            maxY = Math.max(maxY, y);
                        } else if (st.is(Blocks.END_ROD)) {
                            rods = true;
                        }
                    }
                }
            }
            if (maxY > minY) {
                bestSpan = Math.max(bestSpan, maxY - minY);
            }
        }
        helper.assertTrue(bestSpan > 6, "the spire should rise tall, not a stub (best purpur Y-span " + bestSpan + ")");
        helper.assertTrue(rods, "the tower should be end-rod-lit");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void endCityBridgesAcrossVoid(GameTestHelper helper) {
        // Phase 3: side branches also fling end-stone-brick bridges out over the void to a second 'wing' section.
        // The assembly RNG is featureSeed ^ origin (Jigsaw.placeCapped), and the gametest engine lays this test out
        // at a different world position each run, so any single seed's layout varies run to run. Sample plenty of
        // seeds and assert the BEST flings a bridge well beyond the tiered core — the only end-stone brick in the
        // core is the floor_b tiers' wall accents (within ~±4 of centre region 24), so brick reaching past that must
        // be a bridge deck spanning the void. (The wide sample is what keeps this robust to the per-run origin.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("end_city/start"));
        int bestBrickReach = 0;
        for (long seed = 1; seed <= 24; seed++) {
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 6, origin, false, "", 0, null, seed);
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 12; y < 24; y++) { // above the ship, whose deck is end stone brick too
                        if (helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.END_STONE_BRICKS)) {
                            bestBrickReach = Math.max(bestBrickReach, Math.max(Math.abs(x - 24), Math.abs(z - 24)));
                        }
                    }
                }
            }
        }
        helper.assertTrue(bestBrickReach > 6, "the End City should bridge out over the void to a second section "
                + "(best bridge end-stone-brick reach " + bestBrickReach + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void endCityTiersAreDetailed(GameTestHelper helper) {
        // Phase 5 detailing: every tier gets an end-stone-brick foundation course AND a corbel — a ring of upside-down
        // purpur stairs under the lip (at y0, the lip floor) bevelling the overhang's underside, the iconic End City
        // look. Checked on the templates (floor_a carried no brick at all before this pass).
        final ServerLevel level = helper.getLevel();
        for (final String id : new String[]{"end_city/floor_a", "end_city/floor_b"}) {
            final StructureTemplate t = level.getStructureManager().get(skyseed(id)).orElseThrow();
            final boolean brick = !t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.END_STONE_BRICKS).isEmpty();
            int corbel = 0;
            for (final var s : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.PURPUR_STAIRS)) {
                if (s.pos().getY() == 0) {   // the corbel ring sits at the lip floor (y0); the parapet rail is at y1
                    corbel++;
                }
            }
            helper.assertTrue(brick, id + " should carry an end-stone-brick accent course");
            helper.assertTrue(corbel >= 8, id + " should bevel its lip with a corbel ring (got " + corbel + " y0 stairs)");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void dragonTrophyMonumentHasEmptyEggPedestal(GameTestHelper helper) {
        // Phase 6 capstone: the Dragon Trophy grows a monument — a purpur-capped pedestal + four dragon heads — but
        // NO dragon egg (the egg is unique; the player sets their own). Verify it assembles and carries no egg. (Loads .nbt.) Every head must look
        // at the pedestal: a head's rotation runs clockwise from north, half a turn off a sign's, which is easy to flip.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("dragon_trophy/monument"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        final var heads = new java.util.HashMap<BlockPos, Integer>();
        BlockPos pedestal = null;
        boolean egg = false, brick = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 0; y < 24; y++) {
                    final var st = helper.getBlockState(new BlockPos(x, y, z));
                    if (st.is(Blocks.DRAGON_HEAD)) {
                        heads.put(new BlockPos(x, y, z), st.getValue(net.minecraft.world.level.block.SkullBlock.ROTATION));
                    } else if (st.is(Blocks.PURPUR_BLOCK)) {
                        pedestal = new BlockPos(x, y, z);
                    } else if (st.is(Blocks.DRAGON_EGG)) {
                        egg = true;
                    } else if (st.is(Blocks.END_STONE_BRICKS)) {
                        brick = true;
                    }
                }
            }
        }
        helper.assertTrue(brick, "the trophy dais should be end-stone bricks");
        helper.assertTrue(pedestal != null, "the trophy pedestal should have a purpur cap");
        helper.assertTrue(heads.size() == 4, "the trophy should have four dragon heads (got " + heads.size() + ")");
        for (final var head : heads.entrySet()) {
            final double yaw = Math.toRadians(head.getValue() * 22.5);   // 0 = north (-Z), clockwise
            final double dx = pedestal.getX() - head.getKey().getX(), dz = pedestal.getZ() - head.getKey().getZ();
            final double toward = (Math.sin(yaw) * dx - Math.cos(yaw) * dz) / Math.hypot(dx, dz);   // 1 = straight at it
            helper.assertTrue(toward > 0.9, "the dragon head at " + head.getKey() + " should face the egg pedestal (rotation "
                    + head.getValue() + ")");
        }
        helper.assertTrue(!egg, "the trophy must NOT include a dragon egg (it would duplicate the unique egg)");
        helper.succeed();
    }

    /** Roof courses must climb the way their stairs do: a stair's FACING is its high side, so the next course up sits in
     *  FRONT of it. The same stair one up and BEHIND means the course is turned round (the Wizard Hut / Evoker Cell
     *  roofs), which renders as a row of raised lips. Checks every shipped template; block facing is otherwise inert. */
    @GameTest(template = REGION)
    public static void roofStairsClimbTowardTheRidge(GameTestHelper helper) {
        final var mgr = helper.getLevel().getServer().getStructureManager();
        final var reversed = new java.util.TreeSet<String>();
        int climbing = 0;
        for (final var id : mgr.listTemplates().filter(t -> t.getNamespace().equals(Skyseed.MODID)).toList()) {
            final StructureTemplate template = mgr.get(id).orElseThrow();
            final var stairs = new java.util.HashMap<BlockPos, net.minecraft.core.Direction>();
            final var blocks = new java.util.HashMap<BlockPos, net.minecraft.world.level.block.Block>();
            for (final var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
                if (block instanceof net.minecraft.world.level.block.StairBlock) {
                    for (final var info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block)) {
                        if (info.state().getValue(net.minecraft.world.level.block.StairBlock.HALF)
                                == net.minecraft.world.level.block.state.properties.Half.BOTTOM) {
                            stairs.put(info.pos(), info.state().getValue(net.minecraft.world.level.block.StairBlock.FACING));
                            blocks.put(info.pos(), block);
                        }
                    }
                }
            }
            for (final var stair : stairs.entrySet()) {
                final var facing = stair.getValue();
                final BlockPos above = stair.getKey().above();
                if (stairs.get(above.relative(facing)) == facing) {
                    climbing++;
                } else if (stairs.get(above.relative(facing.getOpposite())) == facing
                        && blocks.get(above.relative(facing.getOpposite())) == blocks.get(stair.getKey())) { // another block is another thing: a chimney beside a roof
                    reversed.add(id.getPath());
                }
            }
        }
        helper.assertTrue(climbing > 1000, "expected to find the shipped roofs (got " + climbing + " climbing stairs)");
        helper.assertTrue(reversed.isEmpty(), "roof stairs face away from the ridge in " + reversed);
        helper.succeed();
    }

    /** Furnaces, chests and chiseled bookshelves must show their front, not press it into a full block. The default state
     *  faces north, which in a corner is often straight into the masonry (every village forge shipped that way). */
    @GameTest(template = REGION)
    public static void blockFrontsFaceOpenSpace(GameTestHelper helper) {
        // Wool in the desert temple is a stand-in for its pressure plate.
        final var exempt = java.util.Set.of("desert_temple/chamber");
        final var expected = java.util.Map.of(Blocks.FURNACE, 15, Blocks.CHEST, 60, Blocks.CHISELED_BOOKSHELF, 30);
        final var found = new java.util.HashMap<net.minecraft.world.level.block.Block, Integer>();
        final var blocked = new java.util.TreeSet<String>();
        final var mgr = helper.getLevel().getServer().getStructureManager();
        for (final var id : mgr.listTemplates().filter(t -> t.getNamespace().equals(Skyseed.MODID)).toList()) {
            final StructureTemplate template = mgr.get(id).orElseThrow();
            final var fronted = new java.util.ArrayList<StructureTemplate.StructureBlockInfo>();
            for (final var block : expected.keySet()) {
                final var infos = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block);
                found.merge(block, infos.size(), Integer::sum);
                fronted.addAll(infos);
            }
            if (fronted.isEmpty() || exempt.contains(id.getPath())) {
                continue;
            }
            final var solid = new java.util.HashSet<BlockPos>();
            for (final var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
                // A jigsaw connector is swapped for something else on placement (often air), so it is no wall.
                if (block != Blocks.JIGSAW && block.defaultBlockState().isSolidRender(helper.getLevel(), BlockPos.ZERO)) {
                    for (final var info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block)) {
                        solid.add(info.pos());
                    }
                }
            }
            for (final var info : fronted) {
                if (solid.contains(info.pos().relative(info.state().getValue(
                        net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)))) {
                    blocked.add(id.getPath() + " " + info.pos().toShortString());
                }
            }
        }
        expected.forEach((block, least) -> helper.assertTrue(found.get(block) >= least,
                "expected at least " + least + " of " + block + " (got " + found.get(block) + ")"));
        helper.assertTrue(blocked.isEmpty(), "block fronts are covered in " + blocked);
        helper.succeed();
    }

    /** The trial chambers' ceiling trim must back onto the wall (a stair's FACING is its full side), not hang off the room
     *  side with a gap behind it. */
    @GameTest(template = REGION)
    public static void trialChamberTrimBacksOntoTheWall(GameTestHelper helper) {
        final var mgr = helper.getLevel().getServer().getStructureManager();
        final var reversed = new java.util.TreeSet<String>();
        int trim = 0;
        for (final var id : mgr.listTemplates().filter(t -> t.getNamespace().equals(Skyseed.MODID)
                && t.getPath().startsWith("trial_chamber/")).toList()) {
            final StructureTemplate template = mgr.get(id).orElseThrow();
            final var stairs = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS);
            if (stairs.isEmpty()) {
                continue;
            }
            final var wall = new java.util.HashSet<BlockPos>();
            for (final var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
                if (block.defaultBlockState().isSolidRender(helper.getLevel(), BlockPos.ZERO)) {
                    for (final var info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block)) {
                        wall.add(info.pos());
                    }
                }
            }
            for (final var stair : stairs) {
                if (stair.state().getValue(net.minecraft.world.level.block.StairBlock.HALF)
                        != net.minecraft.world.level.block.state.properties.Half.TOP) {
                    continue;
                }
                trim++;
                final var facing = stair.state().getValue(net.minecraft.world.level.block.StairBlock.FACING);
                // Trim that crosses a doorway has no wall on either side; only a wall at its open side means it is reversed.
                if (!wall.contains(stair.pos().relative(facing)) && wall.contains(stair.pos().relative(facing.getOpposite()))) {
                    reversed.add(id.getPath());
                }
            }
        }
        helper.assertTrue(trim > 100, "expected to find the ceiling trim (got " + trim + ")");
        helper.assertTrue(reversed.isEmpty(), "ceiling trim faces away from its wall in " + reversed);
        helper.succeed();
    }

    /** The pieces rebuilt from BUILDINGLOOKPLAN.md; add each one here as it is done. */
    private static final java.util.List<String> REBUILT_BUILDINGS = java.util.List.of(
            "animal/stable", "abandoned/cottage", "wizard_tower/tower",
            "witch_hut/hut", "wither_arena/arena",
            "animal/poultry_coop", "bandit_camp/camp", "prospectors_camp/camp", "desert_temple/chamber",
            "end_city/start", "end_city/wing", "end_city/fat_tower", "end_city/ship",
            "dungeon/lair_zombie", "dungeon/lair_skeleton", "dungeon/lair_spider",
            "dungeon/buried_zombie", "dungeon/buried_skeleton", "dungeon/buried_spider",
            "nether_fortress/keep", "nether_fortress/blaze_room", "nether_fortress/end", "animal/aquarium", "graveyard/plot",
            "trial_chamber/room_zombie", "trial_chamber/room_skeleton", "trial_chamber/room_spider",
            "trial_chamber/room_breeze", "trial_chamber/room_treasure", "trial_chamber/end",
            "overgrown_well/well", "cairn/shrine",
            "dungeon_complex/start", "dungeon_complex/corridor", "dungeon_complex/corner", "dungeon_complex/cross",
            "dungeon_complex/cell_block", "dungeon_complex/flooded_room", "dungeon_complex/lava_room",
            "dungeon_complex/treasure_vault", "dungeon_complex/dead_end", "dungeon_complex/stairs_down", "dungeon_complex/shaft",
            "dungeon_complex/spawner_zombie", "dungeon_complex/spawner_skeleton", "dungeon_complex/spawner_spider",
            "mineshaft/start", "mineshaft/corridor", "mineshaft/corridor_loot", "mineshaft/corridor_spawner",
            "mineshaft/cross", "mineshaft/room", "mineshaft/dead_end",
            "mineshaft_mesa/start", "mineshaft_mesa/corridor", "mineshaft_mesa/corridor_loot", "mineshaft_mesa/corridor_spawner",
            "mineshaft_mesa/cross", "mineshaft_mesa/room", "mineshaft_mesa/dead_end",
            "collapsed_cabin/cabin", "tool_shed/shed", "mine_head/adit", "farmstead/plot",
            "hunters_blind/blind", "igloo/igloo", "animal/pasture_pen", "animal/wool_pen", "impaled_boat/wreck",
            "fishing_camp/camp", "cursed_obelisk/obelisk", "wizard_hut/hut", "jungle_temple/temple",
            "ruined_portal/portal", "ruined_portal/portal_nether", "citadel/keep",
            "woodland_mansion/core_square", "woodland_mansion/core_long", "woodland_mansion/core_wide",
            "woodland_mansion/wing_library", "woodland_mansion/wing_prison", "woodland_mansion/wing_storeroom",
            "piglin_trading_post/trading_post",
            "bastion/treasure", "bastion/bridge", "bastion/housing", "bastion/remnant", "bastion/courtyard",
            "fossil_dig/dig", "windmill/mill",
            "watermill/mill", "ancient_city/plaza", "frozen_warren/warren", "return_portal/shrine", "dragon_trophy/monument",
            "ae2_lab/lab", "trail_ruins/ruins", "ocean_monument/monument", "ocean_monument/grand", "ie_factory/factory",
            "train_shed/shed", "drill_rig/rig", "powerline/pylon", "catacombs/crypt",
            "evoker_cell/cell", "outpost/tower", "cook_homestead/homestead",
            "ruined_chapel/chapel", "magitech_workshop/workshop", "substation/substation", "distillery/distillery",
            "freight_depot/depot", "essence_farm/farm");

    /** Whether {@code name} is built of the blocks of a mod that is not here: its floor and walls are air then. */
    private static boolean lacksItsMod(String name) {
        final String[] mods = switch (name.substring(0, name.indexOf('/'))) {
            case "ae2_lab" -> new String[]{"ae2"};
            case "ie_factory", "powerline", "distillery" -> new String[]{"immersiveengineering"};
            case "cook_homestead" -> new String[]{"farmersdelight"};
            case "magitech_workshop" -> new String[]{"create"};
            case "substation" -> new String[]{"immersiveengineering", "ae2"};
            case "freight_depot" -> new String[]{"create", "immersiveengineering"};
            case "essence_farm" -> new String[]{"create", "mysticalagriculture"};
            default -> new String[0];
        };
        return !java.util.Arrays.stream(mods).allMatch(ModList.get()::isLoaded);
    }

    /** A rebuilt piece must hold together in a real world: every block able to stay where it is (a lantern under a slab,
     *  a vine on a window or grass on planks pops off at the first update), and every chest with its front and the block
     *  above it clear. Template placement does no updates of its own, so nothing else would show these.
     *
     *  <p>The village's buildings come along in every skin. A shop and a forge need one bed and exactly one work block: goods
     *  that double as another trade's (a barrel, a composter) would hand its villager the wrong job. A home has only beds; the
     *  great hall, the square, the hamlet's green, the garden and the seat at a street's end have neither. */
    @GameTest(template = BIG_REGION)
    public static void rebuiltBuildingsHoldTogether(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var wrong = new java.util.ArrayList<String>();
        final var names = new java.util.ArrayList<>(REBUILT_BUILDINGS);
        level.getStructureManager().listTemplates().filter(t -> t.getNamespace().equals(Skyseed.MODID)
                && t.getPath().matches("(trade_post|village)[a-z_]*/(shop_[a-z]+|forge|great_hall|house_[a-z]+|square(_dense)?|hamlet_hub|garden|terminator)")).map(t -> t.getPath()).sorted().forEach(names::add);
        helper.assertTrue(names.size() == REBUILT_BUILDINGS.size() + 208, "expected 12 shops, a forge and 5 open places in 10 skins, 4 great halls and 4 homes in 6 skins (got "
                + (names.size() - REBUILT_BUILDINGS.size()) + ")");
        for (final String name : names) {
            // Without its mod a building's modded blocks load as air, so what hangs on them hangs on nothing.
            final boolean partial = name.startsWith("village_") && !ModList.get().isLoaded("biomeswevegone") || lacksItsMod(name);
            int workBlocks = 0;
            int beds = 0;
            final StructureTemplate template = level.getStructureManager().get(Ids.mod(name)).orElseThrow();
            final BlockPos corner = helper.absolutePos(new BlockPos(4, 4, 4));
            final var size = template.getSize();
            if (size.getX() == 0) {
                wrong.add(name + " is missing"); // a lookup that found no file caches an EMPTY template under the name
                continue;
            }
            final var cells = BlockPos.betweenClosed(corner, corner.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1));
            final int ground = name.equals("fossil_dig/dig") ? 2 : name.equals("trail_ruins/ruins") ? 3 : name.equals("frozen_warren/warren") ? 10 : 0; // starts below the surface
            for (final BlockPos p : BlockPos.betweenClosed(corner.below(), corner.offset(size.getX() - 1, ground, size.getZ() - 1))) {
                level.setBlock(p, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); // the island's pad
            }
            template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            for (final BlockPos p : cells) {
                final BlockState state = level.getBlockState(p);
                final String where = name + " " + p.subtract(corner).toShortString() + " " + state.getBlock();
                // A crop also asks for light, and that lags behind here, where every building goes up in one tick. What
                // holds a crop up is its farmland, or for the top half of Farmer's Delight's rice the rice below.
                final boolean held = state.getBlock() instanceof net.minecraft.world.level.block.CropBlock
                        ? level.getBlockState(p.below()).is(Blocks.FARMLAND) || blockId(level, p.below()).matches("farmersdelight:rice|mysticalagriculture:.*_farmland")
                        : state.canSurvive(level, p);
                if (!partial && !held) {
                    wrong.add(where + " has nothing to hold it");
                }
                if (dev.gemberkoekje.skyseed.gametest_common.WorldRules.hangsLoose(level, p)) {
                    wrong.add(where + " touches nothing");
                }
                if (net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(state)
                        .filter(poi -> poi.is(net.minecraft.tags.PoiTypeTags.ACQUIRABLE_JOB_SITE)).isPresent()) {
                    workBlocks++;
                }
                if (state.is(Blocks.RED_BED) && state.getValue(net.minecraft.world.level.block.BedBlock.PART)
                        == net.minecraft.world.level.block.state.properties.BedPart.FOOT) {
                    beds++;
                }
                if (state.is(Blocks.CHEST)) {
                    final BlockPos front = p.relative(state.getValue(net.minecraft.world.level.block.ChestBlock.FACING));
                    final boolean plate = name.startsWith("desert_temple/") && level.getBlockState(front).is(Blocks.YELLOW_WOOL); // see Traps
                    if (!plate && level.getBlockState(front).isSolidRender(level, front) || level.getBlockState(p.above()).isSolidRender(level, p.above())) {
                        wrong.add(where + " is blocked");
                    }
                }
            }
            final boolean trade = name.matches(".*/(shop_[a-z]+|forge)");
            final int sleepers = name.endsWith("/house_long") ? 2 : trade || name.contains("/house_") ? 1 : 0;
            if (name.matches("(trade_post|village).*") && (workBlocks != (trade ? 1 : 0) || beds != sleepers)) {
                wrong.add(name + " has " + workBlocks + " work blocks and " + beds + " beds");
            }
            for (final BlockPos p : cells) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** Every straight street, in every village, must offer a building on both sides: the street's side of a lot connector,
     *  drawing from the village's own lots. The modded villages had the building's side there, which draws nothing, so
     *  their shops never appeared. Reads the files, so it needs none of the mods. */
    @GameTest(template = BIG_REGION)
    public static void straightStreetsHaveLots(GameTestHelper helper) {
        final var templates = helper.getLevel().getStructureManager();
        final var streets = templates.listTemplates().filter(t -> t.getNamespace().equals(Skyseed.MODID)
                && t.getPath().matches("(trade_post|village)[a-z_]*/street_straight(_dense)?")).map(t -> t.getPath()).sorted().toList();
        helper.assertTrue(streets.size() == 20, "expected 2 straight streets in 10 villages (got " + streets.size() + ")");
        final var wrong = new java.util.ArrayList<String>();
        for (final String street : streets) {
            final String lots = "skyseed:" + street.substring(0, street.indexOf('/')) + "/lots";
            final long sides = templates.get(Ids.mod(street)).orElseThrow()
                    .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW).stream()
                    .filter(j -> j.nbt() != null && j.nbt().getString("name").equals("skyseed:lot")
                            && j.nbt().getString("target").equals("skyseed:lot_door") && j.nbt().getString("pool").equals(lots)).count();
            if (sides != 2) {
                wrong.add(street + " has a lot on " + sides + " sides");
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** A closed space you could stand in, such as a loft, needs a light in it: nobody can get in to light it, and monsters
     *  appear there. Dungeons, mines and vaults are dark on purpose. */
    @GameTest(template = BIG_REGION)
    public static void closedRoomsAreLit(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var names = new java.util.ArrayList<>(REBUILT_BUILDINGS);
        names.removeIf(name -> name.matches("(dungeon|dungeon_complex|mineshaft|mineshaft_mesa|trial_chamber|desert_temple)/.*"));
        level.getStructureManager().listTemplates().filter(t -> t.getNamespace().equals(Skyseed.MODID)
                && t.getPath().matches(ModList.get().isLoaded("biomeswevegone")
                        ? "(trade_post|village)[a-z_]*/(shop_[a-z]+|forge|great_hall|house_[a-z]+)" : "trade_post[a-z_]*/(shop_[a-z]+|forge|great_hall)")).map(t -> t.getPath()).sorted().forEach(names::add);
        final var wrong = new java.util.ArrayList<String>();
        for (final String name : names) {
            final StructureTemplate piece = level.getStructureManager().get(Ids.mod(name)).orElseThrow();
            final BlockPos corner = helper.absolutePos(new BlockPos(4, 4, 4));
            final var size = piece.getSize();
            piece.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            final BlockPos from = corner.offset(-1, 0, -1);
            final BlockPos to = corner.offset(size.getX(), size.getY(), size.getZ());
            final var seen = new java.util.HashSet<BlockPos>();
            openSpace(level, to, from, to, seen); // outdoors, and every room with a way in
            for (final BlockPos cell : BlockPos.betweenClosed(corner, corner.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
                final BlockPos p = cell.immutable();
                if (!isOpen(level, p) || seen.contains(p)) {
                    continue;
                }
                final var room = new java.util.HashSet<BlockPos>();
                openSpace(level, p, from, to, room);
                seen.addAll(room);
                final boolean standing = room.stream().anyMatch(c -> room.contains(c.above()) && !isOpen(level, c.below()));
                final boolean lit = room.stream().anyMatch(c -> java.util.Arrays.stream(Direction.values())
                        .anyMatch(d -> level.getBlockState(c.relative(d)).getLightEmission(level, c.relative(d)) > 0));
                final boolean cage = name.equals("outpost/tower") && room.contains(corner.offset(7, 1, 6)); // its golem fills it
                if (standing && !lit && !cage) {
                    wrong.add(name + " has a dark closed room of " + room.size() + " at " + p.subtract(corner).toShortString());
                }
            }
            for (final BlockPos p : BlockPos.betweenClosed(from, to)) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** Room to move through: nothing solid, or a door. */
    private static boolean isOpen(ServerLevel level, BlockPos p) {
        final BlockState state = level.getBlockState(p);
        return state.getCollisionShape(level, p).isEmpty() || state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock
                || state.is(Blocks.LADDER);
    }

    /** Collects every open cell between {@code from} and {@code to} that is connected to {@code start}. */
    private static void openSpace(ServerLevel level, BlockPos start, BlockPos from, BlockPos to, java.util.Set<BlockPos> found) {
        final var box = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(from, to);
        final var todo = new java.util.ArrayDeque<BlockPos>();
        todo.add(start.immutable());
        while (!todo.isEmpty()) {
            final BlockPos p = todo.poll();
            if (!box.isInside(p) || !isOpen(level, p) || !found.add(p)) {
                continue;
            }
            for (final Direction d : Direction.values()) {
                todo.add(p.relative(d));
            }
        }
    }

    /** Trees keep clear of buildings: the same cottage is grown on bare grass and in a dense wood with tall grass, and
     *  whatever has a roof over it must be the same. Nothing may lie around as an item, and the wood must still be there. */
    @GameTest(template = BIG_REGION)
    public static void treesKeepClearOfBuildings(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos middle = helper.absolutePos(new BlockPos(16, 6, 16)); // the ground under the cottage's anchor
        final int reach = 11;
        final var oak = Lookup.configuredFeature(level.registryAccess(), Id.of("minecraft:oak")).orElseThrow();
        final var like = IslandGenerator.planIsland(level, middle, theme(level, "gametest/structure"), level.getBiome(middle), RandomSource.create(11L));
        final var site = like.jigsaws().get(0);
        final var cottage = new IslandPlan.JigsawSite(site.pool(), site.target(), site.depth(), site.pad(), 0, middle.above(),
                site.reach(), site.capPrefix(), site.capCount(), site.capFiller(), site.centerpiece(), site.trestles(),
                site.stiltHeight(), site.traps(), site.rotation());
        final var box = Jigsaw.assembleCapped(level, Lookup.templatePool(level.registryAccess(), site.pool()), site.target(), site.depth(),
                middle.above(), site.capPrefix(), site.capCount(), null, level.getSeed()).pieces().get(0).getBoundingBox();
        final var bare = new java.util.HashMap<BlockPos, BlockState>();
        for (final boolean wood : new boolean[]{false, true}) {
            final var blocks = new java.util.ArrayList<IslandPlan.BlockPlacement>();
            final var trees = new java.util.ArrayList<IslandPlan.TreeSite>();
            final var grass = new java.util.HashSet<BlockPos>();
            for (final BlockPos p : BlockPos.betweenClosed(middle.offset(-reach, 0, -reach), middle.offset(reach, 0, reach))) {
                final BlockPos root = p.above();
                blocks.add(new IslandPlan.BlockPlacement(p.below(), Blocks.DIRT.defaultBlockState()));
                blocks.add(new IslandPlan.BlockPlacement(p.immutable(), Blocks.GRASS_BLOCK.defaultBlockState()));
                if (wood && Math.floorMod(p.getX() - middle.getX(), 3) == 0 && Math.floorMod(p.getZ() - middle.getZ(), 3) == 0) {
                    trees.add(new IslandPlan.TreeSite(oak, root));
                } else if (wood) {
                    blocks.add(new IslandPlan.BlockPlacement(root, Blocks.SHORT_GRASS.defaultBlockState()));
                    grass.add(root);
                }
            }
            final GenerationJob job = new GenerationJob(level, new IslandPlan(blocks, trees, java.util.List.of(), java.util.List.of(),
                    java.util.List.of(cottage), java.util.List.of(), RandomSource.create(5L), java.util.Optional.empty(),
                    java.util.List.of(), grass, 0.0f, java.util.List.of()));
            int guard = 0;
            while (!job.tick() && guard++ < 2000) {
                // drain the whole job synchronously
            }
            int logs = 0;
            for (final BlockPos p : BlockPos.betweenClosed(middle.offset(-reach, 1, -reach), middle.offset(reach, 12, reach))) {
                final BlockState state = level.getBlockState(p);
                if (!box.isInside(p)) {
                    logs += state.is(Blocks.OAK_LOG) ? 1 : 0;
                } else if (!wood) {
                    bare.put(p.immutable(), state);
                } else {
                    boolean roofed = false;
                    for (BlockPos above = p.above(); box.isInside(above); above = above.above()) {
                        roofed |= !bare.get(above).isAir();
                    }
                    final boolean outside = state.is(Blocks.SHORT_GRASS) && level.getBlockState(p.below()).is(Blocks.GRASS_BLOCK); // under the eaves
                    helper.assertTrue(!roofed || outside || state.getBlock() == bare.get(p).getBlock(), "there is " + state.getBlock()
                            + " in the cottage at " + p.subtract(middle).toShortString());
                }
            }
            helper.assertTrue(!wood || logs > 20, "the wood round the cottage is gone (" + logs + " logs)");
            helper.assertTrue(!near(level, middle, net.minecraft.world.entity.item.ItemEntity.class), "something popped off");
            for (final BlockPos p : BlockPos.betweenClosed(middle.offset(-reach - 3, -1, -reach - 3), middle.offset(reach + 3, 14, reach + 3))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        helper.succeed();
    }

    /** A building's levelled ground must not end in a ledge: next to it the island may lie one block lower, a block
     *  further out two, and so on. On a domed island it used to drop three to five blocks at once. The islands grow
     *  without caves and ponds here, since a ravine beside the building is no ledge. */
    @GameTest(template = BIG_REGION)
    public static void theGroundSlopesDownFromABuilding(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 40, 8));
        final var wrong = new java.util.ArrayList<String>();
        for (final String[] host : new String[][]{{"huge_rocky", "citadel/keep"}, {"rocky_large", "mine_head/adit"},
                {"rocky_large", "wizard_tower/tower"}, {"frozen_large", "igloo/igloo"}, {"stable", ""}, {"jungle_temple", ""}}) {
            final IslandTheme theme = withoutOpenings(theme(level, host[0]));
            for (long seed = 1; seed <= 3; seed++) {
                final IslandPlan plan = host[1].isEmpty()
                        ? IslandGenerator.planIsland(level, center, theme, level.getBiome(center), RandomSource.create(seed))
                        : IslandGenerator.planIsland(level, center, theme, level.getBiome(center), RandomSource.create(seed),
                                DebugForce.rare(rareIndex(theme, host[1])));
                if (plan.jigsaws().isEmpty()) {
                    continue; // this one came up without a building
                }
                final var tops = new java.util.HashMap<BlockPos, Integer>();
                for (final var placed : plan.blocks()) {
                    if (!plan.scatterPositions().contains(placed.pos()) && placed.state().isCollisionShapeFullBlock(level, placed.pos())) {
                        tops.merge(placed.pos().atY(0), placed.pos().getY(), Math::max);
                    }
                }
                final var site = plan.jigsaws().get(0);
                final int pad = site.pad();
                final int level0 = tops.get(site.origin().atY(0));
                final var ground = new java.util.HashSet<BlockPos>();
                plan.blocks().forEach(placed -> ground.add(placed.pos()));
                int hollow = 0;
                int ledges = 0;
                int edge = 0;
                for (final var column : tops.entrySet()) {
                    final double out = Math.sqrt(column.getKey().distSqr(site.origin().atY(0))) - pad;
                    if (out <= 0 && !ground.contains(column.getKey().atY(level0 - 3))
                            && java.util.stream.IntStream.range(level0 - 12, level0 - 3)
                                    .anyMatch(y -> ground.contains(column.getKey().atY(y)))) {
                        hollow++;
                    }
                    if (out > 0 && out <= 2) {
                        edge++;
                        ledges += column.getValue() < level0 - Math.ceil(out) ? 1 : 0;
                    }
                }
                if (hollow > 0) {
                    wrong.add(String.join(" ", host) + " seed " + seed + ": " + hollow + " cells of the levelled ground have a gap under them");
                }
                if (ledges > 0) {
                    wrong.add(String.join(" ", host) + " seed " + seed + ": " + ledges + " of " + edge + " cells beside the levelled ground lie too low");
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** {@code theme} without what may open its ground: caves, water and lava. Where a cave comes out depends on the place
     *  in the world as well as on the seed, and every test run is somewhere else. */
    private static IslandTheme withoutOpenings(IslandTheme theme) {
        final var json = IslandTheme.CODEC.encodeStart(JsonOps.INSTANCE, theme).getOrThrow().getAsJsonObject();
        java.util.List.of("caves", "pond", "lava").forEach(json::remove);
        return IslandTheme.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    /** The Witch Hut stands on stilts, so every theme that grows one must lift its witch (and cat) to the hut's floor:
     *  the {@code height} in the theme, the floor in the template and the free room above it have to agree. */
    @GameTest(template = BIG_REGION)
    public static void witchSpawnsOnTheHutFloor(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final StructureTemplate hut = level.getStructureManager().get(Ids.mod("witch_hut/hut")).orElseThrow();
        final BlockPos corner = helper.absolutePos(new BlockPos(2, 2, 2));
        hut.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        final var anchors = hut.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW);
        helper.assertTrue(anchors.size() == 1, "the hut should have one anchor (got " + anchors.size() + ")");
        final BlockPos ground = corner.offset(anchors.get(0).pos()); // sits level with the pad, under the middle of the hut

        int spawns = 0;
        for (final String name : java.util.List.of("witch_hut", "aquatic_large", "forest_large", "mushroom", "mushroom_large")) {
            final IslandTheme theme = theme(level, name);
            final var packs = new java.util.ArrayList<AnimalPack>();
            if (theme.jigsaw().isPresent() && theme.jigsaw().get().pool().path().equals("witch_hut/hut")) {
                packs.addAll(theme.animals());
            }
            theme.rareStructures().stream().filter(r -> r.jigsaw().pool().path().equals("witch_hut/hut")).forEach(r -> packs.addAll(r.mobs()));
            helper.assertTrue(!packs.isEmpty(), name + " no longer grows a witch hut");
            for (final AnimalPack pack : packs) {
                for (final AnimalPack.Entry entry : pack.entries()) {
                    final BlockPos floor = ground.above(entry.height());
                    int free = 0;
                    for (final BlockPos p : BlockPos.betweenClosed(floor.offset(-1, 0, -1), floor.offset(1, 0, 1))) {
                        helper.assertTrue(level.getBlockState(p).isSolidRender(level, p), name + ": " + entry.entity() + " would spawn off the hut floor");
                        if (level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
                                && level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty()) {
                            free++;
                        }
                    }
                    helper.assertTrue(free >= 3, name + ": only " + free + " free cells on the hut floor for " + entry.entity());
                    spawns++;
                }
            }
        }
        helper.assertTrue(spawns >= 5, "expected a witch in every theme (got " + spawns + ")");
        helper.succeed();
    }

    /** Puts a piece down in dirt that is one block wider than itself and reaches up to its layer {@code ground}. */
    private static StructureTemplate placeOnPad(GameTestHelper helper, String name, BlockPos corner, int ground) {
        final ServerLevel level = helper.getLevel();
        final StructureTemplate piece = level.getStructureManager().get(Ids.mod(name)).orElseThrow();
        final var size = piece.getSize();
        for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(size.getX(), ground, size.getZ()))) {
            level.setBlock(p, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        final var settings = new StructurePlaceSettings() // an open doorway, not a connector block
                .addProcessor(net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor.INSTANCE);
        piece.placeInWorld(level, corner, corner, settings, level.getRandom(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        return piece;
    }

    /** The ground cell of a single-piece building's anchor: the middle of its island. */
    private static BlockPos anchorOf(GameTestHelper helper, StructureTemplate piece, BlockPos corner) {
        final var anchors = piece.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW);
        helper.assertTrue(anchors.size() == 1, "expected one anchor (got " + anchors.size() + ")");
        return corner.offset(anchors.get(0).pos());
    }

    /** Every spot a walker of the given {@code height} can get to from {@code start}, going up at most {@code jump} at a
     *  time and down any distance, in the box of {@code size} at {@code corner} and one block around it. */
    private static java.util.Set<net.minecraft.world.phys.Vec3> walk(ServerLevel level, BlockPos corner, net.minecraft.core.Vec3i size,
                                                                     net.minecraft.world.phys.Vec3 start, double height, double jump) {
        final var seen = new java.util.HashSet<net.minecraft.world.phys.Vec3>();
        final var todo = new java.util.ArrayDeque<net.minecraft.world.phys.Vec3>();
        todo.add(start);
        while (!todo.isEmpty()) {
            final var at = todo.poll();
            if (!seen.add(at)) {
                continue;
            }
            for (final Direction way : Direction.Plane.HORIZONTAL) {
                final BlockPos column = new BlockPos((int) at.x, corner.getY(), (int) at.z).relative(way);
                final int x = column.getX() - corner.getX();
                final int z = column.getZ() - corner.getZ();
                if (x < -1 || x > size.getX() || z < -1 || z > size.getZ()) {
                    continue;
                }
                for (int y = 0; y <= size.getY(); y++) {
                    final BlockPos p = column.above(y);
                    final var shape = level.getBlockState(p).getCollisionShape(level, p);
                    if (shape.isEmpty()) {
                        continue;
                    }
                    final double top = p.getY() + shape.max(Direction.Axis.Y);
                    boolean clear = top - at.y <= jump;
                    for (int up = 1; up <= 3 && clear; up++) {
                        final BlockPos over = p.above(up);
                        final var ceiling = level.getBlockState(over).getCollisionShape(level, over);
                        clear = ceiling.isEmpty() || over.getY() + ceiling.min(Direction.Axis.Y) >= Math.max(top, at.y) + height
                                || over.getY() + ceiling.max(Direction.Axis.Y) <= top;
                    }
                    if (clear) {
                        todo.add(new net.minecraft.world.phys.Vec3(p.getX(), top, p.getZ()));
                    }
                }
            }
        }
        return seen;
    }

    /** A pack spawns within one block of its building's anchor (see MobPlanner), so nothing there may smother it. */
    @GameTest(template = BIG_REGION)
    public static void buildingsLeaveRoomForTheirMobs(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var tall = java.util.Map.of("animal/poultry_coop", 1, "bandit_camp/camp", 2, "prospectors_camp/camp", 2,
                "animal/aquarium", 2, "graveyard/plot", 2);
        int spot = 0;
        for (final var entry : tall.entrySet()) {
            final BlockPos corner = helper.absolutePos(new BlockPos(4 + spot % 3 * 15, 4, 4 + spot / 3 * 20));
            final BlockPos ground = anchorOf(helper, placeOnPad(helper, entry.getKey(), corner, 0), corner);
            spot++;
            int free = 0;
            for (final BlockPos feet : BlockPos.betweenClosed(ground.offset(-1, 1, -1), ground.offset(1, 1, 1))) {
                boolean open = true;
                for (int up = 0; up < entry.getValue(); up++) {
                    final BlockPos p = feet.above(up);
                    helper.assertTrue(!level.getBlockState(p).isSuffocating(level, p),
                            entry.getKey() + ": a mob would spawn inside " + level.getBlockState(p).getBlock());
                    final var shape = level.getBlockState(p).getCollisionShape(level, p);
                    open &= shape.isEmpty() || up == 0 && shape.max(Direction.Axis.Y) < 0.1; // a carpet is no obstacle
                }
                free += open ? 1 : 0;
            }
            helper.assertTrue(free >= 5, entry.getKey() + ": only " + free + " of 9 spawn cells are free");
        }
        helper.succeed();
    }

    /** Turtles and axolotls step up a whole block. Nothing they can stand on in the tank may be within a jump of its rim,
     *  or they get out and walk off the island. */
    @GameTest(template = BIG_REGION)
    public static void aquariumKeepsItsAnimals(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(4, 4, 4));
        final var size = placeOnPad(helper, "animal/aquarium", corner, 0).getSize();
        final int rim = size.getX() - 2; // the footing takes the outermost row on every side
        double inside = 0;
        double lowestRim = 99;
        for (int x = 1; x <= rim; x++) {
            for (int z = 1; z <= rim; z++) {
                double top = 0;
                for (int y = 0; y < size.getY(); y++) {
                    final BlockPos p = corner.offset(x, y, z);
                    final var shape = level.getBlockState(p).getCollisionShape(level, p);
                    top = shape.isEmpty() ? top : y + shape.max(Direction.Axis.Y);
                }
                if (x == 1 || x == rim || z == 1 || z == rim) {
                    lowestRim = Math.min(lowestRim, top);
                } else {
                    inside = Math.max(inside, top);
                }
            }
        }
        helper.assertTrue(lowestRim - inside > 1.25, "an animal can climb out of the tank: it can stand at " + inside
                + " and the rim is at " + lowestRim);
        helper.succeed();
    }

    /** Walks the coop as a chicken can: one block up, any way down, 0.7 blocks of headroom. It must get up the ramp into
     *  the hen house, and must not get over the fence, off whatever stands beside it: the void is a few steps away. */
    @GameTest(template = BIG_REGION)
    public static void chickensStayInTheCoop(GameTestHelper helper) {
        final BlockPos corner = helper.absolutePos(new BlockPos(4, 4, 4));
        final StructureTemplate coop = placeOnPad(helper, "animal/poultry_coop", corner, 0);
        final BlockPos ground = anchorOf(helper, coop, corner);
        final var start = new net.minecraft.world.phys.Vec3(ground.getX() - 1, ground.getY() + 1, ground.getZ());
        boolean housed = false;
        for (final var at : walk(helper.getLevel(), corner, coop.getSize(), start, 0.7, 1.125)) {
            final int x = (int) at.x - corner.getX();
            final int z = (int) at.z - corner.getZ();
            helper.assertTrue(x > 0 && x < 6 && z > 0 && z < 6 || at.y == corner.getY() + 3 && z == 6,
                    "a chicken can get out of the coop at " + x + ", " + (at.y - corner.getY()) + ", " + z);
            housed |= z == 5 && at.y >= corner.getY() + 3;
        }
        helper.assertTrue(housed, "no chicken can get up the ramp into the hen house");
        helper.succeed();
    }

    /** Walks both pens as their smallest animal can (see {@link #chickensStayInTheCoop}): a bale, a trough or a barrel beside
     *  the fence is a step over it. */
    @GameTest(template = BIG_REGION)
    public static void animalsStayInTheirPens(GameTestHelper helper) {
        final BlockPos corner = helper.absolutePos(new BlockPos(8, 4, 8));
        for (final var pen : java.util.Map.of("animal/pasture_pen", 3, "animal/wool_pen", 4).entrySet()) {
            final StructureTemplate piece = placeOnPad(helper, pen.getKey(), corner, 0);
            final BlockPos ground = anchorOf(helper, piece, corner);
            final var start = net.minecraft.world.phys.Vec3.atLowerCornerOf(ground.above());
            for (final var at : walk(helper.getLevel(), corner, piece.getSize(), start, 0.7, 1.125)) {
                final int away = Math.max(Math.abs((int) Math.floor(at.x) - ground.getX()), Math.abs((int) Math.floor(at.z) - ground.getZ()));
                helper.assertTrue(away < pen.getValue(), "an animal can get out of " + pen.getKey() + " at " + at.subtract(start));
            }
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(piece.getSize()))) {
                helper.getLevel().setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        helper.succeed();
    }

    /** You must be able to walk in: down the lair's stair to its door, through the End City's front door to the treasure
     *  and out along the arm, over the End ship's deck into the cabin with the elytra, through the gate of the fortress
     *  keep and of the blaze room, up the steps of the aquarium onto its rim, through the
     *  graveyard to the crypt, from the doorway of every dungeon and mineshaft room to its
     *  chest, into the cabin and the shed, down the mine, to the farmstead's stores, through the
     *  igloo's tunnel and over the rail of the impaled boat to its chest, along the shore to the fisher's stores,
     *  into the wizard's hut, through the mouth of the jungle temple to its chests, round the ruined portal, through
     *  both gates of the citadel, up the mansion's stairs to its chests and into its wings, to the chests of the trading post
     *  and of every bastion, over the bridge, up to the housing's upper floor, through the courtyard, and past the hearth of
     *  the village forge and through the great hall, into the village homes, across the square and up to the garden's bench,
     *  down into the fossil's pit and to the chest on its edge, into both mills, to the three chests of the ancient city, through
     *  the jaws of the frozen warren and across its cave, up to the End portal and the dragon's pedestal, into
     *  the lab and the factory to their chests and racks, down into the trail ruins' trench and out again, and down the steps
     *  of both ocean monuments and back up, and to the chests of the chapel, the workshop, the substation, the distillery, the
     *  depot and the farm. */
    @GameTest(template = BIG_REGION)
    public static void rebuiltBuildingsCanBeWalkedInto(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        // piece, height of the ground around it, where you start, where you must get (cells of the piece, y = feet)
        record Way(String piece, int ground, int x, int y, int z, int toX, int toY, int toZ) {}
        final var ways = new java.util.ArrayList<>(java.util.List.of(
                new Way("dungeon/lair_zombie", 5, 3, 6, 13, 3, 1, 7),
                new Way("dungeon/lair_skeleton", 5, 3, 6, 13, 3, 1, 7),
                new Way("dungeon/lair_spider", 5, 3, 6, 13, 3, 1, 7),
                new Way("end_city/start", 0, 5, 1, -1, 5, 2, 4),
                new Way("end_city/start", 0, 5, 1, -1, 10, 1, 5),
                new Way("end_city/ship", 0, 1, 3, 2, 7, 3, 2),
                new Way("nether_fortress/keep", 0, 10, 3, 5, 8, 3, 5),
                new Way("nether_fortress/keep", 0, -1, 1, 5, 4, 3, 7),
                new Way("nether_fortress/blaze_room", 0, 10, 1, 5, 7, 1, 5),
                new Way("animal/aquarium", 0, 2, 1, -1, 6, 5, 0),
                new Way("graveyard/plot", 0, 5, 1, 11, 6, 1, 4),
                new Way("dungeon_complex/start", 0, 4, 1, 0, 4, 1, 8),
                new Way("dungeon_complex/corridor", 0, 1, 1, 0, 1, 1, 4),
                new Way("dungeon_complex/corner", 0, 2, 1, 0, 4, 1, 2),
                new Way("dungeon_complex/cross", 0, 2, 1, 0, 4, 1, 2),
                new Way("dungeon_complex/cell_block", 0, 3, 1, 0, 1, 1, 2),
                new Way("dungeon_complex/stairs_down", 0, 1, 1, 4, 1, 5, 0),
                new Way("dungeon_complex/spawner_zombie", 0, 3, 1, 0, 2, 1, 3),
                new Way("dungeon_complex/spawner_skeleton", 0, 3, 1, 0, 2, 1, 3),
                new Way("dungeon_complex/spawner_spider", 0, 3, 1, 0, 2, 1, 3),
                new Way("dungeon_complex/lava_room", 0, 3, 1, 0, 3, 1, 4),
                new Way("dungeon_complex/treasure_vault", 0, 3, 1, 0, 3, 1, 4),
                new Way("mineshaft/start", 0, 2, 1, 0, 4, 1, 2),
                new Way("mineshaft/cross", 0, 2, 1, 0, 4, 1, 2),
                new Way("mineshaft/room", 0, 3, 1, 0, 5, 1, 3),
                new Way("mineshaft_mesa/room", 0, 3, 1, 0, 5, 1, 3),
                new Way("mineshaft/corridor_spawner", 3, 1, 1, 0, 1, 1, 4), // past the spawner, with the ground as its ceiling
                new Way("mineshaft_mesa/corridor_spawner", 3, 1, 1, 0, 1, 1, 4),
                new Way("collapsed_cabin/cabin", 0, 4, 1, -1, 5, 1, 2),
                new Way("tool_shed/shed", 0, 3, 1, -1, 3, 1, 2),
                new Way("mine_head/adit", 0, 5, 1, 1, 5, 1, 6),
                new Way("farmstead/plot", 0, 3, 1, -1, 2, 1, 5),
                new Way("igloo/igloo", 0, 4, 1, -1, 5, 1, 5),
                new Way("impaled_boat/wreck", 0, 3, 1, 2, 7, 2, 5),
                new Way("fishing_camp/camp", 0, 2, 1, -1, 7, 1, 4),
                new Way("wizard_hut/hut", 0, 3, 1, -1, 3, 1, 3),
                new Way("jungle_temple/temple", 0, 5, 1, -1, 4, 1, 6),
                new Way("ruined_portal/portal", 0, 3, 1, -1, 3, 1, 7),
                new Way("village_forgotten/house_cottage", 0, 3, 1, -1, 4, 1, 3),
                new Way("village_forgotten/house_porch", 0, 3, 1, -1, 4, 1, 3),
                new Way("village_forgotten/house_tower", 0, 3, 1, -1, 2, 1, 2),
                new Way("village_forgotten/house_long", 0, 3, 1, -1, 5, 1, 2),
                new Way("trade_post/square", 0, 3, 1, -1, 3, 1, 6),
                new Way("trade_post/square", 0, -1, 1, 3, 6, 1, 3),
                new Way("trade_post/garden", 0, 3, 1, -1, 3, 1, 4),
                new Way("fossil_dig/dig", 2, 0, 3, 10, 6, 1, 6),
                new Way("fossil_dig/dig", 2, 0, 3, 10, 8, 3, 1),
                new Way("windmill/mill", 0, 4, 1, -1, 3, 1, 4),
                new Way("watermill/mill", 0, -1, 1, 5, 2, 1, 4),
                new Way("ancient_city/plaza", 0, 7, 1, -1, 7, 2, 8),
                new Way("ancient_city/plaza", 0, 7, 1, -1, 2, 1, 11),
                new Way("ancient_city/plaza", 0, 7, 1, -1, 12, 1, 3),
                new Way("frozen_warren/warren", 10, 6, 11, 13, 6, 11, 8),
                new Way("frozen_warren/warren", 10, 6, 1, 7, 8, 1, 6),
                new Way("return_portal/shrine", 0, 5, 1, -1, 5, 2, 1),
                new Way("return_portal/shrine", 0, 10, 1, 4, 8, 2, 4),
                new Way("dragon_trophy/monument", 0, 5, 1, -1, 5, 4, 3),
                new Way("ae2_lab/lab", 0, 5, 1, -1, 7, 1, 4),
                new Way("ae2_lab/lab", 0, 5, 1, -1, 3, 1, 5),
                new Way("ie_factory/factory", 0, 4, 1, -1, 6, 1, 3),
                new Way("ie_factory/factory", 0, 4, 1, -1, 2, 1, 5),
                new Way("trail_ruins/ruins", 3, 4, 4, 7, 3, 2, 3),
                new Way("trail_ruins/ruins", 3, 3, 2, 3, 4, 4, 7),
                new Way("ocean_monument/monument", 5, 6, 6, -1, 6, 4, 5),
                new Way("ocean_monument/monument", 5, 6, 4, 5, 6, 6, -1),
                new Way("ocean_monument/grand", 6, 9, 7, -1, 9, 5, 5),
                new Way("ocean_monument/grand", 6, 9, 5, 5, 9, 7, -1),
                new Way("train_shed/shed", 0, -1, 1, 4, 8, 1, 6),
                new Way("train_shed/shed", 0, 5, 1, -1, 2, 1, 6),
                new Way("drill_rig/rig", 0, 3, 1, -1, 3, 1, 1),
                new Way("drill_rig/rig", 0, 3, 1, -1, 2, 1, 3),
                new Way("powerline/pylon", 0, 3, 1, -1, 3, 1, 1),
                new Way("catacombs/crypt", 16, 10, 17, -1, 7, 8, 8),
                new Way("catacombs/crypt", 16, 10, 17, -1, 8, 1, 10),
                new Way("catacombs/crypt", 16, 8, 1, 10, 10, 17, -1),
                new Way("evoker_cell/cell", 0, 4, 1, -1, 4, 1, 5),
                new Way("evoker_cell/cell", 0, 4, 1, -1, 3, 1, 3),
                new Way("outpost/tower", 0, 7, 1, 14, 6, 1, 8),
                new Way("outpost/tower", 0, 7, 1, 14, 1, 1, 5),
                new Way("outpost/tower", 0, 7, 1, 14, 13, 1, 7),
                new Way("cook_homestead/homestead", 0, 4, 1, 9, 4, 1, 4),
                new Way("ruined_chapel/chapel", 0, 5, 1, -1, 5, 1, 7),
                new Way("magitech_workshop/workshop", 0, 4, 1, 10, 5, 1, 4),
                new Way("magitech_workshop/workshop", 0, 4, 1, 10, 3, 1, 5),
                new Way("substation/substation", 0, 4, 1, -1, 3, 1, 3),
                new Way("substation/substation", 0, 4, 1, -1, 5, 1, 6),
                new Way("distillery/distillery", 0, 4, 1, -1, 5, 1, 4),
                new Way("distillery/distillery", 0, -1, 1, 3, 5, 1, 4),
                new Way("freight_depot/depot", 0, -1, 1, 3, 4, 2, 6),
                new Way("essence_farm/farm", 0, 11, 1, 4, 1, 1, 6),
                new Way("citadel/keep", 5, 10, 6, -1, 9, 6, 10),
                new Way("woodland_mansion/core_square", 0, 5, 1, 3, 2, 6, 3),
                new Way("woodland_mansion/core_square", 0, 5, 1, 3, 8, 6, 3),
                new Way("woodland_mansion/core_long", 0, 5, 1, 3, 2, 6, 3),
                new Way("woodland_mansion/core_wide", 0, 8, 1, 3, 14, 6, 3),
                new Way("woodland_mansion/wing_library", 0, 3, 1, 0, 2, 1, 4),
                new Way("woodland_mansion/wing_prison", 0, 3, 1, 0, 3, 1, 4),
                new Way("woodland_mansion/wing_storeroom", 0, 3, 1, 0, 3, 1, 4),
                new Way("piglin_trading_post/trading_post", 0, 6, 1, -1, 2, 1, 9),
                new Way("piglin_trading_post/trading_post", 0, 6, 1, -1, 10, 1, 9),
                new Way("bastion/treasure", 0, 4, 1, -1, 6, 1, 5),
                new Way("bastion/treasure", 0, -1, 1, 5, 6, 1, 6),
                new Way("bastion/bridge", 0, -1, 1, 3, 9, 5, 3),
                new Way("bastion/housing", 0, 10, 1, 5, 2, 1, 3),
                new Way("bastion/housing", 0, 10, 1, 5, 7, 5, 4),
                new Way("bastion/remnant", 0, 5, 1, -1, 7, 1, 6),
                new Way("bastion/courtyard", 0, -1, 1, 3, 6, 1, 3),
                new Way("trade_post/forge", 0, 3, 1, -1, 4, 1, 2),
                new Way("trade_post/forge", 0, 3, 1, -1, 1, 1, 5),
                new Way("trade_post/great_hall", 0, 3, 1, -1, 2, 1, 6)));
        final BlockPos corner = helper.absolutePos(new BlockPos(8, 3, 8));
        if (ModList.get().isLoaded("create")) { // the floor of the engine's cab is Create's
            ways.add(new Way("train_shed/shed", 0, 5, 1, -1, 7, 3, 4));
        }
        for (final Way way : ways) {
            if (lacksItsMod(way.piece())) {
                continue;
            }
            final var size = placeOnPad(helper, way.piece(), corner, way.ground()).getSize();
            if (way.piece().startsWith("jungle_temple/")) { // its tripwire is a row of wool until the game has built it
                dev.gemberkoekje.skyseed.worldgen.structure.Traps.applyAfterJigsaw(level, corner.offset(size.getX() / 2, 0, size.getZ() / 2));
            }
            for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(size))) {
                if (level.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.DoorBlock) { // you can open it
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
            final var there = net.minecraft.world.phys.Vec3.atLowerCornerOf(corner.offset(way.toX(), way.toY(), way.toZ()));
            final var from = net.minecraft.world.phys.Vec3.atLowerCornerOf(corner.offset(way.x(), way.y(), way.z()));
            helper.assertTrue(walk(level, corner, size, from, 1.8, 1.25).stream().anyMatch(at -> at.x == there.x && at.z == there.z
                    && Math.abs(at.y - there.y) < 0.3), "no way in: " + way); // a carpet or a little snow lifts your feet
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(size.getX(), size.getY(), size.getZ()))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        helper.succeed();
    }

    /** Put the mobs of every rebuilt building where the game would (all nine rolls of MobPlanner, then
     *  {@link GenerationJob#freeStandSpot}), and see that none starts with its head in a block. */
    @GameTest(template = BIG_REGION)
    public static void mobsNeverStartInsideABlock(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var mobs = new java.util.TreeMap<String, java.util.Set<AnimalPack.Entry>>();
        for (final IslandTheme theme : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME)) {
            theme.jigsaw().filter(j -> j.sink() == 0).ifPresent(j -> theme.animals().forEach(pack ->
                    mobs.computeIfAbsent(j.pool().path(), k -> new java.util.HashSet<>()).addAll(pack.entries())));
            theme.rareStructures().stream().filter(r -> r.jigsaw().sink() == 0).forEach(r -> r.mobs().forEach(pack ->
                    mobs.computeIfAbsent(r.jigsaw().pool().path(), k -> new java.util.HashSet<>()).addAll(pack.entries())));
        }
        mobs.keySet().retainAll(REBUILT_BUILDINGS);
        mobs.remove("animal/aquarium"); // its animals go through submergedSpot
        helper.assertTrue(mobs.size() >= 8, "expected more buildings with mobs (got " + mobs.keySet() + ")");
        final BlockPos corner = helper.absolutePos(new BlockPos(8, 4, 8));
        final var wrong = new java.util.TreeSet<String>();
        for (final var building : mobs.entrySet()) {
            final BlockPos anchor = level.getStructureManager().get(Ids.mod(building.getKey())).orElseThrow()
                    .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW).stream()
                    .filter(j -> j.nbt().toString().contains("minecraft:bottom")).findFirst()
                    .orElseThrow(() -> new IllegalStateException(building.getKey() + " has no anchor")).pos();
            final StructureTemplate piece = placeOnPad(helper, building.getKey(), corner, anchor.getY());
            final BlockPos ground = corner.offset(anchor);
            for (final AnimalPack.Entry entry : building.getValue()) {
                if (!Lookup.hasEntityType(entry.entity())) {
                    continue; // from a mod that is not here
                }
                final var mob = dev.gemberkoekje.skyseed.compat.Entities.create(Lookup.entityType(entry.entity()), level);
                for (final BlockPos roll : BlockPos.betweenClosed(ground.offset(-1, entry.height(), -1), ground.offset(1, entry.height(), 1))) {
                    final BlockPos feet = GenerationJob.freeStandSpot(level, Lookup.entityType(entry.entity()), roll.immutable());
                    dev.gemberkoekje.skyseed.compat.Entities.place(mob, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0, 0);
                    if (mob.isInWall()) {
                        wrong.add(building.getKey() + ": " + entry.entity() + " at " + feet.subtract(corner).toShortString());
                    }
                }
            }
            for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(piece.getSize()))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        helper.assertTrue(wrong.isEmpty(), "starts inside a block: " + String.join("; ", wrong));
        helper.succeed();
    }

    /** Down the dungeon's stairs and back up without a jump: walk a player's box up them, stepping half a block at a time, and
     *  see that it never bumps its head. */
    @GameTest(template = BIG_REGION)
    public static void dungeonStairsNeedNoJump(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(4, 4, 4));
        placeOnPad(helper, "dungeon_complex/stairs_down", corner, 0);
        double feet = 1; // on the floor just inside the lower door, at z = 4
        for (int step = 0; step < 40; step++) {
            final double z = 4.5 - step * 0.1;
            final var body = new net.minecraft.world.phys.AABB(1.2, feet, z - 0.3, 1.8, feet + 1.8, z + 0.3).move(corner).deflate(0.001);
            final var next = body.move(0, 0, -0.1);
            if (level.noCollision(next)) {
                continue;
            }
            helper.assertTrue(level.noCollision(body.move(0, 0.5, 0)) && level.noCollision(next.move(0, 0.5, 0)),
                    "you get stuck on the stairs at height " + feet + ", " + z + " from the top");
            feet += 0.5;
        }
        helper.assertTrue(feet == 5, "the stairs should end at the upper door, four blocks up (got to " + feet + ")");
        helper.succeed();
    }

    /** The water of both ocean monuments must stay where it was drawn, also after it has had time to flow: in the basin, and in
     *  the four falls that drop into it from a spring under the roof. At the fallen corner only a stub of the arch holds one. */
    @GameTest(template = BIG_REGION, timeoutTicks = 200)
    public static void monumentWaterStaysInTheBasin(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var cells = new java.util.ArrayList<BlockPos>();
        int x = 2;
        for (final String name : java.util.List.of("ocean_monument/monument", "ocean_monument/grand")) {
            final BlockPos corner = helper.absolutePos(new BlockPos(x, 3, 4));
            final var size = placeOnPad(helper, name, corner, 0).getSize();
            BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(size)).forEach(p -> cells.add(p.immutable()));
            x += size.getX() + 4;
        }
        final var drawn = new java.util.HashMap<BlockPos, net.minecraft.world.level.material.FluidState>();
        for (final BlockPos p : cells) {
            final var water = level.getFluidState(p);
            drawn.put(p, water);
            if (!water.isEmpty()) { // the first tick a neighbour gives it, as when a player breaks something there
                level.scheduleTick(p, water.getType(), 1);
            }
        }
        final long falling = drawn.values().stream().filter(w -> !w.isEmpty() && !w.isSource()).count();
        helper.assertTrue(falling == 24, "expected eight falls of three blocks (got " + falling + " blocks)");
        helper.startSequence().thenIdle(100).thenExecute(() -> {
            final var wrong = cells.stream().filter(p -> level.getFluidState(p) != drawn.get(p)).limit(5)
                    .map(p -> helper.relativePos(p).toShortString() + " is " + level.getFluidState(p)).toList();
            helper.assertTrue(wrong.isEmpty(), "the water does not stay where it was drawn: " + wrong);
        }).thenSucceed();
    }

    /** The guardians of both ocean monuments start within one block of the anchor, in the first water under the island's
     *  surface (see {@link GenerationJob#submergedSpot}): there must be room for them there, also for the elder one. */
    @GameTest(template = BIG_REGION)
    public static void guardiansStartInOpenWater(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final var wrong = new java.util.ArrayList<String>();
        for (final var monument : java.util.Map.of("ocean_monument/monument", 5, "ocean_monument/grand", 6).entrySet()) {
            final BlockPos corner = helper.absolutePos(new BlockPos(monument.getValue() == 5 ? 2 : 20, 3, 4));
            final BlockPos floor = anchorOf(helper, placeOnPad(helper, monument.getKey(), corner, 0), corner);
            final BlockPos rolled = floor.above(monument.getValue() + 1);
            for (final var type : java.util.List.of(EntityType.ELDER_GUARDIAN, EntityType.GUARDIAN)) {
                final var mob = dev.gemberkoekje.skyseed.compat.Entities.create(type, level);
                for (final BlockPos roll : BlockPos.betweenClosed(rolled.offset(-1, 0, -1), rolled.offset(1, 0, 1))) {
                    final BlockPos feet = GenerationJob.submergedSpot(level, roll);
                    helper.assertTrue(feet != null, monument.getKey() + ": no water under " + roll.subtract(floor).toShortString());
                    dev.gemberkoekje.skyseed.compat.Entities.place(mob, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0, 0);
                    if (!level.noCollision(mob)) {
                        wrong.add(monument.getKey() + ": " + type + " at " + feet.subtract(floor).toShortString());
                    }
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "no room to swim: " + String.join("; ", wrong));
        helper.succeed();
    }

    /** The trail ruins must keep all their finds, one of them rare, also now that half of the house lies open. */
    @GameTest(template = REGION)
    public static void trailRuinsKeepTheirFinds(GameTestHelper helper) {
        final var finds = helper.getLevel().getStructureManager().get(Ids.mod("trail_ruins/ruins")).orElseThrow()
                .filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.SUSPICIOUS_GRAVEL);
        final long rare = finds.stream().filter(f -> f.nbt().toString().contains("archaeology/trail_ruins_rare")).count();
        final long common = finds.stream().filter(f -> f.nbt().toString().contains("archaeology/trail_ruins_common")).count();
        helper.assertTrue(rare == 1 && common == 6, "expected six common finds and a rare one (got " + common + " and " + rare + ")");
        helper.succeed();
    }

    /** With Create, the crank outside the workshop must turn its press, and the press must flatten the iron on its bed. */
    @GameTest(template = REGION, timeoutTicks = 600)
    public static void workshopPressWorksWhenCranked(GameTestHelper helper) {
        if (!ModList.get().isLoaded("create")) {
            helper.succeed();
            return;
        }
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(3, 3, 3));
        placeOnPad(helper, "magitech_workshop/workshop", corner, 0);
        final BlockPos press = corner.offset(5, 3, 3);
        final BlockPos crank = corner.offset(8, 3, 3);
        helper.assertTrue(blockId(level, press).equals("create:mechanical_press") && blockId(level, crank).equals("create:hand_crank"),
                "the machine is " + blockId(level, press) + " and " + blockId(level, crank));
        final var iron = new net.minecraft.world.entity.item.ItemEntity(level, press.getX() + 0.5, press.getY() - 0.9, press.getZ() + 0.5,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT), 0, 0, 0);
        level.addFreshEntity(iron);
        final var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        final var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(crank), Direction.EAST, crank, false);
        final var fastest = new float[1];
        helper.onEachTick(() -> {
            if (helper.getTick() > 5 && helper.getTick() % 5 == 0) {
                level.getBlockState(crank).useItemOn(player.getMainHandItem(), level, player,
                        net.minecraft.world.InteractionHand.MAIN_HAND, hit); // as a player who keeps turning it
            }
            fastest[0] = Math.max(fastest[0], Math.abs(speed(level, press)));
        });
        helper.succeedWhen(() -> {
            final var found = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(press.below()).inflate(1))
                    .stream().map(e -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).toString()).toList();
            helper.assertTrue(found.contains("create:iron_sheet"),
                    "the press must make an iron sheet (its best speed so far is " + fastest[0] + ", on its bed lies " + found + ")");
        });
    }

    /** With Create, the rig's crank must turn its drill, and the drill must cut out the coal it stands on. */
    @GameTest(template = REGION, timeoutTicks = 600)
    public static void drillRigDrillsWhenCranked(GameTestHelper helper) {
        if (!ModList.get().isLoaded("create")) {
            helper.succeed();
            return;
        }
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(3, 3, 3));
        placeOnPad(helper, "drill_rig/rig", corner, 0);
        final BlockPos coal = corner.offset(3, 0, 3);
        final BlockPos crank = corner.offset(3, 2, 2);
        helper.assertTrue(level.getBlockState(coal).is(Blocks.COAL_ORE), "the drill must stand on coal ore");
        helper.assertTrue(blockId(level, coal.above()).equals("create:mechanical_drill") && blockId(level, crank).equals("create:hand_crank"),
                "the machine is " + blockId(level, coal.above()) + " and " + blockId(level, crank));
        final var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        final var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(crank), Direction.NORTH, crank, false);
        final var fastest = new float[1];
        helper.onEachTick(() -> {
            if (helper.getTick() > 5 && helper.getTick() % 5 == 0 && level.getBlockState(coal).is(Blocks.COAL_ORE)) {
                level.getBlockState(crank).useItemOn(player.getMainHandItem(), level, player,
                        net.minecraft.world.InteractionHand.MAIN_HAND, hit); // as a player who keeps turning it
            }
            fastest[0] = Math.max(fastest[0], Math.abs(speed(level, coal.above())));
        });
        helper.succeedWhen(() -> helper.assertTrue(!level.getBlockState(coal).is(Blocks.COAL_ORE),
                "the drill must cut out the coal (its best speed so far is " + fastest[0] + ")"));
    }

    /** The pillagers' spawner stands behind lit rooms, so its light needs watching: a pillager appears at block light 8 or less.
     *  Its room must have space for them too. */
    @GameTest(template = BIG_REGION, timeoutTicks = 12000)
    public static void outpostSpawnerHasADarkRoom(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(6, 3, 6));
        placeOnPad(helper, "outpost/tower", corner, 0);
        final BlockPos spawner = corner.offset(7, 5, 6);
        helper.assertTrue(level.getBlockState(spawner).is(Blocks.SPAWNER), "the spawner must stand in the middle of the watch room");
        helper.startSequence().thenWaitUntil(() -> { // the light has its own thread, and 1200 ticks can pass before it gets a turn
            final int lookout = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, corner.offset(7, 9, 6));
            helper.assertTrue(lookout >= 9, "the lookout must be lit (light " + lookout + ")");
        }).thenIdle(40).thenExecute(() -> {
            int spots = 0;
            for (final BlockPos spot : BlockPos.betweenClosed(spawner.offset(-4, -1, -4), spawner.offset(4, 1, 4))) { // where a spawner puts its mobs
                if (level.getBlockState(spot).isAir() && level.getBlockState(spot.above()).isAir()
                        && level.getBlockState(spot.below()).isFaceSturdy(level, spot.below(), Direction.UP)) {
                    spots++;
                    final int light = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, spot);
                    helper.assertTrue(light <= 8, "light " + light + " at " + spot.subtract(corner).toShortString() + " keeps pillagers away");
                }
            }
            helper.assertTrue(spots >= 14, "the spawner needs room for its pillagers (got " + spots + ")");
        }).thenSucceed();
    }

    /** The illagers' banners on the outpost and the evoker's porch must come out as vanilla's own: eight patterns and the name. */
    @GameTest(template = BIG_REGION)
    public static void illagerBannersShowTheirPatterns(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(4, 3, 4));
        for (final var piece : java.util.Map.of("outpost/tower", 5, "evoker_cell/cell", 2).entrySet()) {
            final var size = placeOnPad(helper, piece.getKey(), corner, 0).getSize();
            int banners = 0;
            for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(size))) {
                if (level.getBlockEntity(p) instanceof net.minecraft.world.level.block.entity.BannerBlockEntity banner) {
                    banners++;
                    final var layers = banner.getPatterns().layers();
                    helper.assertTrue(layers.size() == 8 && layers.get(0).color() == net.minecraft.world.item.DyeColor.CYAN,
                            "a banner of " + piece.getKey() + " has " + layers.size() + " patterns");
                    helper.assertTrue(banner.components().has(net.minecraft.core.component.DataComponents.ITEM_NAME), "an illager banner lost its name");
                }
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            helper.assertTrue(banners == piece.getValue(), "expected " + piece.getValue() + " banners on " + piece.getKey() + " (got " + banners + ")");
        }
        helper.succeed();
    }

    /** With Farmer's Delight, the homestead's brook must run as it was drawn: from the rice, which holds a spring, round the
     *  corner and under the doorstep, one level lower with every block. */
    @GameTest(template = REGION, timeoutTicks = 200)
    public static void homesteadBrookRunsFromTheRice(GameTestHelper helper) {
        if (!ModList.get().isLoaded("farmersdelight")) {
            helper.succeed();
            return;
        }
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(4, 4, 4));
        for (final BlockPos p : BlockPos.betweenClosed(corner.offset(-1, -1, -1), corner.offset(9, -1, 9))) { // rice roots in dirt
            level.setBlock(p, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        final var size = placeOnPad(helper, "cook_homestead/homestead", corner, 0).getSize();
        final BlockPos rice = corner.offset(1, 0, 4);
        final var cells = new java.util.ArrayList<BlockPos>();
        final var drawn = new java.util.HashMap<BlockPos, net.minecraft.world.level.material.FluidState>();
        BlockPos.betweenClosed(corner.offset(-1, 0, -1), corner.offset(size)).forEach(p -> cells.add(p.immutable()));
        for (final BlockPos p : cells) {
            final var water = level.getFluidState(p);
            drawn.put(p, water);
            if (!water.isEmpty()) {
                level.scheduleTick(p, water.getType(), 1);
            }
        }
        helper.assertTrue(blockId(level, rice).equals("farmersdelight:rice") && drawn.get(rice).isSource(), "the brook must spring from the rice");
        helper.assertTrue(drawn.values().stream().filter(w -> !w.isEmpty()).count() == 8, "expected the spring and seven blocks of brook");
        helper.startSequence().thenIdle(100).thenExecute(() -> {
            final var wrong = cells.stream().filter(p -> level.getFluidState(p) != drawn.get(p)).limit(5)
                    .map(p -> p.subtract(corner).toShortString() + " is " + level.getFluidState(p)).toList();
            helper.assertTrue(wrong.isEmpty(), "the brook does not run as it was drawn: " + wrong);
            helper.assertTrue(blockId(level, rice).equals("farmersdelight:rice") && blockId(level, rice.above()).equals("farmersdelight:rice_panicles"),
                    "the rice did not stay");
        }).thenSucceed();
    }

    /** The crypt's candles and soul fires must leave the two zombie spawners in the dark: a monster needs block light 0 where
     *  it appears. The king's hall below, which has no spawner, must be lit, or this would pass on a crypt without lights. */
    @GameTest(template = BIG_REGION, timeoutTicks = 12000)
    public static void cryptSpawnersStayInTheDark(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(12, 1, 12));
        final var size = placeOnPad(helper, "catacombs/crypt", corner, 16).getSize();
        helper.startSequence().thenWaitUntil(() -> { // the light has its own thread, and 1200 ticks can pass before it gets a turn
            final int hall = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, corner.offset(10, 2, 10));
            helper.assertTrue(hall >= 4, "the king's hall must be lit (light " + hall + " on his tomb)");
        }).thenIdle(40).thenExecute(() -> {
            int spawners = 0;
            for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(size))) {
                if (!level.getBlockState(p).is(Blocks.SPAWNER)) {
                    continue;
                }
                spawners++;
                int spots = 0;
                for (final BlockPos spot : BlockPos.betweenClosed(p.offset(-4, -1, -4), p.offset(4, 1, 4))) { // where a spawner puts its mobs
                    if (level.getBlockState(spot).isAir() && level.getBlockState(spot.below()).isFaceSturdy(level, spot.below(), Direction.UP)) {
                        spots++;
                        final int light = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, spot);
                        helper.assertTrue(light == 0, "light " + light + " at " + spot.subtract(corner).toShortString() + " keeps a spawner from working");
                    }
                }
                helper.assertTrue(spots >= 20, "a spawner needs room for its zombies (got " + spots + ")");
            }
            helper.assertTrue(spawners == 2, "expected two spawners (got " + spawners + ")");
        }).thenSucceed();
    }

    /** A skull in a niche, on a coffin or on a plinth must look at something other than a wall. Unlike a sign, a skull at
     *  rotation 0 looks north, which is easy to get the wrong way round and hard to see in a picture. */
    @GameTest(template = BIG_REGION)
    public static void cryptSkullsLookIntoTheRoom(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(12, 1, 12));
        final var size = placeOnPad(helper, "catacombs/crypt", corner, 16).getSize();
        final var wrong = new java.util.ArrayList<String>();
        int skulls = 0;
        for (final BlockPos p : BlockPos.betweenClosed(corner, corner.offset(size))) {
            final BlockState skull = level.getBlockState(p);
            if (skull.getBlock() instanceof net.minecraft.world.level.block.SkullBlock) {
                skulls++;
                final Direction looks = Direction.from2DDataValue(skull.getValue(net.minecraft.world.level.block.SkullBlock.ROTATION) / 4 + 2);
                if (level.getBlockState(p.relative(looks)).isFaceSturdy(level, p.relative(looks), looks.getOpposite())) {
                    wrong.add(p.subtract(corner).toShortString() + " looks " + looks);
                }
            }
        }
        helper.assertTrue(skulls >= 20, "expected skulls all over the crypt (got " + skulls + ")");
        helper.assertTrue(wrong.isEmpty(), "skulls that look at a wall: " + String.join("; ", wrong));
        helper.succeed();
    }

    /** The conveyor belt in the factory needs no power, so it must still run: what lies on it ends up in the crates. Only with
     *  Immersive Engineering ({@code -PwithImmersiveEngineering}). */
    @GameTest(template = REGION, timeoutTicks = 300)
    public static void factoryBeltRuns(GameTestHelper helper) {
        if (!ModList.get().isLoaded("immersiveengineering")) {
            helper.succeed();
            return;
        }
        final ServerLevel level = helper.getLevel();
        final BlockPos corner = helper.absolutePos(new BlockPos(3, 3, 3));
        placeOnPad(helper, "ie_factory/factory", corner, 0);
        final BlockPos belt = corner.offset(4, 1, 6); // its east end
        helper.assertTrue(blockId(level, belt).equals("immersiveengineering:conveyor_basic"), "the belt is " + blockId(level, belt));
        final var coal = new net.minecraft.world.entity.item.ItemEntity(level, belt.getX() + 0.5, belt.getY() + 0.3, belt.getZ() + 0.5,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL), 0, 0, 0);
        level.addFreshEntity(coal);
        helper.succeedWhen(() -> helper.assertTrue(!coal.isAlive(),
                "the belt must carry the coal into the crate (it is at " + coal.position().subtract(net.minecraft.world.phys.Vec3.atLowerCornerOf(belt)) + ")"));
    }

    /** The ship carries the guaranteed elytra, so no layout may leave it out. It docks through two pieces, and the jigsaw
     *  silently drops a piece that would touch another one. */
    @GameTest(template = BIG_REGION)
    public static void endCityAlwaysHasItsShip(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 2, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("end_city/start"));
        for (long seed = 1; seed <= 12; seed++) {
            for (final BlockPos p : BlockPos.betweenClosed(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(47, 23, 47)))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 6, origin, false, "", 0, null, seed);
            int heads = 0;
            for (final BlockPos p : BlockPos.betweenClosed(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(47, 23, 47)))) {
                heads += level.getBlockState(p).is(Blocks.DRAGON_HEAD) ? 1 : 0;
            }
            helper.assertTrue(heads == 1, "seed " + seed + ": expected one End ship (got " + heads + ")");
        }
        helper.succeed();
    }

    /** Every Skyseed recipe must survive the trip to a client. NeoForge syncs recipes at login as soon as any mod asks for
     *  them, and one that cannot encode drops the connection — how the Almanac recipe locked players out on 26.1.2 (#69). */
    @GameTest(template = REGION)
    public static void skyseedRecipesSyncToClients(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        int synced = 0;
        for (final var recipe : level.getRecipeManager().getRecipes()) {
            if (!recipe.id().getNamespace().equals(Skyseed.MODID)) {
                continue;
            }
            final var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),
                    level.registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
            try {
                net.minecraft.world.item.crafting.Recipe.STREAM_CODEC.encode(buf, recipe.value());
                net.minecraft.world.item.crafting.Recipe.STREAM_CODEC.decode(buf);
            } catch (RuntimeException e) {
                helper.fail("recipe " + recipe.id() + " cannot be synced to a client: " + e.getMessage());
            } finally {
                buf.release();
            }
            synced++;
        }
        helper.assertTrue(synced > 80, "expected the seed + Almanac recipes to be synced (got " + synced + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void grandOceanMonumentPlaces(GameTestHelper helper) {
        // SKYHUGEPLAN: the bigger (19x19) Ocean Monument — the rare 5% bonus on the Huge Aquatic seed. Verify it
        // assembles: a big prismarine temple, the eight blocks of gold, two buried-treasure chests, a sponge. (Loads .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("ocean_monument/grand"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        int prismarine = 0, gold = 0, chests = 0;
        boolean sponge = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 0; y < 32; y++) {
                    final var st = helper.getBlockState(new BlockPos(x, y, z));
                    if (st.is(Blocks.PRISMARINE) || st.is(Blocks.PRISMARINE_BRICKS) || st.is(Blocks.DARK_PRISMARINE)) {
                        prismarine++;
                    } else if (st.is(Blocks.GOLD_BLOCK)) {
                        gold++;
                    } else if (st.is(Blocks.CHEST)) {
                        chests++;
                    } else if (st.is(Blocks.WET_SPONGE)) {
                        sponge = true;
                    }
                }
            }
        }
        helper.assertTrue(prismarine > 1000, "the grand monument should be a big prismarine temple (got " + prismarine + ")");
        helper.assertTrue(gold == 8, "the grand monument should have eight blocks of gold (got " + gold + ")");
        helper.assertTrue(chests == 2, "the grand monument should have two buried-treasure chests (got " + chests + ")");
        helper.assertTrue(sponge, "the grand monument should have its sponges");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void oceanMonumentWaterSitsFlush(GameTestHelper helper) {
        // The monument is sunk (sink = its 5-deep water height) so the pool surface lands flush with the island top, not
        // as a raised basin. The jigsaw assembles during placement (not in the plan), so check its recorded site: the
        // anchor lands at origin.y - 1 (the basin floor), the pool is 5 deep, so its surface (floor + 5) must be flush
        // with the island's surface Y — never above it (the old "weird pool"). Also catches an off-by-one in the sink.
        final ServerLevel level = helper.getLevel();
        final IslandTheme t = theme(level, "aquatic_large");
        final int idx = rareIndex(t, "ocean_monument/start");
        helper.assertTrue(idx >= 0, "aquatic_large should host the ocean monument rare structure");
        final BlockPos c = new BlockPos(40, 80, 40);
        final IslandPlan p = IslandGenerator.planIsland(level, c, t, level.getBiome(c),
                RandomSource.create(3L), DebugForce.rare(idx));
        final IslandPlan.JigsawSite site = p.jigsaws().stream()
                .filter(j -> j.pool().path().equals("ocean_monument/start")).findFirst().orElse(null);
        helper.assertTrue(site != null, "the forced monument should record a jigsaw site");
        int maxLandY = Integer.MIN_VALUE; // the island's own surface (the monument isn't in the plan, only its site)
        for (final IslandPlan.BlockPlacement bp : p.blocks()) {
            if (!bp.state().isAir() && !bp.state().is(Blocks.WATER)) {
                maxLandY = Math.max(maxLandY, bp.pos().getY());
            }
        }
        final int poolTop = (site.origin().getY() - 1) + 5;
        helper.assertTrue(poolTop <= maxLandY, "the monument pool must sit flush, not above the island surface "
                + "(pool top " + poolTop + " vs land top " + maxLandY + ")");
        helper.assertTrue(poolTop >= maxLandY - 1, "the monument pool should reach the island surface "
                + "(pool top " + poolTop + " vs land top " + maxLandY + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void sunkTankAnimalsSpawnSubmerged(GameTestHelper helper) {
        // Regression: the flush (sunk) Ocean Monument's water sits a block BELOW the rolled spawn spot (which assumes a
        // raised surface pond), so every guardian used to be skipped — beached as dry air above the basin. submergedSpot
        // must walk down to the real water column and return a spot inside it.
        final ServerLevel level = helper.getLevel();
        final BlockPos surf = helper.absolutePos(new BlockPos(4, 9, 4));     // the flush water surface
        for (int dy = 0; dy <= 4; dy++) {
            level.setBlock(surf.below(dy), Blocks.WATER.defaultBlockState(), 3);   // a 5-deep basin
        }
        level.setBlock(surf.below(5), Blocks.PRISMARINE.defaultBlockState(), 3);   // basin floor
        final BlockPos rolled = surf.above();                               // the buggy rolled spot: air above the surface
        helper.assertTrue(level.getFluidState(rolled).isEmpty(), "setup: the rolled spot must be dry air");
        final BlockPos wet = GenerationJob.submergedSpot(level, rolled);
        helper.assertTrue(wet != null, "submergedSpot must find the sunk basin water below the dry rolled spot");
        helper.assertTrue(!level.getFluidState(wet).isEmpty(), "the chosen spawn spot must be water");
        helper.assertTrue(wet.getY() < surf.getY(), "the spawn spot must be submerged below the water surface");
        // Over dry land (no tank water within reach) it must return null, so we skip rather than beach the mob on sand.
        final BlockPos dry = helper.absolutePos(new BlockPos(10, 9, 10));
        helper.assertTrue(GenerationJob.submergedSpot(level, dry) == null, "dry land must yield no spawn spot");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void ancientCityPlaces(GameTestHelper helper) {
        // SKYHUGEPLAN §3: the Ancient City — the rare 6% bonus on the Huge Ancient seed. Verify it assembles: a
        // deepslate plaza, three ancient_city loot chests, a can-summon sculk shrieker (the Warden danger), the blue
        // soul fire, and a sculk catalyst. (Loads the .nbt.)
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("ancient_city/plaza"));
        Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 1, origin, false, "", 0, null, 1L);
        int deepslate = 0, chests = 0;
        boolean canSummon = false, soulFire = false, catalyst = false, soil = false;
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                for (int y = 0; y < 24; y++) {
                    final var st = helper.getBlockState(new BlockPos(x, y, z));
                    if (st.is(Blocks.DEEPSLATE_TILES) || st.is(Blocks.DEEPSLATE_BRICKS)
                            || st.is(Blocks.CRACKED_DEEPSLATE_TILES) || st.is(Blocks.CRACKED_DEEPSLATE_BRICKS)) {
                        deepslate++;
                    } else if (st.is(Blocks.CHEST)) {
                        chests++;
                    } else if (st.is(Blocks.SCULK_SHRIEKER)
                            && st.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CAN_SUMMON)) {
                        canSummon = true;
                    } else if (st.is(Blocks.SOUL_FIRE)) {
                        soulFire = true;
                        soil = helper.getBlockState(new BlockPos(x, y - 1, z)).is(Blocks.SOUL_SOIL);
                    } else if (st.is(Blocks.SCULK_CATALYST)) {
                        catalyst = true;
                    }
                }
            }
        }
        helper.assertTrue(deepslate > 150, "the ancient city should be a big deepslate plaza (got " + deepslate + ")");
        helper.assertTrue(chests == 3, "the ancient city should have three loot chests (got " + chests + ")");
        helper.assertTrue(canSummon, "the ancient city should have a can-summon sculk shrieker (the Warden danger)");
        helper.assertTrue(soulFire, "the ancient city should keep its blue soul fire");
        helper.assertTrue(catalyst, "the ancient city should have a sculk catalyst");
        helper.assertTrue(soil, "the soul fire should burn on soul soil, or it goes out at the first update");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void autoDebugSeedsCoverOverridesAndRares(GameTestHelper helper) {
        // The debug seeds are derived at construction by ThemeScanner from the theme JSON — one per biome override and
        // per rare structure. Confirm the scan actually produced both kinds (not a silent empty result).
        int biomeForced = 0, rareForced = 0;
        for (var holder : ModItems.DEBUG_SEEDS.values()) {
            final var item = holder.get();
            if (item.forcedRareIndex() >= 0) {
                rareForced++;
            } else if (item.forcedBiome() != null) {
                biomeForced++;
            }
        }
        helper.assertTrue(biomeForced > 10, "auto scan should make many biome-override debug seeds (got " + biomeForced + ")");
        helper.assertTrue(rareForced > 0, "auto scan should make rare-structure debug seeds (got " + rareForced + ")");
        // The scan also covers theme_override-added biome bands (attributed to the override's target theme): the BWG
        // wood biomes live in theme_override, not the base forest theme, so a biomeswevegone:-forced seed must exist.
        final boolean fromOverride = ModItems.DEBUG_SEEDS.values().stream().anyMatch(h -> {
            final var fb = h.get().forcedBiome();
            return fb != null && "biomeswevegone".equals(fb.namespace());
        });
        helper.assertTrue(fromOverride, "ThemeScanner should derive debug seeds from theme_override biome bands too (e.g. BWG wood biomes)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void everyRareStructureHasADebugSeed(GameTestHelper helper) {
        // Stronger than the "some exist" check above: EVERY rare structure on EVERY seed theme must have an auto debug
        // seed (ThemeScanner), so every building — the biome-forced ones and the Iron's ones alike — is throw-testable in
        // creative. Add a rare structure and, if its debug seed didn't generate, this fails. The debug seed carries the
        // host theme as its theme() and the rare slot as forcedRareIndex().
        final var access = helper.getLevel().registryAccess();
        int checked = 0;
        for (final String themePath : ModItems.SEED_THEMES) {
            final IslandTheme theme = Themes.resolve(access, Id.of("skyseed:" + themePath));
            if (theme == null) {
                continue;
            }
            final String themeId = "skyseed:" + themePath;
            for (int i = 0; i < theme.rareStructures().size(); i++) {
                final int idx = i;
                final boolean has = ModItems.DEBUG_SEEDS.values().stream().anyMatch(h -> {
                    final var it = h.get();
                    return it.forcedRareIndex() == idx && it.theme() != null && themeId.equals(it.theme().value());
                });
                helper.assertTrue(has, "rare structure #" + idx + " on theme '" + themePath + "' has no auto debug seed");
                checked++;
            }
        }
        helper.assertTrue(checked >= 10, "expected many rare structures to be covered, only checked " + checked);
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void debugSeedsAreGroupedByThemeBiomesFirst(GameTestHelper helper) {
        // The debug creative tab shows AUTO_DEBUG_SEEDS in order, so they must be grouped by theme (a theme's seeds
        // contiguous) with biome overrides before structure overrides — so a specific one (huge_badlands's War Barrow)
        // is easy to find. Assert the scan's ordering holds for every consecutive pair.
        String prevTheme = "";
        int prevKind = -1;
        final Set<String> seenThemes = new HashSet<>();
        for (final var s : ModItems.AUTO_DEBUG_SEEDS) {
            final int k = s.forcedBiome() != null ? 0 : (s.forcedRare() >= 0 ? 1 : 2);
            if (!s.baseTheme().equals(prevTheme)) {
                helper.assertTrue(seenThemes.add(s.baseTheme()),
                        "debug seeds for theme '" + s.baseTheme() + "' are split, not contiguous");
                prevKind = -1;
            }
            helper.assertTrue(k >= prevKind,
                    "in theme '" + s.baseTheme() + "' a biome override follows a structure override (want biomes first)");
            prevTheme = s.baseTheme();
            prevKind = k;
        }
        helper.assertTrue(seenThemes.size() >= 5, "expected many themes in the debug tab, saw " + seenThemes.size());
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void debugForcedRareGerminatesItsStructure(GameTestHelper helper) {
        // forcedRare bypasses the chance roll: huge_ancient's rare structure #0 (the Ancient City) must land in the plan.
        final ServerLevel level = helper.getLevel();
        final BlockPos c = helper.absolutePos(new BlockPos(8, 4, 8));
        final IslandPlan p = IslandGenerator.planIsland(level, c, theme(level, "huge_ancient"), level.getBiome(c),
                RandomSource.create(1L), DebugForce.rare(0));
        helper.assertTrue(p.jigsaws().stream().anyMatch(j -> j.pool().path().startsWith("ancient_city")),
                "forcedRare=0 on huge_ancient should germinate the ancient_city structure");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void debugForcedWaterfallGerminatesWaterColumn(GameTestHelper helper) {
        // forcedWaterfall pins the ladder island's rare water-column variant: the centre shaft comes up as water, not ladders.
        final ServerLevel level = helper.getLevel();
        final BlockPos c = helper.absolutePos(new BlockPos(8, 4, 8));
        final IslandPlan p = IslandGenerator.planIsland(level, c, theme(level, "ladder_small"), level.getBiome(c),
                RandomSource.create(1L), new DebugForce(-1, true));
        helper.assertTrue(p.blocks().stream().anyMatch(b -> b.state().is(Blocks.WATER)),
                "a forced-waterfall ladder island should drop a water column");
        helper.assertTrue(p.blocks().stream().noneMatch(b -> b.state().is(Blocks.LADDER)),
                "a forced-waterfall ladder island should have no ladders");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void sprawlingDungeonAssembles(GameTestHelper helper) {
        // SKYDUNGEONPLAN Part A: the dungeon_complex jigsaw must sprawl past its start hub — i.e. the doorway connectors
        // align so corridors/rooms actually attach. Which rooms land depends on the seed and the position, so sample a few
        // layouts and assert the best one laid real masonry beyond the 9×9 hub. Room content is verified by direct placement.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("dungeon_complex/start"));
        final var masonry = java.util.Set.of(Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.STONE_BRICKS,
                Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
        int best = 0;
        for (long seed = 1; seed <= 4; seed++) {
            for (final BlockPos p : BlockPos.betweenClosed(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(47, 23, 47)))) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 4, origin, false, "", 0, null, seed);
            int beyondTheHub = 0;
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    if (Math.max(Math.abs(x - 24), Math.abs(z - 24)) <= 4) {
                        continue;
                    }
                    for (int y = 0; y < 24; y++) {
                        beyondTheHub += masonry.contains(helper.getBlockState(new BlockPos(x, y, z)).getBlock()) ? 1 : 0;
                    }
                }
            }
            best = Math.max(best, beyondTheHub);
        }
        helper.assertTrue(best > 100, "the dungeon should sprawl past its start hub (most masonry beyond it: " + best
                + " — connectors likely misaligned)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void dungeonComplexRoomsCarryContent(GameTestHelper helper) {
        // The pieces bake their content by construction; verify directly (the assembled run's room mix is position-
        // seeded, so it isn't deterministic across the test set). A spawner room = a spawner + loot chests.
        final BlockPos sp = place(helper, "skyseed:dungeon_complex/spawner_zombie");
        helper.assertTrue(contains(helper, sp, 6, 4, 6, Blocks.SPAWNER), "spawner_zombie should bake a mob spawner");
        helper.assertTrue(contains(helper, sp, 6, 4, 6, Blocks.CHEST), "spawner_zombie should bake loot chests");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void dungeonComplexGoesVertical(GameTestHelper helper) {
        // With descending staircase + ladder-shaft pieces in the pool, the complex should drop below its start level —
        // verticality, not just sprawl. The run is position-seeded, so sample several seeds and assert the best descends.
        // A flat hub spans only ~5-6; any descent (a stair drops ~4, a shaft ~6) reaches ~9+. Threshold `> 7` sits with
        // margin between the two — `> 9` sat at the low end of the descended range and flaked when the best landed at 9.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 14, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("dungeon_complex/start"));
        int bestSpan = 0;
        for (long seed = 1; seed <= 8; seed++) {
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 5, origin, false, "", 0, null, seed);
            int minY = Integer.MAX_VALUE;
            int maxY = Integer.MIN_VALUE;
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        final var st = helper.getBlockState(new BlockPos(x, y, z));
                        if (st.is(Blocks.COBBLESTONE) || st.is(Blocks.MOSSY_COBBLESTONE)) {
                            minY = Math.min(minY, y);
                            maxY = Math.max(maxY, y);
                        }
                    }
                }
            }
            if (maxY > minY) {
                bestSpan = Math.max(bestSpan, maxY - minY);
            }
        }
        helper.assertTrue(bestSpan > 7, "the dungeon should descend via stairs/shafts, not just sprawl flat "
                + "(best cobble Y-span " + bestSpan + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void dungeonStairsOnlyDescend(GameTestHelper helper) {
        // Stairs/shafts must only go DOWN: the entry connector (skyseed:dungeon, which any parent targets) sits at the
        // piece TOP, and the descending exit uses a one-way name (skyseed:dungeon_down, which nothing targets) at the
        // BOTTOM — so a parent can never enter from the low connector and make the stair climb. Checked on the templates.
        final ServerLevel level = helper.getLevel();
        for (final String id : new String[]{"dungeon_complex/stairs_down", "dungeon_complex/shaft"}) {
            final StructureTemplate t = level.getStructureManager().get(skyseed(id)).orElseThrow();
            int entryY = Integer.MIN_VALUE;
            int downY = Integer.MAX_VALUE;
            int entries = 0;
            int downs = 0;
            for (final var j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
                final String name = j.nbt() == null ? "" : j.nbt().getString("name");
                if (name.equals("skyseed:dungeon")) {
                    entries++;
                    entryY = Math.max(entryY, j.pos().getY());
                } else if (name.equals("skyseed:dungeon_down")) {
                    downs++;
                    downY = Math.min(downY, j.pos().getY());
                }
            }
            helper.assertTrue(entries == 1, id + " should have exactly one entry connector (got " + entries + ")");
            helper.assertTrue(downs == 1, id + " should have exactly one one-way descending exit (got " + downs + ")");
            helper.assertTrue(downY < entryY,
                    id + " descending exit (y" + downY + ") must sit below the entry (y" + entryY + ")");
        }
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void abandonedMineshaftAssembles(GameTestHelper helper) {
        // SKYDUNGEONPLAN Part B: the mineshaft jigsaw must sprawl past its start hub (the rail connectors align). The
        // jigsaw is seeded from the origin chunk, so a single placement can roll the terminator on every connector;
        // sample a few seeds (resetting the platform between) and assert the BEST sprawled — an oak-plank floor well beyond
        // its 5×5 hub, with the support-arch fences the hub (log pillars) lacks. Loads .nbt.
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(24, 4, 24));
        final var pool = Lookup.templatePool(level.registryAccess(), Ids.mod("mineshaft/start"));
        int bestPlanks = 0;
        int bestFences = 0;
        for (long seed = 1; seed <= 4; seed++) {
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        helper.setBlock(new BlockPos(x, y, z), y <= 2 ? Blocks.DIRT : Blocks.AIR);
                    }
                }
            }
            Jigsaw.placeCapped(level, pool, Id.of("minecraft:bottom"), 4, origin, false, "", 0, null, seed);
            int planks = 0;
            int fences = 0;
            for (int x = 0; x < 48; x++) {
                for (int z = 0; z < 48; z++) {
                    for (int y = 0; y < 24; y++) {
                        final var st = helper.getBlockState(new BlockPos(x, y, z));
                        if (st.is(Blocks.OAK_PLANKS) && Math.max(Math.abs(x - 24), Math.abs(z - 24)) > 2) {
                            planks++;
                        } else if (st.is(Blocks.OAK_FENCE)) {
                            fences++;
                        }
                    }
                }
            }
            bestPlanks = Math.max(bestPlanks, planks);
            bestFences = Math.max(bestFences, fences);
        }
        helper.assertTrue(bestPlanks > 30, "no sampled mineshaft sprawled past its hub (best planks " + bestPlanks + ")");
        helper.assertTrue(bestFences > 0, "no sampled mineshaft raised support arches (best fences " + bestFences + ")");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void mineshaftMinecartEntitySpawns(GameTestHelper helper) {
        // The corridor_loot piece bakes a chest-minecart ENTITY (via the extended StructureWriter / Built.entities).
        // Placing the piece must spawn the minecart — proving the entities list round-trips through the .nbt.
        final BlockPos origin = place(helper, "skyseed:mineshaft/corridor_loot");
        helper.assertTrue(near(helper.getLevel(), origin, net.minecraft.world.entity.vehicle.MinecartChest.class),
                "the corridor_loot piece should spawn a chest minecart from its baked entity");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void mineshaftTrestlesSupportOverVoid(GameTestHelper helper) {
        // SKYDUNGEONPLAN Part C: a mineshaft floor left over the void grows oak-fence trestle legs (the wood variant of
        // the village's dirt foundation, selected by the jigsaw's trestles flag). Lay a floating oak-plank deck over air
        // and run supportTrestles; legs should hang below it.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(24, 12, 24)); // a deck floating high over air
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(base.offset(dx, 0, dz), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            }
        }
        dev.gemberkoekje.skyseed.worldgen.structure.PathSurfacer.supportTrestles(level, base.above(), 4); // deck = origin.y-1
        boolean leg = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(base.offset(dx, -1, dz)).is(Blocks.OAK_FENCE)) {
                    leg = true;
                }
            }
        }
        helper.assertTrue(leg, "an over-void mineshaft floor should hang oak-fence trestle legs");
        helper.succeed();
    }

    @GameTest(template = BIG_REGION)
    public static void mesaMineshaftIsDarkOakWithGold(GameTestHelper helper) {
        // SKYDUNGEONPLAN Phase 4: the mesa variant reuses the mineshaft geometry in dark-oak with sprinkled gold (the
        // vanilla badlands mineshaft). Place a mesa room and assert dark-oak + gold, and NO oak.
        final BlockPos o = place(helper, "skyseed:mineshaft_mesa/room");
        helper.assertTrue(contains(helper, o, 6, 4, 6, Blocks.DARK_OAK_PLANKS), "the mesa mineshaft should be dark-oak");
        helper.assertTrue(contains(helper, o, 6, 4, 6, Blocks.GOLD_BLOCK), "the mesa mineshaft should sprinkle gold");
        helper.assertTrue(!contains(helper, o, 6, 4, 6, Blocks.OAK_PLANKS), "the mesa mineshaft should have no oak");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void returnPortalSeedCraftsFromEndStoneAndPearls(GameTestHelper helper) {
        // The End-only Return Portal Seed crafts from end stone + ender pearls — both obtainable in the End, so a
        // stranded player can build their way home without a trip back to the Nether.
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.END_STONE);
        final net.minecraft.world.item.ItemStack p = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL);
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(s, p, s, p, s, p, s, p, s));
        final var recipe = level.getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the Return Portal Seed from end stone + ender pearls");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess())
                        .is(ModItems.SEEDS.get("return_portal").get()),
                "the end stone + ender pearl ring did not produce the Return Portal Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void chorusForestSeedCraftsFromChorusAndEndStone(GameTestHelper helper) {
        // Phase 3 (End-native content): the Chorus Forest seed crafts from chorus fruit (bootstrapped off the End's
        // outer islands) ringing end stone — both End-obtainable, so you grow a renewable chorus/purpur farm.
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack c = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHORUS_FRUIT);
        final net.minecraft.world.item.ItemStack e = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.END_STONE);
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(c, e, c, e, c, e, c, e, c));
        final var recipe = level.getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the Chorus Forest Seed from chorus fruit + end stone");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess())
                        .is(ModItems.SEEDS.get("chorus_forest").get()),
                "the chorus fruit + end stone ring did not produce the Chorus Forest Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void endCitySeedCraftsFromShulkerShellAndPurpur(GameTestHelper helper) {
        // Phase 3 flagship: the End City Seed crafts from purpur framing shulker shells around end stone — all
        // End-obtainable (bootstrapped from the outer islands' vanilla End Cities), so your own city is renewable.
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack p = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PURPUR_BLOCK);
        final net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHULKER_SHELL);
        final net.minecraft.world.item.ItemStack e = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.END_STONE);
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(p, s, p, p, e, p, p, s, p));
        final var recipe = level.getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the End City Seed from purpur + shulker shells + end stone");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess())
                        .is(ModItems.SEEDS.get("end_city").get()),
                "the purpur + shulker shell + end stone frame did not produce the End City Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void dragonTrophySeedCraftsFromDragonBreath(GameTestHelper helper) {
        // Phase 6 capstone: the Dragon Trophy seed crafts from dragon's breath (the fight souvenir) ringed in obsidian
        // and end stone — post-dragon by construction, so the trophy is earned, not handed out.
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack e = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.END_STONE);
        final net.minecraft.world.item.ItemStack o = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OBSIDIAN);
        final net.minecraft.world.item.ItemStack d = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DRAGON_BREATH);
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(e, o, e, o, d, o, e, o, e));
        final var recipe = level.getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the Dragon Trophy Seed from dragon's breath + obsidian + end stone");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess())
                        .is(ModItems.SEEDS.get("dragon_trophy").get()),
                "the dragon's breath + obsidian + end stone ring did not produce the Dragon Trophy Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void overworldBiomeThemesHaveEndForm(GameTestHelper helper) {
        // The 10 overworld biome themes (+ their large variants) grow in the End as same-size, pure end-stone islands
        // via a the_end biome override (end stone is the End's neutral default block; ores/decoration default off).
        // Guard that every one carries that override, so a newly-added biome theme can't silently fail to grow there.
        final ServerLevel level = helper.getLevel();
        final String[] bases = {"forest", "rocky", "desert", "mushroom", "frozen",
                                "meadow", "badlands", "ancient", "lush", "aquatic"};
        for (final String base : bases) {
            for (final String name : new String[]{base, base + "_large"}) {
                final IslandTheme t = theme(level, name);
                helper.assertTrue(t != null, "missing theme '" + name + "'");
                final boolean hasEnd = t.biomeOverrides().stream()
                        .anyMatch(o -> o.dimension().map("minecraft:the_end"::equals).orElse(false));
                helper.assertTrue(hasEnd, "theme '" + name + "' has no the_end biome override — it won't grow in the End");
            }
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void forestAndLushEndFormsSplitByBiome(GameTestHelper helper) {
        // A Forest/Lush seed in the End splits by biome: the central the_end biome (the dragon-fight area) grows an
        // EMPTY normal end-stone island (a building platform), while the outer End biomes grow a SMALL island with a
        // little chorus (+ the rare shulker) — bootstrapping the End-City run but steering bulk chorus to the dedicated
        // Chorus Forest seed. (Chorus is a deferred tree feature, so this checks the override config, not placed blocks.)
        final ServerLevel level = helper.getLevel();
        for (final String name : new String[]{"forest", "forest_large", "lush", "lush_large"}) {
            final IslandTheme t = theme(level, name);
            helper.assertTrue(t != null, "missing theme '" + name + "'");
            final BiomeOverride central = t.biomeOverrides().stream()
                    .filter(o -> o.dimension().map("minecraft:the_end"::equals).orElse(false)
                            && o.biomes().contains("minecraft:the_end"))
                    .findFirst().orElse(null);
            final BiomeOverride outer = t.biomeOverrides().stream()
                    .filter(o -> o.dimension().map("minecraft:the_end"::equals).orElse(false) && o.biomes().isEmpty())
                    .findFirst().orElse(null);
            helper.assertTrue(central != null, "theme '" + name + "' has no central (the_end biome) End override");
            helper.assertTrue(outer != null, "theme '" + name + "' has no outer (dimension the_end) End override");
            helper.assertTrue(!endFormHasChorus(central), "the central End form of '" + name + "' must be EMPTY (no chorus)");
            helper.assertTrue(endFormHasChorus(outer), "the outer End form of '" + name + "' must grow a little chorus");
            final boolean shulker = outer.mobs().map(ms -> ms.stream().anyMatch(mo -> mo.entity().path().equals("shulker")))
                    .orElse(false);
            helper.assertTrue(shulker, "the outer End form of '" + name + "' must carry a shulker chance (shell bootstrap)");
            helper.assertTrue(central.shape().get().radius().min() > outer.shape().get().radius().min(),
                    "the central End island of '" + name + "' must be larger than the small outer chorus island");
        }
        helper.succeed();
    }

    /** Whether a biome override's variants grow chorus plants (the End-form bootstrap decoration). */
    private static boolean endFormHasChorus(BiomeOverride ov) {
        return ov.variants().map(vs -> vs.stream().anyMatch(
                v -> v.decoration().trees().stream().anyMatch(tr -> tr.feature().path().equals("chorus_plant"))))
                .orElse(false);
    }

    @GameTest(template = REGION)
    public static void endCityGatesToHighlandsAndMidlands(GameTestHelper helper) {
        // Phase 5 — End-biome gating: the End City grows only in its native biomes (end_highlands / end_midlands, where
        // vanilla End Cities live) and fizzles — with a hint — elsewhere in the End (central the_end, barrens, small islands).
        final ServerLevel level = helper.getLevel();
        final IslandTheme city = theme(level, "end_city");
        helper.assertTrue(city != null, "missing theme 'end_city'");
        final var lookup = level.registryAccess().lookupOrThrow(Registries.BIOME);
        final String end = Ids.mc("the_end").toString();
        for (final ResourceKey<net.minecraft.world.level.biome.Biome> k : java.util.List.of(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS)) {
            helper.assertTrue(IslandGenerator.formValidFor(city, lookup.getOrThrow(k), 64, end),
                    "End City should grow in " + k.location());
        }
        for (final ResourceKey<net.minecraft.world.level.biome.Biome> k : java.util.List.of(Biomes.THE_END, Biomes.END_BARRENS, Biomes.SMALL_END_ISLANDS)) {
            final var b = lookup.getOrThrow(k);
            helper.assertTrue(!IslandGenerator.formValidFor(city, b, 64, end), "End City should fizzle in " + k.location());
            helper.assertTrue(city.fizzlesIn(b), "End City should show a fizzle hint in " + k.location());
        }
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void hugeForestSeedCraftsFromGate(GameTestHelper helper) {
        // SKYHUGEPLAN Phase 1: a huge seed's middle row is ender pearl / <theme>_large seed / blaze powder (the End +
        // Nether farm gate), wrapped in the theme's bulk block. Huge Forest = dirt around that gate.
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack t = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT);
        final net.minecraft.world.item.ItemStack e = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL);
        final net.minecraft.world.item.ItemStack l = new net.minecraft.world.item.ItemStack(ModItems.SEEDS.get("forest_large").get());
        final net.minecraft.world.item.ItemStack p = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BLAZE_POWDER);
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(t, t, t, e, l, p, t, t, t));
        final var recipe = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the Huge Forest Seed (dirt + ender pearl + large + blaze powder)");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess()).is(ModItems.SEEDS.get("huge_forest").get()),
                "the gate recipe did not produce the Huge Forest Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void hugeAquaticSeedCraftsFromGate(GameTestHelper helper) {
        // Same gate, sand-wrapped, consuming the Large Aquatic seed.
        final ServerLevel level = helper.getLevel();
        final net.minecraft.world.item.ItemStack t = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SAND);
        final net.minecraft.world.item.ItemStack e = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL);
        final net.minecraft.world.item.ItemStack l = new net.minecraft.world.item.ItemStack(ModItems.SEEDS.get("aquatic_large").get());
        final net.minecraft.world.item.ItemStack p = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BLAZE_POWDER);
        final net.minecraft.world.item.crafting.CraftingInput input =
                net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(t, t, t, e, l, p, t, t, t));
        final var recipe = level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(recipe.isPresent(), "no crafting recipe for the Huge Aquatic Seed");
        helper.assertTrue(recipe.get().value().assemble(input, level.registryAccess()).is(ModItems.SEEDS.get("huge_aquatic").get()),
                "the gate recipe did not produce the Huge Aquatic Seed");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void hugeIslandsAreSignificantlyBiggerThanLarge(GameTestHelper helper) {
        // SKYHUGEPLAN Phase 1: a huge island must dwarf its *_large counterpart, and plan without error — a basic
        // sizing + perf guard (single forest + the aquatic cluster) before the rest of the tier rolls out.
        final ServerLevel level = helper.getLevel();
        final BlockPos c = helper.absolutePos(new BlockPos(8, 8, 8));
        final var b = level.getBiome(c);
        final int largeF = IslandGenerator.planIsland(level, c, theme(level, "forest_large"), b, RandomSource.create(1L)).blocks().size();
        final int largeA = IslandGenerator.planIsland(level, c, theme(level, "aquatic_large"), b, RandomSource.create(1L)).blocks().size();
        final int hugeF = IslandGenerator.planIsland(level, c, theme(level, "huge_forest"), b, RandomSource.create(1L)).blocks().size();
        final int hugeA = IslandGenerator.planIsland(level, c, theme(level, "huge_aquatic"), b, RandomSource.create(1L)).blocks().size();
        helper.assertTrue(hugeF > largeF * 3 / 2, "huge_forest (" + hugeF + ") should dwarf forest_large (" + largeF + ")");
        helper.assertTrue(hugeA > largeA * 3 / 2, "huge_aquatic (" + hugeA + ") should dwarf aquatic_large (" + largeA + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void hugeIslandsCarveDecoratedCaves(GameTestHelper helper) {
        // SKYHUGEPLAN Phase 2: huge land islands carve an internal cave system, dressed from the underside palette (or
        // a default of dripstone + glow lichen). huge_forest has no other dripstone/glow-lichen source, so any in its
        // plan came from the caves — assert some appear (the carver ran, the caves were decorated).
        final ServerLevel level = helper.getLevel();
        final BlockPos c = helper.absolutePos(new BlockPos(8, 8, 8));
        final var biome = level.getBiome(c);
        int caveDeco = 0;
        for (long seed = 1; seed <= 6; seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, c, theme(level, "huge_forest"), biome, RandomSource.create(seed));
            for (final var bp : p.blocks()) {
                if (bp.state().is(Blocks.POINTED_DRIPSTONE) || bp.state().is(Blocks.GLOW_LICHEN)) {
                    caveDeco++;
                }
            }
        }
        helper.assertTrue(caveDeco > 0, "huge_forest should carve decorated caves (dripstone/glow lichen) — got " + caveDeco);
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void hugeAquaticIsMostlyWater(GameTestHelper helper) {
        // Huge Aquatic should be mostly its central lake/ocean (Pond.extent 0.80), not a sand bank with a tiny pond.
        // Plan it and assert a large body of water — guards the "silly tiny ocean" regression (pond radius < extent cap).
        final ServerLevel level = helper.getLevel();
        final BlockPos c = helper.absolutePos(new BlockPos(8, 8, 8));
        final IslandPlan p = IslandGenerator.planIsland(level, c, theme(level, "huge_aquatic"), level.getBiome(c), RandomSource.create(1L));
        int water = 0;
        for (final var bp : p.blocks()) {
            if (bp.state().is(Blocks.WATER)) water++;
        }
        helper.assertTrue(water > 1500, "huge_aquatic should be mostly water (a big lake/ocean) — got " + water + " water blocks");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void everyThemePlansWithoutError(GameTestHelper helper) {
        // The broadest guard: plan every registered theme and require non-empty output. If the IslandGenerator
        // refactor breaks any theme (a codec field, a pond, a structure), this fails loudly.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        final var themes = level.registryAccess().registryOrThrow(SkyseedRegistries.THEME);
        int n = 0;
        for (final ResourceLocation id : themes.keySet()) {
            final IslandPlan p = IslandGenerator.planIsland(level, center, themes.get(id),
                    level.getBiome(center), RandomSource.create(id.hashCode()));
            helper.assertTrue(!p.blocks().isEmpty(), "theme '" + id + "' planned no blocks");
            n++;
        }
        helper.assertTrue(n >= 10, "expected the full theme catalogue, only saw " + n);
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void riverPondCarvesWater(GameTestHelper helper) {
        // A river-style pond exercises riverColumns + the pond-plant/bank/water-mob paths.
        final IslandPlan p = plan(helper, "gametest/water", 4L);
        helper.assertTrue(planHas(p, Blocks.WATER), "the river carved no water (riverColumns)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void mangroveAndWaterfallGenerate(GameTestHelper helper) {
        // A hand-built mangrove (buildMangrove/leafBlob) + a biome-override waterfall (placeWaterfalls).
        final IslandPlan p = plan(helper, "gametest/features", 4L);
        helper.assertTrue(planHas(p, Blocks.MANGROVE_LOG), "no hand-built mangrove (buildMangrove)");
        helper.assertTrue(planHas(p, Blocks.WATER), "no waterfall water (placeWaterfalls)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void unknownThemeIdsFallBack(GameTestHelper helper) {
        // Every id in this theme is bogus; the generator must warn-and-skip and still build a grass island
        // (covers the resolveBlock/resolveScatter/resolveBands/resolveEntity/unknown-feature fallbacks).
        final IslandPlan p = plan(helper, "gametest/bad", 4L);
        helper.assertTrue(!p.blocks().isEmpty(), "the bad theme produced no blocks");
        helper.assertTrue(planHas(p, Blocks.GRASS_BLOCK), "surface did not fall back to grass");
        helper.succeed();
    }

    private static boolean planHas(IslandPlan p, Block b) {
        for (final IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(b)) {
                return true;
            }
        }
        return false;
    }

    @GameTest(template = REGION)
    public static void aquaticSubZeroHasLavaLake(GameTestHelper helper) {
        // Below Y0, an Aquatic island comes up as stone/deepslate with a 100% lava lake — not a water one.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(8, 8, 8));
        final BlockPos deep = new BlockPos(base.getX(), -16, base.getZ());
        final IslandPlan plan = IslandGenerator.planIsland(level, deep, theme(level, "aquatic"),
                level.getBiome(deep), RandomSource.create(1L));
        helper.assertTrue(planHas(plan, Blocks.LAVA), "sub-zero Aquatic did not generate its lava lake");
        helper.assertTrue(!planHas(plan, Blocks.WATER), "sub-zero Aquatic still has water — the lava lake should replace it");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void islandOutputIsStable(GameTestHelper helper) {
        // Golden master: locks the EXACT generation output for a set of themes, so a behaviour-preserving refactor (the
        // IslandGenerator split) is provably byte-identical, not just "still produces an island". Update GOLDEN ONLY for
        // an intentional generation change.
        final String[][] cases = {
                {"gametest/island", "1"}, {"gametest/water", "4"}, {"gametest/features", "4"},
                {"gametest/structure", "11"}, {"gametest/bad", "4"},
        };
        final ServerLevel level = helper.getLevel();
        // FIXED absolute centre + FIXED (plains) biome so the fingerprint depends only on (theme, seed) — never on where
        // the GameTestServer places this test's structure. Previously center = helper.absolutePos(...) and
        // biome = level.getBiome(center) both varied with the run's world position, so these themes' biome-sensitive
        // passes (ground cover / bees) flaked: the golden was recorded at plains and only matched when the cell happened
        // to land on plains. Pinned, it is deterministic across runs and grid layouts (the GOLDEN values are unchanged —
        // they were captured at plains). The block-position part of the fingerprint stays relative to `center`.
        final BlockPos center = new BlockPos(0, 80, 0);
        final var fixedBiome = level.registryAccess().registryOrThrow(Registries.BIOME).getHolder(Biomes.PLAINS).orElseThrow();
        for (final String[] c : cases) {
            final IslandPlan p = IslandGenerator.planIsland(level, center, theme(level, c[0]),
                    fixedBiome, RandomSource.create(Long.parseLong(c[1])));
            long sum = 1L;
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                // positions RELATIVE to the island centre so the fingerprint is run-location independent
                sum = sum * 1000003L + (bp.pos().getX() - center.getX());
                sum = sum * 1000003L + (bp.pos().getY() - center.getY());
                sum = sum * 1000003L + (bp.pos().getZ() - center.getZ());
                sum = sum * 1000003L + bp.state().toString().hashCode();
            }
            final String fp = p.blocks().size() + "/" + sum + "/" + p.trees().size() + "/" + p.mobs().size()
                    + "/" + p.animals().size() + "/" + p.jigsaws().size() + "/" + p.hives().size();
            final String key = c[0] + "#" + c[1];
            final String golden = GOLDEN.get(key);
            if (golden == null) {
                Skyseed.LOGGER.info("[golden] CAPTURE {} -> {}", key, fp);
            } else {
                helper.assertTrue(golden.equals(fp), "generation output changed for " + key + ": want " + golden + " got " + fp);
            }
        }
        helper.succeed();
    }

    /** Recorded fingerprints "blocks/checksum/trees/mobs/animals/jigsaws/hives" — the generation golden master. */
    private static final java.util.Map<String, String> GOLDEN = java.util.Map.of(
            "gametest/island#1", "213/-3285534759166012883/1/2/0/0/23",
            "gametest/water#4", "1253/2695890774865438490/0/1/0/0/0",
            "gametest/features#4", "1356/2766402466658160625/0/0/0/0/0",
            "gametest/structure#11", "566/-538726431172054277/0/0/2/1/0",
            "gametest/bad#4", "197/5964512207029114459/0/0/0/1/0"
    );

    // --- structure templates (guard the template de-duplication) ---

    @GameTest(template = REGION)
    public static void outpostHasSpawnerAndCage(GameTestHelper helper) {
        final BlockPos o = place(helper, "skyseed:outpost/tower");
        helper.assertTrue(contains(helper, o, 14, 18, 14, Blocks.SPAWNER), "outpost lost its pillager spawner");
        helper.assertTrue(contains(helper, o, 14, 18, 14, Blocks.DARK_OAK_FENCE), "outpost lost its golem cage");
        helper.assertTrue(contains(helper, o, 14, 18, 14, Blocks.CHEST), "outpost lost its loot chest");
        // The cage (and railing) fences must link up — a cage-edge fence connects to its neighbour posts.
        final BlockState cageFence = helper.getLevel().getBlockState(o.offset(7, 1, 5));
        helper.assertTrue(cageFence.is(Blocks.DARK_OAK_FENCE)
                        && (cageFence.getValue(BlockStateProperties.EAST) || cageFence.getValue(BlockStateProperties.WEST)),
                "the golem-cage fences are not linked");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void outpostGolemFitsInCage(GameTestHelper helper) {
        // Guards the golem-suffocation fix: seated on the cage floor (where GenerationJob now spawns it), the
        // ~1.4-wide, ~2.7-tall golem must have no suffocating block in its eye-box — needs the all-fence pen
        // (a corner log there would suffocate it) and the floor-level spawn (one up jams its head in the ceiling).
        final BlockPos o = place(helper, "skyseed:outpost/tower");
        final IronGolem golem = EntityType.IRON_GOLEM.create(helper.getLevel());
        helper.assertTrue(golem != null, "could not create an iron golem");
        golem.moveTo(o.getX() + 7.5, o.getY() + 1, o.getZ() + 6.5, 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(golem);
        helper.assertTrue(!golem.isInWall(), "the outpost golem is suffocating in its cage");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void trialHubHasBossAndOminousVault(GameTestHelper helper) {
        final BlockPos o = place(helper, "skyseed:trial_chamber/hub");
        helper.assertTrue(contains(helper, o, 13, 12, 15, Blocks.TRIAL_SPAWNER), "trial atrium lost its breeze boss spawner");
        helper.assertTrue(contains(helper, o, 13, 12, 15, Blocks.VAULT), "trial atrium lost its ominous vault");
        helper.assertTrue(contains(helper, o, 13, 12, 15, Blocks.WAXED_COPPER_BULB), "trial atrium lost its copper-bulb lighting (#24)");
        helper.assertTrue(contains(helper, o, 13, 12, 15, Blocks.DECORATED_POT), "trial atrium lost its greebling (#25)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void trialWarrenWiring(GameTestHelper helper) {
        // #61: the warren flows atrium → PASSAGES (halls pool) → junctions → CHAMBERS (rooms pool), so you walk
        // corridors between rooms rather than finding chambers bolted onto the atrium. Verify the connector wiring on
        // the templates so the jigsaw actually assembles a warren.
        final ServerLevel level = helper.getLevel();
        helper.assertTrue(countJig(level, "trial_chamber/hub", "hall", "skyseed:trial_chamber/halls") == 4,
                "the atrium should open onto 4 PASSAGES (edge connectors drawing the halls pool), not chambers");
        helper.assertTrue(countName(level, "trial_chamber/corridor", "hall_end") == 1
                        && countJig(level, "trial_chamber/corridor", "hall", "skyseed:trial_chamber/halls") == 1,
                "the corridor should mate a hall and chain the halls pool");
        helper.assertTrue(countName(level, "trial_chamber/junction", "hall_end") == 1
                        && countJig(level, "trial_chamber/junction", "hall", "skyseed:trial_chamber/halls") >= 2
                        && countJig(level, "trial_chamber/junction", "chamber_edge", "skyseed:trial_chamber/rooms") == 1,
                "the junction should branch ≥2 passages AND spur a chamber (rooms pool)");
        helper.assertTrue(countName(level, "trial_chamber/room_small", "room_door") == 1,
                "the small cell should mate a chamber spur (a room_door entrance)");
        helper.succeed();
    }

    /** Count jigsaws in template {@code loc} whose {@code name} is {@code skyseed:<name>}. */
    private static int countName(ServerLevel level, String loc, String name) {
        final StructureTemplate t = level.getStructureManager().get(skyseed(loc)).orElseThrow();
        int n = 0;
        for (final var j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
            if (j.nbt() != null && j.nbt().getString("name").equals("skyseed:" + name)) {
                n++;
            }
        }
        return n;
    }

    /** Count jigsaws in template {@code loc} named {@code skyseed:<name>} that draw {@code pool}. */
    private static int countJig(ServerLevel level, String loc, String name, String pool) {
        final StructureTemplate t = level.getStructureManager().get(skyseed(loc)).orElseThrow();
        int n = 0;
        for (final var j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
            if (j.nbt() != null && j.nbt().getString("name").equals("skyseed:" + name)
                    && j.nbt().getString("pool").equals(pool)) {
                n++;
            }
        }
        return n;
    }

    @GameTest(template = REGION)
    public static void trialDescentDropsALevel(GameTestHelper helper) {
        // Multi-story: the descent's entrance (hall_end) sits ABOVE its exit (chamber_edge) — so the jigsaw seats the
        // next piece a storey lower — and the exit redraws the trial_chamber/rooms pool, so a staircase always lands in
        // a trial room one storey down.
        final ServerLevel level = helper.getLevel();
        final StructureTemplate t = level.getStructureManager().get(skyseed("trial_chamber/descent")).orElseThrow();
        int entranceY = -1, exitY = -1;
        boolean exitRedrawsRooms = false;
        for (final var j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
            if (j.nbt() == null) {
                continue;
            }
            if (j.nbt().getString("name").equals("skyseed:hall_end")) {
                entranceY = j.pos().getY();
            }
            if (j.nbt().getString("name").equals("skyseed:chamber_edge")) {
                exitY = j.pos().getY();
                exitRedrawsRooms = j.nbt().getString("pool").equals("skyseed:trial_chamber/rooms");
            }
        }
        helper.assertTrue(entranceY >= 0 && exitY >= 0, "descent needs a hall_end entrance AND a chamber_edge exit");
        helper.assertTrue(entranceY > exitY, "the descent exit must sit BELOW its entrance (drops a level): entrance y="
                + entranceY + " exit y=" + exitY);
        helper.assertTrue(exitRedrawsRooms, "the descent exit should draw the rooms pool (a staircase always lands in a trial room)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void trialEndRoomHasOminousVault(GameTestHelper helper) {
        // Phase 2: the climactic end room caps a branch with an ominous vault + a trial spawner.
        final BlockPos o = place(helper, "skyseed:trial_chamber/end");
        helper.assertTrue(contains(helper, o, 8, 8, 8, Blocks.VAULT), "the end room should have a vault");
        helper.assertTrue(contains(helper, o, 8, 8, 8, Blocks.TRIAL_SPAWNER), "the end room should have a trial spawner");
        helper.assertTrue(contains(helper, o, 8, 8, 8, Blocks.WAXED_COPPER_BULB), "the end room should be copper-bulb lit");
        helper.assertTrue(contains(helper, o, 8, 8, 8, Blocks.WAXED_OXIDIZED_CHISELED_COPPER),
                "the end room should carry the framed-panel MOSAIC (phase-2 texturer rollout, #61)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void trialCrossingCrossesFourWays(GameTestHelper helper) {
        // #33: a 4-way intersection — mates a hall and continues THREE more passages, so halls CROSS, not just branch.
        final ServerLevel level = helper.getLevel();
        helper.assertTrue(countName(level, "trial_chamber/crossing", "hall_end") == 1
                        && countJig(level, "trial_chamber/crossing", "hall", "skyseed:trial_chamber/halls") == 3,
                "the crossing should mate a hall and continue 3 more passages (a 4-way)");
        final BlockPos o = place(helper, "skyseed:trial_chamber/crossing");
        helper.assertTrue(contains(helper, o, 6, 6, 6, Blocks.WAXED_OXIDIZED_CHISELED_COPPER),
                "the crossing should carry the framed-panel mosaic + its floor cross (#33)");
        helper.assertTrue(contains(helper, o, 6, 6, 6, Blocks.WAXED_COPPER_BULB), "the crossing should be copper-bulb lit");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void trialAlcoveCorridorSpursAChamber(GameTestHelper helper) {
        // #33: a straight passage that ALSO drops a chamber off a side alcove — a room off a hall, not only off a junction.
        final ServerLevel level = helper.getLevel();
        helper.assertTrue(countName(level, "trial_chamber/alcove_corridor", "hall_end") == 1
                        && countJig(level, "trial_chamber/alcove_corridor", "hall", "skyseed:trial_chamber/halls") == 1
                        && countJig(level, "trial_chamber/alcove_corridor", "chamber_edge", "skyseed:trial_chamber/rooms") == 1,
                "the alcove corridor should pass a hall through AND spur a chamber (rooms pool)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void trialVaultedChamberIsAMultiCellVault(GameTestHelper helper) {
        // #33: the grand climactic room — multiple spawner/vault cells + a central ominous vault under a stepped vault.
        final ServerLevel level = helper.getLevel();
        helper.assertTrue(countName(level, "trial_chamber/vaulted_chamber", "room_door") == 1,
                "the vaulted chamber should hang off a chamber spur (a room_door entrance)");
        final BlockPos o = place(helper, "skyseed:trial_chamber/vaulted_chamber");
        helper.assertTrue(contains(helper, o, 9, 9, 9, Blocks.TRIAL_SPAWNER), "the vaulted chamber should have trial spawners");
        helper.assertTrue(contains(helper, o, 9, 9, 9, Blocks.VAULT), "the vaulted chamber should have vaults");
        helper.assertTrue(contains(helper, o, 9, 9, 9, Blocks.WAXED_COPPER_BULB), "the vaulted chamber should be copper-bulb lit");
        helper.assertTrue(contains(helper, o, 9, 9, 9, Blocks.WAXED_OXIDIZED_CHISELED_COPPER),
                "the vaulted chamber should carry the framed-panel mosaic (#33)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void bastionCourtyardChainsThePool(GameTestHelper helper) {
        // Phase 5: the courtyard mates a bastion wall (a court_door connector) AND re-draws the courtyard pool from its
        // far end, so bastions sprawl into chained yards instead of landing as one fixed unit. Checked on the template.
        final ServerLevel level = helper.getLevel();
        final StructureTemplate t = level.getStructureManager().get(skyseed("bastion/courtyard")).orElseThrow();
        int door = 0, out = 0;
        for (final var j : t.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.JIGSAW)) {
            if (j.nbt() == null) {
                continue;
            }
            if (j.nbt().getString("name").equals("skyseed:court_door")) {
                door++;   // mates a wall's bastion_edge connector
            }
            if (j.nbt().getString("target").equals("skyseed:court_door")
                    && j.nbt().getString("pool").equals("skyseed:bastion/courtyard")) {
                out++;    // its far end re-draws the courtyard pool → chained yards
            }
        }
        helper.assertTrue(door == 1, "the courtyard should mate a wall via a court_door connector (got " + door + ")");
        helper.assertTrue(out == 1, "the courtyard should re-draw the courtyard pool from its far end (got " + out + ")");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void oceanMonumentHasPrismarineAndTreasure(GameTestHelper helper) {
        final BlockPos o = place(helper, "skyseed:ocean_monument/monument");
        helper.assertTrue(contains(helper, o, 14, 10, 14, Blocks.PRISMARINE_BRICKS), "monument lost its prismarine");
        helper.assertTrue(contains(helper, o, 14, 10, 14, Blocks.SEA_LANTERN), "monument lost its sea lanterns");
        helper.assertTrue(contains(helper, o, 14, 10, 14, Blocks.WATER), "monument's pool is not filled");
        helper.assertTrue(contains(helper, o, 14, 10, 14, Blocks.GOLD_BLOCK), "monument lost its gold treasure");
        helper.assertTrue(contains(helper, o, 14, 10, 14, Blocks.CHEST), "monument lost its treasure chest");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void oceanMonumentPlansSubmergedGuardian(GameTestHelper helper) {
        // The monument's guardians must be flagged to spawn in water (the AQUATIC set), or they'd beach and die.
        final IslandPlan p = plan(helper, "ocean_monument", 1L);
        boolean guardian = false;
        for (final IslandPlan.AnimalSpawn a : p.animals()) {
            if (a.type() == EntityType.GUARDIAN || a.type() == EntityType.ELDER_GUARDIAN) {
                helper.assertTrue(a.inWater(), "monument guardian is not flagged to spawn submerged");
                guardian = true;
            }
        }
        helper.assertTrue(guardian, "ocean monument planned no guardians");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void starterIslandBonusChest(GameTestHelper helper) {
        // The starter island places a stocked chest beside the spawn iff the "Generate Bonus Chest" option is on.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 5, 8));
        final BlockPos chestPos = center.offset(-1, 1, 0);
        StartIsland.build(level, center, false);
        helper.assertTrue(!level.getBlockState(chestPos).is(Blocks.CHEST), "bonus chest placed when the option is off");
        StartIsland.build(level, center, true);
        helper.assertTrue(level.getBlockState(chestPos).is(Blocks.CHEST), "bonus chest missing when the option is on");
        helper.assertTrue(level.getBlockEntity(chestPos) instanceof ChestBlockEntity c && !c.isEmpty(),
                "the bonus chest is empty");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void forestInBambooBiomeGrowsBamboo(GameTestHelper helper) {
        // Thrown over a bamboo jungle, a Forest island comes up as a bamboo forest.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        final var bamboo = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.BAMBOO_JUNGLE);
        final IslandPlan p = IslandGenerator.planIsland(level, center, theme(level, "forest"), bamboo, RandomSource.create(3L));
        helper.assertTrue(planHas(p, Blocks.BAMBOO), "a Forest over a bamboo jungle grew no bamboo");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void lushHangsGlowLichen(GameTestHelper helper) {
        // The multiface glow lichen gets a valid UP face (not an empty state), and lush islands hang it underneath.
        helper.assertTrue(Blocks.GLOW_LICHEN.defaultBlockState().setValue(BlockStateProperties.UP, true)
                .getValue(BlockStateProperties.UP), "glow lichen has no UP face property");
        boolean found = false;
        for (long seed = 1; seed <= 8 && !found; seed++) {
            found = planHas(plan(helper, "lush", seed), Blocks.GLOW_LICHEN);
        }
        helper.assertTrue(found, "no lush island hung glow lichen across 8 seeds");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void aquaticReefHasCoral(GameTestHelper helper) {
        // A warm-ocean Aquatic reef grows small coral plants (and fans). Use Y 64 so the sub-zero stone override
        // doesn't win, and a warm-ocean biome so the reef override does.
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(8, 8, 8));
        final BlockPos center = new BlockPos(base.getX(), 64, base.getZ());
        final var warm = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.WARM_OCEAN);
        boolean coral = false;
        for (long seed = 1; seed <= 10 && !coral; seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, center, theme(level, "aquatic_large"), warm, RandomSource.create(seed));
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().getBlock() instanceof net.minecraft.world.level.block.CoralPlantBlock) {
                    coral = true;
                    break;
                }
            }
        }
        helper.assertTrue(coral, "warm-ocean Aquatic reef grew no small coral plants across 10 seeds");
        helper.succeed();
    }

    // --- world-apply: the throw → germinate → GenerationJob pipeline (covers IslandSeedEntity + GenerationJob) ---

    @GameTest(template = REGION, timeoutTicks = 400)
    public static void seedGerminatesIntoIsland(GameTestHelper helper) {
        // End-to-end: a thrown seed arms (~40 ticks), germinates, and IslandGrowth drains the GenerationJob.
        // Generous tick budget: this is the one async, wall-clock-sensitive e2e path (arm + async drain to first
        // grass) and it has flaked on loaded CI runners at 200; it still succeeds the instant grass appears.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 12, 8));
        final IslandSeedEntity seed = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
        seed.setPos(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
        seed.setTheme(Id.of("skyseed:gametest/island"));
        seed.setNoGravity(true); // rest in place and arm rather than fall through the region floor
        level.addFreshEntity(seed);
        helper.succeedWhen(() -> {
            boolean grown = false;
            for (final BlockPos p : BlockPos.betweenClosed(center.offset(-6, -6, -6), center.offset(6, 4, 6))) {
                if (level.getBlockState(p).is(Blocks.GRASS_BLOCK)) {
                    grown = true;
                    break;
                }
            }
            helper.assertTrue(grown, "the thrown seed has not germinated into an island yet");
        });
    }

    @GameTest(template = REGION)
    public static void crashResumeStateRoundTrips(GameTestHelper helper) {
        // 5.2/5.3 schema (CRASHRESUMEPLAN): the new forced-chunk + pending-island records must survive a save/load
        // cycle intact, so the hard-crash reconcile/resume reads back exactly what it wrote. (26.1.2 mirrors via Codec.)
        final ServerLevel level = helper.getLevel();
        final SkyseedWorldData d = new SkyseedWorldData();
        d.addForcedChunk("minecraft:the_nether", 3, -7);
        d.addForcedChunk("minecraft:overworld", 0, 0);
        final PendingIsland p = new PendingIsland("minecraft:the_nether", "skyseed:desert", 10, 64, -20,
                "minecraft:desert", 3, true, 100, 5, 2, 100, 1);
        d.putPendingIsland(p);
        final SkyseedWorldData loaded =
                SkyseedWorldData.load(d.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        helper.assertTrue(Set.copyOf(loaded.forcedChunks()).equals(Set.copyOf(d.forcedChunks())),
                "forced-chunk records did not round-trip");
        helper.assertTrue(loaded.pendingIslands().size() == 1 && loaded.pendingIslands().iterator().next().equals(p),
                "pending-island record did not round-trip");
        helper.succeed();
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void resumedJobGrowsFullIsland(GameTestHelper helper) {
        // A descriptor-backed GenerationJob resumed from progress 0 grows the full island and clears its pending record
        // on completion — the 5.2 persist/remove lifecycle end-to-end. (Real mid-crash resume is the in-game sign-off.)
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        final IslandPlan plan = IslandGenerator.planIsland(level, center, theme(level, "forest"),
                level.getBiome(center), RandomSource.create(7L));
        final PendingIsland desc =
                PendingIsland.fresh(Lookup.dimensionId(level.dimension()), "skyseed:forest", center, "", -1, false);
        final SkyseedWorldData data = SkyseedWorldData.get(level.getServer());
        data.removePendingIsland(desc.key()); // clear any stale entry from a prior run of this test
        final GenerationJob job = GenerationJob.resume(level, plan, desc);
        int guard = 0;
        while (!job.tick() && guard++ < 2000) {
            // drain the whole job synchronously
        }
        helper.assertTrue(guard < 2000, "resumed GenerationJob never completed");
        helper.assertTrue(contains(helper, center.offset(-8, -3, -8), 16, 12, 16, Blocks.GRASS_BLOCK),
                "resumed island did not place its grass surface");
        helper.assertTrue(data.pendingIslands().stream().noneMatch(pi -> pi.key().equals(desc.key())),
                "the pending-island record should be removed once the island completes");
        helper.succeed();
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void anErrorWhileGrowingStaysWithItsIsland(GameTestHelper helper) {
        // Some mods' blocks and features throw. On the server's own scheduler that used to take the whole server down, and
        // the island's saved record brought the error back at every restart. A placement without a block state stands in for
        // it: the server must live, the rest of the island must land, and the record must be cleaned up.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        final IslandPlan good = IslandGenerator.planIsland(level, center, theme(level, "gametest/island"),
                level.getBiome(center), RandomSource.create(7L));
        final var blocks = new java.util.ArrayList<>(good.blocks());
        final int[] broken = {0, blocks.size() / 2, blocks.size() - 1};
        for (final int i : broken) {
            blocks.add(i, new IslandPlan.BlockPlacement(blocks.get(i).pos(), null));
        }
        final PendingIsland desc =
                PendingIsland.fresh(Lookup.dimensionId(level.dimension()), "skyseed:gametest/island", center, "", -1, false);
        final SkyseedWorldData data = SkyseedWorldData.get(level.getServer());
        IslandGrowth.enqueue(new GenerationJob(level, withParts(good, blocks, good.jigsaws()), desc));
        helper.succeedWhen(() -> {
            for (final IslandPlan.BlockPlacement bp : good.blocks()) {
                helper.assertTrue(bp.state().isAir() || !level.getBlockState(bp.pos()).isAir(),
                        "the island is missing a block that had nothing wrong with it");
            }
            helper.assertTrue(data.pendingIslands().stream().noneMatch(p -> p.key().equals(desc.key())),
                    "the island is still saved as unfinished, so its error would come back at every restart");
        });
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void aBrokenStructureLeavesTheRestOfTheIsland(GameTestHelper helper) {
        // A structure that throws (its cap prefix is missing here) is skipped; the steps after it still run.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 12, 8));
        final IslandPlan good = IslandGenerator.planIsland(level, center, theme(level, "gametest/structure"),
                level.getBiome(center), RandomSource.create(11L));
        final var broken = good.jigsaws().stream().map(js -> new IslandPlan.JigsawSite(js.pool(), js.target(), js.depth(),
                js.pad(), js.ironGolems(), js.origin(), js.reach(), null, 1, "", js.centerpiece(), js.trestles(),
                js.stiltHeight(), js.traps(), js.rotation())).toList();
        helper.assertTrue(!broken.isEmpty(), "the test theme should have a structure");
        final GenerationJob job = new GenerationJob(level, withParts(good, good.blocks(), broken));
        int guard = 0;
        while (!job.tick() && guard++ < 2000) {
            // drain the whole job synchronously
        }
        helper.assertTrue(guard < 2000, "the job kept retrying the broken structure");
        helper.assertTrue(near(level, center, Cow.class), "the animals did not spawn after the structure failed");
        helper.succeed();
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void growingLeavesOtherForcedChunksAlone(GameTestHelper helper) {
        // An island force-loads its chunks while it grows and releases them afterwards, also when a part of it throws. A
        // chunk that was force-loaded before (an admin's /forceload) must stay that way. Grown far from the other tests,
        // whose chunks the test framework force-loads, on a corner of four chunks. setChunkForced tells whether it changed
        // anything, so it doubles as the question "was this chunk force-loaded?".
        final ServerLevel level = helper.getLevel();
        final BlockPos here = helper.absolutePos(new BlockPos(8, 8, 8));
        final int cx = (here.getX() >> 4) + 200;
        final int cz = (here.getZ() >> 4) + 200;
        final BlockPos center = new BlockPos(cx << 4, here.getY() + 100, cz << 4);
        final IslandPlan good = IslandGenerator.planIsland(level, center, theme(level, "gametest/island"),
                level.getBiome(center), RandomSource.create(7L));
        final var blocks = new java.util.ArrayList<>(good.blocks());
        blocks.add(blocks.size() / 2, new IslandPlan.BlockPlacement(center, null));
        helper.assertTrue(level.setChunkForced(cx, cz, true), "the test needs a chunk that is not force-loaded yet");
        final GenerationJob job = new GenerationJob(level, withParts(good, blocks, good.jigsaws()));
        int guard = 0;
        while (!job.tick() && guard++ < 2000) {
            // drain the whole job synchronously
        }
        final boolean kept = !level.setChunkForced(cx, cz, true);
        final boolean released = !level.setChunkForced(cx - 1, cz, false) & !level.setChunkForced(cx, cz - 1, false)
                & !level.setChunkForced(cx - 1, cz - 1, false);
        level.setChunkForced(cx, cz, false);
        helper.assertTrue(guard < 2000, "the job never finished");
        helper.assertTrue(kept, "growing an island cancelled a /forceload that was already there");
        helper.assertTrue(released, "the island left its own chunks force-loaded");
        helper.succeed();
    }

    /** A copy of {@code plan} with other blocks and structures. */
    private static IslandPlan withParts(IslandPlan plan, java.util.List<IslandPlan.BlockPlacement> blocks,
                                        java.util.List<IslandPlan.JigsawSite> jigsaws) {
        return new IslandPlan(blocks, plan.trees(), plan.mobs(), plan.hives(), jigsaws, plan.animals(), plan.random(),
                plan.twinTheme(), plan.fluidTicks(), plan.scatterPositions(), plan.snow(), plan.growSpots());
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void aSeedThatCannotPlanIsGivenBack(GameTestHelper helper) {
        // An error while a seed plans its island (a theme with impossible values, a mod that throws) used to crash the
        // server too, again after every restart: the seed is an entity, so it was saved mid-flight.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 12, 8));
        final IslandSeedEntity seed = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level) {
            @Override
            public int getForcedRare() {
                if (tickCount >= ARM_DURATION) {
                    throw new IllegalStateException("a deliberate error from a gametest");
                }
                return super.getForcedRare();
            }
        };
        seed.setPos(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
        seed.setTheme(Id.of("skyseed:gametest/island"));
        seed.setNoGravity(true);
        level.addFreshEntity(seed);
        helper.succeedWhen(() -> {
            helper.assertTrue(seed.isRemoved(), "the seed is still there, so it would try again");
            helper.assertTrue(near(level, center, net.minecraft.world.entity.item.ItemEntity.class),
                    "the seed was not given back");
        });
    }

    @GameTest(template = REGION)
    public static void resumeReplanIsDeterministic(GameTestHelper helper) {
        // Crash-resume (5.2, CRASHRESUMEPLAN) re-plans the island from scratch on restart, and the saved progress
        // indices (blockIndex/treeIndex/scatterIndex) are offsets into the RE-PLANNED lists. So planIsland must be a
        // pure function of its inputs — a hidden non-determinism (HashSet iteration order, an unseeded RandomSource)
        // would misalign the indices and corrupt a resumed island. Guard it: planning the same inputs twice must yield
        // identical resume-critical lists. (Doubles as a net for the two-node golden-master parity.)
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8));
        for (final String themeName : new String[]{"forest", "desert", "gametest/structure"}) {
            final var theme = theme(level, themeName);
            final var biome = level.getBiome(center);
            for (long seed = 1; seed <= 4; seed++) {
                final IslandPlan a = IslandGenerator.planIsland(level, center, theme, biome, RandomSource.create(seed));
                final IslandPlan b = IslandGenerator.planIsland(level, center, theme, biome, RandomSource.create(seed));
                helper.assertTrue(a.blocks().equals(b.blocks()),
                        themeName + " seed " + seed + ": re-planned blocks() differ — resume would misalign blockIndex/scatterIndex");
                helper.assertTrue(a.scatterPositions().equals(b.scatterPositions()),
                        themeName + " seed " + seed + ": re-planned scatterPositions() differ");
                helper.assertTrue(a.trees().size() == b.trees().size(),
                        themeName + " seed " + seed + ": re-planned trees() count differs — resume would misalign treeIndex");
                for (int i = 0; i < a.trees().size(); i++) {
                    helper.assertTrue(a.trees().get(i).pos().equals(b.trees().get(i).pos()),
                            themeName + " seed " + seed + ": re-planned tree " + i + " position differs");
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void generationJobBuildsStructureIsland(GameTestHelper helper) {
        // Drain a GenerationJob for a structure island directly: covers the block stream, placeStructures
        // (jigsaw cottage), the bed→villager scan, the iron-golem spawn and the animal pack.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 12, 8));
        final IslandPlan plan = IslandGenerator.planIsland(level, center, theme(level, "gametest/structure"),
                level.getBiome(center), RandomSource.create(11L));
        final GenerationJob job = new GenerationJob(level, plan);
        int guard = 0;
        while (!job.tick() && guard++ < 2000) {
            // drain the whole job synchronously (each tick() does a bounded slice)
        }
        helper.assertTrue(guard < 2000, "GenerationJob never reported completion");
        helper.assertTrue(contains(helper, center.offset(-8, -3, -8), 16, 12, 16, Blocks.RED_BED),
                "the cottage's bed was not placed (placeStructures)");
        helper.assertTrue(near(level, center, Villager.class), "no villager spawned at the bed");
        helper.assertTrue(near(level, center, IronGolem.class), "no iron golem spawned (iron_golems)");
        helper.assertTrue(near(level, center, Cow.class), "no animal-pack cow spawned (spawnEnclosureAnimals)");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void ladderIslandPunchesAShaftToALanding(GameTestHelper helper) {
        // The Ladder Island's whole point: a climbable shaft through the centre, hanging ~20 blocks below the island
        // to a 5x5 cobblestone landing at mining level. 5% of the time it comes up as a waterfall instead — a single
        // surface water source that physics carries down the open shaft. Verified on the (deterministic) plan.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 40, 8));
        final IslandTheme theme = theme(level, "ladder_small");
        boolean sawLadders = false;
        boolean sawWaterfall = false;
        for (long seed = 0; seed < 200 && !(sawLadders && sawWaterfall); seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, center, theme,
                    level.getBiome(center), RandomSource.create(seed));
            int centreLadders = 0;
            int centreWater = 0;
            final java.util.Set<Long> cobble = new java.util.HashSet<>();
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                final boolean centreColumn = bp.pos().getX() == center.getX() && bp.pos().getZ() == center.getZ();
                if (bp.state().is(Blocks.LADDER)) {
                    if (centreColumn) {
                        centreLadders++;
                    }
                } else if (bp.state().is(Blocks.WATER)) {
                    if (centreColumn) {
                        centreWater++;
                    }
                } else if (bp.state().is(Blocks.COBBLESTONE)) {
                    cobble.add(bp.pos().asLong());
                }
            }
            // The landing level, found from a cobble block at the 5x5's edge (clear of the shaft + backing column).
            int landingY = Integer.MIN_VALUE;
            for (int y = center.getY(); y > center.getY() - 60; y--) {
                if (cobble.contains(new BlockPos(center.getX() + 2, y, center.getZ()).asLong())) {
                    landingY = y;
                    break;
                }
            }
            helper.assertTrue(landingY != Integer.MIN_VALUE && center.getY() - landingY > 18,
                    "landing should hang ~20 below the island (seed " + seed + "), landing dY=" + (center.getY() - landingY));
            final long centreLanding = new BlockPos(center.getX(), landingY, center.getZ()).asLong();
            final long centreCap = new BlockPos(center.getX(), landingY - 1, center.getZ()).asLong();
            if (centreLadders > 0) {
                sawLadders = true;
                helper.assertTrue(centreLadders > 15,
                        "ladder shaft too short (seed " + seed + "): " + centreLadders + " ladders");
                helper.assertTrue(cobble.contains(centreLanding),
                        "the ladder variant's landing centre should be solid (seed " + seed + ")");
                helper.assertTrue(p.fluidTicks().isEmpty(),
                        "the ladder variant should not schedule a waterfall (seed " + seed + ")");
            }
            if (centreWater > 0) {
                sawWaterfall = true;
                helper.assertTrue(centreWater == 1,
                        "the waterfall should be a single surface source, was " + centreWater + " (seed " + seed + ")");
                helper.assertTrue(p.fluidTicks().size() == 1,
                        "the waterfall source should be recorded for a fluid tick (seed " + seed + ")");
                helper.assertTrue(!cobble.contains(centreLanding),
                        "the waterfall landing centre should be an open drain (seed " + seed + ")");
                helper.assertTrue(cobble.contains(centreCap),
                        "the waterfall drain should be capped one block below (seed " + seed + ")");
            }
        }
        helper.assertTrue(sawLadders, "no seed produced the ladder shaft");
        helper.assertTrue(sawWaterfall, "the 5% waterfall easter egg never rolled in 200 seeds");
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void largeLadderIslandPunchesDeeper(GameTestHelper helper) {
        // The Large Ladder Island drops further — its cobblestone landing hangs ~30 blocks below the island (vs ~20
        // for the small one). The landing depth is the same whether it comes up as ladders or a waterfall.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 50, 8));
        final IslandPlan p = IslandGenerator.planIsland(level, center, theme(level, "ladder_large"),
                level.getBiome(center), RandomSource.create(7L));
        int lowestCobbleY = Integer.MAX_VALUE;
        for (final IslandPlan.BlockPlacement bp : p.blocks()) {
            if (bp.state().is(Blocks.COBBLESTONE)) {
                lowestCobbleY = Math.min(lowestCobbleY, bp.pos().getY());
            }
        }
        helper.assertTrue(lowestCobbleY != Integer.MAX_VALUE && center.getY() - lowestCobbleY > 27,
                "the large ladder landing should hang ~30 below the island, dY=" + (center.getY() - lowestCobbleY));
        helper.succeed();
    }

    @GameTest(template = REGION)
    public static void ladderShaftRotationVaries(GameTestHelper helper) {
        // The shaft (and its cobblestone backing) faces a random one of the 4 directions per island, so they aren't
        // all aligned. Sweep seeds until we see at least two different ladder facings.
        final ServerLevel level = helper.getLevel();
        final BlockPos center = helper.absolutePos(new BlockPos(8, 40, 8));
        final IslandTheme theme = theme(level, "ladder_small");
        final java.util.Set<net.minecraft.core.Direction> facings = new java.util.HashSet<>();
        for (long seed = 0; seed < 60 && facings.size() < 2; seed++) {
            final IslandPlan p = IslandGenerator.planIsland(level, center, theme, level.getBiome(center),
                    RandomSource.create(seed));
            for (final IslandPlan.BlockPlacement bp : p.blocks()) {
                if (bp.state().is(Blocks.LADDER)) {
                    facings.add(bp.state().getValue(net.minecraft.world.level.block.LadderBlock.FACING));
                    break;
                }
            }
        }
        helper.assertTrue(facings.size() >= 2,
                "the ladder shaft should face different directions across islands, saw " + facings);
        helper.succeed();
    }

    @GameTest(template = REGION, timeoutTicks = 200)
    public static void preciseSeedGerminatesAtTarget(GameTestHelper helper) {
        // A Precise throw germinates at its chosen target, not where the seed sits.
        final ServerLevel level = helper.getLevel();
        final BlockPos spawn = helper.absolutePos(new BlockPos(3, 18, 3));
        final BlockPos target = helper.absolutePos(new BlockPos(10, 10, 10));
        final IslandSeedEntity seed = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
        seed.setPos(spawn.getX() + 0.5, spawn.getY() + 0.5, spawn.getZ() + 0.5);
        seed.setTheme(Id.of("skyseed:gametest/island"));
        seed.setPreciseTarget(new Vec3(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5));
        seed.setNoGravity(true);
        level.addFreshEntity(seed);
        helper.succeedWhen(() -> {
            boolean atTarget = false;
            for (final BlockPos p : BlockPos.betweenClosed(target.offset(-6, -6, -6), target.offset(6, 4, 6))) {
                if (level.getBlockState(p).is(Blocks.GRASS_BLOCK)) {
                    atTarget = true;
                    break;
                }
            }
            helper.assertTrue(atTarget, "the precise seed has not germinated at its target yet");
        });
    }

    @GameTest(template = REGION)
    public static void seedStateRoundTripsThroughNbt(GameTestHelper helper) {
        // Save/load: theme + precise target must survive addAdditionalSaveData → readAdditionalSaveData.
        final ServerLevel level = helper.getLevel();
        final Id theme = Id.of("skyseed:gametest/island");
        final IslandSeedEntity a = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
        a.setTheme(theme);
        a.setPreciseTarget(new Vec3(1.5, 2.5, 3.5));
        final CompoundTag tag = new CompoundTag();
        a.addAdditionalSaveData(tag);

        final IslandSeedEntity b = new IslandSeedEntity(ModEntities.ISLAND_SEED.get(), level);
        b.readAdditionalSaveData(tag);
        // Re-serialise b and assert on THAT, not the source `tag`: asserting the precise target on `tag` (written by a)
        // would pass even if readAdditionalSaveData silently dropped it. b only re-emits Precise/TY if its read restored
        // them (it writes TY only when precise is true), so this actually exercises the READ side. (Mirrors the 26.1.2 suite.)
        final CompoundTag tag2 = new CompoundTag();
        b.addAdditionalSaveData(tag2);
        helper.assertTrue(theme.equals(b.getTheme()), "theme did not round-trip through NBT");
        helper.assertTrue(tag2.getBoolean("Precise") && tag2.getDouble("TY") == 2.5, "precise target did not round-trip through read");
        helper.succeed();
    }

    /** True if an entity of {@code cls} is within ~14 blocks of {@code c}. */
    private static boolean near(ServerLevel level, BlockPos c, Class<? extends Entity> cls) {
        return !level.getEntitiesOfClass(cls, new AABB(c).inflate(14)).isEmpty();
    }

    /** Place a single structure template (no rotation) at region-relative (1,1,1); returns its world origin. */
    private static BlockPos place(GameTestHelper helper, String id) {
        final ServerLevel level = helper.getLevel();
        final StructureTemplate tmpl = level.getStructureManager().get(skyseed(id.substring(id.indexOf(':') + 1)))
                .orElseThrow(() -> new IllegalStateException("structure '" + id + "' not found"));
        final BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        tmpl.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS);
        return origin;
    }

    /** True if any block in the [origin, origin+(dx,dy,dz)] box is {@code block}. */
    private static boolean contains(GameTestHelper helper, BlockPos origin, int dx, int dy, int dz, Block block) {
        final ServerLevel level = helper.getLevel();
        for (BlockPos p : BlockPos.betweenClosed(origin, origin.offset(dx, dy, dz))) {
            final BlockState state = level.getBlockState(p);
            if (state.is(block)) {
                return true;
            }
        }
        return false;
    }
}
