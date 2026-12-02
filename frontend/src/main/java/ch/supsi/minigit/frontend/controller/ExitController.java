package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.ExitHandler;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public class ExitController implements ExitEventController {

    private final ExitHandler model;
    private final BooleanSupplier confirmation;

    public ExitController(ExitHandler model, BooleanSupplier confirmation) {
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.confirmation = Objects.requireNonNull(confirmation, "confirmation must not be null");
    }

    @Override
    public void quit() {
        if (this.model.hasUnsavedChanges() && !this.confirmation.getAsBoolean()) {
            return;
        }
        this.model.quit();
    }
}