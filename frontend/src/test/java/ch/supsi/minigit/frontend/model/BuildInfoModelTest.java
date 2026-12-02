package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BuildInfoModelTest {

    private final BuildInfo clientBuildInfo = new BuildInfo("1.0", "2026-12-02 20:00");
    private final MiniGitApplication backend = mock(MiniGitApplication.class);
    private final BuildInfoModel model = new BuildInfoModel(clientBuildInfo, backend);

    @Test
    void clientBuildInfoReturnsTheClientBuildInfo() {
        assertEquals(clientBuildInfo, model.clientBuildInfo());
        verifyNoInteractions(backend);
    }

    @Test
    void backendBuildInfoComesFromTheBackendFacade() {
        BuildInfo expected = new BuildInfo("1.0", "2026-12-02 19:55");
        when(backend.backendBuildInfo()).thenReturn(expected);

        assertEquals(expected, model.backendBuildInfo());
        verify(backend).backendBuildInfo();
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new BuildInfoModel(null, backend));
        assertThrows(NullPointerException.class, () -> new BuildInfoModel(clientBuildInfo, null));
    }
}
