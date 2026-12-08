package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleDialogsTest {

    private final MessageProvider messages = (key, parameters) -> key.equals(ConsoleDialogs.YES_KEY) ? "y" : key;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleDialogs dialogs(String input) {
        return new ConsoleDialogs(new StreamConsole(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8)), messages);
    }

    @Test
    void theLocationIsAskedAndTrimmed() {
        assertEquals(Optional.of("project"), dialogs("  project \n").repositoryLocation().get());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(ConsoleDialogs.LOCATION_KEY));
    }

    @Test
    void theEndOfTheInputIsACancelledLocation() {
        assertEquals(Optional.empty(), dialogs("").repositoryLocation().get());
    }

    @Test
    void theCommandLineIsAskedAndReturned() {
        assertEquals(Optional.of("touch a.txt"), dialogs("touch a.txt\n").command().get());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(ConsoleDialogs.COMMAND_KEY));
    }

    @Test
    void theEndOfTheInputIsAnEmptyCommand() {
        assertEquals(Optional.empty(), dialogs("").command().get());
    }

    @Test
    void onlyTheAnswerYesConfirms() {
        assertTrue(dialogs("y\n").discardUnsavedChangesConfirmation().getAsBoolean());
        assertTrue(dialogs(" Y \n").discardUnsavedChangesConfirmation().getAsBoolean());
        assertFalse(dialogs("n\n").discardUnsavedChangesConfirmation().getAsBoolean());
        assertFalse(dialogs("").discardUnsavedChangesConfirmation().getAsBoolean());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(ConsoleDialogs.CONFIRM_KEY));
    }

    @Test
    void nullCollaboratorsAreRejected() {
        Console console = new StreamConsole(new ByteArrayInputStream(new byte[0]), new PrintStream(output));
        assertThrows(NullPointerException.class, () -> new ConsoleDialogs(null, messages));
        assertThrows(NullPointerException.class, () -> new ConsoleDialogs(console, null));
    }

    @Test
    void thePreferencesAreAskedAndAnEmptyAnswerKeepsTheCurrentValue() {
        PreferencesInfo current = new PreferencesInfo("en", "filesystem");

        Optional<PreferencesInfo> chosen = dialogs(" it \n\n")
                .preferences(List.of("en", "it"), List.of("filesystem", "database"))
                .apply(current);

        assertEquals(Optional.of(new PreferencesInfo("it", "filesystem")), chosen);
        String out = output.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains(ConsoleDialogs.LANGUAGE_KEY));
        assertTrue(out.contains(ConsoleDialogs.PERSISTENCE_KEY));
    }

    @Test
    void theEndOfTheInputCancelsThePreferences() {
        PreferencesInfo current = new PreferencesInfo("en", "filesystem");

        assertEquals(Optional.empty(),
                dialogs("it\n").preferences(List.of("en", "it"), List.of("filesystem", "database")).apply(current));
    }

    @Test
    void theCreditsArePrintedWithTheSameMessageOfTheAboutPopup() {
        MessageProvider aboutMessages = (key, parameters) -> key + parameters;
        ConsoleDialogs credits = new ConsoleDialogs(new StreamConsole(
                new ByteArrayInputStream(new byte[0]), new PrintStream(output, true, StandardCharsets.UTF_8)),
                aboutMessages);

        credits.about().accept(new ApplicationInfo("MiniGit", List.of("Angelo", "Matteo"), "1.0",
                new BuildInfo("1.1", "2026-12-07"), new BuildInfo("1.2", "2026-12-06")));

        String out = output.toString(StandardCharsets.UTF_8);
        assertTrue(out.startsWith("MiniGit"));
        assertTrue(out.contains(ConsoleDialogs.ABOUT_KEY + "[1.0, Angelo, Matteo, 1.1, 2026-12-07, 1.2, 2026-12-06]"));
    }
}
