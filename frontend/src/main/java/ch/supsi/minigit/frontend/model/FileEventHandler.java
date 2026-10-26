package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;

public interface FileEventHandler {
    OperationOutcome createNewFile(String fileName);

}
