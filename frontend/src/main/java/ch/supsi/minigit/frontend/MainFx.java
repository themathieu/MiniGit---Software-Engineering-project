package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.di.BackendFacadesModule;
import ch.supsi.minigit.frontend.di.GuiModule;
import ch.supsi.minigit.frontend.di.I18nModule;
import ch.supsi.minigit.frontend.di.ModelModule;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import ch.supsi.minigit.frontend.view.CommandLineViewFxml;
import ch.supsi.minigit.frontend.view.CurrentBranchViewFxml;
import ch.supsi.minigit.frontend.view.CurrentFileViewFxml;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.FileManagerViewFxml;
import ch.supsi.minigit.frontend.view.MainWindowView;
import ch.supsi.minigit.frontend.view.MenuBarViewFxml;
import ch.supsi.minigit.frontend.view.TextEditorViewFxml;
import ch.supsi.minigit.frontend.view.ToolBarViewFxml;
import ch.supsi.minigit.frontend.view.UserFeedbackViewFxml;
import ch.supsi.minigit.frontend.view.WidgetDirector;
import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;


public class MainFx extends Application {

    public static final String APP_TITLE = "MiniGit";

    @Inject private MenuBarViewFxml menuBarView;
    @Inject private ToolBarViewFxml toolBarView;
    @Inject private CommandLineViewFxml commandLineView;
    @Inject private CurrentBranchViewFxml currentBranchView;
    @Inject private FileManagerViewFxml fileManagerView;
    @Inject private CurrentFileViewFxml currentFileView;
    @Inject private TextEditorViewFxml textEditorView;
    @Inject private UserFeedbackViewFxml userFeedbackView;
    @Inject private WidgetDirector widgetDirector;
    @Inject private ModelEventPublisher events;
    @Inject @Named(GuiModule.QUIT) private Command quitCommand;
    @Inject private StartupCheck startupCheck;

    public MainFx() {
        this(new Backend());
    }

    public MainFx(Backend backend) {
        Guice.createInjector(new BackendFacadesModule(backend), new I18nModule(), new ModelModule(), new GuiModule())
                .injectMembers(this);

        // OBSERVERS
        List.<DataView>of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.currentBranchView,
                this.fileManagerView,
                this.currentFileView,
                this.textEditorView,
                this.userFeedbackView,
                this.widgetDirector
        ).forEach(view -> view.subscribeTo(this.events));
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        if (!this.startupCheck.passes()) {
            Platform.exit();
            return;
        }

        // MAIN WINDOW
        new MainWindowView(primaryStage, this.quitCommand).subscribeTo(this.events);

        // MENU, TOOL, COMMAND BARS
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