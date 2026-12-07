package ch.supsi.minigit.backend.business.interpreter;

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

    public static final CommandContract COMMIT_CONTRACT = CommandContract.builder("commit")
            .option(OptionSpec.requiredWithValue("-m"))
            .arguments(1, CommandContract.UNLIMITED)
            .synopsis("commit -m \"message\" FILE...")
            .build();

    public static final CommandContract BRANCH_CONTRACT = CommandContract.builder("branch")
            .option(OptionSpec.flag("-l"))
            .option(OptionSpec.flag("-s"))
            .option(OptionSpec.withValue("-d"))
            .arguments(0, 0)
            .synopsis("branch -l | -s | -d BRANCH")
            .build();

    public static final CommandContract CHECKOUT_CONTRACT = CommandContract.builder("checkout")
            .option(OptionSpec.flag("-b"))
            .arguments(1, 1)
            .synopsis("checkout [-b] BRANCH")
            .build();

    public static final CommandContract MERGE_CONTRACT = CommandContract.builder("merge")
            .arguments(1, 1)
            .synopsis("merge BRANCH")
            .build();

    public static final CommandContract LS_CONTRACT = CommandContract.builder("ls")
            .option(OptionSpec.flag("-l"))
            .arguments(0, 0)
            .synopsis("ls [-l]")
            .build();
}
