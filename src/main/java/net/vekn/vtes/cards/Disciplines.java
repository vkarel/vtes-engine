package net.vekn.vtes.cards;

import java.util.Set;

public interface Disciplines {
    // Standard Disciplines
    String ANIMALISM = "Animalism";
    String AUSPEX = "Auspex";
    String CELERITY = "Celerity";
    String DOMINATE = "Dominate";
    String FORTITUDE = "Fortitude";
    String OBFUSCATE = "Obfuscate";
    String POTENCE = "Potence";
    String PRESENCE = "Presence";
    String PROTEAN = "Protean";

    // Blood Sorcery & Modern V5
    String BLOOD_SORCERY = "Blood Sorcery";
    String THAUMATURGY = "Thaumaturgy";
    String OBLIVION = "Oblivion";

    // Clan-Specific & Bloodline Disciplines
    String ABOMBWE = "Abombwe";
    String CHIMERSTRY = "Chimerstry";
    String DAIMOINON = "Daimoinon";
    String DEMENTATION = "Dementation";
    String MELPOMINEE = "Melpominee";
    String MYTHERCERIA = "Mytherceria";
    String NECROMANCY = "Necromancy";
    String OBEAH = "Obeah";
    String OBTENEBRATION = "Obtenebration";
    String QUIETUS = "Quietus";
    String SANGUINUS = "Sanguinus";
    String SERPENTIS = "Serpentis";
    String SPIRITUS = "Spiritus";
    String TEMPORIS = "Temporis";
    String THANATOSIS = "Thanatosis";
    String VALEREN = "Valeren";
    String VICISSITUDE = "Vicissitude";
    String VISCERATIKA = "Visceratika";

    // Special Powers & Traits (card requirements)
    String FLIGHT = "Flight";
    String MALEFICIA = "Maleficia";
    String STRIGA = "Striga";

    // Imbued Virtues (single-level powers functioning as Disciplines)
    String DEFENSE = "Defense";
    String INNOCENCE = "Innocence";
    String JUDGMENT = "Judgment";
    String MARTYRDOM = "Martyrdom";
    String REDEMPTION = "Redemption";
    String VENGEANCE = "Vengeance";
    String VISION = "Vision";

    Set<String> ALL = Set.of(
            ANIMALISM, AUSPEX, CELERITY, DOMINATE, FORTITUDE, OBFUSCATE, POTENCE, PRESENCE, PROTEAN,
            BLOOD_SORCERY, THAUMATURGY, OBLIVION,
            ABOMBWE, CHIMERSTRY, DAIMOINON, DEMENTATION, MELPOMINEE, MYTHERCERIA, NECROMANCY,
            OBEAH, OBTENEBRATION, QUIETUS, SANGUINUS, SERPENTIS, SPIRITUS, TEMPORIS,
            THANATOSIS, VALEREN, VICISSITUDE, VISCERATIKA,
            FLIGHT, MALEFICIA, STRIGA,
            DEFENSE, INNOCENCE, JUDGMENT, MARTYRDOM, REDEMPTION, VENGEANCE, VISION
    );
}
