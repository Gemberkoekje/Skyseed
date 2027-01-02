package dev.gemberkoekje.skyseed.entity;

import dev.gemberkoekje.skyseed.Skyseed;
import dev.gemberkoekje.skyseed.SkyseedCommonConfig;
import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.compat.Players;
import dev.gemberkoekje.skyseed.registry.ModEntities;
import dev.gemberkoekje.skyseed.registry.ModItems;
import dev.gemberkoekje.skyseed.registry.SkyseedRegistries;
import dev.gemberkoekje.skyseed.worldgen.BridgeRoute;
import dev.gemberkoekje.skyseed.worldgen.BuildingMemory;
import dev.gemberkoekje.skyseed.worldgen.Course;
import dev.gemberkoekje.skyseed.worldgen.DebugForce;
import dev.gemberkoekje.skyseed.worldgen.GenerationJob;
import dev.gemberkoekje.skyseed.worldgen.IslandClearance;
import dev.gemberkoekje.skyseed.worldgen.IslandDice;
import dev.gemberkoekje.skyseed.worldgen.IslandGenerator;
import dev.gemberkoekje.skyseed.worldgen.IslandGrowth;
import dev.gemberkoekje.skyseed.worldgen.IslandPlacement;
import dev.gemberkoekje.skyseed.worldgen.IslandPlan;
import dev.gemberkoekje.skyseed.worldgen.PendingIsland;
import dev.gemberkoekje.skyseed.worldgen.SkyseedWorldData;
import dev.gemberkoekje.skyseed.worldgen.TwinPlacer;
import dev.gemberkoekje.skyseed.worldgen.find.Finds;
import dev.gemberkoekje.skyseed.worldgen.theme.ExploreThemes;
import dev.gemberkoekje.skyseed.worldgen.theme.FizzleRule;
import dev.gemberkoekje.skyseed.worldgen.theme.IslandTheme;
import dev.gemberkoekje.skyseed.worldgen.theme.RareStructure;
import dev.gemberkoekje.skyseed.worldgen.theme.Themes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
//? if >=26.1.2 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;*/
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
//? if >=26.1.2 {
/*import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;*/
//?} else {
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * The thrown Skyseed. It arms for {@link #ARM_DURATION} ticks (~2 s) while flying — or resting, if it lands
 * first — then germinates: it resolves the seed's {@link #getTheme() theme}, plans a procedural island with
 * {@link IslandGenerator#planIsland}, and hands the plan to a {@link GenerationJob} that grows it into the
 * world over the following ticks (particles and a sound mark the moment). A Precise-mode throw instead flies
 * through everything and germinates at an exact target (see {@code IslandSeedItem}).
 */
public class IslandSeedEntity extends ThrowableItemProjectile {
    private static final EntityDataAccessor<String> DATA_THEME =
            SynchedEntityData.defineId(IslandSeedEntity.class, EntityDataSerializers.STRING);
    /** Optional: a biome id a debug seed forces the island to germinate as, in place of the planting biome. */
    private static final EntityDataAccessor<String> DATA_FORCED_BIOME =
            SynchedEntityData.defineId(IslandSeedEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Integer> DATA_FORCED_RARE =
            SynchedEntityData.defineId(IslandSeedEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> DATA_FORCED_WATERFALL =
            SynchedEntityData.defineId(IslandSeedEntity.class, EntityDataSerializers.BOOLEAN);

    /** Ticks from spawn to germination (~2 s at 20 tps). */
    public static final int ARM_DURATION = 40;

    /** Horizontal search: nudge off a collision at most this many times, this far each, before giving up sideways. */
    private static final int MAX_H_ATTEMPTS = 10;
    private static final int H_STEP = 4;
    private static final int MAX_H_DIST = 48; // a "decent" horizontal distance to look before falling back to up/down
    /** The same for an island with lanes and bridges around it: those reach up to 64 blocks from its centre. */
    private static final int H_STEP_WIDE = 8;
    private static final int MAX_H_DIST_WIDE = 80;
    /**
     * Vertical fall-back nudges, only tried when there's no horizontal room: a small, CONTAINED up/down step — never
     * an extreme lift. If even these don't clear it, the seed fizzles back to the thrower rather than stacking high.
     */
    private static final int[] V_FALLBACK = { 8, -8 };

    private int armTicks = 0;
    private int forcedHeight = DebugForce.REAL_HEIGHT;
    private String forcedFind = "";
    private String forcedShape = DebugForce.SHAPE_BY_CHANCE;
    /** Whether this seed's island has been handed to the scheduler — from then on the seed is spent. */
    private boolean planted = false;

    // Precise mode: fly through everything and germinate at this exact point (see IslandSeedItem).
    private boolean precise = false;
    private double targetX;
    private double targetY;
    private double targetZ;
    /** The way the thrower looked, for an island that runs away from them. */
    private float heading = Course.UNKNOWN;

    public IslandSeedEntity(EntityType<? extends IslandSeedEntity> type, Level level) {
        super(type, level);
    }

    /** Spawned from the item's use(). */
    public IslandSeedEntity(Level level, LivingEntity thrower) {
        //? if >=26.1.2 {
        /*super(ModEntities.ISLAND_SEED.get(), thrower, level, new ItemStack(ModItems.DEFAULT_SEED.get()));*/
        //?} else {
        super(ModEntities.ISLAND_SEED.get(), thrower, level);
        //?}
        setHeading(thrower.getYRot());
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.DEFAULT_SEED.get(); // fallback only — the thrown item is set per seed in the network handler
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder); // defines the projectile's item-stack data; required
        builder.define(DATA_THEME, "");
        builder.define(DATA_FORCED_BIOME, "");
        builder.define(DATA_FORCED_RARE, -1);
        builder.define(DATA_FORCED_WATERFALL, false);
    }

    public void setTheme(Id theme) {
        this.entityData.set(DATA_THEME, theme == null ? "" : theme.value());
    }

    /** @return this seed's theme id, or {@code null} if none was set (a bare/legacy seed). */
    public Id getTheme() {
        String s = this.entityData.get(DATA_THEME);
        return s.isEmpty() ? null : Id.of(s);
    }

    /** Force the germinating island to read as this biome (debug seeds only); {@code null} = use the planting biome. */
    public void setForcedBiome(Id biome) {
        this.entityData.set(DATA_FORCED_BIOME, biome == null ? "" : biome.value());
    }

    /** @return the forced biome id, or {@code null} for the normal planting-biome behaviour. */
    public Id getForcedBiome() {
        String s = this.entityData.get(DATA_FORCED_BIOME);
        return s.isEmpty() ? null : Id.of(s);
    }

    /** Force the rare structure at this index into the theme's {@code rare_structures} (debug seeds); -1 = normal roll. */
    public void setForcedRare(int index) {
        this.entityData.set(DATA_FORCED_RARE, index);
    }

    /** @return the forced rare-structure index, or -1 for the normal chance roll. */
    public int getForcedRare() {
        return this.entityData.get(DATA_FORCED_RARE);
    }

    /** Force the ladder shaft's waterfall variant (debug seeds); false = the normal waterfall-chance roll. */
    public void setForcedWaterfall(boolean force) {
        this.entityData.set(DATA_FORCED_WATERFALL, force);
    }

    /** @return whether the ladder shaft's waterfall variant is forced. */
    public boolean getForcedWaterfall() {
        return this.entityData.get(DATA_FORCED_WATERFALL);
    }

    /** Force all of {@code force} at once (the debug seed with the menu). */
    public void setForce(DebugForce force) {
        setForcedRare(force.rareIndex());
        setForcedWaterfall(force.waterfall());
        this.forcedHeight = force.height();
        this.forcedFind = force.find();
        this.forcedShape = force.shape();
    }

    /** Bundle the debug forcing flags and the player's setting for {@link IslandGenerator#planIsland}. */
    public DebugForce debugForce() {
        return new DebugForce(getForcedRare(), getForcedWaterfall(), forcedHeight, forcedFind, SkyseedCommonConfig.rareBuildings(),
                forcedShape);
    }

    /**
     * Choose which rare structure the Explore seed forces on {@code theme} at {@code biome}: a weighted-random pick
     * among the theme's {@code rare_structures} that can roll here — dimension-, biome- and mod-gated, whose jigsaw pool
     * is actually registered (an absent mod structure is skipped, staying inert), and that is {@code explorable} (a
     * rewardless filler is barred — the premium Explore seed is guaranteed, so it must never land
     * junk). Weighting is by {@code weight} for a weighted-gate theme, else the legacy {@code chance}, and by how long ago each
     * of them came: never the one that came last, if there is another ({@link BuildingMemory#choose}). Returns -1 when none
     * fit, so the island still grows via the usual roll — usually a plain, biome-adapted island.
     */
    private static int pickFittingRare(ServerLevel level, IslandTheme theme, Holder<Biome> biome, BlockPos base,
                                       BuildingMemory memory) {
        final String dim = Lookup.dimensionId(level.dimension());
        final boolean baseValidHere = theme.baseValidIn(dim);
        final boolean weighted = theme.rareStructureChance().isPresent();
        final List<RareStructure> fitting = theme.rareStructures().stream()
                .filter(rs -> rs.explorable() && rs.rollsIn(dim, baseValidHere) && rs.matchesBiome(biome) && rs.requiresPresent()
                        && Lookup.hasTemplatePool(level.registryAccess(), rs.jigsaw().pool())).toList();
        final RandomSource rng = RandomSource.create(level.getSeed() ^ base.asLong() ^ 0x5EED_E5CA9EL);
        final int chosen = memory.choose(fitting, rs -> weight(rs, weighted), theme.smallBuildings().isPresent(), rng.nextFloat());
        return chosen < 0 ? -1 : theme.rareStructures().indexOf(fitting.get(chosen));
    }

    /** The Explore-pick weight of a rare structure: its {@code weight} under the weighted-gate model, else its legacy
     *  {@code chance} (floored so a 0 can't zero out the total). */
    private static float weight(RareStructure rs, boolean weighted) {
        return weighted ? Math.max(1, rs.weight()) : Math.max(1.0e-4f, rs.chance());
    }

    /** A debug seed's forced biome resolved to a holder, or {@code null} for the normal planting-biome behaviour. */
    private Holder<Biome> forcedBiomeHolder(ServerLevel level) {
        Id forced = getForcedBiome();
        if (forced == null) {
            return null;
        }
        return Lookup.biomeHolder(level.registryAccess(), forced);
    }

    /** The biome the island should generate as at {@code pos}: a debug seed's forced biome, else the planting biome. */
    private Holder<Biome> biomeAt(ServerLevel level, BlockPos pos) {
        Holder<Biome> forced = forcedBiomeHolder(level);
        return forced != null ? forced : level.getBiome(pos);
    }

    /** The way the thrower looks. Only an island that runs away from them goes by it. */
    public void setHeading(float yaw) {
        this.heading = Course.angleOf(yaw);
    }

    /** Mark this a Precise-mode throw: it flies through everything and germinates at {@code target}. */
    public void setPreciseTarget(Vec3 target) {
        this.precise = true;
        this.targetX = target.x;
        this.targetY = target.y;
        this.targetZ = target.z;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.armTicks++;
            // Sparkle while arming so the countdown reads as "charging".
            if (this.armTicks < ARM_DURATION && this.armTicks % 4 == 0) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.1, this.getZ(), 2, 0.15, 0.15, 0.15, 0.0);
            }
            if (this.armTicks >= ARM_DURATION) {
                tryGerminate(serverLevel);
            }
        }
    }

    /**
     * Germinate, without letting an error escape: that would crash the server, and again after every restart, because the
     * seed is saved with the world and would simply try again. Gives the seed back if its island never started growing.
     */
    private void tryGerminate(ServerLevel level) {
        try {
            germinate(level);
        } catch (Exception | LinkageError | StackOverflowError e) {
            Skyseed.LOGGER.error("[skyseed] seed '{}' ran into an error at {} in {} — {}",
                    this.entityData.get(DATA_THEME), this.blockPosition().toShortString(),
                    Lookup.dimensionId(level.dimension()),
                    planted ? "its island grows, but without its twin in the other dimension" : "giving the seed back", e);
            if (!planted) {
                fizzle(level);
            }
            this.discard();
        }
    }

    /** Precise seeds pass through everything and germinate at their target; Classic uses block-hit resting. */
    @Override
    protected void onHit(HitResult result) {
        if (this.precise) {
            return;
        }
        super.onHit(result);
    }

    /** On hitting a block, stop and rest there — keep arming until the timer fires. */
    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
    }

    private void germinate(ServerLevel level) {
        // A debug seed that pins the building (or none) wants the seed's own island: a pinned building is one of that theme.
        final boolean adaptive = ExploreThemes.isAdaptive(getTheme()) && getForcedRare() == DebugForce.BY_CHANCE;
        final ResolvedTheme resolved = adaptive ? null : resolveTheme(level);
        IslandTheme theme = adaptive ? null : resolved.theme();
        // The RESOLVED theme id — captured here (not reverse-looked-up, since Themes.resolve returns a MERGED theme) so
        // a crash mid-grow can re-plan the identical island (5.2). Adaptive seeds fill it in once the biome is known.
        Id themeId = adaptive ? null : resolved.id();
        if (!adaptive && theme == null) {
            Skyseed.LOGGER.warn("[skyseed] no island themes are loaded — nothing germinated");
            fizzle(level);
            this.discard();
            return;
        }

        // Precise mode: germinate exactly at the chosen target, regardless of where the arc carried us.
        if (precise) {
            this.setPos(targetX, targetY, targetZ);
        }

        // Placement: grow at the rest point / target if it's clear, else nudge horizontally off whatever it would
        // grow into (so islands sit adjacent, not stacked), and only lift up/down if there's no horizontal room.
        final BlockPos base = this.blockPosition();
        final Holder<Biome> biome = biomeAt(level, base);

        // The adaptive Skyseeds (Explore + Wild) carry no fixed island: resolve the dedicated base theme the local
        // biome's own seed would grow. The Explore seed then FORCES a biome-appropriate rare structure onto it (a
        // guaranteed build); the Wild seed leaves the theme's ordinary ~5% roll alone (forcesRare == false).
        DebugForce force = debugForce();
        final SkyseedWorldData world = SkyseedWorldData.get(level.getServer());
        if (adaptive) {
            themeId = ExploreThemes.pick(getTheme(), biome, IslandDice.at(level, base, "land"));
            theme = Themes.resolve(level.registryAccess(), themeId);
            if (theme == null) {
                Skyseed.LOGGER.warn("[skyseed] adaptive seed could not resolve a theme for this biome — nothing germinated");
                fizzle(level);
                this.discard();
                return;
            }
            if (ExploreThemes.forcesRare(getTheme())) {
                force = force.withRare(pickFittingRare(level, theme, biome, base, world.buildings()));
            }
        }
        // Dimension gate: a seed only grows where it has an implementation (its base dimensions, or a dimension-keyed
        // override). Thrown into a dimension it doesn't implement — an overworld seed in the Nether, say — it fizzles
        // rather than growing the wrong, foreign base island here. A `fizzle` biome rule also excludes specific biomes
        // (the Bastion never forms in the basalt deltas), showing the thrower its own action-bar message.
        if (!IslandGenerator.formValidFor(theme, biome, force.heightAt(base.getY()), Lookup.dimensionId(level.dimension()))) {
            if (theme.fizzlesIn(biome) && this.getOwner() instanceof Player thrower) {
                theme.fizzle().flatMap(FizzleRule::message)
                        .ifPresent(key -> Players.actionBar(thrower, Component.translatable(key)));
            }
            fizzle(level);
            this.discard();
            return;
        }
        final Player owner = this.getOwner() instanceof Player player ? player : null;
        final IslandClearance clearance = new IslandClearance(level, owner);
        final IslandPlan island;
        if (theme.bridge().isPresent()) {
            // A bridge doesn't move aside: it stays in the line of the throw, and ends where something is in the way.
            final float angle = heading == Course.UNKNOWN ? Course.angleOf(level.getRandom().nextFloat() * 360f) : heading;
            final Optional<BridgeRoute> route = BridgeRoute.find(level, theme.bridge().get(), base, angle, clearance);
            if (route.isPresent()) {
                final BlockPos start = route.get().start();
                force = force.withCourse(route.get().course());
                this.setPos(start.getX() + 0.5, start.getY() + 0.5, start.getZ() + 0.5);
                island = planAt(level, theme, start, forcedBiomeHolder(level), force, world.buildings());
            } else {
                island = null;
            }
        } else {
            island = findClearSpot(level, theme, force, base, clearance, world.buildings());
        }
        if (island == null) {
            if (owner != null) {
                Players.actionBar(owner, Component.translatable(
                        clearance.metRefusal() ? "skyseed.fizzle.not_allowed_here" : "skyseed.fizzle.no_room"));
            }
            fizzle(level); // nowhere clear to grow — give the seed back rather than carve into things
            this.discard();
            return;
        }

        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY(), this.getZ(),
                50, 1.2, 1.2, 1.2, 0.25);
        level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY(), this.getZ(),
                25, 0.7, 0.7, 0.7, 0.05);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);

        // Tick-budgeted placement: the scheduler grows the island in over the next ticks (see MAP.md).
        // Carry a crash-resume descriptor with the deterministic re-plan inputs at the CHOSEN grow centre
        // (findClearSpot moved us there), so a hard crash mid-grow finishes the island on restart. themeId is null only
        // in the degenerate "no forest theme" fallback — there we grow without resume tracking.
        final BlockPos center = this.blockPosition();
        // Only now is it certain that this island grows: from here on the world remembers what there is to find on it.
        final IslandPlan plan = themeId == null ? island : Finds.forThrow(level, island,
                new Finds.Where(themeId, theme, biomeAt(level, center), center), force.find(), clearance::isFree);
        if (owner != null && !force.find().isEmpty() && !force.find().equals(DebugForce.NO_FIND) && plan.finds().isEmpty()) {
            Players.actionBar(owner, Component.translatable("skyseed.debug_menu.no_room_for_find"));
        }
        final PendingIsland descriptor = themeId == null ? null : PendingIsland.fresh(
                Lookup.dimensionId(level.dimension()), themeId.value(), center,
                getForcedBiome() == null ? "" : getForcedBiome().value(), force).of(plan);
        IslandGrowth.enqueue(new GenerationJob(level, plan, descriptor));
        planted = true;
        // Likewise its building, whether it came by chance or an Explore Skyseed chose it. One that a debug seed asked for says
        // nothing about the game, so that doesn't count.
        if (getForcedRare() == DebugForce.BY_CHANCE) {
            plan.building().ifPresent(building -> world.setBuildings(world.buildings().after(building, plan.company())));
        }

        // Cross-dimension twin (the Ruined Portal): grow the plan's twin theme at the vanilla-linked coordinate in
        // the other dimension. The plan carries it whether it came from the seed's own theme (the dedicated portal
        // seed) or a rolled rare structure (a portal that surfaced on a big island). Spawned directly here, not via
        // another thrown seed, so it never spawns a twin of its own.
        if (plan.twinTheme().isPresent()) {
            final Id twinThemeId = plan.twinTheme().get();
            final IslandTheme twinTheme = Themes.resolve(level.registryAccess(), twinThemeId);
            if (twinTheme != null && !TwinPlacer.spawnTwin(level, center, twinTheme, twinThemeId, owner) && owner != null) {
                Players.actionBar(owner, Component.translatable("skyseed.twin.no_room"));
            }
        }

        this.discard();
    }

    /**
     * Finds a spot the island can grow without interpenetrating existing blocks or burying a player. Tries the base
     * first; on a collision it nudges <em>horizontally</em> away from the centroid of whatever is in the way (so
     * islands end up touching, never stacked), out to {@link #MAX_H_DIST}; an island with lanes around it, like a village,
     * takes bigger steps and may go further, since its shops have to clear everything too. Only if there's no horizontal
     * room does it try a contained {@link #V_FALLBACK} nudge (a few blocks up or down — never an extreme lift). Re-plans per
     * position (RNG keyed by centre) and moves the entity to the chosen spot so the germination effects play there.
     * Returns {@code null} if nothing is clear within those margins — the caller then fizzles the seed back to the
     * thrower instead of shoving the island high.
     *
     * <p>Each candidate spot is re-run through the dimension/biome/Y validity gate ({@link #growableAt}), not just the
     * original rest point: a horizontal nudge (out to {@link #MAX_H_DIST}) can cross a biome boundary and a
     * {@link #V_FALLBACK} lift shifts the Y, either of which can land a spot the theme should fizzle in. Without the
     * per-candidate re-check the nudge would grow an island the gate had already rejected at the rest point.
     */
    private IslandPlan findClearSpot(ServerLevel level, IslandTheme theme, DebugForce force, BlockPos base,
                                     IslandClearance clearance, BuildingMemory memory) {
        final String dim = Lookup.dimensionId(level.dimension());
        BlockPos cursor = base;
        for (int attempt = 0; attempt < MAX_H_ATTEMPTS; attempt++) {
            final IslandPlan candidate = planAt(level, theme, cursor, forcedBiomeHolder(level), force, memory);
            final IslandPlacement.Fit fit = clearance.check(candidate);
            if (fit.ok()) {
                if (growableAt(level, theme, force, cursor, dim)) {
                    this.setPos(cursor.getX() + 0.5, cursor.getY() + 0.5, cursor.getZ() + 0.5);
                    return candidate;
                }
                break; // clear here, but the theme would fizzle at this nudged spot — try a vertical lift instead
            }
            // Push the island off whatever it would swallow, horizontally, away from the blocked centroid.
            final double dx = cursor.getX() - fit.blockedX();
            final double dz = cursor.getZ() - fit.blockedZ();
            final double len = Math.sqrt(dx * dx + dz * dz);
            final boolean wide = candidate.jigsaws().stream().anyMatch(js -> js.reach() > 0);
            final int step = wide ? H_STEP_WIDE : H_STEP;
            final int maxDist = wide ? MAX_H_DIST_WIDE : MAX_H_DIST;
            final int sx = len < 1.0e-3 ? step : (int) Math.round(dx / len * step);
            final int sz = len < 1.0e-3 ? 0 : (int) Math.round(dz / len * step);
            cursor = cursor.offset(sx, 0, sz);
            final int ddx = cursor.getX() - base.getX();
            final int ddz = cursor.getZ() - base.getZ();
            if (ddx * ddx + ddz * ddz > maxDist * maxDist) {
                break; // no horizontal room within a decent distance — fall back to up/down
            }
        }
        for (int lift : V_FALLBACK) {
            final BlockPos c = base.above(lift);
            final IslandPlan candidate = planAt(level, theme, c, forcedBiomeHolder(level), force, memory);
            if (growableAt(level, theme, force, c, dim) && clearance.check(candidate).ok()) {
                this.setPos(c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5);
                return candidate;
            }
        }
        return null;
    }

    /**
     * Whether {@code theme} may actually form at {@code c} — the same dimension/biome/Y gate {@link #germinate} ran at
     * the rest point, re-applied per nudged candidate in {@link #findClearSpot} (using {@code c}'s own biome and Y).
     */
    private boolean growableAt(ServerLevel level, IslandTheme theme, DebugForce force, BlockPos c, String dim) {
        return IslandGenerator.formValidFor(theme, biomeAt(level, c), force.heightAt(c.getY()), dim);
    }

    /** Plan the island at {@code c} as {@code forced} (a debug seed's biome) or, when null, the planting biome at
     *  {@code c}; with the dice of that place ({@link IslandDice}). */
    private static IslandPlan planAt(ServerLevel level, IslandTheme theme, BlockPos c, Holder<Biome> forced, DebugForce force,
                                     BuildingMemory memory) {
        return IslandGenerator.planIsland(level, c, theme, forced != null ? forced : level.getBiome(c), IslandDice.at(level, c), force, memory);
    }

    /**
     * Failed germination: a puff of smoke, a fizzle, and the seed handed back to the thrower so it isn't wasted.
     *
     * <p>Almost every fizzle happens over the void (you're throwing into empty sky), where a dropped item would just
     * tumble out of reach — so we return the seed to whoever threw it: into their inventory, or at their feet if it's
     * full. Only a seed with no player thrower (e.g. a dispenser) falls back to dropping where it failed.
     */
    private void fizzle(ServerLevel level) {
        level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 20, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.4F);
        final ItemStack drop = this.getItem().copy();
        if (drop.isEmpty()) {
            return;
        }
        if (this.getOwner() instanceof Player thrower) {
            if (thrower.getInventory().add(drop)) {
                // a soft "bloop" at the thrower so they notice the seed came back to them
                level.playSound(null, thrower.getX(), thrower.getY(), thrower.getZ(),
                        SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.6F);
            } else {
                // inventory full — drop at their feet (reachable) rather than into the void
                dropSeed(level, thrower.getX(), thrower.getY(), thrower.getZ(), drop);
            }
            return;
        }
        // No player thrower (e.g. a dispenser): best-effort drop where it fizzled.
        dropSeed(level, this.getX(), this.getY(), this.getZ(), drop);
    }

    private static void dropSeed(ServerLevel level, double x, double y, double z, ItemStack stack) {
        final ItemEntity item = new ItemEntity(level, x, y, z, stack);
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
    }

    /**
     * Resolve this seed's theme AND the id it resolved to (the id is needed for crash-resume re-planning, and can't be
     * reverse-looked-up because {@link Themes#resolve} returns a merged theme). Falls back forest → any, as before.
     * @return the theme + its id; both are {@code null} only in the degenerate "no themes loaded at all" case.
     */
    private ResolvedTheme resolveTheme(ServerLevel level) {
        final var access = level.registryAccess();
        final Id id = getTheme();
        IslandTheme theme = (id != null) ? Themes.resolve(access, id) : null;
        if (theme != null) {
            return new ResolvedTheme(theme, id);
        }
        final Id forest = Id.of("skyseed:forest");
        theme = Themes.resolve(access, forest);
        if (theme != null) {
            if (id != null) {
                Skyseed.LOGGER.warn("[skyseed] unknown theme '{}' — falling back to {}", id, forest);
            }
            return new ResolvedTheme(theme, forest);
        }
        // Degenerate fallback (no forest theme loaded): hand back any theme, un-patched — with no id, so no resume.
        final Registry<IslandTheme> themes = Lookup.registry(access, SkyseedRegistries.THEME);
        return new ResolvedTheme(Lookup.elements(themes).findFirst().map(h -> h.value()).orElse(null), null);
    }

    /** A resolved {@link IslandTheme} and the id it resolved to (for crash-resume re-planning). */
    private record ResolvedTheme(IslandTheme theme, Id id) {}

    //? if >=26.1.2 {
    /*@Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("ArmTicks", this.armTicks);
        Id theme = getTheme();
        if (theme != null) {
            output.putString("Theme", theme.value());
        }
        Id forced = getForcedBiome();
        if (forced != null) {
            output.putString("ForcedBiome", forced.value());
        }
        if (getForcedRare() != DebugForce.BY_CHANCE) {
            output.putInt("ForcedRare", getForcedRare());
        }
        if (getForcedWaterfall()) {
            output.putBoolean("ForcedWaterfall", true);
        }
        if (this.forcedHeight != DebugForce.REAL_HEIGHT) {
            output.putInt("ForcedHeight", this.forcedHeight);
        }
        if (!this.forcedFind.isEmpty()) {
            output.putString("ForcedFind", this.forcedFind);
        }
        if (!this.forcedShape.isEmpty()) {
            output.putString("ForcedShape", this.forcedShape);
        }
        output.putFloat("Heading", this.heading);
        output.putBoolean("Precise", this.precise);
        if (this.precise) {
            output.putDouble("TX", this.targetX);
            output.putDouble("TY", this.targetY);
            output.putDouble("TZ", this.targetZ);
        }
    }*/
    //?} else {
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ArmTicks", this.armTicks);
        Id theme = getTheme();
        if (theme != null) {
            tag.putString("Theme", theme.value());
        }
        Id forced = getForcedBiome();
        if (forced != null) {
            tag.putString("ForcedBiome", forced.value());
        }
        if (getForcedRare() != DebugForce.BY_CHANCE) {
            tag.putInt("ForcedRare", getForcedRare());
        }
        if (getForcedWaterfall()) {
            tag.putBoolean("ForcedWaterfall", true);
        }
        if (this.forcedHeight != DebugForce.REAL_HEIGHT) {
            tag.putInt("ForcedHeight", this.forcedHeight);
        }
        if (!this.forcedFind.isEmpty()) {
            tag.putString("ForcedFind", this.forcedFind);
        }
        if (!this.forcedShape.isEmpty()) {
            tag.putString("ForcedShape", this.forcedShape);
        }
        tag.putFloat("Heading", this.heading);
        tag.putBoolean("Precise", this.precise);
        if (this.precise) {
            tag.putDouble("TX", this.targetX);
            tag.putDouble("TY", this.targetY);
            tag.putDouble("TZ", this.targetZ);
        }
    }
    //?}

    //? if >=26.1.2 {
    /*@Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.armTicks = input.getIntOr("ArmTicks", 0);
        input.getString("Theme").ifPresent(s -> setTheme(Id.of(s)));
        input.getString("ForcedBiome").ifPresent(s -> setForcedBiome(Id.of(s)));
        input.getInt("ForcedRare").ifPresent(this::setForcedRare);
        setForcedWaterfall(input.getBooleanOr("ForcedWaterfall", false));
        this.forcedHeight = input.getIntOr("ForcedHeight", DebugForce.REAL_HEIGHT);
        this.forcedFind = input.getStringOr("ForcedFind", "");
        this.forcedShape = input.getStringOr("ForcedShape", DebugForce.SHAPE_BY_CHANCE);
        this.heading = input.getFloatOr("Heading", Course.UNKNOWN);
        this.precise = input.getBooleanOr("Precise", false);
        if (this.precise) {
            this.targetX = input.getDoubleOr("TX", 0.0);
            this.targetY = input.getDoubleOr("TY", 0.0);
            this.targetZ = input.getDoubleOr("TZ", 0.0);
        }
    }*/
    //?} else {
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.armTicks = tag.getInt("ArmTicks");
        if (tag.contains("Theme")) {
            setTheme(Id.of(tag.getString("Theme")));
        }
        if (tag.contains("ForcedBiome")) {
            setForcedBiome(Id.of(tag.getString("ForcedBiome")));
        }
        if (tag.contains("ForcedRare")) {
            setForcedRare(tag.getInt("ForcedRare"));
        }
        if (tag.contains("ForcedWaterfall")) {
            setForcedWaterfall(tag.getBoolean("ForcedWaterfall"));
        }
        if (tag.contains("ForcedHeight")) {
            this.forcedHeight = tag.getInt("ForcedHeight");
        }
        this.forcedFind = tag.getString("ForcedFind");
        this.forcedShape = tag.getString("ForcedShape");
        this.heading = tag.contains("Heading") ? tag.getFloat("Heading") : Course.UNKNOWN;
        this.precise = tag.getBoolean("Precise");
        if (this.precise) {
            this.targetX = tag.getDouble("TX");
            this.targetY = tag.getDouble("TY");
            this.targetZ = tag.getDouble("TZ");
        }
    }
    //?}
}
