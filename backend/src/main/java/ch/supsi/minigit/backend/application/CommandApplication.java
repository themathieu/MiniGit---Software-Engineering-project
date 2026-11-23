package ch.supsi.minigit.backend.application;

import java.util.List;
import java.util.Optional;

// Textual commands of the application layer, shared by every client (GUI and CLI): the client hands over
// the line typed by the user and gets the result back. It is the only thing the clients see of the
// command interpreter.
public interface CommandApplication {

    // the result of the command typed in the line (an error result if the line is not a valid command),
    // or empty if the line holds no command (blank line)
    Optional<CommandResult> execute(String line);


    default List<String> commandSynopses() {
        return execute("help").map(CommandResult::output).orElse(List.of());
    }
}
