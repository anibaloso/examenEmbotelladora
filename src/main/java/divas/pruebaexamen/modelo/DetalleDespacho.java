package divas.pruebaexamen.modelo;

public class DetalleDespacho {

    private Producto producto;
    private int cantidad;
    private double precio;

    public DetalleDespacho() {
    }

    public DetalleDespacho(Producto producto, int cantidad, double precio) {
        this.producto = producto;
        setCantidad(cantidad);
        this.precio = precio;
    }

    public DetalleDespacho(Producto producto, int cantidad) {
        this.producto = producto;
        setCantidad(cantidad);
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
        if (!validarCantidad(cantidad)) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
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

    public static boolean validarCantidad(int cantidad) {
        return cantidad > 0;
    }

}
