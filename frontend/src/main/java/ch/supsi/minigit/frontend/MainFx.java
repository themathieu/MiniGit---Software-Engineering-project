package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.model.*;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;

import ch.supsi.minigit.backend.application.*;
import ch.supsi.minigit.backend.business.interpreter.BuiltInCommands;
import ch.supsi.minigit.backend.business.DefaultFileService;
import ch.supsi.minigit.backend.business.DefaultPreferencesService;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.DefaultVersionControlService;
import ch.supsi.minigit.backend.business.FileService;
import ch.supsi.minigit.backend.business.RepositoryService;
import ch.supsi.minigit.backend.business.VersionControlService;
import ch.supsi.minigit.backend.business.model.BuildInfo;
import ch.supsi.minigit.backend.dataaccess.PropertiesBuildInfoDao;
import ch.supsi.minigit.backend.dataaccess.PropertiesPreferencesDao;
import ch.supsi.minigit.frontend.command.*;
import ch.supsi.minigit.frontend.controller.*;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.i18n.ResourceBundleMessageProvider;
import ch.supsi.minigit.frontend.model.operation.*;
import ch.supsi.minigit.frontend.view.*;
import ch.supsi.minigit.frontend.view.dialog.QuitConfirmationDialog;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.util.function.*;

import java.util.*;


// composition root of the GUI: the only place where backend and frontend objects are created and wired
public class MainFx extends Application {

    public static final String APP_TITLE = "MiniGit";

    final private ControlledFxView menuBarView;
    final private ControlledFxView toolBarView;
    final private ControlledFxView commandLineView;
    final private UncontrolledFxView currentBranchView;
    final private ControlledFxView fileManagerView;
    final private UncontrolledFxView currentFileView;
    final private ControlledFxView textEditorView;
    final private UncontrolledFxView userFeedbackView;

    final private ModelEventPublisher events;
    final private Command quitCommand;

    public MainFx() {
        // BACKEND
        RepositoryService repositoryService = new DefaultRepositoryService();
        FileService fileService = new DefaultFileService(repositoryService);
        VersionControlService versionControlService = new DefaultVersionControlService(repositoryService);
        MiniGitApplication backend = new MiniGitApplicationImpl(repositoryService, fileService, versionControlService);

        // PREFERENCES: loaded once at startup from the file in the user's home; the messages use the preferred language
        PreferencesApplication preferences =
                new PreferencesApplicationImpl(new DefaultPreferencesService(new PropertiesPreferencesDao()));
        MessageProvider messages =
                new ResourceBundleMessageProvider("i18n.messages", Locale.forLanguageTag(preferences.languageCode()));

        // MODEL: one publisher shared by the models (Subject side) and the views (Observer side)
        this.events = new ModelEventPublisher();
        ModelEventPublisher events = this.events;
        RepositoryStatePublisher repositoryState = new RepositoryStatePublisher(backend, events);

        // OPERATIONS: the only frontend objects that call the backend, shared by GUI actions and commands
        RepositoryOperations repositoryOperations = new DefaultRepositoryOperations(backend, repositoryState);
        FileOperations fileOperations = new DefaultFileOperations(backend, repositoryState);

        // COMMAND INTERPRETER: lives in the backend (shared with the CLI), its handlers use the backend facade
        CommandApplication interpreter = new CommandApplicationImpl(BuiltInCommands.interpreter(fileService, versionControlService));
        CommandOperations commandOperations = new DefaultCommandOperations(interpreter, repositoryState);

        RepositoryModel repositoryModel = new RepositoryModel(repositoryOperations, events);
        FileModel fileModel = new FileModel(fileOperations, events);
        CommandModel commandModel = new CommandModel(commandOperations, events);
        BuildInfo clientBuildInfo = new PropertiesBuildInfoDao("/frontend-build.properties").load();
        BuildInfoModel buildInfoModel = new BuildInfoModel(clientBuildInfo, backend);

        // CONTROLLERS: each one knows only the handler interface of its model
        ApplicationController applicationController = new ApplicationController(repositoryModel);
        CommandExecutionController commandExecutionController = new CommandExecutionController(commandModel);
        RepositoryController repositoryController = new RepositoryController(repositoryModel);
        FileController fileController = new FileController(fileModel);
        BuildInfoController buildInfoController = new BuildInfoController(buildInfoModel);

        // COMMANDS
        Map<String, Command> commands = new HashMap<>();
        commands.put("executeUserCommandCommand", new ExecuteUserCommandCommand(commandExecutionController));
        commands.put("newRepositoryCommand", new NewRepositoryCommand(repositoryController));

        commands.put("newFileCommand", new NewFileCommand(fileController, getNewFileDialog(messages)));
        commands.put("newBranchCommand", new NewBranchCommand(repositoryController, getNewBranchDialog(messages)));

        Predicate<String> deleteConfirmation = getDeleteConfirmation(messages);
        commands.put("deleteFileCommand", new DeleteFileCommand(fileController, deleteConfirmation));
        commands.put("selectFileCommand", new SelectFileCommand(fileController));
        commands.put("editFileCommand", new EditFileCommand(fileController));
        commands.put("editContentCommand", new EditContentCommand(fileController));
        commands.put("saveFileCommand", new SaveFileCommand(fileController));
        commands.put("resetFileCommand", new ResetFileCommand(fileController, getResetConfirmation(messages)));
        commands.put("deleteCurrentFileCommand", new DeleteCurrentFileCommand(fileController, getDeleteCurrentFileConfirmation(messages)));

        PreferencesModel preferencesModel = new PreferencesModel(preferences, events);
        PreferencesController preferencesController = new PreferencesController(preferencesModel);
        commands.put("preferencesCommand", new EditPreferencesCommand(preferencesController,
                getPreferencesDialog(messages, preferences.languageCodes(), preferences.persistenceCodes())));
        commands.put("showAboutCommand", new ShowAboutCommand(buildInfoController, getAboutPopup(messages)));
        commands.put("showHelpCommand", new ShowHelpCommand(commandExecutionController, getHelpPopup(messages)));

        ExitController exitController = new ExitController(
                new ExitModel(List.of(fileModel), events),
                new QuitConfirmationDialog(messages));
        this.quitCommand = new QuitCommand(exitController);
        commands.put("quitCommand", this.quitCommand);

        // VIEWS
        this.menuBarView = new MenuBarViewFxml(commands, messages);
        this.toolBarView = new ToolBarViewFxml(commands, messages);
        this.commandLineView = new CommandLineViewFxml(commands, messages);
        this.currentBranchView = new CurrentBranchViewFxml(messages);
        this.fileManagerView = new FileManagerViewFxml(commands, messages);
        this.currentFileView = new CurrentFileViewFxml(messages);
        this.textEditorView = new TextEditorViewFxml(commands);
        this.userFeedbackView = new UserFeedbackViewFxml(messages);

        // MEDIATOR: enables and disables the widgets of the views that have user actions
        WidgetDirector widgetDirector = new WidgetDirector(List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.fileManagerView,
                this.textEditorView
        ));

        // OBSERVERS: every view (and the widget director) subscribes to the model events it shows
        List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.currentBranchView,
                this.fileManagerView,
                this.currentFileView,
                this.textEditorView,
                this.userFeedbackView,
                widgetDirector
        ).forEach(view -> view.subscribeTo(events));


    }


    private static void setIds(Dialog<?> dialog, String id) {
        DialogPane pane = dialog.getDialogPane();
        pane.setId(id);
        for (ButtonType type : pane.getButtonTypes()) {
            Node button = pane.lookupButton(type);
            if (button != null) {
                button.setId(id + (type.getButtonData().isCancelButton() ? "CancelButton" : "OkButton"));
            }
        }
    }

    private static Predicate<String> getDeleteConfirmation(MessageProvider messages) {
        return fileName -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.delete.title"));
            dialog.setHeaderText(messages.message("dialog.file.delete.header", List.of(fileName)));
            dialog.setContentText(messages.message("dialog.file.delete.content"));
            setIds(dialog, "deleteFileDialog");
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    private static Supplier<Optional<String>> getNewFileDialog(MessageProvider messages) {
        return () -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle(messages.message("dialog.file.new.title"));
            dialog.setHeaderText(messages.message("dialog.file.new.header"));
            dialog.setContentText(messages.message("dialog.file.new.content"));
            setIds(dialog, "newFileDialog");
            dialog.getEditor().setId("newFileDialogNameField");
            return dialog.showAndWait();
        };
    }

    // ask the name of the new branch; empty when the user cancels
    private static Supplier<Optional<String>> getNewBranchDialog(MessageProvider messages) {
        return () -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle(messages.message("dialog.branch.new.title"));
            dialog.setHeaderText(messages.message("dialog.branch.new.header"));
            dialog.setContentText(messages.message("dialog.branch.new.content"));
            setIds(dialog, "newBranchDialog");
            dialog.getEditor().setId("newBranchDialogNameField");
            return dialog.showAndWait();
        };
    }

    // same dialog as the context menu, but the name of the file is not known here: the model deletes its current file
    private static BooleanSupplier getDeleteCurrentFileConfirmation(MessageProvider messages) {
        return () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.delete.title"));
            dialog.setHeaderText(messages.message("dialog.file.delete.current.header"));
            dialog.setContentText(messages.message("dialog.file.delete.content"));
            setIds(dialog, "deleteCurrentFileDialog");
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    private static BooleanSupplier getResetConfirmation(MessageProvider messages) {
        return () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.reset.title"));
            dialog.setHeaderText(messages.message("dialog.file.reset.header"));
            dialog.setContentText(messages.message("dialog.file.reset.content"));
            setIds(dialog, "resetFileDialog");
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    // the saved preferences in two choice boxes; OK gives the chosen ones, cancel gives nothing
    private static Function<PreferencesInfo, Optional<PreferencesInfo>> getPreferencesDialog(
            MessageProvider messages, List<String> languageCodes, List<String> persistenceCodes) {
        return current -> {
            ChoiceBox<String> language = new ChoiceBox<>(FXCollections.observableArrayList(languageCodes));
            language.setValue(current.languageCode());
            ChoiceBox<String> persistence = new ChoiceBox<>(FXCollections.observableArrayList(persistenceCodes));
            persistence.setValue(current.persistenceCode());

            language.setId("preferencesLanguageChoiceBox");
            persistence.setId("preferencesPersistenceChoiceBox");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.addRow(0, new Label(messages.message("dialog.preferences.language")), language);
            grid.addRow(1, new Label(messages.message("dialog.preferences.persistence")), persistence);

            Dialog<PreferencesInfo> dialog = new Dialog<>();
            dialog.setTitle(messages.message("dialog.preferences.title"));
            dialog.setHeaderText(messages.message("dialog.preferences.header"));
            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            setIds(dialog, "preferencesDialog");
            dialog.setResultConverter(button -> button == ButtonType.OK
                    ? new PreferencesInfo(language.getValue(), persistence.getValue())
                    : null);


            return dialog.showAndWait();
        };
    }

    // the 'About' popup: application name, developers, release, and build version/date of both client and backend
    private static Consumer<ApplicationInfo> getAboutPopup(MessageProvider messages) {
        return info -> {
            Alert popup = new Alert(Alert.AlertType.INFORMATION);
            popup.setTitle(messages.message("dialog.about.title"));
            popup.setHeaderText(info.name());
            popup.setContentText(messages.message("dialog.about.content", List.of(
                    info.release(),
                    String.join(", ", info.developers()),
                    info.clientBuildInfo().version(),
                    info.clientBuildInfo().buildDate(),
                    info.backendBuildInfo().version(),
                    info.backendBuildInfo().buildDate())));
            setIds(popup, "aboutPopup");
            popup.showAndWait();
        };
    }

    // the 'Help' popup: the synopsis of every command, the same list printed by the 'help' command
    private static Consumer<List<String>> getHelpPopup(MessageProvider messages) {
        return synopses -> {
            Alert popup = new Alert(Alert.AlertType.INFORMATION);
            popup.setTitle(messages.message("dialog.help.title"));
            popup.setHeaderText(messages.message("dialog.help.header"));
            popup.setContentText(String.join("\n", synopses));
            setIds(popup, "helpPopup");
            popup.showAndWait();
        };
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        // MAIN WINDOW: its close button quits through the same command as the menu item
        new MainWindowView(primaryStage, this.quitCommand).subscribeTo(this.events);

        // MENU, TOOL, and COMMAND BARS
        VBox topVBox = new VBox();
        topVBox.getChildren().add(this.menuBarView.getNode());
        topVBox.getChildren().add(this.toolBarView.getNode());
        topVBox.getChildren().add(this.commandLineView.getNode());

        // FILE MANAGER
        VBox fileManagerVBox = new VBox();
        fileManagerVBox.getChildren().add(this.currentBranchView.getNode());
        fileManagerVBox.getChildren().add(this.fileManagerView.getNode());

        // TEXT EDITOR
        VBox textEditorVBox = new VBox();
        textEditorVBox.getChildren().add(this.currentFileView.getNode());
        textEditorVBox.getChildren().add(this.textEditorView.getNode());
        VBox.setVgrow(this.textEditorView.getNode(), Priority.ALWAYS);

        // CENTER PANE
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.HORIZONTAL);
        splitPane.getItems().addAll(fileManagerVBox, textEditorVBox);

        // MAIN PANE
        BorderPane mainBorderPane = new BorderPane();
        mainBorderPane.setTop(topVBox);
        mainBorderPane.setCenter(splitPane);
        mainBorderPane.setBottom(this.userFeedbackView.getNode());

        // SCENE
        Scene scene = new Scene(mainBorderPane);

        // PRIMARY STAGE
        primaryStage.setTitle(MainFx.APP_TITLE);
        primaryStage.setResizable(false);
        primaryStage.setScene(scene);
        primaryStage.toFront();
        primaryStage.show();
    }


    public static void main(String[] args) {
        Application.launch(args);
    }

}
