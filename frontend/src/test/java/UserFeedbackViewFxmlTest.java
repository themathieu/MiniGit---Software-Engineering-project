import ch.supsi.minigit.frontend.view.UserFeedbackViewFxml;
import javafx.application.Platform;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserFeedbackViewFxmlTest {

    @BeforeAll
    public static void initJFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
        }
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
        UserFeedbackViewFxml bar = UserFeedbackViewFxml.getInstance();
        bar.setLanguage(Locale.ENGLISH);
        bar.appendTranslatedMessage("repository.created", true, "Test_Repo_Success");
        TextFlow textFlow = getTextFlow(bar);
        Text lastText = getLastTextNode(textFlow);

        assertTrue(lastText.getText().contains("Repository \"Test_Repo_Success\" created."));
        assertEquals(Color.DARKGREEN, lastText.getFill(), "Il messaggio di successo deve essere verde");
    }
    @Test
    public void testAppendErrorMessage() throws Exception {
        UserFeedbackViewFxml bar = UserFeedbackViewFxml.getInstance();
        bar.setLanguage(Locale.ENGLISH);
        bar.appendTranslatedMessage("error.name.invalid", false, "NomeErrato*");
        TextFlow textFlow = getTextFlow(bar);
        Text lastText = getLastTextNode(textFlow);

        assertTrue(lastText.getText().contains("Invalid name \"NomeErrato*\": only letters, digits, \".\", \"_\" and \"-\" are allowed."));
        assertEquals(Color.RED, lastText.getFill(), "Il messaggio di errore deve essere rosso");
    }
    @Test
    public void testLanguageSwitchToItalian() throws Exception {
        UserFeedbackViewFxml bar = UserFeedbackViewFxml.getInstance();
        bar.setLanguage(Locale.ITALIAN);
        bar.appendTranslatedMessage("repository.created", true, "MioRepo");
        TextFlow textFlow = getTextFlow(bar);
        Text lastText = getLastTextNode(textFlow);

        assertTrue(lastText.getText().contains("Repository \"MioRepo\" creato."));
        assertEquals(Color.DARKGREEN, lastText.getFill());
    }
}