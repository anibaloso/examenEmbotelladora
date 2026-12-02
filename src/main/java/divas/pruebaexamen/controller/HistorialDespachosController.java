package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.repository.DespachoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.text.SimpleDateFormat;
import java.util.List;

public class HistorialDespachosController {


    // Componentes inyectados desde historial-despachos.fxml.
    // Los fx:id del FXML deben coincidir con estos nombres para que JavaFX los conecte.

    @FXML private TableView<Despacho> tvHistorialDespachos;
    @FXML private TableColumn<Despacho, String> colNumeroDespacho;
    @FXML private TableColumn<Despacho, String> colNombreCliente;
    @FXML private TableColumn<Despacho, String> colFecha;
    @FXML private TableColumn<Despacho, String> colEstado;

    // Repositorio encargado de consultar los despachos en la base de datos.
    private final DespachoRepository despachoRepository = new DespachoRepository();

    // Método de inicialización de JavaFX.
    // Se ejecuta al cargar la vista: configura cómo se muestran las columnas
    // y luego carga el historial desde la base de datos.
    @FXML
    public void initialize() {
        // Columnas
        colNumeroDespacho.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getNumeroDespacho()));

        colNombreCliente.setCellValueFactory(cell -> {
            Despacho despacho = cell.getValue();
            String nombre = (despacho.getCliente() != null)
                    ? despacho.getCliente().getNombre()
                    : "";
            return new SimpleStringProperty(nombre);
        });

        colFecha.setCellValueFactory(cell -> {
            Despacho despacho = cell.getValue();
            String fecha = "";
            if (despacho.getFecha() != null) {
                fecha = new SimpleDateFormat("dd/MM/yyyy").format(despacho.getFecha());
            }
            return new SimpleStringProperty(fecha);
        });

        colEstado.setCellValueFactory(cell -> {
            Despacho despacho = cell.getValue();
            String estado = "";
            if (despacho.getTipoEstadoDespacho() != null
                    && despacho.getTipoEstadoDespacho().getEstado() != null) {
                estado = despacho.getTipoEstadoDespacho().getEstado().name();
            }
            return new SimpleStringProperty(estado);
        });
        //Ejecuta el metodo cargarHistorial
        cargarHistorial();
    }
    // Consulta los despachos en la BD y los carga en la TableView.
    // FXCollections.observableArrayList permite que JavaFX muestre la lista en la tabla.
    private void cargarHistorial() {
        try {
            List<Despacho> despachos = despachoRepository.mostrarTodosDespachos();
            tvHistorialDespachos.setItems(FXCollections.observableArrayList(despachos));
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo cargar el historial: " + e.getMessage());
        }
    }
    // Cierra la ventana actual del historial.
    // Obtiene el Stage desde el control que disparó el evento.
    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}