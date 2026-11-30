package divas.pruebaexamen.exception;

public class ProductoDuplicadoException extends RuntimeException {

    public ProductoDuplicadoException(String message) {

        super(message);
    }

    public ProductoDuplicadoException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }

}
