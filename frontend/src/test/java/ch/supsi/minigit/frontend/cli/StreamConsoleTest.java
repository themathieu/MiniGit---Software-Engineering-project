package ch.supsi.minigit.frontend.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class StreamConsoleTest {

    @Test
    void readsLinesUntilTheEndOfTheInput() {
        StreamConsole console = new StreamConsole(
                new ByteArrayInputStream("first\nsecond\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(new ByteArrayOutputStream()));

        assertEquals("first", console.readLine());
        assertEquals("second", console.readLine());
        assertNull(console.readLine());
    }

    @Test
    void printsWholeLines() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StreamConsole console = new StreamConsole(new ByteArrayInputStream(new byte[0]),
                new PrintStream(output, true, StandardCharsets.UTF_8));

        console.println("hello");

        assertEquals("hello" + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void nullStreamsAreRejected() {
        assertThrows(NullPointerException.class, () -> new StreamConsole(null, System.out));
        assertThrows(NullPointerException.class, () -> new StreamConsole(System.in, null));
    }
}