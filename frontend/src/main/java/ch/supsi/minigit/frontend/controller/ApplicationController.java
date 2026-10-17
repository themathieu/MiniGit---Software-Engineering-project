package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public class ApplicationController extends AbstractEventController implements ApplicationEventController {

    private final ApplicationEventHandler model;

    public ApplicationController(ApplicationEventHandler model) {
        this.model = model;
    }


    @Override
    public void save() {
        // todo: do whatever you must do to save the current filesystem

        // then update your views
        this.updateViews();
    }

    @Override
    public void saveFileContent(String filePath, String content) {
        // todo: do whatever you must do to save the current filesystem

        // then update your views
        this.updateViews();
    }

}

