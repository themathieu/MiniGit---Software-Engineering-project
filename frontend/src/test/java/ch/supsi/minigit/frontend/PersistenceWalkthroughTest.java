package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.di.TestBackends;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

public class PersistenceWalkthroughTest extends AbstractMainGUITest {

    @Override
    protected Backend backend() {
        return TestBackends.withPreferences(new Preferences(Language.EN, PersistenceType.DATABASE));
    }

    @Test
    public void saveAndSaveAsWithAName() {
        step("create a repository...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
        });

        step("save a repository never saved: the name is asked, cancel does nothing...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#saveButton");
            verifyThat("#saveRepositoryDialog", isVisible());
            clickOn("#saveRepositoryDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("New repository created.", lastFeedbackLine());
        });

        step("save it with a name...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#saveButton");
            saveWithName("project");

            assertEquals("Repository saved in \"project\".", lastFeedbackLine());
            assertEquals(Color.DARKGREEN, lastFeedbackLineColor());
        });

        step("save again: no dialog, the same name...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            clickOn("#saveMenuItem");
            WaitForAsyncUtils.waitForFxEvents();

            assertTrue(lookup("#saveRepositoryDialog").tryQuery().isEmpty());
            assertEquals(2, feedbackText().split("Repository saved in \"project\".", -1).length - 1);
        });

        step("save as with a name already used is refused...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            clickOn("#saveAsMenuItem");
            saveWithName("project");

            assertEquals("repository project already exists", lastFeedbackLine());
            assertEquals(Color.RED, lastFeedbackLineColor());
        });

        step("save as with a blank name is refused...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#saveAsButton");
            saveWithName("");

            assertEquals("Choose where to save the repository.", lastFeedbackLine());
            assertEquals(Color.RED, lastFeedbackLineColor());
        });
    }

    @Test
    public void openRepositoryRestoresStateAndRefreshesViews() {
        step("create a repository with a branch and a committed file, then save it...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newBranchButton");
            clickOn("#newBranchDialogNameField").write("dev");
            clickOn("#newBranchDialogOkButton");

            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("a.txt");
            clickOn("#newFileDialogOkButton");

            clickOn(cellFor("a.txt"));
            clickOn("#editFileButton");
            clickOn("#fileEditor");
            interact(() -> editor().selectAll());
            write("hello");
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

            assertEquals("Repository saved in \"project\".", lastFeedbackLine());
        });

        step("create a new empty repository so branch and files reset...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("main", currentBranchName());
            assertEquals(List.of(), fileNames());
        });

        step("cancel the open repository dialog: nothing changes...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#openMenuItem");

            verifyThat("#openRepositoryDialog", isVisible());
            clickOn("#openRepositoryDialogCancelButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("main", currentBranchName());
            assertEquals(List.of(), fileNames());
        });

        step("opening a missing repository reports an error...", () -> {
            openRepositoryConfirmingTheDiscard("missing");

            assertEquals("Repository \"missing\" not found.", lastFeedbackLine());
            assertEquals(Color.RED, lastFeedbackLineColor());
            assertEquals("main", currentBranchName());
            assertEquals(List.of(), fileNames());
        });

        step("opening the saved repository restores branch, files and enables widgets...", () -> {
            openRepositoryConfirmingTheDiscard("project");

            assertEquals("Repository loaded from \"project\".", lastFeedbackLine());
            assertEquals(Color.DARKGREEN, lastFeedbackLineColor());
            assertEquals("dev", currentBranchName());
            assertEquals(List.of("a.txt"), fileNames());

            verifyThat("#saveButton", isEnabled());
            verifyThat("#saveAsButton", isEnabled());
            verifyThat("#newBranchButton", isEnabled());
            verifyThat("#newFileButton", isEnabled());
            verifyThat("#editFileButton", isEnabled());
            verifyThat("#deleteFileButton", isEnabled());
        });

        step("the content and the commit of the file came back too...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn(cellFor("a.txt"));

            assertEquals("hello", editor().getText());
            assertEquals(Color.BLACK, cellFor("a.txt").getTextFill());
        });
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

    private void saveWithName(String name) {
        verifyThat("#saveRepositoryDialog", isVisible());
        clickOn("#saveRepositoryDialogNameField");
        if (!name.isEmpty()) {
            write(name);
        }
        clickOn("#saveRepositoryDialogOkButton");
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void openRepositoryConfirmingTheDiscard(String name) {
        openRepository(name);
        if (lookup("#unsavedChangesDialog").tryQuery().isPresent()) {
            clickOn("#unsavedChangesDialogOkButton");
        }
        WaitForAsyncUtils.waitForFxEvents();
    }
}
