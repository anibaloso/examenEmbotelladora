package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.modelo.DetalleDespacho;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import divas.pruebaexamen.util.Alertas;
import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.exception.StockInsuficienteException;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;
import java.text.NumberFormat;
import java.util.Locale;

import java.util.ArrayList;
import java.util.List;

public class DespachoConfirmarController {

    @FXML ComboBox<Despacho> cbBusquedaNumeroDespacho;
    @FXML TableView<DetalleDespacho> tvConfirmarDespacho;
    @FXML TableColumn<DetalleDespacho,String> colCodigo;
    @FXML TableColumn<DetalleDespacho,String> colNombre;
    @FXML TableColumn<DetalleDespacho,Integer> colCantidad;
    @FXML TableColumn<DetalleDespacho,Double> colValorTotal;
    @FXML private Label lblTotales;

    ProductoRepository productoRepository= new ProductoRepository();
    DespachoRepository despachoRepository = new DespachoRepository();

    @FXML
    public void initialize(){
//        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
//        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
//        colCantidad.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // -----------------------------revisar-----------------------------
        // 1. Código del producto (desde DetalleDespacho -> Producto)
        colCodigo.setCellValueFactory(cellData -> {
            DetalleDespacho det = cellData.getValue();
            String codigo = (det != null && det.getProducto() != null) ? det.getProducto().getCodigo() : "";
            return new javafx.beans.property.SimpleStringProperty(codigo);
        });

// 2. Nombre del producto (desde DetalleDespacho -> Producto)
        colNombre.setCellValueFactory(cellData -> {
            DetalleDespacho det = cellData.getValue();
            String nombre = (det != null && det.getProducto() != null) ? det.getProducto().getNombre() : "";
            return new javafx.beans.property.SimpleStringProperty(nombre);
        });

// 3. Cantidad del detalle (ajusta getCantidad() si tu getter se llama distinto)
        colCantidad.setCellValueFactory(cellData -> {
            DetalleDespacho det = cellData.getValue();
            Integer cant = (det != null) ? det.getCantidad() : 0;
            return new javafx.beans.property.SimpleObjectProperty<>(cant);
        });

// 4. Nueva columna: Valor Total (cantidad * precioUnitario)
        colValorTotal.setCellValueFactory(cellData -> {
            DetalleDespacho det = cellData.getValue();
            double total = 0.0;
            if (det != null) {
                total = det.calcularSubtotal();
            }
            return new javafx.beans.property.SimpleObjectProperty<>(total);
        });
        // -----------------------------revisar-----------------------------

        // exp: se configura cómo se ve cada despacho: "N° numero - cliente".
        cbBusquedaNumeroDespacho.setCellFactory(lista -> new ListCell<Despacho>() {
            @Override
            protected void updateItem(Despacho despacho, boolean empty) {
                super.updateItem(despacho, empty);
                setText(empty || despacho == null ? "" : textoDespacho(despacho));
            }
        });

        // exp: el texto que se ve cuando el combo está cerrado.
        cbBusquedaNumeroDespacho.setButtonCell(new ListCell<Despacho>() {
            @Override
            protected void updateItem(Despacho despacho, boolean empty) {
                super.updateItem(despacho, empty);
                setText(empty || despacho == null ? "" : textoDespacho(despacho));
            }
        });

        busquedaNumeroDespacho();

        cbBusquedaNumeroDespacho.getSelectionModel().selectedItemProperty().addListener((observableValue, oldValue, newValue) -> {
            if (newValue != null && newValue.getNumeroDespacho() != null
                    && !newValue.getNumeroDespacho().isBlank()) {
                try {
                    cargarTabla(Integer.parseInt(newValue.getNumeroDespacho().trim()));
                } catch (NumberFormatException e) {
                    tvConfirmarDespacho.getItems().clear();
                    lblTotales.setText("");
                }
            } else {
                tvConfirmarDespacho.getItems().clear();
                lblTotales.setText("");
            }
        });

        if (!cbBusquedaNumeroDespacho.getItems().isEmpty()) {
            cbBusquedaNumeroDespacho.getSelectionModel().selectFirst();
        }

    }
    // al seleccionar un despacho muestra sus productos el total de unidades y el monto en pesos
    private void cargarTabla(int numDespacho) {
        // busca los detalles del despacho seleccionado en la bd
        List<DetalleDespacho> detalles =
                despachoRepository.obtenerPorNumeroDespacho(numDespacho);

        // muestra cada detalle en una fila en la tabla
        tvConfirmarDespacho.setItems(FXCollections.observableArrayList(detalles));

        // usa las filas de la tabla para calcular los totales en despacho
        Despacho despacho = new Despacho();
        despacho.setDetalles(detalles);

        // muestra unidades y da formato de pesos chilenos al monto total
        NumberFormat pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
        lblTotales.setText("Unidades: " + despacho.calcularTotalUnidades()
                + "     Total: " + pesos.format(despacho.calcularTotal()));
    }

    // exp: Preselecciona el despacho elegido en el historial para revisar sus productos.
    public void seleccionarDespacho(Despacho despachoSeleccionado) {
        if (despachoSeleccionado == null || despachoSeleccionado.getNumeroDespacho() == null) {
            return;
        }
        for (Despacho despacho : cbBusquedaNumeroDespacho.getItems()) {
            if (despachoSeleccionado.getNumeroDespacho().equals(despacho.getNumeroDespacho())) {
                cbBusquedaNumeroDespacho.getSelectionModel().select(despacho);
                return;
            }
        }
    }
//    private void cargarTabla(int numDespacho) {
//
//        List<Despacho> listaDespachos= despachoRepository.mostrarTodosDespachos();
////        List<String> tablaDespachos= new ArrayList<>();
//        for (Despacho despacho:listaDespachos){
//            if (despacho.getNumeroDespacho() != null && Integer.parseInt(despacho.getNumeroDespacho().trim()) == numDespacho){
//
//                List<DetalleDespacho> detalles = despacho.getDetalles();
//
//                if(detalles!=null){
//                    tvConfirmarDespacho.setItems(FXCollections.observableArrayList(detalles));
//                }else{
//                    tvConfirmarDespacho.getItems().clear();
//                }
//
//                return;
//            }
//        }
//        tvConfirmarDespacho.getItems().clear();
//    }

@FXML
public void confirmarPedido(ActionEvent actionEvent) {
    try {
        int numeroDespacho = obtenerNumeroDespachoSeleccionado();
        despachoRepository.confirmarDespacho(numeroDespacho);

        // exp: Notificación uniforme al confirmar correctamente un despacho.
        Alertas.exito("Despacho " + numeroDespacho + " confirmado correctamente.");
        cerrarVentana();

    } catch (DespachoInvalidoException | StockInsuficienteException
             | ProductoNoEncontradoException e) {
        // exp: Reglas de negocio incumplidas (stock, producto, despacho); se avisan como advertencia.
        Alertas.advertencia(e.getMessage());

    } catch (SQLException e) {
        e.printStackTrace();
        // exp: Fallo de base de datos al confirmar; se muestra como error.
        Alertas.error("Ocurrió un error al confirmar el despacho en la base de datos.");
    }
}
    @FXML
    public void cancelarPedido(ActionEvent actionEvent) {
        try {
            //se cambia el estado a cancelado si es q está pendiente
            int numeroDespacho = obtenerNumeroDespachoSeleccionado();
            despachoRepository.cancelarDespacho(numeroDespacho);

            // exp: Notificación uniforme al cancelar correctamente un despacho.
            Alertas.exito("Despacho " + numeroDespacho + " cancelado correctamente.");
            cerrarVentana();

        } catch (DespachoInvalidoException e) {
            // exp: No se puede cancelar según las reglas de negocio; se avisa como advertencia.
            Alertas.advertencia(e.getMessage());

        } catch (SQLException e) {
            //aviso de q no se pudo
            e.printStackTrace();
            // exp: Fallo de base de datos al cancelar; se muestra como error.
            Alertas.error("Ocurrió un error al cancelar el despacho en la base de datos.");
        }
    }

    // exp: lee el número desde el Despacho seleccionado.
    private int obtenerNumeroDespachoSeleccionado() throws DespachoInvalidoException {
        Despacho despacho = cbBusquedaNumeroDespacho.getValue();

        if (despacho == null || despacho.getNumeroDespacho() == null
                || despacho.getNumeroDespacho().isBlank()) {
            throw new DespachoInvalidoException("Selecciona un despacho.");
        }

        try {
            return Integer.parseInt(despacho.getNumeroDespacho().trim());
        } catch (NumberFormatException e) {
            throw new DespachoInvalidoException(
                    "El número de despacho seleccionado no es válido.");
        }
    }

    @FXML
    public void busquedaNumeroDespacho() {
        try {
            List<Despacho> listaDespachos = despachoRepository.mostrarTodosDespachos();
            List<Despacho> despachosValidos = new ArrayList<>();

            for (Despacho despacho : listaDespachos) {
                if (despacho.getNumeroDespacho() != null && !despacho.getNumeroDespacho().isBlank()) {
                    despachosValidos.add(despacho);
                }
            }
            cbBusquedaNumeroDespacho.setItems(FXCollections.observableArrayList(despachosValidos));
        } catch (RuntimeException e) {
            // exp: avisa si la BD falla al cargar los despachos.
            Alertas.error("No se pudieron cargar los despachos.");
            cbBusquedaNumeroDespacho.setItems(FXCollections.observableArrayList());
        }
    }

    // exp: arma el texto visible del despacho con número y cliente.
    private String textoDespacho(Despacho despacho) {
        String numero = despacho.getNumeroDespacho() != null
                ? despacho.getNumeroDespacho()
                : "?";
        String cliente = (despacho.getCliente() != null
                && despacho.getCliente().getNombre() != null)
                ? despacho.getCliente().getNombre()
                : "";
        return "N° " + numero + " - " + cliente;
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) tvConfirmarDespacho.getScene().getWindow();
        stage.close();
    }
}
