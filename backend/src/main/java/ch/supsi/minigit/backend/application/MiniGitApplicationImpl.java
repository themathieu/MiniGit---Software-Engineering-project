package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.List;
import java.util.Optional;

public class MiniGitApplicationImpl implements MiniGitApplication {
    public static final String REPOSITORY_CREATED_KEY = "repository.created";
    public static final String FILES_REMOVED_KEY = "files.removed";
    public static final String FILES_CREATED_KEY = "files.created";
    public static final String FILES_SAVED_KEY = "files.saved";
    public static final String FILES_COMMITTED_KEY = "files.committed";
    public static final String BRANCH_CREATED_KEY = "branch.created";
    public static final String BRANCH_DELETED_KEY = "branch.deleted";
    public static final String BRANCH_SWITCHED_KEY = "branch.switched";

    private final RepositoryService repositoryService;

    public MiniGitApplicationImpl(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @Override
    public OperationOutcome createRepository() {
        try {
            repositoryService.createRepository();
            return OperationOutcome.success(REPOSITORY_CREATED_KEY);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public boolean hasActiveRepository() {
        return repositoryService.getCurrentRepository().isPresent();
    }

    @Override
    public Optional<String> currentBranchName() {
        return repositoryService.getCurrentRepository().map(r -> r.getCurrentBranch().getName());
    }

    @Override
    public OperationOutcome addFiles(List<String> fileNames) {
        try {
            repositoryService.addFiles(fileNames);
            return OperationOutcome.success(FILES_CREATED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome removeFiles(List<String> fileNames) {
        try {
            repositoryService.removeFiles(fileNames);
            return OperationOutcome.success(FILES_REMOVED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public FileListResult listFiles(List<String> names) {
        try {
            return FileListResult.of(repositoryService.listFiles(names).stream()
                    .map(file -> new FileInfo(file.getName()))
                    .toList());
        } catch (DomainException e) {
            return FileListResult.error(errorOf(e));
        }
    }

    @Override
    public FileContentResult getFileContent(String fileName) {
        try {
            return FileContentResult.of(repositoryService.readFile(fileName));
        } catch (DomainException e) {
            return FileContentResult.error(errorOf(e));
        }
    }

    @Override
    public OperationOutcome saveFileContent(String fileName, String content) {
        try {
            repositoryService.saveFile(fileName, content);
            return OperationOutcome.success(FILES_SAVED_KEY, fileName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome commit(String message, List<String> fileNames) {
        try {
            repositoryService.commit(message, fileNames);
            return OperationOutcome.success(FILES_COMMITTED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return errorOf(e);
        }
    }


    // a domain error becomes an error outcome with the same key and parameters
    private static OperationOutcome errorOf(DomainException e) {
        return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
    }

    @Override
    public BranchStatusResult branchStatus() {
        try {
            return BranchStatusResult.of(repositoryService.branchStatus().stream()
                    .map(status -> new PendingFile(status.fileName(), changeOf(status.state())))
                    .toList());
        } catch (DomainException e) {
            return BranchStatusResult.error(errorOf(e));
        }
    }

    @Override
    public BranchListResult listBranches() {
        try {
            Repository repository = repositoryService.requireCurrentRepository();
            return BranchListResult.of(repository.getBranches().stream()
                    .map(Branch::getName)
                    .toList(), repository.getCurrentBranch().getName());
        } catch (DomainException e) {
            return BranchListResult.error(errorOf(e));
        }
    }

    private static PendingChange changeOf(FileState state) {
        return switch (state) {
            case NEW -> PendingChange.NEW;
            case MODIFIED -> PendingChange.MODIFIED;
            case REMOVED -> PendingChange.REMOVED;
            case UNCHANGED -> throw new IllegalStateException("an unchanged file is never in the branch status");
        };
    }

    @Override
    public OperationOutcome createBranch(String branchName) {
        try {
            repositoryService.createBranch(branchName);
            return branchName == null
                    ? OperationOutcome.success(BRANCH_CREATED_KEY)
                    : OperationOutcome.success(BRANCH_CREATED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome deleteBranch(String branchName) {
        try {
            repositoryService.deleteBranch(branchName);
            return OperationOutcome.success(BRANCH_DELETED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome addBranch(Branch branch) {
        return createBranch(branch == null ? null : branch.getName());
    }

    @Override
    public OperationOutcome checkout(String branchName) {
        try {
            repositoryService.checkout(branchName);
            return OperationOutcome.success(BRANCH_SWITCHED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }
}
