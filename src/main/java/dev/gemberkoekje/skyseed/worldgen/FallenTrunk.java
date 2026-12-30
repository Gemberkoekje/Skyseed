package dev.gemberkoekje.skyseed.worldgen;

import dev.gemberkoekje.skyseed.compat.Id;
import dev.gemberkoekje.skyseed.compat.Lookup;
import dev.gemberkoekje.skyseed.worldgen.shape.ShapedGround;
import dev.gemberkoekje.skyseed.worldgen.theme.Variant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The bridge across an island that broke in two: the trunk of a tree that grows on it, or a bar of the island's own rock where no
 * trees grow.
 */
final class FallenTrunk {
    /** What the names of trunks end with. Basalt has no ending of its own. */
    private static final List<String> ENDINGS = List.of("_log", "_stem", "");

    private FallenTrunk() {}

    /** Lay it down, and keep the ground around it free: nothing may grow in the way of whoever wants to cross. */
    static void lay(TerrainBuffers buffers, List<BlockPos> treeGround, BlockPos center, ShapedGround.Bridge bridge, Variant variant,
                    BlockState rock) {
        final Direction.Axis axis = bridge.alongX() ? Direction.Axis.X : Direction.Axis.Z;
        final BlockState trunk = wood(variant).map(log -> log.setValue(BlockStateProperties.AXIS, axis)).orElse(rock);
        for (int i = 0; i < bridge.length(); i++) {
            for (int side = 0; side < bridge.width(); side++) {
                final BlockPos p = center.offset(bridge.x(), bridge.y(), bridge.z())
                        .offset(bridge.alongX() ? i : side, 0, bridge.alongX() ? side : i);
                buffers.blockMap().putIfAbsent(p, trunk);
                buffers.surfaceList().removeIf(top -> isBeside(top, p));
                treeGround.removeIf(top -> isBeside(top, p));
            }
        }
    }

    private static boolean isBeside(BlockPos top, BlockPos p) {
        return Math.abs(top.getX() - p.getX()) + Math.abs(top.getZ() - p.getZ()) <= 1;
    }

    /** The trunk of the first tree of {@code variant} that has one. */
    private static Optional<BlockState> wood(Variant variant) {
        return variant == null ? Optional.empty()
                : variant.decoration().trees().stream().map(tree -> wood(tree.feature())).flatMap(Optional::stream).findFirst();
    }

    /**
     * The trunk that belongs to a tree. The names of trees and trunks have words in common, also those of mods:
     * {@code minecraft:dark_oak} has {@code minecraft:dark_oak_log}, and {@code minecraft:huge_red_mushroom} has
     * {@code minecraft:mushroom_stem}. The most words in a row win.
     */
    static Optional<BlockState> wood(Id tree) {
        final String[] words = tree.path().split("[_/]");
        for (int many = words.length; many > 0; many--) {
            for (int from = 0; from + many <= words.length; from++) {
                final String name = String.join("_", Arrays.copyOfRange(words, from, from + many));
                for (final String namespace : List.of(tree.namespace(), "minecraft")) {
                    for (final String ending : ENDINGS) {
                        final Id log = Id.of(namespace + ":" + name + ending);
                        if (Lookup.hasBlock(log) && Lookup.blockState(log).hasProperty(BlockStateProperties.AXIS)) {
                            return Optional.of(Lookup.blockState(log));
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }
}
