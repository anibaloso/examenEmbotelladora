package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.repository.DespachoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class ConsultarDespachoController {

    @FXML private ComboBox<Integer> cbNumeroDespacho;

    DespachoRepository despachoRepository= new DespachoRepository();

    @FXML
    public void initialize(){

        buscarNumeroDespacho();
    }

    public void buscarNumeroDespacho() {
        List<Despacho> listaDespacho= despachoRepository.mostrarTodosDespachos();
        List<Integer> numeroDespachos=new ArrayList<>();
        for (Despacho despacho:listaDespacho){
            if(despacho.getNumeroDespacho()!=null && !despacho.getNumeroDespacho().isBlank()){
                numeroDespachos.add(Integer.parseInt(despacho.getNumeroDespacho()));
            }
        }
        cbNumeroDespacho.setItems(FXCollections.observableArrayList(numeroDespachos));

    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
