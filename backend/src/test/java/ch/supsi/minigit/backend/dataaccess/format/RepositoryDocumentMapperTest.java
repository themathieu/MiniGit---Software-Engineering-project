package ch.supsi.minigit.backend.dataaccess.format;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument.BranchDocument;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument.CommitDocument;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument.FileDocument;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryDocumentMapperTest {

    private static final Instant T0 = Instant.parse("2026-11-01T10:00:00Z");
    private static final Instant T1 = Instant.parse("2026-11-02T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-11-03T10:00:00Z");

    private static final FileDocument FILE = new FileDocument("a.txt", "text", "saved", T1, T0, false, null);
    private static final CommitDocument COMMIT = new CommitDocument("id-1", "first", T0, List.of(FILE));

    private static RepositoryDocument documentOf(String current, BranchDocument... branches) {
        return new RepositoryDocument(RepositoryDocument.CURRENT_VERSION, current, List.of(branches));
    }

    private static BranchDocument branch(String name, List<FileDocument> files, List<CommitDocument> commits) {
        return new BranchDocument(name, files, commits);
    }

    private static BranchDocument main() {
        return branch("main", List.of(), List.of());
    }

    private static DomainException refusal(RepositoryDocument document) {
        return assertThrows(DomainException.class, () -> RepositoryDocumentMapper.toRepository(document));
    }

    @Test
    void toDocumentOfANewRepositoryHasTheVersionMainAndNothingElse() throws DomainException {
        RepositoryDocument document = RepositoryDocumentMapper.toDocument(new Repository());

        assertEquals(RepositoryDocument.CURRENT_VERSION, document.formatVersion());
        assertEquals("main", document.currentBranch());
        assertEquals(List.of(main()), document.branches());
    }

    @Test
    void toDocumentKeepsTheFilesTheDeletedOnesAndTheCommitsOfEveryBranch() throws DomainException {
        Repository repository = new Repository();
        Branch main = repository.getCurrentBranch();
        main.addFile(TextFile.restore("a.txt", "text", "saved", T1, T0, false, null));
        main.addFile(TextFile.restore("gone.txt", "x", "x", T0, T0, true, T2));

        RepositoryDocument document = RepositoryDocumentMapper.toDocument(repository);

        assertEquals(List.of(FILE, new FileDocument("gone.txt", "x", "x", T0, T0, true, T2)),
                document.branches().getFirst().files());
    }

    @Test
    void toDocumentLeavesTheAbsentOptionalValuesNull() throws DomainException {
        Repository repository = new Repository();
        repository.getCurrentBranch().addFile(TextFile.restore("new.txt", "", null, T0, null, false, null));

        FileDocument file = RepositoryDocumentMapper.toDocument(repository).branches().getFirst().files().getFirst();

        assertNull(file.committedContent());
        assertNull(file.lastCommitDate());
        assertNull(file.deletionDate());
    }

    @Test
    void toDocumentNeedsARepository() {
        assertThrows(NullPointerException.class, () -> RepositoryDocumentMapper.toDocument(null));
    }

    @Test
    void toRepositoryRebuildsTheBranchesTheCurrentOneTheFilesAndTheCommits() throws DomainException {
        RepositoryDocument document = documentOf("dev",
                branch("main", List.of(FILE), List.of(COMMIT)),
                branch("dev", List.of(), List.of()));

        Repository repository = RepositoryDocumentMapper.toRepository(document);

        assertEquals(List.of(new Branch("main"), new Branch("dev")), repository.getBranches());
        assertEquals("dev", repository.getCurrentBranch().getName());
        Branch main = repository.getBranches().getFirst();
        assertEquals("saved", main.findFile("a.txt").orElseThrow().getCommittedContent().orElseThrow());
        assertEquals("id-1", main.getHistory().getFirst().getId());
        assertEquals(T0, main.getHistory().getFirst().getTimestamp());
        assertEquals("a.txt", main.getHistory().getFirst().getFiles().getFirst().getName());
    }

    @Test
    void toRepositoryKeepsTheRemovedFilesOfABranch() throws DomainException {
        RepositoryDocument document = documentOf("main", branch("main",
                List.of(new FileDocument("gone.txt", "x", "x", T0, T0, true, T2)), List.of()));

        Branch main = RepositoryDocumentMapper.toRepository(document).getCurrentBranch();

        assertTrue(main.getFiles().isEmpty());
        assertEquals(T2, main.findFile("gone.txt").orElseThrow().getDeletionDate().orElseThrow());
    }

    @Test
    void toRepositoryRefusesAVersionThatIsNotTheCurrentOne() {
        for (int version : new int[]{0, 2, -1}) {
            DomainException e = refusal(new RepositoryDocument(version, "main", List.of(main())));

            assertEquals(RepositoryStore.INVALID_KEY, e.getMessageKey(), "version " + version);
        }
    }

    @Test
    void toRepositoryRefusesAMissingRequiredValue() {
        RepositoryDocument[] documents = {
                null,
                new RepositoryDocument(1, "main", null),
                new RepositoryDocument(1, null, List.of(main())),
                documentOf("main", new BranchDocument("main", null, List.of())),
                documentOf("main", new BranchDocument("main", List.of(), null)),
                documentOf("main", branch("main", java.util.Arrays.asList((FileDocument) null), List.of())),
                documentOf("main", branch("main", List.of(), java.util.Arrays.asList((CommitDocument) null))),
                new RepositoryDocument(1, "main", java.util.Arrays.asList((BranchDocument) null)),
        };
        for (RepositoryDocument document : documents) {
            assertEquals(RepositoryStore.INVALID_KEY, refusal(document).getMessageKey());
        }
    }

    @Test
    void toRepositoryRefusesACommitWithoutIdMessageTimestampOrFiles() {
        CommitDocument[] commits = {
                new CommitDocument(null, "m", T0, List.of()),
                new CommitDocument(" ", "m", T0, List.of()),
                new CommitDocument("id", null, T0, List.of()),
                new CommitDocument("id", " ", T0, List.of()),
                new CommitDocument("id", "m", null, List.of()),
                new CommitDocument("id", "m", T0, null),
        };
        for (CommitDocument commit : commits) {
            RepositoryDocument document = documentOf("main", branch("main", List.of(), List.of(commit)));

            assertEquals(RepositoryStore.INVALID_KEY, refusal(document).getMessageKey());
        }
    }

    @Test
    void toRepositoryRefusesWhatTheDomainRefuses() {
        FileDocument bad = new FileDocument("a.txt", null, null, T0, null, false, null);

        assertEquals(TextFile.INVALID_STATE_KEY,
                refusal(documentOf("main", branch("main", List.of(bad), List.of()))).getMessageKey());
        assertEquals(TextFile.INVALID_STATE_KEY,
                refusal(documentOf("main", branch("main", List.of(), List.of(
                        new CommitDocument("id", "m", T0, List.of(bad)))))).getMessageKey());
        assertEquals(Branch.DUPLICATE_FILE_KEY,
                refusal(documentOf("main", branch("main", List.of(FILE, FILE), List.of()))).getMessageKey());
        assertEquals(Repository.DUPLICATE_BRANCH_KEY,
                refusal(documentOf("main", main(), main())).getMessageKey());
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, refusal(documentOf("nope", main())).getMessageKey());
        assertEquals(Repository.UNKNOWN_BRANCH_KEY,
                refusal(documentOf("dev", branch("dev", List.of(), List.of()))).getMessageKey());
    }

    @Test
    void toRepositoryRefusesAnInvalidNameOfABranchOrOfAFile() {
        DomainException branchName = refusal(documentOf("main", main(), branch("a b", List.of(), List.of())));
        DomainException fileName = refusal(documentOf("main", branch("main",
                List.of(new FileDocument("../x", "", null, T0, null, false, null)), List.of())));

        assertEquals("error.name.invalid", branchName.getMessageKey());
        assertEquals(List.of("a b"), branchName.getParameters());
        assertEquals("error.name.invalid", fileName.getMessageKey());
        assertEquals(List.of("../x"), fileName.getParameters());
    }
}