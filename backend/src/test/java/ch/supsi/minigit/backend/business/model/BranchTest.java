package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BranchTest {

    @Test
    void constructorKeepsTheName() throws Exception {
        assertEquals("dev", new Branch("dev").getName());
    }

    @Test
    void constructorRejectsNullBlankAndEmptyNames() {
        for (String invalid : new String[]{null, "", " "}) {
            DomainException e = assertThrows(DomainException.class, () -> new Branch(invalid));
            assertEquals(Names.BLANK_NAME_KEY, e.getMessageKey());
        }
    }

    @Test
    void branchesWithTheSameNameAreEqual() throws DomainException {
        assertEquals(new Branch("dev"), new Branch("dev"));
        assertEquals(new Branch("dev").hashCode(), new Branch("dev").hashCode());
        assertNotEquals(new Branch("dev"), new Branch("main"));
    }

    @Test
    void toStringIsTheName() throws DomainException {
        assertEquals("dev", new Branch("dev").toString());
    }

    @Test
    void constructorRejectsNamesWithIllegalCharacters() {
        for (String invalid : new String[]{"a b", "feature/x", "a:b", ".."}) {
            DomainException e = assertThrows(DomainException.class, () -> new Branch(invalid));
            assertEquals(Names.INVALID_NAME_KEY, e.getMessageKey());
        }
    }
}
