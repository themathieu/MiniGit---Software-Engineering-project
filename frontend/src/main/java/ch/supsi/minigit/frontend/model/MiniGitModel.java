package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class MiniGitModel extends AbstractModel implements CommandEventHandler, ApplicationEventHandler, RepositoryEventHandler {

    private static MiniGitModel myself;

    final private MiniGitControllerFacade backend;

    private String currentCommand;

    private String currentRepositoryName;

    private String currentBranchName;

    private OperationOutcome lastOperationOutcome;

    private final Map<String, String> fileContents = new LinkedHashMap<>();

    protected MiniGitModel() {
        this(MiniGitControllerFacade.getInstance());
    }


    // used by tests: injects the backend facade
    protected MiniGitModel(MiniGitControllerFacade backend) {
        super();
        this.backend = backend;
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


    public static MiniGitModel getInstance() {
        if (myself == null) {
            myself = new MiniGitModel();
        }

        return myself;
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

    public Optional<String> getCurrentRepositoryName() {
        return Optional.ofNullable(currentRepositoryName);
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
    public OperationOutcome createRepository(String name) {
        OperationOutcome outcome = backend.createRepository(name);
        this.lastOperationOutcome = outcome;

        if (outcome.success()) {
            this.currentRepositoryName = name;
            this.currentBranchName = "main";
        }
        return outcome;
    }

    @Override
    public boolean save() {
        return false;
    }

    @Override
    public void executeCommand(String command) {
        this.currentCommand = command;

        // do whatever is needed to parse, interpret, and execute the user command
        // ...
    }

}

