package ch.supsi.minigit.backend.application.interpreter;

import java.util.Objects;

/* One piece of the raw input. Is true if the token contains a part between double quotes,
* so that the parser can tell an option (-m) from an argument that only looks like one ("-m")
*/
public record Token(String text, boolean quoted) {

    public Token {
        Objects.requireNonNull(text, "Token text cannot be null");
    }
}
