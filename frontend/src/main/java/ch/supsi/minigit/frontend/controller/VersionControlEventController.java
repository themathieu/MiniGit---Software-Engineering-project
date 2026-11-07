package ch.supsi.minigit.frontend.controller;

import java.util.List;

public interface VersionControlEventController extends EventController {

    void commit(String message, List<String> fileNames);
}
