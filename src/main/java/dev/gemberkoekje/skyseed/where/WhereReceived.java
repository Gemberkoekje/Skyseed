package dev.gemberkoekje.skyseed.where;

import java.util.function.Consumer;

/** In the player's own game: what the server last said about what grows where. Only used on the game's main thread. */
public final class WhereReceived {
    private static WhereItGrows latest = WhereItGrows.NOTHING;
    private static Consumer<WhereItGrows> listener = list -> { };

    private WhereReceived() {}

    public static WhereItGrows latest() {
        return latest;
    }

    /** The server sent a list, or there is no server any more. */
    public static void set(WhereItGrows list) {
        latest = list;
        listener.accept(list);
    }

    /** Tell {@code listener} about every list from now on, instead of who was told before. */
    public static void listen(Consumer<WhereItGrows> newListener) {
        listener = newListener;
    }
}
