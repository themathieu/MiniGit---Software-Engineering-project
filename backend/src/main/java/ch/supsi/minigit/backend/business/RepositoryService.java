package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.Optional;

public interface RepositoryService {

    String NO_ACTIVE_REPOSITORY = "error.repository.none";

    void createRepository() throws DomainException;

    void openRepository(Repository repository, String location);

    Optional<Repository> getCurrentRepository();

    /**
     * Guard for every repository-dependent operation.
     * @return the active repository
     * @throws DomainException with key @value NO_ACTIVE_REPOSITORY if no repository is active
     */
    Repository requireCurrentRepository() throws DomainException;

    Optional<String> getCurrentLocation();

    void rememberLocation(String location) throws DomainException;

    boolean hasUnsavedChanges();

    void markChanged();

    void markSaved();

}
