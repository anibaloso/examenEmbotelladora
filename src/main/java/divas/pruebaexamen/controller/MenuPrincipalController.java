package divas.pruebaexamen.controller;

import divas.pruebaexamen.util.Alertas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MenuPrincipalController {


    @FXML
    private void abrirRegistrarProducto(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/producto-nuevo.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Agregar Producto");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();
        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Agregar Producto", e);
        }
    }

    @FXML
    private void abrirMostrarProducto(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/consultar-inventario.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Mostrar Producto");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Mostrar Producto", e);
        }
    }

    @FXML
    private void registrarProduccion(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/registrar-produccion.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Registrar nueva Produccion");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Registrar nueva Produccion", e);
        }
    }

    @FXML
    private void consultarInventario(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/historial-despachos.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Consultar inventario");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Consultar Inventario", e);
        }
    }

    @FXML
    private void agregarCliente(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/cliente-nuevo.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Cliente nuevo");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Cliente nuevo", e);
        }
    }

    @FXML
    private void crearDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/crear-despacho.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Crear despacho");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Crear despacho", e);
        }
    }

    @FXML
    private void agregarProductoDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/agregar-producto-despacho.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Agregar productos a un despacho");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Agregar productos a despacho", e);
        }
    }


    @FXML
    private void confirmarDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/confirmar-despacho.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Confirmar despacho");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Confirmar despacho", e);
        }
    }


    @FXML
    private void consultarHistorialDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/muestra-productos.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Historial de despachos");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Historial Despacho", e);
        }
    }

    @FXML
    private void consultarDetalleDespacho(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/consultar-despacho.fxml")
            );
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Consultar detalle de un despacho");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Detalle Despacho", e);
        }
    }

    @FXML
    private void salir(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    private void cancelar(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }


}
