package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.time.Clock;
import java.util.*;

public class DefaultRepositoryService implements RepositoryService {

    private final Clock clock;

    private Repository currentRepository;

    public DefaultRepositoryService() {
        this(Clock.systemUTC());
    }

    public DefaultRepositoryService(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public void createRepository(String name) throws DomainException {
        this.currentRepository = new Repository(name);
    }

    @Override
    public Optional<Repository> getCurrentRepository() {
        return Optional.ofNullable(currentRepository);
    }

    @Override
    public Repository requireCurrentRepository() throws DomainException {
        if(currentRepository == null)
            throw new DomainException(NO_ACTIVE_REPOSITORY);
        return currentRepository;
    }

    @Override
    public void addFiles(java.util.List<String> names) throws DomainException {
        Objects.requireNonNull(names, "names cannot be null");
        Branch branch = requireCurrentRepository().getCurrentBranch();

        List<TextFile> newFiles = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String name : names) {
            TextFile file = new TextFile(name, clock);
            if (branch.containsFile(name) || !seen.add(name)) {
                throw new DomainException(Branch.DUPLICATE_FILE_KEY, name);
            }
            newFiles.add(file);
        }
        for (TextFile file : newFiles) {
            branch.addFile(file);
        }
    }
}
