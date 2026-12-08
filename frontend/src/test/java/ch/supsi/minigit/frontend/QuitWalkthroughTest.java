package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.di.TestBackends;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

public class QuitWalkthroughTest extends AbstractMainGUITest {

    // database persistence: its name dialog can be driven, the native file chooser cannot
    @Override
    protected Backend backend() {
        return TestBackends.withPreferences(new Preferences(Language.EN, PersistenceType.DATABASE));
    }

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

    @Test
    public void quitAfterOpeningASavedRepositoryClosesAtOnce() {
        step("create a repository and save it as 'project'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#saveButton");
            verifyThat("#saveRepositoryDialog", isVisible());
            clickOn("#saveRepositoryDialogNameField").write("project");
            clickOn("#saveRepositoryDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();
        });

        step("change it, then open 'project' and discard the change...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("a.txt");
            clickOn("#newFileDialogOkButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#openMenuItem");
            verifyThat("#openRepositoryDialog", isVisible());
            clickOn("#openRepositoryDialogNameField").write("project");
            clickOn("#openRepositoryDialogOkButton");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();
        });

        step("the opened repository is saved: quit closes without asking...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#quitMenuItem");
            WaitForAsyncUtils.waitForFxEvents();

            assertFalse(primaryStage.isShowing());
        });
    }
}
