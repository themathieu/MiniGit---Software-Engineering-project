package ch.supsi.minigit.frontend.model;

public interface ExitHandler extends EventHandler, UnsavedChanges {

    void quit();

}