package ch.supsi.minigit.frontend.command;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommitRequestTest {

    @Test
    void keepsTheMessageAndTheFiles() {
        CommitRequest request = new CommitRequest("first", List.of("a.txt", "b.txt"));

        assertEquals("first", request.message());
        assertEquals(List.of("a.txt", "b.txt"), request.fileNames());
    }

    @Test
    void keepsAnEmptyMessageAndAnEmptySelectionForTheBackendToRefuse() {
        CommitRequest request = new CommitRequest("", List.of());

        assertEquals("", request.message());
        assertTrue(request.fileNames().isEmpty());
    }

    @Test
    void theFilesCannotBeChangedFromOutside() {
        List<String> files = new ArrayList<>(List.of("a.txt"));
        CommitRequest request = new CommitRequest("first", files);

        files.add("b.txt");

        assertEquals(List.of("a.txt"), request.fileNames());
        assertThrows(UnsupportedOperationException.class, () -> request.fileNames().add("c.txt"));
    }

    @Test
    void rejectsANullMessageOrNullFiles() {
        assertThrows(NullPointerException.class, () -> new CommitRequest(null, List.of("a.txt")));
        assertThrows(NullPointerException.class, () -> new CommitRequest("first", null));
    }
}
