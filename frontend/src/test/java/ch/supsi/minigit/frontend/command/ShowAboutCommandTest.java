package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.backend.dataaccess.PropertiesBuildInfoDao;
import ch.supsi.minigit.frontend.controller.BuildInfoEventController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowAboutCommandTest {

    private final BuildInfoEventController receiver = mock(BuildInfoEventController.class);

    @Test
    void thePopupShowsClientAndBackendBuildInfo() {
        BuildInfo client = new BuildInfo("1.0-client", "2026-12-02 20:00");
        BuildInfo backend = new BuildInfo("1.0-backend", "2026-12-02 19:55");
        when(receiver.clientBuildInfo()).thenReturn(client);
        when(receiver.backendBuildInfo()).thenReturn(backend);
        List<List<BuildInfo>> shown = new ArrayList<>();

        new ShowAboutCommand(receiver, (c, b) -> shown.add(List.of(c, b))).execute();

        assertEquals(List.of(List.of(client, backend)), shown);
        verify(receiver).clientBuildInfo();
        verify(receiver).backendBuildInfo();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void frontendBuildPropertiesResourceIsReadableWithoutUnresolvedPlaceholders() {
        BuildInfo info = new PropertiesBuildInfoDao("/frontend-build.properties").load();

        assertFalse(info.version().isBlank());
        assertFalse(info.buildDate().isBlank());
        assertFalse(info.version().contains("${"));
        assertFalse(info.buildDate().contains("${"));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new ShowAboutCommand(null, (c, b) -> {}));
        assertThrows(NullPointerException.class, () -> new ShowAboutCommand(receiver, null));
    }
}
