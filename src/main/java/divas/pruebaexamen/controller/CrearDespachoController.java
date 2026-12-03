package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Cliente;
import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.modelo.EstadoDespacho;
import divas.pruebaexamen.repository.ClienteRepository;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CrearDespachoController {

    @FXML private ComboBox<Cliente> cbNombreClientes;
    @FXML private Label lblFechaActual;
    @FXML private Label lblNumeroDespacho;

    private LocalDate fechaDespacho;


    ClienteRepository clienteRepository = new ClienteRepository();
    DespachoRepository despachoRepository = new DespachoRepository();
    ProductoRepository productoRepository = new ProductoRepository();

    @FXML
    public void initialize(){
        cargarNumeroDespacho();
        cargarNombreClientes();
        mostrarFecha();
    }

    private void cargarNumeroDespacho(){
        lblNumeroDespacho.setText("Automático");
    }

    private void mostrarFecha(){
        fechaDespacho=LocalDate.now();
        DateTimeFormatter formato= DateTimeFormatter.ofPattern("dd/MM/yyyy");
        lblFechaActual.setText(fechaDespacho.format(formato));
    }


    private void cargarNombreClientes(){
        List<Cliente> clientes = clienteRepository.obtenerTodos();

        cbNombreClientes.setItems(FXCollections.observableArrayList(clientes));

        cbNombreClientes.setCellFactory(lista -> new ListCell<Cliente>() {
            @Override
            protected void updateItem(Cliente cliente, boolean empty) {
                super.updateItem(cliente, empty);
                setText(empty || cliente == null ? "" : cliente.getNombre());
            }
        });

        cbNombreClientes.setButtonCell(new ListCell<Cliente>() {
            @Override
            protected void updateItem(Cliente cliente, boolean empty) {
                super.updateItem(cliente, empty);
                setText(empty || cliente == null ? "" : cliente.getNombre());
            }
        });
    }

    @FXML
    private void agregarProductoDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/agregar-producto-despacho.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Crear nuevo Despachocre");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void guardarDespacho(ActionEvent event) {
        try {
            Cliente cliente = cbNombreClientes.getValue();

            if (cliente == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Validación",
                        "Debes seleccionar un cliente.");
                return;
            }

            java.sql.Date fechaSql = java.sql.Date.valueOf(fechaDespacho);

            EstadoDespacho estado = new EstadoDespacho(); // queda PENDIENTE por defecto

            Despacho despacho = new Despacho(
                    null,
                    fechaSql,
                    cliente,
                    estado
            );

            despachoRepository.agregarDespacho(despacho);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito",
                    "Despacho guardado correctamente.");

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error",
                    "No se pudo guardar el despacho: " + e.getMessage());
            e.printStackTrace();
        }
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
