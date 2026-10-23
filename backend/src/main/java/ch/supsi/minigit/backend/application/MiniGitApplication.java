package ch.supsi.minigit.backend.application;

import java.util.List;

public interface MiniGitApplication {
    OperationOutcome createRepository(String name);

    boolean hasActiveRepository();

    OperationOutcome addFiles(List<String> fileNames);

    default OperationOutcome addFiles(String... fileNames) {
        return addFiles(List.of(fileNames));
    }
}
