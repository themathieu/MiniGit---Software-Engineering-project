package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.view.DataView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AbstractEventControllerTest {

    // minimal concrete controller: exposes updateViews() to the test
    private static class TestController extends AbstractEventController {
        void refresh() {
            this.updateViews();
        }
    }

    @Test
    void updateViewsNotifiesAllViewsInOrder() {
        List<String> calls = new ArrayList<>();
        TestController controller = new TestController();
        controller.initialize(List.of(() -> calls.add("view1"), () -> calls.add("view2")));

        controller.refresh();

        assertEquals(List.of("view1", "view2"), calls);
    }

    @Test
    void updateViewsDoesNothingBeforeInitialize() {
        TestController controller = new TestController();

        assertDoesNotThrow(controller::refresh);
    }

    @Test
    void initializeKeepsACopyOfTheGivenViews() {
        List<String> calls = new ArrayList<>();
        List<DataView> views = new ArrayList<>();
        views.add(() -> calls.add("view1"));
        TestController controller = new TestController();
        controller.initialize(views);

        views.add(() -> calls.add("added later"));
        controller.refresh();

        assertEquals(List.of("view1"), calls);
    }
}
