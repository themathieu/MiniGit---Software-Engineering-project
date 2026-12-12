package ch.supsi.minigit.frontend;

import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DialogPane;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

public class DialogsWalkthroughTest extends AbstractMainGUITest {

    @Test
    public void helpAboutAndPreferencesDialogsShowExpectedContent() {
        step("open and close the help popup, checking its content...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenuItem");

            verifyThat("#helpPopup", isVisible());
            DialogPane pane = lookup("#helpPopup").queryAs(DialogPane.class);
            assertEquals("Available commands", pane.getHeaderText());
            assertTrue(pane.getContentText().contains("clear"));
            assertTrue(pane.getContentText().contains("help"));

            clickOn("#helpPopupOkButton");
            WaitForAsyncUtils.waitForFxEvents();
        });

        step("open and close the About dialog, checking its content...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#aboutMenuItem");

            verifyThat("#aboutPopup", isVisible());
            DialogPane pane = lookup("#aboutPopup").queryAs(DialogPane.class);
            assertEquals("MiniGit", pane.getHeaderText());
            String content = pane.getContentText();
            assertTrue(content.contains("Release:"));
            assertTrue(content.contains("Developers:"));
            assertTrue(content.contains("Client version:"));
            assertTrue(content.contains("Backend version:"));

            clickOn("#aboutPopupOkButton");
            WaitForAsyncUtils.waitForFxEvents();
        });

        step("open and close the preferences dialog, checking its content...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#editMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#preferencesMenuItem");

            verifyThat("#preferencesDialog", isVisible());
            DialogPane pane = lookup("#preferencesDialog").queryAs(DialogPane.class);
            assertEquals("The changes apply at the next start.", pane.getHeaderText());

            verifyThat("#preferencesLanguageChoiceBox", isVisible());
            verifyThat("#preferencesPersistenceChoiceBox", isVisible());
            ChoiceBox<?> language = lookup("#preferencesLanguageChoiceBox").queryAs(ChoiceBox.class);
            ChoiceBox<?> persistence = lookup("#preferencesPersistenceChoiceBox").queryAs(ChoiceBox.class);
            assertFalse(language.getItems().isEmpty());
            assertNotNull(language.getValue());
            assertFalse(persistence.getItems().isEmpty());
            assertNotNull(persistence.getValue());

            assertEquals("OK", lookup("#preferencesDialogOkButton").queryAs(Button.class).getText());
            assertEquals("Cancel", lookup("#preferencesDialogCancelButton").queryAs(Button.class).getText());

            clickOn("#preferencesDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();
        });
    }
}
