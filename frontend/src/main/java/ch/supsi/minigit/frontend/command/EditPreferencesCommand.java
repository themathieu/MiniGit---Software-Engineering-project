package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.controller.PreferencesEventController;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class EditPreferencesCommand implements Command {

    private final PreferencesEventController receiver;
    private final Function<PreferencesInfo, Optional<PreferencesInfo>> dialog;

    public EditPreferencesCommand(PreferencesEventController receiver,
                                  Function<PreferencesInfo, Optional<PreferencesInfo>> dialog) {
        this.receiver = Objects.requireNonNull(receiver, "receiver must not be null");
        this.dialog = Objects.requireNonNull(dialog, "dialog must not be null");
    }

    @Override
    public void execute() {
        this.dialog.apply(this.receiver.currentPreferences()).ifPresent(this.receiver::savePreferences);
    }
}