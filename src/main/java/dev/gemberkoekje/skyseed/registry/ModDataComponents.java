package dev.gemberkoekje.skyseed.registry;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.debugmenu.DebugChoice;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** What Skyseed's items remember. */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Skyseed.MODID);

    /** What a debug seed grows, as chosen in its menu. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DebugChoice>> DEBUG_CHOICE =
            COMPONENTS.registerComponentType("debug_choice",
                    builder -> builder.persistent(DebugChoice.CODEC).networkSynchronized(DebugChoice.STREAM_CODEC));

    private ModDataComponents() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }
}
