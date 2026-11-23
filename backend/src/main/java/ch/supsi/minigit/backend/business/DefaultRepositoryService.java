package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.Optional;

public class DefaultRepositoryService implements RepositoryService {

    private Repository currentRepository;

    @Override
    public void createRepository() throws DomainException {
        this.currentRepository = new Repository();
    }

    @Override
    public Optional<Repository> getCurrentRepository() {
        return Optional.ofNullable(currentRepository);
    }

    @Override
    public Repository requireCurrentRepository() throws DomainException {
        if (currentRepository == null)
            throw new DomainException(NO_ACTIVE_REPOSITORY);
        return currentRepository;
    }
}
