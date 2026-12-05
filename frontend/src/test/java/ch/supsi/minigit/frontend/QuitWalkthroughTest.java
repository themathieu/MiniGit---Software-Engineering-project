package ch.supsi.minigit.frontend;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

public class QuitWalkthroughTest extends AbstractMainGUITest {

    @Test
    public void quitWithUnsavedChangesAsksConfirmation() {
        step("create a repository and a file with unsaved edits...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("a.txt");
            clickOn("#newFileDialogOkButton");

            clickOn(cellFor("a.txt"));
            clickOn("#editFileButton");
            clickOn("#fileEditor");
            interact(() -> lookup("#fileEditor").queryAs(TextArea.class).selectAll());
            write("hello");

            assertEquals("a.txt *", lookup("#currentFileName").queryAs(Label.class).getText());
        });

        step("quit and answer 'no': the application stays open...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#quitMenuItem");

            verifyThat("#quitDialog", isVisible());
            clickOn("#quitDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertTrue(primaryStage.isShowing());
            assertEquals("a.txt *", lookup("#currentFileName").queryAs(Label.class).getText());
        });

        step("quit again and answer 'yes': the application closes...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#quitMenuItem");

            verifyThat("#quitDialog", isVisible());
            clickOn("#quitDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertFalse(primaryStage.isShowing());
        });
    }

    private ListCell<String> cellFor(String fileName) {
        return lookup("#fileManagerView .list-cell").<ListCell<String>>queryAll().stream()
                .filter(cell -> fileName.equals(cell.getItem()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No cell found for " + fileName));
    }

    @Test
    public void quitWithoutARepositoryClosesAtOnce() {
        step("quit before creating a repository: nothing to lose, no confirmation...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#quitMenuItem");
            WaitForAsyncUtils.waitForFxEvents();

            assertFalse(primaryStage.isShowing());
        });
    }

    @Test
    public void quitWithAnUnsavedRepositoryAsksConfirmation() {
        step("create a repository and never save it...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
        });

        step("quit and answer 'no': the application stays open...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#quitMenuItem");

            verifyThat("#quitDialog", isVisible());
            clickOn("#quitDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertTrue(primaryStage.isShowing());
        });
    }
}
