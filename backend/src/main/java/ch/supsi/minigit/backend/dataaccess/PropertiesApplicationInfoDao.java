package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.ApplicationInfoDao;
import ch.supsi.minigit.backend.business.model.ApplicationMetadata;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Supplier;

public class PropertiesApplicationInfoDao implements ApplicationInfoDao {

    public static final String APP_INFO_RESOURCE = "/application-info.properties";
    public static final String NAME_KEY = "app.name";
    public static final String DEVELOPERS_KEY = "app.developers";
    public static final String RELEASE_KEY = "app.release";

    private final Supplier<InputStream> streamSupplier;

    public PropertiesApplicationInfoDao() {
        this(APP_INFO_RESOURCE);
    }

    public PropertiesApplicationInfoDao(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath cannot be null");
        this.streamSupplier = () -> PropertiesApplicationInfoDao.class.getResourceAsStream(resourcePath);
    }

    PropertiesApplicationInfoDao(Supplier<InputStream> streamSupplier) {
        this.streamSupplier = Objects.requireNonNull(streamSupplier, "streamSupplier cannot be null");
    }

    @Override
    public ApplicationMetadata load() {
        Properties properties = new Properties();
        try (InputStream in = streamSupplier.get()) {
            if (in == null) {
                return unknown();
            }
            try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            return unknown();
        }
        return new ApplicationMetadata(
                clean(properties.getProperty(NAME_KEY)),
                parseDevelopers(properties.getProperty(DEVELOPERS_KEY)),
                clean(properties.getProperty(RELEASE_KEY))
        );
    }

    private static ApplicationMetadata unknown() {
        return new ApplicationMetadata(ApplicationMetadata.UNKNOWN, List.of(), ApplicationMetadata.UNKNOWN);
    }

    private static String clean(String value) {
        if (value == null || value.isBlank() || (value.startsWith("${") && value.endsWith("}"))) {
            return ApplicationMetadata.UNKNOWN;
        }
        return value.trim();
    }

    private static List<String> parseDevelopers(String value) {
        String cleaned = clean(value);
        if (ApplicationMetadata.UNKNOWN.equals(cleaned)) {
            return List.of();
        }
        return Arrays.stream(cleaned.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
