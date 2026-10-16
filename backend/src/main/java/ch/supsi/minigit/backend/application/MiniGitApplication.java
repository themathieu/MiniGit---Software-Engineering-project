package ch.supsi.minigit.backend.application;

public interface MiniGitApplication {
    OperationOutcome createRepository(String name);

    boolean hasActiveRepository();
}
