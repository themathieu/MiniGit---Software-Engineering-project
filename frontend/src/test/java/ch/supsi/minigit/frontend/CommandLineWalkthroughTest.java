package ch.supsi.minigit.frontend;

import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CommandLineWalkthroughTest extends AbstractMainGUITest {

    private static final String WELCOME = "This is the user feedback area...\n";

    @Test
    public void commandsChangeTheRepositoryAndTheViews() {
        step("create a repository...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
        });

        step("touch with the Enter key: files added, no output, command line emptied...", () -> {
            typeCommandAndPressEnter("touch a.txt b.txt");

            assertEquals(List.of("a.txt", "b.txt"), fileNames());
            assertEquals("", commandLine().getText());
            assertEquals(WELCOME + "New repository created.\n", feedbackText());
        });

        step("commit with the Enter button...", () -> {
            runCommand("commit -m \"first commit\" a.txt b.txt");

            assertEquals(List.of("a.txt", "b.txt"), fileNames());
            assertEquals("", commandLine().getText());
        });

        step("checkout -b creates a branch and switches to it...", () -> {
            runCommand("checkout -b dev");

            assertEquals("dev", currentBranchName());
        });

        step("a new file committed on dev...", () -> {
            runCommand("touch c.txt");
            runCommand("commit -m \"on dev\" c.txt");

            assertEquals(List.of("a.txt", "b.txt", "c.txt"), fileNames());
        });

        step("checkout main: the file of dev is not there...", () -> {
            runCommand("checkout main");

            assertEquals("main", currentBranchName());
            assertEquals(List.of("a.txt", "b.txt"), fileNames());
        });

        step("merge dev into main...", () -> {
            runCommand("merge dev");

            assertEquals("main", currentBranchName());
            assertEquals(List.of("a.txt", "b.txt", "c.txt"), fileNames());
        });

        step("branch -l lists the branches and marks the current one...", () -> {
            runCommand("clear");
            runCommand("branch -l");

            assertEquals("* main\n  dev\n", feedbackText());
        });
    }

    @Test
    public void helpErrorsAndClear() {
        step("create a repository...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newButton");
        });

        step("help prints the synopsis of every command...", () -> {
            runCommand("help");

            String output = feedbackText();
            for (String synopsis : List.of(
                    "clear",
                    "touch FILE...",
                    "rm FILE...",
                    "commit -m \"message\" FILE...",
                    "help",
                    "branch -l | -s | -d BRANCH",
                    "checkout [-b] BRANCH",
                    "merge BRANCH",
                    "ls [-l]")) {
                assertTrue(output.contains(synopsis + "\n"), "help should list: " + synopsis);
            }
        });

        step("clear empties the feedback area...", () -> {
            runCommand("clear");

            assertEquals("", feedbackText());
            assertEquals("", commandLine().getText());
        });

        step("an unknown command is reported in red...", () -> {
            runCommand("foo");

            assertEquals("foo: command not found\n", feedbackText());
            assertEquals(Color.RED, lastFeedbackLineColor());
        });

        step("a wrong syntax prints the usage...", () -> {
            runCommand("clear");
            runCommand("checkout");

            assertEquals("usage: checkout [-b] BRANCH\n", feedbackText());
            assertEquals(Color.RED, lastFeedbackLineColor());
        });

        step("a failed command does not change the views...", () -> {
            runCommand("clear");
            runCommand("checkout nope");

            assertEquals("main", currentBranchName());
            assertEquals("The branch \"nope\" does not exist.\n", feedbackText());
        });
    }

    private void runCommand(String command) {
        sleep(SLEEP_INTERVAL);
        clickOn("#commandTextField").write(command);
        clickOn("#enterButton");
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void typeCommandAndPressEnter(String command) {
        sleep(SLEEP_INTERVAL);
        clickOn("#commandTextField").write(command);
        push(KeyCode.ENTER);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private TextField commandLine() {
        return lookup("#commandTextField").queryAs(TextField.class);
    }

    private List<String> fileNames() {
        ListView<String> files = lookup("#fileManagerView").queryListView();
        return List.copyOf(files.getItems());
    }

    private String currentBranchName() {
        return lookup("#currentBranchName").queryAs(Label.class).getText();
    }

    private Color lastFeedbackLineColor() {
        TextFlow bar = lookup("#userFeedbackBar").queryAs(TextFlow.class);
        return (Color) ((Text) bar.getChildren().get(bar.getChildren().size() - 1)).getFill();
    }

}