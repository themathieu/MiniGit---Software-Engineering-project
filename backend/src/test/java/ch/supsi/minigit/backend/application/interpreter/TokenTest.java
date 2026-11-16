package ch.supsi.minigit.backend.application.interpreter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenTest {

    @Test
    void keepsTheTextAndTheQuotedFlag() {
        Token token = new Token("fix login", true);

        assertEquals("fix login", token.text());
        assertTrue(token.quoted());
    }

    @Test
    void anEmptyTextIsAllowed() {
        assertEquals("", new Token("", true).text());
    }

    @Test
    void rejectsANullText() {
        assertThrows(NullPointerException.class, () -> new Token(null, false));
    }
}
