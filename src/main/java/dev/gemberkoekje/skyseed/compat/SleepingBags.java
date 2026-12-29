package dev.gemberkoekje.skyseed.compat;

import dev.gemberkoekje.skyseed.Skyseed;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Lays out a sleeping bag of Sophisticated Backpacks. Such a bag belongs to a backpack: the mod takes away a bag whose
 * backpack is missing or doesn't know it. So the backpack comes along, with the upgrade that holds the bag, and both are
 * told where the other is, just as when a player lays one out.
 *
 * <p>Skyseed is not built against the mod, so all of this goes by name. If a later version of the mod is different, the
 * ground is left as it was.
 */
public final class SleepingBags {
    private static final String MOD = "sophisticatedbackpacks";
    private static final String CLASSES = "net.p3pp3rf1y.sophisticatedbackpacks.upgrades.sleeping.";
    private static final Id BAG = Id.of(MOD + ":sleeping_bag");
    private static final Id BACKPACK = Id.of(MOD + ":backpack");
    private static final Id UPGRADE = Id.of(MOD + ":sleeping_upgrade");

    private SleepingBags() {}

    /** Whether there are sleeping bags in this game. */
    public static boolean exist() {
        return Lookup.modLoaded(MOD) && Lookup.hasBlock(BAG) && Lookup.hasBlock(BACKPACK) && Lookup.hasItem(UPGRADE);
    }

    /**
     * Lay out a bag from {@code feet} to {@code pillow}, with its backpack at {@code backpack} beside the feet.
     *
     * @param color the colour of the bag, as red, green and blue in one number
     * @return whether it is there now; if not, nothing has changed
     */
    public static boolean layOut(ServerLevel level, BlockPos pillow, BlockPos feet, BlockPos backpack, int color) {
        if (!exist()) {
            return false;
        }
        final Map<BlockPos, BlockState> before = new LinkedHashMap<>();
        Arrays.asList(pillow, feet, backpack).forEach(pos -> before.put(pos, level.getBlockState(pos)));
        try {
            place(level, pillow, feet, backpack, color);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            Skyseed.LOGGER.warn("[skyseed] no sleeping bag at {}: this version of Sophisticated Backpacks works differently",
                    pillow.toShortString(), e);
            before.forEach((pos, state) -> set(level, pos, state));
            return false;
        }
    }

    private static void place(ServerLevel level, BlockPos pillow, BlockPos feet, BlockPos backpack, int color)
            throws ReflectiveOperationException {
        final Direction facing = Direction.Plane.HORIZONTAL.stream().filter(side -> feet.relative(side).equals(pillow)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("the pillow isn't beside the feet"));
        final BlockState bag = Lookup.blockState(BAG).setValue(HorizontalDirectionalBlock.FACING, facing);
        set(level, backpack, Lookup.blockState(BACKPACK).setValue(HorizontalDirectionalBlock.FACING, facing.getCounterClockWise()));
        set(level, feet, bag.setValue(BedBlock.PART, BedPart.FOOT));
        set(level, pillow, bag.setValue(BedBlock.PART, BedPart.HEAD));

        final ItemStack upgrade = new ItemStack(Lookup.item(UPGRADE));
        call(Class.forName(CLASSES + "SleepingUpgradeItem"), "setColor", upgrade, color);
        final BlockEntity holder = at(level, backpack);
        call(holder, "setBackpack", new ItemStack(Lookup.item(BACKPACK)));
        final Object contents = call(holder, "getStorageWrapper");
        call(call(contents, "getUpgradeHandler"), "setStackInSlot", 0, upgrade);

        final Object link = Class.forName(CLASSES + "SleepingBagDeployment")
                .getConstructor(GlobalPos.class, BlockPos.class, Direction.class, UUID.class)
                .newInstance(GlobalPos.of(level.dimension(), backpack), pillow, facing, UUID.randomUUID());
        call(at(level, pillow), "initialize", link, color);
        call(at(level, feet), "initialize", link, color);
        final Optional<?> bagInBackpack = (Optional<?>) call(Class.forName(CLASSES + "SleepingBagService"), "getUpgrade", contents);
        call(bagInBackpack.orElseThrow(() -> new NoSuchMethodException("the backpack doesn't take the upgrade")),
                "setDeployment", Optional.of(link));
        call(holder, "refreshRenderState");
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static BlockEntity at(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        return Optional.ofNullable(level.getBlockEntity(pos))
                .orElseThrow(() -> new NoSuchFieldException("nothing to fill at " + pos.toShortString()));
    }

    /** Call the public method {@code name} of {@code on}, or a static one if that is a class. */
    private static Object call(Object on, String name, Object... with) throws ReflectiveOperationException {
        final Class<?> type = on instanceof Class<?> itself ? itself : on.getClass();
        for (final Method method : type.getMethods()) {
            if (method.getName().equals(name) && takes(method.getParameterTypes(), with)) {
                return method.invoke(on, with);
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static boolean takes(Class<?>[] wanted, Object[] with) {
        if (wanted.length != with.length) {
            return false;
        }
        for (int i = 0; i < wanted.length; i++) {
            if (!wanted[i].isInstance(with[i]) && !(wanted[i] == int.class && with[i] instanceof Integer)) {
                return false;
            }
        }
        return true;
    }
}
