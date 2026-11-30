package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class CrearDetalleDespachoController {

    @FXML private ComboBox<String> cbNumeroDespachos;
    @FXML private ComboBox<String> cbCodigoProducto;

    DespachoRepository despachoRepository = new DespachoRepository();
    ProductoRepository productoRepository = new ProductoRepository();

    @FXML
    public void initialize(){
        cargarNumeroDespachos();
        cargarNombreProductos();
    }

    private void cargarNumeroDespachos(){
        List<Despacho> despachos = despachoRepository.mostrarTodosDespachos();
        List<String> numDespachos= new ArrayList<>();
        for(Despacho despacho : despachos){
            if(despacho.getNumeroDespacho()!=null){
                numDespachos.add(despacho.getNumeroDespacho());
            }
        }
        cbNumeroDespachos.setItems(FXCollections.observableArrayList(numDespachos));

    }

    private void cargarNombreProductos(){
        List<Producto> productos = productoRepository.obtenerTodos();
        List<String> numProductos= new ArrayList<>();
        for(Producto producto : productos){
            if(producto.getNombre()!=null){
                numProductos.add(producto.getNombre());
            }
        }
        cbCodigoProducto.setItems(FXCollections.observableArrayList(numProductos));

    }
    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }



}
