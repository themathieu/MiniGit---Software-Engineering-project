package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ExitHandler;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExitControllerTest {

    private final ExitHandler model = mock(ExitHandler.class);
    private final AtomicBoolean asked = new AtomicBoolean();

    private ExitController controller(boolean confirmed) {
        return new ExitController(model, () -> {
            asked.set(true);
            return confirmed;
        });
    }

    @Test
    void withoutUnsavedChangesQuitsWithoutAsking() {
        when(model.hasUnsavedChanges()).thenReturn(false);

        controller(false).quit();

        assertFalse(asked.get());
        verify(model).quit();
    }

    @Test
    void withUnsavedChangesQuitsWhenTheUserConfirms() {
        when(model.hasUnsavedChanges()).thenReturn(true);

        controller(true).quit();

        assertTrue(asked.get());
        verify(model).quit();
    }

    @Test
    void withUnsavedChangesStaysOpenWhenTheUserSaysNo() {
        when(model.hasUnsavedChanges()).thenReturn(true);

        controller(false).quit();

        assertTrue(asked.get());
        verify(model, never()).quit();
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new ExitController(null, () -> true));
        assertThrows(NullPointerException.class, () -> new ExitController(model, null));
    }
}
