package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public class RepositoryController implements RepositoryEventController {

    private static RepositoryController myself;

    private final RepositoryEventHandler model;

    private List<DataView> views = List.of();

    protected RepositoryController() {
        this(MiniGitModel.getInstance());
    }

    // used by tests: injects the model
    protected RepositoryController(RepositoryEventHandler model) {
        this.model = model;
    }

    public static RepositoryController getInstance() {
        if (myself == null) {
            myself = new RepositoryController();
        }

        return myself;
    }

    public void initialize(List<DataView> views) {
        this.views = List.copyOf(views);
    }

    @Override
    public void createRepository(String name) {
        // the model calls the backend and stores the result
        this.model.createRepository(name);

        // then notify the views, which read the outcome and the current repository from the model
        this.views.forEach(DataView::update);
    }

}