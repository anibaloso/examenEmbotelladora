package divas.pruebaexamen.modelo;

public interface GestionInventario {


    public void agregarStock(String codigo, int cantidad);


    public void descontarStock(String codigo, int cantidad);


    public String consultarStock(String codigo);


    public String listarProductos();


}
