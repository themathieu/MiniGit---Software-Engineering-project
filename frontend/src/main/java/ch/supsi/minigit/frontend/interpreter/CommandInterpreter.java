package ch.supsi.minigit.frontend.interpreter;

import ch.supsi.minigit.backend.application.OperationOutcome;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/*
* Facade of the command interpreter, shared by the GUI and the CLI: tokenize, parse, execut.
* An interpreter error becomes an error outcome.
 */
public class CommandInterpreter {

    private final CommandParser parser;
    private final CommandExecutor executor;

    public CommandInterpreter(CommandParser parser, CommandExecutor executor) {
        this.parser = Objects.requireNonNull(parser, "parser must not be null");
        this.executor = Objects.requireNonNull(executor, "executor must not be null");
    }

    // return the result of the command, or empty if the line holds no command (blank line)
    public Optional<CommandResult> interpret(String line) {
        try {
            List<Token> tokens = Tokenizer.tokenize(line);
            if (tokens.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(executor.execute(parser.parse(tokens)));
        } catch (InterpreterException e) {
            return Optional.of(CommandResult.of(OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray())));
        }
    }

}
