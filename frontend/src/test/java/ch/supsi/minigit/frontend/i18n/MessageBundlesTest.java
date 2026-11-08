package ch.supsi.minigit.frontend.i18n;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.text.MessageFormat;

import static org.junit.jupiter.api.Assertions.*;

public class MessageBundlesTest {


    private static Properties load(String file) throws IOException {
        try (InputStream in = MessageBundlesTest.class.getResourceAsStream("/i18n/" + file)) {
            assertNotNull(in, file + " not found");
            Properties p = new Properties();
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return p;
        }
    }

    @Test
    void bundlesHaveTheSameKeys() throws IOException {
        Properties en = load("messages_en.properties");
        Properties it = load("messages_it.properties");

        assertEquals(en.keySet(), it.keySet());
    }

    @Test
    void noMessageIsBlank() throws IOException {
        for (String file : new String[]{"messages_en.properties", "messages_it.properties"}) {
            load(file).forEach((k, v) -> assertFalse(v.toString().isBlank(), file + ": empty value for " + k));
        }
    }

    // a single quote in a message with parameters starts a quoted section in MessageFormat: the placeholders after it stay as
    // literal text ("all'ultima ... {0}" must be written "all''ultima ... {0}")
    @Test
    void everyPlaceholderIsReplacedWhenTheMessageIsFormatted() throws IOException {
        for (String file : new String[]{"messages_en.properties", "messages_it.properties"}) {
            load(file).forEach((key, value) -> {
                Object[] parameters = {"P0", "P1", "P2"};
                String formatted = new MessageFormat(value.toString()).format(parameters);
                for (int i = 0; i < parameters.length; i++) {
                    if (value.toString().contains("{" + i + "}")) {
                        assertTrue(formatted.contains("P" + i), file + ": placeholder {" + i + "} of " + key + " not replaced: " + formatted);
                    }
                }
            });
        }
    }


}
