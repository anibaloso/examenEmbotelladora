package divas.pruebaexamen.service;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.exception.StockInsuficienteException;
import divas.pruebaexamen.model.BebidaCarbonatada;
import divas.pruebaexamen.model.Cliente;
import divas.pruebaexamen.model.Despacho;
import divas.pruebaexamen.model.DetalleDespacho;
import divas.pruebaexamen.model.EstadoDespacho;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.repository.DespachoRepository;
import divas.pruebaexamen.repository.ProductoRepository;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CasoNegocioMySqlIntegrationTest {

    private static final String TEST_DATABASE = "embotelladora_test";
    private static final String SERVER_URL_PROPERTY = "embotelladora.test.server-url";
    private static final String TEST_USER_PROPERTY = "embotelladora.test.user";
    private static final String TEST_PASSWORD_PROPERTY = "embotelladora.test.password";

    private static String originalUrl;
    private static String originalUser;
    private static String originalPassword;
    private static boolean javaFxStarted;

    private final ProductoRepository productoRepository = new ProductoRepository();
    private final ProductoService productoService = new ProductoService(productoRepository);
    private final InventarioService inventarioService = new InventarioService(productoRepository);
    private final ClienteService clienteService = new ClienteService();
    private final DespachoService despachoService = new DespachoService();

    @BeforeAll
    static void prepararBaseDeDatosDePrueba() throws SQLException {
        originalUrl = System.getProperty(ConexionBD.URL_PROPERTY);
        originalUser = System.getProperty(ConexionBD.USER_PROPERTY);
        originalPassword = System.getProperty(ConexionBD.PASS_PROPERTY);

        String serverUrl = System.getProperty(
                SERVER_URL_PROPERTY,
                "jdbc:mysql://localhost:3306/"
        );
        if (!serverUrl.endsWith("/")) {
            serverUrl += "/";
        }

        String user = System.getProperty(TEST_USER_PROPERTY, ConexionBD.USER);
        String password = System.getProperty(TEST_PASSWORD_PROPERTY, ConexionBD.PASS);

        try (Connection connection = DriverManager.getConnection(serverUrl, user, password);
             Statement statement = connection.createStatement()) {
            statement.execute(
                    "CREATE DATABASE IF NOT EXISTS " + TEST_DATABASE
                            + " CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci"
            );
        }

        System.setProperty(ConexionBD.URL_PROPERTY, serverUrl + TEST_DATABASE);
        System.setProperty(ConexionBD.USER_PROPERTY, user);
        System.setProperty(ConexionBD.PASS_PROPERTY, password);
        crearEsquema();
    }

    @AfterAll
    static void restaurarConfiguracionDeConexion() {
        restaurarPropiedad(ConexionBD.URL_PROPERTY, originalUrl);
        restaurarPropiedad(ConexionBD.USER_PROPERTY, originalUser);
        restaurarPropiedad(ConexionBD.PASS_PROPERTY, originalPassword);
        if (javaFxStarted) {
            Platform.exit();
        }
    }

    @BeforeEach
    void limpiarDatos() throws SQLException {
        try (Connection connection = ConexionBD.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM detalle_despacho");
            statement.executeUpdate("DELETE FROM despacho");
            statement.executeUpdate("DELETE FROM producto");
            statement.executeUpdate("DELETE FROM cliente");
            statement.execute("ALTER TABLE detalle_despacho AUTO_INCREMENT = 1");
            statement.execute("ALTER TABLE despacho AUTO_INCREMENT = 1");
        }
    }

    @Test
    void registraProductoYRecuperaSusDatos() throws Exception {
        productoService.registrar(producto("P001", "Bebida de prueba", 1250.0, 20));

        Producto recuperado = new ProductoRepository().buscarPorCodigo("P001");

        assertInstanceOf(BebidaCarbonatada.class, recuperado);
        assertEquals("Bebida de prueba", recuperado.getNombre());
        assertEquals(1250.0, recuperado.getPrecioUnitario());
        assertEquals(20, recuperado.getStock());
    }

    @Test
    void rechazaElRegistroDeUnCodigoDuplicado() throws Exception {
        productoService.registrar(producto("P001", "Bebida de prueba", 1250.0, 20));

        assertThrows(
                ProductoDuplicadoException.class,
                () -> productoService.registrar(producto("P001", "Otra bebida", 900.0, 10))
        );
    }

    @Test
    void rechazaPrecioStockYCantidadInvalidos() {
        assertThrows(
                IllegalArgumentException.class,
                () -> producto("P001", "Precio inválido", -1.0, 10)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> producto("P002", "Stock inválido", 100.0, -1)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new DetalleDespacho(producto("P003", "Cantidad inválida", 100.0, 10), 0, 100.0)
        );
    }

    @Test
    void registraYConsultaUnCliente() throws Exception {
        Cliente cliente = cliente("11.111.111-1");

        clienteService.registrar(cliente);

        assertEquals(cliente.getRut(), clienteService.listarClientes().get(0).getRut());
    }

    @Test
    void consultaInventarioYStockActual() throws Exception {
        productoService.registrar(producto("P001", "Bebida de prueba", 1250.0, 20));

        assertEquals(20, inventarioService.consultarStock("P001"));
        assertEquals(List.of("P001"), inventarioService.listarProductos()
                .stream().map(Producto::getCodigo).toList());
    }

    @Test
    void registraProduccionYActualizaElStock() throws Exception {
        productoService.registrar(producto("P001", "Bebida de prueba", 1250.0, 20));

        inventarioService.registrarProduccion("P001", 7);

        assertEquals(27, inventarioService.consultarStock("P001"));
    }

    @Test
    void actualizaProductoSinAlterarLasExistencias() throws Exception {
        productoService.registrar(producto("P001", "Nombre original", 1000.0, 20));
        Producto actualizado = producto("P001", "Nombre actualizado", 1500.0, 20);

        productoService.actualizar(actualizado);

        Producto recuperado = new ProductoRepository().buscarPorCodigo("P001");
        assertEquals("Nombre actualizado", recuperado.getNombre());
        assertEquals(1500.0, recuperado.getPrecioUnitario());
        assertEquals(20, recuperado.getStock());
    }

    @Test
    void permiteEliminarUnProductoSinDespachosAsociados() throws Exception {
        productoService.registrar(producto("P001", "Bebida de prueba", 1250.0, 20));

        productoService.eliminar("P001");

        assertTrue(new ProductoRepository().obtenerTodos().isEmpty());
    }

    @Test
    void conservaElProductoAlConsultarConUnRepositorioNuevo() throws Exception {
        productoService.registrar(producto("P001", "Persistente", 1250.0, 20));

        List<Producto> productosTrasReabrir = new ProductoRepository().obtenerTodos();

        assertEquals(1, productosTrasReabrir.size());
        assertEquals("P001", productosTrasReabrir.get(0).getCodigo());
    }

    @Test
    void despachoSinStockSuficienteNoDescuentaNingunProducto() throws Exception {
        Producto primero = producto("P001", "Primero", 1000.0, 20);
        Producto segundo = producto("P002", "Segundo", 800.0, 5);
        productoRepository.agregar(primero);
        productoRepository.agregar(segundo);
        Despacho despacho = despachoPendiente();
        despachoService.agregarDetalle(despacho, new DetalleDespacho(primero, 10, 1000.0));
        despachoService.agregarDetalle(despacho, new DetalleDespacho(segundo, 5, 800.0));
        productoRepository.descontarStock("P002", 1);

        assertThrows(
                StockInsuficienteException.class,
                () -> despachoService.confirmarDespacho(Integer.parseInt(despacho.getNumeroDespacho()))
        );

        assertEquals(20, productoRepository.consultarStock("P001"));
        assertEquals(4, productoRepository.consultarStock("P002"));
        assertEquals(EstadoDespacho.PENDIENTE, new DespachoRepository()
                .mostrarTodosDespachos().get(0).getEstado());
    }

    @Test
    void confirmaDespachoYDescuentaElStock() throws Exception {
        Producto producto = producto("P001", "Bebida de prueba", 1000.0, 20);
        productoRepository.agregar(producto);
        Despacho despacho = despachoPendiente();
        despachoService.agregarDetalle(despacho, new DetalleDespacho(producto, 4, 1000.0));

        despachoService.confirmarDespacho(Integer.parseInt(despacho.getNumeroDespacho()));

        assertEquals(16, productoRepository.consultarStock("P001"));
        assertEquals(EstadoDespacho.CONFIRMADO, new DespachoRepository()
                .mostrarTodosDespachos().get(0).getEstado());
    }

    @Test
    void conservaPrecioCalculadoEnDetalleAunqueLuegoCambieElPrecioDelProducto() throws Exception {
        Producto producto = new BebidaCarbonatada(
                "P001", "Carbonatada", "Bebida con recargo", 1000.0, 20, 500, 60.0, "Cola"
        );
        productoRepository.agregar(producto);
        Despacho despacho = despachoPendiente();

        despachoService.agregarDetalle(
                despacho,
                new DetalleDespacho(producto, 2, producto.getPrecioUnitario())
        );
        productoService.actualizar(new BebidaCarbonatada(
                "P001", "Carbonatada", "Bebida con recargo", 1500.0, 20, 500, 60.0, "Cola"
        ));

        DetalleDespacho detalleGuardado = despachoService
                .listarDetalles(Integer.parseInt(despacho.getNumeroDespacho()))
                .get(0);

        assertEquals(1200.0, detalleGuardado.getPrecio(), 0.001);
        assertEquals(2400.0, detalleGuardado.calcularSubtotal(), 0.001);
    }

    @Test
    void persisteYRecuperaFechaDespachoComoLocalDate() throws Exception {
        LocalDate fecha = LocalDate.of(2026, 12, 6);
        Producto producto = producto("P001", "Bebida de prueba", 1000.0, 20);
        productoRepository.agregar(producto);
        Cliente cliente = cliente("11.111.111-1");
        clienteService.registrar(cliente);
        Despacho despacho = new Despacho(null, fecha, cliente, EstadoDespacho.PENDIENTE);

        despachoService.agregarDetalle(despacho, new DetalleDespacho(producto, 1, 1000.0));

        assertEquals(fecha, despachoService.listarDespachos().get(0).getFecha());
    }

    @Test
    void cargaTodasLasVistasFxmlYNavegaPorLasSeccionesDelMenu() throws Exception {
        iniciarJavaFx();

        FutureTask<Void> prueba = new FutureTask<>(() -> {
            List<String> vistas = List.of(
                    "agregar-producto-despacho.fxml",
                    "cliente-nuevo.fxml",
                    "clientes.fxml",
                    "confirmar-despacho.fxml",
                    "consultar-despacho.fxml",
                    "consultar-inventario.fxml",
                    "crear-despacho.fxml",
                    "historial-despachos.fxml",
                    "mostrar-despacho.fxml",
                    "pantalla-principal.fxml",
                    "producto-nuevo.fxml",
                    "productos.fxml",
                    "registrar-produccion.fxml"
            );
            for (String nombreVista : vistas) {
                String ruta = "/divas/pruebaexamen/view/" + nombreVista;
                var recurso = getClass().getResource(ruta);
                assertNotNull(recurso, "No se encontró " + ruta);
                Parent vista = new FXMLLoader(recurso).load();
                assertNotNull(vista, "No se pudo cargar " + ruta);
                new Scene(vista);
                vista.applyCss();
                vista.layout();
                WritableImage captura = vista.snapshot(null, null);
                assertTrue(captura.getWidth() > 0 && captura.getHeight() > 0,
                        "La vista no se pudo renderizar: " + ruta);
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/divas/pruebaexamen/view/pantalla-principal.fxml")
            );
            BorderPane dashboard = loader.load();
            Node vistaInicio = dashboard.getCenter();
            Node vistaAnterior = vistaInicio;
            VBox menu = (VBox) dashboard.getLeft();

            for (String seccion : List.of("Productos", "Inventario", "Despachos", "Clientes")) {
                ButtonBase boton = menu.getChildren().stream()
                        .filter(ButtonBase.class::isInstance)
                        .map(ButtonBase.class::cast)
                        .filter(elemento -> seccion.equals(elemento.getText()))
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("No se encontró la sección " + seccion));
                boton.fire();
                assertNotNull(dashboard.getCenter(), "La sección " + seccion + " no cargó.");
                assertNotSame(vistaAnterior, dashboard.getCenter(),
                        "La sección " + seccion + " no cambió la vista central.");
                vistaAnterior = dashboard.getCenter();
            }

            ButtonBase inicio = menu.getChildren().stream()
                    .filter(ButtonBase.class::isInstance)
                    .map(ButtonBase.class::cast)
                    .filter(elemento -> "Inicio".equals(elemento.getText()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("No se encontró la sección Inicio"));
            inicio.fire();
            assertSame(vistaInicio, dashboard.getCenter());
            return null;
        });

        Platform.runLater(prueba);
        prueba.get(60, TimeUnit.SECONDS);
    }

    private static void crearEsquema() throws SQLException {
        try (Connection connection = ConexionBD.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS detalle_despacho");
            statement.execute("DROP TABLE IF EXISTS despacho");
            statement.execute("DROP TABLE IF EXISTS producto");
            statement.execute("DROP TABLE IF EXISTS cliente");
            statement.execute("""
                    CREATE TABLE cliente (
                        rut VARCHAR(15) NOT NULL PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL,
                        direccion VARCHAR(150) NOT NULL,
                        telefono VARCHAR(20) NOT NULL
                    ) ENGINE = InnoDB
                    """);
            statement.execute("""
                    CREATE TABLE producto (
                        codigo VARCHAR(15) NOT NULL PRIMARY KEY,
                        tipo_bebida ENUM('Carbonatada', 'Natural', 'Agua') NOT NULL,
                        nombre VARCHAR(100) NOT NULL,
                        precio_unitario DECIMAL(10,2) NOT NULL,
                        stock INT NOT NULL DEFAULT 0,
                        volumen_ml INT NOT NULL,
                        nivel_gasificacion DECIMAL(10,2) NULL,
                        sabor VARCHAR(50) NULL,
                        porcentaje_fruta DECIMAL(5,2) NULL,
                        contiene_conservantes BOOLEAN NULL,
                        tipo_agua VARCHAR(30) NULL,
                        origen VARCHAR(100) NULL,
                        CONSTRAINT chk_test_producto_precio CHECK (precio_unitario > 0),
                        CONSTRAINT chk_test_producto_stock CHECK (stock >= 0),
                        CONSTRAINT chk_test_producto_volumen CHECK (volumen_ml > 0)
                    ) ENGINE = InnoDB
                    """);
            statement.execute("""
                    CREATE TABLE despacho (
                        num_despacho INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                        fecha DATE NOT NULL,
                        rut_cliente VARCHAR(15) NOT NULL,
                        detalles VARCHAR(200) NOT NULL DEFAULT '',
                        estado ENUM('PENDIENTE', 'CONFIRMADO', 'CANCELADO')
                            NOT NULL DEFAULT 'PENDIENTE',
                        CONSTRAINT fk_test_despacho_cliente FOREIGN KEY (rut_cliente)
                            REFERENCES cliente(rut) ON UPDATE CASCADE ON DELETE RESTRICT
                    ) ENGINE = InnoDB
                    """);
            statement.execute("""
                    CREATE TABLE detalle_despacho (
                        id_detalle_despacho INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                        producto_codigo VARCHAR(15) NOT NULL,
                        cantidad INT NOT NULL,
                        precio_unitario DECIMAL(10,2) NOT NULL,
                        fk_num_despacho INT NOT NULL,
                        INDEX idx_test_detalle_numero (fk_num_despacho),
                        INDEX idx_test_detalle_producto (producto_codigo),
                        CONSTRAINT fk_test_detalle_despacho FOREIGN KEY (fk_num_despacho)
                            REFERENCES despacho(num_despacho) ON UPDATE CASCADE ON DELETE RESTRICT,
                        CONSTRAINT fk_test_detalle_producto FOREIGN KEY (producto_codigo)
                            REFERENCES producto(codigo) ON UPDATE CASCADE ON DELETE RESTRICT,
                        CONSTRAINT chk_test_detalle_cantidad CHECK (cantidad > 0),
                        CONSTRAINT chk_test_detalle_precio CHECK (precio_unitario > 0)
                    ) ENGINE = InnoDB
                    """);
        }
    }

    private static void restaurarPropiedad(String nombre, String valorOriginal) {
        if (valorOriginal == null) {
            System.clearProperty(nombre);
        } else {
            System.setProperty(nombre, valorOriginal);
        }
    }

    private static void iniciarJavaFx() throws InterruptedException {
        CountDownLatch iniciado = new CountDownLatch(1);
        Platform.startup(iniciado::countDown);
        javaFxStarted = true;
        if (!iniciado.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("JavaFX no se inició dentro del tiempo esperado.");
        }
    }

    private static Producto producto(String codigo, String nombre, double precio, int stock) {
        return new BebidaCarbonatada(
                codigo,
                "Carbonatada",
                nombre,
                precio,
                stock,
                500,
                3.0,
                "Cola"
        );
    }

    private Cliente cliente(String rut) {
        return new Cliente(rut, "Cliente de prueba", "Dirección de prueba", "999999999");
    }

    private Despacho despachoPendiente() throws SQLException {
        Cliente cliente = cliente("11.111.111-1");
        clienteService.registrar(cliente);
        return new Despacho(null, LocalDate.now(), cliente, EstadoDespacho.PENDIENTE);
    }
}
