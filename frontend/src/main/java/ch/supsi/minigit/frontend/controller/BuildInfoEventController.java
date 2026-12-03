package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.business.model.BuildInfo;

public interface BuildInfoEventController extends EventController {

    BuildInfo clientBuildInfo();

    BuildInfo backendBuildInfo();

    ApplicationInfo applicationInfo();
}
