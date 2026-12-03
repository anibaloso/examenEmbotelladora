package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.modelo.TipoEstadoDespacho;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class CrearDetalleDespachoController {

    // exp: Ahora los combos guardan objetos completos para obtener número, código, precio y stock.
    @FXML private ComboBox<Despacho> cbNumeroDespachos;
    @FXML private ComboBox<Producto> cbCodigoProducto;
    @FXML private TextField txtCantidad;

    DespachoRepository despachoRepository = new DespachoRepository();
    ProductoRepository productoRepository = new ProductoRepository();

    @FXML
    public void initialize(){
        cargarNumeroDespachos();
        cargarNombreProductos();
    }

    private void cargarNumeroDespachos(){
        List<Despacho> despachos = despachoRepository.mostrarTodosDespachos();
        List<Despacho> pendientes = new ArrayList<>();

        // exp: Solo se pueden agregar productos a despachos que siguen PENDIENTES.
        for (Despacho despacho : despachos) {
            if (despacho.getTipoEstadoDespacho() != null
                    && despacho.getTipoEstadoDespacho().getEstado() == TipoEstadoDespacho.PENDIENTE) {
                pendientes.add(despacho);
            }
        }

        cbNumeroDespachos.setItems(FXCollections.observableArrayList(pendientes));

        // exp: El cell factory y el button cell muestran un texto amigable sin perder el objeto Despacho.
        cbNumeroDespachos.setCellFactory(lista -> new ListCell<Despacho>() {
            @Override
            protected void updateItem(Despacho despacho, boolean empty) {
                super.updateItem(despacho, empty);
                setText(empty || despacho == null ? "" : textoDespacho(despacho));
            }
        });

        cbNumeroDespachos.setButtonCell(new ListCell<Despacho>() {
            @Override
            protected void updateItem(Despacho despacho, boolean empty) {
                super.updateItem(despacho, empty);
                setText(empty || despacho == null ? "" : textoDespacho(despacho));
            }
        });
    }

    // exp: Arma el texto visible del despacho usando su número y el nombre del cliente.
    private String textoDespacho(Despacho despacho) {
        String numero = despacho.getNumeroDespacho() != null
                ? despacho.getNumeroDespacho()
                : "?";

        String cliente = "";
        if (despacho.getCliente() != null && despacho.getCliente().getNombre() != null) {
            cliente = despacho.getCliente().getNombre();
        }

        return "N° " + numero + " - " + cliente;
    }

    private void cargarNombreProductos(){
        List<Producto> productos = productoRepository.obtenerTodos();

        cbCodigoProducto.setItems(FXCollections.observableArrayList(productos));

        // exp: El combo muestra nombre, código y stock, pero conserva el Producto completo.
        cbCodigoProducto.setCellFactory(lista -> new ListCell<Producto>() {
            @Override
            protected void updateItem(Producto producto, boolean empty) {
                super.updateItem(producto, empty);
                setText(empty || producto == null ? "" : textoProducto(producto));
            }
        });

        cbCodigoProducto.setButtonCell(new ListCell<Producto>() {
            @Override
            protected void updateItem(Producto producto, boolean empty) {
                super.updateItem(producto, empty);
                setText(empty || producto == null ? "" : textoProducto(producto));
            }
        });
    }

    // exp: Arma el texto visible del producto con los datos que se usarán al guardar el detalle.
    private String textoProducto(Producto producto) {
        return producto.getNombre()
                + " (" + producto.getCodigo() + ")"
                + " - Stock: " + producto.getStock();
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}
