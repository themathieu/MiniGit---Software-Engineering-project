package ch.supsi.minigit.backend.business.model;

import java.util.List;
import java.util.Objects;

public record ApplicationMetadata(String name, List<String> developers, String release) {

    public static final String UNKNOWN = BuildInfo.UNKNOWN;

    public ApplicationMetadata {
        Objects.requireNonNull(name, "name cannot be null");
        developers = developers == null ? List.of() : List.copyOf(developers);
        Objects.requireNonNull(release, "release cannot be null");
    }
}
