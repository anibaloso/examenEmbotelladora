package divas.pruebaexamen.repository;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.modelo.AguaEmbotellada;
import divas.pruebaexamen.modelo.BebidaCarbonatada;
import divas.pruebaexamen.modelo.BebidaNatural;
import divas.pruebaexamen.modelo.Producto;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {
    List<Producto> listaProductos;

    public List<Producto> obtenerTodos(){
        listaProductos= new ArrayList<>();

        String sql="SELECT * FROM producto";

        try (
                Connection con= ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs= ps.executeQuery();
        ){
            while(rs.next()){
                Producto producto= mapearProducto(rs);
                if(producto!=null){
                    listaProductos.add(producto);
                }
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return listaProductos;
    }

    public void agregar(Producto producto) throws SQLException {
        String sql="INSERT INTO producto (codigo,tipo_bebida,nombre,precio_unitario,stock,volumen_ml,nivel_gasificacion,sabor,porcentaje_fruta,contiene_conservantes,tipo_agua,origen)"+
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

        try(
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps= con.prepareStatement(sql);
        ){
            ps.setString(1,producto.getCodigo());
            ps.setString(2, producto.getTipo_producto());
            ps.setString(3, producto.getNombre());
            ps.setDouble(4,producto.getPrecio_unitario());
            ps.setInt(5,producto.getStock());
            ps.setInt(6,producto.getVolumen_ml());
            if(producto instanceof BebidaCarbonatada bebidaCarbonatada){
                ps.setDouble(7,bebidaCarbonatada.getNivelGasificacion());
                ps.setString(8, bebidaCarbonatada.getSabor());
                ps.setObject(9,null);
                ps.setObject(10,null);
                ps.setObject(11,null);
                ps.setObject(12,null);
            } else if (producto instanceof BebidaNatural bebidaNatural) {
                ps.setObject(7,null);
                ps.setObject(8,null);
                ps.setDouble(9,bebidaNatural.getPorcentajeFfruta());
                ps.setBoolean(10,bebidaNatural.isContieneConservantes());
                ps.setObject(11,null);
                ps.setObject(12,null);
            } else if (producto instanceof AguaEmbotellada aguaEmbotellada) {
                ps.setObject(7,null);
                ps.setObject(8,null);
                ps.setObject(9,null);
                ps.setObject(10,null);
                ps.setString(11,aguaEmbotellada.getTipo_agua());
                ps.setString(12,aguaEmbotellada.getOrigen());
            }
            ps.executeUpdate();

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ProductoDuplicadoException(
                        "Ya existe un producto con el código " + producto.getCodigo() + ".", e);
            }
            throw e;
        }

    }

    public Producto buscarPorCodigo(String codigo){
        String sql="SELECT * FROM producto WHERE codigo = ?";

        try(
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ){
                ps.setString(1,codigo);
                try ( ResultSet rs= ps.executeQuery()){
                    if(rs.next()){
                        return mapearProducto(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e); //cambiar
        }
        return null;

    }

    public void eliminar(String codigo) throws ProductoNoEncontradoException {
        String sql = "DELETE FROM producto WHERE codigo = ?";

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new ProductoNoEncontradoException(
                        "No se encontró el producto con código " + codigo + "."
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e); // cambiar por excepción de negocio si corresponde
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String tipo_bebida = rs.getString("tipo_bebida");
        String nombre = rs.getString("nombre");
        double precio_unitario = rs.getDouble("precio_unitario");
        int stock = rs.getInt("stock");
        int volumen_ml = rs.getInt("volumen_ml");
        if (tipo_bebida.equals("Carbonatada")) {
            double nivel_gasificacion = rs.getDouble("nivel_gasificacion");
            String sabor = rs.getString("sabor");
            return new BebidaCarbonatada(
                    codigo,
                    tipo_bebida,
                    nombre,
                    precio_unitario,
                    stock,
                    volumen_ml,
                    nivel_gasificacion,
                    sabor
            );

        } else if (tipo_bebida.equals("Natural")) {
            double porcentaje_fruta = rs.getDouble("porcentaje_fruta");
            boolean contiene_conservantes = rs.getBoolean("contiene_conservantes");
            return new BebidaNatural(
                    codigo,
                    tipo_bebida,
                    nombre,
                    precio_unitario,
                    stock,
                    volumen_ml,
                    porcentaje_fruta,
                    contiene_conservantes
            );
        } else if (tipo_bebida.equals("Agua")) {
            String tipo_agua = rs.getString("tipo_agua");
            String origen = rs.getString("origen");
            return new AguaEmbotellada(
                    codigo,
                    tipo_bebida,
                    nombre,
                    precio_unitario,
                    stock,
                    volumen_ml,
                    tipo_agua,
                    origen
            );
        }
        return null;
    }


    public boolean registrarProduccion(String codigo, int cantidad)
            throws ProductoNoEncontradoException, SQLException {

        if (codigo == null || codigo.isBlank() || cantidad <= 0) {
            return false;
        }

        String sql = "UPDATE producto SET stock = stock + ? WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setString(2, codigo);

            int filasActualizadas = ps.executeUpdate();

            if (filasActualizadas == 0) {
                throw new ProductoNoEncontradoException(
                        "No se encontró el producto con código " + codigo + "."
                );
            }

            return true;
        }
    }


    public Producto buscarProductoPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        // Cambia "codigo" o el nombre de la tabla si en tu BD se llaman distinto
        String sql = "SELECT * FROM producto WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs); // o construye new Producto(...) aquí mismo
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
