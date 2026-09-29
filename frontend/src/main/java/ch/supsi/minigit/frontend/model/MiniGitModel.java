package ch.supsi.minigit.frontend.model;

import ch.supsi.minigit.backend.application.MiniGitControllerFacade;

import java.util.LinkedHashMap;
import java.util.Map;

public class MiniGitModel extends AbstractModel implements CommandEventHandler, ApplicationEventHandler {

    private static MiniGitModel myself;

    final private MiniGitControllerFacade backend;

    private String currentCommand;

    private final Map<String, String> fileContents = new LinkedHashMap<>();

    protected MiniGitModel() {
        super();
        this.backend = MiniGitControllerFacade.getInstance();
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

