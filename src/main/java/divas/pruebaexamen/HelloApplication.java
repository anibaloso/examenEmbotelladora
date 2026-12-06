package divas.pruebaexamen;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.util.Alertas;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    HelloApplication.class.getResource("/divas/pruebaexamen/view/pantalla-principal.fxml"));

            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("ProgramaEmbotelladora!");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            // exp: avisa si la vista inicial no se puede abrir.
            Alertas.errorVista("Pantalla principal", e);
            Platform.exit();
        }
    }
}
