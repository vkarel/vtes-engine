package net.vekn.vtes.enums;

import java.util.*;

/**
 * Vampire clans, bloodlines, and Imbued creeds recognized in Vampire: The Eternal Struggle
 * (canonical V5 / KRCG names with legacy alias resolution via {@link #fromName(String)}).
 */
public enum Clan {
    /**
     * Abomination bloodline.
     */
    ABOMINATION("Abomination"),
    /**
     * Ahrimane bloodline (legacy plural: Ahrimanes).
     */
    AHRIMANE("Ahrimane", false, "Ahrimanes"),
    /**
     * Akunanse legacy.
     */
    AKUNANSE("Akunanse"),
    /**
     * Baali bloodline.
     */
    BAALI("Baali"),
    /**
     * Banu Haqim clan (legacy name: Assamite).
     */
    BANU_HAQIM("Banu Haqim", false, "Assamite"),
    /**
     * Blood Brother bloodline (legacy plural: Blood Brothers).
     */
    BLOOD_BROTHER("Blood Brother", false, "Blood Brothers", "BLOOD_BROTHERS"),
    /**
     * Brujah clan.
     */
    BRUJAH("Brujah"),
    /**
     * Brujah antitribu clan.
     */
    BRUJAH_ANTITRIBU("Brujah antitribu"),
    /**
     * Caitiff clanless vampires.
     */
    CAITIFF("Caitiff"),
    /**
     * Daughter of Cacophony bloodline (legacy plural: Daughters of Cacophony).
     */
    DAUGHTER_OF_CACOPHONY("Daughter of Cacophony", false, "Daughters of Cacophony", "DAUGHTERS_OF_CACOPHONY"),
    /**
     * Gangrel clan.
     */
    GANGREL("Gangrel"),
    /**
     * Gangrel antitribu clan.
     */
    GANGREL_ANTITRIBU("Gangrel antitribu"),
    /**
     * Gargoyle bloodline.
     */
    GARGOYLE("Gargoyle"),
    /**
     * Giovanni clan.
     */
    GIOVANNI("Giovanni"),
    /**
     * Guruhi legacy.
     */
    GURUHI("Guruhi"),
    /**
     * Harbinger of Skulls bloodline (legacy plural: Harbingers of Skulls).
     */
    HARBINGER_OF_SKULLS("Harbinger of Skulls", false, "Harbingers of Skulls", "HARBINGERS_OF_SKULLS"),
    /**
     * Hecata clan.
     */
    HECATA("Hecata"),
    /**
     * Ishtarri legacy.
     */
    ISHTARRI("Ishtarri"),
    /**
     * Kiasyd bloodline.
     */
    KIASYD("Kiasyd"),
    /**
     * Lasombra clan.
     */
    LASOMBRA("Lasombra"),
    /**
     * Malkavian clan.
     */
    MALKAVIAN("Malkavian"),
    /**
     * Malkavian antitribu clan.
     */
    MALKAVIAN_ANTITRIBU("Malkavian antitribu"),
    /**
     * Ministry clan (legacy name: Followers of Set).
     */
    MINISTRY("Ministry", false, "Followers of Set", "Follower of Set", "FOLLOWERS_OF_SET"),
    /**
     * Nagaraja bloodline.
     */
    NAGARAJA("Nagaraja"),
    /**
     * Nosferatu clan.
     */
    NOSFERATU("Nosferatu"),
    /**
     * Nosferatu antitribu clan.
     */
    NOSFERATU_ANTITRIBU("Nosferatu antitribu"),
    /**
     * Osebo legacy.
     */
    OSEBO("Osebo"),
    /**
     * Pander clanless antitribu.
     */
    PANDER("Pander"),
    /**
     * Ravnos clan.
     */
    RAVNOS("Ravnos"),
    /**
     * Salubri bloodline.
     */
    SALUBRI("Salubri"),
    /**
     * Salubri antitribu bloodline.
     */
    SALUBRI_ANTITRIBU("Salubri antitribu"),
    /**
     * Samedi bloodline.
     */
    SAMEDI("Samedi"),
    /**
     * Toreador clan.
     */
    TOREADOR("Toreador"),
    /**
     * Toreador antitribu clan.
     */
    TOREADOR_ANTITRIBU("Toreador antitribu"),
    /**
     * Tremere clan.
     */
    TREMERE("Tremere"),
    /**
     * Tremere antitribu clan.
     */
    TREMERE_ANTITRIBU("Tremere antitribu"),
    /**
     * True Brujah bloodline.
     */
    TRUE_BRUJAH("True Brujah"),
    /**
     * Tzimisce clan.
     */
    TZIMISCE("Tzimisce"),
    /**
     * Ventrue clan.
     */
    VENTRUE("Ventrue"),
    /**
     * Ventrue antitribu clan.
     */
    VENTRUE_ANTITRIBU("Ventrue antitribu"),
    /**
     * Avenger Imbued creed.
     */
    AVENGER("Avenger", true),
    /**
     * Defender Imbued creed.
     */
    DEFENDER("Defender", true),
    /**
     * Innocent Imbued creed.
     */
    INNOCENT("Innocent", true),
    /**
     * Judge Imbued creed.
     */
    JUDGE("Judge", true),
    /**
     * Martyr Imbued creed.
     */
    MARTYR("Martyr", true),
    /**
     * Redeemer Imbued creed.
     */
    REDEEMER("Redeemer", true),
    /**
     * Visionary Imbued creed.
     */
    VISIONARY("Visionary", true);

    private static final Map<String, Clan> BY_NAME;
    private static final List<Clan> VAMPIRE_CLANS;
    private static final List<Clan> IMBUED_CREEDS;

    static {
        Map<String, Clan> map = new HashMap<>();
        List<Clan> vampires = new ArrayList<>();
        List<Clan> imbued = new ArrayList<>();
        for (Clan clan : values()) {
            map.put(clan.name().toLowerCase(Locale.ROOT), clan);
            map.put(clan.displayName.toLowerCase(Locale.ROOT), clan);
            for (String alias : clan.aliases) {
                map.put(alias.toLowerCase(Locale.ROOT), clan);
            }
            if (clan.imbuedCreed) {
                imbued.add(clan);
            } else {
                vampires.add(clan);
            }
        }
        BY_NAME = Map.copyOf(map);
        VAMPIRE_CLANS = List.copyOf(vampires);
        IMBUED_CREEDS = List.copyOf(imbued);
    }

    private final String displayName;
    private final boolean imbuedCreed;
    private final String[] aliases;

    Clan(String displayName) {
        this(displayName, false);
    }

    Clan(String displayName, boolean imbuedCreed, String... aliases) {
        this.displayName = displayName;
        this.imbuedCreed = imbuedCreed;
        this.aliases = aliases;
    }

    /**
     * The canonical human-readable display name of the clan or creed.
     *
     * @return canonical display name
     */
    public String displayName() {
        return displayName;
    }

    /**
     * Returns {@code true} if this constant represents an Imbued creed rather than a vampire clan.
     *
     * @return {@code true} for Imbued creeds
     */
    public boolean isImbuedCreed() {
        return imbuedCreed;
    }

    /**
     * Returns {@code true} if this constant represents a vampire clan or bloodline.
     *
     * @return {@code true} for vampire clans
     */
    public boolean isVampireClan() {
        return !imbuedCreed;
    }

    /**
     * Returns an unmodifiable list of all 40 vampire clans and bloodlines.
     *
     * @return list of vampire clans
     */
    public static List<Clan> vampireClans() {
        return VAMPIRE_CLANS;
    }

    /**
     * Returns an unmodifiable list of all 7 Imbued creeds.
     *
     * @return list of Imbued creeds
     */
    public static List<Clan> imbuedCreeds() {
        return IMBUED_CREEDS;
    }

    /**
     * Resolves a clan or Imbued creed from its enum constant name, canonical display name,
     * or recognized legacy alias (e.g., {@code "Assamite"} -&gt; {@link #BANU_HAQIM},
     * {@code "Followers of Set"} -&gt; {@link #MINISTRY}), ignoring case and surrounding whitespace.
     *
     * @param raw raw clan string, may be {@code null} or blank
     * @return matching {@link Clan}, or empty if unrecognized
     */
    public static Optional<Clan> fromName(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_NAME.get(raw.trim().toLowerCase(Locale.ROOT)));
    }
}
