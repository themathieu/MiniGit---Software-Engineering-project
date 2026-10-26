package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.command.NewFileCommand;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.controller.ApplicationController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.interpreter.BuiltInCommandsContracts;
import ch.supsi.minigit.frontend.interpreter.CommandExecutor;
import ch.supsi.minigit.frontend.interpreter.CommandInterpreter;
import ch.supsi.minigit.frontend.interpreter.CommandParser;
import ch.supsi.minigit.frontend.interpreter.CommandRegistry;
import ch.supsi.minigit.frontend.interpreter.CommandResult;
import ch.supsi.minigit.frontend.interpreter.handlers.HelpCommandHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.*;
import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

        // BUILT IN COMMANDS REGISTRY
        CommandRegistry registry = new CommandRegistry();
        registry.register(BuiltInCommandsContracts.CLEAR_CONTRACT,
                cmd -> CommandResult.of(OperationOutcome.success("output.clear")));
        registry.register(BuiltInCommandsContracts.TOUCH_CONTRACT,
                cmd -> CommandResult.of(backend.addFiles(cmd.arguments())));
        registry.register(BuiltInCommandsContracts.HELP_CONTRACT, new HelpCommandHandler(registry));
        CommandExecutor executor = new CommandExecutor(registry);
        CommandInterpreter interpreter = new CommandInterpreter(new CommandParser(registry), executor);

        // MODEL
        MiniGitModel miniGitModel = new MiniGitModel(backend, interpreter);

        // CONTROLLERS
        ApplicationController applicationController = new ApplicationController(miniGitModel);
        CommandExecutionController commandExecutionController = new CommandExecutionController(miniGitModel);
        RepositoryController repositoryController = new RepositoryController(miniGitModel);
        FileController fileController = new FileController(miniGitModel);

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

        // VIEWS
        this.menuBarView = new MenuBarViewFxml(commands, miniGitModel);
        this.toolBarView = new ToolBarViewFxml(commands, miniGitModel);
        this.commandLineView = new CommandLineViewFxml(commands, miniGitModel);
        this.currentBranchView = new CurrentBranchViewFxml(miniGitModel);
        this.fileManagerView = new FileManagerViewFxml(commands, miniGitModel);
        this.currentFileView = new CurrentFileViewFxml(miniGitModel);
        this.textEditorView = new TextEditorViewFxml(commands, miniGitModel);
        this.userFeedbackView = new UserFeedbackViewFxml(miniGitModel);

        applicationController.initialize(List.of(
                this.menuBarView,
                this.commandLineView,
                this.userFeedbackView
        ));

        commandExecutionController.initialize(List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.fileManagerView,
                this.userFeedbackView
        ));

        repositoryController.initialize(List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.currentBranchView,
                this.fileManagerView,
                this.textEditorView,
                this.userFeedbackView
        ));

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
