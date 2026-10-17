package ch.supsi.minigit.frontend.view;

import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.net.URL;

// loads a view's FXML layout and injects its @FXML fields into the view, shared by all FXML views
public class FxmlViewLoader {

    private FxmlViewLoader() {}

    // loads the FXML layout and injects its @FXML fields into the given view
    static void load(String resource, Object view) {
        URL fxmlUrl = FxmlViewLoader.class.getResource(resource);
        if (fxmlUrl == null) {
            throw new IllegalStateException("FXML resource not found: " + resource);
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        fxmlLoader.setController(view);
        try {
            fxmlLoader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Error loading FXML resource: " + resource, e);
        }
    }

}
