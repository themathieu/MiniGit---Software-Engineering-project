package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.FileEventHandler;

public class FileController extends AbstractEventController implements FileEventController{

    private final FileEventHandler fileModel;

    public FileController(FileEventHandler fileModel) {
        this.fileModel = fileModel;
    }

    @Override
    public void createNewFile(String fileName) {
        this.fileModel.createNewFile(fileName);

        this.updateViews();
    }
}
