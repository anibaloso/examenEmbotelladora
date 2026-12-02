package divas.pruebaexamen.repository;

import com.mysql.cj.xdevapi.Client;
import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.modelo.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
            e.printStackTrace();
        }


        return listaDespachos;
    }
//
//    private List<DetalleDespacho> retenerDetallesDespacho(){
//
//        return listaDetalleDespacho;
//    }

    public void agregarProductoNuevoDespacho(){
        listaDetalleDespacho= new ArrayList<>();
        String sql="INSERT INTO detalle_despacho  ";

    }


    public void agregarDespacho(Despacho despacho) {
        String sql = "INSERT INTO despacho (num_despacho,fecha,rut_cliente,estado) " +
                "VALUES (?,CURRENT_DATE(),?,?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, despacho.getNumeroDespacho());
            ps.setString(2, despacho.getCliente().getRut());
            ps.setString(3, despacho.getTipoEstadoDespacho().getEstado().name());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo guardar el despacho.", e);
        }
    }

    // Convierte una fila del ResultSet en un objeto Despacho.
    // Lee columnas de la BD, convierte el estado a enum y busca el cliente asociado por RUT.
    private Despacho mapearDespacho(ResultSet rs) throws SQLException {
        String num_despacho=rs.getString("num_despacho");
        Date fecha=rs.getDate("fecha");
        String rut_cliente=rs.getString("rut_cliente");
        String estadoTexto=rs.getString("estado");

        TipoEstadoDespacho tipoEstadoDespacho = TipoEstadoDespacho.PENDIENTE;
        if (estadoTexto != null && !estadoTexto.isBlank()) {
            try {
                tipoEstadoDespacho = TipoEstadoDespacho.valueOf(
                        estadoTexto.trim().toUpperCase().replace(" ", "_")
                );
            } catch (IllegalArgumentException e) {
                System.err.println("Estado de despacho desconocido: " + estadoTexto);
                tipoEstadoDespacho = TipoEstadoDespacho.PENDIENTE; // o definir DESCONOCIDO
            }
        }

        EstadoDespacho estadoDespacho= new EstadoDespacho();
        estadoDespacho.setEstado(tipoEstadoDespacho);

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

    public List<DetalleDespacho> obtenerPorNumeroDespacho(String numDespacho) {
        List<DetalleDespacho> lista = new ArrayList<>();
        // Ajusta los nombres de columnas ("num_despacho", "codigo_producto", "cantidad", etc.) a tu tabla detalle
        String sql = "SELECT producto_codigo, cantidad, precio_unitario FROM detalle_despacho WHERE despacho_codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numDespacho);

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

}
