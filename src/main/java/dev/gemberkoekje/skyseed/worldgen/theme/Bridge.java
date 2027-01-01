package dev.gemberkoekje.skyseed.worldgen.theme;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Makes an island a long, thin strip of land that begins where the seed lands and runs away from the player. The ground follows the
 * biomes it passes over. See {@code BridgePlanner}.
 *
 * @param length how many blocks long it is, unless something is in the way
 * @param rest   after about how many blocks it is a bit wider each time, with a lantern and sometimes a tree
 */
public record Bridge(int length, int rest) {
    public static final Codec<Bridge> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(8, 128).fieldOf("length").forGetter(Bridge::length),
            Codec.intRange(8, 128).optionalFieldOf("rest", 18).forGetter(Bridge::rest)
    ).apply(i, Bridge::new));
}
