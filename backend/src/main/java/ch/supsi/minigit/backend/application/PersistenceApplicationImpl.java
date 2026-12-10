package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.PersistenceService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.Objects;
import java.util.Optional;

public class PersistenceApplicationImpl implements PersistenceApplication {

    public static final String REPOSITORY_SAVED_KEY = "repository.saved";
    public static final String REPOSITORY_LOADED_KEY = "repository.loaded";
    public static final String PERSISTENCE_AVAILABLE_KEY = "persistence.available";

    private final RepositoryService repositories;
    private final PersistenceService persistence;


    public PersistenceApplicationImpl(RepositoryService repositories, PersistenceService persistence) {
        this.repositories = Objects.requireNonNull(repositories, "repositories must not be null");
        this.persistence = Objects.requireNonNull(persistence, "persistence must not be null");
    }


    @Override
    public OperationOutcome saveRepositoryAs(String location) {
        try {
            persistence.saveAs(location);
            return OperationOutcome.success(REPOSITORY_SAVED_KEY, location);
        } catch (DomainException e) {
            return Outcomes.errorOf(e);
        }
    }

    @Override
    public OperationOutcome saveRepository() {
        try {
            persistence.save();
            return OperationOutcome.success(REPOSITORY_SAVED_KEY, repositories.getCurrentLocation().orElseThrow());
        } catch (DomainException e) {
            return Outcomes.errorOf(e);
        }
    }

    @Override
    public OperationOutcome loadRepository(String location) {
        try {
            persistence.load(location);
            return OperationOutcome.success(REPOSITORY_LOADED_KEY, location);
        } catch (DomainException e) {
            return Outcomes.errorOf(e);
        }
    }

    @Override
    public Optional<String> currentRepositoryLocation() {
        return repositories.getCurrentLocation();
    }


    @Override
    public boolean hasUnsavedChanges() {
        return repositories.hasUnsavedChanges();
    }

    @Override
    public OperationOutcome checkPersistence() {
        try {
            persistence.checkAvailable();
            return OperationOutcome.success(PERSISTENCE_AVAILABLE_KEY);
        } catch (DomainException e) {
            return Outcomes.errorOf(e);
        }
    }


}
