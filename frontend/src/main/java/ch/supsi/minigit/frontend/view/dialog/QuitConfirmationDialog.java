package ch.supsi.minigit.frontend.view.dialog;

import ch.supsi.minigit.frontend.i18n.MessageProvider;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public class QuitConfirmationDialog implements BooleanSupplier {

    public static final String ID = "quitDialog";

    private final MessageProvider messages;

    public QuitConfirmationDialog(MessageProvider messages) {
        this.messages = Objects.requireNonNull(messages, "messages cannot be null");
    }

    @Override
    public boolean getAsBoolean() {
        ButtonType yes = new ButtonType(this.messages.message("dialog.yes"), ButtonBar.ButtonData.YES);
        ButtonType no = new ButtonType(this.messages.message("dialog.no"), ButtonBar.ButtonData.NO);

        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION, this.messages.message("dialog.quit.content"), yes, no);
        dialog.setTitle(this.messages.message("dialog.quit.title"));
        dialog.setHeaderText(this.messages.message("dialog.quit.header"));

        dialog.getDialogPane().setId(ID);
        dialog.getDialogPane().lookupButton(yes).setId(ID + "OkButton");
        dialog.getDialogPane().lookupButton(no).setId(ID + "CancelButton");

        return dialog.showAndWait().filter(button -> button == yes).isPresent();
    }
}