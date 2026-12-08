package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import com.google.inject.Guice;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class I18nModuleTest {

    private MessageProvider messagesFor(Preferences preferences) {
        return Guice.createInjector(new BackendFacadesModule(TestBackends.withPreferences(preferences)), new I18nModule())
                .getInstance(MessageProvider.class);
    }

    @Test
    void theMessagesAreInThePreferredLanguage() {
        assertEquals("Arrivederci!",
                messagesFor(new Preferences(Language.IT, PersistenceType.FILESYSTEM)).message("cli.goodbye"));
        assertEquals("Bye!", messagesFor(Preferences.defaults()).message("cli.goodbye"));
    }
}