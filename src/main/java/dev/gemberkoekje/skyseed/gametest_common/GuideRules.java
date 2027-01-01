package dev.gemberkoekje.skyseed.gametest_common;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.compat.ModonomiconCompat;
import dev.gemberkoekje.skyseed.item.SkyseedGuide;
import dev.gemberkoekje.skyseed.registry.ModItems;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Tests of the illustrated guide as Modonomicon sees it. It leaves a page that it can't read out of the book and goes on,
 * so only the log tells. Written once for both Minecraft versions, see {@link WorldRules#TESTS}.
 */
public final class GuideRules {
    private static final String PAGES = "modonomicon/books/guide/entries";
    private static final Pattern NEEDED_MOD = Pattern.compile("\"mod_id\":\\s*\"([^\"]+)\"");
    private static final Pattern SEED = Pattern.compile("\"skyseed:([a-z_]+_skyseed)\"");

    private GuideRules() {}

    public static void everyGuidePageLoadsAndUnlocks(GameTestHelper helper) {
        if (!ModList.get().isLoaded("modonomicon")) {
            helper.succeed();
            return;
        }
        final ServerLevel level = helper.getLevel();
        final MinecraftServer server = level.getServer();
        final Set<String> missing = new TreeSet<>();
        server.getResourceManager().listResources(PAGES, file -> file.getPath().endsWith(".json")).forEach((file, page) -> {
            if (needsNoAbsentMod(page)) {
                missing.add(file.getNamespace() + ":" + file.getPath().substring(PAGES.length() + 1).replace(".json", ""));
            }
        });
        helper.assertTrue(!missing.isEmpty(), "the guide has no pages at all");
        final int shipped = missing.size();
        missing.removeAll(ModonomiconCompat.pages(level, SkyseedGuide.BOOK_ID));
        helper.assertTrue(missing.isEmpty(),
                "Modonomicon can't read " + missing.size() + " of the guide's " + shipped + " pages: " + missing);

        final String errors = ModonomiconCompat.errors(SkyseedGuide.BOOK_ID);
        helper.assertTrue(errors.isEmpty(), "Modonomicon found errors in the guide: " + errors);

        final Id page = Id.of("skyseed:ancient_island");
        final ServerPlayer reader = join(level, new GameProfile(UUID.randomUUID(), "guide-reader"));
        helper.assertTrue(ModonomiconCompat.isOpen(SkyseedGuide.BOOK_ID, Id.of("skyseed:introduction"), reader),
                "the guide's first page should be open from the start");
        helper.assertTrue(!ModonomiconCompat.isOpen(SkyseedGuide.BOOK_ID, page, reader),
                "a page should stay locked until its island is within reach");
        final var unlock = server.getAdvancements().get(Ids.parse("skyseed:reveal_ancient"));
        unlock.value().criteria().keySet().forEach(criterion -> reader.getAdvancements().award(unlock, criterion));
        // 1.21.1 looks at new unlocks every five seconds
        helper.startSequence().thenWaitUntil(() ->
                helper.assertTrue(ModonomiconCompat.isOpen(SkyseedGuide.BOOK_ID, page, reader),
                        "a page should open when its island is within reach")
        ).thenExecute(() -> {
            final Id aboutJei = Id.of("skyseed:where_do_i_find_it");
            final boolean shown = ModonomiconCompat.pages(level, SkyseedGuide.BOOK_ID).contains(aboutJei.value())
                    && ModonomiconCompat.isOpen(SkyseedGuide.BOOK_ID, aboutJei, reader);
            helper.assertTrue(shown == ModList.get().isLoaded("jei"),
                    "the page about JEI is " + (shown ? "there without JEI" : "missing, although JEI is there"));
            // now as a player who earned the page before Modonomicon was there
            ModonomiconCompat.forget(SkyseedGuide.BOOK_ID, reader);
            helper.assertTrue(!ModonomiconCompat.isOpen(SkyseedGuide.BOOK_ID, page, reader), "Modonomicon didn't forget the page");
            server.getPlayerList().remove(reader);
            final ServerPlayer again = join(level, reader.getGameProfile());
            final boolean open = ModonomiconCompat.isOpen(SkyseedGuide.BOOK_ID, page, again);
            server.getPlayerList().remove(again);
            helper.assertTrue(open, "a page you had already earned should be open when you join");
        }).thenSucceed();
    }

    /** A page about another mod is left out when that mod isn't there. */
    private static boolean needsNoAbsentMod(Resource page) {
        try (BufferedReader reader = page.openAsReader()) {
            return NEEDED_MOD.matcher(reader.lines().collect(Collectors.joining())).results()
                    .allMatch(mod -> ModList.get().isLoaded(mod.group(1)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The recipe stays hidden until somebody has one of each. So the page has to say that, and name the smaller Skyseed if it takes one. */
    public static void everyHiddenRecipeSaysHowToGetIt(GameTestHelper helper) {
        final JsonObject names = read("/assets/skyseed/lang/en_us.json");
        final Set<String> wrong = new TreeSet<>();
        for (final String theme : ModItems.SEEDS.keySet()) {
            final String page = theme.endsWith("_large") ? "large_" + theme.substring(0, theme.length() - "_large".length()) : theme;
            final String text = read("/assets/skyseed/patchouli_books/guide/en_us/entries/" + page + "_island.json").getAsJsonArray("pages").get(0)
                    .getAsJsonObject().get("text").getAsString().replace(names.get("item.skyseed." + theme + "_skyseed").getAsString(), "");
            if (!text.contains("Want the recipe?")) {
                wrong.add(page + " doesn't say how you get the recipe");
            }
            if (theme.contains("explore")) {
                continue; // it names its four lands in words
            }
            SEED.matcher(read("/data/skyseed/advancement/gathered_" + theme + ".json").toString()).results()
                    .map(seed -> names.get("item.skyseed." + seed.group(1)).getAsString()).filter(seed -> !text.contains(seed))
                    .forEach(seed -> wrong.add(page + " doesn't say that you need a " + seed));
        }
        helper.assertTrue(wrong.isEmpty(), "in the guide: " + wrong);
        helper.succeed();
    }

    /** With Quark every wood has a ladder of its own. */
    public static void everyLadderMakesALadderSeed(GameTestHelper helper) {
        final Set<String> missing = leftOut("ladders", item -> isBlock(item, LadderBlock.class));
        helper.assertTrue(missing.isEmpty(), "these ladders don't count: " + missing);
        helper.succeed();
    }

    /** Also the tall ones, such as a rose bush and a lilac. */
    public static void everyFlowerMakesAMeadowSeed(GameTestHelper helper) {
        final Set<String> missing = leftOut("flowers", item -> isBlock(item, FlowerBlock.class) || isBlock(item, TallFlowerBlock.class));
        helper.assertTrue(missing.isEmpty(), "these flowers don't count: " + missing);
        helper.succeed();
    }

    /** A Badlands island is full of coloured terracotta, and in newer versions of the game a chicken also lays brown and blue eggs. */
    public static void everyTerracottaAndEggCounts(GameTestHelper helper) {
        final Set<String> missing = leftOut("terracotta", item -> BuiltInRegistries.ITEM.getKey(item).getPath().matches("([a-z_]+_)?(?<!glazed_)terracotta"));
        missing.addAll(leftOut("eggs", EggItem.class::isInstance));
        helper.assertTrue(missing.isEmpty(), "these don't count: " + missing);
        helper.succeed();
    }

    private static boolean isBlock(Item item, Class<? extends Block> kind) {
        return item instanceof BlockItem block && kind.isInstance(block.getBlock());
    }

    /** What there is of a kind of item, in the game and in Quark, that isn't in our list {@code tag}. */
    private static Set<String> leftOut(String tag, Predicate<Item> kind) {
        final Set<Item> good = new HashSet<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, Ids.mod(tag))).forEach(item -> good.add(item.value()));
        return BuiltInRegistries.ITEM.stream().filter(item -> kind.test(item) && !good.contains(item))
                .map(item -> BuiltInRegistries.ITEM.getKey(item).toString()).filter(name -> name.startsWith("minecraft:") || name.startsWith("quark:"))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static JsonObject read(String path) {
        try (Reader file = new InputStreamReader(GuideRules.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(file).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A player who really joins, unlike a fake player: only then does the game hand out advancements. */
    static ServerPlayer join(ServerLevel level, GameProfile profile) {
        final CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        final ServerPlayer player =
                new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        final Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        NetworkRegistry.configureMockConnection(connection); // else NeoForge refuses to send it the mods' own packets
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }
}
