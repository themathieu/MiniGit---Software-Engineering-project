package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public class ExecuteUserCommandCommand implements Command {

    private final CommandEventController receiver;
    private final Supplier<Optional<String>> commandSupplier;

    private String userCommand;

    public ExecuteUserCommandCommand(CommandEventController receiver) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.commandSupplier = () -> Optional.ofNullable(this.userCommand);
    }

    public ExecuteUserCommandCommand(CommandEventController receiver, Supplier<Optional<String>> commandSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.commandSupplier = Objects.requireNonNull(commandSupplier, "commandSupplier must not be null");
    }

    public void setUserCommand(String s) {
        this.userCommand = s;
    }

    @Override
    public void execute() {
        this.commandSupplier.get().ifPresent(this.receiver::executeCommand);
    }

}
