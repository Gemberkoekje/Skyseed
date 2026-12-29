package dev.gemberkoekje.skyseed.debugmenu;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Button;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Column;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Kind;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Remark;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Row;
import dev.gemberkoekje.skyseed.debugmenu.DebugMenu.Tab;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The looks of the debug seed's menu: where everything stands, and what is under the mouse. It is laid out anew in every
 * frame, so it fits any window and any GUI scale. It has no client classes in it, so the tests can look at it on a server.
 *
 * <p>Not thread-safe; the screen that made it is the only one that uses it.
 */
public final class DebugMenuView {
    private static final int WIDEST = 600;
    private static final int HIGHEST = 340;
    /** Left free around the menu. */
    private static final int MARGIN = 6;
    private static final int PAD = 8;
    private static final int GAP = 8;
    private static final int BUTTON = 20;
    private static final int BUTTON_GAP = 3;
    private static final int LINE = 10;
    private static final int FOOTER = 4 * LINE;
    private static final int LEAST_SEARCH = 110;
    /** A narrower list cuts off most of the names. */
    private static final int LEAST_COLUMN = 92;
    private static final int TITLE = 11;

    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int INK = 0xFF3F3F3F;
    private static final int INK_WARN = 0xFF8A3200;
    private static final int GRAY = 0xFFA8A8A8;
    private static final int DIM = 0xFF8A8A8A;
    private static final int WARN = 0xFFFFB84D;
    private static final int GOLD = 0xFFFFD966;

    /** A part of the screen. */
    public record Box(int x, int y, int width, int height) {
        public boolean holds(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }

    private record Area(Box box, Runnable click) {}

    private final DebugMenu menu;
    private final Runnable done;
    private final List<Listing> columns;
    private final Listing found = new Listing();
    private List<Button> tabs = List.of();

    // As it was last drawn.
    private final List<Area> areas = new ArrayList<>();
    private Box search = new Box(0, 0, LEAST_SEARCH, BUTTON);
    private List<String> tooltip = List.of();
    private Canvas canvas;
    private int mouseX;
    private int mouseY;

    private Optional<Listing> dragged = Optional.empty();

    /** @param done what the button "Done" does */
    public DebugMenuView(DebugMenu menu, Runnable done) {
        this.menu = menu;
        this.done = done;
        this.columns = menu.columns().stream().map(column -> new Listing()).toList();
        read();
        showSelected();
    }

    // --- What a click changes ---------------------------------------------------------------------------------------

    /** Something was typed in the search box. */
    public void type(String text) {
        change(() -> menu.search(text));
        found.scroll = 0;
    }

    /** Do something with the menu, and show what came of it. */
    private void change(Runnable what) {
        final boolean searching = menu.searching();
        final Tab tab = menu.tab();
        final Id island = menu.icon();
        what.run();
        if (!menu.icon().equals(island)) {
            columns.stream().skip(1).forEach(list -> list.scroll = 0); // another island has other things to choose
        }
        if (searching && !menu.searching()) {
            showSelected();
        }
        if (menu.tab() != tab) {
            found.scroll = 0;
            found.showSelected = menu.tab() == Tab.MATCHES;
        }
        read();
    }

    private void showSelected() {
        columns.forEach(list -> list.showSelected = true);
    }

    private void read() {
        final List<Column> now = menu.columns();
        for (int i = 0; i < now.size(); i++) {
            columns.get(i).title = now.get(i).title();
            columns.get(i).rows = now.get(i).rows();
        }
        found.rows = menu.searching() ? menu.searchRows() : List.of();
        tabs = menu.searching() ? menu.tabs() : List.of();
    }

    private List<Listing> shown() {
        return menu.searching() ? List.of(found) : columns;
    }

    /** What a click here does, if anything. */
    public Optional<Runnable> at(double x, double y) {
        return areas.stream().filter(area -> area.box().holds(x, y)).map(Area::click).findFirst();
    }

    /** @return whether there is a scroll bar here, which now follows the mouse */
    public boolean grab(double x, double y) {
        dragged = shown().stream().filter(list -> list.hasBarAt(x, y)).findFirst();
        drag(y);
        return dragged.isPresent();
    }

    /** @return whether there is a scroll bar that follows the mouse */
    public boolean drag(double y) {
        dragged.ifPresent(list -> list.dragTo(y));
        return dragged.isPresent();
    }

    public void release() {
        dragged = Optional.empty();
    }

    /** @return whether there is a list here to scroll */
    public boolean scroll(double x, double y, double amount) {
        final Optional<Listing> list = shown().stream().filter(it -> it.box.holds(x, y)).findFirst();
        list.ifPresent(it -> it.scroll -= amount * 2 * Listing.ROW);
        return list.isPresent();
    }

    // --- Drawing ----------------------------------------------------------------------------------------------------

    /** Where the search box belongs. It is the only thing that {@link #draw} leaves to the screen. */
    public Box searchBox() {
        return search;
    }

    /** What to show beside the mouse. */
    public List<String> tooltip() {
        return tooltip;
    }

    /** Draw the menu in the middle of a window. */
    public void draw(Canvas on, int windowWidth, int windowHeight, int newMouseX, int newMouseY) {
        canvas = on;
        mouseX = newMouseX;
        mouseY = newMouseY;
        areas.clear();
        tooltip = List.of();
        final int width = Math.min(WIDEST, windowWidth - 2 * MARGIN);
        final int height = Math.min(HIGHEST, windowHeight - 2 * MARGIN);
        final int left = (windowWidth - width) / 2 + PAD;
        final int top = (windowHeight - height) / 2 + PAD;
        final int inner = width - 2 * PAD;
        bevel(new Box(left - PAD, top - PAD, width, height), 0xFFC6C6C6, WHITE, 0xFF555555);
        canvas.text(DebugTexts.string("title"), left, top, INK, false);

        final int from = drawTop(left, top + 14, inner) + 6;
        final int footer = top + height - 2 * PAD - FOOTER;
        drawFooter(left, footer, inner);
        if (menu.searching()) {
            drawTabs(left, from, inner);
            found.draw(new Box(left, from + BUTTON + 4, inner, footer - from - BUTTON - 10));
            return;
        }
        final int room = footer - from - 6;
        final boolean allBeside = (inner - GAP * (columns.size() - 1)) / columns.size() >= LEAST_COLUMN;
        final int beside = allBeside ? columns.size() : columns.size() - 1;
        final int column = (inner - GAP * (beside - 1)) / beside;
        for (int i = 0; i < beside; i++) {
            final boolean shared = !allBeside && i == beside - 1;
            final int half = shared ? (room - 4) / 2 : room;
            final int x = left + i * (column + GAP);
            drawList(columns.get(i), new Box(x, from, column, half));
            if (shared) { // in a small window the last list stands below the one before it
                drawList(columns.get(i + 1), new Box(x, from + half + 4, column, room - half - 4));
            }
        }
    }

    /** A list with its title. */
    private void drawList(Listing list, Box box) {
        canvas.text(cut(list.title, box.width()), box.x(), box.y(), INK, false);
        list.draw(new Box(box.x(), box.y() + TITLE, box.width(), box.height() - TITLE));
    }

    /** The search box, the sizes and the switches. What doesn't fit goes on a next line. @return where the next part starts */
    private int drawTop(int left, int y, int inner) {
        if (menu.searching()) {
            search = new Box(left, y, inner, BUTTON);
            return y + BUTTON;
        }
        final List<Button> sizes = menu.sizes();
        final List<Button> switches = menu.switches();
        final List<Button> all = Stream.concat(sizes.stream(), switches.stream()).toList();
        final boolean oneLine = inner - widthOf(all) - 6 >= LEAST_SEARCH;
        final List<Button> beside = oneLine ? all : sizes;
        search = new Box(left, y, inner - widthOf(beside) - 6, BUTTON);
        int x = left + inner - widthOf(beside);
        for (final Button button : beside) {
            x += button(button, x, y, widthOf(button)) + BUTTON_GAP;
        }
        if (oneLine) {
            return y + BUTTON;
        }
        int lineY = y + BUTTON + BUTTON_GAP;
        x = left;
        for (final Button button : switches) {
            final int width = Math.min(inner, widthOf(button));
            if (x > left && x + width > left + inner) {
                x = left;
                lineY += BUTTON + BUTTON_GAP;
            }
            x += button(button, x, lineY, width) + BUTTON_GAP;
        }
        return lineY + BUTTON;
    }

    private void drawTabs(int left, int y, int inner) {
        final boolean fits = widthOf(tabs) <= inner;
        int x = left;
        for (final Button tab : tabs) {
            x += button(tab, x, y, fits ? widthOf(tab) : (inner - BUTTON_GAP * (tabs.size() - 1)) / tabs.size()) + BUTTON_GAP;
        }
    }

    private void drawFooter(int left, int y, int inner) {
        final Button ready = new Button(DebugTexts.string("done"), true, false, done);
        final Button over = new Button(DebugTexts.string("start_over"), true, false, menu::startOver);
        final int readyX = left + inner - widthOf(ready);
        final int overX = readyX - BUTTON_GAP - widthOf(over);
        final int buttonY = y + (FOOTER - BUTTON) / 2;
        // Not through change(): this closes the menu, so there is nothing left to show.
        drawButton(ready, new Box(readyX, buttonY, widthOf(ready), BUTTON), done);
        button(over, overX, buttonY, widthOf(over));

        canvas.scaled(left, y + 2, 2, () -> canvas.icon(menu.icon(), 0, 0));
        final int x = left + 38;
        final int width = overX - 6 - x;
        line(menu.title(), x, y, width);
        line(menu.details(), x, y + LINE, width);
        menu.remark().ifPresent(remark -> drawRemark(remark, new Box(x, y + 2 * LINE, width, 2 * LINE)));
    }

    /** What doesn't fit in the box is written smaller, and if that is not enough it is in the tooltip. */
    private void drawRemark(Remark remark, Box box) {
        final boolean fits = canvas.lines(remark.text(), box.width()).size() * LINE <= box.height();
        final float scale = fits ? 1 : canvas.smallScale();
        final List<String> lines = canvas.lines(remark.text(), (int) (box.width() / scale));
        final int most = (int) (box.height() / (LINE * scale));
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            final String line = lines.get(i);
            canvas.scaled(box.x(), box.y() + (int) (i * LINE * scale), scale,
                    () -> canvas.text(line, 0, 0, remark.never() ? INK_WARN : INK, false));
        }
        if (lines.size() > most && box.holds(mouseX, mouseY)) {
            tooltip = List.of(remark.text());
        }
    }

    /** One line of text, with all of it in a tooltip if it is cut off. */
    private void line(String text, int x, int y, int width) {
        final String shown = cut(text, width);
        canvas.text(shown, x, y, INK, false);
        if (!shown.equals(text) && new Box(x, y, width, LINE).holds(mouseX, mouseY)) {
            tooltip = List.of(text);
        }
    }

    private int widthOf(Button button) {
        return canvas.width(button.text()) + 12;
    }

    private int widthOf(List<Button> buttons) {
        return buttons.stream().mapToInt(this::widthOf).sum() + BUTTON_GAP * (buttons.size() - 1);
    }

    /** A button that changes something in the menu. @return its width */
    private int button(Button button, int x, int y, int width) {
        drawButton(button, new Box(x, y, width, BUTTON), () -> change(button.click()));
        return width;
    }

    private void drawButton(Button button, Box box, Runnable click) {
        final boolean hover = button.enabled() && box.holds(mouseX, mouseY);
        if (!button.enabled()) {
            frame(box, BLACK, 0xFF3C3C3C);
        } else if (button.selected()) {
            bevel(box, 0xFF4C7A34, 0xFF2F4F1F, 0xFF8CC466);
        } else {
            bevel(box, hover ? 0xFF7C86B8 : 0xFF6E6E6E, hover ? WHITE : 0xFFA8A8A8, hover ? WHITE : 0xFF4A4A4A);
        }
        final String shown = cut(button.text(), box.width() - 8);
        canvas.text(shown, box.x() + (box.width() - canvas.width(shown)) / 2, box.y() + 6,
                button.enabled() ? WHITE : 0xFF9A9A9A, button.enabled());
        if (button.enabled()) {
            areas.add(new Area(box, click));
        }
        if (hover && !shown.equals(button.text())) {
            tooltip = List.of(button.text());
        }
    }

    /** A box with a line around it. */
    private void frame(Box box, int line, int color) {
        canvas.fill(box.x(), box.y(), box.width(), box.height(), line);
        canvas.fill(box.x() + 1, box.y() + 1, box.width() - 2, box.height() - 2, color);
    }

    /** A box that stands out of the screen, lit from the top left. */
    private void bevel(Box box, int color, int light, int dark) {
        frame(box, BLACK, color);
        canvas.fill(box.x() + 1, box.y() + 1, box.width() - 2, 1, light);
        canvas.fill(box.x() + 1, box.y() + 1, 1, box.height() - 2, light);
        canvas.fill(box.x() + 1, box.y() + box.height() - 2, box.width() - 2, 1, dark);
        canvas.fill(box.x() + box.width() - 2, box.y() + 1, 1, box.height() - 2, dark);
    }

    private String cut(String text, int width) {
        return canvas.width(text) <= width ? text
                : canvas.start(text, Math.max(0, width - canvas.width("..."))).stripTrailing() + "...";
    }

    /** A list that scrolls. */
    private final class Listing {
        private static final int ROW = 14;
        private static final int ICON_ROW = 18;
        private static final int BAR = 5;

        private String title = "";
        private List<Row> rows = List.of();
        private double scroll;
        /** Scroll to what is selected when this is drawn next: only then is it known how much fits. */
        private boolean showSelected;
        private Box box = new Box(0, 0, 0, 0);
        private int content;

        private void draw(Box where) {
            box = where;
            content = rows.stream().mapToInt(this::heightOf).sum() + 4;
            if (showSelected) {
                scrollToSelected();
            }
            scroll = Math.max(0, Math.min(scroll, content - box.height()));
            frame(box, 0xFF373737, 0xFF1B1B1B);
            canvas.inside(box.x() + 1, box.y() + 1, box.width() - 2, box.height() - 2, () -> {
                int y = box.y() + 2 - (int) scroll;
                for (final Row row : rows) {
                    if (y + heightOf(row) > box.y() && y < box.y() + box.height()) {
                        drawRow(row, y);
                    }
                    y += heightOf(row);
                }
            });
            if (content > box.height()) {
                final int x = box.x() + box.width() - BAR - 1;
                canvas.fill(x, box.y() + 1, BAR, box.height() - 2, BLACK);
                canvas.fill(x, box.y() + 1 + thumbY(), BAR, thumbHeight(), 0xFF8B8B8B);
            }
        }

        private void scrollToSelected() {
            showSelected = false;
            int y = 0;
            for (final Row row : rows) {
                if (row.selected() && (y < scroll || y + heightOf(row) > scroll + box.height())) {
                    scroll = y - box.height() / 3.0;
                }
                y += heightOf(row);
            }
        }

        private int rowWidth() {
            return box.width() - 2 - (content > box.height() ? BAR + 1 : 0);
        }

        private int heightOf(Row row) {
            return row.kind() == Kind.NOTE ? lines(row).size() * LINE + 6 : row.icon().isPresent() ? ICON_ROW : ROW;
        }

        private List<String> lines(Row row) {
            return canvas.lines(row.text(), box.width() - 2 - BAR - 8);
        }

        private void drawRow(Row row, int y) {
            final int x = box.x() + 1;
            if (row.kind() == Kind.NOTE) {
                int lineY = y + 4;
                for (final String line : lines(row)) {
                    canvas.text(line, x + 4, lineY, GRAY, false);
                    lineY += LINE;
                }
                return;
            }
            if (row.kind() == Kind.HEADING) {
                canvas.text(cut(row.text(), rowWidth() - 8), x + 4, y + 4, GOLD, false);
                return;
            }
            // Only the part of the row that is inside the list can be clicked.
            final int from = Math.max(y, box.y() + 1);
            final int to = Math.min(y + heightOf(row), box.y() + box.height() - 1);
            final Box visible = new Box(x, from, rowWidth(), to - from);
            final boolean hover = visible.holds(mouseX, mouseY);
            areas.add(new Area(visible, () -> change(row.click())));
            if (row.selected()) {
                frame(new Box(x, y, rowWidth(), heightOf(row)), WHITE, BLACK);
            } else if (hover) {
                canvas.fill(x, y, rowWidth(), heightOf(row), 0xFF333333);
            }
            row.icon().ifPresent(theme -> canvas.icon(theme, x + 3, y + 1));
            drawText(row, x + (row.icon().isPresent() ? 23 : 4), y + (heightOf(row) - 8) / 2, x + rowWidth() - 4, hover);
        }

        /** The name and the note. If there is no room for both, a mod's name gives way, but a warning or a size doesn't. */
        private void drawText(Row row, int x, int y, int right, boolean hover) {
            final float scale = canvas.smallScale();
            final int noteWidth = row.note().isEmpty() ? 0 : (int) Math.ceil(canvas.width(row.note()) * scale) + 5;
            final String name = cut(row.text(), row.noteCanGo() ? right - x : right - x - noteWidth);
            final int noteRoom = right - x - canvas.width(name) - 5;
            final String note = noteWidth - 5 <= noteRoom ? row.note() : noteRoom < 20 ? "" : cut(row.note(), (int) (noteRoom / scale));
            canvas.text(name, x, y, row.dim() ? DIM : WHITE, false);
            if (!note.isEmpty()) {
                canvas.scaled(right - (int) Math.ceil(canvas.width(note) * scale), y + (scale < 1 ? 1 : 0), scale,
                        () -> canvas.text(note, 0, 0, row.warn() ? WARN : GRAY, false));
            }
            if (hover) {
                final List<String> more = new ArrayList<>();
                if (!name.equals(row.text()) || !note.equals(row.note())) {
                    more.add(row.note().isEmpty() ? row.text() : row.text() + " (" + row.note() + ")");
                }
                if (!row.tooltip().isEmpty()) {
                    more.add(row.tooltip());
                }
                tooltip = more;
            }
        }

        // The scroll bar.

        private int thumbHeight() {
            return Math.max(10, (box.height() - 2) * box.height() / content);
        }

        private int thumbY() {
            return (int) (scroll * (box.height() - 2 - thumbHeight()) / (content - box.height()));
        }

        private boolean hasBarAt(double x, double y) {
            return content > box.height() && box.holds(x, y) && x >= box.x() + box.width() - BAR - 1;
        }

        private void dragTo(double y) {
            final double track = box.height() - 2.0 - thumbHeight();
            scroll = track <= 0 ? 0 : (y - box.y() - 1 - thumbHeight() / 2.0) / track * (content - box.height());
        }
    }
}
