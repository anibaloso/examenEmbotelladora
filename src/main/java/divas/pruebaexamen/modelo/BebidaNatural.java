package divas.pruebaexamen.modelo;

public class BebidaNatural extends Producto{

    private double porcentajeFfruta;
    private boolean contieneConservantes;

    public BebidaNatural() {
    }

    public BebidaNatural(String codigo, String tipo_producto,String nombre, double precio_unitario, int stock, int volumen_ml, double porcentajeFfruta, boolean contieneConservantes) {
        super(codigo, tipo_producto,nombre, precio_unitario, stock, volumen_ml);
        this.porcentajeFfruta = porcentajeFfruta;
        this.contieneConservantes = contieneConservantes;
    }

    public double getPorcentajeFfruta() {
        return porcentajeFfruta;
    }

    public void setPorcentajeFfruta(double porcentajeFfruta) {
        this.porcentajeFfruta = porcentajeFfruta;
    }

    public boolean isContieneConservantes() {
        return contieneConservantes;
    }

    public void setContieneConservantes(boolean contieneConservantes) {
        this.contieneConservantes = contieneConservantes;
    }

    public double getValorTotal(){
        return calcularPrecio();
    }

    @Override
    public double calcularPrecio() {

        double resultado=super.precio_unitario * super.stock;
        return ((resultado/100)*porcentajeFfruta)+resultado;
    }

    @Override
    public String obtenerDescripcion() {
        return "";
    }
}
