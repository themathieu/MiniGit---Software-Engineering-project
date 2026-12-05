package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.di.TestBackends;
import com.sun.javafx.scene.control.ContextMenuContent;
import javafx.scene.control.MenuItem;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.testfx.framework.junit5.ApplicationTest;
import ch.supsi.minigit.backend.Backend;

import java.util.logging.Logger;
import java.util.stream.Collectors;

public abstract class AbstractMainGUITest extends ApplicationTest {

    protected static final int SLEEP_INTERVAL = 1111;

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

}