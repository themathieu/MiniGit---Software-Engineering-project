package ch.supsi.minigit.frontend.cli;

import java.util.Objects;

public record MenuEntry(String labelKey, boolean requiresRepository, Runnable action) {

    public MenuEntry {
        Objects.requireNonNull(labelKey, "labelKey cannot be null");
        Objects.requireNonNull(action, "action cannot be null");
    }
}