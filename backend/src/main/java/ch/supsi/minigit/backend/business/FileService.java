package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.util.List;

public interface FileService {

    void addFiles(List<String> names) throws DomainException;

    List<TextFile> listFiles(List<String> names) throws DomainException;

    default List<TextFile> listFiles() throws DomainException {
        return listFiles(List.of());
    }

    void removeFiles(List<String> names) throws DomainException;

    String readFile(String name) throws DomainException;

    void saveFile(String name, String content) throws DomainException;
}
