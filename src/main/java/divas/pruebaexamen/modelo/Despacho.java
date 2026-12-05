package divas.pruebaexamen.modelo;

import java.util.Date;
import java.util.List;

public class Despacho {

    private String numeroDespacho;
    private Date fecha;
    private Cliente cliente;
    private List<DetalleDespacho> detalles;
    private EstadoDespacho estado;

    public Despacho() {
        // exp: el estado por defecto ahora es el enum directamente.
        this.estado = EstadoDespacho.PENDIENTE;
    }

    public Despacho(String numeroDespacho, Date fecha, Cliente cliente,
                    List<DetalleDespacho> detalles, EstadoDespacho estado) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.detalles = detalles;
        this.estado = estado;   // exp: antes se ignoraba el parámetro.
    }

    public Despacho(String numeroDespacho, Date fecha, Cliente cliente,
                    EstadoDespacho estado) {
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

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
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
        return detalles;
    }

    public double calcularTotal() {
        double total = 0;
        if (detalles != null) {
            for (DetalleDespacho detalle : detalles) {
                total += detalle.calcularSubtotal();
            }
        }
        return total;
    }

    public int calcularTotalUnidades() {
        int unidades = 0;
        if (detalles != null) {
            for (DetalleDespacho detalle : detalles) {
                unidades += detalle.getCantidad();
            }
        }
        return unidades;
    }

    public void confirmarDespacho() {
        if (this.estado != null) {
            this.estado = EstadoDespacho.CONFIRMADO;
        }
    }

    public void cancelarDespacho() {
        if (this.estado != null) {
            this.estado = EstadoDespacho.CANCELADO;
        }
    }
}