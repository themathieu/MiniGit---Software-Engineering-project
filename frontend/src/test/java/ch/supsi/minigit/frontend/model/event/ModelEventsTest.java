package ch.supsi.minigit.frontend.model.event;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import ch.supsi.minigit.backend.application.PendingChange;
import ch.supsi.minigit.backend.application.PendingFile;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ModelEventsTest {
    @Test
    void filesChangedEventKeepsACopyOfTheNamesAndPendingFiles() {
        List<String> names = new ArrayList<>(List.of("a.txt"));
        List<PendingFile> pending = new ArrayList<>(List.of(new PendingFile("a.txt", PendingChange.NEW)));
        FilesChangedEvent event = new FilesChangedEvent(SOURCE, names, pending);

        names.add("b.txt");
        pending.add(new PendingFile("b.txt", PendingChange.REMOVED));

        assertEquals(List.of("a.txt"), event.fileNames());
        assertEquals(List.of(new PendingFile("a.txt", PendingChange.NEW)), event.pendingFiles());
        assertThrows(UnsupportedOperationException.class, () -> event.fileNames().add("c.txt"));
        assertThrows(UnsupportedOperationException.class,
                () -> event.pendingFiles().add(new PendingFile("c.txt", PendingChange.NEW)));
    }

    @Test
    void eventsRejectMissingData() {
        assertThrows(NullPointerException.class, () -> new RepositoryChangedEvent(SOURCE, false, null));
        assertThrows(NullPointerException.class, () -> new FilesChangedEvent(SOURCE, null));
        assertThrows(NullPointerException.class, () -> new FilesChangedEvent(SOURCE, List.of("a.txt"), null));
        assertThrows(NullPointerException.class, () -> new OperationCompletedEvent(SOURCE, null));
        assertThrows(NullPointerException.class, () -> new CommandExecutedEvent(SOURCE, null));
    }

    @Test
    void notificationEventsAreEqualWhenTheyCarryTheSameDataWhateverTheSource() {
        Object other = new Object();

        assertEquals(new RepositoryChangedEvent(SOURCE, true, "main"), new RepositoryChangedEvent(other, true, "main"));
        assertNotEquals(new RepositoryChangedEvent(SOURCE, true, "main"), new RepositoryChangedEvent(SOURCE, true, "dev"));
        assertEquals(new FilesChangedEvent(SOURCE, List.of("a.txt")), new FilesChangedEvent(other, List.of("a.txt")));
        assertNotEquals(new FilesChangedEvent(SOURCE, List.of("a.txt")),
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.NEW))));
        assertNotEquals(
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.NEW))),
                new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of(new PendingFile("a.txt", PendingChange.MODIFIED))));
        assertEquals(new FileSelectionRejectedEvent(SOURCE, "a.txt"), new FileSelectionRejectedEvent(other, "a.txt"));
        assertEquals(new CurrentFileChangedEvent(SOURCE, "a.txt", "x"), new CurrentFileChangedEvent(other, "a.txt", "x"));
        assertNotEquals(new CurrentFileChangedEvent(SOURCE, "a.txt", "x"), new CurrentFileChangedEvent(SOURCE, "a.txt", "y"));
    }

    @Test
    void eventsOfDifferentTypesAreNeverEqual() {
        assertNotEquals(new FileSelectionRejectedEvent(SOURCE, "a.txt"), new CurrentFileChangedEvent(SOURCE, "a.txt", ""));
    }
}
