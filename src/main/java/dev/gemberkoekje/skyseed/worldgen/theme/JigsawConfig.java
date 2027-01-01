package dev.gemberkoekje.skyseed.worldgen.theme;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Jigsaw;
import net.minecraft.core.Direction;

import java.util.Optional;

/**
 * A theme's jigsaw building config: the generator levels a pad and assembles a structure from the
 * {@code pool} (a vanilla {@code worldgen/template_pool}) on the island, exactly like a vanilla
 * village. {@code target} is the start piece's anchor jigsaw name, {@code depth} the jigsaw recursion
 * limit (1 = just the start piece), {@code pad} the half-width of the room it needs (the ground is levelled in the shape of the building, see {@code Groundwork}),
 * {@code front} the side of the start piece where one goes in, as the piece was built: the ground slopes most gently there,
 * {@code ironGolems} how many golems to spawn at the centre once assembled (the Village Center's guard), and
 * {@code sink} how many blocks below the levelled surface to seat the structure (0 = flush on the pad; 1 buries
 * it one block under the island's own surface, so e.g. a temple roof hides under the sand and only its hole
 * shows), and {@code reach} the horizontal half-extent the post-assembly passes scan around the origin — the
 * connection-link pass and, when {@code reach > 0}, the path/bridge marker surfacing. It is
 * the size of the assembled structure, so a deep, sprawling jigsaw (a village, a fortress) must declare a reach
 * wide enough to cover where its pieces land; {@code 0} (the default) means a solid structure that lays no path
 * markers and links within the normal radius. Finally {@code capPrefix} / {@code capCount} bound a family of
 * elements: after the jigsaw assembles, any piece whose element name contains {@code capPrefix} beyond the cap
 * nearest the centre is dropped before stamping, so a trade post can run long streets full of fields yet keep its
 * shops to a handful (vanilla has no native per-element limit). The cap is {@code capCount}, unless {@code capMin}
 * is set in {@code [1, capCount)}, in which case the generator rolls a target in {@code [capMin, capCount]} from the
 * island RNG up front (so e.g. a trade post lands a reproducible-but-varied 2–4 shops). To <em>guarantee</em> the
 * count rather than only trim a surplus, make the lot pool entirely the capped element and set {@code capFiller} to
 * a pool of replacements (fields/gardens): the surplus lots beyond the cap are re-stamped from that pool, so the
 * planned number of shops always lands when that many lots placed. {@code capCount = 0} (the default) disables it,
 * and an empty {@code capFiller} drops the surplus instead. Finally {@code centerpiece} is an optional block stamped
 * at the very centre of the assembled structure (at the origin — the centre of the start piece's floor, where its
 * lantern sits), with any centre guard golem posted a couple of blocks aside: the Village Center's anvil capstone.
 * And {@code encase} is for a building that lies in the ground: how many blocks of rock there are at least round every
 * piece of it. Where the island is too thin or too low for that it grows, see {@code RockCasing}; {@code 0} is off.
 * {@code pillars} is for a building with a {@code reach} whose pieces hang over the edge by themselves, like those of the
 * fortress on their broken pillars: they get no dirt below them, a pillar that has ground under it goes on down to that
 * ground, and there are no path markers in it to surface. {@code layout} is what the way the pieces are put together has to
 * be like, see {@link Jigsaw.Layout}.
 */
public record JigsawConfig(Id pool, Id target, int depth, int pad, int ironGolems,
                           int sink, int reach, String capPrefix, int capCount, int capMin, String capFiller,
                           Optional<Id> centerpiece, boolean trestles, int stiltHeight, boolean excavate,
                           boolean traps, int encase, boolean pillars, Jigsaw.Layout layout, Direction front) {
    public static final Codec<JigsawConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
            Id.CODEC.fieldOf("pool").forGetter(JigsawConfig::pool),
            Id.CODEC.optionalFieldOf("target", Id.of("minecraft:bottom")).forGetter(JigsawConfig::target),
            Codec.INT.optionalFieldOf("depth", 1).forGetter(JigsawConfig::depth),
            Codec.INT.optionalFieldOf("pad", 6).forGetter(JigsawConfig::pad),
            Codec.INT.optionalFieldOf("iron_golems", 0).forGetter(JigsawConfig::ironGolems),
            Ground.CODEC.forGetter(jc -> new Ground(jc.sink, jc.encase, jc.trestles, jc.pillars, jc.front)),
            Codec.INT.optionalFieldOf("reach", 0).forGetter(JigsawConfig::reach),
            Codec.STRING.optionalFieldOf("cap_prefix", "").forGetter(JigsawConfig::capPrefix),
            Codec.INT.optionalFieldOf("cap_count", 0).forGetter(JigsawConfig::capCount),
            Codec.INT.optionalFieldOf("cap_min", 0).forGetter(JigsawConfig::capMin),
            Codec.STRING.optionalFieldOf("cap_filler", "").forGetter(JigsawConfig::capFiller),
            Id.CODEC.optionalFieldOf("centerpiece").forGetter(JigsawConfig::centerpiece),
            Jigsaw.Layout.CODEC.optionalFieldOf("layout", Jigsaw.Layout.ANY).forGetter(JigsawConfig::layout),
            // When > 0, the structure is a STILTED bayou build: it seats this many blocks above the pad and its
            // over-water/void floors + street lanes get wooden stilt legs + plank bridges down to the bed (a swamp
            // village over the water). See PathSurfacer.supportStilts + the over-water branch in resolve.
            Codec.INT.optionalFieldOf("stilt_height", 0).forGetter(JigsawConfig::stiltHeight),
            // When true, {@code sink} <em>sets the structure into the ground</em> instead of burying it: the levelled pad
            // drops to the sunk floor level, so a reused mod structure with an OPEN interior (a walled courtyard) seats
            // lower without the island's surface filling its courtyard with sand. The default (false) is the classic
            // "hide under the surface" sink — right for a skyseed structure that carves its own air (a buried temple).
            Codec.BOOL.optionalFieldOf("excavate", false).forGetter(JigsawConfig::excavate),
            // When true, run the post-assembly {@link dev.gemberkoekje.skyseed.worldgen.structure.Traps} pass, which
            // swaps this structure's baked WOOL markers (yellow→pressure plate, red→tripwire hook, lime→tripwire) for
            // their real support-dependent trap blocks. OPT-IN (default false) because the markers are plain vanilla
            // wool: a structure that places wool as DECORATION (a bandit-camp bedroll, a village bed) near its origin
            // would otherwise have it clobbered into a trap block. Only the desert/jungle temples set this.
            Codec.BOOL.optionalFieldOf("traps", false).forGetter(JigsawConfig::traps)
    ).apply(i, (pool, target, depth, pad, ironGolems, ground, reach, capPrefix, capCount, capMin, capFiller, centerpiece,
                layout, stiltHeight, excavate, traps) -> new JigsawConfig(pool, target, depth, pad, ironGolems, ground.sink(),
                reach, capPrefix, capCount, capMin, capFiller, centerpiece, ground.trestles(), stiltHeight, excavate, traps,
                ground.encase(), ground.pillars(), layout, ground.front())));

    /** How the building stands on its island, combined into one slot because a group can't have more than 16. All of them
     *  stay ordinary fields in the JSON. */
    private record Ground(int sink, int encase, boolean trestles, boolean pillars, Direction front) {
        static final MapCodec<Ground> CODEC = RecordCodecBuilder.mapCodec(c -> c.group(
                Codec.INT.optionalFieldOf("sink", 0).forGetter(Ground::sink),
                Codec.INT.optionalFieldOf("encase", 0).forGetter(Ground::encase),
                // When set, a {@code reach}-bounded floor left over the void gets WOODEN trestle legs (a mineshaft running
                // off the island edge) instead of the village's dirt foundation. See PathSurfacer.supportTrestles.
                Codec.BOOL.optionalFieldOf("trestles", false).forGetter(Ground::trestles),
                Codec.BOOL.optionalFieldOf("pillars", false).forGetter(Ground::pillars),
                Direction.CODEC.optionalFieldOf("front", Direction.NORTH).forGetter(Ground::front)
        ).apply(c, Ground::new));
    }

    /** A copy with a different {@code pool}, every other field preserved — for swapping in a dimension's pool variant. */
    public JigsawConfig withPool(Id newPool) {
        return new JigsawConfig(newPool, target, depth, pad, ironGolems, sink, reach,
                capPrefix, capCount, capMin, capFiller, centerpiece, trestles, stiltHeight, excavate, traps, encase, pillars, layout, front);
    }
}
