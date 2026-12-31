package dev.gemberkoekje.skyseed.client;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.growing.GrowingNow;
import dev.gemberkoekje.skyseed.growing.GrowthStage;
import dev.gemberkoekje.skyseed.network.IslandGrowingPayload;
import net.minecraft.client.Minecraft;
//? if >=26.1.2 {
/*import net.minecraft.server.level.ParticleStatus;
*///?} else {
import net.minecraft.client.ParticleStatus;
//?}
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
//? if <26.1.2 {
import org.joml.Vector3f;
//?}

import java.util.Optional;

/**
 * The particles around an island that grows: what fits the island, mixed with some glitter, above the ground that is there
 * already. There is more glitter while it waits for its building, and a burst when that appears. All of it is drawn by the
 * player's own game (see {@link IslandGrowingPayload}), so it goes on while the server is busy, and it is made of the game's own
 * particles, so a resource pack changes them too.
 */
@EventBusSubscriber(modid = Skyseed.MODID, value = Dist.CLIENT)
public final class GrowingIslands {
    /** One particle a tick for so many columns of the island. */
    private static final int COLUMNS_PER_PARTICLE = 25;
    private static final int FEWEST = 6;
    private static final int MOST = 60;
    /** How many times as many come in the burst at the end. */
    private static final int BURST = 10;
    /** An island is round and starts at its tip, so most columns of its box are empty at first. */
    private static final int TRIES = 8;

    /** While the ground rises, a layer comes every few ticks. What starts closer to the ground than this is buried at once. */
    private static final double RISING = 3;

    /** The dust gets one size larger for every so many blocks between it and the player; 4 is the largest the game has. */
    private static final double BLOCKS_PER_SIZE = 24;

    private static final int[] GLITTER = {0xffd84d, 0xfff3b0, 0x6dff8a};
    private static final int[] LEAF = {0x4f9a33, 0x86c94f, 0xb5dc6a};
    private static final int[] DROP = {0x3f8fe8, 0x8fd4ff, 0xe6f8ff};
    private static final int[] CRIMSON = {0xe03a3a, 0xff7a4d, 0x9a1f2e};
    private static final int[] WARPED = {0x2bd1b4, 0x8ff5dc, 0x14867a};
    private static final int[] CAP = {0xd63b34, 0xf4e6d4, 0xb892c9};
    private static final int[] ECHO = {0x19c4cf, 0x7ff0f0, 0x0d5a68};
    private static final int[] VIOLET = {0x8a3ff0, 0xc58bff, 0x5a22a8};
    private static final int[] SMOULDER = {0x8a8f98, 0xc9ccd2, 0xff8a3c};

    private GrowingIslands() {}

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        for (final IslandGrowingPayload island : GrowingNow.tick()) {
            draw(mc.level, island, share(mc.options.particles().get()));
        }
    }

    @SubscribeEvent
    static void onLeaveWorld(ClientPlayerNetworkEvent.LoggingOut event) {
        GrowingNow.forget();
    }

    @SubscribeEvent
    static void onOtherWorld(ClientPlayerNetworkEvent.Clone event) {
        GrowingNow.forget();
    }

    /** How much of it the player wants to see, by the game's own setting for particles. */
    private static float share(ParticleStatus wanted) {
        return switch (wanted) {
            case ALL -> 1;
            case DECREASED -> 0.4f;
            case MINIMAL -> 0;
        };
    }

    private static void draw(ClientLevel level, IslandGrowingPayload island, float share) {
        final int columns = (island.max().getX() - island.min().getX() + 1) * (island.max().getZ() - island.min().getZ() + 1);
        final int atOnce = Mth.clamp(columns / COLUMNS_PER_PARTICLE, FEWEST, MOST) * (island.stage() == GrowthStage.DONE ? BURST : 1);
        final RandomSource random = level.getRandom();
        for (int i = 0; i < atOnce * share; i++) {
            surface(level, island, random).ifPresent(top -> {
                one(level, island, top, random);
                if (random.nextInt(island.stage() == GrowthStage.GROUND ? 4 : 2) == 0) {
                    add(level, sparkle(top, random), top, 1 + random.nextDouble() * 2.5, 0, 0, 0, random);
                }
            });
        }
    }

    /** The highest block in one of the columns, of what is there already. */
    private static Optional<BlockPos> surface(ClientLevel level, IslandGrowingPayload island, RandomSource random) {
        for (int i = 0; i < TRIES; i++) {
            final int x = Mth.nextInt(random, island.min().getX(), island.max().getX());
            final int z = Mth.nextInt(random, island.min().getZ(), island.max().getZ());
            final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(x, island.max().getY(), z);
            for (; at.getY() >= island.min().getY(); at.move(0, -1, 0)) {
                if (!level.getBlockState(at).isAir()) {
                    return Optional.of(at.immutable());
                }
            }
        }
        return Optional.empty();
    }

    private static void one(ClientLevel level, IslandGrowingPayload island, BlockPos top, RandomSource random) {
        final double side = (random.nextDouble() - 0.5) * 0.1;
        final double up = 1 + random.nextDouble() * 1.5 + (island.stage() == GrowthStage.GROUND ? random.nextDouble() * RISING : 0);
        final boolean other = random.nextInt(3) == 0;
        switch (island.look()) {
            case LEAVES -> add(level, dust(LEAF, top, random), top, up + 1, side, 0, side, random);
            case PETALS -> add(level, ParticleTypes.CHERRY_LEAVES, top, up + 1.5, side, 0, side, random);
            case SNOW -> add(level, ParticleTypes.SNOWFLAKE, top, up + 1.5, side, -0.05, side, random);
            case EMBERS -> add(level, other ? ParticleTypes.LAVA : ParticleTypes.FLAME, top, up, side / 2, 0.05 + random.nextDouble() * 0.05, side / 2, random);
            case SPORES -> add(level, dust(level.getBlockState(top).is(Blocks.WARPED_NYLIUM) ? WARPED : CRIMSON, top, random), top, up, side, 0, side, random);
            case SOULS -> add(level, other ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME, top, up, side / 2, 0.05, side / 2, random);
            case ASH -> add(level, other ? ParticleTypes.LARGE_SMOKE : dust(SMOULDER, top, random), top, up, side / 2, 0.03, side / 2, random);
            case STARS -> add(level, other ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.END_ROD, top, up, side / 2, 0.03, side / 2, random);
            case TEARS -> add(level, other ? ParticleTypes.FALLING_OBSIDIAN_TEAR : dust(VIOLET, top, random), top, up, side, 0, side, random);
            case MAGIC -> add(level, other ? dust(VIOLET, top, random) : ParticleTypes.WITCH, top, up, 0, 0.1, 0, random);
            case WATER -> add(level, dust(DROP, top, random), top, up, side, 0, side, random);
            case MYCELIUM -> add(level, dust(CAP, top, random), top, up, side, 0, side, random);
            case SPARKS -> add(level, other ? ParticleTypes.GLOW : ParticleTypes.ELECTRIC_SPARK, top, up, side * 3, 0.1, side * 3, random);
            case ECHOES -> add(level, other ? ParticleTypes.SCULK_SOUL : dust(ECHO, top, random), top, up, side / 2, 0.04, side / 2, random);
            case CRUMBS -> add(level, dust(groundColours(level, top), top, random), top, up, side, 0, side, random);
            case SPARKLES -> add(level, sparkle(top, random), top, up, 0, 0, 0, random);
        }
    }

    /** What a seed gives off, and glitter that you can see from farther away. */
    private static ParticleOptions sparkle(BlockPos top, RandomSource random) {
        return random.nextInt(3) == 0 ? ParticleTypes.HAPPY_VILLAGER : dust(GLITTER, top, random);
    }

    /** Dust as it whirls up from this ground: its colour on a map, and that a bit lighter and darker so that it stands out. */
    private static int[] groundColours(ClientLevel level, BlockPos top) {
        final int onMap = level.getBlockState(top).getMapColor(level, top).col;
        final int colour = onMap == 0 ? 0x8c8c8c : onMap; // some blocks, such as glass, aren't on a map
        return new int[]{colour, (colour & 0xfefefe) / 2 + 0x7f7f7f, (colour & 0xfcfcfc) / 4 * 3};
    }

    /** Larger when it is far away, or a huge island would grow in specks. */
    private static ParticleOptions dust(int[] colours, BlockPos top, RandomSource random) {
        final int colour = colours[random.nextInt(colours.length)];
        final double away = Math.sqrt(Minecraft.getInstance().player.blockPosition().distSqr(top));
        final float size = (float) Math.min(4, 0.8 + random.nextFloat() + away / BLOCKS_PER_SIZE);
        //? if >=26.1.2 {
        /*return new DustParticleOptions(colour, size);*/
        //?} else {
        return new DustParticleOptions(new Vector3f(colour >> 16 & 255, colour >> 8 & 255, colour & 255).div(255), size);
        //?}
    }

    /** Also when it is far away: the game leaves particles out beyond 32 blocks, and a seed goes farther than that. */
    private static void add(ClientLevel level, ParticleOptions what, BlockPos top, double up, double dx, double dy, double dz, RandomSource random) {
        final double x = top.getX() + random.nextDouble();
        final double z = top.getZ() + random.nextDouble();
        //? if >=26.1.2 {
        /*level.addParticle(what, true, false, x, top.getY() + up, z, dx, dy, dz);*/
        //?} else {
        level.addParticle(what, true, x, top.getY() + up, z, dx, dy, dz);
        //?}
    }
}
