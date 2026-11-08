package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;

public interface FileEventHandler extends EventHandler {
    OperationOutcome createNewFile(String fileName);

    OperationOutcome deleteFile(String fileName);

    void selectFile(String fileName);

    void editFile();

    void editContent(String content);

    void saveFile();

    void resetFile();

    void deleteCurrentFile();
}
