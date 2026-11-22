package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.FileStatus;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.util.List;
import java.util.Optional;

public interface RepositoryService {

    String NO_ACTIVE_REPOSITORY = "error.repository.none";

    void createRepository() throws DomainException;
    Optional<Repository> getCurrentRepository();

    /**
     * Guard for every repository-dependent operation.
     * @return the active repository
     * @throws DomainException with key @value NO_ACTIVE_REPOSITORY if no repository is active
     */
    Repository requireCurrentRepository() throws DomainException;

    void addFiles(List<String> names) throws DomainException;

    List<TextFile> listFiles(List<String> names) throws DomainException;

    default List<TextFile> listFiles() throws DomainException {
        return listFiles(List.of());
    }

    void removeFiles(List<String> names) throws DomainException;

    String readFile(String name) throws DomainException;

    void saveFile(String name, String content) throws DomainException;

    void commit(String message, List<String> names) throws DomainException;

    List<FileStatus> branchStatus() throws DomainException;

    void createBranch(String name) throws DomainException;

    void deleteBranch(String name) throws DomainException;

    void checkout(String name) throws DomainException;
}
