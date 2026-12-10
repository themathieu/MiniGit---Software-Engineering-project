package ch.supsi.minigit.backend.dataaccess.filesystem;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.RepositoryStoreContractTest;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.backend.dataaccess.format.JsonRepositoryFormat;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocumentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// the contract of every store plus what is specific to files
class FileSystemRepositoryStoreTest extends RepositoryStoreContractTest {

    private static final Instant T0 = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-12-02T10:00:00Z");

    @TempDir
    Path directory;

    private static Repository repositoryWithHistory() throws DomainException {
        Repository repository = new Repository();
        Branch main = repository.getCurrentBranch();
        main.addFile(TextFile.restore("a.txt", "text", null, T0, null, false, null));
        main.addFile(TextFile.restore("old.txt", "removed", null, T0, null, false, null));
        main.commit("first", List.of("a.txt", "old.txt"), T1);
        main.removeFile("old.txt");
        main.commit("remove old", List.of("old.txt"), T1.plusSeconds(10));

        Branch dev = repository.createBranch("dev");
        dev.findFile("a.txt").orElseThrow().setContent("edited on dev");
        dev.addFile(TextFile.restore("b.txt", "new", null, T1, null, false, null));
        return repository;
    }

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
    void loadRestoresBranchesCommitsAndFiles() throws DomainException {
        RepositoryStore store = createStore();
        Repository repository = repositoryWithHistory();
        store.save(repository, "project.json");

        Repository loaded = store.load("project.json");

        assertEquals(RepositoryDocumentMapper.toDocument(repository), RepositoryDocumentMapper.toDocument(loaded));
        assertEquals("dev", loaded.getCurrentBranch().getName());
        assertEquals(2, loaded.getBranches().size());
        assertEquals(2, loaded.getBranches().getFirst().getHistory().size());
        assertEquals("edited on dev", loaded.getCurrentBranch().findFile("a.txt").orElseThrow().getContent());
        assertEquals("new", loaded.getCurrentBranch().findFile("b.txt").orElseThrow().getContent());
    }

    @Test
    void anAbsoluteLocationIsUsedAsItIs(@TempDir Path elsewhere) throws DomainException {
        String location = elsewhere.resolve("project.json").toString();
        String missingLocation = elsewhere.resolve("missing.json").toString();
        RepositoryStore store = createStore();
        Repository repository = repositoryWithHistory();

        store.save(repository, location);

        assertTrue(Files.isRegularFile(elsewhere.resolve("project.json")));
        assertTrue(store.exists(location));
        assertFalse(Files.exists(directory.resolve("project.json")));
        assertEquals(RepositoryDocumentMapper.toDocument(repository),
                RepositoryDocumentMapper.toDocument(store.load(location)));

        DomainException e = assertThrows(DomainException.class, () -> store.load(missingLocation));
        assertEquals(RepositoryStore.NOT_FOUND_KEY, e.getMessageKey());
        assertEquals(List.of(missingLocation), e.getParameters());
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
        assertInstanceOf(IOException.class, e.getCause());
    }

    @Test
    void loadFailsWhenTheFileIsNotARepository() throws IOException {
        Files.writeString(directory.resolve("notes.txt"), "not a repository", StandardCharsets.UTF_8);

        DomainException e = assertThrows(DomainException.class, () -> createStore().load("notes.txt"));

        assertEquals(RepositoryDocument.INVALID_KEY, e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
    }

    @Test
    void loadFailsWhenTheFileIsCorrupted() throws Exception {
        RepositoryStore store = createStore();
        String valid = new JsonRepositoryFormat().toJson(repositoryWithHistory());

        Files.writeString(directory.resolve("empty.json"), "", StandardCharsets.UTF_8);
        Files.writeString(directory.resolve("truncated.json"), valid.substring(0, valid.length() / 2), StandardCharsets.UTF_8);
        Files.writeString(directory.resolve("bad-branch.json"),
                "{\"formatVersion\":1,\"currentBranch\":\"ghost\",\"branches\":[]}", StandardCharsets.UTF_8);

        for (String name : List.of("empty.json", "truncated.json", "bad-branch.json")) {
            DomainException e = assertThrows(DomainException.class, () -> store.load(name));
            assertEquals(RepositoryDocument.INVALID_KEY, e.getMessageKey());
            assertEquals(List.of(), e.getParameters());
        }
    }

    @Test
    void loadFailsWhenTheFileHasInvalidUtf8Bytes() throws IOException {
        Files.write(directory.resolve("corrupted.bin"), new byte[]{(byte) 0xFF, (byte) 0xFE, 0x00});

        DomainException e = assertThrows(DomainException.class, () -> createStore().load("corrupted.bin"));

        assertEquals(RepositoryStore.STORE_FAILED_KEY, e.getMessageKey());
        assertEquals(List.of("corrupted.bin"), e.getParameters());
        assertInstanceOf(IOException.class, e.getCause());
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
            assertInstanceOf(InvalidPathException.class, e.getCause());
        }
        assertThrows(NullPointerException.class, () -> store.load(null));
    }

    @Test
    void checkAvailableCreatesTheMissingFolder() throws DomainException {
        Path base = directory.resolve("home/.minigit/repositories");

        new FileSystemRepositoryStore(base, new JsonRepositoryFormat()).checkAvailable();

        assertTrue(Files.isDirectory(base));
    }

    @Test
    void aFolderThatCannotBeCreatedIsUnavailable() throws IOException {
        Path file = Files.writeString(directory.resolve("not-a-folder"), "text", StandardCharsets.UTF_8);
        Path base = file.resolve("repositories");
        RepositoryStore store = new FileSystemRepositoryStore(base, new JsonRepositoryFormat());

        DomainException e = assertThrows(DomainException.class, store::checkAvailable);

        assertEquals(FileSystemRepositoryStore.UNAVAILABLE_KEY, e.getMessageKey());
        assertEquals(List.of(base.toString()), e.getParameters());
        assertInstanceOf(IOException.class, e.getCause());
    }

    @Test
    void aReadOnlyFolderIsUnavailable() throws IOException {
        Path base = Files.createDirectory(directory.resolve("read-only"));
        // root, as in some CI containers, may write anyway: then there is nothing to check
        assumeTrue(base.toFile().setWritable(false) && !Files.isWritable(base));
        RepositoryStore store = new FileSystemRepositoryStore(base, new JsonRepositoryFormat());

        try {
            DomainException e = assertThrows(DomainException.class, store::checkAvailable);

            assertEquals(FileSystemRepositoryStore.UNAVAILABLE_KEY, e.getMessageKey());
            assertEquals(List.of(base.toString()), e.getParameters());
        } finally {
            base.toFile().setWritable(true);
        }
    }

    @Test
    void constructorRefusesNullArguments() {
        assertThrows(NullPointerException.class, () -> new FileSystemRepositoryStore(null, new JsonRepositoryFormat()));
        assertThrows(NullPointerException.class, () -> new FileSystemRepositoryStore(directory, null));
    }
}