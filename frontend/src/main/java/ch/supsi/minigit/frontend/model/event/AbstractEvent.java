package ch.supsi.minigit.frontend.model.event;

import java.beans.PropertyChangeEvent;

// base class of every event of the frontend model
// source -> the object that fires the event
public abstract class AbstractEvent extends PropertyChangeEvent {

    // notification event, not linked to any property: the observers are always notified
    protected AbstractEvent(Object source) {
        this(source, null, null, null);
    }

    // property event: it carries the name of the property and its old and new values
    // the Subject drops it when the two values are equal
    protected AbstractEvent(Object source, String propertyName, Object oldValue, Object newValue) {
        super(source, propertyName, oldValue, newValue);
    }

}
