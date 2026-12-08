package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.UnsavedChanges;

import java.util.Objects;
import java.util.function.BooleanSupplier;

// knows only the model handler: the views are refreshed by the events the model publishes
public class RepositoryController implements RepositoryEventController {

    private final RepositoryEventHandler repositoryModel;
    private final UnsavedChanges unsavedChanges;
    private final BooleanSupplier confirmation;


    public RepositoryController(RepositoryEventHandler repositoryModel, UnsavedChanges unsavedChanges, BooleanSupplier confirmation) {
        this.repositoryModel = Objects.requireNonNull(repositoryModel, "repositoryModel must not be null");
        this.unsavedChanges = Objects.requireNonNull(unsavedChanges, "unsavedChanges must not be null");
        this.confirmation = Objects.requireNonNull(confirmation, "confirmation must not be null");
    }

    @Override
    public void createRepository() {
        if (!this.canDiscardUnsavedChanges()) {
            return;
        }
        this.repositoryModel.createRepository();
    }

    @Override
    public void createBranch(String branchName) {
        this.repositoryModel.createBranch(branchName);
    }

    @Override
    public void saveRepository() {
        this.repositoryModel.saveRepository();
    }

    @Override
    public void saveRepositoryAs(String location) {
        this.repositoryModel.saveRepositoryAs(location);
    }

    @Override
    public void openRepository(String location) {
        if (!this.canDiscardUnsavedChanges()) {
            return;
        }
        this.repositoryModel.openRepository(location);
    }

    private boolean canDiscardUnsavedChanges() {
        return !this.unsavedChanges.hasUnsavedChanges() || this.confirmation.getAsBoolean();
    }

    @Override
    public boolean hasSaveLocation() {
        return this.repositoryModel.hasSaveLocation();
    }

}