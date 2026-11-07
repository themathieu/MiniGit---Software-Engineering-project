package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.command.CommitRequest;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.event.FilesChangedEvent;
import ch.supsi.minigit.frontend.model.event.ModelEventSource;
import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

// Dialog of the "commit" action
public class CommitDialogView implements DataView {

    private final MessageProvider messages;
    private List<String> fileNames = List.of();

    public CommitDialogView(MessageProvider messages) {
        this.messages = Objects.requireNonNull(messages, "messages must not be null");
    }

    @Override
    public void subscribeTo(ModelEventSource events) {
        events.subscribe(FilesChangedEvent.class, event -> this.fileNames = event.fileNames());
    }

    // empty if the user cancels the dialog
    public Optional<CommitRequest> ask() {
        Dialog<CommitRequest> dialog = new Dialog<>();
        dialog.setTitle(this.messages.message("dialog.commit.title"));
        dialog.setHeaderText(this.messages.message("dialog.commit.header"));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField messageField = new TextField();
        ListView<String> filesList = new ListView<>(FXCollections.observableArrayList(this.fileNames));
        filesList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        dialog.getDialogPane().setContent(new VBox(8,
                new Label(this.messages.message("dialog.commit.message")), messageField,
                new Label(this.messages.message("dialog.commit.files")), filesList));

        dialog.setResultConverter(button -> button == ButtonType.OK
                ? new CommitRequest(messageField.getText(), List.copyOf(filesList.getSelectionModel().getSelectedItems()))
                : null);
        return dialog.showAndWait();

    }
}
