package ch.supsi.minigit.frontend.model;

import java.util.List;

public interface CommandEventHandler extends EventHandler {

    void executeCommand(String command);

    List<String> commandSynopses();

}
