package ch.supsi.minigit.frontend.model.event;

import static ch.supsi.minigit.frontend.model.event.EventRecorder.SOURCE;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ModelEventsTest {
    @Test
    void filesChangedEventKeepsACopyOfTheNames() {
        List<String> names = new ArrayList<>(List.of("a.txt"));
        FilesChangedEvent event = new FilesChangedEvent(SOURCE, names);

        names.add("b.txt");

        assertEquals(List.of("a.txt"), event.fileNames());
        assertThrows(UnsupportedOperationException.class, () -> event.fileNames().add("c.txt"));
    }

    @Test
    void eventsRejectMissingData() {
        assertThrows(NullPointerException.class, () -> new RepositoryChangedEvent(SOURCE, false, null));
        assertThrows(NullPointerException.class, () -> new FilesChangedEvent(SOURCE, null));
        assertThrows(NullPointerException.class, () -> new OperationCompletedEvent(SOURCE, null));
        assertThrows(NullPointerException.class, () -> new CommandExecutedEvent(SOURCE, null));
    }

    @Test
    void notificationEventsAreEqualWhenTheyCarryTheSameDataWhateverTheSource() {
        Object other = new Object();

        assertEquals(new RepositoryChangedEvent(SOURCE, true, "main"), new RepositoryChangedEvent(other, true, "main"));
        assertNotEquals(new RepositoryChangedEvent(SOURCE, true, "main"), new RepositoryChangedEvent(SOURCE, true, "dev"));
        assertEquals(new FilesChangedEvent(SOURCE, List.of("a.txt")), new FilesChangedEvent(other, List.of("a.txt")));
        assertNotEquals(new FilesChangedEvent(SOURCE, List.of("a.txt")), new FilesChangedEvent(SOURCE, List.of("a.txt"), List.of("a.txt")));
        assertEquals(new FileSelectionRejectedEvent(SOURCE, "a.txt"), new FileSelectionRejectedEvent(other, "a.txt"));
        assertEquals(new CurrentFileChangedEvent(SOURCE, "a.txt", "x"), new CurrentFileChangedEvent(other, "a.txt", "x"));
        assertNotEquals(new CurrentFileChangedEvent(SOURCE, "a.txt", "x"), new CurrentFileChangedEvent(SOURCE, "a.txt", "y"));
    }

    @Test
    void eventsOfDifferentTypesAreNeverEqual() {
        assertNotEquals(new FileSelectionRejectedEvent(SOURCE, "a.txt"), new CurrentFileChangedEvent(SOURCE, "a.txt", ""));
    }
}
