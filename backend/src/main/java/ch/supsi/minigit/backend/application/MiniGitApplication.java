package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.util.List;

public interface MiniGitApplication {
    OperationOutcome createRepository();

    boolean hasActiveRepository();

    OperationOutcome addFiles(List<String> fileNames);

    default OperationOutcome addFiles(String... fileNames) {
        return addFiles(List.of(fileNames));
    }

    List<TextFile> listFiles(List<String> names) throws DomainException;

    default List<TextFile> listFiles() throws DomainException {
        return listFiles(List.of());
    }

    OperationOutcome removeFiles(List<String> fileNames);
}
