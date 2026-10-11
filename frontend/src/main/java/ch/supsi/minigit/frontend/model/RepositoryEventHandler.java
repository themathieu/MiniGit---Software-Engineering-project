package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.OperationOutcome;

public interface RepositoryEventHandler extends EventHandler{
    OperationOutcome createRepository(String name);
}
