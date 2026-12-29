package dev.gemberkoekje.skyseed.gametest_common;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.debugmenu.Canvas;

import java.util.ArrayList;
import java.util.List;

/** A sheet to draw the debug seed's menu on without a game. It remembers where everything came, and finds what is wrong. */
final class Sheet implements Canvas {
    /** A text on the sheet. {@code width} is what can be seen of it. */
    record Text(String text, double x, double y, double width, double height) {
        private boolean covers(Text other) {
            return x < other.x + other.width && other.x < x + width && y < other.y + other.height && other.y < y + height;
        }
    }

    /** Capitals are 7 pixels high; "g" and its like hang a little lower, where no other text can be in the way. */
    private static final int LETTER = 7;

    private final int windowWidth;
    private final int windowHeight;
    private final float smallScale;
    private final List<Text> texts = new ArrayList<>();
    private final List<String> outside = new ArrayList<>();

    // Where 0, 0 is now, how big everything is, and the part that shows.
    private double originX;
    private double originY;
    private double scale = 1;
    private double left;
    private double top;
    private double right;
    private double bottom;

    Sheet(int windowWidth, int windowHeight, float smallScale) {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;
        this.smallScale = smallScale;
        this.right = windowWidth;
        this.bottom = windowHeight;
    }

    /** Where {@code text} can be seen, also if there was only room for the start of it. */
    List<Text> find(String text) {
        return texts.stream().filter(t -> t.text().equals(text)
                || t.text().endsWith("...") && text.startsWith(t.text().substring(0, t.text().length() - 3))).toList();
    }

    /** Texts over each other, and things outside the window. */
    List<String> problems() {
        final List<String> out = new ArrayList<>(outside);
        for (int i = 0; i < texts.size(); i++) {
            for (int j = i + 1; j < texts.size(); j++) {
                if (texts.get(i).covers(texts.get(j))) {
                    out.add("'" + texts.get(i).text() + "' is over '" + texts.get(j).text() + "'");
                }
            }
        }
        return out;
    }

    /** As wide as in the game's own font. */
    @Override
    public int width(String text) {
        return text.chars().map(c -> "!',.:;i|".indexOf(c) >= 0 ? 2 : "`l".indexOf(c) >= 0 ? 3 : " \"()*I[]t{}".indexOf(c) >= 0 ? 4
                : "<>fk".indexOf(c) >= 0 ? 5 : "@~".indexOf(c) >= 0 ? 7 : 6).sum();
    }

    @Override
    public String start(String text, int width) {
        int end = text.length();
        while (width(text.substring(0, end)) > width) {
            end--;
        }
        return text.substring(0, end);
    }

    @Override
    public List<String> lines(String text, int width) {
        final List<String> out = new ArrayList<>();
        String line = "";
        for (final String word : text.split(" ")) {
            final String longer = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && width(longer) > width) {
                out.add(line);
                line = word;
            } else {
                line = longer;
            }
        }
        out.add(line);
        return out;
    }

    @Override
    public float smallScale() {
        return smallScale;
    }

    @Override
    public void fill(int x, int y, int width, int height, int color) {
        check("a box", x, y, width, height);
    }

    @Override
    public void text(String text, int x, int y, int color, boolean shadow) {
        check("'" + text + "'", x, y, width(text), LETTER);
        final double from = Math.max(left, originX + x * scale);
        final double to = Math.min(right, originX + (x + width(text) - 1) * scale);
        final double high = Math.max(top, originY + y * scale);
        final double low = Math.min(bottom, originY + (y + LETTER) * scale);
        if (from < to && high < low) {
            texts.add(new Text(text, from, high, to - from, low - high));
        }
    }

    @Override
    public void icon(Id theme, int x, int y) {
        check("the icon of " + theme, x, y, 16, 16);
    }

    /** What is cut off by the edge of a list is fine; what is cut off by the window is not. */
    private void check(String what, int x, int y, int width, int height) {
        final boolean inList = left > 0;
        if (width < 0 || height < 0 || !inList && (originX + x * scale < 0 || originY + y * scale < 0
                || originX + (x + width) * scale > windowWidth || originY + (y + height) * scale > windowHeight)) {
            outside.add(what + " is outside the window, or less than nothing");
        }
    }

    @Override
    public void scaled(int x, int y, float by, Runnable drawing) {
        final double oldX = originX;
        final double oldY = originY;
        final double oldScale = scale;
        originX += x * scale;
        originY += y * scale;
        scale *= by;
        drawing.run();
        originX = oldX;
        originY = oldY;
        scale = oldScale;
    }

    @Override
    public void inside(int x, int y, int width, int height, Runnable drawing) {
        check("a list", x, y, width, height);
        left = x;
        top = y;
        right = x + width;
        bottom = y + height;
        drawing.run();
        left = 0;
        top = 0;
        right = windowWidth;
        bottom = windowHeight;
    }
}
