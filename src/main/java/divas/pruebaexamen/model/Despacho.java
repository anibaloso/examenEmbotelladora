package divas.pruebaexamen.model;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Despacho {

    private String numeroDespacho;
    private LocalDate fecha;
    private Cliente cliente;
    private List<DetalleDespacho> detalles;
    // exp: el estado se guarda como enum directamente, sin clase envoltorio.
    private EstadoDespacho estado;

    public Despacho() {
        // exp: todo despacho nuevo parte en INGRESADO.
        this.estado = EstadoDespacho.INGRESADO;
    }

    public Despacho(String numeroDespacho, LocalDate fecha, Cliente cliente, List<DetalleDespacho> detalles, EstadoDespacho estado) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.detalles = detalles;
        // exp: antes se ignoraba el estado recibido y se dejaba siempre PENDIENTE.
        this.estado = estado;
    }

    public Despacho(String numeroDespacho, LocalDate fecha, Cliente cliente, EstadoDespacho estado) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.estado = estado;
    }

    public String getNumeroDespacho() {
        return numeroDespacho;
    }

    public void setNumeroDespacho(String numeroDespacho) {
        this.numeroDespacho = numeroDespacho;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetalleDespacho> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleDespacho> detalles) {
        this.detalles = detalles;
    }

    public EstadoDespacho getEstado() {
        return estado;
    }

    public void setEstado(EstadoDespacho estado) {
        this.estado = estado;
    }

    public List<DetalleDespacho> agregarDetalle(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("Selecciona un producto.");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        if (this.detalles == null) {
            this.detalles = new ArrayList<>();
        }

        // exp: Congela en el detalle el precio calculado por unidad en el momento de agregarlo.
        DetalleDespacho detalle = new DetalleDespacho(
                producto, cantidad, producto.calcularPrecio()
        );

        this.detalles.add(detalle);
        return this.detalles;
    }

    //calcularTotal: recorre detalles, suma subtotales y devuelve el monto del despacho
    public double calcularTotal() {
        double total = 0;

        if (detalles != null) {
            for (DetalleDespacho detalle : detalles) {
                total += detalle.calcularSubtotal();
            }
        }
        return total;
    }

    //calcularTotalUnidades devuelve el total de las unidades de cada fila
    public int calcularTotalUnidades() {
        int unidades = 0;

        if (detalles != null) {
            for (DetalleDespacho detalle : detalles) {
                unidades += detalle.getCantidad();
            }
        }

        return unidades;
    }

    public void confirmarDespacho(){
        // exp: ahora el enum se asigna directo, sin objeto envoltorio.
        this.estado = EstadoDespacho.CONFIRMADO;
    }

    public void cancelarDespacho(){
        this.estado = EstadoDespacho.CANCELADO;
    }

}
