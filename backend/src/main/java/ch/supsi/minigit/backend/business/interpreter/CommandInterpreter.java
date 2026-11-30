package ch.supsi.minigit.backend.business.interpreter;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/*
* Facade of the command interpreter, shared by the GUI and the CLI: tokenize, parse, execute.
* It is the implementation of CommandService, the only thing the layer above sees of the interpreter.
* An interpreter error becomes an error outcome.
 */
public class CommandInterpreter implements CommandService {

    private final CommandParser parser;
    private final CommandExecutor executor;

    public CommandInterpreter(CommandParser parser, CommandExecutor executor) {
        this.parser = Objects.requireNonNull(parser, "parser must not be null");
        this.executor = Objects.requireNonNull(executor, "executor must not be null");
    }

    // return the outcome of the command, or empty if the line holds no command (blank line)
    @Override
    public Optional<CommandOutcome> execute(String line) {
        try {
            List<Token> tokens = Tokenizer.tokenize(line);
            if (tokens.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(executor.execute(parser.parse(tokens)));
        } catch (InterpreterException e) {
            return Optional.of(CommandOutcome.error(e.getMessageKey(), e.getParameters().toArray()));
        }
    }

}
