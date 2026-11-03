package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;

public class ApplicationController implements ApplicationEventController {

    private final ApplicationEventHandler model;

    public ApplicationController(ApplicationEventHandler model) {
        this.model = model;
    }

    @Override
    public void save() {
        // todo: ask the model to save the repository
    }

    @Override
    public void saveFileContent(String filePath, String content) {
        // todo: ask the model to save the file content
    }

}

