package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.frontend.di.TestBackends;
import com.sun.javafx.scene.control.ContextMenuContent;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

public abstract class AbstractMainGUITest extends ApplicationTest {

    protected static final int SLEEP_INTERVAL = 30;

    protected static final Logger LOGGER = Logger.getLogger(AbstractMainGUITest.class.getName());

    protected Stage primaryStage;

    private int stepNo;

    protected Backend backend() {
        return TestBackends.withDefaultPreferences();
    }

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;

        MainFx main = new MainFx(backend());
        main.init();
        main.start(stage);
        stage.toFront();
    }

    protected void step(String step, Runnable runnable) {
        ++this.stepNo;
        LOGGER.info("STEP" + this.stepNo + ": " + step);
        runnable.run();
        LOGGER.info("STEP" + this.stepNo + ": end");
    }

    // a menu must be open: its items are in the scene only while it is shown
    protected void assertMenuItem(String id, boolean disabled) {
        MenuItem item = lookup(id).queryAs(ContextMenuContent.MenuItemContainer.class).getItem();
        Assertions.assertTrue(item.isVisible(), id + " should be visible");
        Assertions.assertEquals(disabled, item.isDisable(), id + (disabled ? " should be disabled" : " should be enabled"));
    }

    // all the lines shown in the feedback bar
    protected String feedbackText() {
        TextFlow bar = lookup("#userFeedbackBar").queryAs(TextFlow.class);
        return bar.getChildren().stream()
                .map(node -> ((Text) node).getText())
                .collect(Collectors.joining());
    }

    protected void newRepository() {
        sleep(SLEEP_INTERVAL);
        clickOn("#newButton");
    }

    protected void newFile(String name) {
        sleep(SLEEP_INTERVAL);
        clickOn("#newFileButton");
        clickOn("#newFileDialogNameField").write(name);
        clickOn("#newFileDialogOkButton");
    }

    protected void runCommand(String command) {
        sleep(SLEEP_INTERVAL);
        clickOn("#commandTextField").write(command);
        clickOn("#enterButton");
        WaitForAsyncUtils.waitForFxEvents();
    }

    protected void replaceEditorText(String text) {
        clickOn("#fileEditor");
        interact(() -> editor().selectAll());
        write(text);
    }

    protected void openRepository(String name) {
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
    }

    protected ListCell<String> cellFor(String fileName) {
        return lookup("#fileManagerView .list-cell").<ListCell<String>>queryAll().stream()
                .filter(cell -> fileName.equals(cell.getItem()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No cell found for " + fileName));
    }

    protected List<String> fileNames() {
        ListView<String> files = lookup("#fileManagerView").queryListView();
        return List.copyOf(files.getItems());
    }

    protected String currentFileName() {
        return lookup("#currentFileName").queryAs(Label.class).getText();
    }

    protected String currentBranchName() {
        return lookup("#currentBranchName").queryAs(Label.class).getText();
    }

    protected TextArea editor() {
        return lookup("#fileEditor").queryAs(TextArea.class);
    }

    protected String lastFeedbackLine() {
        String[] lines = feedbackText().split("\n");
        return lines[lines.length - 1];
    }

    protected Color lastFeedbackLineColor() {
        TextFlow bar = lookup("#userFeedbackBar").queryAs(TextFlow.class);
        return (Color) ((Text) bar.getChildren().get(bar.getChildren().size() - 1)).getFill();
    }
}
