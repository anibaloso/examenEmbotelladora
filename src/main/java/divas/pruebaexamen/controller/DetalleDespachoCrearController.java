package divas.pruebaexamen.controller;

import divas.pruebaexamen.model.Despacho;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.model.EstadoDespacho;
import divas.pruebaexamen.service.DespachoService;
import divas.pruebaexamen.service.ProductoService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import divas.pruebaexamen.model.DetalleDespacho;
import divas.pruebaexamen.util.Alertas;
import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.exception.StockInsuficienteException;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DetalleDespachoCrearController {

    // exp: Ahora los combos guardan objetos completos para obtener número, código,
    // precio y stock.
    @FXML
    private ComboBox<Despacho> cbNumeroDespachos;
    @FXML
    private ComboBox<Producto> cbCodigoProducto;
    @FXML
    private TextField txtCantidad;

    private final DespachoService despachoService = new DespachoService();
    private final ProductoService productoService = new ProductoService();

    @FXML
    public void initialize() {
        cargarNumeroDespachos();
        cargarNombreProductos();
    }

    private void cargarNumeroDespachos() {
        List<Despacho> despachos;
        try {
            despachos = despachoService.listarDespachos();
        } catch (RuntimeException e) {
            // exp: avisa si la BD falla al cargar los despachos
            Alertas.error("No se pudieron cargar los despachos.");
            cbNumeroDespachos.setItems(FXCollections.observableArrayList());
            return;
        }

        List<Despacho> ingresados = new ArrayList<>();

        // exp: Solo se pueden agregar productos a despachos que siguen INGRESADOS.
        for (Despacho despacho : despachos) {
            if (despacho.getEstado() == EstadoDespacho.INGRESADO
                    || despacho.getEstado() == EstadoDespacho.PENDIENTE) {
                ingresados.add(despacho);
            }
        }

        cbNumeroDespachos.setItems(FXCollections.observableArrayList(ingresados));

        // exp: El cell factory y el button cell muestran un texto amigable sin perder
        // el objeto Despacho.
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

    // exp: Arma el texto visible del despacho usando su número y el nombre del
    // cliente.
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

    private void cargarNombreProductos() {
        List<Producto> productos;
        try {
            productos = productoService.listarProductos();
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar los productos del despacho.\n" + e.getMessage());
            return;
        }

        cbCodigoProducto.setItems(FXCollections.observableArrayList(productos));

        // exp: El combo muestra nombre, código y stock, pero conserva el Producto
        // completo.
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

    // exp: Arma el texto visible del producto con los datos que se usarán al
    // guardar el detalle.
    private String textoProducto(Producto producto) {
        NumberFormat pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
        return producto.getNombre()
                + " (" + producto.getCodigo() + ")"
                + " - Stock: " + producto.getStock()
                + " - Precio unitario: " + pesos.format(producto.calcularPrecio());
    }

    public void setDespachoActual(Despacho despacho) {
        // dejar en el selector el despacho que acabamos de crear.
        cbNumeroDespachos.getItems().setAll(despacho);

        // se muestran numero y cliente
        cbNumeroDespachos.getSelectionModel().selectFirst();

        // mantener fijo el despacho
        cbNumeroDespachos.setDisable(true);
    }

    @FXML
    private void guardarDetalle() {
        Despacho despacho = cbNumeroDespachos.getValue();
        Producto producto = cbCodigoProducto.getValue();

        if (despacho == null) {
            Alertas.validacion("Selecciona un despacho pendiente o ingresado.");
            return;
        }

        if (producto == null) {
            Alertas.validacion("Selecciona un producto.");
            return;
        }

        // convertir la cantidad escrita a un número entero
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            Alertas.validacion("Escribe una cantidad entera, por ejemplo 1.");
            return;
        }

        if (!DetalleDespacho.validarCantidad(cantidad)) {
            Alertas.validacion("La cantidad debe ser mayor que cero.");
            return;
        }

        if (cantidad > producto.getStock()) {
            Alertas.advertencia("Stock disponible: " + producto.getStock());
            return;
        }

        // exp: El detalle conserva el precio unitario calculado al momento de agregar
        // el producto.
        DetalleDespacho detalle = new DetalleDespacho(
                producto, cantidad, producto.calcularPrecio());

        boolean esPrimerProducto = despacho.getNumeroDespacho() == null;

        try {
            despachoService.agregarDetalle(despacho, detalle);
        } catch (StockInsuficienteException e) {
            Alertas.advertencia(e.getMessage());
            return;
        } catch (DespachoInvalidoException e) {
            Alertas.advertencia(e.getMessage());
            return;
        } catch (RuntimeException e) {
            e.printStackTrace();
            Alertas.error("No se pudo guardar el producto en el despacho.");
            return;
        }

        if (esPrimerProducto) {
            setDespachoActual(despacho);
            Stage ventana = (Stage) cbNumeroDespachos.getScene().getWindow();
            ventana.setTitle("Agregar productos al despacho N.º " + despacho.getNumeroDespacho());
        }

        // conservar el despacho seleccionado para agregar otra bebida
        cbCodigoProducto.getSelectionModel().clearSelection();
        txtCantidad.clear();
        Alertas.exito("Producto agregado al despacho N.º " + despacho.getNumeroDespacho());
    }

    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}
