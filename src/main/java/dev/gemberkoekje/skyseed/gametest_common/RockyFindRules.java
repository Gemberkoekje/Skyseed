package dev.gemberkoekje.skyseed.gametest_common;

import com.mojang.authlib.GameProfile;
import dev.gemberkoekje.skyseed.compat.Entities;
import dev.gemberkoekje.skyseed.event.WaitingAnimals;
import dev.gemberkoekje.skyseed.worldgen.find.PlacedFind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static dev.gemberkoekje.skyseed.gametest_common.ForestFindRules.has;
import static dev.gemberkoekje.skyseed.gametest_common.PastimeFindRules.places;

/**
 * The finds of the rocks on really grown islands: whether a cart stands on its rails, whether a goat stays on its ledge until
 * somebody has wheat, and whether the pickaxes of a rack can be taken (SURPRISEPLAN, batch 9).
 */
final class RockyFindRules {
    private static final int RAIL_PLACE = -26;
    private static final int GOAT_PLACE = -27;
    private static final int RACK_PLACE = -28;
    private static final int RAILS = 10;
    private static final String HILLS = "minecraft:windswept_hills";

    private RockyFindRules() {}

    static Map<String, Consumer<GameTestHelper>> tests() {
        final Map<String, Consumer<GameTestHelper>> out = new LinkedHashMap<>();
        out.put("a_mine_cart_has_ten_blocks_of_rail", RockyFindRules::aMineCartHasTenBlocksOfRail);
        out.put("a_goat_stays_on_its_ledge_until_there_is_wheat", RockyFindRules::aGoatStaysOnItsLedgeUntilThereIsWheat);
        out.put("the_pickaxes_of_a_rack_can_be_taken", RockyFindRules::thePickaxesOfARackCanBeTaken);
        return out;
    }

    /** One find of every version, each on an island of its own, and awake. */
    private static List<PlacedFind> all(GameTestHelper helper, String name, int place, List<Predicate<PlacedFind>> versions) {
        final List<PlacedFind> out = new ArrayList<>();
        for (int n = 0; n < versions.size(); n++) {
            out.add(ForestFindRules.grown(helper, "rocky", HILLS, name, WorldRules.farAway(helper, place).offset(0, 0, -100 * n), versions.get(n)));
        }
        out.forEach(find -> LivingFindRules.awake(helper.getLevel(), find.box().getCenter(), true));
        return out;
    }

    private static void done(GameTestHelper helper, List<PlacedFind> finds) {
        finds.forEach(find -> LivingFindRules.awake(helper.getLevel(), find.box().getCenter(), false));
        helper.succeed();
    }

    private static List<Entity> of(ServerLevel level, PlacedFind find, EntityType<?> type) {
        return level.getEntitiesOfClass(Entity.class, AABB.of(find.box()).inflate(12), e -> e.getType() == type && !e.isRemoved());
    }

    private static boolean hasTunnel(PlacedFind track) {
        return track.blocks().values().stream().anyMatch(state -> state.is(BlockTags.LOGS));
    }

    public static void aMineCartHasTenBlocksOfRail(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<PlacedFind> tracks = all(helper, "mine_cart", RAIL_PLACE, List.of(it -> has(it, Blocks.COAL_ORE),
                RockyFindRules::hasTunnel, it -> !has(it, Blocks.COAL_ORE) && !hasTunnel(it)));
        helper.runAfterDelay(40, () -> {
            for (final PlacedFind track : tracks) {
                final List<BlockPos> rails = places(track, Blocks.RAIL);
                helper.assertTrue(rails.size() == RAILS && rails.stream().allMatch(p -> level.getBlockState(p).is(Blocks.RAIL)),
                        "there are " + rails.size() + " blocks of rail, and some may have come off");
                final List<Entity> carts = of(level, track, EntityType.MINECART);
                helper.assertTrue(carts.size() == 1 && carts.get(0).blockPosition().equals(track.guests().get(0).cell()), "the cart is " + carts);
                final boolean beside = has(track, Blocks.COAL_ORE);
                helper.assertTrue(rails.contains(carts.get(0).blockPosition()) != beside, "only the cart that met a stone stands beside the rails");
            }
            done(helper, tracks);
        });
    }

    public static void aGoatStaysOnItsLedgeUntilThereIsWheat(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<PlacedFind> crags = all(helper, "ledge_goat", GOAT_PLACE, List.of(it -> it.guests().size() == 1, it -> it.guests().size() == 2));
        helper.runAfterDelay(60, () -> {
            for (final PlacedFind crag : crags) {
                final List<Entity> goats = of(level, crag, EntityType.GOAT);
                helper.assertTrue(goats.size() == crag.guests().size(), "on the rocks are " + goats);
                for (final Entity goat : goats) {
                    final BlockPos ledge = goat.blockPosition();
                    helper.assertTrue(crag.guests().stream().anyMatch(guest -> guest.cell().equals(ledge)), "a goat left its ledge for " + ledge);
                    ForestFindRules.letLive(goat, 1500); // long enough for a few of its leaps
                    helper.assertTrue(goat.blockPosition().equals(ledge) && Entities.tags(goat).contains(WaitingAnimals.WAITS), "a goat leapt off its ledge");
                    lure(helper, goat, ledge);
                }
            }
            done(helper, crags);
        });
    }

    /** Somebody comes with wheat. Within one tick, see {@link ForestFindRules}. */
    private static void lure(GameTestHelper helper, Entity goat, BlockPos ledge) {
        final ServerLevel level = helper.getLevel();
        final ServerPlayer visitor = GuideRules.join(level, new GameProfile(UUID.randomUUID(), "herder"));
        try {
            visitor.setGameMode(GameType.SURVIVAL);
            Entities.place(visitor, ledge.getX() + 3.5, ledge.getY() - 2, ledge.getZ() + 0.5, 0, 0);
            visitor.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
            ForestFindRules.letLive(goat, 100);
            helper.assertTrue(goat.isAlive() && !Entities.tags(goat).contains(WaitingAnimals.WAITS) && !goat.blockPosition().equals(ledge),
                    "a goat doesn't come for wheat, but stays on " + goat.blockPosition());
        } finally {
            level.getServer().getPlayerList().remove(visitor);
        }
    }

    public static void thePickaxesOfARackCanBeTaken(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final List<PlacedFind> racks = all(helper, "pickaxe_rack", RACK_PLACE, List.of(it -> it.guests().size() == 3, it -> it.guests().size() == 2,
                it -> it.guests().size() == 1));
        helper.runAfterDelay(40, () -> racks.forEach(rack -> {
            final List<Display.ItemDisplay> tools = ForestFindRules.axes(level, rack);
            helper.assertTrue(tools.size() == rack.guests().size(), "on the rack are " + tools);
            for (final Display.ItemDisplay tool : tools) {
                final BlockPos below = tool.blockPosition().below();
                helper.assertTrue(level.getBlockState(below).isFaceSturdy(level, below, Direction.UP), "a pickaxe stands on " + level.getBlockState(below));
                level.setBlockAndUpdate(below, Blocks.AIR.defaultBlockState());
            }
        }));
        helper.runAfterDelay(80, () -> {
            racks.forEach(rack -> {
                final int fallen = level.getEntitiesOfClass(ItemEntity.class, AABB.of(rack.box()).inflate(3)).stream().map(ItemEntity::getItem)
                        .filter(stack -> stack.getItem().toString().endsWith("pickaxe") && stack.getDamageValue() > 0).mapToInt(ItemStack::getCount).sum();
                helper.assertTrue(ForestFindRules.axes(level, rack).isEmpty() && fallen == rack.guests().size(), fallen + " of " + rack.guests().size() + " pickaxes fell out");
            });
            done(helper, racks);
        });
    }
}
