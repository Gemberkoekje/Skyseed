package dev.gemberkoekje.skyseed.debugmenu;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.Optional;

/**
 * What a debug seed was told to grow, kept on the item. An empty string means "not chosen": the biome is then the one
 * the seed is thrown in, the building the normal chance, and the height the real one. Something else to choose is another
 * field here with an empty string as its default; seeds that were told what to grow before that keep their choice.
 *
 * @param theme the island and its size, as a {@code skyseed:theme} id
 * @param biome the biome the island grows as
 * @param building the jigsaw pool of the rare building, {@link #NO_BUILDING} or {@link #WATERFALL}. The pool names a
 *                 building better than its place in the theme's list does: that place moves with the installed mods
 * @param height the code of a {@link HeightBand}
 * @param find the id of something small to find on it, or {@link #NO_FIND}
 * @param shape the code of an {@link IslandShape}. One of its own goes together with no building
 */
public record DebugChoice(Id theme, String biome, String building, String height, String find, String shape) {
    /** The {@code building} for an island without its rare building. */
    public static final String NO_BUILDING = "none";
    /** The {@code building} for a ladder island whose shaft is a waterfall. */
    public static final String WATERFALL = "waterfall";
    /** The {@code find} for an island with nothing to find. */
    public static final String NO_FIND = DebugForce.NO_FIND;

    /** What a seed grows that nobody chose anything for. */
    public static final DebugChoice DEFAULT = new DebugChoice(Id.of("skyseed:forest"), "", "", "");

    public static final Codec<DebugChoice> CODEC = RecordCodecBuilder.create(i -> i.group(
            Id.CODEC.fieldOf("island").forGetter(DebugChoice::theme),
            Codec.STRING.optionalFieldOf("biome", "").forGetter(DebugChoice::biome),
            Codec.STRING.optionalFieldOf("building", "").forGetter(DebugChoice::building),
            Codec.STRING.optionalFieldOf("height", "").forGetter(DebugChoice::height),
            Codec.STRING.optionalFieldOf("find", "").forGetter(DebugChoice::find),
            Codec.STRING.optionalFieldOf("shape", "").forGetter(DebugChoice::shape)
    ).apply(i, DebugChoice::new));

    /** A choice with whatever there is to find. */
    public DebugChoice(Id theme, String biome, String building, String height) {
        this(theme, biome, building, height, "");
    }

    /** A choice with whatever shape comes. */
    public DebugChoice(Id theme, String biome, String building, String height, String find) {
        this(theme, biome, building, height, find, "");
    }

    /** Sent the way it is saved, so that another choice only has to be added to {@link #CODEC}. */
    public static final StreamCodec<ByteBuf, DebugChoice> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    /**
     * Check this choice against what the server has, and turn it into what the generator is told. A player's game sends
     * the choice, so nothing in it is taken for granted.
     *
     * @return empty if the island, biome, building, height, find or shape isn't there (any more)
     */
    public Optional<DebugForce> force(RegistryAccess access) {
        final IslandTheme island = DebugIslands.inMenu(theme) ? Themes.resolve(access, theme) : null;
        if (island == null || !biome.isEmpty() && Lookup.biomeHolder(access, Id.of(biome)) == null) {
            return Optional.empty();
        }
        final Optional<Integer> y = height.isEmpty() ? Optional.of(DebugForce.REAL_HEIGHT)
                : HeightBand.of(island.biomeOverrides()).stream().filter(h -> h.code().equals(height)).map(HeightBand::y).findFirst();
        if (y.isEmpty() || !find.isEmpty() && !find.equals(NO_FIND) && !Finds.exists(access, Id.of(find))
                || !shape.isEmpty() && !IslandShape.of(shape).code().equals(shape)) {
            return Optional.empty();
        }
        // An island with a shape of its own has no building, so whoever asks for the shape doesn't want one by chance either.
        final int byChance = shape.isEmpty() || shape.equals(IslandShape.ORDINARY.code()) ? DebugForce.BY_CHANCE : DebugForce.NO_BUILDING;
        final Optional<DebugForce> force = switch (building) {
            case "" -> Optional.of(new DebugForce(byChance, false, y.get(), find));
            case NO_BUILDING -> Optional.of(new DebugForce(DebugForce.NO_BUILDING, false, y.get(), find));
            case WATERFALL -> island.ladderShaft().map(shaft -> new DebugForce(DebugForce.BY_CHANCE, true, y.get(), find));
            default -> rareIndex(access, island).map(index -> new DebugForce(index, false, y.get(), find));
        };
        return force.map(it -> it.withShape(shape.isEmpty() ? DebugForce.SHAPE_BY_CHANCE : shape));
    }

    private Optional<Integer> rareIndex(RegistryAccess access, IslandTheme island) {
        final List<RareStructure> rares = island.rareStructures();
        for (int i = 0; i < rares.size(); i++) {
            final RareStructure rare = rares.get(i);
            if (rare.jigsaw().pool().value().equals(building)) {
                return rare.requiresPresent() && Lookup.hasTemplatePool(access, rare.jigsaw().pool()) ? Optional.of(i) : Optional.empty();
            }
        }
        return Optional.empty();
    }
}
