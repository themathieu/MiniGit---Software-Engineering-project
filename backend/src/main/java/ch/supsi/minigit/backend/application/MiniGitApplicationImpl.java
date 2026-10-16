package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

public class MiniGitApplicationImpl implements MiniGitApplication {
    public static final String REPOSITORY_CREATED_KEY = "repository.created";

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
}
