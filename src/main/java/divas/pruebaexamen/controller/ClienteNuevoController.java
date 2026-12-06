package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import java.sql.SQLException;
import divas.pruebaexamen.repository.ClienteRepository;
import divas.pruebaexamen.modelo.Cliente;
import divas.pruebaexamen.util.Alertas;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteNuevoController {

    private final ClienteRepository clienteRepository = new ClienteRepository();

    @FXML private Label lblTitulo;
    @FXML private Button btnGuardar;
    @FXML private TextField tfRut;
    @FXML private TextField tfNombre;
    @FXML private TextField tfDireccion;
    @FXML private TextField tfTelefono;

    // exp: Precarga los datos existentes y bloquea el RUT para preservar la identidad del cliente.
    public void inicializarParaEditar(Cliente cliente) {
        tfRut.setText(cliente.getRut());
        tfRut.setDisable(true);
        tfNombre.setText(cliente.getNombre());
        tfDireccion.setText(cliente.getDireccion());
        tfTelefono.setText(cliente.getTelefono());
        lblTitulo.setText("Editar cliente");
        btnGuardar.setText("Guardar cambios");
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente cliente = crearCliente();
            if (tfRut.isDisabled()) {
                clienteRepository.actualizarCliente(cliente);
                Alertas.exito("Cliente actualizado correctamente.");
            } else {
                clienteRepository.agregarCliente(cliente);
                Alertas.exito("Cliente agregado correctamente.");
            }
            cerrarVentana();
        } catch (ProductoDuplicadoException e) {
            // exp: El cliente ya existe; se muestra como advertencia.
            Alertas.advertencia(e.getMessage());
        } catch (IllegalArgumentException e) {
            Alertas.validacion(e.getMessage());
        } catch (SQLException e) {
            // exp: Fallo de base de datos; se muestra como error.
            Alertas.error("No se pudo guardar el cliente.\n" + e.getMessage());
        }
    }

    private Cliente crearCliente() {
        String rut = leerObligatorio(tfRut.getText(), "RUT");
        String nombre = leerObligatorio(tfNombre.getText(), "Nombre");
        String direccion = leerObligatorio(tfDireccion.getText(), "Dirección");
        String telefono = leerObligatorio(tfTelefono.getText(), "Teléfono");
        return new Cliente(rut, nombre, direccion, telefono);
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private String leerObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        return valor.trim();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) tfRut.getScene().getWindow();
        ventana.close();
    }

}
