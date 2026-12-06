package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.util.Alertas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import divas.pruebaexamen.modelo.DetalleDespacho;
import javafx.scene.control.Alert;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

public class DetalleDespachoConsultar {

    @FXML
    ComboBox<String> cbNumeroDespacho;

    DespachoRepository despachoRepository= new DespachoRepository();
    private List<Despacho> listaDespachos;

    @FXML
    public void initialize(){

        mostrarNumeroDespacho();

    }

    public void mostrarNumeroDespacho(){
        try {
            listaDespachos = despachoRepository.mostrarTodosDespachos();
            List<String> numerosDespachos = new ArrayList<>();
            for(Despacho despacho : listaDespachos){
                if (despacho.getNumeroDespacho()!=null){
                    numerosDespachos.add(despacho.getNumeroDespacho());
                }
            }
            cbNumeroDespacho.setItems(FXCollections.observableArrayList(numerosDespachos));
        } catch (RuntimeException e) {
            // exp: avisa si la BD falla al cargar los números de despacho.
            Alertas.error("No se pudieron cargar los despachos.");
            cbNumeroDespacho.setItems(FXCollections.observableArrayList());
        }
    }


    @FXML
    private void buscarNumeroDespacho(int numero){
        int numeroDespacho=Integer.parseInt(cbNumeroDespacho.getValue());

    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    private void obtenerPorNumeroDespacho(ActionEvent event) {
        String numeroSeleccionado = cbNumeroDespacho.getValue();

        if (numeroSeleccionado == null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setContentText("Selecciona un número de despacho.");
            alerta.showAndWait();
            return;
        }

        Despacho seleccionado = null;
        for (Despacho despacho : listaDespachos) {
            if (numeroSeleccionado.equals(despacho.getNumeroDespacho())) {
                seleccionado = despacho;
                break;
            }
        }

        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "No se encontró el despacho.").showAndWait();
            return;
        }

        try {
            int numero = Integer.parseInt(numeroSeleccionado);
            List<DetalleDespacho> detalles = despachoRepository.obtenerPorNumeroDespacho(numero);

            for (DetalleDespacho detalle : detalles) {
                if (detalle.getProducto() == null) {
                    new Alert(Alert.AlertType.ERROR,
                            "No se pudo cargar uno de los productos del despacho.").showAndWait();
                    return;
                }
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/mostrar-despacho.fxml")
            );
            Parent vista = loader.load();

            DetalleDespachoMuestraUnicoController controlador = loader.getController();
            controlador.mostrarDespacho(seleccionado, detalles);

            Stage ventana = new Stage();
            ventana.initOwner(cbNumeroDespacho.getScene().getWindow());
            ventana.setTitle("Detalle del despacho " + numeroSeleccionado);
            ventana.setScene(new Scene(vista));
            ventana.show();

        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "No se pudo mostrar el detalle del despacho.").showAndWait();
        }
    }
}
