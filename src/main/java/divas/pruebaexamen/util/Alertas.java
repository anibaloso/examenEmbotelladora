package divas.pruebaexamen.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// exp: Centraliza todas las ventanas de mensaje para que se vean iguales y con un título claro.
public final class Alertas {

    private Alertas() {
    }

    // exp: Notificación de operación correcta, con título "Éxito".
    public static void exito(String mensaje) {
        mostrar("Éxito", mensaje, "#2e7d32");
    }

    // exp: Notificación de fallo grave o error de base de datos, con título "Error".
    public static void error(String mensaje) {
        mostrar("Error", mensaje, "#c62828");
    }

    // exp: avisa cuando una vista no se puede abrir, mostrando la causa real del error.
    public static void errorVista(String titulo, Throwable e) {
        e.printStackTrace();

        Throwable causa = e;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }

        String detalle = (causa.getMessage() != null && !causa.getMessage().isBlank())
                ? causa.getMessage()
                : "Archivo FXML no encontrado.";

        error("No se pudo abrir la vista \"" + titulo + "\".\n" + detalle);
    }

    // exp: Notificación de advertencia (duplicados, stock insuficiente), con título "Advertencia".
    public static void advertencia(String mensaje) {
        mostrar("Advertencia", mensaje, "#ef6c00");
    }

    // exp: Notificación de campo vacío o formato inválido, con título "Validación".
    public static void validacion(String mensaje) {
        mostrar("Validación", mensaje, "#ef6c00");
    }

    // exp: Crea un Alert sin el encabezado "Message" ni el icono gigante de JavaFX, y ajusta el texto.
    private static void mostrar(String titulo, String mensaje, String colorTitulo) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.getButtonTypes().add(ButtonType.OK);

        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + colorTitulo + ";");

        Label lblMensaje = new Label(mensaje);
        lblMensaje.setWrapText(true);
        lblMensaje.setMaxWidth(360);

        VBox contenido = new VBox(8, lblTitulo, lblMensaje);

        DialogPane panel = alert.getDialogPane();
        panel.setContent(contenido);
        panel.setPrefWidth(400);
        panel.setMinHeight(Region.USE_PREF_SIZE);

        alert.showAndWait();
    }
}
