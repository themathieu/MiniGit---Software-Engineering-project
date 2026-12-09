package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.model.BuildInfo;

import java.util.List;
import java.util.Optional;

public interface MiniGitApplication {

    OperationOutcome createRepository();

    Optional<String> currentBranchName();

    boolean hasActiveRepository();

    OperationOutcome addFiles(List<String> fileNames);

    FileListResult listFiles(List<String> names);

    default FileListResult listFiles() {
        return listFiles(List.of());
    }

    OperationOutcome removeFiles(List<String> fileNames);

    FileContentResult getFileContent(String fileName);

    OperationOutcome saveFileContent(String fileName, String content);

    OperationOutcome commit(String message, List<String> fileNames);

    BranchStatusResult branchStatus();

    BranchListResult listBranches();

    OperationOutcome createBranch(String branchName);

    OperationOutcome deleteBranch(String branchName);

    OperationOutcome checkout(String branchName);

    OperationOutcome merge(String branchName);

    BuildInfo backendBuildInfo();

    ApplicationInfo applicationInfo(BuildInfo clientBuildInfo);
}