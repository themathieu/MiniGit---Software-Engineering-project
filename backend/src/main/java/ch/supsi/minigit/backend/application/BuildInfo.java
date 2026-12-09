package ch.supsi.minigit.backend.application;

import java.util.Objects;

public record BuildInfo(String version, String buildDate) {

    public BuildInfo {
        Objects.requireNonNull(version, "version cannot be null");
        Objects.requireNonNull(buildDate, "buildDate cannot be null");
    }
}
