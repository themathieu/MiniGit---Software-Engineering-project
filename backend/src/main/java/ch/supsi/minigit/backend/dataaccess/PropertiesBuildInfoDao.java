package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.BuildInfoDao;
import ch.supsi.minigit.backend.business.model.BuildInfo;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Supplier;

public class PropertiesBuildInfoDao implements BuildInfoDao {

    public static final String BACKEND_RESOURCE = "/backend-build.properties";
    public static final String VERSION_KEY = "build.version";
    public static final String DATE_KEY = "build.date";

    private final Supplier<InputStream> streamSupplier;

    public PropertiesBuildInfoDao() {
        this(BACKEND_RESOURCE);
    }

    public PropertiesBuildInfoDao(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath cannot be null");
        this.streamSupplier = () -> PropertiesBuildInfoDao.class.getResourceAsStream(resourcePath);
    }

    PropertiesBuildInfoDao(Supplier<InputStream> streamSupplier) {
        this.streamSupplier = Objects.requireNonNull(streamSupplier, "streamSupplier cannot be null");
    }

    @Override
    public BuildInfo load() {
        return load(streamSupplier);
    }

    @Override
    public BuildInfo load(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath cannot be null");
        return load(() -> PropertiesBuildInfoDao.class.getResourceAsStream(resourcePath));
    }

    private static BuildInfo load(Supplier<InputStream> streamSupplier) {
        Properties properties = new Properties();
        try (InputStream in = streamSupplier.get()) {
            if (in == null) {
                return new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN);
            }
            try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            return new BuildInfo(BuildInfo.UNKNOWN, BuildInfo.UNKNOWN);
        }
        return new BuildInfo(
                clean(properties.getProperty(VERSION_KEY)),
                clean(properties.getProperty(DATE_KEY)));
    }

    private static String clean(String value) {
        if (value == null || value.isBlank() || (value.startsWith("${") && value.endsWith("}"))) {
            return BuildInfo.UNKNOWN;
        }
        return value.trim();
    }
}
