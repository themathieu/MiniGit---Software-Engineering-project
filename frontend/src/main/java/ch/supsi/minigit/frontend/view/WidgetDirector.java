package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
import javafx.beans.property.BooleanProperty;

import java.util.List;
import java.util.Objects;

// Mediator of the widgets: observes the model events and enables or disables the widgets of its colleagues.
public class WidgetDirector implements DataView {

    private final List<WidgetColleague> colleagues;

    public WidgetDirector(List<WidgetColleague> colleagues) {
        this.colleagues = List.copyOf(Objects.requireNonNull(colleagues, "colleagues must not be null"));
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onRepositoryChanged, RepositoryChangedEvent.class);
        events.addObserver(this::onFilesChanged, FilesChangedEvent.class);
        events.addObserver(this::onEditorStateChanged, EditorStateChangedEvent.class);
    }

    // the repository widgets follow the active repository
    private void onRepositoryChanged(RepositoryChangedEvent event) {
        this.colleagues.forEach(colleague -> disableAll(colleague.repositoryWidgets(), !event.active()));
    }

    // edit and delete file are enabled only while the current branch has at least one file
    private void onFilesChanged(FilesChangedEvent event) {
        this.colleagues.forEach(colleague -> disableAll(colleague.fileWidgets(), event.fileNames().isEmpty()));
    }

    // save and reset are enabled only while the shown file has unsaved edits
    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.colleagues.forEach(colleague -> disableAll(colleague.pendingEditsWidgets(), !event.pendingEdits()));
    }

    private static void disableAll(List<BooleanProperty> widgets, boolean disabled) {
        widgets.forEach(widget -> widget.set(disabled));
    }
}
