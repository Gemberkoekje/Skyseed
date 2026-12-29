package dev.gemberkoekje.skyseed.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;
//? if >=26.1.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;*/
//?} else {
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.WolfVariants;
//?}

import java.util.Set;

/**
 * Version-volatile entity creation/placement, isolated behind stable signatures. 26.1.2 renamed
 * {@code Entity.moveTo} → {@code snapTo}, and moved the spawn reason into {@code EntityType.create} (it gained a
 * required {@code EntitySpawnReason} argument). Both swaps live here so the generator never names either. See
 * {@code REFACTORPLAN.md} §2.7.
 */
public final class Entities {
    private Entities() {}

    /** Create an entity for direct placement (the spawn reason became a required {@code create} arg in 26.1.2). */
    @Nullable
    public static <T extends Entity> T create(EntityType<T> type, ServerLevel level) {
        //? if >=26.1.2 {
        /*return type.create(level, net.minecraft.world.entity.EntitySpawnReason.SPAWNER);*/
        //?} else {
        return type.create(level);
        //?}
    }

    /** Snap {@code e} to a position + rotation ({@code Entity.moveTo} was renamed {@code snapTo} in 26.1.2). */
    public static void place(Entity e, double x, double y, double z, float yRot, float xRot) {
        //? if >=26.1.2 {
        /*e.snapTo(x, y, z, yRot, xRot);*/
        //?} else {
        e.moveTo(x, y, z, yRot, xRot);
        //?}
    }

    /** Let the game decide what is still open about a mob that is about to spawn, such as its coat. */
    public static void finishSpawn(Mob mob, ServerLevel level, BlockPos pos) {
        //? if >=26.1.2 {
        /*EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);*/
        //?} else {
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
        //?}
    }

    /** Everything the game saves about {@code e}. */
    public static CompoundTag save(Entity e) {
        //? if >=26.1.2 {
        /*final TagValueOutput all = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, e.registryAccess());
        e.saveWithoutId(all);
        return all.buildResult();*/
        //?} else {
        return e.saveWithoutId(new CompoundTag());
        //?}
    }

    /** Give {@code e} what {@code nbt} says about it. Everything else stays as it is, as with the {@code /data merge} command. */
    public static void change(Entity e, CompoundTag nbt) {
        final CompoundTag all = save(e);
        all.merge(nbt);
        //? if >=26.1.2 {
        /*e.load(TagValueInput.create(ProblemReporter.DISCARDING, e.registryAccess(), all));*/
        //?} else {
        e.load(all);
        //?}
    }

    /** The coat the game gives a wolf in {@code biome}, by the name it is saved under, such as {@code minecraft:spotted}. */
    public static String wolfCoat(ServerLevel level, Holder<Biome> biome) {
        //? if >=26.1.2 {
        /*return VariantUtils.selectVariantToSpawn(new SpawnContext(BlockPos.ZERO, level, level.environmentAttributes(), biome),
                Registries.WOLF_VARIANT).orElseThrow().key().identifier().toString();*/
        //?} else {
        return WolfVariants.getSpawnVariant(level.registryAccess(), biome).unwrapKey().orElseThrow().location().toString();
        //?}
    }

    /** Let {@code mob} come back when it is more than {@code blocks} away from {@code pos}. Only some mobs do. */
    public static void keepNear(Mob mob, BlockPos pos, int blocks) {
        //? if >=26.1.2 {
        /*mob.setHomeTo(pos, blocks);*/
        //?} else {
        mob.restrictTo(pos, blocks);
        //?}
    }

    /** The marks on {@code e}, those of the {@code /tag} command ({@code getTags} was renamed in 26.1). */
    public static Set<String> tags(Entity e) {
        //? if >=26.1.2 {
        /*return e.entityTags();*/
        //?} else {
        return e.getTags();
        //?}
    }
}
