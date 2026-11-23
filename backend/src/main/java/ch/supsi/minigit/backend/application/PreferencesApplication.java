package ch.supsi.minigit.backend.application;

import java.util.List;

public interface PreferencesApplication {

    String languageCode();

    PreferencesInfo savedPreferences();

    List<String> languageCodes();

    List<String> persistenceCodes();

    OperationOutcome savePreferences(PreferencesInfo preferences);
}