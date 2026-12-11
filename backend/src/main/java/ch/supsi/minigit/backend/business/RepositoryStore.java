package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

// Where a repository is kept between two runs, independent of the storage technology
public interface RepositoryStore {

    String NOT_FOUND_KEY = "error.repository.not.found";
    String STORE_FAILED_KEY = "error.repository.store";
    String INVALID_KEY = "error.repository.format.invalid";

    void save(Repository repository, String location) throws DomainException;

    Repository load(String location) throws DomainException;

    boolean exists(String location) throws DomainException;

    void checkAvailable() throws DomainException;
}

