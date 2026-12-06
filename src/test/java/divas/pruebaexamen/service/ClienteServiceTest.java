package divas.pruebaexamen.service;

import divas.pruebaexamen.model.Cliente;
import divas.pruebaexamen.repository.ClienteRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClienteServiceTest {

    @Test
    void registrarClienteRechazaCamposObligatoriosVaciosAntesDePersistir() {
        ClienteRepositoryStub repository = new ClienteRepositoryStub();
        ClienteService service = new ClienteService(repository);
        Cliente cliente = new Cliente("", "Nombre", "Dirección", "123456");

        assertThrows(IllegalArgumentException.class, () -> service.registrar(cliente));
        assertFalse(repository.invocado);
    }

    private static class ClienteRepositoryStub extends ClienteRepository {
        private boolean invocado;

        @Override
        public void agregarCliente(Cliente cliente) {
            invocado = true;
        }
    }
}
