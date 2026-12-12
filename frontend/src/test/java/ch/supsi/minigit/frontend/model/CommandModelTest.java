package ch.supsi.minigit.frontend.model;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import ch.supsi.minigit.backend.application.CommandResult;
import ch.supsi.minigit.backend.application.CommandApplicationImpl;
import ch.supsi.minigit.backend.business.interpreter.BuiltInCommands;
import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.frontend.model.event.CommandExecutedEvent;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.AbstractEvent;
import ch.supsi.minigit.frontend.model.event.OperationCompletedEvent;
import ch.supsi.minigit.frontend.model.event.RepositoryChangedEvent;
import ch.supsi.minigit.frontend.model.operation.CommandOperations;
import ch.supsi.minigit.frontend.model.operation.DefaultCommandOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryStatePublisher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.last;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.record;
import static ch.supsi.minigit.frontend.model.event.EventRecorder.recordInOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class CommandModelTest {

    // wired as in MainFx: backend -> interpreter of the backend -> command operations -> command model
    private final ModelEventPublisher events = new ModelEventPublisher();
    private final RepositoryService repositoryService = new DefaultRepositoryService();
    private final FileService fileService = new DefaultFileService(repositoryService);
    private final VersionControlService versionControlService = new DefaultVersionControlService(repositoryService);
    private final MiniGitApplication backend = new MiniGitApplicationImpl(
            repositoryService, fileService, versionControlService,
            mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    private final CommandModel model = new CommandModel(
            new DefaultCommandOperations(new CommandApplicationImpl(BuiltInCommands.interpreter(fileService, versionControlService)),
                    new RepositoryStatePublisher(backend, events)),
            events);
    private final List<CommandExecutedEvent> commands = record(events, CommandExecutedEvent.class);
    private final List<FilesChangedEvent> files = record(events, FilesChangedEvent.class);

    private OperationOutcome lastOutcome() {
        return last(commands).result().outcome();
    }

    @Test
    void touchPublishesTheNewFilesWhenARepositoryIsActive() {
        backend.createRepository();

        model.executeCommand("touch file1.txt file2.txt");

        assertTrue(lastOutcome().success());
        assertEquals(List.of(new FilesChangedEvent(SOURCE,
                List.of("file1.txt", "file2.txt"),
                List.of(new PendingFile("file1.txt", PendingChange.NEW),
                        new PendingFile("file2.txt", PendingChange.NEW)))), files);
    }

    @Test
    void aCommandPublishesWhatChangedBeforeItsResult() {
        backend.createRepository();
        List<AbstractEvent> published = recordInOrder(events,
                RepositoryChangedEvent.class, FilesChangedEvent.class, CommandExecutedEvent.class);

        model.executeCommand("touch a.txt");

        assertEquals(List.of(
                new RepositoryChangedEvent(SOURCE, true, "main"),
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.NEW))),
                new CommandExecutedEvent(SOURCE, last(commands).result())), published);
    }

    @Test
    void touchFailsWhenNoRepositoryIsActive() {
        model.executeCommand("touch file1.txt");

        assertEquals("error.repository.none", lastOutcome().messageKey());
        assertTrue(files.isEmpty());
    }

    @Test
    void touchFailsOnADuplicateFile() {
        backend.createRepository();
        model.executeCommand("touch file1.txt");
        files.clear();

        model.executeCommand("touch file1.txt");

        assertEquals("error.file.duplicate", lastOutcome().messageKey());
        assertEquals(List.of("file1.txt"), lastOutcome().parameters());
        assertTrue(files.isEmpty());
    }

    @Test
    void rmRemovesTheFilesAndPublishesTheRemainingOnes() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt", "c.txt"));

        model.executeCommand("rm a.txt c.txt");

        assertTrue(lastOutcome().success());
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("b.txt"),
                List.of(new PendingFile("b.txt", PendingChange.NEW)))), files);
    }

    @Test
    void rmOfACommittedFilePublishesRemovedPendingFile() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));
        backend.commit("first", List.of("a.txt", "b.txt"));
        files.clear();

        model.executeCommand("rm a.txt");

        assertTrue(lastOutcome().success());
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("b.txt"),
                List.of(new PendingFile("a.txt", PendingChange.REMOVED)))), files);
    }

    @Test
    void rmWithAnUnknownFileRemovesNothing() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        model.executeCommand("rm a.txt missing.txt");

        assertEquals("error.file.unknown", lastOutcome().messageKey());
        assertEquals(List.of("missing.txt"), lastOutcome().parameters());
        assertTrue(files.isEmpty());
    }

    @Test
    void rmFailsWhenNoRepositoryIsActive() {
        model.executeCommand("rm a.txt");

        assertEquals("error.repository.none", lastOutcome().messageKey());
    }

    @Test
    void rmWithoutFilesPublishesTheUsage() {
        model.executeCommand("rm");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("rm FILE..."), lastOutcome().parameters());
    }

    @Test
    void rmWithAnOptionPublishesTheUsageAndRemovesNothing() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        model.executeCommand("rm -f a.txt");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("rm FILE..."), lastOutcome().parameters());
        assertTrue(files.isEmpty());
    }

    @Test
    void aSuccessfulRmHasNoOutput() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        model.executeCommand("rm a.txt");

        assertFalse(last(commands).result().hasOutput());
    }

    @Test
    void anUnknownCommandPublishesANotFoundError() {
        model.executeCommand("foo a.txt");

        assertEquals("error.command.unknown", lastOutcome().messageKey());
        assertEquals(List.of("foo"), lastOutcome().parameters());
    }

    @Test
    void aWrongSyntaxPublishesTheUsage() {
        model.executeCommand("touch");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("touch FILE..."), lastOutcome().parameters());
    }

    @Test
    void aBlankLinePublishesNothing() {
        model.executeCommand("   ");

        assertTrue(commands.isEmpty());
        assertTrue(files.isEmpty());
    }

    @Test
    void helpPublishesItsOutput() {
        model.executeCommand("help");

        CommandResult result = last(commands).result();
        assertTrue(result.outcome().success());
        assertEquals(List.of("branch -l | -s | -d BRANCH", "checkout [-b] BRANCH", "clear", "commit -m \"message\" FILE...", "help", "ls [-l] FILE...", "merge BRANCH", "rm FILE...", "touch FILE..."), result.output());
    }

    @Test
    void checkoutPublishesRepositoryChangedEventWhenSuccessful() {
        backend.createRepository();
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        model.executeCommand("checkout -b dev");

        assertTrue(lastOutcome().success());
        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "dev")), repositories);
    }

    @Test
    void checkoutOfAnExistingBranchPublishesRepositoryChangedEventWhenSuccessful() {
        backend.createRepository();
        model.executeCommand("checkout -b dev");
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        model.executeCommand("checkout main");

        assertTrue(lastOutcome().success());
        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "main")), repositories);
    }

    @Test
    void clearAsksToClearTheOutputArea() {
        model.executeCommand("clear");

        CommandResult result = last(commands).result();
        assertTrue(result.clearOutput());
        assertFalse(result.hasOutput());
    }

    @Test
    void aCommandThatChangesNothingPublishesOnlyItsResult() {
        backend.createRepository();
        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);

        model.executeCommand("help");

        assertEquals(1, commands.size());
        assertTrue(files.isEmpty());
        assertTrue(repositories.isEmpty());
    }

    @Test
    void aCommandDoesNotPublishTheOutcomeOfAGuiAction() {
        backend.createRepository();
        List<OperationCompletedEvent> outcomes = record(events, OperationCompletedEvent.class);

        model.executeCommand("touch a.txt");

        assertTrue(outcomes.isEmpty());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new CommandModel(null, events));
        assertThrows(NullPointerException.class, () -> new CommandModel(mock(CommandOperations.class), null));
    }

    @Test
    void aSuccessfulCommitRefreshesTheFileStatus() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));

        model.executeCommand("commit -m \"first version\" a.txt b.txt");

        assertTrue(lastOutcome().success());
        assertEquals(List.of(new FilesChangedEvent(SOURCE, List.of("a.txt", "b.txt"), List.of())), files);
    }

    @Test
    void aRefusedCommitPublishesNoState() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));
        model.executeCommand("commit -m first a.txt");
        files.clear();

        model.executeCommand("commit -m second a.txt");

        assertTrue(lastOutcome().isError());
        assertTrue(files.isEmpty());
    }

    @Test
    void commitRefusesAnEmptyMessage() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        model.executeCommand("commit -m \"\" a.txt");

        assertEquals("error.commit.message.blank", lastOutcome().messageKey());
    }

    @Test
    void commitRefusesAnUnknownFile() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        model.executeCommand("commit -m first a.txt missing.txt");

        assertEquals("error.file.unknown", lastOutcome().messageKey());
        assertEquals(List.of("missing.txt"), lastOutcome().parameters());
    }

    @Test
    void commitRefusesAFileWithNothingToCommit() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));
        model.executeCommand("commit -m first a.txt");

        model.executeCommand("commit -m second a.txt");

        assertEquals("error.file.nothing.to.commit", lastOutcome().messageKey());
        assertEquals(List.of("a.txt"), lastOutcome().parameters());
    }

    @Test
    void aFileSavedAfterACommitCanBeCommittedAgain() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));
        model.executeCommand("commit -m first a.txt");
        backend.saveFileContent("a.txt", "changed");

        model.executeCommand("commit -m second a.txt");

        assertTrue(lastOutcome().success());
    }

    @Test
    void commitFailsWhenNoRepositoryIsActive() {
        model.executeCommand("commit -m first a.txt");

        assertEquals("error.repository.none", lastOutcome().messageKey());
    }

    @Test
    void commitWithoutTheMessageShowsTheUsage() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));

        model.executeCommand("commit a.txt");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("commit -m \"message\" FILE..."), lastOutcome().parameters());
    }

    @Test
    void branchPrintsThePendingFilesOnePerLine() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));

        model.executeCommand("branch -s");

        assertTrue(lastOutcome().success());
        assertEquals(List.of("a.txt", "b.txt"), last(commands).result().output());
    }

    @Test
    void branchPrintsModifiedAndRemovedPendingFiles() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt", "b.txt"));
        backend.commit("first", List.of("a.txt", "b.txt"));
        backend.saveFileContent("a.txt", "new content");
        backend.removeFiles(List.of("b.txt"));

        model.executeCommand("branch -s");

        assertTrue(lastOutcome().success());
        assertEquals(List.of("a.txt", "b.txt"), last(commands).result().output());
    }

    @Test
    void branchWithNothingPendingProducesEmptyOutput() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));
        backend.commit("first", List.of("a.txt"));

        model.executeCommand("branch -s");

        assertTrue(lastOutcome().success());
        assertTrue(last(commands).result().output().isEmpty());
    }

    @Test
    void branchFailsWhenNoRepositoryIsActive() {
        model.executeCommand("branch -s");

        assertEquals("error.repository.none", lastOutcome().messageKey());
    }

    @Test
    void branchWithoutOptionsShowsTheUsage() {
        model.executeCommand("branch");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("branch -l | -s | -d BRANCH"), lastOutcome().parameters());
    }

    @Test
    void branchWithExtraArgumentsShowsTheUsage() {
        model.executeCommand("branch -s extra");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("branch -l | -s | -d BRANCH"), lastOutcome().parameters());
    }

    @Test
    void branchListPrintsTheMainBranchOfANewRepositoryAsCurrent() {
        backend.createRepository();

        model.executeCommand("branch -l");

        assertTrue(lastOutcome().success());
        assertEquals(List.of("* main"), last(commands).result().output());
    }

    @Test
    void branchListFailsWhenNoRepositoryIsActive() {
        model.executeCommand("branch -l");

        assertEquals("error.repository.none", lastOutcome().messageKey());
    }

    @Test
    void branchWithBothOptionsShowsTheUsage() {
        backend.createRepository();

        model.executeCommand("branch -l -s");

        assertEquals("error.command.usage", lastOutcome().messageKey());
        assertEquals(List.of("branch -l | -s | -d BRANCH"), lastOutcome().parameters());
    }


    @Test
    void theSynopsesAreTheLinesPrintedByHelpAndNoCommandIsExecuted() {
        List<String> synopses = model.commandSynopses();

        assertTrue(synopses.contains("touch FILE..."));
        assertTrue(commands.isEmpty());
        model.executeCommand("help");
        assertEquals(last(commands).result().output(), synopses);
    }

    @Test
    void mergePublishesRepositoryChangedEventWhenSuccessful() {
        backend.createRepository();
        backend.addFiles(List.of("a.txt"));
        backend.commit("init", List.of("a.txt"));
        model.executeCommand("checkout -b dev");
        backend.addFiles(List.of("b.txt"));
        backend.commit("second", List.of("b.txt"));
        model.executeCommand("checkout main");

        List<RepositoryChangedEvent> repositories = record(events, RepositoryChangedEvent.class);
        model.executeCommand("merge dev");

        assertTrue(lastOutcome().success());
        assertEquals(CommandResult.SUCCESS_KEY, lastOutcome().messageKey());
        assertEquals(List.of(new RepositoryChangedEvent(SOURCE, true, "main")), repositories);
    }

    @Test
    void mergeShowsUsageOnWrongSyntax() {
        backend.createRepository();

        for (String line : new String[]{"merge", "merge dev extra"}) {
            model.executeCommand(line);
            assertEquals("error.command.usage", lastOutcome().messageKey());
            assertEquals(List.of("merge BRANCH"), lastOutcome().parameters());
        }
    }
}
