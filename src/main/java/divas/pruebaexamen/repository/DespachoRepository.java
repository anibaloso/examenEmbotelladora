package divas.pruebaexamen.repository;

import com.mysql.cj.xdevapi.Client;
import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.modelo.*;
import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.exception.StockInsuficienteException;

import java.util.LinkedHashMap;
import java.util.Map;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

public class DespachoRepository {
    // Repositorios auxiliares: se usan para resolver datos relacionados,
    // por ejemplo buscar el Cliente completo a partir del rut_cliente del despacho.
    ClienteRepository clienteRepository= new ClienteRepository();
    ProductoRepository productoRepository= new ProductoRepository();
    List<Despacho> listaDespachos;
    List<DetalleDespacho> listaDetalleDespacho= new ArrayList<>();

    // Obtiene todos los despachos desde la tabla 'despacho' en MySQL.
    // Por cada fila crea un objeto Despacho mediante mapearDespacho().
    // Usa try-with-resources para cerrar Connection, PreparedStatement y ResultSet automáticamente.
    public List<Despacho> mostrarTodosDespachos(){
        listaDespachos=new ArrayList<>();

        String sql="SELECT * FROM despacho";

        try(
                // Ejecuta la consulta y recorre cada registro retornado por la BD.
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                ){
            while(rs.next()){
                Despacho despacho = mapearDespacho(rs);
                if(despacho!=null){
                    listaDespachos.add(despacho);
                }
            }

        } catch (SQLException e) {
            // exp: propaga el error para que la vista avise en vez de mostrar lista vacía.
            throw new RuntimeException("No se pudieron consultar los despachos.", e);
        }


        return listaDespachos;
    }
//
//    private List<DetalleDespacho> retenerDetallesDespacho(){
//
//        return listaDetalleDespacho;
//    }

    private void validarPendienteParaAgregarProducto(Connection con, int numeroDespacho)
            throws SQLException, DespachoInvalidoException {

        String sql = "SELECT estado FROM despacho WHERE num_despacho = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numeroDespacho);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DespachoInvalidoException(
                            "El despacho N.º " + numeroDespacho + " no existe.");
                }

                String estado = rs.getString("estado");

                if (estado == null || !"PENDIENTE".equalsIgnoreCase(estado.trim())) {
                    throw new DespachoInvalidoException(
                            "Solo se pueden agregar productos a despachos pendientes.");
                }
            }
        }
    }

    public void agregarDetalleDespacho(Despacho despacho, DetalleDespacho detalle)
            throws DespachoInvalidoException {

        String sql = "INSERT INTO detalle_despacho "
                + "(producto_codigo, cantidad, precio_unitario, fk_num_despacho) "
                + "VALUES (?, ?, ?, ?)";

        boolean esNuevo = despacho.getNumeroDespacho() == null;

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                int numero;
                if (esNuevo) {
                    numero = insertarDespacho(con, despacho);
                } else {
                    numero = Integer.parseInt(despacho.getNumeroDespacho());
                    validarPendienteParaAgregarProducto(con, numero);
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, detalle.getProducto().getCodigo());
                    ps.setInt(2, detalle.getCantidad());
                    ps.setDouble(3, detalle.getPrecio());
                    ps.setInt(4, numero);
                    ps.executeUpdate();
                }

                actualizarResumenDetalles(con, numero);
                con.commit();

                if (esNuevo) {
                    despacho.setNumeroDespacho(String.valueOf(numero));
                }
            } catch (SQLException | DespachoInvalidoException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo guardar el producto del despacho.", e);
        }
    }

    // exp: Reconstruye el texto de la columna detalles para que el historial muestre un resumen real.
    private void actualizarResumenDetalles(Connection con, int numDespacho) throws SQLException {
        String sqlDetalles = "SELECT p.nombre, d.cantidad " +
                "FROM detalle_despacho d " +
                "JOIN producto p ON p.codigo = d.producto_codigo " +
                "WHERE d.fk_num_despacho = ? " +
                "ORDER BY d.id_detalle_despacho";

        StringBuilder resumen = new StringBuilder();

        try (PreparedStatement ps = con.prepareStatement(sqlDetalles)) {
            ps.setInt(1, numDespacho);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (resumen.length() > 0) {
                        resumen.append(", ");
                    }
                    resumen.append(rs.getString("nombre"))
                            .append(" x")
                            .append(rs.getInt("cantidad"));
                }
            }
        }

        String texto = resumen.toString();
        if (texto.length() > 200) {
            texto = texto.substring(0, 200);
        }

        String sqlUpdate = "UPDATE despacho SET detalles = ? WHERE num_despacho = ?";

        try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
            ps.setString(1, texto);
            ps.setInt(2, numDespacho);
            ps.executeUpdate();
        }
    }

//Agregar despacho

    private int insertarDespacho(Connection con, Despacho despacho) throws SQLException {
        String sql = "INSERT INTO despacho (fecha, rut_cliente, detalles, estado) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, new java.sql.Date(despacho.getFecha().getTime()));
            ps.setString(2, despacho.getCliente().getRut());
            ps.setString(3, "");
            ps.setString(4, despacho.getEstado().name());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
                throw new SQLException("MySQL no devolvió el número del despacho.");
            }
        }
    }

    // Convierte una fila del ResultSet en un objeto Despacho.

    // Lee columnas de la BD, convierte el estado a enum y busca el cliente asociado por RUT.
    private Despacho mapearDespacho(ResultSet rs) throws SQLException {
        String num_despacho=rs.getString("num_despacho");
        Date fecha=rs.getDate("fecha");
        String rut_cliente=rs.getString("rut_cliente");
        String estadoTexto=rs.getString("estado");

        // exp: convierte el texto de la BD al enum, con PENDIENTE como respaldo.
        EstadoDespacho estadoDespacho = EstadoDespacho.PENDIENTE;
        if (estadoTexto != null && !estadoTexto.isBlank()) {
            try {
                estadoDespacho = EstadoDespacho.valueOf(
                        estadoTexto.trim().toUpperCase().replace(" ", "_")
                );
            } catch (IllegalArgumentException e) {
                System.err.println("Estado de despacho desconocido: " + estadoTexto);
                estadoDespacho = EstadoDespacho.PENDIENTE;
            }
        }

        Cliente cliente=buscarClientePorRut(rut_cliente);

        return new Despacho(num_despacho,fecha,cliente,estadoDespacho);
    }

    private Cliente buscarClientePorRut(String rutCliente) {
        if(rutCliente ==null || rutCliente.isBlank()){
            return null;
        }
        for(Cliente cliente : clienteRepository.obtenerTodos()){
            if(cliente.getRut()!=null && cliente.getRut().equalsIgnoreCase(rutCliente.trim())){
                return cliente;
            }
        }
        return null;
    }


    // -----------------------------revisar-----------------------------

    public List<DetalleDespacho> obtenerPorNumeroDespacho(int numDespacho) {
        List<DetalleDespacho> lista = new ArrayList<>();
        // Ajusta los nombres de columnas ("num_despacho", "codigo_producto", "cantidad", etc.) a tu tabla detalle
        String sql = "SELECT producto_codigo, cantidad, precio_unitario FROM detalle_despacho WHERE fk_num_despacho = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, numDespacho);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String codigoProd = rs.getString("producto_codigo");
                    int cantidad = rs.getInt("cantidad");
                    double precioUnitario = rs.getDouble("precio_unitario");

                    Producto producto = productoRepository.buscarProductoPorCodigo(codigoProd); // o productoRepository.buscarPorCodigo(codigoProd)
                    DetalleDespacho detalle = new DetalleDespacho(producto, cantidad, precioUnitario);
                    lista.add(detalle);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al consultar despachos.", e);
        }

        return lista;
    }

    public void confirmarDespacho(int numeroDespacho)
            throws SQLException, DespachoInvalidoException,
            StockInsuficienteException, ProductoNoEncontradoException {

        String sqlEstado =
                "SELECT estado FROM despacho "
                        + "WHERE num_despacho = ? FOR UPDATE";

        String sqlDetalles =
                "SELECT d.producto_codigo, d.cantidad, p.codigo AS codigo_encontrado, p.stock "
                        + "FROM detalle_despacho d "
                        + "LEFT JOIN producto p ON p.codigo = d.producto_codigo "
                        + "WHERE d.fk_num_despacho = ? FOR UPDATE";

        String sqlDescontar =
                "UPDATE producto SET stock = stock - ? WHERE codigo = ?";

        String sqlConfirmar =
                "UPDATE despacho SET estado = ? WHERE num_despacho = ?";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                //despacho existe y esté pendiente
                try (PreparedStatement ps = con.prepareStatement(sqlEstado)) {
                    ps.setInt(1, numeroDespacho);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DespachoInvalidoException(
                                    "El despacho " + numeroDespacho + " no existe.");
                        }

                        String estado = rs.getString("estado");
                        if (estado == null || !"PENDIENTE".equalsIgnoreCase(estado.trim())) {
                            throw new DespachoInvalidoException(
                                    "Solo se pueden confirmar despachos pendientes.");
                        }
                    }
                }

                // leer y sumar cantidades por producto.
                Map<String, Long> cantidadesPorProducto = new LinkedHashMap<>();
                Map<String, Integer> stockPorProducto = new LinkedHashMap<>();

                try (PreparedStatement ps = con.prepareStatement(sqlDetalles)) {
                    ps.setInt(1, numeroDespacho);

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String codigo = rs.getString("codigo_encontrado");
                            int cantidad = rs.getInt("cantidad");

                            if (codigo == null) {
                                throw new ProductoNoEncontradoException(
                                        "No se encontró el producto "
                                                + rs.getString("producto_codigo") + ".");
                            }

                            if (cantidad <= 0) {
                                throw new DespachoInvalidoException(
                                        "La cantidad de " + codigo + " debe ser mayor que cero.");
                            }

                            cantidadesPorProducto.merge(codigo, (long) cantidad, Long::sum);
                            stockPorProducto.put(codigo, rs.getInt("stock"));
                        }
                    }
                }

                if (cantidadesPorProducto.isEmpty()) {
                    throw new DespachoInvalidoException(
                            "El despacho debe contener al menos un producto.");
                }

                // validar stock
                for (var detalle : cantidadesPorProducto.entrySet()) {
                    String codigo = detalle.getKey();
                    long solicitado = detalle.getValue();
                    int disponible = stockPorProducto.get(codigo);

                    if (solicitado > disponible) {
                        throw new StockInsuficienteException(codigo, solicitado, disponible);
                    }
                }

                // descontar stock
                try (PreparedStatement ps = con.prepareStatement(sqlDescontar)) {
                    for (var detalle : cantidadesPorProducto.entrySet()) {
                        ps.setLong(1, detalle.getValue());
                        ps.setString(2, detalle.getKey());
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(sqlConfirmar)) {
                    ps.setString(1, EstadoDespacho.CONFIRMADO.name());
                    ps.setInt(2, numeroDespacho);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | DespachoInvalidoException
                     | StockInsuficienteException | ProductoNoEncontradoException e) {
                try {
                    con.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                 throw e;
            }
        }
    }

    public void cancelarDespacho(int numeroDespacho)
            throws SQLException, DespachoInvalidoException {

        //cambia el estado solo si el despacho seleccionado está pendiente
        String sql = "UPDATE despacho SET estado = ? "
                + "WHERE num_despacho = ? AND estado = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, EstadoDespacho.CANCELADO.name()); // Nuevo estado
            ps.setInt(2, numeroDespacho);                     // Despacho seleccionado
            ps.setString(3, EstadoDespacho.PENDIENTE.name()); // Estado requerido

            int filasActualizadas = ps.executeUpdate();

            if (filasActualizadas == 0) {
                throw new DespachoInvalidoException(
                        "Solo se puede cancelar un despacho existente que esté pendiente.");
            }
        }
    }

    public int consultarNumeroDespacho(){
        String sql="SELECT COUNT(*) + 1 AS siguiente_despacho FROM despacho ";

        try(
                Connection con= ConexionBD.getConnection();
                PreparedStatement ps=con.prepareStatement(sql);
                ResultSet rs=ps.executeQuery();
                ){
            if(rs.next()){
                return rs.getInt("siguiente_despacho");
            }
        }catch (SQLException e){
            throw new RuntimeException(e.getMessage());
        }
        return 0;
    }

}
