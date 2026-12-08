package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.frontend.di.TestBackends;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

// Save and Save as with the database persistence
public class SaveRepositoryWalkthroughTest extends AbstractMainGUITest {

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

    private void saveWithName(String name) {
        verifyThat("#saveRepositoryDialog", isVisible());
        clickOn("#saveRepositoryDialogNameField");
        if (!name.isEmpty()) {
            write(name);
        }
        clickOn("#saveRepositoryDialogOkButton");
        WaitForAsyncUtils.waitForFxEvents();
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
