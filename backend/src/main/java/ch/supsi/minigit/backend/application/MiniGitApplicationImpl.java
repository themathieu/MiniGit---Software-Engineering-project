package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.ApplicationMetadata;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.backend.dataaccess.PropertiesApplicationInfoDao;
import ch.supsi.minigit.backend.dataaccess.PropertiesBuildInfoDao;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import static ch.supsi.minigit.backend.application.Outcomes.errorOf;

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

    @FunctionalInterface
    private interface DomainAction {
        void run() throws DomainException;
    }

    @FunctionalInterface
    private interface DomainQuery<R> {
        R get() throws DomainException;
    }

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
        return run(repositories::createRepository, REPOSITORY_CREATED_KEY);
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
        return run(() -> files.addFiles(fileNames), FILES_CREATED_KEY, fileNames.toArray());
    }

    @Override
    public OperationOutcome removeFiles(List<String> fileNames) {
        return run(() -> files.removeFiles(fileNames), FILES_REMOVED_KEY, fileNames.toArray());
    }

    @Override
    public FileListResult listFiles(List<String> names) {
        return query(() -> FileListResult.of(DtoMapper.fileInfos(files.listFiles(names))), FileListResult::error);
    }

    @Override
    public FileContentResult getFileContent(String fileName) {
        return query(() -> FileContentResult.of(files.readFile(fileName)), FileContentResult::error);
    }

    @Override
    public OperationOutcome saveFileContent(String fileName, String content) {
        return run(() -> files.saveFile(fileName, content), FILES_SAVED_KEY, fileName);
    }

    @Override
    public OperationOutcome commit(String message, List<String> fileNames) {
        return run(() -> versionControl.commit(message, fileNames), FILES_COMMITTED_KEY, fileNames.toArray());
    }

    @Override
    public BranchStatusResult branchStatus() {
        return query(() -> BranchStatusResult.of(DtoMapper.pendingFiles(versionControl.branchStatus())),
                BranchStatusResult::error);
    }

    @Override
    public BranchListResult listBranches() {
        return query(() -> BranchListResult.of(versionControl.listBranches(), versionControl.currentBranchName()),
                BranchListResult::error);
    }

    @Override
    public OperationOutcome createBranch(String branchName) {
        return run(() -> versionControl.createBranch(branchName), BRANCH_CREATED_KEY, branchName);
    }

    @Override
    public OperationOutcome deleteBranch(String branchName) {
        return run(() -> versionControl.deleteBranch(branchName), BRANCH_DELETED_KEY, branchName);
    }

    @Override
    public OperationOutcome checkout(String branchName) {
        return run(() -> versionControl.checkout(branchName), BRANCH_SWITCHED_KEY, branchName);
    }

    @Override
    public OperationOutcome merge(String branchName) {
        return run(() -> versionControl.merge(branchName), BRANCH_MERGED_KEY, branchName);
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

    private static OperationOutcome run(DomainAction action, String successKey, Object... parameters) {
        try {
            action.run();
            return OperationOutcome.success(successKey, parameters);
        } catch (DomainException e) {
            return errorOf(e);
        }
    }

    private static <R> R query(DomainQuery<R> query, Function<OperationOutcome, R> onError) {
        try {
            return query.get();
        } catch (DomainException e) {
            return onError.apply(errorOf(e));
        }
    }
}