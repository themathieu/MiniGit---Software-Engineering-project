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

    private boolean repositoryActive;

    private boolean hasFiles;

    private boolean pendingEdits;

    public WidgetDirector(List<WidgetColleague> colleagues) {
        this.colleagues = List.copyOf(Objects.requireNonNull(colleagues, "colleagues must not be null"));
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(this::onRepositoryChanged, RepositoryChangedEvent.class);
        events.addObserver(this::onFilesChanged, FilesChangedEvent.class);
        events.addObserver(this::onEditorStateChanged, EditorStateChangedEvent.class);
    }

    private void onRepositoryChanged(RepositoryChangedEvent event) {
        this.repositoryActive = event.active();
        this.colleagues.forEach(this::updateRepositoryWidgets);
    }

    private void onFilesChanged(FilesChangedEvent event) {
        this.hasFiles = !event.fileNames().isEmpty();
        this.colleagues.forEach(this::updateFileWidgets);
    }

    private void onEditorStateChanged(EditorStateChangedEvent event) {
        this.pendingEdits = event.pendingEdits();
        this.colleagues.forEach(colleague -> {
            colleague.pendingEditsWidgets().forEach(widget -> widget.set(!this.pendingEdits));
            this.updateRepositoryWidgets(colleague);
            this.updateFileWidgets(colleague);
        });
    }

    private void updateRepositoryWidgets(WidgetColleague colleague) {
        this.disableAll(colleague, colleague.repositoryWidgets(), !this.repositoryActive);
        this.disableAll(colleague, colleague.lockedByPendingEditsWidgets(), false);
    }

    private void updateFileWidgets(WidgetColleague colleague) {
        this.disableAll(colleague, colleague.fileWidgets(), !this.hasFiles);
    }

    private void disableAll(WidgetColleague colleague, List<BooleanProperty> widgets, boolean disabled) {
        List<BooleanProperty> exempt = colleague.pendingEditsExemptWidgets();
        widgets.forEach(widget -> widget.set(disabled || (this.pendingEdits && !exempt.contains(widget))));
    }
}
