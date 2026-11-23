package ch.supsi.minigit.backend.business.model;

import java.util.Objects;

public record Preferences(Language language, PersistenceType persistence) {

    public static final Language DEFAULT_LANGUAGE = Language.EN;
    public static final PersistenceType DEFAULT_PERSISTENCE = PersistenceType.FILESYSTEM;

    public Preferences {
        Objects.requireNonNull(language, "language cannot be null");
        Objects.requireNonNull(persistence, "persistence cannot be null");
    }

    public static Preferences defaults() {
        return new Preferences(DEFAULT_LANGUAGE, DEFAULT_PERSISTENCE);
    }
}