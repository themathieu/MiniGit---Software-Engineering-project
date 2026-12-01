package ch.supsi.minigit.frontend;

import javafx.geometry.Bounds;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isDisabled;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;

public class FileWalkthroughTest extends AbstractMainGUITest {

    @Test
    public void newFileWithTheDialog() {
        step("create a repository...", this::newRepository);

        step("cancel the new file dialog...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#newFileButton");
            clickOn("#newFileDialogNameField").write("discarded.txt");
            clickOn("#newFileDialogCancelButton");

            assertEquals(List.of(), fileNames());
        });

        step("create a file with the new file dialog...", () -> {
            newFile("a.txt");

            assertEquals(List.of("a.txt"), fileNames());
            assertEquals(Color.BLUE, cellFor("a.txt").getTextFill());
            assertEquals("Files created: a.txt.", lastFeedbackLine());

            // a file exists now: it can be edited and deleted
            verifyThat("#editFileButton", isEnabled());
            verifyThat("#deleteFileButton", isEnabled());
        });

        step("a file with the same name is refused...", () -> {
            newFile("a.txt");

            assertEquals(List.of("a.txt"), fileNames());
            assertEquals("a.txt already exists", lastFeedbackLine());
        });
    }

    @Test
    public void editSaveAndResetAFile() {
        step("create a repository and a file...", () -> {
            newRepository();
            newFile("a.txt");
        });

        step("select the file: shown but not editable...", () -> {
            clickOn(cellFor("a.txt"));

            assertEquals("a.txt", currentFileName());
            assertEquals("", editor().getText());
            assertFalse(editor().isEditable());
        });

        step("edit the file: unsaved edits are marked with '*'...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#editFileButton");
            assertTrue(editor().isEditable());

            replaceEditorText("hello");

            assertEquals("a.txt *", currentFileName());
            verifyThat("#saveFileButton", isEnabled());
            verifyThat("#resetButton", isEnabled());
        });

        step("save the file...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#saveFileButton");

            assertEquals("a.txt", currentFileName());
            assertEquals("hello", editor().getText());
            assertEquals("Files saved: a.txt.", lastFeedbackLine());
            verifyThat("#saveFileButton", isDisabled());
            verifyThat("#resetButton", isDisabled());
        });

        step("cancel the reset: the unsaved edits stay...", () -> {
            clickOn("#editFileButton");
            replaceEditorText("hello world");

            sleep(SLEEP_INTERVAL);
            clickOn("#resetButton");
            clickOn("#resetFileDialogCancelButton");

            assertEquals("a.txt *", currentFileName());
            assertEquals("hello world", editor().getText());
        });

        step("confirm the reset: back to the last saved version...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#resetButton");
            clickOn("#resetFileDialogOkButton");

            assertEquals("a.txt", currentFileName());
            assertEquals("hello", editor().getText());
            assertEquals("File reset to its last saved version: a.txt.", lastFeedbackLine());
            verifyThat("#saveFileButton", isDisabled());
            verifyThat("#resetButton", isDisabled());
        });
    }

    @Test
    public void deleteAFile() {
        step("create a repository and two files...", () -> {
            newRepository();
            newFile("a.txt");
            newFile("b.txt");
        });

        step("cancel the deletion of the current file...", () -> {
            clickOn(cellFor("a.txt"));

            sleep(SLEEP_INTERVAL);
            clickOn("#deleteFileButton");
            clickOn("#deleteCurrentFileDialogCancelButton");

            assertEquals(List.of("a.txt", "b.txt"), fileNames());
        });

        step("delete the current file with the toolbar button...", () -> {
            sleep(SLEEP_INTERVAL);
            clickOn("#deleteFileButton");
            clickOn("#deleteCurrentFileDialogOkButton");

            // never committed: it disappears at once
            assertEquals(List.of("b.txt"), fileNames());
            assertEquals("Files removed: a.txt.", lastFeedbackLine());
        });

        step("delete a file with the context menu...", () -> {
            clickOn(cellFor("b.txt"));
            openContextMenu(cellFor("b.txt"));
            sleep(SLEEP_INTERVAL);
            clickOn("#fileDeleteContextMenuItem");
            clickOn("#deleteFileDialogOkButton");

            assertEquals(List.of(), fileNames());
            verifyThat("#editFileButton", isDisabled());
            verifyThat("#deleteFileButton", isDisabled());
        });
    }

    @Test
    public void removedFilesStayVisibleInRedUntilCommitted() {
        step("create a repository and three files...", () -> {
            newRepository();
            runCommand("touch a.txt b.txt c.txt");

            assertEquals(Color.BLUE, cellFor("a.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("b.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("c.txt").getTextFill());
        });

        step("commit a.txt and b.txt, leaving c.txt new...", () -> {
            runCommand("commit -m init a.txt b.txt");

            assertEquals(Color.BLACK, cellFor("a.txt").getTextFill());
            assertEquals(Color.BLACK, cellFor("b.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("c.txt").getTextFill());
        });

        step("a removed file is red and cannot be opened...", () -> {
            runCommand("rm a.txt");

            assertEquals(Color.RED, cellFor("a.txt").getTextFill());
            assertEquals(Color.BLACK, cellFor("b.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("c.txt").getTextFill());

            clickOn(cellFor("a.txt"));

            assertEquals("current file name", currentFileName());
            assertFalse(editor().isEditable());
        });

        step("a modified file turns blue...", () -> {
            clickOn(cellFor("b.txt"));
            assertEquals("b.txt", currentFileName());

            clickOn("#editFileButton");
            replaceEditorText("updated");
            clickOn("#saveFileButton");

            assertEquals(Color.BLUE, cellFor("b.txt").getTextFill());
            assertEquals(Color.RED, cellFor("a.txt").getTextFill());
        });

        step("double-clicking a removed file keeps the current file and does not edit it...", () -> {
            clickOn(cellFor("c.txt"));
            assertEquals("c.txt", currentFileName());
            assertFalse(editor().isEditable());

            doubleClickOn(cellFor("a.txt"));

            assertEquals("c.txt", currentFileName());
            assertFalse(editor().isEditable());
        });

        step("committing the removal takes the file out of the list...", () -> {
            runCommand("commit -m remove a.txt");

            assertEquals(List.of("b.txt", "c.txt"), fileNames());
        });
    }

    private void newRepository() {
        sleep(SLEEP_INTERVAL);
        clickOn("#newButton");
    }

    private void newFile(String name) {
        sleep(SLEEP_INTERVAL);
        clickOn("#newFileButton");
        clickOn("#newFileDialogNameField").write(name);
        clickOn("#newFileDialogOkButton");
    }

    private void runCommand(String command) {
        clickOn("#commandTextField").write(command);
        clickOn("#enterButton");
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void replaceEditorText(String text) {
        clickOn("#fileEditor");
        interact(() -> editor().selectAll());
        write(text);
    }

    private void openContextMenu(ListCell<String> cell) {
        Bounds bounds = cell.localToScreen(cell.getBoundsInLocal());
        double x = bounds.getCenterX();
        double y = bounds.getCenterY();
        interact(() -> cell.fireEvent(new ContextMenuEvent(ContextMenuEvent.CONTEXT_MENU_REQUESTED,
                cell.getWidth() / 2, cell.getHeight() / 2, x, y, false, null)));
    }

    private ListCell<String> cellFor(String fileName) {
        return lookup("#fileManagerView .list-cell").<ListCell<String>>queryAll().stream()
                .filter(cell -> fileName.equals(cell.getItem()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No cell found for " + fileName));
    }

    private List<String> fileNames() {
        ListView<String> files = lookup("#fileManagerView").queryListView();
        return List.copyOf(files.getItems());
    }

    private String currentFileName() {
        return lookup("#currentFileName").queryAs(Label.class).getText();
    }

    private TextArea editor() {
        return lookup("#fileEditor").queryAs(TextArea.class);
    }

    private String lastFeedbackLine() {
        String[] lines = feedbackText().split("\n");
        return lines[lines.length - 1];
    }

}