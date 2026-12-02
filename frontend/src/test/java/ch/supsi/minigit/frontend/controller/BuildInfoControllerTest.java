package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.frontend.model.BuildInfoEventHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuildInfoControllerTest {

    private final BuildInfoEventHandler model = mock(BuildInfoEventHandler.class);
    private final BuildInfoController controller = new BuildInfoController(model);

    @Test
    void clientBuildInfoComesFromTheModel() {
        BuildInfo expected = new BuildInfo("1.0", "2026-12-02 20:00");
        when(model.clientBuildInfo()).thenReturn(expected);

        assertEquals(expected, controller.clientBuildInfo());
        verify(model).clientBuildInfo();
    }

    @Test
    void backendBuildInfoComesFromTheModel() {
        BuildInfo expected = new BuildInfo("1.0", "2026-12-02 19:55");
        when(model.backendBuildInfo()).thenReturn(expected);

        assertEquals(expected, controller.backendBuildInfo());
        verify(model).backendBuildInfo();
    }

    @Test
    void aNullModelIsRejected() {
        assertThrows(NullPointerException.class, () -> new BuildInfoController(null));
    }
}
