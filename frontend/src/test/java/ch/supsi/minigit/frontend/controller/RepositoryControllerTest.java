package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.model.UnsavedChanges;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositoryControllerTest {

    private final RepositoryEventHandler model = mock(RepositoryEventHandler.class);
    private final UnsavedChanges unsavedChanges = mock(UnsavedChanges.class);
    private final AtomicBoolean asked = new AtomicBoolean();

    private RepositoryController controller(boolean confirmed) {
        return new RepositoryController(model, unsavedChanges, () -> {
            asked.set(true);
            return confirmed;
        });
    }

    @Test
    void createRepositoryWithoutUnsavedChangesCreatesWithoutAsking() {
        when(unsavedChanges.hasUnsavedChanges()).thenReturn(false);

        controller(false).createRepository();

        assertFalse(asked.get());
        verify(model).createRepository();
    }

    @Test
    void createRepositoryWithUnsavedChangesCreatesWhenUserConfirms() {
        when(unsavedChanges.hasUnsavedChanges()).thenReturn(true);

        controller(true).createRepository();

        assertTrue(asked.get());
        verify(model).createRepository();
    }

    @Test
    void createRepositoryWithUnsavedChangesDoesNothingWhenUserSaysNo() {
        when(unsavedChanges.hasUnsavedChanges()).thenReturn(true);

        controller(false).createRepository();

        assertTrue(asked.get());
        verifyNoInteractions(model);
    }

    @Test
    void createBranchAsksTheModelWithTheGivenName() {
        controller(false).createBranch("dev");

        verify(model).createBranch("dev");
        verifyNoInteractions(unsavedChanges);
    }

    @Test
    void saveRepositoryAsksTheModel() {
        controller(false).saveRepository();

        verify(model).saveRepository();
    }

    @Test
    void saveRepositoryAsAsksTheModelWithTheGivenLocation() {
        controller(false).saveRepositoryAs("project");

        verify(model).saveRepositoryAs("project");
    }

    @Test
    void openRepositoryWithoutUnsavedChangesOpensWithoutAsking() {
        when(unsavedChanges.hasUnsavedChanges()).thenReturn(false);

        controller(false).openRepository("project");

        assertFalse(asked.get());
        verify(model).openRepository("project");
    }

    @Test
    void openRepositoryWithUnsavedChangesOpensWhenUserConfirms() {
        when(unsavedChanges.hasUnsavedChanges()).thenReturn(true);

        controller(true).openRepository("project");

        assertTrue(asked.get());
        verify(model).openRepository("project");
    }

    @Test
    void openRepositoryWithUnsavedChangesDoesNothingWhenUserSaysNo() {
        when(unsavedChanges.hasUnsavedChanges()).thenReturn(true);

        controller(false).openRepository("project");

        assertTrue(asked.get());
        verifyNoInteractions(model);
    }

    @Test
    void hasSaveLocationIsTheAnswerOfTheModel() {
        when(model.hasSaveLocation()).thenReturn(true);

        assertTrue(controller(false).hasSaveLocation());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new RepositoryController(null, unsavedChanges, () -> true));
        assertThrows(NullPointerException.class, () -> new RepositoryController(model, null, () -> true));
        assertThrows(NullPointerException.class, () -> new RepositoryController(model, unsavedChanges, null));
    }
}
