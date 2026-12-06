package ch.supsi.minigit.backend.application;

import java.util.Optional;

// for saving the application, used by GUI and CLI
public interface PersistenceApplication {

    OperationOutcome saveRepositoryAs(String location);

    OperationOutcome saveRepository();

    OperationOutcome loadRepository(String location);

    // where the current repository was last saved
    Optional<String> currentRepositoryLocation();

    boolean hasUnsavedChanges();
}
