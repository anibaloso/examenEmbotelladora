package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.modelo.AguaEmbotellada;
import divas.pruebaexamen.modelo.BebidaCarbonatada;
import divas.pruebaexamen.modelo.BebidaNatural;
import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import divas.pruebaexamen.util.Alertas;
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
            // exp: Se avisa con el mismo formato uniforme que el resto de la app.
            Alertas.validacion("Selecciona el tipo de bebida antes de guardar.");
            return;
        }
        try{
            Producto producto=registrar();
            productoRepository.agregar(producto);
            // exp: Notificación de éxito centralizada en Alertas.
            Alertas.exito("Producto guardado correctamente.");
            limpiar();

        } catch (IllegalArgumentException e) {
            // exp: Aquí llegan los mensajes específicos de cada campo y del modelo.
            Alertas.validacion(e.getMessage());

        } catch (ProductoDuplicadoException e) {
            // exp: El código ya existe; se muestra como advertencia.
            Alertas.advertencia(e.getMessage());

        } catch (SQLException e) {
            // exp: Fallo de MySQL; se muestra como error.
            Alertas.error("No se pudo guardar el producto en MySQL.");

        }
    }

    private Producto registrar(){

        String codigo=textFieldCodigo.getText().trim();
        String tipoBebida= cbTipoBebida.getValue();
        String nombre= textFieldNombre.getText().trim();
        double precioUnitario = leerDecimal(textFieldPrecioUnitario.getText(), "Precio Unitario");
        int stock = leerEntero(textFieldStock.getText(), "Stock");
        int volumen = leerEntero(textFieldVolumen.getText(), "Volumen ml.");

        if (tipoBebida.equals("Carbonatada")){
            double nivelGasificacion = leerDecimal(tfNivelGasificacion.getText(), "Nivel de Gasificación");
            String sabor = leerSoloLetras(tfSabor.getText().trim(), "Sabor");
            return new BebidaCarbonatada(codigo,tipoBebida,nombre,precioUnitario,stock,volumen,nivelGasificacion,sabor);

        } else if (tipoBebida.equals("Natural")) {
            double porcentajeFruta = leerDecimal(tfPorcentajeFruta.getText(), "Porcentaje de Fruta");
            boolean conservantes=chkConservantes.isSelected();
            return new BebidaNatural(codigo,tipoBebida,nombre,precioUnitario,stock,volumen,porcentajeFruta,conservantes);

        }else{
            String tipoAgua=leerSoloLetras(tfTipoAgua.getText().trim(),"Tipo de Agua");
            String origen=leerSoloLetras(tfOrigen.getText().trim(),"Origen");
            return new AguaEmbotellada(codigo,tipoBebida,nombre,precioUnitario,stock,volumen,tipoAgua,origen);

        }

    }


    /*
     * Validación numérica por campo:
     * Antes cualquier NumberFormatException mostraba el mensaje
     * "El stock y el volumen deben ser enteros", aunque el error podía venir
     * del precio, del nivel de gasificación o del porcentaje de fruta.
     * Ahora cada campo se lee con leerEntero(), leerDecimal() y leerSoloLetras() que incluyen
     * el nombre del campo en el mensaje para indicar exactamente qué dato
     * está mal. NumberFormatException hereda de IllegalArgumentException,
     * por eso el catch de IllegalArgumentException muestra ese mensaje.
     */
    private int leerEntero(String texto, String nombreCampo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + nombreCampo + "\" es obligatorio.");
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo \"" + nombreCampo + "\" debe ser un número entero, sin puntos ni comas. Ejemplo: 1000");
        }
    }

    private double leerDecimal(String texto, String nombreCampo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + nombreCampo + "\" es obligatorio.");
        }
        try {
            return Double.parseDouble(valor.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo \"" + nombreCampo + "\" debe ser un número. Usa punto o coma decimal. Ejemplo: 1500.50");
        }
    }
    private String leerSoloLetras(String texto, String nombreCampo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + nombreCampo + "\" es obligatorio.");
        }
        if (!valor.matches("[\\p{L} ]+")) {
            throw new IllegalArgumentException(
                    "El campo \"" + nombreCampo + "\" solo debe contener letras y espacios.");
        }
        return valor;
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

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}
