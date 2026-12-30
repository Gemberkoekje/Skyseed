package dev.gemberkoekje.skyseed.worldgen.find;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Writes on the signs of a find: the name of its animal, and below that a text. The sign keeps the key of that text and not
 * the text itself, so that everybody reads it in their own language.
 */
public final class FindSigns {
    /** The upper one of the two lines in the middle of a sign. */
    static final int FIRST_LINE = 1;
    /** What is between the keys of the lines of one sign. */
    private static final String NEXT_LINE = " ";

    private FindSigns() {}

    /** Write on every sign of {@code find} what belongs on it. A hanging sign says the same on both sides. */
    public static void write(ServerLevel level, PlacedFind find) {
        find.blocks().keySet().forEach(pos -> {
            if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) {
                return;
            }
            final List<Component> lines = new ArrayList<>();
            find.name().map(Component::literal).ifPresent(lines::add);
            Optional.ofNullable(find.signs().get(pos)).stream().flatMap(keys -> Stream.of(keys.split(NEXT_LINE)))
                    .map(Component::translatable).forEach(lines::add);
            sign.updateText(text -> with(text, lines), true);
            if (sign instanceof HangingSignBlockEntity) {
                sign.updateText(text -> with(text, lines), false);
            }
        });
    }

    private static SignText with(SignText text, List<Component> lines) {
        SignText out = text;
        for (int n = 0; n < lines.size(); n++) {
            out = out.setMessage(FIRST_LINE + n, lines.get(n));
        }
        return out;
    }
}
