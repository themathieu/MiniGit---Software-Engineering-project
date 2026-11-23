package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.FileStatus;

import java.util.List;

public interface VersionControlService {

    void commit(String message, List<String> names) throws DomainException;

    List<FileStatus> branchStatus() throws DomainException;

    List<String> listBranches() throws DomainException;

    String currentBranchName() throws DomainException;

    void createBranch(String name) throws DomainException;

    void deleteBranch(String name) throws DomainException;

    void checkout(String name) throws DomainException;

    void merge(String branchName) throws DomainException;
}
