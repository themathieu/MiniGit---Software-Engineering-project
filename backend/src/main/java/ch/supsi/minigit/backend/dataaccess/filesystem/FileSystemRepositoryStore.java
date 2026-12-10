package ch.supsi.minigit.backend.dataaccess.filesystem;

import ch.supsi.minigit.backend.business.RepositoryStore;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Repository;
import ch.supsi.minigit.backend.dataaccess.format.JsonRepositoryFormat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Objects;

// the location is the path of a JSON file
public class FileSystemRepositoryStore implements RepositoryStore {

    public static final String UNAVAILABLE_KEY = "error.persistence.filesystem.unavailable";

    private final Path baseDirectory;
    private final JsonRepositoryFormat format;

    public FileSystemRepositoryStore(Path baseDirectory, JsonRepositoryFormat format) {
        this.baseDirectory = Objects.requireNonNull(baseDirectory, "baseDirectory must not be null");
        this.format = Objects.requireNonNull(format, "format must not be null");
    }


    @Override
    public void save(Repository repository, String location) throws DomainException {
        Objects.requireNonNull(repository, "repository must not be null");

        Path file = fileAt(location);
        String json = format.toJson(repository);

        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.writeString(file, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DomainException(e, STORE_FAILED_KEY, location);
        }
    }

    @Override
    public Repository load(String location) throws DomainException {
        Path file = fileAt(location);

        if (!Files.isRegularFile(file)) {
            throw new DomainException(NOT_FOUND_KEY, location);
        }

        try {
            return format.fromJson(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new DomainException(e, STORE_FAILED_KEY, location);
        }
    }

    @Override
    public boolean exists(String location) throws DomainException {
        return Files.isRegularFile(fileAt(location));
    }

    @Override
    public void checkAvailable() throws DomainException {
        try {
            Files.createDirectories(baseDirectory);
        } catch (IOException e) {
            throw new DomainException(e, UNAVAILABLE_KEY, baseDirectory.toString());
        }
        if (!Files.isWritable(baseDirectory)) {
            throw new DomainException(UNAVAILABLE_KEY, baseDirectory.toString());
        }
    }

    // a location that is not a valid path on this system cannot be read or written
    private Path fileAt(String location) throws DomainException {
        Objects.requireNonNull(location, "location must not be null");
        try {
            return baseDirectory.resolve(location);
        } catch (InvalidPathException e) {
            throw new DomainException(e, STORE_FAILED_KEY, location);
        }
    }
}
