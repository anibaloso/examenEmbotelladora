package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class CrearProduccionController {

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

        for(Producto producto:listaProductos){
            if (producto.getNombre()!=null){
                productos.add(producto.getNombre());
            }
        }
        cbCodigoProducto.setItems(FXCollections.observableArrayList(productos));
    }

    @FXML
    private void agregarProduccion(){

        String nomProducto=cbCodigoProducto.getValue();
        int cantidad=Integer.parseInt(tfCantidadNueva.getText());

        if(nomProducto != null && !nomProducto.isBlank() && cantidad>=0 ){
            productoRepository.registrarProduccion(nomProducto,cantidad);
            limpiar();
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
