package ch.supsi.minigit.backend.business.interpreter;

import java.util.Optional;

/**
 * Business service of the textual commands: the interpreter seen from the layer above.
 * The application layer uses it through this interface and knows nothing of tokens, parser or handlers.
 */
public interface CommandService {

    /**
     * @return the outcome of the command typed in the line (an error outcome if the line is not a valid command),
     * or empty if the line holds no command (blank line)
     */
    Optional<CommandOutcome> execute(String line);
}
