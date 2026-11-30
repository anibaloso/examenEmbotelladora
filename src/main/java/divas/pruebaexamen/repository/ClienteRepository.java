package divas.pruebaexamen.repository;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    List<Cliente> listaClientes;
    public List<Cliente> obtenerTodos(){
        listaClientes= new ArrayList<>();
        String sql="SELECT * FROM cliente";

        try (
                Connection con= ConexionBD.getConnection();
                PreparedStatement ps= con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                ){
            while(rs.next()){
                Cliente cliente= mapearCliente(rs);
                if(cliente!=null){
                    listaClientes.add(cliente);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return listaClientes;
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {

        String rut=rs.getString("rut");
        String nombre=rs.getString("nombre");
        String direccion=rs.getString("direccion");
        String telefono=rs.getString("telefono");

        return new Cliente(rut,nombre,direccion,telefono);
    }

}
