package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.modelo.DetalleDespacho;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.util.List;

public class DetalleDespachoMuestraUnicoController {

    @FXML private Label lblNumDespacho;
    @FXML private Label lblNombreClienteDespacho;
    @FXML private Label lblFechaDespacho;
    @FXML private Label lblEstadoDespacho;

    @FXML private TableView<DetalleDespacho> tvMuestraDespacho;
    @FXML private TableColumn<DetalleDespacho, String> colCodigo;
    @FXML private TableColumn<DetalleDespacho, String> colNombre;
    @FXML private TableColumn<DetalleDespacho, Integer> colCantidad;
    @FXML private TableColumn<DetalleDespacho, Double> colValor;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProducto().getCodigo()));

        colNombre.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getProducto().getNombre()));

        colCantidad.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().getCantidad()));

        colValor.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().calcularSubtotal()));
    }

    public void mostrarDespacho(Despacho despacho, List<DetalleDespacho> detalles) {
        String nombreCliente = "Sin datos";
        if (despacho.getCliente() != null) {
            nombreCliente = despacho.getCliente().getNombre();
        }

        lblNumDespacho.setText("Despacho N° " + despacho.getNumeroDespacho());
        lblNombreClienteDespacho.setText("Cliente: " + nombreCliente);
        lblFechaDespacho.setText("Fecha: " + despacho.getFecha());
        lblEstadoDespacho.setText("Estado: " + despacho.getTipoEstadoDespacho().getEstado());

        tvMuestraDespacho.getItems().setAll(detalles);
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) tvMuestraDespacho.getScene().getWindow();
        ventana.close();
    }
}