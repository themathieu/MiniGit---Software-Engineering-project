package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.Objects;

public class DefaultPersistenceService implements PersistenceService {

    private final RepositoryService repositories;
    private final RepositoryStore store;

    public DefaultPersistenceService(RepositoryService repositories, RepositoryStore store) {
        this.repositories = Objects.requireNonNull(repositories, "repositories must not be null");
        this.store = Objects.requireNonNull(store, "store must not be null");
    }

    @Override
    public void saveAs(String location) throws DomainException {
        Repository repository = repositories.requireCurrentRepository();

        if (location == null || location.isBlank()) {
            throw new DomainException(LOCATION_BLANK_KEY);
        }

        if (store.exists(location)) {
            throw new DomainException(ALREADY_EXISTS_KEY, location);
        }

        store.save(repository, location);
        repositories.rememberLocation(location);
        repositories.markSaved();
    }

    @Override
    public void save() throws DomainException {
        Repository repository = repositories.requireCurrentRepository();
        String location = repositories.getCurrentLocation().orElseThrow(() -> new DomainException(NEVER_SAVED_KEY));

        store.save(repository, location);
        repositories.markSaved();
    }

    @Override
    public void load(String location) throws DomainException {
        if (location == null || location.isBlank()) {
            throw new DomainException(LOCATION_BLANK_KEY);
        }

        Repository loaded = store.load(location);
        repositories.openRepository(loaded, location);
    }

    @Override
    public void checkAvailable() throws DomainException {
        store.checkAvailable();
    }
}

