package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import java.sql.SQLException;
import divas.pruebaexamen.repository.ClienteRepository;;
import divas.pruebaexamen.modelo.Cliente;
import divas.pruebaexamen.util.Alertas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class ClienteNuevoController {

    private final ClienteRepository clienteRepository = new ClienteRepository();

    @FXML private TextField tfRut;
    @FXML private TextField tfNombre;
    @FXML private TextField tfDireccion;
    @FXML private TextField tfTelefono;

    @FXML
    private void guardarCliente() {
        try {
            Cliente cliente = agregarCliente();
            clienteRepository.agregarCliente(cliente); // o el nombre que le diste
            limpiar();
            // exp: Notificación uniforme de éxito.
            Alertas.exito("Cliente nuevo agregado exitosamente.");
        } catch (ProductoDuplicadoException e) {
            // exp: El cliente ya existe; se muestra como advertencia.
            Alertas.advertencia(e.getMessage());
        } catch (SQLException e) {
            // exp: Fallo de base de datos; se muestra como error.
            Alertas.error("No se pudo guardar el cliente.");
        }
    }

    public Cliente agregarCliente() {
        String rut=tfRut.getText().trim();
        String nombre=tfNombre.getText().trim();
        String direccion=tfDireccion.getText().trim();
        String telefono=tfTelefono.getText().trim();

        return new Cliente(
                rut,
                nombre,
                direccion,
                telefono
        );

    }

    @FXML
    private void cancelar() {
        javafx.stage.Stage ventana = (javafx.stage.Stage) tfRut.getScene().getWindow();
        ventana.close();
    }


    private void limpiar(){
        tfRut.clear();
        tfNombre.clear();
        tfDireccion.clear();
        tfTelefono.clear();

    }

}
