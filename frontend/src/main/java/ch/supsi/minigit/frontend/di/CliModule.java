package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.frontend.cli.*;
import ch.supsi.minigit.frontend.command.*;
import ch.supsi.minigit.frontend.controller.BuildInfoController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.PreferencesController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.BuildInfoModel;
import ch.supsi.minigit.frontend.model.CommandModel;
import ch.supsi.minigit.frontend.model.PreferencesModel;
import ch.supsi.minigit.frontend.model.RepositoryModel;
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
    ConsoleDialogs dialogs(Console console, MessageProvider messages) {
        return new ConsoleDialogs(console, messages);
    }

    @Provides
    @Singleton
    ConsoleFeedbackView feedbackView(Console console, MessageProvider messages) {
        return new ConsoleFeedbackView(console, messages);
    }

    @Provides
    @Singleton
    RepositoryController repositoryController(RepositoryModel model, ConsoleDialogs dialogs) {
        return new RepositoryController(model, model, dialogs.discardUnsavedChangesConfirmation());
    }

    @Provides
    @Singleton
    CommandExecutionController commandExecutionController(CommandModel model) {
        return new CommandExecutionController(model);
    }

    @Provides
    @Singleton
    PreferencesController preferencesController(PreferencesModel model) {
        return new PreferencesController(model);
    }

    @Provides
    @Singleton
    BuildInfoController buildInfoController(BuildInfoModel model) {
        return new BuildInfoController(model);
    }

    @Provides
    @Singleton
    List<MenuEntry> entries(RepositoryController repositories, CommandExecutionController commands,
                            PreferencesController preferencesController, PreferencesApplication preferences,
                            BuildInfoController buildInfoController,
                            ConsoleDialogs dialogs) {
        Command create = new NewRepositoryCommand(repositories);
        Command open = new OpenRepositoryCommand(repositories, dialogs.repositoryLocation());
        Command saveAs = new SaveRepositoryAsCommand(repositories, dialogs.repositoryLocation());
        Command save = new SaveRepositoryCommand(repositories, saveAs);
        Command executeCommand = new ExecuteUserCommandCommand(commands, dialogs.command());
        Command editPreferences = new EditPreferencesCommand(preferencesController,
                dialogs.preferences(preferences.languageCodes(), preferences.persistenceCodes()));
        Command showCredits = new ShowAboutCommand(buildInfoController, dialogs.about());
        return List.of(
                new MenuEntry("cli.menu.newRepository", false, create::execute),
                new MenuEntry("cli.menu.openRepository", false, open::execute),
                new MenuEntry("cli.menu.saveRepository", true, save::execute),
                new MenuEntry("cli.menu.command", true, executeCommand::execute),
                new MenuEntry("cli.menu.preferences", false, editPreferences::execute),
                new MenuEntry("cli.menu.credits", false, showCredits::execute));
    }

    @Provides
    @Singleton
    CliMenu menu(List<MenuEntry> entries, MiniGitApplication backend, MessageProvider messages, Console console) {
        return new CliMenu(entries, backend::hasActiveRepository, messages, console);
    }
}
