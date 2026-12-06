package divas.pruebaexamen.controller;

import divas.pruebaexamen.util.Alertas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;

public class MenuPrincipalController {

    @FXML
    private BorderPane layoutPrincipal;
    @FXML
    private ScrollPane vistaInicio;

    // exp: Carga Inicio en el centro y conserva visible el menú lateral.
    @FXML
    private void mostrarInicio() {
        layoutPrincipal.setCenter(vistaInicio);
    }

    // exp: Muestra el catálogo de productos en el área central.
    @FXML
    private void mostrarProductos() {
        mostrarVistaCentral("productos.fxml", "Productos");
    }

    // exp: Muestra las existencias y acciones de producción en el área central.
    @FXML
    private void mostrarInventario() {
        mostrarVistaCentral("consultar-inventario.fxml", "Inventario");
    }

    // exp: Muestra el historial de despachos dentro del dashboard.
    @FXML
    private void mostrarDespachos() {
        mostrarVistaCentral("historial-despachos.fxml", "Despachos");
    }

    // exp: Muestra el listado y las acciones para administrar clientes.
    @FXML
    private void mostrarClientes() {
        mostrarVistaCentral("clientes.fxml", "Clientes");
    }

    // exp: Carga la vista solicitada en el centro y notifica si falla su lectura.
    private void mostrarVistaCentral(String archivo, String nombreVista) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/" + archivo));
            Parent vista = loader.load();
            layoutPrincipal.setCenter(vista);
        } catch (IOException e) {
            Alertas.errorVista(nombreVista, e);
        }
    }

    @FXML
    private void abrirRegistrarProducto(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/producto-nuevo.fxml"));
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
            // Abre el catálogo para consultar y administrar productos.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/productos.fxml"));
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Productos");
            nuevaVentana.setScene(new Scene(root));
            nuevaVentana.show();

        } catch (Exception e) {
            // exp: avisa al usuario si la vista no se puede abrir.
            Alertas.errorVista("Productos", e);
        }
    }

    @FXML
    private void registrarProduccion(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/registrar-produccion.fxml"));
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
            // Abre la vista enfocada en las existencias disponibles.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/consultar-inventario.fxml"));
            Parent root = loader.load();

            Stage nuevaVentana = new Stage();
            nuevaVentana.setTitle("Inventario");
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
                    getClass().getResource("/divas/pruebaexamen/view/cliente-nuevo.fxml"));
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
                    getClass().getResource("/divas/pruebaexamen/view/crear-despacho.fxml"));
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
                    getClass().getResource("/divas/pruebaexamen/view/agregar-producto-despacho.fxml"));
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
                    getClass().getResource("/divas/pruebaexamen/view/confirmar-despacho.fxml"));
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
            // Abre los despachos registrados y sus estados.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/historial-despachos.fxml"));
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
                    getClass().getResource("/divas/pruebaexamen/view/consultar-despacho.fxml"));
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
    private void salir(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    private void cancelar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

}
