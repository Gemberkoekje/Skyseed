package dev.gemberkoekje.skyseed.worldgen.find;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Something small to find on an island that tells a little story: a camp somebody left, a cart that lost its load
 * (SURPRISEPLAN part A). One file in {@code data/<namespace>/skyseed/find/} is one find, for the small, the large and the
 * huge island of every terrain it names. {@link Finds} picks one for every throw.
 *
 * @param size how much ground it takes; a seed that is about its building only gets a {@code tiny} one
 * @param place whether it stands on the ground or hangs under the island
 * @param dimension where it comes
 * @param terrains the islands it comes on, by the name of their normal size ({@code forest}); empty = all of them
 * @param biomes the biomes it comes in, by id or {@code #tag}; empty = all of them
 * @param requires the mods it needs. Without them it is as if this file isn't there
 * @param designs the structure files it is built from, one of which is picked
 * @param vary for every part that varies the versions of it, one of which is picked
 * @param staysOak the blocks that stay oak in a certain kind of wood, because they look better that way
 * @param bedroll where a camp's bed is, so that a real one can take its place (see {@link Bedroll})
 * @param names what the animal of this find can be called; one is picked, and stands on its sign as well
 */
public record Find(Size size, Place place, String dimension, List<String> terrains, List<String> biomes, List<String> requires,
                   List<Design> designs, List<List<Version>> vary, Map<String, List<Id>> staysOak, Optional<Bedroll> bedroll,
                   List<String> names) {

    /** How much level ground a find needs, and at most how wide it is there. What hangs over the edge can reach further out. */
    public enum Size implements StringRepresentable {
        TINY("tiny", 3), SMALL("small", 5), MEDIUM("medium", 7);

        static final Codec<Size> CODEC = StringRepresentable.fromEnum(Size::values);
        private final String name;
        private final int widest;

        Size(String name, int widest) {
            this.name = name;
            this.widest = widest;
        }

        /** The most blocks it may measure in either direction. */
        public int widest() {
            return widest;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** Where a find belongs. */
    public enum Place implements StringRepresentable {
        GROUND("ground"), UNDER("under"), EDGE("edge");

        static final Codec<Place> CODEC = StringRepresentable.fromEnum(Place::values);
        private final String name;

        Place(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /**
     * A structure file to build a find from. The lowest layer of the file takes the place of the ground itself; what stands
     * on the ground starts one higher. A find that hangs is fixed to the island by the highest block in its file. A find at the
     * edge stands on the island with the row at the north side of its file, and everything south of that is outside.
     * {@code terrains} as in {@link Find}.
     */
    public record Design(Id structure, int weight, List<String> terrains) {
        static final Codec<Design> CODEC = RecordCodecBuilder.create(i -> i.group(
                Id.CODEC.fieldOf("structure").forGetter(Design::structure),
                Codec.INT.optionalFieldOf("weight", 1).forGetter(Design::weight),
                Codec.STRING.listOf().optionalFieldOf("terrains", List.of()).forGetter(Design::terrains)
        ).apply(i, Design::new));
    }

    /**
     * One version of a part that varies. {@code terrains} as in {@link Find}.
     *
     * @param swap which blocks become which others, and which loot tables
     * @param guest what is different about who belongs to the find, such as the coat of a dog
     * @param names what an animal can be called in this version, instead of the names of the find
     * @param signs the keys of what its signs say, from right to left as one stands in front. A sign with two lines has both keys, with
     *              a space between them. Sixty pixels fit on a line of a hanging sign and ninety on one of any other; the game
     *              cuts off the rest
     */
    public record Version(Map<Id, Id> swap, List<String> terrains, CompoundTag guest, List<String> names, List<String> signs) {
        static final Codec<Version> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.unboundedMap(Id.CODEC, Id.CODEC).optionalFieldOf("swap", Map.of()).forGetter(Version::swap),
                Codec.STRING.listOf().optionalFieldOf("terrains", List.of()).forGetter(Version::terrains),
                CompoundTag.CODEC.optionalFieldOf("guest", new CompoundTag()).forGetter(Version::guest),
                Codec.STRING.listOf().optionalFieldOf("names", List.of()).forGetter(Version::names),
                Codec.STRING.listOf().optionalFieldOf("signs", List.of()).forGetter(Version::signs)
        ).apply(i, Version::new));
    }

    /**
     * Where in the structure files the bed is that somebody left. The files hold carpets there. With Sophisticated Backpacks a
     * sleeping bag comes in their place, with the backpack it belongs to.
     */
    public record Bedroll(Vec3i pillow, Vec3i feet, Vec3i backpack) {
        static final Codec<Bedroll> CODEC = RecordCodecBuilder.create(i -> i.group(
                Vec3i.CODEC.fieldOf("pillow").forGetter(Bedroll::pillow),
                Vec3i.CODEC.fieldOf("feet").forGetter(Bedroll::feet),
                Vec3i.CODEC.fieldOf("backpack").forGetter(Bedroll::backpack)
        ).apply(i, Bedroll::new));
    }

    public static final Codec<Find> CODEC = RecordCodecBuilder.create(i -> i.group(
            Size.CODEC.fieldOf("size").forGetter(Find::size),
            Place.CODEC.optionalFieldOf("place", Place.GROUND).forGetter(Find::place),
            Codec.STRING.optionalFieldOf("dimension", "minecraft:overworld").forGetter(Find::dimension),
            Codec.STRING.listOf().optionalFieldOf("terrains", List.of()).forGetter(Find::terrains),
            Codec.STRING.listOf().optionalFieldOf("biomes", List.of()).forGetter(Find::biomes),
            Codec.STRING.listOf().optionalFieldOf("requires", List.of()).forGetter(Find::requires),
            Design.CODEC.listOf().fieldOf("designs").forGetter(Find::designs),
            Version.CODEC.listOf().listOf().optionalFieldOf("vary", List.of()).forGetter(Find::vary),
            Codec.unboundedMap(Codec.STRING, Id.CODEC.listOf()).optionalFieldOf("stays_oak", Map.of()).forGetter(Find::staysOak),
            Bedroll.CODEC.optionalFieldOf("bedroll").forGetter(Find::bedroll),
            Codec.STRING.listOf().optionalFieldOf("names", List.of()).forGetter(Find::names)
    ).apply(i, Find::new));

    /** Whether every mod it needs is there. */
    public boolean requiresPresent() {
        return requires.stream().allMatch(Lookup::modLoaded);
    }

    /** Whether it can come in this biome and dimension. */
    public boolean fits(Holder<Biome> biome, String dim) {
        return dimension.equals(dim) && (biomes.isEmpty() || biomes.stream().anyMatch(entry -> Lookup.biomeMatches(biome, entry)));
    }

    static boolean isOn(List<String> terrains, String terrain) {
        return terrains.isEmpty() || terrains.contains(terrain);
    }
}
