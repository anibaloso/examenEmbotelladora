package divas.pruebaexamen.DAO;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.modelo.AguaEmbotellada;
import divas.pruebaexamen.modelo.BebidaCarbonatada;
import divas.pruebaexamen.modelo.BebidaNatural;
import divas.pruebaexamen.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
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
                String codigo=rs.getString("codigo");
                String tipo_bebida=rs.getString("tipo_bebida");
                String nombre=rs.getString("nombre");
                double precio_unitario=rs.getDouble("precio_unitario");
                int stock=rs.getInt("stock");
                int volumen_ml=rs.getInt("volumen_ml");
                if(tipo_bebida.equals("Carbonatada")){
                    double nivel_gasificacion=rs.getDouble("nivel_gasificacion");
                    String sabor=rs.getString("sabor");
                    BebidaCarbonatada bebidaCarbonatada= new BebidaCarbonatada(
                            codigo,
                            tipo_bebida,
                            nombre,
                            precio_unitario,
                            stock,
                            volumen_ml,
                            nivel_gasificacion,
                            sabor
                    );
                    listaProductos.add(bebidaCarbonatada);
                } else if (tipo_bebida.equals("Natural")) {
                    double porcentaje_fruta=rs.getDouble("porcentaje_fruta");
                    boolean contiene_conservantes=rs.getBoolean("contiene_conservantes");
                    BebidaNatural bebidaNatural= new BebidaNatural(
                            codigo,
                            tipo_bebida,
                            nombre,
                            precio_unitario,
                            stock,
                            volumen_ml,
                            porcentaje_fruta,
                            contiene_conservantes
                    );
                    listaProductos.add(bebidaNatural);
                } else if (tipo_bebida.equals("Agua")) {
                    String tipo_agua=rs.getString("tipo_agua");
                    String origen=rs.getString("origen");
                    AguaEmbotellada aguaEmbotellada= new AguaEmbotellada(
                            codigo,
                            tipo_bebida,
                            nombre,
                            precio_unitario,
                            stock,
                            volumen_ml,
                            tipo_agua,
                            origen
                    );
                    listaProductos.add(aguaEmbotellada);
                }

            }

        }catch(Exception e){
            e.printStackTrace();
        }
        System.out.println("Productos obtenidos: " + listaProductos.size());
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
            throw new ProductoDuplicadoException(e.getMessage());
        }

    }

}
