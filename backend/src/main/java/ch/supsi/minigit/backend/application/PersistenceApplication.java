package ch.supsi.minigit.backend.application;

import java.util.Optional;

public interface PersistenceApplication {

    OperationOutcome saveRepositoryAs(String location);

    OperationOutcome saveRepository();

    OperationOutcome loadRepository(String location);

    Optional<String> currentRepositoryLocation();

    boolean hasUnsavedChanges();

    OperationOutcome checkPersistence();
}
