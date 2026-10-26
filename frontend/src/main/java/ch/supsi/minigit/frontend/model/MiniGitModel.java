package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.frontend.interpreter.CommandExecutor;
import ch.supsi.minigit.frontend.interpreter.CommandInterpreter;
import ch.supsi.minigit.frontend.interpreter.CommandResult;

import java.io.File;
import java.util.*;

public class MiniGitModel extends AbstractModel implements CommandEventHandler, ApplicationEventHandler, RepositoryEventHandler, FileEventHandler {

    /** The backend controller facade */
    final private MiniGitApplication backend;

    private String currentCommand;

    private String currentBranchName;

    private OperationOutcome lastOperationOutcome;

    private List<String> lastCommandOutput = List.of();

    private final Map<String, String> fileContents = new LinkedHashMap<>();

    private final CommandInterpreter interpreter;



    public MiniGitModel(MiniGitApplication backend, CommandInterpreter interpreter) {
        super();
        this.backend = backend;
        this.interpreter = interpreter;
        this.initDefaultFiles();
    }

    //Mock data
    public void initDefaultFiles() {
        fileContents.clear();
        fileContents.put("README.md", "# Git Clone\n\nA simple git simulator project.\n");
        fileContents.put("src/Main.java", "package ch.supsi.minigit;\n\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello Git!\");\n    }\n}\n");
        fileContents.put("src/utils/Helper.java", "package ch.supsi.minigit.utils;\n\npublic class Helper {\n    public static String getVersion() {\n        return \"1.0.0\";\n    }\n}\n");
        fileContents.put(".gitignore", "target/\n*.class\n.DS_Store\n*.log\n");
    }

    public String getFileContent(String path) {
        return fileContents.getOrDefault(path, "");
    }

    public String getCurrentCommand() {
        return currentCommand;
    }

    public void setCurrentCommand(String command) {
        this.currentCommand = command;
    }

    public boolean hasActiveRepository() {
        return backend.hasActiveRepository();
    }

    public Optional<String> getCurrentBranchName() {
        return Optional.ofNullable(currentBranchName);
    }

    public Optional<OperationOutcome> getLastOutcome() {
        return Optional.ofNullable(lastOperationOutcome);
    }

    @Override
    public OperationOutcome createRepository() {
        OperationOutcome outcome = backend.createRepository();
        this.lastOperationOutcome = outcome;

        if (outcome.success()) {
            this.currentBranchName = "main";
        }
        return outcome;
    }

    @Override
    public OperationOutcome createNewFile(String fileName) {
        OperationOutcome outcome = backend.addFiles(fileName);
        this.lastOperationOutcome = outcome;

        return outcome;
    }

    public Optional<OperationOutcome> consumeLastOutcome() {
        OperationOutcome outcome = this.lastOperationOutcome;
        this.lastOperationOutcome = null;
        return Optional.ofNullable(outcome);
    }

    // Returns the output lines of the last command and forgets them, so that they are shown only once.
    public List<String> consumeLastCommandOutput() {
        List<String> output = this.lastCommandOutput;
        this.lastCommandOutput = List.of();
        return output;
    }

    @Override
    public boolean save() {
        return false;
    }

    public List<String> getCurrentBranchFileNames() {
        if (!hasActiveRepository())
            return List.of();

        try {
            return backend.listFiles().stream()
                    .map(TextFile::getName)
                    .toList();
        } catch (DomainException e) {
            return List.of();
        }
    }

    @Override
    public void executeCommand(String command) {
        this.currentCommand = command;

        // a blank line holds no command: nothing to show
        this.interpreter.interpret(command).ifPresent(result -> {
            this.lastCommandOutput = result.output();

            if (!CommandResult.SUCCESS_KEY.equals(result.outcome().messageKey())) {
                this.lastOperationOutcome = result.outcome();
            }
        });
    }

}

