package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Cliente;
import divas.pruebaexamen.repository.ClienteRepository;
import divas.pruebaexamen.util.Alertas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class ClientesController {

    private final ClienteRepository clienteRepository = new ClienteRepository();

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colDireccion;
    @FXML private TableColumn<Cliente, String> colTelefono;

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        cargarClientes();
    }

    // exp: Consulta la lista actual y muestra explícitamente los errores de acceso a datos.
    private void cargarClientes() {
        try {
            tablaClientes.setItems(
                    FXCollections.observableArrayList(clienteRepository.obtenerTodos())
            );
        } catch (RuntimeException e) {
            Alertas.error("No se pudieron cargar los clientes.\n" + e.getMessage());
        }
    }

    @FXML
    private void nuevoCliente() {
        abrirFormulario(null);
    }

    @FXML
    private void editarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.validacion("Selecciona un cliente de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    // exp: Reutiliza el formulario de cliente en una ventana modal para crear o editar.
    private void abrirFormulario(Cliente cliente) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/cliente-nuevo.fxml")
            );
            Parent formulario = loader.load();

            if (cliente != null) {
                ClienteNuevoController controller = loader.getController();
                controller.inicializarParaEditar(cliente);
            }

            Stage ventana = new Stage();
            ventana.initOwner(tablaClientes.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(cliente == null ? "Nuevo cliente" : "Editar cliente");
            ventana.setScene(new Scene(formulario));
            ventana.showAndWait();
            cargarClientes();
        } catch (IOException e) {
            Alertas.errorVista("Formulario de cliente", e);
        }
    }

    @FXML
    private void eliminarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.validacion("Selecciona un cliente de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Eliminar al cliente " + seleccionado.getNombre()
                        + " (" + seleccionado.getRut() + ")?"
        );
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            clienteRepository.eliminarCliente(seleccionado.getRut());
            Alertas.exito("Cliente eliminado correctamente.");
            cargarClientes();
        } catch (SQLException e) {
            Alertas.error(e.getMessage());
        }
    }
}
