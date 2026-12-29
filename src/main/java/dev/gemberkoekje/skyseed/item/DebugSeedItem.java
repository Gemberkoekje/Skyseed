package dev.gemberkoekje.skyseed.item;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Players;
import dev.gemberkoekje.skyseed.debugmenu.DebugChoice;
import dev.gemberkoekje.skyseed.debugmenu.DebugTexts;
import dev.gemberkoekje.skyseed.entity.IslandSeedEntity;
import dev.gemberkoekje.skyseed.registry.ModDataComponents;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.LivingEntity;*/
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=26.1.2 {
/*import net.minecraft.world.item.component.TooltipDisplay;*/
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The seed for testing: left-click opens a menu with every island, size, biome and rare building, and from then on this
 * seed grows exactly what was chosen, throw after throw. It is thrown like every other seed.
 *
 * <p>The menu opens in the player's own game ({@code SkyseedClientEvents}); that left-click never reaches the server. The
 * methods below make sure of the rest: with this seed in hand nobody breaks a block or hits a mob.
 */
public class DebugSeedItem extends IslandSeedItem {

    public DebugSeedItem(Properties properties) {
        super(properties, DebugChoice.DEFAULT.theme());
    }

    /** What {@code stack} was told to grow, if it was told anything yet. */
    public static Optional<DebugChoice> choice(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.DEBUG_CHOICE.get()));
    }

    /**
     * Tell the debug seed in {@code player}'s main hand what to grow. Called with what the player's game sent, so
     * {@code choice} can be anything.
     */
    public static void choose(Player player, ServerLevel level, DebugChoice choice) {
        final ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof DebugSeedItem)) {
            return;
        }
        if (choice.force(level.registryAccess()).isEmpty()) {
            Players.actionBar(player, DebugTexts.text("not_here"));
            return;
        }
        stack.set(ModDataComponents.DEBUG_CHOICE.get(), choice);
    }

    @Override
    public boolean load(IslandSeedEntity seed, ItemStack stack, Player thrower, ServerLevel level) {
        final DebugChoice choice = choice(stack).orElse(DebugChoice.DEFAULT);
        // Checked again: a mod may be gone since the choice was made, and in creative a player's game can make up any item.
        final Optional<DebugForce> force = choice.force(level.registryAccess());
        if (force.isEmpty()) {
            Players.actionBar(thrower, DebugTexts.text("not_here"));
            return false;
        }
        seed.setTheme(choice.theme());
        seed.setForcedBiome(choice.biome().isEmpty() ? null : Id.of(choice.biome()));
        seed.setForce(force.get());
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return choice(stack).map(DebugTexts::seedName).orElseGet(() -> super.getName(stack));
    }

    //? if >=26.1.2 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, lines, flag);
        describe(stack, context, lines);
    }*/
    //?} else {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        describe(stack, context, lines::add);
    }
    //?}

    private static void describe(ItemStack stack, TooltipContext context, Consumer<Component> lines) {
        final var registries = context.registries();
        if (registries != null && choice(stack).filter(choice -> DebugTexts.never(choice, registries)).isPresent()) {
            lines.accept(DebugTexts.text("never").withStyle(ChatFormatting.GOLD));
        }
        lines.accept(DebugTexts.text("how_to_use").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return true;
    }

    //? if >=26.1.2 {
    /*@Override
    public boolean canDestroyBlock(ItemStack stack, BlockState state, Level level, BlockPos pos, LivingEntity user) {
        return false;
    }*/
    //?} else {
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }
    //?}
}
