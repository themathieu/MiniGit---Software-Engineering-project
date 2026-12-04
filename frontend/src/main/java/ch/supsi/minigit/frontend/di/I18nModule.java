package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.i18n.ResourceBundleMessageProvider;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

import java.util.Locale;

public class I18nModule extends AbstractModule {

    @Provides
    @Singleton
    MessageProvider messages(PreferencesApplication preferences) {
        return new ResourceBundleMessageProvider("i18n.messages", Locale.forLanguageTag(preferences.languageCode()));
    }
}