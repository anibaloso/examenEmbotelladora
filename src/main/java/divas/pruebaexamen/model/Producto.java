package divas.pruebaexamen.model;

import divas.pruebaexamen.exception.StockInsuficienteException;

public abstract class Producto {

    protected String codigo;
    protected String tipoProducto;
    protected String nombre;
    protected double precioUnitario;
    protected int stock;
    protected int volumenMl;

    public Producto() {
    }

    public Producto(String codigo, String tipoProducto, String nombre, double precioUnitario, int stock, int volumenMl) {
        this.codigo = codigo;
        this.tipoProducto = tipoProducto;
        this.nombre = nombre;
        setPrecioUnitario(precioUnitario);
        setStock(stock);
        setVolumenMl(volumenMl);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public void setTipoProducto(String tipoProducto) {
        this.tipoProducto = tipoProducto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (!Double.isFinite(precioUnitario) || precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock inicial debe ser cero o mayor.");
        }
        this.stock = stock;
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen debe ser mayor que cero.");
        }
        this.volumenMl = volumenMl;
    }

    // exp: El cálculo de cada subtipo devuelve el precio de venta por unidad.
    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    // exp: Reúne los datos compartidos para que cada bebida agregue sus características propias.
    protected String descripcionBase() {
        return "Tipo: " + getTipoProducto()
                + " | Nombre: " + getNombre()
                + " | Código: " + getCodigo()
                + " | Volumen: " + getVolumenMl() + " ml"
                + " | Precio unitario: " + getPrecioUnitario()
                + " | Stock: " + getStock();
    }

    @Override
    public String toString() {
        return "Producto{" +
                "codigo='" + this.getCodigo() + '\'' +
                ", nombre='" + this.getNombre() + '\'' +
                ", precioUnitario=" + this.getPrecioUnitario() +
                ", stock=" + this.getStock() +
                ", volumenMl=" + this.getVolumenMl() +
                '}';
    }

    public double getValorTotal() {
        // exp: El valor de las existencias multiplica el precio unitario ajustado por el stock.
        return calcularPrecio() * stock;
    }

    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor que cero.");
        }

        setStock(Math.addExact(this.stock, cantidad));
    }

    public void descontarStock(int cantidad) throws StockInsuficienteException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor que cero.");
        }

        if (cantidad > this.stock) {
            throw new StockInsuficienteException(this.codigo, cantidad, this.stock);
        }

        setStock(this.stock - cantidad);
    }
}
