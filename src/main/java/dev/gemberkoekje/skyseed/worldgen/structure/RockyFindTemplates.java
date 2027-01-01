package dev.gemberkoekje.skyseed.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.joml.Quaternionf;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.loot;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.of;
import static dev.gemberkoekje.skyseed.worldgen.structure.FindTemplates.onGround;
import static dev.gemberkoekje.skyseed.worldgen.structure.ForestFindTemplates.stuck;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.guest;
import static dev.gemberkoekje.skyseed.worldgen.structure.LivingFindTemplates.waiting;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.along;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.fill;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.put;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.scatter;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.stair;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.standingBarrel;
import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.topSlab;

/**
 * The finds of the rocks: a mine cart on ten blocks of rail, a boulder with a drawing, a stone that balances on another, a goat on
 * a ledge, and a rack of pickaxes (SURPRISEPLAN, batch 9). Laid out as in {@link FindTemplates}.
 */
final class RockyFindTemplates {
    /** How worn the tools are: an iron pickaxe out of 250, a stone one out of 131, a golden one out of 32. */
    private static final int WORN_IRON = 190;
    private static final int WORN_STONE = 70;
    private static final int WORN_GOLD = 20;
    /** A goat is a kid for a whole day. */
    private static final int KID = -24000;

    private RockyFindTemplates() {}

    /** Write the files into {@code dir}, the folder {@code find} of the structures. */
    static void generateInto(Path dir) throws IOException {
        onGround(dir.resolve("mine_cart/round.nbt"), railRound());
        onGround(dir.resolve("mine_cart/out_of_the_rock.nbt"), railOutOfTheRock());
        onGround(dir.resolve("mine_cart/stone_on_the_track.nbt"), stoneOnTheTrack());
        onGround(dir.resolve("drawn_boulder/animal.nbt"), drawing("R...Y", "RRRR.", ".RRRR", ".R..R"));
        onGround(dir.resolve("drawn_boulder/hunter.nbt"), drawing(".B..W", "BBBBW", ".B..W", "B.B.W"));
        onGround(dir.resolve("drawn_boulder/sun.nbt"), drawing("Y.Y.Y", ".YRY.", "YRRRY", ".YRY."));
        onGround(dir.resolve("balanced_stone/on_a_point.nbt"), onAPoint());
        onGround(dir.resolve("balanced_stone/pile.nbt"), pile());
        onGround(dir.resolve("balanced_stone/scales.nbt"), scales());
        onGround(dir.resolve("ledge_goat/lookout.nbt"), goatOnALookout());
        onGround(dir.resolve("ledge_goat/arch.nbt"), goatOnAnArch());
        onGround(dir.resolve("ledge_goat/with_a_kid.nbt"), goatWithAKid());
        onGround(dir.resolve("pickaxe_rack/shelter.nbt"), rack());
        onGround(dir.resolve("pickaxe_rack/in_the_stone.nbt"), pickaxeInTheStone());
        onGround(dir.resolve("pickaxe_rack/grindstone.nbt"), grindstone());
    }

    private static Built withBarrel(Map<BlockPos, BlockState> m, String table, int x, int y, int z, Map<BlockPos, CompoundTag> guests) {
        put(m, standingBarrel(), x, y, z);
        return new Built(m, Map.of(new BlockPos(x, y, z), loot("minecraft:barrel", table)), guests);
    }

    /** The rock of these finds: mostly stone, with other kinds in it. */
    private static BlockState rock(int x, int y, int z) {
        return of(switch (scatter(x, y, z, 7)) {
            case 0, 1 -> Blocks.ANDESITE;
            case 2 -> Blocks.COBBLESTONE;
            default -> Blocks.STONE;
        });
    }

    private static void rocks(Map<BlockPos, BlockState> m, int... cells) {
        for (int i = 0; i < cells.length; i += 3) {
            put(m, rock(cells[i], cells[i + 1], cells[i + 2]), cells[i], cells[i + 1], cells[i + 2]);
        }
    }

    // --- The mine cart ----------------------------------------------------------------------------------------------

    /** A rail on its bed of gravel. */
    private static void rail(Map<BlockPos, BlockState> m, RailShape shape, int... xz) {
        for (int i = 0; i < xz.length; i += 2) {
            put(m, of(Blocks.GRAVEL), xz[i], -1, xz[i + 1]);
            put(m, of(Blocks.RAIL).setValue(BlockStateProperties.RAIL_SHAPE, shape), xz[i], 0, xz[i + 1]);
        }
    }

    /** Round a heap of stones. Give the cart a push, and it goes round. */
    private static Built railRound() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        rail(m, RailShape.SOUTH_EAST, -1, -1);
        rail(m, RailShape.SOUTH_WEST, 2, -1);
        rail(m, RailShape.NORTH_EAST, -1, 1);
        rail(m, RailShape.NORTH_WEST, 2, 1);
        rail(m, RailShape.EAST_WEST, 0, -1, 1, -1, 0, 1, 1, 1);
        rail(m, RailShape.NORTH_SOUTH, -1, 0, 2, 0);
        put(m, of(Blocks.COBBLESTONE), 1, 0, 0);
        put(m, of(Blocks.LANTERN), 1, 1, 0);
        return withBarrel(m, "mine_cart", 0, 0, 0, Map.of(new BlockPos(1, 0, 1), guest("minecart", 90)));
    }

    /** From a tunnel that fell in to a stop block. */
    private static Built railOutOfTheRock() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int x = -3; x <= -1; x++) {
            for (int y = 0; y <= 2; y++) {
                rocks(m, x, y, -3);
            }
        }
        rocks(m, -3, 3, -3, -2, 3, -3, -3, 0, -1, 0, 0, -3);
        put(m, of(Blocks.OAK_LOG), -3, 0, -2, -3, 1, -2, -1, 0, -2, -1, 1, -2);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.X), -3, 2, -2, -2, 2, -2, -1, 2, -2);
        put(m, of(Blocks.LANTERN), -1, 3, -2);
        rail(m, RailShape.NORTH_SOUTH, -2, -2, -2, -1, -2, 0, 2, 0);
        rail(m, RailShape.NORTH_EAST, -2, 1);
        rail(m, RailShape.EAST_WEST, -1, 1, 0, 1, 1, 1);
        rail(m, RailShape.NORTH_WEST, 2, 1);
        rail(m, RailShape.NORTH_SOUTH, 2, -1);
        put(m, along(Blocks.OAK_LOG, Direction.Axis.X), 1, 0, -2, 2, 0, -2, 3, 0, -2);
        put(m, of(Blocks.COBBLESTONE), 2, 1, -2);
        return withBarrel(m, "mine_cart", 0, 0, -1, Map.of(new BlockPos(1, 0, 1), guest("minecart", 90)));
    }

    /** That is why it stands beside it. */
    private static Built stoneOnTheTrack() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        rail(m, RailShape.NORTH_SOUTH, -3, 2, 3, -2);
        rail(m, RailShape.SOUTH_EAST, -3, 0);
        rail(m, RailShape.NORTH_SOUTH, -3, 1);
        rail(m, RailShape.EAST_WEST, -2, 0, -1, 0, 1, 0, 2, 0);
        rail(m, RailShape.NORTH_WEST, 3, 0);
        rail(m, RailShape.NORTH_SOUTH, 3, -1);
        rocks(m, 0, 0, 0, 0, 1, 0, 0, 0, -1, 1, 0, -1);
        put(m, of(Blocks.COBBLESTONE_SLAB), 1, 1, -1, 0, 1, -1);
        put(m, of(Blocks.COAL_ORE), 1, 0, 2);
        put(m, of(Blocks.COBBLESTONE), 0, 0, 2);
        put(m, of(Blocks.LANTERN), 0, 2, 0);
        return withBarrel(m, "mine_cart", 2, 0, 1, Map.of(new BlockPos(-1, 0, 1), guest("minecart", 35)));
    }

    // --- The drawing ------------------------------------------------------------------------------------------------

    /**
     * A boulder with a picture on its front, as one sees it. {@code R} is red earth, {@code Y} ochre, {@code B} soot, {@code W}
     * chalk, and a dot the bare stone.
     */
    private static Built drawing(String... rows) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final int top = rows.length - 1;
        for (int y = 0; y <= top; y++) {
            for (int x = -2; x <= 2; x++) {
                put(m, switch (rows[top - y].charAt(x + 2)) {
                    case 'R' -> of(Blocks.RED_TERRACOTTA);
                    case 'Y' -> of(Blocks.YELLOW_TERRACOTTA);
                    case 'B' -> of(Blocks.BLACK_TERRACOTTA);
                    case 'W' -> of(Blocks.WHITE_TERRACOTTA);
                    default -> of(Blocks.STONE);
                }, x, y, -1);
                if (y < top && !(Math.abs(x) == 2 && y == top - 1)) {
                    rocks(m, x, y, -2);
                }
            }
        }
        rocks(m, -1, top, -2, 0, top, -2, -1, top + 1, -1, 0, top + 1, -1, 1, 0, 2);
        put(m, of(Blocks.COBBLESTONE_SLAB), 1, top + 1, -1, -2, top + 1, -1);
        put(m, of(Blocks.LANTERN), 1, 1, 2);
        put(m, of(Blocks.FLOWER_POT), -1, 0, 0);
        put(m, of(Blocks.GRAVEL), 0, -1, 0, 0, -1, 1, -1, -1, 1);
        return withBarrel(m, "drawn_boulder", -2, 0, 1, Map.of());
    }

    // --- The balanced stone -----------------------------------------------------------------------------------------

    /** A layer of a round stone, three blocks wide. */
    private static void round(Map<BlockPos, BlockState> m, int y, boolean corners) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (corners || x == 0 || z == 0) {
                    rocks(m, x, y, z);
                }
            }
        }
    }

    /** A great round stone on a single small one. */
    private static Built onAPoint() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        rocks(m, 0, 0, 0, -1, 0, 0, 0, 0, -1);
        put(m, of(Blocks.COBBLESTONE), 0, 1, 0);
        round(m, 2, false);
        round(m, 3, true);
        round(m, 4, true);
        round(m, 5, false);
        put(m, of(Blocks.LANTERN), 1, 0, 1);
        return withBarrel(m, "balanced_stone", -2, 0, 0, Map.of());
    }

    /** One on top of the other, each a bit to the side. */
    private static Built pile() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        fill(m, -2, 1, 0, 0, -1, 1, of(Blocks.STONE));
        rocks(m, -2, 0, 0, 0, 0, 1, 1, 0, -1);
        m.remove(new BlockPos(-2, 0, -1));
        m.remove(new BlockPos(1, 0, 1));
        fill(m, 0, 1, 1, 1, -1, 0, of(Blocks.ANDESITE));
        put(m, of(Blocks.STONE), -1, 2, 0, 0, 2, 0, 0, 2, -1);
        put(m, of(Blocks.COBBLESTONE), 0, 3, 0);
        fill(m, 0, 1, 4, 4, 0, 0, of(Blocks.ANDESITE));
        put(m, of(Blocks.COBBLESTONE_SLAB), 1, 5, 0);
        put(m, of(Blocks.LANTERN), -1, 1, 1);
        return withBarrel(m, "balanced_stone", 1, 0, 1, Map.of());
    }

    /** A long stone across another, with a large one at one end and two small ones at the other. */
    private static Built scales() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        fill(m, 0, 0, 0, 1, -1, 0, of(Blocks.ANDESITE));
        for (int x = -2; x <= 2; x++) {
            rocks(m, x, 2, -1, x, 2, 0);
        }
        put(m, of(Blocks.STONE), -2, 3, -1, -2, 3, 0, -1, 3, 0, -2, 4, 0);
        put(m, of(Blocks.COBBLESTONE), 2, 3, -1);
        put(m, of(Blocks.LANTERN), 2, 3, 0);
        rocks(m, -1, 0, -1);
        return withBarrel(m, "balanced_stone", 1, 0, -1, Map.of());
    }

    // --- The goat ---------------------------------------------------------------------------------------------------

    /** Columns of rock, by how high each is, with the north at the top. */
    private static Map<BlockPos, BlockState> crag(String... rows) {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        for (int j = 0; j < rows.length; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                for (int y = 0; y < rows[j].charAt(i) - '0'; y++) {
                    rocks(m, i - 2, y, j - 2);
                }
            }
        }
        return m;
    }

    private static Built goatOnALookout() {
        final Map<BlockPos, BlockState> m = crag("02210", "13541", "12420", "01110", "00000");
        put(m, of(Blocks.LANTERN), 1, 1, 1);
        return withBarrel(m, "ledge_goat", -1, 0, 2, Map.of(new BlockPos(0, 4, 0), waiting("goat", 10)));
    }

    /** One can walk under it. */
    private static Built goatOnAnArch() {
        final Map<BlockPos, BlockState> m = crag("00000", "34043", "23022", "01010", "00000");
        for (int x = -1; x <= 1; x++) {
            rocks(m, x, 4, -1, x, 3, -1);
        }
        rocks(m, 0, 4, 0);
        put(m, of(Blocks.LANTERN), 1, 1, 1);
        return withBarrel(m, "ledge_goat", 2, 0, 1, Map.of(new BlockPos(0, 5, 0), waiting("goat", -15)));
    }

    /** The little one is on a ledge of its own, as high as it dares. */
    private static Built goatWithAKid() {
        final Map<BlockPos, BlockState> m = crag("01210", "12442", "11322", "01121", "00000");
        final CompoundTag kid = waiting("goat", 120);
        kid.putInt("Age", KID);
        put(m, of(Blocks.LANTERN), -1, 1, 1);
        return withBarrel(m, "ledge_goat", 0, 0, 2, Map.of(new BlockPos(0, 4, -1), waiting("goat", -30), new BlockPos(1, 2, 1), kid));
    }

    // --- The rack ---------------------------------------------------------------------------------------------------

    /** A pickaxe that leans against what is behind it, with its head up. */
    private static CompoundTag leaning(String id, int worn) {
        return stuck(id, worn, new Quaternionf().rotateX((float) Math.toRadians(-12)).rotateZ((float) Math.toRadians(45)), 0, 0.62f, -0.3f);
    }

    /** Three pickaxes under a small roof. */
    private static Built rack() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        fill(m, -1, 1, 0, 2, -1, -1, of(Blocks.OAK_PLANKS));
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), -1, 0, 0, 0, 0, 0, 1, 0, 0);
        for (int x = -1; x <= 1; x++) {
            put(m, of(Blocks.OAK_SLAB), x, 3, -1);
            put(m, topSlab(Blocks.OAK_SLAB), x, 2, 0);
        }
        put(m, of(Blocks.GRAVEL), 0, -1, 1, -1, -1, 1);
        final Built built = withBarrel(m, "pickaxe_rack", 1, 0, 1, Map.of(new BlockPos(-1, 1, 0), leaning("stone_pickaxe", WORN_STONE),
                new BlockPos(0, 1, 0), leaning("iron_pickaxe", WORN_IRON), new BlockPos(1, 1, 0), leaning("golden_pickaxe", WORN_GOLD)));
        put(m, of(Blocks.LANTERN), 1, 1, 1);
        return built;
    }

    /** Who pulls it out of the stone isn't king, but does have a pickaxe. */
    private static Built pickaxeInTheStone() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        rocks(m, -1, 0, -1, 0, 0, -1, 1, 0, -1, -1, 0, 0, 1, 0, 0);
        put(m, of(Blocks.STONE), 0, 1, -1);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM), 0, 0, 0);
        put(m, of(Blocks.LANTERN), -1, 1, 0);
        put(m, of(Blocks.GRAVEL), 0, -1, 1);
        final CompoundTag pickaxe = stuck("iron_pickaxe", WORN_IRON, new Quaternionf().rotateY((float) Math.toRadians(25))
                .rotateZ((float) Math.toRadians(213)), 0, 0.35f, 0);
        return withBarrel(m, "pickaxe_rack", 1, 0, 1, Map.of(new BlockPos(0, 2, -1), pickaxe));
    }

    /** Where somebody made them sharp again. */
    private static Built grindstone() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        fill(m, 0, 1, 0, 1, -1, -1, of(Blocks.COBBLESTONE));
        put(m, of(Blocks.COBBLESTONE_SLAB), 0, 2, -1);
        put(m, of(Blocks.LANTERN), 1, 2, -1);
        put(m, along(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X), 0, 0, 0, 1, 0, 0);
        put(m, grinding(Blocks.GRINDSTONE), -1, 0, 0);
        put(m, of(Blocks.GRAVEL), -1, -1, 0, -1, -1, 1, 0, -1, 1);
        return withBarrel(m, "pickaxe_rack", -1, 0, -1, Map.of(new BlockPos(0, 1, 0), leaning("iron_pickaxe", WORN_IRON),
                new BlockPos(1, 1, 0), leaning("stone_pickaxe", WORN_STONE)));
    }

    private static BlockState grinding(Block grindstone) {
        return of(grindstone).setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
    }
}
