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

public class DetalleDespachoConsultar {

    @FXML
    ComboBox<String> cbNumeroDespacho;

    DespachoRepository despachoRepository= new DespachoRepository();

    @FXML
    public void initialize(){

        mostrarNumeroDespacho();

    }

    public void mostrarNumeroDespacho(){
        List<Despacho> listaDespachos = despachoRepository.mostrarTodosDespachos();
        List<String> numerosDespachos = new ArrayList<>();
        for(Despacho despacho : listaDespachos){
            if (despacho.getNumeroDespacho()!=null){
                numerosDespachos.add(despacho.getNumeroDespacho());
            }
        }
        cbNumeroDespacho.setItems(FXCollections.observableArrayList(numerosDespachos));
    }

//    public void



    @FXML
    private void buscarNumeroDespacho(int numero){
        int numeroDespacho=Integer.parseInt(cbNumeroDespacho.getValue());

    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    public void obtenerPorNumeroDespacho(ActionEvent actionEvent) {
        int numeroDespacho=Integer.parseInt(cbNumeroDespacho.getValue());

    }


}
