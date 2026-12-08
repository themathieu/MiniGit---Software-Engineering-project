package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.CommandEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public class ExecuteUserCommandCommand implements Command {

    private final CommandEventController receiver;
    private final Supplier<Optional<String>> commandSupplier;

    public ExecuteUserCommandCommand(CommandEventController receiver, Supplier<Optional<String>> commandSupplier) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.commandSupplier = Objects.requireNonNull(commandSupplier, "commandSupplier must not be null");
    }

    @Override
    public void execute() {
        this.commandSupplier.get().ifPresent(this.receiver::executeCommand);
    }

}
