package ch.supsi.minigit.frontend.controller;

import java.util.List;

public interface CommandEventController extends EventController {

    void executeCommand(String command);

    List<String> commandSynopses();

}
