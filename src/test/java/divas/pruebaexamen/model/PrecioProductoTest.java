package divas.pruebaexamen.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PrecioProductoTest {

    @Test
    void calculaPrecioUnitarioPorCategoriaYValorTotalDeStock() {
        Producto carbonatada = new BebidaCarbonatada(
                "P001", "Carbonatada", "Bebida", 1000.0, 10, 500, 60.0, "Cola"
        );
        Producto natural = new BebidaNatural(
                "P002", "Natural", "Jugo", 1000.0, 10, 500, 50.0, false
        );
        Producto aguaMineral = new AguaEmbotellada(
                "P003", "Agua", "Agua mineral", 1000.0, 10, 500, "Mineral", "Cordillera"
        );
        Producto aguaSaborizada = new AguaEmbotellada(
                "P004", "Agua", "Agua saborizada", 1000.0, 10, 500, "Saborizada", "Cordillera"
        );

        assertAll(
                () -> assertEquals(1200.0, carbonatada.calcularPrecio(), 0.001),
                () -> assertEquals(1200.0, natural.calcularPrecio(), 0.001),
                () -> assertEquals(1200.0, aguaMineral.calcularPrecio(), 0.001),
                () -> assertEquals(1350.0, aguaSaborizada.calcularPrecio(), 0.001),
                () -> assertEquals(12000.0, carbonatada.getValorTotal(), 0.001)
        );
    }
}
