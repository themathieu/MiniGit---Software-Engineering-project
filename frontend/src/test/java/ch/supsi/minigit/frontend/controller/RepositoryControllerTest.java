package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepositoryControllerTest {

    private final RepositoryEventHandler model = mock(RepositoryEventHandler.class);
    private final AtomicBoolean asked = new AtomicBoolean();

    private RepositoryController controller(boolean confirmed) {
        return new RepositoryController(model, () -> {
            asked.set(true);
            return confirmed;
        });
    }

    @Test
    void createRepositoryWithoutUnsavedChangesCreatesWithoutAsking() {
        when(model.hasUnsavedChanges()).thenReturn(false);

        controller(false).createRepository();

        assertFalse(asked.get());
        verify(model).hasUnsavedChanges();
        verify(model).createRepository();
        verifyNoMoreInteractions(model);
    }

    @Test
    void createRepositoryWithUnsavedChangesCreatesWhenUserConfirms() {
        when(model.hasUnsavedChanges()).thenReturn(true);

        controller(true).createRepository();

        assertTrue(asked.get());
        verify(model).hasUnsavedChanges();
        verify(model).createRepository();
        verifyNoMoreInteractions(model);
    }

    @Test
    void createRepositoryWithUnsavedChangesDoesNothingWhenUserSaysNo() {
        when(model.hasUnsavedChanges()).thenReturn(true);

        controller(false).createRepository();

        assertTrue(asked.get());
        verify(model).hasUnsavedChanges();
        verify(model, never()).createRepository();
        verifyNoMoreInteractions(model);
    }

    @Test
    void createBranchAsksTheModelWithTheGivenName() {
        controller(false).createBranch("dev");

        verify(model).createBranch("dev");
        verifyNoMoreInteractions(model);
    }

    @Test
    void saveRepositoryAsksTheModel() {
        controller(false).saveRepository();

        verify(model).saveRepository();
        verifyNoMoreInteractions(model);
    }

    @Test
    void saveRepositoryAsAsksTheModelWithTheGivenLocation() {
        controller(false).saveRepositoryAs("project");

        verify(model).saveRepositoryAs("project");
        verifyNoMoreInteractions(model);
    }

    @Test
    void openRepositoryWithoutUnsavedChangesOpensWithoutAsking() {
        when(model.hasUnsavedChanges()).thenReturn(false);

        controller(false).openRepository("project");

        assertFalse(asked.get());
        verify(model).hasUnsavedChanges();
        verify(model).openRepository("project");
        verifyNoMoreInteractions(model);
    }

    @Test
    void openRepositoryWithUnsavedChangesOpensWhenUserConfirms() {
        when(model.hasUnsavedChanges()).thenReturn(true);

        controller(true).openRepository("project");

        assertTrue(asked.get());
        verify(model).hasUnsavedChanges();
        verify(model).openRepository("project");
        verifyNoMoreInteractions(model);
    }

    @Test
    void openRepositoryWithUnsavedChangesDoesNothingWhenUserSaysNo() {
        when(model.hasUnsavedChanges()).thenReturn(true);

        controller(false).openRepository("project");

        assertTrue(asked.get());
        verify(model).hasUnsavedChanges();
        verify(model, never()).openRepository(anyString());
        verifyNoMoreInteractions(model);
    }

    @Test
    void hasSaveLocationIsTheAnswerOfTheModel() {
        when(model.hasSaveLocation()).thenReturn(true);

        assertTrue(controller(false).hasSaveLocation());
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new RepositoryController(null, () -> true));
        assertThrows(NullPointerException.class, () -> new RepositoryController(model, null));
    }
}
