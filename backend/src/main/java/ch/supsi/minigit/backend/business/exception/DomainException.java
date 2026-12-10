package ch.supsi.minigit.backend.business.exception;

import java.util.List;

public class DomainException extends Exception {
    
    private final String messageKey;
    private final List<Object> parameters;

    public DomainException(String messageKey, Object... parameters) {
        this(null, messageKey, parameters);
    }

    public DomainException(Throwable cause, String messageKey, Object... parameters) {
        super(messageKey, cause);
        this.messageKey = messageKey;
        this.parameters = MessageParameters.of(parameters);
    }

    public List<Object> getParameters() {
        return parameters;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
