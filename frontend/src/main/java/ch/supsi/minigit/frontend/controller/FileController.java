package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.FileEventHandler;

public class FileController implements FileEventController {

    private final FileEventHandler fileModel;

    public FileController(FileEventHandler fileModel) {
        this.fileModel = fileModel;
    }

    @Override
    public void createNewFile(String fileName) {
        this.fileModel.createNewFile(fileName);
    }

    @Override
    public void deleteFile(String fileName) {
        this.fileModel.deleteFile(fileName);
    }

    @Override
    public void selectFile(String fileName) {
        this.fileModel.selectFile(fileName);
    }

    @Override
    public void editFile() {
        this.fileModel.editFile();
    }

    @Override
    public void editContent(String content) {
        this.fileModel.editContent(content);
    }

    @Override
    public void saveFile() {
        this.fileModel.saveFile();
    }

    @Override
    public void resetFile() {
        this.fileModel.resetFile();
    }

    @Override
    public void deleteCurrentFile() {
        this.fileModel.deleteCurrentFile();
    }
}
