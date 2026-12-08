package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;

public interface FileOperations {

    OperationOutcome addFiles(List<String> names);

    OperationOutcome removeFiles(List<String> names);

    FileContentResult readFile(String name);

    OperationOutcome saveFile(String name, String content);

}
