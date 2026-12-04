package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.frontend.cli.CliMenu;
import ch.supsi.minigit.frontend.cli.Console;
import ch.supsi.minigit.frontend.cli.StreamConsole;
import com.google.inject.Guice;
import com.google.inject.util.Modules;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CliModuleTest {

    @Test
    void theMenuIsBuiltWithTheFacadesOfTheBackendAndRunsOnTheBoundConsole() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Console console = new StreamConsole(
                new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        Guice.createInjector(
                        new BackendFacadesModule(TestBackends.withDefaultPreferences()),
                        new I18nModule(),
                        Modules.override(new CliModule()).with(binder -> binder.bind(Console.class).toInstance(console)))
                .getInstance(CliMenu.class)
                .run();

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Bye!"));
    }
}