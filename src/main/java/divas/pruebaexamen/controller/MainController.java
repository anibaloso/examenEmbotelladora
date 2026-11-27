package divas.pruebaexamen.controller;

import divas.pruebaexamen.DAO.ProductoDAO;
import divas.pruebaexamen.modelo.AguaEmbotellada;
import divas.pruebaexamen.modelo.BebidaCarbonatada;
import divas.pruebaexamen.modelo.BebidaNatural;
import divas.pruebaexamen.modelo.Producto;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class MainController {
    private final ProductoDAO dao = new ProductoDAO();

    @FXML private ComboBox<String> cbTipoBebida;
    @FXML private TextField textFieldCodigo;
    @FXML private TextField textFieldNombre;
    @FXML private TextField textFieldPrecioUnitario;
    @FXML private TextField textFieldStock;
    @FXML private TextField textFieldVolumen;
    @FXML private TextField tfNivelGasificacion;
    @FXML private TextField tfSabor;
    @FXML private TextField tfTipoAgua;
    @FXML private TextField tfOrigen;
    @FXML private TextField tfPorcentajeFruta;
    @FXML private CheckBox chkConservantes;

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
        cbTipoBebida.getItems().setAll("Carbonatada","Natural","Agua");
//        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
//        colTipoProducto.setCellValueFactory(new PropertyValueFactory<>("tipo_producto"));
//        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
//        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<>("precio_unitario"));
//        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
//        colVolumen.setCellValueFactory(new PropertyValueFactory<>("volumen_ml"));
//        colValorTotal.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
//        cargarTabla();
    }

    private void cargarTabla() {
            tableViewProductos.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));

    }

    //    textFieldCodigo
    //    textFieldNombre
    //    textFieldPrecioUnitario
    //    textFieldStock
    //    textFieldVolumen
    //    tfNivelGasificacion
    //    tfSabor
    //    tfTipoAgua
    //    tfOrigen
    //    tfPorcentajeFruta
    //    chkConservantes

    @FXML
    private void guardarProducto() {
        try{
            Producto producto=registrar();
            dao.agregar(producto);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Producto registrar(){

        String codigo=textFieldCodigo.getText().trim();
        String tipoBebida= cbTipoBebida.getItems().toString();
        String nombre= textFieldNombre.getText().trim();
        double precioUnitario=Double.parseDouble(textFieldPrecioUnitario.getText());
        int stock= Integer.parseInt(textFieldStock.getText().trim());
        int volumen=Integer.parseInt(textFieldVolumen.getText().trim());
        if (tipoBebida.equals("Carbonatada")){
            double nivelGasificacion= Double.parseDouble(tfNivelGasificacion.getText().trim());
            String sabor= tfSabor.getText().trim();

            return new BebidaCarbonatada(codigo,tipoBebida,nombre,precioUnitario,stock,volumen,nivelGasificacion,sabor);

        } else if (tipoBebida.equals("Natural")) {
            double porcentajeFruta=Double.parseDouble(tfPorcentajeFruta.getText().trim());
            boolean conservantes=chkConservantes.isSelected();

            return new BebidaNatural(codigo,tipoBebida,nombre,precioUnitario,stock,volumen,porcentajeFruta,conservantes);

        }else{
            String tipoAgua=tfTipoAgua.getText().trim();
            String origen=tfOrigen.getText().trim();

            return new AguaEmbotellada(codigo,tipoBebida,nombre,precioUnitario,stock,volumen,tipoAgua,origen);

        }


    }


}
