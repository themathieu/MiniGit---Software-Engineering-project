package ch.supsi.minigit.backend.dataaccess.db;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.RepositoryStoreContractTest;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocumentMapper;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// the contract of every store, on the in-memory H2 database of the test persistence unit, plus what is specific to a database
class DatabaseRepositoryStoreTest extends RepositoryStoreContractTest {

    private static final Instant T0 = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-12-02T10:00:00Z");

    private final List<JpaManager> managers = new ArrayList<>();

    @Override
    protected RepositoryStore createStore() {
        JpaManager jpa = new JpaManager("minigit-test-pu");
        managers.add(jpa);
        return new DatabaseRepositoryStore(jpa);
    }

    @AfterEach
    void closeTheDatabase() {
        managers.forEach(JpaManager::close);
    }

    // a repository with every kind of data
    private static Repository repositoryWithHistory() throws DomainException {
        Repository repository = new Repository();
        Branch main = repository.getCurrentBranch();
        main.addFile(TextFile.restore("a.txt", "text", null, T0, null, false, null));
        main.commit("first", List.of("a.txt"), T1);
        repository.createBranch("dev");
        repository.getCurrentBranch().addFile(TextFile.restore("b.txt", "new", null, T1, null, false, null));
        return repository;
    }

    private static void assertSameRepository(Repository expected, Repository actual) {
        // the JSON document lists every field of the repository: equal documents, equal repositories
        assertEquals(RepositoryDocumentMapper.toDocument(expected), RepositoryDocumentMapper.toDocument(actual));
    }

    @Test
    void loadGivesBackTheFilesAndTheHistoryToo() throws DomainException {
        RepositoryStore store = createStore();
        Repository repository = repositoryWithHistory();

        store.save(repository, "project");

        assertSameRepository(repository, store.load("project"));
    }

    @Test
    void saveReplacesTheBranchesTheCommitsAndTheFilesOfTheOldRepository() throws DomainException {
        RepositoryStore store = createStore();
        store.save(repositoryWithHistory(), "project");
        Repository replacement = new Repository();

        store.save(replacement, "project");

        assertSameRepository(replacement, store.load("project"));
    }

    @Test
    void aSaveRefusedByTheDatabaseIsAStoreError() throws DomainException {
        RepositoryStore store = createStore();
        String tooLong = "x".repeat(256); // the label column holds 255 characters

        DomainException e = assertThrows(DomainException.class, () -> store.save(new Repository(), tooLong));

        assertEquals(RepositoryStore.STORE_FAILED_KEY, e.getMessageKey());
        assertEquals(List.of(tooLong), e.getParameters());
        assertInstanceOf(PersistenceException.class, e.getCause());
        assertFalse(store.exists(tooLong));
    }

    @Test
    void aDatabaseThatCannotBeOpenedIsAStoreErrorForEveryOperation() throws DomainException {
        // an unknown unit stands for a database that is not running
        JpaManager unreachable = new JpaManager("no-such-pu");
        managers.add(unreachable);
        RepositoryStore store = new DatabaseRepositoryStore(unreachable);
        Repository repository = new Repository();

        DomainException[] errors = {
                assertThrows(DomainException.class, () -> store.save(repository, "project")),
                assertThrows(DomainException.class, () -> store.load("project")),
                assertThrows(DomainException.class, () -> store.exists("project"))
        };

        for (DomainException e : errors) {
            assertEquals(RepositoryStore.STORE_FAILED_KEY, e.getMessageKey());
            assertEquals(List.of("project"), e.getParameters());
            assertInstanceOf(PersistenceException.class, e.getCause());
        }
    }

    @Test
    void aDatabaseThatCannotBeOpenedIsUnavailable() {
        JpaManager unreachable = new JpaManager("no-such-pu");
        managers.add(unreachable);
        RepositoryStore store = new DatabaseRepositoryStore(unreachable);

        DomainException e = assertThrows(DomainException.class, store::checkAvailable);

        assertEquals(DatabaseRepositoryStore.UNAVAILABLE_KEY, e.getMessageKey());
        assertEquals(List.of(), e.getParameters());
        assertInstanceOf(PersistenceException.class, e.getCause());
    }

    @Test
    void theStoreNeedsAJpaManagerALabelAndARepository() throws DomainException {
        RepositoryStore store = createStore();
        Repository repository = new Repository();

        assertThrows(NullPointerException.class, () -> new DatabaseRepositoryStore(null));
        assertThrows(NullPointerException.class, () -> store.save(null, "project"));
        assertThrows(NullPointerException.class, () -> store.save(repository, null));
        assertThrows(NullPointerException.class, () -> store.load(null));
        assertThrows(NullPointerException.class, () -> store.exists(null));
    }
}