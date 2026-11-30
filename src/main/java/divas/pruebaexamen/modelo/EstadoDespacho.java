package divas.pruebaexamen.modelo;

public class EstadoDespacho {
    private TipoEstadoDespacho estado;

    public EstadoDespacho() {
        this.estado=TipoEstadoDespacho.PENDIENTE;
    }

    public TipoEstadoDespacho getEstado() {
        return estado;
    }

    public void setEstado(TipoEstadoDespacho estado) {
        this.estado = estado;
    }
}
