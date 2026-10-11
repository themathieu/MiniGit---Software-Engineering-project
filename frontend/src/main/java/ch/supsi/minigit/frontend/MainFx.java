package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.controller.ApplicationController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.*;
import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;

public class MainFx extends Application {

    public static final String APP_TITLE = "MiniGit";

    final private MiniGitModel miniGitModel;
    final private ControlledFxView menuBarView;
    final private ControlledFxView toolBarView;
    final private ControlledFxView commandLineView;
    final private UncontrolledFxView currentBranchView;
    final private ControlledFxView fileManagerView;
    final private UncontrolledFxView currentFileView;
    final private ControlledFxView textEditorView;
    final private UncontrolledFxView userFeedbackView;
    final private ApplicationController applicationController;
    final private CommandExecutionController commandExecutionController;
    final private RepositoryController repositoryController;
    public MainFx() {
        // MODELS
        this.miniGitModel = MiniGitModel.getInstance();

        // VIEWS
        this.menuBarView = MenuBarViewFxml.getInstance();
        this.toolBarView = ToolBarViewFxml.getInstance();
        this.commandLineView = CommandLineViewFxml.getInstance();
        this.currentBranchView = CurrentBranchViewFxml.getInstance();
        this.fileManagerView = FileManagerViewFxml.getInstance();
        this.currentFileView = CurrentFileViewFxml.getInstance();
        this.textEditorView = TextEditorViewFxml.getInstance();
        this.userFeedbackView = UserFeedbackViewFxml.getInstance();
        this.currentBranchView.initialize(this.miniGitModel);

        // CONTROLLERS
        this.applicationController = ApplicationController.getInstance();
        this.commandExecutionController = CommandExecutionController.getInstance();
        this.repositoryController = RepositoryController.getInstance();

        // COMMANDS
        HashMap<String, Command> commands = new HashMap<>();

        Command executeUserCommandCommand = new ExecuteUserCommandCommand(this.commandExecutionController);
        commands.put("executeUserCommandCommand", executeUserCommandCommand);

        Command newRepositoryCommand = new NewRepositoryCommand(this.repositoryController);
        commands.put("newRepositoryCommand", newRepositoryCommand);

        // SCAFFOLDING of M-V-C
        this.menuBarView.initialize(commands, this.miniGitModel);
        this.toolBarView.initialize(commands, this.miniGitModel);
        this.commandLineView.initialize(commands, this.miniGitModel);
        this.fileManagerView.initialize(commands, this.miniGitModel);
        this.textEditorView.initialize(commands, this.miniGitModel);
        this.userFeedbackView.initialize(this.miniGitModel);

        this.applicationController.initialize(List.of(
                this.menuBarView,
                this.commandLineView,
                this.userFeedbackView
        ));

        this.commandExecutionController.initialize(List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.userFeedbackView
        ));

        this.repositoryController.initialize(List.of(
                this.currentBranchView,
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
