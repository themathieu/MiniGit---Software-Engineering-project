package ch.supsi.minigit.backend.application.interpreter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TokenizerTest {

    private static List<String> texts(String input) throws InterpreterException {
        return Tokenizer.tokenize(input).stream().map(Token::text).toList();
    }

    private static List<Boolean> quotedFlags(String input) throws InterpreterException {
        return Tokenizer.tokenize(input).stream().map(Token::quoted).toList();
    }

    @Test
    void splitsTheInputOnWhitespace() throws InterpreterException {
        assertEquals(List.of("touch", "a.txt", "b.txt"), texts("touch a.txt b.txt"));
    }

    @Test
    void ignoresLeadingTrailingAndRepeatedWhitespace() throws InterpreterException {
        assertEquals(List.of("branch", "-l"), texts("  branch \t  -l  "));
    }

    @Test
    void keepsAQuotedStringTogetherWithoutTheQuotes() throws InterpreterException {
        assertEquals(List.of("commit", "-m", "fix login", "a.txt"), texts("commit -m \"fix login\" a.txt"));
    }

    @Test
    void keepsTheWhitespaceInsideTheQuotes() throws InterpreterException {
        assertEquals(List.of("commit", "-m", "  two  spaces "), texts("commit -m \"  two  spaces \""));
    }

    @Test
    void anEmptyQuotedStringIsAnEmptyToken() throws InterpreterException {
        assertEquals(List.of("commit", "-m", "", "a.txt"), texts("commit -m \"\" a.txt"));
    }

    @Test
    void aSingleQuoteIsAnOrdinaryCharacter() throws InterpreterException {
        assertEquals(List.of("commit", "-m", "it's ok"), texts("commit -m \"it's ok\""));
        assertEquals(List.of("commit", "-m", "don't"), texts("commit -m don't"));
    }

    @Test
    void partsWrittenNextToEachOtherFormOneToken() throws InterpreterException {
        assertEquals(List.of("ab cd"), texts("a\"b c\"d"));
    }

    @Test
    void blankInputGivesNoTokens() throws InterpreterException {
        for (String blank : new String[]{"", " ", "   ", "\t", " \t "}) {
            assertEquals(List.of(), Tokenizer.tokenize(blank), "input: [" + blank + "]");
        }
    }

    @Test
    void onlyTokensWithAQuotedPartAreMarkedAsQuoted() throws InterpreterException {
        assertEquals(List.of(false, false, true, false), quotedFlags("commit -m \"-m\" a.txt"));
        assertEquals(List.of(true), quotedFlags("a\"b\""));
        assertEquals(List.of(true), quotedFlags("\"\""));
    }

    @Test
    void anUnclosedQuoteIsReportedWithoutParameters() {
        for (String input : new String[]{"commit -m \"fix", "\"", "a\"b", "touch \"a\" \"b"}) {
            InterpreterException e = assertThrows(InterpreterException.class, () -> Tokenizer.tokenize(input), input);

            assertEquals(Tokenizer.UNCLOSED_QUOTE_KEY, e.getMessageKey(), input);
            assertEquals(List.of(), e.getParameters(), input);
        }
    }

    @Test
    void theReturnedListCannotBeModified() throws InterpreterException {
        List<Token> tokens = Tokenizer.tokenize("touch a.txt");

        assertThrows(UnsupportedOperationException.class, () -> tokens.add(new Token("b.txt", false)));
    }

    @Test
    void aNullInputIsAProgrammingError() {
        assertThrows(NullPointerException.class, () -> Tokenizer.tokenize(null));
    }
}
