package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class RepositoryControllerTest {

    // the controller has no state of its own: the only thing to check is the call on its collaborator
    @Test
    void createRepositoryAsksTheModel() {
        RepositoryEventHandler model = mock(RepositoryEventHandler.class);
        RepositoryController controller = new RepositoryController(model);

        controller.createRepository();

        verify(model).createRepository();
        verifyNoMoreInteractions(model);
    }

    @Test
    void createBranchAsksTheModelWithTheGivenName() {
        RepositoryEventHandler model = mock(RepositoryEventHandler.class);
        RepositoryController controller = new RepositoryController(model);

        controller.createBranch("dev");

        verify(model).createBranch("dev");
        verifyNoMoreInteractions(model);
    }
}