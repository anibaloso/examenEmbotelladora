package divas.pruebaexamen.modelo;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class Despacho {

    private String numeroDespacho;
    private Date fecha;
    private Cliente cliente;
    private List<DetalleDespacho> detalles;
    private EstadoDespacho tipoEstadoDespacho;

    public Despacho() {
    }

    public Despacho(String numeroDespacho, Date fecha, Cliente cliente, List<DetalleDespacho> detalles,TipoEstadoDespacho tipoEstadoDespacho) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.detalles = detalles;
        this.tipoEstadoDespacho = new EstadoDespacho();
    }

    public Despacho(String numeroDespacho, Date fecha, Cliente cliente, EstadoDespacho tipoEstadoDespacho) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.tipoEstadoDespacho = tipoEstadoDespacho;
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

    public EstadoDespacho getTipoEstadoDespacho() {
        return tipoEstadoDespacho;
    }

    public void setTipoEstadoDespacho(EstadoDespacho tipoEstadoDespacho) {
        this.tipoEstadoDespacho = tipoEstadoDespacho;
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

        DetalleDespacho detalle = new DetalleDespacho(
                producto, cantidad, producto.getPrecio_unitario()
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
        if(this.tipoEstadoDespacho!=null ){
            tipoEstadoDespacho.setEstado(TipoEstadoDespacho.CONFIRMADO);
//                    setEstado(TipoEstadoDespacho.CONFIRMADO);
        }

    }

    public void cancelarDespacho(){
        if(this.tipoEstadoDespacho!=null){
            tipoEstadoDespacho.setEstado(TipoEstadoDespacho.CANCELADO);
        }
    }

}
