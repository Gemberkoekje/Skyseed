package dev.gemberkoekje.skyseed.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

/**
 * Which way a bridge island runs, and how far. It follows from the throw and not from the place, so it is kept with an island that
 * is still growing.
 *
 * @param angle  the way the player looked, from 0 to 360 as the game counts: 0 is south, 90 is west
 * @param length how many blocks there is room for, or {@link #WHOLE}
 * @param climb  how much higher the land at the end is than where it begins, or less than nothing if that lies lower
 */
public record Course(float angle, int length, int climb) {
    /** The {@code length} of a bridge that nothing stands in the way of. */
    public static final int WHOLE = 0;
    /** The {@code angle} when nobody looked anywhere. */
    public static final float UNKNOWN = -1f;
    public static final Course NONE = new Course(UNKNOWN, WHOLE);

    public static final Codec<Course> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("Angle", UNKNOWN).forGetter(Course::angle),
            Codec.INT.optionalFieldOf("Length", WHOLE).forGetter(Course::length),
            Codec.INT.optionalFieldOf("Climb", 0).forGetter(Course::climb)
    ).apply(i, Course::new));

    /** A level one. */
    public Course(float angle, int length) {
        this(angle, length, 0);
    }

    /** The angle of somebody who looks this way. */
    public static float angleOf(float yaw) {
        return Mth.positiveModulo(yaw, 360f);
    }

    public boolean isKnown() {
        return angle >= 0;
    }

    /** How far east one comes with every block along the bridge. */
    double east() {
        return -Math.sin(Math.toRadians(angle));
    }

    /** How far south one comes with every block along the bridge. */
    double south() {
        return Math.cos(Math.toRadians(angle));
    }

    /** How far along the course this is from where it starts. */
    public double along(int dx, int dz) {
        return dx * east() + dz * south();
    }

    /** How far beside the course this is: more than nothing on the one side, less on the other. */
    public double aside(int dx, int dz) {
        return dz * east() - dx * south();
    }
}
