//package divas.pruebaexamen.controller;
//
//import divas.pruebaexamen.model.Producto;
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

import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.service.InventarioService;
import divas.pruebaexamen.util.Alertas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class InventarioController {

    private final InventarioService inventarioService = new InventarioService();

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
        try {
            tvInventario.setItems(
                    FXCollections.observableArrayList(inventarioService.listarProductos())
            );
        } catch (SQLException e) {
            Alertas.error("No se pudo cargar el inventario.\n" + e.getMessage());
        }
    }

    // exp: Abre el registro de producción y recarga existencias al cerrar el formulario.
    @FXML
    private void registrarProduccion() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/registrar-produccion.fxml")
            );
            Parent formulario = loader.load();

            Stage ventana = new Stage();
            ventana.initOwner(tvInventario.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle("Registrar producción");
            ventana.setScene(new Scene(formulario));
            ventana.showAndWait();

            // exp: Actualiza la tabla para reflejar la producción registrada.
            cargarInventario();
        } catch (IOException e) {
            Alertas.errorVista("Registrar producción", e);
        }
    }

    @FXML
    private void cerrarVentana(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}