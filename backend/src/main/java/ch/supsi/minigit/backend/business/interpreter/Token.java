package ch.supsi.minigit.backend.business.interpreter;

import java.util.Objects;

// One piece of the raw input
public record Token(String text, boolean quoted) {

    public Token {
        Objects.requireNonNull(text, "Token text cannot be null");
    }
}
