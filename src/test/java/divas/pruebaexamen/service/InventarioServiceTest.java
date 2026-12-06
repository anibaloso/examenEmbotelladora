package divas.pruebaexamen.service;

import divas.pruebaexamen.repository.ProductoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventarioServiceTest {

    @Test
    void registrarProduccionValidaYNormalizaElCodigoAntesDeDelegar() throws Exception {
        ProductoRepositoryStub repository = new ProductoRepositoryStub();
        InventarioService service = new InventarioService(repository);

        boolean resultado = service.registrarProduccion("  PROD-01  ", 5);

        assertTrue(resultado);
        assertEquals("PROD-01", repository.codigoRegistrado);
        assertEquals(5, repository.cantidadRegistrada);
    }

    @Test
    void registrarProduccionRechazaCantidadNoPositivaSinAccederAlRepositorio() {
        ProductoRepositoryStub repository = new ProductoRepositoryStub();
        InventarioService service = new InventarioService(repository);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registrarProduccion("PROD-01", 0)
        );
        assertFalse(repository.invocado);
    }

    private static class ProductoRepositoryStub extends ProductoRepository {
        private boolean invocado;
        private String codigoRegistrado;
        private int cantidadRegistrada;

        @Override
        public boolean registrarProduccion(String codigo, int cantidad) {
            invocado = true;
            codigoRegistrado = codigo;
            cantidadRegistrada = cantidad;
            return true;
        }
    }
}
