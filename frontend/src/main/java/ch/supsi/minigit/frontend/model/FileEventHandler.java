package ch.supsi.minigit.frontend.model;


public interface FileEventHandler extends EventHandler {
    void createNewFile(String fileName);

    void deleteFile(String fileName);

    void selectFile(String fileName);

    void editFile();

    void editContent(String content);

    void saveFile();

    void resetFile();

    void deleteCurrentFile();
}
