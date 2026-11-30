package ch.supsi.minigit.frontend;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;

public class MainFxStartTest extends AbstractMainGUITest {

    @Test
    public void walkThrough() {
        step("the main window is shown...", () -> {
            Assertions.assertTrue(primaryStage.isShowing());
            Assertions.assertEquals(MainFx.APP_TITLE, primaryStage.getTitle());
            verifyThat("#menuBar", isVisible());
        });
    }

}