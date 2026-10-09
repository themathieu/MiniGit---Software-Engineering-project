package ch.supsi.minigit.backend.business.exception;

import java.util.List;

public class DomainException extends Exception {
    
    private final String messageKey;
    private final List<Object> parameters;

    public DomainException(String messageKey, Object... parameters) {
        super(messageKey);
        this.messageKey = messageKey;
        this.parameters = List.of(parameters);
    }

    public List<Object> getParameters() {
        return parameters;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
