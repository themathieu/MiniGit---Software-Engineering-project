package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.RepositoryEventHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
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

    @Test
    void saveRepositoryAsksTheModel() {
        RepositoryEventHandler model = mock(RepositoryEventHandler.class);

        new RepositoryController(model).saveRepository();

        verify(model).saveRepository();
        verifyNoMoreInteractions(model);
    }

    @Test
    void saveRepositoryAsAsksTheModelWithTheGivenLocation() {
        RepositoryEventHandler model = mock(RepositoryEventHandler.class);

        new RepositoryController(model).saveRepositoryAs("project");

        verify(model).saveRepositoryAs("project");
        verifyNoMoreInteractions(model);
    }

    @Test
    void openRepositoryAsksTheModelWithTheGivenLocation() {
        RepositoryEventHandler model = mock(RepositoryEventHandler.class);

        new RepositoryController(model).openRepository("project");

        verify(model).openRepository("project");
        verifyNoMoreInteractions(model);
    }

    @Test
    void hasSaveLocationIsTheAnswerOfTheModel() {
        RepositoryEventHandler model = mock(RepositoryEventHandler.class);
        when(model.hasSaveLocation()).thenReturn(true);

        assertTrue(new RepositoryController(model).hasSaveLocation());
    }
}