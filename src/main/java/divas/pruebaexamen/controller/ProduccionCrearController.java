package divas.pruebaexamen.controller;

import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.service.InventarioService;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import divas.pruebaexamen.util.Alertas;

import java.util.ArrayList;
import java.util.List;

public class ProduccionCrearController {

    @FXML
    private ComboBox<String> cbCodigoProducto;
    @FXML private TextField tfCantidadNueva;

    private final InventarioService inventarioService = new InventarioService();

    @FXML
    public void initialize(){
        mostrarNombreProducto();
    }

    private void mostrarNombreProducto(){
        List<Producto> listaProductos;
        try {
            listaProductos = inventarioService.listarProductos();
        } catch (SQLException e) {
            Alertas.error("No se pudieron cargar los productos para registrar producción.\n" + e.getMessage());
            return;
        }
        List<String> productos=new ArrayList<>();
        List<String> nombreProductos= new ArrayList<>();
        List<String> listado=new ArrayList<>();

        for(Producto producto:listaProductos){
            if (producto.getCodigo()!=null){
                productos.add(producto.getCodigo());
                nombreProductos.add(producto.getNombre());
                String codigoNombre=producto.getCodigo()+" / "+producto.getNombre();
                listado.add(codigoNombre);
            }
        }
        cbCodigoProducto.setItems(FXCollections.observableArrayList(listado));
    }

    @FXML
    private void agregarProduccion() {
        String nomProducto = cbCodigoProducto.getValue();

        if (nomProducto == null || nomProducto.isBlank()) {
            Alertas.validacion("Selecciona un producto.");
            return;
        }

        // El combo muestra "código / nombre".
        String codigo = nomProducto.split("/", 2)[0].trim();

        int cantidad;
        try {
            cantidad = Integer.parseInt(tfCantidadNueva.getText().trim());
        } catch (NumberFormatException e) {
            Alertas.validacion("Ingresa una cantidad entera.");
            return;
        }

        if (cantidad <= 0) {
            Alertas.validacion("La cantidad debe ser mayor que cero.");
            return;
        }

        try {
            boolean guardado = inventarioService.registrarProduccion(codigo, cantidad);
            if (guardado) {
                Alertas.exito("Producción registrada para " + nomProducto
                        + ".\nUnidades agregadas: " + cantidad);
                limpiar();
            } else {
                Alertas.error("No se pudo registrar la producción.");
            }
        } catch (IllegalArgumentException e) {
            Alertas.validacion(e.getMessage());
        } catch (ProductoNoEncontradoException e) {
            Alertas.advertencia(e.getMessage());
        } catch (SQLException e) {
            Alertas.error("Ocurrió un error al actualizar el stock en la base de datos.");
        }
    }

    private void limpiar() {
        cbCodigoProducto.setValue("");
        tfCantidadNueva.clear();
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
