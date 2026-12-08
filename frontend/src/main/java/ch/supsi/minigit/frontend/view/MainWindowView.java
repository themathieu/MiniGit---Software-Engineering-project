package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.event.ApplicationQuitEvent;
import ch.supsi.minigit.frontend.observer.ObserverRegistry;
import javafx.stage.Stage;

import java.util.Objects;

public class MainWindowView implements DataView {

    private final Stage stage;

    public MainWindowView(Stage stage, Command quitCommand) {
        this.stage = Objects.requireNonNull(stage, "stage cannot be null");
        Objects.requireNonNull(quitCommand, "quitCommand cannot be null");

        this.stage.setOnCloseRequest(event -> {
            event.consume();
            quitCommand.execute();
        });
    }

    @Override
    public void subscribeTo(ObserverRegistry events) {
        events.addObserver(event -> this.stage.close(), ApplicationQuitEvent.class);
    }
}