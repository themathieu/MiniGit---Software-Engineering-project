package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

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
    void applicationInfoPassesClientBuildInfoToTheBackendFacade() {
        ApplicationInfo expected = new ApplicationInfo(
                "MiniGit", List.of("Alice", "Bob"), "1.0",
                clientBuildInfo, new BuildInfo("1.0", "2026-12-02 19:55"));
        when(backend.applicationInfo(clientBuildInfo)).thenReturn(expected);

        assertEquals(expected, model.applicationInfo());
        verify(backend).applicationInfo(clientBuildInfo);
    }

    @Test
    void nullCollaboratorsAreRejected() {
        assertThrows(NullPointerException.class, () -> new BuildInfoModel(null, backend));
        assertThrows(NullPointerException.class, () -> new BuildInfoModel(clientBuildInfo, null));
    }
}
