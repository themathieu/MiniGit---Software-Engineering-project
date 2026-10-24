package ch.supsi.minigit.frontend.interpreter;

public class BuiltInCommands {
    public static final CommandContract CLEAR_CONTRACT = CommandContract.builder("clear")
            .arguments(0, 0)
            .synopsis("clear")
            .build();

}
