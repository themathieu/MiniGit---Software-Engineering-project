package ch.supsi.minigit.backend.dataaccess.db.entity;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocumentMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryEntityMapperTest {

    private static final Instant T0 = Instant.parse("2026-11-01T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-11-02T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-11-03T10:00:00Z");

    private static final FileEmbeddable FILE = new FileEmbeddable("a.txt", "text", "saved", T1, T0, false, null);
    private static final CommitEntity COMMIT = new CommitEntity("id-1", "first", T0, List.of(FILE));

    // a repository with every kind of data: committed, new and removed files, two branches sharing a commit
    static Repository sampleRepository() throws DomainException {
        Repository repository = new Repository();
        Branch main = repository.getCurrentBranch();
        main.addFile(TextFile.restore("a.txt", "text", null, T0, null, false, null));
        main.commit("first", List.of("a.txt"), T1);
        repository.createBranch("dev");
        repository.getCurrentBranch().addFile(TextFile.restore("b.txt", "new", null, T1, null, false, null));
        repository.getCurrentBranch().addFile(TextFile.restore("gone.txt", "x", "x", T0, T0, true, T2));
        return repository;
    }

    private static RepositoryEntity entityOf(String current, BranchEntity... branches) {
        return new RepositoryEntity("project", current, List.of(branches));
    }

    private static BranchEntity main(List<FileEmbeddable> files, List<CommitEntity> commits) {
        return new BranchEntity("main", files, commits);
    }

    private static DomainException refusal(RepositoryEntity entity) {
        return assertThrows(DomainException.class, () -> RepositoryEntityMapper.toRepository(entity));
    }

    @Test
    void toEntityKeepsTheCurrentBranchAndTheBranchesInCreationOrder() throws DomainException {
        RepositoryEntity entity = RepositoryEntityMapper.toEntity(sampleRepository(), "project");

        assertEquals("dev", entity.getCurrentBranch());
        assertEquals(List.of("main", "dev"), entity.getBranches().stream().map(BranchEntity::getName).toList());
    }

    @Test
    void toEntityKeepsEveryFieldOfAFileTheRemovedOnesToo() throws DomainException {
        BranchEntity dev = RepositoryEntityMapper.toEntity(sampleRepository(), "project").getBranches().get(1);

        assertEquals(List.of("a.txt", "b.txt", "gone.txt"), dev.getFiles().stream().map(FileEmbeddable::getName).toList());
        FileEmbeddable gone = dev.getFiles().get(2);
        assertEquals("x", gone.getContent());
        assertEquals("x", gone.getCommittedContent());
        assertEquals(T0, gone.getLastModified());
        assertEquals(T0, gone.getLastCommitDate());
        assertTrue(gone.isDeleted());
        assertEquals(T2, gone.getDeletionDate());
    }

    @Test
    void toEntityLeavesTheAbsentOptionalValuesNull() throws DomainException {
        FileEmbeddable newFile = RepositoryEntityMapper.toEntity(sampleRepository(), "project")
                .getBranches().get(1).getFiles().get(1);

        assertNull(newFile.getCommittedContent());
        assertNull(newFile.getLastCommitDate());
        assertNull(newFile.getDeletionDate());
    }

    @Test
    void toEntityKeepsTheHistoryWithTheSnapshotOfTheFiles() throws DomainException {
        Repository repository = sampleRepository();

        CommitEntity commit = RepositoryEntityMapper.toEntity(repository, "project").getBranches().getFirst().getCommits().getFirst();

        assertEquals(repository.getBranches().getFirst().getHistory().getFirst().getId(), commit.getCommitId());
        assertEquals("first", commit.getMessage());
        assertEquals(T1, commit.getTimestamp());
        assertEquals("text", commit.getFiles().getFirst().getCommittedContent());
    }

    @Test
    void toEntityNeedsARepositoryAndALabel() throws DomainException {
        Repository repository = new Repository();

        assertThrows(NullPointerException.class, () -> RepositoryEntityMapper.toEntity(null, "project"));
        assertThrows(NullPointerException.class, () -> RepositoryEntityMapper.toEntity(repository, null));
    }

    @Test
    void toRepositoryGivesBackTheSameRepository() throws DomainException {
        Repository repository = sampleRepository();

        Repository restored = RepositoryEntityMapper.toRepository(RepositoryEntityMapper.toEntity(repository, "project"));

        // the JSON document lists every field of the repository: equal documents, equal repositories
        assertEquals(RepositoryDocumentMapper.toDocument(repository), RepositoryDocumentMapper.toDocument(restored));
    }

    @Test
    void toRepositoryRebuildsTheBranchesTheCurrentOneTheFilesAndTheCommits() throws DomainException {
        RepositoryEntity entity = entityOf("dev", main(List.of(FILE), List.of(COMMIT)),
                new BranchEntity("dev", List.of(), List.of()));

        Repository repository = RepositoryEntityMapper.toRepository(entity);

        assertEquals(List.of(new Branch("main"), new Branch("dev")), repository.getBranches());
        assertEquals("dev", repository.getCurrentBranch().getName());
        Branch main = repository.getBranches().getFirst();
        assertEquals("saved", main.findFile("a.txt").orElseThrow().getCommittedContent().orElseThrow());
        assertEquals("id-1", main.getHistory().getFirst().getId());
        assertEquals("a.txt", main.getHistory().getFirst().getFiles().getFirst().getName());
    }

    @Test
    void toRepositoryRefusesMissingValues() {
        RepositoryEntity[] entities = {
                null,
                entityOf(null, main(List.of(), List.of())),
                new RepositoryEntity("project", "main", null),
                entityOf("main", main(null, List.of())),
                entityOf("main", main(List.of(), null)),
                entityOf("main", main(List.of(), List.of(new CommitEntity("id-1", "first", null, List.of())))),
                entityOf("main", main(List.of(), List.of(new CommitEntity("id-1", "first", T0, null))))
        };

        for (int i = 0; i < entities.length; i++) {
            assertEquals(RepositoryStore.INVALID_KEY, refusal(entities[i]).getMessageKey(), "case " + i);
        }
    }

    @Test
    void toRepositoryRefusesACommitWithoutIdOrMessage() {
        CommitEntity[] commits = {
                new CommitEntity(null, "first", T0, List.of()),
                new CommitEntity(" ", "first", T0, List.of()),
                new CommitEntity("id-1", null, T0, List.of()),
                new CommitEntity("id-1", "", T0, List.of())
        };

        for (CommitEntity commit : commits) {
            DomainException e = refusal(entityOf("main", main(List.of(), List.of(commit))));

            assertEquals(RepositoryStore.INVALID_KEY, e.getMessageKey());
        }
    }

    @Test
    void toRepositoryRefusesAFileThatCannotExist() {
        FileEmbeddable deletedButNeverCommitted = new FileEmbeddable("a.txt", "text", null, T0, null, true, null);

        DomainException e = refusal(entityOf("main", main(List.of(deletedButNeverCommitted), List.of())));

        assertEquals(RepositoryStore.INVALID_KEY, e.getMessageKey());
        DomainException cause = assertInstanceOf(DomainException.class, e.getCause());
        assertEquals(TextFile.INVALID_STATE_KEY, cause.getMessageKey());
        assertEquals(List.of("a.txt"), cause.getParameters());
    }

    @Test
    void toRepositoryRefusesAnUnknownCurrentBranch() {
        DomainException e = refusal(entityOf("dev", main(List.of(), List.of())));

        assertEquals(RepositoryStore.INVALID_KEY, e.getMessageKey());
        DomainException cause = assertInstanceOf(DomainException.class, e.getCause());
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, cause.getMessageKey());
        assertEquals(List.of("dev"), cause.getParameters());
    }
}
