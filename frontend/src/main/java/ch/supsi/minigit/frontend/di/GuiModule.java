package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.application.CommandApplication;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.PersistenceApplication;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.backend.dataaccess.PropertiesBuildInfoDao;
import ch.supsi.minigit.frontend.command.*;
import ch.supsi.minigit.frontend.controller.BuildInfoController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.ExitController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.PreferencesController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.BuildInfoModel;
import ch.supsi.minigit.frontend.model.CommandModel;
import ch.supsi.minigit.frontend.model.ExitModel;
import ch.supsi.minigit.frontend.model.FileModel;
import ch.supsi.minigit.frontend.model.PreferencesModel;
import ch.supsi.minigit.frontend.model.RepositoryModel;
import ch.supsi.minigit.frontend.model.operation.CommandOperations;
import ch.supsi.minigit.frontend.model.operation.DefaultCommandOperations;
import ch.supsi.minigit.frontend.model.operation.DefaultFileOperations;
import ch.supsi.minigit.frontend.model.operation.DefaultRepositoryOperations;
import ch.supsi.minigit.frontend.model.operation.FileOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryStatePublisher;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import ch.supsi.minigit.frontend.view.CommandLineViewFxml;
import ch.supsi.minigit.frontend.view.CurrentBranchViewFxml;
import ch.supsi.minigit.frontend.view.CurrentFileViewFxml;
import ch.supsi.minigit.frontend.view.FileManagerViewFxml;
import ch.supsi.minigit.frontend.view.MenuBarViewFxml;
import ch.supsi.minigit.frontend.view.TextEditorViewFxml;
import ch.supsi.minigit.frontend.view.ToolBarViewFxml;
import ch.supsi.minigit.frontend.view.UserFeedbackViewFxml;
import ch.supsi.minigit.frontend.view.WidgetColleague;
import ch.supsi.minigit.frontend.view.WidgetDirector;
import ch.supsi.minigit.frontend.view.dialog.Dialogs;
import ch.supsi.minigit.frontend.view.dialog.QuitConfirmationDialog;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public class GuiModule extends AbstractModule {

    public static final String QUIT = "quit";

    //MODEL
    @Provides
    @Singleton
    ModelEventPublisher events() {
        return new ModelEventPublisher();
    }

    @Provides
    @Singleton
    RepositoryStatePublisher repositoryState(MiniGitApplication backend, ModelEventPublisher events) {
        return new RepositoryStatePublisher(backend, events);
    }

    //OPERATIONS
    @Provides
    @Singleton
    RepositoryOperations repositoryOperations(MiniGitApplication backend, PersistenceApplication persistence,
                                              RepositoryStatePublisher state) {
        return new DefaultRepositoryOperations(backend, persistence, state);
    }

    @Provides
    @Singleton
    FileOperations fileOperations(MiniGitApplication backend, RepositoryStatePublisher state) {
        return new DefaultFileOperations(backend, state);
    }

    @Provides
    @Singleton
    CommandOperations commandOperations(CommandApplication interpreter, RepositoryStatePublisher state) {
        return new DefaultCommandOperations(interpreter, state);
    }

    @Provides
    @Singleton
    RepositoryModel repositoryModel(RepositoryOperations operations, ModelEventPublisher events) {
        return new RepositoryModel(operations, events);
    }

    @Provides
    @Singleton
    FileModel fileModel(FileOperations operations, ModelEventPublisher events) {
        return new FileModel(operations, events);
    }

    @Provides
    @Singleton
    CommandModel commandModel(CommandOperations operations, ModelEventPublisher events) {
        return new CommandModel(operations, events);
    }

    @Provides
    @Singleton
    PreferencesModel preferencesModel(PreferencesApplication preferences, ModelEventPublisher events) {
        return new PreferencesModel(preferences, events);
    }

    @Provides
    @Singleton
    BuildInfoModel buildInfoModel(MiniGitApplication backend) {
        return new BuildInfoModel(new PropertiesBuildInfoDao("/frontend-build.properties").load(), backend);
    }

    @Provides
    @Singleton
    ExitModel exitModel(FileModel files, RepositoryModel repository, ModelEventPublisher events) {
        return new ExitModel(List.of(files, repository), events);
    }

    // CONTROLLERS
    @Provides
    @Singleton
    CommandExecutionController commandExecutionController(CommandModel model) {
        return new CommandExecutionController(model);
    }

    @Provides
    @Singleton
    RepositoryController repositoryController(RepositoryModel model, ExitModel unsavedChanges, MessageProvider messages) {
        return new RepositoryController(model, unsavedChanges, Dialogs.discardUnsavedChangesConfirmation(messages));
    }

    @Provides
    @Singleton
    FileController fileController(FileModel model) {
        return new FileController(model);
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
    ExitController exitController(ExitModel model, MessageProvider messages) {
        return new ExitController(model, new QuitConfirmationDialog(messages));
    }

    //COMMANDS
    @Provides
    @Singleton
    @Named(QUIT)
    Command quitCommand(ExitController controller) {
        return new QuitCommand(controller);
    }

    @Provides
    @Singleton
    Map<String, Command> commands(CommandExecutionController commandController,
                                  RepositoryController repositoryController,
                                  FileController fileController,
                                  PreferencesController preferencesController,
                                  BuildInfoController buildInfoController,
                                  PreferencesApplication preferences,
                                  MessageProvider messages,
                                  @Named(QUIT) Command quitCommand) {
        Map<String, Command> commands = new HashMap<>();
        commands.put("executeUserCommandCommand", new ExecuteUserCommandCommand(commandController));
        commands.put("newRepositoryCommand", new NewRepositoryCommand(repositoryController));
        commands.put("newFileCommand", new NewFileCommand(fileController, Dialogs.newFileName(messages)));
        commands.put("newBranchCommand", new NewBranchCommand(repositoryController, Dialogs.newBranchName(messages)));

        Command saveAs = new SaveRepositoryAsCommand(repositoryController, saveLocation(preferences, messages));
        commands.put("saveRepositoryAsCommand", saveAs);
        commands.put("saveRepositoryCommand", new SaveRepositoryCommand(repositoryController, saveAs));
        commands.put("openRepositoryCommand",
                new OpenRepositoryCommand(repositoryController, openLocation(preferences, messages)));

        commands.put("deleteFileCommand", new DeleteFileCommand(fileController, Dialogs.deleteFileConfirmation(messages)));
        commands.put("selectFileCommand", new SelectFileCommand(fileController));
        commands.put("editFileCommand", new EditFileCommand(fileController));
        commands.put("editContentCommand", new EditContentCommand(fileController));
        commands.put("saveFileCommand", new SaveFileCommand(fileController));
        commands.put("resetFileCommand", new ResetFileCommand(fileController, Dialogs.resetFileConfirmation(messages)));
        commands.put("deleteCurrentFileCommand",
                new DeleteCurrentFileCommand(fileController, Dialogs.deleteCurrentFileConfirmation(messages)));
        commands.put("preferencesCommand", new EditPreferencesCommand(preferencesController,
                Dialogs.preferences(messages, preferences.languageCodes(), preferences.persistenceCodes())));
        commands.put("showAboutCommand", new ShowAboutCommand(buildInfoController, Dialogs.about(messages)));
        commands.put("showHelpCommand", new ShowHelpCommand(commandController, Dialogs.help(messages)));
        commands.put("quitCommand", quitCommand);
        return commands;
    }

    private static Supplier<Optional<String>> saveLocation(PreferencesApplication preferences, MessageProvider messages) {
        return PreferencesApplication.DATABASE_PERSISTENCE.equals(preferences.persistenceCode())
                ? Dialogs.repositoryName(messages)
                : Dialogs.repositoryFile(messages);
    }

    private static Supplier<Optional<String>> openLocation(PreferencesApplication preferences, MessageProvider messages) {
        return PreferencesApplication.DATABASE_PERSISTENCE.equals(preferences.persistenceCode())
                ? Dialogs.openRepositoryName(messages)
                : Dialogs.openRepositoryFile(messages);
    }

    //VIEWS
    @Provides
    @Singleton
    MenuBarViewFxml menuBarView(Map<String, Command> commands, MessageProvider messages) {
        return new MenuBarViewFxml(commands, messages);
    }

    @Provides
    @Singleton
    ToolBarViewFxml toolBarView(Map<String, Command> commands, MessageProvider messages) {
        return new ToolBarViewFxml(commands, messages);
    }

    @Provides
    @Singleton
    CommandLineViewFxml commandLineView(Map<String, Command> commands, MessageProvider messages) {
        return new CommandLineViewFxml(commands, messages);
    }

    @Provides
    @Singleton
    CurrentBranchViewFxml currentBranchView(MessageProvider messages) {
        return new CurrentBranchViewFxml(messages);
    }

    @Provides
    @Singleton
    FileManagerViewFxml fileManagerView(Map<String, Command> commands, MessageProvider messages) {
        return new FileManagerViewFxml(commands, messages);
    }

    @Provides
    @Singleton
    CurrentFileViewFxml currentFileView(MessageProvider messages) {
        return new CurrentFileViewFxml(messages);
    }

    @Provides
    @Singleton
    TextEditorViewFxml textEditorView(Map<String, Command> commands) {
        return new TextEditorViewFxml(commands);
    }

    @Provides
    @Singleton
    UserFeedbackViewFxml userFeedbackView(MessageProvider messages) {
        return new UserFeedbackViewFxml(messages);
    }

    //MEDIATOR
    @Provides
    @Singleton
    WidgetDirector widgetDirector(MenuBarViewFxml menuBar, ToolBarViewFxml toolBar, CommandLineViewFxml commandLine,
                                  FileManagerViewFxml fileManager, TextEditorViewFxml textEditor) {
        return new WidgetDirector(List.<WidgetColleague>of(menuBar, toolBar, commandLine, fileManager, textEditor));
    }
}