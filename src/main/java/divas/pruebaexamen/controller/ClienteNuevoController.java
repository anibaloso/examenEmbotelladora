package divas.pruebaexamen.controller;

import divas.pruebaexamen.DAO.ClienteDAO;
import divas.pruebaexamen.modelo.Cliente;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class ClienteNuevoController {

    ClienteDAO dao = new ClienteDAO();

    @FXML private TextField tfRut;
    @FXML private TextField tfNombre;
    @FXML private TextField tfDireccion;
    @FXML private TextField tfTelefono;

    @FXML
    private void guardarCliente(){
        Cliente cliente=agregarCliente();
        dao.agregarCliente(cliente);
        limpiar();
        mostrarAlerta(Alert.AlertType.CONFIRMATION,"Felicidades","Cliente nuevo agregado exitosamente.");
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
}
