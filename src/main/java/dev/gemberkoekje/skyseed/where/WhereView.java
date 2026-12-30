package dev.gemberkoekje.skyseed.where;

import dev.gemberkoekje.skyseed.debugmenu.Canvas;

/**
 * How one row of "Grows on an island" looks: the seed on the left with what it gives below it, and beside them five short
 * lines. JEI draws the two items; this draws the rest.
 */
public final class WhereView {
    /** What fits in JEI's window without making that wider. */
    public static final int WIDTH = 178;
    public static final int HEIGHT = 45;
    /** Where the items come inside their slots; a slot is a pixel larger on every side. */
    public static final int SLOT_X = 1;
    public static final int SEED_Y = 1;
    public static final int ITEM_Y = 26;

    /** The other page: a seed with a grid of icons below it, and JEI's scrollbar beside that. */
    public static final int GRID_Y = 30;
    public static final int GRID_COLUMNS = 9;
    public static final int GRID_ROWS = 3;
    public static final int PAGE_HEIGHT = GRID_Y + GRID_ROWS * 18 + 2;

    /** Where the texts beside the slots begin, and how wide they can be. */
    private static final int TEXT_X = 23;
    private static final int TEXT_WIDTH = WIDTH - TEXT_X;
    private static final int LINE = 9;
    private static final int BAR_WIDTH = 40;
    private static final int BAR_HEIGHT = 5;

    private static final int DARK = 0xFF202020;
    private static final int GREY = 0xFF505050;
    private static final int BAR = 0xFFC8483A;
    private static final int BAR_EMPTY = 0xFF9A9A9A;

    private WhereView() {}

    /**
     * @param name the seed
     * @param height how high to throw it
     * @param biome in which biomes
     * @param chance the chance in words
     * @param part the chance as a number, for the bar
     * @param amount how much of it an island has, or where on the island it is
     */
    public static void draw(Canvas canvas, String name, String height, String biome, String chance, double part, String amount) {
        head(canvas, name, height, biome);
        final int y = 3 * LINE;
        canvas.fill(TEXT_X, y + 1, BAR_WIDTH, BAR_HEIGHT, BAR_EMPTY);
        canvas.fill(TEXT_X, y + 1, (int) Math.max(1, Math.round(BAR_WIDTH * part)), BAR_HEIGHT, BAR);
        final int besideBar = BAR_WIDTH + 5;
        canvas.text(fit(canvas, chance, TEXT_WIDTH - besideBar), TEXT_X + besideBar, y, DARK, false);
        canvas.text(fit(canvas, amount, TEXT_WIDTH), TEXT_X, 4 * LINE, GREY, false);
    }

    /** The top of the page of a seed, and of a row: its name, and where to throw it. */
    public static void head(Canvas canvas, String name, String height, String biome) {
        canvas.text(fit(canvas, name, TEXT_WIDTH), TEXT_X, 0, DARK, false);
        canvas.text(fit(canvas, height, TEXT_WIDTH), TEXT_X, LINE, GREY, false);
        canvas.text(fit(canvas, biome, TEXT_WIDTH), TEXT_X, 2 * LINE, GREY, false);
    }

    /** {@code text}, or the start of it with dots if it is too long. */
    public static String fit(Canvas canvas, String text, int width) {
        return canvas.width(text) <= width ? text : canvas.start(text, width - canvas.width("...")).stripTrailing() + "...";
    }
}
