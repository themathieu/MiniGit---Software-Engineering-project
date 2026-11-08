package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.command.*;
import ch.supsi.minigit.frontend.controller.ApplicationController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.i18n.ResourceBundleMessageProvider;
import ch.supsi.minigit.frontend.interpreter.*;
import ch.supsi.minigit.frontend.model.operation.*;
import ch.supsi.minigit.frontend.view.*;
import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ch.supsi.minigit.frontend.model.CommandModel;
import ch.supsi.minigit.frontend.model.FileModel;
import ch.supsi.minigit.frontend.model.RepositoryModel;
import ch.supsi.minigit.frontend.model.event.ModelEventPublisher;
import ch.supsi.minigit.frontend.controller.VersionControlController;
import ch.supsi.minigit.frontend.model.VersionControlModel;
import java.util.function.BooleanSupplier;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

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

    public MainFx() {
        // BACKEND
        MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());

        // MODEL: one publisher shared by the models (Subject side) and the views (Observer side)
        ModelEventPublisher events = new ModelEventPublisher();
        RepositoryStatePublisher repositoryState = new RepositoryStatePublisher(backend, events);

        // OPERATIONS: the only frontend objects that call the backend, shared by GUI actions and commands
        RepositoryOperations repositoryOperations = new DefaultRepositoryOperations(backend, repositoryState);
        FileOperations fileOperations = new DefaultFileOperations(backend, repositoryState);
        VersionControlOperations versionControlOperations = new DefaultVersionControlOperations(backend, repositoryState);

        // COMMAND INTERPRETER: its handlers use the operations
        CommandInterpreter interpreter = BuiltInCommands.interpreter(fileOperations, versionControlOperations);

        RepositoryModel repositoryModel = new RepositoryModel(repositoryOperations, events);
        FileModel fileModel = new FileModel(fileOperations, events);
        VersionControlModel versionControlModel = new VersionControlModel(versionControlOperations, events);
        CommandModel commandModel = new CommandModel(interpreter, events);

        // CONTROLLERS: each one knows only the handler interface of its model
        ApplicationController applicationController = new ApplicationController(repositoryModel);
        CommandExecutionController commandExecutionController = new CommandExecutionController(commandModel);
        RepositoryController repositoryController = new RepositoryController(repositoryModel);
        FileController fileController = new FileController(fileModel);
        VersionControlController versionControlController = new VersionControlController(versionControlModel);

        // COMMANDS
        Map<String, Command> commands = new HashMap<>();
        commands.put("executeUserCommandCommand", new ExecuteUserCommandCommand(commandExecutionController));
        commands.put("newRepositoryCommand", new NewRepositoryCommand(repositoryController));

        Supplier<Optional<String>> fileDialogSupplier = () -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("New File");
            dialog.setHeaderText("Create a new file");
            dialog.setContentText("File name:");
            return dialog.showAndWait();
        };

        commands.put("newFileCommand", new NewFileCommand(fileController, fileDialogSupplier));

        // confirmation dialog of "Delete file": texts come from the message bundles
        MessageProvider messages = new ResourceBundleMessageProvider("i18n.messages", Locale.getDefault());
        Predicate<String> deleteConfirmation = getDeleteConfirmation(messages);
        commands.put("deleteFileCommand", new DeleteFileCommand(fileController, deleteConfirmation));
        commands.put("selectFileCommand", new SelectFileCommand(fileController));
        commands.put("editFileCommand", new EditFileCommand(fileController));
        commands.put("editContentCommand", new EditContentCommand(fileController));
        commands.put("saveFileCommand", new SaveFileCommand(fileController));
        commands.put("resetFileCommand", new ResetFileCommand(fileController, getResetConfirmation(messages)));
        commands.put("deleteCurrentFileCommand", new DeleteCurrentFileCommand(fileController, getDeleteCurrentFileConfirmation(messages)));
        CommitDialogView commitDialog = new CommitDialogView(messages);
        commands.put("commitCommand", new CommitCommand(versionControlController, commitDialog::ask));

        // VIEWS
        this.menuBarView = new MenuBarViewFxml(commands);
        this.toolBarView = new ToolBarViewFxml(commands);
        this.commandLineView = new CommandLineViewFxml(commands);
        this.currentBranchView = new CurrentBranchViewFxml();
        this.fileManagerView = new FileManagerViewFxml(commands);
        this.currentFileView = new CurrentFileViewFxml();
        this.textEditorView = new TextEditorViewFxml(commands);
        this.userFeedbackView = new UserFeedbackViewFxml();

        // OBSERVERS: every view subscribes to the model events it shows
        List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.currentBranchView,
                this.fileManagerView,
                this.currentFileView,
                this.textEditorView,
                this.userFeedbackView
        ).forEach(view -> view.subscribeTo(events));
        commitDialog.subscribeTo(events);




    }

    private static Predicate<String> getDeleteConfirmation(MessageProvider messages) {
        return fileName -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.delete.title"));
            dialog.setHeaderText(messages.message("dialog.file.delete.header", List.of(fileName)));
            dialog.setContentText(messages.message("dialog.file.delete.content"));
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    // same dialog as the context menu, but the name of the file is not known here: the model deletes its current file
    private static BooleanSupplier getDeleteCurrentFileConfirmation(MessageProvider messages) {
        return () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.delete.title"));
            dialog.setHeaderText(messages.message("dialog.file.delete.current.header"));
            dialog.setContentText(messages.message("dialog.file.delete.content"));
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    private static BooleanSupplier getResetConfirmation(MessageProvider messages) {
        return () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.reset.title"));
            dialog.setHeaderText(messages.message("dialog.file.reset.header"));
            dialog.setContentText(messages.message("dialog.file.reset.content"));
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // handle the main window close request
        // in real life, this event should not be dealt with here!
        // it should actually be delegated to a suitable ExitController!
        primaryStage.setOnCloseRequest(
                windowEvent -> {
                    // consume the window event (the main window would be closed otherwise no matter what)
                    windowEvent.consume();

                    // quit the app
                    // remove this hard close
                    // delegate the work to a suitable controller
                    primaryStage.close();
                }
        );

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
