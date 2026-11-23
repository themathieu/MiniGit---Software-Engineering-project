package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.event.EditorState;
import ch.supsi.minigit.frontend.model.event.EditorStateChangedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;
import static org.junit.jupiter.api.Assertions.*;

class WidgetDirectorTest {

    private record FakeColleague(List<BooleanProperty> repositoryWidgets,
                                 List<BooleanProperty> fileWidgets,
                                 List<BooleanProperty> pendingEditsWidgets) implements WidgetColleague {
    }

    // a widget as it is at startup: disabled
    private static BooleanProperty disabledWidget() {
        return new SimpleBooleanProperty(true);
    }

    private final ModelEventPublisher events = new ModelEventPublisher();

    private final BooleanProperty menuNewFile = disabledWidget();
    private final BooleanProperty menuEdit = disabledWidget();
    private final BooleanProperty menuSave = disabledWidget();
    private final BooleanProperty fileListDisabled = disabledWidget();
    private final BooleanProperty contextSave = disabledWidget();
    private final BooleanProperty editorDisabled = disabledWidget();

    private final WidgetColleague menu = new FakeColleague(List.of(menuNewFile), List.of(menuEdit), List.of(menuSave));
    private final WidgetColleague fileList = new FakeColleague(List.of(fileListDisabled), List.of(), List.of(contextSave));
    // a colleague that has only repository widgets keeps the default (no widgets for the pending edits)
    private final WidgetColleague editor = new WidgetColleague() {
        @Override
        public List<BooleanProperty> repositoryWidgets() {
            return List.of(editorDisabled);
        }
    };

    private WidgetDirector director() {
        WidgetDirector director = new WidgetDirector(List.of(menu, fileList, editor));
        director.subscribeTo(events);
        return director;
    }

    @Test
    void anActiveRepositoryEnablesTheRepositoryWidgetsOfEveryColleague() {
        director();

        events.fireEvent(new RepositoryChangedEvent(SOURCE, true, "main"));

        assertFalse(menuNewFile.get());
        assertFalse(fileListDisabled.get());
        assertFalse(editorDisabled.get());
    }

    @Test
    void noActiveRepositoryDisablesTheRepositoryWidgetsAgain() {
        director();
        events.fireEvent(new RepositoryChangedEvent(SOURCE, true, "main"));

        events.fireEvent(new RepositoryChangedEvent(SOURCE, false, ""));

        assertTrue(menuNewFile.get());
        assertTrue(fileListDisabled.get());
        assertTrue(editorDisabled.get());
    }

    @Test
    void theRepositoryAloneDoesNotEnableTheFileWidgets() {
        director();

        events.fireEvent(new RepositoryChangedEvent(SOURCE, true, "main"));
        events.fireEvent(new FilesChangedEvent(SOURCE, List.of()));

        assertTrue(menuEdit.get());
    }

    @Test
    void aFileEnablesTheFileWidgetsAndRemovingTheLastOneDisablesThemAgain() {
        director();

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt")));
        assertFalse(menuEdit.get());

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt", "b.txt")));
        assertFalse(menuEdit.get());

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of()));
        assertTrue(menuEdit.get());
    }

    @Test
    void theFilesDoNotTouchTheOtherWidgets() {
        director();

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt")));

        assertTrue(menuNewFile.get());
        assertTrue(menuSave.get());
        assertTrue(contextSave.get());
    }

    @Test
    void theRepositoryDoesNotEnableTheWidgetsOfThePendingEdits() {
        director();

        events.fireEvent(new RepositoryChangedEvent(SOURCE, true, "main"));

        assertTrue(menuSave.get());
        assertTrue(contextSave.get());
    }

    @Test
    void unsavedEditsEnableTheirWidgetsAndSavingDisablesThemAgain() {
        director();

        events.fireEvent(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, true)));
        assertFalse(menuSave.get());
        assertFalse(contextSave.get());

        events.fireEvent(new EditorStateChangedEvent(SOURCE, new EditorState("a.txt", true, true),
                new EditorState("a.txt", true, false)));
        assertTrue(menuSave.get());
        assertTrue(contextSave.get());
    }

    @Test
    void theEditorStateDoesNotTouchTheRepositoryWidgets() {
        director();

        events.fireEvent(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, true)));

        assertTrue(menuNewFile.get());
        assertTrue(fileListDisabled.get());
        assertTrue(editorDisabled.get());
    }

    @Test
    void withoutColleaguesTheEventsDoNothing() {
        WidgetDirector director = new WidgetDirector(List.of());
        director.subscribeTo(events);

        assertDoesNotThrow(() -> events.fireEvent(new RepositoryChangedEvent(SOURCE, true, "main")));
    }

    @Test
    void theColleaguesCannotBeNull() {
        assertThrows(NullPointerException.class, () -> new WidgetDirector(null));
    }
}