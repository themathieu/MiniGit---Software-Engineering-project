package ch.supsi.minigit.frontend;

import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.*;

public class RepositoryWalkthroughTest extends AbstractMainGUITest {

    @Test
    public void newRepositoryWithMenuItem() {
        step("new repository with the menu item...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
            sleep(SLEEP_INTERVAL);
            clickOn("#newMenuItem");

            testRepositoryCreated();
        });
    }

    @Test
    public void newRepositoryWithToolBarButton() {
        step("new repository with the toolbar button...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");

            testRepositoryCreated();
        });
    }

    private void testRepositoryCreated() {
        testFeedback();
        testCurrentBranch();
        testFileMenu();
        testEditMenu();
        testToolBar();
        testViews();
    }

    private void testFeedback() {
        Assertions.assertEquals(
                "This is the user feedback area...\n"
                        + "New repository created.\n",
                feedbackText());

        TextFlow bar = lookup("#userFeedbackBar").queryAs(TextFlow.class);
        Text last = (Text) bar.getChildren().get(bar.getChildren().size() - 1);
        Assertions.assertEquals(Color.DARKGREEN, last.getFill());
    }

    private void testCurrentBranch() {
        Assertions.assertEquals("main", lookup("#currentBranchName").queryAs(Label.class).getText());
    }

    private void testFileMenu() {
        sleep(SLEEP_INTERVAL);
        clickOn("#fileMenu");

        assertMenuItem("#newMenuItem", false);
        assertMenuItem("#openMenuItem", false);
        assertMenuItem("#saveMenuItem", true);
        assertMenuItem("#saveAsMenuItem", true);
        assertMenuItem("#quitMenuItem", false);

        sleep(SLEEP_INTERVAL);
        clickOn("#fileMenu");
    }

    private void testEditMenu() {
        sleep(SLEEP_INTERVAL);
        clickOn("#editMenu");

        assertMenuItem("#newBranchMenuItem", false);
        assertMenuItem("#newFileMenuItem", false);
        assertMenuItem("#editFileMenuItem", true);
        assertMenuItem("#deleteFileMenuItem", true);
        assertMenuItem("#saveFileMenuItem", true);
        assertMenuItem("#resetFileMenuItem", true);
        assertMenuItem("#preferencesMenuItem", false);

        sleep(SLEEP_INTERVAL);
        clickOn("#editMenu");
    }

    private void testToolBar() {
        verifyThat("#newButton", isEnabled());
        verifyThat("#newBranchButton", isEnabled());
        verifyThat("#newFileButton", isEnabled());

        verifyThat("#saveButton", isDisabled());
        verifyThat("#saveAsButton", isDisabled());
        verifyThat("#editFileButton", isDisabled());
        verifyThat("#deleteFileButton", isDisabled());
        verifyThat("#saveFileButton", isDisabled());
        verifyThat("#resetButton", isDisabled());
    }

    private void testViews() {
        verifyThat("#commandLineContainerPane", isEnabled());
        verifyThat("#fileManagerView", isEnabled());
        verifyThat("#textEditorContainerPane", isEnabled());
    }

}