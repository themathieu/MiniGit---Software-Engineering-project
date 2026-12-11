package ch.supsi.minigit.frontend.view.dialog;

import ch.supsi.minigit.backend.application.ApplicationInfo;
import ch.supsi.minigit.backend.application.PreferencesInfo;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.io.File;

public final class Dialogs {

    private Dialogs() {
    }

    static void setIds(Dialog<?> dialog, String id) {
        DialogPane pane = dialog.getDialogPane();
        pane.setId(id);
        for (ButtonType type : pane.getButtonTypes()) {
            Node button = pane.lookupButton(type);
            if (button != null) {
                button.setId(id + (type.getButtonData().isCancelButton() ? "CancelButton" : "OkButton"));
            }
        }
    }

    public static Predicate<String> deleteFileConfirmation(MessageProvider messages) {
        return fileName -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.delete.title"));
            dialog.setHeaderText(messages.message("dialog.file.delete.header", List.of(fileName)));
            dialog.setContentText(messages.message("dialog.file.delete.content"));
            setIds(dialog, "deleteFileDialog");
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    public static Supplier<Optional<String>> newFileName(MessageProvider messages) {
        return () -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle(messages.message("dialog.file.new.title"));
            dialog.setHeaderText(messages.message("dialog.file.new.header"));
            dialog.setContentText(messages.message("dialog.file.new.content"));
            setIds(dialog, "newFileDialog");
            dialog.getEditor().setId("newFileDialogNameField");
            return dialog.showAndWait();
        };
    }

    public static Supplier<Optional<String>> newBranchName(MessageProvider messages) {
        return () -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle(messages.message("dialog.branch.new.title"));
            dialog.setHeaderText(messages.message("dialog.branch.new.header"));
            dialog.setContentText(messages.message("dialog.branch.new.content"));
            setIds(dialog, "newBranchDialog");
            dialog.getEditor().setId("newBranchDialogNameField");
            return dialog.showAndWait();
        };
    }

    public static Supplier<Optional<String>> repositoryName(MessageProvider messages) {
        return repositoryNameDialog(messages, "dialog.repository.save", "saveRepositoryDialog");
    }

    public static Supplier<Optional<String>> openRepositoryName(MessageProvider messages) {
        return repositoryNameDialog(messages, "dialog.repository.open", "openRepositoryDialog");
    }

    public static Supplier<Optional<String>> repositoryFile(MessageProvider messages) {
        return repositoryFileChooser(messages, "dialog.repository.save", chooser -> chooser.showSaveDialog(null));
    }

    public static Supplier<Optional<String>> openRepositoryFile(MessageProvider messages) {
        return repositoryFileChooser(messages, "dialog.repository.open", chooser -> chooser.showOpenDialog(null));
    }

    private static Supplier<Optional<String>> repositoryNameDialog(MessageProvider messages, String keyPrefix, String id) {
        return () -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle(messages.message(keyPrefix + ".title"));
            dialog.setHeaderText(messages.message(keyPrefix + ".header"));
            dialog.setContentText(messages.message(keyPrefix + ".content"));
            setIds(dialog, id);
            dialog.getEditor().setId(id + "NameField");
            return dialog.showAndWait();
        };
    }

    private static Supplier<Optional<String>> repositoryFileChooser(MessageProvider messages, String keyPrefix,
                                                                    Function<FileChooser, File> show) {
        return () -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle(messages.message(keyPrefix + ".title"));
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(messages.message(keyPrefix + ".filter"), "*.json"));
            return Optional.ofNullable(show.apply(chooser)).map(File::getAbsolutePath);
        };
    }

    public static BooleanSupplier discardUnsavedChangesConfirmation(MessageProvider messages) {
        return yesNoConfirmation(messages, "dialog.unsaved", "unsavedChangesDialog");
    }

    public static BooleanSupplier quitConfirmation(MessageProvider messages) {
        return yesNoConfirmation(messages, "dialog.quit", "quitDialog");
    }

    private static BooleanSupplier yesNoConfirmation(MessageProvider messages, String keyPrefix, String id) {
        return () -> {
            ButtonType yes = new ButtonType(messages.message("dialog.yes"), ButtonBar.ButtonData.YES);
            ButtonType no = new ButtonType(messages.message("dialog.no"), ButtonBar.ButtonData.NO);

            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION, messages.message(keyPrefix + ".content"), yes, no);
            dialog.setTitle(messages.message(keyPrefix + ".title"));
            dialog.setHeaderText(messages.message(keyPrefix + ".header"));
            setIds(dialog, id);

            return dialog.showAndWait().filter(button -> button == yes).isPresent();
        };
    }

    public static BooleanSupplier deleteCurrentFileConfirmation(MessageProvider messages) {
        return () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.delete.title"));
            dialog.setHeaderText(messages.message("dialog.file.delete.current.header"));
            dialog.setContentText(messages.message("dialog.file.delete.content"));
            setIds(dialog, "deleteCurrentFileDialog");
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    public static BooleanSupplier resetFileConfirmation(MessageProvider messages) {
        return () -> {
            Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
            dialog.setTitle(messages.message("dialog.file.reset.title"));
            dialog.setHeaderText(messages.message("dialog.file.reset.header"));
            dialog.setContentText(messages.message("dialog.file.reset.content"));
            setIds(dialog, "resetFileDialog");
            return dialog.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
        };
    }

    public static Function<PreferencesInfo, Optional<PreferencesInfo>> preferences(
            MessageProvider messages, List<String> languageCodes, List<String> persistenceCodes) {
        return current -> {
            ChoiceBox<String> language = new ChoiceBox<>(FXCollections.observableArrayList(languageCodes));
            language.setValue(current.languageCode());
            ChoiceBox<String> persistence = new ChoiceBox<>(FXCollections.observableArrayList(persistenceCodes));
            persistence.setValue(current.persistenceCode());
            language.setId("preferencesLanguageChoiceBox");
            persistence.setId("preferencesPersistenceChoiceBox");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.addRow(0, new Label(messages.message("dialog.preferences.language")), language);
            grid.addRow(1, new Label(messages.message("dialog.preferences.persistence")), persistence);

            Dialog<PreferencesInfo> dialog = new Dialog<>();
            dialog.setTitle(messages.message("dialog.preferences.title"));
            dialog.setHeaderText(messages.message("dialog.preferences.header"));
            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            setIds(dialog, "preferencesDialog");
            dialog.setResultConverter(button -> button == ButtonType.OK
                    ? new PreferencesInfo(language.getValue(), persistence.getValue())
                    : null);
            return dialog.showAndWait();
        };
    }

    public static Consumer<ApplicationInfo> about(MessageProvider messages) {
        return info -> {
            Alert popup = new Alert(Alert.AlertType.INFORMATION);
            popup.setTitle(messages.message("dialog.about.title"));
            popup.setHeaderText(info.name());
            popup.setContentText(messages.message("dialog.about.content", List.of(
                    info.release(),
                    String.join(", ", info.developers()),
                    info.clientBuildInfo().version(),
                    info.clientBuildInfo().buildDate(),
                    info.backendBuildInfo().version(),
                    info.backendBuildInfo().buildDate())));
            setIds(popup, "aboutPopup");
            popup.showAndWait();
        };
    }

    public static Consumer<List<String>> help(MessageProvider messages) {
        return synopses -> {
            Alert popup = new Alert(Alert.AlertType.INFORMATION);
            popup.setTitle(messages.message("dialog.help.title"));
            popup.setHeaderText(messages.message("dialog.help.header"));
            popup.setContentText(String.join("\n", synopses));
            setIds(popup, "helpPopup");
            popup.showAndWait();
        };
    }
}