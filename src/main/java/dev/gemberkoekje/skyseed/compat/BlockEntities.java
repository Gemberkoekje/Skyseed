package dev.gemberkoekje.skyseed.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
//? if >=26.1.2 {
/*import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;*/
//?}

/** Fills a block that is in the world already with what a structure file says is in it. How to do that changed in 26.1. */
public final class BlockEntities {
    private BlockEntities() {}

    /** Give the block at {@code pos} the contents {@code nbt}; does nothing if that block can't hold any. */
    public static void load(ServerLevel level, BlockPos pos, CompoundTag nbt) {
        final BlockEntity at = level.getBlockEntity(pos);
        if (at == null) {
            return;
        }
        //? if >=26.1.2 {
        /*at.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), nbt));*/
        //?} else {
        at.loadWithComponents(nbt, level.registryAccess());
        //?}
        at.setChanged();
    }
}
