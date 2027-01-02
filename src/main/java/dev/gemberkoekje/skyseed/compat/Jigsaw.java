package dev.gemberkoekje.skyseed.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Version-volatile jigsaw assembly, isolated behind a stable signature.
 *
 * <p>{@code JigsawPlacement.generateJigsaw}'s parameter list changes occasionally between versions; routing the one
 * call site through here keeps that churn out of {@code GenerationJob}.
 */
public final class Jigsaw {

    /** Local position of the {@code minecraft:bottom} anchor jigsaw in the Ruined-Portal templates
     *  ({@code RuinedPortalTemplates.anchor}) — the block {@link #placeSinglePiece} seats at {@code origin}. */
    private static final BlockPos ANCHOR_LOCAL = new BlockPos(3, 0, 4);

    private Jigsaw() {
    }

    /**
     * What a theme asks of the layout of its structure. The game drops a piece that doesn't fit and has no say over how
     * often it uses one, so with this the structure is put together again, up to {@link #TRIES} times, until every connector
     * leads to another piece, no piece is further than {@code within} blocks from the middle ({@code 0} is as far as it
     * likes), and no piece with one of {@code once} in its name is there twice. A theme gives one such name or a list of them.
     * If none of the structures is right the first one stays.
     *
     * <p>With {@code unturned} the first piece stands as it was built. The game turns one of four ways, so a try is right one
     * time in four, and all of them go wrong once in a hundred million. It is for machines of another mod that can't be turned.
     */
    public record Layout(int within, List<String> once, boolean unturned) {
        /** Take the structure as it comes. */
        public static final Layout ANY = new Layout(0, List.of(), false);
        private static final int TRIES = 64;

        public static final Codec<Layout> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("within", 0).forGetter(Layout::within),
                Codec.withAlternative(Codec.STRING.listOf(), Codec.STRING, List::of)
                        .optionalFieldOf("once", List.of()).forGetter(Layout::once),
                Codec.BOOL.optionalFieldOf("unturned", false).forGetter(Layout::unturned)
        ).apply(i, Layout::new));

        private boolean fits(List<StructurePiece> pieces, StructureTemplateManager templates, BlockPos origin) {
            if (unturned && !pieces.isEmpty() && pieces.get(0).getRotation() != Rotation.NONE) {
                return false;
            }
            final Set<String> used = new HashSet<>();
            final Set<BlockPos> connectors = new HashSet<>();
            final Set<BlockPos> wanted = new HashSet<>();
            for (final StructurePiece piece : pieces) {
                final BoundingBox box = piece.getBoundingBox();
                final int far = Math.max(Math.max(origin.getX() - box.minX(), box.maxX() - origin.getX()),
                        Math.max(origin.getZ() - box.minZ(), box.maxZ() - origin.getZ()));
                if (within > 0 && far > within) {
                    return false;
                }
                if (!(piece instanceof PoolElementStructurePiece part)) {
                    continue;
                }
                final String name = part.getElement().toString();
                if (once.stream().anyMatch(name::contains) && !used.add(name)) {
                    return false;
                }
                for (final var connector : part.getElement().getShuffledJigsawBlocks(templates, part.getPosition(),
                        part.getRotation(), RandomSource.create(0L))) {
                    //? if >=26.1.2 {
                    /*final BlockPos at = connector.info().pos();
                    final BlockState state = connector.info().state();*/
                    //?} else {
                    final BlockPos at = connector.pos();
                    final BlockState state = connector.state();
                    //?}
                    connectors.add(at);
                    final Direction front = JigsawBlock.getFrontFacing(state);
                    if (front != Direction.DOWN) { // the one that sets it on its island, or on the piece below it, looks down
                        wanted.add(at.relative(front));
                    }
                }
            }
            return connectors.containsAll(wanted);
        }
    }

    /**
     * A structure that has been put together but not placed: where every piece will stand is settled, the world is still
     * untouched. {@link #place} may be called once — it draws from {@code random} where the assembly left off, so
     * assembling first and placing later gives the same structure as doing both at once.
     */
    public record Assembly(List<PoolElementStructurePiece> pieces, RandomSource random, BlockPos origin) {

        /** The answer for a structure that can't be built: no pieces. */
        public static final Assembly NOTHING = new Assembly(List.of(), RandomSource.create(0), BlockPos.ZERO);

        /** Stamp the pieces into the world. */
        public void place(ServerLevel level, boolean keepJigsaws) {
            final ChunkGenerator generator = level.getChunkSource().getGenerator();
            for (final PoolElementStructurePiece piece : pieces) {
                piece.place(level, level.structureManager(), generator, random, BoundingBox.infinite(), origin, keepJigsaws);
            }
        }
    }

    /**
     * Place a SINGLE fixed start piece from {@code pool} at {@code origin} with an EXPLICIT {@code rotation}, seating it
     * exactly as {@link JigsawPlacement#addPieces} would: the pool's named {@code minecraft:bottom} anchor lands at
     * {@code origin} in XZ (for any rotation), then a vertical shift seats its ground level. Vanilla always rolls a
     * <em>random</em> start rotation with no override hook, so this is how the Ruined-Portal frame is pinned to the same
     * rotation as its cross-dimension twin. It assumes a single-element, child-less pool (the
     * {@code ruined_portal/portal*} pools are exactly that), so it skips the recursive child assembly + cap logic
     * {@link #placeCapped} runs — the whole frame is one rigid template.
     */
    public static void placeSinglePiece(ServerLevel level, Holder<StructureTemplatePool> pool, BlockPos origin,
                                        Rotation rotation) {
        assembleSinglePiece(level, pool, origin, rotation).place(level, false);
    }

    /** {@link #placeSinglePiece} without the placing. */
    public static Assembly assembleSinglePiece(ServerLevel level, Holder<StructureTemplatePool> pool, BlockPos origin,
                                               Rotation rotation) {
        final StructureTemplateManager templates = level.getStructureManager();
        final RandomSource random = RandomSource.create(level.getSeed() ^ origin.asLong());
        final StructurePoolElement element = pool.value().getRandomTemplate(random);
        if (element == EmptyPoolElement.INSTANCE) {
            return Assembly.NOTHING; // an empty pool — nothing to place
        }
        // Reproduce vanilla's start-piece seating (JigsawPlacement.addPieces), identical across our MC nodes: the anchor
        // jigsaw's world offset from origin is rotate(anchorLocal); placing the template's local origin at
        // origin - that offset lands the anchor at origin (XZ), which is why the frame opening — one column above the
        // anchor — sits on the island centre. Then move so the anchor's ground level seats (a -groundLevelDelta shift).
        final BlockPos placePos = origin.subtract(ANCHOR_LOCAL.rotate(rotation));
        final int groundLevelDelta = element.getGroundLevelDelta();
        final BoundingBox box = element.getBoundingBox(templates, placePos, rotation);
        final PoolElementStructurePiece piece = new PoolElementStructurePiece(templates, element, placePos,
                groundLevelDelta, rotation, box, JigsawStructure.DEFAULT_LIQUID_SETTINGS);
        piece.move(0, placePos.getY() - (box.minY() + groundLevelDelta), 0);
        return new Assembly(List.of(piece), random, origin);
    }

    /** The box {@link #placeSinglePiece} would build in with these arguments; no box for an empty pool. */
    public static List<BoundingBox> singlePieceBoxes(ServerLevel level, Holder<StructureTemplatePool> pool,
                                                     BlockPos origin, Rotation rotation) {
        return assembleSinglePiece(level, pool, origin, rotation).pieces().stream()
                .map(PoolElementStructurePiece::getBoundingBox).toList();
    }

    /**
     * Assemble the jigsaw {@code pool} from the start jigsaw {@code target} at {@code origin}, depth-limited, forcing a
     * family of elements to an exact count. Vanilla's jigsaw has no per-element limit, and even with the pool stacked
     * toward one element the assembly only places <em>as many as randomly roll and fit</em> — so a "cap" alone cannot
     * raise a sparse village up to a target, only trim a dense one down. This instead guarantees the planned count: a
     * lot pool made entirely of the capped element places as many lots as fit, then the assembled list is normalised —
     * the {@code capCount} pieces nearest {@code origin} are kept, and every surplus one is <em>replaced</em> (at its
     * own position + rotation, before anything is stamped) by a random element drawn from {@code fillerPool}. So a
     * trade post lands its rolled 2–4 shops whenever that many lots placed at all, the rest becoming fields/gardens.
     *
     * <p>A {@code capCount <= 0} (or empty prefix) disables the cap. A null {@code fillerPool} drops the surplus
     * instead of replacing it (leaving the lot empty). {@code target} is the version-agnostic {@link Id} of the start
     * jigsaw (usually {@code minecraft:bottom}); the assembly RNG is seeded from the world seed (see the
     * {@code featureSeed} overload for an explicit seed).
     */
    public static void placeCapped(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                   int depth, BlockPos origin, boolean keepJigsaws, String capPrefix, int capCount,
                                   Holder<StructureTemplatePool> fillerPool) {
        placeCapped(level, pool, target, depth, origin, keepJigsaws, capPrefix, capCount, fillerPool, level.getSeed());
    }

    /**
     * As {@link #placeCapped(ServerLevel, Holder, Id, int, BlockPos, boolean, String, int, Holder)} but with an
     * explicit {@code featureSeed} driving the jigsaw assembly RNG (vanilla seeds it from the world seed and the
     * origin's chunk, so a fixed origin always assembles the same village). Production passes the world seed; a test
     * can pass a varying seed to sample many different villages deterministically.
     */
    public static void placeCapped(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                   int depth, BlockPos origin, boolean keepJigsaws, String capPrefix, int capCount,
                                   Holder<StructureTemplatePool> fillerPool, long featureSeed) {
        assembleCapped(level, pool, target, depth, origin, capPrefix, capCount, fillerPool, featureSeed)
                .place(level, keepJigsaws);
    }

    /** {@link #placeCapped(ServerLevel, Holder, Id, int, BlockPos, boolean, String, int, Holder, long) placeCapped}
     *  without the placing. The island's terrain must be in the world already (see {@link #overVoid}). */
    public static Assembly assembleCapped(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                          int depth, BlockPos origin, String capPrefix, int capCount,
                                          Holder<StructureTemplatePool> fillerPool, long featureSeed) {
        return assembleCapped(level, pool, target, depth, origin, capPrefix, capCount, fillerPool, featureSeed, Layout.ANY);
    }

    /** As above, for a structure that has to meet a {@code layout}. */
    public static Assembly assembleCapped(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                          int depth, BlockPos origin, String capPrefix, int capCount,
                                          Holder<StructureTemplatePool> fillerPool, long featureSeed, Layout layout) {
        final StructureTemplateManager templates = level.getStructureManager();
        // Seed the cap's filler selection + the piece stamping deterministically from (featureSeed, origin) instead of
        // the shared world RNG (level.getRandom()), so the same call always produces the same structure. In-game the
        // featureSeed is the world seed and the origin varies per island, so structures still differ by location; in
        // gametests the explicit featureSeed + fixed origin make the whole placement reproducible (no more flaky runs).
        final RandomSource random = RandomSource.create(featureSeed ^ origin.asLong());
        final List<StructurePiece> pieces = assemble(level, pool, target, depth, origin, featureSeed, layout);
        if (pieces.isEmpty()) {
            return Assembly.NOTHING;
        }
        if (capCount > 0 && !capPrefix.isEmpty()) {
            // A parallel "over the void" filler pool, by naming convention <filler>_void: lots that land over the void
            // draw from it (plank piers) instead of the on-island fields/gardens. The terrain is already in the world
            // at this point, so we can tell island from void below each lot. Falls back to the normal pool if absent.
            Holder<StructureTemplatePool> voidFillerPool = fillerPool;
            if (fillerPool != null && fillerPool.unwrapKey().isPresent()) {
                //? if >=26.1.2 {
                /*final String voidId = fillerPool.unwrapKey().get().identifier().withSuffix("_void").toString();*/
                //?} else {
                final String voidId = fillerPool.unwrapKey().get().location().withSuffix("_void").toString();
                //?}
                if (Lookup.hasTemplatePool(level.registryAccess(), voidId)) {
                    voidFillerPool = Lookup.templatePool(level.registryAccess(), voidId);
                }
            }
            normaliseCappedPieces(pieces, origin, capPrefix, capCount, fillerPool, voidFillerPool, templates, random, level);
        }
        // A reused MOD pool (blank target) has its start jigsaw at a corner/edge of the build, so it assembles off-centre
        // on our island-centred pad (the owner's playtest: the evoker fort/pyromancer tower/wizard tower landed lopsided,
        // hanging off an edge). Re-centre the whole assembled footprint horizontally on the island centre (origin) before
        // stamping — the mod NBT is fixed, but the positions we stamp aren't. Our own skyseed pools (target
        // minecraft:bottom, anchor already at the footprint centre) are centred by design and skip this.
        if (target.value().isBlank() && !pieces.isEmpty()) {
            recentreOnOrigin(pieces, origin);
        }
        final List<PoolElementStructurePiece> poolPieces = new ArrayList<>();
        for (final StructurePiece piece : pieces) {
            if (piece instanceof PoolElementStructurePiece poolPiece) {
                poolPieces.add(poolPiece);
            }
        }
        return new Assembly(List.copyOf(poolPieces), random, origin);
    }

    /**
     * The boxes of all pieces {@link #placeCapped} would build with these arguments, without building anything. Doesn't
     * depend on what is in the world. The cap isn't applied: a filler goes in the place of a shop and takes no more ground.
     * It can be taller, see {@link #tallest}.
     */
    public static List<BoundingBox> pieceBoxes(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                               int depth, BlockPos origin, Layout layout) {
        final List<StructurePiece> pieces = assemble(level, pool, target, depth, origin, level.getSeed(), layout);
        if (target.value().isBlank() && !pieces.isEmpty()) {
            recentreOnOrigin(pieces, origin);
        }
        return pieces.stream().map(StructurePiece::getBoundingBox).toList();
    }

    /** Which way the first of those pieces is turned. */
    public static Rotation startRotation(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                         int depth, BlockPos origin, Layout layout) {
        final List<StructurePiece> pieces = assemble(level, pool, target, depth, origin, level.getSeed(), layout);
        return pieces.isEmpty() ? Rotation.NONE : pieces.get(0).getRotation();
    }

    /** How many blocks high the tallest element of {@code pool} is; 0 for an empty pool. */
    public static int tallest(ServerLevel level, Holder<StructureTemplatePool> pool) {
        return pool.value().getShuffledTemplates(RandomSource.create(0L)).stream()
                .filter(element -> !(element instanceof EmptyPoolElement))
                .mapToInt(element -> element.getBoundingBox(level.getStructureManager(), BlockPos.ZERO, Rotation.NONE).getYSpan())
                .max().orElse(0);
    }

    /** The first layout that is as {@code layout} asks, always the same one for the same seed and place. */
    private static List<StructurePiece> assemble(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                                 int depth, BlockPos origin, long featureSeed, Layout layout) {
        final List<StructurePiece> first = assemble(level, pool, target, depth, origin, featureSeed);
        if (layout.equals(Layout.ANY)) {
            return first;
        }
        List<StructurePiece> pieces = first;
        for (int again = 1; !layout.fits(pieces, level.getStructureManager(), origin); again++) {
            if (again == Layout.TRIES) {
                return first;
            }
            pieces = assemble(level, pool, target, depth, origin, featureSeed + again * 0x9E3779B97F4A7C15L);
        }
        return pieces;
    }

    /** Work out the pieces of a structure and where they go, before the cap and before anything is built. */
    private static List<StructurePiece> assemble(ServerLevel level, Holder<StructureTemplatePool> pool, Id target,
                                                 int depth, BlockPos origin, long featureSeed) {
        final ChunkGenerator generator = level.getChunkSource().getGenerator();
        final StructureTemplateManager templates = level.getStructureManager();
        final Structure.GenerationContext context = new Structure.GenerationContext(
                level.registryAccess(), generator, generator.getBiomeSource(), level.getChunkSource().randomState(),
                templates, featureSeed, new ChunkPos(origin.getX() >> 4, origin.getZ() >> 4), level, biome -> true);
        // 26.1.2 wraps the jigsaw max-distance-from-centre in a JigsawStructure.MaxDistance (was a bare int).
        //? if >=26.1.2 {
        /*final JigsawStructure.MaxDistance maxDist = new JigsawStructure.MaxDistance(128);*/
        //?} else {
        final int maxDist = 128;
        //?}
        // The start-jigsaw name. A BLANK target is the "no specific start jigsaw" signal → reuse the pool's own default
        // start element (vanilla picks a random start-pool piece); this is what lets us reuse a MOD's start pool, which
        // has no skyseed `bottom` jigsaw. IMPORTANT: Ids.parse("") is NOT null — it yields `minecraft:` (empty path) —
        // so a blank target must be guarded explicitly, else vanilla errors "No starting jigsaw minecraft: found in
        // start pool …". A non-blank but malformed id still resolves to null (Ids.parse), also → the default element.
        final var startJigsaw = target.value().isBlank() ? null : Ids.parse(target.value());
        final Optional<Structure.GenerationStub> stub = JigsawPlacement.addPieces(
                context, pool, Optional.ofNullable(startJigsaw), depth, origin, false, Optional.empty(), maxDist,
                PoolAliasLookup.EMPTY, JigsawStructure.DEFAULT_DIMENSION_PADDING, JigsawStructure.DEFAULT_LIQUID_SETTINGS);
        return stub.isEmpty() ? new ArrayList<>() : new ArrayList<>(stub.get().getPiecesBuilder().build().pieces());
    }

    /**
     * Shift every assembled piece horizontally so the union bounding box's centre sits on {@code origin} (X/Z only — the
     * start piece's Y seating on the pad is preserved). This is how a corner-anchored reused mod structure is centred on
     * the island: we measure the actual assembled footprint (all branches included) and counter-shift it, so there's no
     * per-structure offset to hand-tune. A structure whose footprint already centres on origin gets a zero shift.
     */
    private static void recentreOnOrigin(List<StructurePiece> pieces, BlockPos origin) {
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (final StructurePiece piece : pieces) {
            final BoundingBox b = piece.getBoundingBox();
            minX = Math.min(minX, b.minX());
            maxX = Math.max(maxX, b.maxX());
            minZ = Math.min(minZ, b.minZ());
            maxZ = Math.max(maxZ, b.maxZ());
        }
        final int dx = origin.getX() - (minX + maxX) / 2;
        final int dz = origin.getZ() - (minZ + maxZ) / 2;
        if (dx != 0 || dz != 0) {
            for (final StructurePiece piece : pieces) {
                piece.move(dx, 0, dz);
            }
        }
    }

    /**
     * Keep the {@code cap} capped-family pieces nearest {@code origin}; replace each surplus one with a random
     * {@code fillerPool} element at the same spot (or drop it if {@code fillerPool} is null). Replacing in the piece
     * list — before stamping — means the filler lands on the (already-clear) lot footprint with no overlap fuss.
     */
    private static void normaliseCappedPieces(List<StructurePiece> pieces, BlockPos origin, String capPrefix, int cap,
                                              Holder<StructureTemplatePool> fillerPool,
                                              Holder<StructureTemplatePool> voidFillerPool,
                                              StructureTemplateManager templates, RandomSource random, ServerLevel level) {
        final List<PoolElementStructurePiece> capped = new ArrayList<>();
        for (final StructurePiece piece : pieces) {
            if (piece instanceof PoolElementStructurePiece poolPiece
                    && poolPiece.getElement().toString().contains(capPrefix)) {
                capped.add(poolPiece);
            }
        }
        if (capped.size() <= cap) {
            return;
        }
        capped.sort(Comparator.comparingInt(piece -> {
            final BoundingBox box = piece.getBoundingBox();
            final int dx = (box.minX() + box.maxX()) / 2 - origin.getX();
            final int dz = (box.minZ() + box.maxZ()) / 2 - origin.getZ();
            return dx * dx + dz * dz;
        }));
        final List<PoolElementStructurePiece> surplus = new ArrayList<>(capped.subList(cap, capped.size()));
        for (final PoolElementStructurePiece drop : surplus) {
            final int index = pieces.indexOf(drop);
            if (fillerPool == null) {
                pieces.remove(index);
                continue;
            }
            // A lot over the void gets the over-void filler set (piers); one on the island gets the normal fields.
            final Holder<StructureTemplatePool> pool = overVoid(level, drop.getBoundingBox()) ? voidFillerPool : fillerPool;
            final StructurePoolElement filler = pool.value().getRandomTemplate(random);
            final BlockPos pos = drop.getPosition();
            final Rotation rotation = drop.getRotation();
            pieces.set(index, new PoolElementStructurePiece(templates, filler, pos, filler.getGroundLevelDelta(),
                    rotation, filler.getBoundingBox(templates, pos, rotation), JigsawStructure.DEFAULT_LIQUID_SETTINGS));
        }
    }

    /** True if nothing solid sits within a few blocks below the centre of {@code box} — i.e. the lot is over the void
     *  (the island terrain is already placed when this runs, and a lot's own foundation isn't dropped until later). */
    private static boolean overVoid(ServerLevel level, BoundingBox box) {
        final int cx = (box.minX() + box.maxX()) / 2;
        final int cz = (box.minZ() + box.maxZ()) / 2;
        for (int d = 1; d <= 2; d++) { // the island's fill sits right under a lot; a couple of blocks is enough to tell
            if (!level.getBlockState(new BlockPos(cx, box.minY() - d, cz)).isAir()) {
                return false; // island ground below
            }
        }
        return true;
    }
}
