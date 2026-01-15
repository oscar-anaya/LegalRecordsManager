package me.oscaranaya.legalrecordsmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import me.oscaranaya.legalrecordsmanager.models.Client;

import java.io.*;
import java.util.ArrayList;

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
}