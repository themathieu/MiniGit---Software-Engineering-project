package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Repository {

    public static final String DEFAULT_BRANCH_NAME = "main";
    public static final String DUPLICATE_BRANCH_KEY = "error.branch.duplicate";
    public static final String UNKNOWN_BRANCH_KEY = "error.branch.unknown";
    public static final String UNCOMMITTED_CHANGES_KEY = "error.branch.uncommitted.changes";
    public static final String DELETE_MAIN_BRANCH_KEY = "error.branch.delete.main";
    public static final String DELETE_CURRENT_BRANCH_KEY = "error.branch.delete.current";

    private final List<Branch> branches = new ArrayList<>();
    private Branch currentBranch;

    public Repository() throws DomainException {
        this.currentBranch = new Branch(DEFAULT_BRANCH_NAME);
        this.branches.add(currentBranch);
    }

    private Repository(List<Branch> branches, Branch currentBranch) {
        this.branches.addAll(branches);
        this.currentBranch = currentBranch;
    }

    // Rebuild a repository as it was saved
    public static Repository restore(List<Branch> branches, String currentBranchName) throws DomainException {
        Objects.requireNonNull(branches, "branches cannot be null");
        Objects.requireNonNull(currentBranchName, "currentBranchName cannot be null");

        List<Branch> restored = new ArrayList<>();
        for (Branch branch : branches) {
            if (restored.contains(branch)) {
                throw new DomainException(DUPLICATE_BRANCH_KEY, branch.getName());
            }
            restored.add(branch);
        }

        branchNamed(restored, DEFAULT_BRANCH_NAME);
        return new Repository(restored, branchNamed(restored, currentBranchName));
    }

    public List<Branch> getBranches() {
        return List.copyOf(branches);
    }

    public Branch getCurrentBranch() {
        return currentBranch;
    }

    public void addBranch(Branch branch) throws DomainException {
        if (branches.contains(branch)) {
            throw new DomainException(DUPLICATE_BRANCH_KEY, branch.getName());
        }
        branches.add(branch);
    }

    public void setCurrentBranch(Branch branch) throws DomainException {
        if (!branches.contains(branch)) {
            throw new DomainException(UNKNOWN_BRANCH_KEY, branch.getName());
        }
        this.currentBranch = branch;
    }

    public Branch createBranch(String name) throws DomainException {
        Names.requireValid(name);
        for (Branch b : branches) {
            if (b.getName().equals(name)) {
                throw new DomainException(DUPLICATE_BRANCH_KEY, name);
            }
        }
        if (currentBranch.hasChangesToCommit()) {
            throw new DomainException(UNCOMMITTED_CHANGES_KEY, currentBranch.getName());
        }
        Branch newBranch = new Branch(name, currentBranch);
        branches.add(newBranch);
        this.currentBranch = newBranch;
        return newBranch;
    }

    public void deleteBranch(String name) throws DomainException {
        Branch branch = findBranch(name);

        if (branch.getName().equals(DEFAULT_BRANCH_NAME)) {
            throw new DomainException(DELETE_MAIN_BRANCH_KEY, name);
        }
        if (branch.equals(currentBranch)) {
            throw new DomainException(DELETE_CURRENT_BRANCH_KEY, name);
        }
        branches.remove(branch);
    }


    private Branch findBranch(String name) throws DomainException {
        return branchNamed(branches, name);
    }

    private static Branch branchNamed(List<Branch> branches, String name) throws DomainException {
        return branches.stream()
                .filter(b -> b.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new DomainException(UNKNOWN_BRANCH_KEY, name));
    }

    public void checkout(String name) throws DomainException {
        Branch target = findBranch(name);
        if (currentBranch.hasChangesToCommit()) {
            throw new DomainException(UNCOMMITTED_CHANGES_KEY, currentBranch.getName());
        }
        this.currentBranch = target;
    }

    public Commit merge(String branchName, String message, Instant timestamp) throws DomainException {
        Objects.requireNonNull(message, "message cannot be null");
        Objects.requireNonNull(timestamp, "timestamp cannot be null");

        Names.requireValid(branchName);
        Branch target = findBranch(branchName);
        return currentBranch.merge(target, message, timestamp);
    }

    public Commit merge(String branchName, Instant timestamp) throws DomainException {
        return merge(branchName, "Merge branch " + branchName, timestamp);
    }
}
