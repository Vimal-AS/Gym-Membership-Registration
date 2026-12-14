package com.gym.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Utility for presenting styled alerts, confirmations, and error dialogs.
 */
public class AlertUtil {

    private static void applyDarkStyling(Alert alert) {
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: #161F36; " +
                "-fx-border-color: #2A3756; " +
                "-fx-border-width: 1px; " +
                "-fx-border-radius: 8px; " +
                "-fx-background-radius: 8px;"
        );

        dialogPane.lookupAll(".label").forEach(node ->
                node.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 13px;")
        );

        dialogPane.lookupAll(".button").forEach(node ->
                node.setStyle(
                        "-fx-background-color: #00FF87; " +
                        "-fx-text-fill: #0A0E1A; " +
                        "-fx-font-weight: bold; " +
                        "-fx-background-radius: 6px; " +
                        "-fx-cursor: hand;"
                )
        );

        try {
            if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() instanceof Stage) {
                ((Stage) dialogPane.getScene().getWindow()).setTitle("IronPulse: " + alert.getTitle());
            }
        } catch (Exception ignored) {}
    }

    public static void showInfo(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        applyDarkStyling(alert);
        alert.showAndWait();
    }

    public static void showError(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        applyDarkStyling(alert);
        alert.showAndWait();
    }

    public static void showWarning(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        applyDarkStyling(alert);
        alert.showAndWait();
    }

    public static boolean showConfirmation(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        applyDarkStyling(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
