package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.command.ExecuteUserCommandCommand;
import ch.supsi.minigit.frontend.command.NewRepositoryCommand;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.interpreter.TestInterpreters;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// the GUI starts without a repository: the components that need one are disabled
class GuiStartupStateTest {

    private static final List<String> REPOSITORY_MENU_ITEMS = List.of(
            "saveMenuItem", "saveAsMenuItem", "newBranchMenuItem", "newFileMenuItem",
            "editFileMenuItem", "saveFileMenutItem", "resetFileMenuItem", "deleteFileMenuItem"
    );

    private static final List<String> ALWAYS_AVAILABLE_MENU_ITEMS = List.of(
            "newMenuItem", "openMenuItem", "quitMenuItem", "preferencesMenuItem", "aboutMenuItem", "helpMenuItem"
    );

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

    // menu items are not nodes, so lookup() does not find them -> index them by their fx:id
    private static Map<String, MenuItem> menuItemsById() {
        MenuBar menuBar = (MenuBar) new MenuBarViewFxml(newCommands(), newModel()).getNode();
        Map<String, MenuItem> items = new HashMap<>();
        menuBar.getMenus().forEach(menu -> menu.getItems().forEach(item -> items.put(item.getId(), item)));
        return items;
    }

    @Test
    void fileManagerIsDisabledAtStartup() {
        FileManagerViewFxml view = new FileManagerViewFxml(newCommands(), newModel());

        assertTrue(view.getNode().isDisable());
    }

    @Test
    void editorIsDisabledAtStartup() {
        TextEditorViewFxml view = new TextEditorViewFxml(newCommands(), newModel());

        assertTrue(view.getNode().isDisable());
    }

    @Test
    void commandLineFieldAndButtonAreDisabledAtStartup() {
        CommandLineViewFxml view = new CommandLineViewFxml(newCommands(), newModel());

        Node textField = view.getNode().lookup("#commandTextField");
        Node enterButton = view.getNode().lookup("#enterButton");
        assertTrue(view.getNode().isDisable());
        assertTrue(textField.isDisabled());
        assertTrue(enterButton.isDisabled());
    }

    @Test
    void repositoryMenuItemsAreDisabledAtStartup() {
        Map<String, MenuItem> items = menuItemsById();

        for (String id : REPOSITORY_MENU_ITEMS) {
            assertTrue(items.get(id).isDisable(), id);
        }
    }

    @Test
    void menuItemsThatNeedNoRepositoryStayEnabledAtStartup() {
        Map<String, MenuItem> items = menuItemsById();

        for (String id : ALWAYS_AVAILABLE_MENU_ITEMS) {
            assertFalse(items.get(id).isDisable(), id);
        }
    }
}
