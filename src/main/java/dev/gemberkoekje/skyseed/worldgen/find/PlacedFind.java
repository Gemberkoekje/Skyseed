package dev.gemberkoekje.skyseed.worldgen.find;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A find that has its place on a planned island. Its blocks are part of the plan, so they grow along with the island; what
 * is in here is for finishing it.
 *
 * @param site which find this is and where, to save with the island
 * @param box the room it takes; trees keep out of it
 * @param blocks its own blocks, bottom up
 * @param contents what the chests and barrels among them hold
 * @param bed where a real sleeping bag may take the place of the carpets
 * @param guests who comes to it once the island is there
 * @param name what they are called, and what is on its sign
 * @param signs the keys of the other texts on its signs
 */
public record PlacedFind(FindSite site, BoundingBox box, Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> contents,
                         Optional<Bed> bed, List<Guest> guests, Optional<String> name, Map<BlockPos, String> signs) {
    /** The places of {@link Find.Bedroll} in the world. */
    public record Bed(BlockPos pillow, BlockPos feet, BlockPos backpack) {}

    /** An animal, a trader or an armour stand: the block it stands in, where it looks, and everything else about it. */
    public record Guest(BlockPos cell, float yaw, CompoundTag nbt) {}
}
