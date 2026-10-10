package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;

import java.util.Optional;

public interface RepositoryService {

    void createRepository(String name) throws DomainException;
    Optional<Repository> getCurrentRepository();
}
