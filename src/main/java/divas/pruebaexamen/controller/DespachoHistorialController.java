package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.model.Despacho;
import divas.pruebaexamen.model.EstadoDespacho;
import divas.pruebaexamen.service.DespachoService;
import divas.pruebaexamen.util.Alertas;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DespachoHistorialController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Componentes inyectados desde historial-despachos.fxml.
    // Los fx:id del FXML deben coincidir con estos nombres para que JavaFX los
    // conecte.

    @FXML
    private TableView<Despacho> tvHistorialDespachos;
    @FXML
    private TableColumn<Despacho, String> colNumeroDespacho;
    @FXML
    private TableColumn<Despacho, String> colNombreCliente;
    @FXML
    private TableColumn<Despacho, String> colFecha;
    @FXML
    private TableColumn<Despacho, String> colEstado;
    @FXML
    private Button btnAgregarDetalle;
    @FXML
    private Button btnRevisarConfirmar;
    @FXML
    private Button btnCancelarDespacho;

    private final DespachoService despachoService = new DespachoService();

    // Método de inicialización de JavaFX.
    // Se ejecuta al cargar la vista: configura cómo se muestran las columnas
    // y luego carga el historial desde la base de datos.
    @FXML
    public void initialize() {
        // Columnas
        colNumeroDespacho.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNumeroDespacho()));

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
                fecha = despacho.getFecha().format(FORMATO_FECHA);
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
        tvHistorialDespachos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> actualizarAcciones(seleccionado));
        actualizarAcciones(null);
        // Ejecuta el metodo cargarHistorial
        cargarHistorial();
    }

    // Consulta los despachos en la BD y los carga en la TableView.
    // FXCollections.observableArrayList permite que JavaFX muestre la lista en la
    // tabla.
    private void cargarHistorial() {
        try {
            List<Despacho> despachos = despachoService.listarDespachos();
            tvHistorialDespachos.setItems(FXCollections.observableArrayList(despachos));
            actualizarAcciones(tvHistorialDespachos.getSelectionModel().getSelectedItem());
        } catch (RuntimeException e) {
            // exp: Fallo al consultar la base de datos; se muestra como error.
            Alertas.error("No se pudo cargar el historial: " + e.getMessage());
        }
    }

    // exp: Solo habilita acciones de edición para despachos pendientes
    // seleccionados.
    private void actualizarAcciones(Despacho despacho) {
        boolean editable = despacho != null
                && (despacho.getEstado() == EstadoDespacho.INGRESADO
                        || despacho.getEstado() == EstadoDespacho.PENDIENTE);

        btnAgregarDetalle.setDisable(!editable);
        btnRevisarConfirmar.setDisable(!editable);
        btnCancelarDespacho.setDisable(!editable);
    }

    // exp: Abre el flujo de despacho en una ventana modal desde el historial.
    @FXML
    private void iniciarNuevoDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/crear-despacho.fxml"));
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

    @FXML
    private void agregarDetalleSeleccionado() {
        Despacho despacho = obtenerDespachoPendiente();
        if (despacho == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/agregar-producto-despacho.fxml"));
            Parent formulario = loader.load();
            DetalleDespachoCrearController controller = loader.getController();
            controller.setDespachoActual(despacho);

            mostrarModal(formulario, "Agregar productos al despacho N.º "
                    + despacho.getNumeroDespacho());
            cargarHistorial();
        } catch (IOException e) {
            Alertas.errorVista("Agregar productos al despacho", e);
        }
    }

    @FXML
    private void revisarYConfirmarDespacho() {
        Despacho despacho = obtenerDespachoPendiente();
        if (despacho == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/confirmar-despacho.fxml"));
            Parent formulario = loader.load();
            DespachoConfirmarController controller = loader.getController();
            controller.seleccionarDespacho(despacho);

            mostrarModal(formulario, "Revisar despacho N.º " + despacho.getNumeroDespacho());
            cargarHistorial();
        } catch (IOException e) {
            Alertas.errorVista("Revisar despacho", e);
        }
    }

    @FXML
    private void cancelarDespachoSeleccionado() {
        Despacho despacho = obtenerDespachoPendiente();
        if (despacho == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Cancelar despacho");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Cancelar el despacho N.º " + despacho.getNumeroDespacho()
                        + " de " + nombreCliente(despacho) + "?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            despachoService.cancelarDespacho(Integer.parseInt(despacho.getNumeroDespacho()));
            Alertas.exito("Despacho " + despacho.getNumeroDespacho() + " cancelado correctamente.");
            cargarHistorial();
        } catch (DespachoInvalidoException e) {
            Alertas.advertencia(e.getMessage());
        } catch (SQLException | NumberFormatException e) {
            Alertas.error("No se pudo cancelar el despacho.\n" + e.getMessage());
        }
    }

   private Despacho obtenerDespachoPendiente() {
    Despacho despacho = tvHistorialDespachos.getSelectionModel().getSelectedItem();

    if (despacho == null) {
        Alertas.validacion("Selecciona un despacho de la tabla.");
        return null;
    }

    if (despacho.getEstado() != EstadoDespacho.INGRESADO
            && despacho.getEstado() != EstadoDespacho.PENDIENTE) {
        Alertas.advertencia(
                "Solo se pueden modificar despachos ingresados o pendientes.");
        return null;
    }

    return despacho;
}

    private void mostrarModal(Parent contenido, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(tvHistorialDespachos.getScene().getWindow());
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(contenido));
        ventana.showAndWait();
    }

    private String nombreCliente(Despacho despacho) {
        return despacho.getCliente() == null ? "" : despacho.getCliente().getNombre();
    }

    // Cierra la ventana actual del historial.
    // Obtiene el Stage desde el control que disparó el evento.
    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}