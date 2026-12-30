package dev.gemberkoekje.skyseed.client;

import dev.gemberkoekje.skyseed.LateSave;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.SkyseedClientConfig;
import dev.gemberkoekje.skyseed.compat.Ids;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.registry.ModEntities;
import dev.gemberkoekje.skyseed.where.WhereItGrows;
import dev.gemberkoekje.skyseed.where.WhereReceived;
import net.minecraft.client.Minecraft;
//? if <26.1.2 {
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
//?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.lang.ref.WeakReference;

/** Client-only event handlers (NeoForge auto-routes each to the mod or game bus by event type). */
@EventBusSubscriber(modid = Skyseed.MODID, value = Dist.CLIENT)
public final class SkyseedClientEvents {
    private static final ResourceKey<WorldPreset> SKYBLOCK_PRESET =
            ResourceKey.create(Registries.WORLD_PRESET, Ids.mod("skyblock"));

    private static final LateSave<Boolean> PRECISE_THROW = new LateSave<>("the throw mode", SkyseedClientConfig.PRECISE_THROW,
            SkyseedClientConfig.PRECISE_THROW::set, SkyseedClientConfig.SPEC::save);

    // Track the last screen we defaulted, so we set the type once per screen (not on every resize).
    private static WeakReference<Screen> defaulted = new WeakReference<>(null);

    private SkyseedClientEvents() {}

    @SubscribeEvent
    static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        // 26.1.2 reworked the model bake: getModels() (a Map<ModelResourceLocation, BakedModel>) became
        // getBakingResult().itemStackModels(), a mutable Map keyed by the item's plain Identifier — ModelResourceLocation
        // is gone, and inventory item models are now looked up by item id directly.
        //? if >=26.1.2 {
        /*final var itemModels = event.getBakingResult().itemStackModels();
        // The debug seed looks like the seed of the island it was told to grow.
        final var plain = itemModels.get(Ids.mod("debug_skyseed"));
        if (plain != null) {
            itemModels.put(Ids.mod("debug_skyseed"), (output, stack, resolver, context, level, owner, seed) ->
                    DebugSeedItem.choice(stack).map(choice -> itemModels.get(Ids.mod(choice.theme().path() + "_skyseed")))
                            .orElse(plain).update(output, stack, resolver, context, level, owner, seed));
        }*/
        //?} else {
        final var models = event.getModels();
        // Bridge the side-loaded guide model (registered 'standalone' in onRegisterAdditionalModels) to the inventory
        // key Modonomicon's 1.21.1 book renderer looks up, so the guide book shows the Almanac instead of a missing model.
        final var guide = models.get(new ModelResourceLocation(Ids.mod("item/guide"), "standalone"));
        if (guide != null) {
            models.put(ModelResourceLocation.inventory(Ids.mod("guide")), guide);
        }
        // The debug seed looks like the seed of the island it was told to grow.
        final BakedModel plain = models.get(ModelResourceLocation.inventory(Ids.mod("debug_skyseed")));
        if (plain != null) {
            models.put(ModelResourceLocation.inventory(Ids.mod("debug_skyseed")), new BakedModelWrapper<>(plain) {
                @Override
                public ItemOverrides getOverrides() {
                    return new ItemOverrides() {
                        @Override
                        public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                            return DebugSeedItem.choice(stack).map(choice -> models.get(ModelResourceLocation.inventory(
                                    Ids.mod(choice.theme().path() + "_skyseed")))).orElse(plain);
                        }
                    };
                }
            });
        }
        //?}
    }

    //? if <26.1.2 {
    @SubscribeEvent
    static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        // skyseed:guide is not a registered item, so its model isn't baked by default. Modonomicon's 1.21.1 book
        // renderer resolves the book's `model` via getModel(new ModelResourceLocation(book.getModel(),"inventory")),
        // so force the guide model loaded + baked here, then bridge it to that inventory key in onModifyBakingResult.
        // RegisterAdditional only accepts the 'standalone' variant — register skyseed:item/guide (= models/item/guide.json).
        // (On 26.1.2 the generated items/guide.json definition covers this; that client loads every items/ definition.)
        event.register(new ModelResourceLocation(Ids.mod("item/guide"), "standalone"));
    }
    //?}

    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // ThrownItemRenderer draws the projectile as its item (the dirt-ball icon), like a snowball.
        event.registerEntityRenderer(ModEntities.ISLAND_SEED.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(SkyseedKeyMappings.TOGGLE_THROW_MODE);
    }

    /**
     * Left-click with the debug seed opens its menu, whatever the player looks at. The game asks this before it swings,
     * hits or breaks anything, so none of that happens.
     */
    @SubscribeEvent
    static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        final Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || mc.player == null || mc.player.isSpectator()
                || !(mc.player.getMainHandItem().getItem() instanceof DebugSeedItem)) {
            return;
        }
        event.setSwingHand(false);
        event.setCanceled(true);
        mc.setScreen(new DebugSeedScreen(mc.player.getMainHandItem(), mc.player.level().registryAccess()));
    }

    /** Toggle Classic <-> Precise throw mode on keypress, persist it, and confirm via the actionbar. */
    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        while (SkyseedKeyMappings.TOGGLE_THROW_MODE.consumeClick()) {
            final boolean precise = !PRECISE_THROW.get();
            PRECISE_THROW.set(precise);
            final Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                // displayClientMessage was removed from Player in 26.1.2; the Gui overlay (action bar) works on both.
                mc.gui.setOverlayMessage(
                        Component.translatable(precise ? "skyseed.throw_mode.precise" : "skyseed.throw_mode.classic"), false);
            }
        }
        PRECISE_THROW.tick();
    }

    /**
     * What grows where belongs to the world the player leaves; the next one may have other islands. And the game may be about
     * to close, so the throw mode has to be saved now.
     */
    @SubscribeEvent
    static void onLeaveWorld(ClientPlayerNetworkEvent.LoggingOut event) {
        WhereReceived.set(WhereItGrows.NOTHING);
        PRECISE_THROW.saveNow();
    }

    /** Pre-select the Skyblock world type when the create-world screen first opens (still switchable), unless a setting says no. */
    @SubscribeEvent
    static void onCreateWorldScreen(ScreenEvent.Init.Post event) {
        if (!SkyseedClientConfig.SKYBLOCK_FIRST.get()
                || !(event.getScreen() instanceof CreateWorldScreen screen) || defaulted.get() == screen) {
            return;
        }
        defaulted = new WeakReference<>(screen);
        WorldCreationUiState ui = screen.getUiState();
        for (WorldCreationUiState.WorldTypeEntry entry : ui.getNormalPresetList()) {
            if (entry.preset().is(SKYBLOCK_PRESET)) {
                ui.setWorldType(entry);
                ui.setGenerateStructures(false); // a skyblock void shouldn't have structures floating in it
                break;
            }
        }
    }
}
