package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.frontend.cli.CliMenu;
import ch.supsi.minigit.frontend.cli.Console;
import ch.supsi.minigit.frontend.cli.MenuEntry;
import ch.supsi.minigit.frontend.cli.StreamConsole;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

import java.util.List;

public class CliModule extends AbstractModule {

    @Provides
    @Singleton
    Console console() {
        return new StreamConsole(System.in, System.out);
    }

    @Provides
    @Singleton
    List<MenuEntry> entries() {
        return List.of();
    }

    @Provides
    @Singleton
    CliMenu menu(List<MenuEntry> entries, MiniGitApplication backend, MessageProvider messages, Console console) {
        return new CliMenu(entries, backend::hasActiveRepository, messages, console);
    }
}