package ch.supsi.minigit.backend.application.interpreter;

import java.util.List;

// checked error of the interpreter: message key + parameters, translated by the frontend
public class InterpreterException extends Exception {

    private final String messageKey;
    private final List<Object> parameters;

    public InterpreterException(String messageKey, Object... parameters) {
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
