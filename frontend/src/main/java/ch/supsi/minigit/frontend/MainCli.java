package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.backend.application.PreferencesApplicationImpl;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultPreferencesService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.dataaccess.PropertiesPreferencesDao;
import ch.supsi.minigit.frontend.cli.CliMenu;
import ch.supsi.minigit.frontend.cli.MenuEntry;
import ch.supsi.minigit.frontend.cli.StreamConsole;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.i18n.ResourceBundleMessageProvider;

import java.util.List;
import java.util.Locale;

public class MainCli {

    public static void main(String[] args) {
        // BACKEND
        RepositoryService repositoryService = new DefaultRepositoryService();
        FileService fileService = new DefaultFileService(repositoryService);
        VersionControlService versionControlService = new DefaultVersionControlService(repositoryService);
        MiniGitApplication backend = new MiniGitApplicationImpl(repositoryService, fileService, versionControlService);

        // PREFERENCES
        PreferencesApplication preferences =
                new PreferencesApplicationImpl(new DefaultPreferencesService(new PropertiesPreferencesDao()));
        MessageProvider messages =
                new ResourceBundleMessageProvider("i18n.messages", Locale.forLanguageTag(preferences.languageCode()));

        // MENU ENTRIES
        List<MenuEntry> entries = List.of();

        new CliMenu(entries, backend::hasActiveRepository, messages,
                new StreamConsole(System.in, System.out)).run();
    }

}