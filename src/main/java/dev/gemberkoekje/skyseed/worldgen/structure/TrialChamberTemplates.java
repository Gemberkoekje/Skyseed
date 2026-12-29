package dev.gemberkoekje.skyseed.worldgen.structure;

import static dev.gemberkoekje.skyseed.worldgen.structure.StructureParts.writeIfAbsent;

import java.io.IOException;
import java.nio.file.Path;

/**
 * The <b>Trial Chamber</b>: a buried complex of tuff and copper, always laid out three by three. In the middle is a great
 * hall ({@link TrialChamberHalls}) with a gallery halfway up and the breeze on its floor. Three rooms and the way in stand
 * round it, and corners link those, so you can walk all the way round ({@link TrialChamberRooms}). A chamber on its own
 * island also has a small room at the floor of the hall.
 *
 * <p>Clear the trial spawners for trial keys and open the vaults with them. With Bad Omen the spawners turn ominous and give
 * the key to the ominous vault, which can hold a heavy core.
 *
 * <p>The {@code _small} halls are for the Huge Badlands: one of their three rooms is always the fallen one, and there is no
 * room at the floor. The theme's {@code sink} puts the roof of the hall under the ground, and its {@code encase} makes sure
 * there is rock round every piece.
 */
public final class TrialChamberTemplates {
    private TrialChamberTemplates() {}

    public static void generateInto(Path dir) throws IOException {
        for (final boolean small : new boolean[]{false, true}) {
            final String end = small ? "_small.nbt" : ".nbt";
            writeIfAbsent(dir.resolve("hall_bridge" + end), TrialChamberHalls.bridgeHall(small));
            writeIfAbsent(dir.resolve("hall_nave" + end), TrialChamberHalls.nave(small));
            writeIfAbsent(dir.resolve("hall_rotunda" + end), TrialChamberHalls.rotunda(small));
        }
        writeIfAbsent(dir.resolve("room_crypt.nbt"), TrialChamberRooms.crypt());
        writeIfAbsent(dir.resolve("room_range.nbt"), TrialChamberRooms.range());
        writeIfAbsent(dir.resolve("room_nest.nbt"), TrialChamberRooms.nest());
        writeIfAbsent(dir.resolve("room_wind.nbt"), TrialChamberRooms.windRoom());
        writeIfAbsent(dir.resolve("room_twins.nbt"), TrialChamberRooms.twinHall());
        writeIfAbsent(dir.resolve("room_altar.nbt"), TrialChamberRooms.altar());
        writeIfAbsent(dir.resolve("room_treasury.nbt"), TrialChamberRooms.treasury());
        writeIfAbsent(dir.resolve("room_ruined.nbt"), TrialChamberRooms.ruinedRoom());
        writeIfAbsent(dir.resolve("cellar_jail.nbt"), TrialChamberRooms.jail());
        writeIfAbsent(dir.resolve("cellar_cistern.nbt"), TrialChamberRooms.cistern());
        writeIfAbsent(dir.resolve("cellar_guardroom.nbt"), TrialChamberRooms.guardroom());
        writeIfAbsent(dir.resolve("corner_lamp.nbt"), TrialChamberRooms.lampCorner());
        writeIfAbsent(dir.resolve("corner_rubble.nbt"), TrialChamberRooms.rubbleCorner());
        writeIfAbsent(dir.resolve("corner_cell.nbt"), TrialChamberRooms.cellCorner());
        writeIfAbsent(dir.resolve("entrance_stairs.nbt"), TrialChamberRooms.stairHouse());
        writeIfAbsent(dir.resolve("entrance_cave_in.nbt"), TrialChamberRooms.caveIn());
    }
}
