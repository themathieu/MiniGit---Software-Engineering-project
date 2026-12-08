package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Branch;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class DefaultFileService implements FileService {

    private final RepositoryService repositories;
    private final Clock clock;

    public DefaultFileService(RepositoryService repositories) {
        this(repositories, Clock.systemUTC());
    }

    public DefaultFileService(RepositoryService repositories, Clock clock) {
        this.repositories = Objects.requireNonNull(repositories, "repositories cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public void addFiles(List<String> names) throws DomainException {
        Objects.requireNonNull(names, "names cannot be null");
        Branch branch = currentBranch();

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

        repositories.markChanged();
    }

    @Override
    public List<TextFile> listFiles(List<String> names) throws DomainException {
        Objects.requireNonNull(names, "names must not be null");
        Branch branch = currentBranch();

        if (names.isEmpty()) {
            return List.copyOf(branch.getFiles());
        }

        Set<String> requested = requireExisting(branch, names);
        return branch.getFiles().stream()
                .filter(file -> requested.contains(file.getName()))
                .toList();
    }

    @Override
    public void removeFiles(List<String> names) throws DomainException {
        Objects.requireNonNull(names, "names must not be null");
        Branch branch = currentBranch();

        Set<String> requested = requireExisting(branch, names);
        for (String name : requested) {
            branch.removeFile(name);
        }

        repositories.markChanged();
    }

    @Override
    public String readFile(String name) throws DomainException {
        Objects.requireNonNull(name, "name must not be null");
        Branch branch = currentBranch();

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
        Branch branch = currentBranch();

        if (!branch.containsFile(name)) {
            throw new DomainException(Branch.UNKNOWN_FILE_KEY, name);
        }

        TextFile file = branch.findFile(name)
                .orElseThrow(() -> new DomainException(Branch.UNKNOWN_FILE_KEY, name));

        file.setContent(content);
        repositories.markChanged();
    }

    private Branch currentBranch() throws DomainException {
        return repositories.requireCurrentRepository().getCurrentBranch();
    }

    private static Set<String> requireExisting(Branch branch, List<String> names) throws DomainException {
        Set<String> requested = new LinkedHashSet<>(names);
        for (String name : requested) {
            if (!branch.containsFile(name)) {
                throw new DomainException(Branch.UNKNOWN_FILE_KEY, name);
            }
        }
        return requested;
    }
}
