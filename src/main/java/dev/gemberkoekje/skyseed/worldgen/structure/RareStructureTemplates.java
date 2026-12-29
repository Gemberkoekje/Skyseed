package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Code-authored templates for the {@code rare_structures} surprises that occasionally germinate in place of an
 * ordinary island: the snowy {@link #igloo()} (a rounded snow dome with a zombie villager to cure and an
 * igloo-loot chest), the {@link #abandonedCottage()} (a cobwebbed ruin of a Hamlet home, haunted by a zombie
 * villager), the {@link #oceanRuin()} (a flooded stone-brick basin with suspicious sand and a sunken chest), and the
 * {@link #impaledBoat()} (a wrecked longboat beset in sea ice and impaled on a blue-ice spike, on cold water isles).
 * The mobs themselves come from each rare structure's {@code mobs} pack (spawned at the island centre); these
 * templates are the architecture. Written to {@code .nbt} at dev time — see {@link DevStructureGenerator}.
 */
public final class RareStructureTemplates {
    private RareStructureTemplates() {}

    public static void generateInto(Path base) throws IOException {
        writeIfAbsent(base.resolve("igloo/igloo.nbt"), igloo());
        writeIfAbsent(base.resolve("abandoned/cottage.nbt"), abandonedCottage());
        writeIfAbsent(base.resolve("ocean_ruin/ruin.nbt"), oceanRuin());
        writeIfAbsent(base.resolve("evoker_cell/cell.nbt"), evokerCell());
        writeIfAbsent(base.resolve("vault_cell/cell.nbt"), vaultCell());
        writeIfAbsent(base.resolve("impaled_boat/wreck.nbt"), impaledBoat());
        writeIfAbsent(base.resolve("ruined_chapel/chapel.nbt"), ruinedChapel()); // VARIETYSTRUCTUREPLAN Band 3 (B25)
    }

    /**
     * The <b>Impaled Boat</b> — our small, hand-built answer to Iron's Spells' oversized Impaled Icebreaker (which
     * clips smaller islands and now lives only on huge_aquatic). A wrecked spruce longboat sits <em>beset in a floe of
     * sea ice</em> (a radius-5 disc of packed/blue ice with a few open water leads): sides that flare out under a dark top
     * strake, a high stem and stern, a mast with a yard and what the wind left of the sail. A blue-ice spike has come up
     * <em>through</em> its south side (the "impaled" motif) and leans over it; the topmast and torn-off planks lie on the ice.
     * A soul-lantern burns on the sternpost, over an underwater-ruin chest in the hold. Self-contained — it brings its own
     * ice + water, so it reads as a frozen wreck on a cold Aquatic isle or a Frozen one alike, regardless of the theme's own
     * pond. All vanilla blocks, so it ships in the base mod. Iron's exploration loot reaches the chest through the
     * {@code underwater_ruin_big} global loot modifier. See {@code IRONSPELLSPLAN.md}. Laid out round its anchor at (0, 0),
     * the bow to the west.
     */
    private static Built impaledBoat() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.SPRUCE_PLANKS.defaultBlockState();
        final BlockState strake = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        final BlockState strakeSlab = Blocks.DARK_OAK_SLAB.defaultBlockState();
        final BlockState log = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
        final BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        final BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        final BlockState sail = Blocks.WHITE_WOOL.defaultBlockState();
        final BlockState wornSail = Blocks.LIGHT_GRAY_WOOL.defaultBlockState();

        // The sea-ice floe (y=0): an irregular radius-5 disc of packed/blue ice, snow and clear ice — the frozen sea
        // the boat is beset in. A handful of interior cells are open water "leads" (cracks in the ice); all leads sit
        // well inside the rim so the water is walled by ice and never spills into the void.
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                if (sq(x) + sq(z) <= 25) {
                    m.put(new BlockPos(x, 0, z), seaIce(x + 5, z + 5));
                }
            }
        }
        put(m, Blocks.WATER.defaultBlockState(), 0, 0, -3, -1, 0, -3, 1, 0, 3, 0, 0, 3, -2, 0, -2, 2, 0, 2);
        // Ice shoved up against the hull.
        put(m, packedIce, -3, 1, -3, -4, 1, -2, -3, 1, 2, -3, 1, 3, -3, 2, 2, 3, 1, -3, 4, 1, -2, 4, 1, 2);
        put(m, blueIce, -4, 1, 2);

        // The hull: a flat bottom, sides of upside-down stairs that flare out, and the top strake.
        fill(m, -3, 3, 1, 1, -1, 1, plank);
        fill(m, -2, 3, 1, 1, -2, -2, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP));
        fill(m, -2, 3, 1, 1, 2, 2, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP));
        fill(m, -2, 3, 2, 2, -2, -2, strake);
        fill(m, -2, 3, 2, 2, 2, 2, strake);
        // It narrows to the bow, where it rises to the stem.
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.TOP), -3, 1, -1);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.TOP), -3, 1, 1);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.EAST, Half.TOP), -4, 1, 0);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.TOP), -5, 3, 0);
        put(m, strake, -3, 2, -1, -3, 2, 1);
        put(m, log, -4, 2, 0, -4, 3, 0);
        put(m, strakeSlab, -4, 4, 0, -3, 3, -1, -3, 3, 1, -2, 3, -2, -2, 3, 2);
        // The stern, square, with a lantern on one of its posts.
        fill(m, 4, 4, 1, 1, -1, 1, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP));
        fill(m, 4, 4, 2, 2, -1, 1, strake);
        put(m, strakeSlab, 4, 3, -1, 4, 3, 1);
        put(m, plank, 4, 3, 0);
        put(m, log, 3, 3, -2, 3, 3, 2);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState(), 3, 4, -2);

        // The hole in the south side, a gap in the rail across from it, and what came off.
        clear(m, 0, 1, 2, 0, 2, 2, 1, 2, 2, 2, 2, 2, 0, 2, -2);
        put(m, strakeSlab, 1, 2, -2, 3, 1, 4);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.TOP), 2, 1, 1);
        put(m, stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM), -1, 1, 4);
        // The spike: up out of the floe, through the side and over the boat.
        put(m, blueIce, 1, 1, 3, 1, 1, 2, 2, 1, 2, 1, 1, 1, 1, 2, 2, 1, 2, 1, 1, 3, 1, 1, 4, 1, 1, 4, 0, 1, 5, 0);
        put(m, packedIce, 0, 1, 3, 2, 1, 3, 1, 2, 3, 0, 2, 1, 1, 3, 2, 1, 3, 0, 1, 5, 1, 1, 6, 0, 1, 6, -1, 1, 7, -1);

        // The mast, its yard, the rags of the sail; the topmast lies on the ice.
        fill(m, -1, -1, 1, 6, 0, 0, log);
        fill(m, -2, -2, 6, 6, -2, 2, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
        put(m, sail, -2, 5, -2, -2, 5, -1, -2, 5, 1, -2, 5, 2, -2, 4, -2, -2, 4, 0, -2, 3, -1);
        put(m, wornSail, -2, 5, 0, -2, 4, -1, -2, 4, 2, -1, 1, -3);
        fill(m, -2, 0, 1, 1, -4, -4, along(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        put(m, Blocks.SPRUCE_FENCE.defaultBlockState(), -1, 7, 0, 1, 1, -4);

        // In the boat: a thwart, the hold with the ruin chest (Iron's loot reaches it via the GLM), a web, snow. Snow can't
        // lie on packed ice, only on the wood.
        fill(m, -2, -2, 2, 2, -1, 1, topSlab(Blocks.SPRUCE_SLAB));
        m.put(new BlockPos(3, 2, 0), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(3, 2, 0), StructureParts.lootChest("minecraft:chests/underwater_ruin_big"));
        put(m, standingBarrel(), 3, 2, -1, 3, 2, 1);
        put(m, Blocks.COBWEB.defaultBlockState(), 0, 2, -1);
        drift(m, 1, -1, 3, 2, 2, 2, -1);
        drift(m, 2, -2, 3, 1, -1, 2, -1, -1, 3, -2, 2, 3, -2);
        drift(m, 3, -1, 2, 1);
        drift(m, 4, -3, 2, 0);

        StructureParts.linkFences(m);
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:packed_ice");
        return shifted(new Built(m, bes), 5, 5);
    }

    /** A deterministic frozen-sea ice mix for the floe: mostly packed ice, some blue ice, a little clear ice / snow. */
    private static BlockState seaIce(int a, int b) {
        return switch (Math.floorMod(a * 7 + b * 13, 8)) {
            case 4, 5 -> Blocks.BLUE_ICE.defaultBlockState();
            case 6 -> Blocks.ICE.defaultBlockState();
            case 7 -> Blocks.SNOW_BLOCK.defaultBlockState();
            default -> Blocks.PACKED_ICE.defaultBlockState();
        };
    }

    /**
     * The <b>Igloo</b>: a snow dome (not an ice box) that snow layers round off at every step, with an ice window on both sides
     * and a low tunnel for an entrance. The dome closes over the doorway, so the inside — and the zombie villager from the
     * mobs pack — can't see the sky. Inside: a bed and a rug, a furnace and a workbench, the cleric's brewing stand with a
     * cauldron of water, a barrel, an igloo-loot chest and a dim redstone torch. The bed is not red on purpose: every red bed
     * in a structure gets a villager. Laid out round its anchor at (0, 0); the dome's centre is one block behind it.
     */
    private static Built igloo() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();

        // The dome, by squared distance from its centre: a floor, a wall two high, a shoulder, a cap. Wherever a step shows,
        // snow lies on it, thinner towards its edge.
        for (int x = -3; x <= 3; x++) {
            for (int dz = -3; dz <= 3; dz++) {
                final int z = dz + 1;
                final int d2 = sq(x) + sq(dz);
                if (d2 > 13) {
                    continue;
                }
                put(m, snow, x, 0, z);
                if (d2 >= 9) {
                    put(m, snow, x, 1, z, x, 2, z);
                }
                if (d2 == 13) {
                    drift(m, 5, x, 3, z);
                } else if (d2 >= 2) {
                    put(m, snow, x, 3, z);
                }
                if (d2 <= 5) {
                    put(m, snow, x, 4, z);
                    drift(m, d2 < 2 ? 5 : d2 == 2 ? 3 : d2 == 4 ? 2 : 1, x, 5, z);
                } else if (d2 <= 10) {
                    drift(m, d2 == 8 ? 5 : d2 == 9 ? 3 : 2, x, 4, z);
                }
            }
        }
        // The tunnel, the doorway and a step in front.
        for (int z = -4; z <= -3; z++) {
            fill(m, -1, 1, 0, 3, z, z, snow);
            clear(m, 0, 1, z, 0, 2, z);
            drift(m, 4, -1, 3, z, 1, 3, z);
            drift(m, 2, 0, 4, z);
        }
        clear(m, 0, 1, -2, 0, 2, -2);
        put(m, snow, 0, 0, -5);
        put(m, Blocks.ICE.defaultBlockState(), -3, 2, 1, 3, 2, 1);

        // Outside: drifts, a cut block that was never used, a log under the snow.
        put(m, snow, 3, 1, -3);
        put(m, along(Blocks.SPRUCE_LOG, Direction.Axis.X), -3, 1, -2);
        drift(m, 1, -2, 1, -4, 3, 1, -2, -4, 1, 1);
        drift(m, 2, -2, 1, -3, -4, 1, 0, 4, 1, 2, 3, 2, -3, -3, 2, -2);
        drift(m, 3, 2, 1, -3);

        // The kit round the edge. The redstone torch gives light 7, too little to melt snow or ice.
        final BlockState bed = Blocks.LIGHT_BLUE_BED.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        put(m, bed.setValue(BlockStateProperties.BED_PART, BedPart.FOOT), -2, 1, 2);
        put(m, bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD), -2, 1, 3);
        put(m, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -2, 1, -1);
        put(m, Blocks.CRAFTING_TABLE.defaultBlockState(), -2, 1, 0);
        put(m, Blocks.BREWING_STAND.defaultBlockState(), 2, 1, -1);
        put(m, waterCauldron(3), 2, 1, 0);
        put(m, standingBarrel(), 2, 1, 2);
        m.put(new BlockPos(2, 1, 3), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(2, 1, 3), StructureParts.lootChest("minecraft:chests/igloo_chest"));
        put(m, Blocks.REDSTONE_TORCH.defaultBlockState(), -1, 1, 3);
        fill(m, -1, 1, 1, 1, 1, 2, Blocks.RED_CARPET.defaultBlockState());
        fill(m, 0, 0, 1, 1, 1, 2, Blocks.WHITE_CARPET.defaultBlockState());

        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:snow_block");
        return shifted(new Built(m, bes), 4, 5);
    }

    /**
     * The <b>Abandoned Cottage</b> — a Hamlet home gone to ruin: a 7×7 plank house on a mossy cobblestone foot whose
     * spruce gable has <em>fallen in</em> over the north-east corner. The ridge pole still spans the hole with a few bare
     * rafters on it, the corner wall has crumbled down in steps, and the roof lies in the room and the grass where it
     * landed. A dead hearth under a broken chimney, a door left ajar, vines, moss and cobwebs do the rest. Pointedly
     * no bed: the zombie villager that spawns in the middle is the last "resident", and a bed would bring a live one.
     */
    private static Built abandonedCottage() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState plank = Blocks.OAK_PLANKS.defaultBlockState();
        final BlockState log = Blocks.OAK_LOG.defaultBlockState();
        final BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        final BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        final BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        final BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
        final BlockState pane = Blocks.GLASS_PANE.defaultBlockState();
        final BlockState web = Blocks.COBWEB.defaultBlockState();
        final int max = 6, mid = 3;

        // Floor and walls: a stone foot under two courses of planks, log corners, the north-east one snapped off.
        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                m.put(new BlockPos(x, 0, z), plank);
                if (x == 0 || x == max || z == 0 || z == max) {
                    m.put(new BlockPos(x, 1, z), Math.floorMod(x * 5 + z * 3, 3) == 0 ? mossy : cobble);
                    m.put(new BlockPos(x, 2, z), plank);
                    m.put(new BlockPos(x, 3, z), plank);
                }
            }
        }
        fill(m, 0, 0, 1, 3, 0, 0, log);
        fill(m, 0, 0, 1, 3, max, max, log);
        fill(m, max, max, 1, 3, max, max, log);
        m.put(new BlockPos(max, 1, 0), log);
        for (final BlockPos gap : new BlockPos[]{
                new BlockPos(max, 2, 0), new BlockPos(max, 3, 0),                                      // the snapped post
                new BlockPos(4, 3, 0), new BlockPos(5, 3, 0), new BlockPos(5, 2, 0),                   // front wall, stepped
                new BlockPos(max, 1, 1), new BlockPos(max, 2, 1), new BlockPos(max, 3, 1),             // side wall, stepped
                new BlockPos(max, 3, 2), new BlockPos(max, 3, 3),
                new BlockPos(0, 2, 2), new BlockPos(2, 2, max)}) {                                     // smashed windows
            m.remove(gap);
        }
        m.put(new BlockPos(max, 2, 2), stair(Blocks.OAK_STAIRS, Direction.SOUTH, Half.BOTTOM));
        m.put(new BlockPos(max, 2, 4), Blocks.OAK_FENCE.defaultBlockState());
        m.put(new BlockPos(0, 2, 4), pane);
        m.put(new BlockPos(4, 2, max), pane);
        final BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.OPEN, true);
        m.put(new BlockPos(mid, 1, 0), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        m.put(new BlockPos(mid, 2, 0), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // The roof, minus the part that came down; the ridge pole and a few rafters outlasted it.
        final Map<BlockPos, BlockState> roof = new HashMap<>();
        StructureParts.gableRoof(roof, 0, max, 0, max, 3, plank, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, 1);
        roof.keySet().removeIf(p -> cottageRoofFell(p.getX(), p.getZ()));
        m.putAll(roof);
        fill(m, mid, mid, 6, 6, -1, max - 1, along(Blocks.OAK_LOG, Direction.Axis.Z));
        for (final BlockPos rafter : new BlockPos[]{
                new BlockPos(4, 5, 1), new BlockPos(4, 5, 3), new BlockPos(5, 4, 3), new BlockPos(max, 3, 3)}) {
            m.put(rafter, stair(Blocks.OAK_STAIRS, Direction.WEST, Half.BOTTOM));
        }

        // The hearth, set into the west wall under what is left of its chimney.
        m.put(new BlockPos(0, 1, 3), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false)
                .setValue(CampfireBlock.FACING, Direction.EAST));
        m.put(new BlockPos(0, 2, 3), cobble);
        fill(m, -1, -1, 1, 4, 3, 3, cobble);
        m.put(new BlockPos(-1, 2, 3), mossy);
        m.put(new BlockPos(-1, 5, 3), Blocks.COBBLESTONE_WALL.defaultBlockState());
        m.put(new BlockPos(-1, 1, 2), mossy);
        m.put(new BlockPos(-1, 1, 4), mossy);
        m.put(new BlockPos(-1, 1, 5), Blocks.COBBLESTONE_SLAB.defaultBlockState());

        // Where the roof landed: in the corner of the room and out in the grass.
        m.put(new BlockPos(5, 1, 1), stair(Blocks.SPRUCE_STAIRS, Direction.WEST, Half.BOTTOM));
        m.put(new BlockPos(5, 1, 2), stair(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM));
        m.put(new BlockPos(4, 1, 1), Blocks.SPRUCE_SLAB.defaultBlockState());
        m.put(new BlockPos(4, 1, 2), Blocks.SPRUCE_PLANKS.defaultBlockState());
        m.put(new BlockPos(7, 1, 0), stair(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM));
        m.put(new BlockPos(7, 1, 1), Blocks.SPRUCE_SLAB.defaultBlockState());
        m.put(new BlockPos(max, 1, -1), plank);

        // The wild moving in. Every plant brings its own soil: the island under it may be sand.
        for (final BlockPos p : new BlockPos[]{new BlockPos(mid, 0, 3), new BlockPos(2, 0, 4), new BlockPos(4, 0, 4)}) {
            m.put(p, moss);
        }
        m.put(new BlockPos(mid, 1, 3), Blocks.MOSS_CARPET.defaultBlockState());
        m.put(new BlockPos(2, 1, 4), Blocks.MOSS_CARPET.defaultBlockState());
        m.put(new BlockPos(4, 1, 4), Blocks.FERN.defaultBlockState());
        for (final BlockPos soil : new BlockPos[]{
                new BlockPos(7, 0, 2), new BlockPos(7, 0, 4), new BlockPos(1, 0, -1), new BlockPos(5, 0, -1)}) {
            m.put(soil, dirt);
        }
        m.put(new BlockPos(7, 1, 2), Blocks.FERN.defaultBlockState());
        m.put(new BlockPos(7, 1, 4), Blocks.AZALEA.defaultBlockState());
        m.put(new BlockPos(1, 1, -1), Blocks.FERN.defaultBlockState());
        m.put(new BlockPos(5, 1, -1), Blocks.SHORT_GRASS.defaultBlockState());
        final BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        m.put(new BlockPos(-1, 1, 0), leaves);
        m.put(new BlockPos(-1, 1, 1), leaves);
        m.put(new BlockPos(-1, 2, 1), leaves);
        for (int y = 1; y <= 2; y++) {
            m.put(new BlockPos(7, y, 5), vine(Direction.WEST));
        }
        m.put(new BlockPos(7, 2, max), vine(Direction.WEST));
        for (int y = 1; y <= 3; y++) {
            m.put(new BlockPos(1, y, 7), vine(Direction.NORTH));
        }
        m.put(new BlockPos(5, 3, 7), vine(Direction.NORTH));
        m.put(new BlockPos(5, 2, 7), vine(Direction.NORTH));

        // What the last owner left: a table and chair, a barrel, webs, and a looted-but-not-empty chest.
        m.put(new BlockPos(2, 1, 5), Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        m.put(new BlockPos(mid, 1, 5), stair(Blocks.OAK_STAIRS, Direction.EAST, Half.BOTTOM));
        m.put(new BlockPos(1, 1, 5), Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        for (final BlockPos w : new BlockPos[]{new BlockPos(1, 1, 1), new BlockPos(1, 2, 1), new BlockPos(1, 3, 5), new BlockPos(5, 3, 5)}) {
            m.put(w, web);
        }
        m.put(new BlockPos(5, 1, 5), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        bes.put(new BlockPos(5, 1, 5), StructureParts.lootChest("minecraft:chests/village/village_plains_house"));

        linkFences(m);
        StructureParts.anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:moss_block");
        return shifted(new Built(m, bes), 1, 1);
    }

    /** The columns of the {@link #abandonedCottage()} roof that are gone: the north-east quarter and three stray holes. */
    private static boolean cottageRoofFell(int x, int z) {
        return x >= 3 && z <= 2 || x >= 4 && z <= 3 || x >= 6 && z <= 4
                || x == 5 && z == 4 || x == 1 && z == 5 || x == 2 && z == -1;
    }

    /**
     * A 7×7 flooded stone-brick basin standing where the Aquatic pond would be: weathered walls hold a 2-deep
     * pool, suspicious sand hides archaeology finds on the floor, and a sunken chest carries underwater-ruin
     * loot. The lower two wall courses are kept intact to contain the water; the top course is broken for ruin.
     */
    private static Built oceanRuin() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState water = Blocks.WATER.defaultBlockState();
        final int max = 6, mid = 3;

        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                m.put(new BlockPos(x, 0, z), weathered(x, z)); // floor
                final boolean perim = x == 0 || x == max || z == 0 || z == max;
                if (perim) {
                    // Two intact lower courses contain the pool; a broken (sometimes-missing) top course.
                    m.put(new BlockPos(x, 1, z), weathered(x, z + 1));
                    m.put(new BlockPos(x, 2, z), weathered(x + 1, z));
                    if ((x * 5 + z) % 3 != 0) {
                        m.put(new BlockPos(x, 3, z), weathered(x, z));
                    }
                } else {
                    // Interior: a 2-deep pool over the floor.
                    m.put(new BlockPos(x, 1, z), water);
                    m.put(new BlockPos(x, 2, z), water);
                }
            }
        }
        // Suspicious sand/gravel sunk in the floor — brush them for ocean-ruin archaeology.
        for (final BlockPos s : new BlockPos[]{new BlockPos(2, 0, 2), new BlockPos(4, 0, 4), new BlockPos(2, 0, 4)}) {
            m.put(s, Blocks.SUSPICIOUS_SAND.defaultBlockState());
            bes.put(s, StructureParts.suspicious("minecraft:archaeology/ocean_ruin_warm"));
        }
        m.put(new BlockPos(4, 0, 2), Blocks.SUSPICIOUS_GRAVEL.defaultBlockState());
        bes.put(new BlockPos(4, 0, 2), StructureParts.suspicious("minecraft:archaeology/ocean_ruin_cold"));

        // A sunken chest in the pool corner.
        m.put(new BlockPos(1, 1, 1), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(1, 1, 1), StructureParts.lootChest("minecraft:chests/underwater_ruin_big"));
        // A couple of broken pillars rising clear of the water.
        for (int h = 1; h <= 4; h++) {
            m.put(new BlockPos(5, h, 5), weathered(5, h));
        }
        m.put(new BlockPos(5, 1, 2), weathered(0, 0));
        m.put(new BlockPos(5, 2, 2), Blocks.MOSSY_STONE_BRICKS.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:stone_bricks");
        return new Built(m, bes);
    }

    /**
     * The <b>Evoker Cell</b> — the little sister of the {@link WoodlandMansionTemplates woodland mansion}, holding one
     * evoker, spawned via the rare structure's {@code mobs} pack into the centre; on its death it drops the bootstrap
     * <b>Totem of Undying</b>. Birch panels in a dark oak frame between cobblestone corner pillars, a steep roof, a porch
     * with the illagers' banners, a chimney over a burning hearth; inside a study with a woodland-mansion chest, open to
     * the rafters, and the barred corner that gives it its name. Rare on a Forest grown in a {@code dark_forest} biome and
     * on a Meadow. Laid out round its anchor at (0, 0), the door to the north; the nine cells round the anchor stay clear
     * for the evoker.
     */
    private static Built evokerCell() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        cellWalls(m);
        cellRoof(m);
        cellPorch(m, bes);
        cellHearth(m);
        cellStudy(m, bes);
        final BlockState bush = Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        put(m, bush, 3, 1, -4, -3, 1, -4, 4, 1, 2, 4, 1, -2, 2, 1, 4);

        StructureParts.anchor(m, bes, new BlockPos(0, 0, 0), "minecraft:dark_oak_planks");
        return shifted(new Built(m, bes), 4, 5);
    }

    /** Seven by seven: a cobblestone foot and corner pillars, birch panels between dark oak posts, a beam on top. */
    private static void cellWalls(Map<BlockPos, BlockState> m) {
        final BlockState log = Blocks.DARK_OAK_LOG.defaultBlockState();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                put(m, Math.max(Math.abs(x), Math.abs(z)) == 3 ? oldCobble(x, 0, z) : Blocks.DARK_OAK_PLANKS.defaultBlockState(), x, 0, z);
            }
        }
        for (int t = -3; t <= 3; t++) {
            for (final int[] c : new int[][]{{t, -3}, {t, 3}, {-3, t}, {3, t}}) {
                final int x = c[0], z = c[1];
                if (Math.abs(t) == 3) {
                    for (int y = 1; y <= 5; y++) {
                        put(m, oldCobble(x, y, z), x, y, z);
                    }
                    continue;
                }
                put(m, oldCobble(x, 1, z), x, 1, z);
                fill(m, x, x, 2, 4, z, z, Math.abs(t) == 1 ? log : Blocks.BIRCH_PLANKS.defaultBlockState());
                put(m, along(Blocks.DARK_OAK_LOG, Math.abs(z) == 3 ? Direction.Axis.X : Direction.Axis.Z), x, 5, z);
            }
        }
        // The illagers' red windows beside the door, tall ones in the back, the east wall and beside the chimney.
        for (int y = 2; y <= 3; y++) {
            put(m, Blocks.RED_STAINED_GLASS_PANE.defaultBlockState(), -2, y, -3, 2, y, -3);
            put(m, Blocks.GLASS_PANE.defaultBlockState(), 0, y, 3, 3, y, 0, -3, y, -2, -3, y, 2);
        }
        put(m, log, 0, 4, 3, 3, 4, 0);
        door(m, Blocks.DARK_OAK_DOOR, new BlockPos(0, 1, -3), Direction.SOUTH, false);
        put(m, along(Blocks.DARK_OAK_LOG, Direction.Axis.X), 0, 3, -3);
    }

    /** A steep roof with its ridge from west to east, one block over the walls, birch in both gables. */
    private static void cellRoof(Map<BlockPos, BlockState> m) {
        for (int i = 0; i < 4; i++) {
            fill(m, -4, 4, 5 + i, 5 + i, -4 + i, -4 + i, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, Half.BOTTOM));
            fill(m, -4, 4, 5 + i, 5 + i, 4 - i, 4 - i, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM));
        }
        fill(m, -4, 4, 9, 9, 0, 0, Blocks.DARK_OAK_SLAB.defaultBlockState());
        for (final int x : new int[]{-3, 3}) {
            for (int y = 6; y <= 8; y++) {
                fill(m, x, x, y, y, y - 8, 8 - y, Blocks.BIRCH_PLANKS.defaultBlockState());
                put(m, Blocks.DARK_OAK_LOG.defaultBlockState(), x, y, 0);
            }
        }
        put(m, Blocks.RED_STAINED_GLASS_PANE.defaultBlockState(), 3, 7, 0);
    }

    /** The porch: two posts with the illagers' banners, a gable of its own and a lantern over the step. */
    private static void cellPorch(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (final int x : new int[]{-1, 1}) {
            fill(m, x, x, 1, 3, -4, -4, Blocks.DARK_OAK_LOG.defaultBlockState());
            illagerBanner(m, bes, new BlockPos(x, 3, -5), Direction.NORTH);
        }
        fill(m, -1, 1, 4, 4, -4, -4, along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        for (int i = 0; i < 2; i++) {
            fill(m, i - 2, i - 2, 4 + i, 4 + i, -5, -4, stair(Blocks.DARK_OAK_STAIRS, Direction.EAST, Half.BOTTOM));
            fill(m, 2 - i, 2 - i, 4 + i, 4 + i, -5, -4, stair(Blocks.DARK_OAK_STAIRS, Direction.WEST, Half.BOTTOM));
        }
        fill(m, 0, 0, 6, 6, -5, -4, Blocks.DARK_OAK_SLAB.defaultBlockState());
        put(m, Blocks.BIRCH_PLANKS.defaultBlockState(), 0, 5, -4);
        put(m, hangingLantern(), 0, 3, -4);
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), 0, 0, -4);
        put(m, Blocks.GRAVEL.defaultBlockState(), 0, 0, -5);
    }

    /** The hearth in the west wall, and its chimney up along the outside. */
    private static void cellHearth(Map<BlockPos, BlockState> m) {
        for (int y = 1; y <= 2; y++) {
            for (int z = -1; z <= 1; z++) {
                put(m, oldCobble(-4, y, z), -4, y, z);
            }
        }
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH, Half.BOTTOM), -4, 3, -1);
        put(m, stair(Blocks.COBBLESTONE_STAIRS, Direction.NORTH, Half.BOTTOM), -4, 3, 1);
        for (int y = 3; y <= 10; y++) {
            put(m, oldCobble(-4, y, 0), -4, y, 0);
        }
        put(m, Blocks.COBBLESTONE_WALL.defaultBlockState(), -4, 11, 0);
        for (final int z : new int[]{-1, 1}) {
            put(m, oldCobble(-3, 2, z), -3, 2, z, -3, 3, z);
        }
        put(m, Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), -3, 1, 0);
        put(m, Blocks.AIR.defaultBlockState(), -3, 2, 0);
        put(m, Blocks.STONE_BRICKS.defaultBlockState(), -3, 3, 0);
    }

    /** One room up to the rafters: a runner to the lectern between the shelves, the chest, and the barred corner. */
    private static void cellStudy(Map<BlockPos, BlockState> m, Map<BlockPos, CompoundTag> bes) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 1; y <= 8; y++) {
                    m.putIfAbsent(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (final int z : new int[]{-1, 1}) { // tie beams
            fill(m, -2, 2, 5, 5, z, z, along(Blocks.DARK_OAK_LOG, Direction.Axis.X));
        }
        put(m, chain(), 0, 8, 0, 0, 7, 0, 0, 6, 0);
        put(m, hangingLantern(), 0, 5, 0);

        put(m, Blocks.RED_CARPET.defaultBlockState(), 0, 1, -2, 0, 1, -1, 0, 1, 1, -1, 1, 1, 1, 1, 1);
        put(m, Blocks.LECTERN.defaultBlockState(), 0, 1, 2);
        for (final int x : new int[]{-2, -1, 1, 2}) {
            fill(m, x, x, 1, 2, 2, 2, Blocks.BOOKSHELF.defaultBlockState());
        }
        put(m, candles(Blocks.RED_CANDLE, 3), -2, 3, 2);
        put(m, candles(Blocks.RED_CANDLE, 2), 2, 3, 2);
        put(m, Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), 2, 1, 1);
        put(m, candles(Blocks.RED_CANDLE, 1), 2, 2, 1);
        m.put(new BlockPos(-2, 1, -2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        bes.put(new BlockPos(-2, 1, -2), StructureParts.lootChest("minecraft:chests/woodland_mansion"));

        // The barred corner, with what is left of its last guest.
        fill(m, 1, 1, 1, 3, -2, -2, Blocks.IRON_BARS.defaultBlockState());
        fill(m, 2, 2, 1, 3, -1, -1, Blocks.IRON_BARS.defaultBlockState());
        put(m, Blocks.DARK_OAK_SLAB.defaultBlockState(), 1, 4, -2, 2, 4, -1, 2, 4, -2);
        put(m, skull(Blocks.SKELETON_SKULL, Direction.WEST), 2, 1, -2);
        put(m, chain(), 2, 3, -2);
    }

    /**
     * The <b>Ruined Chapel</b> (VARIETYSTRUCTUREPLAN Band 3, B25) — a vanilla <em>epic</em> showpiece so a mod-light pack
     * still occasionally gets a "wow" build, and the shared reward-bearing {@code explorable} floor for the thin themes
     * (Lush/Mushroom). A small gothic chapel fallen to ruin, <em>not a box</em>: a tall gabled front with a portal, a round
     * window and a <b>bell</b> in its cote; buttressed side walls with pointed windows; and the pointed arches that carried
     * the roof, one standing free over the open nave and one over the choir, which still has a slope of slates. The middle
     * of the east wall lies in the grass. Inside, a worn carpet runs between what is left of the pews to the reliquary
     * chest and the altar with its candles, under a soul lantern and three lights of stained glass. Two graves lie on the
     * west side. The 2–3 undead of the theme's {@code mobs} pack haunt the nave. Laid out round its anchor at (0, 0), the
     * portal to −Z. All vanilla.
     */
    private static Built ruinedChapel() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        chapelNave(m);
        chapelFront(m);
        chapelChoirWall(m);
        chapelCollapse(m);
        chapelInside(m);
        chapelYard(m);

        // The reliquary chest before the altar: air above it, so it opens ([[skyseed-structure-chest-openable]]).
        m.put(new BlockPos(0, 1, 2), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        bes.put(new BlockPos(0, 1, 2), StructureParts.lootChest("skyseed:chests/ruined_chapel"));
        StructureParts.anchor(m, bes, BlockPos.ZERO, "minecraft:polished_andesite");
        return shifted(new Built(m, bes), 5, 6);
    }

    /** The floor, the side walls with their buttresses and pointed windows, the two arches, and what is left of the slates. */
    private static void chapelNave(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.STONE_BRICK_STAIRS;
        final BlockState[] floor = {Blocks.STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
                Blocks.MOSS_BLOCK.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState()};
        for (int x = -3; x <= 3; x++) {
            for (int z = -4; z <= 4; z++) {
                m.put(new BlockPos(x, 0, z), Math.abs(x) == 3 || Math.abs(z) == 4 ? chapelStone(x, 0, z)
                        : x == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : floor[scatter(x, 0, z, floor.length)]);
            }
        }
        for (final int side : new int[]{-1, 1}) {
            final Direction inward = side > 0 ? Direction.WEST : Direction.EAST;
            for (int z = -3; z <= 3; z++) {
                chapelWall(m, 3 * side, 1, 4, z);
            }
            for (final int z : new int[]{-3, 0}) { // two panes wide under a pointed head
                fill(m, 3 * side, 3 * side, 2, 3, z, z + 1, Blocks.GLASS_PANE.defaultBlockState());
                put(m, stair(stairs, Direction.NORTH, Half.TOP), 3 * side, 4, z);
                put(m, stair(stairs, Direction.SOUTH, Half.TOP), 3 * side, 4, z + 1);
            }
            for (final int z : new int[]{-1, 2}) {
                chapelWall(m, 4 * side, 1, 2, z);
                put(m, stair(stairs, inward, Half.BOTTOM), 4 * side, 3, z);
                for (int i = 0; i < 3; i++) { // the arch leans in from the buttress to its keystone
                    put(m, stair(stairs, inward, Half.BOTTOM), side * (3 - i), 5 + i, z);
                    if (i < 2) {
                        put(m, stair(stairs, inward.getOpposite(), Half.TOP), side * (2 - i), 5 + i, z);
                    }
                }
                put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 0, 7, z);
                put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 0, 8, z);
            }
        }
        final BlockState west = stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.EAST, Half.BOTTOM);
        put(m, west, -4, 4, 3, -3, 5, 3, -2, 6, 3, -1, 7, 3, -4, 4, -3, -3, 5, -3, -2, 6, -3);
        put(m, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.WEST, Half.BOTTOM), 2, 6, 3, 1, 7, 3, 3, 5, -3);
        put(m, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), 0, 8, 3);
    }

    /** The gable with its round window, the bell-cote on top and the portal before it. */
    private static void chapelFront(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.STONE_BRICK_STAIRS;
        final BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
        for (int y = 1; y <= 7; y++) {
            final int half = Math.min(3, 8 - y);
            for (int x = -half; x <= half; x++) {
                chapelWall(m, x, y, y, -4);
            }
            if (y > 5) {
                put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -half - 1, y, -4);
                put(m, stair(stairs, Direction.WEST, Half.BOTTOM), half + 1, y, -4);
            }
        }
        put(m, Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), 0, 4, -4, 0, 6, -4, -1, 5, -4, 1, 5, -4);
        put(m, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), 0, 5, -4);
        for (final int side : new int[]{-1, 1}) {
            final Direction outward = side < 0 ? Direction.WEST : Direction.EAST;
            put(m, stair(stairs, outward, Half.BOTTOM), side, 4, -4);      // the round of the window
            put(m, stair(stairs, outward, Half.TOP), side, 6, -4);
            put(m, brick, side, 8, -4, side, 9, -4);                       // the cote
            put(m, stair(stairs, outward.getOpposite(), Half.BOTTOM), side, 10, -4, side, 3, -5);
            chapelWall(m, side, 1, 2, -5);                                 // the portal
        }
        put(m, brick, 0, 10, -4, 0, 0, -5);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 0, 11, -4);
        put(m, Blocks.BELL.defaultBlockState().setValue(BlockStateProperties.BELL_ATTACHMENT, BellAttachType.CEILING), 0, 9, -4);
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 0, 3, -5);
        clear(m, 0, 1, -4, 0, 2, -4);
    }

    /** The wall behind the altar: three lights of stained glass under one arch, its east shoulder gone. */
    private static void chapelChoirWall(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.STONE_BRICK_STAIRS;
        for (int y = 1; y <= 6; y++) {
            final int half = Math.min(3, 7 - y);
            for (int x = -half; x <= half; x++) {
                chapelWall(m, x, y, y, 4);
            }
        }
        chapelWall(m, 0, 7, 7, 4);
        put(m, stair(stairs, Direction.EAST, Half.BOTTOM), -3, 5, 4, -2, 6, 4, -1, 7, 4);
        put(m, stair(stairs, Direction.WEST, Half.TOP), -1, 5, 4);
        put(m, stair(stairs, Direction.EAST, Half.TOP), 1, 5, 4);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), 2, 5, 4);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), 1, 6, 4);
        put(m, Blocks.PURPLE_STAINED_GLASS.defaultBlockState(), -1, 2, 4, -1, 3, 4, -1, 4, 4);
        put(m, Blocks.RED_STAINED_GLASS.defaultBlockState(), 0, 4, 4, 0, 5, 4);
        put(m, Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), 0, 3, 4);
        put(m, Blocks.ORANGE_STAINED_GLASS.defaultBlockState(), 0, 2, 4, 1, 2, 4, 1, 3, 4);
        clear(m, 1, 4, 4, 3, 4, 4);
    }

    /** The middle of the east wall, fallen outward with a few slates. */
    private static void chapelCollapse(Map<BlockPos, BlockState> m) {
        final Block stairs = Blocks.STONE_BRICK_STAIRS;
        final BlockState slab = Blocks.STONE_BRICK_SLAB.defaultBlockState();
        clear(m, 3, 2, 0, 3, 3, 0, 3, 4, 0, 3, 1, 1, 3, 2, 1, 3, 3, 1, 3, 4, 1, 4, 3, 2);
        chapelWall(m, 3, 4, 4, -3);
        put(m, stair(stairs, Direction.NORTH, Half.BOTTOM), 3, 2, 0);
        put(m, stair(stairs, Direction.WEST, Half.BOTTOM), 4, 2, 2, 4, 1, 1);
        put(m, stair(Blocks.MOSSY_STONE_BRICK_STAIRS, Direction.NORTH, Half.BOTTOM), 5, 1, 2);
        put(m, slab, 3, 1, 1, 4, 1, -2, 2, 2, 1);
        put(m, Blocks.COBBLESTONE.defaultBlockState(), 4, 1, 0);
        put(m, Blocks.COBBLESTONE_SLAB.defaultBlockState(), 5, 1, 0);
        put(m, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 5, 1, 1);
        put(m, Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), 2, 1, 1);
        put(m, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), 2, 1, 0);
        put(m, stair(Blocks.DEEPSLATE_TILE_STAIRS, Direction.EAST, Half.BOTTOM), 2, 1, -1);
    }

    /** The carpet and the pews, the step up to the altar with its candles, the soul lantern in the arch, and webs. */
    private static void chapelInside(Map<BlockPos, BlockState> m) {
        final BlockState candle = Blocks.CANDLE.defaultBlockState();
        put(m, Blocks.RED_CARPET.defaultBlockState(), 0, 1, -3, 0, 1, -2, 0, 1, -1, 0, 1, 1);
        put(m, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, Half.BOTTOM), -2, 1, -2, -1, 1, -2, -2, 1, 0, 2, 1, -2);
        put(m, Blocks.STONE_BRICK_SLAB.defaultBlockState(), -2, 1, 2, -1, 1, 2, 1, 1, 2, 2, 1, 2);
        chapelWall(m, -2, 1, 1, 3);
        chapelWall(m, 2, 1, 1, 3);
        put(m, Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 0, 1, 3);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, Half.TOP), -1, 1, 3);
        put(m, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, Half.TOP), 1, 1, 3);
        put(m, candle, 0, 2, 3);
        put(m, candle.setValue(BlockStateProperties.CANDLES, 2), 1, 2, 3);
        put(m, candle.setValue(BlockStateProperties.CANDLES, 3), -1, 2, 3);
        put(m, chain(), 0, 6, 2, 0, 5, 2);
        put(m, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true), 0, 4, 2);
        put(m, Blocks.POTTED_DEAD_BUSH.defaultBlockState(), -2, 2, 3);
        put(m, Blocks.COBWEB.defaultBlockState(), 2, 2, 3, -2, 4, -3, 1, 5, 2);
    }

    /** What grows on the walls, the shrubs, and a corner of the churchyard with two graves. */
    private static void chapelYard(Map<BlockPos, BlockState> m) {
        put(m, vine(Direction.EAST), -4, 1, 3, -4, 2, 3, -4, 3, 3, -4, 4, 3, -4, 4, 2, -4, 4, -1);
        put(m, vine(Direction.SOUTH), 2, 3, -5, 2, 4, -5);
        put(m, Blocks.MOSS_CARPET.defaultBlockState(), -3, 5, 0, -3, 5, 1, 3, 5, -2);
        put(m, Blocks.AZALEA.defaultBlockState(), 4, 1, 3, -2, 1, -5);
        put(m, Blocks.FERN.defaultBlockState(), 2, 1, -5);
        put(m, Blocks.GRAVEL.defaultBlockState(), 0, 0, -6);
        put(m, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(), -5, 1, 2);
        put(m, Blocks.STONE_BRICK_WALL.defaultBlockState(), -5, 1, -1);
        put(m, Blocks.COARSE_DIRT.defaultBlockState(), -5, 0, 1, -5, 0, -2);
        put(m, Blocks.POPPY.defaultBlockState(), -5, 1, 1);
    }

    /** A column of weathered chapel stone from {@code y0} up to {@code y1}. */
    private static void chapelWall(Map<BlockPos, BlockState> m, int x, int y0, int y1, int z) {
        for (int y = y0; y <= y1; y++) {
            m.put(new BlockPos(x, y, z), chapelStone(x, y, z));
        }
    }

    /** A weathered chapel stone: mostly stone brick, here and there cracked or mossy; the same cell always gets the same one. */
    private static BlockState chapelStone(int x, int y, int z) {
        return switch (scatter(x, y, z, 6)) {
            case 2 -> Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
            case 4 -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            default -> Blocks.STONE_BRICKS.defaultBlockState();
        };
    }

    /** Squared integer distance helper for the igloo dome. */
    private static int sq(int n) {
        return n * n;
    }

    /**
     * The <b>Vault Cell</b> — a small tuff/copper room buried (theme {@code sink}) in an Ancient island: two
     * {@code trial_spawner}s and a {@code vault}. Dig in, clear the spawners for <b>Trial Keys</b>, open the
     * vault for the reward — a self-contained mini trial-chamber and the reliable key source. The trial mechanics
     * are native 1.21 block-entity behaviour; the default vault already requires a trial key. See plan.
     */
    private static Built vaultCell() {
        final Map<BlockPos, BlockState> m = new HashMap<>();
        final Map<BlockPos, CompoundTag> bes = new HashMap<>();
        final BlockState air = Blocks.AIR.defaultBlockState();
        final int max = 6, mid = 3; // 7×7, 5×5×3 interior — carved out of solid fill when buried

        for (int x = 0; x <= max; x++) {
            for (int z = 0; z <= max; z++) {
                m.put(new BlockPos(x, 0, z), tuffMix(x, z));   // floor
                m.put(new BlockPos(x, 4, z), tuffMix(x, z));   // ceiling
                final boolean perim = x == 0 || x == max || z == 0 || z == max;
                for (int h = 1; h <= 3; h++) {
                    m.put(new BlockPos(x, h, z), perim ? tuffMix(x, h + z) : air); // walls / hollow interior
                }
            }
        }
        // Two trial spawners (a zombie wave and a skeleton wave) and a vault. Completing a spawner yields a
        // Trial Key (native); the default vault consumes a key and ejects the trial-chamber reward.
        m.put(new BlockPos(2, 1, 2), Blocks.TRIAL_SPAWNER.defaultBlockState());
        bes.put(new BlockPos(2, 1, 2), trialSpawner("minecraft:zombie"));
        m.put(new BlockPos(4, 1, 4), Blocks.TRIAL_SPAWNER.defaultBlockState());
        bes.put(new BlockPos(4, 1, 4), trialSpawner("minecraft:skeleton"));
        m.put(new BlockPos(1, 1, 3), Blocks.VAULT.defaultBlockState());

        StructureParts.anchor(m, bes, new BlockPos(mid, 0, mid), "minecraft:tuff_bricks");
        return new Built(m, bes);
    }

    /** A trial-spawner block entity configured to spawn waves of {@code mobId} (schema verified in-game). */
    private static CompoundTag trialSpawner(String mobId) {
        final CompoundTag entity = new CompoundTag();
        entity.putString("id", mobId);
        final CompoundTag spawnData = new CompoundTag();
        spawnData.put("entity", entity.copy());
        final CompoundTag potData = new CompoundTag();
        potData.put("entity", entity.copy());
        final CompoundTag potential = new CompoundTag();
        potential.put("data", potData);
        potential.putInt("weight", 1);
        final ListTag potentials = new ListTag();
        potentials.add(potential);
        final CompoundTag normal = new CompoundTag();
        normal.put("spawn_potentials", potentials);
        normal.putFloat("total_mobs", 4.0f);
        normal.putFloat("simultaneous_mobs", 2.0f);
        final CompoundTag be = new CompoundTag();
        be.putString("id", "minecraft:trial_spawner");
        be.put("spawn_data", spawnData);
        be.put("normal_config", normal);
        return be;
    }

    /** A deterministic tuff/copper mix for the trial-cell masonry (mostly tuff bricks). */
    private static BlockState tuffMix(int a, int b) {
        return switch (Math.floorMod(a * 7 + b * 5, 6)) {
            case 0 -> Blocks.CUT_COPPER.defaultBlockState();
            case 1 -> Blocks.CHISELED_TUFF.defaultBlockState();
            default -> Blocks.TUFF_BRICKS.defaultBlockState();
        };
    }

    /** A deterministic weathered stone-brick mix (plain / mossy / cracked) for a ruined, varied look. */
    private static BlockState weathered(int a, int b) {
        final int h = Math.floorMod(a * 7 + b * 13, 5);
        if (h == 0) {
            return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        }
        if (h == 1) {
            return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        }
        return Blocks.STONE_BRICKS.defaultBlockState();
    }
}
