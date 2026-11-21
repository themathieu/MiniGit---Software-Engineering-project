package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;

import java.util.List;

public class CommandExecutionController implements CommandEventController {

    private final CommandEventHandler model;

    public CommandExecutionController(CommandEventHandler model) {
        this.model = model;
    }

    @Override
    public void executeCommand(String command) {
        this.model.executeCommand(command);
    }

    @Override
    public List<String> commandSynopses() {
        return this.model.commandSynopses();
    }

}
