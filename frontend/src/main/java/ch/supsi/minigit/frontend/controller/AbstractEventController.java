package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public abstract class AbstractEventController implements EventController {
    private List<DataView> views = List.of();

    // called only by the composition root, after thw views are built
    public void initialize(List<DataView> views) {
        this.views = List.copyOf(views);
    }

    protected void updateViews() {
        this.views.forEach(DataView::update);
    }

}
