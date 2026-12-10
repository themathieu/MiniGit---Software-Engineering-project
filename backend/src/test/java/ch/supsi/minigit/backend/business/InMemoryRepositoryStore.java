package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.HashMap;
import java.util.Map;

public class InMemoryRepositoryStore implements RepositoryStore {

    private final Map<String, Repository> saved = new HashMap<>();

    @Override
    public void save(Repository repository, String location) throws DomainException {
        saved.put(location, repository);
    }

    @Override
    public Repository load(String location) throws DomainException {
        Repository repository = saved.get(location);

        if (repository == null) {
            throw new DomainException(NOT_FOUND_KEY, location);
        }

        return repository;
    }

    @Override
    public boolean exists(String location) throws DomainException {
        return saved.containsKey(location);
    }

    @Override
    public void checkAvailable() {
    }
}
