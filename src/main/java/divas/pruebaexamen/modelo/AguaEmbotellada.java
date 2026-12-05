package divas.pruebaexamen.modelo;

public class AguaEmbotellada extends Producto{

    private String tipo_agua;
    private String origen;

    public AguaEmbotellada() {
    }

    public AguaEmbotellada(String codigo, String tipo_producto,String nombre, double precio_unitario, int stock, int volumen_ml, String tipo_agua, String origen) {
        super(codigo, tipo_producto,nombre, precio_unitario, stock, volumen_ml);
        this.tipo_agua = tipo_agua;
        this.origen = origen;
    }

    public String getTipo_agua() {
        return tipo_agua;
    }

    public void setTipo_agua(String tipo_agua) {
        this.tipo_agua = tipo_agua;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public double getValorTotal(){
        return calcularPrecio();
    }

    @Override
    public double calcularPrecio() {
        double resultado=super.precio_unitario * super.stock;

        double porcentaje=1;
        if (tipo_agua.equalsIgnoreCase("saborizada")){
            porcentaje +=0.35;
        } else if (tipo_agua.equalsIgnoreCase("mineral")){
            porcentaje+=0.2;
        }
        return (resultado*porcentaje);
    }

    @Override
    public String obtenerDescripcion() {
        return "";
    }
}
