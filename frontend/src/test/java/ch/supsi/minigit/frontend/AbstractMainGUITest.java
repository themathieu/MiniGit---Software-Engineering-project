package ch.supsi.minigit.frontend;

import javafx.stage.Stage;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.logging.Logger;

public abstract class AbstractMainGUITest extends ApplicationTest {

    protected static final int SLEEP_INTERVAL = 1111;

    protected static final Logger LOGGER = Logger.getLogger(AbstractMainGUITest.class.getName());

    protected Stage primaryStage;

    private int stepNo;

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;

        MainFx main = new MainFx();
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

}