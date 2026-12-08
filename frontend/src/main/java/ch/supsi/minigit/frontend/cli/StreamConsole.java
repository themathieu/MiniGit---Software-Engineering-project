package ch.supsi.minigit.frontend.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class StreamConsole implements Console {

    private final BufferedReader in;
    private final PrintStream out;

    public StreamConsole(InputStream in, PrintStream out) {
        this.in = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(in, "in cannot be null"), StandardCharsets.UTF_8));
        this.out = Objects.requireNonNull(out, "out cannot be null");
    }

    @Override
    public String readLine() {
        try {
            return this.in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void println(String line) {
        this.out.println(line);
    }
}