package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Tokenizer {

    public static final String UNCLOSED_QUOTE_KEY = "error.command.quote.unclosed";
    private static final char QUOTE = '"';

    private Tokenizer() {
    }

    public static List<Token> tokenize(String input) throws DomainException {
        Objects.requireNonNull(input, "input cannot be null");

        List<Token> tokens = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        boolean inToken = false;
        boolean inQuotes = false;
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
            throw new DomainException(UNCLOSED_QUOTE_KEY);
        }

        if (inToken) {
            tokens.add(new Token(text.toString(), quoted));
        }

        return List.copyOf(tokens);
    }
}
