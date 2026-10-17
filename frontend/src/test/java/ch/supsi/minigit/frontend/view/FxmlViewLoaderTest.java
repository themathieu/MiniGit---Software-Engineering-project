package ch.supsi.minigit.frontend.view;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FxmlViewLoaderTest {

    // fake view with the fx:ids of currentfileview.fxml
    static class FakeView {
        @FXML
        HBox currentFileContainerPane;
        @FXML
        Label currentFileName;
    }

    @BeforeAll
    static void initJFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // toolkit already started by another test
        }
    }

    @Test
    void loadInjectsTheFxmlFieldsIntoTheView() {
        FakeView view = new FakeView();

        FxmlViewLoader.load("/currentfileview.fxml", view);

        assertNotNull(view.currentFileContainerPane);
        assertNotNull(view.currentFileName);
    }

    @Test
    void loadRejectsAMissingResource() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> FxmlViewLoader.load("/no-such-view.fxml", new FakeView()));

        assertTrue(e.getMessage().contains("/no-such-view.fxml"));
    }
}