package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.observer.ObserverRegistry;

// Observer side: every view subscribes to the model events it shows
public interface DataView {

    // a view that observes nothing (its widgets are directed by the WidgetDirector) keeps this default
    default void subscribeTo(ObserverRegistry events) {
    }

}
