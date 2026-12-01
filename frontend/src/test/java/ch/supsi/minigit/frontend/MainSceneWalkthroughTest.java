package ch.supsi.minigit.frontend;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.*;

public class MainSceneWalkthroughTest extends AbstractMainGUITest {

    @Test
    public void walkThrough() {
        testMainScene();
        testFileMenu();
        testEditMenu();
        testHelpMenu();
        testToolBar();
        testViews();
        testFeedbackBar();
    }

    private void testMainScene() {
        step("main scene...", () -> {
            Assertions.assertTrue(primaryStage.isShowing());
            Assertions.assertEquals(MainFx.APP_TITLE, primaryStage.getTitle());

            verifyThat("#menuBar", isVisible());
            verifyThat("#fileMenu", isVisible());
            verifyThat("#editMenu", isVisible());
            verifyThat("#helpMenu", isVisible());
            verifyThat("#toolBar", isVisible());
        });
    }

    private void testFileMenu() {
        step("file menu...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");

            assertMenuItem("#newMenuItem", false);
            assertMenuItem("#openMenuItem", false);
            assertMenuItem("#saveMenuItem", true);
            assertMenuItem("#saveAsMenuItem", true);
            assertMenuItem("#quitMenuItem", false);

            sleep(SLEEP_INTERVAL);
            clickOn("#fileMenu");
        });
    }

    private void testEditMenu() {
        step("edit menu...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#editMenu");

            assertMenuItem("#newBranchMenuItem", true);
            assertMenuItem("#newFileMenuItem", true);
            assertMenuItem("#editFileMenuItem", true);
            assertMenuItem("#saveFileMenuItem", true);
            assertMenuItem("#resetFileMenuItem", true);
            assertMenuItem("#deleteFileMenuItem", true);
            assertMenuItem("#preferencesMenuItem", false);

            sleep(SLEEP_INTERVAL);
            clickOn("#editMenu");
        });
    }

    private void testHelpMenu() {
        step("help menu...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenu");

            assertMenuItem("#aboutMenuItem", false);
            assertMenuItem("#helpMenuItem", false);

            sleep(SLEEP_INTERVAL);
            clickOn("#helpMenu");
        });
    }

    private void testToolBar() {
        step("toolbar...", () -> {
            verifyThat("#newButton", isEnabled());

            verifyThat("#saveButton", isDisabled());
            verifyThat("#saveAsButton", isDisabled());
            verifyThat("#newBranchButton", isDisabled());
            verifyThat("#newFileButton", isDisabled());
            verifyThat("#editFileButton", isDisabled());
            verifyThat("#saveFileButton", isDisabled());
            verifyThat("#resetButton", isDisabled());
            verifyThat("#deleteFileButton", isDisabled());
        });
    }

    private void testViews() {
        step("views...", () -> {
            // without a repository the command line, the file manager and the editor are disabled
            verifyThat("#commandLineContainerPane", isVisible());
            verifyThat("#commandLineContainerPane", isDisabled());

            verifyThat("#currentBranchContainerPane", isVisible());
            verifyThat("#fileManagerView", isVisible());
            verifyThat("#fileManagerView", isDisabled());

            verifyThat("#currentFileContainerPane", isVisible());
            verifyThat("#textEditorContainerPane", isVisible());
            verifyThat("#textEditorContainerPane", isDisabled());
        });
    }

    private void testFeedbackBar() {
        step("feedback bar...", () -> {
            verifyThat("#userFeedbackBar", isVisible());
            Assertions.assertEquals("This is the user feedback area...\n", feedbackText());
        });
    }



}