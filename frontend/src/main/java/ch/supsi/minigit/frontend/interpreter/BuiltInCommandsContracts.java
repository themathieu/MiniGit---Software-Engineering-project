package ch.supsi.minigit.frontend.interpreter;

public class BuiltInCommandsContracts {

    private BuiltInCommandsContracts() {
        // utility class, no instances
    }



    public static final CommandContract CLEAR_CONTRACT = CommandContract.builder("clear")
            .arguments(0, 0)
            .synopsis("clear")
            .build();

    public static final CommandContract TOUCH_CONTRACT = CommandContract.builder("touch")
            .arguments(1, CommandContract.UNLIMITED)
            .synopsis("touch FILE...")
            .build();

    public static final CommandContract HELP_CONTRACT = CommandContract.builder("help")
            .arguments(0, 0)
            .synopsis("help")
            .build();



    public static final CommandContract RM_CONTRACT = CommandContract.builder("rm")
            .arguments(1, CommandContract.UNLIMITED)
            .synopsis("rm FILE...")
            .build();
}