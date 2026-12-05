package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.util.ArrayList;
import java.util.List;

public class ProduccionCrearController {

    @FXML
    private ComboBox<String> cbCodigoProducto;
    @FXML private TextField tfCantidadNueva;

    ProductoRepository productoRepository= new ProductoRepository();

    @FXML
    public void initialize(){
        mostrarNombreProducto();
    }

    private void mostrarNombreProducto(){
        List<Producto> listaProductos = productoRepository.obtenerTodos();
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
        String codigo="";

        if (nomProducto == null || nomProducto.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Selecciona un producto.").showAndWait();
            return;
        }else{
            String[] cadenaCodigo=nomProducto.split("/");
            codigo= cadenaCodigo[0].trim();
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(tfCantidadNueva.getText().trim());
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Ingresa una cantidad entera.").showAndWait();
            return;
        }

        if (cantidad <= 0) {
            new Alert(Alert.AlertType.WARNING, "La cantidad debe ser mayor que cero.").showAndWait();
            return;
        }

        boolean guardado;

        try {
            guardado = productoRepository.registrarProduccion(codigo, cantidad);
        } catch (ProductoNoEncontradoException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            return;
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Ocurrió un error al actualizar el stock en la base de datos.").showAndWait();
            return;
        }

        if (guardado) {
            String mensaje = "Producción registrada para " + nomProducto
                    + ".\nUnidades agregadas: " + cantidad;
            new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
            limpiar();
        } else {
            new Alert(Alert.AlertType.ERROR, "No se pudo registrar la producción.").showAndWait();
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
