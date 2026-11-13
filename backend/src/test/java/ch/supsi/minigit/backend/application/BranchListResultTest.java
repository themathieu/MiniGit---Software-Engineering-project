package ch.supsi.minigit.backend.application;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BranchListResultTest {

    @Test
    void aSuccessfulResultHoldsTheBranchesTheCurrentOneAndNoError() {
        BranchListResult result = BranchListResult.of(List.of("main", "dev"), "dev");

        assertTrue(result.success());
        assertEquals(List.of("main", "dev"), result.branchNames());
        assertEquals(Optional.of("dev"), result.currentBranchName());
        assertEquals(Optional.empty(), result.error());
    }

    @Test
    void theBranchNamesAreACopyThatCannotBeChanged() {
        List<String> names = new ArrayList<>(List.of("main"));
        BranchListResult result = BranchListResult.of(names, "main");

        names.add("dev");

        assertEquals(List.of("main"), result.branchNames());
        assertThrows(UnsupportedOperationException.class, () -> result.branchNames().add("feature"));
    }

    @Test
    void theCurrentBranchMustBeOneOfTheBranches() {
        assertThrows(IllegalArgumentException.class, () -> BranchListResult.of(List.of("main"), "dev"));
    }

    @Test
    void anErrorResultHoldsTheErrorAndNoBranches() {
        OperationOutcome error = OperationOutcome.error("error.repository.none");

        BranchListResult result = BranchListResult.error(error);

        assertFalse(result.success());
        assertEquals(Optional.of(error), result.error());
        assertTrue(result.branchNames().isEmpty());
        assertTrue(result.currentBranchName().isEmpty());
    }

    @Test
    void anErrorResultNeedsAnErrorOutcome() {
        assertThrows(IllegalArgumentException.class,
                () -> BranchListResult.error(OperationOutcome.success("repository.created")));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> BranchListResult.of(null, "main"));
        assertThrows(NullPointerException.class, () -> BranchListResult.of(List.of("main"), null));
        assertThrows(NullPointerException.class, () -> BranchListResult.error(null));
    }
}