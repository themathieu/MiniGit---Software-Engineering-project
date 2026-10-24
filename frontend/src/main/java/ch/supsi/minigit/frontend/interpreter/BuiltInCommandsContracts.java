package ch.supsi.minigit.frontend.interpreter;

public class BuiltInCommandsContracts {
    public static final CommandContract CLEAR_CONTRACT = CommandContract.builder("clear")
            .arguments(0, 0)
            .synopsis("clear")
            .build();

    public static final CommandContract TOUCH_CONTRACT = CommandContract.builder("touch")
            .arguments(1, CommandContract.UNLIMITED)
            .synopsis("touch FILE...")
            .build();

}
