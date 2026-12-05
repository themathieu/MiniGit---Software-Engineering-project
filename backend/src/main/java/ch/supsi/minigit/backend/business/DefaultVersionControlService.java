package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.FileStatus;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

public class DefaultVersionControlService implements VersionControlService {

    private final RepositoryService repositories;
    private final Clock clock;

    public DefaultVersionControlService(RepositoryService repositories) {
        this(repositories, Clock.systemUTC());
    }

    public DefaultVersionControlService(RepositoryService repositories, Clock clock) {
        this.repositories = Objects.requireNonNull(repositories, "repositories cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public void commit(String message, List<String> names) throws DomainException {
        Objects.requireNonNull(message, "message cannot be null");
        Objects.requireNonNull(names, "names cannot be null");
        repositories.requireCurrentRepository().getCurrentBranch().commit(message, names, clock.instant());
        repositories.markChanged();
    }

    @Override
    public List<FileStatus> branchStatus() throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch().status();
    }

    @Override
    public List<String> listBranches() throws DomainException {
        return repositories.requireCurrentRepository().getBranches().stream()
                .map(Branch::getName)
                .toList();
    }

    @Override
    public String currentBranchName() throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch().getName();
    }

    @Override
    public void createBranch(String name) throws DomainException {
        repositories.requireCurrentRepository().createBranch(name);
        repositories.markChanged();
    }

    @Override
    public void deleteBranch(String name) throws DomainException {
        repositories.requireCurrentRepository().deleteBranch(name);
        repositories.markChanged();
    }


    @Override
    public void checkout(String name) throws DomainException {
        repositories.requireCurrentRepository().checkout(name);
        repositories.markChanged();
    }

    @Override
    public void merge(String branchName) throws DomainException {
        repositories.requireCurrentRepository().merge(branchName, clock.instant());
        repositories.markChanged();
    }
}
