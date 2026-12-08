package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.frontend.cli.CliMenu;
import ch.supsi.minigit.frontend.cli.Console;
import ch.supsi.minigit.frontend.cli.ConsoleFeedbackView;
import ch.supsi.minigit.frontend.cli.StreamConsole;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.util.Modules;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliModuleTest {

    private String runCli(String... lines) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Console console = new StreamConsole(
                new ByteArrayInputStream((String.join("\n", lines) + "\n").getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        Injector injector = Guice.createInjector(
                new BackendFacadesModule(TestBackends.withDefaultPreferences()),
                new I18nModule(),
                new ModelModule(),
                Modules.override(new CliModule()).with(binder -> binder.bind(Console.class).toInstance(console)));
        injector.getInstance(ConsoleFeedbackView.class).subscribeTo(injector.getInstance(ModelEventPublisher.class));
        injector.getInstance(CliMenu.class).run();

        return output.toString(StandardCharsets.UTF_8);
    }

    private static int count(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    @Test
    void theMenuRunsOnTheBoundConsole() {
        assertTrue(runCli("0").contains("Bye!"));
    }

    @Test
    void saveNeedsARepository() {
        assertTrue(runCli("3", "0").contains("No active repository"));
    }

    @Test
    void commandNeedsARepository() {
        assertTrue(runCli("4", "0").contains("No active repository"));
    }

    @Test
    void newSaveAndOpenWorkThroughTheSameCommandsOfTheGui() {
        String out = runCli(
                "1",
                "3", "project",
                "1",
                "2", "project",
                "y",
                "0");

        assertEquals(2, count(out, "New repository created."));
        assertTrue(out.contains("Repository saved in \"project\"."));
        assertTrue(out.contains("Repository loaded from \"project\"."));
        assertEquals(1, count(out, "There are unsaved changes"));
    }

    @Test
    void answeringNoKeepsTheCurrentRepository() {
        String out = runCli(
                "1",
                "1", "n",
                "0");

        assertEquals(1, count(out, "New repository created."));
        assertEquals(1, count(out, "There are unsaved changes"));
    }

    @Test
    void commandRunsThroughTheSharedInterpreterAndPrintsOutputAndFeedback() {
        String out = runCli(
                "1",
                "4", "touch a.txt b.txt",
                "4", "branch -s",
                "4", "commit -m \"first\" a.txt b.txt",
                "4", "checkout -b dev",
                "4", "branch -l",
                "4", "help",
                "4", "foo",
                "4", "checkout",
                "4", "checkout nope",
                "0");

        assertTrue(out.contains("4) Command"));
        assertTrue(out.contains("Command:"));
        assertTrue(out.contains("a.txt"));
        assertTrue(out.contains("b.txt"));
        assertTrue(out.contains("* dev"));
        assertTrue(out.contains("  main"));
        assertTrue(out.contains("touch FILE..."));
        assertTrue(out.contains("foo: command not found"));
        assertTrue(out.contains("usage: checkout [-b] BRANCH"));
        assertTrue(out.contains("The branch \"nope\" does not exist."));
    }

    @Test
    void preferencesAreSavedThroughTheSameCommandOfTheGui() {
        String out = runCli("5", "it", "", "0");

        assertTrue(out.contains("Language (en, it) [en]:"));
        assertTrue(out.contains("Preferences saved: they apply at the next start."));
    }

    @Test
    void anInvalidPreferenceIsRefused() {
        assertTrue(runCli("5", "xx", "", "0").contains("Invalid preference: xx."));
    }

    @Test
    void creditsShowTheApplicationInfoWithoutARepository() {
        String out = runCli("6", "0");

        assertTrue(out.contains("Release:"));
        assertTrue(out.contains("Developers:"));
        assertTrue(out.contains("Client version:"));
    }
}
