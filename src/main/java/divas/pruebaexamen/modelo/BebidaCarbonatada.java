package divas.pruebaexamen.modelo;

public class BebidaCarbonatada extends Producto{

    private double nivelGasificacion;
    private String sabor;

    public BebidaCarbonatada() {
    }

    public BebidaCarbonatada(String codigo, String tipo_producto,String nombre, double precio_unitario, int stock, int volumen_ml, double nivelGasificacion, String sabor) {
        super(codigo, tipo_producto,nombre, precio_unitario, stock, volumen_ml);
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

    public double getValorTotal(){
        return calcularPrecio();
    }

    @Override
    public double calcularPrecio() {
        double resultado=super.precio_unitario * super.stock;
        return ((resultado/100)*nivelGasificacion)+resultado;
    }

    @Override
    public String obtenerDescripcion() {
        return "";
    }

    
}
