package divas.pruebaexamen.controller;

import divas.pruebaexamen.modelo.Cliente;
import divas.pruebaexamen.modelo.Despacho;
import divas.pruebaexamen.repository.ClienteRepository;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CrearDespachoController {

    @FXML private ComboBox<String> cbNombreClientes;
    @FXML private Label lblFechaActual;
    @FXML private Label lblNumeroDespacho;

    private LocalDate fechaDespacho;


    ClienteRepository clienteRepository = new ClienteRepository();
    DespachoRepository despachoRepository = new DespachoRepository();
    ProductoRepository productoRepository = new ProductoRepository();

    @FXML
    public void initialize(){
        cargarNumeroDespacho();
        cargarNombreClientes();
        mostrarFecha();
    }

    private void cargarNumeroDespacho(){
        List<Despacho> listaDespachos= despachoRepository.mostrarTodosDespachos();
        int numerodesp= listaDespachos.size() +1;
        lblNumeroDespacho.setText(String.valueOf(numerodesp));

    }

    private void mostrarFecha(){
        fechaDespacho=LocalDate.now();
        DateTimeFormatter formato= DateTimeFormatter.ofPattern("dd/MM/yyyy");
        lblFechaActual.setText(fechaDespacho.format(formato));
    }


    private void cargarNombreClientes(){
        List<Cliente> clientes= clienteRepository.obtenerTodos();
        List<String> nombres=new ArrayList<>();
        for(Cliente cliente : clientes){
            if(cliente.getNombre()!=null){
                nombres.add(cliente.getNombre());
            }
        }
        cbNombreClientes.setItems(FXCollections.observableArrayList(nombres));
    }


    @FXML
    private void agregarProductoDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/agregar-producto-despacho.fxml")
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
