package org.fmm.librosparroquiales.ui;

import java.util.Optional;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

public final class MasterPasswordDialog {

    private MasterPasswordDialog() {
    }

    public static Optional<char[]> promptForExistingPassword() {
        Dialog<char[]> dialog = new Dialog<>();
        dialog.setTitle("Acceso a la base de datos");
        dialog.setHeaderText("Introduce la contraseña maestra");

        ButtonType okButtonType = new ButtonType("Desbloquear", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Contraseña maestra");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));
        grid.add(new Label("Contraseña:"), 0, 0);
        grid.add(passwordField, 1, 0);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == okButtonType) {
                return passwordField.getText().toCharArray();
            }
            return null;
        });

        Platform.runLater(passwordField::requestFocus);
        try {
            return dialog.showAndWait();
        } finally {
            passwordField.clear();
        }
    }

    public static Optional<char[]> promptForNewPassword(Stage primaryStage) {
        while (true) {
            Dialog<char[]> dialog = new Dialog<>();
            dialog.setTitle("Primera configuración");
            dialog.setHeaderText("Crea una contraseña maestra para proteger la base de datos");

            dialog.initOwner(primaryStage);
            dialog.initModality(Modality.WINDOW_MODAL);

            ButtonType okButtonType = new ButtonType("Crear", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

            PasswordField pass1 = new PasswordField();
            pass1.setPromptText("Contraseña maestra");
            PasswordField pass2 = new PasswordField();
            pass2.setPromptText("Repite la contraseña");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 20, 10, 10));
            grid.add(new Label("Contraseña:"), 0, 0);
            grid.add(pass1, 1, 0);
            grid.add(new Label("Confirmar:"), 0, 1);
            grid.add(pass2, 1, 1);

            dialog.getDialogPane().setContent(grid);
            dialog.setResultConverter(btn -> {
                if (btn == okButtonType) {
                    String p1 = pass1.getText();
                    String p2 = pass2.getText();
                    if (p1.isBlank() || !p1.equals(p2)) {
                        return new char[0]; // Señal de validación fallida
                    }
                    return p1.toCharArray();
                }
                return null;
            });

            Optional<char[]> result;
            try {
                result = dialog.showAndWait();
            } finally {
                pass1.clear();
                pass2.clear();
            }

            if (result.isEmpty()) {
                return Optional.empty();
            }
            if (result.get().length == 0) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Contraseña no válida");
                alert.setHeaderText("Las contraseñas no coinciden o están vacías");
                alert.setContentText("Inténtalo de nuevo.");
                alert.showAndWait();
                continue;
            }
            return result;
        }
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}