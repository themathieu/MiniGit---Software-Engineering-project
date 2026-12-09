package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.PreferencesDao;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;


public class PropertiesPreferencesDao implements PreferencesDao {

    public static final String LANGUAGE_KEY = "language";
    public static final String PERSISTENCE_KEY = "persistence";

    private static final String COMMENT = "MiniGit preferences - language: en | it, persistence: filesystem | database";

    private final Path file;

    public PropertiesPreferencesDao() {
        this(defaultFile());
    }

    public PropertiesPreferencesDao(Path file) {
        this.file = Objects.requireNonNull(file, "file cannot be null");
    }

    public static Path defaultFile() {
        return Path.of(System.getProperty("user.home"), ".minigit", "preferences.properties");
    }

    public Path file() {
        return file;
    }

    @Override
    public Preferences load() {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            return Preferences.defaults();
        }
        return new Preferences(
                valueOf(Language.class, properties.getProperty(LANGUAGE_KEY), Preferences.DEFAULT_LANGUAGE),
                valueOf(PersistenceType.class, properties.getProperty(PERSISTENCE_KEY), Preferences.DEFAULT_PERSISTENCE));
    }

    @Override
    public void save(Preferences preferences) throws IOException {
        Objects.requireNonNull(preferences, "preferences cannot be null");
        Properties properties = new Properties();
        properties.setProperty(LANGUAGE_KEY, preferences.language().name().toLowerCase(Locale.ROOT));
        properties.setProperty(PERSISTENCE_KEY, preferences.persistence().name().toLowerCase(Locale.ROOT));

        Path folder = file.getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            properties.store(writer, COMMENT);
        }
    }

    private static <E extends Enum<E>> E valueOf(Class<E> type, String value, E fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}