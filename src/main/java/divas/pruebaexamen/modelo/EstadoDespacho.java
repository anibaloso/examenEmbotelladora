package divas.pruebaexamen.modelo;

enum TipoEstadoDespacho{
    PENDIENTE,
    CONFIRMADO,
    CANCELADO
}

public class EstadoDespacho {
    private String id;
    private TipoEstadoDespacho estado;

    public EstadoDespacho(String id) {
        this.id = id;
        this.estado=TipoEstadoDespacho.PENDIENTE;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public TipoEstadoDespacho getEstado() {
        return estado;
    }

    public void setEstado(TipoEstadoDespacho estado) {
        this.estado = estado;
    }
}
