package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.modelo.AguaEmbotellada;
import divas.pruebaexamen.modelo.BebidaCarbonatada;
import divas.pruebaexamen.modelo.BebidaNatural;
import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ProductoNuevoController {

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
    @FXML private Pane areaCarbonatada;
    @FXML private Pane areaNatural;
    @FXML private Pane areaAgua;


    ProductoRepository productoRepository= new ProductoRepository();

    @FXML
    private void initialize(){
        cbTipoBebida.getItems().setAll("Carbonatada","Natural","Agua");
        cbTipoBebida.valueProperty().addListener((obs, oldVal,newVal)-> seleccionTipo());
        seleccionTipo();
    }

    @FXML
    private void guardarProducto() {

        if (cbTipoBebida.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Falta el tipo de bebida",
                    "Selecciona el tipo de bebida antes de guardar.");
            return;
        }
        try{
            Producto producto=registrar();
            productoRepository.agregar(producto);
            mostrarAlerta(Alert.AlertType.INFORMATION,"Felicidades","Producto guardado correctamente ");
            limpiar();

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato inválido",
                    "Completa los campos numéricos. El stock y el volumen deben ser enteros.");

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Valor inválido", e.getMessage());

        } catch (ProductoDuplicadoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Código duplicado", e.getMessage());

        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar el producto en MySQL.");

        }
    }

    private Producto registrar(){

        String codigo=textFieldCodigo.getText().trim();
        String tipoBebida= cbTipoBebida.getValue();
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

    @FXML
    private void seleccionTipo(){
        boolean esTipo1 = "Carbonatada".equals(cbTipoBebida.getValue());
        boolean esTipo2 = "Natural".equals(cbTipoBebida.getValue());
        boolean esTipo3 = "Agua".equals(cbTipoBebida.getValue());
        areaCarbonatada.setDisable(!esTipo1);
        areaNatural.setDisable(!esTipo2);
        areaAgua.setDisable(!esTipo3);
    }

    private void limpiar(){
        textFieldCodigo.clear();
        textFieldNombre.clear();
        textFieldPrecioUnitario.clear();
        textFieldStock.clear();
        textFieldVolumen.clear();
        tfNivelGasificacion.clear();
        tfSabor.clear();
        tfTipoAgua.clear();
        tfOrigen.clear();
        tfPorcentajeFruta.clear();
        chkConservantes.setSelected(false);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}
