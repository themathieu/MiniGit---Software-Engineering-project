package ch.supsi.minigit.backend.application;

import java.util.List;

public interface PreferencesApplication {

    // the code of the database persistence
    String DATABASE_PERSISTENCE = "database";

    String languageCode();

    // the persistence in use
    String persistenceCode();

    PreferencesInfo savedPreferences();

    List<String> languageCodes();

    List<String> persistenceCodes();

    OperationOutcome savePreferences(PreferencesInfo preferences);
}