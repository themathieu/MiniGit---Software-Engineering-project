package ch.supsi.minigit.backend.dataaccess.db.entity;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Commit;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RepositoryEntityMapper {

    private RepositoryEntityMapper() {
    }

    public static RepositoryEntity toEntity(Repository repository, String label) {
        Objects.requireNonNull(repository, "repository cannot be null");
        Objects.requireNonNull(label, "label cannot be null");

        return new RepositoryEntity(label, repository.getCurrentBranch().getName(),
                repository.getBranches().stream().map(RepositoryEntityMapper::branchEntity).toList());
    }

    public static Repository toRepository(RepositoryEntity entity) throws DomainException {
        try {
            return restore(entity);
        } catch (DomainException e) {
            throw new DomainException(e, RepositoryStore.INVALID_KEY);
        }
    }

    private static Repository restore(RepositoryEntity entity) throws DomainException {
        required(entity);

        List<Branch> branches = new ArrayList<>();
        for (BranchEntity branch : required(entity.getBranches())) {
            branches.add(toBranch(required(branch)));
        }

        return Repository.restore(branches, required(entity.getCurrentBranch()));
    }

    private static BranchEntity branchEntity(Branch branch) {
        return new BranchEntity(branch.getName(),
                branch.getAllFiles().stream().map(RepositoryEntityMapper::fileEmbeddable).toList(),
                branch.getHistory().stream().map(RepositoryEntityMapper::commitEntity).toList());
    }

    private static CommitEntity commitEntity(Commit commit) {
        return new CommitEntity(commit.getId(), commit.getMessage(), commit.getTimestamp(),
                commit.getFiles().stream().map(RepositoryEntityMapper::fileEmbeddable).toList());
    }

    private static FileEmbeddable fileEmbeddable(TextFile file) {
        return new FileEmbeddable(file.getName(), file.getContent(), file.getCommittedContent().orElse(null),
                file.getLastModified(), file.getLastCommitDate().orElse(null), file.isDeleted(),
                file.getDeletionDate().orElse(null));
    }

    private static Branch toBranch(BranchEntity entity) throws DomainException {
        Branch branch = new Branch(entity.getName());

        for (FileEmbeddable file : required(entity.getFiles())) {
            branch.addFile(toFile(required(file)));
        }

        for (CommitEntity commit : required(entity.getCommits())) {
            branch.addCommit(toCommit(required(commit)));
        }

        return branch;
    }

    private static Commit toCommit(CommitEntity entity) throws DomainException {
        if (isBlank(entity.getCommitId()) || isBlank(entity.getMessage())) {
            throw invalid();
        }

        List<TextFile> files = new ArrayList<>();
        for (FileEmbeddable file : required(entity.getFiles())) {
            files.add(toFile(required(file)));
        }

        return new Commit(entity.getCommitId(), entity.getMessage(), required(entity.getTimestamp()), files);
    }

    private static TextFile toFile(FileEmbeddable file) throws DomainException {
        return TextFile.restore(file.getName(), file.getContent(), file.getCommittedContent(),
                file.getLastModified(), file.getLastCommitDate(), file.isDeleted(), file.getDeletionDate());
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
