package ch.supsi.minigit.backend.dataaccess.format;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Commit;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument.BranchDocument;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument.CommitDocument;
import ch.supsi.minigit.backend.dataaccess.format.RepositoryDocument.FileDocument;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Converts a repository to its document and back, with no knowledge of JSON
public final class RepositoryDocumentMapper {

    private RepositoryDocumentMapper() {
    }

    public static RepositoryDocument toDocument(Repository repository) {
        Objects.requireNonNull(repository, "repository cannot be null");

        return new RepositoryDocument(RepositoryDocument.CURRENT_VERSION,
                repository.getCurrentBranch().getName(),
                repository.getBranches().stream().map(RepositoryDocumentMapper::branchDocument).toList());
    }

    public static Repository toRepository(RepositoryDocument document) throws DomainException {
        required(document);
        if (document.formatVersion() != RepositoryDocument.CURRENT_VERSION) {
            throw invalid();
        }

        List<Branch> branches = new ArrayList<>();
        for (BranchDocument branch : required(document.branches())) {
            branches.add(toBranch(required(branch)));
        }

        return Repository.restore(branches, required(document.currentBranch()));
    }

    private static BranchDocument branchDocument(Branch branch) {
        return new BranchDocument(branch.getName(),
                branch.getAllFiles().stream().map(RepositoryDocumentMapper::fileDocument).toList(),
                branch.getHistory().stream().map(RepositoryDocumentMapper::commitDocument).toList());
    }

    private static CommitDocument commitDocument(Commit commit) {
        return new CommitDocument(commit.getId(), commit.getMessage(), commit.getTimestamp(),
                commit.getFiles().stream().map(RepositoryDocumentMapper::fileDocument).toList());
    }

    private static FileDocument fileDocument(TextFile file) {
        return new FileDocument(file.getName(), file.getContent(), file.getCommittedContent().orElse(null),
                file.getLastModified(), file.getLastCommitDate().orElse(null), file.isDeleted(),
                file.getDeletionDate().orElse(null));
    }

    private static Branch toBranch(BranchDocument document) throws DomainException {
        Branch branch = new Branch(document.name());

        for (FileDocument file : required(document.files())) {
            branch.addFile(toFile(required(file)));
        }

        for (CommitDocument commit : required(document.commits())) {
            branch.addCommit(toCommit(required(commit)));
        }

        return branch;
    }

    private static Commit toCommit(CommitDocument document) throws DomainException {
        if (isBlank(document.id()) || isBlank(document.message())) {
            throw invalid();
        }

        List<TextFile> files = new ArrayList<>();
        for (FileDocument file : required(document.files())) {
            files.add(toFile(required(file)));
        }

        return new Commit(document.id(), document.message(), required(document.timestamp()), files);
    }

    private static TextFile toFile(FileDocument document) throws DomainException {
        return TextFile.restore(document.name(), document.content(), document.committedContent(),
                document.lastModified(), document.lastCommitDate(), document.deleted(), document.deletionDate());
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static <T> T required(T value) throws DomainException {
        if (value == null) {
            throw invalid();
        }

        return value;
    }

    private static DomainException invalid() {
        return new DomainException(RepositoryStore.INVALID_KEY);
    }
}
