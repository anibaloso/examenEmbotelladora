//package divas.pruebaexamen.controller;
//
//import divas.pruebaexamen.model.Producto;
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
//        colTipoProducto.setCellValueFactory(new PropertyValueFactory<>("tipoProducto"));
//        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
//        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
//        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
//        colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumenMl"));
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
//                    getClass().getResource("/divas/pruebaexamen/view/producto-nuevo.fxml")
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
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.util.Alertas;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.service.ProductoService;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.sql.SQLException;

public class MainController {

    private final ProductoService productoService = new ProductoService();

// exp: Estas columnas muestran el catálogo sin mezclarlo con las existencias del inventario.
@FXML private TableView<Producto> tableViewProductos;
@FXML private TableColumn<Producto, String> colCodigo;
@FXML private TableColumn<Producto, String> colTipoProducto;
@FXML private TableColumn<Producto, String> colNombre;
@FXML private TableColumn<Producto, Double> colPrecioUnitario;
@FXML private TableColumn<Producto, Integer> colVolumen;

// exp: Abre el formulario de alta y actualiza la tabla cuando se cierra.
@FXML
private void agregarProducto() {
    try {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/divas/pruebaexamen/view/producto-nuevo.fxml")
        );
        Parent root = loader.load();

        Stage ventana = new Stage();
        ventana.setTitle("Nuevo producto");
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setScene(new Scene(root));
        ventana.showAndWait();

        // exp: Refresca el catálogo para incluir el producto recién guardado.
        cargarHistorialProductos();

    } catch (Exception e) {
        Alertas.errorVista("Nuevo producto", e);
    }
}

    @FXML
    private void initialize() {
        configurarColumnas();
        cargarHistorialProductos();
    }

   // exp: Vincula cada columna visible con su propiedad correspondiente en Producto.
   private void configurarColumnas() {
    colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
    colTipoProducto.setCellValueFactory(new PropertyValueFactory<>("tipoProducto"));
    colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
    colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
    colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumenMl"));
}

    // exp: Consulta nuevamente el repositorio para reflejar los cambios del catálogo.
    private void cargarHistorialProductos() {
        try {
            tableViewProductos.setItems(
                    FXCollections.observableArrayList(productoService.listarProductos())
            );
        } catch (SQLException e) {
            Alertas.error("No se pudo cargar el catálogo de productos.\n" + e.getMessage());
        }
    }

    @FXML
    private void eliminarProducto() {
        Producto seleccionado = tableViewProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.validacion("Selecciona un producto de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar el producto " + seleccionado.getCodigo()
                + " - " + seleccionado.getNombre() + "?");

        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);
        if (respuesta != ButtonType.OK) {
            return;
        }

        try {
            productoService.eliminar(seleccionado.getCodigo());
            Alertas.exito("Producto eliminado correctamente.");
            cargarHistorialProductos();
        } catch (ProductoNoEncontradoException e) {
            Alertas.advertencia(e.getMessage());
            cargarHistorialProductos();
        } catch (RuntimeException e) {
            // exp: la llave foránea impide borrar productos con despachos asociados.
            Alertas.error("No se pudo eliminar el producto.\n"
                    + "Revisa que no tenga despachos asociados.");
        }
    }
    @FXML
    private void editarProducto() {
        Producto seleccionado = tableViewProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.validacion("Selecciona un producto de la tabla para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/producto-nuevo.fxml")
            );
            Parent root = loader.load();

            ProductoNuevoController controller = loader.getController();
            controller.inicializarParaEditar(seleccionado);

            Stage ventana = new Stage();
            ventana.setTitle("Editar producto");
            ventana.setScene(new Scene(root));
            ventana.showAndWait();

            // exp: al cerrar la ventana de edición se refresca la tabla.
            cargarHistorialProductos();

        } catch (Exception e) {
            Alertas.errorVista("Editar producto", e);
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}