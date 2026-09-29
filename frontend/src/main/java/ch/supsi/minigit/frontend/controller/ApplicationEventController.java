package ch.supsi.minigit.frontend.controller;

public interface ApplicationEventController extends EventController {

    void save();

    void saveFileContent(String filePath, String content);

}

