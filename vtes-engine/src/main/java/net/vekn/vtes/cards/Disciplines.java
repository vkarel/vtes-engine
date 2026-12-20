package net.vekn.vtes.cards;

import java.util.Set;

/**
 * Constants and collections defining all standard disciplines, bloodline disciplines,
 * and Imbued virtues in Vampire: The Eternal Struggle.
 */
public interface Disciplines {
    // Standard Disciplines
    /**
     * Animalism discipline.
     */
    String ANIMALISM = "Animalism";
    /**
     * Auspex discipline.
     */
    String AUSPEX = "Auspex";
    /**
     * Celerity discipline.
     */
    String CELERITY = "Celerity";
    /**
     * Dominate discipline.
     */
    String DOMINATE = "Dominate";
    /**
     * Fortitude discipline.
     */
    String FORTITUDE = "Fortitude";
    /**
     * Obfuscate discipline.
     */
    String OBFUSCATE = "Obfuscate";
    /**
     * Potence discipline.
     */
    String POTENCE = "Potence";
    /**
     * Presence discipline.
     */
    String PRESENCE = "Presence";
    /**
     * Protean discipline.
     */
    String PROTEAN = "Protean";

    // Blood Sorcery & Modern V5
    /**
     * Blood Sorcery discipline (replaces Thaumaturgy in modern V5 rules).
     */
    String BLOOD_SORCERY = "Blood Sorcery";
    /**
     * Thaumaturgy discipline (alias for Blood Sorcery).
     */
    String THAUMATURGY = BLOOD_SORCERY;
    /**
     * Oblivion discipline.
     */
    String OBLIVION = "Oblivion";

    // Clan-Specific & Bloodline Disciplines
    /**
     * Abombwe bloodline discipline.
     */
    String ABOMBWE = "Abombwe";
    /**
     * Chimerstry Ravnos clan discipline.
     */
    String CHIMERSTRY = "Chimerstry";
    /**
     * Daimoinon Baali bloodline discipline.
     */
    String DAIMOINON = "Daimoinon";
    /**
     * Dementation Malkavian clan discipline.
     */
    String DEMENTATION = "Dementation";
    /**
     * Melpominee Daughters of Cacophony discipline.
     */
    String MELPOMINEE = "Melpominee";
    /**
     * Mytherceria Kiasyd bloodline discipline.
     */
    String MYTHERCERIA = "Mytherceria";
    /**
     * Necromancy Giovanni clan discipline.
     */
    String NECROMANCY = "Necromancy";
    /**
     * Obeah Salubri bloodline discipline.
     */
    String OBEAH = "Obeah";
    /**
     * Obtenebration Lasombra clan discipline.
     */
    String OBTENEBRATION = "Obtenebration";
    /**
     * Quietus Assamite clan discipline.
     */
    String QUIETUS = "Quietus";
    /**
     * Sanguinus Blood Brothers discipline.
     */
    String SANGUINUS = "Sanguinus";
    /**
     * Serpentis Followers of Set clan discipline.
     */
    String SERPENTIS = "Serpentis";
    /**
     * Spiritus Ahrimanes bloodline discipline.
     */
    String SPIRITUS = "Spiritus";
    /**
     * Temporis True Brujah discipline.
     */
    String TEMPORIS = "Temporis";
    /**
     * Thanatosis Samedi bloodline discipline.
     */
    String THANATOSIS = "Thanatosis";
    /**
     * Valeren Salubri antitribu discipline.
     */
    String VALEREN = "Valeren";
    /**
     * Vicissitude Tzimisce clan discipline.
     */
    String VICISSITUDE = "Vicissitude";
    /**
     * Visceratika Gargoyle bloodline discipline.
     */
    String VISCERATIKA = "Visceratika";

    // Special Powers & Traits (card requirements)
    /**
     * Flight special ability.
     */
    String FLIGHT = "Flight";
    /**
     * Maleficia special power.
     */
    String MALEFICIA = "Maleficia";
    /**
     * Striga special power.
     */
    String STRIGA = "Striga";

    // Imbued Virtues (single-level powers functioning as Disciplines)
    /**
     * Defense Imbued virtue.
     */
    String DEFENSE = "Defense";
    /**
     * Innocence Imbued virtue.
     */
    String INNOCENCE = "Innocence";
    /**
     * Judgment Imbued virtue.
     */
    String JUDGMENT = "Judgment";
    /**
     * Martyrdom Imbued virtue.
     */
    String MARTYRDOM = "Martyrdom";
    /**
     * Redemption Imbued virtue.
     */
    String REDEMPTION = "Redemption";
    /**
     * Vengeance Imbued virtue.
     */
    String VENGEANCE = "Vengeance";
    /**
     * Vision Imbued virtue.
     */
    String VISION = "Vision";

    /**
     * Unmodifiable set containing true vampire Disciplines (excluding Flight, Maleficia, Striga,
     * and Imbued Virtues, which are not Disciplines per VTES rules).
     */
    Set<String> VAMPIRE_DISCIPLINES = Set.of(
            ANIMALISM, AUSPEX, CELERITY, DOMINATE, FORTITUDE, OBFUSCATE, POTENCE, PRESENCE, PROTEAN,
            BLOOD_SORCERY, OBLIVION,
            ABOMBWE, CHIMERSTRY, DAIMOINON, DEMENTATION, MELPOMINEE, MYTHERCERIA, NECROMANCY,
            OBEAH, OBTENEBRATION, QUIETUS, SANGUINUS, SERPENTIS, SPIRITUS, TEMPORIS,
            THANATOSIS, VALEREN, VICISSITUDE, VISCERATIKA
    );

    /**
     * Unmodifiable set containing all discipline and virtue names.
     */
    Set<String> ALL = Set.of(
            ANIMALISM, AUSPEX, CELERITY, DOMINATE, FORTITUDE, OBFUSCATE, POTENCE, PRESENCE, PROTEAN,
            BLOOD_SORCERY, OBLIVION,
            ABOMBWE, CHIMERSTRY, DAIMOINON, DEMENTATION, MELPOMINEE, MYTHERCERIA, NECROMANCY,
            OBEAH, OBTENEBRATION, QUIETUS, SANGUINUS, SERPENTIS, SPIRITUS, TEMPORIS,
            THANATOSIS, VALEREN, VICISSITUDE, VISCERATIKA,
            FLIGHT, MALEFICIA, STRIGA,
            DEFENSE, INNOCENCE, JUDGMENT, MARTYRDOM, REDEMPTION, VENGEANCE, VISION
    );
}
