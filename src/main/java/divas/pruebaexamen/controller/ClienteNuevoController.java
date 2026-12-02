package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import java.sql.SQLException;
import divas.pruebaexamen.repository.ClienteRepository;;
import divas.pruebaexamen.modelo.Cliente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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
            mostrarAlerta(Alert.AlertType.INFORMATION, "Felicidades", "Cliente nuevo agregado exitosamente.");
        } catch (ProductoDuplicadoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cliente duplicado", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo guardar el cliente.");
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

    private void limpiar(){
        tfRut.clear();
        tfNombre.clear();
        tfDireccion.clear();
        tfTelefono.clear();

    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
