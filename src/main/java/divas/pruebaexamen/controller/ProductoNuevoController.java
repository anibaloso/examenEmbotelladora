package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.model.AguaEmbotellada;
import divas.pruebaexamen.model.BebidaCarbonatada;
import divas.pruebaexamen.model.BebidaNatural;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.service.ProductoService;
import divas.pruebaexamen.util.Alertas;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ProductoNuevoController {

    // exp: null = producto nuevo; con valor = se está editando ese código.
    private String codigoOriginal;
    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipoBebida;
    @FXML private TextField textFieldCodigo;
    @FXML private TextField textFieldNombre;
    @FXML private TextField textFieldPrecioUnitario;
    @FXML private TextField textFieldStock;
    @FXML private TextField textFieldVolumen;
    @FXML private TextField tfNivelGasificacion;
    @FXML private TextField tfSabor;
    @FXML private ComboBox<String> cbTipoAgua;
    @FXML private TextField tfOrigen;
    @FXML private TextField tfPorcentajeFruta;
    @FXML private CheckBox chkConservantes;
    @FXML private Pane areaCarbonatada;
    @FXML private Pane areaNatural;
    @FXML private Pane areaAgua;


    private final ProductoService productoService = new ProductoService();

    @FXML
    private void initialize(){
        cbTipoBebida.getItems().setAll("Carbonatada","Natural","Agua");
        cbTipoAgua.getItems().setAll(AguaEmbotellada.TIPOS_AGUA);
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
        try {
            Producto producto = registrar();

            if (codigoOriginal == null) {
                productoService.registrar(producto);
                Alertas.exito("Producto guardado correctamente.");
                limpiar();
            } else {
                productoService.actualizar(producto);
                Alertas.exito("Producto actualizado correctamente.");
                Stage ventana = (Stage) textFieldNombre.getScene().getWindow();
                ventana.close();
            }

        } catch (IllegalArgumentException e) {
            Alertas.validacion(e.getMessage());

        } catch (ProductoDuplicadoException e) {
            Alertas.advertencia(e.getMessage());

        } catch (ProductoNoEncontradoException e) {
            Alertas.advertencia(e.getMessage());

        } catch (SQLException e) {
            Alertas.error("No se pudo guardar el producto en MySQL.");
        }
    }

    private Producto registrar(){

        String codigo=leerTextoObligatorio(textFieldCodigo.getText(), "Código");
        String tipoBebida= cbTipoBebida.getValue();
        String nombre=leerTextoObligatorio(textFieldNombre.getText(), "Nombre");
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
            String tipoAgua=cbTipoAgua.getValue();
            if (!AguaEmbotellada.esTipoAguaValido(tipoAgua)) {
                throw new IllegalArgumentException(
                        "Selecciona un tipo de agua: Purificada, Mineral o Saborizada."
                );
            }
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

    // exp: Rechaza valores vacíos o compuestos solo por espacios antes de crear el producto.
    private String leerTextoObligatorio(String texto, String nombreCampo) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("El campo \"" + nombreCampo + "\" es obligatorio.");
        }
        return valor;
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
        codigoOriginal = null;
        lblTitulo.setText("Producto nuevo");
        textFieldCodigo.setDisable(false);
        textFieldStock.setDisable(false);
        textFieldCodigo.clear();
        textFieldNombre.clear();
        textFieldPrecioUnitario.clear();
        textFieldStock.clear();
        textFieldVolumen.clear();
        tfNivelGasificacion.clear();
        tfSabor.clear();
        cbTipoAgua.getSelectionModel().clearSelection();
        tfOrigen.clear();
        tfPorcentajeFruta.clear();
        chkConservantes.setSelected(false);
    }

    public void inicializarParaEditar(Producto producto) {
        if (producto == null) {
            return;
        }

        codigoOriginal = producto.getCodigo();
        lblTitulo.setText("Editar producto");

        textFieldCodigo.setText(producto.getCodigo());
        textFieldCodigo.setDisable(true);

        textFieldNombre.setText(producto.getNombre());
        textFieldPrecioUnitario.setText(String.valueOf(producto.getPrecioUnitario()));
        textFieldVolumen.setText(String.valueOf(producto.getVolumenMl()));

        // exp: el stock se cambia desde Registrar producción, no desde la edición.
        textFieldStock.setText(String.valueOf(producto.getStock()));
        textFieldStock.setDisable(true);

        cbTipoBebida.setValue(producto.getTipoProducto());

        if (producto instanceof BebidaCarbonatada bebida) {
            tfNivelGasificacion.setText(String.valueOf(bebida.getNivelGasificacion()));
            tfSabor.setText(bebida.getSabor());
        } else if (producto instanceof BebidaNatural bebida) {
            tfPorcentajeFruta.setText(String.valueOf(bebida.getPorcentajeFruta()));
            chkConservantes.setSelected(bebida.isContieneConservantes());
        } else if (producto instanceof AguaEmbotellada agua) {
            cbTipoAgua.setValue(AguaEmbotellada.TIPOS_AGUA.stream()
                    .filter(tipo -> tipo.equalsIgnoreCase(agua.getTipoAgua()))
                    .findFirst()
                    .orElse(null));
            tfOrigen.setText(agua.getOrigen());
        }
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}
