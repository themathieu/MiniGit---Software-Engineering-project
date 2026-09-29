package ch.supsi.minigit.frontend.model;

public interface CommandEventHandler extends EventHandler {

    void executeCommand(String command);

}
