package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.ArrayList;
import java.util.List;

public class Repository {

    public static final String DEFAULT_BRANCH_NAME = "main";
    public static final String DUPLICATE_BRANCH_KEY = "error.branch.duplicate";
    public static final String UNKNOWN_BRANCH_KEY = "error.branch.unknown";

    private final String name;
    private final List<Branch> branches = new ArrayList<>();
    private Branch currentBranch;

    public Repository(String name) throws DomainException {
        this.name = Names.requireValid(name);
        this.currentBranch = new Branch(DEFAULT_BRANCH_NAME);
        this.branches.add(currentBranch);
    }

    public String getName() {
        return name;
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
}
