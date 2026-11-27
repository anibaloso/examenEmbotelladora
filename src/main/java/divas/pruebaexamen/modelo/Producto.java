package divas.pruebaexamen.modelo;

public  abstract class Producto {

    protected String codigo;
    protected String tipo_producto;
    protected String nombre;
    protected double precio_unitario;
    protected int stock;
    protected int volumen_ml;

    public Producto() {
    }

    public Producto(String codigo, String tipo_producto,String nombre, double precio_unitario, int stock, int volumen_ml) {
        this.codigo = codigo;
        this.tipo_producto=tipo_producto;
        this.nombre = nombre;
        this.precio_unitario = precio_unitario;
        this.stock = stock;
        this.volumen_ml = volumen_ml;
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
        this.precio_unitario = precio_unitario;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getVolumen_ml() {
        return volumen_ml;
    }

    public void setVolumen_ml(int volumenMl) {
        this.volumen_ml = volumen_ml;
    }

    public abstract double calcularPrecio();

    public abstract String obtenerDescripcion();

    @Override
    public String toString() {
        return "Producto{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", precio_unitario=" + precio_unitario +
                ", stock=" + stock +
                ", volumen_ml=" + volumen_ml +
                '}';
    }

    public double getValorTotal(){
        return calcularPrecio();
    }


    public void agregarStock(int cantidad){

    }

    public void descontarStock(int cantidad){

    }
}
