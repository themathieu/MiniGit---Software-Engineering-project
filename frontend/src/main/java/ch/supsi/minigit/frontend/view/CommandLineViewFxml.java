package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import javafx.beans.property.BooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Map;

public class CommandLineViewFxml implements ControlledFxView {

    @FXML
    private HBox commandLineContainerPane;

    @FXML
    private Label commandLabel;

    @FXML
    private TextField commandTextField;

    @FXML
    private Button enterButton;

    public CommandLineViewFxml(Map<String, Command> commands, MessageProvider messages) {
        FxmlViewLoader.load("/commandlinebar.fxml", this, messages);
        this.createBehaviour(commands);
    }


    private void createBehaviour(Map<String, Command> commands) {
        ExecuteUserCommandCommand command = (ExecuteUserCommandCommand) commands.get("executeUserCommandCommand");

        this.enterButton.setOnAction(event -> this.executeTypedCommand(command));
        this.commandTextField.setOnAction(event -> this.executeTypedCommand(command));
    }

    private void executeTypedCommand(ExecuteUserCommandCommand command) {
        command.setUserCommand(this.commandTextField.getText());
        command.execute();
        this.commandTextField.clear();
    }

    @Override
    public Node getNode() {
        return this.commandLineContainerPane;
    }

    // the text field and the button inherit the state of their container
    @Override
    public List<BooleanProperty> repositoryWidgets() {
        return List.of(this.commandLineContainerPane.disableProperty());
    }

}
