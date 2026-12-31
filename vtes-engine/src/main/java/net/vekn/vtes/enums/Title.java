package net.vekn.vtes.enums;

/**
 * Political titles held by vampires and their voting power / uniqueness constraints.
 */
public enum Title {
    /**
     * Camarilla Primogen (1 vote).
     */
    PRIMOGEN("Primogen", 1, 0, TitleUniqueness.NON_UNIQUE, Sect.CAMARILLA),
    /**
     * Sabbat Bishop (1 vote).
     */
    BISHOP("Bishop", 1, 0, TitleUniqueness.NON_UNIQUE, Sect.SABBAT),
    /**
     * Anarch Baron (2 votes, unique per city).
     */
    BARON("Baron", 2, 0, TitleUniqueness.PER_CITY, Sect.ANARCH),
    /**
     * Camarilla Prince (2 votes, unique per city).
     */
    PRINCE("Prince", 2, 0, TitleUniqueness.PER_CITY, Sect.CAMARILLA),
    /**
     * Sabbat Archbishop (2 votes, unique per city).
     */
    ARCHBISHOP("Archbishop", 2, 0, TitleUniqueness.PER_CITY, Sect.SABBAT),
    /**
     * Sabbat Cardinal (3 votes).
     */
    CARDINAL("Cardinal", 3, 0, TitleUniqueness.NON_UNIQUE, Sect.SABBAT),
    /**
     * Camarilla Justicar (3 votes, unique per clan).
     */
    JUSTICAR("Justicar", 3, 0, TitleUniqueness.PER_CLAN, Sect.CAMARILLA),
    /**
     * Camarilla Imperator (3 votes, unique).
     */
    IMPERATOR("Imperator", 3, 0, TitleUniqueness.UNIQUE, Sect.CAMARILLA),
    /**
     * Camarilla Inner Circle member (4 votes, unique per clan).
     */
    INNER_CIRCLE("Inner Circle", 4, 0, TitleUniqueness.PER_CLAN, Sect.CAMARILLA),
    /**
     * Sabbat Regent (4 votes, unique).
     */
    REGENT("Regent", 4, 0, TitleUniqueness.UNIQUE, Sect.SABBAT),
    /**
     * Independent Liaison (4 votes, unique — per {@code Rise of the Nephtali} {@code 101639}).
     */
    LIAISON("Liaison", 4, 0, TitleUniqueness.UNIQUE, Sect.INDEPENDENT),
    /**
     * Sabbat Priscus (0 votes, 1 ballot).
     */
    PRISCUS("Priscus", 0, 1, TitleUniqueness.NON_UNIQUE, Sect.SABBAT),
    /**
     * Laibon Magaji (2 votes).
     */
    MAGAJI("Magaji", 2, 0, TitleUniqueness.NON_UNIQUE, Sect.LAIBON),
    /**
     * Laibon Kholo (2 votes, unique per clan).
     */
    KHOLO("Kholo", 2, 0, TitleUniqueness.PER_CLAN, Sect.LAIBON),
    /**
     * 1 vote granting title.
     */
    VOTES_1("Votes 1", 1, 0, TitleUniqueness.NON_UNIQUE, Sect.INDEPENDENT),
    /**
     * 2 votes granting title.
     */
    VOTES_2("Votes 2", 2, 0, TitleUniqueness.NON_UNIQUE, Sect.INDEPENDENT);

    private final String name;
    private final int votes;
    private final int ballots;
    private final TitleUniqueness uniqueness;
    private final Sect sect;

    Title(String name, int votes, int ballots, TitleUniqueness uniqueness, Sect sect) {
        this.name = name;
        this.votes = votes;
        this.ballots = ballots;
        this.uniqueness = uniqueness;
        this.sect = sect;
    }

    /**
     * The display name of the title.
     *
     * @return title display name
     */
    public String displayName() {
        return name;
    }

    /**
     * The number of standard votes granted by this title during a referendum.
     *
     * @return number of votes
     */
    public int votes() {
        return votes;
    }

    /**
     * The number of ballots granted by this title during a referendum (e.g. Priscus vote).
     *
     * @return number of ballots
     */
    public int ballots() {
        return ballots;
    }

    /**
     * The uniqueness rule governing this title.
     *
     * @return title uniqueness
     */
    public TitleUniqueness uniqueness() {
        return uniqueness;
    }

    /**
     * The sect primarily associated with this title.
     *
     * @return sect
     */
    public Sect sect() {
        return sect;
    }
}
