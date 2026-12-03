package ch.supsi.minigit.backend.dataaccess.filesystem;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.RepositoryStoreContractTest;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.dataaccess.format.JsonRepositoryFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// the contract of every store plus what is specific to files
class FileSystemRepositoryStoreTest extends RepositoryStoreContractTest {

    @TempDir
    Path directory;

    @Override
    protected RepositoryStore createStore() {
        return new FileSystemRepositoryStore(directory, new JsonRepositoryFormat());
    }

    @Test
    void saveWritesTheRepositoryAsJsonInTheFileAtTheLocation() throws DomainException, IOException {
        Repository repository = new Repository();
        repository.createBranch("dev");

        createStore().save(repository, "project.json");

        String json = Files.readString(directory.resolve("project.json"), StandardCharsets.UTF_8);
        assertEquals(repository.getBranches(), new JsonRepositoryFormat().fromJson(json).getBranches());
    }

    @Test
    void saveCreatesTheMissingFolders() throws DomainException {
        createStore().save(new Repository(), "work/minigit/project.json");

        assertTrue(Files.isRegularFile(directory.resolve("work/minigit/project.json")));
    }

    @Test
    void anAbsoluteLocationIsUsedAsItIs(@TempDir Path elsewhere) throws DomainException {
        String location = elsewhere.resolve("project.json").toString();
        RepositoryStore store = createStore();

        store.save(new Repository(), location);

        assertTrue(Files.isRegularFile(elsewhere.resolve("project.json")));
        assertTrue(store.exists(location));
        assertFalse(Files.exists(directory.resolve("project.json")));
    }

    @Test
    void aFolderIsNotARepository() throws DomainException, IOException {
        Files.createDirectory(directory.resolve("folder"));
        RepositoryStore store = createStore();

        assertFalse(store.exists("folder"));
        DomainException e = assertThrows(DomainException.class, () -> store.load("folder"));
        assertEquals(RepositoryStore.NOT_FOUND_KEY, e.getMessageKey());
        assertEquals(List.of("folder"), e.getParameters());
    }

    @Test
    void saveFailsWhenTheFileCannotBeWritten() throws IOException {
        Files.createDirectory(directory.resolve("folder"));

        DomainException e = assertThrows(DomainException.class,
                () -> createStore().save(new Repository(), "folder"));

        assertEquals(RepositoryStore.STORE_FAILED_KEY, e.getMessageKey());
        assertEquals(List.of("folder"), e.getParameters());
    }

    @Test
    void loadFailsWhenTheFileIsNotARepository() throws IOException {
        Files.writeString(directory.resolve("notes.txt"), "not a repository", StandardCharsets.UTF_8);

        DomainException e = assertThrows(DomainException.class, () -> createStore().load("notes.txt"));

        assertEquals("error.repository.format.invalid", e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
    }

    @Test
    void aLocationThatIsNotAValidPathIsRefused() {
        RepositoryStore store = createStore();
        String invalid = "pro\0ject.json";

        for (DomainException e : List.of(
                assertThrows(DomainException.class, () -> store.exists(invalid)),
                assertThrows(DomainException.class, () -> store.load(invalid)),
                assertThrows(DomainException.class, () -> store.save(new Repository(), invalid)))) {
            assertEquals(RepositoryStore.STORE_FAILED_KEY, e.getMessageKey());
            assertEquals(List.of(invalid), e.getParameters());
        }
    }

    @Test
    void constructorRefusesNullArguments() {
        assertThrows(NullPointerException.class, () -> new FileSystemRepositoryStore(null, new JsonRepositoryFormat()));
        assertThrows(NullPointerException.class, () -> new FileSystemRepositoryStore(directory, null));
    }
}