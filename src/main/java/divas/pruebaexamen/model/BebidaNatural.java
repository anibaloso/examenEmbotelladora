package divas.pruebaexamen.model;

public class BebidaNatural extends Producto {

    private double porcentajeFruta;
    private boolean contieneConservantes;

    public BebidaNatural() {
    }

    public BebidaNatural(String codigo, String tipoProducto, String nombre, double precioUnitario, int stock, int volumenMl, double porcentajeFruta, boolean contieneConservantes) {
        super(codigo, tipoProducto, nombre, precioUnitario, stock, volumenMl);
        this.porcentajeFruta = porcentajeFruta;
        this.contieneConservantes = contieneConservantes;
    }

    public double getPorcentajeFruta() {
        return porcentajeFruta;
    }

    public void setPorcentajeFruta(double porcentajeFruta) {
        this.porcentajeFruta = porcentajeFruta;
    }

    public boolean isContieneConservantes() {
        return contieneConservantes;
    }

    public void setContieneConservantes(boolean contieneConservantes) {
        this.contieneConservantes = contieneConservantes;
    }

    @Override
    public double calcularPrecio() {
        // exp: Aplica al precio base el recargo definido por porcentaje de fruta.
        double resultado = super.precioUnitario;
        double porcentaje = 1;
        if (porcentajeFruta >= 80) {
            porcentaje += 0.3;
        } else if (porcentajeFruta >= 50) {
            porcentaje += 0.2;
        }
        return resultado * porcentaje;
    }

    @Override
    public String obtenerDescripcion() {
        // exp: Incluye el porcentaje de fruta y si la bebida contiene conservantes.
        return descripcionBase()
                + " | Porcentaje de fruta: " + porcentajeFruta + "%"
                + " | Conservantes: " + (contieneConservantes ? "Sí" : "No");
    }
}
