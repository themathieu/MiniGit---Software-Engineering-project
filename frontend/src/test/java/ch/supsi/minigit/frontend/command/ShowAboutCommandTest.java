package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.application.BuildInfo;
import ch.supsi.minigit.frontend.controller.BuildInfoEventController;
import ch.supsi.minigit.frontend.di.TestBackends;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShowAboutCommandTest {

    private final BuildInfoEventController receiver = mock(BuildInfoEventController.class);

    @Test
    void thePopupShowsApplicationInfo() {
        ApplicationInfo expected = new ApplicationInfo(
                "MiniGit",
                List.of("Anxhelo Alla", "Dennis Brancaleoni", "Matteo Dossi"),
                "1.0",
                new BuildInfo("1.0-client", "2026-12-02 20:00"),
                new BuildInfo("1.0-backend", "2026-12-02 19:55"));
        when(receiver.applicationInfo()).thenReturn(expected);
        List<ApplicationInfo> shown = new ArrayList<>();

        new ShowAboutCommand(receiver, shown::add).execute();

        assertEquals(List.of(expected), shown);
        verify(receiver).applicationInfo();
        verifyNoMoreInteractions(receiver);
    }

    @Test
    void frontendBuildPropertiesResourceIsReadableWithoutUnresolvedPlaceholders() {
        BuildInfo info = TestBackends.withDefaultPreferences().miniGit().buildInfo("/frontend-build.properties");

        assertFalse(info.version().isBlank());
        assertFalse(info.buildDate().isBlank());
        assertFalse(info.version().contains("${"));
        assertFalse(info.buildDate().contains("${"));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new ShowAboutCommand(null, info -> {}));
        assertThrows(NullPointerException.class, () -> new ShowAboutCommand(receiver, null));
    }
}
