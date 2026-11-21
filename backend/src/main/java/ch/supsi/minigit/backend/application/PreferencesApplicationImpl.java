package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.PreferencesService;

import java.util.Locale;
import java.util.Objects;

public class PreferencesApplicationImpl implements PreferencesApplication {

    private final PreferencesService preferencesService;

    public PreferencesApplicationImpl(PreferencesService preferencesService) {
        this.preferencesService = Objects.requireNonNull(preferencesService, "preferencesService cannot be null");
    }

    @Override
    public String languageCode() {
        return preferencesService.getPreferences().language().name().toLowerCase(Locale.ROOT);
    }
}