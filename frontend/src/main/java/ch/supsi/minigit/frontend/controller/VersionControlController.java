package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.VersionControlEventHandler;

import java.util.List;

public class VersionControlController implements VersionControlEventController {

    private final VersionControlEventHandler versionControlModel;

    public VersionControlController(VersionControlEventHandler versionControlModel) {
        this.versionControlModel = versionControlModel;
    }

    @Override
    public void commit(String message, List<String> fileNames) {
        this.versionControlModel.commit(message, fileNames);
    }
}
