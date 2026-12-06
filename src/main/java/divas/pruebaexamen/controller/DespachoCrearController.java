package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Cliente;
import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.modelo.EstadoDespacho;
import divas.pruebaexamen.repository.ClienteRepository;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import divas.pruebaexamen.util.Alertas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;


import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DespachoCrearController {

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

    private void cargarNumeroDespacho() {
        lblNumeroDespacho.setText("Por asignar");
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
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Agregar productos a un despacho", e);
        }
    }

    @FXML
    private void guardarDespacho(ActionEvent event) {
        try {
            Cliente cliente = cbNombreClientes.getValue();

            if (cliente == null) {
                // exp: Validación uniforme cuando falta seleccionar un cliente.
                Alertas.validacion("Debes seleccionar un cliente.");
                return;
            }

            java.sql.Date fechaSql = java.sql.Date.valueOf(fechaDespacho);

            // exp: todo despacho nuevo se crea explícitamente en PENDIENTE.
            EstadoDespacho estado = EstadoDespacho.PENDIENTE;

            Despacho despacho = new Despacho(
                    null,
                    fechaSql,
                    cliente,
                    estado
            );

            //preparar la pantalla de productos
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/agregar-producto-despacho.fxml")
            );
            Parent vistaDetalle = loader.load();
            DetalleDespachoCrearController controller = loader.getController();
            controller.setDespachoActual(despacho);

            BorderPane layoutDashboard = (BorderPane) ((Node) event.getSource())
                    .getScene().getRoot();

            // exp: Muestra la carga de productos sin reemplazar el dashboard.
            layoutDashboard.setCenter(vistaDetalle);

        } catch (Exception e) {
            // exp: Cualquier fallo al guardar se muestra como error.
            Alertas.error("No se pudo abrir la pantalla de productos.");
            e.printStackTrace();
        }
    }

    // exp: Regresa al historial y mantiene abierta la ventana principal.
    @FXML
    private void cancelar(ActionEvent event){
        Node origen = (Node) event.getSource();
        if (!(origen.getScene().getRoot() instanceof BorderPane dashboard)) {
            Alertas.error("No se pudo volver al historial desde esta ventana.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/historial-despachos.fxml")
            );
            Parent historial = loader.load();
            dashboard.setCenter(historial);
        } catch (IOException e) {
            Alertas.errorVista("Historial de despachos", e);
        }
    }



}
