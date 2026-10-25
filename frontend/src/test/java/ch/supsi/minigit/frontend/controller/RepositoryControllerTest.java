package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import ch.supsi.minigit.frontend.view.DataView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryControllerTest {

    @Test
    void createRepositoryCallsTheModelAndNotifiesAllViews() {
        List<String> calls = new ArrayList<>();
        RepositoryEventHandler model = () -> {
            calls.add("model");
            return OperationOutcome.success("repository.created");
        };
        DataView first = () -> calls.add("view1");
        DataView second = () -> calls.add("view2");
        RepositoryController controller = new RepositoryController(model);
        controller.initialize(List.of(first, second));

        controller.createRepository();

        assertEquals(List.of("model", "view1", "view2"), calls);
    }

    @Test
    void viewsAreNotifiedAlsoWhenTheCreationFails() {
        List<String> calls = new ArrayList<>();
        RepositoryEventHandler model = () -> OperationOutcome.error("error.repository.none");
        DataView view = () -> calls.add("view");
        RepositoryController controller = new RepositoryController(model);
        controller.initialize(List.of(view));

        controller.createRepository();

        assertEquals(List.of("view"), calls);
    }

    @Test
    void createRepositoryWorksBeforeTheViewsAreInitialized() {
        RepositoryEventHandler model = () -> OperationOutcome.success("repository.created");
        RepositoryController controller = new RepositoryController(model);

        assertDoesNotThrow(controller::createRepository);
    }
}