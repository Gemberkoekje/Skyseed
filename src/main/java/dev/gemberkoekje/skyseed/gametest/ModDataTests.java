package dev.gemberkoekje.skyseed.gametest;

import com.google.common.collect.Multimap;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.SkyseedVoidChunkGenerator;
import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.GroundEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.OreEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.ThemeOverride;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import dev.gemberkoekje.skyseed.worldgen.theme.TreeEntry;
import dev.gemberkoekje.skyseed.worldgen.theme.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Does what our data says about other mods come true? A name that is wrong, or that a mod changed in an update, gives no
 * error in the game: the ore, flower or block just isn't there. Each run checks the mods it has ({@code -Pwith<Mod>}), in the
 * versions of the modpack.
 */
@GameTestHolder(Skyseed.MODID)
@PrefixGameTestTemplate(false)
public final class ModDataTests {
    /** A tag is written with a {@code #}, or in a loot table as the name of an entry of type {@code minecraft:tag}. */
    private static final Pattern NAME = Pattern.compile("(\"minecraft:tag\",\\s*\"name\":\\s*)?\"(#?)([a-z0-9_.-]+:[a-z0-9_./-]+)\"");
    /** Not worth checking: without these nothing would work at all. */
    private static final Set<String> ALWAYS = Set.of("minecraft", "neoforge", "c", Skyseed.MODID);

    /** Low, usual, high and on a peak. */
    private static final int[] HEIGHTS = {0, 64, 100, 150};
    private static final int SEEDS = 300;

    private ModDataTests() {}

    @GameTest(template = "gametest/region")
    public static void namesOfOtherModsInDataExist(GameTestHelper helper) throws IOException {
        final MinecraftServer server = helper.getLevel().getServer();
        final Set<String> missing = new TreeSet<>();
        for (final String folder : new String[]{"skyseed", "loot_modifiers", "loot_table", "recipe", "tags", "worldgen"}) {
            for (final Map.Entry<ResourceLocation, Resource> file : ours(server, folder, ".json").entrySet()) {
                try (InputStream in = file.getValue().open()) {
                    final Matcher names = NAME.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    while (names.find()) {
                        final ResourceLocation name = ResourceLocation.parse(names.group(3));
                        if (loaded(name) && !exists(server, name, names.group(1) != null || !names.group(2).isEmpty())) {
                            missing.add(name + " (" + file.getKey().getPath() + ")");
                        }
                    }
                }
            }
        }
        report(helper, missing);
    }

    @GameTest(template = "gametest/region")
    public static void blocksOfOtherModsInStructuresExist(GameTestHelper helper) throws IOException {
        final Set<String> missing = new TreeSet<>();
        for (final Map.Entry<ResourceLocation, Resource> file : ours(helper.getLevel().getServer(), "structure", ".nbt").entrySet()) {
            try (InputStream in = file.getValue().open()) {
                final CompoundTag structure = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
                for (final Tag tag : structure.getList("palette", Tag.TAG_COMPOUND)) {
                    final CompoundTag state = (CompoundTag) tag;
                    final ResourceLocation name = ResourceLocation.parse(state.getString("Name"));
                    if (loaded(name)) {
                        final String wrong = wrong(name, state.getCompound("Properties"));
                        if (!wrong.isEmpty()) {
                            missing.add(wrong + " (" + file.getKey().getPath() + ")");
                        }
                    }
                }
            }
        }
        report(helper, missing);
    }

    /**
     * Every ore a theme override adds can be found in islands of every height, not only at the usual one. A theme's bands for
     * heights and biomes replace its ore list, so an override has to repeat its ores in each of them.
     */
    @GameTest(template = "gametest/region")
    public static void oresOfOtherModsGrowAtEveryHeight(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> missing = new TreeSet<>();
        for (final ThemeOverride override : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME_OVERRIDE)) {
            final Set<String> mods = override.patch().ores().stream().map(OreEntry::block)
                    .filter(ore -> loaded(ResourceLocation.parse(ore.value()))).map(Id::namespace).collect(Collectors.toSet());
            if (mods.isEmpty()) {
                continue;
            }
            final IslandTheme theme = Themes.resolve(level.registryAccess(), override.target());
            for (final int height : HEIGHTS) {
                missingOres(level, override.target() + " at height " + height, theme, usualBiome(level, theme), height, mods, missing);
            }
            for (final BiomeOverride band : override.patch().biomeOverrides()) {
                if (band.ores().isPresent() && !band.biomes().isEmpty() && !band.biomes().getFirst().startsWith("#")) {
                    final Holder<Biome> biome = Lookup.biomeHolder(level.registryAccess(), Id.of(band.biomes().getFirst()));
                    if (biome != null) {
                        missingOres(level, override.target() + " in " + band.biomes().getFirst(), theme, biome, 64, mods, missing);
                    }
                }
            }
        }
        report(helper, missing);
    }

    /**
     * Every plant and every kind of ground that a theme override names comes on its island, and stands where it can stay. A flower that
     * can't live on the ground of its island is left out when the island lands, and nothing says so.
     */
    @GameTest(template = "gametest/region")
    public static void plantsOfOtherModsCanStay(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> missing = new TreeSet<>();
        for (final ThemeOverride override : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME_OVERRIDE)) {
            final IslandTheme theme = Themes.resolve(level.registryAccess(), override.target());
            final Set<String> anywhere = new TreeSet<>();
            override.patch().variants().forEach(variant -> plants(variant, anywhere));
            override.patch().pond().ifPresent(pond -> plants(pond.plants(), anywhere));
            missingPlants(helper, override.target().value(), theme, usualBiome(level, theme), 64, anywhere, missing);
            for (final BiomeOverride band : override.patch().biomeOverrides()) {
                final Set<String> here = new TreeSet<>();
                Stream.of(band.surface(), band.fill(), band.core()).flatMap(Optional::stream).forEach(block -> here.add(block.value()));
                band.fillBands().ifPresent(blocks -> blocks.forEach(block -> here.add(block.value())));
                band.surfaceScatter().ifPresent(blocks -> plants(blocks, here));
                band.variants().ifPresent(variants -> variants.forEach(variant -> plants(variant, here)));
                band.pond().ifPresent(pond -> plants(pond.plants(), here));
                final String dimension = band.dimension().orElse(Level.OVERWORLD.location().toString());
                final int height = band.minY().or(band::maxY).orElse(64);
                for (final Holder<Biome> biome : biomes(level, theme, band, height, dimension)) {
                    if (IslandGenerator.formValidFor(theme, biome, height, dimension)) {
                        missingPlants(helper, override.target() + " in " + biome.unwrapKey().orElseThrow().location(), theme, biome, height, here, missing);
                    }
                }
            }
        }
        report(helper, missing);
    }

    /** Every tree of another mod that a theme override names can grow on the ground of its island, on a patch as small as ours may be. */
    @GameTest(template = "gametest/region")
    public static void treesOfOtherModsCanGrow(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Set<String> missing = new TreeSet<>();
        final Set<String> done = new TreeSet<>();
        for (final ThemeOverride override : Lookup.registry(level.registryAccess(), SkyseedRegistries.THEME_OVERRIDE)) {
            final Id ground = Themes.resolve(level.registryAccess(), override.target()).palette().surface();
            override.patch().variants().forEach(variant -> growTrees(helper, override.target().value(), variant, ground, done, missing));
            override.patch().biomeOverrides().forEach(band -> band.variants().ifPresent(variants -> variants.forEach(variant ->
                    growTrees(helper, override.target() + " in " + band.biomes(), variant, band.surface().orElse(ground), done, missing))));
        }
        report(helper, missing);
    }

    private static void growTrees(GameTestHelper helper, String where, Variant variant, Id ground, Set<String> done, Set<String> missing) {
        final ServerLevel level = helper.getLevel();
        final Block soil = Lookup.block(variant.surfaceOverride().orElse(ground));
        for (final TreeEntry tree : variant.decoration().trees()) {
            final String name = tree.feature().value();
            if (!loaded(ResourceLocation.parse(name)) || !done.add(name + Lookup.blockId(soil))) {
                continue;
            }
            // Far from the other tests, and each tree in chunks of its own: some are wider than the ground of a test.
            final ChunkPos chunk = new ChunkPos(new ChunkPos(helper.absolutePos(BlockPos.ZERO)).x + 2000 + done.size() * 4, 2000);
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    level.getChunk(chunk.x + x, chunk.z + z);
                }
            }
            final BlockPos middle = new BlockPos(chunk.getMiddleBlockX(), 100, chunk.getMiddleBlockZ());
            BlockPos.betweenClosed(middle.offset(-4, -3, -4), middle.offset(4, 0, 4)).forEach(pos -> level.setBlock(pos,
                    (pos.getY() == 100 ? soil : Blocks.DIRT).defaultBlockState(), Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS));
            final var feature = Lookup.configuredFeature(level.registryAccess(), tree.feature()).orElseThrow();
            boolean grew = false;
            for (long seed = 1; seed <= 50 && !grew; seed++) {
                grew = feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), middle.above());
            }
            if (!grew) {
                missing.add(name + " doesn't grow on " + Lookup.blockId(soil) + " (" + where + ")");
            }
        }
    }

    /** The biomes a band names, and for a tag the first one in it that has no band of its own. */
    private static List<Holder<Biome>> biomes(ServerLevel level, IslandTheme theme, BiomeOverride band, int height, String dimension) {
        final List<Holder<Biome>> all = new ArrayList<>();
        for (final String name : band.biomes()) {
            if (name.startsWith("#")) {
                level.registryAccess().registryOrThrow(Registries.BIOME)
                        .getTag(TagKey.create(Registries.BIOME, ResourceLocation.parse(name.substring(1))))
                        .flatMap(tag -> tag.stream().filter(biome -> theme.biomeOverrides().stream()
                                .filter(other -> other.matches(biome, height, dimension)).findFirst()
                                .filter(other -> other.biomes().contains(name)).isPresent()).findFirst())
                        .ifPresent(all::add);
            } else if (Lookup.biomeHolder(level.registryAccess(), Id.of(name)) != null) {
                all.add(Lookup.biomeHolder(level.registryAccess(), Id.of(name)));
            }
        }
        if (band.biomes().isEmpty()) {
            all.add(Lookup.biomeHolder(level.registryAccess(), Id.of(dimension.equals(Level.END.location().toString()) ? "minecraft:end_highlands"
                    : dimension.equals(Level.NETHER.location().toString()) ? "minecraft:nether_wastes" : "minecraft:plains")));
        }
        return all;
    }

    private static void plants(Variant variant, Set<String> out) {
        Stream.of(variant.surfaceOverride(), variant.fillOverride(), variant.coreOverride()).flatMap(Optional::stream)
                .forEach(block -> out.add(block.value()));
        plants(variant.decoration().ground(), out);
        plants(variant.decoration().underside(), out);
    }

    private static void plants(List<GroundEntry> entries, Set<String> out) {
        entries.forEach(entry -> out.add(entry.block().value()));
    }

    /** Plans islands until each of the {@code wanted} blocks of a loaded mod has stood somewhere it can stay. */
    private static void missingPlants(GameTestHelper helper, String where, IslandTheme theme, Holder<Biome> biome, int height,
                                      Set<String> wanted, Set<String> missing) {
        wanted.removeIf(block -> !loaded(ResourceLocation.parse(block)));
        final Set<String> nowhereToStay = new TreeSet<>();
        final ServerLevel level = helper.getLevel();
        final BlockPos here = helper.absolutePos(new BlockPos(2, 3, 2));
        for (long seed = 1; seed <= SEEDS && !wanted.isEmpty(); seed++) {
            final Map<BlockPos, BlockState> island = new HashMap<>();
            IslandGenerator.planIsland(in(level, dimensionOf(biome)), new BlockPos(0, height, 0), theme, biome, RandomSource.create(seed)).blocks()
                    .forEach(placed -> island.put(placed.pos(), placed.state()));
            for (final Map.Entry<BlockPos, BlockState> placed : island.entrySet()) {
                final String block = Lookup.blockId(placed.getValue().getBlock());
                if (placed.getValue().is(BlockTags.SAND) && placed.getValue().getBlock() instanceof Fallable
                        && !island.containsKey(placed.getKey().below())) {
                    missing.add(block + " falls off the island (" + where + ")");
                }
                if (wanted.contains(block)) {
                    for (int y = -1; y <= 1; y++) {
                        level.setBlock(here.above(y), island.getOrDefault(placed.getKey().above(y), Blocks.AIR.defaultBlockState()),
                                Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS);
                    }
                    if (placed.getValue().canSurvive(level, here)) {
                        wanted.remove(block);
                    } else {
                        nowhereToStay.add(block);
                    }
                }
            }
        }
        wanted.forEach(block -> missing.add(block + (nowhereToStay.contains(block) ? " can't stay where it is (" : " never comes (") + where + ")"));
    }

    /**
     * A Soul Jar takes twelve soulstone, and every seed of a mob starts with one. Our islands are the only place that has any, so each of
     * them has enough for a jar.
     */
    @GameTest(template = "gametest/region")
    public static void aNetherSoulIslandIsEnoughForASoulJar(GameTestHelper helper) {
        if (!ModList.get().isLoaded("mysticalagriculture")) {
            helper.succeed();
            return;
        }
        final ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        final Holder<Biome> biome = Lookup.biomeHolder(nether.registryAccess(), Id.of("minecraft:soul_sand_valley"));
        for (final String size : new String[]{"skyseed:nether_soul", "skyseed:nether_soul_large"}) {
            final IslandTheme theme = Themes.resolve(nether.registryAccess(), Id.of(size));
            final IntSummaryStatistics found = LongStream.rangeClosed(1, SEEDS).mapToInt(seed -> (int) IslandGenerator
                    .planIsland(nether, new BlockPos(0, 64, 0), theme, biome, RandomSource.create(seed)).blocks().stream()
                    .filter(placed -> "mysticalagriculture:soulstone".equals(Lookup.blockId(placed.state().getBlock()))).count()).summaryStatistics();
            Skyseed.LOGGER.info("[skyseed] soulstone in {} islands of {}: {}", SEEDS, size, found);
            helper.assertTrue(found.getMin() >= 12, "an island of " + size + " has only " + found.getMin() + " soulstone, and a Soul Jar takes 12");
        }
        helper.succeed();
    }

    private static void missingOres(ServerLevel level, String where, IslandTheme theme, Holder<Biome> biome, int height, Set<String> mods,
                                    Set<String> missing) {
        final String dimension = dimensionOf(biome);
        if (!IslandGenerator.formValidFor(theme, biome, height, dimension)) {
            return;
        }
        final ServerLevel in = in(level, dimension);
        final List<OreEntry> ores = theme.biomeOverrides().stream().filter(band -> band.matches(biome, height, dimension)).findFirst()
                .flatMap(BiomeOverride::ores).orElse(theme.ores());
        final Set<String> wanted = ores.stream().map(ore -> ore.block().value())
                .filter(ore -> mods.contains(ResourceLocation.parse(ore).getNamespace())).collect(Collectors.toCollection(TreeSet::new));
        mods.stream().filter(mod -> wanted.stream().noneMatch(ore -> ore.startsWith(mod + ":")))
                .forEach(mod -> missing.add("any ore of " + mod + " (" + where + ")"));
        for (long seed = 1; seed <= SEEDS && !wanted.isEmpty(); seed++) {
            for (final IslandPlan.BlockPlacement placed
                    : IslandGenerator.planIsland(in, new BlockPos(0, height, 0), theme, biome, RandomSource.create(seed)).blocks()) {
                wanted.remove(Lookup.blockId(placed.state().getBlock()));
            }
        }
        wanted.forEach(ore -> missing.add(ore + " (" + where + ", in " + SEEDS + " islands)"));
    }

    private static String dimensionOf(Holder<Biome> biome) {
        return (biome.is(BiomeTags.IS_NETHER) ? Level.NETHER : biome.is(BiomeTags.IS_END) ? Level.END : Level.OVERWORLD).location().toString();
    }

    private static ServerLevel in(ServerLevel level, String dimension) {
        return level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dimension)));
    }

    private static Holder<Biome> usualBiome(ServerLevel level, IslandTheme theme) {
        return Lookup.biomeHolder(level.registryAccess(), Id.of(theme.baseValidIn(Level.OVERWORLD.location().toString()) ? "minecraft:plains"
                : theme.baseValidIn(Level.NETHER.location().toString()) ? "minecraft:nether_wastes" : "minecraft:end_highlands"));
    }

    /** An Excavator digs up veins that Immersive Engineering notes down while the world is made, in the step our void skips. */
    @GameTest(template = "gametest/region")
    public static void theVoidHasVeinsForAnExcavator(GameTestHelper helper) throws ReflectiveOperationException {
        final ServerLevel level = helper.getLevel();
        final ChunkGenerator generator = new SkyseedVoidChunkGenerator(level.getChunkSource().getGenerator().getBiomeSource(),
                level.registryAccess().registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD), true);
        // Every test run stands on another spot. A fixed one would have its veins already if the world was used before.
        final ChunkPos here = new ChunkPos(helper.absolutePos(BlockPos.ZERO));
        final int before = veins();
        for (int x = 0; x < 48; x++) {
            for (int z = 0; z < 48; z++) {
                final ProtoChunk chunk = new ProtoChunk(new ChunkPos(here.x + 1000 + x, here.z + 1000 + z), UpgradeData.EMPTY, level,
                        level.registryAccess().registryOrThrow(Registries.BIOME), null);
                generator.applyBiomeDecoration(level, chunk, level.structureManager());
            }
        }
        helper.assertTrue(veins() > before == ModList.get().isLoaded("immersiveengineering"), "an Excavator would find nothing in the void");
        helper.succeed();
    }

    private static int veins() throws ReflectiveOperationException {
        if (!ModList.get().isLoaded("immersiveengineering")) {
            return 0;
        }
        final Object veins = Class.forName("blusunrize.immersiveengineering.api.excavator.ExcavatorHandler").getMethod("getMineralVeinList").invoke(null);
        return ((Multimap<?, ?>) veins).size();
    }

    private static void report(GameTestHelper helper, Set<String> missing) {
        missing.forEach(line -> Skyseed.LOGGER.error("[skyseed] missing from another mod: {}", line));
        helper.assertTrue(missing.isEmpty(), missing.size() + " things our data names aren't there: " + missing);
        helper.succeed();
    }

    private static Map<ResourceLocation, Resource> ours(MinecraftServer server, String folder, String extension) {
        return server.getResourceManager().listResources(folder,
                file -> file.getNamespace().equals(Skyseed.MODID) && file.getPath().endsWith(extension));
    }

    private static boolean loaded(ResourceLocation name) {
        return !ALWAYS.contains(name.getNamespace()) && ModList.get().isLoaded(name.getNamespace());
    }

    private static boolean exists(MinecraftServer server, ResourceLocation name, boolean tag) {
        if (tag) {
            return server.registryAccess().registries().anyMatch(r -> r.value().getTagNames().anyMatch(t -> t.location().equals(name)));
        }
        return server.registryAccess().registries().anyMatch(r -> r.value().containsKey(name))
                || server.reloadableRegistries().getKeys(Registries.LOOT_TABLE).contains(name)
                || server.getStructureManager().get(name).isPresent();
    }

    /** The block, or the property or value it doesn't have. A property that is off doesn't count: it belongs to the vanilla
     *  block that stands in for this one in our code, and the game leaves it out. */
    private static String wrong(ResourceLocation name, CompoundTag properties) {
        if (!BuiltInRegistries.BLOCK.containsKey(name)) {
            return name.toString();
        }
        final Block block = BuiltInRegistries.BLOCK.get(name);
        for (final String key : properties.getAllKeys()) {
            final Property<?> property = block.getStateDefinition().getProperty(key);
            if (property == null ? !properties.getString(key).equals("false") : property.getValue(properties.getString(key)).isEmpty()) {
                return name + "[" + key + "=" + properties.getString(key) + "]";
            }
        }
        return "";
    }
}
