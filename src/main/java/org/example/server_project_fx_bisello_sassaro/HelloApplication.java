package org.example.server_project_fx_bisello_sassaro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application { //classe predefinita per avviare l'applicazione grafica
    @Override
    public void start(Stage stage) throws IOException { //metodo principale,prende la finestra principale e la avvia
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("homepage.fxml")); //carica la finestra
        Scene scene = new Scene(fxmlLoader.load(), 900, 620); //setta le dimensioni della scena
        stage.setScene(scene);
        stage.show();
    }
}
