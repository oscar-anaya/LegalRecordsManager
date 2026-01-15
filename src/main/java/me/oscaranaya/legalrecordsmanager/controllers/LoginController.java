package me.oscaranaya.legalrecordsmanager.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import me.oscaranaya.legalrecordsmanager.models.Client;
import me.oscaranaya.legalrecordsmanager.utils.AuditLogger;
import me.oscaranaya.legalrecordsmanager.utils.ReadFilevineReport;
import me.oscaranaya.legalrecordsmanager.models.User;

import java.io.File;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    private void onLoginButtonClick() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        User user = new User(username);

        if (user.getFullName() != null && user.authenticate(password)) {
            // SUCCESS LOG
            AuditLogger.log(username, "LOGIN_SUCCESS", "User session started.");
            loadReportAndProceed(user);
        } else {
            // FAILURE LOG
            AuditLogger.log(username, "LOGIN_FAILURE", "Attempted login with incorrect credentials.");
            showError("Invalid login credentials.");
        }
    }

    private void loadReportAndProceed(User user) {
        String path = ReadFilevineReport.setPathToReport();
        if (path != null) {
            File reportFile = new File(path);
            user.setDefaultSavePath(reportFile.getParent()); // Saves the folder containing the report
            java.util.List<String> skips = new java.util.ArrayList<>();
            java.util.ArrayList<Client> clients = ReadFilevineReport.readReport(path, skips);

            // Proceed to the Main Dashboard
            switchToMainScreen(user, clients, skips);
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void switchToMainScreen(User user, java.util.ArrayList<Client> clients, java.util.List<String> skips) {
        try {
            // 1. Load the main dashboard FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/me/oscaranaya/legalrecordsmanager/main-view.fxml"));
            javafx.scene.Parent root = loader.load();

            // 2. Get the MainController and inject the data
            MainController mainController = loader.getController();
            mainController.initializeDashboard(user, clients);

            // 3. Switch the scene on the current Stage
            javafx.stage.Stage stage = (javafx.stage.Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 1280, 800));
            stage.setTitle("Oscar's Records Manager App - Dashboard");
            stage.centerOnScreen();

            // 4. Show the skip report popup now that the dashboard is visible
            if (skips != null && !skips.isEmpty()) {
                showSkippedItems(skips);
            }

        } catch (java.io.IOException e) {
            e.printStackTrace();
            showError("Could not load the dashboard view.");
        }
    }

    private void showSkippedItems(java.util.List<String> skips) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Import Summary");
        alert.setHeaderText(skips.size() + " Clients Excluded");

        StringBuilder sb = new StringBuilder("These clients were not imported because ALL their records are marked 'Received':\n\n");
        for (String s : skips) sb.append("• ").append(s).append("\n");

        javafx.scene.control.TextArea textArea = new javafx.scene.control.TextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }
}