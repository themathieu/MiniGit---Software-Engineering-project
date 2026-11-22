package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.FileStatus;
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
    public void createRepository() throws DomainException {
        this.currentRepository = new Repository();
    }

    @Override
    public Optional<Repository> getCurrentRepository() {
        return Optional.ofNullable(currentRepository);
    }

    @Override
    public Repository requireCurrentRepository() throws DomainException {
        if (currentRepository == null)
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

    @Override
    public List<TextFile> listFiles(List<String> names) throws DomainException {
        Objects.requireNonNull(names, "names must not be null");
        Branch branch = requireCurrentRepository().getCurrentBranch();

        if (names.isEmpty()) {
            return List.copyOf(branch.getFiles());
        }

        Set<String> requested = new LinkedHashSet<>(names);
        for (String name : requested) {
            if (!branch.containsFile(name)) {
                throw new DomainException(Branch.UNKNOWN_FILE_KEY, name);
            }
        }
        return branch.getFiles().stream()
                .filter(file -> requested.contains(file.getName()))
                .toList();
    }

    @Override
    public void removeFiles(List<String> names) throws DomainException {
        Objects.requireNonNull(names, "names must not be null");
        Branch branch = requireCurrentRepository().getCurrentBranch();

        Set<String> requested = new LinkedHashSet<>(names);
        for (String name : requested) {
            if (!branch.containsFile(name)) {
                throw new DomainException(Branch.UNKNOWN_FILE_KEY, name);
            }
        }
        for (String name : requested) {
            branch.removeFile(name);
        }
    }

    @Override
    public String readFile(String name) throws DomainException {
        Objects.requireNonNull(name, "name must not be null");
        Branch branch = requireCurrentRepository().getCurrentBranch();

        if (!branch.containsFile(name)) {
            throw new DomainException(Branch.UNKNOWN_FILE_KEY, name);
        }

        return branch.findFile(name)
                .map(TextFile::getContent)
                .orElseThrow(() -> new DomainException(Branch.UNKNOWN_FILE_KEY, name));
    }

    @Override
    public void saveFile(String name, String content) throws DomainException {
        Objects.requireNonNull(name, "name cannot be null");
        Objects.requireNonNull(content, "content cannot be null");
        Branch branch = requireCurrentRepository().getCurrentBranch();

        if (!branch.containsFile(name)) {
            throw new DomainException(Branch.UNKNOWN_FILE_KEY, name);
        }

        TextFile file = branch.findFile(name)
                .orElseThrow(() -> new DomainException(Branch.UNKNOWN_FILE_KEY, name));

        file.setContent(content);
    }

    @Override
    public void commit(String message, List<String> names) throws DomainException {
        Objects.requireNonNull(message, "message cannot be null");
        Objects.requireNonNull(names, "names cannot be null");
        requireCurrentRepository().getCurrentBranch().commit(message, names, clock.instant());
    }

    @Override
    public List<FileStatus> branchStatus() throws DomainException {
        return requireCurrentRepository().getCurrentBranch().status();
    }

    @Override
    public void createBranch(String name) throws DomainException {
        requireCurrentRepository().createBranch(name);
    }

    @Override
    public void deleteBranch(String name) throws DomainException {
        requireCurrentRepository().deleteBranch(name);
    }

    @Override
    public void checkout(String name) throws DomainException {
        requireCurrentRepository().checkout(name);
    }
}