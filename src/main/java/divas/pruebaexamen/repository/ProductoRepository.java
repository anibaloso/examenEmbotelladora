package divas.pruebaexamen.repository;

import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.model.AguaEmbotellada;
import divas.pruebaexamen.model.BebidaCarbonatada;
import divas.pruebaexamen.model.BebidaNatural;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.exception.StockInsuficienteException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {
    List<Producto> listaProductos;

    public List<Producto> obtenerTodos() throws SQLException {
        listaProductos= new ArrayList<>();

        String sql="SELECT * FROM producto";

        try (
                Connection con= ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs= ps.executeQuery();
        ) {
            while (rs.next()) {
                Producto producto = mapearProducto(rs);
                if (producto != null) {
                    listaProductos.add(producto);
                }
            }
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
            ps.setString(2, producto.getTipoProducto());
            ps.setString(3, producto.getNombre());
            ps.setDouble(4,producto.getPrecioUnitario());
            ps.setInt(5,producto.getStock());
            ps.setInt(6,producto.getVolumenMl());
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
                ps.setDouble(9,bebidaNatural.getPorcentajeFruta());
                ps.setBoolean(10,bebidaNatural.isContieneConservantes());
                ps.setObject(11,null);
                ps.setObject(12,null);
            } else if (producto instanceof AguaEmbotellada aguaEmbotellada) {
                ps.setObject(7,null);
                ps.setObject(8,null);
                ps.setObject(9,null);
                ps.setObject(10,null);
                ps.setString(11,aguaEmbotellada.getTipoAgua());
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

    public void actualizar(Producto producto)
            throws SQLException, ProductoNoEncontradoException {

        String sql = "UPDATE producto SET tipo_bebida = ?, nombre = ?, precio_unitario = ?, "
                + "volumen_ml = ?, nivel_gasificacion = ?, sabor = ?, porcentaje_fruta = ?, "
                + "contiene_conservantes = ?, tipo_agua = ?, origen = ? WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getTipoProducto());
            ps.setString(2, producto.getNombre());
            ps.setDouble(3, producto.getPrecioUnitario());
            ps.setInt(4, producto.getVolumenMl());

            // exp: se limpian las columnas del subtipo para no dejar datos viejos si cambia el tipo.
            ps.setObject(5, null);
            ps.setObject(6, null);
            ps.setObject(7, null);
            ps.setObject(8, null);
            ps.setObject(9, null);
            ps.setObject(10, null);

            if (producto instanceof BebidaCarbonatada bebida) {
                ps.setDouble(5, bebida.getNivelGasificacion());
                ps.setString(6, bebida.getSabor());
            } else if (producto instanceof BebidaNatural bebida) {
                ps.setDouble(7, bebida.getPorcentajeFruta());
                ps.setBoolean(8, bebida.isContieneConservantes());
            } else if (producto instanceof AguaEmbotellada agua) {
                ps.setString(9, agua.getTipoAgua());
                ps.setString(10, agua.getOrigen());
            }

            ps.setString(11, producto.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new ProductoNoEncontradoException(
                        "No se encontró el producto con código " + producto.getCodigo() + "."
                );
            }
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
        String tipoBebida = rs.getString("tipo_bebida");
        String nombre = rs.getString("nombre");
        double precioUnitario = rs.getDouble("precio_unitario");
        int stock = rs.getInt("stock");
        int volumenMl = rs.getInt("volumen_ml");
        if (tipoBebida.equals("Carbonatada")) {
            double nivelGasificacion = rs.getDouble("nivel_gasificacion");
            String sabor = rs.getString("sabor");
            return new BebidaCarbonatada(
                    codigo,
                    tipoBebida,
                    nombre,
                    precioUnitario,
                    stock,
                    volumenMl,
                    nivelGasificacion,
                    sabor
            );

        } else if (tipoBebida.equals("Natural")) {
            double porcentajeFruta = rs.getDouble("porcentaje_fruta");
            boolean contieneConservantes = rs.getBoolean("contiene_conservantes");
            return new BebidaNatural(
                    codigo,
                    tipoBebida,
                    nombre,
                    precioUnitario,
                    stock,
                    volumenMl,
                    porcentajeFruta,
                    contieneConservantes
            );
        } else if (tipoBebida.equals("Agua")) {
            String tipoAgua = rs.getString("tipo_agua");
            String origen = rs.getString("origen");
            return new AguaEmbotellada(
                    codigo,
                    tipoBebida,
                    nombre,
                    precioUnitario,
                    stock,
                    volumenMl,
                    tipoAgua,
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

        agregarStock(codigo, cantidad);
        return true;
    }

    public void agregarStock(String codigo, int cantidad)
            throws ProductoNoEncontradoException, SQLException {
        String sql = "UPDATE producto SET stock = stock + ? WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setString(2, codigo);

            if (ps.executeUpdate() == 0) {
                throw new ProductoNoEncontradoException(
                        "No se encontró el producto con código " + codigo + "."
                );
            }
        }
    }

    public void descontarStock(String codigo, int cantidad)
            throws ProductoNoEncontradoException, StockInsuficienteException, SQLException {
        String sql = "UPDATE producto SET stock = stock - ? "
                + "WHERE codigo = ? AND stock >= ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            ps.setInt(3, cantidad);

            if (ps.executeUpdate() != 0) {
                return;
            }
        }

        int stockDisponible = consultarStock(codigo);
        throw new StockInsuficienteException(codigo, cantidad, stockDisponible);
    }

    public int consultarStock(String codigo) throws ProductoNoEncontradoException, SQLException {
        String sql = "SELECT stock FROM producto WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock");
                }
            }
        }

        throw new ProductoNoEncontradoException(
                "No se encontró el producto con código " + codigo + "."
        );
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
