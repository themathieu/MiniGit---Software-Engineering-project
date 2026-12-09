package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.ApplicationMetadata;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.FileStatus;
import ch.supsi.minigit.backend.business.model.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MiniGitApplicationImplTest {

    private static MiniGitApplication applicationOver(RepositoryService repositories) {
        return new MiniGitApplicationImpl(repositories,
                new DefaultFileService(repositories), new DefaultVersionControlService(repositories),
                mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    }

    private static MiniGitApplication realApplication() {
        return applicationOver(new DefaultRepositoryService());
    }

    private static MiniGitApplication withRepositories(RepositoryService repositories) {
        return new MiniGitApplicationImpl(repositories, mock(FileService.class), mock(VersionControlService.class),
                mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    }

    private static MiniGitApplication withFiles(FileService files) {
        return new MiniGitApplicationImpl(mock(RepositoryService.class), files, mock(VersionControlService.class),
                mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    }

    private static MiniGitApplication withVersionControl(VersionControlService versionControl) {
        return new MiniGitApplicationImpl(mock(RepositoryService.class), mock(FileService.class), versionControl,
                mock(BuildInfoDao.class), mock(ApplicationInfoDao.class));
    }
    @Test
    void createRepositoryReturnsSuccessOutcomeWithTheRepositoryName() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        MiniGitApplication application = withRepositories(service);

        OperationOutcome outcome = application.createRepository();

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.REPOSITORY_CREATED_KEY, outcome.messageKey());
        assertEquals(List.of(), outcome.parameters());
        verify(service).createRepository();
    }

    @Test
    void createRepositoryTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        doThrow(new DomainException("error.name.invalid", "bad name")).when(service).createRepository();
        MiniGitApplication application = withRepositories(service);

        OperationOutcome outcome = application.createRepository();

        assertTrue(outcome.isError());
        assertEquals("error.name.invalid", outcome.messageKey());
        assertEquals(List.of("bad name"), outcome.parameters());
    }

    @Test
    void createRepositoryWorksEndToEndWithTheRealService() {
        MiniGitApplication application = realApplication();

        assertTrue(application.createRepository().success());
        assertTrue(application.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryIsFalseWhenTheServiceHasNoRepository() {
        RepositoryService service = mock(RepositoryService.class);
        when(service.getCurrentRepository()).thenReturn(Optional.empty());
        MiniGitApplication application = withRepositories(service);

        assertFalse(application.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryIsTrueWhenTheServiceHasARepository() throws DomainException {
        RepositoryService service = mock(RepositoryService.class);
        when(service.getCurrentRepository()).thenReturn(Optional.of(new Repository()));
        MiniGitApplication application = withRepositories(service);

        assertTrue(application.hasActiveRepository());
    }

    @Test
    void hasActiveRepositoryFollowsTheRealServiceState() {
        MiniGitApplication application = realApplication();

        assertFalse(application.hasActiveRepository());

        application.createRepository();
        assertTrue(application.hasActiveRepository());
    }

    @Test
    void currentBranchNameIsEmptyWithoutAnActiveRepository() {
        MiniGitApplication application = realApplication();

        assertTrue(application.currentBranchName().isEmpty());
    }

    @Test
    void currentBranchNameIsMainAfterTheCreationOfARepository() {
        MiniGitApplication application = realApplication();
        application.createRepository();

        assertEquals(Optional.of("main"), application.currentBranchName());
    }

    @Test
    void addFilesReturnsSuccessOutcomeWithFileNames() throws DomainException {
        FileService service = mock(FileService.class);
        MiniGitApplication application = withFiles(service);

        OperationOutcome outcome = application.addFiles(List.of("file1", "file2"));

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.FILES_CREATED_KEY, outcome.messageKey());
        assertEquals(List.of("file1", "file2"), outcome.parameters());
        verify(service).addFiles(List.of("file1", "file2"));
    }

    @Test
    void addFilesTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        FileService service = mock(FileService.class);
        doThrow(new DomainException("error.file.duplicate", "file1"))
                .when(service).addFiles(List.of("file1"));
        MiniGitApplication application = withFiles(service);

        OperationOutcome outcome = application.addFiles(List.of("file1"));

        assertTrue(outcome.isError());
        assertEquals("error.file.duplicate", outcome.messageKey());
        assertEquals(List.of("file1"), outcome.parameters());
    }

    @Test
    void addFilesWorksEndToEndWithTheRealService() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        MiniGitApplication application = applicationOver(repositories);

        assertTrue(application.addFiles(List.of("README.md")).success());
        assertEquals("error.file.duplicate", application.addFiles(List.of("README.md")).messageKey());
    }

    @Test
    void removeFilesReturnsSuccessOutcomeWithFileNames() throws DomainException {
        FileService service = mock(FileService.class);
        MiniGitApplication application = withFiles(service);

        OperationOutcome outcome = application.removeFiles(List.of("file1", "file2"));

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.FILES_REMOVED_KEY, outcome.messageKey());
        assertEquals(List.of("file1", "file2"), outcome.parameters());
        verify(service).removeFiles(List.of("file1", "file2"));
    }

    @Test
    void removeFilesTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        FileService service = mock(FileService.class);
        doThrow(new DomainException("error.file.unknown", "missing.txt"))
                .when(service).removeFiles(List.of("missing.txt"));
        MiniGitApplication application = withFiles(service);

        OperationOutcome outcome = application.removeFiles(List.of("missing.txt"));

        assertTrue(outcome.isError());
        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("missing.txt"), outcome.parameters());
    }

    @Test
    void removeFilesWorksEndToEndWithTheRealService() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        files.addFiles(List.of("README.md", "LICENSE"));
        MiniGitApplication application = applicationOver(repositories);

        OperationOutcome outcome = application.removeFiles(List.of("README.md", "LICENSE"));

        assertTrue(outcome.success());
        assertEquals(List.of(), files.listFiles());
    }

    @Test
    void getFileContentReturnsTheContentReadByTheService() throws DomainException {
        FileService service = mock(FileService.class);
        when(service.readFile("a.txt")).thenReturn("hello");
        MiniGitApplication application = withFiles(service);

        FileContentResult result = application.getFileContent("a.txt");

        assertTrue(result.success());
        assertEquals(Optional.of("hello"), result.content());
        assertTrue(result.error().isEmpty());
        verify(service).readFile("a.txt");
    }

    @Test
    void getFileContentTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        FileService service = mock(FileService.class);
        when(service.readFile("missing.txt")).thenThrow(new DomainException("error.file.unknown", "missing.txt"));
        MiniGitApplication application = withFiles(service);

        FileContentResult result = application.getFileContent("missing.txt");

        assertFalse(result.success());
        assertTrue(result.content().isEmpty());
        OperationOutcome error = result.error().orElseThrow();
        assertEquals("error.file.unknown", error.messageKey());
        assertEquals(List.of("missing.txt"), error.parameters());
    }

    @Test
    void getFileContentWorksEndToEndWithTheRealService() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        files.addFiles(List.of("a.txt"));
        repositories.requireCurrentRepository().getCurrentBranch().findFile("a.txt").orElseThrow().setContent("hello");
        MiniGitApplication application = applicationOver(repositories);

        assertEquals(Optional.of("hello"), application.getFileContent("a.txt").content());
    }

    @Test
    void getFileContentWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        FileContentResult result = application.getFileContent("a.txt");

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, result.error().orElseThrow().messageKey());
    }

    @Test
    void getFileContentOfAnUnknownFileReturnsTheUnknownFileError() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        MiniGitApplication application = applicationOver(repositories);

        OperationOutcome error = application.getFileContent("missing.txt").error().orElseThrow();

        assertEquals("error.file.unknown", error.messageKey());
        assertEquals(List.of("missing.txt"), error.parameters());
    }

    @Test
    void saveFileContentReturnsSuccessOutcomeWithFileName() throws DomainException {
        FileService service = mock(FileService.class);
        MiniGitApplication application = withFiles(service);

        OperationOutcome outcome = application.saveFileContent("a.txt", "new content");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.FILES_SAVED_KEY, outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        verify(service).saveFile("a.txt", "new content");
    }

    @Test
    void saveFileContentTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        FileService service = mock(FileService.class);
        doThrow(new DomainException("error.file.unknown", "missing.txt"))
                .when(service).saveFile("missing.txt", "some content");
        MiniGitApplication application = withFiles(service);

        OperationOutcome outcome = application.saveFileContent("missing.txt", "some content");

        assertTrue(outcome.isError());
        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("missing.txt"), outcome.parameters());
    }

    @Test
    void saveFileContentWorksEndToEndWithTheRealService() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        files.addFiles(List.of("a.txt"));
        MiniGitApplication application = applicationOver(repositories);

        OperationOutcome outcome = application.saveFileContent("a.txt", "hello world");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.FILES_SAVED_KEY, outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
        assertEquals(Optional.of("hello world"), application.getFileContent("a.txt").content());
    }

    @Test
    void saveFileContentWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        OperationOutcome outcome = application.saveFileContent("a.txt", "content");

        assertTrue(outcome.isError());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, outcome.messageKey());
    }

    @Test
    void saveFileContentOfAnUnknownFileReturnsTheUnknownFileError() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        MiniGitApplication application = applicationOver(repositories);

        OperationOutcome outcome = application.saveFileContent("missing.txt", "content");

        assertTrue(outcome.isError());
        assertEquals("error.file.unknown", outcome.messageKey());
        assertEquals(List.of("missing.txt"), outcome.parameters());
    }

    @Test
    void listFilesReturnsTheFilesOfTheCurrentBranchAsFileInfo() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        files.addFiles(List.of("a.txt", "b.txt"));
        MiniGitApplication application = applicationOver(repositories);

        FileListResult result = application.listFiles();

        assertTrue(result.success());
        assertEquals(List.of(new FileInfo("a.txt"), new FileInfo("b.txt")), result.files());
    }

    @Test
    void listFilesWithNamesReturnsOnlyThoseFiles() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        files.addFiles(List.of("a.txt", "b.txt"));
        MiniGitApplication application = applicationOver(repositories);

        assertEquals(List.of(new FileInfo("b.txt")), application.listFiles(List.of("b.txt")).files());
    }

    @Test
    void listFilesWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        FileListResult result = application.listFiles();

        assertFalse(result.success());
        assertEquals("error.repository.none", result.error().orElseThrow().messageKey());
        assertTrue(result.files().isEmpty());
    }

    @Test
    void listFilesOfAnUnknownFileReturnsTheUnknownFileError() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        repositories.createRepository();
        MiniGitApplication application = applicationOver(repositories);

        OperationOutcome error = application.listFiles(List.of("missing.txt")).error().orElseThrow();

        assertEquals("error.file.unknown", error.messageKey());
        assertEquals(List.of("missing.txt"), error.parameters());
    }

    @Test
    void commitReturnsASuccessOutcomeWithTheFileNames() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.commit("first", List.of("a.txt", "b.txt"));

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.FILES_COMMITTED_KEY, outcome.messageKey());
        assertEquals(List.of("a.txt", "b.txt"), outcome.parameters());
        verify(service).commit("first", List.of("a.txt", "b.txt"));
    }

    @Test
    void commitTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        doThrow(new DomainException("error.file.nothing.to.commit", "a.txt"))
                .when(service).commit("first", List.of("a.txt"));
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.commit("first", List.of("a.txt"));

        assertTrue(outcome.isError());
        assertEquals("error.file.nothing.to.commit", outcome.messageKey());
        assertEquals(List.of("a.txt"), outcome.parameters());
    }

    // real service: the three refusals of the requirements, end to end through the facade
    @Test
    void commitRefusesAnEmptyMessageUnknownFilesAndFilesWithNothingToCommit() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("a.txt"));

        assertEquals("error.commit.message.blank", application.commit(" ", List.of("a.txt")).messageKey());

        OperationOutcome unknown = application.commit("first", List.of("x.txt"));
        assertEquals("error.file.unknown", unknown.messageKey());
        assertEquals(List.of("x.txt"), unknown.parameters());

        assertTrue(application.commit("first", List.of("a.txt")).success());
        OperationOutcome nothing = application.commit("second", List.of("a.txt"));
        assertEquals("error.file.nothing.to.commit", nothing.messageKey());
        assertEquals(List.of("a.txt"), nothing.parameters());
    }

    @Test
    void commitWithoutARepositoryIsRefused() {
        MiniGitApplication application = realApplication();

        assertEquals("error.repository.none", application.commit("first", List.of("a.txt")).messageKey());
    }



    @Test
    void branchStatusTurnsTheStatusOfTheServiceIntoPendingFiles() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        when(service.branchStatus()).thenReturn(List.of(
                new FileStatus("a.txt", FileState.NEW),
                new FileStatus("b.txt", FileState.MODIFIED),
                new FileStatus("c.txt", FileState.REMOVED)));
        MiniGitApplication application = withVersionControl(service);

        BranchStatusResult result = application.branchStatus();

        assertTrue(result.success());
        assertEquals(List.of(
                new PendingFile("a.txt", PendingChange.NEW),
                new PendingFile("b.txt", PendingChange.MODIFIED),
                new PendingFile("c.txt", PendingChange.REMOVED)), result.pendingFiles());
        verify(service).branchStatus();
    }

    @Test
    void branchStatusTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        when(service.branchStatus()).thenThrow(new DomainException(RepositoryService.NO_ACTIVE_REPOSITORY));
        MiniGitApplication application = withVersionControl(service);

        BranchStatusResult result = application.branchStatus();

        assertFalse(result.success());
        assertTrue(result.pendingFiles().isEmpty());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, result.error().orElseThrow().messageKey());
    }

    @Test
    void branchStatusWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        BranchStatusResult result = application.branchStatus();

        assertFalse(result.success());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, result.error().orElseThrow().messageKey());
    }

    @Test
    void branchStatusOfANewRepositoryIsEmpty() {
        MiniGitApplication application = realApplication();
        application.createRepository();

        BranchStatusResult result = application.branchStatus();

        assertTrue(result.success());
        assertEquals(List.of(), result.pendingFiles());
    }

    @Test
    void branchStatusWorksEndToEndWithTheRealService() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("a.txt", "b.txt", "c.txt"));
        application.commit("first", List.of("a.txt", "b.txt"));
        application.saveFileContent("b.txt", "changed");
        application.removeFiles(List.of("a.txt"));

        assertEquals(List.of(
                new PendingFile("b.txt", PendingChange.MODIFIED),
                new PendingFile("c.txt", PendingChange.NEW),
                new PendingFile("a.txt", PendingChange.REMOVED)), application.branchStatus().pendingFiles());
    }

    @Test
    void listBranchesOfANewRepositoryIsOnlyTheMainBranch() {
        MiniGitApplication application = realApplication();
        application.createRepository();

        BranchListResult result = application.listBranches();

        assertTrue(result.success());
        assertEquals(List.of(Repository.DEFAULT_BRANCH_NAME), result.branchNames());
        assertEquals(Optional.of(Repository.DEFAULT_BRANCH_NAME), result.currentBranchName());
    }

    @Test
    void listBranchesReturnsAllTheBranchesInCreationOrderAndTheCurrentOne() throws DomainException {
        RepositoryService repositories = new DefaultRepositoryService();
        MiniGitApplication application = applicationOver(repositories);
        application.createRepository();
        Repository repository = repositories.requireCurrentRepository();
        Branch dev = new Branch("dev");
        repository.addBranch(dev);
        repository.addBranch(new Branch("feature"));
        repository.setCurrentBranch(dev);

        BranchListResult result = application.listBranches();

        assertTrue(result.success());
        assertEquals(List.of("main", "dev", "feature"), result.branchNames());
        assertEquals(Optional.of("dev"), result.currentBranchName());
    }

    @Test
    void listBranchesWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        BranchListResult result = application.listBranches();

        assertFalse(result.success());
        assertTrue(result.branchNames().isEmpty());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, result.error().orElseThrow().messageKey());
    }

    @Test
    void listBranchesTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        when(service.listBranches()).thenThrow(new DomainException(RepositoryService.NO_ACTIVE_REPOSITORY));
        MiniGitApplication application = withVersionControl(service);

        BranchListResult result = application.listBranches();

        assertFalse(result.success());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, result.error().orElseThrow().messageKey());
        verify(service).listBranches();
    }

    @Test
    void listBranchesReturnsTheBranchesAndTheCurrentOneReadByTheService() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        when(service.listBranches()).thenReturn(List.of("main", "dev"));
        when(service.currentBranchName()).thenReturn("dev");
        MiniGitApplication application = withVersionControl(service);

        BranchListResult result = application.listBranches();

        assertTrue(result.success());
        assertEquals(List.of("main", "dev"), result.branchNames());
        assertEquals(Optional.of("dev"), result.currentBranchName());
    }

    @Test
    void createBranchReturnsSuccessOutcomeWithBranchName() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.createBranch("dev");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_CREATED_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
        verify(service).createBranch("dev");
    }

    @Test
    void createBranchTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        doThrow(new DomainException("error.branch.duplicate", "dev")).when(service).createBranch("dev");
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.createBranch("dev");

        assertTrue(outcome.isError());
        assertEquals("error.branch.duplicate", outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
    }

    @Test
    void createBranchWithoutActiveRepositoryReturnsErrorOutcome() {
        MiniGitApplication application = realApplication();

        OperationOutcome outcome = application.createBranch("dev");

        assertTrue(outcome.isError());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, outcome.messageKey());
    }

    @Test
    void createBranchWorksEndToEndWithTheRealService() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("README.md"));
        application.commit("init", List.of("README.md"));

        OperationOutcome outcome = application.createBranch("dev");
        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_CREATED_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
        assertEquals(Optional.of("dev"), application.currentBranchName());

        OperationOutcome duplicate = application.createBranch("dev");
        assertTrue(duplicate.isError());
        assertEquals(Repository.DUPLICATE_BRANCH_KEY, duplicate.messageKey());

        application.addFiles(List.of("new.txt"));
        OperationOutcome uncommitted = application.createBranch("feature");
        assertTrue(uncommitted.isError());
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, uncommitted.messageKey());
        assertEquals(List.of("dev"), uncommitted.parameters());
        assertEquals(Optional.of("dev"), application.currentBranchName());
    }


    @Test
    void deleteBranchReturnsSuccessOutcomeWithTheBranchName() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.deleteBranch("dev");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_DELETED_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
        verify(service).deleteBranch("dev");
    }

    @Test
    void deleteBranchTranslatesADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        doThrow(new DomainException(Repository.DELETE_CURRENT_BRANCH_KEY, "dev")).when(service).deleteBranch("dev");
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.deleteBranch("dev");

        assertTrue(outcome.isError());
        assertEquals(Repository.DELETE_CURRENT_BRANCH_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
    }

    @Test
    void deleteBranchWorksEndToEndWithTheRealService() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.createBranch("dev");
        application.createBranch("feature");

        assertTrue(application.deleteBranch("dev").success());
        assertEquals(List.of("main", "feature"), application.listBranches().branchNames());
    }

    @Test
    void deleteBranchRefusesMainTheCurrentAndAnUnknownBranch() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.createBranch("dev");

        assertEquals(Repository.DELETE_MAIN_BRANCH_KEY, application.deleteBranch("main").messageKey());
        assertEquals(Repository.DELETE_CURRENT_BRANCH_KEY, application.deleteBranch("dev").messageKey());
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, application.deleteBranch("nope").messageKey());
        assertEquals(List.of("main", "dev"), application.listBranches().branchNames());
    }

    @Test
    void deleteBranchWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        OperationOutcome outcome = application.deleteBranch("dev");

        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, outcome.messageKey());
    }

    @Test
    void checkoutReturnsSuccessOutcomeWithTheBranchName() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.checkout("dev");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_SWITCHED_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
        verify(service).checkout("dev");
    }

    @Test
    void checkoutTurnsADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        doThrow(new DomainException(Repository.UNCOMMITTED_CHANGES_KEY, "main")).when(service).checkout("dev");
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.checkout("dev");

        assertFalse(outcome.success());
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, outcome.messageKey());
        assertEquals(List.of("main"), outcome.parameters());
    }

    @Test
    void checkoutSwitchesTheCurrentBranchEndToEndWithTheRealService() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("init", List.of("a.txt"));
        application.createBranch("dev");

        OperationOutcome outcome = application.checkout("main");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_SWITCHED_KEY, outcome.messageKey());
        assertEquals(List.of("main"), outcome.parameters());
        assertEquals(Optional.of("main"), application.currentBranchName());
    }

    @Test
    void checkoutOfAnUnknownBranchReturnsAnErrorOutcomeAndKeepsTheCurrentBranch() {
        MiniGitApplication application = realApplication();
        application.createRepository();

        OperationOutcome outcome = application.checkout("nope");

        assertFalse(outcome.success());
        assertEquals(Repository.UNKNOWN_BRANCH_KEY, outcome.messageKey());
        assertEquals(List.of("nope"), outcome.parameters());
        assertEquals(Optional.of("main"), application.currentBranchName());
    }

    @Test
    void checkoutWithUncommittedChangesReturnsAnErrorOutcomeAndKeepsTheCurrentBranch() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.createBranch("dev");
        application.checkout("main");
        application.addFiles(List.of("dirty.txt"));

        OperationOutcome outcome = application.checkout("dev");

        assertFalse(outcome.success());
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, outcome.messageKey());
        assertEquals(Optional.of("main"), application.currentBranchName());
    }

    @Test
    void checkoutWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        OperationOutcome outcome = application.checkout("main");

        assertFalse(outcome.success());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, outcome.messageKey());
    }

    @Test
    void mergeReturnsSuccessOutcomeWithTheBranchName() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.merge("dev");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_MERGED_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
        verify(service).merge("dev");
    }

    @Test
    void mergeTurnsADomainExceptionIntoAnErrorOutcome() throws DomainException {
        VersionControlService service = mock(VersionControlService.class);
        doThrow(new DomainException(Repository.UNCOMMITTED_CHANGES_KEY, "main")).when(service).merge("dev");
        MiniGitApplication application = withVersionControl(service);

        OperationOutcome outcome = application.merge("dev");

        assertFalse(outcome.success());
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, outcome.messageKey());
        assertEquals(List.of("main"), outcome.parameters());
    }

    @Test
    void mergeWorksEndToEndWithTheRealService() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("init", List.of("a.txt"));

        application.createBranch("dev");
        application.addFiles(List.of("b.txt"));
        application.commit("dev commit", List.of("b.txt"));

        application.checkout("main");

        OperationOutcome outcome = application.merge("dev");

        assertTrue(outcome.success());
        assertEquals(MiniGitApplicationImpl.BRANCH_MERGED_KEY, outcome.messageKey());
        assertEquals(List.of("dev"), outcome.parameters());
        assertEquals(List.of("a.txt", "b.txt"), application.listFiles().files().stream().map(FileInfo::name).toList());
    }

    @Test
    void mergeWithoutARepositoryReturnsTheNoRepositoryError() {
        MiniGitApplication application = realApplication();

        OperationOutcome outcome = application.merge("dev");

        assertFalse(outcome.success());
        assertEquals(RepositoryService.NO_ACTIVE_REPOSITORY, outcome.messageKey());
    }

    @Test
    void mergeRefusesMergingSameBranch() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("init", List.of("a.txt"));

        OperationOutcome outcome = application.merge("main");

        assertFalse(outcome.success());
        assertEquals(Branch.MERGE_SAME_BRANCH_KEY, outcome.messageKey());
    }

    @Test
    void mergeRefusesMergingWithUncommittedChanges() {
        MiniGitApplication application = realApplication();
        application.createRepository();
        application.addFiles(List.of("a.txt"));
        application.commit("init", List.of("a.txt"));
        application.createBranch("dev");
        application.checkout("main");

        application.addFiles(List.of("dirty.txt"));

        OperationOutcome outcome = application.merge("dev");

        assertFalse(outcome.success());
        assertEquals(Repository.UNCOMMITTED_CHANGES_KEY, outcome.messageKey());
    }

    @Test
    void backendBuildInfoDelegatesToTheDao() {
        BuildInfoDao dao = mock(BuildInfoDao.class);
        when(dao.load()).thenReturn(new ch.supsi.minigit.backend.business.model.BuildInfo("1.0", "2026-12-02 20:00"));
        RepositoryService repositories = new DefaultRepositoryService();
        MiniGitApplication application = new MiniGitApplicationImpl(
                repositories, new DefaultFileService(repositories), new DefaultVersionControlService(repositories),
                dao, mock(ApplicationInfoDao.class));

        assertEquals(new BuildInfo("1.0", "2026-12-02 20:00"), application.backendBuildInfo());
        verify(dao).load();
    }

    @Test
    void buildInfoForResourceDelegatesToTheDao() {
        BuildInfoDao dao = mock(BuildInfoDao.class);
        when(dao.load("/frontend-build.properties"))
                .thenReturn(new ch.supsi.minigit.backend.business.model.BuildInfo("1.0-c", "2026-12-02 20:05"));
        RepositoryService repositories = new DefaultRepositoryService();
        MiniGitApplication application = new MiniGitApplicationImpl(
                repositories, new DefaultFileService(repositories), new DefaultVersionControlService(repositories),
                dao, mock(ApplicationInfoDao.class));

        assertEquals(new BuildInfo("1.0-c", "2026-12-02 20:05"), application.buildInfo("/frontend-build.properties"));
        verify(dao).load("/frontend-build.properties");
        assertThrows(NullPointerException.class, () -> application.buildInfo(null));
    }

    @Test
    void applicationInfoCombinesMetadataClientAndBackendBuildInfo() {
        BuildInfoDao buildDao = mock(BuildInfoDao.class);
        ApplicationInfoDao appDao = mock(ApplicationInfoDao.class);
        ch.supsi.minigit.backend.business.model.BuildInfo backendDomain =
                new ch.supsi.minigit.backend.business.model.BuildInfo("1.0-b", "2026-12-02 20:00");
        BuildInfo backend = new BuildInfo("1.0-b", "2026-12-02 20:00");
        BuildInfo client = new BuildInfo("1.0-c", "2026-12-02 20:05");
        when(buildDao.load()).thenReturn(backendDomain);
        when(appDao.load()).thenReturn(new ApplicationMetadata("MiniGit", List.of("Alice", "Bob"), "1.0"));
        RepositoryService repositories = new DefaultRepositoryService();
        MiniGitApplication application = new MiniGitApplicationImpl(
                repositories, new DefaultFileService(repositories), new DefaultVersionControlService(repositories),
                buildDao, appDao);

        ApplicationInfo info = application.applicationInfo(client);

        assertEquals(new ApplicationInfo("MiniGit", List.of("Alice", "Bob"), "1.0", client, backend), info);
        verify(buildDao).load();
        verify(appDao).load();
    }

    @Test
    void nullCollaboratorsAreRejected() {
        RepositoryService repositories = new DefaultRepositoryService();
        FileService files = new DefaultFileService(repositories);
        VersionControlService versionControl = new DefaultVersionControlService(repositories);
        BuildInfoDao buildDao = mock(BuildInfoDao.class);
        ApplicationInfoDao appDao = mock(ApplicationInfoDao.class);

        assertThrows(NullPointerException.class,
                () -> new MiniGitApplicationImpl(null, files, versionControl, buildDao, appDao));
        assertThrows(NullPointerException.class,
                () -> new MiniGitApplicationImpl(repositories, null, versionControl, buildDao, appDao));
        assertThrows(NullPointerException.class,
                () -> new MiniGitApplicationImpl(repositories, files, null, buildDao, appDao));
        assertThrows(NullPointerException.class,
                () -> new MiniGitApplicationImpl(repositories, files, versionControl, null, appDao));
        assertThrows(NullPointerException.class,
                () -> new MiniGitApplicationImpl(repositories, files, versionControl, buildDao, null));
    }

    @Test
    void applicationInfoRejectsNullClientBuildInfo() {
        MiniGitApplication application = realApplication();

        assertThrows(NullPointerException.class, () -> application.applicationInfo(null));
    }
}
