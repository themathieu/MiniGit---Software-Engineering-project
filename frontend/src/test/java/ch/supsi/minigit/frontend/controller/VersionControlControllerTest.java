package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.VersionControlEventHandler;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class VersionControlControllerTest {

    @Test
    void commitAsksTheModelWithTheSameMessageAndFiles() {
        VersionControlEventHandler model = mock(VersionControlEventHandler.class);
        VersionControlController controller = new VersionControlController(model);

        controller.commit("first", List.of("a.txt", "b.txt"));

        verify(model).commit("first", List.of("a.txt", "b.txt"));
        verifyNoMoreInteractions(model);
    }
}
