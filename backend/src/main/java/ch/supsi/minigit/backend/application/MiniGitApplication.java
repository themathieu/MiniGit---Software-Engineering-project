package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.BuildInfo;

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

    OperationOutcome createBranch(String branchName);

    OperationOutcome deleteBranch(String branchName);

    default OperationOutcome addBranch(Branch branch) {
        return createBranch(branch == null ? null : branch.getName());
    }

    default OperationOutcome addBranch(String branchName) {
        return createBranch(branchName);
    }

    OperationOutcome checkout(String branchName);

    OperationOutcome merge(String branchName);

    default OperationOutcome merge(Branch branch) {
        return merge(branch == null ? null : branch.getName());
    }

    BuildInfo backendBuildInfo();

    ApplicationInfo applicationInfo(BuildInfo clientBuildInfo);
}
