package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.di.TestBackends;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

// Open repository with the database persistence dialog
public class OpenRepositoryWalkthroughTest extends AbstractMainGUITest {

    @Override
    protected Backend backend() {
        return TestBackends.withPreferences(new Preferences(Language.EN, PersistenceType.DATABASE));
    }

    @Test
    public void openRepositoryRestoresStateAndRefreshesViews() {
        step("create a repository with a branch and a file, then save it...", () -> {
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
            openWithName("missing");

            assertEquals("Repository \"missing\" not found.", lastFeedbackLine());
            assertEquals(Color.RED, lastFeedbackLineColor());
            assertEquals("main", currentBranchName());
            assertEquals(List.of(), fileNames());
        });

        step("opening the saved repository restores branch, files and enables widgets...", () -> {
            openWithName("project");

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
    }

    private void openWithName(String name) {
        sleep(SLEEP_INTERVAL);
        clickOn("#fileMenu");
        sleep(SLEEP_INTERVAL);
        clickOn("#openMenuItem");
        verifyThat("#openRepositoryDialog", isVisible());
        clickOn("#openRepositoryDialogNameField");
        if (!name.isEmpty()) {
            write(name);
        }
        clickOn("#openRepositoryDialogOkButton");
        if (lookup("#unsavedChangesDialog").tryQuery().isPresent()) {
            clickOn("#unsavedChangesDialogOkButton");
        }
        WaitForAsyncUtils.waitForFxEvents();
    }

    private String currentBranchName() {
        return lookup("#currentBranchName").queryAs(Label.class).getText();
    }

    private List<String> fileNames() {
        ListView<String> files = lookup("#fileManagerView").queryListView();
        return List.copyOf(files.getItems());
    }

    private String lastFeedbackLine() {
        String[] lines = feedbackText().split("\n");
        return lines[lines.length - 1];
    }

    private Color lastFeedbackLineColor() {
        TextFlow bar = lookup("#userFeedbackBar").queryAs(TextFlow.class);
        return (Color) ((Text) bar.getChildren().get(bar.getChildren().size() - 1)).getFill();
    }
}
