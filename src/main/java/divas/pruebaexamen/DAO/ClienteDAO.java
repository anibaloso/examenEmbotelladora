package divas.pruebaexamen.DAO;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

public class ClienteDAO {
    Map<String, Cliente> listaClientes;

    public Map<String, Cliente> obtenerTodos(){
        return listaClientes;
    }

    public void agregarCliente(Cliente cliente){
        String sql="INSERT INTO cliente (rut,nombre,direccion,telefono)"+
                "VALUES(?,?,?,?)";

        try(
                Connection con= ConexionBD.getConnection();
                PreparedStatement ps= con.prepareStatement(sql);
                ){
            ps.setString(1, cliente.getRut());
            ps.setString(2,cliente.getNombre());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getTelefono());

            ps.executeUpdate();

        }catch(SQLException e){
            throw new ProductoDuplicadoException(e.getMessage());
        }
    }

}
