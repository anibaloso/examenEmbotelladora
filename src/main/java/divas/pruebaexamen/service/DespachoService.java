package divas.pruebaexamen.service;

import divas.pruebaexamen.exception.DespachoInvalidoException;
import divas.pruebaexamen.exception.ProductoNoEncontradoException;
import divas.pruebaexamen.exception.StockInsuficienteException;
import divas.pruebaexamen.model.Despacho;
import divas.pruebaexamen.model.DetalleDespacho;
import divas.pruebaexamen.model.EstadoDespacho;
import divas.pruebaexamen.repository.DespachoRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

// exp: Coordina las reglas del flujo de despacho y delega la persistencia transaccional.
public class DespachoService {

    private final DespachoRepository despachoRepository;

    public DespachoService() {
        this(new DespachoRepository());
    }

    DespachoService(DespachoRepository despachoRepository) {
        this.despachoRepository = Objects.requireNonNull(despachoRepository);
    }

    public List<Despacho> listarDespachos() {
        return despachoRepository.mostrarTodosDespachos();
    }

    public List<DetalleDespacho> listarDetalles(int numeroDespacho)
            throws DespachoInvalidoException {
        validarNumeroDespacho(numeroDespacho);
        return despachoRepository.obtenerPorNumeroDespacho(numeroDespacho);
    }

    public void agregarDetalle(Despacho despacho, DetalleDespacho detalle)
            throws DespachoInvalidoException, StockInsuficienteException {
        validarDetalle(despacho, detalle);
        // exp: El servicio fija el precio vigente calculado para persistirlo como parte del detalle.
        double precioAplicado = detalle.getProducto().calcularPrecio();
        if (!Double.isFinite(precioAplicado) || precioAplicado <= 0) {
            throw new DespachoInvalidoException("El precio calculado del producto no es válido.");
        }
        detalle.setPrecio(precioAplicado);
        despachoRepository.agregarDetalleDespacho(despacho, detalle);
    }

    public void confirmarDespacho(int numeroDespacho)
            throws SQLException, DespachoInvalidoException,
            StockInsuficienteException, ProductoNoEncontradoException {
        validarNumeroDespacho(numeroDespacho);
        despachoRepository.confirmarDespacho(numeroDespacho);
    }

    public void cancelarDespacho(int numeroDespacho)
            throws SQLException, DespachoInvalidoException {
        validarNumeroDespacho(numeroDespacho);
        despachoRepository.cancelarDespacho(numeroDespacho);
    }

    private void validarDetalle(Despacho despacho, DetalleDespacho detalle)
            throws DespachoInvalidoException, StockInsuficienteException {
        if (despacho == null || detalle == null) {
            throw new DespachoInvalidoException("El despacho y su detalle son obligatorios.");
        }
EstadoDespacho estado = despacho.getEstado();

        if (estado != EstadoDespacho.INGRESADO
        && estado != EstadoDespacho.PENDIENTE) {
            throw new DespachoInvalidoException(
            "Solo se pueden modificar despachos ingresados o pendientes.");
        }
        if (detalle.getProducto() == null) {
            throw new DespachoInvalidoException("El detalle debe incluir un producto.");
        }
        if (!DetalleDespacho.validarCantidad(detalle.getCantidad())) {
            throw new DespachoInvalidoException("La cantidad debe ser mayor que cero.");
        }
        if (detalle.getCantidad() > detalle.getProducto().getStock()) {
            throw new StockInsuficienteException(
                    detalle.getProducto().getCodigo(),
                    detalle.getCantidad(),
                    detalle.getProducto().getStock()
            );
        }
        if (despacho.getNumeroDespacho() == null
                && (despacho.getFecha() == null || despacho.getCliente() == null)) {
            throw new DespachoInvalidoException(
                    "Un despacho nuevo requiere fecha y cliente."
            );
        }
    }

    private void validarNumeroDespacho(int numeroDespacho) throws DespachoInvalidoException {
        if (numeroDespacho <= 0) {
            throw new DespachoInvalidoException("El número de despacho no es válido.");
        }
    }
}
