package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/org/example/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 1100, 750);
        scene.getStylesheets().add(
            getClass().getResource("/org/example/style.css").toExternalForm()
        );
        stage.setTitle("Редактор орнаменту (Кіра Лятамбур)");
        stage.setMinWidth(900);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
