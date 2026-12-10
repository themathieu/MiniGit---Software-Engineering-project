package ch.supsi.minigit.frontend.view;

import javafx.beans.property.BooleanProperty;

import java.util.List;

public interface WidgetColleague {

    // the disable property of the widgets that make sense only with an active repository
    List<BooleanProperty> repositoryWidgets();

    // the disable property of the widgets that make sense only while the current branch has at least one file
    default List<BooleanProperty> fileWidgets() {
        return List.of();
    }

    // the disable property of the widgets enabled only while the shown file has unsaved edits
    default List<BooleanProperty> pendingEditsWidgets() {
        return List.of();
    }

    default List<BooleanProperty> lockedByPendingEditsWidgets() {
        return List.of();
    }

    default List<BooleanProperty> pendingEditsExemptWidgets() {
        return List.of();
    }
}
