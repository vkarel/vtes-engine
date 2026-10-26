package net.vekn.vtes.enums;

public enum Title {
    PRIMOGEN("Primogen", 1, 0, TitleUniqueness.NON_UNIQUE, Sect.CAMARILLA),
    BISHOP("Bishop", 1, 0, TitleUniqueness.NON_UNIQUE, Sect.SABBAT),
    BARON("Baron", 2, 0, TitleUniqueness.PER_CITY, Sect.ANARCH),
    PRINCE("Prince", 3, 0, TitleUniqueness.PER_CITY, Sect.CAMARILLA),
    ARCHBISHOP("Archbishop", 2, 0, TitleUniqueness.PER_CITY, Sect.SABBAT),
    CARDINAL("Cardinal", 3, 0, TitleUniqueness.NON_UNIQUE, Sect.SABBAT),
    JUSTICAR("Justicar", 3, 0, TitleUniqueness.PER_CLAN, Sect.CAMARILLA),
    INNER_CIRCLE("Inner Circle", 4, 0, TitleUniqueness.PER_CLAN, Sect.CAMARILLA),
    REGENT("Regent", 4, 0, TitleUniqueness.UNIQUE, Sect.SABBAT),
    LIASON("Liaison", 5, 0, TitleUniqueness.UNIQUE, Sect.INDEPENDENT),
    PRISCUS("Priscus", 0, 1, TitleUniqueness.NON_UNIQUE, Sect.SABBAT),
    MAGAJI("Magaji", 2, 0, TitleUniqueness.NON_UNIQUE, Sect.LAIBON),
    VOTES_1("Votes 1", 1, 0, TitleUniqueness.NON_UNIQUE, Sect.INDEPENDENT),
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

    public String getName() {
        return name;
    }

    public int getVotes() {
        return votes;
    }

    public int getBallots() {
        return ballots;
    }

    public TitleUniqueness getUniqueness() {
        return uniqueness;
    }

    public Sect getSect() {
        return sect;
    }
}
