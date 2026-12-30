package dev.gemberkoekje.skyseed.worldgen.shape;

import java.util.Arrays;
import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * The shapes an island can have (SURPRISEPLAN part C). Whichever it is, there is about as much ground and rock as on an ordinary
 * island of that size, so also about as much ore. A new shape is a line here with a {@link Form} of its own; the generator, the
 * debug seed's menu and the tests take them from this list.
 */
public enum IslandShape {
    /** A round hill with an uneven rim: what every island was before there were shapes. */
    ORDINARY("ordinary", 4, true),
    /** Steps of two blocks, with a strip where one can walk up. */
    TERRACES("terraces", 1, false),
    /** A round bay with two horns. */
    CRESCENT("crescent", 1, false),
    /** A hole in the middle that one looks straight down through. */
    RING("ring", 1, false),
    /** Two halves, one of them sunk, with a trunk across the crack. */
    BROKEN("broken", 1, false),
    /** A thin island with long points of rock below it. */
    POINTS("points", 1, true),
    /** A path that winds up to the top, like a snail's shell. */
    SPIRAL("spiral", 1, false);

    /** The smallest radius for which a shape can come by chance. On a smaller island a hole or a bay costs too much ore. */
    public static final int LEAST_RADIUS = 6;
    /** The smallest radius at which one can still tell the shapes apart: what a debug seed can ask for. */
    public static final int LEAST_RADIUS_ON_REQUEST = 5;

    private final String code;
    private final int weight;
    private final boolean holdsPond;

    IslandShape(String code, int weight, boolean holdsPond) {
        this.code = code;
        this.weight = weight;
        this.holdsPond = holdsPond;
    }

    /** What it is called in a save and in the language files. */
    public String code() {
        return code;
    }

    /** Whether a pond stays where it is on this shape. On the others it would run out. */
    public boolean holdsPond() {
        return holdsPond;
    }

    /** The shape with this code. One that isn't there (any more) is an ordinary island. */
    public static IslandShape of(String code) {
        return Arrays.stream(values()).filter(shape -> shape.code.equals(code)).findFirst().orElse(ORDINARY);
    }

    /** What can come by chance on an island with or without a pond. */
    public static List<IslandShape> options(boolean pond) {
        return Arrays.stream(values()).filter(shape -> shape.holdsPond || !pond).toList();
    }

    /** The one that {@code roll}, a number from 0 to 1, falls on: four in ten ordinary, or eight in ten beside a pond. */
    public static IslandShape pick(float roll, boolean pond) {
        final List<IslandShape> options = options(pond);
        double left = roll * options.stream().mapToInt(shape -> shape.weight).sum();
        for (final IslandShape shape : options) {
            left -= shape.weight;
            if (left < 0) {
                return shape;
            }
        }
        return ORDINARY;
    }

    Form form(Form.Island island, DoubleSupplier dice) {
        return switch (this) {
            case TERRACES -> new Terraces(island, dice);
            case CRESCENT -> new Crescent(island, dice);
            case RING -> new Ring(island, dice);
            case BROKEN -> new BrokenInTwo(island, dice);
            case POINTS -> new HangingPoints(island, dice);
            case SPIRAL -> new Spiral(island, dice);
            case ORDINARY -> throw new IllegalArgumentException("an ordinary island is made by ShapeBuilder");
        };
    }
}
