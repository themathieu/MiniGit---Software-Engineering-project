package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.util.List;
import java.util.Optional;

public class MiniGitApplicationImpl implements MiniGitApplication {
    public static final String REPOSITORY_CREATED_KEY = "repository.created";
    public static final String FILES_REMOVED_KEY = "files.removed";
    public static final String FILES_CREATED_KEY = "files.created";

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
            return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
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
            return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
        }
    }

    @Override
    public OperationOutcome removeFiles(List<String> fileNames) {
        try {
            repositoryService.removeFiles(fileNames);
            return OperationOutcome.success(FILES_REMOVED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
        }
    }

    @Override
    public List<TextFile> listFiles(List<String> names) throws DomainException {
        return repositoryService.listFiles(names);
    }

    @Override
    public FileContentResult getFileContent(String fileName) {
        try {
            return FileContentResult.of(repositoryService.readFile(fileName));
        } catch (DomainException e) {
            return FileContentResult.error(OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray()));
        }
    }


}
