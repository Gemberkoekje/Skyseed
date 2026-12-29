package dev.gemberkoekje.skyseed.worldgen.find;

import com.mojang.serialization.Codec;
import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.compat.Entities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;*/
//?} else {
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.npc.WanderingTrader;
//?}

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Whoever belongs to a find: a cat, a trader with a llama, an armour stand. They are in the structure file, with everything
 * that matters about them, and come once the island is there. What the file leaves open, such as the colour of a cat, is up
 * to the game, as with any animal that spawns there.
 */
public final class FindGuests {
    /** How far a trader goes from what he sells. */
    private static final int STALL = 5;
    private static final Codec<String> TYPE = Codec.STRING.fieldOf("id").codec();

    private FindGuests() {}

    /** What {@code guest} is, or nothing if this game doesn't know it. */
    public static Optional<EntityType<?>> type(CompoundTag guest) {
        return TYPE.parse(NbtOps.INSTANCE, guest).result().flatMap(EntityType::byString);
    }

    /**
     * {@code guest} with a coat that suits {@code biome}. The game would look at the biome of the world, and a debug seed can
     * grow an island of another one there.
     */
    static CompoundTag suited(ServerLevel level, CompoundTag guest, Holder<Biome> biome) {
        if (type(guest).filter(EntityType.WOLF::equals).isPresent()) {
            guest.putString("variant", Entities.wolfCoat(level, biome));
        }
        return guest;
    }

    /** Write the name of the find on every sign of it. */
    public static void writeName(ServerLevel level, PlacedFind find) {
        find.name().ifPresent(name -> find.blocks().keySet().forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
                sign.updateText(text -> text.setMessage(1, Component.literal(name)), true);
            }
        }));
    }

    /** Bring everybody who belongs to {@code find}. A trader has his llama on a lead, so that they leave together. */
    public static List<Entity> arrive(ServerLevel level, PlacedFind find) {
        final List<Entity> here = new ArrayList<>();
        find.guests().forEach(guest -> arrive(level, guest, find.name()).ifPresent(here::add));
        here.stream().filter(WanderingTrader.class::isInstance).findFirst().ifPresent(trader -> here.stream()
                .filter(TraderLlama.class::isInstance).map(TraderLlama.class::cast).forEach(llama -> llama.setLeashedTo(trader, true)));
        return here;
    }

    private static Optional<Entity> arrive(ServerLevel level, PlacedFind.Guest guest, Optional<String> name) {
        final Optional<Entity> made = type(guest.nbt()).map(type -> Entities.create(type, level));
        if (made.isEmpty()) {
            Skyseed.LOGGER.warn("[skyseed] nobody came to the find at {}: {}", guest.cell().toShortString(), guest.nbt());
            return made;
        }
        final Entity entity = made.get();
        place(level, entity, guest);
        if (entity instanceof Mob mob) {
            Entities.finishSpawn(mob, level, guest.cell()); // the game picks a coat first, and then the file has its say
        }
        Entities.change(entity, guest.nbt());
        place(level, entity, guest); // the file doesn't know how the find is turned
        if (entity instanceof WanderingTrader trader) {
            Entities.keepNear(trader, guest.cell(), STALL);
        }
        if (entity instanceof Mob) {
            name.ifPresent(given -> entity.setCustomName(Component.literal(given)));
        }
        return level.addFreshEntity(entity) ? made : Optional.empty();
    }

    /** In the middle of its block, on top of what lies there, such as a rug or a slab. */
    private static void place(ServerLevel level, Entity entity, PlacedFind.Guest guest) {
        final BlockPos cell = guest.cell();
        final VoxelShape floor = level.getBlockState(cell).getCollisionShape(level, cell);
        final double up = floor.isEmpty() ? 0 : floor.max(Direction.Axis.Y);
        Entities.place(entity, cell.getX() + 0.5, cell.getY() + up, cell.getZ() + 0.5, guest.yaw(), 0);
        if (entity instanceof LivingEntity living) {
            living.setYBodyRot(guest.yaw());
            living.setYHeadRot(guest.yaw());
        }
    }
}
