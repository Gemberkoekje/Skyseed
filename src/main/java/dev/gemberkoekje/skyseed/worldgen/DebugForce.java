package dev.gemberkoekje.skyseed.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.worldgen.shape.IslandShape;

/**
 * Debug-seed forcing flags threaded into island generation so a debug seed can pin an otherwise chance-based
 * variant: {@code rareIndex} &ge; 0 forces the rare structure at that index into the theme's {@code rare_structures}
 * (bypassing the chance roll) and {@link #NO_BUILDING} keeps every rare structure away, {@code waterfall} forces the
 * ladder shaft's water-column variant ({@code ladder_shaft.waterfall_chance}), {@code height} has the island planned
 * as if it grew at that Y, and {@code find} is the id of what there is to find on it, {@link #NO_FIND} or empty for whatever
 * comes. {@code rareBuildings} is not a debug flag but the player's setting: how often a rare structure comes, compared with
 * the theme's own chance. It is in here because an island that is still growing after a crash is planned again, and has to come
 * out the same even if the setting was changed in between.
 * {@code shape} is the code of an {@link IslandShape}, or {@link #SHAPE_BY_CHANCE} for every seed that a player throws. Unlike the
 * others it is the ordinary shape if nobody says anything, because that is what an island has that was saved before there were
 * shapes. Once an island is planned its shape is in here too, see {@link PendingIsland#of}.
 * {@link #NONE} forces nothing, and grows an ordinary island. Add a field here for each new
 * chance-based variant the debug scan ({@link dev.gemberkoekje.skyseed.registry.ThemeScanner}) learns to cover.
 */
public record DebugForce(int rareIndex, boolean waterfall, int height, String find, float rareBuildings, String shape,
                         Course course) {
    /** The {@code rareIndex} for the ordinary chance roll. */
    public static final int BY_CHANCE = -1;
    /** The {@code rareIndex} for an island without its chance-based building (or waterfall). */
    public static final int NO_BUILDING = -2;
    /** The {@code height} for an island that goes by the height it grows at. */
    public static final int REAL_HEIGHT = Integer.MIN_VALUE;

    /** The {@code find} for an island with nothing to find. */
    public static final String NO_FIND = "none";
    /** The {@code rareBuildings} for the theme's own chance. */
    public static final float NORMAL_CHANCE = 1f;
    /** The {@code shape} for whatever comes. */
    public static final String SHAPE_BY_CHANCE = "";

    public static final DebugForce NONE = new DebugForce(BY_CHANCE, false);

    /** How this is saved with an island that is still growing. A new field needs a default, for the islands saved before it. */
    public static final MapCodec<DebugForce> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.optionalFieldOf("ForcedRare", BY_CHANCE).forGetter(DebugForce::rareIndex),
            Codec.BOOL.optionalFieldOf("ForcedWaterfall", false).forGetter(DebugForce::waterfall),
            Codec.INT.optionalFieldOf("ForcedHeight", REAL_HEIGHT).forGetter(DebugForce::height),
            Codec.STRING.optionalFieldOf("ForcedFind", "").forGetter(DebugForce::find),
            Codec.FLOAT.optionalFieldOf("RareBuildings", NORMAL_CHANCE).forGetter(DebugForce::rareBuildings),
            Codec.STRING.optionalFieldOf("Shape", IslandShape.ORDINARY.code()).forGetter(DebugForce::shape),
            Course.CODEC.optionalFieldOf("Course", Course.NONE).forGetter(DebugForce::course)
    ).apply(i, DebugForce::new));

    /** All but the way a bridge runs. */
    public DebugForce(int rareIndex, boolean waterfall, int height, String find, float rareBuildings, String shape) {
        this(rareIndex, waterfall, height, find, rareBuildings, shape, Course.NONE);
    }

    /** Force a rare structure, the waterfall, a height and/or a find, with the theme's own chances and an ordinary shape. */
    public DebugForce(int rareIndex, boolean waterfall, int height, String find) {
        this(rareIndex, waterfall, height, find, NORMAL_CHANCE, IslandShape.ORDINARY.code());
    }

    /** Force a rare structure, the waterfall and/or a height, with whatever there is to find. */
    public DebugForce(int rareIndex, boolean waterfall, int height) {
        this(rareIndex, waterfall, height, "");
    }

    /** Force a rare structure and/or the waterfall, at the height the island grows at. */
    public DebugForce(int rareIndex, boolean waterfall) {
        this(rareIndex, waterfall, REAL_HEIGHT);
    }

    /** Force the rare structure at {@code index} (and nothing else). */
    public static DebugForce rare(int index) {
        return new DebugForce(index, false);
    }

    /** The same, but with the rare structure at {@code index}, or {@link #BY_CHANCE}. */
    public DebugForce withRare(int index) {
        return new DebugForce(index, waterfall, height, find, rareBuildings, shape, course);
    }

    /** The same, but with rare structures {@code rareBuildings} times as often. */
    public DebugForce withRareBuildings(float rareBuildings) {
        return new DebugForce(rareIndex, waterfall, height, find, rareBuildings, shape, course);
    }

    /** The same, but with the shape with this code, or {@link #SHAPE_BY_CHANCE}. */
    public DebugForce withShape(String shape) {
        return new DebugForce(rareIndex, waterfall, height, find, rareBuildings, shape, course);
    }

    /** The same, but for a bridge that runs this way. Not something a debug seed asks for: it is the way the player looked. */
    public DebugForce withCourse(Course course) {
        return new DebugForce(rareIndex, waterfall, height, find, rareBuildings, shape, course);
    }

    /** What the player's setting makes of the theme's own {@code chance}. A certainty isn't luck, so that stays one. */
    public float rareChance(float chance) {
        return chance >= 1f ? chance : chance * rareBuildings;
    }

    /** The Y the theme's height bands are read at, for an island that grows at {@code y}. */
    public int heightAt(int y) {
        return height == REAL_HEIGHT ? y : height;
    }
}
