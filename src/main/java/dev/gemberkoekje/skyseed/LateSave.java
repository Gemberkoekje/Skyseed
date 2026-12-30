package dev.gemberkoekje.skyseed;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Saves a setting that the player changes with a key, a moment after the last press.
 *
 * <p>Something else may be using the file just then, and Windows doesn't let anybody replace it as long as that lasts. That
 * may never stop the game: the choice stays, and the file gets another try later. NeoForge also reads the file again after
 * every save, which would bring back the choice before the last one, so that one is held on to until it is saved.
 *
 * <p>Not thread safe: use it from one thread, the one that calls {@link #tick()}.
 *
 * @param <T> what the setting holds
 */
public final class LateSave<T> {
    /**
     * How many ticks it waits before each try. After the last one it no longer holds on to the choice, and only tries once
     * more when the player leaves the world.
     */
    private static final int[] WAITS = {20, 200};

    private final String name;
    private final Supplier<T> current;
    private final Consumer<T> change;
    private final Runnable save;
    private T chosen;
    private boolean saved = true;
    private int tries;
    private int wait;

    /**
     * @param name    what the log calls this setting
     * @param current gives what the setting is now
     * @param change  changes the setting, but not yet in its file
     * @param save    writes the file, and throws if it can't
     */
    public LateSave(String name, Supplier<T> current, Consumer<T> change, Runnable save) {
        this.name = name;
        this.current = current;
        this.change = change;
        this.save = save;
    }

    /** @return what the setting is, or what it will be when it is saved */
    public T get() {
        return holding() ? chosen : current.get();
    }

    /**
     * Changes the setting at once, and its file a moment later.
     *
     * @param value what the player chose
     */
    public void set(T value) {
        chosen = value;
        saved = false;
        tries = 0;
        wait = WAITS[0];
        change.accept(value);
    }

    /** Call this every tick. */
    public void tick() {
        if (!holding()) {
            return;
        }
        holdOn();
        if (--wait <= 0) {
            write();
            tries++;
            wait = holding() ? WAITS[tries] : 0;
        }
    }

    /** Doesn't wait any longer, because the player leaves the world and may close the game. */
    public void saveNow() {
        if (!saved) {
            holdOn();
            write();
        }
    }

    private boolean holding() {
        return !saved && tries < WAITS.length;
    }

    private void holdOn() {
        if (holding() && !chosen.equals(current.get())) {
            change.accept(chosen);
        }
    }

    private void write() {
        try {
            save.run();
            saved = true;
        } catch (final RuntimeException e) { // NeoForge's own, if the file can't be replaced
            Skyseed.LOGGER.warn("Couldn't save {}. It stays as the player chose it, and is saved later", name, e);
        }
    }
}
