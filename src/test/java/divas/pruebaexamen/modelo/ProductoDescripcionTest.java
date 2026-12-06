package divas.pruebaexamen.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoDescripcionTest {

    @Test
    void descripcionDeAguaIncluyeDatosComunesYEspecificos() {
        Producto producto = new AguaEmbotellada(
                "AG-01", "Agua", "Agua mineral", 1200, 10, 500, "mineral", "Andes"
        );

        String descripcion = producto.obtenerDescripcion();

        assertTrue(descripcion.contains("Nombre: Agua mineral"));
        assertTrue(descripcion.contains("Tipo de agua: mineral"));
        assertTrue(descripcion.contains("Origen: Andes"));
    }

    @Test
    void descripcionDeBebidaNaturalIncluyeSusCaracteristicas() {
        Producto producto = new BebidaNatural(
                "BN-01", "Natural", "Jugo de naranja", 1500, 8, 1000, 75, true
        );

        String descripcion = producto.obtenerDescripcion();

        assertTrue(descripcion.contains("Porcentaje de fruta: 75.0%"));
        assertTrue(descripcion.contains("Conservantes: Sí"));
    }

    @Test
    void descripcionDeBebidaCarbonatadaIncluyeSaborYGasificacion() {
        Producto producto = new BebidaCarbonatada(
                "BC-01", "Carbonatada", "Bebida cola", 1000, 12, 350, 60, "cola"
        );

        String descripcion = producto.obtenerDescripcion();

        assertTrue(descripcion.contains("Sabor: cola"));
        assertTrue(descripcion.contains("Nivel de gasificación: 60.0"));
    }
}
