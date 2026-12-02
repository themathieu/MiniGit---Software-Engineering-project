package ch.supsi.minigit.frontend.model;

public interface ExitHandler extends EventHandler {

    boolean hasUnsavedChanges();

    void quit();

}