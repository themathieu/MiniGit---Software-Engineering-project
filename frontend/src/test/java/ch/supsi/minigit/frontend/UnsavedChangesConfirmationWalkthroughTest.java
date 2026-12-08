package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.di.TestBackends;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

// Confirmation dialog when creating or opening a repository with unsaved changes
public class UnsavedChangesConfirmationWalkthroughTest extends AbstractMainGUITest {

    @Override
    protected Backend backend() {
        return TestBackends.withPreferences(new Preferences(Language.EN, PersistenceType.DATABASE));
    }

    @Test
    public void newAndOpenRepositoryAskConfirmationWhenUnsaved() {
        step("create a repository with a file and save it as 'saved'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("saved.txt");
            clickOn("#newFileDialogOkButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#commandTextField").write("commit -m init saved.txt");
            clickOn("#enterButton");
            WaitForAsyncUtils.waitForFxEvents();

            sleep(SLEEP_INTERVAL);
            clickOn("#saveButton");
            verifyThat("#saveRepositoryDialog", isVisible());
            clickOn("#saveRepositoryDialogNameField").write("saved");
            clickOn("#saveRepositoryDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();
        });

        step("start a second repository and make unsaved changes on branch 'dev'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newBranchButton");
            clickOn("#newBranchDialogNameField").write("dev");
            clickOn("#newBranchDialogOkButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("dirty.txt");
            clickOn("#newFileDialogOkButton");
        });

        step("open repository and answer 'no': nothing changes...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#openMenuItem");
            verifyThat("#openRepositoryDialog", isVisible());
            clickOn("#openRepositoryDialogNameField").write("saved");
            clickOn("#openRepositoryDialogOkButton");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("dev", currentBranchName());
            assertEquals(List.of("dirty.txt"), fileNames());
        });

        step("new repository and answer 'no': nothing changes...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("dev", currentBranchName());
            assertEquals(List.of("dirty.txt"), fileNames());
        });

        step("open repository and answer 'yes': loads 'saved'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#openMenuItem");
            verifyThat("#openRepositoryDialog", isVisible());
            clickOn("#openRepositoryDialogNameField").write("saved");
            clickOn("#openRepositoryDialogOkButton");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("main", currentBranchName());
            assertEquals(List.of("saved.txt"), fileNames());
        });

        step("make an unsaved change, then new repository and answer 'yes'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("another.txt");
            clickOn("#newFileDialogOkButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("main", currentBranchName());
            assertEquals(List.of(), fileNames());
        });
    }

    private String currentBranchName() {
        return lookup("#currentBranchName").queryAs(Label.class).getText();
    }

    private List<String> fileNames() {
        ListView<String> files = lookup("#fileManagerView").queryListView();
        return List.copyOf(files.getItems());
    }

    // the repository is saved, but the text being edited would be lost
    @Test
    public void editorEditsAskConfirmationAndAreDiscardedWithTheRepository() {
        step("create a repository with a committed file and save it as 'project'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("a.txt");
            clickOn("#newFileDialogOkButton");

            clickOn(cellFor("a.txt"));
            clickOn("#editFileButton");
            replaceEditorText("hello");
            clickOn("#saveFileButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#commandTextField").write("commit -m first a.txt");
            clickOn("#enterButton");
            WaitForAsyncUtils.waitForFxEvents();

            sleep(SLEEP_INTERVAL);
            clickOn("#saveButton");
            verifyThat("#saveRepositoryDialog", isVisible());
            clickOn("#saveRepositoryDialogNameField").write("project");
            clickOn("#saveRepositoryDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();
        });

        step("edit the file without saving it...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#editFileButton");
            replaceEditorText("hello world");

            assertEquals("a.txt *", currentFileName());
        });

        step("new repository and answer 'no': the edits stay...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("a.txt *", currentFileName());
            assertEquals("hello world", editor().getText());
        });

        step("open 'project' and answer 'no': the edits stay...", () -> {
            openRepository("project");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("a.txt *", currentFileName());
            assertEquals("hello world", editor().getText());
        });

        step("open 'project' and answer 'yes': the edits are discarded, the saved file is back...", () -> {
            openRepository("project");

            verifyThat("#unsavedChangesDialog", isVisible());
            clickOn("#unsavedChangesDialogOkButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertFalse(currentFileName().endsWith("*"));
            assertEquals(List.of("a.txt"), fileNames());

            sleep(SLEEP_INTERVAL);
            clickOn(cellFor("a.txt"));
            assertEquals("a.txt", currentFileName());
            assertEquals("hello", editor().getText());
        });
    }

    // the location first, then the confirmation
    private void openRepository(String name) {
        sleep(SLEEP_INTERVAL);
        clickOn("#fileMenu");
        sleep(SLEEP_INTERVAL);
        clickOn("#openMenuItem");
        verifyThat("#openRepositoryDialog", isVisible());
        clickOn("#openRepositoryDialogNameField").write(name);
        clickOn("#openRepositoryDialogOkButton");
    }

    private void replaceEditorText(String text) {
        clickOn("#fileEditor");
        interact(() -> editor().selectAll());
        write(text);
    }

    private ListCell<String> cellFor(String fileName) {
        return lookup("#fileManagerView .list-cell").<ListCell<String>>queryAll().stream()
                .filter(cell -> fileName.equals(cell.getItem()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No cell found for " + fileName));
    }

    private String currentFileName() {
        return lookup("#currentFileName").queryAs(Label.class).getText();
    }

    private TextArea editor() {
        return lookup("#fileEditor").queryAs(TextArea.class);
    }
}
