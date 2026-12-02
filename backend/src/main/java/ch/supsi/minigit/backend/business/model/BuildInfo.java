package ch.supsi.minigit.backend.business.model;

import java.util.Objects;

public record BuildInfo(String version, String buildDate) {

    public static final String UNKNOWN = "unknown";

    public BuildInfo {
        Objects.requireNonNull(version, "version cannot be null");
        Objects.requireNonNull(buildDate, "buildDate cannot be null");
    }
}
