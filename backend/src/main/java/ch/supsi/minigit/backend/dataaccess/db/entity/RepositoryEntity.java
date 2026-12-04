package ch.supsi.minigit.backend.dataaccess.db.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

// A repository saved in the database
@Entity
@Table(name = "repositories")
public class RepositoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "label", nullable = false, unique = true)
    private String label;

    @Column(name = "current_branch", nullable = false)
    private String currentBranch;

    // the branches in creation order (branch -l), saved and deleted with the repository
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "repository_id", nullable = false)
    @OrderColumn(name = "list_index")
    private List<BranchEntity> branches = new ArrayList<>();

    protected RepositoryEntity() {
        // for JPA
    }

    RepositoryEntity(String label, String currentBranch, List<BranchEntity> branches) {
        this.label = label;
        this.currentBranch = currentBranch;
        this.branches = branches == null ? null : new ArrayList<>(branches);
    }

    String getLabel() {
        return label;
    }

    String getCurrentBranch() {
        return currentBranch;
    }

    List<BranchEntity> getBranches() {
        return branches;
    }
}
