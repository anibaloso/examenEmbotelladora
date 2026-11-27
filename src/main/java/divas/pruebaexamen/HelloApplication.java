package divas.pruebaexamen;

import divas.pruebaexamen.conexion.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("pantalla-principal.fxml"));

        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("ProgramaEmbotelladora!");
        stage.setScene(scene);
        stage.show();
    }
}
