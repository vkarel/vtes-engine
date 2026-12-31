package net.vekn.vtes.service;

import java.util.Optional;

/**
 * Formats distinct service version strings as {@code <baseVersion>+<buildNumber>} (SemVer build
 * metadata) when a CI build number is present, or {@code <baseVersion>} for local builds.
 */
public final class ServiceVersion {

    private static final String FALLBACK_VERSION = "dev";

    private ServiceVersion() {
    }

    /**
     * Formats {@code baseVersion} and optional {@code buildNumber} into a display/API version string.
     * Unfiltered Maven placeholders (e.g. {@code @vtes.build.number@}) are treated as absent.
     *
     * @param baseVersion base service version (e.g. {@code "1.0.0"}), may be null or blank
     * @param buildNumber optional CI build number (e.g. {@code "42"}), may be null or empty
     * @return formatted version string such as {@code "1.0.0+42"} or {@code "1.0.0"}
     */
    public static String format(String baseVersion, Optional<String> buildNumber) {
        return format(baseVersion, buildNumber != null ? buildNumber.orElse(null) : null);
    }

    /**
     * Formats {@code baseVersion} and optional {@code buildNumber} into a display/API version string.
     * Unfiltered Maven placeholders (e.g. {@code @vtes.build.number@}) are treated as absent.
     *
     * @param baseVersion base service version (e.g. {@code "1.0.0"}), may be null or blank
     * @param buildNumber optional CI build number (e.g. {@code "42"}), may be null or blank
     * @return formatted version string such as {@code "1.0.0+42"} or {@code "1.0.0"}
     */
    public static String format(String baseVersion, String buildNumber) {
        String normalizedBase = normalizeToken(baseVersion);
        if (normalizedBase == null) {
            normalizedBase = FALLBACK_VERSION;
        }
        String normalizedBuild = normalizeToken(buildNumber);
        if (normalizedBuild == null) {
            return normalizedBase;
        }
        return normalizedBase + "+" + normalizedBuild;
    }

    private static String normalizeToken(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() >= 2 && trimmed.startsWith("@") && trimmed.endsWith("@")) {
            return null;
        }
        return trimmed;
    }
}
