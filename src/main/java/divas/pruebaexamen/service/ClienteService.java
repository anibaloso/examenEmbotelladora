package divas.pruebaexamen.service;

import divas.pruebaexamen.model.Cliente;
import divas.pruebaexamen.model.Gestionable;
import divas.pruebaexamen.repository.ClienteRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

// exp: Coordina el registro y mantenimiento de clientes sin exponer el repositorio al controlador.
public class ClienteService implements Gestionable<Cliente, String, SQLException, SQLException> {

    private final ClienteRepository clienteRepository;

    public ClienteService() {
        this(new ClienteRepository());
    }

    ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = Objects.requireNonNull(clienteRepository);
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.obtenerTodos();
    }

    @Override
    public void registrar(Cliente cliente) throws SQLException {
        validarCliente(cliente);
        clienteRepository.agregarCliente(cliente);
    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        validarCliente(cliente);
        clienteRepository.actualizarCliente(cliente);
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        clienteRepository.eliminarCliente(rut.trim());
    }

    private void validarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio.");
        }
        validarCampo(cliente.getRut(), "RUT");
        validarCampo(cliente.getNombre(), "Nombre");
        validarCampo(cliente.getDireccion(), "Dirección");
        validarCampo(cliente.getTelefono(), "Teléfono");
    }

    private void validarCampo(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
    }
}
