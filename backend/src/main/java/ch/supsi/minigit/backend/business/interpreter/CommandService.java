package ch.supsi.minigit.backend.business.interpreter;

import java.util.Optional;

public interface CommandService {

    Optional<CommandOutcome> execute(String line);
}
