package divas.pruebaexamen.modelo;

public class AguaEmbotellada extends Producto {

    private String tipoAgua;
    private String origen;

    public AguaEmbotellada() {
    }

    public AguaEmbotellada(String codigo, String tipoProducto, String nombre, double precioUnitario, int stock, int volumenMl, String tipoAgua, String origen) {
        super(codigo, tipoProducto, nombre, precioUnitario, stock, volumenMl);
        this.tipoAgua = tipoAgua;
        this.origen = origen;
    }

    public String getTipoAgua() {
        return tipoAgua;
    }

    public void setTipoAgua(String tipoAgua) {
        this.tipoAgua = tipoAgua;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public double getValorTotal() {
        return calcularPrecio();
    }

    @Override
    public double calcularPrecio() {
        double resultado = super.precioUnitario * super.stock;

        double porcentaje = 1;
        if (tipoAgua.equalsIgnoreCase("saborizada")) {
            porcentaje += 0.35;
        } else if (tipoAgua.equalsIgnoreCase("mineral")) {
            porcentaje += 0.2;
        }
        return (resultado * porcentaje);
    }

    @Override
    public String obtenerDescripcion() {
        // exp: Agrega el tipo y origen del agua a los datos generales del producto.
        return descripcionBase()
                + " | Tipo de agua: " + tipoAgua
                + " | Origen: " + origen;
    }
}
