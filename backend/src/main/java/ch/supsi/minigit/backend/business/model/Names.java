package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.regex.Pattern;

/**
 * A class that validates the names of every artifact (repositories, branches, later files)
 */
final class Names {
    static final String BLANK_NAME_KEY = "error.name.blank";
    static final String INVALID_NAME_KEY = "error.name.invalid";

    private static final Pattern VALID_NAME = Pattern.compile("[\\p{L}\\p{N}._-]+"); // letters, digits, '.', '_', '-' are safe as a file name and as a command argument

    private Names() {
        // Private constructor to prevent instantiation
    }

    static String requireValid(String name) throws DomainException {
        if (name == null || name.isBlank()) {
            throw new DomainException(BLANK_NAME_KEY);
        }
        if (!VALID_NAME.matcher(name).matches() || name.equals(".") || name.equals("..")) {
            throw new DomainException(INVALID_NAME_KEY, name);
        }
        return name;
    }
}

