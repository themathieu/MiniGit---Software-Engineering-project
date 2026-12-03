package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.ApplicationMetadata;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.dataaccess.PropertiesApplicationInfoDao;
import ch.supsi.minigit.backend.dataaccess.PropertiesBuildInfoDao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MiniGitApplicationImpl implements MiniGitApplication {
    public static final String REPOSITORY_CREATED_KEY = "repository.created";
    public static final String FILES_REMOVED_KEY = "files.removed";
    public static final String FILES_CREATED_KEY = "files.created";
    public static final String FILES_SAVED_KEY = "files.saved";
    public static final String FILES_COMMITTED_KEY = "files.committed";
    public static final String BRANCH_CREATED_KEY = "branch.created";
    public static final String BRANCH_DELETED_KEY = "branch.deleted";
    public static final String BRANCH_SWITCHED_KEY = "branch.switched";
    public static final String BRANCH_MERGED_KEY = "branch.merged";

    private final RepositoryService repositories;
    private final FileService files;
    private final VersionControlService versionControl;
    private final PropertiesBuildInfoDao buildInfoDao;
    private final PropertiesApplicationInfoDao applicationInfoDao;

    public MiniGitApplicationImpl(RepositoryService repositories, FileService files, VersionControlService versionControl) {
        this(repositories, files, versionControl, new PropertiesBuildInfoDao(), new PropertiesApplicationInfoDao());
    }

    public MiniGitApplicationImpl(RepositoryService repositories, FileService files,
                                  VersionControlService versionControl, PropertiesBuildInfoDao buildInfoDao) {
        this(repositories, files, versionControl, buildInfoDao, new PropertiesApplicationInfoDao());
    }

    public MiniGitApplicationImpl(RepositoryService repositories, FileService files,
                                  VersionControlService versionControl, PropertiesBuildInfoDao buildInfoDao,
                                  PropertiesApplicationInfoDao applicationInfoDao) {
        this.repositories = repositories;
        this.files = files;
        this.versionControl = versionControl;
        this.buildInfoDao = Objects.requireNonNull(buildInfoDao, "buildInfoDao cannot be null");
        this.applicationInfoDao = Objects.requireNonNull(applicationInfoDao, "applicationInfoDao cannot be null");
    }

    @Override
    public OperationOutcome createRepository() {
        try {
            repositories.createRepository();
            return OperationOutcome.success(REPOSITORY_CREATED_KEY);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public boolean hasActiveRepository() {
        return repositories.getCurrentRepository().isPresent();
    }

    @Override
    public Optional<String> currentBranchName() {
        return repositories.getCurrentRepository().map(r -> r.getCurrentBranch().getName());
    }

    @Override
    public OperationOutcome addFiles(List<String> fileNames) {
        try {
            files.addFiles(fileNames);
            return OperationOutcome.success(FILES_CREATED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome removeFiles(List<String> fileNames) {
        try {
            files.removeFiles(fileNames);
            return OperationOutcome.success(FILES_REMOVED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public FileListResult listFiles(List<String> names) {
        try {
            return FileListResult.of(files.listFiles(names).stream()
                    .map(file -> new FileInfo(file.getName()))
                    .toList());
        } catch (DomainException e) {
            return FileListResult.error(errorOf(e));
        }
    }

    @Override
    public FileContentResult getFileContent(String fileName) {
        try {
            return FileContentResult.of(files.readFile(fileName));
        } catch (DomainException e) {
            return FileContentResult.error(errorOf(e));
        }
    }

    @Override
    public OperationOutcome saveFileContent(String fileName, String content) {
        try {
            files.saveFile(fileName, content);
            return OperationOutcome.success(FILES_SAVED_KEY, fileName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome commit(String message, List<String> fileNames) {
        try {
            versionControl.commit(message, fileNames);
            return OperationOutcome.success(FILES_COMMITTED_KEY, fileNames.toArray());
        } catch (DomainException e) {
            return errorOf(e);
        }
    }


    // a domain error becomes an error outcome with the same key and parameters
    private static OperationOutcome errorOf(DomainException e) {
        return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
    }

    @Override
    public BranchStatusResult branchStatus() {
        try {
            return BranchStatusResult.of(versionControl.branchStatus().stream()
                    .map(status -> new PendingFile(status.fileName(), changeOf(status.state())))
                    .toList());
        } catch (DomainException e) {
            return BranchStatusResult.error(errorOf(e));
        }
    }

    @Override
    public BranchListResult listBranches() {
        try {
            return BranchListResult.of(versionControl.listBranches(), versionControl.currentBranchName());
        } catch (DomainException e) {
            return BranchListResult.error(errorOf(e));
        }
    }

    private static PendingChange changeOf(FileState state) {
        return switch (state) {
            case NEW -> PendingChange.NEW;
            case MODIFIED -> PendingChange.MODIFIED;
            case REMOVED -> PendingChange.REMOVED;
            case UNCHANGED -> throw new IllegalStateException("an unchanged file is never in the branch status");
        };
    }

    @Override
    public OperationOutcome createBranch(String branchName) {
        try {
            versionControl.createBranch(branchName);
            return branchName == null
                    ? OperationOutcome.success(BRANCH_CREATED_KEY)
                    : OperationOutcome.success(BRANCH_CREATED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome deleteBranch(String branchName) {
        try {
            versionControl.deleteBranch(branchName);
            return OperationOutcome.success(BRANCH_DELETED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome addBranch(Branch branch) {
        return createBranch(branch == null ? null : branch.getName());
    }

    @Override
    public OperationOutcome checkout(String branchName) {
        try {
            versionControl.checkout(branchName);
            return OperationOutcome.success(BRANCH_SWITCHED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome merge(String branchName) {
        try {
            versionControl.merge(branchName);
            return branchName == null
                    ? OperationOutcome.success(BRANCH_MERGED_KEY)
                    : OperationOutcome.success(BRANCH_MERGED_KEY, branchName);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    @Override
    public OperationOutcome merge(Branch branch) {
        return merge(branch == null ? null : branch.getName());
    }

    @Override
    public BuildInfo backendBuildInfo() {
        return buildInfoDao.load();
    }

    @Override
    public ApplicationInfo applicationInfo(BuildInfo clientBuildInfo) {
        Objects.requireNonNull(clientBuildInfo, "clientBuildInfo cannot be null");
        ApplicationMetadata metadata = applicationInfoDao.load();
        return new ApplicationInfo(
                metadata.name(),
                metadata.developers(),
                metadata.release(),
                clientBuildInfo,
                buildInfoDao.load()
        );
    }
}
