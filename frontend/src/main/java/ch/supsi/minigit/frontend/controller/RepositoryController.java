package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;

public class RepositoryController extends AbstractEventController implements RepositoryEventController {

    private final RepositoryEventHandler model;

    public RepositoryController(RepositoryEventHandler model) {
        this.model = model;
    }

    @Override
    public void createRepository() {
        // the model calls the backend and stores the result
        this.model.createRepository();

        // then notify the views, which read the outcome and the current repository from the model
        this.updateViews();
    }

}