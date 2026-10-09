package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.business.exception.DomainException;

/**
 * A class that validates the names of every artifact (repositories, branches, later files)
 */
public class Names {
    static final String BLANK_NAME_KEY = "error.name.blank";

    private Names() {
        // Private constructor to prevent instantiation
    }

    static String requireValid(String name) throws DomainException {
        if (name == null || name.isBlank()) {
            throw new DomainException(BLANK_NAME_KEY);
        }
        return name;
    }
}

