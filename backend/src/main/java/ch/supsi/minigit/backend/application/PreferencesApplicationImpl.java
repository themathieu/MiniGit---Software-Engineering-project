package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.PreferencesService;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class PreferencesApplicationImpl implements PreferencesApplication {

    public static final String PREFERENCES_SAVED_KEY = "preferences.saved";
    public static final String INVALID_PREFERENCE_KEY = "error.preferences.invalid";

    private final PreferencesService preferencesService;

    public PreferencesApplicationImpl(PreferencesService preferencesService) {
        this.preferencesService = Objects.requireNonNull(preferencesService, "preferencesService cannot be null");
    }

    @Override
    public String languageCode() {
        return codeOf(preferencesService.getPreferences().language());
    }

    @Override
    public PreferencesInfo savedPreferences() {
        Preferences saved = preferencesService.getSavedPreferences();
        return new PreferencesInfo(codeOf(saved.language()), codeOf(saved.persistence()));
    }

    @Override
    public List<String> languageCodes() {
        return codesOf(Language.values());
    }

    @Override
    public List<String> persistenceCodes() {
        return codesOf(PersistenceType.values());
    }

    @Override
    public String persistenceCode() {
        return codeOf(preferencesService.getPreferences().persistence());
    }

    @Override
    public OperationOutcome savePreferences(PreferencesInfo preferences) {
        Objects.requireNonNull(preferences, "preferences cannot be null");
        Language language = valueOf(Language.class, preferences.languageCode());
        PersistenceType persistence = valueOf(PersistenceType.class, preferences.persistenceCode());
        if (language == null) {
            return OperationOutcome.error(INVALID_PREFERENCE_KEY, preferences.languageCode());
        }
        if (persistence == null) {
            return OperationOutcome.error(INVALID_PREFERENCE_KEY, preferences.persistenceCode());
        }
        try {
            preferencesService.save(new Preferences(language, persistence));
            return OperationOutcome.success(PREFERENCES_SAVED_KEY);
        } catch (DomainException e) {
            return Outcomes.errorOf(e);
        }
    }

    private static String codeOf(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

    private static List<String> codesOf(Enum<?>[] values) {
        return Arrays.stream(values).map(PreferencesApplicationImpl::codeOf).toList();
    }

    private static <E extends Enum<E>> E valueOf(Class<E> type, String code) {
        try {
            return Enum.valueOf(type, code.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}