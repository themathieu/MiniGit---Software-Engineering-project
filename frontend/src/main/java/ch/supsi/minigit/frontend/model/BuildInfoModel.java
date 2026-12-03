package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.business.model.BuildInfo;

import java.util.Objects;

public class BuildInfoModel implements BuildInfoEventHandler {

    private final BuildInfo clientBuildInfo;
    private final MiniGitApplication backend;

    public BuildInfoModel(BuildInfo clientBuildInfo, MiniGitApplication backend) {
        this.clientBuildInfo = Objects.requireNonNull(clientBuildInfo, "clientBuildInfo must not be null");
        this.backend = Objects.requireNonNull(backend, "backend must not be null");
    }

    @Override
    public BuildInfo clientBuildInfo() {
        return this.clientBuildInfo;
    }

    @Override
    public BuildInfo backendBuildInfo() {
        return this.backend.backendBuildInfo();
    }

    @Override
    public ApplicationInfo applicationInfo() {
        return this.backend.applicationInfo(this.clientBuildInfo);
    }
}
