//package divas.pruebaexamen.controller;
//
//import divas.pruebaexamen.modelo.Producto;
//import divas.pruebaexamen.repository.ProductoRepository;
//import javafx.collections.FXCollections;
//import javafx.event.ActionEvent;
//import javafx.fxml.FXML;
//import javafx.scene.Node;
//import javafx.scene.control.TableColumn;
//import javafx.scene.control.TableView;
//import javafx.scene.control.cell.PropertyValueFactory;
//import javafx.stage.Stage;
//
//public class InventarioController {
//
//    @FXML private TableView<Producto> tvInventario;
//    @FXML private TableColumn<Producto,String> colCodigo;
//    @FXML private TableColumn<Producto,String> colNombreProducto;
//    @FXML private TableColumn<Producto,Integer> colCantidad;
//
//    ProductoRepository productoRepository=new ProductoRepository();
//
//    @FXML
//    public void initialize(){
//        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
//        colNombreProducto.setCellValueFactory( new PropertyValueFactory<>("nombre"));
//        colCantidad.setCellValueFactory(new PropertyValueFactory<>("stock"));
//        cargarTabla();
//    }
//    private void cargarTabla() {
//
//        tvInventario.setItems(FXCollections.observableArrayList(productoRepository.obtenerTodos()));
//    }
//
//    @FXML
//    private void cancelar(ActionEvent event){
//        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
//        stage.close();
//    }
//}
package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class InventarioController {

    private final ProductoRepository productoRepository = new ProductoRepository();

    @FXML private TableView<Producto> tvInventario;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colNombreProducto;
    @FXML private TableColumn<Producto, Integer> colCantidad;

    @FXML
    public void initialize() {
        configurarColumnas();
        cargarInventario();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombreProducto.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("stock"));
    }

    private void cargarInventario() {
        tvInventario.setItems(FXCollections.observableArrayList(productoRepository.obtenerTodos()));
    }

    @FXML
    private void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}