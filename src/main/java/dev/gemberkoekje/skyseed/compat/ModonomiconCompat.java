package dev.gemberkoekje.skyseed.compat;

//? if >=26.1.2 {
/*import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
*///?}
import com.klikli_dev.modonomicon.book.error.BookErrorManager;
import com.klikli_dev.modonomicon.book.page.BookImagePage;
//? if >=26.1.2 {
/*import com.klikli_dev.modonomicon.bookstate.BookVisualStateManager;
*///?} else {
import com.klikli_dev.modonomicon.bookstate.BookUnlockStateManager;
//?}
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.klikli_dev.modonomicon.registry.DataComponentRegistry;
import com.klikli_dev.modonomicon.registry.ItemRegistry;
//? if >=26.1.2 {
/*import com.klikli_dev.modonomicon.research.ResearchServices;
import com.klikli_dev.modonomicon.research.state.ResearchStateManager;
*///?}
import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;

/**
 * Modonomicon integration, isolated so the rest of the mod never touches Modonomicon classes directly. Only reference
 * this class behind a {@code ModList.get().isLoaded("modonomicon")} check — the JVM then loads it (and the Modonomicon
 * classes it imports) only when Modonomicon is actually present, so the mod runs fine without it.
 *
 * <p>Modonomicon publishes a build for every node we target (1.21.1 + 26.1.2), so — unlike {@link PatchouliCompat},
 * whose API is absent on 26.1.2 — it is there on both. How it unlocks pages differs (1.x on 1.21.1, 2.x on 26.1.2), and so
 * does the MC id type, which {@link Ids#parse} returns per node (so we keep it behind {@code var} and never name it).
 * Modonomicon is the PRIMARY guide backend (preferred over Patchouli on every version) — see
 * {@link dev.gemberkoekje.skyseed.item.SkyseedGuide} and CHANGELOG_26.1.md.
 */
public final class ModonomiconCompat {
    private ModonomiconCompat() {}

    /**
     * The Modonomicon book item stack for {@code book}, or {@link ItemStack#EMPTY} if no such book is currently loaded
     * (e.g. the Skyseed Modonomicon content hasn't been authored yet) — which lets
     * {@link dev.gemberkoekje.skyseed.item.SkyseedGuide} fall through to the next backend. The stack is the generic
     * {@code modonomicon:book} item carrying the book id in its {@code BOOK_ID} data component.
     */
    public static ItemStack bookStack(Id book) {
        var id = Ids.parse(book.value()); // ResourceLocation (1.21.1) / Identifier (26.1.2)
        if (BookDataManager.get().getBook(id) == null) {
            return ItemStack.EMPTY; // no such book loaded -> caller tries the next backend
        }
        var stack = new ItemStack(ItemRegistry.MODONOMICON.get());
        stack.set(DataComponentRegistry.BOOK_ID.get(), id);
        return stack;
    }

    /**
     * The model id the loaded book for {@code book} renders as (e.g. {@code "skyseed:guide"}), or {@code null} if no
     * such book is loaded. Isolated here — like {@link #bookStack} — so callers (e.g. gametests) can assert the book's
     * model without naming a Modonomicon class themselves, which would fail to link when Modonomicon is off the classpath.
     */
    public static String bookModelId(Id book) {
        var b = BookDataManager.get().getBook(Ids.parse(book.value()));
        return b == null ? null : b.getModel().toString();
    }

    /**
     * Tell Modonomicon that {@code player} earned {@code advancement}, so that it opens the pages that wait for it.
     * NeoForge only does so for an advancement with a display, and those that open a page of the guide have none. Without
     * this, a new page stays locked until the player joins again.
     */
    public static void onAdvancement(ServerPlayer player, AdvancementHolder advancement) {
        try {
            //? if >=26.1.2 {
            /*if (ResearchServices.hooks().onAdvancement(player, advancement.id())) {
                ResearchStateManager.get().syncFor(player);
                BookVisualStateManager.get().syncFor(player);
            }*/
            //?} else {
            BookUnlockStateManager.get().onAdvancement(player);
            //?}
        } catch (LinkageError e) {
            // A Modonomicon that works differently inside, such as 1.x on 26.1.2. Not worth a crash.
            Skyseed.LOGGER.warn("[skyseed] This version of Modonomicon can't open the guide's pages for {}", advancement.id(), e);
        }
    }

    /**
     * Open the pages {@code player} had already earned, such as in a world from before Modonomicon was there. When a player
     * joins, Modonomicon 2 takes over the advancements they have, but it only opens the pages at the next thing they earn or
     * craft. On 1.21.1 it opens them itself.
     */
    public static void onLogin(ServerPlayer player) {
        //? if >=26.1.2 {
        /*try {
            if (ResearchStateManager.get().reevaluate(player)) {
                ResearchStateManager.get().syncFor(player);
                BookVisualStateManager.get().syncFor(player);
            }
        } catch (LinkageError e) {
            Skyseed.LOGGER.warn("[skyseed] This version of Modonomicon can't open the guide's pages", e);
        }*/
        //?}
    }

    /** Make Modonomicon forget what {@code player} unlocked in {@code book}. For the gametests. */
    public static void forget(Id book, ServerPlayer player) {
        //? if >=26.1.2 {
        /*ResearchStateManager.get().resetFor(player);*/
        //?} else {
        BookUnlockStateManager.get().resetFor(player, BookDataManager.get().getBook(Ids.parse(book.value())));
        //?}
    }

    /** The ids of the pages Modonomicon could read (it logs and skips the others). For the gametests. */
    public static Set<String> pages(ServerLevel level, Id book) {
        BookDataManager.get().tryBuildBooks(level); // it fills in a book's pages on first use
        final Set<String> pages = new HashSet<>();
        BookDataManager.get().getBook(Ids.parse(book.value())).getEntries().keySet().forEach(id -> pages.add(id.toString()));
        return pages;
    }

    /** What Modonomicon found wrong with {@code book}, empty if nothing. For the gametests. */
    public static String errors(Id book) {
        var id = Ids.parse(book.value());
        return BookErrorManager.get().hasErrors(id) ? BookErrorManager.get().getErrors(id).getErrors().toString() : "";
    }

    /** Whether {@code player} can open {@code page} of {@code book}. For the gametests. */
    public static boolean isOpen(Id book, Id page, ServerPlayer player) {
        var b = BookDataManager.get().getBook(Ids.parse(book.value()));
        var entry = b.getEntry(Ids.parse(page.value()));
        //? if >=26.1.2 {
        /*return entry.getCondition().test(BookConditionContext.of(b, entry), player);*/
        //?} else {
        return BookUnlockStateManager.get().isUnlockedFor(player, entry);
        //?}
    }

    /** How many pictures {@code player} can see on {@code page} of {@code book}. For the gametests. */
    public static long openPictures(Id book, Id page, ServerPlayer player) {
        var b = BookDataManager.get().getBook(Ids.parse(book.value()));
        var entry = b.getEntry(Ids.parse(page.value()));
        //? if >=26.1.2 {
        /*var open = entry.getPages().stream().filter(p -> p.getCondition().test(BookConditionContext.of(b, p), player)).toList();*/
        //?} else {
        var open = BookUnlockStateManager.get().getUnlockedPagesFor(player, entry);
        //?}
        return open.stream().filter(BookImagePage.class::isInstance).count();
    }
}
