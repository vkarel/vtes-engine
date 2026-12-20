package net.vekn.vtes.enums;

/**
 * Vampire clans and bloodlines recognized in Vampire: The Eternal Struggle.
 */
public enum Clan {
    /**
     * Ahrimanes bloodline.
     */
    AHRIMANES("Ahrimanes"),
    /**
     * Akunanse legacy.
     */
    AKUNANSE("Akunanse"),
    /**
     * Assamite clan (Banu Haqim).
     */
    ASSAMITE("Assamite"),
    /**
     * Baali bloodline.
     */
    BAALI("Baali"),
    /**
     * Blood Brothers bloodline.
     */
    BLOOD_BROTHERS("Blood Brothers"),
    /**
     * Brujah clan.
     */
    BRUJAH("Brujah"),
    /**
     * Brujah antitribu clan.
     */
    BRUJAH_ANTITRIBU("Brujah Antitribu"),
    /**
     * Caitiff clanless vampires.
     */
    CAITIFF("Caitiff"),
    /**
     * Daughters of Cacophony bloodline.
     */
    DAUGHTERS_OF_CACOPHONY("Daughters of Cacophony"),
    /**
     * Followers of Set clan (Ministry).
     */
    FOLLOWERS_OF_SET("Followers of Set"),
    /**
     * Gangrel clan.
     */
    GANGREL("Gangrel"),
    /**
     * Gangrel antitribu clan.
     */
    GANGREL_ANTITRIBU("Gangrel Antitribu"),
    /**
     * Gargoyle bloodline.
     */
    GARGOYLE("Gargoyle"),
    /**
     * Giovanni clan (Hecata).
     */
    GIOVANNI("Giovanni"),
    /**
     * Guruhi legacy.
     */
    GURUHI("Guruhi"),
    /**
     * Harbingers of Skulls bloodline.
     */
    HARBINGERS_OF_SKULLS("Harbingers of Skulls"),
    /**
     * Imbued mortal hunters.
     */
    IMBUED("Imbued"),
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
    MALKAVIAN_ANTITRIBU("Malkavian Antitribu"),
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
    NOSFERATU_ANTITRIBU("Nosferatu Antitribu"),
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
    SALUBRI_ANTITRIBU("Salubri Antitribu"),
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
    TOREADOR_ANTITRIBU("Toreador Antitribu"),
    /**
     * Tremere clan.
     */
    TREMERE("Tremere"),
    /**
     * Tremere antitribu clan.
     */
    TREMERE_ANTITRIBU("Tremere Antitribu"),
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
    VENTRUE_ANTITRIBU("Ventrue Antitribu");

    private final String displayName;

    Clan(String displayName) {
        this.displayName = displayName;
    }

    /**
     * The human-readable display name of the clan.
     *
     * @return clan display name
     */
    public String displayName() {
        return displayName;
    }

}
