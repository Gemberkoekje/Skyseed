package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import org.slf4j.event.Level;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Says what an island's file asks for and this game doesn't have. The files name blocks, mobs and trees of many mods, and hardly
 * anybody has them all, so on every island something is missing. That is normal: it is said once, and only in the debug log. If
 * the mod is there and the name still isn't known, the file has a mistake, and that is a warning, once too.
 */
public final class MissingContent {
    private static final Set<String> SAID = ConcurrentHashMap.newKeySet();

    private MissingContent() {}

    /**
     * Say that {@code id} isn't there, unless that was said before in this run of the game.
     *
     * @param what what it should have been, such as "ore block"
     * @param id   the name in the file, or {@code null} if there is none
     * @param then what happens now, such as "skipping"
     * @return whether it was said now
     */
    public static boolean say(String what, Id id, String then) {
        final boolean first = SAID.add(what + ' ' + id);
        if (first) {
            Skyseed.LOGGER.atLevel(isMistake(id) ? Level.WARN : Level.DEBUG).log("[skyseed] theme references unknown {} '{}' — {}", what, id, then);
        }
        return first;
    }

    /**
     * Whether {@code id} should have been there: no name at all, or one of a mod that is installed. The files are the same for
     * every version of Minecraft, so on an older one a name of the game itself can be of something newer, such as the happy ghast.
     */
    public static boolean isMistake(Id id) {
        if (id == null) {
            return true;
        }
        //? if >=26.1.2 {
        /*return Lookup.modLoaded(id.namespace());*/
        //?} else {
        return !id.namespace().equals("minecraft") && Lookup.modLoaded(id.namespace());
        //?}
    }
}
