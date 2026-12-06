package divas.pruebaexamen.repository;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    //declaracion de la lista
    List<Cliente> listaClientes;

    public List<Cliente> obtenerTodos() {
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

    public void agregarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut,nombre,direccion,telefono) VALUES (?,?,?,?)";

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getTelefono());

            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ProductoDuplicadoException(
                        "Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
            }
            throw e;
        }
    }

    // exp: Actualiza los datos del cliente y conserva el RUT como identificador.
    public void actualizarCliente(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombre = ?, direccion = ?, telefono = ? WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getDireccion());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getRut());

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "No se encontró el cliente con RUT " + cliente.getRut() + "."
                );
            }
        }
    }

    // exp: Elimina el cliente solo si ningún despacho depende de su RUT.
    public void eliminarCliente(String rut) throws SQLException {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró el cliente con RUT " + rut + ".");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new SQLException(
                        "No se puede eliminar el cliente porque tiene despachos asociados.",
                        e
                );
            }
            throw e;
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {

        String rut=rs.getString("rut");
        String nombre=rs.getString("nombre");
        String direccion=rs.getString("direccion");
        String telefono=rs.getString("telefono");

        return new Cliente(rut,nombre,direccion,telefono);
    }

}
