package divas.pruebaexamen.exception;

public class StockInsuficienteException extends Exception {

    public StockInsuficienteException(String codigo, long solicitado, int disponible) {
        super("Stock insuficiente para el producto " + codigo
                + ". Solicitado: " + solicitado
                + ". Disponible: " + disponible + ".");
    }
}