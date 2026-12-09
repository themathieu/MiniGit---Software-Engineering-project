package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.model.BuildInfo;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class PropertiesBuildInfoDaoTest {

    private static InputStream streamOf(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void loadsVersionAndBuildDateFromProperties() {
        PropertiesBuildInfoDao dao = new PropertiesBuildInfoDao(
                () -> streamOf("build.version=1.0\nbuild.date=2026-12-02 20:00\n"));

        assertEquals(new BuildInfo("1.0", "2026-12-02 20:00"), dao.load());
    }

    @Test
    void returnsUnknownWhenResourceDoesNotExist() {
        PropertiesBuildInfoDao dao = new PropertiesBuildInfoDao("/does-not-exist.properties");

        assertEquals(new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN), dao.load());
    }

    @Test
    void returnsUnknownWhenValuesAreMissingBlankOrUnfiltered() {
        PropertiesBuildInfoDao missing = new PropertiesBuildInfoDao(() -> streamOf(""));
        assertEquals(new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN), missing.load());

        PropertiesBuildInfoDao blank = new PropertiesBuildInfoDao(
                () -> streamOf("build.version=  \nbuild.date=\n"));
        assertEquals(new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN), blank.load());

        PropertiesBuildInfoDao unfiltered = new PropertiesBuildInfoDao(
                () -> streamOf("build.version=${project.version}\nbuild.date=${build.timestamp}\n"));
        assertEquals(new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN), unfiltered.load());
    }

    @Test
    void returnsUnknownWhenReadingFails() {
        PropertiesBuildInfoDao dao = new PropertiesBuildInfoDao(() -> new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("disk error");
            }
        });

        assertEquals(new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN), dao.load());
    }

    @Test
    void backendBuildPropertiesResourceIsReadableWithoutUnresolvedPlaceholders() {
        BuildInfo info = new PropertiesBuildInfoDao().load();

        assertFalse(info.version().isBlank());
        assertFalse(info.buildDate().isBlank());
        assertFalse(info.version().contains("${"));
        assertFalse(info.buildDate().contains("${"));
    }

    @Test
    void resourcePathCanBeLoadedExplicitly() {
        PropertiesBuildInfoDao dao = new PropertiesBuildInfoDao();

        assertEquals(dao.load(), dao.load(PropertiesBuildInfoDao.BACKEND_RESOURCE));
        assertEquals(new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN), dao.load("/does-not-exist.properties"));
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new BuildInfo(null, "2026-12-02"));
        assertThrows(NullPointerException.class, () -> new BuildInfo("1.0", null));
        assertThrows(NullPointerException.class, () -> new PropertiesBuildInfoDao((String) null));
        assertThrows(NullPointerException.class, () -> new PropertiesBuildInfoDao().load(null));
    }
}
