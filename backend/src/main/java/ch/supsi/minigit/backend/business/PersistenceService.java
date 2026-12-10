package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;

// Business service that saves the current repository through a RepositoryStore and remembers where (Q19-21)
public interface PersistenceService {

    String LOCATION_BLANK_KEY = "error.repository.location.blank";
    String ALREADY_EXISTS_KEY = "error.repository.exists";
    String NEVER_SAVED_KEY = "error.repository.never.saved";

    void saveAs(String location) throws DomainException;

    void save() throws DomainException;

    void load(String location) throws DomainException;

    void checkAvailable() throws DomainException;


}
