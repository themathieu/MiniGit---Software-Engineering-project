package ch.supsi.minigit.frontend;

import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RemovedFilesGUITest extends AbstractMainGUITest {

    private void runCommand(String command) {
        clickOn("#commandTextField").write(command);
        clickOn("#enterButton");
        WaitForAsyncUtils.waitForFxEvents();
    }

    private ListCell<String> cellFor(String fileName) {
        return lookup("#fileManagerView .list-cell").<ListCell<String>>queryAll().stream()
                .filter(cell -> fileName.equals(cell.getItem()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No cell found for " + fileName));
    }

    @Test
    public void removedFilesAreShownInRedAndCannotBeOpenedWhileNewAndModifiedStayBlue() {
        step("create repository and add files", () -> {
            clickOn("#newButton");
            WaitForAsyncUtils.waitForFxEvents();

            runCommand("touch a.txt b.txt c.txt");

            assertEquals(Color.BLUE, cellFor("a.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("b.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("c.txt").getTextFill());
        });

        step("commit a.txt and b.txt, leaving c.txt new", () -> {
            runCommand("commit -m init a.txt b.txt");

            assertEquals(Color.BLACK, cellFor("a.txt").getTextFill());
            assertEquals(Color.BLACK, cellFor("b.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("c.txt").getTextFill());
        });

        step("remove a.txt and verify it is shown in red and cannot be opened", () -> {
            runCommand("rm a.txt");

            assertEquals(Color.RED, cellFor("a.txt").getTextFill());
            assertEquals(Color.BLACK, cellFor("b.txt").getTextFill());
            assertEquals(Color.BLUE, cellFor("c.txt").getTextFill());

            clickOn(cellFor("a.txt"));
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("current file name", lookup("#currentFileName").queryAs(Label.class).getText());
            assertFalse(lookup("#fileEditor").queryAs(TextArea.class).isEditable());
        });

        step("modify b.txt and verify it turns blue", () -> {
            clickOn(cellFor("b.txt"));
            WaitForAsyncUtils.waitForFxEvents();
            assertEquals("b.txt", lookup("#currentFileName").queryAs(Label.class).getText());

            clickOn("#editFileButton");
            clickOn("#fileEditor").write("updated");
            clickOn("#saveFileButton");
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals(Color.BLUE, cellFor("b.txt").getTextFill());
            assertEquals(Color.RED, cellFor("a.txt").getTextFill());
        });

        step("double-clicking a removed file keeps the current file and does not enter edit mode", () -> {
            clickOn(cellFor("c.txt"));
            WaitForAsyncUtils.waitForFxEvents();
            assertEquals("c.txt", lookup("#currentFileName").queryAs(Label.class).getText());
            assertFalse(lookup("#fileEditor").queryAs(TextArea.class).isEditable());

            doubleClickOn(cellFor("a.txt"));
            WaitForAsyncUtils.waitForFxEvents();

            assertEquals("c.txt", lookup("#currentFileName").queryAs(Label.class).getText());
            assertFalse(lookup("#fileEditor").queryAs(TextArea.class).isEditable());
        });

        step("committing the removal removes a.txt from the file manager", () -> {
            runCommand("commit -m remove a.txt");

            ListView<String> listView = lookup("#fileManagerView").queryListView();
            assertEquals(List.of("b.txt", "c.txt"), List.copyOf(listView.getItems()));
        });
    }
}
