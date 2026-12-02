package divas.pruebaexamen.modelo;

public class DetalleDespacho {

    private Producto producto;
    private int cantidad;
    private double precio;

    public DetalleDespacho() {
    }

    public DetalleDespacho(Producto producto, int cantidad, double precio) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public DetalleDespacho(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public double calcularSubtotal(){
        return cantidad * precio;
    }

    private boolean validarCantidad(){
        return false;
    }

}
