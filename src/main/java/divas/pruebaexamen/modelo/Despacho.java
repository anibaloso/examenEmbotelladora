package divas.pruebaexamen.modelo;

import java.util.Date;
import java.util.List;

public class Despacho {

    private String numeroDespacho;
    private Date fecha;
    private Cliente cliente;
    private List<DetalleDespacho> detalles;
    private EstadoDespacho estadoDespacho;

    public Despacho() {
    }

    public Despacho(String numeroDespacho, Date fecha, Cliente cliente, List<DetalleDespacho> detalles, EstadoDespacho estadoDespacho) {
        this.numeroDespacho = numeroDespacho;
        this.fecha = fecha;
        this.cliente = cliente;
        this.detalles = detalles;
        this.estadoDespacho = estadoDespacho;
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

    public EstadoDespacho getEstadoDespacho() {
        return estadoDespacho;
    }

    public void setEstadoDespacho(EstadoDespacho estadoDespacho) {
        this.estadoDespacho = estadoDespacho;
    }

    public List<DetalleDespacho> agregarDetalle(Producto producto, int cantidad){
        return detalles;
    }

    public double calcularTotal(){
        return 0;
    }

    public int calcularTotalUnidades(){
        return 0;
    }

    public void confirmarDespacho(){
        if(this.estadoDespacho!=null ){
            estadoDespacho.setEstado(TipoEstadoDespacho.CONFIRMADO);
        }

    }

    public void cancelarDespacho(){
        if(this.estadoDespacho!=null){
            estadoDespacho.setEstado(TipoEstadoDespacho.CANCELADO);
        }
    }

}
