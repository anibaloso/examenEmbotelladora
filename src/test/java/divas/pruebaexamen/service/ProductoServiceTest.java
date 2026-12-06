package divas.pruebaexamen.service;

import divas.pruebaexamen.model.AguaEmbotellada;
import divas.pruebaexamen.model.BebidaCarbonatada;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.repository.ProductoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoServiceTest {

    private final ProductoService service = new ProductoService(new ProductoRepository());

    @Test
    void rechazaCodigoVacioAntesDePersistir() {
        assertThrows(IllegalArgumentException.class, () -> service.registrar(
                new BebidaCarbonatada("", "Carbonatada", "Bebida", 1000, 10, 500, 3, "Cola")
        ));
    }

    @Test
    void rechazaNombreVacioAntesDePersistir() {
        assertThrows(IllegalArgumentException.class, () -> service.registrar(
                new BebidaCarbonatada("P001", "Carbonatada", "   ", 1000, 10, 500, 3, "Cola")
        ));
    }

    @Test
    void rechazaTipoDeAguaNoIncluidoEnElCaso() {
        Producto agua = new AguaEmbotellada(
                "P001", "Agua", "Agua", 1000, 10, 500, "Termal", "Cordillera"
        );

        assertThrows(IllegalArgumentException.class, () -> service.registrar(agua));
        assertTrue(AguaEmbotellada.esTipoAguaValido("purificada"));
    }
}
