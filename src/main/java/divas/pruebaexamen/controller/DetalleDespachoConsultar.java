package divas.pruebaexamen.controller;

import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.model.Despacho;
import divas.pruebaexamen.service.DespachoService;
import divas.pruebaexamen.util.Alertas;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import divas.pruebaexamen.model.DetalleDespacho;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

public class DetalleDespachoConsultar {

    @FXML
    ComboBox<String> cbNumeroDespacho;

    private final DespachoService despachoService = new DespachoService();
    private List<Despacho> listaDespachos;

    @FXML
    public void initialize(){

        mostrarNumeroDespacho();

    }

    public void mostrarNumeroDespacho(){
        try {
            listaDespachos = despachoService.listarDespachos();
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
            Alertas.validacion("Selecciona un número de despacho.");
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
            Alertas.advertencia("No se encontró el despacho.");
            return;
        }

        try {
            int numero = Integer.parseInt(numeroSeleccionado);
            List<DetalleDespacho> detalles = despachoService.listarDetalles(numero);

            for (DetalleDespacho detalle : detalles) {
                if (detalle.getProducto() == null) {
                    Alertas.error("No se pudo cargar uno de los productos del despacho.");
                    return;
                }
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/mostrar-despacho.fxml")
            );
            Parent vista = loader.load();

            DetalleDespachoMuestraUnicoController controlador = loader.getController();
            controlador.mostrarDespacho(seleccionado, detalles);

            Stage ventana = new Stage();
            ventana.initOwner(cbNumeroDespacho.getScene().getWindow());
            ventana.setTitle("Detalle del despacho " + numeroSeleccionado);
            ventana.setScene(new Scene(vista));
            ventana.show();

        } catch (IOException | RuntimeException | DespachoInvalidoException e) {
            e.printStackTrace();
            Alertas.error("No se pudo mostrar el detalle del despacho.");
        }
    }
}
