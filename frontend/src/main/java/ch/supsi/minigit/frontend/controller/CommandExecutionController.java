package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;

import java.util.List;

public class CommandExecutionController implements CommandEventController {

    private static CommandExecutionController myself;

    private MiniGitModel miniGitModel;

    private List<DataView> views;

    protected CommandExecutionController() {
        this.miniGitModel = MiniGitModel.getInstance();
    }

    public static CommandExecutionController getInstance() {
        if (myself == null) {
            myself = new CommandExecutionController();
        }

        return myself;
    }

    public void initialize(List<DataView> views) {
        this.views = views;
    }

    @Override
    public void executeCommand(String command) {
        // do whatever you must do to execute a command
        miniGitModel.setCurrentCommand(command);

        // then update your views
        this.views.forEach(DataView::update);
    }

}
