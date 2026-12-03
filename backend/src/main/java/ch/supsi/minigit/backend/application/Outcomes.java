package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exception.DomainException;

final class Outcomes {

    private Outcomes() {
        // utility class
    }

    static OperationOutcome errorOf(DomainException e) {
        return OperationOutcome.error(e.getMessageKey(), e.getParameters().toArray());
    }
}
