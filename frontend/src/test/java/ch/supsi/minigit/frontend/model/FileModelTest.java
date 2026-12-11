package ch.supsi.minigit.frontend.model;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.frontend.model.event.*;
import ch.supsi.minigit.frontend.model.operation.DefaultFileOperations;
import ch.supsi.minigit.frontend.model.operation.FileOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryStatePublisher;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FileModelTest {

    // wired as in MainFx, on the real in-memory backend
    private final RepositoryService repositoryService = new DefaultRepositoryService();
    private final MiniGitApplication backend = new MiniGitApplicationImpl(repositoryService,
            new DefaultFileService(repositoryService), new DefaultVersionControlService(repositoryService),
            mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final FileModel model = new FileModel(
            new DefaultFileOperations(backend, new RepositoryStatePublisher(backend, events)), events);
    private final List<EditorStateChangedEvent> editorStates = record(events, EditorStateChangedEvent.class);

    private EditorStateChangedEvent lastEditorState() {
        return editorStates.stream()
                .filter(event -> event.getSource() == model)
                .reduce((first, second) -> second)
                .orElseGet(() -> new EditorStateChangedEvent(model, null, new EditorState("", false, false)));
    }

    private void assertUnsavedContent(String content) {
        assertTrue(model.hasPendingEdits());
        String fileName = lastEditorState().fileName();
        model.saveFile();
        assertEquals(content, backend.getFileContent(fileName).content().orElseThrow());
    }

    @Test
    void createNewFilePublishesTheFilesThenTheOutcome() {
        backend.createRepository();
        List<AbstractEvent> published = recordInOrder(events, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.createNewFile("a.txt"));

        assertTrue(outcome.success());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.NEW))),
                new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    @Test
    void aDuplicateFileReportsTheErrorAndChangesNoFile() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.createNewFile("a.txt"));

        assertEquals("error.file.duplicate", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), outcomes);
        assertTrue(files.isEmpty());
    }

    @Test
    void withoutARepositoryTheFileIsRefused() {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.createNewFile("a.txt"));

        assertEquals("error.repository.none", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), outcomes);
    }

    // mock: checks that the GUI action becomes a one-file add
    @Test
    void createNewFileAddsExactlyThatFile() {
        FileOperations operations = mock(FileOperations.class);
        when(operations.addFiles(List.of("a.txt"))).thenReturn(OperationOutcome.success("files.created", "a.txt"));
        FileModel mockedModel = new FileModel(operations, events);

        mockedModel.createNewFile("a.txt");

        verify(operations).addFiles(List.of("a.txt"));
        verifyNoMoreInteractions(operations);
    }

    @Test
    void deleteFilePublishesTheRemainingFilesThenTheOutcome() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.createNewFile("b.txt");
        List<AbstractEvent> published = recordInOrder(events, FilesChangedEvent.class, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.deleteFile("a.txt"));

        assertTrue(outcome.success());
        assertEquals("files.removed", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(
                new FilesChangedEvent(SOURCE, List.of("b.txt"), List.of(new PendingFile("b.txt", PendingChange.NEW))),
                new OperationCompletedEvent(SOURCE, outcome)), published);
    }

    @Test
    void deletingAnUnknownFileReportsTheErrorAndChangesNoFile() {
        backend.createRepository();
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.deleteFile("x.txt"));

        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("x.txt"), outcome.parameters());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), outcomes);
        assertTrue(files.isEmpty());
    }

    @Test
    void withoutARepositoryTheDeletionIsRefused() {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        OperationOutcome outcome = outcomeOf(() -> model.deleteFile("a.txt"));

        assertEquals("error.repository.none", outcome.messageKey());
        assertEquals(List.of(new OperationCompletedEvent(SOURCE, outcome)), outcomes);
    }

    // mock: checks that the GUI action becomes a one-file removal
    @Test
    void deleteFileRemovesExactlyThatFile() {
        FileOperations operations = mock(FileOperations.class);
        when(operations.removeFiles(List.of("a.txt"))).thenReturn(OperationOutcome.success("files.removed", "a.txt"));
        FileModel mockedModel = new FileModel(operations, events);

        mockedModel.deleteFile("a.txt");

        verify(operations).removeFiles(List.of("a.txt"));
        verifyNoMoreInteractions(operations);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        FileOperations operations = mock(FileOperations.class);

        assertThrows(NullPointerException.class, () -> new FileModel(null, events));
        assertThrows(NullPointerException.class, () -> new FileModel(operations, null));
    }


    @Test
    void selectFilePublishesItsNameAndSavedContent() {
        backend.createRepository();
        model.createNewFile("a.txt");
        backend.saveFileContent("a.txt", "hello");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("a.txt");

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "a.txt", "hello")), current);
        assertEquals("a.txt", lastEditorState().fileName());
    }

    @Test
    void selectingANewFileShowsAnEmptyContent() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("a.txt");

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "a.txt", "")), current);
    }

    @Test
    void selectingAnotherFileShowsTheOtherFile() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.createNewFile("b.txt");
        backend.saveFileContent("b.txt", "bye");
        model.selectFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("b.txt");

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "b.txt", "bye")), current);
        assertEquals("b.txt", lastEditorState().fileName());
    }

    @Test
    void selectFileIsNotAnActionWithFeedback() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.selectFile("a.txt");

        assertTrue(outcomes.isEmpty());
    }

    @Test
    void selectingAnUnknownFileReportsTheErrorAndShowsNoFile() {
        backend.createRepository();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.selectFile("x.txt");

        assertEquals(List.of(CurrentFileChangedEvent.none(SOURCE)), current);
        assertEquals("error.file.unknown", last(outcomes).outcome().messageKey());
        assertEquals("", lastEditorState().fileName());
    }

    @Test
    void deletingTheCurrentFileStopsShowingIt() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.selectFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.deleteFile("a.txt");

        assertEquals(List.of(CurrentFileChangedEvent.none(SOURCE)), current);
        assertEquals("", lastEditorState().fileName());
    }

    @Test
    void removingTheCurrentFileByAnotherPathStopsShowingIt() {
        FileOperations operations = new DefaultFileOperations(backend, new RepositoryStatePublisher(backend, events));
        FileModel shown = new FileModel(operations, events);
        backend.createRepository();
        operations.addFiles(List.of("a.txt"));
        shown.selectFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        operations.removeFiles(List.of("a.txt"));

        assertEquals(List.of(CurrentFileChangedEvent.none(SOURCE)), current);
    }

    @Test
    void deletingAnotherFileKeepsShowingTheCurrentOne() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.createNewFile("b.txt");
        model.selectFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.deleteFile("b.txt");

        assertTrue(current.isEmpty());
        assertEquals("a.txt", lastEditorState().fileName());
    }

    @Test
    void withoutACurrentFileAChangeOfFilesPublishesNothing() {
        backend.createRepository();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.createNewFile("a.txt");

        assertTrue(current.isEmpty());
    }

    @Test
    void aChangedContentOfTheCurrentFileIsShownAgain() {
        selectSavedFile();
        backend.saveFileContent("a.txt", "other branch");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of()));

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "a.txt", "other branch")), current);
        assertEquals("a.txt", lastEditorState().fileName());
    }

    @Test
    void theSameContentOfTheCurrentFileIsNotShownAgain() {
        selectSavedFile();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of()));

        assertTrue(current.isEmpty());
    }

    @Test
    void unsavedEditsAreNotReplacedByAChangedContent() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");
        backend.saveFileContent("a.txt", "other branch");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        events.fireEvent(new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of()));

        assertTrue(current.isEmpty());
        assertUnsavedContent("hello world");
    }

    @Test
    void selectFileReadsExactlyThatFile() {
        FileOperations operations = mock(FileOperations.class);
        when(operations.readFile("a.txt")).thenReturn(FileContentResult.of("hello"));
        FileModel mockedModel = new FileModel(operations, events);

        mockedModel.selectFile("a.txt");

        verify(operations).readFile("a.txt");
        verifyNoMoreInteractions(operations);
    }


    private void selectSavedFile() {
        backend.createRepository();
        model.createNewFile("a.txt");
        backend.saveFileContent("a.txt", "hello");
        model.selectFile("a.txt");
    }

    @Test
    void aSelectedFileIsReadOnly() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.selectFile("a.txt");

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", false, false))), states);
        assertFalse(lastEditorState().editing());
    }

    @Test
    void editFileMakesTheCurrentFileEditable() {
        selectSavedFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editFile();

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, false))), states);
        assertTrue(lastEditorState().editing());
        assertFalse(model.hasPendingEdits());
    }

    @Test
    void editFileTwiceChangesNothing() {
        selectSavedFile();
        model.editFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editFile();

        assertTrue(states.isEmpty());
    }

    @Test
    void editFileWithoutASelectedFileReportsAnError() {
        backend.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editFile();

        assertEquals(FileModel.NO_FILE_SELECTED_KEY, last(outcomes).outcome().messageKey());
        assertTrue(last(outcomes).outcome().isError());
        assertTrue(states.isEmpty());
    }

    @Test
    void aChangedTextMarksTheFileAsHavingUnsavedEdits() {
        selectSavedFile();
        model.editFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editContent("hello world");

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, true))), states);
        assertTrue(model.hasPendingEdits());
        assertUnsavedContent("hello world");
    }

    @Test
    void theStateIsPublishedOnceNotAtEveryKeyStroke() {
        selectSavedFile();
        model.editFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editContent("hello w");
        model.editContent("hello wo");
        model.editContent("hello wor");

        assertEquals(1, states.size());
        assertUnsavedContent("hello wor");
    }

    @Test
    void typingBackTheSavedContentRemovesTheMark() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editContent("hello");

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, false))), states);
        assertFalse(model.hasPendingEdits());
    }

    @Test
    void editsAreIgnoredWhileTheFileIsReadOnly() {
        selectSavedFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editContent("hello world");

        assertTrue(states.isEmpty());
        assertFalse(model.hasPendingEdits());
    }

    @Test
    void editingDoesNotSaveTheFile() {
        selectSavedFile();
        model.editFile();

        model.editContent("hello world");

        assertEquals(Optional.of("hello"), backend.getFileContent("a.txt").content());
    }

    @Test
    void selectingTheCurrentFileAgainShowsItReadOnlyWhenItHasNoUnsavedEdits() {
        selectSavedFile();
        model.editFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.selectFile("a.txt");

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", false, false))), states);
        assertFalse(lastEditorState().editing());
    }

    @Test
    void removingTheFileBeingEditedStopsEditing() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.deleteFile("a.txt");

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("", false, false))), states);
        assertFalse(lastEditorState().editing());
        assertFalse(model.hasPendingEdits());
    }

    @Test
    void saveFileWritesTheEditorContentThenPublishesTheStateAndTheOutcome() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");
        List<AbstractEvent> published = recordInOrder(events, EditorStateChangedEvent.class, OperationCompletedEvent.class,
                CurrentFileChangedEvent.class, FilesChangedEvent.class);

        model.saveFile();

        assertEquals(Optional.of("hello world"), backend.getFileContent("a.txt").content());
        OperationOutcome outcome = OperationOutcome.success("files.saved", "a.txt");
        assertEquals(List.of(
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.NEW))),
                new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, false)),
                new OperationCompletedEvent(SOURCE, outcome)), published);
        assertTrue(lastEditorState().editing());
        assertFalse(model.hasPendingEdits());
    }

    @Test
    void afterSavingTheSavedContentIsTheNewOne() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");
        model.saveFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.editContent("hello world");
        model.editContent("hello");

        assertEquals(List.of(new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, true))), states);
        assertUnsavedContent("hello");
    }

    @Test
    void savingWithoutUnsavedEditsSavesTheSameContentAndKeepsTheState() {
        selectSavedFile();
        model.editFile();
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.saveFile();

        assertEquals("files.saved", last(outcomes).outcome().messageKey());
        assertTrue(states.isEmpty());
        assertEquals(Optional.of("hello"), backend.getFileContent("a.txt").content());
    }

    @Test
    void saveFileWithoutASelectedFileReportsAnError() {
        backend.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.saveFile();

        assertEquals(FileModel.NO_FILE_SELECTED_KEY, last(outcomes).outcome().messageKey());
        assertTrue(last(outcomes).outcome().isError());
        assertTrue(states.isEmpty());
    }

    // mock: the backend refuses the save, which cannot be provoked on the real one while the file is shown
    @Test
    void aRefusedSaveKeepsTheUnsavedEditsAndReportsTheError() {
        FileOperations files = mock(FileOperations.class);
        when(files.readFile("a.txt")).thenReturn(FileContentResult.of("hello"));
        OperationOutcome refused = OperationOutcome.error("error.file.unknown", "a.txt");
        when(files.saveFile("a.txt", "hello world")).thenReturn(refused);
        FileModel mockedModel = new FileModel(files, events);
        mockedModel.selectFile("a.txt");
        mockedModel.editFile();
        mockedModel.editContent("hello world");
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        mockedModel.saveFile();

        assertEquals(List.of(new OperationCompletedEvent(SOURCE, refused)), outcomes);
        assertTrue(states.isEmpty());
        assertTrue(mockedModel.hasPendingEdits());
    }

    @Test
    void resetFileRestoresTheSavedContentThenPublishesTheStateAndTheOutcome() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");
        List<AbstractEvent> published = recordInOrder(events, CurrentFileChangedEvent.class, EditorStateChangedEvent.class,
                OperationCompletedEvent.class, FilesChangedEvent.class);

        model.resetFile();

        assertEquals(List.of(
                new CurrentFileChangedEvent(SOURCE, "a.txt", "hello"),
                new EditorStateChangedEvent(SOURCE, null, new EditorState("a.txt", true, false)),
                new OperationCompletedEvent(SOURCE, OperationOutcome.success(FileModel.FILE_RESET_KEY, "a.txt"))), published);
        assertFalse(model.hasPendingEdits());
        assertTrue(lastEditorState().editing());
    }

    @Test
    void resetFileRestoresTheLastSavedVersionNotTheLastCommit() {
        selectSavedFile();
        backend.commit("first", List.of("a.txt"));
        model.editFile();
        model.editContent("second");
        model.saveFile();
        model.editContent("third");
        List<CurrentFileChangedEvent> contents = record(events, CurrentFileChangedEvent.class);

        model.resetFile();

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "a.txt", "second")), contents);
        assertEquals(Optional.of("second"), backend.getFileContent("a.txt").content());
    }

    @Test
    void resetFileDoesNotWriteTheBackend() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");

        model.resetFile();

        assertEquals(Optional.of("hello"), backend.getFileContent("a.txt").content());
    }

    @Test
    void resetFileWithoutUnsavedEditsChangesNothingButReportsTheOutcome() {
        selectSavedFile();
        model.editFile();
        List<CurrentFileChangedEvent> contents = record(events, CurrentFileChangedEvent.class);
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.resetFile();

        assertTrue(contents.isEmpty());
        assertTrue(states.isEmpty());
        assertEquals(FileModel.FILE_RESET_KEY, last(outcomes).outcome().messageKey());
    }

    @Test
    void resetFileWithoutASelectedFileReportsAnError() {
        backend.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<EditorStateChangedEvent> states = record(events, EditorStateChangedEvent.class);

        model.resetFile();

        assertEquals(FileModel.NO_FILE_SELECTED_KEY, last(outcomes).outcome().messageKey());
        assertTrue(last(outcomes).outcome().isError());
        assertTrue(states.isEmpty());
    }

    @Test
    void deleteCurrentFileRemovesTheShownFileAndPublishesTheFilesThenTheOutcome() {
        selectSavedFile();
        model.createNewFile("b.txt");
        model.selectFile("a.txt");
        List<AbstractEvent> published = recordInOrder(events, FilesChangedEvent.class, OperationCompletedEvent.class);

        model.deleteCurrentFile();

        OperationOutcome outcome = OperationOutcome.success("files.removed", "a.txt");
        assertEquals(List.of(
                new FilesChangedEvent(SOURCE, List.of("b.txt"), List.of(new PendingFile("b.txt", PendingChange.NEW))),
                new OperationCompletedEvent(SOURCE, outcome)), published);
        assertEquals("", lastEditorState().fileName());
    }

    @Test
    void deleteCurrentFileDiscardsTheUnsavedEditsOfTheFile() {
        selectSavedFile();
        model.editFile();
        model.editContent("hello world");

        model.deleteCurrentFile();

        assertFalse(lastEditorState().editing());
        assertFalse(model.hasPendingEdits());
        assertTrue(backend.listFiles().files().isEmpty());
    }

    @Test
    void deleteCurrentFileWithoutASelectedFileReportsAnErrorAndRemovesNothing() {
        backend.createRepository();
        model.createNewFile("a.txt");
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

        model.deleteCurrentFile();

        assertEquals(FileModel.NO_FILE_SELECTED_KEY, last(outcomes).outcome().messageKey());
        assertTrue(last(outcomes).outcome().isError());
        assertTrue(files.isEmpty());
        assertEquals(1, backend.listFiles().files().size());
    }

    private void editWithoutSaving() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.createNewFile("b.txt");
        backend.saveFileContent("a.txt", "hello");
        model.selectFile("a.txt");
        model.editFile();
        model.editContent("hello world");
    }

    @Test
    void anotherFileCannotBeSelectedWithUnsavedEdits() {
        editWithoutSaving();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<FileSelectionRejectedEvent> rejected = record(events, FileSelectionRejectedEvent.class);

        model.selectFile("b.txt");

        assertTrue(current.isEmpty());
        OperationOutcome outcome = last(outcomes).outcome();
        assertTrue(outcome.isError());
        assertEquals(FileModel.PENDING_EDITS_KEY, outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new FileSelectionRejectedEvent(SOURCE, "a.txt")), rejected);
    }

    @Test
    void aRejectedSelectionKeepsTheCurrentFileAndItsUnsavedEdits() {
        editWithoutSaving();

        model.selectFile("b.txt");

        assertEquals("a.txt", lastEditorState().fileName());
        assertTrue(lastEditorState().editing());
        assertUnsavedContent("hello world");
    }

    @Test
    void selectingTheCurrentFileAgainKeepsItsUnsavedEdits() {
        editWithoutSaving();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.selectFile("a.txt");

        assertTrue(current.isEmpty());
        assertTrue(outcomes.isEmpty());
        assertUnsavedContent("hello world");
    }

    @Test
    void afterSavingAnotherFileCanBeSelected() {
        editWithoutSaving();
        model.saveFile();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("b.txt");

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "b.txt", "")), current);
        assertEquals(Optional.of("hello world"), backend.getFileContent("a.txt").content());
    }

    @Test
    void afterResettingAnotherFileCanBeSelected() {
        editWithoutSaving();
        model.resetFile();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("b.txt");

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "b.txt", "")), current);
        assertEquals(Optional.of("hello"), backend.getFileContent("a.txt").content());
    }

    @Test
    void editingWithoutChangesDoesNotBlockTheSelection() {
        editWithoutSaving();
        model.editContent("hello");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("b.txt");

        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "b.txt", "")), current);
    }

    @Test
    void aChangeOfTheFileListKeepsTheUnsavedEdits() {
        editWithoutSaving();

        model.createNewFile("c.txt");
        model.selectFile("a.txt");

        assertUnsavedContent("hello world");
    }

    @Test
    void aRemovedFileCannotBeOpenedInTheEditor() {
        backend.createRepository();
        model.createNewFile("a.txt");
        backend.commit("first", List.of("a.txt"));
        model.deleteFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<FileSelectionRejectedEvent> rejected = record(events, FileSelectionRejectedEvent.class);

        model.selectFile("a.txt");

        assertTrue(current.isEmpty());
        assertEquals("", lastEditorState().fileName());
        OperationOutcome outcome = last(outcomes).outcome();
        assertTrue(outcome.isError());
        assertEquals(FileModel.FILE_REMOVED_KEY, outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(List.of(new FileSelectionRejectedEvent(SOURCE, "")), rejected);
    }

    @Test
    void selectingARemovedFileKeepsTheCurrentFileOpenInTheEditor() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.createNewFile("b.txt");
        backend.saveFileContent("b.txt", "content of b");
        backend.commit("first", List.of("a.txt", "b.txt"));
        model.selectFile("b.txt");
        model.deleteFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        List<FileSelectionRejectedEvent> rejected = record(events, FileSelectionRejectedEvent.class);

        model.selectFile("a.txt");

        assertTrue(current.isEmpty());
        assertEquals("b.txt", lastEditorState().fileName());
        assertEquals(FileModel.FILE_REMOVED_KEY, last(outcomes).outcome().messageKey());
        assertEquals(List.of(new FileSelectionRejectedEvent(SOURCE, "b.txt")), rejected);
    }

    @Test
    void deletingTheOpenCommittedFileStopsShowingItAndBlocksReopeningIt() {
        backend.createRepository();
        model.createNewFile("a.txt");
        backend.commit("first", List.of("a.txt"));
        model.selectFile("a.txt");

        model.deleteFile("a.txt");
        assertEquals("", lastEditorState().fileName());

        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        model.selectFile("a.txt");

        assertTrue(current.isEmpty());
        assertEquals("", lastEditorState().fileName());
    }

    @Test
    void readdingARemovedFileAllowsOpeningItAgain() {
        backend.createRepository();
        model.createNewFile("a.txt");
        backend.commit("first", List.of("a.txt"));
        model.deleteFile("a.txt");
        model.createNewFile("a.txt");
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);

        model.selectFile("a.txt");

        assertEquals("a.txt", lastEditorState().fileName());
        assertEquals(List.of(new CurrentFileChangedEvent(SOURCE, "a.txt", "")), current);
    }

    @Test
    void replacingTheRepositoryDiscardsTheEditsOfTheCurrentFile() {
        backend.createRepository();
        model.createNewFile("a.txt");
        model.selectFile("a.txt");
        model.editFile();
        model.editContent("draft");
        assertTrue(model.hasPendingEdits());

        events.fireEvent(new RepositoryReplacedEvent(SOURCE));

        assertFalse(model.hasPendingEdits());
        assertFalse(lastEditorState().editing());
        assertEquals("", lastEditorState().fileName());
    }

    @Test
    void replacingTheRepositoryWithoutAShownFilePublishesNothing() {
        backend.createRepository();
        List<CurrentFileChangedEvent> current = record(events, CurrentFileChangedEvent.class);
        List<EditorStateChangedEvent> editorStates = record(events, EditorStateChangedEvent.class);

        events.fireEvent(new RepositoryReplacedEvent(SOURCE));

        assertEquals(List.of(), current);
        assertEquals(List.of(), editorStates);
    }

    private OperationOutcome outcomeOf(Runnable action) {
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);
        action.run();
        return last(outcomes).outcome();
    }
}
