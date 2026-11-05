package ch.supsi.minigit.backend.application;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileListResultTest {

    @Test
    void aSuccessfulResultHoldsTheFilesAndNoError() {
        FileListResult result = FileListResult.of(List.of(new FileInfo("a.txt")));

        assertTrue(result.success());
        assertEquals(List.of(new FileInfo("a.txt")), result.files());
        assertEquals(Optional.empty(), result.error());
    }

    @Test
    void theFilesAreACopyThatCannotBeChanged() {
        List<FileInfo> files = new ArrayList<>(List.of(new FileInfo("a.txt")));
        FileListResult result = FileListResult.of(files);

        files.add(new FileInfo("b.txt"));

        assertEquals(List.of(new FileInfo("a.txt")), result.files());
        assertThrows(UnsupportedOperationException.class, () -> result.files().add(new FileInfo("c.txt")));
    }

    @Test
    void anErrorResultHoldsTheErrorAndNoFiles() {
        OperationOutcome error = OperationOutcome.error("error.repository.none");

        FileListResult result = FileListResult.error(error);

        assertFalse(result.success());
        assertEquals(Optional.of(error), result.error());
        assertTrue(result.files().isEmpty());
    }

    @Test
    void anErrorResultNeedsAnErrorOutcome() {
        assertThrows(IllegalArgumentException.class,
                () -> FileListResult.error(OperationOutcome.success("files.created")));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> FileListResult.of(null));
        assertThrows(NullPointerException.class, () -> FileListResult.error(null));
    }
}
