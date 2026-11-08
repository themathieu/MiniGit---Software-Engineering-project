package ch.supsi.minigit.frontend.controller;

public interface FileEventController extends EventController {
    void createNewFile(String fileName);

    void deleteFile(String fileName);

    void selectFile(String fileName);

    void editFile();

    void editContent(String content);

    void saveFile();

    void resetFile();

    void deleteCurrentFile();
}
