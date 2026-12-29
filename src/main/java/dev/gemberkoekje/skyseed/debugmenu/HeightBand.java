package dev.gemberkoekje.skyseed.debugmenu;

import dev.gemberkoekje.skyseed.worldgen.theme.BiomeOverride;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * A height from which (or down to which) an island is different: rocky has other stone and ores at 8 or lower.
 *
 * @param y the last height that counts
 * @param upwards whether the heights above {@code y} count, instead of those below it
 */
public record HeightBand(int y, boolean upwards) {

    /** How a {@link DebugChoice} names this band. */
    public String code() {
        return y + (upwards ? "+" : "-");
    }

    /** The heights that change an island in every biome, lowest first. */
    public static List<HeightBand> of(List<BiomeOverride> bands) {
        return bands.stream()
                .filter(band -> band.biomes().isEmpty() && band.dimension().isEmpty())
                .flatMap(band -> Stream.concat(
                        band.maxY().stream().map(y -> new HeightBand(y, false)),
                        band.minY().stream().map(y -> new HeightBand(y, true))))
                .distinct()
                .sorted(Comparator.comparingInt(HeightBand::y))
                .toList();
    }
}
