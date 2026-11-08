package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.FileContentResult;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;

// file operations shared by the GUI actions and the textual commands (touch, rm).
// On success they publish the new list of files; they never publish the outcome (that is the caller's job)
public interface FileOperations {

    OperationOutcome addFiles(List<String> names);

    OperationOutcome removeFiles(List<String> names);

    FileContentResult readFile(String name);

    OperationOutcome saveFile(String name, String content);

}
