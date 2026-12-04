package ch.supsi.minigit.backend.dataaccess.db.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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

// A branch of a saved repository
@Entity
@Table(name = "branhces")
public class BranchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @ElementCollection
    @CollectionTable(name = "branch_files", joinColumns = @JoinColumn(name = "branch_id"))
    @OrderColumn(name = "list_index")
    private List<FileEmbeddable> files = new ArrayList<>();

    // the commits belong to the branch: saved and deleted with it
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "branch_id", nullable = false)
    @OrderColumn(name = "list_index")
    private List<CommitEntity> commits = new ArrayList<>();

    protected BranchEntity() {
        // for JPA
    }

    BranchEntity(String name, List<FileEmbeddable> files, List<CommitEntity> commits) {
        this.name = name;
        this.files = files == null ? null : new ArrayList<>(files);
        this.commits = commits == null ? null : new ArrayList<>(commits);
    }

    String getName() {
        return name;
    }

    List<FileEmbeddable> getFiles() {
        return files;
    }

    List<CommitEntity> getCommits() {
        return commits;
    }
}
