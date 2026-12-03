package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import divas.pruebaexamen.util.Alertas;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;


public class CrearProduccionController {

    @FXML
    private ComboBox<Producto> cbCodigoProducto;
    @FXML private TextField tfCantidadNueva;

    ProductoRepository productoRepository= new ProductoRepository();

    @FXML
    public void initialize(){
        configurarComboProductos();
        mostrarNombreProducto();
    }

    private void configurarComboProductos(){
        cbCodigoProducto.setConverter(new StringConverter<Producto>() {
            @Override
            public String toString(Producto producto) {
                return producto == null ? "" : producto.getCodigo() + " - " + producto.getNombre();
            }

            @Override
            public Producto fromString(String texto) {
                return null;
            }
        });
    }

    private void mostrarNombreProducto(){
        List<Producto> listaProductos = productoRepository.obtenerTodos();
        List<Producto> productos = new ArrayList<>();

        for(Producto producto : listaProductos){
            if (producto.getCodigo() != null){
                productos.add(producto);
            }
        }
        cbCodigoProducto.setItems(FXCollections.observableArrayList(productos));
    }

    @FXML
    private void agregarProduccion() {
        Producto productoSeleccionado = cbCodigoProducto.getValue();

        if (productoSeleccionado == null || productoSeleccionado.getCodigo() == null) {
            // exp: Validación uniforme cuando falta seleccionar un producto.
            Alertas.validacion("Selecciona un producto.");
            return;
        }

        String codigoProducto = productoSeleccionado.getCodigo();

        int cantidad;
        try {
            cantidad = Integer.parseInt(tfCantidadNueva.getText().trim());
        } catch (NumberFormatException e) {
            // exp: La cantidad debe ser un número entero; se avisa con formato uniforme.
            Alertas.validacion("Ingresa una cantidad entera.");
            return;
        }

        if (cantidad <= 0) {
            // exp: La cantidad debe ser positiva para poder registrar producción.
            Alertas.validacion("La cantidad debe ser mayor que cero.");
            return;
        }

        boolean guardado;

        try {
            guardado = productoRepository.registrarProduccion(codigoProducto, cantidad);
        } catch (ProductoNoEncontradoException e) {
            // exp: El producto ya no existe; se muestra como advertencia.
            Alertas.advertencia(e.getMessage());
            return;
        } catch (SQLException e) {
            // exp: Fallo de base de datos al actualizar el stock; se muestra como error.
            Alertas.error("Ocurrió un error al actualizar el stock en la base de datos.");
            return;
        }

        if (guardado) {
            String mensaje = "Producción registrada para " + codigoProducto
                    + " - " + productoSeleccionado.getNombre()
                    + ".\nUnidades agregadas: " + cantidad;
            // exp: Notificación uniforme de éxito con el detalle de la producción.
            Alertas.exito(mensaje);
            limpiar();
        } else {
            // exp: El repositorio no confirmó el guardado; se muestra como error.
            Alertas.error("No se pudo registrar la producción.");
        }
    }

    private void limpiar() {
        cbCodigoProducto.setValue(null);
        tfCantidadNueva.clear();
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
