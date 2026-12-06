package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.util.Alertas;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

public class DespachoHistorialController {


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
            if (despacho.getEstado() != null) {
                estado = despacho.getEstado().name();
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
            // exp: Fallo al consultar la base de datos; se muestra como error.
            Alertas.error("No se pudo cargar el historial: " + e.getMessage());
        }
    }

    // exp: Abre el flujo de despacho en una ventana modal desde el historial.
    @FXML
    private void iniciarNuevoDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/crear-despacho.fxml")
            );
            Parent formulario = loader.load();

            Stage ventana = new Stage();
            ventana.initOwner(((Node) event.getSource()).getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Nuevo despacho");
            ventana.setScene(new Scene(formulario));
            ventana.showAndWait();

            // exp: Refresca el historial al cerrar el flujo de despacho.
            cargarHistorial();
        } catch (IOException e) {
            Alertas.errorVista("Nuevo despacho", e);
        }
    }

    // Cierra la ventana actual del historial.
    // Obtiene el Stage desde el control que disparó el evento.
    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}