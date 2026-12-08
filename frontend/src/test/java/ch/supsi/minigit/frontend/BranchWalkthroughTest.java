package ch.supsi.minigit.frontend;

import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BranchWalkthroughTest extends AbstractMainGUITest {

    @Test
    public void newBranchWithTheDialog() {
        step("create a repository...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
            assertEquals("main", currentBranchName());
        });

        step("cancel the new branch dialog: nothing changes...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newBranchButton");
            clickOn("#newBranchDialogNameField").write("discarded");
            clickOn("#newBranchDialogCancelButton");

            assertEquals("main", currentBranchName());
            assertEquals("New repository created.", lastFeedbackLine());
        });

        step("create a branch with the toolbar button: it becomes the current one...", () -> {
            newBranchWithToolBarButton("dev");

            assertEquals("dev", currentBranchName());
            assertEquals("Branch created successfully.", lastFeedbackLine());
            assertEquals(Color.DARKGREEN, lastFeedbackLineColor());
        });

        step("create a branch with the menu item...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#editMenu");
            clickOn("#newBranchMenuItem");
            clickOn("#newBranchDialogNameField").write("feature");
            clickOn("#newBranchDialogOkButton");

            assertEquals("feature", currentBranchName());
        });

        step("a branch with the same name is refused...", () -> {
            newBranchWithToolBarButton("dev");

            assertEquals("feature", currentBranchName());
            assertEquals("A branch named \"dev\" already exists.", lastFeedbackLine());
            assertEquals(Color.RED, lastFeedbackLineColor());
        });

        step("a blank name is refused...", () -> {
            newBranchWithToolBarButton("");

            assertEquals("feature", currentBranchName());
            assertEquals("The name must not be blank.", lastFeedbackLine());
        });

        step("an invalid name is refused...", () -> {
            newBranchWithToolBarButton("my branch");

            assertEquals("feature", currentBranchName());
            assertEquals("Invalid name \"my branch\": only letters, digits, \".\", \"_\" and \"-\" are allowed.",
                    lastFeedbackLine());
        });
    }

    @Test
    public void newBranchRefusedWithChangesToCommit() {
        step("create a repository and a file not committed...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
            runCommand("touch a.txt");
        });

        step("the new branch is refused until the changes are committed...", () -> {
            newBranchWithToolBarButton("dev");

            assertEquals("main", currentBranchName());
            assertEquals("The current branch has uncommitted changes: commit them first.", lastFeedbackLine());
            assertEquals(Color.RED, lastFeedbackLineColor());
        });

        step("after the commit the branch is created...", () -> {
            runCommand("commit -m init a.txt");
            newBranchWithToolBarButton("dev");

            assertEquals("dev", currentBranchName());
            assertEquals("Branch created successfully.", lastFeedbackLine());
        });
    }

    private void newBranchWithToolBarButton(String name) {
        sleep(SLEEP_INTERVAL);
        clickOn("#newBranchButton");
        clickOn("#newBranchDialogNameField");
        if (!name.isEmpty()) {
            write(name);
        }
        clickOn("#newBranchDialogOkButton");
    }

    private void runCommand(String command) {
        sleep(SLEEP_INTERVAL);
        clickOn("#commandTextField").write(command);
        clickOn("#enterButton");
        WaitForAsyncUtils.waitForFxEvents();
    }

    private String currentBranchName() {
        return lookup("#currentBranchName").queryAs(Label.class).getText();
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