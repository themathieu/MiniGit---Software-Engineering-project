package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.Objects;
import java.util.Optional;

public class DefaultRepositoryService implements RepositoryService {

    private Repository currentRepository;

    // where the current repository was last saved
    private String currentLocation;

    private boolean unsavedChanges;

    @Override
    public void createRepository() throws DomainException {
        this.currentRepository = new Repository();
        this.currentLocation = null;
        this.unsavedChanges = true;
    }

    @Override
    public void openRepository(Repository repository, String location) {
        this.currentRepository = Objects.requireNonNull(repository, "repository must not be null");
        this.currentLocation = Objects.requireNonNull(location, "location must not be null");
        this.unsavedChanges = false;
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

    @Override
    public Optional<String> getCurrentLocation() {
        return Optional.ofNullable(currentLocation);
    }

    @Override
    public void rememberLocation(String location) throws DomainException {
        Objects.requireNonNull(location, "location must not be null");
        requireCurrentRepository();
        this.currentLocation = location;
    }


    @Override
    public boolean hasUnsavedChanges() {
        return this.currentRepository != null && this.unsavedChanges;
    }

    @Override
    public void markChanged() {
        this.unsavedChanges = true;
    }

    @Override
    public void markSaved() {
        this.unsavedChanges = false;
    }




}