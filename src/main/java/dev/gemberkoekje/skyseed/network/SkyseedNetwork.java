package dev.gemberkoekje.skyseed.network;

import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.entity.IslandSeedEntity;
import dev.gemberkoekje.skyseed.growing.GrowingNow;
import dev.gemberkoekje.skyseed.item.DebugSeedItem;
import dev.gemberkoekje.skyseed.item.IslandSeedItem;
import dev.gemberkoekje.skyseed.where.WhereReceived;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registers and handles the packets a Skyseed sends when it is thrown, or told what to grow (the debug seed), and those
 *  about the islands that grow. The server is authoritative: it spawns the seed. */
public final class SkyseedNetwork {
    private SkyseedNetwork() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(SkyseedNetwork::onRegister);
    }

    private static void onRegister(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ThrowSeedPayload.TYPE, ThrowSeedPayload.STREAM_CODEC, SkyseedNetwork::handleThrow);
        registrar.playToServer(ChooseDebugSeedPayload.TYPE, ChooseDebugSeedPayload.STREAM_CODEC, SkyseedNetwork::handleChoose);
        registrar.playToClient(IslandGrowingPayload.TYPE, IslandGrowingPayload.STREAM_CODEC,
                (pkt, ctx) -> ctx.enqueueWork(() -> GrowingNow.receive(pkt)));
        // A player without JEI has no use for this, so their game doesn't ask for it, and the server doesn't send it.
        if (Lookup.isServer() || Lookup.modLoaded("jei")) {
            registrar.optional().playToClient(WhereItGrowsPayload.TYPE, WhereItGrowsPayload.STREAM_CODEC,
                    (pkt, ctx) -> ctx.enqueueWork(() -> WhereReceived.set(pkt.list())));
        }
    }

    private static void handleChoose(ChooseDebugSeedPayload pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer player && player.level() instanceof ServerLevel level) {
                DebugSeedItem.choose(player, level, pkt.choice());
            }
        });
    }

    private static void handleThrow(ThrowSeedPayload pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) {
                return;
            }
            if (!player.mayBuild()) {
                return; // a spectator or a player in adventure mode; the item refuses it as well, a changed client may not
            }
            final InteractionHand hand = pkt.hand() == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            final ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof IslandSeedItem seedItem)) {
                return; // the player isn't holding a seed in that hand any more — ignore
            }
            // heldTicks is client-controlled (VAR_INT, can be negative). Clamp to [0,1] at BOTH ends — a negative value
            // would otherwise yield negative power, hence a negative classic-throw velocity (seed launched backwards)
            // and a negative sound pitch.
            final float power = Math.max(0.0F, Math.min(1.0F, pkt.heldTicks() / (float) IslandSeedItem.CHARGE_TICKS));

            final IslandSeedEntity seed = new IslandSeedEntity(level, player);
            seed.setItem(stack);
            if (!seedItem.load(seed, stack, player, level)) {
                return;
            }

            if (pkt.precise()) {
                // Reject a non-finite (NaN/Infinity) target before it reaches the distance clamp below: NaN makes the
                // `distanceTo > MAX` comparison false, so a tampered client could otherwise skip the clamp entirely and
                // (via blockPosition() flooring NaN to 0) force the island to grow at world origin.
                if (!Double.isFinite(pkt.tx()) || !Double.isFinite(pkt.ty()) || !Double.isFinite(pkt.tz())) {
                    return;
                }
                final Vec3 eye = player.getEyePosition();
                Vec3 target = new Vec3(pkt.tx(), pkt.ty(), pkt.tz());
                // Anti-cheat: never trust a target further than the max range, clamp along its direction.
                if (eye.distanceTo(target) > IslandSeedItem.MAX_DISTANCE + 2.0) {
                    target = eye.add(target.subtract(eye).normalize().scale(IslandSeedItem.MAX_DISTANCE));
                }
                seed.setPreciseTarget(target);
                seed.setDeltaMovement(IslandSeedItem.requiredVelocity(seed.position(), target));
                seed.hurtMarked = true; // force a velocity sync to clients (hasImpulse was removed in 26.1.2)
            } else {
                final float velocity = IslandSeedItem.MIN_VELOCITY + power * (IslandSeedItem.MAX_VELOCITY - IslandSeedItem.MIN_VELOCITY);
                seed.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
            }

            level.addFreshEntity(seed);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.6F, 0.7F + power * 0.6F);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            stack.consume(1, player);
        });
    }
}
