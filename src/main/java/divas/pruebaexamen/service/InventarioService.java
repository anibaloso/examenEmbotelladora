package divas.pruebaexamen.service;

import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.exception.StockInsuficienteException;
import divas.pruebaexamen.model.GestionInventario;
import divas.pruebaexamen.model.Producto;
import divas.pruebaexamen.repository.ProductoRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

// exp: Coordina las consultas de inventario y el registro de producción.
public class InventarioService implements GestionInventario {

    private final ProductoRepository productoRepository;

    public InventarioService() {
        this(new ProductoRepository());
    }

    InventarioService(ProductoRepository productoRepository) {
        this.productoRepository = Objects.requireNonNull(productoRepository);
    }

    @Override
    public List<Producto> listarProductos() throws SQLException {
        return productoRepository.obtenerTodos();
    }

    @Override
    public void agregarStock(String codigo, int cantidad)
            throws ProductoNoEncontradoException, SQLException {
        validarMovimiento(codigo, cantidad);
        productoRepository.agregarStock(codigo.trim(), cantidad);
    }

    @Override
    public void descontarStock(String codigo, int cantidad)
            throws ProductoNoEncontradoException, StockInsuficienteException, SQLException {
        validarMovimiento(codigo, cantidad);
        productoRepository.descontarStock(codigo.trim(), cantidad);
    }

    @Override
    public int consultarStock(String codigo) throws ProductoNoEncontradoException, SQLException {
        validarCodigo(codigo);
        return productoRepository.consultarStock(codigo.trim());
    }

    public boolean registrarProduccion(String codigo, int cantidad)
            throws ProductoNoEncontradoException, SQLException {
        validarMovimiento(codigo, cantidad);
        return productoRepository.registrarProduccion(codigo.trim(), cantidad);
    }

    private void validarMovimiento(String codigo, int cantidad) {
        validarCodigo(codigo);
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
    }

    private void validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Selecciona un producto.");
        }
    }
}
