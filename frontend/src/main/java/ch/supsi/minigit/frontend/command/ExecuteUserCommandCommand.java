package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandExecutionController;

public class ExecuteUserCommandCommand implements Command {

    final private CommandExecutionController receiver;

    private String userCommand;

    public ExecuteUserCommandCommand(CommandExecutionController receiver) {
        this.receiver = receiver;
    }

    public void setUserCommand(String s) {
        this.userCommand = s;
    }

    @Override
    public void execute() {
        receiver.executeCommand(this.userCommand);
    }

}
