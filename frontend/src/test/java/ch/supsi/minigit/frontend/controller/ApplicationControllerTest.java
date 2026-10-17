package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApplicationControllerTest {

    @Test
    void saveNotifiesTheViews() {
        List<String> calls = new ArrayList<>();
        ApplicationController controller = new ApplicationController(mock(ApplicationEventHandler.class));
        controller.initialize(List.of(() -> calls.add("view")));

        controller.save();

        assertEquals(List.of("view"), calls);
    }

    @Test
    void saveFileContentNotifiesTheViews() {
        List<String> calls = new ArrayList<>();
        ApplicationController controller = new ApplicationController(mock(ApplicationEventHandler.class));
        controller.initialize(List.of(() -> calls.add("view")));

        controller.saveFileContent("README.md", "content");

        assertEquals(List.of("view"), calls);
    }
}