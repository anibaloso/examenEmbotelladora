package divas.pruebaexamen.modelo;

public class BebidaNatural extends Producto{

    private double porcentajeFruta;
    private boolean contieneConservantes;

    public BebidaNatural() {
    }

    public BebidaNatural(String codigo, String tipo_producto,String nombre, double precio_unitario, int stock, int volumen_ml, double porcentajeFruta, boolean contieneConservantes) {
        super(codigo, tipo_producto,nombre, precio_unitario, stock, volumen_ml);
        this.porcentajeFruta = porcentajeFruta;
        this.contieneConservantes = contieneConservantes;
    }

    public double getPorcentajefruta() {
        return porcentajeFruta;
    }

    public void setPorcentajefruta(double porcentajefruta) {
        this.porcentajeFruta = porcentajeFruta;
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
        double porcentaje=1;
        if (porcentajeFruta>=80){
            porcentaje +=0.3;
        } else if (porcentajeFruta>=50) {
            porcentaje+=0.2;
        }
        return resultado*porcentaje;
    }


    @Override
    public String obtenerDescripcion() {
        return super.toString();
    }
}
