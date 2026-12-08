package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.Optional;

public interface RepositoryService {

    String NO_ACTIVE_REPOSITORY = "error.repository.none";

    void createRepository() throws DomainException;

    void openRepository(Repository repository, String location);

    Optional<Repository> getCurrentRepository();

    Repository requireCurrentRepository() throws DomainException;

    Optional<String> getCurrentLocation();

    void rememberLocation(String location) throws DomainException;

    boolean hasUnsavedChanges();

    void markChanged();

    void markSaved();

}
