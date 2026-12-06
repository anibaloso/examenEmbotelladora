package divas.pruebaexamen.service;

import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.repository.DespachoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DespachoServiceTest {

    @Test
    void confirmarDespachoRechazaNumeroInvalidoAntesDeAccederAlRepositorio() {
        DespachoRepositoryStub repository = new DespachoRepositoryStub();
        DespachoService service = new DespachoService(repository);

        assertThrows(DespachoInvalidoException.class, () -> service.confirmarDespacho(0));
        assertFalse(repository.invocado);
    }

    @Test
    void agregarDetalleRechazaDatosAusentesAntesDeAccederAlRepositorio() {
        DespachoRepositoryStub repository = new DespachoRepositoryStub();
        DespachoService service = new DespachoService(repository);

        assertThrows(DespachoInvalidoException.class, () -> service.agregarDetalle(null, null));
        assertFalse(repository.invocado);
    }

    private static class DespachoRepositoryStub extends DespachoRepository {
        private boolean invocado;

        @Override
        public void confirmarDespacho(int numeroDespacho) {
            invocado = true;
        }
    }
}
