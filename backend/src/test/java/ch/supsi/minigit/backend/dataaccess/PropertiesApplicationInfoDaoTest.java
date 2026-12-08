package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.model.ApplicationMetadata;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PropertiesApplicationInfoDaoTest {

    private static InputStream streamOf(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void loadsNameDevelopersAndReleaseFromProperties() {
        PropertiesApplicationInfoDao dao = new PropertiesApplicationInfoDao(() -> streamOf(
                "app.name=MiniGit\n" +
                "app.developers=Alice, Bob , Charlie\n" +
                "app.release=1.0\n"));

        assertEquals(new ApplicationMetadata("MiniGit", List.of("Alice", "Bob", "Charlie"), "1.0"), dao.load());
    }

    @Test
    void returnsUnknownWhenResourceDoesNotExist() {
        PropertiesApplicationInfoDao dao = new PropertiesApplicationInfoDao("/does-not-exist.properties");

        assertEquals(new ApplicationMetadata(ApplicationMetadata.UNKNOWN, List.of(), ApplicationMetadata.UNKNOWN),
                dao.load());
    }

    @Test
    void returnsUnknownWhenValuesAreMissingBlankOrUnfiltered() {
        PropertiesApplicationInfoDao missing = new PropertiesApplicationInfoDao(() -> streamOf(""));
        assertEquals(new ApplicationMetadata(ApplicationMetadata.UNKNOWN, List.of(), ApplicationMetadata.UNKNOWN),
                missing.load());

        PropertiesApplicationInfoDao blank = new PropertiesApplicationInfoDao(
                () -> streamOf("app.name= \napp.developers= , \napp.release=\n"));
        assertEquals(new ApplicationMetadata(ApplicationMetadata.UNKNOWN, List.of(), ApplicationMetadata.UNKNOWN),
                blank.load());

        PropertiesApplicationInfoDao unfiltered = new PropertiesApplicationInfoDao(
                () -> streamOf("app.name=MiniGit\napp.developers=Alice\napp.release=${project.version}\n"));
        assertEquals(new ApplicationMetadata("MiniGit", List.of("Alice"), ApplicationMetadata.UNKNOWN),
                unfiltered.load());
    }

    @Test
    void returnsUnknownWhenReadingFails() {
        PropertiesApplicationInfoDao dao = new PropertiesApplicationInfoDao(() -> new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("disk error");
            }
        });

        assertEquals(new ApplicationMetadata(ApplicationMetadata.UNKNOWN, List.of(), ApplicationMetadata.UNKNOWN),
                dao.load());
    }

    @Test
    void applicationInfoPropertiesResourceIsReadableWithoutUnresolvedPlaceholders() {
        ApplicationMetadata metadata = new PropertiesApplicationInfoDao().load();

        assertFalse(metadata.name().isBlank());
        assertFalse(metadata.developers().isEmpty());
        assertFalse(metadata.release().isBlank());
        assertFalse(metadata.release().contains("${"));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new ApplicationMetadata(null, List.of(), "1.0"));
        assertThrows(NullPointerException.class, () -> new ApplicationMetadata("MiniGit", List.of(), null));
        assertThrows(NullPointerException.class, () -> new PropertiesApplicationInfoDao((String) null));
    }
}
