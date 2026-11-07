package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;

public interface VersionControlEventHandler extends EventHandler {

    OperationOutcome commit(String message, List<String> fileNames);
}
