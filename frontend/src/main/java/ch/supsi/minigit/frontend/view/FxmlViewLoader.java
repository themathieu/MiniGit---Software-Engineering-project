package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.i18n.MessageProvider;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.ResourceBundle;

// loads a view's FXML layout and injects its @FXML fields into the view, shared by all FXML views
public class FxmlViewLoader {

    private FxmlViewLoader() {}

    // loads the FXML layout and injects its @FXML fields into the given view
    static void load(String resource, Object view) {
        load(resource, view, null);
    }

    // as above; the %key texts of the FXML are read from the messages, in the preferred language
    static void load(String resource, Object view, MessageProvider messages) {
        URL fxmlUrl = FxmlViewLoader.class.getResource(resource);
        if (fxmlUrl == null) {
            throw new IllegalStateException("FXML resource not found: " + resource);
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        fxmlLoader.setController(view);
        if (messages != null) {
            fxmlLoader.setResources(asResourceBundle(messages));
        }
        try {
            fxmlLoader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Error loading FXML resource: " + resource, e);
        }
    }

    // the FXMLLoader wants a ResourceBundle: this one asks the message provider, so there is one source for all texts
    private static ResourceBundle asResourceBundle(MessageProvider messages) {
        return new ResourceBundle() {
            @Override
            protected Object handleGetObject(String key) {
                return messages.message(key);
            }

            // the FXMLLoader checks the key first: the message provider always has an answer
            @Override
            public boolean containsKey(String key) {
                return key != null;
            }

            @Override
            public Enumeration<String> getKeys() {
                return Collections.emptyEnumeration();
            }
        };
    }
}