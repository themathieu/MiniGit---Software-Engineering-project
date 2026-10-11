package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

public class ExecuteUserCommandCommand implements Command {

    final private CommandEventController receiver;

    private String userCommand;

    public ExecuteUserCommandCommand(CommandEventController  receiver) {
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
