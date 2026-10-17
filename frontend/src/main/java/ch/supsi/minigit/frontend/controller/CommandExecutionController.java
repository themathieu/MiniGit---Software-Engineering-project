package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.CommandEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public class CommandExecutionController extends AbstractEventController implements CommandEventController {

    private final CommandEventHandler model;

    protected CommandExecutionController(CommandEventHandler model) {
        this.model = model;
    }

    @Override
    public void executeCommand(String command) {
        this.model.executeCommand(command);

        // then update your views
        this.updateViews();
    }

}
