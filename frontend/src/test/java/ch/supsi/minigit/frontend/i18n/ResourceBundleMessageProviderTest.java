package ch.supsi.minigit.frontend.i18n;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class ResourceBundleMessageProviderTest {

    private static final String BUNDLE = "i18n.messages";

    @Test
    void returnsTheEnglishMessage() {
        MessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.ENGLISH);

        assertEquals("The name must not be blank.", messages.message("error.name.blank"));
    }

    @Test
    void returnsTheItalianMessage() {
        MessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.ITALIAN);

        assertEquals("Il nome non può essere vuoto.", messages.message("error.name.blank"));
    }

    @Test
    void acceptsALocaleWithACountry() {
        MessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.forLanguageTag("it-CH"));

        assertEquals("Il nome non può essere vuoto.", messages.message("error.name.blank"));
    }

    @Test
    void insertsTheParameters() {
        MessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.ENGLISH);

        assertEquals("The branch \"dev\" does not exist.", messages.message("error.branch.unknown", List.of("dev")));

    }

    @Test
    void touchingAnExistingFileReportsThatTheFileAlreadyExists() {
        MessageProvider english = new ResourceBundleMessageProvider(BUNDLE, Locale.ENGLISH);
        MessageProvider italian = new ResourceBundleMessageProvider(BUNDLE, Locale.ITALIAN);

        assertEquals("README.md already exists", english.message("error.file.duplicate", List.of("README.md")));
        assertEquals("README.md esiste già", italian.message("error.file.duplicate", List.of("README.md")));
    }

    @Test
    void commandNotFoundAndUsageFollowTheRequiredFormat() {
        MessageProvider english = new ResourceBundleMessageProvider(BUNDLE, Locale.ENGLISH);
        MessageProvider italian = new ResourceBundleMessageProvider(BUNDLE, Locale.ITALIAN);

        assertEquals("foo: command not found", english.message("error.command.unknown", List.of("foo")));
        assertEquals("usage: touch FILE...", english.message("error.command.usage", List.of("touch FILE...")));
        assertEquals("foo: comando non trovato", italian.message("error.command.unknown", List.of("foo")));
        assertEquals("uso: touch FILE...", italian.message("error.command.usage", List.of("touch FILE...")));
    }

    @Test
    void anUnsupportedLanguageFallsBackToEnglish() {
        ResourceBundleMessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.GERMAN);

        assertEquals("The name must not be blank.", messages.message("error.name.blank"));
        assertEquals(Locale.ENGLISH, messages.getLocale());
    }

    @Test
    void anUnknownKeyIsReturnedAsIs() {
        MessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.ITALIAN);

        assertEquals("no.such.key", messages.message("no.such.key"));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new ResourceBundleMessageProvider(null, Locale.ENGLISH));
        assertThrows(NullPointerException.class, () -> new ResourceBundleMessageProvider(BUNDLE, null));
        MessageProvider messages = new ResourceBundleMessageProvider(BUNDLE, Locale.ENGLISH);
        assertThrows(NullPointerException.class, () -> messages.message(null));
    }

    @Test
    void anUnclosedQuoteIsReportedInBothLanguages() {
        MessageProvider english = new ResourceBundleMessageProvider(BUNDLE, Locale.ENGLISH);
        MessageProvider italian = new ResourceBundleMessageProvider(BUNDLE, Locale.ITALIAN);

        assertEquals("Unclosed quote", english.message("error.command.quote.unclosed"));
        assertEquals("Virgolette non chiuse", italian.message("error.command.quote.unclosed"));
    }
}