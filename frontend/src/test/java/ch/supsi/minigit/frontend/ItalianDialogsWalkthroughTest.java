package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.di.TestBackends;
import javafx.scene.control.Button;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ItalianDialogsWalkthroughTest extends AbstractMainGUITest {
    @Override
    protected Backend backend() {
        return TestBackends.withPreferences(new Preferences(Language.IT, PersistenceType.FILESYSTEM));
    }

    @Test
    public void okAndCancelButtonsAreInTheLanguageOfThePreferences() {
        step("open the new file dialog and check the labels of its buttons...", () -> {
            newRepository();
            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");

            assertEquals("OK", lookup("#newFileDialogOkButton").queryAs(Button.class).getText());
            assertEquals("Annulla", lookup("#newFileDialogCancelButton").queryAs(Button.class).getText());

            clickOn("#newFileDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();
        });
    }
}
