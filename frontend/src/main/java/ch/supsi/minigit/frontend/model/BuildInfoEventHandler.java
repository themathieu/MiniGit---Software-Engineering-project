package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.business.model.BuildInfo;

public interface BuildInfoEventHandler extends EventHandler {

    BuildInfo clientBuildInfo();

    BuildInfo backendBuildInfo();
}
