package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.observer.ObserverRegistry;

// Observer side: every view subscribes to the model events it shows
public interface DataView {

    void subscribeTo(ObserverRegistry events);

}
