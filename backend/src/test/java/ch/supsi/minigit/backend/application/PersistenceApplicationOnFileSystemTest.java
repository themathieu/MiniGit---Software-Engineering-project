package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultPersistenceService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.dataaccess.filesystem.FileSystemRepositoryStore;
import ch.supsi.minigit.backend.dataaccess.format.JsonRepositoryFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// the facade on the real services and the real filesystem store, in a temporary folder: no mocks
class PersistenceApplicationOnFileSystemTest {

    @TempDir
    Path directory;

    private final RepositoryService repositories = new DefaultRepositoryService();

    private PersistenceApplication application(RepositoryStore store) {
        return new PersistenceApplicationImpl(repositories, new DefaultPersistenceService(repositories, store));
    }

    private RepositoryStore fileStore() {
        return new FileSystemRepositoryStore(directory, new JsonRepositoryFormat());
    }

    @Test
    void saveAsWritesTheFileAndSaveWritesItAgainWithTheLatestChanges() throws DomainException {
        RepositoryStore store = fileStore();
        PersistenceApplication application = application(store);
        repositories.createRepository();

        assertEquals(OperationOutcome.success("repository.saved", "project.json"), application.saveRepositoryAs("project.json"));
        new DefaultFileService(repositories).addFiles(List.of("a.txt"));
        assertEquals(OperationOutcome.success("repository.saved", "project.json"), application.saveRepository());

        assertTrue(Files.isRegularFile(directory.resolve("project.json")));
        assertTrue(store.load("project.json").getCurrentBranch().containsFile("a.txt"));
    }

    @Test
    void saveAsNeverOverwritesAnExistingFile() throws DomainException, IOException {
        Files.writeString(directory.resolve("project.json"), "someone else's file");
        repositories.createRepository();

        OperationOutcome outcome = application(fileStore()).saveRepositoryAs("project.json");

        assertEquals(OperationOutcome.error("error.repository.exists", "project.json"), outcome);
        assertEquals("someone else's file", Files.readString(directory.resolve("project.json")));
    }

    @Test
    void aFileThatCannotBeWrittenIsReportedAndNotRemembered() throws DomainException, IOException {
        Files.createDirectory(directory.resolve("folder"));
        repositories.createRepository();
        PersistenceApplication application = application(fileStore());

        OperationOutcome outcome = application.saveRepositoryAs("folder");

        assertEquals(OperationOutcome.error("error.repository.store", "folder"), outcome);
        assertTrue(application.currentRepositoryLocation().isEmpty());
    }
}