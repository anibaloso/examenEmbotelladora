package divas.pruebaexamen.service;

import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.model.AguaEmbotellada;
import divas.pruebaexamen.model.Gestionable;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.repository.ProductoRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

// exp: Coordina los casos de uso del catálogo y deja la persistencia al repositorio.
public class ProductoService
        implements Gestionable<Producto, String, SQLException, ProductoNoEncontradoException> {

    private final ProductoRepository productoRepository;

    public ProductoService() {
        this(new ProductoRepository());
    }

    ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = Objects.requireNonNull(productoRepository);
    }

    public List<Producto> listarProductos() throws SQLException {
        return productoRepository.obtenerTodos();
    }

    @Override
    public void registrar(Producto producto) throws SQLException {
        validarProducto(producto);
        productoRepository.agregar(producto);
    }

    @Override
    public void actualizar(Producto producto)
            throws SQLException, ProductoNoEncontradoException {
        validarProducto(producto);
        productoRepository.actualizar(producto);
    }

    @Override
    public void eliminar(String codigo) throws ProductoNoEncontradoException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del producto es obligatorio.");
        }
        productoRepository.eliminar(codigo.trim());
    }

    private void validarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }
        // exp: Evita guardar productos sin identificadores o con un tipo de agua fuera del caso.
        if (producto.getCodigo() == null || producto.getCodigo().isBlank()) {
            throw new IllegalArgumentException("El código del producto es obligatorio.");
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (producto instanceof AguaEmbotellada agua
                && !AguaEmbotellada.esTipoAguaValido(agua.getTipoAgua())) {
            throw new IllegalArgumentException(
                    "El tipo de agua debe ser Purificada, Mineral o Saborizada."
            );
        }
    }
}
