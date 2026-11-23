package ch.supsi.minigit.backend.application;

import java.util.Objects;

public record PreferencesInfo(String languageCode, String persistenceCode) {

    public PreferencesInfo {
        Objects.requireNonNull(languageCode, "languageCode cannot be null");
        Objects.requireNonNull(persistenceCode, "persistenceCode cannot be null");
    }
}