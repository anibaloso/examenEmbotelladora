package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.repository.DespachoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class DetalleDespachoMuestraUnicoController {

    @FXML private Label lblNumDespacho;
    @FXML private Label lblFechaDespacho;
    @FXML private Label lblNombreClienteDespacho;
    @FXML private Label lblEstadoDespacho;

    @FXML private TableView<Despacho> tvMuestraDespacho;

    @FXML private TableColumn<Despacho,String> colCodigo;
    @FXML private TableColumn<Despacho,String> colNombre;
    @FXML private TableColumn<Despacho,String> colCantidad;
    @FXML private TableColumn<Despacho,String> colValor;

    DespachoRepository despachoRepository= new DespachoRepository();

    @FXML
    public void initialize(){
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("stock"));
        mostrarTabla();
    }

    private void mostrarTabla() {
        tvMuestraDespacho.setItems(FXCollections.observableArrayList(despachoRepository.mostrarTodosDespachos()));
    }

    @FXML
    private void obtenerPorNumeroDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/mostrar-despacho.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Crear nuevo Despachocre");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
