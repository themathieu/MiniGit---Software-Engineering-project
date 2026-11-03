package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ApplicationEventHandler;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class ApplicationControllerTest {

    // save is not implemented yet: it must not touch the model
    @Test
    void saveDoesNotUseTheModelYet() {
        ApplicationEventHandler model = mock(ApplicationEventHandler.class);
        ApplicationController controller = new ApplicationController(model);

        controller.save();
        controller.saveFileContent("README.md", "content");

        verifyNoInteractions(model);
    }
}