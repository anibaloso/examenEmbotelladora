package divas.pruebaexamen.modelo;

import divas.pruebaexamen.exception.StockInsuficienteException;

public  abstract class Producto {

    protected String codigo;
    protected String tipo_producto;
    protected String nombre;
    protected double precio_unitario;
    protected int stock;
    protected int volumen_ml;

    public Producto() {
    }

    public Producto(String codigo, String tipo_producto, String nombre, double precio_unitario, int stock, int volumen_ml) {
        this.codigo = codigo;
        this.tipo_producto = tipo_producto;
        this.nombre = nombre;
        setPrecio_unitario(precio_unitario);
        setStock(stock);
        setVolumen_ml(volumen_ml);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipo_producto() {
        return tipo_producto;
    }

    public void setTipo_producto(String tipo_producto) {
        this.tipo_producto = tipo_producto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio_unitario() {
        return precio_unitario;
    }

    public void setPrecio_unitario(double precio_unitario) {
        if (!Double.isFinite(precio_unitario) || precio_unitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.precio_unitario = precio_unitario;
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

    public int getVolumen_ml() {
        return volumen_ml;
    }

    public void setVolumen_ml(int volumenMl) {
        if (volumenMl <= 0) {
            throw new IllegalArgumentException("El volumen debe ser mayor que cero.");
        }
        this.volumen_ml = volumenMl;
    }

    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    @Override
    public String toString() {
        return "Producto{" +
                "codigo='" + this.getCodigo() + '\'' +
                ", nombre='" + this.getNombre() + '\'' +
                ", precio_unitario=" + this.getPrecio_unitario() +
                ", stock=" + this.getStock() +
                ", volumen_ml=" + this.getVolumen_ml() +
                '}';
    }

    public double getValorTotal() {
        return calcularPrecio();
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