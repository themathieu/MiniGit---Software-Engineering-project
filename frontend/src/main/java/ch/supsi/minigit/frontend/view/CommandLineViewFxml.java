package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.model.AbstractModel;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;

public class CommandLineViewFxml implements ControlledFxView {

    private static CommandLineViewFxml myself;

    private MiniGitModel miniGitModel;

    @FXML
    private HBox commandLineContainerPane;

    @FXML
    private Label commandLabel;

    @FXML
    private TextField commandTextField;

    @FXML
    private Button enterButton;

    private CommandLineViewFxml() {}

    public static CommandLineViewFxml getInstance() {
        if (myself == null) {
            myself = new CommandLineViewFxml();

            try {
                URL fxmlUrl = CommandLineViewFxml.class.getResource("/commandlinebar.fxml");
                if (fxmlUrl != null) {
                    FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
                    fxmlLoader.setController(myself);
                    fxmlLoader.load();
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return myself;
    }

    @Override
    public void initialize(HashMap<String, Command> commands, AbstractModel model) {
        this.createBehaviour(commands);

        // useful in case we need to fetch extra info from our filesystem model
        this.miniGitModel = (MiniGitModel) model;
    }

    private void createBehaviour(HashMap<String, Command> commands) {
        ExecuteUserCommandCommand command = (ExecuteUserCommandCommand) commands.get("executeUserCommandCommand");

        this.enterButton.setOnAction(event -> { command.setUserCommand(commandTextField.getText()); command.execute(); });
        this.commandTextField.setOnAction(event -> { command.setUserCommand(commandTextField.getText()); command.execute(); });
    }

    @Override
    public Node getNode() {
        return this.commandLineContainerPane;
    }

    @Override
    public void update() {
        // get your data from the model, if needed
        // then update this view here
        System.out.println(this.getClass().getSimpleName() + " last command was..." + miniGitModel.getCurrentCommand());
    }

}
