package divas.pruebaexamen.controller;

import divas.pruebaexamen.DAO.ProductoDAO;
import divas.pruebaexamen.modelo.Producto;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {
    private final ProductoDAO dao = new ProductoDAO();
    //        tableViewProductos
     //       "colTipoProducto"
     //       "colNombre"
     //       "colPrecioUnitario"
     //       "colStock"
     //       "colVolumen"
     //       "colValorTotal"
    @FXML private TableView<Producto> tableViewProductos;
    @FXML private TableColumn<Producto,String> colCodigo;
    @FXML private TableColumn<Producto,String> colTipoProducto;
    @FXML private TableColumn<Producto,String> colNombre;
    @FXML private TableColumn<Producto,Double> colPrecioUnitario;
    @FXML private TableColumn<Producto,Integer> colStock;
    @FXML private TableColumn<Producto,Integer> colVolumen;
    @FXML private TableColumn<Producto, Double> colValorTotal;

    @FXML
    private void initialize(){
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipoProducto.setCellValueFactory(new PropertyValueFactory<>("tipo_producto"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precio_unitario"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumen_ml"));
        colValorTotal.setCellValueFactory(new PropertyValueFactory<>("valor_total"));
        cargarTabla();
    }

    private void cargarTabla() {
        tableViewProductos.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
    }


}
