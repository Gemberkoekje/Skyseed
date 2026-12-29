package dev.gemberkoekje.skyseed.worldgen.structure;

import dev.gemberkoekje.skyseed.event.WaitingAnimals;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.barrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.loot;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.of;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.onGround;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.candles;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.hangingLantern;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.shutter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.waterCauldron;

/**
 * The finds with somebody at home: a cat, a dog, a trader, bees and an armour stand (SURPRISEPLAN, batch 2). Laid out as in
 * {@link FindTemplates}; whoever belongs to them is in the structure file too, looking south like the front of the find.
 */
final class LivingFindTemplates {
    private static final Block[] FLOWERS = {Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.ALLIUM};
    /** How long a trader stays, as in the game itself: two days. */
    private static final int TWO_DAYS = 48000;

    private LivingFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        for (final String place : new String[]{"barrels", "firewood", "shelf"}) {
            onGround(dir.resolve("barrel_cat/" + place + ".nbt"), barrelCat(place));
        }
        onGround(dir.resolve("kennel/kennel.nbt"), kennel());
        onGround(dir.resolve("trader_rest/stall.nbt"), traderRest());
        for (int hives = 1; hives <= 3; hives++) {
            onGround(dir.resolve("bee_stand/hives_" + hives + ".nbt"), beeStand(hives));
        }
        onGround(dir.resolve("odd_armor_stand/pumpkin.nbt"), niche(Blocks.CANDLE, stand(3, item("carved_pumpkin"), "",
                turned(0, 0, 8), turned(-85, 18, 0), turned(-85, -18, 0))));
        onGround(dir.resolve("odd_armor_stand/pink_cap.nbt"), niche(Blocks.PINK_CANDLE, stand(3, dyed("leather_helmet", 0xF38BAA), "poppy",
                turned(8, -10, -6), turned(-65, 0, 0), turned(20, 0, -18))));
        onGround(dir.resolve("odd_armor_stand/golden_boots.nbt"), niche(Blocks.YELLOW_CANDLE, stand(0, item("golden_boots"), "wooden_sword",
                turned(0, 0, 0), turned(-165, 0, 14), turned(0, 0, -45))));
        onGround(dir.resolve("odd_armor_stand/turtle_shell.nbt"), niche(Blocks.GREEN_CANDLE, stand(3, item("turtle_helmet"), "fishing_rod",
                turned(-8, 0, 0), turned(-55, 0, 6), turned(10, 0, -25))));
    }

    // --- Who is there -----------------------------------------------------------------------------------------------

    /** Somebody who looks {@code yaw} degrees away from the south, clockwise. */
    private static CompoundTag guest(String type, float yaw) {
        final CompoundTag nbt = new CompoundTag();
        nbt.putString("id", "minecraft:" + type);
        nbt.put("Rotation", turned(yaw, 0));
        return nbt;
    }

    /** An animal that sits and waits for somebody to tame it, and doesn't disappear before that. */
    private static CompoundTag waiting(String type, float yaw) {
        final CompoundTag nbt = guest(type, yaw);
        final ListTag marks = new ListTag();
        marks.add(StringTag.valueOf(WaitingAnimals.WAITS));
        nbt.put("Tags", marks);
        nbt.putBoolean("PersistenceRequired", true);
        return nbt;
    }

    private static ListTag turned(float... degrees) {
        final ListTag out = new ListTag();
        for (final float degree : degrees) {
            out.add(FloatTag.valueOf(degree));
        }
        return out;
    }

    private static CompoundTag item(String id) {
        final CompoundTag out = new CompoundTag();
        out.putString("id", "minecraft:" + id);
        out.putInt("count", 1);
        return out;
    }

    private static CompoundTag dyed(String id, int rgb) {
        final CompoundTag color = new CompoundTag();
        color.putInt("rgb", rgb);
        final CompoundTag components = new CompoundTag();
        components.put("minecraft:dyed_color", color);
        final CompoundTag out = item(id);
        out.put("components", components);
        return out;
    }

    /**
     * An armour stand that strikes a pose.
     *
     * @param slot where it wears {@code piece}: 0 = feet, 3 = head
     * @param inHand what it holds, or empty
     */
    private static CompoundTag stand(int slot, CompoundTag piece, String inHand, ListTag head, ListTag right, ListTag left) {
        final CompoundTag nbt = guest("armor_stand", -8);
        nbt.putBoolean("ShowArms", true);
        final CompoundTag pose = new CompoundTag();
        pose.put("Head", head);
        pose.put("RightArm", right);
        pose.put("LeftArm", left);
        nbt.put("Pose", pose);
        final ListTag armor = new ListTag();
        for (int n = 0; n < 4; n++) {
            armor.add(n == slot ? piece : new CompoundTag());
        }
        nbt.put("ArmorItems", armor);
        final ListTag hands = new ListTag();
        hands.add(inHand.isEmpty() ? new CompoundTag() : item(inHand));
        hands.add(new CompoundTag());
        nbt.put("HandItems", hands);
        return nbt;
    }

    // --- Where they are ---------------------------------------------------------------------------------------------

    /** A cat on a barrel, and in that barrel what it likes. */
    private static Built barrelCat(String place) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, standingBarrel(), 0, 0, 0);
        put(m, of(Blocks.RED_CARPET), 0, 1, 0);
        switch (place) {
            case "barrels" -> { // of a fishmonger, one with its lid off
                put(m, barrel(Direction.SOUTH), -1, 0, 0, 0, 0, -1);
                put(m, standingBarrel(), -1, 0, -1);
                put(m, barrel(Direction.EAST), -1, 1, -1);
                put(m, of(Blocks.LANTERN), 0, 1, -1);
                put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.EAST), 1, 0, 0);
                put(m, of(Blocks.FLOWER_POT), 1, 0, -1);
            }
            case "firewood" -> {
                put(m, along(Blocks.OAK_LOG, Direction.Axis.Z), -1, 0, 0, -1, 0, -1, -1, 1, -1, 0, 0, -1);
                put(m, of(Blocks.OAK_SLAB), 0, 1, -1);
                put(m, of(Blocks.STRIPPED_OAK_LOG), 1, 0, -1);
                put(m, of(Blocks.LANTERN), 1, 1, -1);
            }
            default -> {
                put(m, barrel(Direction.EAST), -1, 0, 0);
                put(m, of(Blocks.POTTED_FERN), -1, 1, 0);
                put(m, of(Blocks.OAK_FENCE), -1, 0, -1, -1, 1, -1, 1, 0, -1, 1, 1, -1);
                put(m, of(Blocks.OAK_SLAB), -1, 2, -1, 0, 2, -1, 1, 2, -1);
                put(m, barrel(Direction.SOUTH), 0, 0, -1);
                put(m, hangingLantern(), 0, 1, -1);
            }
        }
        return new Built(m, Map.of(BlockPos.ZERO, loot("minecraft:barrel", "cat")), Map.of(new BlockPos(0, 1, 0), waiting("cat", -18)));
    }

    /** A kennel with a name on it, a mat, a bowl, a barrel of bones, and where the dog has been digging. */
    private static Built kennel() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int z = -2; z <= -1; z++) {
            put(m, stair(Blocks.OAK_STAIRS, Direction.EAST, Half.BOTTOM), -1, 0, z);
            put(m, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM), 1, 0, z);
            put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z), 0, 1, z);
        }
        put(m, shutter(Blocks.OAK_TRAPDOOR, Direction.SOUTH), 0, 0, -2);
        put(m, of(Blocks.OAK_WALL_SIGN).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 0, 1, 0);
        put(m, of(Blocks.RED_CARPET), 0, 0, -1, 0, 0, 0);
        put(m, standingBarrel(), 2, 0, -1);
        put(m, waterCauldron(3), 2, 0, 0);
        put(m, of(Blocks.FLOWER_POT), 1, 0, 1);
        put(m, of(Blocks.OAK_FENCE), -2, 0, -1, -2, 0, 0);
        put(m, of(Blocks.LANTERN), -2, 1, 0);
        put(m, of(Blocks.COARSE_DIRT), -2, -1, 1, -2, -1, 2, -1, -1, 2);
        return new Built(m, Map.of(new BlockPos(2, 0, -1), loot("minecraft:barrel", "dog")), Map.of(BlockPos.ZERO, waiting("wolf", -22)));
    }

    /** A stall with an awning, plants for sale and hay for the llama. */
    private static Built traderRest() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final BlockState cloth = of(Blocks.OAK_TRAPDOOR).setValue(BlockStateProperties.HALF, Half.TOP);
        for (int x = -2; x <= 0; x++) {
            final BlockState color = of(x == -1 ? Blocks.YELLOW_CARPET : Blocks.LIGHT_BLUE_CARPET);
            put(m, cloth, x, 2, -2, x, 2, -1, x, 1, 0);
            put(m, color, x, 3, -2, x, 3, -1, x, 2, 0);
        }
        put(m, of(Blocks.OAK_FENCE), -2, 0, -2, -2, 1, -2, -2, 2, -2, 0, 0, -2, 0, 1, -2, 0, 2, -2, -2, 0, 0, -2, 1, 0, 0, 0, 0, 0, 1, 0);
        put(m, of(Blocks.PURPLE_CARPET), -1, 0, -1, -1, 0, 0, -1, 0, 1);
        put(m, standingBarrel(), -2, 0, -1);
        put(m, barrel(Direction.SOUTH), -1, 0, -2, 0, 0, -1);
        put(m, of(Blocks.LANTERN), -1, 1, -2);
        put(m, of(Blocks.POTTED_CHERRY_SAPLING), -2, 1, -1);
        put(m, of(Blocks.POTTED_BLUE_ORCHID), -2, 0, 1);
        put(m, of(Blocks.POTTED_BAMBOO), 0, 1, -1);
        put(m, of(Blocks.POTTED_CACTUS), 0, 0, 1);
        put(m, along(Blocks.HAY_BLOCK, Direction.Axis.X), 1, 0, -2);
        put(m, of(Blocks.OAK_FENCE), 2, 0, -2, 2, 1, -2);
        final CompoundTag trader = guest("wandering_trader", -14);
        trader.putInt("DespawnDelay", TWO_DAYS);
        return new Built(m, Map.of(new BlockPos(0, 0, -1), loot("minecraft:barrel", "trader")),
                Map.of(new BlockPos(-1, 0, 1), trader, new BlockPos(2, 0, 0), guest("trader_llama", -28)));
    }

    /** Hives on a bench under a little roof, with a bed of flowers of their own. */
    private static Built beeStand(int hives) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (final int x : new int[]{-2, 2}) {
            put(m, of(hives == 1 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE_WALL), x, 0, -1);
            put(m, of(Blocks.OAK_FENCE), x, 1, -1, x, 2, -1);
        }
        for (int x = -2; x <= 2; x++) {
            put(m, of(Blocks.OAK_SLAB), x, 3, -1);
            if (hives > 1 || x > -2) { // a shingle blew off the old one
                put(m, topSlab(Blocks.OAK_SLAB), x, 2, 0);
            }
            put(m, of(Blocks.GRASS_BLOCK), x, -1, 1);
            if (hives > 1 || x % 2 == 0) {
                put(m, of(FLOWERS[x + 2]), x, 0, 1);
            }
        }
        put(m, topSlab(Blocks.OAK_SLAB), -1, 0, -1, 0, 0, -1, 1, 0, -1);
        final BlockState full = of(Blocks.BEEHIVE).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                .setValue(BlockStateProperties.LEVEL_HONEY, 5);
        final BlockState filling = full.setValue(BlockStateProperties.LEVEL_HONEY, 2);
        switch (hives) {
            case 1 -> {
                put(m, full, 0, 1, -1);
                put(m, of(Blocks.POTTED_DANDELION), -1, 1, -1);
                put(m, of(Blocks.LANTERN), 1, 1, -1);
                return new Built(m, Map.of());
            }
            case 2 -> {
                put(m, full, -1, 1, -1);
                put(m, filling, 1, 1, -1);
                put(m, of(Blocks.LANTERN), 0, 1, -1);
            }
            default -> {
                put(m, full, -1, 1, -1, 1, 1, -1);
                put(m, filling, 0, 1, -1);
            }
        }
        put(m, standingBarrel(), -2, 0, 0);
        return new Built(m, Map.of(new BlockPos(-2, 0, 0), loot("minecraft:barrel", "bees")));
    }

    /** A niche for a hero, with {@code who} in it. */
    private static Built niche(Block candle, CompoundTag who) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        put(m, of(Blocks.MOSSY_COBBLESTONE), -1, 0, -1, 1, 0, -1, 0, 2, -1);
        put(m, of(Blocks.COBBLESTONE_WALL), -1, 1, -1, 1, 1, -1);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.EAST, Half.BOTTOM), -1, 2, -1);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.WEST, Half.BOTTOM), 1, 2, -1);
        put(m, of(Blocks.COBBLESTONE_SLAB), 0, 3, -1, 0, 0, 0, 0, 0, -1);
        put(m, hangingLantern(), 0, 1, -1);
        put(m, candles(candle, 3).setValue(BlockStateProperties.LIT, true), -1, 0, 0);
        put(m, candles(candle, 2).setValue(BlockStateProperties.LIT, true), 1, 0, 0);
        return new Built(m, Map.of(), Map.of(BlockPos.ZERO, who));
    }
}
