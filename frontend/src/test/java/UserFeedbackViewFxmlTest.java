import ch.supsi.minigit.frontend.view.UserFeedbackViewFxml;
import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserFeedbackViewFxmlTest {

    @BeforeAll
    public static void initJFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
        }
    }

    @Test
    public void testAppendTranslatedMessage_English() throws Exception {
        UserFeedbackViewFxml bar = UserFeedbackViewFxml.getInstance();

        bar.setLanguage(Locale.ENGLISH);

        bar.appendTranslatedMessage("repository.created", "Test_Repository_123");

        Field textAreaField = UserFeedbackViewFxml.class.getDeclaredField("userFeedbackBar");
        textAreaField.setAccessible(true);
        TextArea textArea = (TextArea) textAreaField.get(bar);

        String currentText = textArea.getText();
        assertTrue(currentText.contains("Repository \"Test_Repository_123\" created."),
                "La barra dovrebbe contenere il messaggio con il parametro correttamente sostituito.");
    }
}