package dev.gemberkoekje.skyseed.worldgen.structure;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The End City, put together from pieces. In the middle of the island stands a <em>heart</em> ({@link EndCityHearts}), and
 * from there it grows two ways:
 *
 * <ul>
 * <li>up: one to three storeys ({@link EndCityTiers}) on top of each other and then a roof ({@link EndCityCrowns}). The stair
 * goes on through all of them, see {@link EndCityStyle}. The first storey comes from a pool without roofs, so there always is
 * one.</li>
 * <li>out: a jetty to a harbour ({@link EndCityHarbours}) and the ship with the elytra ({@link EndCityShips}). These two are put
 * down before anything else, so every city has them. From a storey a bridge or a balcony ({@link EndCityBridges}) leaves on
 * every side with a door, and a bridge leads to one of the {@link EndCityEnds ends}.</li>
 * </ul>
 *
 * <p>A balcony is also what comes where a bridge doesn't fit, so no door leads into nothing. The theme's {@code layout} takes
 * care of the rest: every connector has its piece, no storey and no end is there twice, and it all stays near the island. See
 * JIGSAWVARIETYPLAN.md.
 */
public final class EndCityTemplates {
    private EndCityTemplates() {}

    private static final Map<String, Supplier<Built>> PIECES = new LinkedHashMap<>();
    static {
        PIECES.put("heart_keep", EndCityHearts::keep);
        PIECES.put("heart_hall", EndCityHearts::hall);
        PIECES.put("heart_gate", EndCityHearts::gate);
        PIECES.put("heart_drum", EndCityHearts::drum);

        PIECES.put("tier_library", EndCityTiers::library);
        PIECES.put("tier_hothouse", EndCityTiers::hothouse);
        PIECES.put("tier_loggia", EndCityTiers::loggia);
        PIECES.put("tier_sail_loft", EndCityTiers::sailLoft);
        PIECES.put("tier_kitchen", EndCityTiers::kitchen);

        PIECES.put("crown_ziggurat", EndCityCrowns::ziggurat);
        PIECES.put("crown_observatory", EndCityCrowns::observatory);
        PIECES.put("crown_garden", EndCityCrowns::garden);
        PIECES.put("crown_claws", EndCityCrowns::claws);
        PIECES.put("crown_needle", EndCityCrowns::needle);

        PIECES.put("bridge_plain", EndCityBridges::plain);
        PIECES.put("bridge_steps", EndCityBridges::steps);
        PIECES.put("bridge_arcade", EndCityBridges::arcade);
        PIECES.put("bridge_broken", EndCityBridges::broken);
        PIECES.put("bridge_hanging", EndCityBridges::hanging);
        PIECES.put("bridge_plaza", EndCityBridges::plaza);
        PIECES.put("balcony", EndCityBridges::balcony);
        PIECES.put("balcony_oriel", EndCityBridges::oriel);
        PIECES.put("balcony_ledge", EndCityBridges::ledge);

        PIECES.put("end_house", EndCityEnds::house);
        PIECES.put("end_lighthouse", EndCityEnds::lighthouse);
        PIECES.put("end_bowl", EndCityEnds::bowl);
        PIECES.put("end_balloon", EndCityEnds::balloon);
        PIECES.put("end_globe", EndCityEnds::globe);

        PIECES.put("harbour_tower", EndCityHarbours::tower);
        PIECES.put("harbour_quay", EndCityHarbours::quay);
        PIECES.put("harbour_stair", EndCityHarbours::stair);

        PIECES.put("ship_sloop", EndCityShips::sloop);
        PIECES.put("ship_galleon", EndCityShips::galleon);
        PIECES.put("ship_wings", EndCityShips::wings);
        PIECES.put("ship_yard", EndCityShips::yard);
    }

    /**
     * Writes every piece that isn't in {@code dir} yet.
     *
     * @param dir the folder {@code structure/end_city}
     * @throws IOException if a piece can't be written
     */
    public static void generateInto(Path dir) throws IOException {
        for (final Map.Entry<String, Supplier<Built>> piece : PIECES.entrySet()) {
            StructureParts.writeIfAbsent(dir.resolve(piece.getKey() + ".nbt"), piece.getValue().get());
        }
    }
}
