package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.OperationOutcome;
import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.TextFile;
import ch.supsi.minigit.frontend.interpreter.CommandExecutor;

import java.util.*;

public class MiniGitModel extends AbstractModel implements CommandEventHandler, ApplicationEventHandler, RepositoryEventHandler {

    /** The backend controller facade */
    final private MiniGitApplication backend;

    private String currentCommand;


    private String currentBranchName;

    private OperationOutcome lastOperationOutcome;

    private final Map<String, String> fileContents = new LinkedHashMap<>();

    private final CommandExecutor executor;

    public MiniGitModel(MiniGitApplication backend) {
        this(backend, new CommandExecutor(new ch.supsi.minigit.frontend.interpreter.CommandRegistry()));
    }

    public MiniGitModel(MiniGitApplication backend, CommandExecutor executor) {
        super();
        this.backend = backend;
        this.executor = executor;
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

    public Optional<OperationOutcome> consumeLastOutcome() {
        OperationOutcome outcome = this.lastOperationOutcome;
        this.lastOperationOutcome = null;
        return Optional.ofNullable(outcome);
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

        //comando per utilizzare clear senza parser
        if(command.equals("clear"))
            this.lastOperationOutcome = OperationOutcome.success("output.clear");

        //comando per utilizzare touch senza parser
        else if(command.equals("touch") || command.startsWith("touch ")) {
            String[] parts = command.trim().split("\\s+");
            List<String> fileNames = Arrays.asList(parts).subList(1, parts.length);

            this.lastOperationOutcome = this.backend.addFiles(fileNames);
        }
        // do whatever is needed to parse, interpret, and execute the user command
        // ...
    }

}

