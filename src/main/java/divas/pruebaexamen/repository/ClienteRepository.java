package divas.pruebaexamen.repository;

import divas.pruebaexamen.conexion.ConexionBD;
import divas.pruebaexamen.exception.ProductoDuplicadoException;
import divas.pruebaexamen.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    public List<Cliente> obtenerTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM cliente";

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron consultar los clientes.", e);
        }

        return clientes;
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
        String deleteSqlDD = "DELETE dd " +
                "FROM detalle_despacho dd " +
                "INNER JOIN despacho d ON dd.fk_num_despacho = d.num_despacho " +
                "WHERE d.rut_cliente = ?";
        String deleteSqlD = "DELETE FROM despacho WHERE rut_cliente = ?";
        String deleteSqlC = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false); // 1. Desactiva autocommit para usar transacción

            try (PreparedStatement ps = con.prepareStatement(deleteSqlDD);
                 PreparedStatement pss = con.prepareStatement(deleteSqlD);
                 PreparedStatement psc = con.prepareStatement(deleteSqlC)) {

                ps.setString(1, rut);
                ps.executeUpdate();

                pss.setString(1, rut);
                pss.executeUpdate();

                psc.setString(1, rut);
                int filasCliente = psc.executeUpdate();

                if (filasCliente == 0) {
                    con.rollback();
                    throw new SQLException("No se encontró el cliente con RUT " + rut + ".");
                }

                con.commit(); // 2. Confirma todo si no hubo errores
            } catch (SQLException e) {
                try {
                    con.rollback(); // 3. Revierte todo si algo falló
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }

                if (e.getErrorCode() == 1451) {
                    throw new SQLException(
                            "No se puede eliminar el cliente porque tiene despachos asociados.",
                            e
                    );
                }
                throw e;
            } finally {
                try {
                    con.setAutoCommit(true); // 4. Restaura autocommit por si reutilizas conexión
                } catch (SQLException autoCommitEx) {
                    // Evita ocultar la excepción principal
                }
            }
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
