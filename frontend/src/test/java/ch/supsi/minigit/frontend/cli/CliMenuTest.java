package ch.supsi.minigit.frontend.cli;

import ch.supsi.minigit.frontend.i18n.MessageProvider;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CliMenuTest {

    private final MessageProvider messages = (key, parameters) ->
            parameters == null || parameters.isEmpty() ? key : key + parameters;

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final AtomicInteger runs = new AtomicInteger();

    private String run(String input, boolean activeRepository, MenuEntry... entries) {
        Console console = new StreamConsole(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        new CliMenu(List.of(entries), () -> activeRepository, messages, console).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    private MenuEntry entry(String labelKey, boolean requiresRepository) {
        return new MenuEntry(labelKey, requiresRepository, runs::incrementAndGet);
    }

    @Test
    void showsTheNumberedEntriesAndExit() {
        String out = run("0\n", false, entry("first", false), entry("second", false));

        assertTrue(out.contains("cli.menu.title"));
        assertTrue(out.contains("1) first"));
        assertTrue(out.contains("2) second"));
        assertTrue(out.contains("0) cli.menu.exit"));
        assertTrue(out.contains("cli.menu.prompt"));
    }

    @Test
    void exitEndsTheLoopWithoutRunningAnything() {
        String out = run("0\n", false, entry("first", false));

        assertEquals(0, runs.get());
        assertTrue(out.contains("cli.goodbye"));
    }

    @Test
    void runsTheChosenEntryAndShowsTheMenuAgain() {
        String out = run("1\n1\n0\n", false, entry("first", false));

        assertEquals(2, runs.get());
        // the menu is shown before every choice: three times
        assertEquals(3, out.split("cli.menu.prompt", -1).length - 1);
    }

    @Test
    void spacesAroundTheChoiceAreIgnored() {
        run("  1  \n 0 \n", false, entry("first", false));

        assertEquals(1, runs.get());
    }

    @Test
    void aChoiceOutOfRangeIsRefused() {
        String out = run("5\n0\n", false, entry("first", false));

        assertEquals(0, runs.get());
        assertTrue(out.contains("cli.menu.invalid[5]"));
    }

    @Test
    void aChoiceThatIsNotANumberIsRefused() {
        String out = run("abc\n0\n", false, entry("first", false));

        assertEquals(0, runs.get());
        assertTrue(out.contains("cli.menu.invalid[abc]"));
    }

    @Test
    void anEntryThatNeedsARepositoryIsRefusedWithoutOne() {
        String out = run("1\n0\n", false, entry("needs repo", true));

        assertEquals(0, runs.get());
        assertTrue(out.contains(CliMenu.NO_REPOSITORY_KEY));
    }

    @Test
    void anEntryThatNeedsARepositoryRunsWithOne() {
        run("1\n0\n", true, entry("needs repo", true));

        assertEquals(1, runs.get());
    }

    @Test
    void theEndOfTheInputEndsTheLoop() {
        String out = run("1\n", false, entry("first", false));

        assertEquals(1, runs.get());
        assertTrue(out.contains("cli.goodbye"));
    }

    @Test
    void nullCollaboratorsAreRejected() {
        Console console = new StreamConsole(new ByteArrayInputStream(new byte[0]), new PrintStream(output));
        assertThrows(NullPointerException.class, () -> new CliMenu(null, () -> true, messages, console));
        assertThrows(NullPointerException.class, () -> new CliMenu(List.of(), null, messages, console));
        assertThrows(NullPointerException.class, () -> new CliMenu(List.of(), () -> true, null, console));
        assertThrows(NullPointerException.class, () -> new CliMenu(List.of(), () -> true, messages, null));
    }
}