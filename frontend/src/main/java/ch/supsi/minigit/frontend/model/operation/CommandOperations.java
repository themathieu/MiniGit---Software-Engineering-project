package ch.supsi.minigit.frontend.model.operation;

import ch.supsi.minigit.backend.application.CommandResult;

import java.util.List;
import java.util.Optional;

// textual commands typed by the user, run by the interpreter of the backend (shared with the CLI).
// When a command changed the repository state it publishes the new state; it never publishes the result
// (that is the caller's job)
public interface CommandOperations {

    // the result of the command, or empty if the line holds no command (blank line)
    Optional<CommandResult> execute(String line);

    // the synopsis of every command, as printed by 'help'; it changes nothing and publishes nothing
    List<String> commandSynopses();

}
