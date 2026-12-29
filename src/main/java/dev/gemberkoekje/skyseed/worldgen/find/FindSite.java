package dev.gemberkoekje.skyseed.worldgen.find;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;

/**
 * Which find an island got and where it stands. Together with the island itself this gives the same find to the last block,
 * so it is all that has to be saved with an island that is still growing.
 *
 * @param find the id of the find
 * @param seed what its design and its version follow from
 * @param x    the lowest corner of its box, in the world
 * @param turn how far it is turned, as the number of a {@link Rotation}
 */
public record FindSite(Id find, long seed, int x, int y, int z, int turn) {
    /** Saved with a growing island. Both Minecraft versions read and write it with this, so a world can move on. */
    public static final Codec<FindSite> CODEC = RecordCodecBuilder.create(i -> i.group(
            Id.CODEC.fieldOf("Id").forGetter(FindSite::find),
            Codec.LONG.fieldOf("Seed").forGetter(FindSite::seed),
            Codec.INT.fieldOf("X").forGetter(FindSite::x),
            Codec.INT.fieldOf("Y").forGetter(FindSite::y),
            Codec.INT.fieldOf("Z").forGetter(FindSite::z),
            Codec.INT.optionalFieldOf("Turn", 0).forGetter(FindSite::turn)
    ).apply(i, FindSite::new));

    FindSite(Id find, long seed, BlockPos corner, Rotation turn) {
        this(find, seed, corner.getX(), corner.getY(), corner.getZ(), turn.ordinal());
    }

    BlockPos corner() {
        return new BlockPos(x, y, z);
    }

    public Rotation rotation() {
        final Rotation[] all = Rotation.values();
        return all[Math.floorMod(turn, all.length)];
    }
}
