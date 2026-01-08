package me.oscaranaya.legalrecordsmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

import com.lowagie.text.Document;

/**
 * @author Oscar Anaya
 */

public class RecordsManagerMainClass extends Application implements Serializable{
    private static ArrayList<Client> clientList;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) throws IOException {
        // Points specifically to the new login file
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));

        if (fxmlLoader.getLocation() == null) {
            throw new IOException("Could not find login-view.fxml in resources!");
        }

        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        stage.setTitle("Oscar's Records Manager App - Login");
        stage.setScene(scene);
        stage.show();
    }
/*
    private void showSkippedItems(List<String> skips) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Import Summary");
        alert.setHeaderText(skips.size() + " clients were completely excluded.");

        StringBuilder sb = new StringBuilder("The following clients were not imported because ALL their records are already marked as 'Received':\n\n");
        for (String item : skips) {
            sb.append("• ").append(item).append("\n");
        }

        javafx.scene.control.TextArea textArea = new javafx.scene.control.TextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefHeight(300);

        alert.getDialogPane().setContent(textArea);
        alert.showAndWait();
    }*/
}