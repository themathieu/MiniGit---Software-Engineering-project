package ch.supsi.minigit.backend.application;

import java.util.List;
import java.util.Optional;

public interface MiniGitApplication {

    OperationOutcome createRepository();

    Optional<String> currentBranchName();

    boolean hasActiveRepository();

    OperationOutcome addFiles(List<String> fileNames);

    default OperationOutcome addFiles(String... fileNames) {
        return addFiles(List.of(fileNames));
    }

    // the given files of the current branch, or all of them when names is empty
    FileListResult listFiles(List<String> names);

    default FileListResult listFiles() {
        return listFiles(List.of());
    }

    OperationOutcome removeFiles(List<String> fileNames);

    FileContentResult getFileContent(String fileName);

    OperationOutcome saveFileContent(String fileName, String content);

    // commits the saved version of the given files of the current branch
    OperationOutcome commit(String message, List<String> fileNames);

    BranchStatusResult branchStatus();

    BranchListResult listBranches();

}
