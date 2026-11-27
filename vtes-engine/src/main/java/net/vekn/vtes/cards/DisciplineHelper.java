package net.vekn.vtes.cards;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import net.vekn.vtes.enums.DisciplineLevel;

/**
 * Utility class for parsing, formatting, and converting VTES vampire disciplines and virtue codes.
 */
public final class DisciplineHelper {

    /**
     * Immutable record representing a discipline name paired with a {@link DisciplineLevel}.
     *
     * @param discipline the discipline name
     * @param level      the proficiency level
     */
    public record DisciplineEntry(String discipline, DisciplineLevel level) implements Map.Entry<String, DisciplineLevel> {
        /**
         * Compact constructor validating non-null values.
         */
        public DisciplineEntry {
            Objects.requireNonNull(discipline, "discipline is null");
            Objects.requireNonNull(level, "level is null");
        }

        /**
         * Factory method for creating a discipline entry.
         *
         * @param discipline discipline name
         * @param level      proficiency level
         * @return new entry
         */
        public static DisciplineEntry of(String discipline, DisciplineLevel level) {
            return new DisciplineEntry(discipline, level);
        }

        @Override
        public String getKey() {
            return discipline;
        }

        @Override
        public DisciplineLevel getValue() {
            return level;
        }

        @Override
        public DisciplineLevel setValue(DisciplineLevel value) {
            throw new UnsupportedOperationException("DisciplineEntry is immutable");
        }
    }

    private static final Map<String, String> CODE_TO_DISCIPLINE = new LinkedHashMap<>();
    private static final Map<String, String> DISCIPLINE_TO_CODE = new LinkedHashMap<>();

    static {
        // Standard Disciplines
        register("ani", Disciplines.ANIMALISM);
        register("aus", Disciplines.AUSPEX);
        register("cel", Disciplines.CELERITY);
        register("dom", Disciplines.DOMINATE);
        register("for", Disciplines.FORTITUDE);
        register("obf", Disciplines.OBFUSCATE);
        register("pot", Disciplines.POTENCE);
        register("pre", Disciplines.PRESENCE);
        register("pro", Disciplines.PROTEAN);

        // Blood Sorcery & Modern V5
        register("tha", Disciplines.BLOOD_SORCERY);
        registerAlias("blo", Disciplines.BLOOD_SORCERY);
        register("obl", Disciplines.OBLIVION);

        // Clan-Specific & Bloodline Disciplines
        register("abo", Disciplines.ABOMBWE);
        register("chi", Disciplines.CHIMERSTRY);
        register("dai", Disciplines.DAIMOINON);
        register("dem", Disciplines.DEMENTATION);
        register("mel", Disciplines.MELPOMINEE);
        register("myt", Disciplines.MYTHERCERIA);
        register("nec", Disciplines.NECROMANCY);
        register("obe", Disciplines.OBEAH);
        register("obt", Disciplines.OBTENEBRATION);
        register("qui", Disciplines.QUIETUS);
        register("san", Disciplines.SANGUINUS);
        register("ser", Disciplines.SERPENTIS);
        register("spi", Disciplines.SPIRITUS);
        register("tem", Disciplines.TEMPORIS);
        register("thn", Disciplines.THANATOSIS);
        register("val", Disciplines.VALEREN);
        register("vic", Disciplines.VICISSITUDE);
        register("vis", Disciplines.VISCERATIKA);

        // Special Powers & Traits
        register("fli", Disciplines.FLIGHT);
        register("mal", Disciplines.MALEFICIA);
        register("str", Disciplines.STRIGA);

        // Imbued Virtues
        register("def", Disciplines.DEFENSE);
        register("inn", Disciplines.INNOCENCE);
        register("jud", Disciplines.JUDGMENT);
        register("mar", Disciplines.MARTYRDOM);
        register("red", Disciplines.REDEMPTION);
        register("ven", Disciplines.VENGEANCE);
        register("viz", Disciplines.VISION);
        registerAlias("vsn", Disciplines.VISION);
    }

    private static void register(String code, String discipline) {
        String lowerCode = code.toLowerCase(Locale.ROOT);
        CODE_TO_DISCIPLINE.put(lowerCode, discipline);
        DISCIPLINE_TO_CODE.put(discipline.toLowerCase(Locale.ROOT), lowerCode);
    }

    private static void registerAlias(String aliasCode, String discipline) {
        CODE_TO_DISCIPLINE.put(aliasCode.toLowerCase(Locale.ROOT), discipline);
    }

    private DisciplineHelper() { }

    /**
     * Parses a discipline string (e.g. "dom PRE for" or "domPREfor") into a list of discipline pairs.
     * Lowercase 3-letter codes indicate INFERIOR level, uppercase indicate SUPERIOR level.
     *
     * @param input the input discipline string
     * @return list of discipline entries
     */
    public static List<DisciplineEntry> parse(String input) {
        List<String> tokens = tokenize(input);
        List<DisciplineEntry> result = new ArrayList<>(tokens.size());
        for (String token : tokens) {
            if (token.length() != 3) {
                throw new IllegalArgumentException(String.format("Invalid discipline abbreviation '%s': must be 3 letters", token));
            }
            String lower = token.toLowerCase(Locale.ROOT);
            String discipline = CODE_TO_DISCIPLINE.get(lower);
            if (discipline == null) {
                throw new IllegalArgumentException(String.format("Unknown discipline abbreviation: '%s'", token));
            }
            boolean isSuperior = token.equals(token.toUpperCase(Locale.ROOT));
            DisciplineLevel level = isSuperior ? DisciplineLevel.SUPERIOR : DisciplineLevel.INFERIOR;
            result.add(new DisciplineEntry(discipline, level));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Parses a discipline string into a Map of discipline name to DisciplineLevel.
     *
     * @param input the input discipline string
     * @return unmodifiable map of discipline name to level
     */
    public static Map<String, DisciplineLevel> parseToMap(String input) {
        List<DisciplineEntry> entries = parse(input);
        Map<String, DisciplineLevel> map = new LinkedHashMap<>();
        for (DisciplineEntry entry : entries) {
            map.put(entry.discipline(), entry.level());
        }
        return Collections.unmodifiableMap(map);
    }

    /**
     * Converts a list of pairs (discipline, level) into a discipline string.
     * Entries with level NONE (or null) are omitted.
     * Inferior disciplines are lowercase, superior disciplines are uppercase.
     *
     * @param disciplines list of discipline entries
     * @return formatted discipline string
     */
    public static String toDisciplineString(List<DisciplineEntry> disciplines) {
        if (disciplines == null || disciplines.isEmpty()) {
            return "";
        }
        return disciplines.stream()
                .filter(entry -> entry.level() != null && entry.level() != DisciplineLevel.NONE)
                .map(DisciplineHelper::formatToken)
                .collect(Collectors.joining(" "));
    }

    /**
     * Converts a map of (discipline, level) into a discipline string.
     *
     * @param disciplines map of discipline name to level
     * @return formatted discipline string
     */
    public static String toDisciplineString(Map<String, DisciplineLevel> disciplines) {
        if (disciplines == null || disciplines.isEmpty()) {
            return "";
        }
        return disciplines.entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue() != DisciplineLevel.NONE)
                .map(entry -> formatToken(entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(" "));
    }

    /**
     * Converts any iterable of Map.Entry into a discipline string.
     *
     * @param entries iterable of entry pairs
     * @return formatted discipline string
     */
    public static String toDisciplineString(Iterable<? extends Map.Entry<String, DisciplineLevel>> entries) {
        if (entries == null) {
            return "";
        }
        List<String> formatted = new ArrayList<>();
        for (Map.Entry<String, DisciplineLevel> entry : entries) {
            if (entry.getValue() != null && entry.getValue() != DisciplineLevel.NONE) {
                formatted.add(formatToken(entry.getKey(), entry.getValue()));
            }
        }
        return String.join(" ", formatted);
    }

    /**
     * Alias for {@link #toDisciplineString(List)}.
     *
     * @param disciplines list of discipline entries
     * @return formatted discipline string
     */
    public static String format(List<DisciplineEntry> disciplines) {
        return toDisciplineString(disciplines);
    }

    /**
     * Resolves a 3-letter abbreviation to its discipline name.
     *
     * @param abbreviation 3-letter abbreviation
     * @return discipline full name
     */
    public static String toDiscipline(String abbreviation) {
        if (abbreviation == null || abbreviation.length() != 3) {
            throw new IllegalArgumentException("Abbreviation must be 3 letters");
        }
        String discipline = CODE_TO_DISCIPLINE.get(abbreviation.toLowerCase(Locale.ROOT));
        if (discipline == null) {
            throw new IllegalArgumentException("Unknown discipline abbreviation: " + abbreviation);
        }
        return discipline;
    }

    /**
     * Resolves a discipline name to its 3-letter lowercase abbreviation.
     *
     * @param discipline discipline full name
     * @return 3-letter lowercase abbreviation
     */
    public static String toAbbreviation(String discipline) {
        if (discipline == null) {
            throw new IllegalArgumentException("Discipline name cannot be null");
        }
        String code = DISCIPLINE_TO_CODE.get(discipline.toLowerCase(Locale.ROOT));
        if (code == null) {
            throw new IllegalArgumentException("Unknown discipline: " + discipline);
        }
        return code;
    }

    /**
     * Resolves a discipline name and level into its formatted 3-letter token (lowercase for INFERIOR, uppercase for SUPERIOR).
     *
     * @param discipline discipline full name
     * @param level      discipline level
     * @return formatted 3-letter abbreviation
     */
    public static String toAbbreviation(String discipline, DisciplineLevel level) {
        if (level == null || level == DisciplineLevel.NONE) {
            return "";
        }
        String code = toAbbreviation(discipline);
        return level == DisciplineLevel.SUPERIOR ? code.toUpperCase(Locale.ROOT) : code.toLowerCase(Locale.ROOT);
    }

    private static String formatToken(DisciplineEntry entry) {
        return formatToken(entry.discipline(), entry.level());
    }

    private static String formatToken(String discipline, DisciplineLevel level) {
        String code = toAbbreviation(discipline);
        return level == DisciplineLevel.SUPERIOR ? code.toUpperCase(Locale.ROOT) : code.toLowerCase(Locale.ROOT);
    }

    private static List<String> tokenize(String input) {
        if (input == null || input.isBlank()) {
            return Collections.emptyList();
        }
        String trimmed = input.trim();
        if (trimmed.matches(".*[\\s,;/]+.*")) {
            return Arrays.stream(trimmed.split("[\\s,;/]+"))
                    .filter(s -> !s.isEmpty())
                    .toList();
        }
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < trimmed.length(); i += 3) {
            tokens.add(trimmed.substring(i, Math.min(i + 3, trimmed.length())));
        }
        return tokens;
    }
}
