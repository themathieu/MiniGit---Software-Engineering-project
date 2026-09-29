package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public class ApplicationController implements ApplicationEventController {

    private static ApplicationController myself;

    private MiniGitModel miniGitModel;

    private List<DataView> views;

    protected ApplicationController() {
        this.miniGitModel = MiniGitModel.getInstance();
    }

    public static ApplicationController getInstance() {
        if (myself == null) {
            myself = new ApplicationController();
        }

        return myself;
    }

    public void initialize(List<DataView> views) {
        this.views = views;
    }

    @Override
    public void save() {
        // todo: do whatever you must do to save the current filesystem

        // then update your views
        this.views.forEach(DataView::update);
    }

    @Override
    public void saveFileContent(String filePath, String content) {
        // todo: do whatever you must do to save the current filesystem

        // then update your views
        this.views.forEach(DataView::update);
    }

}

