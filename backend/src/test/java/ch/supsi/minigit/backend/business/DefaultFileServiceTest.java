package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class DefaultFileServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-21T09:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private static RepositoryService repositoryWithMain() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        repositories.createRepository();
        return repositories;
    }

    private static List<String> fileNames(RepositoryService repositories) throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch().getFiles().stream()
                .map(TextFile::getName)
                .toList();
    }

    private static TextFile file(RepositoryService repositories, String name) throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch().findFile(name).orElseThrow();
    }

    private static List<String> names(List<TextFile> files) {
        return files.stream().map(TextFile::getName).toList();
    }

    @Test
    void addFilesRejectsTheOperationWhenNoRepositoryIsActive() {
        FileService service = new DefaultFileService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.addFiles(List.of("README.md")));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void addFilesAddsAnEmptyNewFileToTheCurrentBranch() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        service.addFiles(List.of("README.md"));

        TextFile file = repositories.requireCurrentRepository().getCurrentBranch().findFile("README.md").orElseThrow();
        assertEquals("", file.getContent());
        assertEquals(FileState.NEW, file.getState());
        assertEquals(NOW, file.getLastModified());
    }

    @Test
    void addFilesAddsSeveralFilesInTheGivenOrder() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        service.addFiles(List.of("b.txt", "a.txt"));
        service.addFiles(List.of("c.txt"));

        assertEquals(List.of("b.txt", "a.txt", "c.txt"), fileNames(repositories));
    }

    @Test
    void addFilesRejectsAnInvalidNameAndAddsNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        DomainException e = assertThrows(DomainException.class,
                () -> service.addFiles(List.of("ok.txt", "bad/name", "other.txt")));

        assertEquals("error.name.invalid", e.getMessageKey());
        assertEquals(List.of("bad/name"), e.getParameters());
        assertEquals(List.of(), fileNames(repositories));
    }

    @Test
    void addFilesRejectsANameAlreadyInTheBranchAndAddsNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("README.md"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.addFiles(List.of("new.txt", "README.md")));

        assertEquals(Branch.DUPLICATE_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("README.md"), e.getParameters());
        assertEquals(List.of("README.md"), fileNames(repositories));
    }

    @Test
    void addFilesRejectsTheSameNameTwiceInOneCallAndAddsNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        DomainException e = assertThrows(DomainException.class,
                () -> service.addFiles(List.of("a.txt", "a.txt")));

        assertEquals(Branch.DUPLICATE_FILE_KEY, e.getMessageKey());
        assertEquals(List.of(), fileNames(repositories));
    }

    @Test
    void addFilesWithAnEmptyListChangesNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        service.addFiles(List.of());

        assertEquals(List.of(), fileNames(repositories));
    }

    @Test
    void removeFilesRejectsTheOperationWhenNoRepositoryIsActive() {
        FileService service = new DefaultFileService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class,
                () -> service.removeFiles(List.of("README.md")));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void removeFilesRemovesSeveralFilesFromTheCurrentBranch() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt", "b.txt", "c.txt"));

        service.removeFiles(List.of("a.txt", "c.txt"));

        assertEquals(List.of("b.txt"), fileNames(repositories));
    }

    @Test
    void removeFilesRejectsAnUnknownFileAndRemovesNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt", "b.txt"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.removeFiles(List.of("a.txt", "missing.txt")));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
        assertEquals(List.of("a.txt", "b.txt"), fileNames(repositories));
    }

    @Test
    void removeFilesWithAnEmptyListChangesNothing() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        service.removeFiles(List.of());

        assertEquals(List.of("a.txt"), fileNames(repositories));
    }

    @Test
    void listFilesRejectsTheOperationWhenNoRepositoryIsActive() {
        FileService service = new DefaultFileService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, service::listFiles);

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void listFilesOfAnEmptyBranchIsEmpty() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        assertEquals(List.of(), service.listFiles());
    }

    @Test
    void listFilesReturnsAllTheFilesInTheOrderOfTheWorkingSet() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("b.txt", "a.txt", "c.txt"));

        assertEquals(List.of("b.txt", "a.txt", "c.txt"), names(service.listFiles()));
    }

    @Test
    void listFilesExposesTheStateOfEachFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("new.txt", "modified.txt", "unchanged.txt"));
        file(repositories, "modified.txt").markCommitted(NOW);
        file(repositories, "modified.txt").setContent("changed");
        file(repositories, "unchanged.txt").markCommitted(NOW);

        List<FileState> states = service.listFiles().stream().map(TextFile::getState).toList();

        assertEquals(List.of(FileState.NEW, FileState.MODIFIED, FileState.UNCHANGED), states);
    }

    @Test
    void listFilesFiltersByNameKeepingTheOrderOfTheWorkingSet() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt", "b.txt", "c.txt"));

        List<TextFile> files = service.listFiles(List.of("c.txt", "a.txt"));

        assertEquals(List.of("a.txt", "c.txt"), names(files));
    }

    @Test
    void aNameRequestedTwiceIsListedOnce() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt", "b.txt"));

        assertEquals(List.of("a.txt"), names(service.listFiles(List.of("a.txt", "a.txt"))));
    }

    @Test
    void listFilesRejectsAnUnknownFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class,
                () -> service.listFiles(List.of("a.txt", "missing.txt")));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
    }

    @Test
    void theReturnedListIsASnapshotThatCannotBeModified() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        List<TextFile> files = service.listFiles();
        service.addFiles(List.of("b.txt"));

        assertEquals(List.of("a.txt"), names(files));
        assertThrows(UnsupportedOperationException.class, () -> files.add(file(repositories, "b.txt")));
    }

    @Test
    void readFileRejectsTheOperationWhenNoRepositoryIsActive() {
        FileService service = new DefaultFileService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.readFile("a.txt"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void readFileReturnsAnEmptyContentForANewFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        assertEquals("", service.readFile("a.txt"));
    }

    @Test
    void readFileReturnsTheSavedContent() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt", "b.txt"));
        file(repositories, "a.txt").setContent("hello");

        assertEquals("hello", service.readFile("a.txt"));
        assertEquals("", service.readFile("b.txt"));
    }

    @Test
    void readFileReturnsTheSavedContentNotTheCommittedOne() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));
        TextFile file = file(repositories, "a.txt");
        file.setContent("committed");
        file.markCommitted(NOW);
        file.setContent("saved");

        assertEquals("saved", service.readFile("a.txt"));
    }

    @Test
    void readFileRejectsAnUnknownFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.readFile("missing.txt"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
    }

    @Test
    void readFileRejectsARemovedFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));
        service.removeFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.readFile("a.txt"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
    }

    @Test
    void readFileRejectsANullName() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        assertThrows(NullPointerException.class, () -> service.readFile(null));
    }

    @Test
    void saveFileRejectsTheOperationWhenNoRepositoryIsActive() {
        FileService service = new DefaultFileService(new DefaultRepositoryService());

        DomainException e = assertThrows(DomainException.class, () -> service.saveFile("a.txt", "content"));

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, e.getMessageKey());
    }

    @Test
    void saveFileRejectsANullName() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        assertThrows(NullPointerException.class, () -> service.saveFile(null, "content"));
    }

    @Test
    void saveFileRejectsANullContent() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        assertThrows(NullPointerException.class, () -> service.saveFile("a.txt", null));
    }

    @Test
    void saveFileRejectsAnUnknownFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.saveFile("missing.txt", "content"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("missing.txt"), e.getParameters());
    }

    @Test
    void saveFileRejectsARemovedFile() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));
        service.removeFiles(List.of("a.txt"));

        DomainException e = assertThrows(DomainException.class, () -> service.saveFile("a.txt", "content"));

        assertEquals(Branch.UNKNOWN_FILE_KEY, e.getMessageKey());
        assertEquals(List.of("a.txt"), e.getParameters());
    }

    @Test
    void saveFileUpdatesTheWholeContent() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));

        service.saveFile("a.txt", "first version");
        assertEquals("first version", service.readFile("a.txt"));

        service.saveFile("a.txt", "second completely new version");
        assertEquals("second completely new version", service.readFile("a.txt"));
    }

    @Test
    void saveFilePreservesTheCommittedVersionAndMarksTheFileAsModified() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));
        TextFile file = file(repositories, "a.txt");
        file.setContent("initial content");
        file.markCommitted(NOW);

        assertEquals(Optional.of("initial content"), file.getCommittedContent());
        assertEquals(FileState.UNCHANGED, file.getState());

        service.saveFile("a.txt", "modified content");

        assertEquals("modified content", file.getContent());
        assertEquals(Optional.of("initial content"), file.getCommittedContent());
        assertEquals(FileState.MODIFIED, file.getState());
    }

    @Test
    void saveFileUpdatesTheModificationDate() throws DomainException {
        AtomicReference<Instant> currentInstant = new AtomicReference<>(Instant.parse("2026-10-21T09:00:00Z"));
        Clock clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return currentInstant.get();
            }
        };

        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, clock);
        service.addFiles(List.of("a.txt"));

        assertEquals(Instant.parse("2026-10-21T09:00:00Z"), file(repositories, "a.txt").getLastModified());

        Instant later = Instant.parse("2026-10-21T10:30:00Z");
        currentInstant.set(later);

        service.saveFile("a.txt", "updated content");

        assertEquals("updated content", service.readFile("a.txt"));
        assertEquals(later, file(repositories, "a.txt").getLastModified());
    }

    @Test
    void changingTheFilesLeavesUnsavedChanges() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);

        repositories.markSaved();
        service.addFiles(List.of("a.txt"));
        assertTrue(repositories.hasUnsavedChanges());

        repositories.markSaved();
        service.saveFile("a.txt", "hello");
        assertTrue(repositories.hasUnsavedChanges());

        repositories.markSaved();
        service.removeFiles(List.of("a.txt"));
        assertTrue(repositories.hasUnsavedChanges());
    }

    @Test
    void readingOrARejectedChangeLeavesTheRepositorySaved() throws DomainException {
        RepositoryService repositories = repositoryWithMain();
        FileService service = new DefaultFileService(repositories, CLOCK);
        service.addFiles(List.of("a.txt"));
        repositories.markSaved();

        service.listFiles(List.of());
        service.readFile("a.txt");
        assertThrows(DomainException.class, () -> service.addFiles(List.of("a.txt")));

        assertFalse(repositories.hasUnsavedChanges());
    }
}
