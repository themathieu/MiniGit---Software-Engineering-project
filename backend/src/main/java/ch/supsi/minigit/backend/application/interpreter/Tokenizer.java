package ch.supsi.minigit.backend.application.interpreter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Tokenizer {

    public static final String UNCLOSED_QUOTE_KEY = "error.command.quote.unclosed";
    private static final char QUOTE = '"';

    private Tokenizer() {
        // utility class, no instances
    }

    public static List<Token> tokenize(String input) throws InterpreterException {
        Objects.requireNonNull(input, "input cannot be null");

        List<Token> tokens = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        boolean inToken = false; // i'm building a token
        boolean inQuotes = false; // i'm inside a quoted part of a token
        boolean quoted = false; // the current token contains a quoted part

        for (char c : input.toCharArray()) {
            if (c == QUOTE) {
                inQuotes = !inQuotes;
                inToken = true;
                quoted = true;
            } else if (Character.isWhitespace(c) && !inQuotes) {
                if (inToken) {
                    tokens.add(new Token(text.toString(), quoted));
                    text.setLength(0);
                    inToken = false;
                    quoted = false;
                }
            } else {
                text.append(c);
                inToken = true;
            }
        }

        if (inQuotes) {
            throw new InterpreterException(UNCLOSED_QUOTE_KEY);
        }

        if (inToken) {
            tokens.add(new Token(text.toString(), quoted));
        }

        return List.copyOf(tokens);
    }
}
