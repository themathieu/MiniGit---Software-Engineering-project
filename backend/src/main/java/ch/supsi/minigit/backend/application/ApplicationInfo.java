package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.model.BuildInfo;

import java.util.List;
import java.util.Objects;

public record ApplicationInfo(
        String name,
        List<String> developers,
        String release,
        BuildInfo clientBuildInfo,
        BuildInfo backendBuildInfo
) {
    public ApplicationInfo {
        Objects.requireNonNull(name, "name cannot be null");
        developers = developers == null ? List.of() : List.copyOf(developers);
        Objects.requireNonNull(release, "release cannot be null");
        Objects.requireNonNull(clientBuildInfo, "clientBuildInfo cannot be null");
        Objects.requireNonNull(backendBuildInfo, "backendBuildInfo cannot be null");
    }
}
