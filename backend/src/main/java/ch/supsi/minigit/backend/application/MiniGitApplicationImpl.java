package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.List;

public class MiniGitApplicationImpl implements MiniGitApplication {
    public static final String REPOSITORY_CREATED_KEY = "repository.created";
    public static final String FILES_CREATED_KEY = "files.created";

    private final RepositoryService repositoryService;

    public MiniGitApplicationImpl(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @Override
    public OperationOutcome createRepository(String name) {
        try {
            repositoryService.createRepository(name);
            return OperationOutcome.success(REPOSITORY_CREATED_KEY, name);
        } catch (DomainException e) {
            return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
        }
    }

    @Override
    public boolean hasActiveRepository() {
        return repositoryService.getCurrentRepository().isPresent();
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


}
