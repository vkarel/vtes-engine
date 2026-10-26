package net.vekn.vtes.enums;

public enum Clan {
    AHRIMANES("Ahrimanes"),
    AKUNANSE("Akunanse"),
    ASSAMITE("Assamite"),
    BAALI("Baali"),
    BLOOD_BROTHERS("Blood Brothers"),
    BRUJAH("Brujah"),
    BRUJAH_ANTITRIBU("Brujah Antitribu"),
    CAITIFF("Caitiff"),
    DAUGHTERS_OF_CACOPHONY("Daughters of Cacophony"),
    FOLLOWERS_OF_SET("Followers of Set"),
    GANGREL("Gangrel"),
    GANGREL_ANTITRIBU("Gangrel Antitribu"),
    GARGOYLE("Gargoyle"),
    GIOVANNI("Giovanni"),
    GURUHI("Guruhi"),
    HARBINGERS_OF_SKULLS("Harbingers of Skulls"),
    IMBUED("Imbued"),
    ISHTARRI("Ishtarri"),
    KIASYD("Kiasyd"),
    LASOMBRA("Lasombra"),
    MALKAVIAN("Malkavian"),
    MALKAVIAN_ANTITRIBU("Malkavian Antitribu"),
    NAGARAJA("Nagaraja"),
    NOSFERATU("Nosferatu"),
    NOSFERATU_ANTITRIBU("Nosferatu Antitribu"),
    OSEBO("Osebo"),
    PANDER("Pander"),
    RAVNOS("Ravnos"),
    SALUBRI("Salubri"),
    SALUBRI_ANTITRIBU("Salubri Antitribu"),
    SAMEDI("Samedi"),
    TOREADOR("Toreador"),
    TOREADOR_ANTITRIBU("Toreador Antitribu"),
    TREMERE("Tremere"),
    TREMERE_ANTITRIBU("Tremere Antitribu"),
    TZIMISCE("Tzimisce"),
    VENTRUE("Ventrue"),
    VENTRUE_ANTITRIBU("Ventrue Antitribu");

    private final String displayName;

    Clan(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
