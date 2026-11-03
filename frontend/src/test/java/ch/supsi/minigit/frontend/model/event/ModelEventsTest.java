package ch.supsi.minigit.frontend.model.event;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ModelEventsTest {
    @Test
    void filesChangedEventKeepsACopyOfTheNames() {
        List<String> names = new ArrayList<>(List.of("a.txt"));
        FilesChangedEvent event = new FilesChangedEvent(names);

        names.add("b.txt");

        assertEquals(List.of("a.txt"), event.fileNames());
        assertThrows(UnsupportedOperationException.class, () -> event.fileNames().add("c.txt"));
    }

    @Test
    void eventsRejectMissingData() {
        assertThrows(NullPointerException.class, () -> new RepositoryChangedEvent(false, null));
        assertThrows(NullPointerException.class, () -> new FilesChangedEvent(null));
        assertThrows(NullPointerException.class, () -> new OperationCompletedEvent(null));
        assertThrows(NullPointerException.class, () -> new CommandExecutedEvent(null));
    }
}
