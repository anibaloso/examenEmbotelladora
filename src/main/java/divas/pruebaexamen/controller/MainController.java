//package divas.pruebaexamen.controller;
//
//import divas.pruebaexamen.modelo.Producto;
//import divas.pruebaexamen.repository.ProductoRepository;
//import javafx.collections.FXCollections;
//import javafx.event.ActionEvent;
//import javafx.fxml.FXML;
//import javafx.fxml.FXMLLoader;
//import javafx.scene.Node;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.scene.control.*;
//import javafx.scene.control.cell.PropertyValueFactory;
//import javafx.stage.Stage;
//
//import java.sql.SQLException;
//
//public class MainController {
//    private final ProductoRepository productoRepository = new ProductoRepository();
//
//    @FXML private ComboBox<String> cbTipoBebida;
//    @FXML private TextField textFieldCodigo;
//    @FXML private TextField textFieldNombre;
//    @FXML private TextField textFieldPrecioUnitario;
//    @FXML private TextField textFieldStock;
//    @FXML private TextField textFieldVolumen;
//    @FXML private TextField tfNivelGasificacion;
//    @FXML private TextField tfSabor;
//    @FXML private TextField tfTipoAgua;
//    @FXML private TextField tfOrigen;
//    @FXML private TextField tfPorcentajeFruta;
//    @FXML private CheckBox chkConservantes;
//
//    @FXML private TableView<Producto> tableViewProductos;
//    @FXML private TableColumn<Producto,String> colCodigo;
//    @FXML private TableColumn<Producto,String> colTipoProducto;
//    @FXML private TableColumn<Producto,String> colNombre;
//    @FXML private TableColumn<Producto,Double> colPrecioUnitario;
//    @FXML private TableColumn<Producto,Integer> colStock;
//    @FXML private TableColumn<Producto,Integer> colVolumen;
//    @FXML private TableColumn<Producto, Double> colValorTotal;
//
//    @FXML
//    private void initialize(){
//
//        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
//        colTipoProducto.setCellValueFactory(new PropertyValueFactory<>("tipo_producto"));
//        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
//        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precio_unitario"));
//        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
//        colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumen_ml"));
//        colValorTotal.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
//        cargarTabla();
//    }
//
//    private void cargarTabla() {
//
//        tableViewProductos.setItems(FXCollections.observableArrayList(productoRepository.obtenerTodos()));
//
//    }
//
//    @FXML
//    private void abrirRegistrarProducto(ActionEvent event){
//        try{
//            FXMLLoader loader = new FXMLLoader(
//                    getClass().getResource("producto-nuevo.fxml")
//            );
//            Parent root = loader.load();
//            Stage nuevaVentana = new Stage();
//
//            nuevaVentana.setTitle("Agregar Producto");
//            nuevaVentana.setScene(new Scene(root));
//
//            nuevaVentana.show();
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @FXML
//    private void cancelar(ActionEvent event){
//        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
//        stage.close();
//    }
//
//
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

public class MainController {

    private final ProductoRepository productoRepository = new ProductoRepository();

    @FXML private TableView<Producto> tableViewProductos;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTipoProducto;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecioUnitario;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Integer> colVolumen;
    @FXML private TableColumn<Producto, Double> colValorTotal;

    @FXML
    private void initialize() {
        configurarColumnas();
        cargarHistorialProductos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipoProducto.setCellValueFactory(new PropertyValueFactory<>("tipo_producto"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precio_unitario"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumen_ml"));
        colValorTotal.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
    }

    private void cargarHistorialProductos() {
        tableViewProductos.setItems(FXCollections.observableArrayList(productoRepository.obtenerTodos()));
    }

    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}