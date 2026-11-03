package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;

public class CommandExecutionController implements CommandEventController {

    private final CommandEventHandler model;

    public CommandExecutionController(CommandEventHandler model) {
        this.model = model;
    }

    @Override
    public void executeCommand(String command) {
        this.model.executeCommand(command);
    }

}
