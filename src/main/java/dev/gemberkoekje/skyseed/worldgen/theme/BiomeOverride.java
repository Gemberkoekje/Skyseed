package dev.gemberkoekje.skyseed.worldgen.theme;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A conditional tweak applied on top of a theme's base config when a seed germinates somewhere that
 * matches. A match requires the biome to be in {@code biomes} (empty = any biome) AND the germination
 * Y to be within {@code min_y}..{@code max_y} (each optional) AND, when {@code dimension} is set, the
 * germination dimension to equal it (e.g. {@code minecraft:the_nether} — this is how an overworld seed
 * adapts to its Nether form). Every other field is optional and, when present, replaces
 * the base theme's corresponding field for that island — including {@code jigsaw}, which swaps the whole
 * jigsaw build (a desert biome can thus get its own sand/sandstone trade-post pool). First matching override wins.
 */
public record BiomeOverride(
        List<String> biomes,
        Optional<Integer> minY,
        Optional<Integer> maxY,
        Optional<Float> snow,
        Optional<Id> surface,
        Optional<Id> fill,
        Optional<Id> core,
        Optional<Integer> fillDepth,
        Optional<List<GroundEntry>> surfaceScatter,
        Optional<Shape> shape,
        Optional<List<OreEntry>> ores,
        Optional<List<Variant>> variants,
        Optional<Pond> pond,
        Optional<Integer> waterfalls,
        Optional<List<MobEntry>> mobs,
        Optional<String> dimension,
        Optional<List<Id>> fillBands,
        Optional<JigsawConfig> jigsaw) {

    /** {@code min_y}/{@code max_y}/{@code snow} folded into one codec slot (still separate top-level JSON keys) so the
     *  record codec stays within RecordCodecBuilder's 16-field group limit while keeping the {@code jigsaw} override.
     *  {@code snow}, when set, overrides this island's per-column snow-cap chance 0–1 (see {@link Palette#snow()}). */
    private record Scalars(Optional<Integer> minY, Optional<Integer> maxY, Optional<Float> snow) {
        static final MapCodec<Scalars> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.optionalFieldOf("min_y").forGetter(Scalars::minY),
                Codec.INT.optionalFieldOf("max_y").forGetter(Scalars::maxY),
                Codec.FLOAT.optionalFieldOf("snow").forGetter(Scalars::snow)
        ).apply(i, Scalars::new));
    }

    public static final Codec<BiomeOverride> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.listOf().optionalFieldOf("biomes", List.of()).forGetter(BiomeOverride::biomes),
            Scalars.CODEC.forGetter(o -> new Scalars(o.minY(), o.maxY(), o.snow())),
            Id.CODEC.optionalFieldOf("surface").forGetter(BiomeOverride::surface),
            Id.CODEC.optionalFieldOf("fill").forGetter(BiomeOverride::fill),
            Id.CODEC.optionalFieldOf("core").forGetter(BiomeOverride::core),
            Codec.INT.optionalFieldOf("fill_depth").forGetter(BiomeOverride::fillDepth),
            GroundEntry.CODEC.listOf().optionalFieldOf("surface_scatter").forGetter(BiomeOverride::surfaceScatter),
            Shape.CODEC.optionalFieldOf("shape").forGetter(BiomeOverride::shape),
            OreEntry.CODEC.listOf().optionalFieldOf("ores").forGetter(BiomeOverride::ores),
            Variant.CODEC.listOf().optionalFieldOf("variants").forGetter(BiomeOverride::variants),
            Pond.CODEC.optionalFieldOf("pond").forGetter(BiomeOverride::pond),
            Codec.INT.optionalFieldOf("waterfalls").forGetter(BiomeOverride::waterfalls),
            MobEntry.CODEC.listOf().optionalFieldOf("mobs").forGetter(BiomeOverride::mobs),
            Codec.STRING.optionalFieldOf("dimension").forGetter(BiomeOverride::dimension),
            Id.CODEC.listOf().optionalFieldOf("fill_bands").forGetter(BiomeOverride::fillBands),
            JigsawConfig.CODEC.optionalFieldOf("jigsaw").forGetter(BiomeOverride::jigsaw)
    ).apply(i, (biomes, sc, surface, fill, core, fillDepth, surfaceScatter, shape, ores, variants, pond,
                waterfalls, mobs, dimension, fillBands, jigsaw) ->
            new BiomeOverride(biomes, sc.minY(), sc.maxY(), sc.snow(), surface, fill, core, fillDepth, surfaceScatter,
                    shape, ores, variants, pond, waterfalls, mobs, dimension, fillBands, jigsaw)));

    /** True if {@code dim} (when dimension is set), {@code biome} (when biomes is set) and {@code y} (when a range is set) all match. */
    public boolean matches(Holder<Biome> biome, int y, String dim) {
        if (dimension.isPresent() && (dim == null || !dimension.get().equals(dim))) {
            return false;
        }
        if (!biomes.isEmpty() && !matchesBiome(biome)) {
            return false;
        }
        if (minY.isPresent() && y < minY.get()) {
            return false;
        }
        return maxY.isEmpty() || y <= maxY.get();
    }

    private boolean matchesBiome(Holder<Biome> biome) {
        for (String entry : biomes) {
            if (Lookup.biomeMatches(biome, entry)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True if this (base) band can <b>absorb</b> {@code patch} — i.e. {@link ThemeOverride.Patch#mergeBands} should merge
     * the patch's content into this band rather than prepend it as a standalone band. Requires the same
     * {@code minY}/{@code maxY}/{@code dimension}, and this band's {@code biomes} to be a <b>superset</b> of the patch's
     * (⊇) — <em>not</em> an exact match. Superset is deliberate: a third-party {@code theme_override} injects its ore by
     * listing the ordinary vanilla biomes for a band and <em>cannot know</em> that our base band also folds in a
     * mod-specific biome (e.g. {@code biomeswevegone:howling_peaks} in the snowy Rocky band). Under exact-match such a
     * patch would prepend, and — being ore-only — its {@code ores} list would then REPLACE the base ores for those
     * biomes, so the island loses its base ore set entirely. Subset-absorb lets the patch merge without
     * the author mirroring our internal biome additions. An empty {@code biomes} ("any biome") only pairs with an
     * equally-empty band, so a Y-only band never swallows a biome-scoped patch and vice-versa. The one exception is a band
     * with a height <em>and</em> biomes (the Deep Dark form of the deep band): that one takes a patch for its height as well,
     * or the ores of other mods would be missing there.
     */
    public boolean canAbsorb(BiomeOverride patch) {
        if (!minY.equals(patch.minY) || !maxY.equals(patch.maxY) || !dimension.equals(patch.dimension)) {
            return false;
        }
        // An "any biome" patch (empty list) merges only with an equally-empty base band — never into a biome-scoped one,
        // unless both are about the same height.
        return patch.biomes.isEmpty() ? biomes.isEmpty() || minY.isPresent() || maxY.isPresent() : biomes.containsAll(patch.biomes);
    }

    /**
     * Merge {@code patch}'s content onto this band, keeping this band's selector: list fields (ores / variants / mobs /
     * surface_scatter / fill_bands) <b>append</b>, present scalar fields <b>replace</b>. Lets a theme-override inject
     * e.g. deepslate zinc into an existing deep ({@code max_y: 8}) band.
     */
    public BiomeOverride mergedWith(BiomeOverride patch) {
        return new BiomeOverride(
                biomes, minY, maxY,
                patch.snow.isPresent() ? patch.snow : snow,
                patch.surface.isPresent() ? patch.surface : surface,
                patch.fill.isPresent() ? patch.fill : fill,
                patch.core.isPresent() ? patch.core : core,
                patch.fillDepth.isPresent() ? patch.fillDepth : fillDepth,
                concat(surfaceScatter, patch.surfaceScatter),
                patch.shape.isPresent() ? patch.shape : shape,
                concat(ores, patch.ores),
                concat(variants, patch.variants),
                patch.pond.isPresent() ? patch.pond : pond,
                patch.waterfalls.isPresent() ? patch.waterfalls : waterfalls,
                concat(mobs, patch.mobs),
                dimension,
                concat(fillBands, patch.fillBands),
                patch.jigsaw.isPresent() ? patch.jigsaw : jigsaw);
    }

    /** Append optional list {@code b} onto {@code a}; returns the populated side untouched when the other is empty. */
    private static <T> Optional<List<T>> concat(Optional<List<T>> a, Optional<List<T>> b) {
        if (b.isEmpty() || b.get().isEmpty()) {
            return a;
        }
        if (a.isEmpty() || a.get().isEmpty()) {
            return b;
        }
        return Optional.of(Stream.concat(a.get().stream(), b.get().stream()).toList());
    }
}
