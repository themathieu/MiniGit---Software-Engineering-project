package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.frontend.interpreter.*;
import ch.supsi.minigit.frontend.interpreter.handlers.HelpCommandHandler;
import javafx.application.Platform;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ch.supsi.minigit.backend.application.MiniGitApplicationImpl;
import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.frontend.model.MiniGitModel;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

public class UserFeedbackViewFxmlTest {

    @BeforeAll
    public static void initJFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
        }
    }

    private static UserFeedbackViewFxml newBar() {
        return new UserFeedbackViewFxml(new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()), TestInterpreters.withoutCommands()));
    }

    private TextFlow getTextFlow(UserFeedbackViewFxml bar) throws Exception {
        Field field = UserFeedbackViewFxml.class.getDeclaredField("userFeedbackBar");
        field.setAccessible(true);
        return (TextFlow) field.get(bar);
    }

    private Text getLastTextNode(TextFlow textFlow) {
        return (Text) textFlow.getChildren().get(textFlow.getChildren().size() - 1);
    }
    @Test
    public void testAppendSuccessMessage() throws Exception {
        UserFeedbackViewFxml bar = newBar();
        bar.setLanguage(Locale.ENGLISH);
        bar.appendTranslatedMessage("repository.created", true);
        TextFlow textFlow = getTextFlow(bar);
        Text lastText = getLastTextNode(textFlow);

        assertTrue(lastText.getText().contains("New repository created."));
        assertEquals(Color.DARKGREEN, lastText.getFill(), "Il messaggio di successo deve essere verde");
    }
    @Test
    public void testAppendErrorMessage() throws Exception {
        UserFeedbackViewFxml bar = newBar();
        bar.setLanguage(Locale.ENGLISH);
        bar.appendTranslatedMessage("error.name.invalid", false, "NomeErrato*");
        TextFlow textFlow = getTextFlow(bar);
        Text lastText = getLastTextNode(textFlow);

        assertTrue(lastText.getText().contains("Invalid name \"NomeErrato*\": only letters, digits, \".\", \"_\" and \"-\" are allowed."));
        assertEquals(Color.RED, lastText.getFill(), "Il messaggio di errore deve essere rosso");
    }
    @Test
    public void testLanguageSwitchToItalian() throws Exception {
        UserFeedbackViewFxml bar = newBar();
        bar.setLanguage(Locale.ITALIAN);
        bar.appendTranslatedMessage("repository.created", true);
        TextFlow textFlow = getTextFlow(bar);
        Text lastText = getLastTextNode(textFlow);

        assertTrue(lastText.getText().contains("Nuovo repository creato."));
        assertEquals(Color.DARKGREEN, lastText.getFill());
    }

    @Test
    public void updateShowsTheLastOutcomeOfTheModel() throws Exception {
        MiniGitModel model = new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()), TestInterpreters.withoutCommands());
        UserFeedbackViewFxml bar = new UserFeedbackViewFxml(model);
        bar.setLanguage(Locale.ENGLISH);
        model.createRepository();

        bar.update();

        Text lastText = getLastTextNode(getTextFlow(bar));
        assertTrue(lastText.getText().contains("New repository created."));
    }
    @Test
    public void eachInstanceHasItsOwnFeedbackArea() throws Exception {
        UserFeedbackViewFxml first = newBar();
        UserFeedbackViewFxml second = newBar();
        first.setLanguage(Locale.ENGLISH);

        first.appendTranslatedMessage("repository.created", true);

        assertEquals(1, getTextFlow(second).getChildren().size());
    }

    @Test
    public void updateClearsFeedbackAreaOnOutputClearOutcome() throws Exception {
        MiniGitModel model = new MiniGitModel(new MiniGitApplicationImpl(new DefaultRepositoryService()), TestInterpreters.withoutCommands());
        UserFeedbackViewFxml bar = new UserFeedbackViewFxml(model);
        TextFlow textFlow = getTextFlow(bar);

        assertFalse(textFlow.getChildren().isEmpty());

        Field lastOutcomeField = MiniGitModel.class.getDeclaredField("lastOperationOutcome");
        lastOutcomeField.setAccessible(true);
        lastOutcomeField.set(model, ch.supsi.minigit.backend.application.OperationOutcome.success("output.clear"));

        bar.update();

        assertTrue(textFlow.getChildren().isEmpty(), "L'area deve essere vuota dopo il clear");
    }

    @Test
    public void updateShowsTheOutputOfHelpInBlack() throws Exception {
        MiniGitApplication backend = new MiniGitApplicationImpl(new DefaultRepositoryService());
        CommandRegistry registry = new CommandRegistry();
        registry.register(BuiltInCommandsContracts.HELP_CONTRACT, new HelpCommandHandler(registry));
        registry.register(BuiltInCommandsContracts.TOUCH_CONTRACT,
                cmd -> CommandResult.of(backend.addFiles(cmd.arguments())));
        MiniGitModel model = new MiniGitModel(backend,
                new CommandInterpreter(new CommandParser(registry), new CommandExecutor(registry)));
        UserFeedbackViewFxml bar = new UserFeedbackViewFxml(model);
        int before = getTextFlow(bar).getChildren().size();

        model.executeCommand("help");
        bar.update();

        TextFlow textFlow = getTextFlow(bar);
        assertEquals(before + 2, textFlow.getChildren().size());
        Text last = getLastTextNode(textFlow);
        assertEquals("touch FILE...\n", last.getText());
        assertEquals(Color.BLACK, last.getFill());
    }
}