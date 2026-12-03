package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.frontend.model.BuildInfoEventHandler;

import java.util.Objects;

public class BuildInfoController implements BuildInfoEventController {

    private final BuildInfoEventHandler buildInfoModel;

    public BuildInfoController(BuildInfoEventHandler buildInfoModel) {
        this.buildInfoModel = Objects.requireNonNull(buildInfoModel, "buildInfoModel must not be null");
    }

    @Override
    public BuildInfo clientBuildInfo() {
        return this.buildInfoModel.clientBuildInfo();
    }

    @Override
    public BuildInfo backendBuildInfo() {
        return this.buildInfoModel.backendBuildInfo();
    }

    @Override
    public ApplicationInfo applicationInfo() {
        return this.buildInfoModel.applicationInfo();
    }
}
