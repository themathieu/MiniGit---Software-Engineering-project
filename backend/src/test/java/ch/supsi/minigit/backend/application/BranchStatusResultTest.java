package ch.supsi.minigit.backend.application;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BranchStatusResultTest {

    @Test
    void aSuccessfulResultHoldsThePendingFilesAndNoError() {
        BranchStatusResult result = BranchStatusResult.of(List.of(new PendingFile("a.txt", PendingChange.NEW)));

        assertTrue(result.success());
        assertEquals(List.of(new PendingFile("a.txt", PendingChange.NEW)), result.pendingFiles());
        assertEquals(Optional.empty(), result.error());
    }

    @Test
    void nothingToCommitIsASuccessfulEmptyResult() {
        BranchStatusResult result = BranchStatusResult.of(List.of());

        assertTrue(result.success());
        assertTrue(result.pendingFiles().isEmpty());
    }

    @Test
    void thePendingFilesAreACopyThatCannotBeChanged() {
        List<PendingFile> files = new ArrayList<>(List.of(new PendingFile("a.txt", PendingChange.NEW)));
        BranchStatusResult result = BranchStatusResult.of(files);

        files.add(new PendingFile("b.txt", PendingChange.NEW));

        assertEquals(1, result.pendingFiles().size());
        assertThrows(UnsupportedOperationException.class,
                () -> result.pendingFiles().add(new PendingFile("c.txt", PendingChange.NEW)));
    }

    @Test
    void anErrorResultHoldsTheErrorAndNoFiles() {
        OperationOutcome error = OperationOutcome.error("error.repository.none");

        BranchStatusResult result = BranchStatusResult.error(error);

        assertFalse(result.success());
        assertEquals(Optional.of(error), result.error());
        assertTrue(result.pendingFiles().isEmpty());
    }

    @Test
    void anErrorResultNeedsAnErrorOutcome() {
        assertThrows(IllegalArgumentException.class,
                () -> BranchStatusResult.error(OperationOutcome.success("files.created")));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> BranchStatusResult.of(null));
        assertThrows(NullPointerException.class, () -> BranchStatusResult.error(null));
    }
}