package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.application.OperationOutcome;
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
import javafx.scene.control.ToolBar;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// once a repository is active, update() enables the components that need one
class GuiActiveRepositoryStateTest {

    private static final List<String> REPOSITORY_MENU_ITEMS = List.of(
            "saveMenuItem", "saveAsMenuItem", "newBranchMenuItem", "newFileMenuItem",
            "editFileMenuItem", "saveFileMenutItem", "resetFileMenuItem", "deleteFileMenuItem"
    );

    private static final List<String> ALWAYS_AVAILABLE_MENU_ITEMS = List.of(
            "newMenuItem", "openMenuItem", "quitMenuItem", "preferencesMenuItem", "aboutMenuItem", "helpMenuItem"
    );

    private static final List<String> REPOSITORY_TOOLBAR_BUTTONS = List.of(
            "saveButton", "saveAsButton", "newBranchButton", "newFileButton",
            "editFileButton", "saveFileButton", "resetButton", "deleteFileButton"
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

    private static MiniGitModel modelWithRepository() {
        MiniGitModel model = newModel();
        model.createRepository();
        return model;
    }

    private static Map<String, Command> newCommands() {
        return Map.of(
                "executeUserCommandCommand", new ExecuteUserCommandCommand(command -> {}),
                "newRepositoryCommand", new NewRepositoryCommand(() -> {})
        );
    }

    // menu items are not nodes, so lookup() does not find them -> index them by their fx:id
    private static Map<String, MenuItem> menuItemsById(MenuBarViewFxml view) {
        Map<String, MenuItem> items = new HashMap<>();
        ((MenuBar) view.getNode()).getMenus().forEach(menu -> menu.getItems().forEach(item -> items.put(item.getId(), item)));
        return items;
    }

    // without a skin the toolbar has no children to look up -> index its items by their fx:id
    private static Map<String, Node> toolBarItemsById(ToolBarViewFxml view) {
        Map<String, Node> items = new HashMap<>();
        ((ToolBar) view.getNode()).getItems().forEach(item -> items.put(item.getId(), item));
        return items;
    }

    @Test
    void fileManagerIsEnabledWithAnActiveRepository() {
        FileManagerViewFxml view = new FileManagerViewFxml(newCommands(), modelWithRepository());

        view.update();

        assertFalse(view.getNode().isDisable());
    }

    @Test
    void editorIsEnabledWithAnActiveRepository() {
        TextEditorViewFxml view = new TextEditorViewFxml(newCommands(), modelWithRepository());

        view.update();

        assertFalse(view.getNode().isDisable());
    }

    @Test
    void commandLineFieldAndButtonAreEnabledWithAnActiveRepository() {
        CommandLineViewFxml view = new CommandLineViewFxml(newCommands(), modelWithRepository());

        view.update();

        assertFalse(view.getNode().lookup("#commandTextField").isDisabled());
        assertFalse(view.getNode().lookup("#enterButton").isDisabled());
    }

    @Test
    void repositoryMenuItemsAreEnabledWithAnActiveRepository() {
        MenuBarViewFxml view = new MenuBarViewFxml(newCommands(), modelWithRepository());

        view.update();

        Map<String, MenuItem> items = menuItemsById(view);
        for (String id : REPOSITORY_MENU_ITEMS) {
            assertFalse(items.get(id).isDisable(), id);
        }
    }

    @Test
    void menuItemsThatNeedNoRepositoryStayEnabledWithAnActiveRepository() {
        MenuBarViewFxml view = new MenuBarViewFxml(newCommands(), modelWithRepository());

        view.update();

        Map<String, MenuItem> items = menuItemsById(view);
        for (String id : ALWAYS_AVAILABLE_MENU_ITEMS) {
            assertFalse(items.get(id).isDisable(), id);
        }
    }

    @Test
    void repositoryToolBarButtonsAreEnabledWithAnActiveRepository() {
        ToolBarViewFxml view = new ToolBarViewFxml(newCommands(), modelWithRepository());

        view.update();

        Map<String, Node> items = toolBarItemsById(view);
        for (String id : REPOSITORY_TOOLBAR_BUTTONS) {
            assertFalse(items.get(id).isDisable(), id);
        }
        assertFalse(items.get("newButton").isDisable());
    }

    @Test
    void componentsStayDisabledWhenTheRepositoryCreationFails() {
        MiniGitApplication backend = mock(MiniGitApplication.class);
        when(backend.createRepository()).thenReturn(OperationOutcome.error("error.name.invalid", "main"));
        when(backend.hasActiveRepository()).thenReturn(false);
        MiniGitModel model = new MiniGitModel(backend, TestInterpreters.withoutCommands());
        FileManagerViewFxml fileManager = new FileManagerViewFxml(newCommands(), model);
        TextEditorViewFxml editor = new TextEditorViewFxml(newCommands(), model);
        CommandLineViewFxml commandLine = new CommandLineViewFxml(newCommands(), model);
        MenuBarViewFxml menuBar = new MenuBarViewFxml(newCommands(), model);
        ToolBarViewFxml toolBar = new ToolBarViewFxml(newCommands(), model);
        model.createRepository();

        List.of(fileManager, editor, commandLine, menuBar, toolBar).forEach(DataView::update);

        assertTrue(fileManager.getNode().isDisable());
        assertTrue(editor.getNode().isDisable());
        assertTrue(commandLine.getNode().isDisable());
        Map<String, MenuItem> menuItems = menuItemsById(menuBar);
        for (String id : REPOSITORY_MENU_ITEMS) {
            assertTrue(menuItems.get(id).isDisable(), id);
        }
        Map<String, Node> toolBarItems = toolBarItemsById(toolBar);
        for (String id : REPOSITORY_TOOLBAR_BUTTONS) {
            assertTrue(toolBarItems.get(id).isDisable(), id);
        }
    }
}