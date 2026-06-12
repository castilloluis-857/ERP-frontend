package com.tony.erp;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class ERPApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("login-view.fxml"));

        // ✔️ Cargar icono correctamente
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icono-erp.png")));

        // ✔️ NO crear un Stage nuevo
        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("ERP Corporativo — Iniciar Sesión");
        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
