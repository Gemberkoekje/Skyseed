package dev.gemberkoekje.skyseed.worldgen.structure;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The bastion, put together from pieces. On the island stands a <em>core</em>: one of four large main buildings
 * ({@link BastionCores}, {@link BastionTerraces}) or one of three small ruins ({@link BastionRuins}). The rest hangs off it over
 * the void on footings that get smaller further down:
 *
 * <ul>
 * <li>at the gates on the ground a <em>yard</em> ({@link BastionYards}), which leads on to the next piece</li>
 * <li>at a door on an upper floor a <em>walk</em> along a wall top ({@link BastionWalks}), which leads on too</li>
 * <li>at the end of those a <em>wing</em>, a closed hall ({@link BastionWings}), or a <em>tower</em> ({@link BastionTowers})</li>
 * <li>where nothing of that fits, a ledge with a low wall, so no door leads into nothing.</li>
 * </ul>
 *
 * <p>The theme's {@code layout} takes care of the rest: every connector has its piece, no piece is there twice, and it all stays
 * near the island. The {@code remnant_} pieces ({@link BastionRemnants}) are not part of it: one of them stands now and then on
 * a Large Nether island. See JIGSAWVARIETYPLAN.md.
 */
public final class BastionTemplates {
    private BastionTemplates() {}

    private static final Map<String, Supplier<Built>> PIECES = new LinkedHashMap<>();
    static {
        PIECES.put("core_treasury", BastionCores::treasury);
        PIECES.put("core_foundry", BastionCores::foundry);
        PIECES.put("core_gatehouse", BastionCores::gatehouse);
        PIECES.put("core_terraces", BastionTerraces::terraces);
        PIECES.put("core_vault", BastionRuins::vault);
        PIECES.put("core_house", BastionRuins::house);
        PIECES.put("core_arch", BastionRuins::arch);

        PIECES.put("yard_stable", BastionYards::stable);
        PIECES.put("yard_garden", BastionYards::garden);
        PIECES.put("yard_drill", BastionYards::drill);
        PIECES.put("yard_well", BastionYards::well);
        PIECES.put("yard_fallen", BastionYards::fallen);
        PIECES.put("yard_court", () -> BastionRuins.courtyard(BastionStyle.NEXT));

        PIECES.put("wing_barracks", BastionWings::barracks);
        PIECES.put("wing_armoury", BastionWings::armoury);
        PIECES.put("wing_shrine", BastionWings::shrine);
        PIECES.put("wing_stores", BastionWings::stores);

        PIECES.put("tower_watch", BastionTowers::watch);
        PIECES.put("tower_cage", BastionTowers::cage);
        PIECES.put("tower_round", BastionTowers::round);
        PIECES.put("tower_broken", BastionTowers::broken);

        PIECES.put("walk_plain", BastionWalks::plain);
        PIECES.put("walk_broken", BastionWalks::broken);
        PIECES.put("walk_covered", BastionWalks::covered);
        PIECES.put("walk_gate", BastionWalks::gate);
        PIECES.put("walk_corner", BastionWalks::corner);
        PIECES.put("ledge", BastionWalks::ledge);

        PIECES.put("remnant_rampart", BastionRuins::rampart);
        PIECES.put("remnant_head", BastionRemnants::head);
        PIECES.put("remnant_stub", BastionRemnants::stub);
        PIECES.put("remnant_smithy", BastionRemnants::smithy);
        PIECES.put("remnant_yard", () -> BastionRuins.courtyard(BastionStyle.REMNANT_YARDS));
    }

    /**
     * Writes every piece that isn't in {@code dir} yet.
     *
     * @param dir the folder {@code structure/bastion}
     * @throws IOException if a piece can't be written
     */
    public static void generateInto(Path dir) throws IOException {
        for (final Map.Entry<String, Supplier<Built>> piece : PIECES.entrySet()) {
            StructureParts.writeIfAbsent(dir.resolve(piece.getKey() + ".nbt"), piece.getValue().get());
        }
    }
}
