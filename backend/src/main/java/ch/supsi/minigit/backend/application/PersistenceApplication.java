package ch.supsi.minigit.backend.application;

import java.util.Optional;

// for saving the application, used by GUI and CLI
public interface PersistenceApplication {

    OperationOutcome saveRepositoryAs(String location);

    OperationOutcome saveRepository();

    Optional<String> currentRepositoryLocation();
}
