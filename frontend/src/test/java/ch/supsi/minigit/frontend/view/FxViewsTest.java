package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.interpreter.TestInterpreters;
import javafx.application.Platform;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// tests all the views
public class FxViewsTest {
    @BeforeAll
    static void initJFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // toolkit already started by another test
        }
    }

    private static MiniGitModel newModel() {
        return new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()), TestInterpreters.withoutCommands());
    }

    private static Map<String, Command> newCommands() {
        return Map.of(
                "executeUserCommandCommand", new ExecuteUserCommandCommand(command -> {}),
                "newRepositoryCommand", new NewRepositoryCommand(() -> {})
        );
    }

    @Test
    void controlledViewsAreBuiltWithTheirFxmlLayout() {
        MiniGitModel model = newModel();
        Map<String, Command> commands = newCommands();

        List<ControlledFxView> views = List.of(
                new MenuBarViewFxml(commands, model),
                new ToolBarViewFxml(commands, model),
                new CommandLineViewFxml(commands, model),
                new FileManagerViewFxml(commands, model),
                new TextEditorViewFxml(commands, model)
        );

        for (ControlledFxView view : views) {
            assertNotNull(view.getNode(), view.getClass().getSimpleName());
        }
    }

    @Test
    void uncontrolledViewsAreBuiltWithTheirFxmlLayout() {
        MiniGitModel model = newModel();

        List<UncontrolledFxView> views = List.of(
                new CurrentBranchViewFxml(model),
                new CurrentFileViewFxml(model),
                new UserFeedbackViewFxml(model)
        );

        for (UncontrolledFxView view : views) {
            assertNotNull(view.getNode(), view.getClass().getSimpleName());
        }
    }

    @Test
    void eachConstructorCallBuildsANewView() {
        MiniGitModel model = newModel();

        assertNotSame(new CurrentBranchViewFxml(model).getNode(), new CurrentBranchViewFxml(model).getNode());
    }

    @Test
    void currentBranchViewShowsTheBranchOfTheInjectedModel() {
        MiniGitModel model = newModel();
        CurrentBranchViewFxml view = new CurrentBranchViewFxml(model);
        model.createRepository();

        view.update();

        Label branchName = (Label) view.getNode().lookup("#currentBranchName");
        assertEquals("main", branchName.getText());
    }
}

