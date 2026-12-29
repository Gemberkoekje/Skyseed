package dev.gemberkoekje.skyseed.debugmenu;

import dev.gemberkoekje.skyseed.compat.Id;

import java.util.List;

/**
 * What {@link DebugMenuView} draws on: the player's screen, or a sheet in a test. All sizes are in pixels of the
 * interface, and all colours have their opacity in front ({@code 0xFF......}).
 */
public interface Canvas {
    /** How wide {@code text} is. */
    int width(String text);

    /** The start of {@code text} that is no wider than {@code width}. */
    String start(String text, int width);

    /** {@code text} in lines that are no wider than {@code width}. */
    List<String> lines(String text, int width);

    /** The size of the small text next to the normal one: a little smaller, if that can be done without a blur. */
    float smallScale();

    void fill(int x, int y, int width, int height, int color);

    void text(String text, int x, int y, int color, boolean shadow);

    /** The seed of the island {@code theme}, 16 pixels wide and high. */
    void icon(Id theme, int x, int y);

    /** Draw something {@code scale} times as big; its own 0, 0 comes at {@code x}, {@code y}. */
    void scaled(int x, int y, float scale, Runnable drawing);

    /** Draw something of which only the part inside this box shows. */
    void inside(int x, int y, int width, int height, Runnable drawing);
}
