package divas.pruebaexamen.modelo;

public class BebidaCarbonatada extends Producto {

    private double nivelGasificacion;
    private String sabor;

    public BebidaCarbonatada() {
    }

    public BebidaCarbonatada(String codigo, String tipoProducto, String nombre, double precioUnitario, int stock, int volumenMl, double nivelGasificacion, String sabor) {
        super(codigo, tipoProducto, nombre, precioUnitario, stock, volumenMl);
        this.nivelGasificacion = nivelGasificacion;
        this.sabor = sabor;
    }

    public double getNivelGasificacion() {
        return nivelGasificacion;
    }

    public void setNivelGasificacion(double nivelGasificacion) {
        this.nivelGasificacion = nivelGasificacion;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    public double getValorTotal() {
        return calcularPrecio();
    }

    @Override
    public double calcularPrecio() {
        double resultado = super.precioUnitario * super.stock;
        double porcentaje = 1;
        if (nivelGasificacion >= 80) {
            porcentaje = 1.3;
        } else if (nivelGasificacion > 50) {
            porcentaje = 1.2;
        }
        return resultado * porcentaje;
    }

    @Override
    public String obtenerDescripcion() {
        // exp: Añade el sabor y el nivel de gasificación a la descripción común.
        return descripcionBase()
                + " | Sabor: " + sabor
                + " | Nivel de gasificación: " + nivelGasificacion;
    }
}
